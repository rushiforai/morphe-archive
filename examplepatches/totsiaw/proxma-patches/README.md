# Proxma Patches

Morphe patch bundle for My Telenor, Investify, Simosa (Jazz), OLX, MTProxy, MyZong, NetMonster, ROX, Storywise, Safar, OLX India.

## Use

1. Install [Morphe Manager](https://morphe.software).
2. Add source: https://morphe.software/add-source?github=totsiaw/proxma-patches (existing source → **Update** / pull-to-refresh).
3. Pick app → select patches → **Patch** → install.

Patches match only the listed app versions.

## Patches

| App (package@version) | Patch — what it does |
|-----------------------|----------------------|
| **Simosa** `com.jazz.jazzworld` @ 3.3.7, 3.3.5, 3.3.4.2 | **Auto check-in & claim daily reward** — claims check-in + Daily Rewards once daily after load, no ad/tap. **Background daily check-in worker** — 24h WorkManager job, token retry, day latch, notification. **Bypass signature verification** — re-signed APK launches. **Dark theme (black background)** — dark palette on screens/sheets/dialogs/menus incl. Android 12+. **Remove Shop, Social+ and Lifestyle tabs** — bottom-bar tabs only. **Remove ads & tracking** — all ads + Mixpanel/Firebase/Facebook/AppsFlyer trackers, ipify leak. **Remove daily check-in ads** — SocialPlus check-in/in-feed ads + milestone RewardedAd (award kept); enable with desktop CLI. |
| **ROX** `com.jazz.rox` @ 3.0.14 | **Auto check-in daily streak** — presses Check-in once daily while app open. **Auto check-in in the background** — midnight alarm wakes ROX, presses Check-in, closes; retries 3x/day, notifications. **Bypass Play Store check** — no "Get this app from Play" redirect. **Close when idle in background** — closes after 3 min out of sight; notifications still arrive. **Remove ads** — banner/full-screen; rewarded left working. **Skip forced update prompt** — off by default. **Stop background service** — prevents wake/restart power drain. |
| **My Telenor** `com.telenor.pakistan.mytelenor` @ 4.2.63 | **Auto-claim daily rewards** — claims streak MBs + plays Answer & Win; 00:05 PKT, app-open, every 6h; needs "Alarms & reminders". **Block trackers** — Insider/TikTok/Mixpanel Replay; keeps Firebase/Ads init. **Block trackers (manifest flags)** — Firebase Analytics + Facebook auto-collect via manifest. **Bypass device validation** — root/emulator/Frida/Xposed checks pass. **Remove ads** — all Google Ad Manager banners/interstitials via remote ad-config chokepoint. |
| **Storywise** `com.storywise.storywise` @ 1.0.3 | **Block update prompt** — Remote Config version faked. **Bypass login** — restores user from `assets/sw_cred.json`, falls back to anonymous. **Unlock pass** — Monthly Pass + blocks update via Firestore. |
| **Investify** `com.blueinklabs.investifystocks.free` @ 5.6.0 | **Bypass PairIP license check** — no Play Store redirect. **Unlock premium (remove ads)** — forces `no_ads` true. |
| **NetMonster** `cz.mroczis.netmonster` @ 4.0.4, 5.0.0, 5.0.1 | **Bypass Play license check** — PairIP off (5.0.x only). **Google Maps API key** — optional own key for map. **Unlock premium** — Adapty premium-active, LTE/NR-NSA calc, no ads. |
| **Safar** `com.safar.fyi` @ 3.0.1 | **Bypass license verification** — PairIP off. **Remove ads** — AdMob banner/interstitial/app-open stubbed; rewarded kept. |
| **OLX** `com.olx.pk` @ 18.8.0 | **Force dark mode** — night resources + `setApplicationNightMode`. **Remove ads** — feed/item/home ad slots + "Buy with Delivery" promo. Pinned to 18.8.0. |
| **OLX India** `com.olx.southasia` @ 20.07.001 | **Remove Elite promotions** — Elite seller cards + matchmaking slot. **Remove ads** — disables Baxter SDK (`com.naspers.advertising.baxterandroid.f.d()`). |
| **MTProxy** `com.sdev.mtproxy` @ 2.1.4 | **Remove ads** — AdMob interstitial rerouted to failure branch + banner skipped. |
| **MyZong** `com.zong.customercare` @ 5.19.19.112 | **Remove ads & tracking** — AdMob + Firebase/AppsFlyer/Facebook/TikTok/Veridium GA; Pushwoosh kept. **Unlock daily reward (skip ad)** — direct-claim branch. |

## Troubleshooting

**Crash / won't open after patching (e.g. Jazz World):** Morphe Manager bug — too many patches at once. Tick only **Bypass signature verification** + **Remove ads & tracking**; leave **Remove daily check-in ads** off. For that last ad, patch with the **Morphe desktop app**.
