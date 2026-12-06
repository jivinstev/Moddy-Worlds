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

- reviewer: fresh agent session_01Cvm3m4KS56N1qWAJ4Yvbw7 (claude-opus-5-5, job Moddy-Worlds@1.21.10_review of the 2026-12-05 round), not the fixer
- date: 2026-12-06
- commit: 30c395a
- re-check: 005abd3 (2026-12-06), the one row the fixes changed (.port/INVENTORY.json); every other row unchanged since 30c395a
- previous review: 21ebeb9 (2026-12-05, with its re-check of fix 21ebeb9); this review re-reads every row against 30c395a

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | re-reviewed at 30c395a: core-pins.py --write's generated form from .port/1.21.10/branch.properties: moddingfromamod-1.0.26-mc1.21.10, asset now the asset's own name moddingfromamod-1.0.26+mc1.21.10.jar (the %2B URL form decoded by the core-pins.py fix), sha256 1a6330a7… as port_jar and DEPS.md; `core-pins.py --check` passes; `+` is the spelling 1.21.8's lock already feeds level.gradle, fetch-core.sh, check-level-jar.py and play.sh. The authors' 1.0.23->1.0.26-mc1.21.8 re-pin (REMERGE c21db2721da8) is taken in intent by this version's own 1.0.26-mc1.21.10 pin; its added lines are 1.21.8's and must not be applied here, so that entry needs clearing explicitly, not applying |
| changed | arena/gradle.properties | ok | minecraft 1.21.10, range [1.21.10,1.21.11), neo 21.10.64 as branch.properties; level_pack_format=88 is 1.21.10's data-pack format (88.0), read by shared/level.gradle for the level marker; at 30c395a only mod_version moved since 21ebeb9 (0.1.10 / 0.1.9, the parent's own bump merged from main) |
| changed | isle/core.lock | ok | byte-identical to arena/core.lock (same 1.0.26-mc1.21.10 pin, `+` asset, sha256); the same REMERGE note: entry 83a91ddff2ac is taken in intent and needs clearing explicitly |
| changed | isle/datapacks.lock.json | ok | the three SkyBlock Collection packs moved to their 1.21.9-1.21.10 builds (2.1.3, 1.4.3, 1.0.10; format 88, sha1s match the cached zips, LICENSE text unchanged MIT, every skyvoid_* id the isle code names incl. skyvoid_worldgen:v2.0/load still exists); re-check at 21ebeb9: isle/THIRD_PARTY_NOTICES.txt now names the same three versions this file pins; unchanged between 21ebeb9 and 30c395a |
| changed | isle/gradle.properties | ok | same version lines as arena/gradle.properties, level_pack_format=88; at 30c395a only mod_version moved since 21ebeb9 (0.1.10 / 0.1.9, the parent's own bump merged from main) |
| changed | shared/level.gradle | ok | level marker pack.mcmeta: pack_format for <=81 (1.21.8 unchanged by default 81), min_format/max_format for 82+ as 1.21.9+ expects (built marker reads min/max 88, matching the bundled packs); level_pack_format is a task input so a change rebuilds it; the mavenLocal pick prefers the candidate whose SHA-256 is core.lock's, falling back as before, override path unchanged; unchanged between 21ebeb9 and 30c395a |
| missing | .port/INVENTORY.json | not-ok | re-checked at 005abd3 (fresh re-checker, job Moddy-Worlds@1.21.10_recheck, not the reviewer or the fixer): the fix committed .port/INVENTORY.json and INVENTORY-CHECK.json, but both are empty (0 items, 0 accounted): tools/layer-inventory.py build/check scan only a root src/<set>/java (layer-inventory.py `src = repo / "src"`, `rev-parse HEAD:src`), and this repository keeps its sources per world (arena/src, isle/src, shared/src), so the hooks it does have -- ArenaMod's NeoForge.EVENT_BUS.addListener registrations (onDrops, onExperience, onToss, onIncomingDamage, onChangeTarget, onRespawnPosition, ...), isle WishBankService's @EventBusSubscriber with five @SubscribeEvent handlers, shared LevelWorldType's ScreenEvent.Init.Post and LevelPacks' AddPackFindersEvent listener -- are in no inventory and accounted by no row. The account stays vacuous until the tool scans per-world source roots (or the items are listed by hand); the 1.21.10 Java changes still read as faithful API moves. Graded S4 (functional, invisible to players) |
| changed | isle/THIRD_PARTY_NOTICES.txt | ok | fix 21ebeb9: only the three version numbers change, to 2.1.3 / 1.4.3 / 1.0.10, exactly datapacks.lock.json's versions; the MIT text it carries is byte-identical to the LICENSE inside each of the three pinned zips (sha1s re-checked against the lock); titles, URLs and attribution unchanged; shared/level.gradle copies it into the jar as before; unchanged between 21ebeb9 and 30c395a |
| changed | tools/core-pins.py | ok | branch_pin() URL-decodes the asset from port_jar (layer-deps.py writes `+` as %2B) so --check accepts the workflows' `+` pin and --write no longer puts the encoded name in core.lock; self-test case added and `--self-test` passes. Behaviour right, but the change is not on main or neoforge-1.21.8 (same patch-id only on neoforge-26.1.2, 1d7f946): it should land on main and cascade so the branches do not diverge |
