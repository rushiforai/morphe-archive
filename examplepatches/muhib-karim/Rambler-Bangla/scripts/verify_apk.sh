#!/usr/bin/env bash
# verify_apk.sh - device-free verification for Gboard/PixelBoard/Rambler patch outputs.
#
#   scripts/verify_apk.sh single <apk> [--profile p.json] [--require-rambler-activity]
#   scripts/verify_apk.sh compare <stock.apk> <patched.apk>
#
# Checks: sha256, zip integrity, root classes[0-9]*.dex inventory, valid APK &
# package/versionCode/versionName (androguard; aapt2 badging when available),
# RamblerEnhancementsActivity manifest registration (enforced whenever the APK
# ships RamblerEnhancementsActivity in DEX or --require-rambler-activity is set),
# 16KB page alignment on uncompressed native .so entries when present, rejection
# of compressed .so entries when android:extractNativeLibs="false", signature
# scheme verification + signer certs (apksig / apksigner — fails closed if missing),
# and optionally the fail-closed fingerprint anchors.
# No Google binaries are fetched or produced by this script.
#
# Exit status of `single`: 0 only if every check passed; 1 on a corrupt zip,
# invalid APK, python error, missing/misaligned .so, missing manifest activity,
# missing/failed signature verification, MISSING fingerprint or NOT FOUND method;
# 2 on bad usage.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
TOOLS="${TOOLS_DIR:-$ROOT/tools}"
if [ -z "${JAVA_HOME:-}" ]; then
  jdk_dir="$(find "$TOOLS" -maxdepth 1 -type d -name 'jdk-21*' 2>/dev/null | head -n 1 || true)"
  if [ -n "$jdk_dir" ]; then
    export JAVA_HOME="$jdk_dir"
  fi
fi
if [ -n "${JAVA_HOME:-}" ]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi

VERIFY_TMPDIR="$(mktemp -d)"
cleanup() {
  rm -rf "$VERIFY_TMPDIR"
}
trap cleanup EXIT

info() { echo "  $1"; }

verify_signature() {
  local apk="$1"
  if [ -f "$TOOLS/classes/MiniApkSigner.class" ] && [ -f "$TOOLS/apksig-8.3.0.jar" ]; then
    java -cp "$TOOLS/apksig-8.3.0.jar:$TOOLS/classes" MiniApkSigner verify "$apk"
  elif command -v apksigner >/dev/null 2>&1; then
    apksigner verify --print-certs "$apk"
  else
    echo "signature verifier missing: $TOOLS/classes/MiniApkSigner.class not built and apksigner not on PATH (run scripts/bootstrap_tools.sh)" >&2
    return 1
  fi
}

