#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "${2:-$w}")
rev="$repo/porting/revisions/v2.3.3-dev.40"
mkdir -p "$w/audit" "$w/delivery" "$w/classes" "$w/dex" "$toolroot/build/libs"
python3 porting/tests/VerifyCanonicalHelpers.py
python3 "porting/revisions/v2.3.3-dev.24/test_page251.py"
python3 .github/scripts/audit_predictive_back.py --self-test
python3 porting/revisions/v2.3.3-dev.23/test_startup250.py
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$toolroot" --smali-only
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"; test -n "$sdk"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]]; then timeout 180 sdkmanager --install 'platforms;android-37.2';fi
echo "2507cf762abe2171a8cb3c289837fc71f2e66e598f396f1cc10bb7dc10020329  $android" | sha256sum -c -
d8="$toolroot/build/libs/r8.jar"
if [[ ! -f "$d8" ]];then curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar -o "$d8";fi
echo "f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3  $d8" | sha256sum -c -
python3 porting/revisions/v2.3.3-dev.38/test_back265.py
python3 "$rev/test_back267.py"
javac --release 8 -g:none -cp "$android" -d "$w/classes" "$rev/BatchTab267.java" "$rev/BatchUi267.java" "$rev/Login267.java" "$rev/compile-only/Ui267Stubs.java"
java -Xmx1200m -cp "$d8" com.android.tools.r8.D8 --release --min-api 28 --no-desugaring --lib "$android" --output "$w/dex" "$w/classes/e/e/a/BatchTab267.class" "$w/classes/e/e/a/BatchUi267.class" "$w/classes/e/e/a/Login267.class"

base="$w/dev39.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15802617555/zip > "$w/dev39.zip";then
  python3 - "$w/dev39.zip" "$base" <<'PY'
import hashlib,sys
from zipfile import ZipFile
from pathlib import Path
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.39.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="65b5dde2e9e25c168d3e69ab5b02b84a7095eaf5138a1de13b321e529598e30b"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 600 bash porting/revisions/v2.3.3-dev.11/build_candidate.sh "$w/previous" "$toolroot" 2.3.3-dev.39
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.39.mpp" "$base"
fi
echo "65b5dde2e9e25c168d3e69ab5b02b84a7095eaf5138a1de13b321e529598e30b  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.40.mpp"
timeout 240 python3 "$rev/overlay267.py" "$base" "$w/dex/classes.dex" "$toolroot/smali" "$candidate" "$w/audit/verification.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.40
python3 "$repo/porting/revisions/v2.3.3-dev.39/audit_dispatch266.py" "$base" "$w/audit/back-baseline.json"
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.40 | tee "$w/audit/runtime-inventory.txt"
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
