#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/../.." && pwd -P); cd "$root"
grep -Eq '^version[[:space:]]*=[[:space:]]*2[.]4[.]2[[:space:]]*$' gradle.properties
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
name=nicoid-re-v2.4.2-dev.9.mpp
export GH_TOKEN="${GH_TOKEN:-${GITHUB_TOKEN:-}}"
gh api repos/chikuwadon/nicoid-re-patches/actions/artifacts/16060290589/zip > "$w/approved.zip"
python3 - "$w" <<'PY'
import hashlib,sys
from pathlib import Path
from zipfile import ZipFile
w=Path(sys.argv[1])
name="nicoid-re-v2.4.2-dev.9.mpp"
with ZipFile(w/"approved.zip") as z:
    assert z.namelist()==[name] and z.testzip() is None
    data=z.read(name)
assert hashlib.sha256(data).hexdigest()=="30cd2f9c7f38bc875dfee367fc8692f37a1a910f90fcfe19004cb98567d3f583"
(w/name).write_bytes(data)
PY
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
bundle=patches/build/libs/patches-2.4.2.mpp
mkdir -p "$(dirname "$bundle")"
test ! -e "$bundle"
python3 porting/revisions/v2.4.2-release/promote.py "$w/$name" "$w/smali" "$bundle" "$w/promotion.json"
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.4.2
python3 .github/scripts/verify_runtime_inventory.py "$bundle" 2.4.2
python3 - <<'PY'
import json
from pathlib import Path
p=Path("patches-list.json")
data=json.loads(p.read_text(encoding="utf-8"))
assert data["version"] in ("2.4.1","2.4.2")
data["version"]="2.4.2"
p.write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding="utf-8")
PY
python3 .github/scripts/verify-release-mpp.py record 2.4.2
python3 .github/scripts/verify-v2.4.2-prepared-release.py 2.4.2
