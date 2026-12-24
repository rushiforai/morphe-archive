#!/bin/bash
# Fetches And64InlineHook (MIT) at the pinned commit into third_party/, then
# neutralizes its built-in logging so the hook library adds no __android_log
# calls, tag, or messages to a release build.
set -euo pipefail
cd "$(dirname "$0")"
REV=2787585191552b291c508e7ae639557164441a13
DST=third_party/And64InlineHook
mkdir -p "$DST"
for f in And64InlineHook.cpp And64InlineHook.hpp LICENSE; do
  curl -fsSL -o "$DST/$f" "https://raw.githubusercontent.com/Rprop/And64InlineHook/$REV/$f"
done
shasum -a 256 -c <<'SUMS'
7981c000aad0633153f2d29f0be01661dc05337380db2b89be114b4c92df55d6  third_party/And64InlineHook/And64InlineHook.cpp
6e0e474aebbc540547e7f26fd4bbd3e20153adc2f5cc016d99acee47ebcbd765  third_party/And64InlineHook/And64InlineHook.hpp
SUMS

# Silence the upstream logging. A64_LOGE/A64_LOGI expand to __android_log_print
# with the stable "A64_HOOK" tag and messages like "inline hook ... successfully".
# Rewrite both macros to no-ops so the tag, the format strings, and the log
# calls are gone from the compiled library. Checked against the pinned commit;
# a change there makes this a no-op and the build keeps the upstream logging,
# which the native_lib workflow's audit then catches.
perl -0pi -e 's/#\s*define\s+A64_LOGE\(\.\.\.\)\s+.*\n/#define A64_LOGE(...) ((void)0)\n/' "$DST/And64InlineHook.cpp"
perl -0pi -e 's/#\s*define\s+A64_LOGI\(\.\.\.\)\s+\(\(void\)__android_log_print.*\n/# define A64_LOGI(...) ((void)0)\n/' "$DST/And64InlineHook.cpp"
