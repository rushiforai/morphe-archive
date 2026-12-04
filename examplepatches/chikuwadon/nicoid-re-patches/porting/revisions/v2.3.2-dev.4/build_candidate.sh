#!/usr/bin/env bash
set -euo pipefail
w=$(realpath "$1")
repo=$(pwd)
r="$repo/porting/revisions/v2.3.0-release"
rev="$repo/porting/revisions/v2.3.2-dev.4"
audit="$w/dev4-audit"
mkdir -p "$audit"
base="$w/nicoid-re-v2.3.2-dev.3.mpp"
echo "9b481b8b34133deba1a981279911d414ea9ac451af8a208c6a8f386870fce6b5  $base" | sha256sum -c -
python3 "$rev/test_audit_private.py"
# Compile the exact current patch source against Desktop 2.6.2 / Patcher 2.8.1.
# Preserve the older, proven host binary in the test MPP until runtime compatibility is verified.
desk="$w/build/desktop/morphe-desktop-2.6.2-all.jar"
curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 \
  https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.2/morphe-desktop-2.6.2-all.jar -o "$desk"
echo "14bb2853a3130b6201611bd00ab62ee0e31e85f526bee4e7aab5c9b75e6db61c  $desk" | sha256sum -c -
(cd "$w"; NICOID_DESKTOP_JAR="$desk" bash "$r/tools/compile.sh" "$r/patch-implementation" compiled-patcher281) 2>&1 | tee "$audit/patcher-2.8.1-compile.log"
sha256sum "$w/compiled-patcher281/d8/classes.dex" "$w/compiled/d8/classes.dex" > "$audit/host-dex-sha256.txt"
python3 "$rev/audit_private.py" "$base" "$w/smali" "$w/cast-dev4.zip" "$audit/private-methods.json"
python3 "$r/tools/stage.py" "$w/smali" "$w/dev4-resources" 2.3.2-dev.4 "$w/cast-dev4.zip" "$audit/private-methods.json"
candidate="$w/nicoid-re-v2.3.2-dev.4.mpp"
python3 "$r/pack.py" "$w/dev4-resources" "$w/compiled" "$candidate" 2.3.2-dev.4
python3 "$repo/.github/scripts/verify_android_mpp.py" "$candidate" 2.3.2-dev.4
python3 "$rev/verify_candidate.py" "$base" "$candidate" "$w/smali" "$audit/private-methods.json" "$audit/verification.json"
mkdir "$w/dev4-delivery"
cp "$candidate" "$w/dev4-delivery/"
(cd "$w/dev4-delivery" && sha256sum *.mpp) > "$audit/SHA256SUMS"
(cd "$w/dev4-delivery" && sha256sum -c "$audit/SHA256SUMS")
test "$(find "$w/dev4-delivery" -maxdepth 1 -type f | wc -l)" -eq 1
