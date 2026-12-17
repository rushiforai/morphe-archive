#!/usr/bin/env bash
# SPDX-FileCopyrightText: 2026 JoanComasFdz
# SPDX-License-Identifier: GPL-3.0-only
#
# Builds the e2e tests' touch injector (SlowPinch.java, next to this script) into build/e2e/touch.jar, a dex the tests
# push to the phone and run with app_process. Needs a JDK (JAVA_HOME or java on the PATH) and the Android SDK
# (ANDROID_HOME): its newest platform's android.jar and build-tools' d8.
#
#   tools/e2e/touch/build.sh

set -euo pipefail

root=$(git -C "$(dirname "$0")" rev-parse --show-toplevel)
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
[ -n "$sdk" ] || { echo "touch: no Android SDK: set ANDROID_HOME." >&2; exit 1; }
platform=$(ls -d "$sdk"/platforms/android-* | sort -V | tail -1)
d8=$(ls -d "$sdk"/build-tools/*/lib/d8.jar | sort -V | tail -1)
java=${JAVA_HOME:+$JAVA_HOME/bin/}java
javac=${JAVA_HOME:+$JAVA_HOME/bin/}javac

out="$root/build/e2e"
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
mkdir -p "$out"
"$javac" -nowarn -source 11 -target 11 -cp "$platform/android.jar" -d "$classes" "$(dirname "$0")/SlowPinch.java" 2> >(grep -v -e '^warning: \[options\]' -e '^Picked up' -e '^1 warning' >&2)
"$java" -cp "$d8" com.android.tools.r8.D8 --min-api 26 --output "$out/touch.jar" "$classes"/*.class 2> >(grep -v '^Picked up' >&2)
echo "touch: $out/touch.jar"
