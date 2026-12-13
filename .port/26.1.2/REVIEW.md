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

- reviewer: fresh reviewer agent (keep-current round job Moddy-Worlds@26.1.2_review), neither the fixer nor an earlier reviewer
- date: 2026-12-13
- commit: b0c4ed3

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | reviewed at b0c4ed3 (after the hand merge 5c9c080 of neoforge-1.21.11 and the cascade b0c4ed3): keeps 26.1.2's own pin, core_tag moddingfromamod-1.0.28-mc26.1.2, asset moddingfromamod-1.0.28+mc26.1.2.jar, sha256 1c9be75b..., generated from .port/26.1.2/branch.properties (port_jar, substitute and library.* all name 1.0.28-mc26.1.2 now); the merge did not bring the parent's 1.21.11 pin in; tools/core-pins.py --check is green for both mods |
| changed | arena/gradle.properties | ok | only the version keys differ from the parent: minecraft 26.1.2, range [26.1.2,26.1.3), NeoForge 26.1.2.130, java 25 (26.1 needs Java 25), level_pack_format 101.1 (the 26.1 BPR02 packs' format); all equal branch.properties prop.*; mod_version is the parent's; unchanged by the merge |
| changed | isle/core.lock | ok | identical to arena/core.lock (1.0.28-mc26.1.2, sha256 1c9be75b...); the Port CI workflow's --dep-jar pin matches it and core-pins.py --check is green |
| changed | isle/datapacks.lock.json | ok | the three BPR02 SkyBlock packs on their 26.1 builds (standard_skyblock 2.1.6, sky_void_additions 1.5.2, skyblock_advancements 1.0.12), mc 26.1-26.1.2, pack format 101.1 = level_pack_format; licence, copyright, project, source, folder and purpose unchanged from the parent; untouched by the merge and the cascade |
| changed | isle/gradle.properties | ok | only the version keys differ from the parent, as arena: 26.1.2, NeoForge 26.1.2.130, java 25, level_pack_format 101.1; mod_version is the parent's |
| changed | tools/leak-rules.txt | ok | the merge kept both sides correctly: the parent's [local-paths] exemptions (except: .port/ROUND-STATE.json and .port/*/DRIFT.md, scoped to that section only) and this branch's [neoforge-versions] section allowing the 26.x four-part NeoForge versions by exact anchored text (the IPv4 rule misreads them); the diff from the parent is only that section; narrow, no rule weakened; leak-scan --tree: 288 files, 0 findings |

Behaviour inventory (item 7): `.port/INVENTORY.json` (base 1.21.8) lists 11 event hooks: arena ArenaMod's addListener handlers onDrops, onExperience, onToss, onIncomingDamage, onChangeTarget, onRespawnPosition, and isle WishBankService's @SubscribeEvent PlayerLoggedInEvent, PlayerLoggedOutEvent, ServerStartedEvent, ServerStoppedEvent, ServerTickEvent.Post. No Java file changed since the last check (386085a..b0c4ed3 touches only .port/ records, DECISIONS.md and leak-rules.txt), so layer-inventory's result stands: all 11 `same`, none unaccounted, no `item` row needed. The committed `.port/26.1.2/INVENTORY-CHECK.json` is still missing (a done-list item, not a reviewed row).

Outside the rows (no verdict asked): the Java changes from the parent are the rename rows' output (displayClientMessage(.., true) -> sendOverlayMessage, getTags -> entityTags, level.random -> getRandom(), ChunkPos.asLong -> pack, ServerBossEvent takes a UUID, LevelClaim's 26.1 saved data): behaviour kept. README.md's version line names 26.1.2 / NeoForge 26.1.2.130 / Java 25. The cascade b0c4ed3 moves only branch.properties' port_taken (7a7db25 -> cd6851f).
