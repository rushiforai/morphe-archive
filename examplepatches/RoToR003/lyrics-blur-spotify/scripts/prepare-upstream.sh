#!/usr/bin/env bash
# Prepare the upstream southstar21-patches checkout so the produced .mpp bundle contains
# ONLY this repository's patches — never upstream's own patches (instagram / spotify /
# youtubemusic), which this repository does not author and must not claim.
#
# What it does, in-place, inside the given directory:
#   1. deletes upstream patch sources except Spotify's shared/ (target constants),
#   2. deletes ALL upstream extension sources (module skeletons stay, so gradle stays happy),
#   3. rewrites the bundle attribution block in patches/build.gradle.kts
#      (about { name/description/source/author/website }) to this repository.
#
# The build toolchain itself (morphe gradle plugin, build logic) comes from upstream and
# carries no patch code.
#
# Usage: scripts/prepare-upstream.sh [path-to-upstream-checkout]   (default: southstar21-patches)
set -euo pipefail

DEST="${1:-southstar21-patches}"
PATCHES_ROOT="$DEST/patches/src/main/kotlin/app/southstar21/patches"

if [ ! -d "$DEST" ]; then
  echo "error: $DEST does not exist (clone southstar21-patches first)" >&2
  exit 2
fi

# 1) Patches: keep only Spotify's shared/ (AppTarget constants / fingerprints used to
#    compile against the target list). Drop every upstream patch.
rm -rf "$PATCHES_ROOT/instagram" "$PATCHES_ROOT/youtubemusic"
find "$PATCHES_ROOT/spotify" -mindepth 1 -maxdepth 1 -type d ! -name shared -exec rm -rf {} +
echo "Upstream patch sources removed (kept: spotify/shared):"
find "$PATCHES_ROOT" -mindepth 1 -type f | sort

# 2) Extensions: drop upstream extension sources, but KEEP each module's
#    src/main/AndroidManifest.xml (Android library modules fail without it).
#    The manifests are stashed outside extensions/*/src before the wipe.
MANIFEST_STASH="$DEST/.extension-manifests"
mkdir -p "$MANIFEST_STASH"
for manifest in "$DEST"/extensions/*/src/main/AndroidManifest.xml; do
  [ -f "$manifest" ] || continue
  module=$(basename "$(dirname "$(dirname "$(dirname "$manifest")")")")
  mkdir -p "$MANIFEST_STASH/$module"
  cp "$manifest" "$MANIFEST_STASH/$module/AndroidManifest.xml"
done
rm -rf "$DEST"/extensions/*/src
for module_dir in "$MANIFEST_STASH"/*; do
  [ -d "$module_dir" ] || continue
  module=$(basename "$module_dir")
  mkdir -p "$DEST/extensions/$module/src/main"
  cp "$module_dir/AndroidManifest.xml" "$DEST/extensions/$module/src/main/AndroidManifest.xml"
done
rm -rf "$MANIFEST_STASH"
echo "Upstream extension sources removed; manifests kept."

# 3) Rewrite bundle attribution (the `patches { about { ... } }` block).
python3 - "$DEST/patches/build.gradle.kts" <<'EOF'
import pathlib
import re
import sys

path = pathlib.Path(sys.argv[1])
text = path.read_text(encoding="utf-8")
about = (
    "    about {\n"
    '        name = "RoToR003\'s Patches"\n'
    '        description = "Unofficial Morphe patches for Spotify 9.2.4.2644. Built from github.com/RoToR003/lyrics-blur-spotify; see the repository README."\n'
    '        source = "https://github.com/RoToR003/lyrics-blur-spotify"\n'
    '        author = "RoToR003"\n'
    '        contact = "na"\n'
    '        website = "https://github.com/RoToR003/lyrics-blur-spotify"\n'
    '        license = "GPLv3"\n'
    "    }"
)
new, count = re.subn(r"    about \{[^}]*\}", lambda _: about, text, count=1, flags=re.S)
if count != 1:
    sys.exit("error: could not locate the `about { ... }` block in patches/build.gradle.kts — upstream changed it; refusing to build with upstream attribution")
path.write_text(new, encoding="utf-8")
print("Bundle attribution rewritten to RoToR003/lyrics-blur-spotify")
EOF
