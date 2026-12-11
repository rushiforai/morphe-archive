# Google Phone call recording patches

> [!CAUTION]
> ## Two-sided call recording currently fails on my POCO X8 Pro Max
> On HyperOS `OS4.0.7.0.XPLEUXM` with Google Phone `248.0.1022333004`, the patched clone opens and shows **Record**. When I start recording, Android denies the clone access to the direct `VOICE_CALL` audio stream even when the clone is the default phone app. The log shows `missing perms for source 4`. Android reserves `CAPTURE_AUDIO_OUTPUT` for system components. [Android documentation](https://developer.android.com/reference/android/media/MediaRecorder.AudioSource#VOICE_CALL)

[![Release workflow](https://github.com/balu100/GoogleDialerEnableCallRecording/actions/workflows/release.yml/badge.svg)](https://github.com/balu100/GoogleDialerEnableCallRecording/actions/workflows/release.yml)

Morphe patch for the original **Google Phone `248.0.1022333004` ARM64 APK** (version code **`20264708`**). It creates `com.google.android.dialer.morphe`, applies the clone crash fixes and enables the existing manual **Record** button. The clone runs without root, Shizuku or an ADB helper.

## Install

1. [Add this patch source to Morphe](https://morphe.software/add-source?github=balu100/GoogleDialerEnableCallRecording), or refresh it if you already added it.
2. Select the original Google Phone **`248.0.1022333004` ARM64 APK**, version code **`20264708`**.
3. Apply **Clone Google Phone and enable call recording (248 test)** and install the resulting clone.

This is the only patch in the [current release](https://github.com/balu100/GoogleDialerEnableCallRecording/releases/latest). See [installation and device testing](docs/testing.md) for device requirements and troubleshooting.

## Available patches

<!-- PATCHES_START EXPANDED -->
**[Add to Morphe](https://morphe.software/add-source?github=balu100/GoogleDialerEnableCallRecording)**

> **[v1.2.1](https://github.com/balu100/GoogleDialerEnableCallRecording/releases/tag/v1.2.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;1 patch total
<details open>
<summary>Google Phone&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Supported versions:**

| 248.0.1022333004 |
| :---: |
| Clone patch verified in Morphe Desktop. Direct call recording failed on the tested POCO. |

| Patch | Description |
|---|---|
| Clone Google Phone and enable call recording (248 test) | Build a separate Google Phone clone with the manual Record button and clone crash fixes. Direct call audio still requires system permission. |

</details>

<!-- PATCHES_END -->

## Compatibility and validation

- The patch targets the exact APK version and build listed above. It validates the recording gate, the DroidGuard rejection handler and the private lookup provider before editing them.
- Morphe Desktop successfully rebuilt the clone. The local checks verified the expected DEX changes and the cloned package name. Two-sided recording on the tested POCO failed with the audio permission error above.
- The original APK declares `com.google.android.dialer.support` as a required shared library. Android may reject installation if the device does not provide it. [Android documentation](https://developer.android.com/guide/topics/manifest/uses-library-element)

## Build

On Windows with a suitable JDK:

```powershell
.\tools\Build.ps1 -BuildOnly
```

This builds against checksum-verified official Morphe source releases without a GitHub token. To run the full local APK validation, place your original APK at `GooglePhone-248-base.apk` and run:

```powershell
.\tools\Build.ps1
```

Build outputs are under `patches/build/libs/` and `dist/`. APKs, device logs and local caches are excluded from the repository.

For the standard Gradle build, release workflow and contributing instructions, see [development](docs/development.md).

## License

See [LICENSE](LICENSE) and [NOTICE](NOTICE). This is an independent patch project using the [Morphe patch framework](https://github.com/MorpheApp/morphe-patcher).

