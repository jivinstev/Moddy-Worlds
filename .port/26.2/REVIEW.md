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

- reviewer: fresh re-checker agent session_01Cvm3m3LFuhrRQdwXHnq1iy (keep-current step 4), neither the reviewer nor the fixer
- date: 2026-12-13 (re-check of the rows the fix 7480bdc changed: arena/core.lock, isle/core.lock; every other row was reviewed at f26c5d7 and its file is unchanged since)
- commit: 7480bdc

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/build.gradle | ok | unchanged since the last review (1af1694): NeoGradle userdev 7.1.39 -> ModDevGradle 2.0.148, the plugin line only; required because NeoGradle cannot stage 26.2 (shared/level.gradle carries the rest) |
| changed | arena/core.lock | ok | re-checked at 7480bdc: the pin moddingfromamod-1.0.28-mc26.2, asset moddingfromamod-1.0.28+mc26.2.jar, sha256 5a6f816f... (the downloaded release asset hashes to it); its sources now agree: .port/26.2/branch.properties substitute/port_jar/port_jar_prerelease name 1.0.28-mc26.2 with the same sha256, DEPS.md likewise, and port-ci-arena.yml/port-ci-isle.yml stage 1.0.28-mc26.2 into mavenLocal pinned by that sha256. tools/core-pins.py --check green. Left for the freeze step (not this row): branch.properties' library.jivinstev/ModdyTheWishWatch line still says 1.0.26-mc26.2 |
| changed | arena/gradle.properties | ok | only the version keys differ from the parent: minecraft 26.2, range [26.2,26.2.1), neo 26.2.0.95, level_pack_format 107.1 (the 26.2 packs' format), nfrt_version 2.0.31 with a one-line why; all equal branch.properties prop.*; mod_version 0.1.12 equals the parent's (since the last review only mod_version moved, 0.1.10 -> 0.1.12, carried by the cascade) |
| changed | isle/build.gradle | ok | unchanged since the last review: the same plugin swap as arena (NeoGradle -> ModDevGradle 2.0.148), nothing else |
| changed | isle/core.lock | ok | re-checked at 7480bdc: byte-identical to arena/core.lock (1.0.28-mc26.2, sha256 5a6f816f...), and its sources (branch.properties, DEPS.md, port-ci-isle.yml --dep-jar) now name the same release and sha256; core-pins --check green for isle |
| changed | isle/datapacks.lock.json | ok | unchanged since the last review: the three BPR02 SkyBlock packs on their 26.2 builds (2.1.8, 1.6.0, 1.0.13), format 107.1, same pack ids, licence, folder and purpose; their behaviour in play is Gate C's, not yet recorded |
| changed | isle/gradle.properties | ok | only the version keys differ from the parent, as arena (26.2, 26.2.0.95, 107.1, nfrt 2.0.31); mod_version 0.1.11 equals the parent's (moved 0.1.9 -> 0.1.11 by the cascade) |
| changed | shared/level.gradle | ok | unchanged since the last review: minecraft{}/runs{} as ModDevGradle neoForge{} (same access transformer, mods{}, gameDirectory, -Plevel=on and -PmoddyProps verbatim, server --nogui, addModdingDependenciesTo(test), nfrt override documented, the removed neoforge implementation line explained in place); it reads the core version from core.lock |
| changed | tools/new-world.sh | ok | unchanged since the last review: plugin line follows the worlds' build.gradle; its template writes no nfrt_version (new worlds are made on main), not a port defect |

Behaviour inventory (item 7): `.port/INVENTORY.json` (layer-inventory.py build, base 1.21.8) now lists 11 event hooks, built from arena/src and isle/src: ArenaMod.java's addListener handlers onDrops, onExperience, onToss, onIncomingDamage, onChangeTarget, onRespawnPosition (ids `arena/main:com/moddingfromamod/levels/arena/ArenaMod.java#event:addListener handler <name>`) and WishBankService.java's @SubscribeEvent PlayerEvent.PlayerLoggedInEvent, PlayerEvent.PlayerLoggedOutEvent, ServerStartedEvent, ServerStoppedEvent, ServerTickEvent.Post (ids `isle/main:com/moddingfromamod/bank/WishBankService.java#event:@SubscribeEvent <event>`). `layer-inventory.py check --repo . --target 26.2 --no-write` at f26c5d7 reports "same 11": both files are identical to the parent (and the base), so every hook is carried unchanged at 26.2; none unaccounted. The committed `.port/26.2/INVENTORY-CHECK.json` is still missing (a done-list item for the fixer).

Outside the rows (no verdict asked): the Java changes from the parent (ArenaBattle, ArenaBuilder) are unchanged since the last review (EntityType.byString -> BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.tryParse), spawnOne's PostSpawnProcessor, Blocks.CONCRETE.<colour>()); behaviour kept. Since 1af1694 the cascade brought main's ArenaWords.java (vehicle/travels/other_dimension/go_to labels), isle.json (builder kinds moved to the rules file) and playtest edits, all identical to the parent's files and reviewed there (CHANGE-REVIEWS.md). .port/26.2/REMERGE.json is now empty (the cascade decisions 1eb57aa85870, 7eb2c1a11947 applied).
