package com.moddingfromamod.levels.arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.moddingfromamod.levels.arena.ArenaPlace.Box;
import com.moddingfromamod.levels.arena.ArenaPlace.Fill;
import com.moddingfromamod.levels.arena.ArenaPlace.Kind;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The arena's place: its sizes, its boxes, where a player arrives and where a wish may land. */
class ArenaPlaceTest {

    private static final ArenaPlace P = ArenaPlace.DEFAULT;

    /** The block each position ends up as, after every fill in order (later fills win). */
    private static Map<List<Integer>, Kind> built(ArenaPlace place) {
        Map<List<Integer>, Kind> out = new HashMap<>();
        for (Fill f : place.fills()) {
            Box b = f.box();
            for (int x = b.x0(); x <= b.x1(); x++) {
                for (int y = b.y0(); y <= b.y1(); y++) {
                    for (int z = b.z0(); z <= b.z1(); z++) {
                        out.put(List.of(x, y, z), f.kind());
                    }
                }
            }
        }
        out.values().removeIf(k -> k == Kind.AIR);
        return out;
    }

    private static boolean solid(Map<List<Integer>, Kind> m, int x, int y, int z) {
        Kind k = m.get(List.of(x, y, z));
        return k != null && k != Kind.GATE;
    }

    @Test
    void theDefaultIsAThirtyOneArenaAndANinePrepRoom() {
        assertEquals(new Box(-15, 64, -15, 15, 67, 15), P.arenaInside());
        assertEquals(new Box(-4, 64, 17, 4, 67, 25), P.prepInside());
        assertEquals(16, P.sharedWallZ());
        assertEquals(31 * 31, (P.arenaInside().x1() - P.arenaInside().x0() + 1)
                * (P.arenaInside().z1() - P.arenaInside().z0() + 1));
    }

    @Test
    void aPlayerArrivesInTheMiddleOfThePrepRoomOnItsFloor() {
        int[] a = P.arrival();
        assertTrue(P.prepInside().contains(a[0], a[1], a[2]));
        assertFalse(P.arenaInside().contains(a[0], a[1], a[2]));
        assertEquals(List.of(0, 64, 21), List.of(a[0], a[1], a[2]));
        Map<List<Integer>, Kind> m = built(P);
        assertEquals(Kind.PREP_FLOOR, m.get(List.of(a[0], a[1] - 1, a[2])), "he stands on the floor");
        assertNull(m.get(List.of(a[0], a[1], a[2])));
        assertNull(m.get(List.of(a[0], a[1] + 1, a[2])));
    }

    @Test
    void everyFloorColumnInsideBothRoomsIsFloored() {
        Map<List<Integer>, Kind> m = built(P);
        for (Box b : List.of(P.arenaInside(), P.prepInside())) {
            for (int x = b.x0(); x <= b.x1(); x++) {
                for (int z = b.z0(); z <= b.z1(); z++) {
                    assertNotNull(m.get(List.of(x, b.y0() - 1, z)), "no hole to the void at " + x + "," + z);
                    Kind k = m.get(List.of(x, b.y0(), z));
                    assertTrue(k == null || k == Kind.SELECT_BUTTON, "the inside is clear at " + x + "," + z
                            + " (but for the control panel's lowest buttons, on the wall)");
                }
            }
        }
    }

    @Test
    void theArenaIsClosedAllRoundExceptByTheGate() {
        Map<List<Integer>, Kind> m = built(P);
        Box a = P.arenaInside();
        for (int y = a.y0(); y <= a.y1(); y++) {
            for (int i = a.x0(); i <= a.x1(); i++) {
                assertTrue(solid(m, i, y, a.z0() - 1), "north wall " + i + "," + y);
                assertTrue(solid(m, a.x0() - 1, y, i), "west wall " + i + "," + y);
                assertTrue(solid(m, a.x1() + 1, y, i), "east wall " + i + "," + y);
                boolean gateColumn = i == 0 && y <= a.y0() + 1;
                assertEquals(!gateColumn, solid(m, i, y, a.z1() + 1), "south wall " + i + "," + y);
            }
        }
        int[] g = P.gate();
        assertEquals(Kind.GATE, m.get(List.of(g[0], g[1], g[2])));
        assertEquals(Kind.ARENA_RIM, m.get(List.of(a.x0(), a.y1() + 1, 0)), "the rim overhangs inward");
    }

