#!/usr/bin/env bash
set -euo pipefail
# Called from the repo root after exact dev.2 reconstruction and verification.
w=$(realpath "$1")
repo=$(pwd)
rev="$repo/porting/revisions/v2.3.2-dev.3"
r="$repo/porting/revisions/v2.3.0-release"
sdk_project="$r/cast-framework-integration"
base="$w/delivery/nicoid-re-v2.3.2-dev.2.mpp"
audit="$w/r8-integration-audit"
mkdir -p "$audit"
# Fail before costly SDK builds if the source provenance cannot be produced.
base_commit=0368a4b653147e0f5051aa4caac47da2a9f6649f
git cat-file -e "$base_commit^{commit}"
git merge-base --is-ancestor "$base_commit" HEAD
git diff --no-ext-diff --binary "$base_commit" HEAD > "$audit/source.diff"
test -s "$audit/source.diff"
python3 "$rev/test_integration.py"
python3 "$repo/porting/revisions/v2.3.2-dev.2/test_r8_audit.py"
python3 "$rev/integrate_cast.py" rules "$base" "$audit/external-keep.pro" "$audit/keep-roots.json"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
test -n "$sdk"
aapt="$sdk/build-tools/36.0.0/aapt2"
if [[ ! -x "$aapt" ]]; then sdkmanager --install 'build-tools;36.0.0'; fi
./gradlew -p "$sdk_project" -PnicoidResolvedActivity --no-daemon --console=plain clean exportCastRuntime assembleRelease 2>&1 | tee "$audit/d8-build.log"
mapfile -t baseline < <(find "$sdk_project/build/outputs/apk/release" -type f -name '*.apk')
test "${#baseline[@]}" -eq 1
cp "${baseline[0]}" "$w/d8-donor.apk"
cp -a "$sdk_project/build/cast-runtime" "$w/d8-runtime"
./gradlew -p "$sdk_project" -PnicoidResolvedActivity -PnicoidR8Audit \
    "-PnicoidR8ExternalRules=$audit/external-keep.pro" --no-daemon --console=plain clean exportCastRuntime assembleRelease 2>&1 | tee "$audit/r8-build.log"
mapfile -t optimized < <(find "$sdk_project/build/outputs/apk/release" -type f -name '*.apk')
test "${#optimized[@]}" -eq 1
r8="${optimized[0]}"
mapping="$sdk_project/build/outputs/mapping/release"
for name in mapping.txt usage.txt seeds.txt configuration.txt; do
    if [[ -f "$mapping/$name" ]]; then cp "$mapping/$name" "$audit/"; fi
done
python3 "$repo/porting/revisions/v2.3.2-dev.2/audit_r8_donor.py" \
    "$w/d8-donor.apk" "$r8" "$w/d8-runtime" "$sdk_project/build/cast-runtime" "$mapping/mapping.txt" "$audit/r8-donor.json"
python3 "$rev/verify_resources.py" "$aapt" "$base" "$w/d8-donor.apk" "$r8" "$audit/resource-ids.json"
python3 "$rev/integrate_cast.py" integrate "$base" "$w/d8-donor.apk" "$r8" "$w/smali" "$w/cast-r8.zip" "$audit/integration.json"
python3 "$r/tools/stage.py" "$w/smali" "$w/dev3-resources" 2.3.2-dev.3 "$w/cast-r8.zip" "$audit/integration.json"
candidate="$w/nicoid-re-v2.3.2-dev.3.mpp"
python3 "$r/pack.py" "$w/dev3-resources" "$w/compiled" "$candidate" 2.3.2-dev.3
python3 "$repo/.github/scripts/verify_android_mpp.py" "$candidate" 2.3.2-dev.3
python3 "$rev/verify_candidate.py" "$base" "$candidate" "$w/smali" "$audit/integration.json" "$audit/verification.json"
# No candidate is delivered before all the gates above pass.
mkdir "$w/dev3-delivery"
# Keep the user-facing ZIP MPP-only. Every verification report, source diff
# and the digest remain in the separately uploaded audit artifact.
cp "$candidate" "$w/dev3-delivery/"
(cd "$w/dev3-delivery" && sha256sum *.mpp) > "$audit/SHA256SUMS"
test "$(find "$w/dev3-delivery" -maxdepth 1 -type f | wc -l)" -eq 1
(cd "$w/dev3-delivery" && sha256sum -c "$audit/SHA256SUMS")
