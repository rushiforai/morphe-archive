#!/usr/bin/env bash
#
# Rebuilds patches/src/main/resources/moviebox/dashhook.dex from the hook sources
# in this directory. The sources are derived from hxreborn/morphe-patches
# extensions/moviebox (GPL-3.0-only) with the shopping and premium-offer
# rewrites used by the "Hide shopping" and "Hide premium offers" patches.
#
# Requirements: JDK 21 (javac), an Android platform android.jar and either a
# standalone d8 or an r8.jar.
#
set -euo pipefail

here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
resources=$here/../patches/src/main/resources/moviebox

sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}
platform=${PLATFORM:-$sdk/platforms/android-36/android.jar}
d8=${D8:-$sdk/build-tools/37.0.0/d8}
r8_jar=${R8_JAR:-}
javac=${JAVAC:-javac}

die() {
    echo "$*" >&2
    exit 1
}

[ -f "$platform" ] || die "no android.jar at $platform; set PLATFORM"
command -v "$javac" >/dev/null || die "no javac at $javac; set JAVAC"
if [ -x "$d8" ]; then
    d8_command=("$d8")
elif [ -n "$r8_jar" ] && [ -f "$r8_jar" ]; then
    d8_command=(java -cp "$r8_jar" com.android.tools.r8.D8)
else
    die "no d8 at $d8 and no r8.jar; set D8 or R8_JAR"
fi

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

mkdir -p "$resources" "$work/classes" "$work/dex"

"$javac" -nowarn -source 8 -target 8 -classpath "$platform" -d "$work/classes" \
    $(find "$here/src/main/java" -name '*.java' | sort)
"${d8_command[@]}" --min-api 23 --lib "$platform" --output "$work/dex" \
    $(find "$work/classes" -name '*.class' | sort)

cp "$work/dex/classes.dex" "$resources/dashhook.dex"
ls -l "$resources/dashhook.dex"
