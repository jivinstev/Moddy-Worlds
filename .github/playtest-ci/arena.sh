#!/usr/bin/env bash
# the arena leg's setup (MMVU playtest-ci): the properties that switch the world on, read out of its installed jar
set -euo pipefail
python "$(dirname "$0")/world-props.py" arena
