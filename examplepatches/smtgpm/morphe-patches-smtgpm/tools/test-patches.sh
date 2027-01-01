#!/usr/bin/env bash
# Run from any directory. Pass -Pfixtures=... and/or -Ppatch=... through to Gradle.
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ -z "${LUA:-}" ]]; then
    for candidate in lua5.4 lua5.3 texlua lua; do
        if command -v "$candidate" >/dev/null; then
            LUA=$candidate
            break
        fi
    done
fi
: "${LUA:?Install Lua 5.4 or set LUA to your interpreter}"
python3 tools/check_readme_icons.py
export LUA
python3 -m unittest discover -s tools/pokermon
(cd tools/pokermon && "$LUA" tests.lua)
(cd patches && "$LUA" src/test/lua/balatro/catalog.lua)
(cd patches && "$LUA" src/test/lua/balatro/settings.lua)
(cd patches && "$LUA" src/test/lua/balatro/undo.lua)
./gradlew :patches:testPatches "$@"
