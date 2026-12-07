# Patches

> Generated from `patches-list.json` — **v1.30.0** (`main`) · **142 patches** across **53 apps** · back to [README](README.md)

---

## 8 Ball Pool (com.miniclip.eightballpool)

**Supported versions:** `56.36.1`

| Patch | Details |
|---|---|
| **8 Ball Pool Disable Ads** | Stops 8 Ball Pool's mediation facade and the bundled AppLovin MAX, Unity Ads, Vungle, Meta Audience Network, Bigo and Google Mobile Ads SDKs from initializing and loading ads, so banner, interstitial, rewarded, app-open and native ads stay dormant. Networks not bundled in the app are skipped safely. |
| **8 Ball Pool Disable Attribution** | Stops AppsFlyer from reporting the install and its attribution, so the app cannot attribute the install to an ad network. |
| **8 Ball Pool Reduce Tracking (manifest opt-outs)** | Adds the Firebase Analytics / Crashlytics collection opt-outs and disables the analytics receivers and the Google Mobile Ads init provider declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |

---

## aCalendar (org.withouthat.acalendar)

**Supported versions:** `2.9.5` `2.9.6`

| Patch | Details |
|---|---|
| **Unlock aCalendar+** | Unlocks public holidays, color schemes, business features and tasks, and removes ads. |

---

## Alarmo (com.bytesong.missionalarm)

**Supported versions:** `1.3.8`

| Patch | Details |
|---|---|
| **Unlock Premium** | Unlocks all premium missions — Lights On, Step &amp; Walk Off, Push-Up, Squats, Jumping Jack, and Wake Up check. |

---

## Aloha Browser (com.aloha.browser)

**Supported versions:** `8.14.1`

| Patch | Details |
|---|---|
| **Aloha Disable Tracking** | Stops Adjust from initializing and tracking events, and stops Bugsnag from reporting crashes, errors, breadcrumbs and sessions. SDKs not bundled in the app are skipped safely. |
| **Aloha Reduce Tracking (manifest opt-outs)** | Disables the Bugsnag and Adjust init providers declared in the manifest so those SDKs never auto-start at process launch. Activities, services and receivers are left untouched, so this patch cannot crash the app. |

---

## Audible (com.audible.application)

**Supported versions:** `26.41.07` `26.41.06` `26.38.08` `26.30.05`

| Patch | Details |
|---|---|
| **Hide membership upselling** | Hides the membership promotion on the Home screen and the free trial bottom sheet. |
| **Open Library on launch** | Opens the Library tab instead of Home on launch. Applies only while signed in. |

---

## BitLife (com.candywriter.bitlife)

**Supported versions:** `3.28.0`

| Patch | Details |
|---|---|
| **BitLife Disable Ads** | Stops BitLife's bundled AppLovin MAX, ironSource LevelPlay, Unity Ads, Google Mobile Ads, Meta Audience Network, Chartboost, InMobi, Vungle, Bigo and bidmachine SDKs from initializing and loading ads, so banner, interstitial, rewarded and app-open ads stay dormant. Networks not bundled in the app are skipped safely. |
| **BitLife Disable Tracking** | Stops Flurry from opening a session and logging events, and stops AppsFlyer from reporting the install and its attribution. SDKs not bundled in the app are skipped safely. |
| **BitLife License Check** | Stops BitLife from contacting Google's licensing service at start-up, so the patched app cannot be blocked or killed by the PairIP licence check. |
| **BitLife Reduce Tracking (manifest opt-outs)** | Adds the Firebase Analytics / Crashlytics collection opt-outs and disables the analytics receiver, the Data Transport upload scheduler and the ad SDK init providers declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |

---

## Clone App (com.pengyou.cloneapp)

**Supported versions:** `4.2.3` `4.2.5` `4.2.6`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops sending usage events, the cloned app list and the private browser's search and download history to the developer, and disables Firebase Analytics. |
| **Fix Manage Google account** | Opens the Google Account settings from Manage Google account. |
| **Unlock premium** | Unlocks VIP: multiple copies of each app, batch cloning, bubble mode, custom themes and no ads. Removes the 50% off offer and the Free VIP, Renew VIP and Get F-Code entries. |

---

## CREX - Just Cricket (in.cricketexchange.app.cricketexchange)

**Supported versions:** `26.04.05`

| Patch | Details |
|---|---|
| **CREX Premium** | Unlocks premium features and removes ads. |

