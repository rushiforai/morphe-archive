#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" $(find tools/appearance_test -name '*.java') extensions/widget-appearance/src/main/java/widgetify/extension/AppearanceOptions.java extensions/widget-appearance/src/main/java/widgetify/extension/AppearanceRenderer.java extensions/widget-appearance/src/main/java/widgetify/extension/AppearanceBackup.java
java -cp "$out" widgetify.extension.TestAppearance
java -cp "$out" widgetify.extension.TestPortableAppearance
java -cp "$out" widgetify.extension.TestAppearanceBackup
printf '%s\n' 'LIMIT: RemoteViews is a test double; Android launcher rendering and editor integration require device tests.'
