#!/usr/bin/env bash
# Patches an app on a computer and packages it for installing:
#  - a single APK: patched and signed -> <out>.apk
#  - a split app (folder with a base APK and config.*/split_config.* APKs, as unpacked from
#    an .apkm/.xapk/.zip): base patched, every split re-signed with the same key (Android
#    refuses splits signed with another key) -> <out>.apks, a zip of all APKs that SAI
#    (Split APKs Installer) installs, or: unzip it and run adb install-multiple *.apk
#
# Usage: tools/patch_app.sh <patches.mpp> <app.apk | split-folder> <out-without-extension> \
#          <keystore.p12> <alias> <password>
# Needs ANDROID_HOME (build-tools 36.0.0) and the Morphe plugin source in
# MORPHE_PLUGIN_SOURCE (see tools/setup_build_env.sh).
set -euo pipefail

if [ $# -ne 6 ]; then sed -n 2,14p "$0"; exit 1; fi
MPP="$(realpath "$1")"; IN="$(realpath "$2")"; OUT="$(realpath -m "$3")"
KS="$(realpath "$4")"; ALIAS="$5"; PASS="$6"
REPO="$(cd "$(dirname "$0")/.." && pwd)"
APKSIGNER="$ANDROID_HOME/build-tools/36.0.0/apksigner"
: "${MORPHE_PLUGIN_SOURCE:?set MORPHE_PLUGIN_SOURCE to the morphe-patches-gradle-plugin checkout}"

patch() { # <in.apk> <out.apk>
  (cd "$REPO" && ./gradlew --console=plain -q -PmorphePluginSource="$MORPHE_PLUGIN_SOURCE" :runner:run \
    --args="$MPP $1 $2 $KS $ALIAS $PASS") 2>&1 | grep -E '^\[(bundle|ok|FAIL|done)' || true
  [ -f "$2" ] || { echo "patching $1 failed"; exit 1; }
}

if [ -f "$IN" ]; then
  patch "$IN" "$OUT.apk"
  "$APKSIGNER" verify "$OUT.apk"
  echo "-> $OUT.apk"
  exit 0
fi

# Split app: the base is the APK that is not a config split.
base=$(find "$IN" -maxdepth 1 -name '*.apk' ! -name 'config.*' ! -name 'split_config.*' | head -1)
[ -n "$base" ] || { echo "no base APK in $IN"; exit 1; }
work=$(mktemp -d)
patch "$base" "$work/base.apk"
for split in "$IN"/config.*.apk "$IN"/split_config.*.apk; do
  [ -f "$split" ] || continue
  name=$(basename "$split"); name="split_${name#split_}"
  "$APKSIGNER" sign --ks "$KS" --ks-pass "pass:$PASS" --ks-key-alias "$ALIAS" \
    --out "$work/$name" "$split"
  rm -f "$work/$name.idsig"
done
for f in "$work"/*.apk; do "$APKSIGNER" verify "$f"; done
rm -f "$OUT.apks"
(cd "$work" && zip -q -0 "$OUT.apks" ./*.apk)
rm -rf "$work"
echo "-> $OUT.apks ($(unzip -Z1 "$OUT.apks" | tr '\n' ' '))"
