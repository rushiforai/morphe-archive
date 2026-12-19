# Gemini Task Mode Unlock (Morphe)

Morphe patch bundle for the **Google app** (`com.google.android.googlequicksearchbox`, AGSA),
verified against `17.82.15.ve.arm64` (versionCode `301847836`).

## What it does

Gemini's Chat/Task mode switcher and Task mode UI live in the Google app, not in the Gemini
shell (`com.google.android.apps.bard`). In AGSA 17.82.15 the feature is gated by `Lbgrb;`, which
refreshes a server-provided user feature-gate list and exposes:

| Method | Role |
| --- | --- |
| `Lbgrb;->i()Z` | Whether the current Remy mode is allowed; used across Robin UI/navigation |
| `Lbgrb;->g(Ljava/util/List;Lbgqq;)Z` | Underlying feature-gate allowlist check |
| `Lbgrb;->h()Z` | Inverted Remy-convergence gate used to initialize `k` state |

The patch forces `i()` and `g()` to `true` and `h()` to `false`. This bypasses the regional
feature-gate list that hides the Chat/Task switcher when Google withholds Task mode for the
current IP/region.

## Important limitations

- **Client-side gate only.** If Google's backend refuses Task mode requests from an unsupported
  region (UK/EEA/Switzerland/Nigeria), the UI may appear but task prompts or schedules can still
  fail or fall back. A VPN/exit node in a supported country remains the reliable way to use Task
  mode server-side.
- **Agent tab** in the side panel is a separate rollout and is not guaranteed by this patch.
- Tested by static verification against the base APK with the Morphe CLI; not yet verified
  end-to-end on a device.

## Supported version

- Package: `com.google.android.googlequicksearchbox`
- Version: `17.82.15.ve.arm64` (versionCode `301847836`)

Other versions may have different obfuscated class/method names; the patch fails with an error
instead of silently producing a broken APK.

## Install with Morphe

Add this repository as a patch source in Morphe Manager:

```
https://github.com/Zioyre/gemini-task-mode-unlock
```

Then patch the **Google** app. The Google app is a split APK; install the patched base together
with the original config splits (`split_config.xxxhdpi.apk`, etc.), or use Morphe Manager's
mount mode.

## Build

```sh
export ANDROID_HOME=$HOME/Android/Sdk JAVA_HOME=$HOME/.local/jdks/jdk-21
./gradlew -Porg.gradle.java.installations.paths=$JAVA_HOME :patches:buildAndroid --no-daemon
```

Output: `patches/build/libs/patches-1.0.0.mpp`.

## Verify against an APK

```sh
scripts/test-patch-apk.sh /path/to/google-app-base.apk
```

Uses the Morphe desktop CLI to patch the base APK and checks the patched `Lbgrb` methods with
`dexdump`.
