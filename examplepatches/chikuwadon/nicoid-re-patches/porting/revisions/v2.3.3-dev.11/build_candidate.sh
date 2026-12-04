#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "${2:-$w}")
rev="$repo/porting/revisions/v2.3.3-dev.11"
version="${3:-2.3.3-dev.11}"
if [[ "$version" == "2.4.0-rc.1" ]]; then exec bash "$repo/porting/revisions/v2.4.0-rc.1/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.53" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.53/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.52" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.52/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.51" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.51/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.50" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.50/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.49" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.49/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.48" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.48/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.47" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.47/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.46" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.46/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.45" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.45/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.44" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.44/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.43" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.43/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.42" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.42/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.41" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.41/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.40" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.40/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.39" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.39/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.38" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.38/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.37" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.37/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.36" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.36/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.35" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.35/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.34" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.34/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.33" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.33/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.32" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.32/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.31" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.31/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.30" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.30/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.29" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.29/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.28" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.28/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.27" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.27/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.26" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.26/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.25" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.25/build_candidate.sh" "$w" "$toolroot"; fi
if [[ "$version" == "2.3.3-dev.24" ]]; then exec bash "$repo/porting/revisions/v2.3.3-dev.24/build_candidate.sh" "$w" "$toolroot"; fi
case "$version" in 2.3.3-dev.11|2.3.3-dev.12|2.3.3-dev.13|2.3.3-dev.14|2.3.3-dev.15|2.3.3-dev.16|2.3.3-dev.17|2.3.3-dev.18|2.3.3-dev.19|2.3.3-dev.20|2.3.3-dev.21|2.3.3-dev.22|2.3.3-dev.23) ;; *) echo "Unsupported candidate version: $version" >&2; exit 1;; esac
mkdir -p "$w/audit" "$w/delivery" "$w/classes" "$w/dex" "$toolroot/build/libs"
python3 porting/tests/VerifyCanonicalHelpers.py
python3 "$rev/test_motion241.py"
python3 porting/revisions/v2.3.3-dev.2/test_encoding.py
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$toolroot" --smali-only
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}";test -n "$sdk"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]]; then timeout 180 sdkmanager --install 'platforms;android-37.2';fi
echo "2507cf762abe2171a8cb3c289837fc71f2e66e598f396f1cc10bb7dc10020329  $android" | sha256sum -c -
d8="$toolroot/build/libs/r8.jar"
if [[ ! -f "$d8" ]]; then curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar -o "$d8";fi
echo "f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3  $d8" | sha256sum -c -
donor="$rev/TabMotion241.java"
extra=()
if [[ "$version" == "2.3.3-dev.15" ]]; then
  donor="$repo/porting/revisions/v2.3.3-dev.15/TabMotion241.java"
  python3 "$repo/porting/revisions/v2.3.3-dev.15/test_settings_motion242.py"