---

## Cricbuzz (com.cricbuzz.android)

**Supported versions:** `16.02.05`

| Patch | Details |
|---|---|
| **Cricbuzz Disable Ads** | Removes all ads including banner, interstitial, video, and app open ads. |
| **Cricbuzz Premium** | Unlocks premium features like live streaming and premium articles. |

---

## DevCheck (flar2.devcheck)

**Supported versions:** `6.63` `6.68`

| Patch | Details |
|---|---|
| **Hide menu items** | Hides Manage subscription, Share and About from the main menu. |
| **Unlock premium** | Unlocks the Pro tools, tests, themes and colors. |

---

## Document Scanner (com.cv.docscanner)

**Supported versions:** `6.8.18`

| Patch | Details |
|---|---|
| **Doc Scanner Premium** | Unlocks all premium features, removes ads, and enables pro themes. |

---

## Eyecon Caller ID & Spam Block (com.eyecon.global)

**Supported versions:** `4.2026.04.05.1300`

| Patch | Details |
|---|---|
| **Eyecon Premium** | Unlocks premium features. |

---

## Fast STL Viewer (com.performance.meshview)

**Supported versions:** `2.95` `2.94`

| Patch | Details |
|---|---|
| **Unlock premium** | Unlocks slice view, colors, lighting, normals, measurements, printability analysis and transform, and removes ads. |

---

## Fing (com.overlook.android.fing)

**Supported versions:** `12.12.0`

| Patch | Details |
|---|---|
| **Fing Premium** | Unlocks premium network tools and features. |

---

## Foodvisor (io.foodvisor.foodvisor)

**Supported versions:** `7.0.0-3`

| Patch | Details |
|---|---|
| **Unlock Premium** | Unlocks premium features and diets. |

---

## Glassify (com.mahmoudzadah.glassifywidgets)

**Supported versions:** `1.7.1`

| Patch | Details |
|---|---|
| **Glassify Disable Ads &amp; Analytics** | Stops Google Mobile Ads from initializing and loading ads, and stops Firebase Analytics and Crashlytics from collecting and uploading usage and crash data. SDKs not bundled in the app are skipped safely. |
| **Glassify Reduce Tracking (manifest opt-outs)** | Adds Firebase Analytics and Crashlytics collection opt-outs and disables the analytics receiver and the Google Mobile Ads init provider declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |
| **Glassify Unlock Pro** | Unlocks every Pro feature: app-wide Pro mode, all Pro widgets and the exclusive widgets. |

---

## Grindr (com.grindrapp.android)

**Supported versions:** `26.25.0`

| Patch | Details |
|---|---|
| **Grindr Disable Ads** | Stops Grindr's bundled AppLovin MAX, Unity Ads, Vungle, Meta Audience Network, bidmachine, InMobi and Google Mobile Ads SDKs from initializing and loading ads, so banner, interstitial, rewarded, app-open and native ads stay dormant. Networks not bundled in the app are skipped safely. |
| **Grindr Disable Tracking** | Stops AppsFlyer from reporting the install and its attribution. SDKs not bundled in the app are skipped safely. |
| **Grindr License Check** | Stops Grindr from contacting Google's licensing service at start-up, so the patched app cannot be blocked or killed by the PairIP licence check. |
| **Grindr Reduce Tracking (manifest opt-outs)** | Disables the Google Mobile Ads, AppLovin, Meta Audience Network, Facebook, bidmachine and Vungle init providers, the AppsFlyer install receiver and the Braze push receivers, removes the Unity Ads startup initializer, and adds the Firebase Analytics / Crashlytics collection opt-outs. Activities and services are left untouched, so this patch cannot crash the app. |

---

## Ground News (com.checkitt)

**Supported versions:** `5.2.0`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops usage analytics and crash reporting. |
| **Remove article ads** | Blocks advertising hosts in the in-app article browser. |
| **Remove promotions** | Removes subscription promotions from the main screen. |
| **Unlock premium** | Unlocks premium features. |

---

## HabitKit (com.roehl.habitkit)

**Supported versions:** `1.15.2`

| Patch | Details |
|---|---|
| **HabitKit Premium** | Unlocks all premium features. |

---

## JioHotstar (in.startv.hotstar)

**Supported versions:** `26.04.27.10`

