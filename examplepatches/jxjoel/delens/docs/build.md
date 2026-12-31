# Build locally

Use JDK 21, the included Gradle 9.9.4 wrapper, Android SDK Platform 37.0 and
Build Tools 37.0.0, with ANDROID_HOME pointing to the SDK. Install using an
authorized Android SDK installation. The pinned plugin 2.3.1 resolves
Patcher 2.9.2 and smali. First use needs Maven Central, Google Maven, the
Gradle plugin portal, Gradle distributions, JitPack and Robolectric artifacts.
No private registry credentials are required.

```sh
sdkmanager "platforms;android-37.0" "build-tools;37.0.0"
./gradlew clean :patches:generatePatchesList :patches:test :extensions:extension:testDebugUnitTest
python3 tools/check-bundle.py
```

The catalogue task depends on the official buildAndroid task. Find the
combined Android and desktop bundle in `patches/build/libs/`. Use
`./gradlew :patches:buildAndroid` for a bundle-only build. The Android module
is an extension build input. Do not install it as a separate application.

See [testing](testing.md) for APK checks and [release setup](release.md)
for the optional GitHub workflow. Local builds use generic source metadata.
GitHub builds use the actual repository URL.