    @Test
    void thePrepRoomIsClosedRoofedAndLit() {
        Map<List<Integer>, Kind> m = built(P);
        Box p = P.prepInside();
        for (int y = p.y0(); y <= p.y1(); y++) {
            for (int z = p.z0(); z <= p.z1(); z++) {
                assertTrue(solid(m, p.x0() - 1, y, z));
                assertTrue(solid(m, p.x1() + 1, y, z));
            }
            for (int x = p.x0(); x <= p.x1(); x++) {
                assertTrue(solid(m, x, y, p.z1() + 1));
                assertTrue(m.containsKey(List.of(x, y, p.z0() - 1)) || (x == 0 && y <= p.y0() + 1));
            }
        }
        for (int x = p.x0(); x <= p.x1(); x++) {
            for (int z = p.z0(); z <= p.z1(); z++) {
                assertEquals(Kind.PREP_ROOF, m.get(List.of(x, p.y1() + 1, z)));
            }
        }
        long lights = m.values().stream().filter(k -> k == Kind.PREP_LIGHT).count();
        assertEquals(4, lights);
        assertEquals(Kind.PANEL_BOARD, m.get(List.of(-3, 64, 16)), "the control panel's board, where the window was");
    }

    @Test
    void aWishLandsInsideTheRoomHeStandsIn() {
        double[] inArena = {0.5, 0.5};
        double[] inPrep = {0.5, 21.5};
        double[] outside = {40.5, 0.5};
        // standing in the arena: its inside, wall to wall
        assertTrue(P.inReach(inArena[0], inArena[1], 0, 0), "the arena's middle");
        assertTrue(P.inReach(inArena[0], inArena[1], 15, -15), "the arena's corner");
        assertFalse(P.inReach(inArena[0], inArena[1], 16, 0), "the wall");
        assertFalse(P.inReach(inArena[0], inArena[1], 0, 16), "the gate's wall");
        assertFalse(P.inReach(inArena[0], inArena[1], 0, 21), "the prep room, from the arena");
        assertFalse(P.inReach(inArena[0], inArena[1], 40, 0), "beyond the wall");
        // standing in the prep room: its inside, and the arena straight ahead of it through the gate
        assertTrue(P.inReach(inPrep[0], inPrep[1], 0, 21), "the prep room's middle");
        assertTrue(P.inReach(inPrep[0], inPrep[1], -4, 17), "the prep room's corner by the gate");
        assertTrue(P.inReach(inPrep[0], inPrep[1], 4, 25), "the prep room's far corner");
        assertFalse(P.inReach(inPrep[0], inPrep[1], 5, 21), "the prep room's glass wall");
        assertFalse(P.inReach(inPrep[0], inPrep[1], 0, 26), "the prep room's back wall");
        assertTrue(P.inReach(inPrep[0], inPrep[1], 0, 9), "12 blocks ahead of the middle of the prep room, in the arena");
        assertTrue(P.inReach(inPrep[0], inPrep[1], 4, -15), "the arena's far wall, in the prep room's width");
        assertFalse(P.inReach(inPrep[0], inPrep[1], 10, 0), "the arena beside that strip");
        assertFalse(P.inReach(inPrep[0], inPrep[1], 10, 21), "the open sky beside the prep room");
        assertFalse(P.inReach(inPrep[0], inPrep[1], 0, 33), "12 blocks behind him: outside");
        // standing on the prep room's glass wall counts as the prep room; the gate (the shared wall) as the arena
        assertTrue(P.inPrepRoom(5.5, 21.5) && P.inPrepRoom(-4.5, 26.5));
        assertFalse(P.inPrepRoom(0.5, 16.5), "the gate is in the arena's wall");
        assertFalse(P.inPrepRoom(0.5, 27.5), "behind the prep room");
        // standing anywhere else: the arena's inside, so nothing lands where he stands
        assertFalse(P.inReach(outside[0], outside[1], 40, 0), "outside the place, aimed at his feet");
        assertTrue(P.inReach(outside[0], outside[1], 0, 0));
        ArenaPlace.Columns area = P.area();
        assertTrue(area.contains(0, 21), "nothing reaches past the place, and the prep room is in it");
        assertTrue(area.contains(-16, -16) && area.contains(16, 26));
        assertFalse(area.contains(0, 27), "behind the prep room");
        for (ArenaPlace.Columns r : List.of(P.arenaReach(), P.prepReach())) {
            assertTrue(area.contains(r.minX(), r.minZ()) && area.contains(r.maxX(), r.maxZ()), "each reach is in the area");
        }
    }

