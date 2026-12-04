#!/usr/bin/env bash
set -euo pipefail
repo=$(cd "$(dirname "$0")/../../.." && pwd -P)
cd "$repo"
w=$(realpath -m "$1")
toolroot=$(realpath -m "${2:-$w}")
rev="$repo/porting/revisions/v2.3.3-dev.1"
mkdir -p "$w/audit" "$w/delivery"
python3 porting/tests/VerifyCanonicalHelpers.py
python3 "$rev/test_overlay.py"
python3 "$repo/porting/revisions/v2.3.0-release/tools/prepare_ci.py" "$toolroot" --smali-only
base="$w/published-v2.3.2.mpp"
curl --proto '=https' --proto-redir '=https' -fLsS --retry 3 --retry-delay 2 --max-time 180 \
    https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.3.2/patches-2.3.2.mpp -o "$base"
echo "ac08a83565978efd51194d4f70ded3515d2c7ae7de776dbb8f5f0152096fd48a  $base" | sha256sum -c -
candidate="$w/delivery/nicoid-re-v2.3.3-dev.1.mpp"
python3 "$rev/overlay.py" "$base" "$toolroot/smali" "$candidate" "$w/audit/verification.json"
python3 "$repo/.github/scripts/verify_android_mpp.py" "$candidate" 2.3.3-dev.1
(cd "$w/delivery" && sha256sum *.mpp) > "$w/audit/SHA256SUMS"
(cd "$w/delivery" && sha256sum -c "$w/audit/SHA256SUMS")
test "$(find "$w/delivery" -maxdepth 1 -type f | wc -l)" -eq 1
