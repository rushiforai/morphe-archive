# Facebook Background Playback

Ported from [fbbg 5.1.0](https://github.com/nguoiquanli/fbbg/tree/ee7703f).
The opt-in patch resolves player methods during patching and installs callbacks
from FbFragmentActivity.onCreate. It uses the existing Facebook media service.
Select **Facebook Background Playback** from NQL alone. Deselect **Keep playing in the background**
from other bundles and disable the LSPosed module for this package to avoid duplicate handlers.
Start with an unmodified APK. The resolver reads the input DEX, and wrappers are installed
during finalization so earlier scans can still see the original public pause and play methods.

## Desktop checks

Extract each APKM's base.apk into a separate directory. From the repository root,
run the following with a JDK and an Android 35 platform jar.

```sh
mkdir -p build/facebook
javac -d build/facebook patches/src/main/java/cv/nguoiquanli/fbbg/*.java tests/FacebookProfile.java
java -Xmx3g -cp build/facebook:patches/src/main/resources cv.nguoiquanli.fbbg.FacebookProfile /path/to/*/base.apk
javac -cp "$ANDROID_HOME/platforms/android-35/android.jar" -d build/facebook extensions/extension/src/main/java/cv/nguoiquanli/fbbg/*.java tests/FacebookBridgeTest.java
java -cp "build/facebook:$ANDROID_HOME/platforms/android-35/android.jar" cv.nguoiquanli.fbbg.FacebookBridgeTest
```

The profile check covers the supplied 577, 580, 584 and 589 builds. The optional
qualityPrepare observer is absent on 589. Native seek icon IDs are used only
when every DEX CRC matches the module profile. Other builds resolve drawable
names and fall back to Android icons.

## Device checks still required

- Patch and launch each APKM. Check Feed, full-screen Reels and profile Reels.
- Swipe partway and cancel, then swipe rapidly across items. Check for one audio stream and one session.
- Press Home and lock the screen. Verify playback continues, while manual pause stays paused.
- Check transport controls, artwork, seek position, playback speed and previous/next after manual swipes.
- Check 5-second seeks below 30 seconds and 10-second seeks at or above 30 seconds.
- Return to the foreground and verify quality and Data Saver preferences are restored.