single() {
  local apk="$1" profile="${2:-}" require_rambler="${3:-0}" rc=0
  echo "== $apk"
  if [ ! -f "$apk" ]; then
    echo "  ERROR: APK file not found: $apk" >&2
    return 1
  fi
  info "sha256: $(sha256sum "$apk" | cut -d' ' -f1)"
  if unzip -t "$apk" >/dev/null 2>&1; then
    info "zip integrity: OK"
  else
    echo "  zip CORRUPT" >&2
    return 1
  fi

  if ! python3 - "$apk" "$require_rambler" <<'PY'
import re
import struct
import sys
import zipfile
from loguru import logger

logger.remove()
from androguard.core.apk import APK

apk_path = sys.argv[1]
require_rambler = sys.argv[2] == "1"
errors = 0

with zipfile.ZipFile(apk_path, "r") as zf:
    names = zf.namelist()
    dex_entries = [n for n in names if re.fullmatch(r"classes[0-9]*\.dex", n)]
    print("  dex entries:", len(dex_entries))
    if not dex_entries:
        print("  ERROR: APK contains no root classes[0-9]*.dex entries", file=sys.stderr)
        errors += 1

    has_dex_rambler_activity = False
    marker = b"Ldev/abotmaker/ramblerenhancements/RamblerEnhancementsActivity;"
    for dex_name in dex_entries:
        if marker in zf.read(dex_name):
            has_dex_rambler_activity = True
            break

    so_infos = [
        zi for zi in zf.infolist()
        if zi.filename.startswith("lib/") and zi.filename.endswith(".so")
    ]
    compressed_so = [
        zi.filename for zi in so_infos if zi.compress_type != zipfile.ZIP_STORED
    ]
    if not so_infos:
        print("  native .so 16KB alignment: N/A (no .so entries)")
    else:
        stored_so = [zi for zi in so_infos if zi.compress_type == zipfile.ZIP_STORED]
        deflated_count = len(compressed_so)
        misaligned = []
        with open(apk_path, "rb") as fp:
            for zi in stored_so:
                fp.seek(zi.header_offset)
                lfh = fp.read(30)
                if len(lfh) != 30 or lfh[:4] != b"PK\x03\x04":
                    misaligned.append((zi.filename, -1, -1))
                    continue
                fname_len, extra_len = struct.unpack("<HH", lfh[26:30])
                data_offset = zi.header_offset + 30 + fname_len + extra_len
                if data_offset % 16384 != 0:
                    misaligned.append((zi.filename, data_offset, data_offset % 16384))
        if misaligned:
            print(
                f"  ERROR: {len(misaligned)}/{len(stored_so)} uncompressed .so entries are NOT 16KB-aligned:",
                file=sys.stderr,
            )
            for name, off, rem in misaligned[:10]:
                print(f"    {name}: offset={off} (mod 16384 = {rem})", file=sys.stderr)
            errors += 1
        else:
            print(
                f"  native .so 16KB alignment: OK ({len(stored_so)} stored aligned to 16384B, "
                f"{deflated_count} compressed)",
            )

a = APK(apk_path)
valid_apk = bool(a.is_valid_APK())
print("  valid APK:", valid_apk)
if not valid_apk:
    print("  ERROR: androguard reports APK is not valid", file=sys.stderr)
    errors += 1

pkg = a.get_package()
print("  package:", pkg)
print("  versionCode:", a.get_androidversion_code(), " versionName:", a.get_androidversion_name())
print("  minSdk:", a.get_min_sdk_version(), " targetSdk:", a.get_target_sdk_version())
print(
    "  abis:",
    sorted({
        parts[1]
        for f in a.get_files()
        if f.startswith("lib/")
        for parts in (f.split("/"),)
        if len(parts) > 1 and parts[1]
    })
    or "none",
)

extract_native_libs = None
manifest_xml = a.get_android_manifest_xml() if hasattr(a, "get_android_manifest_xml") else None
if manifest_xml is not None:
    app_el = manifest_xml.find("application")
    if app_el is not None:
        for attr_k, attr_v in app_el.attrib.items():
            local_k = attr_k.rsplit("}", 1)[-1].rsplit(":", 1)[-1]
            if local_k == "extractNativeLibs":
                extract_native_libs = str(attr_v).strip().lower()
                break
if extract_native_libs is None and hasattr(a, "get_attribute_value"):
    raw_enl = a.get_attribute_value("application", "extractNativeLibs")
    if raw_enl is not None:
        extract_native_libs = str(raw_enl).strip().lower()
print("  extractNativeLibs:", extract_native_libs if extract_native_libs is not None else "unset")
if extract_native_libs in ("false", "0") and compressed_so:
    print(
        f"  ERROR: android:extractNativeLibs=\"false\" but {len(compressed_so)}/{len(so_infos)} "
        f"native .so entries are compressed (compress_type != 0): {compressed_so[:10]}",
        file=sys.stderr,
    )
    errors += 1

activities = a.get_activities() or []
has_manifest_activity = any(
    act == "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
    or act.endswith(".RamblerEnhancementsActivity")
    for act in activities
)
if has_manifest_activity:
    print("  RamblerEnhancementsActivity: REGISTERED")
elif require_rambler or has_dex_rambler_activity or pkg == "com.aidev2024.ramblerbangla":
    print(
        "  ERROR: RamblerEnhancementsActivity missing from AndroidManifest.xml",
        file=sys.stderr,
    )
    errors += 1
else:
    print("  RamblerEnhancementsActivity: absent (not a Morphe Rambler Enhancements build)")

sys.exit(1 if errors else 0)
PY
  then
    echo "  apk inspection: FAILED" >&2
    rc=1
  fi

  if [ -x "$TOOLS/aapt2-extract/aapt2" ]; then
    aapt2_out="$("$TOOLS/aapt2-extract/aapt2" dump badging "$apk" 2>/dev/null || true)"
    if [ -n "$aapt2_out" ]; then
      printf '%s\n' "$aapt2_out" | grep -E "^package|sdkVersion|targetSdkVersion|native-code" | sed 's/^/  aapt2: /' || true
    fi
  fi

  if ! verify_signature "$apk" | sed 's/^/  /'; then
    echo "  signature: FAILED" >&2
    rc=1
  fi

  if [ -n "$profile" ]; then
    rm -rf "$VERIFY_TMPDIR/analyze"
    if ! python3 "$ROOT/legacy/standalone-patcher/dex_patch.py" analyze --apk "$apk" \
      --profile "$profile" --workdir "$VERIFY_TMPDIR/analyze" \
      | python3 -c "
import json, sys
try:
    r = json.load(sys.stdin)
except ValueError:
    print('  profile check: analyze produced no report')
    sys.exit(1)
bad = 0
for k, hits in r['fingerprint_hits'].items():
    state = ('FOUND at ' + hits[0]['dex'] + ' ' + str(hits[0]['method'])) if hits else 'MISSING'
    bad += not hits
    print('  fingerprint', k + ':', state)
for k, m in r['methods'].items():
    bad += 'dex' not in m
    print('  method', k + ':', ('found in ' + m['dex']) if 'dex' in m else 'NOT FOUND')
sys.exit(1 if bad else 0)
"; then
      echo "  profile check: FAILED" >&2
      rc=1
    fi
  fi
  return "$rc"
}

