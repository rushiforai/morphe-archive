# Neptune Patches

Extra features and privacy options for Discord on Android, patched in with **[Morphe](https://morphe.software)**. No tracking, and everything works offline except ReviewDB, Translate messages, Fix link previews and Bring back Tenor GIFs (Tenor and Giphy).

[**Add to Morphe**](https://morphe.software/add-source?github=skmedix/Neptune-Patches&name=Neptune%20Patches) · [Downloads](https://github.com/skmedix/Neptune-Patches/releases) · [What's new](CHANGELOG.md) · [Report a problem](https://github.com/skmedix/Neptune-Patches/issues)

**Works with:** Discord **358.15 - Stable** (the original APKM).

## Install

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases).
2. Tap **[Add to Morphe](https://morphe.software/add-source?github=skmedix/Neptune-Patches&name=Neptune%20Patches)**, or add `https://github.com/skmedix/Neptune-Patches` as a source.
3. Pick the **original** Discord 358.15 APKM from [APKMirror](https://www.apkmirror.com/apk/discord/discord-chat-for-gamers/), not an already patched one. APKPure and Uptodown files only carry the parts for one kind of phone and crash as soon as Discord opens, so Neptune refuses to patch them when the parts your phone needs are missing.
4. Make Neptune Patches your only Discord source: turn off Venus Patches and other Venus forks under **Sources**. They add the same patches again, and Venus Patches only supports Discord 351.11, so patching fails.
5. Keep the default selection (everything except **Custom branding**), then patch and install.
6. Open **Discord Settings → Neptune → Features** and turn on what you want. Everything starts off.

You can also import `patches-<version>.mpp` from [Releases](https://github.com/skmedix/Neptune-Patches/releases) under **Sources → + → Local**.

> The patched app is signed with your key, so you may need to uninstall official Discord first (which deletes its local data), unless you use [Custom branding](#custom-branding). Keep the same signing key so updates install over the top.

## Features

| Group | Feature | What it does |
| --- | --- | --- |
| **Messages** | Keep deleted messages | Deleted messages and edit history stay in chat, with a searchable message log. Works everywhere or only where you choose, and any server, folder, channel or person can be turned on or off |
| | Bulk delete messages | Select and delete many messages at once, even across chats |
| | Hide blocked or ignored messages | Removes blocked and ignored message rows (based on RemoveBlockedUsers) |
| | Message highlights | Custom colors and bar width for replies and mentions |
| | Translate messages | Translate a whole chat or a single message, automatically or on request, saved on your phone or only until a restart |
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
| **Sending** | Send Nitro stickers and emojis as links | Sends Nitro emojis and stickers as image links, and shows links like these as real emojis and stickers with their usual menu |
| | Bring back Tenor GIFs | Tenor and Giphy GIFs in Discord's GIF picker, with a Tenor / Giphy / Klipy switcher next to the search bar |
| | Fix link previews | Working embeds for X, Instagram, TikTok, Reddit and more, with tracking removed |
| | Send audio as voice messages | Audio files are sent as voice messages |
| | Send long messages | Messages over the limit are sent in parts |
| | Hide typing indicator | Others won't see you typing. Works everywhere or only where you choose, and any server, folder or channel can be turned on or off |
| | Show file sizes when attaching | File sizes in the media picker |
| | Anonymous file names | Sent files get random names, or keep their real one per file (based on Anonymous File Names by k1ng_op) |
| | Tap mentions to open profiles | Tap a typed @mention to open that profile (based on ClickableMentions by mwittrien) |
| | Expand the message bar | A button that makes the message bar taller |
| | Compress big files | Shrinks photos, videos and audio to fit the upload limit |
| | Reply without pinging | Replies start with the ping off |
| | View raw data | See the raw JSON of messages, channels, servers, people and roles |
| | Edit without "(edited)" | Edits your latest message without the tag by resending it |
| | Delete without a trace | Blanks a message before deleting it, so loggers keep nothing |
| | Edit messages on this phone | Change how any message reads, only on your phone |
| | Local bookmarks | Bookmark as many messages as you like, kept on this phone instead of your account. They show in Discord's own Bookmarks |
| **People** | Pastel name colors | Soft colors for names without a role color, in chat and the member list, or only in DMs and groups |
| | Show device indicators | Device icons next to names |
| | Show owner and mod tags | Owner, Admin and Mod tags in chat and the member list (based on StaffTag by mwittrien) |
| | Alert when you're removed | Know when you're unfriended, kicked or banned (based on RemovedConnectionAlerts by iyu46) |
| | Fix unknown mentions | Shows names instead of @unknown-user |
| | Download profile pictures and banners | Save anyone's profile picture or banner, the same way as photos in chat |
| | Copy profile bios | Select and copy profile bios |
| | Copy mentions | Copy anyone's mention from their profile menu (based on CopyUserMention by Cortex and castdrian) |
| | Leave group DMs silently | Leave without the "left the group" message (based on SilentLeave by coder.gg) |
| | Show timeout duration | Shows how long someone is timed out (based on ShowTimeoutDuration by Ven) |
| | Time zones | Set someone's time zone to see their local time next to their messages and on their profile, worked out on your phone with no online lookup (based on Timezones by Equicord) |
| | User and server reviews | Reviews from ReviewDB |
| | User activity notifications | Notices and a log when chosen people change status, type or message |
| | Account switcher | Switch between up to 50 accounts, with notifications from all of them, even while Discord is open |
| | Listen along | Listen along to a friend's Spotify (needs Premium; by maayan080) |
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
| | Remove anything | Hide almost any button or menu row in Discord, including Get Nitro in emoji and sticker menus |
| | Neptune button on profile bar | A shortcut to Neptune settings |
| | Unlock app icons | Any app icon without Nitro |
| | Unlock Nitro themes | Gradient themes without Nitro, only on your phone |
| | Full-screen chat in landscape | Chat fills the screen sideways |
| | Material You colors | Colors from your wallpaper or a color you pick |
| | Custom themes | Revenge and Vendetta themes |
| | Icon packs | Replace Discord's icons with an icon pack |
| **Quests** | Complete Quests automatically | **Risky.** Finishes video Quests and the Activity Quests Discord counts on phones. Play, Stream and other Activity Quests are skipped: Discord signs you out when your phone reports them as a computer. Discord can warn your account and limit Quest access |
| | Complete badges automatically | **Risky, experimental.** Earns game-time badges in the background |
| **Advanced** | Unlock Discord experiments | Dev Tools and Experiments in Settings (based on Experiments by maisy) |
| | Keep Bluetooth audio clear in calls | Keeps headphones in music quality during calls |
| | Voice channel options | Join volume, audio output, join chimes, a goodbye sound and rejoining the call if Discord closes (based on VoiceRejoin) |
| | Fake deafen | Look deafened while still hearing the call (by maayan080) |

Neptune settings also have **Language** (30 languages), **Backup and restore**, and **About** with debug logs and a crash screen.

### Custom branding

Select **Custom branding** in Morphe to install Neptune next to Discord. Options: **App name**, **Package name** (`com.discord.neptune` by default), **Icon color** and **Icon picture**. The copy is a separate app with its own sign-in and settings; keep the same package name so updates install over the top.

### Privacy options

Selected by default in Morphe; nothing to turn on. Patch again to change them.

| Option | What it stops |
| --- | --- |
| **Disable analytics** | Discord's usage tracking |
| **Disable crash reporting** | Crash reports sent to Sentry |
| **Disable telemetry and touch logging** | Performance tracking and tap logging |
| **Disable advertising identifiers** | Reading your Google advertising ID |
| **Disable install attribution** | AppsFlyer install tracking |

## For developers

Needs Java 17 or newer, Node.js and Python 3; Gradle downloads every other tool, pinned by checksum.

```bash
./gradlew build             # builds and tests patches/build/libs/*.mpp
./gradlew patchApk          # patches the newest apks/*.apkm with every patch (-Papk=<path> for another)
```

## License

[GPL-3.0](LICENSE). Notices are in [NOTICE](NOTICE).

Neptune Patches continues Venus Patches, created by [VenusIsJaded](https://github.com/VenusIsJaded/Venus-Patches).