| Patch | Details |
|---|---|
| **Bypass signature check** | Bypasses app signature verification to allow API access. |
| **Enable all codecs** | Enables all video codecs (H265, VP9, AV1) and 4K resolution by bypassing blacklist and capability checks. |
| **Enable screen mirroring** | Allows playback while screen mirroring or HDMI is connected. |
| **Enable screenshots** | Removes screenshot and screen recording restrictions. |
| **Force HDR10** | Forces HDR10 and HDR10+ playback on compatible devices by bypassing blacklist and capability checks. |
| **Premium unlock** | Unlocks premium UI features, removes subscription nudges, and enables downloads. |
| **Remove ads** | Removes pre-roll, mid-roll, and live match video ads. |

---

## KWGT (org.kustom.widget)

**Supported versions:** `3.82b621115`

| Patch | Details |
|---|---|
| **KWGT Disable Ads** | Stops KWGT's ad helper and the bundled Google Mobile Ads SDK from initializing and loading banner and native ads, so no ad request is made. Networks not bundled in the app are skipped safely. |
| **KWGT License Check** | Stops KWGT from contacting Google's licensing service at start-up, so the patched app cannot be blocked or killed by the PairIP licence check. |
| **KWGT Reduce Tracking (manifest opt-outs)** | Adds the Firebase Analytics / Crashlytics collection opt-outs and disables the analytics receiver, the Data Transport upload scheduler and the Google Mobile Ads init provider declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |

---

## Lumina Walls (com.lumina.wallpapers)

**Supported versions:** `1.0.2.4` `1.0.2.3`

| Patch | Details |
|---|---|
| **Lumina Premium** | Unlocks all premium wallpapers and categories. |

---

## MacroDroid (com.arlosoft.macrodroid)

**Supported versions:** `5.62.11`

| Patch | Details |
|---|---|
| **MacroDroid Premium** | Unlocks premium features and removes macro limits. |

---

## Mark (com.markOne.ss_app)

**Supported versions:** `6.6`

| Patch | Details |
|---|---|
| **Mark Premium** | Unlocks premium features and removes ads. |

---

## Monet Launcher (com.klevico.monet)

**Supported versions:** `1.1.1` `1.1.2`

| Patch | Details |
|---|---|
| **Unlock premium** | Unlocks Monet Premium. |

---

## MovieBox (com.community.oneroom)

**Supported versions:** `4.0.04.1127.03` `4.0.03.1020.03`

| Patch | Details |
|---|---|
| **Block remote config** | Drops hot patch descriptors and promotion overrides from the app/config responses, so the server cannot switch back on what the other patches turned off. Hot patches are already disabled by the Playback patch. |
| **Disable update prompts** | Removes update prompts and forced updates. |
| **Hide BuzzBox** | Removes the BuzzBox tabs from the bottom navigation bar and the home screen. |
| **Hide Midnight tab** | Removes the Midnight 18+ tab from the home screen. |
| **Hide permanent notification** | Hides the permanent notification. |
| **Hide premium offers** | Removes the "Invite friends, get premium free" banner and button in the player, together with the remaining premium offer prompts. |
| **Hide shopping** | Removes the Online Shopping rail from the home feed and the "Shop While You Watch" panel from the player. |
| **Reduce background activity** | Stops the push poller, the network report and the notification refresh service from waking MovieBox in the background. Downloads keep running. |
| **Remove ads** | Removes ads. |
| **Remove telemetry** | Blocks the usage report and the client log upload, so MovieBox stops sending playback, search and device reports to its statistics endpoints. |
| **Save downloads to phone** | Adds Save to phone to Downloads. It copies finished movies and episodes to Movies/MovieBox, where any video player can open them. |
| **Unlock premium** | Unlocks premium, unlimited playback time, unlimited downloads, every resolution and the Laboratory menu, and removes membership offers. |

---

## MX Player Pro (com.mxtech.videoplayer.pro)

**Supported versions:** `1.93.4`

| Patch | Details |
|---|---|
| **MX Player Pro License** | Bypasses license verification and signature checks in MX Player Pro. |

---

## NeoFilm (com.zerodev.neofilm)

**Supported versions:** `1.7.1`

