#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "$2")
rev="$repo/porting/revisions/v2.3.3-dev.39"
mkdir -p "$w/audit" "$w/delivery"
python3 .github/scripts/audit_predictive_back.py --self-test
python3 porting/revisions/v2.3.3-dev.38/test_back265.py
python3 "$rev/test_dispatch266.py"
base="$w/dev38.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15801651960/zip > "$w/dev38.zip"; then
  python3 - "$w/dev38.zip" "$base" <<'PY'
import hashlib,sys
from pathlib import Path
from zipfile import ZipFile
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.38.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="4b65145a1629c1e58c745d9fc4ea9370553c2f2d8a0c84fed7547d269d0f10f5"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 900 bash porting/revisions/v2.3.3-dev.11/build_candidate.sh "$w/previous" "$toolroot" 2.3.3-dev.38
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.38.mpp" "$base"
fi
echo "4b65145a1629c1e58c745d9fc4ea9370553c2f2d8a0c84fed7547d269d0f10f5  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.39.mpp"
python3 "$rev/overlay266.py" "$base" "$candidate" "$w/audit/verification.json" "$w/audit/back-scope.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.39
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.39 | tee "$w/audit/runtime-inventory.txt"
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
