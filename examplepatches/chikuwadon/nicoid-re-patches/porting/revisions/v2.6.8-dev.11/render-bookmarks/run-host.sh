#!/usr/bin/env bash
# Test the real feature sources with Android's native graphics and controlled playback lifecycle owners.
# Usage: bash run-host.sh <ecj.jar> <android-all.jar> <robolectric-runtime-classpath-file> <robolectric-offline-sdk-directory>
set -euo pipefail
base="$(cd -- "$(dirname -- "$0")" && pwd)"
ecj="$(realpath "$1")"; android="$(realpath "$2")"; runtime="$(cat "$3")"; sdk="$(realpath "$4")"
temp="$(mktemp -d)"; trap 'rm -rf -- "$temp"' EXIT
mkdir -p "$temp/src/e/e/a" "$temp/classes"
for file in "$base/"*.java.in; do n="${file##*/}"; cp "$file" "$temp/src/e/e/a/${n%.in}"; done
prod="$base/../java/e/e/a"
java -jar "$ecj" -8 -nowarn -proc:none -cp "$android:$runtime" -d "$temp/classes" "$temp/src/e/e/a/"*.java "$prod"/{BookPlayback268,Bookmarks268,BookMarkers268}.java
java -Xmx440m -Djava.awt.headless=true -Drobolectric.offline=true -Drobolectric.dependency.dir="$sdk" -cp "$temp/classes:$runtime" org.junit.runner.JUnitCore e.e.a.BookmarkControlTest
