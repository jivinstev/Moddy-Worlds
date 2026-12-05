#!/usr/bin/env bash
# fetch-core.sh — the PUBLIC core jar a level is built and played with, exactly as <level>/core.lock pins it.
#
#   tools/fetch-core.sh [LEVEL]        # default isle; writes LEVEL/.core/<asset> and prints its path
#
# Downloads the release asset core.lock names (a plain curl first, which works once the core's repository is public;
# else gh's REST API, `gh api repos/<repo>/releases/tags/<tag>` for the asset id and `gh api .../releases/assets/<id>`
# with Accept: application/octet-stream, which works while it is private given GH_TOKEN that can read it) and checks
# its sha256 against core.lock EVERY time, the already-present file included. A mismatch deletes
# the file. Exit 0 the jar is there and matches · 1 a download failed or the sha256 did not match · 2 core.lock has no
# sha256 yet or is malformed.
#
# ON MAIN, A COMMIT PIN. When the repository root holds core-commit.lock (core_repo, core_commit: a commit on the core's
# main), the core is that commit, built here from its source: the store jar (store_jar=true), versioned
# <mod_version>-main.<sha7>, once per commit, in .core-main/<commit>/ and shared by every world, its sha256 written
# beside it. A world built against it is marked Moddy-Unpinned-Core (shared/level.gradle), so it is never released:
# the release line, neoforge-1.21.8, keeps core-commit.lock with an EMPTY core_commit (.gitattributes keeps its copy on
# every merge of main) and builds against the core RELEASE each <level>/core.lock pins.
# CORE_PIN=release ignores core-commit.lock (the release pin, as on the release line).
set -euo pipefail
here="$(cd "$(dirname "$0")/.." && pwd)"
level="${1:-isle}"
sha() { if command -v sha256sum >/dev/null; then sha256sum "$1"; else shasum -a 256 "$1"; fi | awk '{print $1}'; }
clock="$here/core-commit.lock"
# An EMPTY core_commit (the release line's copy of the file) means: no commit pin here, the release pin below.
if [ -f "$clock" ] && [ "${CORE_PIN:-}" != release ] && [ -n "$(sed -n 's/^core_commit=//p' "$clock" | head -1)" ]; then
    cprop() { sed -n "s/^$1=//p" "$clock" | head -1; }
    repo="$(cprop core_repo)"; commit="$(cprop core_commit)"
    printf '%s' "$commit" | grep -Eq '^[0-9a-f]{40}$' || { echo "fetch-core: $clock needs core_commit (a full 40-hex sha)" >&2; exit 2; }
    [ -n "$repo" ] || { echo "fetch-core: $clock lacks core_repo" >&2; exit 2; }
    out="$here/.core-main/$commit"; jar="$out/moddingfromamod.jar"
    if [ -f "$jar" ] && [ -f "$jar.sha256" ] && [ "$(sha "$jar")" = "$(cat "$jar.sha256")" ]; then
        echo "fetch-core: the core built from $repo@${commit:0:12} (core-commit.lock) is here" >&2
        echo "$jar"; exit 0
    fi
    src="${CORE_SRC_CACHE:-$HOME/.cache/moddy/core}/$commit"
    if ! { [ -d "$src/.git" ] && [ "$(git -C "$src" rev-parse HEAD 2>/dev/null)" = "$commit" ]; }; then
        rm -rf "$src.part"; mkdir -p "$src.part"; git -C "$src.part" init -q
        git -C "$src.part" fetch -q --depth 1 "https://github.com/$repo" "$commit" \
            || { rm -rf "$src.part"; echo "fetch-core: could not fetch $repo@$commit" >&2; exit 1; }
        git -C "$src.part" -c advice.detachedHead=false checkout -q FETCH_HEAD
        rm -rf "$src"; mv "$src.part" "$src"
    fi
    ver="$(sed -n 's/^mod_version=//p' "$src/gradle.properties" | head -1)-main.${commit:0:7}"
    echo "fetch-core: building the core $ver from $repo@${commit:0:12} (core-commit.lock; once per commit)" >&2
    rm -f "$src"/build/libs/*.jar
    # the decompiler capped as a 4-CPU cloud machine needs (CORE_JAVA_OPTS='' turns it off)
    opts="${CORE_JAVA_OPTS--Xmx3g -XX:ActiveProcessorCount=4}"
    (cd "$src" && _JAVA_OPTIONS="${_JAVA_OPTIONS:+$_JAVA_OPTIONS }$opts" ./gradlew jar -Pstore_jar=true -Pmod_version="$ver" -q) >&2 \
        || { echo "fetch-core: the core at ${commit:0:12} did not build" >&2; exit 1; }
    built=""
    for f in "$src"/build/libs/*.jar; do
        case "$f" in *-sources.jar|*-javadoc.jar|*-slim.jar|*-testkit.jar|*-coretests.jar) continue ;; esac
        [ -f "$f" ] && built="$f"
    done
    [ -n "$built" ] || { echo "fetch-core: the core build at ${commit:0:12} left no jar" >&2; exit 1; }
    mkdir -p "$out"
    cp "$built" "$jar.part" && sha "$jar.part" > "$jar.sha256" && mv "$jar.part" "$jar"
    echo "fetch-core: built $(basename "$built"), sha256 $(cat "$jar.sha256")" >&2
    echo "$jar"; exit 0
fi
lock="$here/$level/core.lock"
[ -f "$lock" ] || { echo "fetch-core: no $lock" >&2; exit 2; }
prop() { sed -n "s/^$1=//p" "$lock" | head -1; }
repo="$(prop core_repo)"; tag="$(prop core_tag)"; asset="$(prop core_asset)"; want="$(prop core_sha256)"
[ -n "$repo" ] && [ -n "$tag" ] && [ -n "$asset" ] || { echo "fetch-core: $lock lacks core_repo/core_tag/core_asset" >&2; exit 2; }
printf '%s' "$want" | grep -Eq '^[0-9a-f]{64}$' || { echo "fetch-core: $lock has no sha256 for $asset yet (core_sha256=$want)" >&2; exit 2; }
dir="$here/$level/.core"; jar="$dir/$asset"
mkdir -p "$dir"
if [ ! -f "$jar" ]; then
    # 1. a plain download: works once the core's repository is public.
    if ! curl -fsSL --retry 3 -o "$jar.part" "https://github.com/$repo/releases/download/$tag/$asset" 2>/dev/null; then
        rm -f "$jar.part"
        # 2. the REST API with a token that can read the repository (gh's `release download` is GraphQL, which some
        #    environments refuse; these two calls are plain REST).
        command -v gh >/dev/null || { echo "fetch-core: could not download $asset from $repo@$tag, and there is no gh for a private repository" >&2; exit 1; }
        id="$(gh api "repos/$repo/releases/tags/$tag" -q ".assets[] | select(.name == \"$asset\") | .id")" \
            || { echo "fetch-core: no release $tag on $repo readable with this token (a private repository needs GH_TOKEN that can read it)" >&2; exit 1; }
        [ -n "$id" ] || { echo "fetch-core: release $tag on $repo has no asset $asset" >&2; exit 1; }
        gh api "repos/$repo/releases/assets/$id" -H 'Accept: application/octet-stream' > "$jar.part" \
            || { rm -f "$jar.part"; echo "fetch-core: could not download asset $id ($asset) from $repo" >&2; exit 1; }
    fi
    mv "$jar.part" "$jar"
fi
got="$(sha "$jar")"
if [ "$got" != "$want" ]; then
    rm -f "$jar"
    echo "fetch-core: sha256 MISMATCH for $asset: core.lock pins $want, got $got; the file was deleted" >&2
    exit 1
fi
echo "fetch-core: $asset matches core.lock ($repo@$tag)" >&2
echo "$jar"
