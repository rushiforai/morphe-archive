#!/usr/bin/env bash
# Reconstruit l'APK moddé Wim Hof Method 80.1.37.
#
# Entrée attendue : le dossier d'un APKS arm64 (base + config.arm64_v8a + config.en +
# config.xxhdpi), par exemple celui téléchargé sur apk.gold :
#
#   WimHofMethod-80.1.37/
#   ├── Wim_Hof_Method-80.1.37.apk
#   ├── config.arm64_v8a.apk
#   ├── config.en.apk
#   └── config.xxhdpi.apk
#
# Usage :
#   tools/whm-build.sh <dossier-apks> [sortie.apk]
#
# Prérequis : JDK 21, GITHUB_TOKEN avec read:packages, APKEditor.jar dans .tools/,
# keystore (par défaut ~/.config/whm/whm.keystore).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SRC="${1:?dossier APKS manquant}"
OUT="${2:-$ROOT/out/WimHofMethod-80.1.37-mod.apk}"
WORK="${TMPDIR:-/tmp}/whm-build"
KEYSTORE="${WHM_KEYSTORE:-$HOME/.config/whm/whm.keystore}"
KS_PASS="${WHM_KS_PASS:-whm123456}"
KS_ALIAS="${WHM_KS_ALIAS:-whm}"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
APKSIGNER="$(ls "$SDK"/build-tools/*/apksigner | tail -1)"
APKEDITOR="$ROOT/.tools/APKEditor.jar"

mkdir -p "$WORK" "$(dirname "$OUT")"

echo "→ build du bundle de patches"
JHOME="${WHM_JAVA_HOME:-/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home}"
(cd "$ROOT" && JAVA_HOME="$JHOME" PATH="$JHOME/bin:$PATH" \
  ./gradlew buildAndroid --console=plain -q)

echo "→ patch de l'APK de base"
PATCHES_FILE="$(ls "$ROOT"/patches/build/libs/patches-*.mpp | grep -v -- '-sources' | head -1)"
java -jar "$ROOT/.tools/morphe-desktop.jar" patch \
  --patches="$PATCHES_FILE" \
  -o "$WORK/base.apk" --validate --exclusive --continue-on-error \
  -e "Remove PairIP license check" \
  -e "Disable Sentry" \
  -e "Disable Facebook app events" \
  -e "Disable tracking defaults" \
  -e "Skip onboarding" \
  "$SRC"/Wim_Hof_Method-80.1.37.apk

echo "→ patch de libapp.so (contrôle d'accès + route post-login)"
python3 - "$SRC/config.arm64_v8a.apk" "$WORK/arm64.apk" "$WORK/libapp.so" <<'PY'
import sys, zipfile
src, dst, tmp = sys.argv[1:4]
so = bytearray(zipfile.ZipFile(src).read('lib/arm64-v8a/libapp.so'))
orig = len(so)
# Version 80.1.37 uniquement : vérification des octets d'origine avant écriture.
patches = [
    (0xda0edc, bytes.fromhex('fd79bfa9fd030faa'), bytes.fromhex('200480d2c0035fd6'),
     "AccessService.hasAccess -> true"),
    (0x14719f4, bytes.fromhex('200d2036'), bytes.fromhex('69000014'),
     "post-login segmentSurvey -> /home"),
    (0x1471bb8, bytes.fromhex('a50e2036'), bytes.fromhex('75000014'),
     "hasCompletedSafetyIntro && !isKnownUser -> /home"),
]
for off, expected, repl, label in patches:
    if so[off:off+len(expected)] != expected:
        sys.exit(f"octets inattendus à {hex(off)} pour « {label} » : {so[off:off+len(expected)].hex()}")
    so[off:off+len(repl)] = repl
assert len(so) == orig
open(tmp, 'wb').write(so)
zin = zipfile.ZipFile(src)
zout = zipfile.ZipFile(dst, 'w')
for item in zin.infolist():
    data = zin.read(item.filename)
    if item.filename == 'lib/arm64-v8a/libapp.so':
        data = bytes(so)
    zi = zipfile.ZipInfo(item.filename, date_time=item.date_time)
    zi.compress_type = item.compress_type
    zi.external_attr = item.external_attr
    zout.writestr(zi, data)
zout.close()
print("  libapp.so patché")
PY

echo "→ fusion des splits"
rm -rf "$WORK/merge"
mkdir -p "$WORK/merge"
cp "$WORK/base.apk" "$WORK/merge/base.apk"
cp "$WORK/arm64.apk" "$WORK/merge/config.arm64_v8a.apk"
cp "$SRC/config.en.apk" "$WORK/merge/config.en.apk"
cp "$SRC/config.xxhdpi.apk" "$WORK/merge/config.xxhdpi.apk"
java -jar "$APKEDITOR" m -i "$WORK/merge" -o "$WORK/merged.apk" -f

echo "→ signature"
"$APKSIGNER" sign --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" \
  --key-pass "pass:$KS_PASS" --ks-key-alias "$KS_ALIAS" \
  --out "$OUT" "$WORK/merged.apk"

echo "→ $OUT"
