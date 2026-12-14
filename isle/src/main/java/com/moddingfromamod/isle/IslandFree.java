package com.moddingfromamod.isle;

import com.moddingfromamod.world.Region;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.IntPredicate;

/**
 * <b>Which terrain an islands world may give back to the disk</b> (pure). A rested island ({@link IslandReclaim}) or
 * an erased one (a reset: its record kept under an owner id that is nobody's, a version-5 uuid) keeps its cell
 * forever, so nobody is ever put on top of what stands there; without this its terrain also stayed on disk forever,
 * and on a world open to strangers the disk grew with every island ever made (about 23 MiB each, measured on the
 * Isle).
 *
 * <p>The unit given back is a whole REGION FILE (32 by 32 chunks): one that lies wholly inside a rested or erased
 * cell, outside every pre-generated square of an upcoming cell, outside every world region (an arena), and that
 * nobody has been in for {@link #DEFAULT_DAYS} days. "Nobody has been in" is read from the file itself: every chunk
 * either was last saved before the cutoff, or has never had a player in it ({@code InhabitedTime} 0, which is what
 * a chunk the pre-generation made for a neighbouring cell looks like). So a child who wandered across and built
 * there keeps it. With the file gone the cell is empty sky if anyone ever goes there, generated again on demand.
 */
public final class IslandFree {

    private IslandFree() {
    }

    /** The JVM property: days unvisited before a rested or erased cell is given back; 0 turns it off. */
    public static final String PROPERTY = "moddingfromamod.islands.freeAfterDays";
    /** A month with nobody there: past the 14 days a Crafter's island rests after, so a return in time finds it. */
    public static final int DEFAULT_DAYS = 30;
    /** The cells ahead whose pre-generated squares are never touched: {@link IslandPregen#MAX_CELLS}. */
    public static final int UPCOMING_KEPT = 16;

    public static int days() {
        try {
            return Math.max(0, Integer.parseInt(System.getProperty(PROPERTY, String.valueOf(DEFAULT_DAYS)).trim()));
        } catch (NumberFormatException e) {
            return DEFAULT_DAYS;
        }
    }

    /** A region file's coordinates ({@code r.<x>.<z>.mca}). */
    public record RegionFile(int x, int z) {
        public String name() {
            return "r." + x + "." + z + ".mca";
        }

        /** Its blocks. */
        public Region blocks() {
            return new Region(x * 512, x * 512 + 511, z * 512, z * 512 + 511);
        }

        /** Its chunks, as a chunk-coordinate square. */
        public Region chunks() {
            return new Region(x * 32, x * 32 + 31, z * 32, z * 32 + 31);
        }
    }

    /** An erased island's owner: a version-5 uuid (erase-player's tombstone), never a player's (4 or 3). */
    public static boolean isTombstone(UUID owner) {
        return owner != null && owner.version() == 5;
    }

    /** The region files lying WHOLLY inside a cell's blocks (a 1024-block cell on the shipped grid is exactly 2x2). */
    public static List<RegionFile> regionsInside(Region cell) {
        List<RegionFile> out = new ArrayList<>();
        int x0 = Math.floorDiv(cell.minX() + 511, 512);
        int x1 = Math.floorDiv(cell.maxX() + 1, 512) - 1;
        int z0 = Math.floorDiv(cell.minZ() + 511, 512);
        int z1 = Math.floorDiv(cell.maxZ() + 1, 512) - 1;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                out.add(new RegionFile(x, z));
            }
        }
        return out;
    }

    public static boolean overlaps(Region a, Region b) {
        return a.minX() <= b.maxX() && b.minX() <= a.maxX() && a.minZ() <= b.maxZ() && b.minZ() <= a.maxZ();
    }

    /** The square of chunks the pre-generation keeps round an upcoming cell's centre chunk. */
    public static Region pregenSquare(IslandGrid grid, int[] cell, int radiusChunks) {
        int cx = Math.floorDiv(grid.originX(cell[0]), 16);
        int cz = Math.floorDiv(grid.originZ(cell[1]), 16);
        return new Region(cx - radiusChunks, cx + radiusChunks, cz - radiusChunks, cz + radiusChunks);
    }

    /** What to do with one region file. */
    public enum Verdict { FREE, KEEP_VISITED, KEEP_UNREADABLE }

    /**
     * One region file, from its header's 1024 timestamps (seconds; 0 = no chunk there). A chunk saved at or after
     * {@code cutoffSec} keeps the file unless {@code neverVisited} says no player was ever in it. {@code neverVisited}
     * is asked only about those chunks (each answer reads a chunk), and may throw: an unreadable chunk keeps the file.
     */
    public static Verdict decide(int[] timestamps, long cutoffSec, IntPredicate neverVisited) {
        if (timestamps == null || timestamps.length != 1024) {
            return Verdict.KEEP_UNREADABLE;
        }
        for (int i = 0; i < 1024; i++) {
            int t = timestamps[i];
            if (t == 0 || (t & 0xFFFFFFFFL) < cutoffSec) {
                continue;
            }
            boolean empty;
            try {
                empty = neverVisited.test(i);
            } catch (RuntimeException e) {
                return Verdict.KEEP_UNREADABLE;
            }
            if (!empty) {
                return Verdict.KEEP_VISITED;
            }
        }
        return Verdict.FREE;
    }

    /** A region file's header: 1024 location ints then 1024 timestamp ints, big-endian. Null when too short. */
    public static int[][] header(byte[] head) {
        if (head == null || head.length < 8192) {
            return null;
        }
        var buf = java.nio.ByteBuffer.wrap(head, 0, 8192);
        int[] loc = new int[1024];
        int[] ts = new int[1024];
        for (int i = 0; i < 1024; i++) {
            loc[i] = buf.getInt();
        }
        for (int i = 0; i < 1024; i++) {
            ts[i] = buf.getInt();
        }
        return new int[][]{loc, ts};
    }
}
