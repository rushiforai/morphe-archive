#!/bin/sh
# How often YouTube refuses a WARP connection: opens CONNECTIONS new ones on the phone and asks
# YouTube through each. Runs as a shell process; the YouTube app is not used or disturbed.
# Usage: run.sh [CONNECTIONS] [TIMEOUT_MS] [FAMILIES]   (FAMILIES in asking order, default v4,v6)
# Registers its own free WARP device once and keeps it on the phone (/data/local/tmp/tr-survey).
# Needs ANDROID_HOME (platforms/android-36, build-tools/36.0.0) and JDK 21 (JDK21_HOME).
set -e
REPO=$(cd "$(dirname "$0")/../../.." && pwd); cd "$REPO"
JDK=${JDK21_HOME:-"C:/Program Files (x86)/Android/openjdk/jdk-21.0.8"}
SDK=${ANDROID_HOME:-D:/DevTools/Android/sdk}
W=build/warp-survey; rm -rf $W; mkdir -p $W/classes
"$JDK/bin/javac" -nowarn -encoding UTF-8 --release 11 -cp "$SDK/platforms/android-36/android.jar" -d $W/classes \
  -sourcepath "extensions/youtube/src/main/java;extensions/youtube/stub/src/main/java" scripts/device/warp-survey/*.java
"$JDK/bin/java" -cp "$SDK/build-tools/36.0.0/lib/d8.jar" com.android.tools.r8.D8 --min-api 33 --lib "$SDK/platforms/android-36/android.jar" \
  --output $W $(find $W/classes -name '*.class')
export MSYS_NO_PATHCONV=1
adb shell mkdir -p /data/local/tmp/tr-survey
adb push $W/classes.dex /data/local/tmp/tr-survey/classes.dex >/dev/null
adb shell "CLASSPATH=/data/local/tmp/tr-survey/classes.dex app_process /system/bin app.threadripper.extension.youtube.WarpSurvey /data/local/tmp/tr-survey/device ${1:-10} ${2:-8000} ${3:-v4,v6}"
