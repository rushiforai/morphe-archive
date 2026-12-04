#!/usr/bin/env bash
set -euo pipefail
w=$(realpath "$1")
repo=$(pwd)
r="$repo/porting/revisions/v2.3.0-release"
rev="$repo/porting/revisions/v2.3.2-dev.8"
src="$repo/extensions/extension/src/main/java/e/e/a"
audit="$w/dev8-audit"
base="$w/nicoid-re-v2.3.2-dev.6.mpp"
mkdir -p "$audit" "$w/dev8-classes" "$w/dev8-test-classes" "$w/dev8-dex" "$w/build/libs"
echo "e0f7101164ff4c8fa26ec8c67a8b633c5364abc55b488880cbb195cee0b92188  $base" | sha256sum -c -
javac --release 8 -g -d "$w/dev8-test-classes" "$src/PageCache.java" "$src/NetworkTask.java" "$src/ImageDiskCache.java" "$repo/porting/tests/PerformanceTest.java" "$rev/PageCacheRegressionTest.java"
java -cp "$w/dev8-test-classes" e.e.a.PerformanceTest | tee "$audit/performance-test.log"
java -cp "$w/dev8-test-classes" e.e.a.PageCacheRegressionTest | tee "$audit/page-cache-regression.log"
python3 "$r/tools/prepare_ci.py" "$w" --smali-only
d8="$w/build/libs/r8.jar"
if [[ ! -f "$d8" ]]; then
  curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 --max-time 180 https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.29/r8-9.5.29.jar -o "$d8"
fi
echo "f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3  $d8" | sha256sum -c -
javac --release 8 -g -d "$w/dev8-classes" "$src/PageCache.java"
mapfile -t classes < <(find "$w/dev8-classes" -type f -name '*.class' | sort)
java -Xmx1500m -cp "$d8" com.android.tools.r8.D8 --release --min-api 28 --no-desugaring --output "$w/dev8-dex" "${classes[@]}"
candidate="$w/nicoid-re-v2.3.2-dev.8.mpp"
python3 "$rev/overlay.py" "$base" "$w/dev8-dex/classes.dex" "$w/smali" "$candidate" "$audit/verification.json"
python3 "$repo/.github/scripts/verify_android_mpp.py" "$candidate" 2.3.2-dev.8
mkdir "$w/dev8-delivery"
cp "$candidate" "$w/dev8-delivery/"
(cd "$w/dev8-delivery" && sha256sum *.mpp) > "$audit/SHA256SUMS"
(cd "$w/dev8-delivery" && sha256sum -c "$audit/SHA256SUMS")
test "$(find "$w/dev8-delivery" -maxdepth 1 -type f | wc -l)" -eq 1
