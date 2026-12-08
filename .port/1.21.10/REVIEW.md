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

- reviewer: fresh agent session_01G7kJSxDtxRdy2YtQEbiUHi (claude-opus-5-5, job Moddy-Worlds@1.21.10_review of the 2026-12-07 round), not the fixer
- date: 2026-12-08
- commit: a3aedeb
- previous review: 30c395a (2026-12-06, re-check 005abd3); this review re-reads every row against a3aedeb (19 files changed since)

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | re-reviewed at a3aedeb: core-pins.py --write's generated form from .port/1.21.10/branch.properties, now moddingfromamod-1.0.27-mc1.21.10, asset moddingfromamod-1.0.27+mc1.21.10.jar, sha256 ca6d40e6… = port_jar, DEPS.md and the GitHub release asset's own digest (a pre-release); `core-pins.py --check` and `--self-test` pass. The authors' 1.0.23->1.0.27-mc1.21.8 re-pin (REMERGE 8df0a20c087b) is taken in intent by this version's own 1.0.27-mc1.21.10 pin; its added lines are 1.21.8's and must not be applied here (that would pin a 1.21.8 core on 1.21.10), so the entry needs clearing explicitly, not applying |
| changed | arena/gradle.properties | ok | re-reviewed at a3aedeb: minecraft 1.21.10, range [1.21.10,1.21.11), neo 21.10.64 as branch.properties; level_pack_format=88 is 1.21.10's data-pack format, read by shared/level.gradle; since 30c395a only mod_version moved (0.1.10 -> 0.1.11, the parent's own bump merged from main, equal to neoforge-1.21.8's) |
| changed | isle/core.lock | ok | re-reviewed at a3aedeb: byte-identical to arena/core.lock (1.0.27-mc1.21.10, `+` asset, sha256 ca6d40e6… checked against the release asset); the same REMERGE note: entry 320bb72b14c4 is taken in intent and needs clearing explicitly |
| changed | isle/datapacks.lock.json | ok | the three SkyBlock Collection packs at their 1.21.9-1.21.10 builds (2.1.3, 1.4.3, 1.0.10; format 88, sha1s matched the cached zips, MIT LICENSE unchanged, every skyvoid_* id the isle code names incl. skyvoid_worldgen:v2.0/load still exists); isle/THIRD_PARTY_NOTICES.txt names the same versions; unchanged between 30c395a and a3aedeb |
| changed | isle/gradle.properties | ok | re-reviewed at a3aedeb: same version lines as arena/gradle.properties, level_pack_format=88; since 30c395a only mod_version moved (0.1.9 -> 0.1.10, the parent's own bump merged from main) |
| changed | shared/level.gradle | ok | level marker pack.mcmeta: pack_format for <=81 (1.21.8 unchanged by default 81), min_format/max_format for 82+ as 1.21.9+ expects (marker reads min/max 88, matching the bundled packs); level_pack_format is a task input; the mavenLocal pick prefers the candidate whose SHA-256 is core.lock's, override path unchanged; unchanged between 30c395a and a3aedeb |
| missing | .port/INVENTORY.json | not-ok | re-checked at a3aedeb (fresh reviewer): still vacuous -- .port/INVENTORY.json has 0 items (src_tree `<sha>:src`) and INVENTORY-CHECK.json 0 items, 0 accounted, and check-done now says the committed check differs from a fresh one. tools/layer-inventory.py scans only a root src/<set>/java, and this repository keeps its sources per world (arena/src, isle/src, shared/src), so its hooks -- ArenaMod's NeoForge.EVENT_BUS.addListener registrations (ServerTickEvent.Post, ServerStoppingEvent, drops, experience, toss, incoming damage, change target, respawn position, ...), isle WishBankService's @EventBusSubscriber handlers, IsleMod's LevelPacks.register (AddPackFindersEvent), shared LevelWorldType's ScreenEvent.Init.Post -- are in no inventory and accounted by no row. The 1.21.10 Java changes (ArenaChampionsBoard profile API, ArenaModule/IslandService respawn data, TicketType flags, NameAndId, FMLEnvironment.getDist(), p.level().getServer()) still read as faithful API moves. Graded S4 (functional, invisible to players) |
| changed | isle/THIRD_PARTY_NOTICES.txt | ok | only the three version numbers change, to 2.1.3 / 1.4.3 / 1.0.10, exactly datapacks.lock.json's; the MIT text is byte-identical to each pinned zip's LICENSE; titles, URLs and attribution unchanged; unchanged between 30c395a and a3aedeb |
| changed | tools/core-pins.py | ok | branch_pin() URL-decodes the asset from port_jar (layer-deps.py writes `+` as %2B), so --check accepts the `+` pin and --write puts the asset's own name in core.lock; self-test case added, `--self-test` passes at a3aedeb. Behaviour right, but still not on main or neoforge-1.21.8 (checked at a3aedeb): it should land on main and cascade so the branches do not diverge |
