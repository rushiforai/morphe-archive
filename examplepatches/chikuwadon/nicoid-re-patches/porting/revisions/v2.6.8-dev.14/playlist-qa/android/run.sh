#!/usr/bin/env bash
# Optional Android-host UI controls test: ECJ, preinstalled offline Robolectric classpath + SDK dir required.
set -eu
here="$(cd "$(dirname "$0")" && pwd)"
repo="$(cd "$here/../../../../.." && pwd)"
out="$(mktemp -d)"; trap 'rm -rf "$out"' EXIT
mkdir "$out/src" "$out/classes"
cp "$here/PanelHost.java.in" "$out/src/PanelHost.java";cp "$here/PlaylistUiTest.java.in" "$out/src/PlaylistUiTest.java"
java -jar "$1" -8 -nowarn -g:none -proc:none -encoding UTF-8 -cp "$2" -d "$out/classes" "$out/src/"*.java "$here/../../java/e/e/a/"Playlist{Repair,RecoveryUi}268.java "$repo/extensions/extension/src/main/java/e/e/a/"{LocalPlaylistData,HistoryRules}.java
java -Xmx512m -Djava.awt.headless=true -Drobolectric.dependency.dir="$3" -Drobolectric.offline=true -cp "$out/classes:$2" org.junit.runner.JUnitCore e.e.a.PlaylistUiTest
