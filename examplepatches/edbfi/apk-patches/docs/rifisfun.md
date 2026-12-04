# rif is fun

Patches for rif is fun, package `com.andrewshu.android.reddit`, for use with Morphe and Reseam. To install them, see [Morphe Manager](../README.md#morphe-manager), [Morphe CLI](../README.md#morphe-cli) or [Reseam preview](../README.md#reseam-preview).

## App versions

| Edition | Versions |
| --- | --- |
| Morphe | Tested version: `5.6.22` |
| Reseam | Compatible version: `5.6.22`, `4622` |

## Patches

| Patch | What it does | Default |
| --- | --- | --- |
| Disable ads | Removes ads and the ad consent form, and keeps the ad SDKs from starting. | On |
| Enable golden platinum † | Enables the golden platinum features that work without rif's servers, and makes the ads setting switch only ads. † | On |
| Fix /s/ links | Opens Reddit share links (/s/) as the post they point to, from the app and from other apps. | On |
| Fix galleries | Fixes Reddit galleries and inline Reddit videos failing to load, including gallery images Reddit marks as failed. | On |
| Fix Imgur | Fixes Imgur albums and album thumbnails failing to load, and links with a title in them. | On |
| Fix load more comments | Fixes "load more comments" not loading further comments. | On |
| Fix markdown links | Shows markdown links that Reddit leaves as raw text, such as links to u/name, as links. | On |
| Fix media links | Opens reddit.com/media links as the Reddit-hosted image they wrap. | On |
| Fix Redgifs | Fixes Redgifs videos not loading. | On |
| Fix YouTube player | Fixes the built-in YouTube player, which showed a black screen and error code 0. | On |
| Keep typed text in view | Keeps the line being typed in view when writing a long reply. | On |
| Spoof client | Restores login and browsing by using another app's Reddit OAuth client. | On |

† Differs in an edition. Its section below says how.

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

## Known issues

- **Imgur uploads fail.** The app uploads through a RapidAPI proxy of Imgur's API that no longer accepts its key ("You are not subscribed to this API").

<details>
<summary>Morphe</summary>

### Options

#### Spoof client

After a client change, the app gets a new logged-out token by itself.

### Known issues

- **Synccit, new post notifications and downloadable themes are gone.** They need servers that no longer answer: synccit.com, and rif's rifnotifier.talklittle.com and redditthemes.com, so Enable golden platinum hides their settings, menu items and theme list. Themes from a folder still work (**Theme**, **Enable developer mode**).

</details>

<details>
<summary>Reseam</summary>

### Differences

| Patch | What differs | In Reseam |
| --- | --- | --- |
| Enable golden platinum | Name | Hide retired service controls |
| Enable golden platinum | What it does | Makes the ads checkbox control ad placement independently of Cards, native albums and folder themes. Hides disabled Synccit and new-post notification settings, new subscriptions, and the remote theme catalog. |

### Options

#### Spoof client

After a client change, the app keeps its old logged-out token until it expires.

### Ad display

With **Hide retired service controls** applied, use **Settings → General settings → Show ads** to
control feed, banner and native album ads. Cards, native albums and folder themes keep their settings
when you turn ads off. Restart rif to refresh open screens. **Disable ads** takes precedence over
**Show ads** and also disables ad consent and SDK startup.

### Local themes

With **Hide retired service controls** applied, open **Theme**, turn on
**Enable developer mode** and tap **Select theme directory**. Open the folder containing the theme’s
`manifest.json`, then tap **Use this folder → Allow**. After editing the files, choose **Reload files**,
then close and reopen rif. An active folder theme uses rif’s list layout. Turn off developer mode
to see the saved Cards layout with a built-in theme.

### Known issues

- **Previously enabled Synccit and notification settings can still appear.** The patch preserves rif’s opt-out controls and their availability rules.
- **Some YouTube videos cannot play in rif.** The video must be available and allow embedding.

</details>
