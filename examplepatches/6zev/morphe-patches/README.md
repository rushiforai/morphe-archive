# 🧩 tvQuickActions patches for Morphe

Unofficial [Morphe](https://morphe.software) patch bundle for **tvQuickActions Pro**
(`dev.vodik7.tvquickactions`), a button/key mapper for Android TV, Google TV and AOSP devices.

Not affiliated with the Morphe project or with tvDev. See the [NOTICE](NOTICE).

## ❓ About

tvQuickActions gates its premium features behind a bundled Google LVL fork, and since 3.8.0 it
loads a native engine (`libd.so`) from `Application.onCreate` that **aborts the process when the APK
is not signed with the original certificate**: an `INIT_ARRAY` constructor destroys a global mutex,
and every thread that locks it afterwards dies with
`FORTIFY: pthread_mutex_lock called on a destroyed mutex`. A plain "patch and re-sign" is therefore
impossible - an APK that is only re-signed crashes the same way, which is what the device log in
[docs/CRASH-ANALYSIS.md](docs/CRASH-ANALYSIS.md) shows.

The bundle contains three patches:

1. **Unlock premium** (bytecode) makes the licence policy's `allowAccess()` return true. That method
   is the only place the licence is decided: `checkAccess()` opens with `if (policy.allowAccess())`
   and answers the caller `LICENSED` without binding the licensing service or asking the server,
   and the validator re-checks the same method after a response.
2. **Unlock native engine** (native library) disarms the engine's anti-tamper in `libd.so` for
   `arm64-v8a` and `armeabi-v7a`: the constructor that destroys the mutex is redirected at the
   guarded constructor beside it, and the `udf #0` (SIGILL) and `0xdead` store (SIGSEGV) traps the
   verification routine carries are replaced by no-ops. The routine itself is left intact and is
   simply never called - running it in full ANRs the startup, and gutting its prologue breaks
   `nativeActions`, which is the JNI entry every key-code injection goes through.

3. **Never stop itself** (bytecode) keeps the app from stopping its own package. With "Use ADB
   speed up" on, the app runs its stop actions over its own ADB server, and it is in the recents
   list those actions work from, so it stops itself and restarts in a loop. The patch drops any
   command that stops its own package before it reaches the shell, in both the service command
   runner and the shell helper a custom "ADB command" action goes through.

**Unlock native engine** depends on **Unlock premium**, so selecting the former runs both.

Earlier releases also rewrote the licence checker, the DataStore shared counter, the
preference-store factory and the Firebase heartbeat storage while chasing this crash. None of them
was the cause, and three emitted dex the verifier rejects; all four are gone.

### How to use these patches

Add this repo URL in Morphe Manager → patch sources, then patch your own copy of the app:

```
https://github.com/6zev/morphe-patches
```

<a href="https://morphe.software/add-source?github=6zev/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.11.4](https://github.com/6zev/morphe-patches/releases/tag/v1.11.4)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;12 patches total
<details open>
<summary>📦 tvQuickActions Pro&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**Package name:** `dev.vodik7.tvquickactions`

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [ADB speed-up: keep the server alive](#adb-speed-up-keep-the-server-alive) | Stops the ADB speed-up server from exiting a few seconds after it starts. The engine's shutdown routine calls System.exit from a watchdog and from the "no client connected" path, which leaves the app without a socket and makes every key press fall back to a slow `input` command. The routine is turned into a return instead. |  |
| [ADB speed-up: verbose server logs](#adb-speed-up-verbose-server-logs) | Unlocks the engine's own log so a device log says why the ADB server stops. Every message the engine prints is gated by a level check that is always false in a release build; this patch makes it always true, so the lifecycle and both System.exit reasons show up under the "Server" tag. |  |
| [Never stop itself](#never-stop-itself) | Keeps the app from stopping its own package. Stop recent apps, Restart app and Force stop app all end in `am force-stop <package>` run over ADB, and the app is in the recents list it works from, so once an ADB connection is up the app stops itself, restarts, and loops every few seconds. The app only skips the foreground app, and only when the matching preference is enabled, so this covers what the preference does not. Custom ADB command actions are covered too, and such a command is logged under the TVQA-GUARD tag before it is dropped. |  |
| [Unlock native engine](#unlock-native-engine) | Patches libd.so so the engine runs on a re-signed APK: the anti-tamper constructor that destroys a global mutex is disabled, and the traps the verification routine plants inside its own code - udf #0 (SIGILL) and stores of the markers 0xdead and 0xdeadbeef (SIGSEGV) - become no-ops, leaving the routine's work intact. Without this the app aborts within a fraction of a second of launch. |  |
| [Unlock native engine (3.10)](#unlock-native-engine-3-10) | Disarms the anti-tamper in the 3.10 libraries by reading their constructor table, PLT stubs and JNI symbols instead of fixed offsets: the constructors return immediately, the mutex the verification routine destroys is left alone, the library can no longer be unloaded, and the JNI entry that aborts the runtime returns. |  |
| [Unlock native engine (3.9)](#unlock-native-engine-3-9) | Patches the 3.9 libraries so the engine runs on a re-signed APK: the constructors that carry the anti-tamper are turned into no-ops, the calls into its verification routine are removed, and the mutex the routine destroys is left alone so the threads that share it keep running. |  |
| [Unlock native engine (any version)](#unlock-native-engine-any-version) | Finds the constructor table, the PLT stubs and the JNI symbols inside the libraries instead of relying on fixed offsets, then disarms the anti-tamper: the constructors return immediately, the mutex the routine destroys is left alone, the library can no longer be unloaded, and the JNI entry that aborts the runtime returns. |  |
| [Unlock premium](#unlock-premium) | Reports the app as licensed, which unlocks the premium features. |  |

</details>

<details open>
<summary>📦 VidHub&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.oumi.utility.media.hub`

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass native install-source check](#bypass-native-install-source-check) | Adds a native seccomp trap for the NIS tamper exit on 64-bit ABIs and bundles the premium extension that arms it, so a re-signed VidHub starts and keeps premium. |  |
| [Unlock premium](#unlock-premium) | Unlocks VidHub local premium on all versions, both the TV app (com.oumi.utility.media.hub) and the mobile app (com.mac.utility.media.hub): seeds the VIP licence state, removes the playback quota, disables the NIS install-source risk dialog and traps the shell's native tamper exit. |  |

</details>

<details open>
<summary>📦 VidHub (mobile)&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.mac.utility.media.hub`

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass native install-source check](#bypass-native-install-source-check) | Adds a native seccomp trap for the NIS tamper exit on 64-bit ABIs and bundles the premium extension that arms it, so a re-signed VidHub starts and keeps premium. |  |
| [Unlock premium](#unlock-premium) | Unlocks VidHub local premium on all versions, both the TV app (com.oumi.utility.media.hub) and the mobile app (com.mac.utility.media.hub): seeds the VIP licence state, removes the playback quota, disables the NIS install-source risk dialog and traps the shell's native tamper exit. |  |

</details>

<!-- PATCHES_END -->

## 📱 Supported versions

| App version | Status |
|---|---|
| 3.8.0 (427) | ✅ use **Unlock native engine** - its instruction offsets come from this build |
| 3.9.0 (435) | ✅ use **Unlock native engine (3.9)** - same result, the library layout moved |
| 3.10.0 | ✅ use **Unlock native engine (3.10)** - structural, so it reads the layout instead of pinning it |
| any other 3.x | ⚠️ licence and never-stop only; both version-specific native patches refuse the build |

Each native patch is written for one build and says so before it changes a byte: it checks the
machine type, one instruction that identifies the build, and every instruction it rewrites, and it
refuses - naming the patch's declared compatibility - rather than damaging a library it does not
recognise. Selecting the patch for the other build therefore fails at patch time with
`is not the library this patch was written for`, which is the guard working, not a missing
feature. Pick the row above that matches the APK you are patching.

Get the **original, unmodified APK** (ApkMirror, UpToDown or the Play Store) — do not patch an
APK that was already modded, its fingerprints will not match.

## ⚠️ Notes and caveats

- Morphe signs the patched APK with its own key, so you must **uninstall the original app first**.
  App settings are lost unless the app ships its own backup/export.
- The native patch verifies the known layout of `libd.so` before it changes a byte and refuses a
  library that does not match, so a future release needs its offsets re-derived rather than being
  quietly damaged.
- Root is **not** required.
- A restored backup can carry a trigger or mapping that runs **Stop recent apps**, which kills
  every app in the recents list over ADB - including tvQuickActions itself, which then restarts
  every few seconds. Turn on **Don't kill foreground app** in the app before reusing an old
  backup.

## 🚀 Development

Requires JDK 21 and a GitHub Personal Access Token (classic) with the `read:packages` scope,
exported as `GITHUB_TOKEN`, plus `gpr.user`/`gpr.key` in `~/.gradle/gradle.properties`
(see the [patcher setup guide](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md)).
The Morphe Gradle plugin is hosted on GitHub Packages and cannot be resolved anonymously.

```sh
./gradlew :patches:buildAndroid
```

The built bundle lands in `patches/build/libs/patches-*.mpp`. Apply it locally with
[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop):

```sh
java -jar morphe-desktop-*-all.jar patch -p patches-*.mpp tvquickactions.apk
```

### Layout

```
patches/src/main/kotlin/app/tvqa/patches/
├── shared/Constants.kt                     # app compatibility (package, versions)
└── tvquickactions/
    ├── UnlockPremiumPatch.kt               # licence policy -> allowAccess() = true
    ├── NativeEnginePatch.kt                # libd anti-tamper disarm (ARM64/ARM32)
    └── NeverStopItselfPatch.kt             # drop commands that stop the app's own package
```

`docs/CRASH-ANALYSIS.md` records the device evidence behind the native patch, the exact bytes it
rewrites, the APK variants used to isolate the failure, and the dex-version trap.

## 📜 License

Licensed under the [GNU General Public License v3.0](LICENSE).
