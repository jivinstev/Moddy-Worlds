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

- reviewer: fresh agent session_01Cvm3m3LFuhrRQdwXHnq1iy (round subagent Moddy-Worlds@26.3_review), not the fixer
- date: 2026-12-13 (full review at af292af; the two core.lock rows re-checked at c832628 by a fresh re-checker, round subagent Moddy-Worlds@26.3_recheck)
- commit: c832628

| kind | file | verdict | note |
|---|---|---|---|
| changed | arena/core.lock | ok | Re-checked at c832628 (fresh re-checker, round subagent Moddy-Worlds@26.3_recheck) after the re-pin c832628: the lock (tag moddingfromamod-1.0.28-mc26.3, asset 1.0.28+mc26.3.jar, sha256 750ac1b2..., equal to the release asset digest by gh api; prerelease=true) now matches its sources: .port/26.3/branch.properties substitute/port_jar/port_jar_prerelease, DEPS.md and port-ci-arena.yml's mavenLocal dep-jar step all name 1.0.28-mc26.3 with that sha256. `python3 tools/core-pins.py --check` exits 0 for arena and isle; `--self-test` passes. The library.jivinstev/ModdyTheWishWatch line still reads 1.0.26-mc26.3: a freeze-step record, not read by core-pins.py, left for that step. |
| changed | arena/gradle.properties | ok | Against the parent only minecraft_version 26.3, range [26.3,26.3.1), neo_version 26.3.0.117 (= branch.properties prop.* keys) and level_pack_format 121.0 (the bundled compiler's 26.3 data-pack format). Since the last review only mod_version moved (0.1.10 -> 0.1.12), to the parent's value by the cascade merge. core_version_range [1.0.12,) admits 1.0.28. |
| changed | isle/core.lock | ok | Re-checked at c832628: same lock as arena (1.0.28-mc26.3, sha256 750ac1b2..., release digest verified); isle is off at 26.3 (mods-off.txt, KI-26.3-1) and takes the branch pin through core-pins.py's mods-off path, which now names 1.0.28-mc26.3; `core-pins.py --check` green for isle. |
| changed | isle/gradle.properties | ok | Same version bump as arena (26.3, 26.3.0.117, pack format 121.0); since the last review only mod_version moved (0.1.9 -> 0.1.11), the parent's value. Keeping minecraft_version at 26.3 is what makes core-pins.py, ci.yml and release.yml read .port/26.3/mods-off.txt while isle is off. |
| changed | tools/core-pins.py | ok | Unchanged since the last review (2821d85): the mod_off() addition (a world in .port/<mc>/mods-off.txt with no Port CI workflow takes the branch pin) with its self-test cases; `--self-test` passes. Its `--check` is red only for the stale-sources reason above, which is the tool working. Still a general tool change carried on this version branch only; harmless where no world is off. |

Behaviour inventory account (done item 7): .port/INVENTORY.json (base 1.21.8) now holds 11 event-hook items: ArenaMod's 6 addListener handlers (onDrops, onExperience, onToss, onIncomingDamage, onChangeTarget, onRespawnPosition) and WishBankService's 5 @SubscribeEvent (PlayerLoggedInEvent, PlayerLoggedOutEvent, ServerStartedEvent, ServerStoppedEvent, ServerTickEvent.Post). `layer-inventory.py check --target 26.3 --no-write` says "same 11", 0 unaccounted: neither file differs from the parent here, so every hook is carried as is and no `item` row is needed. The committed .port/26.3/INVENTORY-CHECK.json is still missing (a separate done reason, for the fixer).

Since 2821d85 the cascade merge also brought ArenaWords.java, isle.json, playtests, ArenaRoleKeeper.java, IslandPlacer.java and IslandService.java; each equals the parent's file or is a shared-renames row's mechanical change, so no row (CHANGE-REVIEWS.md covers the authors' changes). REMERGE.json is empty.
