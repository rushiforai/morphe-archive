#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
dest="$root/patches/src/main/resources/blinkit/osm"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
cd "$work"
# Keep executable code local to the APK: never fetch JavaScript at runtime.
# npm verifies registry package integrity while downloading the pinned release.
npm pack maplibre-gl@5.24.1 --ignore-scripts --silent
tar -xzf maplibre-gl-5.24.1.tgz
install -m 0644 package/dist/maplibre-gl.js "$dest/maplibre-gl.js"
install -m 0644 package/dist/maplibre-gl.css "$dest/maplibre-gl.css"
if [ -f package/LICENSE.txt ]; then
  install -m 0644 package/LICENSE.txt "$dest/LICENSE.txt"
else
  install -m 0644 package/LICENSE "$dest/LICENSE.txt"
fi
test -s "$dest/maplibre-gl.js"
test -s "$dest/maplibre-gl.css"
test -s "$dest/LICENSE.txt"
