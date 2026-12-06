#!/usr/bin/env bash
# the isle-real-wish leg's setup (MMVU playtest-ci): the world's properties from its installed jar, then Muse Code
set -euo pipefail
here="$(dirname "$0")"
python "$here/world-props.py" isle
pwsh -NoProfile -File "$here/install-muse.ps1"
