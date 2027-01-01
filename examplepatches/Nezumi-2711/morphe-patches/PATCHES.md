# Patches

> Generated from `patches-list.json` — **v2.2.0-dev.4** (`dev`) · **77 patches** across **1 app** · back to [README](README.md)

---

## Zalo (com.zing.zalo)

**Supported versions:** `26.12.01`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Uses true-black backgrounds in Zalo's dark mode, with slightly lifted popups, sheets and chat bubbles. |
| **Auto skin smoothing in video calls** | Turns on Zalo's skin smoothing automatically when a 1-1 video call starts. |
| **Backup frequency** | Adds auto-backup intervals of 1, 2, 6 or 12 hours for chat and media backups. |
| **Block background trackers** | Blocks the location, CPU, memory, phone call and backup reports Zalo makes in the background, with a switch in Nezumi's Settings. |
| **Block telemetry** | Adds a setting to stop Zalo's usage tracking and Crashlytics crash reports, on by default, and another to block ad requests, log uploads and quality reports, off by default. Always removes the two advertising ID permissions. |
| **Bug log** | Adds a local log of errors, crashes and ANRs, named by patch, that can be exported and shared with the developer. |
| **Bypass conversation protection** | Allows screenshots, screen recording, forwarding, copying and saving media in protected conversations. |
| **Call recording** | Adds a record button to 1-1 and group calls, with optional auto-recording of voice and video calls and auto-sending of 1-1 recordings. Each chat's info lists its recordings, and a call's message has a play button for them. |
| **Chat File Keeper** | Experimental. Backs up chat media and files, encrypted, to your own S3 server and shows them again after Zalo deletes them. Requires S3 setup. |
| **Chat heads instead of Android bubbles** | Uses Zalo's overlay chat heads instead of native Android bubbles on Android 11 and newer. Nezumi's Settings has a switch for a smaller, rounded chat window. |
| **Clone package** | Installs an ARM64 Zalo clone alongside the original with a custom package and app name. Separate accounts are required.<br><sub>Options: Clone package name, Clone app name</sub> |
| **Collapse chat header buttons** | Hides chat toolbar buttons behind a ⋮ button to show more of the conversation name. |
| **Collapse composer buttons** | Adds a setting that folds the buttons right of the message box behind an arrow. |
| **Confirm before calling** | Asks for confirmation before starting a voice, video or group call, so a mis-tap does not ring anyone. |
| **Conversation labels** | Unlocks Zalo's conversation labels, synced with Zalo Web/PC, and adds a glass tab bar to filter Messages by label, unread, personal or groups. |
| **Conversation notes** | Adds a private note to every chat, with formatting, from a Private note row in chat info or a header button that shows when the chat has a note. |
| **Custom accent color** | Changes Zalo's accent color and light header gradient, with text contrast picked automatically. Android 11+, applied after restarting Zalo. |
| **Custom app icon and name** | Adds switchable launcher icon presets, including your own icon, and an optional alternate app name. The splash screen and notifications follow it.<br><sub>Options: Custom icon: foreground, Custom icon: monochrome, Custom icon: notification, +3 more</sub> |
| **Custom auto replies** | Experimental. Create, edit and switch on any number of auto replies on a personal account, each with its own text, receivers and hours. Replies are sent by this phone, only while it is online and Zalo is running in the background. Zalo may treat frequent automatic messages as spam. |
| **Custom font** | Changes the font of Zalo's text, chat messages, info card, options and contacts. |
| **Custom gallery picker** | Lets the chat picker's gallery button open any installed gallery or file app instead of Google Photos. Long-press the button to change the app.<br><sub>Options: Default gallery app</sub> |
| **Custom reactions** | React with any emoji or short text, no subscription needed. Double-tap a message to send your default reaction. |
| **Custom sounds** | Sets custom notification and incoming-call sounds. |
| **Customize navigation tabs** | Hides and reorders the tabs of Zalo's main navigation bar. The first tab opens when Zalo starts. |
| **Delete all media** | Adds a Delete all item to each Media Store tab in chat info that deletes every photo, video, link, file or voice message in it after a confirmation. |
| **Export chat history** | Adds an Export chat row to chat info that saves the messages and photos on this device as a ZIP with a chat-style HTML page. |
| **Fix video call volume** | Fixes very low incoming voice volume on speaker in video calls. Only enable it if your video calls are too quiet. |
| **Group notifications by conversation** | Shows every chat as its own notification instead of one shared "Zalo" bundle. Can be switched off in Nezumi Settings. |
| **Hide Business Box in Messages** | Hides the Business Box row in Messages. |
| **Hide Me tab promotions** | Hides the zBusiness, zCloud and zStyle promotion rows of the Me tab, each with its own switch in Nezumi's Settings. The zCloud switch also hides its red dot and reminder; the zStyle switch also hides its buttons and the music suggestions on the profile page. |
| **Hide Media Box in Messages** | Hides the Media Box row in Messages. |
| **Hide OA accounts in Messages** | Hides OA accounts in Messages and/or mutes their notifications. |
| **Hide Zalo Video ads** | Stops Zalo Video from loading sponsored videos and overlay, comment and outstream ads. |
| **Hide Zalo Video in feed** | Hides the Zalo Video tray shown between posts in the Newsfeed. |
| **Hide ads in Messages** | Hides Z Instant Ads rows in Zalo's Messages page. |
| **Hide chat tips** | Hides promotional chat tooltips, the suggestion to send photos in HD and the suggestions to remove friends, with a switch in Nezumi's Settings. |
| **Hide delivery receipts** | Stops sending delivery receipts for received messages. |
| **Hide feed ads** | Removes sponsored and advertising items from Zalo's user feed. |
| **Hide friend suggestions in Messages** | Hides friend suggestions in the Messages tab list, with a switch in Nezumi's Settings. Suggestions elsewhere stay. |
| **Hide keyboard on scroll** | Hides the keyboard when a chat is dragged towards older messages, with a switch in Nezumi's Settings. |
| **Hide rating prompts** | Hides Zalo's app review popup and the rating screen after a call, with a switch in Nezumi's Settings. |
| **Hide read receipts** | Stops sending read receipts while keeping delivery receipts, and adds a Mark as read button to the chat toolbar to send one on demand. |
| **Hide search promotions** | Hides Official Account ads and trends on the search screen and stops Zalo from adding Game Center and Zalo Video shortcuts, with a switch in Nezumi's Settings. Existing shortcuts stay. |
| **Hide tab red dots** | Hides the "N" label of every main tab and the red dot of the Discovery tab, with a switch in Nezumi's Settings. Unread counts and the dots of other tabs stay. |
| **Hide text typing** | Hides your typing indicator in direct and group chats. |
| **Hide update prompts** | Hides Zalo's new version notification and red dots, and stops it from installing a Google Play update at startup. Updating from Zalo's About page still works. |
| **High quality voice messages** | Adds a setting to record voice messages at 44.1 kHz and 128 kbps. Off by default. |
| **Improve camera capture quality** | Fixes overexposed or blurry photos from Zalo's in-app camera by taking real full-resolution photos and prioritising quality over shutter speed. |
| **Install APK files from chats** | Opens Android's installer when you tap an APK file in a chat, instead of asking to save the file first. Adds the permission to request app installs. |
| **Keep recalled messages** | Keeps received messages and locally available photos after the sender recalls them, and shows them faded. |
| **Liquid glass navigation bar** | Turns the main-screen tab bar into a floating glass pill that content scrolls behind. |
| **Lock chats** | Locks individual chats behind your fingerprint or screen lock, with a Lock chat row in chat info. Locked chats stay open until you leave Zalo. |
| **Mark as read from notifications** | Adds Mark as read to chat, reaction and missed call notifications, and Mark all as read when several conversations have notifications. |
| **Message input lines** | Changes how many lines the chat message input shows before scrolling. |
| **Modern UI** | Reskins the main and chat screens: flat header, floating chat header with a menu, floating chat composer, folding search bar, rounded joined bubbles and tighter spacing. The quick-react heart is hidden; double-tap a text message to react. Each part can be turned off. |
| **Mute @All notifications** | Blocks @All and forced notifications in muted group chats, configurable per group in the group options. |
| **Native signature fix** | Allows Zalo 26.12.01 ARM64 to start after patching and re-signing. ARMv7 is not supported. |
| **Notification keyword filter** | Hides notifications that contain one of your keywords, set in Nezumi Settings. Messages that mention you are still notified. |
| **Open documents in app** | Opens PDF, text and HTML files from chats in a built-in viewer instead of another app. |
| **Open links in external browser** | Applies Zalo's "Open in web browser" link setting to all links, including video cards, feed, My Cloud and QR links. That setting must be selected. |
| **Passcode relock grace** | Adds 5, 10 and 30 minute passcode lock timeouts, plus an option to lock only when Zalo closes or the screen turns off. |
| **Read-only chats** | Adds a switch to a chat's options that replaces its message box with a read-only line and an unlock button. |
| **Remove photo metadata** | Removes location, device, time and motion photo video from photos before Zalo sends them. The image itself is not changed. Photos sent as files are left alone. |
| **Replace Google services via microG** | Uses microG for Google Drive photo backup, without asking for Contacts. Requires microG 7 or newer. |
| **Retry expired media** | Adds a setting to try Zalo's server for photos, videos, voice messages and files that Zalo hides because of their age. Files the server has deleted cannot be recovered; to keep media long term, use Chat File Keeper. |
| **Rich text formatting** | Adds a formatting toolbar to the message composer for bold, italic, underline, size, color and lists, shown in the Zalo app and Zalo Web. |
| **Save media** | Adds Save to Gallery for avatars, profile covers, Stories, Zalo Video, and feed and post photos and videos. |
| **Schedule messages** | Sends text, files, photos and videos at a chosen time, once or repeating, also with Zalo closed. Text and files are in the composer's more menu; for photos and videos, hold the Send button. The phone must be on and online. |
| **Send long text as file** | Sends a long text typed in a 1-1 or group chat as a .txt file instead of splitting it into many messages, and raises the input limit to 100000 characters. |
| **Send photos in original quality** | Unlocks Zalo's original-photo quality option and selects it by default, keeping the normal quality picker. |
| **Send videos in high quality** | Adds a setting to send chat videos at up to 1080p, 8 Mbps and 60 fps. Longer videos get a lower bitrate to stay within Zalo's size limit. Off by default. |
| **Share sheet pinned chats** | Adds your pinned chats to the top of the share and forward sheet, plus a Pin to share sheet switch in chat info. |
| **Show calls in Live Updates** | Shows calls and missed calls as a chip in the status bar on Android 16 and later, where the device supports Live Updates. Can be switched off in Nezumi Settings. |
| **Translate messages with Google** | Adds a setting to translate messages with Google's free service instead of Zalo's, into any of 22 languages, a switch in each chat's options to translate its new messages automatically, and the chat's own language in its more menu. Translated messages are sent to Google. The service is unofficial and may block frequent use for a while. Off by default. |
| **Unlimited quick messages** | Removes the client-side limit on the number of quick messages. |
| **View online status privately** | Hides your activity status and shows the other person's confirmed online status in the chat header when available. |
| **View stories anonymously** | Stops telling Zalo which Stories you have seen, so you do not appear in the viewer list. They still show as seen on this phone. Reacting or replying to a Story still reveals you. |

---
