#!/usr/bin/env bash
set -eu
here="$(cd "$(dirname "$0")" && pwd)"
cache="${1:?path to existing canonical dependency cache}"; robo="${2:?path to offline Robolectric SDK and runtime.cp}"
out="$(mktemp -d)"; trap 'rm -rf "$out"' EXIT
cp "$here/Boundary.java.in" "$out/Boundary.java"
sdk="$robo/sdk/android-all-14-robolectric-10818077.jar"; classpath="$sdk:$(cat "$robo/runtime.cp")"
java -jar "$cache/deps/ecj.jar" -8 -nowarn -proc:none -encoding UTF-8 -cp "$classpath" -d "$out" "$out/Boundary.java" "$here/SeriesDataCases.java" "$here/../../java/e/e/a/SeriesProgress268.java"
java -Xms32m -Xmx192m -XX:ActiveProcessorCount=2 -Drobolectric.dependency.dir="$robo/sdk" -Drobolectric.offline=true -cp "$out:$classpath" org.junit.runner.JUnitCore e.e.a.SeriesDataCases
