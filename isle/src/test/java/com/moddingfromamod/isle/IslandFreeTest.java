package com.moddingfromamod.isle;

import com.moddingfromamod.world.Region;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.zip.DeflaterOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which terrain a rested or erased island gives back to the disk (IslandFree), and the files it really deletes. */
class IslandFreeTest {

    @TempDir
    Path world;

    private static final long DAY = 86_400L;
    private static final long NOW_MS = 1_800_000_000_000L;
    private static final long NOW = NOW_MS / 1000;

    // ── the pure decision ────────────────────────────────────────────────────────────────────────

    @Test
    void aShippedCellIsExactlyTwoByTwoRegionFiles() {
        IslandGrid g = IslandGrid.of(1024);
        List<IslandFree.RegionFile> r = IslandFree.regionsInside(g.cell(g.originX(3), g.originZ(-2)));
        assertEquals(List.of(new IslandFree.RegionFile(5, -5), new IslandFree.RegionFile(5, -4),
                new IslandFree.RegionFile(6, -5), new IslandFree.RegionFile(6, -4)), r);
        for (IslandFree.RegionFile f : r) {
            assertTrue(inside(f.blocks(), g.cell(g.originX(3), g.originZ(-2))), f.name() + " lies inside the cell");
        }
    }

    @Test
    void aRegionFileStraddlingTheCellEdgeIsNeverItsOwn() {
        // 1000 blocks apart: no region file lines up with a cell edge, so only those wholly inside count
        IslandGrid g = new IslandGrid(1000, 96, 0, 63, 0);
        Region cell = g.cell(g.originX(1), g.originZ(1));
        for (IslandFree.RegionFile f : IslandFree.regionsInside(cell)) {
            assertTrue(inside(f.blocks(), cell), f.name());
        }
    }

    @Test
    void anErasedIslandIsAVersionFiveOwner() {
        assertTrue(IslandFree.isTombstone(UUID.fromString("a7c5d1e2-3f4b-5c6d-8e9f-0a1b2c3d4e5f")));
        assertFalse(IslandFree.isTombstone(UUID.randomUUID()), "a player's id is version 4");
        assertFalse(IslandFree.isTombstone(UUID.nameUUIDFromBytes("OfflinePlayer:x".getBytes())), "offline is 3");
    }

    @Test
    void theCellsAheadKeepTheirPregeneratedSquare() {
        IslandGrid g = IslandGrid.of(1024);
        Region sq = IslandFree.pregenSquare(g, new int[]{1, 0}, 47);
        // its neighbour to the west, cell (0, 0): its eastern region files fall inside the square, its western do not
        assertTrue(IslandFree.overlaps(sq, new IslandFree.RegionFile(0, 0).chunks()));
        assertFalse(IslandFree.overlaps(sq, new IslandFree.RegionFile(-1, 0).chunks()));
    }

    @Test
    void oldChunksAreFreeAndARecentVisitedOneKeepsTheFile() {
        int[] ts = new int[1024];
        ts[0] = (int) (NOW - 60 * DAY);
        ts[5] = (int) (NOW - 40 * DAY);
        long cutoff = NOW - 30 * DAY;
        assertEquals(IslandFree.Verdict.FREE, IslandFree.decide(ts, cutoff, i -> {
            throw new AssertionError("an old chunk is never read");
        }));
        ts[7] = (int) (NOW - DAY);
        assertEquals(IslandFree.Verdict.FREE, IslandFree.decide(ts, cutoff, i -> true),
                "a recent chunk nobody was ever in (the neighbour's pre-generation) does not keep it");
        assertEquals(IslandFree.Verdict.KEEP_VISITED, IslandFree.decide(ts, cutoff, i -> false));
        assertEquals(IslandFree.Verdict.KEEP_UNREADABLE, IslandFree.decide(ts, cutoff, i -> {
            throw new IllegalStateException("unreadable");
        }));
        assertEquals(IslandFree.Verdict.KEEP_UNREADABLE, IslandFree.decide(new int[3], cutoff, i -> true));
    }

    // ── real files ───────────────────────────────────────────────────────────────────────────────

