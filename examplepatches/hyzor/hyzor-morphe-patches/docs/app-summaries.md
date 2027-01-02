# How each app's patches work

One paragraph per app. The linked page is that app's handbook: the hook map, the port history,
the known issues and the on-device verification record. Patch names, options and supported
versions are in [PATCHES.md](../PATCHES.md).

## 1Weather

Forces the on-device premium decision — the `isPremiumUser` flag getter and its Compose
flow, the purchase sync (boxed `Result.success(true)`) and the stored plan getter
(`LifetimePlan` singleton) — so the gold badge, the premium icon and the ad-free surfaces
come up on a clean install. Hide Shorts drops the `SHORTS` key from the Today screen's
card order, Hide Skyla switches the AI assistant's remote-config gate off, and Disable
tracking kills the telemetry stack: AppsFlyer, Google's UMP consent flow and startup
dialog, the Blend/InMobi/CloudX ad stack, Firebase Analytics events and user properties,
Crashlytics, MoEngage events and user attributes, and the app's own DataStore/Swish backend
including its INSTALL beacon, plus the Firebase manifest flags and the advertising-ID
permissions. MoEngage's SDK still starts for push and may report its own session data. The InMobi
SingleHandshake compliance call stays (killing it makes the app show a fake-EEA privacy
dialog).

[Port notes, hook map and verification →](apps/1weather.md)

## atvTools

Seeds the Play Billing helper's purchases `StateFlow` with a synthetic `Purchase`, closes the
`PremiumActivity` upsell before it renders, disables the two native anti-tamper checks in
`liba.so` for arm32/arm64/x86_64, and spoofs the stock certificate in the `X-Android-Cert`
header so the re-signed build keeps looking like the original. Disable tracking also turns off
the Firebase Analytics/Crashlytics/Sessions flags and upload components, removes the ad-ID and
install-attribution permissions, no-ops Google UMP consent and AdMob initialisation, and hides
the app-open and native ad slots. Plain APK.

[Port notes, hook map and verification →](apps/atvtools.md)

## Calm

Forces the `Subscription.valid` flag and its repository helper, neutralises the free-session
limit and the server-set content locks, and hides the Home/Sleep/Discover premium upsell cards
while leaving the subscriber-only Bedtime Reminder. Server-side entitlements and CDN checks are
unchanged, so some media (for example Daily Move) can still return HTTP 401. Targets the
arm64 XAPK.

[Port notes, hook map and verification →](apps/calm.md)

## Chess.com

Twenty-seven patches, most of them on the bundle's Java extension: the **hyzor's Patches** row switches features
on and off, Stockfish downloads its engine while patching (arm64-v8a and armeabi-v7a from
upstream, x86_64 built from the same source for emulators and Windows Subsystem for Android),
Arrows draws on game, puzzle and review boards (the review bar is its own switch), all-square
coordinates label every square, Disable FLAG_SECURE allows screenshots during live games,
Prefer IPv4 reorders OkHttp and Lichess DNS answers off by default, and Clone installs alongside
the stock app as `com.chess.hyzor`. The tracking patch stops the app's own
analytics, Crashlytics, AppsFlyer and the Google and Facebook collection defaults. Only the current
target is supported.

[Patch groups, caveats and credits →](apps/chess-com.md)

## Duolingo

Writes the premium fields on the `LoggedIn` `User` only, so the signed-in account reads
Super (or MAX) while other profiles stay real. Email login on the re-signed build needs the
login-integrity patch, which every other Duolingo patch depends on. The tracking patch
silences Sentry (crash reporting, tracing and session replay), Adjust attribution and
Firebase Analytics, and strips the advertising-ID permissions from the ad SDKs. The AMOLED
dark theme patch (ported from hxreborn/morphe-patches) replaces the dark theme's dark-grey
backgrounds with pure black.

[Hook changes and verification →](apps/duolingo.md)

## FolderSync

Forces the three premium booleans in `VersionFeaturesConfig` — `isPaidVersion`,
`webhooksAllowed` and `automationAllowed` — plus the `premium_version` preference, so every
config the app rebuilds stays fully licensed and the ads stay off. The lite build already
ships `Int.MAX_VALUE` account and folder-pair limits. A second **Disable tracking** patch
turns off Firebase Analytics, Crashlytics and Sentry, removes the advertising-ID and Play
install-referrer permissions, and skips Google's ad-consent form and ad requests.

[Port notes, billing details and verification →](apps/foldersync.md)

## IMDb

Hides IMDb's own "Sponsored" banners and the video ads before trailers, stops the Amazon
Publisher Services and Google Mobile Ads SDKs from starting, and blocks the third-party trackers
(comScore, Branch, AWS Pinpoint, the Amazon clickstream and the Play install-referrer lookup) while
removing the advertising-ID and tracking permissions. Google sign-in and push notifications are
routed through Morphe MicroG; a separate, off-by-default *Disable Braze* patch turns off Braze
(including push), and *Hide rating prompt* removes the rate-app dialog. IMDb is free with no paid
ad-removal tier, so nothing paid is unlocked. APK only; arm64-v8a/armeabi-v7a, Android 11+.

[Port notes, hook map and verification →](apps/imdb.md)

## Notesnook

Two patches on a Java extension: **Unlock Pro** rewrites the `subscription` object inside the
user JSON in the OkHttp callback that feeds it to React Native (plan → Believer, status →
active), and **Material You theme** recolors the two default themes in the app's MMKV settings
from the system accent on every launch. Both hooks sit in unobfuscated third-party module
code, so they survive Notesnook's own updates. Unlock Pro needs a signed-in account and is
client-side only — storage, attachment size, monographs and SMS 2FA stay server-enforced.
There is deliberately no tracking patch: the telemetry audit found nothing to disable
([details →](apps/notesnook.md)).

