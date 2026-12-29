# StepsApp analysis

## Supported build
- `com.stepsappgmbh.stepsapp` 6.21.1 (448), Android 12L / API 32+, ARM64 and ARMv7.
- Original with only ARM64: SHA-256 `d20618598a45e2e7bb82ed07435015d86cff64af7e518ae01c6d8f2b8d8c7df1`.
- Original with both ABIs: SHA-256 `0d5ab2853d807f07d0776d5a2e692c3dbadd18a0bf0511c491fbb33c2bd355ec`. Its DEX files, startup asset and ARM64 libraries are identical. It declares API 29, but only API 32 is supported.

## Restoration
PairIP moves parts of the app into programs for its own virtual machine and stops a re-signed app. `removePairipPatch` puts the original code back. Both patches depend on it.

- **Strings.** The startup asset has 32 tables with 1,456 strings. `PairipStrings` matches them to the classes that held them.
- **Lifecycle methods.** The startup asset also contains a DEX file with 11 methods, which the app calls through reflection. They are merged into the app and called directly.
- **SDK callbacks.** 20 methods exist only as programs. `SdkCallbacks` has them rewritten in smali.
- **Native libraries.** `libpairipcore.so` and the 26 programs are deleted. Of the other libraries only `librenderscript-toolkit.so` links to PairIP, so the official one from Cloudy 0.7.1 replaces it. Every supported ABI in the archive is restored, and the others are deleted.

## Unlock premium
The getters of the subscription tier (`Lm9h;->M`) and of the Pro type (`Lm9h;->L`) return lifetime access. The two methods that store them (`Lprc;->b` and `Lwah;->w`) get the same values, so their coroutines still finish as usual. There is no purchase in the store or on the server.

## MicroG support
Based on hxreborn's GmsCore support. `MicroGEdits` redirects Google services and push registration to Morphe MicroG 8 (`app.morphe.android.gms`). The manifest supplies the original package name and certificate SHA-1.

- **Sign-in.** AndroidX falls back to its Play services provider, and that provider to the older sign-in service instead of identity credentials.
- **Startup.** `MicroGStartupProvider` runs before Firebase. It drops push tokens from an earlier MicroG install and registers `MicroGNotice`, which offers a missing MicroG until answered, and again when signing in. The map has its own button.
- **Google Fit.** MicroG 8.0.1 accepts Fit requests but never answers them (`FitHistoryBroker.kt`). Building a request therefore throws, which the app's sync catches and reports.
- **Location on the map.** hxreborn's fix for it is left out, because this build does not contain `setMyLocationEnabled`.

## Updating
1. Compare the startup asset, all DEX files and the native libraries with the hashes in `StepsAppRelease`.
2. Recover the lifecycle DEX, the string tables and their classes again. The recovered field names must match those in the app's classes.
3. Map all callbacks to their new classes and programs. The numbered branches of merged lambdas move as well: in 6.21.1 the cleanup after a package replacement is case 22 of `Ls49;->invoke`, and the reaction to unplugged headphones is branch 11 of `Ls1;->run`.
4. Find the Premium getters and the methods that store the tier again.
5. Check that the patched APK has no `libpairipcore.so`, none of the programs and no remaining `VMRunner.invoke` call.
6. Check the certificate SHA-1, messaging receiver and restored sign-in action. Compare the names in `MicroGEdits` with hxreborn's list. Verify the missing-package check, both credential fallbacks, the map placeholder and that the Fit sync still catches exceptions. Check whether MicroG supports Fit by now and whether the app uses `setMyLocationEnabled`.

## Not tested
6.21.1 on a phone: startup, whether Premium survives a restart, step counting, widgets, exports and background callbacks. With MicroG, also check sign-in, maps, notifications and that the Google Fit sync ends with an error. Without it, check both download prompts. ARMv7 has never run on a device.
