# Cascade decisions (append-only; tools/fork-branches.py cascade)

| date | decision | file | version | choice | by | reasoning |
|---|---|---|---|---|---|---|
| 2026-12-05 | a97751f54134 | `arena/src/main/java/com/moddingfromamod/levels/arena/ArenaMod.java` | 1.21.10 | patch | default | the authors' arena listeners (drops, players' side, respawn, arena sites) added before our version's own FMLEnvironment.getDist() client check |
| 2026-12-05 | b40020a4ef2d | `README.md` | 1.21.10 | patch | default | the authors' README taken whole (Port CI, release line, core-commit.lock, core pins) with each version's own Minecraft/NeoForge/Java line kept and their THIRD_PARTY sentence appended to it |
