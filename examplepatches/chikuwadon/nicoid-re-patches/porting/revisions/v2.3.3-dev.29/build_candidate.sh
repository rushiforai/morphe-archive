#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "$2"); rev="$repo/porting/revisions/v2.3.3-dev.29"
mkdir -p "$w/audit" "$w/delivery" "$w/profile-tests" "$w/donor-src" "$w/donor-classes" "$w/donor-dex" "$toolroot/build/libs"
base="$w/dev27.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15734977943/zip > "$w/dev27.zip"; then
  python3 - "$w/dev27.zip" "$base" <<'PY'
from pathlib import Path
from zipfile import ZipFile
import sys
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.27.mpp"] and z.testzip() is None
    Path(sys.argv[2]).write_bytes(z.read(z.namelist()[0]))
PY
else
  echo "Exact dev.27 MPP required at $base (or GH_TOKEN)" >&2
fi
echo "03fa53e79442cb44ed634015035e29144b16fbfef24a1d6a2551f396414ffcda  $base" | sha256sum -c -
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$toolroot" --smali-only
desktop="$w/desktop-2.6.3.jar"
curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar -o "$desktop"
echo "21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628  $desktop" | sha256sum -c -
cp "$rev/CompilerPolicy256.java" "$w/donor-src/LegacyOkHttpPrune262.java"
python3 - "$desktop" "$w/repacked.jar" <<'PY'
from zipfile import ZipFile
import sys
with ZipFile(sys.argv[1]) as src, ZipFile(sys.argv[2],"x") as good:
    for info in src.infolist():
        good.writestr(info,src.read(info.filename))
    good.writestr("META-INF/nicoid-abi-test.txt",b"changed packaging")
PY
javac --release 8 -g:none -d "$w/donor-classes" "$w/donor-src/LegacyOkHttpPrune262.java"
donor="$w/donor-classes/app/nicoid/patches/LegacyOkHttpPrune262.class"
test "$(find "$w/donor-classes" -name '*.class' | wc -l)" -eq 1
r8="$toolroot/build/libs/r8.jar"
if [[ ! -f "$r8" ]];then curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar -o "$r8";fi
echo "f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3  $r8" | sha256sum -c -
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
android="$sdk/platforms/android-37.2/android.jar"
if [[ ! -f "$android" ]];then timeout 180 sdkmanager --install 'platforms;android-37.2';fi
java -Xmx1200m -cp "$r8" com.android.tools.r8.D8 --release --min-api 28 --no-desugaring --lib "$android" --output "$w/donor-dex" "$donor"
candidate="$w/delivery/nicoid-re-v2.3.3-dev.29.mpp"
python3 "$rev/overlay256.py" "$base" "$candidate" "$w/audit/verification.json" "$w" "$toolroot/smali" "$donor" "$w/donor-dex/classes.dex"
javac -d "$w/profile-tests" "$rev/Policy256Test.java"
cp "$candidate" "$w/candidate.jar"
java -Xverify:all -cp "$w/profile-tests:$w/candidate.jar:$desktop" Policy256Test true | tee "$w/audit/runtime-2.8.2.txt"
java -Xverify:all -cp "$w/profile-tests:$w/candidate.jar:$w/repacked.jar" Policy256Test true | tee "$w/audit/repacked-abi.txt"
javac -d "$w/profile-tests" "$rev/Policy256IsolationTest.java"
java -Xverify:all -cp "$w/profile-tests" Policy256IsolationTest "$w/donor-classes" "$desktop" | tee "$w/audit/negative-abi.txt"
echo "b84ccc2c2b0d00e2a01450be8021b81263fffe8f5e4c7766ae7f39379b17cdc6  $candidate" | sha256sum -c -
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
