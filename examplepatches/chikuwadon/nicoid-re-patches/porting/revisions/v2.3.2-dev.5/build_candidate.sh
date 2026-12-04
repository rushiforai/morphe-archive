#!/usr/bin/env bash
set -euo pipefail
w=$(realpath "$1")
repo=$(pwd)
r="$repo/porting/revisions/v2.3.0-release"
rev="$repo/porting/revisions/v2.3.2-dev.5"
audit="$w/dev5-audit"
mkdir -p "$audit"
base="$w/nicoid-re-v2.3.2-dev.3.mpp"
echo "9b481b8b34133deba1a981279911d414ea9ac451af8a208c6a8f386870fce6b5  $base" | sha256sum -c -
desk="$w/build/desktop/morphe-desktop-2.6.2-all.jar"
curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 \
  https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.2/morphe-desktop-2.6.2-all.jar -o "$desk"
echo "14bb2853a3130b6201611bd00ab62ee0e31e85f526bee4e7aab5c9b75e6db61c  $desk" | sha256sum -c -
# Compile current sources with both API generations; use the older compiler
# target for distribution to preserve binary compatibility for old Managers.
(cd "$w"; bash "$r/tools/compile.sh" "$r/patch-implementation" compiled-dev5) 2>&1 | tee "$audit/host-legacy-compile.log"
(cd "$w"; NICOID_DESKTOP_JAR="$desk" bash "$r/tools/compile.sh" "$r/patch-implementation" compiled-dev5-patcher281) 2>&1 | tee "$audit/host-2.8.1-compile.log"
mkdir -p "$w/profile-tests"
javac -d "$w/profile-tests" "$rev/LegacyProfilesTest.java"
for host in compiled-dev5 compiled-dev5-patcher281; do
  for runtime in "$w/build/desktop/morphe-desktop-2.5.0-all.jar" "$desk"; do
    java -cp "$w/profile-tests:$w/$host/classes:$runtime" LegacyProfilesTest
  done
done
python3 "$r/tools/stage.py" "$w/smali" "$w/dev5-resources" 2.3.2-dev.5 "$w/cast-r8.zip" "$w/r8-integration-audit/integration.json"
candidate="$w/nicoid-re-v2.3.2-dev.5.mpp"
python3 "$r/pack.py" "$w/dev5-resources" "$w/compiled-dev5" "$candidate" 2.3.2-dev.5
python3 "$repo/.github/scripts/verify_android_mpp.py" "$candidate" 2.3.2-dev.5
python3 "$rev/verify_candidate.py" "$base" "$candidate" "$w/smali" "$audit/verification.json"
mkdir "$w/dev5-delivery"
cp "$candidate" "$w/dev5-delivery/"
(cd "$w/dev5-delivery" && sha256sum *.mpp) > "$audit/SHA256SUMS"
(cd "$w/dev5-delivery" && sha256sum -c "$audit/SHA256SUMS")
test "$(find "$w/dev5-delivery" -maxdepth 1 -type f | wc -l)" -eq 1
