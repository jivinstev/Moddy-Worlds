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

- reviewer: fresh agent session_01Cvm3m4KS56N1qWAJ4Yvbw7 (keep-current round 2026-12-05 review job), not the fixer
- date: 2026-12-06
- re-checker: fresh agent (keep-current round 2026-12-05 re-check job), neither the reviewer nor the fixer; re-checked the rows changed since 53d5be2, the rest stand as reviewed there
- commit: ef4801f

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | generated pin moved from moddingfromamod-1.0.26-mc1.21.10 to moddingfromamod-1.0.26-mc1.21.11 (tag, asset, sha256 9195e08d... equals the release asset's digest); header names .port/1.21.11. The authors' 1.0.23->1.0.26 bump (REMERGE c21db2721da8) is in substance taken: same core version, this Minecraft's build; the REMERGE entry itself is still open for the driver to clear |
| changed | arena/gradle.properties | ok | only the version keys: minecraft 1.21.11, range [1.21.11,1.21.12), NeoForge 21.11.45, level_pack_format 94.1 (1.21.11 data-pack format; matches the isle packs' 94.1) |
| changed | arena/playtests/14-creature-roles.playtest | ok | naturalRegeneration -> natural_health_regeneration: 1.21.11 snake_case game-rule id; same rule, same value; no camelCase rule left in arena's playtests |
| changed | isle/core.lock | ok | identical to arena/core.lock: 1.0.26 mc1.21.11 pin, sha256 verified against the release asset; REMERGE 83a91ddff2ac taken in substance, entry open for the driver |
| changed | isle/datapacks.lock.json | ok | the three SkyVoid packs moved to their 1.21.11 builds (standard_skyblock 2.1.4, additions 1.5.1, advancements 1.0.11) with url, sha1, bytes and format 94.1; same projects and purpose; nothing still names the 1.21.9-1.21.10 zips |
| changed | isle/gradle.properties | ok | only the version keys, as arena: 1.21.11, NeoForge 21.11.45, level_pack_format 94.1 |
| changed | isle/playtests/10-ladder-crafter.playtest | ok | doDaylightCycle -> advance_time and randomTickSpeed -> random_tick_speed (values kept): 1.21.11 snake_case game-rule ids |
| changed | isle/playtests/11-ladder-magician.playtest | ok | no longer on the branch: main replaced it with 11-magician-on-the-isle.playtest (merged up through 1.21.10); nothing of this version left to review here -- see the missing row below |
| missing | isle/playtests/11-magician-on-the-isle.playtest (1.21.11 spelling) | ok | was not-ok at 53d5be2 (line 25 still ran `gamerule doDaylightCycle false`); fixed by ef4801f, re-checked: see the changed row |
| shared | Java sources (arena, isle, shared) | ok | all differences from 1.21.10 are rename-row output (Identifier, arrow package, gamerules package/keys, LevelBasedPermissionSet/Permissions, dimension().identifier()); ArenaBattle's notify sound now sends the same ClientboundSoundPacket to the one player, with a one-line why; behaviour kept |
| item | behaviour inventory | ok | .port/INVENTORY.json lists no hook items (all counts 0; worlds carry no mixins/injections), so nothing to account for; note .port/1.21.11/INVENTORY-CHECK.json is not committed yet (check-done names it) |
| changed | isle/playtests/11-magician-on-the-isle.playtest | ok | re-check of ef4801f: the one change is line 25 `gamerule doDaylightCycle false` -> `gamerule advance_time false`, the 1.21.11 id (same rule, same value, as 10-ladder-crafter has); no camelCase game-rule id left in isle or arena playtests; rest of the file identical to 1.21.10 |
