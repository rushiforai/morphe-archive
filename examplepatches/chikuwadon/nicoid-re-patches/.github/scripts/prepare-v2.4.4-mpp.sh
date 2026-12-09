#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
grep -Fxq 'version = 2.4.4' gradle.properties
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
revision=porting/revisions/v2.4.4-release
bundle=patches/build/libs/patches-2.4.4.mpp
test ! -e "$bundle"
curl --proto '=https' --proto-redir '=https' -fLsS --retry 3 --max-time 180 https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.4.3/patches-2.4.3.mpp -o "$work/dev0.mpp"
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$work" --smali-only
(cd "$revision/inputs" && sha256sum --strict -c SHA256SUMS)
for i in 1 2 3 4 5 6; do
    extra=()
    case "$i" in
        2|3) extra=("$revision/inputs/divider-dev$i.dex");;
        4) extra=("$revision/inputs/history-dev4.dex");;
    esac
    python3 "porting/revisions/v2.4.4-dev.$i/build_candidate.py" "$work/dev$((i-1)).mpp" "$work/smali" "${extra[@]}" "$work/dev$i.mpp"
done
mkdir -p "$(dirname "$bundle")"
python3 "$revision/promote.py" "$work/dev6.mpp" "$work/smali" "$bundle" "$work/promotion.json"
python3 .github/scripts/verify_android_mpp.py "$bundle" 2.4.4
python3 - <<'PY'
import json
from pathlib import Path
p = Path("patches-list.json")
data = json.loads(p.read_text())
assert data["version"] == "2.4.3"
data["version"] = "2.4.4"
p.write_text(json.dumps(data, ensure_ascii=False, indent=2))
PY
python3 .github/scripts/verify-release-mpp.py record 2.4.4
python3 .github/scripts/verify-v2.4.4-prepared-release.py 2.4.4
