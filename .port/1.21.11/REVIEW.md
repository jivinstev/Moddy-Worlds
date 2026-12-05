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

- reviewer: fresh agent session_01Cvm3m5znDbzA2cZywmhugK, not the fixer
- date: 2026-12-05
- commit: 8f26607

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | generated pin moved from the 1.0.23 mc1.21.10 core jar to the 1.0.23 mc1.21.11 release (tag, asset, sha256); same core version, this Minecraft; header names .port/1.21.11 |
| changed | arena/gradle.properties | ok | only the version keys: minecraft 1.21.11, range [1.21.11,1.21.12), NeoForge 21.11.45, level_pack_format 94.1 (1.21.11 data-pack format; shared/level.gradle writes min/max_format from the major) |
| changed | arena/playtests/14-creature-roles.playtest | ok | naturalRegeneration -> natural_health_regeneration: 1.21.11 renamed game rules to snake_case ids; same rule, same value |
| changed | isle/core.lock | ok | identical to arena/core.lock: re-pinned to the mc1.21.11 build of core 1.0.23 |
| changed | isle/datapacks.lock.json | ok | the three BPR02 SkyBlock packs moved to their 1.21.11 builds (standard_skyblock 2.1.4, sky_void_additions 1.5.1, skyblock_advancements 1.0.11) with url, sha1, bytes and format 94.1; same project, licence, copyright, folder and purpose; nothing still names the 1.21.10 zips |
| changed | isle/gradle.properties | ok | only the version keys, as arena: 1.21.11, NeoForge 21.11.45, level_pack_format 94.1 |
| changed | isle/playtests/10-ladder-crafter.playtest | ok | doDaylightCycle -> advance_time and randomTickSpeed -> random_tick_speed (both values kept): 1.21.11 snake_case game-rule ids; no camelCase rule left in any playtest |
| changed | isle/playtests/11-ladder-magician.playtest | ok | doDaylightCycle -> advance_time: the 1.21.11 id of the same rule, same value |
