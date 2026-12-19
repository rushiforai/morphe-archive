#!/usr/bin/env bash
# Assemble the public repo from the private source tree.
# Usage: scripts/assemble.sh <path to maps-ev/patches/patch> [destination]
# Copies only the allowed files, then overlays README/NOTICE/.github/patches-bundle.json.
set -euo pipefail

SRC="${1:?usage: $0 <maps-ev/patches/patch> [dest]}"
SRC="$(cd "$SRC" && pwd)"
HERE="$(cd "$(dirname "$0")/.." && pwd)"   # public repo with overlay files
DEST="${2:-$HERE}"
mkdir -p "$DEST"
DEST="$(cd "$DEST" && pwd)"

copy_dir() {
  local d="$1"
  [ -d "$SRC/$d" ] || { echo "missing dir: $SRC/$d" >&2; exit 1; }
  rm -rf "$DEST/$d"
  rsync -a \
    --exclude 'build/' --exclude '.gradle/' --exclude '.idea/' --exclude '.kotlin/' \
    --exclude 'local.properties' --exclude '*.apk' --exclude '*.apks' --exclude '*.xapk' \
    --exclude '*.jks' --exclude '*.keystore' --exclude '*.log' --exclude '.env' \
    "$SRC/$d/" "$DEST/$d/"
}

for d in patches extensions core support gradle; do copy_dir "$d"; done

for f in gradlew gradlew.bat settings.gradle.kts build.gradle.kts gradle.properties; do
  if [ -f "$SRC/$f" ]; then cp "$SRC/$f" "$DEST/$f"; else echo "warning: $f not found" >&2; fi
done
chmod +x "$DEST/gradlew" 2>/dev/null || true

if [ -f "$SRC/LICENSE" ]; then cp "$SRC/LICENSE" "$DEST/LICENSE"
elif [ -f "$SRC/../LICENSE" ]; then cp "$SRC/../LICENSE" "$DEST/LICENSE"
else echo "ERROR: LICENSE not found in $SRC or its parent" >&2; exit 1; fi

if [ "$DEST" != "$HERE" ]; then
  cp "$HERE/README.md" "$HERE/NOTICE" "$HERE/patches-bundle.json" "$HERE/PUBLISH-CHECKLIST.md" "$DEST/"
  mkdir -p "$DEST/.github" "$DEST/scripts"
  cp -r "$HERE/.github/." "$DEST/.github/"
  cp "$HERE/scripts/assemble.sh" "$DEST/scripts/"
fi

cat > "$DEST/.gitignore" <<'EOF'
build/
.gradle/
.idea/
.kotlin/
local.properties
*.apk
*.apks
*.xapk
*.jks
*.keystore
*.log
.env
EOF

echo "== safety scan =="
find "$DEST" \( -name '*.apk' -o -name '*.apks' -o -name '*.xapk' -o -name '*.jks' -o -name '*.keystore' \) -print
grep -rInE '[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[a-z]{2,}|\+39 ?[0-9]{6,}|\+34 ?[0-9]{6,}' \
  --exclude-dir=.git --exclude-dir=build "$DEST" | grep -v 'noreply' || true
echo "Assembled into $DEST. Now go through PUBLISH-CHECKLIST.md."