    @Test
    void theStopDeletesOnlyFilesNobodyHasBeenInAndRecordsIt() throws Exception {
        IslandFree.RegionFile old = new IslandFree.RegionFile(5, -5);
        IslandFree.RegionFile pregen = new IslandFree.RegionFile(5, -4);
        IslandFree.RegionFile visited = new IslandFree.RegionFile(6, -5);
        IslandFree.RegionFile gone = new IslandFree.RegionFile(6, -4);
        writeRegion(old, new long[][]{{0, NOW - 90 * DAY, 5000}, {33, NOW - 45 * DAY, 120}});
        writeRegion(pregen, new long[][]{{0, NOW - 90 * DAY, 9000}, {1, NOW - 2 * DAY, 0}});
        writeRegion(visited, new long[][]{{0, NOW - 90 * DAY, 9000}, {2, NOW - 2 * DAY, 640}});
        for (String dir : new String[]{"entities", "poi"}) {
            Files.createDirectories(world.resolve(dir));
            Files.write(world.resolve(dir).resolve(old.name()), new byte[100]);
            Files.write(world.resolve(dir).resolve(visited.name()), new byte[100]);
        }
        IslandFreeDisk.Plan plan = new IslandFreeDisk.Plan(world, 30, List.of(
                new IslandFreeDisk.Candidate(old, 3, -2, false),
                new IslandFreeDisk.Candidate(pregen, 3, -2, false),
                new IslandFreeDisk.Candidate(visited, 3, -2, false),
                new IslandFreeDisk.Candidate(gone, 3, -2, false)), 0, 0);
        IslandFreeDisk.Result r = IslandFreeDisk.run(plan, NOW_MS);
        assertEquals(2, r.freed());
        assertEquals(1, r.keptVisited());
        assertEquals(1, r.alreadyGone());
        assertFalse(Files.exists(world.resolve("region").resolve(old.name())));
        assertFalse(Files.exists(world.resolve("entities").resolve(old.name())));
        assertFalse(Files.exists(world.resolve("poi").resolve(old.name())));
        assertFalse(Files.exists(world.resolve("region").resolve(pregen.name())));
        assertTrue(Files.exists(world.resolve("region").resolve(visited.name())), "somebody was there two days ago");
        assertTrue(Files.exists(world.resolve("entities").resolve(visited.name())));
        var rec = IslandFreeDisk.last(world);
        assertNotNull(rec);
        assertEquals(2, rec.get("totalRegions").getAsLong());
        // a second stop finds them gone and adds nothing
        IslandFreeDisk.Result again = IslandFreeDisk.run(plan, NOW_MS + 1000);
        assertEquals(0, again.freed());
        assertEquals(2, IslandFreeDisk.last(world).get("totalRegions").getAsLong());
    }

    @Test
    void aChunkItCannotReadKeepsTheFile() throws Exception {
        IslandFree.RegionFile f = new IslandFree.RegionFile(0, 0);
        writeRegion(f, new long[][]{{4, NOW - DAY, 0}});
        Path p = world.resolve("region").resolve(f.name());
        byte[] b = Files.readAllBytes(p);
        b[8192 + 4] = 9;                                 // a compression nobody wrote
        Files.write(p, b);
        IslandFreeDisk.Result r = IslandFreeDisk.run(new IslandFreeDisk.Plan(world, 30,
                List.of(new IslandFreeDisk.Candidate(f, 0, 0, true)), 0, 0), NOW_MS);
        assertEquals(1, r.keptUnreadable());
        assertTrue(Files.exists(p));
    }

    private static boolean inside(Region a, Region b) {
        return a.minX() >= b.minX() && a.maxX() <= b.maxX() && a.minZ() >= b.minZ() && a.maxZ() <= b.maxZ();
    }

    /** A region file as Minecraft writes it: each row {index, timestamp seconds, InhabitedTime}, zlib chunks. */
    private void writeRegion(IslandFree.RegionFile f, long[][] chunks) throws Exception {
        ByteBuffer head = ByteBuffer.allocate(8192);
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        int sector = 2;
        int[] loc = new int[1024];
        int[] ts = new int[1024];
        for (long[] c : chunks) {
            CompoundTag tag = new CompoundTag();
            tag.putLong("InhabitedTime", c[2]);
            tag.putString("Status", "minecraft:full");
            ByteArrayOutputStream z = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(new DeflaterOutputStream(z))) {
                NbtIo.write(tag, out);
            }
            byte[] data = z.toByteArray();
            ByteArrayOutputStream ch = new ByteArrayOutputStream();
            DataOutputStream d = new DataOutputStream(ch);
            d.writeInt(data.length + 1);
            d.writeByte(2);
            d.write(data);
            int sectors = (ch.size() + 4095) / 4096;
            byte[] padded = new byte[sectors * 4096];
            System.arraycopy(ch.toByteArray(), 0, padded, 0, ch.size());
            body.write(padded);
            loc[(int) c[0]] = (sector << 8) | sectors;
            ts[(int) c[0]] = (int) c[1];
            sector += sectors;
        }
        for (int v : loc) {
            head.putInt(v);
        }
        for (int v : ts) {
            head.putInt(v);
        }
        Path dir = world.resolve("region");
        Files.createDirectories(dir);
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        all.write(head.array());
        all.write(body.toByteArray());
        Files.write(dir.resolve(f.name()), all.toByteArray());
    }
}
