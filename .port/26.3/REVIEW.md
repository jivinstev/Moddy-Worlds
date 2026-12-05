# Review: Minecraft 26.3 (version branch neoforge-26.3)

An independent review by a FRESH agent that was given only this version's changes: every file that differs
from the parent branch (neoforge-26.2) at their merge-base (`git diff <merge-base>..neoforge-26.3`), read against the parent's
file, its STUBS.json and .port/26.3/renames.tsv. One row per STUBS.json entry, per `changed` file, per
resource group (`resources`: a directory with the digest of its changed files -- an edit makes it a new
row) and for renames.tsv (`renames`, with its digest); the files the rename rows alone made, the build
settings tools/fork-branches.py derives and added helper classes need no row; a file deleted here is a `deleted`
row unless drops.txt or a mixin_remove key accounts for it. Verdict `ok` (the change keeps
the behaviour, or the difference is right and the note says why) or `not-ok`. A hook item of the behaviour
inventory is accounted for only by a row whose note names its id, or by an `item` row for the id; a
reviewer may add `missing` (a file that should exist) and `shared` (a shared helper) rows. `reviewer` names
the reviewing agent, distinct from the fixer; `commit` is the commit reviewed (`git rev-parse --short HEAD`).
tools/fork-port.py adds a `?` row for every item it finds unreviewed; it never changes a verdict.

- reviewer: fresh agent session_01Cvm3m5znDbzA2cZywmhugK (round subagent Moddy-Worlds@26.3_review), not the fixer
- date: 2026-12-05
- commit: 0ae32e0

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | core-pins.py --write form from .port/26.3/branch.properties: tag moddingfromamod-1.0.23-mc26.3, asset 1.0.23%2Bmc26.3.jar, sha256 9b0840f4... equal to the branch's port_jar pin; `core-pins.py --check` passes. Only the version pin differs from the parent's file. |
| changed | arena/gradle.properties | ok | Only minecraft_version 26.3, range [26.3,26.3.1), neo_version 26.3.0.117 (= branch.properties) and level_pack_format 121.0, which matches the bundled compiler's 26.3 data-pack format (McTarget {26,3} -> 121.0 in the core's 1.0.23-mc26.3). Nothing else touched. |
| changed | isle/core.lock | ok | Same generated branch pin as arena (1.0.23-mc26.3, same sha256). Isle is off at 26.3 (mods-off.txt, KI-26.3-1) and has no Port CI workflow; the lock follows the branch pin through core-pins.py's new mods-off path so builds, fetch-core.sh and play.sh agree; `--check` passes. |
| changed | isle/gradle.properties | ok | Same version bump as arena (26.3, 26.3.0.117, pack format 121.0); keeping the world on 26.3 is what makes core-pins.py and ci.yml read .port/26.3/mods-off.txt for it while it is off. |
| changed | tools/core-pins.py | ok | Adds mod_off(): a world listed in .port/<own mc>/mods-off.txt with no Port CI workflow takes the branch pin for its core.lock; a world with no workflow that is not off is still refused. Parsing ignores comment lines; self-test extended for both cases and passes (`--self-test`, `--check` run here). Note: a general tool change carried on this version branch only (main, neoforge-1.21.8 and neoforge-26.2 lack it); harmless where no world is off, but it diverges from main until upstreamed. |
