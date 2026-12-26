#!/usr/bin/env bash
set -euo pipefail

# 探索時も同じコミットとライブラリを使うため、設定と検証処理を共有する。
root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
DEXKIT_REVISION=57701b7fb0c1d2c20e71c0e8d93ffadac393f145
DEXKIT_SOURCE_DIR=${DEXKIT_SOURCE_DIR:-"$root/tools/dexkit-src-2.3.1"}
dexkit_build="$DEXKIT_SOURCE_DIR/dexkit/build"
dexkit_jar="$dexkit_build/libs/dexkit.jar"
flatbuffers="$dexkit_build/libs/flatbuffers-java-23.5.26.jar"
flatbuffers_sha256=8d10cac2ea9878896077ba437d76fdb1b9a07f55a863c560bb8a024b04103f8b

fail() { printf '%s\n' "$*" >&2; exit 1; }
sha256_file() { shasum -a 256 < "$1" | cut -d ' ' -f 1; }

case "$(uname -s)" in
  Darwin) native="$dexkit_build/library/libdexkit.dylib" ;;
  Linux)  native="$dexkit_build/library/libdexkit.so" ;;
  *) fail "DexKit のホスト解析には macOS または Linux が必要です。" ;;
esac

verify_revision() {
  [[ -e "$DEXKIT_SOURCE_DIR/.git" ]] || fail "先に scripts/setup-dexkit.sh を実行してください。"
  [[ "$(git -C "$DEXKIT_SOURCE_DIR" rev-parse HEAD)" == "$DEXKIT_REVISION" ]] ||
    fail "DexKit のコミットが $DEXKIT_REVISION と一致しません。"
}

verify_flatbuffers() {
  [[ -f "$flatbuffers" && "$(sha256_file "$flatbuffers")" == "$flatbuffers_sha256" ]]
}

# discover-hooks.sh から読み込む場合、取得やビルドは行わない。
if [[ "${BASH_SOURCE[0]}" != "$0" ]]; then return 0; fi

for tool in git cmake ninja curl shasum; do
  command -v "$tool" >/dev/null || fail "$tool をインストールしてください。"
done
if [[ ! -e "$DEXKIT_SOURCE_DIR/.git" ]]; then
  git clone --no-checkout https://github.com/LuckyPray/DexKit.git "$DEXKIT_SOURCE_DIR"
  git -C "$DEXKIT_SOURCE_DIR" checkout --detach "$DEXKIT_REVISION"
fi
verify_revision
changes=$(git -C "$DEXKIT_SOURCE_DIR" status --porcelain --untracked-files=no)
[[ -z "$changes" ]] || fail "DexKit のソースに未コミットの変更があります。"

if [[ "$(uname -s)" == Darwin ]]; then
  JAVA_HOME=$(/usr/libexec/java_home -F -v 17) || fail "JDK 17 が必要です。"
  export JAVA_HOME
fi
: "${JAVA_HOME:?DexKit のビルドには JAVA_HOME に JDK 17 を指定してください。}"
# 固定コミットの gradlew には実行権限がないため、Bash で起動する。
(cd "$DEXKIT_SOURCE_DIR" && bash ./gradlew --configure-on-demand :dexkit:jar --console=plain)
[[ -f "$native" && -f "$dexkit_jar" ]] || fail "DexKit のビルド成果物が見つかりません。"

if ! verify_flatbuffers; then
  download=$(mktemp "$flatbuffers.XXXXXXXX")
  trap 'rm -f -- "$download"' EXIT
  curl -fsSL --retry 2 --max-time 180 -o "$download" \
    "https://repo.maven.apache.org/maven2/com/google/flatbuffers/flatbuffers-java/23.5.26/${flatbuffers##*/}"
  [[ "$(sha256_file "$download")" == "$flatbuffers_sha256" ]] || fail "FlatBuffers の SHA-256 が一致しません。"
  mv -- "$download" "$flatbuffers"
fi
printf 'DexKit 2.3.1 の準備が完了しました。\n'