    @Test
    void aPlaceIsBuiltOnceAndKeptWhenTheRuleChangesLater() {
        ArenaPlace.Start first = ArenaPlace.onStart(null, P);
        assertTrue(first.build());
        assertEquals(P, first.place());
        ArenaPlace.Start again = ArenaPlace.onStart(P, P);
        assertFalse(again.build(), "a restart builds nothing");
        assertEquals("", again.note());
        ArenaPlace bigger = new ArenaPlace(41, 9, 4, 64);
        ArenaPlace.Start changed = ArenaPlace.onStart(P, bigger);
        assertFalse(changed.build(), "what stands is kept");
        assertEquals(P, changed.place(), "and its reach with it");
        assertTrue(changed.note().contains("arena 41") && changed.note().contains("arena 31"), changed.note());
        assertEquals(P, ArenaPlace.onStart(null, null).place(), "no rule: the default");
    }

    @Test
    void sizesOutsideTheirRangeAreRefusedInWords() {
        assertNull(ArenaPlace.problem(31, 9, 4));
        assertNotNull(ArenaPlace.problem(30, 9, 4), "even");
        assertNotNull(ArenaPlace.problem(13, 9, 4), "too small");
        assertNotNull(ArenaPlace.problem(65, 9, 4), "too big");
        assertNotNull(ArenaPlace.problem(31, 4, 4));
        assertNotNull(ArenaPlace.problem(15, 15, 4), "the prep room is smaller than the arena");
        assertNotNull(ArenaPlace.problem(31, 9, 2));
        assertNotNull(ArenaPlace.problem(31, 9, 9));
        assertThrows(IllegalArgumentException.class, () -> new ArenaPlace(30, 9, 4, 64));
    }

    @Test
    void aRulesParamsParseOrSayWhatIsWrong() {
        assertEquals(P, ArenaPlace.parse(Map.of()).place());
        assertEquals(P, ArenaPlace.parse(null).place());
        assertEquals(new ArenaPlace(21, 7, 5, 64),
                ArenaPlace.parse(Map.of("arenaSize", 21.0, "prepSize", 7, "wallHeight", 5L)).place());
        ArenaPlace.Parsed bad = ArenaPlace.parse(Map.of("arenaSize", 20));
        assertFalse(bad.ok());
        assertTrue(bad.problem().contains("arenaSize"));
        assertFalse(ArenaPlace.parse(Map.of("arenaSize", 21.5)).ok());
        assertFalse(ArenaPlace.parse(Map.of("arenaSize", "big")).ok());
        assertTrue(ArenaPlace.parse(Map.of("size", 21)).problem().contains("unknown"));
        assertEquals(P, ArenaPlace.parse(Map.of("_note", "a note")).place(), "a note is not a param");
    }

