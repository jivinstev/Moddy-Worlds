# Cascade decisions (append-only; tools/fork-branches.py cascade)

| date | decision | file | version | choice | by | reasoning |
|---|---|---|---|---|---|---|
| 2026-12-05 | a97751f54134 | `arena/src/main/java/com/moddingfromamod/levels/arena/ArenaMod.java` | 1.21.10 | patch | default | the authors' arena listeners (drops, players' side, respawn, arena sites) added before our version's own FMLEnvironment.getDist() client check |
| 2026-12-05 | b40020a4ef2d | `README.md` | 1.21.10 | patch | default | the authors' README taken whole (Port CI, release line, core-commit.lock, core pins) with each version's own Minecraft/NeoForge/Java line kept and their THIRD_PARTY sentence appended to it |
| 2026-12-05 | 46fe4307be84 | `.github/workflows/ci.yml` | 1.21.10 | patch | default | the authors' CI (scanner self-tests, licence scan, a world's Gradle build in place of the generated core-pin fetch) taken whole (decision 46fe4307be84's patch, its removed pin block re-based from 1.0.9 to 1.21.10's re-pinned 1.0.23) |
| 2026-12-05 | eddad9fa3508 | `.github/workflows/release.yml` | 1.21.10 | patch | default | the authors' release workflow (KEPT FOR NOW, tools/fetch-core.sh in place of the generated pin block) adapted to a version branch (decision eddad9fa3508's patch, its removed pin block re-based from 1.0.9 to 1.21.10's re-pinned 1.0.23) |
| 2026-12-05 | aad46a72a191 | `arena/core.lock` | 1.21.10 | keep | default | 1.21.10's core.lock already is what decision 6cc3586b3495 asks: tools/core-pins.py --write's generated form from .port/1.21.10/branch.properties, its own pin (1.0.23-mc1.21.10) kept; core-pins.py --check green |
| 2026-12-05 | 63b390ed5230 | `isle/core.lock` | 1.21.10 | keep | default | 1.21.10's core.lock already is what decision 994c54ba53f2 asks: tools/core-pins.py --write's generated form from .port/1.21.10/branch.properties, its own pin (1.0.23-mc1.21.10) kept; core-pins.py --check green |
| 2026-12-05 | 06189ac53d22 | `README.md` | 1.21.11 | patch | default | the authors' README taken whole (Port CI, release line, core-commit.lock, core pins) with each version's own Minecraft/NeoForge/Java line kept and their THIRD_PARTY sentence appended to it |