| Patch | Details |
|---|---|
| **NeoFilm Disable Crash Reporting** | Stops NeoFilm from force-enabling Firebase Crashlytics collection and from reporting camera and DataStore failures. SDKs not bundled in the app are skipped safely. |
| **NeoFilm License Check** | Stops NeoFilm from contacting Google's licensing service at start-up, so the patched app cannot be blocked or killed by the PairIP licence check. |
| **NeoFilm Reduce Tracking (manifest opt-outs)** | Adds the Firebase Crashlytics collection opt-out and disables the Data Transport alarm receiver that schedules telemetry uploads. Activities and services are left untouched, so this patch cannot crash the app. |
| **Unlock NeoFilm Pro** | Unlocks the NeoFilm Pro camera controls — manual focus, RAW, HDR, aspect ratio, film stocks and the studio features — by making the app's Pro status flow always report an active subscription. |

---

## PCAPdroid (com.emanuelef.remote_capture)

**Supported versions:** `2.0.5`

| Patch | Details |
|---|---|
| **Unlock premium** | Unlocks the firewall, malware detection and Pcapng format. Hides paid feature and donation links. |

---

## PhotoGrid (com.roidapp.photogrid)

**Supported versions:** `8.81`

| Patch | Details |
|---|---|
| **Unlock Premium** | Unlocks all PhotoGrid premium features by making IabUtils always report the user as premium. |

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `12.9.2.0`

| Patch | Details |
|---|---|
| **Anti-delete messages** | Prevents deleted messages from being removed locally. |
| **Anti-disappearing media** | Keeps view-once and self-destructing media viewable forever. |
| **Anti-screenshot notification** | Blocks screenshot notifications from being sent to the other user. |
| **Bypass channel restrictions** | Allows copying text, saving media, and opening blocked channels. Forwarding is server-side blocked and won't work. |
| **Bypass integrity** | Bypasses integrity check to allow login on patched app. |
| **Disable analytics** | Blocks all analytics and tracking. |
| **Disable auto update** | Disables automatic app update checks. |
| **Hide typing indicator** | Prevents typing status from being sent to other users. |
| **Plus Premium** | Unlocks premium feature UI and shows premium badge on self only. |
| **Remove ads** | Removes all ads including Plus banner ads and Telegram sponsored messages. |
| **Restore push notifications** | Spoofs the original signing certificate so Firebase Cloud Messaging accepts the re-signed app and background notifications keep working. |

---

## Podcast Republic (com.itunestoppodcastplayer.app)

**Supported versions:** `26.11.28R` `26.11.4R`

| Patch | Details |
|---|---|
| **Remove ads** | Removes in-app ads and frees up banner space. |

---

## Prompter Pal (com.solid.teleprompter)

**Supported versions:** `6.8.2` `6.8.1`

| Patch | Details |
|---|---|
| **Teleprompter Premium** | Unlocks premium features in Teleprompter Vlog &amp; Scripts app. |

---

## Proton VPN (ch.protonvpn.android)

**Supported versions:** `5.19.78.1` `5.19.72.0` `5.19.43.0`

| Patch | Details |
|---|---|
| **Disable telemetry** | Blocks all telemetry, analytics, and observability data collection. |
| **Proton VPN Premium** | Unlocks premium UI features: removes upsells, enables NetShield ad-blocker, hides upgrade prompts, shows free servers with premium interface (Plus badge, no speed limits display, all feature flags enabled). |

---

## Quick Cursor (com.quickcursor)

**Supported versions:** `3.4.2` `3.1.0` `3.0.2`

| Patch | Details |
|---|---|
| **Unlock pro** | Unlocks trigger, tracker and edge actions, floating tracker and cursor customization. |

---

## Quitzilla (com.despdev.quitzilla)

**Supported versions:** `3.0.2`

| Patch | Details |
|---|---|
| **Unlock premium** | Unlocks premium features and removes ads. |

---

## SD Maid SE (eu.darken.sdmse)

**Supported versions:** `1.7.3-rc0`

| Patch | Details |
|---|---|
| **Unlock Pro** | Unlocks SD Maid SE Pro features — full history, scheduled operations, extra options, custom rules. |

---

## StarSense Explorer (com.celestron.skybox)

**Supported versions:** `2.0.2.3`

| Patch | Details |
|---|---|
| **StarSense Unlock** | Bypasses the unlock code check to enable all features. |

---

## TaskManager (com.rk.taskmanager)

**Supported versions:** `1.5.2`

| Patch | Details |
|---|---|
| **Unlock Pro** | Unlocks Pro features — auto refresh, advanced process management, and all settings. |

---

## Telegram (org.telegram.messenger.web)

**Supported versions:** `12.9.2` `12.8.3`

