# Fifix Patches (`v0.1.26`)

Total patches: **218** — target app: `com.discord` (Discord Android `355.10`).

> Risk legend: **Safe** (local UI/QoL/privacy), **Client-Only** (visible only on your device or local unlock), **Account Risk** (spoofs client state or touches sensitive API actions; pre-ticked in Morphe, and gated by an in-app confirmation).

> Default column: every patch is pre-ticked in Morphe. Inside Discord, **Settings → Fifix** still starts with every feature switched off.

| Patch | Risk | Default | Description |
| --- | --- | --- | --- |
| `AI text helper` | Client-Only | On | Client-only: Rewrites text with your own OpenAI-compatible endpoint and key. Text goes only to the endpoint you set; Fifix has no server in the middle. |
| `Account & server creation dates` | Safe | On | Shows exact creation dates and ages decoded from Discord Snowflakes on user profiles and server menus. |
| `Account switcher` | Safe | On | Switch between multiple Discord accounts from the You tab, your profile bar or Settings. |
| `Alert when you're removed` | Safe | On | Get a heads-up when a friend unfriends you, or a server kicks or bans you. Based on RemovedConnectionAlerts by iyu46. |
| `Alone in call alert` | Safe | On | Tells you when everyone else has left the voice call you are in. |
| `Always expand profile bios` | Safe | On | Removes line clamping on user profile bios so full About Me text is readable without tapping View Full Bio. |
| `Always open links externally` | Client-Only | On | Client-only: Opens all web links directly in your default browser instead of Discord's in-app browser. |
| `Always trust links and files` | Safe | On | Opens links and files without Discord's "Are you sure?" warnings. Based on AlwaysTrust by zt and Trwy. |
| `Anonymous file names` | Safe | On | Files you send get a random name instead of the one on your phone. Based on Anonymous File Names by k1ng_op. |
| `Auto-close server folders` | Safe | On | Automatically closes other server folders when you open one, or collapses all folders on startup. |
| `Auto-mute / deafen on voice join` | Safe | On | Automatically mute your mic or deafen when joining a voice channel without fighting manual unmuting. |
| `Auto-mute new servers` | Safe | On | Automatically mutes and suppresses @everyone/@here/role pings on newly joined servers without touching existing ones. |
| `Auto-spoiler media uploads` | Safe | On | Automatically marks outgoing photos, videos, or all file uploads as spoilers across all chats, servers, or NSFW channels. |
| `Avatars in the typing bar` | Client-Only | On | Client-only: The typing bar shows the avatar of everyone typing instead of plain dots, with a +N badge when more people are typing than fit. |
| `Banners in Do Not Disturb` | Safe | On | New messages still pop up at the top while you're on Do Not Disturb, without a sound. |
| `Bring back Tenor GIFs` | Client-Only | On | Client-only: Tenor GIFs show in Discord's GIF picker again, mixed with Discord's own or on their own. Inspired by BringBackTenor by Livie. |
| `Browse & save server emojis` | Safe | On | Adds Browse emojis & stickers to any server hold menu with search, CDN link copy, and gallery download. |
| `Bulk delete messages` | Safe | On | Select multiple messages and delete them all at once, in one chat or across channels, servers and DMs. |
| `Bypass NSFW and spoiler gates` | Client-Only | On | Client-only: Auto-reveals blurred spoilers and bypasses client-side NSFW channel and sensitive media gates. |
| `Bypass client slowmode lock` | Client-Only | On | Client-only: Unlocks the message composer during slowmode and auto-queues early messages to send the instant slowmode ends. |
| `Call connect & join vibration` | Safe | On | Crisp haptic pulse when a voice call connects, disconnects, or when someone joins your empty voice channel. |
| `Capitalize first letter` | Safe | On | Starts your message with a capital letter if you forgot. Links, code and commands are left alone. |
| `Caps lock guard` | Safe | On | Asks before you send a long message that is mostly capital letters. |
| `Check before sending` | Client-Only | On | Client-only: Asks first when a message looks like it carries a token, card number, e-mail or phone number, before it leaves the phone. |
| `Clean channel names` | Safe | On | Removes emoji and symbols from channel names, and can show spaces instead of dashes. |
| `Clean chat input buttons` | Safe | On | Individually hide the Gift Nitro, Apps/Commands, or Voice Message buttons from the message composer bar. |
| `Clean tracking links` | Client-Only | On | Client-only: Strips tracking parameters like utm_*, fbclid, igsh and YouTube/Spotify si tokens when sending, copying or opening links. |
| `Clone emojis and stickers` | Client-Only | On | Client-only: Tap a custom emoji or sticker in chat to add it to one of your servers. Based on ExpressionCloner by Ven. |
| `Codec & voice quality control` | Safe | On | Unlocks Voice Activity everywhere and lets you prefer AV1/HEVC hardware codecs, H.264 compatibility, or higher Go Live bitrates. |
| `Collapse server categories` | Safe | On | Adds Collapse/Expand all categories to server and channel hold menus, with accordion mode and a per-server toggle list. |
| `Complete Quests automatically` | Account Risk | On | Account risk: Finishes video, Play and Activity Quests in the background using desktop heartbeats. Discord may pause Quests or restrict accounts. |
| `Complete badges automatically` | Account Risk | On | Account risk: Sends simulated desktop PC game heartbeats toward Hours Played and Unique Games badges. Violates Discord ToS. |
| `Compress big files` | Safe | On | Photos, videos and audio over Discord's file size limit are made smaller to fit as you send them, instead of being refused. |
| `Confirm before calling` | Safe | On | Asks before starting voice or video calls so you never dial by accident, or skips Discord's call prompt. |
| `Confirm before reacting` | Safe | On | Asks before adding reactions on older messages or tap-reactions so scrolling never adds accidental reactions. |
| `Copy Spotify track & cover art` | Safe | On | One-tap menu on user profiles to copy the song/artist, track URL, open in Spotify, or download 640px album cover art. |
| `Copy bot & webhook embeds` | Safe | On | Adds a Copy Embed action to message hold menus to copy formatted embed titles, fields, descriptions, and links. |
| `Copy code blocks` | Safe | On | Adds a Copy code block row to message hold menus to copy fenced code blocks cleanly without surrounding text. |
| `Copy emoji name` | Safe | On | Safe: Adds Copy emoji name to the emoji long-press sheet, so you can paste :name: anywhere. |
| `Copy link in the leaving warning` | Safe | On | Safe: Adds a Copy link button to Discord's question before it opens a link outside the app. |
| `Copy profile bios` | Safe | On | Hold a bio to select and copy it. |
| `Copy profile info & connections` | Safe | On | One-tap copy sheet on user profiles for bio, display name, pronouns, status, and linked platform accounts. |
| `Copy with sender and time` | Safe | On | Adds a copy option to a message's menu that includes who sent it and when. |
| `Custom Rich Presence` | Safe | On | Rich Presence Studio: custom Playing/Streaming/Listening/Watching/Competing status with images, 2 clickable buttons, party size, timers, and saved profiles. |
| `Custom branding` | Safe | On | Optional cosmetic changes: icon colour, icon picture, notification accent. The patched app keeps Discord's own name and package by default; a side-by-side copy is available as an option. |
| `Custom idle time` | Safe | On | Choose how long Discord waits before setting you to Idle, or never. Discord's own time is 10 minutes. |
| `Custom in-app branding` | Safe | On | Customize Fifix's Settings title, Hub wordmark, and optional chat input placeholder live inside Discord. |
| `Custom status presets` | Safe | On | Save unlimited Discord custom statuses (emoji, text, expiry, and online/idle/DND presence) and switch in one tap. |
| `Custom themes` | Client-Only | On | Client-only: Install color themes from a link and switch between them. Works with Revenge and Vendetta themes. |
| `Custom typing indicator` | Client-Only | On | Client-only: The emoji, animation and suggestion Nitro pays for, chosen from Discord's own editor and drawn on this phone only. |
| `Delete without a trace` | Account Risk | On | Account risk: Blanks your message before deleting it, creating extra rapid API calls per delete. |
| `Detailed message reactors` | Safe | On | Adds a View all reactors sheet to message hold menus that auto-loads reactors with one-tap ID copying, and can show who reacted as small avatars on each reaction in chat. |
| `Dice and coin shortcuts` | Safe | On | Send /flip, /roll 2d6 or /pick a, b, c to get a random result in chat. |
| `Direct friend invite links` | Safe | On | Create, share, and revoke direct discord.gg friend invite links straight from Fifix settings. |
| `Disable advertising identifiers` | Safe | On | Stops Discord and AppsFlyer from reading your Google advertising ID. Always on once patched. |
| `Disable analytics` | Safe | On | Stops Discord's usage tracking and the analytics events it uploads. Always on once patched. |
| `Disable chat swipe gestures` | Safe | On | Stops accidental swipe-to-reply and swipe-for-member-list gestures in chat. |
| `Disable crash reporting` | Safe | On | Stops crash reports, screenshots and system logs from being sent to Sentry. Always on once patched. |
| `Disable install attribution` | Safe | On | Stops AppsFlyer from tracking how you installed the app. Some invite links that open before install may not work. |
| `Disable media mosaic grid` | Client-Only | On | Client-only: Shows multiple photos and videos one per row instead of cropping them into a mosaic grid. |
| `Disable telemetry and touch logging` | Safe | On | Stops performance tracking, per-screen smoothness stats and records of what you tap. Always on once patched. |
| `Double-tap to reply` | Safe | On | Double-tap a message to reply, or your own to edit it. Triple-tap your own to delete it. Based on Geastures+ by kmmiio99o. |
| `Download voice messages` | Safe | On | A Download button under each voice message saves it to your phone. Based on VoiceDownload by puv. |
| `Duplicate guard` | Safe | On | Asks before you send the exact same message again within a minute. |
| `Edit messages on this phone` | Client-Only | On | Client-only: Hold any message and change how it reads to you. Only you see the change. |
| `Edit servers locally` | Safe | On | Give any server your own name and icon. Only you see them. Based on EditServers by mwittrien. |
| `Edit without the edited tag` | Account Risk | On | Account risk: Edit a message without the "(edited)" tag by re-sending and deleting the old one (extra API calls; latest message only). |
| `Emoticons to emoji` | Safe | On | Turns :) :D <3 and similar into emoji when you send. |
| `Enhanced Developer Mode` | Safe | On | Keeps Developer Mode enabled everywhere and adds quick Copy Mention and Copy Link + ID actions to hold menus. |
| `Exact message timestamps` | Safe | On | Shows seconds in message timestamps and exact edit times next to edited messages. |
| `Expand the message bar` | Safe | On | Adds a button to the top right of the message bar that opens it up tall, so you can see much more of what you're typing. |
| `Fake deafen` | Safe | On | Look deafened in a call while you can still hear. Choose whether your mic stays muted. |
| `Fast delete channels` | Account Risk | On | Account risk: Delete a channel without confirmation or from its hold menu. Needs Manage Channels. Permanent, no undo. |
| `Favourite any image or video` | Safe | On | Star any image or video to keep it in your GIF favourites. |
| `Fifix button on profile bar` | Safe | On | A shortcut to Fifix settings, next to the notifications bell. |
| `Fifix settings` | Safe | On | Adds Fifix to Discord's settings, where you turn each feature on or off, in your language. Needed by every feature. |
| `Fix link previews` | Client-Only | On | Client-only: Links to X, Instagram, TikTok, Tumblr and more show the post. Links you send go through an embed service like FxTwitter, without tracking, and X and Bluesky posts can be translated. Inspired by FixEmbed by the ShiggyCord team. |
| `Fix unknown mentions` | Safe | On | @unknown-user mentions are looked up and show the person's name. Based on ValidUser by fshin, o.oer and kmmiio99o. |
| `Force Krisp fullband noise cancellation` | Client-Only | On | Client-only: Unlocks Discord's Krisp fullband voice noise cancellation option locally on Android devices. |
| `Freeze animated stickers` | Safe | On | Stops looping animated stickers in chat until you tap them, saving battery and reducing visual clutter. |
| `Friendly actions on profiles` | Safe | On | Adds hug, boop, high five, wave and cheer actions to profiles that post a short message to the chat. |
| `Full typing usernames` | Safe | On | Shows full usernames and exact counts in the typing indicator bar instead of "Several people are typing...". |
| `Full-screen chat in landscape` | Client-Only | On | Client-only: Chat fills the screen sideways. Swipe from the left for servers and channels. |
| `Ghost read (no read receipts)` | Client-Only | On | Client-only: Blocks automatic mark-as-read receipts across servers or DMs with manual bypass and auto-ack on send. |
| `Hide ICYMI tab & feeds` | Safe | On | Hides Discord's 'In Case You Missed It' experiment, home tab, and feed prompts cleanly without breaking React hooks. |
| `Hide Nitro and Shop upsells` | Safe | On | Hides pop-up Nitro prompts, Orbs onboarding and wallet cards, coachmarks, Shop banners, Super Reaction sheets and emoji search upsells. |
| `Hide a message here` | Client-Only | On | Client-only: Adds Hide this message to a hold menu. The message disappears on this phone only, and comes back when Discord restarts. |
| `Hide blocked or ignored messages` | Safe | On | Removes the "blocked messages" and "ignored messages" rows from chat, and can hide replies to them too. From Rain. |
| `Hide link previews on send` | Safe | On | Wraps links in <> so Discord does not embed them. A message that is only one link is left alone. |
| `Hide message reactions` | Safe | On | Hides all reactions or Nitro Super Reactions locally in chat on this phone. |
| `Hide profile cosmetics` | Safe | On | Hide avatar decorations, profile effects, nameplates, and server clan tags across chat and profiles. |
| `Hide system messages` | Safe | On | Filters noisy join, boost, pin, thread creation, poll result, promo prompt, call, and chat cosmetic system notices from chat. |
| `Hide typing indicator` | Safe | On | Others won't see when you're typing, with server/DM scope and an optional channel, server, or user allowlist. |
| `HypeSquad house` | Client-Only | On | Client-only: Join or leave a HypeSquad house (Bravery, Brilliance or Balance) from Fifix settings. Discord limits how often you can change house. |
| `Icon packs` | Client-Only | On | Client-only: Replace Discord's icons with community icon packs or a custom icon pack link. Works with Themes+ icon packs. |
| `Invite guard` | Safe | On | Asks before a message with a Discord server invite link is sent. |
| `Jump to first message` | Safe | On | A button to go straight to the start of a chat, channel or thread. |
| `Keep Bluetooth audio clear in calls` | Safe | On | Headphones stay in music quality in calls. Your phone's mic picks up your voice. |
| `Keep deleted messages` | Safe | On | Deleted messages stay in chat, outlined in red, and edited messages show what they said before. Can be kept after restarting. |
| `Keep media playing` | Safe | On | Voice messages and audio keep playing when you leave Discord or turn off the screen, and videos pop out into a small window. |
| `Keep screen awake in calls` | Safe | On | Holds Android's native screen wake lock while you are in a voice/video call or stream, and releases it automatically when you leave. |
| `Late call notice` | Safe | On | Reminds you once per call if you are still in a voice call between midnight and 5 AM. |
| `Leave empty voice calls` | Safe | On | Leaves a voice call by itself after you have been alone in it for a while. |
| `Leave group DMs silently` | Client-Only | On | Client-only: Leave group DMs without the "left the group" message. Based on SilentLeave by coder.gg. |
| `Leave when deafened` | Safe | On | Leaves a voice call after you have stayed deafened in it for a while. |
| `Listen along` | Safe | On | Play what a friend is listening to on Spotify, from their profile. Needs Spotify Premium. |
| `Live character counter` | Safe | On | Shows a live character count and limit badge (2000/4000) in the chat composer while typing. |
| `Live voice call timer` | Safe | On | Shows an always-visible live elapsed call duration timer in voice channels and call headers. |
| `Load full-quality images` | Safe | On | Pictures in chat and full screen load as uploaded, not as Discord's smaller, compressed copy, and profile pictures stay sharp, with an optional Wi-Fi-only toggle. Based on Uncompressed Discord Images by Knewest and HighResProfileImages by Kawtious. |
| `Local channel notes` | Safe | On | Save private offline notes per channel, thread, or DM directly from the channel hold menu and Fifix settings. |
| `Local keyword highlights` | Safe | On | Highlights messages matching custom keywords or phrases locally in chat and notifies you without needing an @mention. |
| `Local last seen tracker` | Client-Only | On | Client-only: Passively records locally when users were last seen sending messages, typing, in voice, or online. |
| `Local message bookmarks` | Client-Only | On | Client-only: Save unlimited messages on this phone from any message menu, search them and jump back later with no Nitro required. |
| `Local reading anchor` | Safe | On | Pin one offline resume-reading message per channel from the message hold menu and jump back anytime. |
| `Local user nicknames` | Client-Only | On | Client-only: Give any user your own nickname in chat and replies. Stored offline and visible only on this phone. |
| `Long message guard` | Safe | On | Asks before you send a message over 1200 characters. |
| `Material You colors` | Client-Only | On | Client-only: Colors Discord to match your wallpaper, in light and dark. Wallpaper colors need Android 12 or newer. |
| `Mention guard` | Safe | On | Asks before a message that pings @everyone or @here is sent. |
| `Message highlights` | Safe | On | Pick bar width (or none) and colors for replies, mentions and deleted messages. |
| `Message links list` | Safe | On | Adds an option to a message's menu that lists every link in it so you can open or copy them. |
| `Message request tools` | Safe | On | Adds a quick triage bar and bulk accept/dismiss tools for filtered DM message requests and spam. |
| `Mod View` | Safe | On | Inspect member details, join info, roles, permissions, cached messages, and quick moderation actions from any profile or message menu. |
| `Mute keywords & long messages` | Client-Only | On | Client-only: Collapse or hide chat messages matching your words, regex patterns, or a length limit on this phone. |
| `Muted join reminder` | Safe | On | Shows a reminder when you join a voice call with your mic muted. |
| `Mutual group DMs` | Safe | On | Profiles show the group DMs you share with that person. |
| `Open Spotify links in app` | Safe | On | Routes open.spotify.com links directly into the native Spotify Android app via spotify: URIs. |
| `Pastel name colors` | Safe | On | Names without a role color get a soft pastel one. |
| `Pat pat` | Safe | On | Adds a pat pat action to profiles: send a petting GIF of their avatar to the chat or copy its link. Uses a public GIF service. |
| `Pause invites` | Client-Only | On | Client-only: Hold a server's icon to pause its invites until you resume them, to stop a raid. Needs Manage Server. |
| `Performance & Speed Booster` | Safe | On | Stops scroll-time impression/telemetry trackers, pauses idle animated media, trims image cache, and suppresses nag surveys. |
| `Permissions viewer` | Safe | On | Hold any server, channel, or user profile to inspect all resolved Discord permissions and role sources. |
| `Persistent message drafts` | Safe | On | Saves unsent message drafts locally on your phone so they survive Discord restarts and restores them automatically. |
| `Personal note badges` | Safe | On | Shows a subtle indicator on messages from people you've saved a personal Discord note on, with quick note viewing from hold menus. |
| `Pin DMs to top` | Safe | On | Pin favorite direct messages and group DMs to the top of your Direct Messages list. |
| `Pinned favorite channels` | Safe | On | Star any text or voice channel from its hold menu into a 1-tap Favorite Channels list. |
| `Pitch-black AMOLED theme` | Safe | On | Built-in pure #000000 OLED dark theme across React Native and native chat surfaces without needing an external theme URL. |
| `Platform spoof` | Account Risk | On | Account risk: Spoofs Gateway identify payload as desktop, web or console instead of mobile. Violates Discord ToS; use at your own risk. |
| `Poll power tools` | Safe | On | Adds instant poll result copy from message hold menus plus quick poll presets in the poll builder. |
| `Prevent voice note cancel` | Safe | On | Stops accidental gesture slips or switching apps from cancelling a voice message recording. |
| `Preview Discord message links` | Safe | On | Hold any message containing a discord.com/channels/... link to inspect the linked message or jump straight to it. |
| `Preview servers without joining` | Client-Only | On | Client-only: Open a server from its ID or invite link and read it without joining. Based on GuildLurk by fshin. |
| `Quick pinned messages` | Safe | On | Opens pinned messages in one tap from any channel or thread hold menu and adds an optional channel header button. |
| `Quick privacy toggles` | Safe | On | One-tap controls in Fifix Hub & settings for Online/Idle/DND/Invisible status, Activity Sharing, Hide Typing, and Stealth mode. |
| `Quick text macros & timestamps` | Safe | On | Expand /shrug, /tableflip, /lenny, dynamic /ts Discord timestamps and your own custom chat macros without touching code blocks. |
| `Quick text transforms` | Safe | On | Transform messages or drafts into mock case, letter spoilers, l33tspeak, uppercase, or code blocks. |
| `Quiet notifications in calls` | Safe | On | Silences in-app message banners and sounds while you are in a voice call. |
| `Quote & forward anywhere` | Safe | On | Forward any message (text, attachments, embeds, and attribution) to any DM or channel, bypassing forward restrictions. |
| `Read all button` | Safe | On | A button under Direct Messages that marks servers, DMs or both as read. |
| `Recent channels & DMs switcher` | Safe | On | Tracks your last 20 visited channels, threads, and DMs with a searchable quick-jump list and one-tap Jump to Previous Chat. |
| `Reduce chat animations` | Safe | On | Disables heavy super reaction burst animations and custom animated typing indicators. |
| `Remind me later` | Client-Only | On | Client-only: Adds Remind me later to a message's hold menu, with the reminder kept on the phone across restarts. |
| `Remove anything` | Safe | On | Tap a button you never use to remove it, right where it is: turn on removal mode, then tap the red X on the voice message, attach, gift, call, video, search, Quests, Shop or Nitro buttons, the Quests banner, attach menu items, message menu rows and quick reactions, profile menu items, Settings rows and more. Bring them back any time in Fifix. |
| `Reply without pinging` | Client-Only | On | Client-only: Replies start with the ping off, so nobody gets pinged unless you turn it on. |
| `Reveal masked links` | Safe | On | Appends the real destination domain next to disguised Markdown links in chat to prevent phishing and rickrolls. |
| `Reverse image search` | Safe | On | Hold any image, sticker, or profile avatar to search it instantly in Google Lens, SauceNAO, TinEye, IQDB, or Yandex. |
| `Role info and member viewer` | Safe | On | Tap any role on a profile to view its color hex, ID, mention, and cached server members with that role. |
| `Safe screenshots` | Client-Only | On | Client-only: Turns every name into User 1, User 2 and so on, drops avatars, and blanks tokens, card numbers, e-mails, phone numbers and IP addresses in chat, so a screenshot can be shared as it is. Only this phone's view changes. |
| `Save avatars and server icons` | Safe | On | Download or copy high-resolution user avatars, banners, and server icons from profile and server menus. |
| `Save emojis & stickers` | Safe | On | Download custom emojis and stickers to your gallery or copy their full-resolution CDN links straight from tap sheets. |
| `Save message attachments` | Client-Only | On | Client-only: Adds Save attachment to a message's hold menu, so pictures and files go straight to Downloads. |
| `Scheduled quiet hours` | Safe | On | Automatically silences in-app message banners and sounds during a daily schedule without changing your online status. |
| `Search the web for a message` | Safe | On | Adds a search option to a message's menu to look up its text on Google, DuckDuckGo, Wikipedia or YouTube. |
| `Secret guard` | Safe | On | Asks before a message that looks like it holds a token, API key or private key is sent. |
| `Selective copy and quote` | Safe | On | Select and copy part of any message, or quote it into your draft or clipboard from its hold menu. |
| `Send Nitro stickers and emojis as links` | Client-Only | On | Client-only: Sends Nitro emojis and stickers as image links instead of real server-entitled Nitro reactions. |
| `Send audio as voice messages` | Safe | On | Audio files are sent as voice messages. Android 10 or newer. |
| `Send long messages` | Safe | On | Type past the character limit. Long messages are sent in parts, split between lines or words. Based on SplitLargeMessages by sunnie. |
| `Send original quality` | Safe | On | Photos and videos you send upload as they are, not as Discord's smaller, compressed copy, with an optional Wi-Fi-only toggle. HEIC photos still become JPEG. Videos over your limit still shrink to fit; pair with Compress big files for oversized photos. |
| `Send silent messages` | Safe | On | Sends messages silently without push notifications (@silent), with a quick toggle option. |
| `Server info` | Safe | On | Hold a server's icon to see its details, boosts and friends there. Based on ServerInfo by fshin. |
| `Server member & online count` | Safe | On | Displays live online and total member counts in server menus and headers using GuildMemberCountStore. |
| `Share media as file` | Client-Only | On | Client-only: Share in the full-screen viewer sends the picture or video itself, not its link. Turns on Discord's own file sharing, which Discord is still testing. Only on this phone. |
| `Share message as quote` | Safe | On | Adds a Share as quote action to message hold menus to send a formatted quote to any Android app via the system share sheet. |
| `Sharp emoji corners` | Client-Only | On | Client-only: Custom and animated (Nitro) emojis in chat are drawn with sharp corners instead of rounded ones, including emojis sent as links. Only how this phone draws them; the emoji images themselves never change. Thanks to @itserenx for the suggestion (#23). |
| `Shorten repeated characters` | Safe | On | Turns soooooo into sooo and !!!!!! into !!! before sending. Code and links are left alone. |
| `Show device indicators` | Safe | On | Desktop, mobile, web, console or VR icons next to names, colored by status. |
| `Show file sizes when attaching` | Safe | On | Photos and videos in the picker show their size. |
| `Show hidden channels` | Safe | On | Channels you can't open appear with a lock. Only their name and dates show, not messages. |
| `Show me your name` | Safe | On | Displays @username next to display names and server nicknames in chat messages. |
| `Show owner and mod tags` | Safe | On | Shows an Owner, Admin, Manager or Mod tag next to people's names in chat. Based on StaffTag by mwittrien. |
| `Show people count on join` | Safe | On | Shows how many others are in a voice call when you join it. |
| `Show pronouns next to names` | Safe | On | Shows the pronouns on someone's Discord profile beside their name in chat, asking PronounDB with only the user ID when a profile has none. |
| `Show timeout duration` | Safe | On | A tag next to timed-out people says how long until they can talk again. Based on ShowTimeoutDuration by Ven. |
| `Skip block/ignore confirmation` | Safe | On | Skips Discord's multi-step confirmation sheets for instant one-tap blocking and ignoring. |
| `Skip delete confirmation` | Safe | On | Messages and link previews are removed right away, with no "Are you sure?". It can't be undone. |
| `Skip pin confirmation` | Safe | On | Pins and unpins messages without asking first. Based on NoConfirmPin by Skamt. |
| `Skip server onboarding` | Safe | On | Automatically dismisses mandatory multi-page server onboarding quizzes when opening Community servers. |
| `Spoiler shortcut` | Safe | On | Start a message with /spoiler to hide the rest behind a spoiler tag. |
| `Startup & memory profiler` | Safe | On | Surfaces measured Discord cold-start phase timings, live Hermes JS heap stats, and one-tap cache trimming. |
| `Stay in empty calls` | Client-Only | On | Client-only: Discord no longer drops you from a call after you have been alone in it for 3 minutes. You stay until you leave. |
| `Suspicious link shield` | Safe | On | Warns before opening punycode, direct-IP, @-redirect, lookalike, or blocked-domain links and flags them in chat. |
| `Tap mentions to open profiles` | Safe | On | Tap an @mention in the message bar to see who it is. Based on ClickableMentions by mwittrien. |
| `Tidy outgoing messages` | Safe | On | Trims extra spaces and collapses long runs of blank lines before sending. Code blocks are left alone. |
| `Time shortcuts` | Safe | On | Send /now, /in 10m or /at 18:30 to post a time everyone sees in their own time zone. |
| `Total voice time` | Safe | On | Shows your total voice time since opening Discord when you leave a call. |
| `Translate messages` | Safe | On | Messages in other languages show in yours. Their text is sent to Google Translate, without your account. |
| `Translate outgoing messages` | Safe | On | Translate messages you send via /tr <lang> or auto-translate mode using Google Translate while keeping mentions, emojis, and code intact. |
| `Unfriend & request guard` | Safe | On | Configure extra confirmation before removing friends or enable one-tap friend request cleanup. |
| `Unlock 1080p/60fps streaming` | Client-Only | On | Client-only: Unlocks client stream quality controls (up to 1080p/60fps) and applies the Android 14-17 screenshare ForegroundService fix. Server-side Nitro caps may still apply. |
| `Unlock Discord experiments` | Client-Only | On | Client-only: Adds Dev Tools to Settings, to try features Discord is still testing. Only on this phone. Based on Experiments by maisy. |
| `Unlock Nitro themes` | Client-Only | On | Client-only: Use Discord's gradient themes in Settings > Appearance without Nitro. Only this phone sees them. |
| `Unlock Spotify free features` | Client-Only | On | Client-only: Bypasses Spotify Premium checks inside Discord and falls back to launching tracks directly in your Spotify app. |
| `Unlock app icons` | Client-Only | On | Client-only: Use any Discord app icon in Settings on this device without Nitro. |
| `Unlock soundboard sounds` | Client-Only | On | Client-only: Unlocks cross-server soundboard buttons & previews with local audio download/send fallback when Nitro is required. |
| `Unread & mentions inbox` | Safe | On | Searchable inbox of all unread channels, mentions, and DMs with 1-tap jump and mark-read. |
| `Use your phone's emojis` | Safe | On | In chat, reactions and the emoji picker, or from an emoji font you import. |
| `Use your phone's font` | Safe | On | Replaces Discord's font everywhere with your phone's or one you import. Android 9 or newer. |
| `User activity notifications` | Safe | On | Shows a notice when chosen friends or users change status, start typing or send a message. Based on UserNotif by cywrx and coder.gg. |
| `User and server reviews` | Safe | On | Read and write reviews on profiles and servers, from the community ReviewDB service (manti.vendicated.dev). |
| `View raw data` | Client-Only | On | Client-only: Hold a message, channel, server, person or role to read its raw data as JSON and copy it. Email and phone number are left out. |
| `Voice call reminder` | Safe | On | Reminds you now and then how long you have been in a voice call. |
| `Voice call sleep timer` | Safe | On | Set a 15-120 minute countdown that automatically disconnects you from voice calls with a 1-minute warning. |
| `Voice call summary` | Safe | On | Shows how long you were in a voice call when you leave it. |
| `Voice channel join & leave alerts` | Safe | On | Shows an in-app toast when someone joins or leaves your current voice call and keeps a recent activity log. |
| `Voice channel options` | Safe | On | Choose the volume, audio output and sounds for voice channels. |
| `Voice channel status editor` | Safe | On | View, edit, or clear Voice Channel Status text from mobile voice panels and channel hold menus. |
| `Voice note speed & background play` | Safe | On | Adds playback speed control (1.0x-2.0x) and background playback for voice messages without affecting videos. |
| `Voice volume boost (up to 400%)` | Safe | On | Raises per-user and stream voice volume sliders above Discord's 200% cap up to 300%, 400%, or 500%. |
