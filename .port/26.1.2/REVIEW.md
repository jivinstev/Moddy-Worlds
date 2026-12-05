# Review: Minecraft 26.1.2 (version branch neoforge-26.1.2)

An independent review by a FRESH agent that was given only this version's changes: every file that differs
from the parent branch (neoforge-1.21.11) at their merge-base (`git diff <merge-base>..neoforge-26.1.2`), read against the parent's
file, its STUBS.json and .port/26.1.2/renames.tsv. One row per STUBS.json entry, per `changed` file, per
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
- commit: c5063fa

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | generated pin moved from the 1.0.23 mc1.21.11 core jar to the 1.0.23 mc26.1.2 pre-release (tag, asset, sha256 32c20a66... matches the built jar and branch.properties port_jar); same core version, this Minecraft; header names .port/26.1.2 |
| changed | arena/gradle.properties | ok | only the version keys: minecraft 26.1.2, range [26.1.2,26.1.3), NeoForge 26.1.2.130, java 25 (26.1 needs Java 25), level_pack_format 101.1 (the format the 26.1 BPR02 packs declare); all equal branch.properties prop.* |
| changed | isle/core.lock | ok | identical to arena/core.lock: re-pinned to the mc26.1.2 build of core 1.0.23 |
| changed | isle/datapacks.lock.json | ok | the three BPR02 SkyBlock packs moved to their 26.1 builds (standard_skyblock 2.1.6, sky_void_additions 1.5.2, skyblock_advancements 1.0.12), mc 26.1-26.1.2, format 101.1; sha1 and bytes checked against the downloaded zips (advancements' bytes 343558 is really unchanged) and each pack.mcmeta says min/max_format [101,1]; licence, copyright, folder and purpose unchanged |
| changed | isle/gradle.properties | ok | only the version keys, as arena: 26.1.2, NeoForge 26.1.2.130, java 25, level_pack_format 101.1 |
| changed | tools/leak-rules.txt | ok | a [neoforge-versions] section allowing the 26.x four-part NeoForge versions by exact anchored text (the IPv4 rule misreads them); the same block 26.2 and 26.3 carry, needed only on 26.x branches; narrow, no rule weakened |

Behaviour inventory (item 7): the branch has no `.port/INVENTORY.json`, so there is no hook item to account for and no `item` row; item 7 stays open until `tools/layer-inventory.py build` writes it (a done-list item, not a reviewed row).
