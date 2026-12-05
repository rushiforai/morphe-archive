# Sync for Reddit

Patches for Sync for Reddit, package `com.laurencedawson.reddit_sync`, for use with Morphe and Reseam. To install them, see [Morphe Manager](../README.md#morphe-manager), [Morphe CLI](../README.md#morphe-cli) or [Reseam preview](../README.md#reseam-preview).

## App versions

| Edition | Versions |
| --- | --- |
| Morphe | Tested version: `v23.06.30-13:39` |
| Reseam | Compatible version: `v23.06.30-13:39`, `23033` |

## Patches

| Patch | What it does | Default |
| --- | --- | --- |
| Disable ads | Removes ads and the ad consent form, and keeps the ad SDKs from starting. | On |
| Disable Sync for Lemmy bottom sheet | Removes the Sync for Lemmy promotion that shows at every start. | On |
| Enable Sync Ultra | Enables the Sync Ultra features that work without Sync's servers, loads website previews on the device, and hides the cloud features that need them. | On |
| Fix /s/ links | Opens Reddit share links (/s/) as the post they point to, from the app and from other apps. | On |
| Fix galleries | Fixes Reddit galleries failing to open. | On |
| Fix Imgur | Fixes Imgur albums failing to open, album previews in comments and posts staying blank, and Imgur uploads failing. | On |
| Fix Other discussions | Fixes "Other discussions" failing to load, by searching Reddit for the link instead. | On |
| Fix post thumbnails | Fixes post thumbnails not loading. | On |
| Fix Redgifs | Fixes Redgifs videos not loading, Enhanced autoplay's included. | On |
| Fix Tenor previews | Fixes previews of Tenor links in comments and posts staying blank. | On |
| Fix video downloads | Fixes downloaded Reddit videos having only audio. | On |
| Fix View more comments | Fixes "View more" not loading further comments. | On |
| Hide Gfycat link previews | Hides the blank previews of Gfycat links in comments and posts. Gfycat shut down in 2023. | On |
| Spoof client | Restores login and browsing by using another app's Reddit OAuth client. | On |
| Use /user/ endpoint | Requests user profiles from /user/ instead of /u/. Not needed today: Reddit redirects /u/ to /user/, and the app follows the redirect. | Off |

## Options

### Fix Imgur

`Imgur client ID` sets the Imgur client the app uses. Change it only if Imgur stops accepting RedReader's public one,
whose quota every RedReader user shares too.

### Spoof client

`OAuth client ID`, `Redirect URI` and `User-Agent` set the Reddit client the app logs in with. Change them only if
Reddit stops accepting [RedReader](https://github.com/QuantumBadger/RedReader)'s public client, whose rate limit every
RedReader user shares:

1. Set all three to another "installed app" client: its client ID, the redirect URI registered for that ID, and the
   User-Agent that app sends.
2. Remove your accounts in Sync and add them again: their tokens belong to the old client.

After a client change, the app keeps its old logged-out token for up to an hour.

## Imgur

A gallery link to a single image opens in the native viewer. Each upload returns its own link for insertion into the
draft.

## Sync Ultra

**Get Sync Ultra** no longer shows in the drawer, the account picker or Sync Ultra's settings. Sync Ultra's settings
say that tags and paints are saved on this device, and no longer show Settings cloud backup or the terms of the
subscription and cloud backup. An account that bought Ultra keeps **Manage** and still syncs its tags and paints
through Sync's servers. Settings Search leaves out the cloud backup, Restore comment and purchase rows, and the
rows a screen hides.

## Website previews

**Settings → Sync Ultra → Website previews** shows the image a linked page names for previews (`og:image`, or
`twitter:image`) under links in comments and in **Link options** when you long-press a link. It is on by default,
per account, and in Settings Search. The phone reads the page's head and the image from the site itself, through
Sync's DNS (DNS over HTTPS when that is on), and never asks Sync's server. It never loads an address kept for
private networks or the phone itself, nor a name such as `.local` or `.lan`. A page without an image isn't asked again
for 5 minutes. YouTube links show the video's thumbnail from YouTube.

## Translation

**Translate comment with Google** in comment options and **Translate text with Google** in a text post's options add
an English translation below the original, ending in "Translated by Google". **Translate all** in **Comment actions**
translates the loaded discussion; **Action visibility → Translate** shows or hides it. When Sync can't detect the
language, it says why and opens **Translate from** to choose it. Translate all ends with "Translation complete" when
it translated something; otherwise it says what keeps Google Play services from detecting languages, or "No new
translations".

## Extract text

**Image options → Extract text** reads the image's text on the phone, to select or **Copy text**. When it can't, it
says why and closes, also when the image fails to load.

## Known issues

- **"Other discussions" can miss a post of the same link, or show a post of a different one.** It searches Reddit for the link.
- **Website previews make your phone load every linked page they show.** With Enable Sync Ultra, the phone reads the preview image a page names for itself (`og:image` or `twitter:image`). Each linked site sees your IP address when a link scrolls into view, much as if you opened it. To stop it, turn off **Website previews** in Sync Ultra's settings.
- **Website previews stay blank behind a proxy.** A proxy could reach addresses on your own network, which previews must never load.
- **Paints and tags stay on the device.** Paint users' **Force refresh** does nothing, and **Clear all** only says "TODO". Ultra synced them, and cleared them, through Sync's servers, which only serve accounts that bought Ultra. Remove them one at a time.
- **Settings cloud backup is gone.** It kept backups on Sync's servers. It is gone for accounts that bought Ultra too. The app's local backup still works.
- **Restore comment is gone.** It read removed comments from Pushshift, which no longer serves apps.
- **Paint user needs a connection.** Sync loads the user's Reddit profile before it saves the color, and shows "Error adding paint" when the profile doesn't load.
- **Translate can't detect the language, and Extract text doesn't work, without Google Play services.** They run ML Kit modules that Play services supplies. Translate then says so and opens **Translate from** to choose the language; Extract text says so and closes.
- **Translate spins the first time for each language.** Sync downloads that language's translation model, about 30 MB, over Wi-Fi only. Closing the sheet doesn't stop it: the translation appears once the model has downloaded.

<details>
<summary>Reseam</summary>

### Imgur post covers

A link post to an Imgur album that Reddit gave no thumbnail shows the album's cover.

</details>
