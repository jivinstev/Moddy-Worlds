package com.moddingfromamod.levels.arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.moddingfromamod.wishbuilder.MakeFacts;
import com.moddingfromamod.world.WorldWishes;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * <b>What the arena holds its own creatures to</b> (core #258): a wave's monster is held to the ladder's limits at this
 * point of the battle, the same limits a fighter's wishes are held to; the boss is uncapped by default (boss fights are
 * meant to be hard) and held like a wave when {@code bossUncapped} is off.
 */
class ArenaWishLimitsTest {

    private static final ArenaLadder LADDER = ArenaLadder.DEFAULT;

    @Test
    void aWavesMonsterIsHeldToTheLaddersLimitsAtEveryPointOfTheBattle() {
        for (int cleared : new int[] {0, 1, 3, 8, 20}) {
            WorldWishes.Limits wave = ArenaWishLimits.wave(LADDER, cleared);
            assertFalse(wave.uncapped(), "a wave's monster is never uncapped, at " + cleared + " cleared");
            assertEquals(LADDER.limits(cleared), wave.ceiling(),
                    "a wave's monster is held to the ladder's limits at " + cleared + " cleared");
        }
        WorldWishes.Limits first = ArenaWishLimits.wave(LADDER, 0);
        assertTrue(first.ceiling().containsKey(MakeFacts.HEALTH_HALF_HEARTS)
                        || first.ceiling().containsKey(MakeFacts.ATTACK_DAMAGE_HALF_HEARTS)
                        || first.ceiling().containsKey(MakeFacts.BUILDER_STRENGTH_STEP),
                "at the start of a battle the ladder really limits a monster's power: " + first.ceiling());
    }

    @Test
    void theBossIsUncappedByDefaultAndAWaveIsNot() {
        assertTrue(ArenaWishedWaves.DEFAULT.bossUncapped(), "the default arena wishes its boss uncapped");
        WorldWishes.Limits boss = ArenaWishLimits.boss(ArenaWishedWaves.DEFAULT.bossUncapped(), LADDER, 0);
        WorldWishes.Limits wave = ArenaWishLimits.wave(LADDER, 0);
        assertSame(WorldWishes.Limits.UNCAPPED, boss, "the boss is held to nothing");
        assertNotEquals(boss, wave, "the boss and a wave's monster at the same point are held differently");
    }

    @Test
    void theBundledArenaWishesItsBossUncapped() throws Exception {
        JsonObject rules = JsonParser.parseString(Files.readString(
                Path.of("src/level/resources/worlds/rules/arena.rules.json"))).getAsJsonObject();
        JsonObject params = null;
        for (var r : rules.getAsJsonArray("rules")) {
            JsonObject o = r.getAsJsonObject();
            if (ArenaWishedWavesRule.KEY.equals(o.get("type").getAsString())) {
                params = o.getAsJsonObject("params");
            }
        }
        assertTrue(params != null, "the shipped rules carry no " + ArenaWishedWavesRule.KEY);
        boolean bossUncapped = ArenaWishedWaves.parse(ArenaWavesRule.plainMap(params), ArenaWishedWaves::builderBody)
                .waves().bossUncapped();
        assertTrue(bossUncapped, "the arena that ships wishes its boss uncapped");
    }

    @Test
    void withBossUncappedOffTheBossIsHeldLikeAWave() {
        for (int cleared : new int[] {0, 4, 12}) {
            assertEquals(ArenaWishLimits.wave(LADDER, cleared), ArenaWishLimits.boss(false, LADDER, cleared),
                    "bossUncapped off: the boss is held to the ladder's limits, as a wave is, at " + cleared + " cleared");
        }
    }

    @Test
    void theArenaAnswersAWorldCreatureTheSameLimitsAsAFighter() {
        ArenaMakes makes = new ArenaMakes(() -> LADDER, () -> 3, () -> true);
        assertEquals(makes.limits(UUID.randomUUID()).limits(), makes.limits(null).limits(),
                "asked with no player (a world's own creature, core #258), the arena answers its ladder's limits");
        assertFalse(makes.limits(null).limits().isEmpty(), "and they are real limits, not none");
    }
}
