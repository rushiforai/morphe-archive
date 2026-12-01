# French Tarot patches: technical notes

Tested: **French Tarot 3.3.2 (versionCode 50000036), arm64-v8a**, package
`com.eryodsoft.android.cards.tarot.lite` (Eryod Soft). Input is the single APK (APKPure ships the
same file as the Play Store, arm64 libs only).

| Item | Value |
|---|---|
| Signer certificate SHA-256 | `36d9f9b1c1043305643e5964c006270693d6a5afe92e26ce0621f7df437d23e2` |
| Signer certificate SHA-1 | `91bdba6de51848835fc4cd2254fb1d668880825f` |
| Engine | Java shell (`com.eryodsoft.android.cards.common.MainActivity`, R8-obfuscated helpers) around a native OpenGL game (`libnative.so`) |
| Ad SDKs | AdMob and AppLovin MAX (with many mediation adapters), Google UMP for consent |

The game logic is native and talks to Java through `MainActivity.native*` methods. The ad side:

- `nativeWithAds()` returns true only when the "ads" fragment exists and UMP says ads may be
  requested. `nativePreloadAd`, `nativeShowAd`, `nativeHideAd` and `nativeLayoutAd` do nothing
  when the fragment is missing.
- The fragment (`g2` in 3.3.2, extends the `n` slot holder) holds one slot per network
  (`y2` = AdMob, `as0` = AppLovin MAX). Placement 0 = interstitial, 1 = banner, 2 = rewarded.
- `MainActivity.onCreate` adds that fragment (tag `ads`) unless
  `getPackageName().endsWith(".full")`: the paid app shares this code and never creates it.

## Patches

| Patch | Source | How | Tested |
|---|---|---|---|
| Disable analytics and crash reports | `tarot/misc/privacy/DisableAnalyticsPatch.kt` | Manifest: `firebase_analytics_collection_deactivated=true`, analytics and Crashlytics collection `false`, AD_ID/SSAID collection `false`, all `google_analytics_default_allow_*` consent defaults `false`; the `AD_ID` and `ACCESS_ADSERVICES_AD_ID` permissions are removed (the advertising ID reads as zeros). Bytecode: the option handler `MainActivity.v(int, String)` calls `setCrashlyticsCollectionEnabled(nativeWithCrashs())` for `"crashreports"`, which would override the manifest; the argument is set to false before the call. | Emulator, fresh install with both patches: FA logs "App measurement deactivated via the manifest", consent `ad_storage`/`analytics_storage`/`ad_user_data` denied, the game's events and user properties "not sent". Game started normally. Crashlytics itself is not observable on the emulator (its registrar fails to load there in the original too). |
| Remove ads | `tarot/ad/RemoveAdsPatch.kt` | The `endsWith(".full")` result in `MainActivity.onCreate` is forced to true (found by the `".full"` string, the `String.endsWith` call and its `move-result`, so obfuscated names do not matter). The fragment is never created, so no ad SDK is asked for an ad, the UMP consent form is not shown, and the native game sees `nativeWithAds() == false`, as in the paid app. Reward videos go too. | Emulator: original creates the `ads` fragment and starts UMP; patched has neither, Standard 4-player game started, tip shown. Fresh install: the original shows the UMP consent form after ~45 s, the patched build never does. |

The ad SDK code stays in the APK; the patch only makes sure the app never starts it.

### Consent form and data collection

The first-launch "cookies" screen (Manage options / Consent) is Google UMP, opened only through
the ads fragment (`MainActivity.nativeCheckPrivacy` → `gs0`), where consent is required. With
"Remove ads" it never appears, and no ad network gets anything to consent to.

The form never covered Firebase Analytics (started in `MainActivity.onCreate`; the native game
sends events through `nativeLogEvent` and `nativeSetUserProp`) or Crashlytics (manifest
`firebase_crashlytics_collection_enabled=true`, plus the in-game "Crash reports" option). The
privacy policy collects both under "legitimate interest". "Disable analytics and crash reports"
turns them off.

The emulator crashed (host segfault) drawing the game with the host GPU; `-gpu swiftshader_indirect`
works.
