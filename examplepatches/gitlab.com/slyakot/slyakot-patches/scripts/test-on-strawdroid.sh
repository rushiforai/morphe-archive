#!/usr/bin/env bash
# Install, launch, and capture screenshot/UI/logcat for an APK or split bundle on StrawDroid.
#
# Usage:
#   scripts/test-on-strawdroid.sh [options] <apk-or-bundle> [more-split.apk ...]
#
# Options:
#   --package <pkg>     Override package name (auto-detected via aapt2)
#   --activity <comp>   Override launch component (pkg/.Activity); default uses launcher intent
#   --wait <sec>        Seconds to wait after launch before capture (default: 5)
#   --out <dir>         Output directory for screenshot.png, ui.xml, logcat.txt
#                       (default: mktemp -d /tmp/strawdroid-test-XXXXXX)
#   --uninstall-first   Uninstall existing package before installing (for signature changes)
#   --no-start          Fail if StrawDroid is stopped instead of running `ssh strawdroid-ctl start`
#   --stop              Run `ssh strawdroid-ctl stop` after capture (default: leave running)
#   -h, --help          Show this help
set -euo pipefail

ADB_FILE="${STRAWDROID_ADB_FILE:-$HOME/.config/strawdroid-adb}"
PKG=""
ACTIVITY=""
WAIT_SEC=5
OUT_DIR=""
UNINSTALL_FIRST=0
AUTO_START=1
STOP_AFTER=0
INPUTS=()

usage() {
  sed -n '2,16p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'
}

log() { printf '==> %s\n' "$*" >&2; }
die() { printf 'ERROR: %s\n' "$*" >&2; exit 1; }

while (($#)); do
  case "$1" in
    --package) PKG="${2:-}"; shift 2 ;;
    --activity) ACTIVITY="${2:-}"; shift 2 ;;
    --wait) WAIT_SEC="${2:-}"; shift 2 ;;
    --out) OUT_DIR="${2:-}"; shift 2 ;;
    --uninstall-first) UNINSTALL_FIRST=1; shift ;;
    --no-start) AUTO_START=0; shift ;;
    --stop) STOP_AFTER=1; shift ;;
    -h|--help) usage; exit 0 ;;
    --) shift; INPUTS+=("$@"); break ;;
    -*) die "Unknown option: $1 (use --help)" ;;
    *) INPUTS+=("$1"); shift ;;
  esac
done

