#!/usr/bin/env bash
# Builds the Hermes bytecode bundle of apps/mobile from a T3 Code checkout, the same way the
# official Android build does (expo export:embed, then hermesc -O). No Gradle, no Android SDK.
#
#   scripts/build-js-bundle.sh <t3code checkout> <output file>
set -euo pipefail

src="$(cd "${1:?usage: build-js-bundle.sh <t3code checkout> <output file>}" && pwd)"
out="$(realpath -m "${2:?usage: build-js-bundle.sh <t3code checkout> <output file>}")"
node_dir="${MPU_NODE_DIR:-$HOME/.local/node/node-v26.12.1-linux-x64/bin}"
[ -d "$node_dir" ] && export PATH="$node_dir:$PATH"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

cd "$src"
# The public identifiers the official builds use. The bundle itself does not embed them.
[ -f .env ] || cp .env.example .env
pnpm install --frozen-lockfile

cd apps/mobile
export APP_VARIANT=production NODE_ENV=production EXPO_NO_GIT_STATUS=1 CI=1
export NODE_OPTIONS="--max-old-space-size=${MPU_NODE_HEAP_MB:-2200}"
# Two Metro workers and no source map keep the whole build under about 3 GB of memory.
node node_modules/expo/bin/cli export:embed --platform android --dev false --reset-cache \
  --entry-file index.ts --bundle-output "$work/index.android.bundle" \
  --assets-dest "$work/res" --minify false --max-workers "${MPU_METRO_WORKERS:-2}"

hermesc="$(node -p "require.resolve('hermes-compiler/package.json', {paths:[require.resolve('react-native/package.json')]})" \
  | xargs dirname)/hermesc/linux64-bin/hermesc"
mkdir -p "$(dirname "$out")"
"$hermesc" -w -emit-binary -max-diagnostic-width=80 -out "$out" "$work/index.android.bundle" \
  -O -output-source-map
# The asset list, so a patch can tell when its bundle needs an image the store app does not have.
(cd "$work/res" && find . -type f | sort) > "$out.assets"
rm -f "$out.map"
sha256sum "$out" | cut -d' ' -f1
