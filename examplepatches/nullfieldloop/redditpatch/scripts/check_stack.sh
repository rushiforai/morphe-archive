#!/usr/bin/env bash
set -euo pipefail

# Checks that redditpatch stacks cleanly on MorpheApp/morphe-patches, the way Morphe Manager applies them: every
# default patch of both bundles. For each Reddit .apkm given (or INPUT_APKM), it patches three times:
#
#   1. MorpheApp defaults only        2. redditpatch defaults only        3. both, plus MorpheApp's Clone app
#
# It fails if any patch fails in any run, and lists the Reddit methods that both bundles change (from runs 1 and 2).
# Those overlaps are where the two bundles can undo or break each other, so check each one on a device.
#
# Usage: scripts/check_stack.sh [reddit.apkm ...]
# Needs: ./gradlew :patches:buildAndroid first, Java 21, and the morphe-desktop jar and MorpheApp .mpp (see below).

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MORPHE_JAR="${MORPHE_JAR:-/home/ramon/.t3/projects/rifpatch/test/.cache/morphe-desktop-2.6.4-dev.1-all.jar}"
MORPHE_MPP="${MORPHE_MPP:-/home/ramon/.t3/projects/rifpatch/test/.cache/morphe-data/patches/MorpheApp-morphe-patches/v2.5.0__patches-2.5.0.mpp}"
REDDITPATCH_VERSION="$(sed -n 's/^version *= *//p' "$REPO_ROOT/gradle.properties" | tr -d '[:space:]')"
REDDITPATCH_MPP="${REDDITPATCH_MPP:-$REPO_ROOT/patches/build/libs/patches-$REDDITPATCH_VERSION.mpp}"
WORK_DIR="${WORK_DIR:-$REPO_ROOT/test/output/stack-check}"

JAVA21="${JAVA21:-$(find /usr/lib/jvm "$HOME/.local" -maxdepth 3 -name java 2>/dev/null | grep 21 | head -n 1 || true)}"
if [[ -z "$JAVA21" ]]; then
  echo "Error: Java 21 binary not found. Set JAVA21=/path/to/java." >&2
  exit 1
fi
for f in "$MORPHE_JAR" "$MORPHE_MPP" "$REDDITPATCH_MPP"; do
  [[ -f "$f" ]] || { echo "Error: $f not found. (redditpatch: ./gradlew :patches:buildAndroid)" >&2; exit 1; }
done

# dexlib2 and guava from the Gradle cache, for DexDiff.java.
DEXLIB_CP="${DEXLIB_CP:-$(find "$HOME/.gradle/caches/modules-2/files-2.1" \( -name 'smali-dexlib2-*.jar' -o -name 'guava-*-jre.jar' \) \
  ! -name '*sources*' 2>/dev/null | sort | tr '\n' ':')}"
[[ -n "$DEXLIB_CP" ]] || { echo "Error: dexlib2 not found in the Gradle cache. Run a Gradle build first." >&2; exit 1; }

if [[ $# -gt 0 ]]; then INPUTS=("$@"); else INPUTS=("${INPUT_APKM:-/home/ramon/reddit/com.reddit.frontpage_2026.49.0-2649050_3arch_6dpi_23lang_019b073853f580d4ee34190ec4021ef8_apkmirror.com.apkm}"); fi

mkdir -p "$WORK_DIR"
status=0

patch_run() { # name log out args...
  local name="$1" log="$2" out="$3"; shift 3
  if ! "$JAVA21" -jar "$MORPHE_JAR" patch "$@" --force --out "$out" "$INPUT" >"$log" 2>&1 \
    || grep -qE '^ERROR: Failed' "$log"; then
    echo "  FAIL  $name: $(grep -E '^ERROR: (Failed|Patching aborted)' "$log" | head -5 | tr '\n' ' ')"
    status=1
    return 1
  fi
  echo "  ok    $name: $(grep -c '^INFO: Applied' "$log") patches applied"
}

for INPUT in "${INPUTS[@]}"; do
  label="$(basename "$INPUT" | sed -E 's/^com\.reddit\.frontpage_//; s/_.*//; s/\.apkm$//')"
  dir="$WORK_DIR/$label"
  mkdir -p "$dir"
  echo "== $label"

  patch_run "MorpheApp defaults" "$dir/morphe.log" "$dir/morphe.apk" --patches "$MORPHE_MPP" || true
  patch_run "redditpatch defaults" "$dir/redditpatch.log" "$dir/redditpatch.apk" --patches "$REDDITPATCH_MPP" || true
  patch_run "both + Clone app" "$dir/both.log" "$dir/both.apk" \
    --patches "$MORPHE_MPP" -e "Clone app" --patches "$REDDITPATCH_MPP" || true

  if [[ -f "$dir/morphe.apk" && -f "$dir/redditpatch.apk" ]]; then
    "$JAVA21" -cp "$DEXLIB_CP" "$REPO_ROOT/scripts/DexDiff.java" "$INPUT" "$dir/morphe.apk" > "$dir/morphe.methods"
    "$JAVA21" -cp "$DEXLIB_CP" "$REPO_ROOT/scripts/DexDiff.java" "$INPUT" "$dir/redditpatch.apk" > "$dir/redditpatch.methods"
    comm -12 "$dir/morphe.methods" "$dir/redditpatch.methods" > "$dir/overlap.methods"
    echo "  Methods changed: MorpheApp $(wc -l < "$dir/morphe.methods"), redditpatch $(wc -l < "$dir/redditpatch.methods"), both $(wc -l < "$dir/overlap.methods")"
    sed 's/^/    both: /' "$dir/overlap.methods"
  fi
  rm -f "$dir"/*.apk
done

echo
[[ $status -eq 0 ]] && echo "No patch failed." || echo "Some patches failed; see the logs in $WORK_DIR."
exit $status