| Patch | Details |
|---|---|
| **Anti-delete messages** | Prevents deleted messages from being removed locally. |
| **Anti-disappearing media** | Keeps view-once and self-destructing media viewable forever. |
| **Bypass channel restrictions** | Allows opening copyrighted, sensitive, and temporarily disabled channels. |
| **Bypass content restrictions** | Allows saving from restricted channels. |
| **Bypass integrity** | Bypasses integrity check to allow login on patched app. |
| **Disable auto update** | Disables automatic app update checks. |
| **Disable stories** | Stops stories completely: no story fetch from the server, no story rings or unread indicators in the chat list. Saves data and keeps your story views from being reported. |
| **Download speed boost** | Increases download chunk size and max concurrent requests. |
| **Hide typing indicator** | Hides your typing indicator from other users. |
| **Remove ads** | Removes sponsored messages and video ads. |
| **Telegram Premium** | Unlocks premium features. |

---

## Temp Mail (com.tempmail)

**Supported versions:** `4.12`

| Patch | Details |
|---|---|
| **Temp Mail Disable Ads** | Stops Google Mobile Ads, AppLovin MAX and Start.io from initializing and loading ads, so banner, interstitial, rewarded, native and app-open ads stay dormant. SDKs not bundled in the app are skipped safely. |
| **Temp Mail Disable Analytics** | Stops Firebase Analytics from logging events and Firebase Crashlytics from recording crashes and custom keys. SDKs not bundled in the app are skipped safely. |
| **Temp Mail Reduce Tracking (manifest opt-outs)** | Adds Firebase Analytics and Crashlytics collection opt-outs and disables the analytics receiver plus the Google Mobile Ads and AppLovin init providers declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |

---

## TickTick (com.ticktick.task)

**Supported versions:** `8.2.4.0` `8.1.3.3` `8.0.6.1`

| Patch | Details |
|---|---|
| **Restore notifications** | Spoofs the original signing certificate so Firebase Cloud Messaging accepts the re-signed app and task/reminder notifications keep working. |
| **Restore reminder alarms** | Restores task/reminder alarm scheduling on re-signed apps. |
| **TickTick Premium** | Unlocks premium features, removes limits, and enables AI tools. |

---

## TrackIt (app.vinztech.trackit)

**Supported versions:** `1.5.5`

| Patch | Details |
|---|---|
| **TrackIt Premium** | Unlocks premium features. |

---

## Trainline (com.thetrainline)

**Supported versions:** `443.0.0.186294` `441.0.0.185329`

| Patch | Details |
|---|---|
| **Hide ads** | Removes the adverts shown between search results. |

---

## Truecaller (com.truecaller)

**Supported versions:** `26.10.6`

| Patch | Details |
|---|---|
| **Disable telemetry** | Disables AppStartTracker and other telemetry points. |
| **Disable update check** | Disables the in-app update check. |
| **GMS sign-in bypass** | Forces SMS-based OTP verification instead of GMS SmsRetriever, fixing sign-in on re-signed APKs. |
| **Hide Assistant tab** | Hides the Assistant tab from the bottom navigation bar. |
| **Hide Family Protection button** | Hides the Family Protection button from the bottom navigation bar. |
| **Hide Premium from settings** | Hides the Premium options from the settings and user details pages. |
| **Hide Premium tab** | Hides the Premium tab from the bottom navigation bar. |
| **Hide Scams tab** | Hides the Scams tab from the bottom navigation bar. |
| **Neutralize third-party SDKs** | Disables telemetry, ad, and tracking SDK initializations. Fixes #84. |
| **Truecaller Premium** | Unlocks premium features. |

---

## TuneIn Radio (tunein.player)

**Supported versions:** `43.0`

| Patch | Details |
|---|---|
| **TuneIn Disable Ads** | Stops every bundled ad SDK from initializing, so banner, interstitial, rewarded, audio and app-open ads stay dormant. SDKs not bundled in the app are skipped safely. |
| **TuneIn Disable Analytics &amp; Crash Reporting** | Stops Comscore, Firebase Analytics and Amazon APS metrics from collecting and uploading usage events, and blocks Bugsnag crash and breadcrumb delivery, so telemetry stays on the device. |
| **TuneIn Reduce Tracking (manifest opt-outs)** | Adds Firebase analytics collection opt-outs and disables the tracking receivers and ad/analytics SDK init providers declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |

---

