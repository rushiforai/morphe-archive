#!/usr/bin/env bash
# Package the exact MPP tested with patch.sh, without rebuilding it.
set -euo pipefail
cd "$(dirname "$0")/.."
file=build/antigravity.mpp
version=$(unzip -p "$file" META-INF/MANIFEST.MF | tr -d '\r' | sed -n 's/^Version: //p')
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+(-[a-z]+\.[0-9]+)?$ ]]
repo=https://github.com/ryuya0124/antigravity-microg-patches
name="antigravity-microg-patches-$version.mpp"
out="build/release/$version"
mkdir -p "$out"
# 元ファイルは変更せず、出力先のコピーにのみ署名を付与して冪等性を保つ。
cp "$file" "$out/$name"

signStage=""
tmpKeyFile=""
cleanup() {
  if [[ -n "$signStage" && -d "$signStage" ]]; then
    rm -rf -- "$signStage"
  fi
  if [[ -n "$tmpKeyFile" && -f "$tmpKeyFile" ]]; then
    rm -f -- "$tmpKeyFile"
  fi
}
trap cleanup EXIT

publicKey=""
keyPath="${MORPHE_SIGNING_KEY_FILE:-}"
if [[ -z "$keyPath" && -n "${MORPHE_SIGNING_KEY:-}" ]]; then
  umask 077
  tmpKeyFile=$(mktemp build/signing-key.XXXXXXXX)
  printf '%s\n' "$MORPHE_SIGNING_KEY" > "$tmpKeyFile"
  chmod 600 "$tmpKeyFile"
  keyPath="$tmpKeyFile"
fi

if [[ -n "$keyPath" ]]; then
  [[ -f "$keyPath" ]] || { echo "Signing key file not found: $keyPath" >&2; exit 1; }
  signStage=$(mktemp -d build/sign.XXXXXXXX)
  tools/kotlinc/bin/kotlinc scripts/SignBundle.kt -cp tools/morphe-desktop.jar -d "$signStage"
  signOut=$(java -cp "$signStage:tools/morphe-desktop.jar:tools/kotlinc/lib/kotlin-stdlib.jar" \
    SignBundleKt sign "$out/$name" "$keyPath")
  IFS=$'\t' read -r publicKey fingerprint <<< "$signOut"
  [[ -n "$publicKey" ]] || { echo "Failed to read bundle public key" >&2; exit 1; }
  echo "Signed $out/$name (fingerprint: $fingerprint)"
fi

cd "$out"
description="Run Antigravity on Android 13 and later with Morphe MicroG 8.0+ (with update notifications) or legacy microG RE 7.x automatically, with faster startup and full Morphe Manager support."
if [[ -n "$publicKey" ]]; then
  jq -n --arg ver "$version" --arg url "$repo/releases" --arg name "$name" \
    --arg now "$(date -u +%Y-%m-%dT%H:%M:%S)" --arg desc "$description" --arg pub "$publicKey" '{
    created_at: $now,
    version: $ver,
    description: $desc,
    download_url: ($url + "/download/v" + $ver + "/" + $name),
    page_url: ($url + "/tag/v" + $ver),
    public_key: $pub
  }' > patches-bundle.json
else
  jq -n --arg ver "$version" --arg url "$repo/releases" --arg name "$name" \
    --arg now "$(date -u +%Y-%m-%dT%H:%M:%S)" --arg desc "$description" '{
    created_at: $now,
    version: $ver,
    description: $desc,
    download_url: ($url + "/download/v" + $ver + "/" + $name),
    page_url: ($url + "/tag/v" + $ver)
  }' > patches-bundle.json
fi
shasum -a 256 "$name" patches-bundle.json > SHA256SUMS
shasum -a 256 -c SHA256SUMS
