#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "$2")
rev="$repo/porting/revisions/v2.3.3-dev.38"
mkdir -p "$w/audit" "$w/delivery"
python3 .github/scripts/audit_predictive_back.py --self-test
python3 "$rev/test_back265.py"
base="$w/dev37.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15799750567/zip > "$w/dev37.zip"; then
  python3 - "$w/dev37.zip" "$base" <<'PY'
import hashlib,sys
from pathlib import Path
from zipfile import ZipFile
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.37.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="ac1f4cf10e3c18b53aa45c1ae63aad906321376163eda1c456101a31bae20b37"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 900 bash porting/revisions/v2.3.3-dev.11/build_candidate.sh "$w/previous" "$toolroot" 2.3.3-dev.37
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.37.mpp" "$base"
fi
echo "ac1f4cf10e3c18b53aa45c1ae63aad906321376163eda1c456101a31bae20b37  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.38.mpp"
python3 "$rev/overlay265.py" "$base" "$candidate" "$w/audit/verification.json" "$w/audit/back-scope.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.38
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.38 | tee "$w/audit/runtime-inventory.txt"
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
