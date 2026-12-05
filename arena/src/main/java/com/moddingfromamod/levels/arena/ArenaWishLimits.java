package com.moddingfromamod.levels.arena;

import com.moddingfromamod.world.WorldWishes;

/**
 * <b>What each creature the arena wishes is held to</b> (core #258): the one decision, in one place, so it can be
 * tested without Minecraft.
 * <ul>
 *   <li><b>A wave's monster</b> (and a champion) is held to the ladder's limits at this point of the battle: the same
 *       limits a fighter's own wishes are held to here ({@link ArenaMakes#limits}).</li>
 *   <li><b>The boss</b> is wished {@link WorldWishes.Limits#UNCAPPED} when the arena's {@code bossUncapped} setting is
 *       on (the default: boss fights are meant to be hard), else held to the ladder's limits like a wave.</li>
 * </ul>
 */
final class ArenaWishLimits {

    private ArenaWishLimits() {
    }

    /** A wave's monster or champion, at {@code cleared} waves cleared. */
    static WorldWishes.Limits wave(ArenaLadder ladder, int cleared) {
        return WorldWishes.Limits.of(ladder.limits(cleared));
    }

    /** The boss, at {@code cleared} waves cleared. */
    static WorldWishes.Limits boss(boolean bossUncapped, ArenaLadder ladder, int cleared) {
        return bossUncapped ? WorldWishes.Limits.UNCAPPED : wave(ladder, cleared);
    }
}
