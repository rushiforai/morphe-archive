#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" tools/TestLegacyActionLabels.java extensions/modern-ui/src/main/java/widgetify/extension/LegacyActionLabels.java
java -cp "$out" TestLegacyActionLabels
