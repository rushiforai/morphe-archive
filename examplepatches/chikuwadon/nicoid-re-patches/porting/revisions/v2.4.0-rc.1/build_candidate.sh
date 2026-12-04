#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "${2:-$w}")
rev="$repo/porting/revisions/v2.4.0-rc.1"
mkdir -p "$w/audit" "$w/delivery" "$w/classes" "$w/dex" "$toolroot/build/libs"
python3 porting/tests/VerifyCanonicalHelpers.py
python3 porting/revisions/v2.3.3-dev.1/test_overlay.py
python3 "porting/revisions/v2.3.3-dev.24/test_page251.py"
python3 .github/scripts/audit_predictive_back.py --self-test
python3 .github/scripts/audit_back_abi.py --self-test
python3 porting/revisions/v2.3.3-dev.23/test_startup250.py
bash -n "$rev/build_candidate.sh"
python3 porting/revisions/v2.3.3-dev.38/test_back265.py
python3 porting/revisions/v2.3.3-dev.40/test_back267.py
base="$w/dev53.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15826783568/zip > "$w/dev53.zip";then
  python3 - "$w/dev53.zip" "$base" <<'PY'
import hashlib,sys
from zipfile import ZipFile
from pathlib import Path
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.53.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="359cd24f45e528ad565ed84da15f31169f270b1c22aadee3c67c89c309037d61"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 600 bash porting/revisions/v2.3.3-dev.11/build_candidate.sh "$w/previous" "$toolroot" 2.3.3-dev.53
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.53.mpp" "$base"
fi
echo "359cd24f45e528ad565ed84da15f31169f270b1c22aadee3c67c89c309037d61  $base" | sha256sum -c -
python3 porting/revisions/v2.3.3-dev.45/audit_quality_resources.py "$base"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$toolroot" --smali-only
python3 porting/revisions/v2.3.3-dev.52/pacing279.py
python3 porting/revisions/v2.3.3-dev.53/audit280.py
candidate="$w/delivery/nicoid-re-v2.4.0-rc.1.mpp"
timeout 240 python3 "$rev/promote.py" "$base" "$toolroot/smali" "$candidate" "$w/audit/verification.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.4.0-rc.1
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.4.0-rc.1 | tee "$w/audit/runtime-inventory.txt"
# Reuse the unchanged candidate against the real pinned Patcher ABI.
desktop="$w/desktop-2.6.3.jar"
curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar -o "$desktop"
echo "21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628  $desktop" | sha256sum -c -
python3 - "$desktop" "$w/no-version.jar" <<'PY'
from zipfile import ZipFile
import sys
with ZipFile(sys.argv[1]) as a,ZipFile(sys.argv[2],"x") as b:
    key="app/morphe/patcher/version.properties"
    assert a.namelist().count(key)==1
    for i in a.infolist():
        if i.filename!=key:b.writestr(i,a.read(i.filename))
with ZipFile(sys.argv[2]) as b:
    assert key not in b.namelist() and b.testzip() is None
PY
mkdir -p "$w/profile-tests" "$w/donor-src" "$w/donor-classes"
old=porting/revisions/v2.3.3-dev.29
javac -d "$w/profile-tests" "$old/Policy256Test.java" "$old/Policy256IsolationTest.java"
cp "$candidate" "$w/candidate.jar"
java -Xverify:all -cp "$w/profile-tests:$w/candidate.jar:$desktop" Policy256Test true | tee "$w/audit/runtime-abi.txt"
# Actual previously released Patcher 2.8.1 in Desktop 2.6.1; do not rebuild MPP.
older="$w/desktop-2.6.1.jar"
curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.1/morphe-desktop-2.6.1-all.jar -o "$older"
echo "acf9a0e8bf446500456a8225de638eedff7771177032181e0e1e4174f7633a12  $older" | sha256sum -c -
java -Xverify:all -cp "$w/profile-tests:$w/candidate.jar:$older" Policy256Test true | tee "$w/audit/runtime-2.8.1-abi.txt"

java -Xverify:all -cp "$w/profile-tests:$w/candidate.jar:$w/no-version.jar" Policy256Test true | tee "$w/audit/no-version-abi.txt"
cp "$old/CompilerPolicy256.java" "$w/donor-src/LegacyOkHttpPrune262.java"
javac --release 8 -g:none -d "$w/donor-classes" "$w/donor-src/LegacyOkHttpPrune262.java"
java -Xverify:all -cp "$w/profile-tests" Policy256IsolationTest "$w/donor-classes" "$desktop" | tee "$w/audit/negative-abi.txt"
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