elif [[ "$version" == "2.3.3-dev.16" || "$version" == "2.3.3-dev.17" || "$version" == "2.3.3-dev.18" || "$version" == "2.3.3-dev.19" || "$version" == "2.3.3-dev.20" || "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
  donor="$repo/porting/revisions/v2.3.3-dev.16/TabMotion241.java"
  python3 "$repo/porting/revisions/v2.3.3-dev.15/test_settings_motion242.py"
  python3 "$repo/porting/revisions/v2.3.3-dev.16/test_browse_motion243.py"
  if [[ "$version" == "2.3.3-dev.17" || "$version" == "2.3.3-dev.18" || "$version" == "2.3.3-dev.19" || "$version" == "2.3.3-dev.20" || "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
    python3 "$repo/porting/revisions/v2.3.3-dev.17/test_prune_scope244.py"
  fi
  if [[ "$version" == "2.3.3-dev.18" || "$version" == "2.3.3-dev.19" || "$version" == "2.3.3-dev.20" || "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
    donor="$repo/porting/revisions/v2.3.3-dev.18/TabMotion241.java"
    python3 "$repo/porting/revisions/v2.3.3-dev.18/test_common_motion245.py"
  fi
  if [[ "$version" == "2.3.3-dev.19" || "$version" == "2.3.3-dev.20" || "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
    donor="$repo/porting/revisions/v2.3.3-dev.19/TabMotion241.java"
    extra=("$repo/porting/revisions/v2.3.3-dev.19/compile-only/ListActions.java")
    python3 "$repo/porting/revisions/v2.3.3-dev.19/test_refresh246.py"
  fi
  if [[ "$version" == "2.3.3-dev.20" || "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
    donor="$repo/porting/revisions/v2.3.3-dev.20/TabMotion241.java"
    python3 "$repo/porting/revisions/v2.3.3-dev.20/test_scroll247.py"
  fi
  if [[ "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
    donor="$repo/porting/revisions/v2.3.3-dev.21/TabMotion241.java"
    python3 "$repo/porting/revisions/v2.3.3-dev.21/test_scroll248.py"
  fi
  if [[ ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
    donor="$repo/porting/revisions/v2.3.3-dev.22/TabMotion241.java"
    python3 "$repo/porting/revisions/v2.3.3-dev.22/test_scroll249.py"
    if [[ "$version" == "2.3.3-dev.23" ]]; then
      donor="$repo/porting/revisions/v2.3.3-dev.23/TabMotion241.java"
      python3 "$repo/porting/revisions/v2.3.3-dev.23/test_startup250.py"
    fi
  fi
fi
javac --release 8 -g:none -cp "$android" -d "$w/classes" "$donor" "$rev/TabMotion241Test.java" "${extra[@]}"
if [[ "$version" == "2.3.3-dev.19" || "$version" == "2.3.3-dev.20" || "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
  javac --release 8 -cp "$android:$w/classes" -d "$w/classes" "$repo/porting/revisions/v2.3.3-dev.19/Refresh246Test.java"
  java -cp "$w/classes:$android" e.e.a.Refresh246Test
fi
if [[ "$version" == "2.3.3-dev.20" || "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
  javac --release 8 -cp "$android:$w/classes" -d "$w/classes" "$repo/porting/revisions/v2.3.3-dev.20/Scroll247Test.java"
  java -cp "$w/classes:$android" e.e.a.Scroll247Test
fi
if [[ "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
  javac --release 8 -cp "$android:$w/classes" -d "$w/classes" "$repo/porting/revisions/v2.3.3-dev.21/Scroll248Test.java"
  java -cp "$w/classes:$android" e.e.a.Scroll248Test
fi
if [[ ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
  javac --release 8 -cp "$android:$w/classes" -d "$w/classes" "$repo/porting/revisions/v2.3.3-dev.22/Scroll249Test.java"
  java -cp "$w/classes:$android" e.e.a.Scroll249Test
fi
if [[ "$version" == "2.3.3-dev.15" || "$version" == "2.3.3-dev.16" || "$version" == "2.3.3-dev.17" || "$version" == "2.3.3-dev.18" || "$version" == "2.3.3-dev.19" || "$version" == "2.3.3-dev.20" || "$version" == "2.3.3-dev.21" || ( "$version" == "2.3.3-dev.22" || "$version" == "2.3.3-dev.23" ) ]]; then
  javac --release 8 -cp "$android:$w/classes" -d "$w/classes" "$repo/porting/revisions/v2.3.3-dev.15/SettingsMotion242Test.java"
  java -cp "$w/classes:$android" e.e.a.SettingsMotion242Test
fi
if [[ "$version" == "2.3.3-dev.23" ]]; then
  javac --release 8 -cp "$android:$w/classes" -d "$w/classes" "$repo/porting/revisions/v2.3.3-dev.23/Startup250Test.java"
  java -cp "$w/classes:$android" e.e.a.Startup250Test
fi
java -cp "$w/classes:$android" e.e.a.TabMotion241Test
java -Xmx1200m -cp "$d8" com.android.tools.r8.D8 --release --min-api 28 --no-desugaring --lib "$android" --output "$w/dex" "$w/classes/e/e/a/TabMotion241.class"
base="$w/dev10.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15701966361/zip > "$w/dev10.zip";then
  python3 - "$w/dev10.zip" "$base" <<'PY'
import hashlib,sys
from zipfile import ZipFile
from pathlib import Path
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.10.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="7bb8a40d5d029a8a3dd0e8aec5019949b021f61d8ece357902678fe819c33272"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 600 bash porting/revisions/v2.3.3-dev.10/build_candidate.sh "$w/previous" "$toolroot"
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.10.mpp" "$base"
fi
echo "7bb8a40d5d029a8a3dd0e8aec5019949b021f61d8ece357902678fe819c33272  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v$version.mpp"
timeout 240 python3 "$rev/overlay.py" "$base" "$w/dex/classes.dex" "$toolroot/smali" "$candidate" "$w/audit/verification.json" "$version"
python3 .github/scripts/verify_android_mpp.py "$candidate" "$version"
if [[ "$version" == 2.3.3-dev.14 || "$version" == 2.3.3-dev.15 || "$version" == 2.3.3-dev.16 || "$version" == 2.3.3-dev.17 || "$version" == 2.3.3-dev.18 || "$version" == 2.3.3-dev.19 || "$version" == 2.3.3-dev.20 || "$version" == 2.3.3-dev.21 || "$version" == 2.3.3-dev.22 ]]; then
  python3 .github/scripts/verify_runtime_inventory.py "$candidate" "$version" | tee "$w/audit/runtime-inventory.txt"
fi
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