    @Test
    void everySizeInRangeStillBuildsAClosedPlace() {
        for (int a = ArenaPlace.MIN_ARENA; a <= ArenaPlace.MAX_ARENA; a += 2) {
            for (int p = ArenaPlace.MIN_PREP; p <= ArenaPlace.MAX_PREP && p < a; p += 2) {
                ArenaPlace place = new ArenaPlace(a, p, ArenaPlace.MIN_WALL, 64);
                int[] arr = place.arrival();
                assertTrue(place.prepInside().contains(arr[0], arr[1], arr[2]));
                assertTrue(place.inPrepRoom(arr[0] + 0.5, arr[2] + 0.5), "he arrives in the prep room");
                assertTrue(place.inReach(arr[0] + 0.5, arr[2] + 0.5, arr[0], arr[2]), "and may wish there");
                assertTrue(place.inReach(arr[0] + 0.5, arr[2] + 0.5, 0, 0), "and into the arena ahead of it");
                assertFalse(place.inReach(arr[0] + 0.5, arr[2] + 0.5, place.arenaInside().x1(), 0),
                        "but not beside the prep room's width");
                assertTrue(place.area().contains(arr[0], arr[2]));
                assertTrue(place.inReach(0.5, 0.5, 0, 0));
                assertTrue(place.footprint().containsColumn(place.prepInside().x1() + 1, place.prepInside().z1() + 1));
            }
        }
    }
    @Test
    void theStartButtonIsOnTheControlPanelInThePrepRoom() {
        Map<List<Integer>, Kind> m = built(P);
        int[] b = P.startButton();
        assertEquals(List.of(3, 65, 17), List.of(b[0], b[1], b[2]));
        assertTrue(P.prepInside().contains(b[0], b[1], b[2]), "a player in the prep room reaches it");
        assertEquals(Kind.START_BUTTON, m.get(List.of(b[0], b[1], b[2])));
        assertEquals(Kind.PANEL_START, m.get(List.of(b[0], b[1], b[2] - 1)), "it is fixed to the board north of it");
        for (ArenaPlace p : List.of(new ArenaPlace(15, 5, 3, 64), new ArenaPlace(63, 15, 8, 64))) {
            int[] c = p.startButton();
            assertTrue(p.prepInside().contains(c[0], c[1], c[2]));
            assertEquals(Kind.START_BUTTON, built(p).get(List.of(c[0], c[1], c[2])));
        }
        assertEquals(List.of(List.of(2, 65, 17), List.of(2, 66, 17)),
                P.firstStartControl().stream().map(a -> List.of(a[0], a[1], a[2])).toList(),
                "where the first start button and its sign stood");
    }

    @Test
    void upgradesAreGivenOnceInOrder() {
        assertEquals(ArenaPlace.UPGRADES, ArenaPlace.pendingUpgrades(java.util.Set.of()));
        assertEquals(List.of(ArenaPlace.UPGRADE_NO_NATURAL_SPAWNS, ArenaPlace.UPGRADE_CONTROL_PANEL,
                ArenaPlace.UPGRADE_CHAMPIONS, ArenaPlace.UPGRADE_BASE, ArenaPlace.UPGRADE_LADDER_BOARD,
                ArenaPlace.UPGRADE_HAND_OVER_SPOT, ArenaPlace.UPGRADE_KEEP_INVENTORY),
                ArenaPlace.pendingUpgrades(java.util.Set.of(ArenaPlace.UPGRADE_START_CONTROL)));
        assertEquals(List.of(ArenaPlace.UPGRADE_CONTROL_PANEL, ArenaPlace.UPGRADE_CHAMPIONS,
                ArenaPlace.UPGRADE_BASE, ArenaPlace.UPGRADE_LADDER_BOARD, ArenaPlace.UPGRADE_HAND_OVER_SPOT, ArenaPlace.UPGRADE_KEEP_INVENTORY),
                ArenaPlace.pendingUpgrades(java.util.Set.of(ArenaPlace.UPGRADE_START_CONTROL,
                        ArenaPlace.UPGRADE_NO_NATURAL_SPAWNS)), "a world from before the panel gets it once");
        assertEquals(List.of(ArenaPlace.UPGRADE_CHAMPIONS, ArenaPlace.UPGRADE_BASE, ArenaPlace.UPGRADE_LADDER_BOARD,
                ArenaPlace.UPGRADE_HAND_OVER_SPOT, ArenaPlace.UPGRADE_KEEP_INVENTORY),
                ArenaPlace.pendingUpgrades(java.util.Set.of(ArenaPlace.UPGRADE_START_CONTROL,
                        ArenaPlace.UPGRADE_NO_NATURAL_SPAWNS, ArenaPlace.UPGRADE_CONTROL_PANEL)),
                "a world from before the Champions board gets it once");
        assertEquals(List.of(ArenaPlace.UPGRADE_LADDER_BOARD, ArenaPlace.UPGRADE_HAND_OVER_SPOT, ArenaPlace.UPGRADE_KEEP_INVENTORY),
                ArenaPlace.pendingUpgrades(java.util.Set.of(
                ArenaPlace.UPGRADE_START_CONTROL, ArenaPlace.UPGRADE_NO_NATURAL_SPAWNS,
                ArenaPlace.UPGRADE_CONTROL_PANEL, ArenaPlace.UPGRADE_CHAMPIONS, ArenaPlace.UPGRADE_BASE)),
                "a world from before the wish ladder board gets it once");
        assertEquals(List.of(ArenaPlace.UPGRADE_KEEP_INVENTORY), ArenaPlace.pendingUpgrades(java.util.Set.of(
                ArenaPlace.UPGRADE_START_CONTROL, ArenaPlace.UPGRADE_NO_NATURAL_SPAWNS, ArenaPlace.UPGRADE_CONTROL_PANEL,
                ArenaPlace.UPGRADE_CHAMPIONS, ArenaPlace.UPGRADE_BASE, ArenaPlace.UPGRADE_LADDER_BOARD,
                ArenaPlace.UPGRADE_HAND_OVER_SPOT)), "a world from before held wishes drop at a death gets keepInventory once");
        assertTrue(ArenaPlace.pendingUpgrades(java.util.Set.copyOf(ArenaPlace.UPGRADES)).isEmpty());
    }

