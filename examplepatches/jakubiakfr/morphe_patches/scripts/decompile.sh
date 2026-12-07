#!/usr/bin/env bash
# Unpacks an .xapk and prepares everything used for reverse engineering.
# Usage: scripts/decompile.sh app.xapk VERSION
set -euo pipefail
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"

xapk="$(realpath "${1:?usage: decompile.sh app.xapk VERSION}")"
version="${2:?usage: decompile.sh app.xapk VERSION}"
apk="$WORKSPACE/apk/$version"
out="$WORKSPACE/analysis/$version"
mkdir -p "$apk/splits" "$apk/lib" "$out"

unzip -oq "$xapk" -d "$apk/splits"
unzip -oq "$apk/splits/config.arm64_v8a.apk" 'lib/*' -d "$apk/lib"

base="$apk/splits/com.remarkable.mobile.apk"
# jadx exits non-zero when a few methods fail to decompile.
jadx -d "$out/jadx" --show-bad-code "$base" >"$out/jadx.log" 2>&1 || tail -1 "$out/jadx.log"
apktool d -q -f -o "$out/apktool" "$base"
rm -rf "$out/qml"
python3 -I "$REPO/scripts/extract_qml.py" "$apk/lib/lib/arm64-v8a" "$out/qml"
