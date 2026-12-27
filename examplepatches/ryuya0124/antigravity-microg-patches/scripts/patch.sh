#!/usr/bin/env bash
# 単体 APK または同じインストールから取り出した分割 APK 一式を検証する。
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME}"
bt="$ANDROID_HOME/build-tools/36.0.0"
expected=618fbe3ba053b7bc58d8b0e9899af7074af6f8a4005b4980d91d8ea842813215
shopt -s nullglob
parts=(local/apk/*.apk)
(( ${#parts[@]} > 0 )) || { echo "No APKs in local/apk/" >&2; exit 1; }
baseCount=0
for part in "${parts[@]}"; do
  cert=$("$bt/apksigner" verify --print-certs "$part" | awk '/^Signer #.*certificate SHA-256 digest:/ {print $NF}')
  [[ "$cert" == "$expected" ]] || { echo "Unexpected signer for $part" >&2; exit 1; }
  info=$("$bt/aapt2" dump badging "$part" | sed -n '1p')
  [[ "$info" == "package: name='com.google.android.apps.antigravity' "* ]] ||
    { echo "Wrong package for $part" >&2; exit 1; }
  if [[ "$info" != *" split='"* ]]; then
    baseCount=$((baseCount + 1))
  fi
done
[[ "$baseCount" == 1 ]] || { echo "Expected exactly one base APK" >&2; exit 1; }
bash scripts/build.sh
cli=tools/morphe-desktop.jar
if (( ${#parts[@]} == 1 )); then
  cp "${parts[0]}" build/merged.apk
else
  (
    mergeStage=$(mktemp -d build/merge.XXXXXXXX)
    trap 'rm -rf -- "$mergeStage"' EXIT
    tools/kotlinc/bin/kotlinc scripts/Merge.kt -cp "$cli" -d "$mergeStage"
    java -cp "$mergeStage:$cli:tools/kotlinc/lib/kotlin-stdlib.jar" MergeKt local/apk build/merged.apk
  )
fi
java -jar "$cli" patch build/merged.apk -p build/antigravity.mpp --unsigned \
  -o build/unsigned.apk -r build/result.json
jq -e '(.failedPatches | length) == 0 and (.appliedPatches | length) == 1' build/result.json >/dev/null

# ローカル署名前の APK だけを対象に、直下の DEX を非圧縮にして再配置する。
if command -v zip >/dev/null; then
  apk="$PWD/build/unsigned.apk"
  stage=$(mktemp -d build/dex.XXXXXXXX)
  trap 'rm -r -- "$stage"' EXIT
  (
    cd "$stage"
    unzip -Z1 "$apk" | grep -E '^classes[0-9]*\.dex$' | while IFS= read -r name; do
      unzip -q "$apk" "$name"
    done
    zip -q -0 -X "$apk" classes*.dex --out stored.apk
  )
  "$bt/zipalign" -p 4 "$stage/stored.apk" "$stage/aligned.apk"
  "$bt/zipalign" -c -p 4 "$stage/aligned.apk"
  mv "$stage/aligned.apk" "$apk"
else
  echo 'zip がないため DEX の非圧縮化を省略しました。' >&2
fi
"$bt/aapt2" dump badging build/unsigned.apk | grep "^package: name='com.google.android.apps.antigravity.morphe' "
"$bt/aapt2" dump xmltree build/unsigned.apk --file AndroidManifest.xml | grep 'android:minSdkVersion(0x0101020c)=33$'
