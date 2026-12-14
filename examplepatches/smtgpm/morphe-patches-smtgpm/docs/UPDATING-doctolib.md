# Updating the Doctolib patches for a new Doctolib version

Doctolib's interface is JavaScript; the patches only touch Java code that keeps its **names** from
one version to the next: the React Native modules of the SDKs (Adjust, Datadog, Sentry, Screeb,
Didomi), React Native's network client and react-native-webview, and the manifest. Nothing relies
on obfuscated names or on instruction offsets. A new Doctolib version therefore usually needs
**no code change**: you check it, then change the tested version number.

This guide can be followed without an AI assistant. Where one helps, a ready prompt is given; any
assistant that can read text will do, it does not need to run commands.

## What you need

- Java 17+, Python 3, `adb` (Android platform tools), and the Android SDK for the build
  (`ANDROID_HOME` set). Android Studio installs all of these.
- [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/releases) (the `-all.jar`), called
  `morphe-desktop-all.jar` below.
- An Android **emulator** (Android Studio → Device Manager, an image with Google APIs) or a test
  phone. Not your own phone: the test build is signed with another key and does not install over
  your patched Doctolib (uninstalling that one deletes its data).

## 1. Get the new version

Download the `.apkm` bundle of the new version from
[APKMirror](https://www.apkmirror.com/apk/doctolib/doctolib-prise-de-rendez-vous-en-ligne/).
Its version and versionCode are in the bundle:

```bash
unzip -p doctolib-NEW.apkm info.json | grep -E '"(release_version|versioncode)"'
```

## 2. Patch and check

Build the patches, then patch the new bundle with "Log network requests" on (it writes what the
checks below need to the log):

```bash
./gradlew :patches:buildAndroid
java -jar morphe-desktop-all.jar patch -p patches/build/libs/patches-<version>.mpp \
  -e "Log network requests" --continue-on-error -o doctolib-test.apk doctolib-NEW.apkm
```

The patcher prints `Applied: <name>` for each patch that worked, and `SEVERE` with the reason for
each one that did not. All 6 Doctolib patches must be applied.

Start the emulator, install and start the app while reading its log:

```bash
adb install -r doctolib-test.apk
adb logcat -c
adb shell monkey -p fr.doctolib.www -c android.intent.category.LAUNCHER 1
```

Wait for the home screen (on a fresh install, pick France when the app asks for the country: the
cookie notice comes after it), then:

```bash
adb logcat -d | grep -E "FATAL EXCEPTION|DoctolibConsent|Turned off .* AI|BLOCKED|mobile-ota-server"
```

| Expected in that output | Checks |
|---|---|
| No `FATAL EXCEPTION` | The app did not crash. |
| `DoctolibConsent: Refused all purposes and vendors` (fresh install) or `Consent already given or not required` | The consent hook ran. |
| `Turned off N AI feature switches` | The AI switches were found and set to false. |
| Some `BLOCKED` or `WEB BLOCKED` lines (Datadog, Screeb…) | Trackers are blocked. |
| No `mobile-ota-server` | No over-the-air update. |

To see every host the app contacts (a new tracker would show here):

```bash
adb logcat -d -s DoctolibNetwork | grep -oE "(-->|WEB) [A-Z]+ https?://[^/ ]+" | sort | uniq -c
```

- Everything as expected: go to step 4.
- A patch not applied, or a line missing: go to step 3.

## 3. Fix what failed

| Message or symptom | Patch / file | What it means, what to do |
|---|---|---|
| `OkHttpClientProvider.createClientBuilder() not found` | `shared/NetworkHooksPatch.kt` | React Native renamed its network client factory. Open the APK in [jadx](https://github.com/skylot/jadx), search the class `OkHttpClientProvider` (package `com.facebook.react.modules.network`) and use the method that returns an `OkHttpClient.Builder`. |
| `RNCWebViewClient already overrides shouldInterceptRequest` | `shared/NetworkHooksPatch.kt` | react-native-webview now has its own `shouldInterceptRequest`. Instead of adding the method, insert a call to `NetworkHooks.interceptWebRequest` at its start and return its result when it is not null. |
| `DidomiModule.initialize not found` / `Didomi.initialize call not found` | `misc/consent/RefuseConsentPatch.kt` | The Didomi React Native module changed. In jadx, open `com.reactnativedidomi.DidomiModule`, find the method that calls `Didomi.initialize`, and put its name in the patch. |
| `Adjust.initSdk not found` | `misc/privacy/DisableTrackingPatch.kt` | Adjust renamed its start method: in jadx, class `com.adjust.sdk.Adjust`, the static method that takes the config. |
| `...DdSdk: expected [initialize], found [...]` | same | Datadog renamed `initialize`: use the new name from the list. |
| `...RNSentryModule` / `...ScreebReactNativeModule`: `no promise method found`, or class not found | same | The SDK moved its module class: find the class that extends `ReactContextBaseJavaModule` in the SDK's package and use it. If the SDK was removed from Doctolib, remove its line. |
| `expo.modules.updates.ENABLED not found` | `misc/updates/DisableOtaUpdatesPatch.kt` | Expo changed its manifest key. Look for `expo.modules.updates` in `AndroidManifest.xml` (jadx shows it). |
| No `Turned off … AI` line, or AI features visible in the app | extension `AiSwitches.java`, `NetworkHooks.java` | Search the log for `configuration_api`: if the path changed, update `isConfiguration` in `NetworkHooks.java`. If new AI switches have other names than `ai_…`, `…_ai_…` or `assistant`, add a rule to `isAiKey` in `AiSwitches.java`. |
| A tracker host in the list of hosts that is not `BLOCKED` | extension `NetworkHooks.java` | Add it to `isTrackingHost`. |
| No `DoctolibConsent` line | `misc/consent/RefuseConsentPatch.kt` | The consent hook did not run. On a fresh install, pick the country and wait: the notice only comes after it. If it is still missing, see the Didomi line above. |
| `FATAL EXCEPTION` | the patch named in the stack trace | Read the stack trace (`adb logcat -d | grep -A 20 "FATAL EXCEPTION"`); the class names tell which patch. |

The patch files are in `patches/src/main/kotlin/app/smtgpm/patches/doctolib/`, the extension
classes in `extensions/extension/src/main/java/app/smtgpm/extension/doctolib/`. Each patch starts
with a comment that explains what it changes and why. After a change, run step 2 again.

### Prompt for an assistant

> I maintain Morphe patches for the Doctolib Android app. Here is the patcher's output (or the
> log lines) for a new Doctolib version, the guide `docs/UPDATING-doctolib.md`, and the patch
> file named in the failure. Following the table in step 3 of the guide, propose
> the smallest change to that file. If you need to see some code of the new Doctolib APK, tell me
> exactly which class to open in jadx and what to copy for you.

Paste the three texts after it.

## 4. Check by hand

The log shows what the patches did. Also check, in the emulator:

| What | How |
|---|---|
| Sign in and search | Sign in with your account, search a practitioner, open a profile: it works as before. |
| Doctolib assistant | Install the [Doctolib assistant](https://github.com/smtgpm/doctolib-alerts/releases/latest) app (the released APK), search there and press "Check all": results and slots show. If Doctolib changed its search API, the app shows an error: that is fixed in the app (`DoctolibApi.java`), and maybe in the list of allowed paths of `AvailabilityService.java`. |
| No AI | The home screen and the messages tab show no AI assistant or chat suggestions. |

## 5. Release

1. In `patches/src/main/kotlin/app/smtgpm/patches/doctolib/shared/Constants.kt`, set `VERSION`
   and `VERSION_CODE` to the values of step 1.
2. In `README.md` (table "Patched apps") and at the top of `docs/doctolib.md`, change the version
   and the APKMirror link.
3. Commit on `dev` and push:

   ```bash
   git commit -am "fix(Doctolib): Support Doctolib 5.22.0"
   git pull --rebase origin dev && git push origin dev
   ```

   The workflow publishes a pre-release (`v…-dev.N`). Merge `dev` into `main` for a stable
   release. `PATCHES.md` and the changelog are generated: do not edit them.

Versions that were not declared still patch, marked "experimental" in Morphe Manager, so users
are not blocked while a new version is being checked.
