#!/usr/bin/env bash
# Integration test for "Filter Notifications": patches a COPY of the original base.apk offline with the
# Morphe CLI (no device, no installation) and checks the resulting bytecode.
#
# Usage: tests/integration/run-filter-notifications.sh <original base.apk> [work dir]
# Env (defaults match docs/build): JAVA17, JAVA21, MORPHE_JAR, APKTOOL_JAR, PYTHON
set -u
APK=${1:?original base.apk required}
WORK=${2:-$(mktemp -d)}
ROOT=$(cd "$(dirname "$0")/../.." && pwd)
TOOLS=${TOOLS:-/c/Users/weize/Tools}
JAVA17=${JAVA17:-$TOOLS/jdk-17.0.21.1+2/bin/java}
JAVA21=${JAVA21:-$TOOLS/jdk-21.0.13.1+2/bin/java}
MORPHE_JAR=${MORPHE_JAR:-$TOOLS/morphe/morphe-desktop-2.6.3-all.jar}
APKTOOL_JAR=${APKTOOL_JAR:-$TOOLS/apktool/apktool.jar}
PYTHON=${PYTHON:-python}
MPP=$(ls "$ROOT"/patches/build/libs/patches-*.mpp | head -1)
FAILS=0

mkdir -p "$WORK"
cp "$APK" "$WORK/input.apk"
echo "Bundle: $MPP"
echo "Input:  $APK ($(sha256sum "$APK" | cut -c1-16)...)"

applied() { "$PYTHON" -I -c "import json,sys;d=json.load(open(sys.argv[1]));print('\n'.join(d['appliedPatches']))" "$1"; }

run_case() { # name, mode, extra morphe args...
  local name=$1 mode=$2; shift 2
  local dir="$WORK/$name"; rm -rf "$dir"; mkdir -p "$dir"
  "$JAVA21" -jar "$MORPHE_JAR" patch -p "$MPP" --unsigned --continue-on-error -r "$dir/result.json" \
    -o "$dir/patched.apk" "$@" "$WORK/input.apk" > "$dir/patch.log" 2>&1
  if applied "$dir/result.json" | grep -qx "Filter Notifications"; then
    echo "PASS [$name] Filter Notifications applied"
  else
    echo "FAIL [$name] Filter Notifications not applied (see $dir/result.json)"; FAILS=$((FAILS+1)); return
  fi
  "$JAVA17" -jar "$APKTOOL_JAR" d -r -f -o "$dir/smali" "$dir/patched.apk" > "$dir/apktool.log" 2>&1
  "$PYTHON" -I "$ROOT/tests/integration/check_smali.py" "$dir/smali" "$mode" | sed "s/^/[$name] /"
  [ "${PIPESTATUS[0]}" -eq 0 ] || FAILS=$((FAILS+1))
}

# 1. Default options, only this patch (isolated).
run_case default full --exclusive -e "Filter Notifications"

# 2. All app filters and logging off, only marketing on: displayer must stay untouched.
cat > "$WORK/braze-only.json" <<'EOF'
[{"patches": {"Filter Notifications": {"enabled": true, "options": {
  "blockSavedSearches": false, "blockPriceChanges": false, "blockRecommendations": false,
  "blockMarketing": true, "blockFavoriteUpdates": false, "blockFollowedUsers": false,
  "additionalBlockedTypes": "", "logNotificationTypes": false}}}}]
EOF
run_case braze-only braze-only --exclusive -e "Filter Notifications" --options-file "$WORK/braze-only.json"

# 3. Regression: whole bundle with defaults. Existing Kleinanzeigen patches must behave as in the baseline
#    (2026.48.1: Hide ads applied; Hide Pur / Remove tracking parameters already failed before this patch).
dir="$WORK/bundle"; rm -rf "$dir"; mkdir -p "$dir"
"$JAVA21" -jar "$MORPHE_JAR" patch -p "$MPP" --unsigned --continue-on-error --force -r "$dir/result.json" \
  -o "$dir/patched.apk" "$WORK/input.apk" > "$dir/patch.log" 2>&1
for p in "Filter Notifications" "Hide ads"; do
  if applied "$dir/result.json" | grep -qx "$p"; then echo "PASS [bundle] $p applied"
  else echo "FAIL [bundle] $p not applied"; FAILS=$((FAILS+1)); fi
done

echo "Work dir: $WORK"
if [ "$FAILS" -eq 0 ]; then echo "INTEGRATION RESULT: PASS"; else echo "INTEGRATION RESULT: FAIL ($FAILS)"; fi
exit "$FAILS"