    @Test
    void aMobIsKeptInsideThePlaceAndLostBelowTheBaseOrPastTheWalls() {
        assertTrue(P.keeps(0.5, 64, 0.5));
        assertTrue(P.keeps(0.5, 64, 21.5), "in the prep room, through an open gate");
        assertTrue(P.keeps(0.5, 62, 0.5), "in a hole a blast made, on the base");
        assertTrue(!P.keeps(0.5, 60.9, 0.5), "fallen below the base");
        assertTrue(!P.keeps(20.5, 64, 0.5), "past the east wall");
        assertTrue(!P.keeps(0.5, 64, -18.5), "past the north wall");
    }

    @Test
    void aResetPutsBackTheArenaAsBuiltAndLeavesThePrepRoomAlone() {
        Map<List<Integer>, Kind> m = built(P);
        ArenaPlace.Reset r = P.reset();
        Box box = P.resetBox(319);
        for (int x = box.x0(); x <= box.x1(); x++) {
            for (int z = box.z0(); z <= box.z1(); z++) {
                for (int y = box.y0(); y <= box.y1(); y++) {
                    Kind k = r.kindAt(x, y, z);
                    Kind built = m.get(List.of(x, y, z));
                    if (built == Kind.PREP_FLOOR || built == Kind.PREP_ROOF || built == Kind.PREP_LIGHT
                            || built == Kind.HAND_OVER_SPOT) {
                        assertEquals(null, k, "the prep room's block at " + x + "," + y + "," + z + " is left");
                    } else if (built != null) {
                        assertEquals(built, k, "put back as built at " + x + "," + y + "," + z);
                    } else if (y >= P.floorY()) {
                        assertEquals(Kind.AIR, k, "cleared at " + x + "," + y + "," + z);
                    }
                }
            }
        }
        assertEquals(Kind.AIR, r.kindAt(0, 300, 0), "a wished tower is cleared to the sky");
        assertEquals(Kind.ARENA_FLOOR, r.kindAt(0, 63, 0));
        assertEquals(Kind.GATE, r.kindAt(0, 64, 16));
        assertEquals(null, r.kindAt(0, 64, 21), "never inside the prep room");
        assertEquals(null, r.kindAt(3, 65, 17), "the start button is the prep room's");
        assertEquals(Kind.PANEL_START, r.kindAt(3, 65, 16), "the board is put back as built");
        assertEquals(Kind.PANEL_BOARD, r.kindAt(0, 66, 16));
        assertEquals(Kind.BASE_FILL, r.kindAt(0, 62, 0), "the base under the floor is mended too");
        assertEquals(Kind.BASE_BEDROCK, r.kindAt(0, 61, 0));
        assertEquals(null, r.kindAt(0, 60, 0), "never below the base");
    }
}
