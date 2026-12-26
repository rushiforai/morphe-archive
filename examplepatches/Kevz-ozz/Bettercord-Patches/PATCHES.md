# Bettercord Patches (`v0.0.14`)

Total patches: **218** — target app: `com.discord` (Discord Android `359.24 - Stable`).

> Risk legend: **Safe** (local UI/QoL/privacy), **Client-Only** (visible only on your device or local unlock), **Account Risk** (spoofs client state or touches sensitive API actions; off by default with in-app confirmation).

| Patch | Risk | Default | Description |
| --- | --- | --- | --- |
| `1-tap edit last message` | Safe | Off | Quickly jumps to editing your most recent sent message in the current channel. |
| `Account & server creation dates` | Safe | Off | Shows exact creation dates and ages decoded from Discord Snowflakes on user profiles and server menus. |
| `Account switcher` | Safe | Off | Switch between multiple Discord accounts from the You tab, your profile bar or Settings. |
| `AI DM draft reply` | Safe | Off | On-device Gemini Nano, local LLM, and BYOK draft-only AI tools for replies, rewrites, chat summaries, and smart settings search. |
| `Alert when you're removed` | Account Risk | Off | Get a heads-up when a friend unfriends you, or a server kicks or bans you. Based on RemovedConnectionAlerts by iyu46. |
| `Always expand profile bios` | Safe | Off | Removes line clamping on user profile bios so full About Me text is readable without tapping View Full Bio. |
| `Always online keeper (Risk)` | Account Risk | Off | Account Risk: opt-in anti-idle presence keeper for testing (pairs with Custom idle). |
| `Always open links externally` | Safe | Off | Opens all web links directly in your default browser instead of Discord's in-app browser. |
| `Always Super Reactions UX` | Safe | Off | Skips the First Send action sheet (#5243) and suppresses local out-of-super-reactions prompts (#11541). Server quota still applies. |
| `Always trust links and files` | Safe | Off | Opens links and files without Discord's "Are you sure?" warnings. Based on AlwaysTrust by zt and Trwy. |
| `Animation speed & smoothness` | Safe | Off | Scales Reanimated 4 UI-thread worklets (sheets, drawers, modals, springs), CSS transitions, RN Animated, and screen/FormSheet transitions (0x, 0.25x, 0.5x, 0.75x, 1.25x, 1.5x) live with no restart. |
| `Anonymous file names` | Safe | Off | Files you send get a random name instead of the one on your phone. Based on Anonymous File Names by k1ng_op. |
| `App biometric lock (Beta)` | Safe | Off | Locks Discord behind fingerprint or device credential via native BettercordLock.kt after a chosen timeout. |
| `Auto-mute / deafen on voice join` | Safe | Off | Automatically mute your mic or deafen when joining a voice channel without fighting manual unmuting. |
| `Auto-mute new servers` | Safe | Off | Automatically mutes and suppresses @everyone/@here/role pings on newly joined servers without touching existing ones. |
| `Auto-retry failed sends` | Safe | Off | Automatically queues failed outgoing messages (offline, 429, 5xx) and retries with backoff. |
| `Auto-spoiler media uploads` | Safe | Off | Automatically marks outgoing photos, videos, or all file uploads as spoilers across all chats, servers, or NSFW channels. |
| `Banners in Do Not Disturb` | Safe | Off | New messages still pop up at the top while you're on Do Not Disturb, without a sound. |
| `Better channel menu` | Safe | Off | Collapses Bettercord's channel long-press actions into a single Bettercord Channel Tools sheet while keeping top pinned actions inline. |
| `Better chat composer` | Safe | Off | Adds a collapsible Bettercord Quick Bar above the chat input with 1-tap Timestamp, Quick Reply, @silent, /shorten, and Char Count tools. |
| `Better device sessions` | Safe | Off | Adds local custom labels for your signed-in Discord devices (#16849/#17048). |
| `Better media viewer` | Safe | Off | Adds a native Edit (pencil) button and Better Media Tools menu (HD save, copy URL, reverse search, info) directly to Discord's media viewer. |
| `Better message forwards` | Safe | Off | Unlocks client-side Forward checks (#12093) and enhances forward metadata. |
| `Better message menu` | Safe | Off | Collapses Bettercord's message long-press actions into a single categorized Bettercord Tools sheet with optional pinned shortcuts. |
| `Better poll details` | Safe | Off | Cleaner poll leader indicators, totals, and countdown display (#8455/#12127). |
| `Better server menu` | Safe | Off | Groups overflow Bettercord server hold-menu tools cleanly into a Bettercord Server Tools sheet without cluttering Discord's stock menu. |
| `Better settings quick jump` | Safe | Off | Adds a 1-tap Bettercord Quick Jump launcher button to the YouBar & Settings so any patch, studio, or log opens effortlessly. |
| `Better user profile card` | Safe | Off | Injects a compact Better Profile card showing Snowflake creation date, account age, local timezone, local nickname, and quick ID/avatar actions. |
| `Better voice control bar` | Safe | Off | Adds a live voice quick strip in calls with 1-tap Fake Deafen, Sleep Timer, Volume Boost cap, and Call Timer controls. |
| `Bettercord button on profile bar` | Safe | Off | A shortcut to Bettercord settings, next to the notifications bell. |
| `Bettercord Phoenix Runtime & Hub (Lab)` | Safe | Off | Universal 4-ABI QuickJS-NG runtime, 3-tab Bettercord Phoenix Hub v2, and 32 starter plugins (BC Hub pill shows strictly in MainPhoenix). |
| `Bettercord settings` | Safe | Off | Adds Bettercord to Discord's settings, where you turn each feature on or off, in your language. Needed by every feature. |
| `Bring back Tenor GIFs` | Safe | Off | Tenor GIFs show in Discord's GIF picker again, mixed with Discord's own or on their own. Inspired by BringBackTenor by Livie. |
| `Browse & save server emojis` | Safe | Off | Adds Browse emojis & stickers to any server hold menu with search, CDN link copy, and gallery download. |
| `Built-in image editor` | Safe | Off | Telegram-style native editor with pinch-to-zoom, crop, rotate, shapes, mosaic blur, stickers, text, warmth/vignette/presets, and pre-upload attach. |
| `Built-in link shortener` | Safe | Off | Shorten URLs in chat using /shorten: <url> via TinyURL or is.gd without leaving Discord. |
| `Bulk delete messages` | Safe | Off | Select multiple messages and delete them all at once, in one chat or across channels, servers and DMs. |
| `Bypass client slowmode lock` | Safe | Off | Unlocks the message composer during slowmode and auto-queues early messages to send the instant slowmode ends. |
| `Bypass NSFW and spoiler gates` | Safe | Off | Auto-reveals blurred spoilers and bypasses client-side NSFW channel and sensitive media gates. |
| `Call connect & join vibration` | Safe | Off | Crisp haptic pulse when a voice call connects, disconnects, or when someone joins your empty voice channel. |
| `Channel Summaries (Unlock)` | Safe | Off | Unlocks Discord's built-in hidden Channel Summaries experiment on mobile (#11708). |
| `Chat & channel exporter` | Safe | Off | Export cached messages from any channel or DM to a clean TXT or HTML transcript directly from the channel hold menu. |
| `Clean channel names` | Safe | Off | Removes emoji and symbols from channel names, and can show spaces instead of dashes. |
| `Clean chat input buttons` | Safe | Off | Individually hide the Gift Nitro, Apps/Commands, or Voice Message buttons from the message composer bar. |
| `Clean tracking links` | Safe | Off | Strips tracking parameters like utm_*, fbclid, igsh and YouTube/Spotify si tokens when sending, copying or opening links. |
| `Clean username display` | Safe | Off | Hide noisy server tags, clan badges, and decorative username flair across chat rows and user profiles. |
| `Clone emojis and stickers` | Safe | Off | Tap a custom emoji or sticker in chat to add it to one of your servers. Based on ExpressionCloner by Ven. |
| `Collapse long messages` | Safe | Off | Folds giant walls of text behind a clean Read more / Show less toggle. |
| `Complete badges automatically` | Safe | Off | Account risk: Sends simulated desktop PC game heartbeats toward Hours Played and Unique Games badges. Violates Discord ToS. |
| `Complete Quests automatically` | Safe | Off | Account risk: Finishes Video Quests on mobile and includes an isolated Web Quest Runner for Play, Stream & Activity Quests without logging out. Discord may pause Quests or restrict accounts. |
| `Compress big files` | Safe | Off | Photos, videos and audio over Discord's file size limit are made smaller to fit as you send them, instead of being refused. |
| `Confirm before calling` | Safe | Off | Asks before starting voice or video calls so you never dial by accident, or skips Discord's call prompt. |
| `Confirm before joining servers` | Safe | Off | Ask for confirmation before accepting a server invite link or embed. |
| `Confirm before reacting` | Safe | Off | Asks before adding reactions on older messages or tap-reactions so scrolling never adds accidental reactions. |
| `Confirm before sending stickers` | Safe | Off | Ask for confirmation before sending a sticker to prevent accidental taps in the picker. |
| `Confirm leaving group DMs` | Safe | Off | Always show Discord's confirmation alert before leaving a group DM, even if you previously dismissed it. |
| `Copy bot & webhook embeds` | Safe | Off | Adds a Copy Embed action to message hold menus to copy formatted embed titles, fields, descriptions, and links. |
| `Copy code blocks` | Safe | Off | Adds a Copy code block row to message hold menus to copy fenced code blocks cleanly without surrounding text. |
| `Copy profile bios` | Safe | Off | Hold a bio to select and copy it. |
| `Copy profile info & connections` | Safe | Off | One-tap copy sheet on user profiles for bio, display name, pronouns, status, and linked platform accounts. |
| `Copy Spotify track & cover art` | Safe | Off | One-tap menu on user profiles to copy the song/artist, track URL, open in Spotify, or download 640px album cover art. |
| `Custom & local add-ons` | Safe | Off | In-app toggle starts OFF: Safe-Mode-guarded loader to import and run local .js add-ons inside Discord's runtime with error isolation. |
| `Custom branding` | Safe | Off | Optional: Install side-by-side next to stock Discord, or pick a custom app name, icon color, and icon picture. Leave OFF to keep the normal Discord name and package. |
| `Custom idle time` | Safe | Off | Choose how long Discord waits before setting you to Idle, or never. Discord's own time is 10 minutes. |
| `Custom in-app branding` | Safe | Off | Customize Bettercord's Settings title, Hub wordmark, and optional chat input placeholder live inside Discord. |
| `Custom Rich Presence` | Safe | Off | Rich Presence Studio: custom Playing/Streaming/Listening/Watching/Competing status with images, 2 clickable buttons, party size, timers, and saved profiles. |
| `Custom status presets` | Safe | Off | Save unlimited Discord custom statuses (emoji, text, expiry, and online/idle/DND presence) and switch in one tap. |
| `Custom themes` | Safe | Off | Install color themes from a link and switch between them. Works with Revenge and Vendetta themes. |
| `Custom wallpapers` | Safe | Off | Upload a custom wallpaper from your device or URL with live preview, scaling, position, blur, brightness, and per-channel or full-UI scope. |
| `Delete without a trace` | Safe | Off | Account risk: Blanks your message before deleting it, creating extra rapid API calls per delete. |
| `Detailed message reactors` | Safe | Off | Adds a View all reactors sheet to message hold menus that auto-loads reactors with one-tap ID copying. |
| `Direct friend invite links` | Safe | Off | Create, share, and revoke direct discord.gg friend invite links straight from Bettercord settings. |
| `Disable advertising identifiers` | Safe | Off | Stops advertising ID reading. Always on once patched. |
| `Disable analytics` | Safe | Off | Stops usage tracking and analytics. Always on once patched. |
| `Disable auto-emoji conversion` | Safe | Off | Stop Discord from automatically converting typed emoticons like :) into emojis. |
| `Disable crash reporting` | Safe | Off | Stops crash reports going to Sentry. Always on once patched. |
| `Disable install attribution` | Safe | Off | Stops install tracking. Pre-install invite links may break. |
| `Disable Play Store updates` | Safe | Off | Raises AndroidManifest versionCode to 2147483647 so Google Play Store treats stock-package (com.discord) installs as up to date and stops prompting or queuing updates. Keep enabled across future Morphe updates. |
| `Disable swipe-to-reply` | Safe | Off | Disable Discord's swipe-to-reply gesture on chat messages. |
| `Disable telemetry and touch logging` | Safe | Off | Stops performance and tap tracking. Always on once patched. |
| `Discord Achievements` | Safe | Off | Client-side Discord achievements inspired by ilickft's Revenge Achievements plugin — earn trophies as you chat, react, join calls, and customize Bettercord. |
| `Discord timestamp builder` | Safe | Off | Build and copy or insert <t:unix:style> Discord dynamic timestamps with live preview and quick date presets. |
| `Double-tap to reply` | Safe | Off | Double-tap a message to reply, or your own to edit it. Triple-tap your own to delete it. Based on Geastures+ by kmmiio99o. |
| `Download voice messages` | Safe | Off | A Download button under each voice message saves it to your phone. Based on VoiceDownload by puv. |
| `Dynamic status pill (Beta)` | Safe | Off | Shows a compact edge-to-edge status pill for active call timer, voice speed, and Undo Send countdown. |
| `Edit messages on this phone` | Safe | Off | Hold any message and change how it reads to you. Only you see the change. |
| `Edit servers locally` | Safe | Off | Give any server your own name and icon. Only you see them. Based on EditServers by mwittrien. |
| `Edit without "(edited)"` | Safe | Off | Account risk: Edit a message without the "(edited)" tag by re-sending and deleting the old one (extra API calls; latest message only). |
| `Enhanced Developer Mode` | Safe | Off | Keeps Developer Mode enabled everywhere and adds quick Copy Mention and Copy Link + ID actions to hold menus. |
| `Exact message timestamps` | Safe | Off | Shows seconds in message timestamps and exact edit times next to edited messages. |
| `Expand the message bar` | Safe | Off | Adds a button to the top right of the message bar that opens it up tall, so you can see much more of what you're typing. |
| `Fake deafen` | Safe | Off | Look deafened in a call while you can still hear. Choose whether your mic stays muted. |
| `Fast delete channels` | Safe | Off | Account risk: Delete a channel without confirmation or from its hold menu. Needs Manage Channels. Permanent, no undo. |
| `Favourite any image or video` | Safe | Off | Star any image or video to keep it in your GIF favourites. |
| `Fix link previews` | Safe | Off | Links to X, Instagram, TikTok, Tumblr and more show the post. Links you send go through an embed service like FxTwitter, without tracking, and X and Bluesky posts can be translated. Inspired by FixEmbed by the ShiggyCord team. |
| `Fix unknown mentions` | Safe | Off | @unknown-user mentions are looked up and show the person's name. Based on ValidUser by fshin, o.oer and kmmiio99o. |
| `Force Krisp fullband noise cancellation` | Safe | Off | Client-only: Unlocks Discord's Krisp fullband voice noise cancellation option locally on Android devices. |
| `Force mobile notifications` | Safe | Off | Forces local Android alerts for chosen accounts and devices while connected, keeping device lists strictly local and private. |
| `Freeze animated stickers` | Safe | Off | Stops looping animated stickers in chat until you tap them, saving battery and reducing visual clutter. |
| `Full typing usernames` | Safe | Off | Shows full usernames and exact counts in the typing indicator bar instead of "Several people are typing...". |
| `Full-screen chat in landscape` | Safe | Off | Chat fills the screen sideways. Swipe from the left for servers and channels. |
| `Hide blocked or ignored messages` | Safe | Off | Removes the "blocked messages" and "ignored messages" rows from chat, and can hide replies to them too. From Rain. |
| `Hide Nitro and Shop upsells` | Safe | Off | Hides pop-up Nitro prompts, Shop banners, Super Reaction sheets and emoji search upsells. |
| `Hide profile cosmetics` | Safe | Off | Hide avatar decorations, profile effects, nameplates, and server clan tags across chat and profiles. |
| `Hide system messages` | Safe | Off | Filters noisy join, boost, pin, thread creation, and poll result system notices from chat. |
| `Hide typing indicator` | Safe | Off | Others won't see when you're typing. You still see when they are. |
| `HypeSquad house` | Safe | Off | Join or leave a HypeSquad house (Bravery, Brilliance or Balance) from Bettercord settings. Discord limits how often you can change house. |
| `Icon packs` | Safe | Off | Replace Discord's icons with community icon packs or a custom icon pack link. Works with Themes+ icon packs. |
| `Invite link inspector` | Safe | Off | Inspect any discord.gg or discord.com/invite link from a message's hold menu to view server name, member count, and verification level before joining. |
| `Jump to first message` | Safe | Off | A button to go straight to the start of a chat, channel or thread. |
| `Keep Bluetooth audio clear in calls` | Safe | Off | Headphones stay in music quality in calls. Your phone's mic picks up your voice. |
| `Keep deleted messages` | Safe | Off | Deleted messages stay in chat, outlined in red, and edited messages show what they said before. Can be kept after restarting. |
| `Keep media playing` | Safe | Off | Voice messages and audio keep playing when you leave Discord or turn off the screen, and videos pop out into a small window. |
| `Keep screen awake in calls` | Safe | Off | Holds Android's native screen wake lock while you are in a voice/video call or stream, and releases it automatically when you leave. |
| `Leave group DMs silently` | Safe | Off | Leave group DMs without the "left the group" message. Based on SilentLeave by coder.gg. |
| `Listen along` | Safe | Off | Play what a friend is listening to on Spotify, from their profile. Needs Spotify Premium. |
| `Live character counter` | Safe | Off | Shows a live character count and limit badge (2000/4000) in the chat composer while typing. |
| `Live voice call timer` | Safe | Off | Shows an always-visible live elapsed call duration timer in voice channels and call headers. |
| `Load full-quality images` | Safe | Off | Pictures in chat and full screen load as uploaded, not as Discord's smaller, compressed copy, and profile pictures stay sharp. Based on Uncompressed Discord Images by Knewest and HighResProfileImages by Kawtious. |
| `Local friend nicknames` | Safe | Off | Set private local nicknames for anyone on your device—visible in chat messages and profile menus without changing server nicknames. |
| `Local keyword highlights` | Safe | Off | Highlights messages matching custom keywords or phrases locally in chat and notifies you without needing an @mention. |
| `Local message bookmarks` | Safe | Off | Save unlimited messages on this phone from any message menu, search them and jump back later with no Nitro required. |
| `Lossless image upload V2` | Safe | Off | Enables Discord's built-in mobile lossless image upload pipeline experiment (#6609). |
| `Material You colors` | Safe | Off | Colors Discord to match your wallpaper, in light and dark. Wallpaper colors need Android 12 or newer. |
| `Media & Voice experiments` | Safe | Off | Unlocks hidden mobile experiments: Voice in Threads, Media Viewer Video Perf, AV1 bitrate, and Stage Video. |
| `Message highlights` | Safe | Off | Pick bar width and colors for replies, mentions and deleted messages. |
| `Message reminders` | Safe | Off | Schedule local reminders on any message from the hold menu and jump straight back to it when it's due. |
| `Mutual group DMs` | Safe | Off | Profiles show the group DMs you share with that person. |
| `Offline chat micro-tools` | Safe | Off | Built-in calculator, dice roller, Base64/Hex/ROT13 encoder, and unit converter right in Bettercord. |
| `Open Spotify links in app` | Safe | Off | Routes open.spotify.com links directly into the native Spotify Android app via spotify: URIs. |
| `Pastel name colors` | Safe | Off | Names without a role color get a soft pastel one. |
| `Pause invites` | Safe | Off | Hold a server's icon to pause its invites until you resume them, to stop a raid. Needs Manage Server. |
| `Performance & Speed Booster` | Safe | Off | Stops scroll-time impression/telemetry trackers, pauses idle animated media, trims image cache, and suppresses nag surveys. |
| `Permissions viewer` | Safe | Off | Hold any server, channel, or user profile to inspect all resolved Discord permissions and role sources. |
| `Persistent message drafts` | Safe | Off | Saves unsent message drafts locally on your phone so they survive Discord restarts and restores them automatically. |
| `Personal note badges` | Safe | Off | Shows a subtle indicator on messages from people you've saved a personal Discord note on, with quick note viewing from hold menus. |
| `Pin DMs to top` | Safe | Off | Pin favorite direct messages and group DMs to the top of your Direct Messages list. |
| `Pinned favorite channels` | Safe | Off | Star any text or voice channel from its hold menu into a 1-tap Favorite Channels list. |
| `Pitch-black AMOLED theme` | Safe | Off | Built-in pure #000000 OLED dark theme across React Native and native chat surfaces without needing an external theme URL. |
| `Platform & device spoof` | Safe | Off | Account risk: Spoofs Gateway IDENTIFY and REST X-Super-Properties as Galaxy S24, Pixel, iOS, Desktop, Web, Console or custom JSON. Violates Discord ToS; use at your own risk. |
| `Pre-send secret & token guard` | Safe | Off | Warns before accidentally sending a Discord token, API key, JWT, or private key. |
| `Prevent AFK voice disconnect` | Safe | Off | Keep your voice call connected instead of automatically disconnecting after prolonged idle or bandwidth timeouts. |
| `Prevent voice note cancel` | Safe | Off | Stops accidental gesture slips or switching apps from cancelling a voice message recording. |
| `Preview Discord message links` | Safe | Off | Hold any message containing a discord.com/channels/... link to inspect the linked message or jump straight to it. |
| `Preview servers without joining` | Safe | Off | Open a server from its ID or invite link and read it without joining. Based on GuildLurk by fshin. |
| `Quest rewards claim badge` | Safe | Off | Display a live badge counter for ready-to-claim Quest rewards and Orbs on Bettercord Hub without opening the Quests page. |
| `Quick privacy toggles` | Safe | Off | One-tap controls in Bettercord Hub & settings for Online/Idle/DND/Invisible status, Activity Sharing, Hide Typing, and Stealth mode. |
| `Quick reply snippets` | Safe | Off | Save reusable reply templates and send or insert them from any message's hold menu in one tap. |
| `Quick text macros & timestamps` | Safe | Off | Expand /shrug, /tableflip, /lenny, dynamic /ts Discord timestamps and your own custom chat macros without touching code blocks. |
| `Quick text transforms` | Safe | Off | Transform messages or drafts into mock case, letter spoilers, l33tspeak, uppercase, or code blocks. |
| `Quote & forward anywhere` | Safe | Off | Forward any message (text, attachments, embeds, and attribution) to any DM or channel, bypassing forward restrictions. |
| `Read all button` | Safe | Off | A button under Direct Messages that marks servers, DMs or both as read. |
| `Recent channels & DMs switcher` | Safe | Off | Tracks your last 20 visited channels, threads, and DMs with a searchable quick-jump list and one-tap Jump to Previous Chat. |
| `Reduce chat animations` | Safe | Off | Disables heavy super reaction burst animations and custom animated typing indicators. |
| `Remove anything` | Safe | Off | Tap a button you never use to remove it, right where it is: turn on removal mode, then tap the red X on the voice message, attach, gift, call, video, search, Quests, Shop or Nitro buttons, the Quests banner, attach menu items, message menu rows and quick reactions, profile menu items, Settings rows and more. Bring them back any time in Bettercord. |
| `Reply without pinging` | Safe | Off | Replies start with the ping off, so nobody gets pinged unless you turn it on. |
| `Request Inspector` | Safe | Off | Dedicated page showing redacted HTTP request counts, 4xx/5xx error counts, Copy JSON, and Clear controls. |
| `Reveal masked links` | Safe | Off | Appends the real destination domain next to disguised Markdown links in chat to prevent phishing and rickrolls. |
| `Reverse image search` | Safe | Off | Hold any image, sticker, or profile avatar to search it instantly in Google Lens, SauceNAO, TinEye, IQDB, or Yandex. |
| `Role info and member viewer` | Safe | Off | Tap any role on a profile to view its color hex, ID, mention, and cached server members with that role. |
| `Rule-based auto-react (Risk)` | Account Risk | Off | Account Risk: single-emoji auto-reaction for chosen test channels with a hard 3s+ cooldown. |
| `Save avatars and server icons` | Safe | Off | Download or copy high-resolution user avatars, banners, and server icons from profile and server menus. |
| `Save emojis & stickers` | Safe | Off | Download custom emojis and stickers to your gallery or copy their full-resolution CDN links straight from tap sheets. |
| `Scam & phishing link warnings` | Safe | Off | Offline lookalike host detector (dlscord, discrod, punycode, suspicious .gift) that warns before opening or sending. |
| `Scheduled quiet hours` | Safe | Off | Automatically silences in-app message banners and sounds during a daily schedule without changing your online status. |
| `Selective copy and quote` | Safe | Off | Select and copy part of any message, or quote it into your draft or clipboard from its hold menu. |
| `Send audio as voice messages` | Safe | Off | Audio files are sent as voice messages. Android 10 or newer. |
| `Send long messages` | Safe | Off | Type past the character limit. Long messages are sent in parts, split between lines or words. Based on SplitLargeMessages by sunnie. |
| `Send Nitro stickers and emojis as links` | Safe | Off | Client-only: Sends Nitro emojis and stickers as image links instead of real server-entitled Nitro reactions. |
| `Send silent messages` | Safe | Off | Sends messages silently without push notifications (@silent), with a quick toggle option. |
| `Server info` | Safe | Off | Hold a server's icon to see its details, boosts and friends there. Based on ServerInfo by fshin. |
| `Server member & online count` | Safe | Off | Displays live online and total member counts in server menus and headers using GuildMemberCountStore. |
| `Share message as quote` | Safe | Off | Adds a Share as quote action to message hold menus to send a formatted quote to any Android app via the system share sheet. |
| `Show device indicators` | Safe | Off | Desktop, mobile, web, console or VR icons next to names, colored by status. |
| `Show file sizes when attaching` | Safe | Off | Photos and videos in the picker show their size. |
| `Show hidden channels` | Safe | Off | Channels you can't open appear with a lock. Only their name and dates show, not messages. |
| `Show me your name` | Safe | Off | Displays @username next to display names and server nicknames in chat messages. |
| `Show owner and mod tags` | Safe | Off | Shows an Owner, Admin, Manager or Mod tag next to people's names in chat. Based on StaffTag by mwittrien. |
| `Show pronouns helper` | Safe | Off | Surfaces Discord's pronoun formatter cleanly (#5952/#14837). |
| `Show timeout duration` | Safe | Off | A tag next to timed-out people says how long until they can talk again. Based on ShowTimeoutDuration by Ven. |
| `Skip block/ignore confirmation` | Safe | Off | Skips Discord's multi-step confirmation sheets for instant one-tap blocking and ignoring. |
| `Skip delete confirmation` | Safe | Off | Messages and link previews are removed right away, with no "Are you sure?". It can't be undone. |
| `Skip pin confirmation` | Safe | Off | Pins and unpins messages without asking first. Based on NoConfirmPin by Skamt. |
| `Skip server onboarding` | Safe | Off | Automatically dismisses mandatory multi-page server onboarding quizzes when opening Community servers. |
| `Soundmoji & soundpacks` | Safe | Off | Unlocks hidden Soundmoji rendering (#6743) and local notification soundpacks (#6748). |
| `Spoiler & spam word filter` | Safe | Off | Automatically hides or spoiler-blurs incoming messages matching your custom spoiler, keyword, or spam filter list. |
| `Startup & memory profiler` | Safe | Off | Surfaces measured Discord cold-start phase timings, live Hermes JS heap stats, and one-tap cache trimming. |
| `Stay on classic Discord` | Safe | Off | Blocks Discord from switching the classic React Native client into Phoenix on restart, so Bettercord's classic settings and features remain available without clearing app storage. Opt-in (off by default) so it never silently blocks 'Bettercord Phoenix Runtime & Hub (Lab)'. Standalone classic-client lock (no Bettercord settings dependency). |
| `Storage Manager` | Safe | Off | Dedicated page showing Bettercord's local storage and buffer footprint with 1-tap Clear controls. |
| `Strip hidden zero-width chars` | Safe | Off | Removes invisible zero-width Unicode characters and bidi overrides from outgoing messages. |
| `Strip JPEG EXIF metadata` | Safe | Off | Removes GPS, camera, XMP, and IPTC metadata segments from JPEG images before upload. |
| `Tap mentions to open profiles` | Safe | Off | Tap an @mention in the message bar to see who it is. Based on ClickableMentions by mwittrien. |
| `Tone indicators helper` | Safe | Off | Quick reference and picker for /s, /j, /hj, /gen, /srs, /lh, /pos, /neg, and /nm tags. |
| `Translate messages` | Safe | Off | Messages in other languages show in yours. Their text is sent to Google Translate, without your account. |
| `Translate outgoing messages` | Safe | Off | Translate messages you send via /tr <lang> or auto-translate mode using Google Translate while keeping mentions, emojis, and code intact. |
| `Typing indicator spoofer (Risk)` | Account Risk | Off | Account Risk: keeps the typing indicator active for testing with a mandatory auto-stop timer. |
| `Undo Send delay` | Safe | Off | Holds outgoing messages for 3, 5, or 10 seconds so you can cancel before they are sent. |
| `Unfriend & request guard` | Safe | Off | Configure extra confirmation before removing friends or enable one-tap friend request cleanup. |
| `Unlock 1080p/60fps streaming` | Safe | Off | Client-only: Unlocks client stream quality controls (up to 1080p/60fps) and applies the Android 14-17 screenshare ForegroundService fix. Server-side Nitro caps may still apply. |
| `Unlock app icons` | Safe | Off | Client-only: Use any Discord app icon in Settings on this device without Nitro. |
| `Unlock Discord experiments` | Safe | Off | Adds Dev Tools to Settings, to try features Discord is still testing. Only on this phone. Based on Experiments by maisy. |
| `Unlock Nitro themes` | Safe | Off | Client-only: Use Discord's gradient themes in Settings > Appearance without Nitro. Only this phone sees them. |
| `Unlock soundboard sounds` | Safe | Off | Client-only: Unlocks cross-server soundboard buttons & previews with local audio download/send fallback when Nitro is required. |
| `Unlock Spotify free features` | Safe | Off | Client-only: Bypasses Spotify Premium checks inside Discord and falls back to launching tracks directly in your Spotify app. |
| `Unread & mentions inbox` | Safe | Off | Browse all servers, channels, and DMs with unread mentions or messages in one inbox and jump straight to any chat. |
| `Use your phone's emojis` | Safe | Off | In chat, reactions and the emoji picker, or from an emoji font you import. |
| `Use your phone's font` | Safe | Off | Replaces Discord's font everywhere with your phone's or one you import. Android 9 or newer. |
| `User activity notifications` | Safe | Off | Shows a notice when chosen friends or users change status, start typing or send a message. Based on UserNotif by cywrx and coder.gg. |
| `User and server reviews` | Safe | Off | Read and write reviews on profiles and servers, from the community ReviewDB service (manti.vendicated.dev). |
| `User local timezones` | Safe | Off | Save a contact's timezone locally and see their current local time right beside their name in chat. |
| `View raw data` | Safe | Off | Hold a message, channel, server, person or role to read its raw data as JSON and copy it. Email and phone number are left out. |
| `Voice call sleep timer` | Safe | Off | Set a 15-120 minute countdown that automatically disconnects you from voice calls with a 1-minute warning. |
| `Voice changer preset (Beta)` | Safe | Off | Configures Beta voice preset & AudioEffect EQ/BassBoost profiles via BettercordVoiceDsp.kt. Live mic PCM shifting requires a native ADM hook. |
| `Voice channel join & leave alerts` | Safe | Off | Shows an in-app toast when someone joins or leaves your current voice call and keeps a recent activity log. |
| `Voice channel options` | Safe | Off | Choose the volume, audio output and sounds for voice channels. |
| `Voice channel status editor` | Safe | Off | View, edit, or clear Voice Channel Status text from mobile voice panels and channel hold menus. |
| `Voice volume boost (up to 400%)` | Safe | Off | Raises per-user and stream voice volume sliders above Discord's 200% cap up to 300%, 400%, or 500%. |
| `Voice-message speed pill` | Safe | Off | Choose your default voice-message playback speed (1.0x / 1.25x / 1.5x / 2.0x) right from Features. |
