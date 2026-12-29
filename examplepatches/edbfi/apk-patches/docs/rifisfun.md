# rif is fun

Patches for rif is fun, package `com.andrewshu.android.reddit`, for use with Morphe and Reseam. To install them, see [Morphe Manager](install/morphe.md#morphe-manager), [Morphe CLI](install/morphe.md#morphe-cli) or [Reseam preview](install/reseam.md).

## App versions

| Edition | Versions |
| --- | --- |
| Morphe | Tested version: `5.6.22` |
| Reseam | Compatible version: `5.6.22`, `4622` |

## Patches

| Patch | What it does | Default |
| --- | --- | --- |
| Disable ads | Removes ads and the ad consent form, and keeps the ad SDKs from starting. | On |
| Enable golden platinum | Enables the golden platinum features that work without rif's servers, hides those that need them, and makes the ads setting switch only ads. | On |
| Fix /s/ links | Opens Reddit share links (/s/) as the post they point to, from the app and from other apps. | On |
| Fix galleries | Fixes Reddit galleries and inline Reddit videos failing to load, including gallery images Reddit marks as failed. | On |
| Fix Imgur | Fixes Imgur albums and album thumbnails failing to load, and links with a title in them. | On |
| Fix load more comments | Fixes "load more comments" not loading further comments. | On |
| Fix markdown links | Shows markdown links that Reddit leaves as raw text, such as links to u/name, as links. | On |
| Fix media links | Opens reddit.com/media links and Reddit's video player links as the image or video they show. | On |
| Fix Random | Fixes Random failing to load, by opening a random popular subreddit. Reddit retired its own random pick. | On |
| Fix Redgifs | Fixes Redgifs videos not loading, and plays those with sound like Reddit videos. | On |
| Fix YouTube player | Fixes the built-in YouTube player, which showed a black screen and error code 0. | On |
| Keep typed text in view | Keeps the line being typed in view when writing a long reply. | On |
| Show images in comments | Shows still images uploaded to Reddit in comments, where their links were, when the thumbnails setting allows it. | On |
| Spoof client | Restores login and browsing by using another app's Reddit OAuth client. | On |

## Options

### Fix Imgur

`Imgur client ID` sets the Imgur client the app loads albums with. Change it only if Imgur stops accepting the app's
own.

### Spoof client

`OAuth client ID`, `Redirect URI` and `User-Agent` set the Reddit client the app logs in with. Change them only if
Reddit stops accepting [RedReader](https://github.com/QuantumBadger/RedReader)'s public client, whose rate limit every
RedReader user shares:

1. Set all three to another "installed app" client: its client ID, the redirect URI registered for that ID, and the
   User-Agent that app sends.
2. If you are logged in, remove the account and add it again: its token belongs to the old client.

The User-Agent setting applies to Reddit API requests. The login page uses the browser's own User-Agent.
After a client change, the app gets a new logged-out token by itself.

## Ad display

With **Enable golden platinum** applied, **Settings → General settings → Show ads** switches only the ads in feeds,
banners and image albums. Cards, native albums, the tablet layout, moderator tools and themes stay on either way.
**Disable ads** takes precedence over **Show ads** and also disables ad consent and SDK startup.

## Images in comments

With **Show images in comments** applied, a comment shows up to five images, also in NSFW threads. GIFs, further images
and links with words of their own stay links, and so does an image that fails to load, until the comments are loaded
again. Tapping an image opens its link as before, and so does the space beside it when text follows. Several images can
make a card taller than the screen, as each counts as one of its lines.

**Show thumbnails** in rif's data usage settings decides whether images load. With it on Wi-Fi only, images that became
links on mobile data come back once Wi-Fi is on and they are scrolled well away and back, or loaded again.

## Reddit videos

With **Fix media links** applied, a Reddit video that rif hasn't loaded with its post, such as one in a comment or a
`v.redd.it` link, plays from its own playlists without asking Reddit about the post. rif first reads the video's DASH
playlist from `v.redd.it`: a video without sound, a GIF or a video uploaded muted, loops as Reddit's GIFs do. When
the playlist can't be read, such a video plays once instead, until rif restarts or has loaded 20 other videos.

## Known issues

- **Imgur uploads fail.** The app uploads through a RapidAPI proxy of Imgur's API that no longer accepts its key ("You are not subscribed to this API").
- **Some YouTube videos cannot play in rif.** The video must be available and allow embedding.
- **Synccit, new post notifications and downloadable themes are gone.** They need servers that no longer answer: synccit.com, and rif's rifnotifier.talklittle.com and redditthemes.com, so Enable golden platinum hides their settings, menu items and theme list.
- **r/randnsfw doesn't load.** Reddit retired it along with r/random. **Fix Random** doesn't replace it, and only picks subreddits that aren't marked as NSFW: for most that are, Reddit sends these apps only a post of its own, “Go to Reddit to view mature content”, even to an account with NSFW content turned on.
- **A home screen widget of r/random doesn't load.** Widgets load their posts in a way of their own, which **Fix Random** doesn't change.
