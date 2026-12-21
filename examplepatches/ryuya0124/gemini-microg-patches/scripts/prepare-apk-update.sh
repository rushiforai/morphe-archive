#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/lib/common.sh"
source "$ROOT/scripts/lib/files.sh"
umask 077

usage() {
  fail "Usage: $0 BASELINE.apk {CANDIDATE.apk | --download HTTPS_URL SHA256} [--verify]"
}

[[ $# -ge 2 ]] || usage
baseline=$1
shift
require_file "$baseline"
scratch="$(mktemp -d "$BUILD_DIR/update.XXXXXX")"
trap 'rm -f -- "$scratch/candidate.apk" "$scratch/info" "$scratch/certificates"; rmdir -- "$scratch"' EXIT

if [[ "$1" == --download ]]; then
  [[ $# -ge 3 && "$2" == https://* && "$3" =~ ^[0-9a-fA-F]{64}$ ]] || usage
  url=$2
  expected="$(printf '%s' "$3" | tr '[:upper:]' '[:lower:]')"
  shift 3
  candidate="$scratch/candidate.apk"
  curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https' \
    --connect-timeout 15 --max-time 900 --max-filesize 1610612736 --output "$candidate" -- "$url"
  [[ "$(sha256_file "$candidate")" == "$expected" ]] || fail 'Downloaded APK SHA-256 mismatch'
else
  candidate=$1
  shift
fi
[[ $# -eq 0 || ( $# -eq 1 && "$1" == --verify ) ]] || usage
require_file "$candidate"

build_tools="${ANDROID_BUILD_TOOLS:-$ANDROID_HOME/build-tools/36.0.0}"
require_file "$build_tools/aapt2"
require_file "$build_tools/apksigner"

apk_metadata() {
  local apk=$1 package version code min_sdk target_sdk native_code requires_split
  "$build_tools/aapt2" dump badging "$apk" > "$scratch/info"
  package="$(sed -n "s/^package: name='\([^']*\)'.*/\1/p" "$scratch/info")"
  version="$(sed -n "s/^package: .*versionName='\([^']*\)'.*/\1/p" "$scratch/info")"
  code="$(sed -n "s/^package: .*versionCode='\([0-9]*\)'.*/\1/p" "$scratch/info")"
  min_sdk="$(sed -nE "s/^(minSdkVersion|sdkVersion):'([0-9]+)'.*/\2/p" "$scratch/info")"
  target_sdk="$(sed -n "s/^targetSdkVersion:'\([0-9]*\)'.*/\1/p" "$scratch/info")"
  native_code="$(sed -n "s/^native-code: //p" "$scratch/info" | tr -d "'")"
  [[ "$package" =~ ^com\.google\.android\.(googlequicksearchbox|apps\.bard)$ ]] || fail "Unsupported APK package: $package"
  [[ "$version" =~ ^[0-9][0-9A-Za-z.]*(-release)?$ && -n "$code" && -n "$min_sdk" ]] || fail 'Cannot read APK version or minimum SDK'
  if grep -Eq "^package: .* split='" "$scratch/info"; then fail 'Pass the base APK'; fi
  "$build_tools/aapt2" dump xmltree "$apk" --file AndroidManifest.xml > "$scratch/info"
  requires_split=false
  if grep -Eq 'A: .*:requiredSplitTypes\([^)]*\)="[^"]+"|A: .*:isSplitRequired\([^)]*\)=(true|-1|0xffffffff)|E: uses-split' "$scratch/info"; then
    requires_split=true
  fi
  "$build_tools/apksigner" verify --print-certs "$apk" > "$scratch/certificates"
  jq -n --arg package "$package" --arg version "$version" --arg code "$code" \
    --argjson minSdk "$min_sdk" --arg targetSdk "$target_sdk" --arg abi "$native_code" \
    --argjson requiresSplit "$requires_split" --arg sha "$(sha256_file "$apk")" \
    --arg signers "$(sed -n 's/^Signer.* certificate SHA-256 digest: \([a-f0-9]*\)$/\1/p' "$scratch/certificates" | sort -u)" '
    {packageName:$package, versionName:$version, versionCode:$code, minSdk:$minSdk,
      targetSdk:(($targetSdk | tonumber?) // null), nativeCode:($abi | split(" ") | map(select(length > 0))),
      requiresSplit:$requiresSplit, sha256:$sha, signers:($signers | split("\n") | map(select(length == 64)))}'
}

old_info="$(apk_metadata "$baseline")"
new_info="$(apk_metadata "$candidate")"
package="$(jq -er '.packageName' <<< "$new_info")"
version="$(jq -er '.versionName' <<< "$new_info")"
code="$(jq -er '.versionCode' <<< "$new_info")"
sha="$(jq -er '.sha256' <<< "$new_info")"
app=google
[[ "$package" != com.google.android.apps.bard ]] || app=gemini
old_version="$(jq -er '.versionName' <<< "$old_info")"
old_profile="$ROOT/docs/versions/$package/$old_version.json"
require_file "$old_profile"
recorded_base() {
  jq -e --argjson input "$1" --arg base "$app-base" '
    .packageName == $input.packageName and .versionName == $input.versionName and .versionCode == $input.versionCode
    and any(.inputSha256 | to_entries[];
      (.key == ($base + ".apk") or (.key | startswith($base + "-"))) and .value == $input.sha256)
  ' "$2" >/dev/null
}
recorded_base "$old_info" "$old_profile" || fail 'Baseline must match a checked-in base APK SHA-256'
jq -ne --argjson old "$old_info" --argjson new "$new_info" '
  $old.packageName == $new.packageName and ($new.signers | length > 0)
  and (($new.signers - $old.signers) | length == 0)
' >/dev/null || fail 'Candidate package or signing certificate differs from the baseline'

report="$ROOT/local/apk-updates/$app-$version-$code-${sha:0:12}"
mkdir -p "$report"
jq -n --argjson baseline "$old_info" --argjson candidate "$new_info" \
  '{baseline:$baseline,candidate:$candidate}' > "$report/metadata.json"
if [[ "$candidate" == "$scratch/candidate.apk" && ! -f "$report/candidate.apk" ]]; then
  cp -- "$candidate" "$report/candidate.apk"
fi

cat > "$report/REPORT.md" <<EOF
# $package $version

| APK | versionName | versionCode | minSdk | SHA-256 |
| --- | --- | ---: | ---: | --- |
| Baseline | $(jq -r '.versionName' <<< "$old_info") | $(jq -r '.versionCode' <<< "$old_info") | $(jq -r '.minSdk' <<< "$old_info") | $(jq -r '.sha256' <<< "$old_info") |
| Candidate | $version | $code | $(jq -r '.minSdk' <<< "$new_info") | $sha |

The APK signature verified and the signing certificates match the recorded baseline.

- Native ABI: $(jq -r '.nativeCode | if length == 0 then "none in base" else join(", ") end' <<< "$new_info")
- Required resource or ABI splits: $(jq -r '.requiresSplit' <<< "$new_info")

Before copying a profile, check the Manager minimum SDK and ABI against all supported variants of this version code. Use the lowest verified SDK across those variants.

## DexKit comparison
EOF

for input in old new; do
  apk="$baseline"
  [[ "$input" == old ]] || apk="$candidate"
  "$ROOT/scripts/discover-hooks.sh" "$apk" > "$report/$input-discovery.log" 2>&1 || fail "DexKit failed: $report/$input-discovery.log"
  discovery="$(sed -nE 's/^(Cached discovery|Discovery report): (.*)$/\2/p' "$report/$input-discovery.log" | tail -1)"
  require_file "$discovery"
  cp -- "$discovery" "$report/$input.json"
done
bash "$ROOT/scripts/compare-discovery.sh" "$report/old.json" "$report/new.json" > "$report/hook-diff.txt"
{
  printf '\n[Candidate differences](hook-diff.txt) · [Previous candidates](old.json) · [Current candidates](new.json)\n'
  printf '\nReview DEX instructions, branches, registers and match counts before adding a profile.\n'
  # Keep manual results separate from REPORT.md, which --verify regenerates.
  printf '\n## Runtime verification\n\nRecord each app pair and MPP separately. Static checks do not cover these tests.\n\n'
} >> "$report/REPORT.md"
printf 'REPORT %s\n' "$report/REPORT.md"
for issues in 13 15-16; do
  name="issue-$issues-regression.md"
  checklist="$report/$name"
  if [[ ! -e "$checklist" ]]; then
    cp "$ROOT/docs/templates/$name" "$checklist"
  fi
  printf -- '- [Issue #%s checklist](%s)\n' "$issues" "$name" >> "$report/REPORT.md"
  printf 'CHECKLIST %s\n' "$checklist"
done

if [[ $# -eq 1 ]]; then
  profile="$ROOT/docs/versions/$package/$version.json"
  require_file "$profile"
  recorded_base "$new_info" "$profile" || fail 'Candidate does not match the registered APK checksum'
  (
    "$ROOT/scripts/compile-patches.sh"
    "$ROOT/scripts/check-hook-profiles.sh"
    "$ROOT/scripts/patch-apk.sh" "$candidate" "$report/patched-unsigned.apk" "$report/result.json" \
      -p "$BUILD_DIR/gemini-patches.jar"
    if [[ "$app" == google ]]; then
      "$ROOT/scripts/verify-apks.sh" "$candidate" "$report/patched-unsigned.apk"
      if jq -e '.hooks.GEMINI_TASK_SWITCH.enabled == true' "$profile" >/dev/null; then
        classpath="$MORPHE:$BUILD_DIR/gemini-patches.jar"
        "$KOTLINC" "$ROOT/scripts/kotlin/VerifyTaskModeSwitch.kt" -cp "$classpath" -d "$BUILD_DIR/VerifyTaskModeSwitch.jar"
        "$JAVA" -cp "$BUILD_DIR/VerifyTaskModeSwitch.jar:$classpath" VerifyTaskModeSwitchKt \
          "$candidate" "$report/patched-unsigned.apk"
      fi
    else
      "$ROOT/scripts/verify-clone-contract.sh" "$candidate" "$report/patched-unsigned.apk"
    fi
  ) > "$report/verify.log" 2>&1 || fail "Patch verification failed: $report/verify.log"
  printf '\n## Patch verification\n\nPatch and static checks passed. See [verify.log](verify.log).\n' >> "$report/REPORT.md"
  if [[ "$(jq -r '.requiresSplit' <<< "$new_info")" == true ]]; then
    printf '\nThis check covers the base APK. Use the complete split set for installation tests.\n' >> "$report/REPORT.md"
  fi
  printf 'VERIFIED %s\n' "$report/patched-unsigned.apk"
fi
