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

- reviewer: fresh agent session_01Cvm3m3LFuhrRQdwXHnq1iy, not the fixer
- date: 2026-12-13
- commit: 32a9333

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | not-ok | the cascade decision 1eb57aa85870 (32a9333) set it to moddingfromamod-1.0.28-mc26.1.2, asset moddingfromamod-1.0.28+mc26.1.2.jar, sha256 1c9be75b..., which equals the release asset's digest (checked over the API; the round's core, a pre-release). But it is no longer generated from its source: .port/26.1.2/branch.properties (port_jar/substitute/library), .port/26.1.2/DEPS.md and the Port CI workflows' mavenLocal pin (port-ci-arena.yml, port-ci-isle.yml) still name moddingfromamod-1.0.26-mc26.1.2 (sha256 f9a39af5...), and tools/core-pins.py --check is red ("core.lock is not .port/26.1.2/branch.properties's pin"). The decision itself expects the version's layer-deps re-pin to follow. Fix as 1.21.10/1.21.11 did: layer-deps.py resolve --port-release jivinstev/ModdyTheWishWatch@moddingfromamod-1.0.28-mc26.1.2, fork-branches.py ci --run, core-pins.py --write (--check green) |
| changed | arena/gradle.properties | ok | only the version keys differ from the parent: minecraft 26.1.2, range [26.1.2,26.1.3), NeoForge 26.1.2.130, java 25 (26.1 needs Java 25), level_pack_format 101.1 (the 26.1 BPR02 packs' format); all equal branch.properties prop.*; mod_version is the parent's (from main) |
| changed | isle/core.lock | not-ok | identical to arena/core.lock and the same finding (decision 7eb2c1a11947): 1.0.28-mc26.1.2 with the asset's correct sha256 1c9be75b..., but branch.properties, DEPS.md and the Port CI --dep-jar still pin 1.0.26-mc26.1.2 and core-pins.py --check is red; one re-pin fixes both rows |
| changed | isle/datapacks.lock.json | ok | the three BPR02 SkyBlock packs on their 26.1 builds (standard_skyblock 2.1.6, sky_void_additions 1.5.2, skyblock_advancements 1.0.12), mc 26.1-26.1.2, pack format 101.1 = level_pack_format; licence, copyright, project, source, folder and purpose unchanged from the parent; unchanged since the last review |
| changed | isle/gradle.properties | ok | only the version keys differ from the parent, as arena: 26.1.2, NeoForge 26.1.2.130, java 25, level_pack_format 101.1; mod_version is the parent's |
| changed | tools/leak-rules.txt | ok | unchanged since the last review: a [neoforge-versions] section allowing the 26.x four-part NeoForge versions by exact anchored text (the IPv4 rule misreads them); narrow, no rule weakened |

Behaviour inventory (item 7): `.port/INVENTORY.json` (base 1.21.8) now lists 11 event hooks: arena ArenaMod's addListener handlers onDrops, onExperience, onToss, onIncomingDamage, onChangeTarget, onRespawnPosition, and isle WishBankService's @SubscribeEvent PlayerLoggedInEvent, PlayerLoggedOutEvent, ServerStartedEvent, ServerStoppedEvent, ServerTickEvent.Post. layer-inventory check_branch at 32a9333 reports all 11 `same` (unchanged) and none unaccounted, so no `item` row is needed. The committed `.port/26.1.2/INVENTORY-CHECK.json` is still missing (a done-list item for the fixer, not a reviewed row).

Outside the rows (no verdict asked): the Java changes from the parent are the rename rows' output (displayClientMessage(.., true) -> sendOverlayMessage, getTags -> entityTags, level.random -> getRandom(), ChunkPos.asLong -> pack, ServerBossEvent takes a UUID, LevelClaim's 26.1 saved data): behaviour kept. README.md's version line names 26.1.2 / NeoForge 26.1.2.130 / Java 25. The playtests and ArenaWords changed since 84e3f60 came from main through the cascade and match the parent's.
