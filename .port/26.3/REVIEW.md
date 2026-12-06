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

- reviewer: fresh agent session_01Cvm3m4KS56N1qWAJ4Yvbw7 (round subagent Moddy-Worlds@26.3_review), not the fixer
- date: 2026-12-06
- commit: 2821d85

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | Re-read at 2821d85 against neoforge-26.2 (merge-base 51d9724): the core-pins.py --write form from .port/26.3/branch.properties, tag moddingfromamod-1.0.26-mc26.3, asset 1.0.26+mc26.3.jar, sha256 e56497b5... equal to the branch's port_jar pin and to the GitHub release asset's own digest (a pre-release); `core-pins.py --check` passes. Only the version-branch pin differs from the parent's file. REMERGE.json entry c21db2721da8 (the authors' 1.21.8 re-pin 1.0.23 -> 1.0.26): its intent, the core at 1.0.26, is already here in 26.3's own spelling; its literal added lines (an mc1.21.8 asset) would be wrong on this branch, so the entry wants clearing (cascade --apply-decisions), not applying -- a records step, not a code change. |
| changed | arena/gradle.properties | ok | Only minecraft_version 26.3, range [26.3,26.3.1), neo_version 26.3.0.117 (= branch.properties prop.* keys) and level_pack_format 121.0, which matches the bundled compiler's 26.3 data-pack format (moddy-cbscript java-port-26.3 McTarget {26,3} -> {121,0}). core_version_range [1.0.12,) admits 1.0.26. Nothing else touched. |
| changed | isle/core.lock | ok | Same generated branch pin as arena (1.0.26-mc26.3, same sha256, verified against the release asset digest). Isle is off at 26.3 (.port/26.3/mods-off.txt, KI-26.3-1) and has no Port CI workflow here; the lock follows the branch pin through core-pins.py's mods-off path so the build, fetch-core.sh and play.sh agree; `--check` passes. REMERGE.json entry 83a91ddff2ac: as for arena, the authors' re-pin to 1.0.26 is already present in 26.3's spelling; clear the entry rather than apply its 1.21.8 lines. |
| changed | isle/gradle.properties | ok | Same version bump as arena (26.3, 26.3.0.117, pack format 121.0); keeping the world's minecraft_version at 26.3 is what makes core-pins.py, ci.yml and release.yml read .port/26.3/mods-off.txt for it while it is off. |
| changed | tools/core-pins.py | ok | Unchanged since the previous review's reading: adds mod_off() (a world listed in .port/<own mc>/mods-off.txt with no Port CI workflow takes the branch pin for its core.lock; a world with no workflow that is not off is still refused), same mods-off parsing as ci.yml/release.yml; self-test extended for both cases; `--self-test` and `--check` pass here. Note (not a defect): a general tool change carried on this version branch only (main, neoforge-1.21.8 and neoforge-26.2 lack it); harmless where no world is off, but it diverges from main until upstreamed. |

Behaviour inventory account (done item 7): .port/INVENTORY.json (base 1.21.8, src tree d556c68c) has 0 items (the worlds' code is under arena/ and isle/, not the root src/), and `layer-inventory.py check --target 26.3 --no-write` accounts for all of them with nothing unaccounted, so no `item` row is needed. The committed .port/26.3/INVENTORY-CHECK.json is still missing (a separate done reason, for the fixer: a run rewrites it, commit it).
