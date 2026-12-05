# Review: Minecraft 1.21.10 (version branch neoforge-1.21.10)

An independent review by a FRESH agent that was given only this version's changes: every file that differs
from the parent branch (neoforge-1.21.8) at their merge-base (`git diff <merge-base>..neoforge-1.21.10`), read against the parent's
file, its STUBS.json and .port/1.21.10/renames.tsv. One row per STUBS.json entry, per `changed` file, per
resource group (`resources`: a directory with the digest of its changed files -- an edit makes it a new
row) and for renames.tsv (`renames`, with its digest); the files the rename rows alone made, the build
settings tools/fork-branches.py derives and added helper classes need no row; a file deleted here is a `deleted`
row unless drops.txt or a mixin_remove key accounts for it. Verdict `ok` (the change keeps
the behaviour, or the difference is right and the note says why) or `not-ok`. A hook item of the behaviour
inventory is accounted for only by a row whose note names its id, or by an `item` row for the id; a
reviewer may add `missing` (a file that should exist) and `shared` (a shared helper) rows. `reviewer` names
the reviewing agent, distinct from the fixer; `commit` is the commit reviewed (`git rev-parse --short HEAD`).
tools/fork-port.py adds a `?` row for every item it finds unreviewed; it never changes a verdict.

- reviewer: claude-opus-5-5, fresh reviewer of the keep-current round (job Moddy-Worlds@1.21.10_review; not the fixer)
- date: 2026-12-05
- commit: 21ebeb9
- re-check: claude-opus-5-5, fresh re-checker of the keep-current round (job Moddy-Worlds@1.21.10_recheck; neither the reviewer nor the fixer), 2026-12-05: re-checked only the rows fix 21ebeb9 changed (isle/THIRD_PARTY_NOTICES.txt, and the isle/datapacks.lock.json row whose not-ok it answers)

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | core-pins.py --write's generated form from branch.properties: moddingfromamod-1.0.23-mc1.21.10, sha256 8c8a4d73… as DEPS.md and port_jar; asset spelled %2B (URL form), used consistently as URL and .core file name by level.gradle, fetch-core.sh, check-level-jar.py and play.sh (decision aad46a72a191) |
| changed | arena/gradle.properties | ok | minecraft 1.21.10, range [1.21.10,1.21.11), neo 21.10.64 as branch.properties; level_pack_format=88 is 1.21.10's data-pack format (88.0), read by shared/level.gradle for the level marker |
| changed | isle/core.lock | ok | identical to arena/core.lock: the same 1.21.10 core pre-release pin and sha256 (decision 63b390ed5230) |
| changed | isle/datapacks.lock.json | ok | the three SkyBlock Collection packs moved to their 1.21.9-1.21.10 builds (2.1.3, 1.4.3, 1.0.10; format 88, sha1s match the cached zips, LICENSE text unchanged MIT, every skyvoid_* id the isle code names incl. skyvoid_worldgen:v2.0/load still exists); re-check at 21ebeb9: isle/THIRD_PARTY_NOTICES.txt now names the same three versions this file pins
| changed | isle/gradle.properties | ok | same version lines as arena/gradle.properties, level_pack_format=88 |
| changed | shared/level.gradle | ok | level marker pack.mcmeta: pack_format for <=81 (1.21.8 unchanged by default 81), min_format/max_format for 82+ as 1.21.9+ expects (built marker reads min/max 88, matching the bundled packs); level_pack_format is a task input so a change rebuilds it; the mavenLocal pick prefers the candidate whose SHA-256 is core.lock's, falling back as before, override path unchanged |
| missing | .port/INVENTORY.json | not-ok | behaviour-inventory account (Done item 7): no inventory is built on this branch (tools/layer-inventory.py build), so no hook item can be accounted for; the 1.21.10 Java changes (ArenaChampionsBoard profiles, ArenaMod getDist, ArenaModule respawn data, Isle TicketType/getServer) read as faithful API moves but are unaccounted against an inventory |
| changed | isle/THIRD_PARTY_NOTICES.txt | ok | fix 21ebeb9: only the three version numbers change, to 2.1.3 / 1.4.3 / 1.0.10, exactly datapacks.lock.json's versions; the MIT text it carries is byte-identical to the LICENSE inside each of the three pinned zips (sha1s re-checked against the lock); titles, URLs and attribution unchanged; shared/level.gradle copies it into the jar as before |
