#!/usr/bin/env bash
# Build the settings activity as a standalone offline sample with no Beeper data or permissions.
set -eu
cd "$(dirname "$0")/.."
sdk=${ANDROID_HOME:-"$HOME/Android/Sdk"}
bt="$sdk/build-tools/36.0.0"
platform="$sdk/platforms/android-36/android.jar"
out="$PWD/build/preview"
mkdir -p "$out"
work=$(mktemp -d "$out/run.XXXXXX")
trap 'rm -rf "$work"' EXIT
cat > "$work/AndroidManifest.xml" <<'XML'
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="app.schweizerle.preview">
    <uses-sdk android:minSdkVersion="33" android:targetSdkVersion="36"/>
    <application android:theme="@android:style/Theme.DeviceDefault.NoActionBar" android:label="Studio Preview" android:debuggable="true">
        <activity android:name="app.schweizerle.extension.beeper.settings.PatchSettingsActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
    </application>
</manifest>
XML
extra=()
name=studio
if [[ ${1:-} == --test-host ]]; then
    name=studio-host
    extra+=(tools/StudioHost.java tools/TestPortrait.java tools/MomentsStage.java tools/DetailsStage.java tools/BeeperFakes.java $(find tools/fakes -name '*.java'))
    sed -i 's/app.schweizerle.preview"/app.schweizerle.preview.host"/; s@<activity android:name="app.schweizerle.extension.beeper.settings.PatchSettingsActivity"@<activity android:name="app.schweizerle.extension.beeper.settings.PatchSettingsActivity" android:exported="false"/>\n        <activity android:name="app.schweizerle.extension.beeper.StudioHost"@' "$work/AndroidManifest.xml"
fi
"$bt/aapt2" link -I "$platform" --manifest "$work/AndroidManifest.xml" -o "$work/base.apk"
javac --release 17 -classpath "$platform" -d "$work/classes" $(find extensions/extension/src/main/java -name '*.java') "${extra[@]}"
# Packing and checking do not depend on each other.
(cd "$work" && "$bt/d8" --min-api 33 --lib "$platform" $(find classes -name '*.class')) &
pack=$!
javac --release 17 -classpath "$platform:$work/classes" -d "$work/checks" tools/StudioTest.java tools/ChatMotionTest.java tools/PortraitPaletteTest.java tools/ParticleFieldTest.java tools/SkyTest.java
pids=()
for check in settings.StudioTest ChatMotionTest PortraitPaletteTest ParticleFieldTest SkyTest; do
    java -ea -cp "$platform:$work/classes:$work/checks" "app.schweizerle.extension.beeper.$check" &
    pids+=($!)
done
for pid in "${pids[@]}"; do wait "$pid"; done
wait "$pack"
cd "$work"
zip -q base.apk classes.dex
"$bt/zipalign" -f 4 base.apk aligned.apk
"$bt/apksigner" sign --ks "$HOME/.android/debug.keystore" --ks-pass pass:android --out "$out/$name.apk" aligned.apk
