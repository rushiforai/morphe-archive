#!/usr/bin/env bash
# verify_apk.sh - device-free verification for Gboard/PixelBoard/Rambler patch outputs.
#   scripts/verify_apk.sh single <apk> [--profile p.json] [--require-rambler-activity]
#   scripts/verify_apk.sh compare <stock.apk> <patched.apk>
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; TOOLS="${TOOLS_DIR:-$ROOT/tools}"
if [ -z "${JAVA_HOME:-}" ]; then jdk_dir="$(find "$TOOLS" -maxdepth 1 -type d -name 'jdk-21*' 2>/dev/null | head -n 1 || true)"; [ -n "$jdk_dir" ] && export JAVA_HOME="$jdk_dir"; fi
[ -n "${JAVA_HOME:-}" ] && export PATH="$JAVA_HOME/bin:$PATH"
VERIFY_TMPDIR="$(mktemp -d)"; trap 'rm -rf "$VERIFY_TMPDIR"' EXIT
info() { echo "  $1"; }

verify_signature() {
  local apk="$1"
  if [ -f "$TOOLS/classes/MiniApkSigner.class" ] && [ -f "$TOOLS/apksig-8.3.0.jar" ]; then java -cp "$TOOLS/apksig-8.3.0.jar:$TOOLS/classes" MiniApkSigner verify "$apk"
  elif command -v apksigner >/dev/null 2>&1; then apksigner verify --print-certs "$apk"
  else echo "signature verifier missing: $TOOLS/classes/MiniApkSigner.class not built and apksigner not on PATH (run scripts/bootstrap_tools.sh)" >&2; return 1; fi
}

single() {
  local apk="$1" profile="${2:-}" require_rambler="${3:-0}" rc=0; echo "== $apk"
  [ -f "$apk" ] || { echo "  ERROR: APK file not found: $apk" >&2; return 1; }
  info "sha256: $(sha256sum "$apk" | cut -d' ' -f1)"
  unzip -t "$apk" >/dev/null 2>&1 && info "zip integrity: OK" || { echo "  zip CORRUPT" >&2; return 1; }
  if ! python3 - "$apk" "$require_rambler" <<'PY'
import re, struct, sys, zipfile
from loguru import logger; logger.remove()
from androguard.core.apk import APK
apk_path, require_rambler = sys.argv[1], sys.argv[2] == "1"; errors = 0
with zipfile.ZipFile(apk_path, "r") as zf:
    dex_entries = [n for n in zf.namelist() if re.fullmatch(r"classes[0-9]*\.dex", n)]; print("  dex entries:", len(dex_entries))
    if not dex_entries: print("  ERROR: APK contains no root classes[0-9]*.dex entries", file=sys.stderr); errors += 1
    has_dex_rambler = any(b"Ldev/abotmaker/ramblerenhancements/RamblerEnhancementsActivity;" in zf.read(d) for d in dex_entries)
    so_infos = [zi for zi in zf.infolist() if zi.filename.startswith("lib/") and zi.filename.endswith(".so")]
    compressed_so = [zi.filename for zi in so_infos if zi.compress_type != zipfile.ZIP_STORED]
    if not so_infos: print("  native .so 16KB alignment: N/A (no .so entries)")
    else:
        stored_so, misaligned = [zi for zi in so_infos if zi.compress_type == zipfile.ZIP_STORED], []
        with open(apk_path, "rb") as fp:
            for zi in stored_so:
                fp.seek(zi.header_offset); lfh = fp.read(30)
                if len(lfh) != 30 or lfh[:4] != b"PK\x03\x04": misaligned.append((zi.filename, -1, -1)); continue
                fn_len, ex_len = struct.unpack("<HH", lfh[26:30]); off = zi.header_offset + 30 + fn_len + ex_len
                if off % 16384 != 0: misaligned.append((zi.filename, off, off % 16384))
        if misaligned:
            print(f"  ERROR: {len(misaligned)}/{len(stored_so)} uncompressed .so entries are NOT 16KB-aligned:", file=sys.stderr)
            for name, off, rem in misaligned[:10]: print(f"    {name}: offset={off} (mod 16384 = {rem})", file=sys.stderr)
            errors += 1
        else: print(f"  native .so 16KB alignment: OK ({len(stored_so)} stored aligned to 16384B, {len(compressed_so)} compressed)")
a = APK(apk_path); valid_apk = bool(a.is_valid_APK()); print("  valid APK:", valid_apk)
if not valid_apk: print("  ERROR: androguard reports APK is not valid", file=sys.stderr); errors += 1
pkg = a.get_package(); print("  package:", pkg)
print("  versionCode:", a.get_androidversion_code(), " versionName:", a.get_androidversion_name()); print("  minSdk:", a.get_min_sdk_version(), " targetSdk:", a.get_target_sdk_version())
print("  abis:", sorted({p[1] for f in a.get_files() if f.startswith("lib/") and len(p := f.split("/")) > 1 and p[1]}) or "none")
enl = None; mxml = a.get_android_manifest_xml() if hasattr(a, "get_android_manifest_xml") else None
if mxml is not None and (app_el := mxml.find("application")) is not None:
    enl = next((str(v).strip().lower() for k, v in app_el.attrib.items() if k.rsplit("}", 1)[-1].rsplit(":", 1)[-1] == "extractNativeLibs"), None)
if enl is None and hasattr(a, "get_attribute_value") and (raw := a.get_attribute_value("application", "extractNativeLibs")) is not None: enl = str(raw).strip().lower()
print("  extractNativeLibs:", enl if enl is not None else "unset")
if enl in ("false", "0") and compressed_so:
    print(f'  ERROR: android:extractNativeLibs="false" but {len(compressed_so)}/{len(so_infos)} native .so entries are compressed (compress_type != 0): {compressed_so[:10]}', file=sys.stderr); errors += 1
if any(act == "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity" or act.endswith(".RamblerEnhancementsActivity") for act in (a.get_activities() or [])): print("  RamblerEnhancementsActivity: REGISTERED")
elif require_rambler or has_dex_rambler or pkg == "com.aidev2024.ramblerbangla": print("  ERROR: RamblerEnhancementsActivity missing from AndroidManifest.xml", file=sys.stderr); errors += 1
else: print("  RamblerEnhancementsActivity: absent (not a Morphe Rambler Enhancements build)")
sys.exit(1 if errors else 0)
PY
  then echo "  apk inspection: FAILED" >&2; rc=1; fi
  if [ -x "$TOOLS/aapt2-extract/aapt2" ]; then
    aapt2_out="$("$TOOLS/aapt2-extract/aapt2" dump badging "$apk" 2>/dev/null || true)"
    [ -n "$aapt2_out" ] && printf '%s\n' "$aapt2_out" | grep -E "^package|sdkVersion|targetSdkVersion|native-code" | sed 's/^/  aapt2: /' || true
  fi
  verify_signature "$apk" | sed 's/^/  /' || { echo "  signature: FAILED" >&2; rc=1; }
  if [ -n "$profile" ]; then
    rm -rf "$VERIFY_TMPDIR/analyze"
    if ! python3 "$ROOT/legacy/standalone-patcher/dex_patch.py" analyze --apk "$apk" --profile "$profile" --workdir "$VERIFY_TMPDIR/analyze" \
      | python3 -c "import json,sys
try: r=json.load(sys.stdin)
except ValueError: print('  profile check: analyze produced no report'); sys.exit(1)
bad=0
for k,h in r['fingerprint_hits'].items(): bad+=not h; print('  fingerprint',k+':',('FOUND at '+h[0]['dex']+' '+str(h[0]['method'])) if h else 'MISSING')
for k,m in r['methods'].items(): bad+='dex' not in m; print('  method',k+':',('found in '+m['dex']) if 'dex' in m else 'NOT FOUND')
sys.exit(1 if bad else 0)"; then echo "  profile check: FAILED" >&2; rc=1; fi
  fi
  return "$rc"
}

