<!-- SPDX-FileCopyrightText: 2026 JoanComasFdz -->
<!-- SPDX-License-Identifier: GPL-3.0-only -->

# Patcher-specific: patches (Morphe)

The settings of the patches and how the Morphe ports differ from ReVanced. What each patch does is in [patches.md](patches.md).

## ReVanced source

Ported from [ReVanced Patches](https://gitlab.com/ReVanced/revanced-patches)' BaconReader merge requests !6989 and !6998. See [NOTICE](../NOTICE).

## Settings

Patches with settings add them to one screen. Open it from BaconReader's settings → Patches, the last entry of the menu.

- The screen is built in Java by the extension (`BaconReaderPreferenceFragment`) and shown in BaconReader's `GoogleApiActivity`, in BaconReader's theme (light, dark or black).
- Its sections are Images and videos, Links, Comments, Chat, Account colors, Christmas theme and Backup. A section shows only when a selected patch has settings in it. An About section at the end shows "BaconReader Patches" and the patches' version.
- A setting that needs another is greyed out while that one is off.
- Settings are stored in Morphe's `morphe_prefs` preferences. Morphe's own JSON export and import aren't on the screen; Export and import settings, in the Backup section, saves them with BaconReader's settings.
- The entry, the screen and the drawer's version footer come with `settingsPatch`, an internal patch without a name. Every patch with settings depends on it, so they show whenever one of those patches is selected, and never otherwise.
- The drawer ends with "Patches <version> (Morphe)", such as "Patches 1.2.0 (Morphe)". The version is the `version` in `gradle.properties` the `.mpp` was built with.

Errors of the patches show in a dialog over the current screen, with the details to copy or save to Downloads. Morphe's own `Logger.printException` shows there too. An error a patch doesn't catch still closes the app.

### Embed comment images settings

| Section | Setting | Key | Default |
|---|---|---|---|
| Images and videos | Show images | `revanced_baconreader_show_images` | On |
| Images and videos | Full width by default | `revanced_baconreader_images_full_width` | Off. Needs Show images. Comments only: images in posts always start at full width |
| Images and videos | Long press to download | `revanced_baconreader_images_long_press_download` | On. Needs Show images |
| Images and videos | Load images only on Wi-Fi | `revanced_baconreader_images_wifi_only` | Off. Needs Show images |
| Images and videos | Load images only when tapped | `revanced_baconreader_images_tap_to_load` | Off. Needs Show images |
| Images and videos | Play videos in comments | `revanced_baconreader_show_videos` | On |
| Images and videos | Gestures: text only | None | |
| Links | Show YouTube video titles | `revanced_baconreader_youtube_titles` | On |
| Links | Show YouTube thumbnails | `revanced_baconreader_youtube_thumbnails` | Off |
| Links | Show X posts | `revanced_baconreader_x_posts` | On |
| Links | Show Bluesky posts | `revanced_baconreader_bluesky_posts` | On |

### Improve post media loading settings

In the Images and videos section:

| Setting | Key | Default |
|---|---|---|
| Preview while loading | `revanced_baconreader_loading_preview` | On: post media shows a dimmed still preview (Reddit's largest preview resolution), and a gallery image its preview, behind the progress bar until it loads. Off: only the progress bar and the size, over BaconReader's loading page |

In the Links section:

| Setting | Key | Default |
|---|---|---|
| JavaScript in link posts | `revanced_baconreader_link_preview_javascript` | On: every site runs JavaScript, except the blocked ones. Off: only the allowed ones |
| Blocked sites | `revanced_baconreader_link_preview_javascript_blocked` | Empty. Greyed out while JavaScript in link posts is off |
| Allowed sites | `revanced_baconreader_link_preview_javascript_allowed` | `bsky.app`, `imgur.com`, `instagram.com`, `reddit.com`, `streamable.com`, `twitch.tv`, `twitter.com`, `vimeo.com`, `x.com`, `youtu.be`, `youtube.com`. Greyed out while JavaScript in link posts is on |

Sites go one per line, and include their subdomains.

### Imgur proxy settings

In the Images and videos section:

| Setting | Key | Default |
|---|---|---|
| Imgur proxy: Off, DuckDuckGo or Custom | `revanced_baconreader_imgur_proxy` | Off (`0`). DuckDuckGo is `1`, Custom `2` |
| Custom proxy URL | `revanced_baconreader_imgur_proxy_custom_url` | Empty |

Only i.imgur.com's URLs change, so a URL that already goes through the proxy is left as is. The patch redirects the
connections Glide, "Save", BaconReader's older image cache and its OkHttp retry after a failed Glide load open; the
patches' own image downloads ask `ImgurProxyPatch` themselves. ExoPlayer, which plays Imgur's MP4 and GIFV videos, and
Imgur's API are left alone.

### Prompt to open Reddit links settings

In the Links section:

| Setting | Key | Default |
|---|---|---|
| Open Reddit links in BaconReader: how many Reddit links open in BaconReader; tap to open Android's "Open by default" screen | None | |
| Whether the prompt was answered, not shown | `revanced_baconreader_open_links_prompt_shown` | Off |

### Open web pages in the browser settings

In the Links section, first:

| Setting | Key | Default |
|---|---|---|
| Open web pages in the browser | `revanced_baconreader_open_web_pages_in_browser` | Off |

### Load more comments settings

In the Comments section:

| Setting | Key | Default |
|---|---|---|
| Comments to load: 200 to 500, with a number box and a slider | `revanced_baconreader_comment_limit` | `500` |
| Auto-load "load more comments": "Off", "1 reply", "Up to 2 replies" … "Up to 5 replies" | `revanced_baconreader_auto_load_more_comments` | Up to 2 replies (`2`) |

### Clearer quotes settings

In the Comments section, first:

| Setting | Key | Default |
|---|---|---|
| Quote line color: "Theme: user names", "Theme: upvotes", "Theme: downvotes", "Theme: text", then Account colors' 12 colors | `revanced_baconreader_quote_line_color` | Theme: user names (`user_names`) |

"Quote line color" is a custom preference, `QuoteLineColorPreference`, that opens the colors as circles, as Account colors does, and shows the name of the one picked. Its values are `user_names`, `upvotes`, `downvotes`, `text`, then `red` … `brown`. The theme's colors are read from BaconReader's `ThemeHelper` for the theme in use (`linkColor`, `upvoteColor`, `downvoteColor`; "Theme: text" draws the line in the quote's own text color, and its circle in `textColor`).

### Show user avatars settings

In the Comments section:

| Setting | Key | Default |
|---|---|---|
| Show user avatars | `revanced_baconreader_user_avatars` | Off |
| Avatar size: Normal, Medium, Large or Extra large | `revanced_baconreader_user_avatar_size` | Normal (`0`). Needs Show user avatars |
| Avatar background | `revanced_baconreader_user_avatar_background` | On. Needs Show user avatars |

The avatars of the drawer's accounts show whether Show user avatars is on or off; Avatar size and Avatar background apply to them too, though the settings screen greys them out while Show user avatars is off. The drawer has no setting of its own.

### Video autoplay in detail view settings

In the Images and videos section:

| Setting | Key | Default |
|---|---|---|
| Autoplay videos in Detail View | `revanced_baconreader_autoplay_videos_in_detail_view` | On |

Off, the detail view of a post shows the post's preview image (the largest of Reddit's preview resolutions) with a play button in place of a video shown by ExoPlayer (v.redd.it, and the MP4 and GIFV videos of Imgur and RedGIFs), and doesn't load the video. A tap on it gives the video back to BaconReader, which shows and plays it as it does with the setting on. The detail view is the one whose `PostMediaHandler` listener is `DetailLinkFragment$6`: the full-screen photo viewer and the browser keep autoplaying, and so do the videos in comments. A post without a preview image shows a black page with the play button.

### Reddit chat settings

In the Chat section:

| Setting | Key | Default |
|---|---|---|
| Chat messages apart from the inbox | `revanced_baconreader_check_chat_messages` | On |

### Account colors settings

In the Account colors section:

| Setting | Key | Default |
|---|---|---|
| Account colors | `revanced_baconreader_account_colors` | On |

The accounts' colors aren't settings: they're kept in the app's `baconreader_patches` preferences, as `account_colors.color.<user name in lower case>`.

### Christmas theme settings

In the Christmas theme section:

| Setting | Key | Default |
|---|---|---|
| Christmas theme: Off, December 1 to January 6 or All year | `revanced_baconreader_christmas_theme` | December 1 to January 6 (`1`) |

### Export and import settings

In the Backup section, two rows that run code, not settings: Export settings and Import settings (strings `revanced_baconreader_export_settings_*` and `revanced_baconreader_import_settings_*`). The extension's `DocumentRequest`, a fragment without a view, gets the file Android picked, because `GoogleApiActivity` replaces the settings fragment when Android recreates it.

The file has `format: 1` and three maps:

- `baconreader`: BaconReader's default preferences, by their own keys, without its accounts, logins and what it keeps about the device and install (`accounts`, `username`, `device_identifier`, `storage_uri`, first-start and review timestamps, its analytics key `FLURRY_KEY` and `clear_app_data_cache`, ad consent strings, any key with "token").
- `patches`: the settings of the applied patches (`IncludedPatches`), by their key without `revanced_baconreader_` (`revanced_baconreader_show_images` is `show_images`). Reseam's keys without their group are the same names, so a file imports with either patcher. Two are written as Reseam has them, not as Morphe keeps them: Imgur proxy is `off`, `duckduckgo` or `custom`, and Custom proxy URL is `custom_url`. The other integer settings are numbers here, strings in Reseam; each patcher reads either. Avatar size and Auto-load "load more comments" must be one of their list's values, or go back to their default. Prompt to open Reddit links' `OPEN_LINKS_PROMPT_SHOWN` isn't exported, as it isn't shown.
- `account_colors`: Account colors' `account_colors.color.<name>` from the `baconreader_patches` preferences, by user name.

Booleans and ints are written as YAML writes them, longs as `!long`, floats as `!float`, strings double-quoted and string sets as `!set [...]`. An import converts each value to the type the key has in the app. Each map the file has replaces what's set: keys it doesn't list are removed, or set back to their default.

## Differences from ReVanced

The ports follow ReVanced's BaconReader merge requests !6989 and !6998 closely: the same settings keys, the settings screen in `GoogleApiActivity`, the same edits (removed instructions, `nop`s, a method rebuilt without its try block) and the same reflection in the extension. The differences:

- **Versions.** The patches are pinned to BaconReader 6.1.4 (`shared/Constants.kt`).
- **Settings entry.** It's called "Patches".
- **Morphe's errors.** Errors the Morphe extensions library reports with `Logger.printException` show in the patches' error dialog instead of a toast. The dialog's "Patches" line shows the patches' version.
- **User agent.** Avatar images and the audio of saved videos are downloaded with the user agent `android:com.onelouder.baconreader (Morphe)`.
- **Redgifs hook.** ReVanced deletes the five instructions that add BaconReader's interceptor and replaces the first `build()` call. This port redirects the `addInterceptor` call instead, so the new interceptor also applies on the method's second `build()` path, the one taken when setting up SSL fails.
- **Redgifs refused token.** ReVanced's interceptor asks for a new token only for a request that already carried one, and then gets the cached token back until it expires. BaconReader's own requests to the Redgifs API carry none, so after the phone's address changes Redgifs refuses the cached token (401 "Could not authenticate your request.", checked on 2026-11-30) and BaconReader falls back to Redgifs' web page. This port asks for a new token when Redgifs answers 401 or 403, and sends the request again once. Only the refused token is replaced: requests refused at the same time share the next one.
- **Redgifs token request.** ReVanced asks for its token with `HttpURLConnection`, apart from BaconReader's OkHttp client, which sends the requests that use it. Redgifs ties a token to the exact public address and User-Agent it was given to (its `valid_addr` and `valid_agent`, checked on 2026-11-30), so this port asks for the token through BaconReader's client, on the same connection as the requests while it is open.
- **Imgur still images.** ReVanced leaves `ImgurImage.isVideo` and `getLink` as BaconReader has them, which take an image for a video when its `mp4` isn't null. Imgur's own API sends `"mp4": ""` for every still image (checked on 2026-11-03), so BaconReader's album viewer plays an empty video in place of each image of an album or a gallery post. This port takes an empty `mp4` for no video: the viewer shows the image, and plays only real videos.
- **List thumbnails.** For Imgur posts, BaconReader writes the image's URL into the register of the post, which the thumbnail loader then got instead of the post. The port does the app's Imgur step in the extension (`imgurThumbnail`), so the loader gets the post.
- **Fix unread messages.** While Reddit chat keeps chat messages apart from the inbox, the unread check asks for up to 100 messages and leaves the chat ones out.
- **Unread messages past the inbox's first page.** ReVanced's fix only follows "Mark read", so one old unread message past the inbox's first 100 kept the envelope orange. This port marks those as read when the inbox opens, and lets only the first page set the envelope.
- **Tables and accessibility.** ReVanced draws a table on one character of the text, so TalkBack and UI tests see nothing of it. Here each cell and the "↔ Expand" / "Fit to screen" button are virtual views of the text, with their text and where they show, and the button and the cells with a link can be clicked.
- **Links in spoilers.** In ReVanced, a tap on a link in a hidden spoiler opens the link without showing the spoiler: the app's touch handler takes the link first. Here the link waits until the spoiler shows.
- **Hidden spoilers and accessibility.** ReVanced only paints a hidden spoiler over, so TalkBack reads it aloud. Here, while a spoiler is hidden, the text's description reads it as "spoiler".
- **Comment search buttons.** ReVanced's find bar names only its text field and its filter button. Here its arrows and its close button are named too: "Previous match", "Next match" and "Close search".
- **Load images only when tapped.** ReVanced's Embed comment images loads images and video previews on its own, or waits for a tap only on mobile data with "Load images only on Wi-Fi". This port adds a setting that makes them wait for a tap on every network, for users who don't want media to load until they ask for it.
- **Not from ReVanced:**
  - Reddit chat, ported from baconreader-reseam-patches;
  - Video autoplay in detail view, ported from baconreader-reseam-patches;
  - Full screen post videos, ported from baconreader-reseam-patches;
  - Disable final release announcement;
  - Subreddit wikis;
  - Remove Log out;
  - the drawer's version footer.
