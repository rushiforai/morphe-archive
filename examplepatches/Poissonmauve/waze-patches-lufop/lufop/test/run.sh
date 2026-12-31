#!/bin/bash
# Tests the built extension: run.sh <Forsigh's checkout, after apply.py> <its compiled classes> <Android and library jars, separated by :> [folder of a circuit]
set -e
here=$(cd "$(dirname "$0")" && pwd)
package=io/github/forsigh/waze/extension/audioapps
live=$1/extensions/waze/audio-apps/src/main/java/$package/radars/BlitzerLive.java
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/src" "$work/out"
# the same class, asking a pretend server
sed 's#API = "https://[^/]*/#API = "http://127.0.0.1:18080/#' "$live" > "$work/src/BlitzerLive.java"
javac -nowarn -d "$work/out" -cp "$2:$3" $(find "$here/stub" -name '*.java') "$here/Checks.java" "$work/src/BlitzerLive.java" 2>&1 | grep -v "^Note" || true
java -Djava.net.useSystemProxies=false -Dhttp.nonProxyHosts=127.0.0.1 -Duser.language=en -cp "$work/out:$2:$3" io.github.forsigh.waze.extension.audioapps.radars.Checks "${4:-$here/circuit}"