## VPhoneOS (com.yoyo.snake.rush)

**Supported versions:** `5.3.2`

| Patch | Details |
|---|---|
| **Unlock VPhoneOS VIP** | Unlocks the VIP state the app checks before loading ads, starting extra instances and enabling the accelerated personal-centre features, so the client treats the account as a VIP. |
| **VPhoneOS Disable Ads** | Stops the app's ad helpers and the bundled Google Mobile Ads / AppLovin MAX SDKs from initializing and loading ads, so banner, interstitial, splash, rewarded and native ads stay dormant. Networks not bundled in the app are skipped safely. |
| **VPhoneOS Reduce Tracking (manifest opt-outs)** | Adds the Firebase Analytics / Crashlytics collection opt-outs and disables the analytics receiver, the Data Transport upload scheduler and the Google Mobile Ads init provider declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |

---

## VPhoneOS (website version) (com.vphoneos.titan)

**Supported versions:** `5.2.6`

| Patch | Details |
|---|---|
| **Unlock VPhoneOS VIP** | Unlocks the VIP state the app checks before loading ads, starting extra instances and enabling the accelerated personal-centre features, so the client treats the account as a VIP. |
| **VPhoneOS Disable Ads** | Stops the app's ad helpers and the bundled Google Mobile Ads / AppLovin MAX SDKs from initializing and loading ads, so banner, interstitial, splash, rewarded and native ads stay dormant. Networks not bundled in the app are skipped safely. |
| **VPhoneOS Reduce Tracking (manifest opt-outs)** | Adds the Firebase Analytics / Crashlytics collection opt-outs and disables the analytics receiver, the Data Transport upload scheduler and the Google Mobile Ads init provider declared in the manifest. Activities and services are left untouched, so this patch cannot crash the app. |

---

## VPNify (com.vpn.free.hotspot.secure.vpnify)

**Supported versions:** `2.3.0`

| Patch | Details |
|---|---|
| **Disable rating prompt** | Stops the Google Play rating prompt from appearing. |
| **Unlock premium** | Unlocks premium, removes ads and the free session time limit. |

---

## Wattpad (wp.wattpad)

**Supported versions:** `11.43.4` `11.44.0`

| Patch | Details |
|---|---|
| **GmsCore support** | Signs in through GmsCore instead of Google Play Services. Requires GmsCore to be installed. |
| **Hide ads** | Hides ads in the library, story pages, reader and comments. Rewarded videos for coins still play. |
| **Unlock premium** | Unlocks Premium+ with unlimited offline stories, reading themes and no interstitials in the reader. Paid stories still cost coins. |

---

## X-plore File Manager (com.lonelycatgames.Xplore)

**Supported versions:** `4.54.00`

| Patch | Details |
|---|---|
| **GmsCore support** | Signs in through GmsCore instead of Google Play Services. Requires GmsCore to be installed. |
| **Unlock premium** | Unlocks premium features and removes ads. |
| **X-plore Reduce Tracking (manifest opt-outs)** | Disables the Google Mobile Ads init provider, the Analytics for Firebase measurement receiver and the Data Transport upload scheduler, and adds the Firebase Analytics / Crashlytics collection opt-outs. Activities and services are left untouched, so this patch cannot crash the app. |

---

## ZArchiver (ru.zdevs.zarchiver)

**Supported versions:** `1.0.10`

| Patch | Details |
|---|---|
| **Archive image thumbnails** | Enables the option to show image thumbnails inside archives. |
| **Unlock themes** | Enables six color themes in settings. |

---

## Zedge (net.zedge.android)

**Supported versions:** `9.46.1`

| Patch | Details |
|---|---|
| **Zedge Disable Ads** | Stops Google Mobile Ads, AppLovin MAX, Unity Ads and CloudX from initializing and loading ads, so banner, interstitial, rewarded, native and app-open ads stay dormant. SDKs not bundled in the app are skipped safely. |
| **Zedge License Check** | Stops Zedge from contacting Google's licensing service at start-up, so the patched app cannot be blocked or killed by the PairIP licence check. |
| **Zedge Reduce Tracking (manifest opt-outs)** | Disables the Google Mobile Ads and BidMachine init providers and the adjoe tracking receivers, removes the Unity Ads, CloudX and adjoe startup initializers, and adds the Firebase Analytics / Crashlytics collection opt-outs. Activities and services are left untouched, so this patch cannot crash the app. |

---
