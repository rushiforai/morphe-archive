#!/usr/bin/env bash
# Run the real Morphe patcher on a disposable Android host without shipping Slack.
set -euo pipefail
bundle=$(realpath "$1")
version=$(cat slack-release.txt)
tools="$ANDROID_HOME/build-tools/36.0.0"
platform="$ANDROID_HOME/platforms/android-37.0/android.jar"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
scripts=$(dirname "$(realpath "$0")")
cd "$tmp"

bash "$scripts/morphe.sh"

cat > AndroidManifest.xml <<XML
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.Slack" android:versionName="$version.0" android:versionCode="1">
    <uses-sdk android:minSdkVersion="30" android:targetSdkVersion="36"/>
    <uses-permission android:name="android.permission.INTERNET"/>
    <permission android:name="com.Slack.INTERNAL" android:protectionLevel="signature"/>
    <uses-permission android:name="com.Slack.INTERNAL"/>
    <queries><provider android:authorities="org.example.external"/></queries>
    <application android:label="@string/app_name">
        <provider android:name=".FileProvider" android:exported="false"
            android:permission="com.Slack.INTERNAL" android:authorities="com.Slack.files;other.files"/>
        <provider android:name=".OtherProvider" android:exported="false"
            android:authorities="@string/provider_id"/>
        <activity android:name=".Host" android:exported="true" android:taskAffinity="com.Slack"/>
        <activity-alias android:name=".Launcher" android:targetActivity=".Host"
            android:label="@string/app_name" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity-alias>
    </application>
</manifest>
XML
# Exercise a moved provider and an unrelated flag with identical instructions.
cat > EmojiPickerFeature.java <<'JAVA'
package slack.services.reaction.picker.impl.featureflags;
public class EmojiPickerFeature {
    public static EmojiPickerFeature ANDROID_UPLOAD_CUSTOM_EMOJI;
    public static EmojiPickerFeature OTHER;
}
JAVA
cat > Host.java <<'JAVA'
package com.Slack;
import slack.services.reaction.picker.impl.featureflags.EmojiPickerFeature;
public class Host extends android.app.Activity {
    public boolean isEnabled(EmojiPickerFeature flag) { return false; }
    public boolean upload() { return isEnabled(EmojiPickerFeature.ANDROID_UPLOAD_CUSTOM_EMOJI); }
    public boolean unrelated() { return isEnabled(EmojiPickerFeature.OTHER); }
}
JAVA
compile_dex() {
    javac --release 17 -cp "$platform" -d . Host.java EmojiPickerFeature.java
    "$tools/d8" --lib "$platform" --min-api 30 com/Slack/Host.class slack/services/reaction/picker/impl/featureflags/EmojiPickerFeature.class
}
compile_dex
mkdir -p res/values
echo '<resources><string name="app_name">Patch test</string><string name="provider_id">com.Slack.other</string></resources>' > res/values/strings.xml
"$tools/aapt2" compile --dir res -o res.zip
"$tools/aapt2" link -I "$platform" --manifest AndroidManifest.xml -o host.apk res.zip
jar uf host.apk classes.dex
java -jar morphe.jar patch --validate -p "$bundle" host.apk -o result.apk
"$tools/apksigner" verify result.apk
"$ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer" manifest print result.apk > result.xml
python3 - <<'PY'
from xml.etree import ElementTree

android = "{http://schemas.android.com/apk/res/android}"
root = ElementTree.parse("result.xml").getroot()
assert root.get("package") == "com.Slack.patched"
assert root.find("queries/provider").get(android + "authorities") == "org.example.external"
assert root.find("permission").get(android + "name") == "com.Slack.patched.INTERNAL"
assert {p.get(android + "name") for p in root.findall("uses-permission")} == {
    "android.permission.INTERNET", "com.Slack.patched.INTERNAL"
}
app = root.find("application")
assert app.get(android + "label") == "Slack Emoji"
assert app.find("activity").get(android + "name") == "com.Slack.Host"
assert app.find("activity").get(android + "taskAffinity") == "com.Slack.patched"
launcher = app.find("activity-alias")
assert launcher.get(android + "label") == "Slack Emoji"
assert launcher.get(android + "targetActivity") == "com.Slack.Host"
provider = app.find("provider")
assert provider.get(android + "name") == "com.Slack.FileProvider"
assert provider.get(android + "permission") == "com.Slack.patched.INTERNAL"
assert provider.get(android + "authorities") == "com.Slack.patched.files;com.Slack.patched.other.files"
assert "io.github.oyste.emoji" not in open("result.xml").read()
PY

analyzer="$ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer"
"$analyzer" dex code --class com.Slack.Host result.apk > host.smali
sed -n '/^\.method .* upload(/,/^\.end method/p' host.smali | grep -Eq 'const/16 [pv][0-9]+, 0x1'
sed -n '/^\.method .* unrelated(/,/^\.end method/p' host.smali | grep -q 'move-result '

"$tools/aapt2" dump resources result.apk > resources.txt
grep -Fq 'com.Slack.patched.other' resources.txt

# Opting out must still produce an ordinary in-place patch.
java -jar morphe.jar patch --validate -p "$bundle" -d "Install alongside Slack" host.apk -o standard.apk
test "$("$ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer" manifest application-id standard.apk)" = com.Slack

# A build missing the native switch must fail with a useful message.
sed -i 's/ANDROID_UPLOAD_CUSTOM_EMOJI/OTHER/g' Host.java
compile_dex
jar uf host.apk classes.dex
if java -jar morphe.jar patch -p "$bundle" host.apk -o missing.apk > missing.log 2>&1; then
    echo "Unexpected success without the native emoji switch"
    exit 1
fi
grep -Fq 'Cannot identify Slack' missing.log
echo "Native picker, unrelated flag, package names and missing-switch checks passed."
