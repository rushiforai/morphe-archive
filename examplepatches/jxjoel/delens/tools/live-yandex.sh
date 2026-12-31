#!/usr/bin/env bash
# Runs only with an explicit flag. Supply the test-only org.json jar from the Gradle cache.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_JAR:?Set ANDROID_JAR to your SDK platform android.jar}"
: "${JSON_JAR:?Set JSON_JAR to org.json json-20260719.jar}"
out=build/live
mkdir -p "$out"
javac -cp "$ANDROID_JAR:$JSON_JAR" -d "$out" tools/LiveYandex.java \
    extensions/extension/src/main/java/app/lensenhanced/{Upload,Providers,Choice}.java
java -cp "$out:$JSON_JAR" app.lensenhanced.LiveYandex "$@"
