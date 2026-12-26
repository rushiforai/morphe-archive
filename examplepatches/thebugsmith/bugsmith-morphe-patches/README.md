# 🐛️ Thebugsmith's Morphe Patches

Patch source for [Morphe](https://morphe.software), the patcher for Android apps.

[![Add to Morphe](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=thebugsmith/bugsmith-morphe-patches)

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.4.1](https://github.com/thebugsmith/bugsmith-morphe-patches/releases/tag/v1.4.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**7 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Chessbook**](PATCHES.md#chessbook-comchessbookandroid) | 1 | `1.3.54` | [`com.chessbook.android`](https://play.google.com/store/apps/details?id=com.chessbook.android) |
| 2 | [**Collegia**](PATCHES.md#collegia-comanonymousalienscu) | 1 | `16.046` | [`com.anonymousaliens.cu`](https://play.google.com/store/apps/details?id=com.anonymousaliens.cu) |
| 3 | [**Imposter**](PATCHES.md#imposter-comsokakimposter) | 1 | `1.0.41` | [`com.sokak.imposter`](https://play.google.com/store/apps/details?id=com.sokak.imposter) |
| 4 | [**Pingo**](PATCHES.md#pingo-compicoailanguageappandroid) | 3 | `5.4.10` | [`com.picoai.languageapp.android`](https://play.google.com/store/apps/details?id=com.picoai.languageapp.android) |
| 5 | [**Universal**](PATCHES.md#universal) | 1 | — | — |
<!-- PATCHES_END -->

### Patch details

- **Remove ads and trackers** (universal) - works on any app; each SDK is looked up first and skipped when missing, so an app without ads still patches cleanly. Options: **Ads** stubs the start-up and ad-request entry points of AdMob, AppLovin MAX, Unity Ads, Pangle, Meta Audience Network, InMobi, ironSource/LevelPlay, Vungle, Mintegral, myTarget and BIGO; **Analytics and crash reporting** turns off Firebase Analytics and Crashlytics, the Facebook SDK, AppMetrica, AppsFlyer and the Play install referrer, and sets the WebView metrics opt-out; **Advertising ID** drops `AD_ID` / `ACCESS_ADSERVICES_AD_ID` and disables Firebase's ad-ID collection. Options are applied at patch time - there is no in-app menu.
- **Pingo Premium** - bypasses the Superwall paywall (`Entitlement.isActive`), the Pairip installer check (`performLocalInstallerCheck`) and the login gate (`IdentityManager.isLoggedIn`).
- **Pingo Google login** - replaces the signature-bound GMS Google Sign-In with a browser OAuth 2.0 code flow (PKCE) against the app's own installed-app OAuth client, so login works on a re-signed build. Requires **Pingo Google login (manifest)**, which registers the redirect activity and its `com.googleusercontent.apps` intent filter.
- **Chessbook local gates** - removes local move admission limits and repertoire locks, skips the optional onboarding account/link prompts, and disables automatic OTA updates so the patched JS bundle is not overwritten. Server-side auth, billing and explicit login are untouched.

