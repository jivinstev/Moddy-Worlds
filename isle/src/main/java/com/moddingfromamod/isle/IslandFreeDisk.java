package com.moddingfromamod.isle;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.moddingfromamod.world.Region;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * <b>Gives a rested or erased island's terrain back to the disk</b> ({@link IslandFree} decides). It runs when the
 * server process STOPS (a restart for an update, say; a host that only pauses the machine never stops it, so the
 * work waits for the next real stop, which the 30-day rule leaves plenty of room for): the plan is made while the world is still up
 * ({@link #plan}, at {@code ServerStoppingEvent}: the islands, the cells ahead, the world's regions), and the files
 * are read and deleted once every level is closed ({@link #run}, at {@code ServerStoppedEvent}), so no region file is
 * open while it goes. A crash skips it; the next clean stop does it. Only the overworld's {@code region/},
 * {@code entities/} and {@code poi/} files of a freed region are removed; nothing else is touched.
 */
public final class IslandFreeDisk {

    private static final Logger LOGGER = LoggerFactory.getLogger("moddingfromamod/islands");

    /** The record of what was given back, beside the island registry. */
    public static final String FILE = "island-free.json";

    private IslandFreeDisk() {
    }

    /** One region file to look at, and whose cell it is in. */
    public record Candidate(IslandFree.RegionFile file, int cellX, int cellZ, boolean erased) {
    }

    /** What the stop will look at: the world's folder and the candidates. */
    public record Plan(Path worldRoot, int days, List<Candidate> candidates, int keptAhead, int keptRegions) {
    }

    /** What it did. */
    public record Result(int freed, long freedBytes, int keptVisited, int keptUnreadable, int alreadyGone) {
    }

    private static volatile Plan pending;

    /** At {@code ServerStoppingEvent}: plan from the live islands. Null when this is no islands world, or it is off. */
    public static Plan plan(MinecraftServer server) {
        pending = null;
        Plan p = plan(server, IslandService.live());
        pending = p;
        return p;
    }

    /** {@link #plan(MinecraftServer)} over a given island service (a GameTest's); it records nothing for the stop. */
    public static Plan plan(MinecraftServer server, IslandService live) {
        int days = IslandFree.days();
        if (live == null || days <= 0) {
            return null;
        }
        IslandRegistry reg = live.registry();
        IslandGrid grid = reg.grid();
        int radius = IslandPregenRadius.radiusChunks(server.getPlayerList().getViewDistance());
        List<Region> ahead = new ArrayList<>();
        for (int[] c : reg.upcoming(IslandFree.UPCOMING_KEPT)) {
            ahead.add(IslandFree.pregenSquare(grid, c, radius));
        }
        List<Island> cells = new ArrayList<>(reg.retired());
        for (Island i : reg.all()) {
            if (IslandFree.isTombstone(i.owner())) {
                cells.add(i);
            }
        }
        List<Candidate> out = new ArrayList<>();
        int keptAhead = 0;
        int keptRegions = 0;
        for (Island i : cells) {
            if (IslandRegistry.isService(i)) {
                continue;
            }
            boolean erased = IslandFree.isTombstone(i.owner());
            for (IslandFree.RegionFile f : IslandFree.regionsInside(grid.cell(i.x(), i.z()))) {
                if (ahead.stream().anyMatch(sq -> IslandFree.overlaps(sq, f.chunks()))) {
                    keptAhead++;
                    continue;
                }
                if (com.moddingfromamod.world.Regions.overlaps(com.moddingfromamod.world.Bases.OVERWORLD, f.blocks())) {
                    keptRegions++;
                    continue;
                }
                out.add(new Candidate(f, i.cellX(), i.cellZ(), erased));
            }
        }
        return new Plan(server.getWorldPath(LevelResource.ROOT), days, out, keptAhead, keptRegions);
    }

    /** At {@code ServerStoppedEvent}: carry out the plan made at stopping, if any. */
    public static Result runPending(long nowMs) {
        Plan p = pending;
        pending = null;
        return p == null ? null : run(p, nowMs);
    }

    /** Read each candidate's header (and the recent chunks), delete the free ones, record it. Never throws. */
    public static Result run(Plan plan, long nowMs) {
        long cutoffSec = nowMs / 1000 - plan.days() * 86_400L;
        Path region = plan.worldRoot().resolve("region");
        int freed = 0;
        long bytes = 0;
        int visited = 0;
        int unreadable = 0;
        int gone = 0;
        for (Candidate c : plan.candidates()) {
            Path f = region.resolve(c.file().name());
            if (!Files.isRegularFile(f)) {
                gone++;
                continue;
            }
            IslandFree.Verdict v;
            try {
                v = verdict(f, cutoffSec);
            } catch (IOException | RuntimeException e) {
                v = IslandFree.Verdict.KEEP_UNREADABLE;
            }
            switch (v) {
                case FREE -> {
                    long b = 0;
                    boolean ok = true;
                    for (String dir : new String[]{"region", "entities", "poi"}) {
                        Path g = plan.worldRoot().resolve(dir).resolve(c.file().name());
                        try {
                            if (Files.isRegularFile(g)) {
                                long size = Files.size(g);
                                Files.delete(g);
                                b += size;
                            }
                        } catch (IOException e) {
                            ok = false;
                            LOGGER.warn("[free] could not delete {}: {}", g, e.toString());
                        }
                    }
                    if (ok) {
                        freed++;
                    }
                    bytes += b;
                    LOGGER.info("[free] gave back {} ({} KiB) in {} cell {}, {}: nobody there for {} days",
                            c.file().name(), b / 1024, c.erased() ? "erased" : "rested", c.cellX(), c.cellZ(),
                            plan.days());
                }
                case KEEP_VISITED -> visited++;
                case KEEP_UNREADABLE -> {
                    unreadable++;
                    LOGGER.warn("[free] kept {} in cell {}, {}: a chunk in it could not be read", c.file().name(),
                            c.cellX(), c.cellZ());
                }
            }
        }
        Result r = new Result(freed, bytes, visited, unreadable, gone);
        LOGGER.info("[free] {} region file(s) given back ({} MiB); kept {} visited in the last {} days, {} unreadable, "
                        + "{} next to the cells ahead, {} in a world region; {} already gone", freed,
                bytes / (1024 * 1024), visited, plan.days(), unreadable, plan.keptAhead(), plan.keptRegions(), gone);
        record(plan.worldRoot(), r, nowMs);
        return r;
    }

    static IslandFree.Verdict verdict(Path f, long cutoffSec) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(f.toFile(), "r")) {
            if (raf.length() < 8192) {
                return raf.length() == 0 ? IslandFree.Verdict.FREE : IslandFree.Verdict.KEEP_UNREADABLE;
            }
            byte[] head = new byte[8192];
            raf.readFully(head);
            int[][] h = IslandFree.header(head);
            int[] loc = h[0];
            return IslandFree.decide(h[1], cutoffSec, i -> {
                try {
                    return inhabitedTime(raf, loc[i]) == 0L;
                } catch (IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            });
        }
    }

    /** One chunk's {@code InhabitedTime}: how long players have been near it, in ticks. Throws when unreadable. */
    static long inhabitedTime(RandomAccessFile raf, int location) throws IOException {
        long offset = (location >>> 8) * 4096L;
        int sectors = location & 0xFF;
        if (offset < 8192 || sectors == 0) {
            throw new IOException("no chunk at location " + location);
        }
        raf.seek(offset);
        int length = raf.readInt();
        if (length <= 1 || length > sectors * 4096) {
            throw new IOException("bad chunk length " + length);
        }
        int type = raf.readUnsignedByte();
        byte[] data = new byte[length - 1];
        raf.readFully(data);
        InputStream in = new ByteArrayInputStream(data);
        in = switch (type) {
            case 1 -> new java.util.zip.GZIPInputStream(in);
            case 2 -> new java.util.zip.InflaterInputStream(in);
            case 3 -> in;
            default -> throw new IOException("chunk compression " + type + " not read here");
        };
        try (DataInputStream din = new DataInputStream(new java.io.BufferedInputStream(in))) {
            CompoundTag tag = NbtIo.read(din, NbtAccounter.unlimitedHeap());
            return tag.getLongOr("InhabitedTime", 0L);
        }
    }

    /** {@code <world>/wishes/island-free.json}: the last run, and the totals ever given back. */
    static void record(Path worldRoot, Result r, long nowMs) {
        Path f = worldRoot.resolve("wishes").resolve(FILE);
        long totalBytes = r.freedBytes();
        long totalFiles = r.freed();
        try {
            if (Files.isRegularFile(f)) {
                JsonObject old = JsonParser.parseString(Files.readString(f, StandardCharsets.UTF_8)).getAsJsonObject();
                totalBytes += old.has("totalBytes") ? old.get("totalBytes").getAsLong() : 0L;
                totalFiles += old.has("totalRegions") ? old.get("totalRegions").getAsLong() : 0L;
            }
        } catch (IOException | RuntimeException e) {
            // a damaged record restarts its totals; it holds nothing else
        }
        JsonObject o = new JsonObject();
        o.addProperty("at", java.time.Instant.ofEpochMilli(nowMs).toString());
        o.addProperty("freedRegions", r.freed());
        o.addProperty("freedBytes", r.freedBytes());
        o.addProperty("keptVisited", r.keptVisited());
        o.addProperty("keptUnreadable", r.keptUnreadable());
        o.addProperty("totalRegions", totalFiles);
        o.addProperty("totalBytes", totalBytes);
        try {
            Files.createDirectories(f.getParent());
            Path tmp = f.resolveSibling(FILE + ".tmp");
            Files.writeString(tmp, o + "\n", StandardCharsets.UTF_8);
            Files.move(tmp, f, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("[free] could not record {}: {}", f, e.toString());
        }
    }

    /** The record, for the pre-generation's status; null when none. */
    public static JsonObject last(Path worldRoot) {
        Path f = worldRoot.resolve("wishes").resolve(FILE);
        try {
            return Files.isRegularFile(f)
                    ? JsonParser.parseString(Files.readString(f, StandardCharsets.UTF_8)).getAsJsonObject() : null;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