[Port notes, onboarding and verification →](apps/notesnook.md)

## Nova Launcher

Returns `true` from the static Prime gate and the subscription-on-record check, and seeds the
app's own direct-license state; the newer Plus tier stays gated. Telemetry off forces the
app's own "consent not granted" state and stops Amplitude and the ad fetch; the internet patch
removes `INTERNET` outright and is enabled by default. *Remove AI and promotions* holds Nova's own
feature switches off, which hides Nova AI, Nova Agents, rewards, eSIM plans and Plus offers. Another manifest patch,
also on by default, removes both location permissions, so Nova cannot read device location (at the cost of
location-dependent features).

[Port notes, hook map and on-device verification →](apps/nova-launcher.md)

## NYT Games

Forces `SubauthEntitlementClientImpl.P()`, the bit the app reads as Games-subscribed, so
archives and bonus puzzles open. AMOLED Black covers the native UI only — the games are
WebViews with the website's own dark theme. A third patch disables AppsFlyer attribution,
Datadog, Firebase Analytics/Crashlytics/Performance and the Google Mobile Ads SDK, and
removes the advertising-ID permissions.

[Port notes, verification and the AMOLED write-up →](apps/nyt-games.md)

## nzb360

Rewrites the four `NZB360LicenseHelper` checks and the Upgrade Center's `isSubscribed()`, so
All Access is active for every service module. Credits and Feature Bounties stay ungranted.
The tracking patch turns off Firebase Analytics, Crashlytics and Firebase Sessions, removes the
advertising-ID and installer-attribution permissions, and forces the in-app analytics switch
off.

[Port notes, hook map and verification →](apps/nzb360.md)

## Projectivy Launcher

Flips the inverted `StateFlow<Boolean>` premium flag and neutralises the license writer;
tracking off ports the five-hook patch for analytics, Firebase Performance, the ad ID and the
Installations/Crashlytics hosts. Ships as both the universal APK and the arm64 APKM.

[Port notes, hook map and verification →](apps/projectivy-launcher.md)

## Sleep as Android

Premium is decided on-device: the Play Billing signature check is rewritten and the two
tamper flags cleared, so the paid `com.urbandroid.sleep.full.key` unlocker is neither needed
nor compatible. A companion *Disable tracking* patch turns off Google Analytics for Firebase,
pins the Facebook/Google ad opt-ins off and removes the advertising-ID and install-referrer
permissions. APK only.

[How the app decides you are premium →](apps/sleep-as-android.md)

## SnoreLab

The premium decision was restructured, so the patch now stores the `remotePremiumActive`
flag, fakes the expiry date and forces the merged `SnoreLabPremiumStatus` object — every
premium surface reports Premium while the backend still sees the real account. *Disable
tracking* stops AppsFlyer, Google Analytics for Firebase, Crashlytics, Performance/Sessions and
Customer.io's analytics pipeline, forces the in-app *Third Party Tracking* consent off, and
removes the advertising-ID and install-referrer permissions; push notifications keep working,
AppsFlyer deep links do not. Recording needs the
microphone permission — grant it again after every reinstall. XAPK.

[Port notes, verification and billing details →](apps/snorelab.md)

## Solid Explorer

Rewrites any non-Pro `LicenseState` to `PREMIUM_PRO` at the `LicenseDetails` constructor, so
every gate unlocks and the ad views are never created, and presets the licensing manager's
initialized flag so features waiting on it (paid icon packs, storage analyser volumes) stay
listed instead of hidden. Telemetry off uses the app's own analytics switch plus the Firebase
manifest flags.

[Port notes, hook map and verification →](apps/solidexplorer.md)

## Sparkle TV

Returns `true` at the single `kh.y.e` gatekeeper and pins the license mask, including the
setup wizard's own copy. VOD artwork is capped at 960×540dp so movies and series render on a
4K/640 dpi TV. Disable tracking silences Firebase Analytics, Crashlytics and Firebase Sessions
and drops the advertising-ID permissions. Android TV, APK.

[License model, hook map and verification →](apps/sparkle.md)

## Symfonium

Forces the obfuscated license manager's persisted state to `42` (`0x2a`, licensed), makes its
suspend native key check return `true`, hides the trial-expiry notice and no-ops the native
verdict callback so the app's own premium gates open. Spoofs the stock signing certificate in
the `X-Android-Cert` header for the re-signed build. Android TV APK; client-side features only.

[Port notes, hook map and verification →](apps/symfonium.md)

## Trakt

Sets the VIP bit on both `User` constructors — the API mapping and the cached-session
decoder. Fix sign-in routes OAuth through a regular Custom Tab, because Digital Asset Links
verification fails on a re-signed build. Disable tracking silences Firebase Analytics and
Crashlytics (which the app force-enables at startup) and drops the advertising-ID permissions.

[Sign-in, hook map and verification →](apps/trakt.md)

## Yahoo Finance

Turns off the app's feature flags for Yahoo Scout and the other AI surfaces, Plus upsells and
prompt steps, and kills the Sponsored Moments ad fetcher, quote ad modules and video ads
(article WebView ads are hidden by injected CSS). Block analytics turns off the SDK switches
for AppsFlyer, comScore, Chartbeat, Embrace and Google Analytics, no-ops AppsFlyer/Adjust/
Kochava starts, and blocks their hosts at `URL.openConnection()` and DNS. GmsCore
support (off by default) routes Google sign-in and push through Morphe MicroG 8, and an
optional proxy patch routes Java traffic through a chosen SOCKS5/HTTP proxy.

[Port notes, hook map and verification →](apps/yahoo-finance.md)
