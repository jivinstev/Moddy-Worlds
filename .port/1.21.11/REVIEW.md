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

- reviewer: fresh agent session_01G7kJSxDtxRdy2YtQEbiUHi (keep-current round 2026-12-07 review job), not the fixer
- date: 2026-12-08
- commit: 3c3f64b

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | generated pin now moddingfromamod-1.0.27-mc1.21.11 (tag, asset; sha256 4d58d0e1... equals the release asset's digest, checked via the GitHub API); header names .port/1.21.11. The authors' 1.0.23->1.0.27 bump (REMERGE 8df0a20c087b) is taken in substance: the same core version, this Minecraft's build. Its literal added lines (the mc1.21.8 jar) can never appear here, so the REMERGE entry stays open for the driver to clear (cascade --apply-decisions); the core is a pre-release (DEPS.md "Library pre-release") |
| changed | arena/gradle.properties | ok | only the version keys: minecraft 1.21.11, range [1.21.11,1.21.12), NeoForge 21.11.45, level_pack_format 94.1 (1.21.11 data-pack format; matches the isle packs' 94.1); unchanged since ef4801f |
| changed | arena/playtests/14-creature-roles.playtest | ok | no longer differs from 1.21.10: main replaced the `gamerule naturalRegeneration false` line (this version's snake_case rename) with a hunger effect, merged up; nothing version-specific left; no camelCase game-rule id in any arena or isle playtest (grep) |
| changed | isle/core.lock | ok | identical to arena/core.lock: 1.0.27 mc1.21.11 pin, sha256 verified against the release asset; REMERGE 320bb72b14c4 taken in substance, entry open for the driver |
| changed | isle/datapacks.lock.json | ok | the three SkyVoid packs on their 1.21.11 builds (standard_skyblock 2.1.4, additions 1.5.1, advancements 1.0.11) with url, sha1, bytes and format 94.1; same projects and purpose; unchanged since ef4801f |
| changed | isle/gradle.properties | ok | only the version keys, as arena: 1.21.11, NeoForge 21.11.45, level_pack_format 94.1 |
| changed | isle/playtests/10-ladder-crafter.playtest | ok | doDaylightCycle -> advance_time and randomTickSpeed -> random_tick_speed (values kept): 1.21.11 snake_case game-rule ids; unchanged since ef4801f |
| changed | isle/playtests/11-ladder-magician.playtest | ok | no longer on the branch: main replaced it with 11-magician-on-the-isle.playtest (merged up); nothing of this version left to review here |
| missing | isle/playtests/11-magician-on-the-isle.playtest (1.21.11 spelling) | ok | present: see its changed row |
| changed | isle/playtests/11-magician-on-the-isle.playtest | ok | the one version-own change is line 25 `gamerule doDaylightCycle false` -> `gamerule advance_time false` (same rule, same value); main's later edits to the file merged in without touching it |
| shared | Java sources (arena, isle, shared) | ok | every difference from 1.21.10 at the merge-base is rename-row output (Identifier, arrow package, gamerules package/keys, LevelBasedPermissionSet/Permissions, dimension().identifier()); ArenaBattle's notify sound sends the same ClientboundSoundPacket to the one player, with a one-line why. main's new ArenaWords tag names merged in unchanged and need no 1.21.11 spelling; no 1.21.10 spelling (ResourceLocation, RULE_*, hasPermissions, withPermission(int), dimension().location()) left in arena/isle/shared sources |
| resources | isle/src/level/resources/worlds | ok | isle.json differs only by main's change (Builder kinds list and ruleScope removed, notes reworded), merged up identical to 1.21.10's file; no version-specific id in it |
| item | behaviour inventory | ok | .port/INVENTORY.json lists no hook items (all counts 0; worlds carry no mixins/injections), so nothing to account for; .port/1.21.11/INVENTORY-CHECK.json is still not committed (check-done names it) |
