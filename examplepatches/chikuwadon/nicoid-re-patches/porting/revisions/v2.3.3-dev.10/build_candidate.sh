#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "${2:-$w}")
rev="$repo/porting/revisions/v2.3.3-dev.10"
mkdir -p "$w/audit" "$w/delivery" "$w/classes" "$w/dex" "$toolroot/build/libs"
python3 porting/tests/VerifyCanonicalHelpers.py
python3 "$rev/test_settings240.py"
python3 porting/revisions/v2.3.3-dev.2/test_encoding.py
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$toolroot" --smali-only
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}";test -n "$sdk"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]]; then timeout 180 sdkmanager --install 'platforms;android-37.2';fi
echo "2507cf762abe2171a8cb3c289837fc71f2e66e598f396f1cc10bb7dc10020329  $android" | sha256sum -c -
d8="$toolroot/build/libs/r8.jar"
if [[ ! -f "$d8" ]]; then curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar -o "$d8";fi
echo "f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3  $d8" | sha256sum -c -
mkdir -p "$w/compile-only"
javac --release 8 -g:none -cp "$android" -d "$w/compile-only" "$rev/compile-only/PanelUi.java"
javac --release 8 -g:none -cp "$android:$w/compile-only" -d "$w/classes" "$rev/Polish240.java"
java -Xmx1200m -cp "$d8" com.android.tools.r8.D8 --release --min-api 28 --no-desugaring --lib "$android" --classpath "$w/compile-only" --output "$w/dex" "$w/classes/e/e/a/Polish240.class"
base="$w/dev9.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15698816070/zip > "$w/dev9.zip";then
  python3 - "$w/dev9.zip" "$base" <<'PY'
import hashlib,sys
from zipfile import ZipFile
from pathlib import Path
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.9.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="525c8c740d75d7a642b3a132681ca3fc0fed6fa2530e788729d5e457b8e5cd9d"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 600 bash porting/revisions/v2.3.3-dev.9/build_candidate.sh "$w/previous" "$toolroot"
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.9.mpp" "$base"
fi
echo "525c8c740d75d7a642b3a132681ca3fc0fed6fa2530e788729d5e457b8e5cd9d  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.10.mpp"
timeout 240 python3 "$rev/overlay.py" "$base" "$w/dex/classes.dex" "$toolroot/smali" "$candidate" "$w/audit/verification.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.10
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
