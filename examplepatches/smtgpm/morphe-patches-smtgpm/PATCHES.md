# Patches

> Generated from `patches-list.json` — **v1.11.0** (`main`) · **30 patches** across **6 apps** · back to [README](README.md)

---

## Balatro (AN1 build) (com.playstack.balatro.android)

**Supported versions:** `1.9`

| Patch | Details |
|---|---|
| **Fast-forward scoring** | Shows a fast-forward button while a played hand is scored. Tapping it jumps to the end of the scoring animation. |
| **Play offline without Google sign-in** | Turns off Google Play Games: no sign-in or Google account prompt at launch, no cloud saves (saves stay on the device). Also removes the offline warning shown at launch. |
| **Remove AN1 additions** | Removes the AN1.com update check, toast and string encryption library. |
| **Sandbox (no network, no permissions)** | Removes the internet permission and all other permissions except vibration, so the app cannot connect to anything. Also turns off the Singular tracker and the Play Store billing connection. |
| **Skip intro animation** | Opens the main menu directly at launch, without the animated logo and the menu's entrance animation. |

---

## Belote.com (com.gameduell.mobile.belote)

**Supported versions:** `2.12.9`

| Patch | Details |
|---|---|
| **Browse the tricks of the round** | Adds arrows under the Last trick panel to look back at every trick played in the round. |
| **Claim rewards automatically** | Claims the free daily wheel spin, opens every unopened card pack fast, and claims daily missions as soon as they are done. |
| **Disable analytics and tracking** | Turns off Firebase Analytics, Adjust, Braze and the Facebook SDK's tracking, and hides the advertising ID. |
| **Keep the game connection in the background** | Switching to another app for a few minutes, e.g. to read a message, no longer drops you from the table. |
| **MicroG-RE support** | Allows Google sign-in through MicroG-RE (needed after patching). |
| **Remove full-screen ads** | Removes every full-screen ad in the game. Optional reward videos stay. |
| **Rotate in both landscape directions** | The game turns with the phone when it is held upside down in landscape. |
| **Show win rates at the table** | Shows each player's win rate under their name at the table, without opening their profile. |
| **Speed up the game** | Stops the loading screen from hanging when a download stalls, e.g. behind a VPN, and shows the result screen right after the last trick. |

---

## Doctolib (fr.doctolib.www)

**Supported versions:** `5.21.0`

| Patch | Details |
|---|---|
| **Allow Doctolib assistant** | Lets the Doctolib assistant app (https://github.com/smtgpm/doctolib-alerts) search for appointments and watch for free slots through Doctolib, even while Doctolib is closed, and notify you when one opens up. Does nothing until that app is installed. Its requests use your Doctolib session: unknown whether this can affect your account, use at your own risk.<br><sub>Options: Companion app certificates</sub> |
| **Disable AI features** | Hides the AI assistant chat, its suggestions and its consent screen. |
| **Disable analytics and tracking** | Turns off Adjust, Datadog, Sentry, Screeb and Doctolib's own analytics, and hides the advertising ID. |
| **Disable over-the-air updates** | Keeps the app's built-in interface code instead of downloading newer code from Doctolib, so the patched app does not change behind your back. |
| **Log network requests** | For development: writes the app's requests and responses, which contain your personal and health data, to the system log (tag DoctolibNetwork). |
| **Refuse cookies and consent** | Refuses all cookies and data sharing purposes automatically, without showing the consent notice. |

---

## French Tarot (com.eryodsoft.android.cards.tarot.lite)

**Supported versions:** `3.3.2`

| Patch | Details |
|---|---|
| **Disable analytics and crash reports** | Turns off Firebase Analytics, crash reports and the advertising ID, which the app collects without asking. |
| **Remove ads** | Removes banners, full-screen ads and reward videos, like the paid version. |

---

## Le Monde (com.lemonde.androidapp)

**Supported versions:** `9.30`

| Patch | Details |
|---|---|
| **Add link to read full article under paywalls** | Adds a button under the paywall of articles for subscribers that opens the article on archive.is. |
| **Disable analytics and tracking** | Turns off Amplitude, AppsFlyer, Piano, Firebase Analytics and Le Monde's own tracking, in the app and in the articles, and hides the advertising ID. |
| **Disable cookie notice** | Never shows the cookie and consent notice. |
| **Remove ads** | Removes the ads and sponsored content from the home page, the sections and the articles, and the full screen ad at launch. |

---

## WeatherPro (com.mg.android)

**Supported versions:** `5.6.14`

| Patch | Details |
|---|---|
| **Disable analytics and tracking** | Turns off Microsoft Clarity, Firebase Analytics, Crashlytics, Teragence and hides the advertising ID. |
| **Hide Go Premium promotions** | Removes the Go Premium page at the end of the welcome pages and the promotion cards of the home screen. |
| **Remove ads** | Removes the banner and the ad cards, and the consent form that comes with them. |
| **Skip welcome pages** | Skips the "Welcome to the brand-new WeatherPro app!" and "Fresh Interface and Modern Maps" pages of the first launch. |

---
