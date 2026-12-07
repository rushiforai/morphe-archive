#!/usr/bin/env bash
# Rebuild libpmshim.so (needs the Android NDK) and run the host test.
# Usage: NDK=/path/to/android-ndk ./build.sh
set -euo pipefail
cd "$(dirname "$0")"
CC="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android24-clang"
"$CC" -O2 -fPIC -shared -Wall -Wextra -fvisibility=hidden -Wl,-soname,libpmshim.so \
  -Wl,--no-as-needed -lOpenSLES -llog -ldl -lm -Wl,-z,max-page-size=16384 -o libpmshim.so pmshim.c

gcc -O2 -o /tmp/pmshim-test test.c -lm -lpthread
for r in 0.7 1.3 2.0; do /tmp/pmshim-test $r 2>/dev/null; done
gcc -O2 -o /tmp/pmshim-test-auto test_auto.c -lm -lpthread && /tmp/pmshim-test-auto 2>/dev/null | tail -1
gcc -O2 -o /tmp/pmshim-test-vocals test_vocals.c -lm -lpthread && /tmp/pmshim-test-vocals 2>/dev/null
