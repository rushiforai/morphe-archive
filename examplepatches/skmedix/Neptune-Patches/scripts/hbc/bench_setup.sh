#!/bin/sh
# One command to get a fresh sandbox ready for Hermes benchmarks:
# pinned build tools + compacted runtime, the HBC98 VM, and the Discord bundle for cold_boot.sh.
#   sh scripts/hbc/bench_setup.sh [Discord.apkm]
set -e
cd "$(dirname "$0")/../.."
python3 -c "import zstandard" 2>/dev/null || pip install -q zstandard 2>/dev/null || pip install -q --user zstandard
# Gradle needs a JDK (javac). Where there's none, as in a plain WSL Ubuntu, run the same two tasks on the host first.
if command -v javac >/dev/null; then
  ./gradlew -q :patches:compactRuntime :patches:devTools
elif [ ! -f work/tools/hermesc ] || [ ! -f patches/build/bootstrap.js ]; then
  echo "No JDK here: run ./gradlew :patches:compactRuntime :patches:devTools on the host (gradlew.bat on Windows)" >&2; exit 2
fi
sh scripts/hbc/hermes_vm.sh
APKM="${1:-$(python3 scripts/hbc/find_apkm.py 2>/dev/null)}"
if [ -n "$APKM" ]; then sh scripts/hbc/setup.sh "$APKM"; else echo "No APKM: cold_boot.sh needs sh scripts/hbc/setup.sh Discord.apkm"; fi
