# Patches

> Generated from `patches-list.json` — **v1.8.0** (`main`) · **17 patches** across **3 apps** · back to [README](README.md)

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

**Supported versions:** `5.19.0`

| Patch | Details |
|---|---|
| **Availability service** | Automatic alerts when an appointment becomes available: lets the Doctolib alerts companion app (https://github.com/smtgpm/doctolib-alerts) check the practitioners you pick for free slots through Doctolib, in the background, and notify you. Install that app to use it. The checks use your Doctolib session: unknown whether this can affect your account, use at your own risk.<br><sub>Options: Companion app certificates</sub> |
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
