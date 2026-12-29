# Native Antigravity sign-in on microG

2026-12-24 · Antigravity 2026.12.18.1048586977 (1000000144), arm64. The acceptance criteria are a native app session, one non-sensitive prompt with a response, and a follow-up in the same conversation after a cold relaunch. Account visibility alone passes none of these criteria.

## Evidence

- The app's account reader and authorization request both use GoogleAuth.API. For this exact version the client requests the Google Auth Aang service, ID 343. The auth-success and oauth-success deep link handlers in MobileMainActivity signal pluginRefreshBus. We found no evidence that these callbacks establish an app login.
- A service query by intent returned no matches even on a Google Play AVD where a broker log showed an actual dynamic bind. The static check in dev.2 is a conservative UI fallback. It cannot prove whether a provider implements GoogleAuth.API.
- Querying the **microG dynamic resolver** on Android 14 returned DummyService for the Aang action in all three tested releases. The normal auth proxy action, used as a control, returned a different component. For both RE builds we checked the original and package-prefixed Aang names. These calls were isolated resolver tests, not authentication attempts.
- Upstream [GmsService.java](https://github.com/microg/GmsCore/blob/v0.3.19.252432/play-services-basement/src/main/java/org/microg/gms/common/GmsService.java#L364) names ID 343. Its [service resolver](https://github.com/microg/GmsCore/blob/v0.3.19.252432/play-services-core/src/main/kotlin/org/microg/gms/chimera/ServiceProvider.kt#L29-L50) uses a fallback for unresolved actions. The [fallback](https://github.com/microg/GmsCore/blob/v0.3.19.252432/play-services-base/core/src/main/java/org/microg/gms/DummyService.java#L28-L36) returns API_DISABLED. The same behavior exists in [RE](https://github.com/MorpheApp/morphe-microg/blob/7.6.3-dev.6/play-services-base/core/src/main/java/org/microg/gms/DummyService.java#L28-L36). The older GoogleAuthService (ID 224) is a separate interface.
- [microg/GmsCore#4118](https://github.com/microg/GmsCore/issues/4118) reports API_DISABLED with the same app version on CalyxOS. The resolver result is consistent with that report. The reporter's actual bind has not been captured.

## Reproduce without an account

Use an isolated, booted emulator with no accounts and the original app installed. Run each test with only the stated service packages installed. These scripts print selected status fields and do not request tokens, read account names into reports, record the UI, or initiate sign-in.

```sh
scripts/check-native-signin.sh emulator-5608
# Run one applicable microG check
scripts/check-microg-auth-route.sh emulator-5608 com.google.android.gms
scripts/check-microg-auth-route.sh emulator-5608 app.revanced.android.gms
```

The provider check is specific to microG. A missing debug message is inconclusive. A component other than DummyService still needs a real end-to-end test. The native UI check reads English labels and cold-starts the app.

| Emulator | Provider | Native UI | GoogleAuth status |
| --- | --- | --- | --- |
| API 34 AOSP | None | Account loading error | SERVICE_INVALID |
| API 34 AOSP | RE 7.6.2 only | Account loading error | SERVICE_INVALID |
| API 34 AOSP | RE 7.6.3-dev.6 only | Account loading error | SERVICE_INVALID |
| API 34 AOSP | microG 0.3.19.252432 + Companion 0.3.19.52225 | Account loading error | SERVICE_INVALID |
| API 37 Google Play | Play services 26.11.36 | Update Google Play services | DEVELOPER_ERROR |
| Same API 37 Google Play AVD | Play services 26.49.34 | Welcome, then Google account entry | No GoogleAuth error observed |

On AOSP the stock app first reported a missing Play Store, or a signature mismatch with standard microG and Companion. It did not log API_DISABLED on these devices. The separate resolver check isolates a later dependency. The Google Play control uses a different Android version. Only compare Play services versions within the same AVD to isolate the impact of an update.

## Google Play control procedure

On the same account-free API 37 emulator, install the original matching Google Play services APK set using `adb -s emulator-5610 install-multiple -r /path/to/set/*.apk`. We used 12 files from an arrows M08, build 260400-1044288524. All 12 SHA-256 checksums matched the source. The Play Store remained at 50.7.34-31 and the Antigravity build was unchanged. Rerun the signed-out app test, then tap Sign In manually. The Google account activity opened. Skip phone number discovery and stop at the account entry screen. No credentials were entered. These APKs are not part of this repository.

## What remains

An earlier local clone probe returned UNREGISTERED_ON_API_CONSOLE through Android AccountManager. That is a different path. It does not establish which registration or scopes the stock client needs. A new OAuth client cannot implement a missing service. The app's requested aicode, cclog and experimentsandconfigs scopes were not found in Google's [public catalog](https://developers.google.com/identity/protocols/oauth2/scopes). This alone does not establish eligibility. See the [official Antigravity FAQ](https://antigravity.google/docs/faq/) for runtime and credential restrictions.

Retest when upstream provides a compatible native authorization service. Confirm actual resolution, load accounts, complete interactive sign-in, send a harmless message and check the response. Force-stop and reopen, continue the same conversation, then verify sign-out and cancellation. Keep personal identifiers, tokens, and full logs out of reports.

## Check for an upstream build

Run `scripts/check-auth-upstream.sh` with authenticated GitHub CLI and jq. This read-only command lists the head revisions and merge states of [#4052](https://github.com/microg/GmsCore/pull/4052), [#4119](https://github.com/microg/GmsCore/pull/4119) and [#4128](https://github.com/microg/GmsCore/pull/4128), plus recent upstream and RE release tags. It downloads no APKs. A changed tag or merged PR calls for a fresh test. The status alone does not show that any release contains the changes.

On 2026-12-24 the three PRs were open. The upstream releases checked were v0.3.19.252432, RE 7.6.2 and RE 7.6.3-dev.6. Neither of the two CI runs checked for #4052 and #4128 had downloadable artifacts. No custom microG build was installed on a user's device.

### Version evidence and scope of the controls

Gemini Neon reviewed the emulator observations and the public SDK information. On the Play emulator, Aang binding was visible in the broker log with Google Play services 264934035. The app reached account entry despite an empty static service query. The earlier build 261136035 showed the update prompt. The two samples do not establish a minimum acceptable version. The manifest resource `google_play_services_version` is 265120000, above the working sample. Do not use that resource as an account-entry cutoff.

The tested microG version codes were 252432038 (upstream), 255070343 (RE 7.6.2), and 255070349 (RE 7.6.3-dev.6). A string search in classes.jar from Google's public Maven releases of play-services-auth-base 18.3.4, play-services-auth 22.0.0 and play-services-basement 18.12.1 found no Aang action. The 12451000 constant found for IAuthService belongs to the other action. We did not establish an Aang minimum using this sample.

### Upstream follow-up

Neon's recommended retest target is an official build containing both the Aang service (#4052, reviewed at `986e6e4`) and the Antigravity package entry (#4128, `6d4f9a7`). These heads diverged from the same base. The author of the alternative #4119 (`9d0fcca`) reported a successful bind without API_DISABLED on Waydroid. That report does not confirm an authenticated conversation. No upstream PR was merged into this project.

After an official release, repeat on an OS with built-in microG support as well as the existing AOSP control. Record account loading separately for no account and an existing test account. Check the service used by the app and the result of sign-in separately. **The shell tests above intentionally refuse devices with accounts.** Use the native UI for the signed-in pass and do not export private logs.

Neon compared the #4128 diff with the original APK's V3 signing certificate reported by apksigner and the permission check in #4052. The SHA-256 certificate digest matches the official Antigravity package and the entry includes ACCOUNT. This comparison applies only to the original signed package. It confirms neither a session for a re-signed app nor the service behavior after sign-in. There were no new test files in the two reviewed PR diffs. We did not install unofficial PR builds or use live credentials in these tests.

The native microG acceptance checks remain open. No account session, message exchange or continued conversation after relaunch has been verified.

### Official microG F-Droid channel

The upstream check also uses curl to read the [microG F-Droid repository](https://microg.org/fdroid/repo/) index for the highest published version code of com.google.android.gms. This is an update indicator only. Use the normal signed distribution channel to install updates. On 2026-12-24 the index listed version 0.3.19.252432 (252432038). Its listed SHA-256 matched the local upstream APK used for the emulator tests. Neon reviewed the release variants and recommended skipping the Huawei and alternate-package builds of that same release. Those two variants were not run.

## Local upstream integration test (2026-12-24)

After the release comparison, a separate local build combined the exact upstream heads of [#4052](https://github.com/microg/GmsCore/pull/4052) and [#4128](https://github.com/microg/GmsCore/pull/4128). No changes to either implementation, the official Antigravity app, OS verification or account permissions were made. No PR or GitHub fork was created. No live accounts were used.

Reproduction on macOS arm64, JDK 17, Android SDK 35, stock AOSP API 34 arm64 test AVD with no accounts. Start from a fresh local checkout of microg/GmsCore with the two PR heads fetched. The common base was `998388eba3cc2e09deae4a5387c962e3fc6770e4`.

```sh
git switch -c local/antigravity-integration 986e6e47033a46e5a008aa940444139d943f9854
git merge --no-ff --no-edit 6d4f9a705175d9b6d2fc8f96b1787e9d2db449c1
export GRADLE_MICROG_VERSION_WITHOUT_GIT=1
./gradlew --no-daemon --max-workers=4 :play-services-core:assembleVtmDefaultDebug
./gradlew --no-daemon --max-workers=4 :vending-app:assembleDefaultDebug
```

Both builds passed. The local merge was `964cde147465a4a3083b4334cb24a1db99c75e4f`. Core 252432000 and Companion 85222500 shared the same development signing certificate. These local version codes are CI defaults. Do not install over a user's signed release. Test only on an empty emulator. Keep the official Antigravity 1000000144 package installed throughout.

| Trial | Aang service lookup | Stock app |
| --- | --- | --- |
| Official microG 0.3.19 and Companion | DummyService | SERVICE_INVALID |
| Local Core only | GoogleAuthAangService | Missing Play Store, SERVICE_INVALID |
| Local Core and matching Companion | GoogleAuthAangService | Invalid Google Play services signature, SERVICE_INVALID |
| Same pair after reboot and cold boot | GoogleAuthAangService | Same signature error, empty crash buffer |

Both static and dynamic lookup identified the service in the integrated build. The resolver call was a separate diagnostic. There is no evidence of a successful app bind or account authorization. Neon attributed the remaining failure on stock AOSP to the Google Play services signature check. The package entry for Antigravity in microG does not change the identity of the services package checked by Antigravity.

During initial emulator setup the system process crashed in GateKeeper. On two abrupt emulator restarts Android also failed to read the Companion ZIP. Reinstalling with adb install -r --no-streaming --no-incremental, syncing the guest filesystem and shutting down normally gave a stable test. Host and installed APK SHA-256 values matched after both an Android reboot and a full power-off and restart. No claim is made about which step fixed persistence. The signature error remained.

The emulator was powered off. No credential entry, sign-in completion, message exchange or conversation persistence was achieved. Retest if a supported native client or environment accepts the service provider without weakening validation.

### Independent local binding test

On 2026-12-24 the account-free API 34 emulator ran the permission-free test app twice. Each run used a new disposable signing key, separate from the local microG debug key. Both runs received a live Binder from the integrated GoogleAuthAangService, observed the IGmsServiceBroker descriptor and unbound successfully. No account methods or application RPCs were invoked. The test app was removed after each run. The emulator crash buffer was empty.

Run from this repository with Android SDK platform 34, build tools 37.0.0, a JDK and ANDROID_HOME configured. Use only a disposable, account-free emulator with the locally built debug Core installed.

```sh
scripts/test-native-binding.sh emulator-5612 /path/to/local-debug-core.apk
scripts/check-native-signin.sh emulator-5612
```

The test rejected a non-emulator serial and a different APK digest. On the subsequent stock app launch, account loading still failed with SERVICE_INVALID and an invalid Google Play services signature message. Neon confirmed the separate test demonstrates service binding only. It provides no evidence that Antigravity can connect, authorize a user or exchange messages. Both installed APK hashes were unchanged when the emulator was powered off.
