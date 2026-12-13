#!/usr/bin/env bash
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
cd "$here/../../.."
base=porting/revisions/v2.4.5-release/inputs/patches-2.4.5.mpp
src=porting/revisions/v2.0.0-dev.1
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
python3 .github/scripts/verify_android_mpp.py "$1" "${2:-2.4.6-dev.1}"
python3 porting/tests/VerifyLegacyImageFormats191.py "$base" "$1"
python3 "$here/rows.py"
if [[ -n "${ECJ:-}" ]]; then
    compiler=(java -jar "$ECJ" -17 -proc:none)
else
    compiler=(javac --release 17 -proc:none)
fi
"${compiler[@]}" -d "$w" "$src"/java/e/e/a/Hls{Blank,Full}SegmentPolicy.java \
    "$src"/tests/Hls{Blank,Full}SegmentPolicyTest.java "$here/PolicyCheck.java"
for test in HlsBlankSegmentPolicyTest HlsFullSegmentPolicyTest PolicyCheck; do
    java -Xmx256m -cp "$w" "e.e.a.$test"
done
