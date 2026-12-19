#!/usr/bin/env bash
# Build the patches, apply them to an APK with fingerprint validation, and keep the evidence.
#
# Usage: scripts/patch-apk.sh [options] <app.apk|.apkm|.xapk> [-- <extra morphe-desktop patch args>]
#
#   --no-build          reuse the newest patches/build/libs/patches-*.mpp
#   --no-validate       skip --validate (faster; never for final verification)
#   --install[=SERIAL]  install the patched APK on the adb device
#   --force             skip the app version check (finding a patch's minimum version)
#   --quiet             show a short result or failure digest and retain the full logs
#
# Morphe Desktop: $MORPHE_DESKTOP_JAR, else the newest tools/morphe-desktop-*-all.jar.
# Retention: $PATCH_KEEP newest run dirs are kept per source APK (default 3).
#            Set PATCH_KEEP=0 to skip pruning.
# Output: artifacts/patched/<apk name>/<timestamp>-<id>/{<name>-patched.apk,result.json,build.log,patch.log}
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
build=1 validate=1 install="" force=0 quiet=0 apk="" extra=()

while (($#)); do
  case "$1" in
    --no-build) build=0 ;;
    --no-validate) validate=0 ;;
    --install) install="--install" ;;
    --install=*) install="--install=${1#--install=}" ;;
    --force) force=1 ;;
    --quiet|-q) quiet=1 ;;
    --) shift; extra=("$@"); break ;;
    -h|--help) sed -n '2,13p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
    -*) echo "unknown option: $1" >&2; exit 2 ;;
    *) apk="$1" ;;
  esac
  shift
done

[[ -n "$apk" && -f "$apk" ]] || { echo "usage: scripts/patch-apk.sh [options] <app.apk> (see --help)" >&2; exit 2; }
apk="$(cd "$(dirname "$apk")" && pwd)/$(basename "$apk")"

jar="${MORPHE_DESKTOP_JAR:-$(ls -t "$root"/tools/morphe-desktop-*-all.jar 2>/dev/null | head -n1 || true)}"
[[ -n "$jar" && -f "$jar" ]] || {
  echo "Morphe Desktop jar not found. Download it with:" >&2
  echo "  gh release download -R MorpheApp/morphe-desktop --pattern '*-all.jar' -D tools" >&2
  echo "or set MORPHE_DESKTOP_JAR." >&2
  exit 2
}

name="$(basename "${apk%.*}")"
parent="$root/artifacts/patched/$name"
mkdir -p "$parent"
out="$(mktemp -d "$parent/$(date +%Y%m%d-%H%M%S)-XXXXXX")"
echo "output:  ${out#"$root"/}"

run_logged() {
  local log="$1"
  shift
  if ((quiet)); then
    "$@" >"$log" 2>&1
  else
    "$@" 2>&1 | tee "$log"
  fi
}

report_failure() {
  local status="$1" phase="$2" log="$out/$2.log"
  echo "$phase failed (exit $status). Full log: ${log#"$root"/}" >&2
  if ((quiet)); then
    grep -iE '(^e: |error:|FAILURE:|What went wrong:|^\* |Exception|checkAndroidApi|failed|caused by:|at app\.tweakbox\.)' "$log" | tail -n 40 >&2 || tail -n 20 "$log" >&2
  fi
  exit "$status"
}

if ((build)); then
  (cd "$root" && run_logged "$out/build.log" ./gradlew buildAndroid --console=plain -q) || report_failure "$?" build
fi
mpp="$(ls -t "$root"/patches/build/libs/patches-*.mpp 2>/dev/null | head -n1 || true)"
[[ -n "$mpp" ]] || { echo "no patches/build/libs/patches-*.mpp; run without --no-build" >&2; exit 1; }

args=(patch --patches "$mpp" --result-file "$out/result.json" --out "$out/$name-patched.apk")
validation="skipped"
if ((validate)); then
  args+=(--validate)
  validation="requested"
fi
((force)) && args+=(--force)
[[ -n "$install" ]] && args+=("$install")
args+=("${extra[@]}" "$apk")

apply_patches() {
  echo "Fingerprint validation: $validation"
  java -Xms1024m -jar "$jar" "${args[@]}"
}

echo "patches: $(basename "$mpp")"
run_logged "$out/patch.log" apply_patches || report_failure "$?" patch

# Morphe can continue after a patch fails. Use its specific diagnostics, not
# incidental warnings such as a timeout while checking for CLI updates.
if grep -Eq 'Fingerprint validation failed\.|Failed to match the fingerprint:|^ERROR: Patching aborted:' "$out/patch.log"; then
  report_failure 1 patch
fi

# A default control can legitimately apply zero patches. An explicitly
# enabled patch must appear in the result for this run.
enabled=()
for ((i = 0; i < ${#extra[@]}; i++)); do
  case "${extra[i]}" in
    -e|--enable) enabled+=("${extra[i+1]:-}") ;;
    -e=*|--enable=*) enabled+=("${extra[i]#*=}") ;;
  esac
done
node - "$out/result.json" "${enabled[@]}" <<'JS' || report_failure "$?" patch
const fs = require('node:fs');
const [file, ...enabled] = process.argv.slice(2);
let result;
try {
  result = JSON.parse(fs.readFileSync(file, 'utf8'));
} catch {
  console.error('Missing or invalid result.json');
  process.exit(1);
}
if (result?.success !== true || !Array.isArray(result.appliedPatches) ||
    !Array.isArray(result.failedPatches) || result.failedPatches.length ||
    !Array.isArray(result.stepResults) || !result.stepResults.length ||
    result.stepResults.some(step => step?.success !== true)) {
  console.error('result.json reports a failure or incomplete patch result');
  process.exit(1);
}
if (enabled.some(name => !result.appliedPatches.includes(name))) {
  console.error('A requested patch is missing from result.json appliedPatches');
  process.exit(1);
}
console.log(result.appliedPatches.length ? 'Applied: ' + result.appliedPatches.join(', ') : 'No patches applied');
JS

if ((quiet)); then
  grep -m 20 -E '^Fingerprint validation:|^INFO: (Fingerprint took|Stripping libs)' "$out/patch.log" || true
fi
echo "exit 0; result in ${out#"$root"/}/result.json"

# Retention: keep only the 3 newest run dirs per source APK to cap disk usage.
# Each run dir holds one patched APK plus logs. Increase PATCH_KEEP for more
# history; set to 0 to skip pruning entirely.
PATCH_KEEP="${PATCH_KEEP:-3}"
if [[ "$PATCH_KEEP" -gt 0 ]]; then
  mapfile -t _old < <(ls -1dt "$parent"/[0-9]* 2>/dev/null | tail -n +"$(( PATCH_KEEP + 1 ))")
  if [[ ${#_old[@]} -gt 0 ]]; then
    echo "retention: removing ${#_old[@]} old run dir(s) from ${parent#"$root"/} (keeping $PATCH_KEEP)"
    rm -rf "${_old[@]}"
  fi
fi
