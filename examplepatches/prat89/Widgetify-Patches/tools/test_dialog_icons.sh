#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" $(find tools/dialog_icons_test -name '*.java') extensions/modern-ui/src/main/java/widgetify/extension/DialogIcons.java
java -cp "$out" TestDialogIcons
