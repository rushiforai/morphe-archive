#!/usr/bin/env bash
# Puts the built bundle where patch managers look for it. Usage: ./publish.sh "What changed"
# Then commit and push. Run ./build.sh and test/test.sh first.
set -euo pipefail
cd "$(dirname "$0")"
VERSION=$(cat VERSION) FILE=patches-$(cat VERSION).mpp
[ -f "build/$FILE" ] || { echo "Run ./build.sh first"; exit 1; }
rm -rf bundle; mkdir bundle; cp "build/$FILE" bundle/
CHANGES=${1:?say what changed} VERSION=$VERSION FILE=$FILE python3 - <<'P'
import datetime, json, os
e = os.environ
with open("patches-bundle.json", "w") as f:
    json.dump({
        # UTC, without a time zone: the patch managers don't accept one here.
        "created_at": datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%S"),
        "description": e["CHANGES"],
        "download_url": "https://raw.githubusercontent.com/mikhail5555/revanced-patches/main/bundle/" + e["FILE"],
        "signature_download_url": "",
        "version": e["VERSION"],
    }, f, indent=2)
    f.write("\n")
P
cat patches-bundle.json
