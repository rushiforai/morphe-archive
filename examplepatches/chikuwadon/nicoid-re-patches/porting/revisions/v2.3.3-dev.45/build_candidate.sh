#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "${2:-$w}")
rev="$repo/porting/revisions/v2.3.3-dev.45"
mkdir -p "$w/audit" "$w/delivery" "$w/classes" "$w/dex" "$toolroot/build/libs"
python3 porting/tests/VerifyCanonicalHelpers.py
python3 "porting/revisions/v2.3.3-dev.24/test_page251.py"
python3 .github/scripts/audit_predictive_back.py --self-test
python3 .github/scripts/audit_back_abi.py --self-test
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
python3 porting/revisions/v2.3.3-dev.40/test_back267.py
bash -n "$rev/build_candidate.sh"
python3 "$rev/hooks272.py"
mkdir -p "$w/stubs"
mapfile -t stubs < <(find "$rev/compile-only" -name '*.java' | sort)
javac --release 8 -g:none -cp "$android" -d "$w/stubs" "${stubs[@]}"
javac --release 8 -g:none -cp "$android:$w/stubs" -d "$w/classes" "$rev/Quality272.java" "$rev/Quality272Test.java"
java -cp "$w/classes:$w/stubs:$android" e.e.a.Quality272Test
java -Xmx1200m -cp "$d8" com.android.tools.r8.D8 --release --min-api 28 --no-desugaring --lib "$android" --classpath "$w/stubs" --output "$w/dex" "$w/classes/e/e/a/Quality272.class"

base="$w/dev44.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15809459947/zip > "$w/dev44.zip";then
  python3 - "$w/dev44.zip" "$base" <<'PY'
import hashlib,sys
from zipfile import ZipFile
from pathlib import Path
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.44.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="e8129e28eb6a2ec747076d6b4f2c8fb7fa6ea796c5466b7d7d12ef30ce3e556e"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 600 bash porting/revisions/v2.3.3-dev.11/build_candidate.sh "$w/previous" "$toolroot" 2.3.3-dev.44
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.44.mpp" "$base"
fi
echo "e8129e28eb6a2ec747076d6b4f2c8fb7fa6ea796c5466b7d7d12ef30ce3e556e  $base" | sha256sum -c -
python3 "$rev/audit_quality_resources.py" "$base"
candidate="$w/delivery/nicoid-re-v2.3.3-dev.45.mpp"
timeout 240 python3 "$rev/overlay272.py" "$base" "$w/dex/classes.dex" "$toolroot/smali" "$candidate" "$w/audit/verification.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.45
python3 - "$base" "$candidate" "$w/audit/back-scope.json" <<'PY'
import sys,json,hashlib
from zipfile import ZipFile
from pathlib import Path
with ZipFile(sys.argv[1]) as a,ZipFile(sys.argv[2]) as b:
    protected={n:hashlib.sha256(a.read(n)).hexdigest() for n in ("nicoid/resources.zip","nicoid/method-delta.dex")}
    assert all(hashlib.sha256(b.read(n)).hexdigest()==h for n,h in protected.items())
Path(sys.argv[3]).write_text(json.dumps({"protected_payloads":protected,"back_scope_unchanged":True},indent=2)+"\n")
PY
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.45 | tee "$w/audit/runtime-inventory.txt"
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
