#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME to an Android SDK with platform 36}"
mkdir -p tools build
while IFS=$'\t' read -r file url sha; do
  if [[ ! -f tools/$file ]] || ! echo "$sha  tools/$file" | shasum -a 256 -c - >/dev/null 2>&1; then
    curl -fsSL --retry 2 "$url" -o "tools/$file"
  fi
  echo "$sha  tools/$file" | shasum -a 256 -c -
done < <(jq -r '.[] | [.file,.url,.sha256] | @tsv' tools.lock.json)
[[ -x tools/kotlinc/bin/kotlinc ]] || unzip -qo tools/kotlin-compiler.zip -d tools
stage=$(mktemp -d build/tmp.XXXXXXXX)
trap 'rm -rf "$stage"' EXIT
api=tools/morphe-desktop-api.jar
sdk="$ANDROID_HOME/platforms/android-36/android.jar"
mkdir -p "$stage/dex" "$stage/tree/extensions"
# 本体の難読化された Kotlin 標準ライブラリに依存しないよう、実行時の検査呼び出しを抑止する。
tools/kotlinc/bin/kotlinc -jvm-target 1.8 -Xno-param-assertions -Xno-call-assertions -Xno-receiver-assertions \
  -cp "$sdk" -d "$stage/runtime.jar" extension/*.kt
java -cp tools/r8.jar com.android.tools.r8.D8 --min-api 33 --lib "$sdk" \
  --output "$stage/dex" "$stage/runtime.jar"
tools/kotlinc/bin/kotlinc scripts/BuildPatchIndex.kt scripts/CheckRuntimeDex.kt -cp "$api" -d "$stage/index"
java -cp "$stage/index:$api:tools/kotlinc/lib/kotlin-stdlib.jar" CheckRuntimeDexKt "$stage/dex/classes.dex"
cp "$stage/dex/classes.dex" "$stage/tree/extensions/accounts.bin"
cp config/hook-discovery.tsv "$stage/tree/extensions/"
# 色の対応表はパッチ側にも同じソースを組み込む。
tools/kotlinc/bin/kotlinc src extension/SystemColors.kt -cp "$api" -d "$stage/classes.jar"
mkdir -p "$stage/tree/META-INF/morphe"
unzip -q "$stage/classes.jar" -d "$stage/tree"
java -cp "$stage/index:$api:tools/kotlinc/lib/kotlin-stdlib.jar" BuildPatchIndexKt \
  "$stage/classes.jar" "$stage/tree/META-INF/morphe/patch-classes"
java -cp tools/r8.jar com.android.tools.r8.D8 --release --min-api 26 \
  --lib "$ANDROID_HOME/platforms/android-36/android.jar" --classpath "$api" --output "$stage/tree" "$stage/classes.jar"
cat > "$stage/manifest" <<'MANIFEST'
Manifest-Version: 1.0
Name: Antigravity microG patches
Version: 0.4.2
Description: Run Antigravity with Morphe MicroG on Android 13 and later.
Author: ryuya0124
Contact: https://github.com/ryuya0124/antigravity-microg-patches/issues
Website: https://github.com/ryuya0124/antigravity-microg-patches
Source: https://github.com/ryuya0124/antigravity-microg-patches
License: MIT
Patcher-Version: 2.5.0

MANIFEST
cp LICENSE "$stage/tree/META-INF/"
jar cfm build/antigravity.mpp "$stage/manifest" -C "$stage/tree" .
java -jar tools/morphe-desktop.jar list-patches -pvx --patches build/antigravity.mpp --out build/list.txt
