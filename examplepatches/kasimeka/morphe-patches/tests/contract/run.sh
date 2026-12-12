#!/bin/sh
# Needs the debug classes: run after :extensions:shared:library:compileDebugKotlin.
set -eu
repo_dir=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
python3 "$repo_dir/tests/contract/check.py"
