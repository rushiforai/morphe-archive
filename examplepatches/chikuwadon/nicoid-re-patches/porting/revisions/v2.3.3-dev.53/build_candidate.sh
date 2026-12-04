#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "${2:-$w}")
rev="$repo/porting/revisions/v2.3.3-dev.53"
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
base="$w/dev52.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15820052529/zip > "$w/dev52.zip";then
  python3 - "$w/dev52.zip" "$base" <<'PY'
import hashlib,sys
from zipfile import ZipFile
from pathlib import Path
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.52.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="ab8312c6486872782cc75fc97aa19258884c2ca6e19fd46c997bbcbc3013a236"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 600 bash porting/revisions/v2.3.3-dev.11/build_candidate.sh "$w/previous" "$toolroot" 2.3.3-dev.52
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.52.mpp" "$base"
fi
echo "ab8312c6486872782cc75fc97aa19258884c2ca6e19fd46c997bbcbc3013a236  $base" | sha256sum -c -
python3 porting/revisions/v2.3.3-dev.45/audit_quality_resources.py "$base"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$toolroot" --smali-only
python3 porting/revisions/v2.3.3-dev.52/pacing279.py
python3 "$rev/audit280.py"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"; test -n "$sdk"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]]; then timeout 180 sdkmanager --install 'platforms;android-37.2'; fi
echo "2507cf762abe2171a8cb3c289837fc71f2e66e598f396f1cc10bb7dc10020329  $android" | sha256sum -c -
d8="$toolroot/build/libs/r8.jar"
if [[ ! -f "$d8" ]]; then curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar -o "$d8"; fi
echo "f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3  $d8" | sha256sum -c -
javac --release 8 -g:none -cp "$android" -d "$w/classes" "$rev/TabMotion241.java" \
  porting/revisions/v2.3.3-dev.19/compile-only/ListActions.java \
  porting/revisions/v2.3.3-dev.24/compile-only/PageCache.java \
  porting/revisions/v2.3.3-dev.24/compile-only/MultiTabs227.java \
  porting/revisions/v2.3.3-dev.24/compile-only/org/apache/commons/lang3/StringEscapeUtils.java
javac --release 8 -cp "$android:$w/classes" -d "$w/classes" \
  porting/revisions/v2.3.3-dev.24/Page251Test.java "$rev/Page280Test.java" \
  porting/revisions/v2.3.3-dev.30/ListMotion257Test.java \
  porting/revisions/v2.3.3-dev.23/Startup250Test.java \
  porting/revisions/v2.3.3-dev.22/Scroll249Test.java \
  porting/revisions/v2.3.3-dev.21/Scroll248Test.java \
  porting/revisions/v2.3.3-dev.20/Scroll247Test.java \
  porting/revisions/v2.3.3-dev.19/Refresh246Test.java
for test in Page251Test Page280Test ListMotion257Test Startup250Test Scroll249Test Scroll248Test Scroll247Test Refresh246Test; do
  java -cp "$w/classes:$android" "e.e.a.$test"
done
java -Xmx1200m -cp "$d8" com.android.tools.r8.D8 --release --min-api 28 --no-desugaring --lib "$android" --output "$w/dex" "$w/classes/e/e/a/TabMotion241.class"
candidate="$w/delivery/nicoid-re-v2.3.3-dev.53.mpp"
timeout 240 python3 "$rev/overlay280.py" "$base" "$w/dex/classes.dex" "$toolroot/smali" "$candidate" "$w/audit/verification.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.53
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.53 | tee "$w/audit/runtime-inventory.txt"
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
