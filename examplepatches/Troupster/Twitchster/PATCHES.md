# Patches

> Generated from `patches-list.json` — **v1.26.11** (`main`) · **26 patches** across **2 apps** · back to [README](README.md)

---

## PurpleTV (tv.orange)

**Supported versions:** `18.2.0`

| Patch | Details |
|---|---|
| **Black fullscreen side bars** | Paints the strip beside the landscape player (next to the camera cutout) black instead of gray. |
| **Following tab in columns** | In landscape, PurpleTV's Following tab shows live channels in columns and no Stories row, and a menu button replaces the top and bottom bars. |
| **Hide chat mode popup** | Hides the "Changed to ... / Next Mode" popup shown when the landscape chat mode changes. |
| **Hide content warnings** | Hides the "intended for certain audiences" label over the player and passes the warning screen shown before such a stream. Twitch's age verification is not affected. |
| **Home screen in landscape** | Lets the home screen (browsing, following, mini player) turn to landscape with the system's auto-rotate instead of being locked to portrait. |
| **Keep top edge swipes for the system** | In landscape, swiping down from the top edge to open the notifications no longer also changes the volume or brightness when a swipe gesture patch is in use. |
| **Separate quality for Wi-Fi and mobile data** | The stream quality you pick is remembered separately on Wi-Fi and on mobile data. When a stream does not have it, the highest quality below it is used instead of Auto. |
| **Use full width in landscape** | Lets the landscape player and chat use the empty strip beside the camera cutout, so no space is wasted. The camera then sits over the edge of the picture. Android 11 and newer. |
| **Volume and brightness swipes** | In landscape, drag up or down on the left third of the player for brightness and the right third for volume, as in ViolaTV. Leave it off where ViolaTV's swipes are already on. |

---

## Twitch (tv.twitch.android.app)

**Supported versions:** `32.5.0`

| Patch | Details |
|---|---|
| **Ask for streams as the Exo player** | The stream request names PurpleTV's Exo player instead of Twitch's own, as PurpleTV does with its Exo player setting. |
| **Black fullscreen side bars** | Paints the strip beside the landscape player (next to the camera cutout) black instead of gray. |
| **Classic home screen** | Uses Twitch's older home, browse and player screens (the ones tablets get) instead of the newer ones phones get. Needed by the Twitchster patches that change the Following tab and the Live tab. |
| **Compact landscape home** | In landscape, hides the Following / Clips row, the section titles of the Following tab and the bottom bar, and adds a small menu button at the top right for Home, Browse, Activity, Profile and Twitchster's settings. Each part has a switch in the settings. |
| **Decline ad breaks** | When a stream wants an ad break, the app treats it as having no ad to show, as PurpleTV's ad blocker does. |
| **Hide chat mode popup** | Hides the "Changed to ... / Next Mode" popup shown when the landscape chat mode changes. |
| **Hide content warnings** | Hides the "intended for certain audiences" label over the player and passes the warning screen shown before such a stream. Twitch's age verification is not affected. |
| **Hide following sidebar** | Removes the permanent "Live Following Channels" panel beside the home screen on wide screens and in landscape. Twitch then uses its narrow-screen layout: the navigation moves from the left edge to the bottom. |
| **Home screen in landscape** | Lets the home screen (browsing, following, mini player) turn to landscape with the system's auto-rotate instead of being locked to portrait. |
| **Keep top edge swipes for the system** | In landscape, swiping down from the top edge to open the notifications no longer also changes the volume or brightness when a swipe gesture patch is in use. |
| **Large live channel cards** | On the Following tab, shows each live channel as a large card with the picture on top instead of a compact row. With "Live channels in columns" this gives a grid of cards in landscape. |
| **Live channels in columns** | On the Following tab, shows live channels several to a row in landscape and on wide screens instead of one per row. The number, six to start with, is chosen in Twitchster's settings. |
| **Remove Live tab** | Removes the Live tab from the top of Home and opens Home on Following instead. If another patch bundle has its own Live tab option, use only one of the two. |
| **Sort Following by viewers** | The Following tab lists live channels with the most viewers first every time Twitch starts, instead of Twitch's recommended order. |
| **Use full width in landscape** | Lets the landscape player and chat use the empty strip beside the camera cutout, so no space is wasted. The camera then sits over the edge of the picture. Android 11 and newer. |
| **Volume and brightness swipes** | In landscape, drag up or down on the left third of the player for brightness and the right third for volume, as in ViolaTV. Leave it off where ViolaTV's swipes are already on. |
| **Watch streams signed out** | Asks Twitch for the stream itself without your login, as PurpleTV's old app does. Chat, follows and the rest of the app stay signed in. |

---
