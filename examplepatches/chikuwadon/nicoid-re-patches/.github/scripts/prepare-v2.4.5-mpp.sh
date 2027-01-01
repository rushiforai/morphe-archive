#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
grep -Fxq 'version = 2.4.5' gradle.properties
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
input="$w/patches-2.4.5.mpp"
python3 -B porting/history/archive.py file porting/revisions/v2.4.5-release/inputs/patches-2.4.5.mpp "$input"
bundle=patches/build/libs/patches-2.4.5.mpp
printf '%s  %s\n' de797b43c5bf5d5b15a71e4df3bdf11577925e194bc4f68556d44a4edb3cf37d "$input" | sha256sum --strict -c -
test ! -e "$bundle"
install -D -m 0644 "$input" "$bundle"
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.4.5
python3 - <<'PY'
import json
from pathlib import Path
p = Path("patches-list.json")
data = json.loads(p.read_text())
assert data["version"] == "2.4.4"
data["version"] = "2.4.5"
p.write_text(json.dumps(data, ensure_ascii=False, indent=2))
PY
python3 .github/scripts/verify-release-mpp.py record 2.4.5
python3 .github/scripts/verify-v2.4.5-prepared-release.py 2.4.5
