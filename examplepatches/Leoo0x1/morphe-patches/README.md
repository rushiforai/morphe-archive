# Leoo0x1 Patches

> Based on [Venus Patches](https://github.com/VenusIsJaded/Venus-Patches) by VenusIsJaded (GPL-3.0), renamed and extended by Leoo0x1 with [MicroG support](#microg-support) for phones without Google Play services.

Patches for Android apps, applied with **[Morphe](https://morphe.software)**: extra features and privacy options for Discord, notifications without Google Play services for Discord and WhatsApp, and a Google Photos-free gallery button for Pixel Camera. No tracking.

[**Add to Morphe**](https://morphe.software/add-source?github=Leoo0x1/morphe-patches&name=Leoo0x1%20Patches) · [Downloads](https://github.com/Leoo0x1/morphe-patches/releases) · [What's new](CHANGELOG.md) · [Report a problem](https://github.com/Leoo0x1/morphe-patches/issues)

**Works with:** Discord **351.11 - Stable**, WhatsApp **2.26.48.78** and Pixel Camera **11.3.038.1034874806.21** (the original APKMs).

| App | Patches |
| --- | --- |
| [Discord](#discord) | [Features](#features), [privacy options](#privacy-options), [MicroG support](#microg-support), [Custom branding](#custom-branding) |
| [WhatsApp](#whatsapp) | [MicroG support](#microg-support) |
| [Pixel Camera](#pixel-camera) | [Open photos in your gallery](#pixel-camera) |

## Install

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases).
2. Tap **[Add to Morphe](https://morphe.software/add-source?github=Leoo0x1/morphe-patches&name=Leoo0x1%20Patches)**, or add `https://github.com/Leoo0x1/morphe-patches` as a source.
3. Pick the **original** APKM of a supported app and version from **Works with** above, not an already patched one.
4. Choose patches (see each app below), then patch and install.

You can also import `patches-<version>.mpp` from [Releases](https://github.com/Leoo0x1/morphe-patches/releases) under **Sources → + → Local**.

> Patched apps are signed with your key, not the original developer's, so they can't update over the original: uninstall it first (which deletes its local data), and keep the same signing key so later updates install over the top.

## Discord

Keep the default selection (everything except **Custom branding**), then open **Discord Settings → Leoo0x1 → Features** and turn on what you want. Everything starts off. Everything works offline except ReviewDB, Translate messages, Fix link previews and Bring back Tenor GIFs. With [Custom branding](#custom-branding) you can keep official Discord installed next to it.

### Features

| Group | Feature | What it does |
| --- | --- | --- |
| **Messages** | Keep deleted messages | Deleted messages and edit history stay in chat, with a searchable message log |
| | Bulk delete messages | Select and delete many messages at once, even across chats |
| | Hide blocked or ignored messages | Removes blocked and ignored message rows (based on RemoveBlockedUsers) |
| | Message highlights | Custom colors and bar width for replies and mentions |
| | Translate messages | Translate a whole chat or a single message, automatically or on request |
| | Double-tap to reply | Double-tap to reply or edit your own message; optional triple-tap to delete |
| | Load full-quality images | Loads original images instead of compressed copies (based on Uncompressed Discord Images by Knewest and HighResProfileImages by Kawtious) |
| | Skip delete confirmation | No "Are you sure?" when deleting messages |
| | Skip pin confirmation | No "Are you sure?" when pinning (based on NoConfirmPin by Skamt) |
| | Download voice messages | A download button under every voice message (based on VoiceDownload by puv) |
| | Keep media playing | Audio keeps playing in the background, videos pop out into a small window |
| | Banners in Do Not Disturb | Silent in-app message banners while on Do Not Disturb |
| | Always trust links and files | No link or download warnings (based on AlwaysTrust by zt and Trwy) |
| | Jump to first message | Go straight to the start of a chat |
| | Favourite any image or video | Save any image or video to your GIF favourites |
| **Sending** | Send Nitro stickers and emojis as links | Sends Nitro emojis and stickers as image links |
| | Bring back Tenor GIFs | Tenor GIFs in Discord's GIF picker |
| | Fix link previews | Working embeds for X, Instagram, TikTok, Reddit and more, with tracking removed |
| | Send audio as voice messages | Audio files are sent as voice messages |
| | Send long messages | Messages over the limit are sent in parts |
| | Hide typing indicator | Others won't see you typing |
| | Show file sizes when attaching | File sizes in the media picker |
| | Anonymous file names | Sent files get random names (based on Anonymous File Names by k1ng_op) |
| | Tap mentions to open profiles | Tap a typed @mention to open that profile (based on ClickableMentions by mwittrien) |
| | Expand the message bar | A button that makes the message bar taller |
| | Compress big files | Shrinks photos, videos and audio to fit the upload limit |
| | Reply without pinging | Replies start with the ping off |
| | View raw data | See the raw JSON of messages, channels, servers, people and roles |
| | Edit without "(edited)" | Edits your latest message without the tag by resending it |
| | Delete without a trace | Blanks a message before deleting it, so loggers keep nothing |
| | Edit messages on this phone | Change how any message reads, only on your phone |
| **People** | Pastel name colors | Soft colors for names without a role color |
| | Show device indicators | Device icons next to names |
| | Show owner and mod tags | Owner, Admin and Mod tags in chat (based on StaffTag by mwittrien) |
| | Alert when you're removed | Know when you're unfriended, kicked or banned (based on RemovedConnectionAlerts by iyu46) |
| | Fix unknown mentions | Shows names instead of @unknown-user |
| | Copy profile bios | Select and copy profile bios |
| | Leave group DMs silently | Leave without the "left the group" message (based on SilentLeave by coder.gg) |
| | Show timeout duration | Shows how long someone is timed out (based on ShowTimeoutDuration by Ven) |
| | User and server reviews | Reviews from ReviewDB |
| | User activity notifications | Notices and a log when chosen people change status, type or message |
| | Account switcher | Switch between up to 50 accounts, with notifications from all of them |
| | Listen along | Listen along to a friend's Spotify (needs Premium; by maayan080) |
| | HypeSquad house | Join or leave a HypeSquad house |
| | Custom idle time | Choose when you go Idle, or never |
| | Mutual group DMs | Group DMs you share with someone, on their profile |
| | Platform spoof | Show as desktop, web or console. **Against Discord's rules, may risk your account** |
| **Servers** | Read all button | Mark everything as read in one tap |
| | Show hidden channels | Shows channels you can't open, with a lock |
| | Server info | Live server details from its icon |
| | Edit servers locally | Your own server names and icons, only on your phone (based on EditServers by mwittrien) |
| | Clone emojis and stickers | Add any emoji or sticker to your own server (based on ExpressionCloner by Ven) |
| | Clean channel names | Strips emoji, symbols and fancy fonts from channel names |
| | Preview servers without joining | Browse servers that allow previews without joining (based on GuildLurk by fshin) |
| | Pause invites | Pause a server's invites until you resume them (needs Manage Server) |
| | Fast delete channels | Delete channels without confirmation. **No undo** |
| **Appearance** | Use your phone's font | Your phone's font everywhere |
| | Use your phone's emojis | Your phone's emojis, or an imported emoji font |
| | Remove anything | Hide almost any button or menu row in Discord |
| | Leoo0x1 button on profile bar | A shortcut to Leoo0x1 settings |
| | Unlock app icons | Any app icon without Nitro |
| | Unlock Nitro themes | Gradient themes without Nitro, only on your phone |
| | Full-screen chat in landscape | Chat fills the screen sideways |
| | Material You colors | Colors from your wallpaper or a color you pick |
| | Custom themes | Revenge and Vendetta themes |
| | Icon packs | Replace Discord's icons with an icon pack |
| **Quests** | Complete Quests automatically | Finishes video, Play and timed Activity Quests (not achievement Quests) |
| | Complete badges automatically | **Risky, experimental.** Earns game-time badges in the background |
| **Advanced** | Unlock Discord experiments | Dev Tools and Experiments in Settings (based on Experiments by maisy) |
| | Keep Bluetooth audio clear in calls | Keeps headphones in music quality during calls |
| | Voice channel options | Join volume, audio output, join chimes and a goodbye sound |
| | Fake deafen | Look deafened while still hearing the call (by maayan080) |

Leoo0x1 settings also have **Language** (30 languages), **Backup and restore**, and **About** with debug logs and a crash screen.

### Privacy options

Selected by default in Morphe; nothing to turn on. Patch again to change them.

| Option | What it stops |
| --- | --- |
| **Disable analytics** | Discord's usage tracking |
| **Disable crash reporting** | Crash reports sent to Sentry |
| **Disable telemetry and touch logging** | Performance tracking and tap logging |
| **Disable advertising identifiers** | Reading your Google advertising ID |
| **Disable install attribution** | AppsFlyer install tracking |

### Custom branding

Select **Custom branding** in Morphe to install Leoo0x1 next to Discord. Options: **App name**, **Package name** (`com.discord.leoo0x1` by default), **Icon color** and **Icon picture**. The copy is a separate app with its own sign-in and settings; keep the same package name so updates install over the top.

### MicroG support

For phones without Google Play services, such as GrapheneOS without sandboxed Play services, on Discord and WhatsApp. Select **MicroG support** in Morphe and the app gets its notifications through [microG RE](https://github.com/MorpheApp/MicroG-RE) instead. Leave it off if you have Google Play services, or notifications stop.

1. Install microG RE in the same profile as the app, and turn on **Cloud Messaging** in its settings.
2. Set battery usage to **Unrestricted** for both microG RE and the app.
3. Open the app once. It shows up as registered under microG RE's Cloud Messaging.

On Discord it works with Custom branding too.

## WhatsApp

The only patch offered is **MicroG support**: select it and follow the [MicroG support](#microg-support) steps. Back up your chats before uninstalling the Play Store WhatsApp.

## Pixel Camera

The only patch is **Open photos in your gallery**, selected by default. Without Google Photos, tapping the photo thumbnail opens your gallery (GrapheneOS Gallery, AOSP Gallery or whichever app opens photos) instead of asking you to install Google Photos. If Google Photos is installed, nothing changes.

Pixels only give direct Tensor TPU access to Google-signed apps, so the patched app can process HDR+, Night Sight and Portrait shots more slowly than the original.

## For developers

```bash
python3 scripts/build.py    # builds and tests patches/build/libs/*.mpp
```

## License

[GPL-3.0](LICENSE). Notices are in [NOTICE](NOTICE).
