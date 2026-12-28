# Motion Cues auto-start tests

## Host tests

Replays whole trips through the ride logic and decodes readings in Play services' format. JDK 21 is enough:

```sh
python3 tests/motion-cues/run_tests.py
```

## On a device

`:patches:validateMotionCues` applies the patch to a private APK. With `-PmotionCuesTestPackage`, the manifest also declares a test receiver that only the shell can reach:

```sh
./gradlew :patches:validateMotionCues -PmotionCuesApk=/path/to/original.apk \
  -PvalidationOut=/path/to/empty -PmotionCuesTestPackage=com.motion.cues.sickness
```

Compile `device/Inject.java`, add it to the result as an extra DEX file, and sign it. Then send readings by activity type (0 vehicle, 3 still, 7 walking):

```sh
adb shell am broadcast -n com.motion.cues.sickness/xyz.urro.motioncues.Inject --ei type 0 --ei confidence 95
```

The app checks its license by package name, so a renamed copy closes itself. Keep APKs and keys out of this repository, and never release the test receiver; `tools/verify_release.py` checks for it.

## The Play services bug

Seen in Play services 26.40.32. For each reading it walks its subscribers in the order of their callbacks' hash codes, and returns at the first whose Physical Activity permission check fails. Uninstalled apps stay in that list until the phone restarts, and always fail. Ride announcements are worked out from those same readings, so they stop as well.

To see whether a phone is affected, look for subscribers without a package name:

```sh
adb shell dumpsys activity service com.google.android.gms/com.google.android.location.internal.server.GoogleLocationService
```
