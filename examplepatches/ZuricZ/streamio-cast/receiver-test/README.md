# Cast receiver test (throwaway)

Step 1 of the order of work in `../CLAUDE.md`. It answers one question: does Stremio's receiver
app `C0CAF481` still load a plain MP4? The answer decides which receiver the patch uses.

## Build

```
export ANDROID_HOME=/path/to/android-sdk   # platform 35 + build-tools 35
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Test

1. Put the phone and the Chromecast on the same Wi-Fi.
2. Open **Cast receiver test**, tap the cast icon and pick the Chromecast. The MP4 in the URL
   field (Big Buck Bunny, from Google's public ExoPlayer test bucket) loads as soon as the
   session starts. **Load** sends it again.
3. Read the log on screen (also in logcat: `adb logcat -s CastTest`).

| Log | Meaning |
| --- | --- |
| `Session started … receiver "<name>" (C0CAF481)`, then `LOAD OK` and `Player: PLAYING` | Stremio's receiver works. Keep `C0CAF481`. |
| `Session START FAILED` | The receiver app does not launch (unpublished or removed). Use `CC1AD845`. |
| `LOAD FAILED` or `Player: IDLE (idle reason: ERROR)` | The receiver launches but rejects standard media loads. Use `CC1AD845`. |

To compare, select `CC1AD845` (Default Media Receiver), tap **Restart app**, and cast again.
The Cast SDK reads the receiver ID only once per process, so a restart is needed after changing it.
