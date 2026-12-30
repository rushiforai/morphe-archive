# Moneycontrol

`com.divum.MoneyControl`, `COMPATIBILITY_MONEYCONTROL`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Added 2026-10-14 on owner request: ads only. Pro and paywalled content are
server-side (entitlements and isPremium arrive from the server). First verified against
14.6.2 (versionCode 637). Updated 2026-12-18 to com.divum.MoneyControl 14.6.4
(versionCode 639, Play arm64-v8a, signer CN=Ganapathy, O=Divum Corporate Services). App
classes keep their names, members are R8-renamed. No single local ad-free gate exists: the
"ad_free" entitlement only hides the app wall and a few Pro rows, the interstitial checks
the Pro flag, and ad-free users simply get a menu ad config without slots. Disable ads
therefore makes every lookup on the ad repository return null (the class the menu's
ad-config parser, found by its slot-key strings "native_ad"/"splash_top"/"splash_bottom"/
"dfp_custom", hands its HashMap to; lookups = instance-of + Map.get shape), redirects
Utility's sticky-ad "show" to "hide" (log prefixes "Utility hideAndShowAds Visibility
VISIBLE/GONE"), nulls the BannerAd video_preroll_url/tv_preroll_url getters (every video
screen then skips the IMA preroll), and hides Taboola's TBLClassicUnit on fetchContent.
14.6.4 moved the app, the JJT SDK and the google_mobile_ads Flutter plugin from the classic
GMA SDK to the next-gen one (com.google.android.libraries.ads.mobile.sdk; the classic
classes left are only the mediation-adapter layer), so the GMA backstops now no-op the
next-gen loads (Interstitial/Rewarded/RewardedInterstitial/AppOpen ad and NativeAdLoader,
static entry and Companion, found by their load-callback parameter) without calling back,
hide the banner AdView on its (BannerAdRequest, AdLoadCallback) load, and make the shared
AdPreloader start answer false. The silent loads were re-checked 2026-12-18: no Java caller
waits on them (Utility's interstitial is fire-and-forget, JJT's interstitial handler is
never created, JJT banners only reset a flag). The Flutter screens' banner/native ads
report NO_FILL to Dart via the shared google_mobile_ads plugin hook (same anchors as
433/Expert Player). MobileAds initialize is kept (the Flutter plugin and the JJT SDK wait
on its listener), so rule 9 does not apply. MoneycontrolSmokeTest asserts every hook. Not
yet run on an emulator; the Akamai BAP SDK reports the signing-cert hash in its sensor
data, so check that the re-signed build still loads the news feed.

## Until 25 December 2026, from inside the entry

Experimental (owner decision 2026-10-14): shipped without a device test because the
emulator is blocked by Akamai even on the original app.

## Newer notes
