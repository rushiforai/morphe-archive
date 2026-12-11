# Installation and device testing

The patch bundle has passed local build and bytecode checks. The direct two-sided recording attempt on the tested POCO failed because Android denied access to call audio. Use Morphe's signing and installation process; the locally generated `verification/GooglePhone-248-clone-unsigned.apk` is an unsigned validation artifact.

## Record the baseline

With USB debugging enabled on your own device, the following commands inspect its current configuration:

```powershell
New-Item -ItemType Directory -Force verification | Out-Null
adb devices
adb shell pm path com.google.android.dialer
adb shell dumpsys package com.google.android.dialer > verification/phone-package-before.txt
adb shell pm list features > verification/phone-features.txt
adb shell cmd role get-role-holders --user 0 android.app.role.DIALER
adb shell cmd appops get com.google.android.dialer RECORD_AUDIO
```

Check the installed version and whether `CAPTURE_AUDIO_OUTPUT`, `CAPTURE_VOICE_COMMUNICATION_OUTPUT`, `MODIFY_AUDIO_ROUTING` and `RECORD_AUDIO` are actually granted. A requested manifest permission is not a granted permission. The presence of the `com.google.android.apps.dialer.call_recording_audio` system feature does not prove that a cloned app can access its backend.

## Apply and install the patch

1. [Add this source to Morphe](https://morphe.software/add-source?github=balu100/GoogleDialerEnableCallRecording), or use the [published bundle](https://github.com/balu100/GoogleDialerEnableCallRecording/releases/latest) as a local source.
2. Select the original Google Phone `248.0.1022333004` ARM64 APK, version code `20264708`.
3. Apply **Clone Google Phone and enable call recording (248 test)**. It produces `com.google.android.dialer.morphe`.
4. Install the clone as a regular app with Morphe. Preserve the original dialer and its data so you can switch back to it.

If installation fails with `INSTALL_FAILED_MISSING_SHARED_LIBRARY` for `com.google.android.dialer.support`, the firmware lacks a library required by the original APK. [Android documentation](https://developer.android.com/guide/topics/manifest/uses-library-element)

## Test manual recording

Use an unlocked device and a normal test call with the other participant's knowledge:

1. Check whether the Call recording settings entry appears.
2. Check whether the Record button appears and is enabled.
3. Record 20–30 seconds, with each participant saying a separate recognizable sentence.
4. Verify the application's existing recording announcement or tone and visible indicators.
5. Stop recording, finish the call, and open the recording from call history.
6. Confirm both participants are audible, the duration is correct, and the file can be reopened.
7. After the basic test passes, test incoming calls, Bluetooth and Wi-Fi calling separately. Results can differ between audio routes.

Do not test with an emergency call. The patch does not remove conference, video, RTT or other call-type restrictions.

| Symptom | Next condition to inspect |
|---|---|
| Settings entry is missing | Feature instance availability, direct boot state and which APK is actually loaded |
| Record button appears but is disabled | `callAudioAvailable` and granted permissions |
| Recording starts but is empty or captures only one participant | Tidepods/vendor audio backend and actual UID permissions |

## Collect logs and roll back

```powershell
adb logcat -d > verification/phone-logcat-after.txt
adb shell dumpsys package com.google.android.dialer.morphe > verification/phone-package-after.txt
```

Keep device logs local; the repository ignores `verification/`.

To switch back, restore the original app as the default Phone application. Preserve the original package data and call history.

There is no automatic-recording patch in this bundle. Assess that feature separately after manual audio capture has been verified.
