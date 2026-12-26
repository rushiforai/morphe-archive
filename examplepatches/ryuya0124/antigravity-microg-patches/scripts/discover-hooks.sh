#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/setup-dexkit.sh"

[[ $# -eq 1 ]] || fail "使い方: scripts/discover-hooks.sh <APK>"
apk=$1
[[ -f "$apk" ]] || fail "APK が見つかりません: $apk"
verify_revision
[[ -f "$native" && -f "$dexkit_jar" ]] || fail "先に scripts/setup-dexkit.sh を実行してください。"
verify_flatbuffers || fail "FlatBuffers を検証できません。scripts/setup-dexkit.sh を実行してください。"

rules="$root/config/hook-discovery.tsv"
source_file="$root/analysis/dexkit/DexkitDiscover.kt"
apk_hash=$(sha256_file "$apk")
rules_hash=$(sha256_file "$rules")
source_hash=$(sha256_file "$source_file")
native_hash=$(sha256_file "$native")
jar_hash=$(sha256_file "$dexkit_jar")
key=$(printf '%s\n' report-v1 "$apk_hash" "$rules_hash" "$source_hash" "$native_hash" "$jar_hash" \
  "$DEXKIT_REVISION" | shasum -a 256 | cut -d ' ' -f 1)
cache_dir="$root/build/discovery"
cache="$cache_dir/$key.json"
if [[ -s "$cache" ]]; then
  printf 'Cached discovery: %s\n' "$cache"
  exit 0
fi

kotlinc="$root/tools/kotlinc/bin/kotlinc"
api="$root/tools/morphe-desktop-api.jar"
[[ -x "$kotlinc" && -f "$api" ]] ||
  fail "kotlinc と Morphe API が必要です。ANDROID_HOME を設定して scripts/build.sh を実行してください。"
classpath="$dexkit_jar:$flatbuffers:$api"

# 同時実行や中断で不完全なレポートをキャッシュに残さない。
mkdir -p "$cache_dir"
stage=$(mktemp -d "$cache_dir/tmp.XXXXXXXX")
trap 'rm -rf -- "$stage"' EXIT
"$kotlinc" "$source_file" -cp "$classpath" -d "$stage/discover.jar"
java --enable-native-access=ALL-UNNAMED -cp "$stage/discover.jar:$classpath" \
  DexkitDiscoverKt "$apk" "$rules" "$stage/result.json" "$native"
jq -e --arg apk "$apk_hash" --arg rules "$rules_hash" --arg commit "$DEXKIT_REVISION" \
  '. + {apkSha256: $apk, rulesSha256: $rules, dexkitCommit: $commit}' \
  "$stage/result.json" > "$stage/report.json"
mv -- "$stage/report.json" "$cache"
printf 'Discovery report: %s\n' "$cache"
