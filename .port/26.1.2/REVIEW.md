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

- reviewer: fresh agent session_01Cvm3m4KS56N1qWAJ4Yvbw7, not the fixer
- date: 2026-12-06
- commit: 84e3f60

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | generated pin (core-pins.py from .port/26.1.2/branch.properties) moved from the 1.0.26 mc1.21.11 core jar to the 1.0.26 mc26.1.2 pre-release: tag, asset and sha256 f9a39af5... equal branch.properties port_jar and the release asset's digest (checked over the API); same core version as the parent, this Minecraft. REMERGE.json's authors' entry (1.0.23 -> 1.0.26, written as the mc1.21.8 pin) is carried in substance (1.0.26 at this version), but its literal lines are not in the file, so the done list still lists it for the fixer to clear |
| changed | arena/gradle.properties | ok | only the version keys differ from the parent: minecraft 26.1.2, range [26.1.2,26.1.3), NeoForge 26.1.2.130, java 25 (26.1 needs Java 25), level_pack_format 101.1 (the 26.1 BPR02 packs' format); all equal branch.properties prop.*; mod_version 0.1.10 is the parent's (from main) |
| changed | isle/core.lock | ok | identical to arena/core.lock: re-pinned to the mc26.1.2 build of core 1.0.26, sha256 matches the release asset; same REMERGE note as arena |
| changed | isle/datapacks.lock.json | ok | unchanged since the last review (c5063fa): the three BPR02 SkyBlock packs on their 26.1 builds (standard_skyblock 2.1.6, sky_void_additions 1.5.2, skyblock_advancements 1.0.12), mc 26.1-26.1.2, format 101.1; licence, copyright, folder and purpose unchanged |
| changed | isle/gradle.properties | ok | only the version keys differ from the parent, as arena: 26.1.2, NeoForge 26.1.2.130, java 25, level_pack_format 101.1; mod_version 0.1.9 is the parent's |
| changed | tools/leak-rules.txt | ok | unchanged since the last review: a [neoforge-versions] section allowing the 26.x four-part NeoForge versions by exact anchored text (the IPv4 rule misreads them), the same block 26.2 and 26.3 carry; narrow, no rule weakened |

Behaviour inventory (item 7): `.port/INVENTORY.json` (layer-inventory.py build, base 1.21.8) now exists and lists 0 items (no mixin, injection, event, render, registry or shader hook in the base tree), and layer-inventory check_branch at 84e3f60 reports none unaccounted, so no hook id needs a row and there is no `item` row. The committed `.port/26.1.2/INVENTORY-CHECK.json` is still missing (a done-list item for the fixer, not a reviewed row).

Outside the rows (no verdict asked): the Java changes from the parent are the rename rows' output; sampled LevelClaim (26.1 saved data keyed by an Identifier, data/<modid>/level.dat; an upgraded world still claims through its packs and is re-recorded), WishBankService (ServerBossEvent takes a UUID), IslandPregen (ChunkPos record accessors): behaviour kept.
