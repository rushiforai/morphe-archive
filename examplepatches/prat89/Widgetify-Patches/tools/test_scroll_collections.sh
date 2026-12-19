#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" $(find tools/scroll_test -name '*.java') extensions/scroll-collections/src/main/java/widgetify/extension/ScrollCollections.java
java -cp "$out" widgetify.extension.TestScrollCollections
