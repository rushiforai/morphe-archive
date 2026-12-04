#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P); cd "$repo"
w=$(realpath -m "$1"); toolroot=$(realpath -m "$2")
rev="$repo/porting/revisions/v2.3.3-dev.26"
mkdir -p "$w/audit" "$w/delivery"
python3 .github/scripts/audit_predictive_back.py --self-test
python3 "$rev/test_back253.py"
base="$w/dev25.mpp"
if [[ -n "${GH_TOKEN:-}" ]] && timeout 90 gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/15729108651/zip > "$w/dev25.zip"; then
  python3 - "$w/dev25.zip" "$base" <<'PY'
import hashlib,sys
from pathlib import Path
from zipfile import ZipFile
with ZipFile(sys.argv[1]) as z:
    assert z.namelist()==["nicoid-re-v2.3.3-dev.25.mpp"] and z.testzip() is None
    data=z.read(z.namelist()[0])
assert hashlib.sha256(data).hexdigest()=="58522c3a05173e3406dd68ab63510f373b63683d29141e2ef980a8e7017b33b7"
Path(sys.argv[2]).write_bytes(data)
PY
else
  timeout 900 bash porting/revisions/v2.3.3-dev.25/build_candidate.sh "$w/previous" "$toolroot"
  cp "$w/previous/delivery/nicoid-re-v2.3.3-dev.25.mpp" "$base"
fi
echo "58522c3a05173e3406dd68ab63510f373b63683d29141e2ef980a8e7017b33b7  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.26.mpp"
python3 "$rev/back253.py" "$base" "$candidate" "$w/audit/verification.json"
python3 .github/scripts/verify_android_mpp.py "$candidate" 2.3.3-dev.26
python3 .github/scripts/verify_runtime_inventory.py "$candidate" 2.3.3-dev.26 | tee "$w/audit/runtime-inventory.txt"
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
