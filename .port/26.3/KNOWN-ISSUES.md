# Known issues at Minecraft 26.3

## KI-26.3-1 (S2, upgrade-only, open): Scarcity Isle is OFF on 26.3 until its SkyBlock packs have official 26.3 builds

**The owner's decision (2026-12-03): we do not port the SkyBlock data packs ourselves.** The Isle stays off on
Minecraft 26.3 until the packs' own author publishes 26.3 builds on Modrinth; then the version ladder turns it back on
by itself, the way it handles any dependency that has no build for a version yet. The Arena keeps 26.3. So on this
branch the Isle is not built, gated or released:

- its Port CI workflow (`.github/workflows/port-ci-isle.yml`) is not on `neoforge-26.3`, so no push, pull request,
  tag or dependent gate runs the Isle here (every other version keeps its own);
- `.port/26.3/mods-off.txt` lists `isle` with the three packs it waits for (`until modrinth:<project>@datapack ...`):
  `ci.yml`'s world matrix leaves it out and `release.yml` refuses it, for worlds whose own `minecraft_version` is 26.3
  (a branch made from this one inherits nothing), and MMVU's tools render no Port CI workflow for it here.

The Isle's world is made by three third-party MIT data packs (BPR02's SkyVoid collection, `isle/datapacks.lock.json`).
Their upstream has no 26.3 build yet; the newest is 26.2 (format 107.1), and the Isle on this branch pins those. What
fails on 26.3:

| pack | 26.2 build | on 26.3 |
|---|---|---|
| Standard SkyBlock (void world, starter island) | 2.1.8 | its noise settings fail to load on a server: `IllegalStateException: No key material_rule` (the weekly round's dependent gate, 2026-12-03), and Gate B's `shifted_noise` and block-state `Name` errors (#57). 26.3 changed the noise-settings keys, density functions (`left`/`right` arguments), `configured_feature` (now `worldgen/feature`) and biome spawners, and the pack overrides 66 biomes |
| Sky Void Additions | 1.6.0 | registry loading errors: `No key type` in its advancement conditions, predicates and loot conditions (the 26.3 condition syntax), then its wandering-trader tags fail |
| SkyBlock Advancements (read by the Isle's challenge ladder) | 1.0.13 | registry loading errors: `minecraft:nether/find_bastion` fails to parse |

(An earlier in-client check, 2026-11-24, enabling each pack with `/datapack enable` in an existing world, saw
Standard SkyBlock load with no error: its noise settings are read only when a world is created, which that check never
did.)

The Isle jar builds and passes its unit tests here (129/0), but an Isle world on 26.3 fails its data-pack load. The
Arena does not depend on these packs and is released on 26.3. The tracking issue is #57.

**It closes automatically when upstream publishes 26.3 builds, with no in-house port.** Each week the plan re-checks the
three Modrinth projects for a release build tagged 26.3 (data-pack loader). Once all three have one, the round turns
the Isle back on at 26.3: it takes `isle` out of `.port/26.3/mods-off.txt`, re-pins those packs in
`isle/datapacks.lock.json` (url, sha1, size, file, version; the download's sha1 and each pack's MIT licence checked),
renders `.github/workflows/port-ci-isle.yml` again, and gates the Isle like any rung; it is released only if those
gates pass, and the entry is then closed. A field the tools cannot know (each pack's `packFormats`) is named for the
round's review to update. If the gates fail on the new packs, the failure is a new finding, not this entry.

## KI-26.3-2 (S2, upgrade-only, open): on 26.3, the "My wishes" button in the Make a Wish dialog opens nothing in playtests

Arena playtest 8 (`8-knocked-out-keeps-hotbar`) fails at step 2 on 26.3, the same way in three runs (2026-11-25, real
26.3 client, NeoForge 26.3.0.117, `arena-0.1.4-mc26.3` with `moddingfromamod-1.0.9-mc26.3`): the harness opens the
core's Make a Wish dialog (`MultiButtonDialogScreen`), clicks "📚 My wishes" (mouseClicked + mouseReleased), and the
"My wishes" page never opens; the server logs no dialog action. The same step passes on 1.21.8 to 26.2.

The dialog and its button belong to the core, not the Arena, so the cause is in the core's dialog on 26.3 or in the
playtest harness's dialog click on 26.3. Not yet checked by hand in a client with a person clicking.

**It closes when** the core or the harness is fixed on 26.3 and playtest 8 passes there.

## KI-26.3-3 (S4, environment, open): playtests 4 and 9 cannot pass in this test container on 26.3

On 26.3 the client's authlib logs a `[WARN] RetryableFetch Failed to connect` to `discovery.minecraftservices.com`
in the middle of a battle step. The container's network does not allow that host, and the harness counts the line as a
new error, so `4-battle-won` (step 5) and `9-control-panel` (step 4) fail in all three runs. Every other line of those
steps passes. This is the test container, not the Arena; the test text is unchanged.

**It closes when** the playtests run where that host is reachable, or the harness ignores authlib's offline warnings.

## KI-26.1-1 (S3, upgrade-only, inherited from neoforge-26.1.2)

A world made before 26.1 keeps its claim record and the Arena's place record at `data/<modid>_*.dat`, which 26.1 no
longer reads. The claim still holds through the marker pack, and the Arena's place record starts fresh.
