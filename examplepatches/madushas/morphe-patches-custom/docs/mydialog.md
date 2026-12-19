# MyDialog patches

**App:** MyDialog (`net.omobio.dialogsc`) · target **18.7.0**
(versionCode 1130100232, minSdk 23, targetSdk 35) with 18.6.5 kept as the older
layout target. The current compatibility entry uses the intentional `test.omobio.dialogsc`
side-by-side package alias; the production fixture uses `net.omobio.dialogsc`.

The app is React Native + Hermes with a native security stack. The current patches cover
security/root/emulator checks, signature and SSL pinning, installer verification,
CleverTap, AppsFlyer, Firebase Analytics/Performance, hidden UI flags and the AI FAB.
See `mydialog/MyDialogVersion.kt` for the native-layout discriminator and
`docs/DEVLOG.md` for the 18.7.0 re-anchoring and emulator boot history.

## Independent 18.7.0 audit (2026-12-08)

Fresh apktool output is retained at `~/dev/work/audit/mydialog/apktool`.
The older recon in `~/dev/sandbox/mydialog_patch/docs/RECON-MyDialog.md` is useful only
as partial 18.6.5 context; 18.7.0 changed the native layout and removed the Facebook
app-event uploader.

### Additional patch candidates

| Priority | Candidate | Evidence and safe boundary |
|---|---|---|
| P1 | **Disable Firebase In-App Messaging** | `AndroidManifest.xml:207-214` registers both `FirebaseInAppMessagingDisplay` and `FirebaseInAppMessaging` components. Current tracker patches do not cover this channel. Add `firebase_inapp_messaging_auto_data_collection_enabled=false`, then verify impression/click collection stops. If promotional messages still render, suppress the display path separately rather than removing a registrar that app code may resolve. |
| P1 | **Suppress promotional banner feeds** | The Hermes bundle contains `anon_0_fetchFullWidthBannerSaga`, `anon_0_fetchMiniBannerConfigSaga`, `getBannerData`, `bannerConfig`, `fullWidthBanner`, and `miniBannerConfig`. These are first-party engagement/promo surfaces independent of the AI FAB. Return structured empty results at those saga boundaries so home/dashboard content renders without banners. Do not block ordinary account/package APIs. |
| P2 | **Suppress rating/NPS prompts** | `SET_RATING_POPUP_DATA`, `showRatingPopup`, `showStoreRate`, `showAppStoreRate`, `CSAT_CONFIGURATION`, and `shouldPopupRating` are present. Patch the rating-popup gate to false rather than globally renaming every `rating` symbol. |
| P2 | **Defensive CleverTap metadata cleanup** | `CLEVERTAP_USE_GOOGLE_AD_ID=1` and `CLEVERTAP_BACKGROUND_SYNC=1` remain in the manifest. The existing bytecode no-op/loopback patch is the real kill, but these values should be flipped to `0` for defense in depth. FCM push and cached inbox content stay intact. |

### Ad-SDK correction

`com/google/android/gms/ads` contains only `AdvertisingIdClient` classes. There is no
`MobileAds` implementation in this build. `com.google.android.gms.ads.AD_MANAGER_APP=true`
is a manifest/integration flag, not proof of an active display-ad SDK. Removing ad-ID
permissions and forcing that flag false is sufficient; no additional AdMob class patch is
justified.

### Feature boundaries

- `showO2A/showO2AShop/showO2ABuy/showUber/showDeleteAccount` are server-sent UI flags.
  The existing patch reveals screens only; it does not create server-side entitlements or
  make O2A/Uber orders succeed. No new flags should be inferred from the Hermes string
  table alone.
- Firebase Auth, Firestore and Remote Config are functional backends/configuration, not
  analytics to remove wholesale. Firebase Crashlytics is already false in the stock
  manifest. Keep FCM and Smooch support chat.
- Account loans, credit-limit adjustment, loyalty/star points, package activation and
  subscriptions are telecom account operations, not a client-side premium tier. Do not
  patch them as "Pro".

## Verification required

- Confirm the In-App Messaging opt-out exists in the patched manifest and capture startup
  traffic for analytics/impression/click beacons.
- Verify empty banner results do not leave loading spinners or trigger the common
  `handleNetworkError` danger banner.
- Test full-width/mini-banner, rating prompts, push, support chat, login and package
  activation separately. Static string presence alone is not device verification.
