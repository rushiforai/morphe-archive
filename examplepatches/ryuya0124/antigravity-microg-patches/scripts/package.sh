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
cp "$file" "$out/$name"
cd "$out"
jq -n --arg ver "$version" --arg url "$repo/releases" --arg name "$name" --arg now "$(date -u +%Y-%m-%dT%H:%M:%S)" '{
  created_at: $now, version: $ver,
  description: "Run Antigravity on Android 13+ with Morphe MicroG 8.0+ (with in-app update notifications) or legacy microG RE 7.x automatically, with faster startup and multi-variant support.",
  download_url: ($url + "/download/v" + $ver + "/" + $name),
  page_url: ($url + "/tag/v" + $ver)
}' > patches-bundle.json
shasum -a 256 "$name" patches-bundle.json > SHA256SUMS
shasum -a 256 -c SHA256SUMS
