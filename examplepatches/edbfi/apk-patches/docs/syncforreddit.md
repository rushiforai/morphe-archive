# Sync for Reddit

Patches for Sync for Reddit, package `com.laurencedawson.reddit_sync`, for use with Morphe and Reseam. To install them, see [Morphe Manager](install/morphe.md#morphe-manager), [Morphe CLI](install/morphe.md#morphe-cli) or [Reseam preview](install/reseam.md).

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
| Fix media links | Opens reddit.com/media links and Reddit's video player links as the image or video they show. | On |
| Fix Other discussions | Fixes "Other discussions" failing to load, by searching Reddit for the link instead. | On |
| Fix post thumbnails | Fixes post thumbnails not loading. | On |
| Fix Random | Fixes Random and links to r/random failing to load, by opening a random popular subreddit, and removes Random NSFW. Reddit retired both. | On |
| Fix Redgifs | Fixes Redgifs videos not loading, Enhanced autoplay's included. | On |
| Fix subreddit and user links | Opens links to subreddits, users and multireddits in Sync's own screens when they are on np.reddit.com or new.reddit.com, start with http&#58;//, or have a question mark after the name, as shared links do. | On |
| Fix Tenor previews | Fixes previews of Tenor links in comments and posts staying blank. | On |
| Fix video downloads | Fixes downloaded Reddit videos having only audio. | On |
| Fix View more comments | Fixes "View more" not loading further comments. | On |
| Hide Gfycat link previews | Hides the blank previews of Gfycat links in comments and posts. Gfycat shut down in 2023. | On |
| Show images in comments | Shows images uploaded to comments at full width instead of as a link. | On |
| Spoof client | Restores login and browsing by using another app's Reddit OAuth client. | On |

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

After a client change, the app gets a new logged-out token by itself.

## Imgur

A gallery link to a single image opens in the native viewer. Each upload returns its own link for insertion into the
draft.

## Sync Ultra

**Get Sync Ultra** no longer shows in the drawer, the account picker or Sync Ultra's settings. Sync Ultra's settings
say that tags and paints are saved on this device, and no longer show Settings cloud backup or the terms of the
subscription and cloud backup. An account that bought Ultra keeps **Manage** and still syncs its tags and paints
through Sync's servers. Settings Search leaves out the cloud backup, Restore comment and purchase rows, and the
rows a screen hides.

## Imgur post covers

A link post to an Imgur album that Reddit gave no thumbnail shows the album's cover.

## Website previews

**Settings → Sync Ultra → Website previews** shows the image a linked page names for previews (`og:image`, or
`twitter:image`) under links in comments and in **Link options** when you long-press a link. It is off until you turn
it on, for each account. The phone reads the page's head and the image from the site itself, over HTTPS and through
Sync's DNS (DNS over HTTPS when that is on), and never asks Sync's server. A page without an image isn't asked again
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

## Images in comments

Images uploaded to comments show at full width in a post's comments. Turn off **Inline image previews** in Sync's image
settings to get links alone. Comments loaded before you added the patch show their images once they load again. The
patch also fixes images, emotes and GIFs in comments and posts that stayed blank until you touched the screen.

## Known issues

- **"Other discussions" can miss a post of the same link, or show a post of a different one.** It searches Reddit for the link.
- **Some images uploaded to comments still show as links.** Sync shows links alone outside a post's comments, as on profiles, and in spoilers and tables. GIFs, images over three times as long as wide and links with a text of their own stay links too. So does a comment's image after you reveal a spoiler in it or translate it, until the comments load again. An image that can't load, as offline, leaves an empty space.
- **Website previews make your phone load every linked page they show.** Once you turn **Website previews** on, each linked site sees your IP address when a link scrolls into view, much as if you opened it. They used to be on by default, and Sync saved that as your choice if you opened Sync Ultra's settings or searched the settings: check the switch after updating.
- **Paints and tags stay on the device.** Paint users' **Force refresh** does nothing, and **Clear all** only says "TODO". Ultra synced them, and cleared them, through Sync's servers, which only serve accounts that bought Ultra. Remove them one at a time.
- **Settings cloud backup is gone.** It kept backups on Sync's servers. It is gone for accounts that bought Ultra too. The app's local backup still works.
- **Restore comment is gone.** It read removed comments from Pushshift, which no longer serves apps.
- **Paint user needs a connection.** Sync loads the user's Reddit profile before it saves the color, and shows "Error adding paint" when the profile doesn't load.
- **Translate can't detect the language, and Extract text doesn't work, without Google Play services.** They run ML Kit modules that Play services supplies. Translate then says so and opens **Translate from** to choose the language; Extract text says so and closes.
- **Translate spins the first time for each language.** Sync downloads that language's translation model, about 30 MB, over Wi-Fi only. Closing the sheet doesn't stop it: the translation appears once the model has downloaded.
- **Links to r/randnsfw and r/random&#95;nsfw fail.** Reddit retired its random NSFW pick. **Fix Random** doesn't replace it, and only picks subreddits that aren't marked as NSFW: for most that are, Reddit sends these apps only a post of its own, “Go to Reddit to view mature content”, even to an account with NSFW content turned on.
- **Links to new.reddit.com in other apps don't open in Sync.** Sync tells Android which addresses it opens, and new.reddit.com isn't one of them. Such links open when tapped inside Sync.
