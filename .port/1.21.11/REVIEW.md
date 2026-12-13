# Review: Minecraft 1.21.11 (version branch neoforge-1.21.11)

An independent review by a FRESH agent that was given only this version's changes: every file that differs
from the parent branch (neoforge-1.21.10) at their merge-base (`git diff <merge-base>..neoforge-1.21.11`), read against the parent's
file, its STUBS.json and .port/1.21.11/renames.tsv. One row per STUBS.json entry, per `changed` file, per
resource group (`resources`: a directory with the digest of its changed files -- an edit makes it a new
row) and for renames.tsv (`renames`, with its digest); the files the rename rows alone made, the build
settings tools/fork-branches.py derives and added helper classes need no row; a file deleted here is a `deleted`
row unless drops.txt or a mixin_remove key accounts for it. Verdict `ok` (the change keeps
the behaviour, or the difference is right and the note says why) or `not-ok`. A hook item of the behaviour
inventory is accounted for only by a row whose note names its id, or by an `item` row for the id; a
reviewer may add `missing` (a file that should exist) and `shared` (a shared helper) rows. `reviewer` names
the reviewing agent, distinct from the fixer; `commit` is the commit reviewed (`git rev-parse --short HEAD`).
tools/fork-port.py adds a `?` row for every item it finds unreviewed; it never changes a verdict.

- reviewer: fresh agent (keep-current round 2026-12-13 review job, Moddy-Worlds@1.21.11_review), not the fixer
- date: 2026-12-13
- commit: 21318c2

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | not-ok | still pins moddingfromamod-1.0.27-mc1.21.11 (sha256 4d58d0e1...), from .port/1.21.11/branch.properties (substitute, port_jar, library rows). This round's core release is moddingfromamod-1.0.28-mc1.21.11 (pre-release, asset moddingfromamod-1.0.28+mc1.21.11.jar, digest 5707434a..., checked via the GitHub API), and the parent 1.21.10 already pins 1.0.28-mc1.21.10. The authors' 1.0.23->1.0.28 bump (REMERGE 1eb57aa85870) is therefore NOT taken in substance any more: one core version behind. Fix: re-pin branch.properties to 1.0.28-mc1.21.11, rewrite with tools/core-pins.py --write, refresh DEPS.md, then clear the REMERGE entry |
| changed | isle/core.lock | not-ok | identical to arena/core.lock: 1.0.27-mc1.21.11 where the round's core is 1.0.28-mc1.21.11; REMERGE 7eb2c1a11947 not taken in substance; same fix |
| changed | arena/gradle.properties | ok | only the version keys: minecraft 1.21.11, range [1.21.11,1.21.12), NeoForge 21.11.45, level_pack_format 94.1 (1.21.11 data-pack format, matching the isle packs' 94.1); main's later edits merged in untouched |
| changed | isle/gradle.properties | ok | only the version keys, as arena |
| changed | isle/datapacks.lock.json | ok | the three SkyVoid packs on their 1.21.11 builds (standard_skyblock 2.1.4 etc.) with url, sha1, bytes and format 94.1; same projects and purpose; unchanged since the last review |
| changed | isle/playtests/10-ladder-crafter.playtest | ok | doDaylightCycle -> advance_time, randomTickSpeed -> random_tick_speed (values kept): 1.21.11 snake_case game-rule ids; otherwise identical to 1.21.10's file |
| changed | isle/playtests/11-magician-on-the-isle.playtest | ok | the one version-own change, line 25 `gamerule doDaylightCycle false` -> `gamerule advance_time false`; otherwise identical to 1.21.10's |
| changed | arena, isle and root playtests merged from main since 3c3f64b (arena 5, 6, 14, 18, 23; isle 12-saved-from-a-death-loop; playtests/4-respawn-in-battle) | ok | identical to 1.21.10's files (no diff at the merge-base); a grep of every playtest finds no camelCase game-rule id left (only advance_time, random_tick_speed) |
| shared | Java sources (arena, isle, shared) | ok | every difference from 1.21.10 is rename-row output (Identifier, arrow package, gamerules package and keys SPAWN_MOBS/KEEP_INVENTORY, LevelBasedPermissionSet.OWNER, Permissions.COMMANDS_GAMEMASTER, dimension().identifier()); ArenaBattle's notify sound sends the same ClientboundSoundPacket to the one player, with a one-line why. No 1.21.10 spelling (ResourceLocation, RULE_*, hasPermissions, withPermission(int), dimension().location()) left |
| resources | isle/src/level/resources/worlds | ok | no difference from 1.21.10 at the merge-base; no version-specific id in it |
| item | behaviour inventory | ok | .port/INVENTORY.json now lists 11 event hooks, all unchanged here: ArenaMod.java (not changed vs 1.21.10) still registers arena/main:...ArenaMod.java#event:addListener handler onDrops, onExperience, onToss, onIncomingDamage, onChangeTarget, onRespawnPosition (their ArenaModule/ArenaSites bodies changed by rename rows only); isle/main:...WishBankService.java#event:@SubscribeEvent PlayerEvent.PlayerLoggedInEvent, PlayerEvent.PlayerLoggedOutEvent, ServerStartedEvent, ServerStoppedEvent, ServerTickEvent.Post are in a file unchanged vs 1.21.10 (whose INVENTORY-CHECK has all 11 `same`). .port/1.21.11/INVENTORY-CHECK.json is still not committed (check-done names it) |
