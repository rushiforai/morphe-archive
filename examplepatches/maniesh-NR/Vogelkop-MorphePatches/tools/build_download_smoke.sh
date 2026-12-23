#!/usr/bin/env bash
# Compile a disposable smoke activity for a clean Android test image only.
set -euo pipefail
cd "$(dirname "$0")/.."
bt=$(ls -d "${ANDROID_HOME:?}"/build-tools/* | sort -V | tail -1)
sdk=$(ls -d "$ANDROID_HOME"/platforms/android-*/android.jar |sort -V |tail -1)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cat >"$tmp/AndroidManifest.xml" <<'MANIFEST'
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="app.template.extension.downloads">
  <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="35"/>
  <application android:theme="@android:style/Theme.Material.Light">
    <activity android:name=".DownloadSmoke" android:exported="true"/>
    <activity android:name=".DownloadReceiver" android:exported="true">
      <intent-filter>
        <action android:name="android.intent.action.SEND"/>
        <category android:name="android.intent.category.DEFAULT"/>
        <data android:mimeType="text/plain"/>
      </intent-filter>
    </activity>
  </application>
</manifest>
MANIFEST
javac --release 8 -cp "$sdk" -d "$tmp/classes" extensions/downloads/src/app/template/extension/downloads/*.java tools/DownloadSmoke.java tools/DownloadReceiver.java
"$bt/d8" --lib "$sdk" --min-api 26 --output "$tmp" "$tmp"/classes/app/template/extension/downloads/*.class
"$bt/aapt" package -f -M "$tmp/AndroidManifest.xml" -I "$sdk" -F "$tmp/test.apk"
(cd "$tmp" && zip -q test.apk classes.dex)
"$bt/zipalign" -f 4 "$tmp/test.apk" "$tmp/aligned.apk"
keytool -genkeypair -alias smoke -keystore "$tmp/key.jks" -storepass disposable -keypass disposable -dname 'CN=Test' -keyalg RSA -validity 1
"$bt/apksigner" sign --ks "$tmp/key.jks" --ks-pass pass:disposable --out "$1" "$tmp/aligned.apk"
