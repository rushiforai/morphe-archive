#!/usr/bin/env bash
# Report which patches still apply to an APK/XAPK/APKM of a version that is not supported yet.
#
# Usage:
#   scripts/try-new-version.sh [--build] [--keep <patched.apk>] <apk-or-bundle>
#
# Options:
#   --build           Run `./gradlew buildAndroid` first
#   --keep <file>     Keep the patched APK (for example for scripts/test-on-strawdroid.sh)
#   -h, --help        Show this help
#
# Tries every patch, including those that are off by default. Exits with status 1 if one fails.
# "Applies" is not "works": still test the patched app.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD=0
KEEP=""
INPUT=""

usage() { sed -n '2,13p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; }
die() { printf 'ERROR: %s\n' "$*" >&2; exit 2; }

while (($#)); do
  case "$1" in
    --build) BUILD=1; shift ;;
    --keep) KEEP="$(realpath -m "${2:?--keep needs a file}")"; shift 2 ;;
    -h|--help) usage; exit 0 ;;
    -*) die "Unknown option: $1 (use --help)" ;;
    *) [[ -z "$INPUT" ]] || die "Only one APK or bundle"; INPUT="$(realpath "$1")"; shift ;;
  esac
done
[[ -f "$INPUT" ]] || { usage >&2; exit 2; }

((BUILD)) && (cd "$ROOT" && ./gradlew -q buildAndroid)
VERSION="$(sed -n 's/^version *= *//p' "$ROOT/gradle.properties")"
BUNDLE="$ROOT/patches/build/libs/patches-$VERSION.mpp"
[[ -f "$BUNDLE" ]] || die "Missing $BUNDLE (use --build)"

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
OUT="${KEEP:-$WORK/patched.apk}"

# Patches that are off by default have to be named, or they are skipped.
ENABLE=()
while IFS= read -r name; do ENABLE+=(-e "$name"); done < <(
  python3 -I - "$ROOT/patches-list.json" <<'PY'
import json, sys
for patch in json.load(open(sys.argv[1], encoding="utf-8"))["patches"]:
    if not patch["default"]:
        print(patch["name"])
PY
)

cd "$WORK"
morphe-desktop patch -p "$BUNDLE" -f --continue-on-error "${ENABLE[@]}" \
  --result-file="$WORK/result.json" -t "$WORK/tmp" -o="$OUT" "$INPUT" >"$WORK/log.txt" 2>&1 || true
[[ -f "$WORK/result.json" ]] || { tail -20 "$WORK/log.txt" >&2; die "The patcher did not finish"; }

python3 -I - "$WORK/result.json" <<'PY'
import json, sys
result = json.load(open(sys.argv[1], encoding="utf-8"))
applied, failed = result["appliedPatches"], result["failedPatches"]
print(f"{result['packageName']} {result['packageVersion']}: {len(applied)} applied, {len(failed)} failed")
for name in sorted(applied):
    print(f"  ok      {name}")
for patch in failed:
    print(f"  FAILED  {patch['name']}: {patch['error'].splitlines()[0].split('Exception: ')[-1]}")
broken = [step["step"] for step in result["stepResults"] if not step["success"] and step["step"] != "PATCHING"]
if broken:
    print("  Could not finish:", ", ".join(broken))
sys.exit(bool(failed or broken or not applied))
PY
[[ -z "$KEEP" ]] || echo "Patched APK: $KEEP"
