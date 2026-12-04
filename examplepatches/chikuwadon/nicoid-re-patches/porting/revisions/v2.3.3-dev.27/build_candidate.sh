#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "$2"); rev="$repo/porting/revisions/v2.3.3-dev.27"
mkdir -p "$w/audit" "$w/delivery" "$w/profile-tests"
base="$w/dev26.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15732542539/zip > "$w/dev26.zip"; then
  python3 - "$w/dev26.zip" "$base" <<'PY'
from pathlib import Path
from zipfile import ZipFile
import sys
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.26.mpp"] and z.testzip() is None
    Path(sys.argv[2]).write_bytes(z.read(z.namelist()[0]))
PY
else
  echo "Exact dev.26 MPP required at $base (or GH_TOKEN)" >&2
fi
echo "43ca15f285031eab8fac791389afa124c0244d148e58a57c9ce49b5b43973686  $base" | sha256sum -c -
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$toolroot" --smali-only
candidate="$w/delivery/nicoid-re-v2.3.3-dev.27.mpp"
python3 "$rev/overlay254.py" "$base" "$candidate" "$w/audit/verification.json" "$w" "$toolroot/smali"
desktop="$w/desktop-2.6.3.jar"
curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar -o "$desktop"
echo "21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628  $desktop" | sha256sum -c -
javac -d "$w/profile-tests" "$rev/Policy254Test.java"
cp "$candidate" "$w/candidate.jar"
java -Xverify:all -cp "$w/profile-tests:$w/candidate.jar:$desktop" Policy254Test | tee "$w/audit/runtime-2.8.2.txt"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.27
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.27 | tee "$w/audit/runtime-inventory.txt"
echo "03fa53e79442cb44ed634015035e29144b16fbfef24a1d6a2551f396414ffcda  $candidate" | sha256sum -c -
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
