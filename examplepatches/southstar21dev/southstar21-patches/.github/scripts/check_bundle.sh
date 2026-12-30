#!/usr/bin/env bash
# Fails when a bundle has no Android code. Morphe Manager loads the patches from its classes.dex and
# shows the release as broken without it. The Morphe CLI reads the .class files instead, so patching
# the apps with a bundle doesn't find this.
#
# Usage: check_bundle.sh <bundle.mpp>
set -euo pipefail

bundle=${1:?usage: check_bundle.sh <bundle.mpp>}

python3 -I - "$bundle" <<'PY' || { echo "::error title=No Android code::$bundle has no classes.dex, so Morphe Manager can't load it" >&2; exit 1; }
import sys
import zipfile

with zipfile.ZipFile(sys.argv[1]) as bundle:
    sizes = [entry.file_size for entry in bundle.infolist() if entry.filename.lower().endswith(".dex")]
    sys.exit(0 if "classes.dex" in bundle.namelist() and all(sizes) else 1)
PY
echo "$(basename "$bundle") has its Android code"
