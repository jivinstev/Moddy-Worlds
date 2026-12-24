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
- date: 2026-12-23
- commit: e1ee5e7

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | re-reviewed at e1ee5e7 (after the re-pin 1e3f8f2 and the hand merge e1ee5e7 of neoforge-1.21.11): keeps 26.1.2's own pin, core_tag moddingfromamod-1.0.29-mc26.1.2, asset moddingfromamod-1.0.29+mc26.1.2.jar, sha256 2c96e3f8..., which equals the release asset's digest (GitHub REST; a pre-release) and branch.properties' port_jar; the merge did not bring the parent's 1.0.29-mc1.21.11 pin in. REMERGE.json 08e44b55dc46 (the authors' 1.0.28 -> 1.0.29 re-pin on 1.21.8) is taken in substance by this version's own 1.0.29 pin; its literal 1.21.8 lines rightly are not in the file, so the entry still needs clearing (a done-list item, not this row); tools/core-pins.py --check green for both mods and both Port CI --dep-jar pins |
| changed | arena/gradle.properties | ok | only the version keys differ from the parent: minecraft 26.1.2, range [26.1.2,26.1.3), NeoForge 26.1.2.130, java 25, level_pack_format 101.1; all equal branch.properties prop.*; mod_version 0.1.13 is the parent's (the merge brought the bump) |
| changed | isle/core.lock | ok | identical to arena/core.lock (1.0.29-mc26.1.2, sha256 2c96e3f8... = the asset's digest); REMERGE.json c7a192269612 is carried in substance as for arena and still needs clearing; core-pins.py --check green. The pinned jar's WorldModule has beforeFirstPosition and its PlayerFirstPositionMixin calls WorldModuleHost.beforeFirstPosition (javap), so the isle's new IsleModule.beforeFirstPosition is reached on 26.1.2 |
| changed | isle/datapacks.lock.json | ok | unchanged since b0c4ed3 on both sides: the three BPR02 SkyBlock packs on their 26.1 builds (standard_skyblock 2.1.6, sky_void_additions 1.5.2, skyblock_advancements 1.0.12), mc 26.1-26.1.2, pack format 101.1 = level_pack_format; licence, source and purpose fields as the parent's |
| changed | isle/gradle.properties | ok | as arena: only the version keys differ from the parent (26.1.2, NeoForge 26.1.2.130, java 25, level_pack_format 101.1); mod_version 0.1.12 is the parent's |
| changed | tools/leak-rules.txt | ok | unchanged since b0c4ed3: the parent's rules plus this branch's narrow [neoforge-versions] section (exact anchored 26.x four-part NeoForge versions). The parent's leak-scan.py now also reads a four-part number after a NeoForge label as a version (#17), so the section is belt and braces, no rule weakened; leak-scan --tree: 292 files, 0 findings; licence-scan --tree: 0 findings |

Behaviour inventory (item 7): `.port/INVENTORY.json` (base 1.21.8) lists 11 event hooks: arena ArenaMod's addListener handlers onDrops, onExperience, onToss, onIncomingDamage, onChangeTarget, onRespawnPosition, and isle WishBankService's @SubscribeEvent PlayerLoggedInEvent, PlayerLoggedOutEvent, ServerStartedEvent, ServerStoppedEvent, ServerTickEvent.Post. layer-inventory check_branch at e1ee5e7: all 11 `same`, none unaccounted, no `item` row needed. It notes the authors' src/ changed since INVENTORY.json was built: main's new hooks (IsleMod's ServerStoppingEvent / ServerStoppedEvent listeners for IslandFreeDisk, IsleModule.beforeFirstPosition) are on this branch byte-identical to the parent's files (IsleMod and IsleModule do not differ from neoforge-1.21.11). The committed `.port/26.1.2/INVENTORY-CHECK.json` is still missing (a done-list item, not a reviewed row).

Outside the rows (no verdict asked): the Java diff from the parent (merge-base 0d15bf1) is only the rename rows' output, equal line counts per file (displayClientMessage(.., true) -> sendOverlayMessage, getTags -> entityTags, level.random -> getRandom(), ChunkPos.asLong -> pack, ServerBossEvent takes a UUID, LevelClaim's 26.1 saved data): behaviour kept. main's new isle classes (IslandFree, IslandFreeDisk, IslandWait changes) came in through the merges unchanged. README.md's version line names 26.1.2 / NeoForge 26.1.2.130 / Java 25.
