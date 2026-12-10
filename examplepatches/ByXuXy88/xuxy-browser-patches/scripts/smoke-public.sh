#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${MORPHE_ENGINE:?Path to Morphe Desktop 2.6.3}"
: "${FIREFOX_ARM64_APK:?Path to Mozilla archive Firefox 161.0.1 ARM64}"
: "${FIREFOX_X64_APK:?Path to Mozilla archive Firefox 161.0.1 x86_64}"
python3 - <<'PY'
import json
patches=json.load(open('patches-list.json'))['patches']
assert len(patches)==12 and not any(p['default'] for p in patches), patches
assert all(p['compatiblePackages'][0]['packageName']=='org.mozilla.firefox' for p in patches)
PY
mapfile -t picks < <(python3 -c 'import json; print("\n".join("-e="+p["name"] for p in json.load(open("patches-list.json"))["patches"]))')
for arch in arm64 x86_64; do
  apk="$FIREFOX_ARM64_APK"; [[ "$arch" != x86_64 ]] || apk="$FIREFOX_X64_APK"
  java -Xmx4g -jar "$MORPHE_ENGINE" patch --unsigned --validate \
    "--temporary-files-path=build-lab/smoke-$arch" "--result-file=build-lab/smoke-$arch.json" \
    "--out=build-lab/smoke-$arch.apk" "-p=patches/build/libs/patches-0.1.0.mpp" "${picks[@]}" "$apk" \
    > "build-lab/smoke-$arch.log" 2>&1 || { tail -60 "build-lab/smoke-$arch.log"; exit 1; }
  python3 - "build-lab/smoke-$arch.json" <<'PY'
import json,sys
report=json.load(open(sys.argv[1]))
patches=json.load(open('patches-list.json'))['patches']
assert report['success'] and not report['failedPatches'],report
assert set(report['appliedPatches'])=={p['name'] for p in patches},report
print(sys.argv[1]+': all 12 selectable patches built')
PY
done
