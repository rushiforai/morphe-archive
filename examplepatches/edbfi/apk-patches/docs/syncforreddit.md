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
| Enable Sync Ultra | Enables the Sync Ultra features that work without Sync's servers, and loads website previews on the device. † | On |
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

† Differs in an edition. Its section below says how.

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

## Imgur

A gallery link to a single image opens in the native viewer. Each upload returns its own link for insertion into the
draft.

## Known issues

- **"Other discussions" can miss a post of the same link, or show a post of a different one.** It searches Reddit for the link.

<details>
<summary>Morphe</summary>

### Known issues

- **Website previews make your phone load every linked page they show.** With Enable Sync Ultra, the phone reads the preview image a page names for itself (`og:image`). Each linked site sees your IP address when a link scrolls into view, much as if you opened it. To stop it, turn off **Website previews** in Sync Ultra's settings.
- **Website previews stay blank behind a proxy.** A proxy could reach addresses on your own network, which previews must never load.
- **Translations have no "Translated by Google" badge.** It was an image on Sync's server.
- **Paints and tags stay on the device.** Paint users' **Force refresh** does nothing, and **Clear all** only says "TODO". Ultra synced them, and cleared them, through Sync's servers, which only serve accounts that bought Ultra. Remove them one at a time.
- **Settings cloud backup is gone.** It kept backups on Sync's servers. The app's local backup still works.
- **Restore comment is gone.** It read removed comments from Pushshift, which no longer serves apps.
- **Translate and Select text from images need Google Play services.** They run Google's ML Kit on the device.

</details>

<details>
<summary>Reseam</summary>

### Differences

| Patch | What differs | In Reseam |
| --- | --- | --- |
| Enable Sync Ultra | What it does | Enables Sync Ultra's local tags, author colors, text extraction and translation, loads website previews on the device, and hides the retired cloud backup and comment restore. |

### Options

#### Spoof client

After a client change, the app keeps its old logged-out token until it expires.

### Imgur post covers

A link post to an Imgur album that Reddit gave no thumbnail shows the album's cover.

### Website previews

**Settings → Link handling → Website previews** controls Open Graph images in comments and in **Link options**
when you long-press a link. It is on by default, uses Sync’s existing per-account setting and appears in Settings
Search. Signed-out profiles can use it. Sync’s usual website URL exclusions apply. Loading contacts the linked
site and its image host. Tap a failed image in **Link options** to retry. YouTube links use Sync’s separate preview
handler, which still requires Ultra access.

### Comment restore

Sync’s comment restore action used a retired Pushshift integration. The patch also hides its
**Restore removed comments** entry in Ultra settings and Settings Search.

### Author colors

Open **Comment options → Local author color** to pick a color for the author. Use **Settings → Sync Ultra →
Local author colors** to edit or remove saved colors. Both controls work while signed out. Colors are stored
with the active profile and highlight that author’s name in comments.

### Extract text

Open **Image options → Extract text** to use Sync’s on-device recognizer as a guest. Its result sheet provides
selection and **Copy text**. Device testing covered unavailable Play services and image load failures.
Successful recognition and copying still need verification on a device with the Latin recognition module.

### Translation

Use **Translate comment with Google** in comment options or **Translate text with Google** in a text post’s
options. **Translate all** in discussion actions translates eligible items in the loaded discussion. Use
**Action visibility → Translate** to show or hide that bulk action. Translations appear in English below the
original text. If Sync cannot identify the language of a single item, choose its source language or go back.

### Known issues

- **Extract text can report that Google Play services is unavailable.** Sync relies on Play services to supply the ML Kit Latin recognition module. If the module is downloading, wait for it to finish and retry.
- **Translate can report that language detection or a translation model is unavailable.** Automatic detection uses the ML Kit language identification module from Google Play services. On first use, Sync downloads the source language’s translation model over Wi-Fi. Once the download finishes, reopen **Translate** to retry.
- **Website previews can show a missing image.** Sync checks up to two distinct public `og:image` URLs in page order within one request budget. It skips previews when a proxy is configured and discards a loaded image if previews are off or a proxy is configured when loading finishes.
- **Tags and author colors do not sync or clear in bulk.** Sync used its retired cloud service for both actions. In the built-in managers, **Force refresh** does nothing and **Clear all** shows “TODO” where those actions appear. Remove entries individually. The tag manager hides **Import local**, which uploaded tags.

</details>