(( ${#INPUTS[@]} > 0 )) || { usage >&2; exit 2; }
for f in "${INPUTS[@]}"; do
  [[ -f "$f" ]] || die "File not found: $f"
done

command -v adb >/dev/null 2>&1 || die "adb not on PATH (run scripts/setup-dev-env.sh)"
command -v aapt2 >/dev/null 2>&1 || die "aapt2 not on PATH (run scripts/setup-dev-env.sh)"
[[ -f "$ADB_FILE" ]] || die "Missing $ADB_FILE (see AGENTS.md section 7)"
TARGET="$(tr -d '[:space:]' < "$ADB_FILE")"
[[ -n "$TARGET" ]] || die "$ADB_FILE is empty"

TMP_DIR="$(mktemp -d)"
cleanup() {
  rm -rf "$TMP_DIR"
  if (( STOP_AFTER )); then
    log "Stopping StrawDroid"
    adb disconnect "$TARGET" >/dev/null 2>&1 || true
    ssh -o BatchMode=yes strawdroid-ctl stop || true
  fi
}
trap cleanup EXIT

# Resolve APK list (unpack .apkm/.xapk/.apks split bundles if needed).
APKS=()
if (( ${#INPUTS[@]} == 1 )) && [[ "${INPUTS[0]}" =~ \.(apkm|xapk|apks)$ ]]; then
  log "Extracting split APKs from ${INPUTS[0]}"
  unzip -qo "${INPUTS[0]}" '*.apk' -d "$TMP_DIR/splits" || die "Failed to extract APKs from ${INPUTS[0]}"
  mapfile -t ALL_SPLITS < <(find "$TMP_DIR/splits" -type f -name '*.apk' | sort)
  (( ${#ALL_SPLITS[@]} > 0 )) || die "No .apk files found inside ${INPUTS[0]}"

  pref_abi=""
  for s in "${ALL_SPLITS[@]}"; do
    base="$(basename "$s")"
    if [[ "$base" =~ (^|[._-])x86_64\.apk$ ]]; then
      pref_abi="x86_64"
      break
    elif [[ "$base" =~ (^|[._-])arm64[-_]v8a\.apk$ ]]; then
      pref_abi="arm64"
    fi
  done
  for s in "${ALL_SPLITS[@]}"; do
    base="$(basename "$s")"
    if [[ "$base" =~ (^|[._-])(x86_64|arm64[-_]v8a|armeabi[-_]v7a|armeabi|x86|mips64|mips)\.apk$ ]]; then
      case "$pref_abi" in
        x86_64) [[ "$base" =~ (^|[._-])x86_64\.apk$ ]] || continue ;;
        arm64)  [[ "$base" =~ (^|[._-])arm64[-_]v8a\.apk$ ]] || continue ;;
      esac
    fi
    APKS+=("$s")
  done
else
  APKS=("${INPUTS[@]}")
fi

# Auto-detect package name from base APK if not provided.
if [[ -z "$PKG" ]]; then
  for a in "${APKS[@]}"; do
    badging="$(aapt2 dump badging "$a" 2>/dev/null || true)"
    if grep -q '^package: ' <<<"$badging" && ! grep -q "split='" <<<"$badging"; then
      PKG="$(sed -n "s/^package: name='\([^']*\)'.*/\1/p" <<<"$badging" | head -n 1)"
      break
    fi
  done
  if [[ -z "$PKG" ]]; then
    PKG="$(aapt2 dump badging "${APKS[0]}" 2>/dev/null | sed -n "s/^package: name='\([^']*\)'.*/\1/p" | head -n 1)"
  fi
fi
[[ -n "$PKG" ]] || die "Could not detect package name; pass --package <pkg>"

# Ensure StrawDroid is running and healthy.
status_out="$(ssh -o BatchMode=yes -o ConnectTimeout=10 strawdroid-ctl status 2>&1 || true)"
if ! grep -qiE 'running.*healthy|^healthy' <<<"$status_out"; then
  if (( AUTO_START )); then
    log "StrawDroid is not running ($status_out); starting via ssh strawdroid-ctl start"
    ssh -o BatchMode=yes strawdroid-ctl start
  else
    die "StrawDroid is not healthy ($status_out) and --no-start was set"
  fi
fi

# Connect ADB and wait briefly for device state.
log "Connecting ADB to $TARGET"
connected=0
for _ in 1 2 3 4 5 6; do
  adb connect "$TARGET" >/dev/null 2>&1 || true
  if adb devices | awk -v t="$TARGET" '$1 == t && $2 == "device" { found=1 } END { exit !found }'; then
    connected=1
    break
  fi
  sleep 2
done
(( connected )) || die "ADB device $TARGET did not reach 'device' state (run: adb devices -l)"

if (( UNINSTALL_FIRST )); then
  log "Uninstalling existing $PKG (if present)"
  adb -s "$TARGET" uninstall "$PKG" >/dev/null 2>&1 || true
fi

# Install APK(s).
if (( ${#APKS[@]} == 1 )); then
  log "Installing ${APKS[0]} ($PKG)"
  adb -s "$TARGET" install -r -g "${APKS[0]}" || adb -s "$TARGET" install -r "${APKS[0]}"
else
  log "Installing ${#APKS[@]} split APKs ($PKG)"
  adb -s "$TARGET" install-multiple -r -g "${APKS[@]}" || adb -s "$TARGET" install-multiple -r "${APKS[@]}"
fi

# Prepare output dir.
if [[ -z "$OUT_DIR" ]]; then
  OUT_DIR="$(mktemp -d /tmp/strawdroid-test-XXXXXX)"
else
  mkdir -p "$OUT_DIR"
fi

# Wake screen, reset logcat, launch app.
adb -s "$TARGET" shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1 || true
adb -s "$TARGET" shell wm dismiss-keyguard >/dev/null 2>&1 || true
adb -s "$TARGET" shell am force-stop "$PKG" >/dev/null 2>&1 || true
adb -s "$TARGET" logcat -c

if [[ -n "$ACTIVITY" ]]; then
  log "Launching $ACTIVITY"
  adb -s "$TARGET" shell am start -W -n "$ACTIVITY"
else
  log "Launching $PKG via launcher intent"
  adb -s "$TARGET" shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null
fi

log "Waiting ${WAIT_SEC}s for app startup"
sleep "$WAIT_SEC"

# Capture artifacts.
adb -s "$TARGET" exec-out screencap -p > "$OUT_DIR/screenshot.png"
if adb -s "$TARGET" shell uiautomator dump /sdcard/window_dump.xml >/dev/null 2>&1; then
  adb -s "$TARGET" exec-out cat /sdcard/window_dump.xml > "$OUT_DIR/ui.xml" 2>/dev/null || true
fi
adb -s "$TARGET" logcat -d -v threadtime > "$OUT_DIR/logcat.txt"

PID="$(adb -s "$TARGET" shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"

printf '\n=== StrawDroid Test Summary ===\n'
printf 'Package:    %s\n' "$PKG"
printf 'Process:    %s\n' "${PID:-NOT RUNNING (may have crashed)}"
printf 'Screenshot: %s\n' "$OUT_DIR/screenshot.png"
[[ -s "$OUT_DIR/ui.xml" ]] && printf 'UI dump:    %s\n' "$OUT_DIR/ui.xml"
printf 'Logcat:     %s\n' "$OUT_DIR/logcat.txt"

if grep -qE 'FATAL EXCEPTION|AndroidRuntime:.*Exception|VerifyError|NoSuchMethodError|NoClassDefFoundError' "$OUT_DIR/logcat.txt"; then
  printf '\n--- Potential crash/error lines in logcat ---\n'
  grep -nE 'FATAL EXCEPTION|AndroidRuntime:|VerifyError|NoSuchMethodError|NoClassDefFoundError' "$OUT_DIR/logcat.txt" | head -n 40
fi

if (( ! STOP_AFTER )); then
  printf '\nNote: StrawDroid was left running for follow-up checks. Run `ssh strawdroid-ctl stop` when finished.\n'
fi
