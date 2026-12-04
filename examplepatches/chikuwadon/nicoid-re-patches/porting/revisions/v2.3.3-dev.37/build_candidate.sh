#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "$2")
rev="$repo/porting/revisions/v2.3.3-dev.37"
mkdir -p "$w/audit" "$w/delivery"
python3 .github/scripts/audit_predictive_back.py --self-test
python3 "$rev/test_back264.py"
base="$w/dev36.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15797050378/zip > "$w/dev36.zip"; then
  python3 - "$w/dev36.zip" "$base" <<'PY'
import hashlib,sys
from pathlib import Path
from zipfile import ZipFile
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.36.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="c0474a67dc96521dc3f97ce7d205bfa815406221c92c29816febc127288dd63d"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 900 bash porting/revisions/v2.3.3-dev.11/build_candidate.sh "$w/previous" "$toolroot" 2.3.3-dev.36
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.36.mpp" "$base"
fi
echo "c0474a67dc96521dc3f97ce7d205bfa815406221c92c29816febc127288dd63d  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.37.mpp"
python3 "$rev/back264.py" "$base" "$candidate" "$w/audit/verification.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.37
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.37 | tee "$w/audit/runtime-inventory.txt"
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
