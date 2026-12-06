# Review: Minecraft 26.2 (version branch neoforge-26.2)

An independent review by a FRESH agent that was given only this version's changes: every file that differs
from the parent branch (neoforge-26.1.2) at their merge-base (`git diff <merge-base>..neoforge-26.2`), read against the parent's
file, its STUBS.json and .port/26.2/renames.tsv. One row per STUBS.json entry, per `changed` file, per
resource group (`resources`: a directory with the digest of its changed files -- an edit makes it a new
row) and for renames.tsv (`renames`, with its digest); the files the rename rows alone made, the build
settings tools/fork-branches.py derives and added helper classes need no row; a file deleted here is a `deleted`
row unless drops.txt or a mixin_remove key accounts for it. Verdict `ok` (the change keeps
the behaviour, or the difference is right and the note says why) or `not-ok`. A hook item of the behaviour
inventory is accounted for only by a row whose note names its id, or by an `item` row for the id; a
reviewer may add `missing` (a file that should exist) and `shared` (a shared helper) rows. `reviewer` names
the reviewing agent, distinct from the fixer; `commit` is the commit reviewed (`git rev-parse --short HEAD`).
tools/fork-port.py adds a `?` row for every item it finds unreviewed; it never changes a verdict.

- reviewer: fresh agent session_01Cvm3m4KS56N1qWAJ4Yvbw7, not the fixer
- date: 2026-12-06
- commit: 1af1694

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/build.gradle | ok | unchanged since the last review (96a17b2): NeoGradle userdev 7.1.39 -> ModDevGradle 2.0.148, the plugin line only; required because NeoGradle cannot stage 26.2 (shared/level.gradle carries the rest) |
| changed | arena/core.lock | ok | generated pin (core-pins.py from .port/26.2/branch.properties) moved from 1.0.23-mc26.2 to the 1.0.26 mc26.2 core pre-release, the parent's core version at this Minecraft: tag, asset and sha256 4fe3ec76... equal branch.properties port_jar and the release asset's digest (checked over the API; prerelease=true, DEPS.md says so). REMERGE.json's authors' entry (1.0.23 -> 1.0.26, written as the mc1.21.8 pin) is carried in substance, but its literal lines are not in the file, so the done list still lists it for the fixer to clear |
| changed | arena/gradle.properties | ok | only the version keys differ from the parent: minecraft 26.2, range [26.2,26.2.1), neo 26.2.0.95, level_pack_format 107.1 (the 26.2 packs' format), nfrt_version 2.0.31 with a one-line why; all equal branch.properties prop.*; mod_version 0.1.10 is the parent's (from main) |
| changed | isle/build.gradle | ok | unchanged since the last review: the same plugin swap as arena (NeoGradle -> ModDevGradle 2.0.148), nothing else |
| changed | isle/core.lock | ok | identical to arena/core.lock: re-pinned to the mc26.2 build of core 1.0.26, sha256 matches the release asset; same REMERGE note as arena |
| changed | isle/datapacks.lock.json | ok | unchanged since the last review: the three BPR02 SkyBlock packs on their 26.2 builds (2.1.8, 1.6.0, 1.0.13), format 107.1, same pack ids, licence, folder and purpose; their behaviour in play is Gate C's, not yet recorded |
| changed | isle/gradle.properties | ok | only the version keys differ from the parent, as arena (26.2, 26.2.0.95, 107.1, nfrt 2.0.31); mod_version 0.1.9 is the parent's |
| changed | shared/level.gradle | ok | unchanged since the last review: minecraft{}/runs{} as ModDevGradle neoForge{} (same access transformer, mods{}, gameDirectory, -Plevel=on and -PmoddyProps verbatim, server --nogui, addModdingDependenciesTo(test), nfrt override documented, the removed neoforge implementation line explained in place) |
| changed | tools/new-world.sh | ok | unchanged since the last review: plugin line follows the worlds' build.gradle. Its gradle.properties template writes no nfrt_version (nor level_pack_format, already so on the parent), so a world scaffolded on this branch would build with MDG's default NFRT; new worlds are made on main, so not a port defect |

Behaviour inventory (item 7): `.port/INVENTORY.json` (layer-inventory.py build, base 1.21.8) lists 0 items and layer-inventory check at 1af1694 reports none unaccounted, so no hook id needs a row. Caveat: the inventory was built from the tree `<port_taken>:src`, and this repository has no top-level `src` (the code is in arena/src, isle/src, shared/src), so its 0 is a scope gap, not proof: the base's real hooks (ArenaMod's NeoForge.EVENT_BUS listeners, WishBankService's @SubscribeEvent handlers, LevelPacks' AddPackFindersEvent, LevelWorldType's ScreenEvent.Init.Post) are not inventoried. I checked them by hand: none of those files differs from the parent, so every hook is carried unchanged at 26.2. The committed `.port/26.2/INVENTORY-CHECK.json` is still missing (a done-list item for the fixer).

Outside the rows (no verdict asked): the Java changes from the parent (ArenaBattle, ArenaBuilder) are unchanged since the last review: EntityType.byString -> BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.tryParse) (same null on unknown or malformed id, commented), spawnOne's Consumer -> PostSpawnProcessor, Blocks.*_CONCRETE -> Blocks.CONCRETE.<colour>(); behaviour kept. branch.properties' header comment and its `library.jivinstev/ModdyTheWishWatch` line still say 1.0.23-mc26.2 while the pin is 1.0.26 (stale record text, tool-derived, no effect on the build).
