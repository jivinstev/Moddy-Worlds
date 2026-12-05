#!/usr/bin/env python3
"""The properties that switch a world on in the playtest carrier's own world, as tools/play.sh passes them, read out
of the world's jar in the instance the playtest CI installed (MMVU's playtest-ci.py runs this as a leg's setup).

    python world-props.py WORLD        # appends moddingfromamod.* K=V lines to $PT_PROPS; reads the plan at $PT_PLAN

Its world id and rules file (written beside the props file), plus WORLD/playtests/play.props, each line passed as
moddingfromamod.<key>, where a value `@manifest:a.b` is read from the jar's worlds/WORLD.json.
"""
import json, os, pathlib, sys, zipfile


def main(world):
    plan = json.loads(pathlib.Path(os.environ["PT_PLAN"]).read_text(encoding="utf-8"))
    out = pathlib.Path(os.environ["PT_PROPS"])
    jars = [pathlib.Path(v["instance"]) / "mods" / m["name"] for v in plan["versions"] for m in v["mods"]
            if m.get("fork", "").endswith(":" + world)]
    if len(jars) != 1 or not jars[0].is_file():
        sys.exit(f"world-props: no single installed jar of {world} in the plan: {jars}")
    rules = out.parent / f"{world}.rules.json"
    with zipfile.ZipFile(jars[0]) as z:
        rules.write_bytes(z.read(f"worlds/rules/{world}.rules.json"))
        manifest = json.loads(z.read(f"worlds/{world}.json"))
    lines = [f"moddingfromamod.world.id={world}", f"moddingfromamod.world.rules={rules}"]
    extra = pathlib.Path(__file__).resolve().parents[2] / world / "playtests" / "play.props"
    if extra.is_file():
        for raw in extra.read_text(encoding="utf-8").splitlines():
            line = raw.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            v = v.strip()
            if v.startswith("@manifest:"):
                cur = manifest
                for part in v[len("@manifest:"):].split("."):
                    cur = cur[part]
                v = str(cur)
            lines.append(f"moddingfromamod.{k.strip()}={v}")
    with open(out, "a", encoding="utf-8", newline="\n") as f:
        f.write("".join(l + "\n" for l in lines))
    print("\n".join(lines))


if __name__ == "__main__":
    main(sys.argv[1])