compare() {
  local stock="$1" patched="$2"; echo "== compare"
  [ -f "$stock" ] && [ -f "$patched" ] || { echo "  ERROR: missing input APK for compare" >&2; return 1; }
  python3 - "$stock" "$patched" <<'PY'
import sys; from loguru import logger; logger.remove(); from androguard.core.apk import APK
s, p = APK(sys.argv[1]), APK(sys.argv[2])
if not s.is_valid_APK() or not p.is_valid_APK(): print("  ERROR: one or both APKs are invalid", file=sys.stderr); sys.exit(1)
for lbl, a, b in [("package", s.get_package(), p.get_package()), ("versionCode", s.get_androidversion_code(), p.get_androidversion_code()), ("versionName", s.get_androidversion_name(), p.get_androidversion_name())]:
    print(f"  {lbl}: {'SAME' if a == b else 'DIFFERENT'} ({a!r} vs {b!r})")
PY
  for f in "$stock" "$patched"; do verify_signature "$f" | grep -i signer | sed "s|^|  $(basename "$f") |" || true; done
  echo "  note: a DIFFERENT signer is expected when the patched build is re-signed"; echo "  with a non-Google key (PixelBoard ships a signature-check bypass + package rename)."
}

usage() { echo "usage: $0 single <apk> [--profile p.json] [--require-rambler-activity] | compare <stock.apk> <patched.apk>" >&2; }
case "${1:-}" in
  single)
    [ $# -lt 2 ] && { usage; exit 2; }; apk="$2"; shift 2; profile=""; require_rambler=0
    while [ $# -gt 0 ]; do
      case "$1" in --profile) [ $# -lt 2 ] || [ -z "$2" ] && { usage; exit 2; }; profile="$2"; shift 2 ;; --require-rambler-activity) require_rambler=1; shift ;; *) usage; exit 2 ;; esac
    done; single "$apk" "$profile" "$require_rambler" ;;
  compare) [ $# -ne 3 ] && { usage; exit 2; }; compare "$2" "$3" ;;
  *) usage; exit 2 ;;
esac