compare() {
  local stock="$1" patched="$2"
  echo "== compare"
  if [ ! -f "$stock" ] || [ ! -f "$patched" ]; then
    echo "  ERROR: missing input APK for compare" >&2
    return 1
  fi
  python3 - "$stock" "$patched" <<'PY'
import sys
from loguru import logger

logger.remove()
from androguard.core.apk import APK

s, p = APK(sys.argv[1]), APK(sys.argv[2])
if not s.is_valid_APK() or not p.is_valid_APK():
    print("  ERROR: one or both APKs are invalid", file=sys.stderr)
    sys.exit(1)
for label, a, b in [
    ("package", s.get_package(), p.get_package()),
    ("versionCode", s.get_androidversion_code(), p.get_androidversion_code()),
    ("versionName", s.get_androidversion_name(), p.get_androidversion_name()),
]:
    flag = "SAME" if a == b else "DIFFERENT"
    print("  %s: %s (%r vs %r)" % (label, flag, a, b))
PY
  for f in "$stock" "$patched"; do
    sig_out="$(verify_signature "$f")"
    printf '%s\n' "$sig_out" | grep -i signer | sed "s|^|  $(basename "$f") |" || true
  done
  echo "  note: a DIFFERENT signer is expected when the patched build is re-signed"
  echo "  with a non-Google key (PixelBoard ships a signature-check bypass + package rename)."
}

usage() {
  echo "usage: $0 single <apk> [--profile p.json] [--require-rambler-activity] | compare <stock.apk> <patched.apk>" >&2
}

case "${1:-}" in
  single)
    if [ $# -lt 2 ]; then
      usage; exit 2
    fi
    apk="$2"
    shift 2
    profile=""
    require_rambler=0
    while [ $# -gt 0 ]; do
      case "$1" in
        --profile)
          if [ $# -lt 2 ] || [ -z "$2" ]; then
            usage; exit 2
          fi
          profile="$2"
          shift 2
          ;;
        --require-rambler-activity)
          require_rambler=1
          shift
          ;;
        *)
          usage; exit 2
          ;;
      esac
    done
    single "$apk" "$profile" "$require_rambler"
    ;;
  compare)
    if [ $# -ne 3 ]; then
      usage; exit 2
    fi
    compare "$2" "$3"
    ;;
  *)
    usage; exit 2
    ;;
esac
