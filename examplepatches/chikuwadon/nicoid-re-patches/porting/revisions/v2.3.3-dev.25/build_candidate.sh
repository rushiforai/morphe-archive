#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "$2")
rev="$repo/porting/revisions/v2.3.3-dev.25"
mkdir -p "$w/audit" "$w/delivery"
python3 "$rev/test_back252.py"
base="$w/dev24.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15724203126/zip > "$w/dev24.zip";then
  python3 - "$w/dev24.zip" "$base" <<'PY'
import hashlib,sys
from zipfile import ZipFile
from pathlib import Path
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.24.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="188df7af2f8c422fac6e5f519f29c2ac4783930f082698d47dfa06d865371758"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 600 bash porting/revisions/v2.3.3-dev.11/build_candidate.sh "$w/previous" "$toolroot" 2.3.3-dev.24
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.24.mpp" "$base"
fi
echo "188df7af2f8c422fac6e5f519f29c2ac4783930f082698d47dfa06d865371758  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.25.mpp"
python3 "$rev/overlay.py" "$base" "$candidate" "$w/audit/verification.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.25
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.25 | tee "$w/audit/runtime-inventory.txt"
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
