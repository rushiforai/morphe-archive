# Bettercord → ChapChap Feature Port Map

Reference: [Kevz-ozz/Bettercord-Patches `dev`](https://github.com/Kevz-ozz/Bettercord-Patches/tree/dev) (188 patches for Discord Android `357.17`, v0.0.13). Discord-only systems (servers/channels, Nitro, Quests, HypeSquad, voice channels, Spotify, Snowflakes, Discord links/embeds, platform spoofing) have no Snapchat analog and were not ported.

## Already present in ChapChap (BC/CC batch, verified by self-tests and live runs)

| Bettercord feature(s) | ChapChap implementation |
|---|---|
| Keep deleted messages, edit history, message highlights | BC01/BC02 inline Deleted Chats & Snaps presentation + highlight editor |
| Persistent drafts, live character counter, expand message bar, quick reply snippets, macros/timestamps, text transforms, translation | BC15–BC23 `EditTextOverride`, `DraftTranslator`, `DraftAssistant` |
| Local message bookmarks, reminders, select/copy/quote, code blocks, message tools sheet | BC03–BC12 `MessageTools`, `MessageReminders`, `MessageVault` |
| Keyword highlights, spoiler & spam word filter | BC06/BC07 `MessageTools` + `Hooks.filterStackText` |
| Recent DMs switcher, unread & mentions inbox, local friend nicknames, friend notes, local timezones, compact profile card, groups in common | BC29–BC35 `RecentChatSwitcher`, `ChatFeedIndex`, `FriendExtras`, `FriendNotesDialog` |
| Pin DMs, pinned favourites, confirmations/guards | `pin_conversations`, `bc_fav_conversations`, `ReactionGuard`, `StickerGuard`, `CallGuard`, `FriendActionGuard`, `GroupLeaveGuard` |
| Scheduled quiet hours | BC61 `QuietHours` (local reminder notifications) |
| Built-in image editor, attachment compression, private upload names, full-quality choice, camera presets | BC25/BC44–BC52/CC05 `PhotoSnapActivity`, `ImageEditor`, `AttachmentTools`, `CameraPresets` |
| Save media/avatars/wallpapers, favourite media, duplicate review, audio mini player | BC43/BC51/CC06 `MediaVault`, `VaultTools`, `VaultBrowserDialog`, `ProfilePictureDownloader`, `ChatWallpaperSaver` |
| Clean tracking links, destination labels, link previews | `LinkTools`, `UpsellHider`, BC49/BC50 |
| Jump to first message, wide/landscape chat | BC13 `ChatJump`, BC64 `WideChat` |
| Material You, AMOLED, custom JSON theme, icon packs, UI font | `theme_mode`, `app_theme`, `material_you`, `custom_theme`, `IconPacks`, `font_choice` (panel-scoped) |
| Account switcher, local backup/restore | `AccountSwitcher`, `AccountSwitcherBackup` (manual vault, no token/password automation) |
| Auto-read/open/reply/delete, scheduled native sender, Auto Snap, Auto Spotlight | `NativeSender`, `AutoSnap*`, `AutoSpotlight*` | Auto Spotlight alarm hands off to `AutoSpotlightService` (specialUse foreground service + wake lock + silent ongoing notification), arms the next 2–3 min slot before and after the run, and uses a hidden lock-screen alias with overlay/exact-alarm/battery prompts; verified posting from screen-off Doze. |
| Remove Anything, hide ads/upsells/AI/chips/tabs | `RemoveAnythingCatalog`, 244 `HiderRules`, `UpsellHider` |
| Ghost typing/receipts/presence, screen shield, analytics block | `Privacy controls`, `Disable ads` Blizzard short-circuit, `Disable SSL pinning` |
| Crash-loop safety / performance / troubleshooting ideas | New in this pass (below) |

## Added in this pass (Bettercord-inspired, Snapchat-native)

| Feature | Where | Notes |
|---|---|---|
| **Chat transcript export (TXT)** | `tools/ChatExporter.java`, Tools & Jump | Exports local MessageVault rows grouped by conversation to `ChatExports/chapchap-transcript-*.txt`; tested live (376 KB file, no network). |
| **Troubleshooting report** | `ModPanel.showTroubleshootingReport`, About/Tools/Jump | Dynamic Snapchat version/versionCode, hook flags, manifest patch-default count, safe-mode timestamp, memory report; Copy button. |
| **Panel wallpaper** (6 gradients) | `panel_wallpaper` feature patch, `BC.card/cardAlt` translucency | Aurora/Midnight/Ember/Ocean/Sunset; opt-in; disabled by performance mode. |
| **Custom in-app branding** | `bc_inapp_branding`, `bc_hub_title`, `bc_hub_subtitle` | Hub title/subtitle editor with Save/Reset; default `ChapChap` / `SnapTweaks 3.36.0`. |
| **Performance mode** | `performance_mode` feature patch | Skips panel blur, slide animations and wallpaper; solid cards; suppresses toggle bounce. |
| **Crash-loop safe mode** | `tools/SafeMode.java`, `ModOverlay.ensureInit` | Three starts inside 45 s without a healthy 15 s run automatically enable Pause all; hub shows recovery banner; Resume clears pause. |
| **Welcome onboarding card** | `ModPanel.renderHub`, `bc_hub_welcome_seen` | First-run Bettercord-style intro with Explore patches / Dismiss; re-openable via Tools. |
| **Expanded Quick Jump** | `ModPanel.showQuickJump` | Adds Extensions & Styling, Tools, Troubleshooting report, Export transcript, Panel wallpaper, Performance mode, Custom branding. |
| **New presets** | `PresetStore` | Performance, Ghost Privacy, AMOLED Aurora join the 9 existing built-ins (12 total). |
| **Raw data inspector** (batch 2) | `raw_data_inspector` patch, `ModPanel.showRawDataInspector` | Copyable redacted JSON: panel/Snapchat version, active counts, 45 manifest defaults, manifest opt metadata and last 5 vault rows (text preview capped at 80 chars); stays local. |
| **HTML chat transcript export** (batch 2) | `html_transcript_export` patch, `ChatExporter.exportHtml` | Offline styled HTML transcript with `.conv`/`.msg`/`.deleted` classes alongside existing TXT export; live 736 KB export with valid doctype. |
| **Link shortener** (batch 2) | `link_shortener` patch, `LinkShortener.java` | Opt-in is.gd/TinyURL tool with explicit confirmation dialog before the URL leaves the device; live shortened `example.com` → `https://is.gd/jGamH3`. |
| **Reverse image search** (batch 2) | `reverse_image_search` patch, `ReverseImageSearch.java` | Opt-in image URL dialog → Google Lens, TinEye, SauceNAO or Yandex in browser; live TinEye launch logged and verified. |
| **App language (English / Türkçe) patch option** (batch 3) | `panel_language` choice patch option, `Loc.java`, generated `TrStrings.java`, `SnapStrings.java`, `ModOverlay.syncAppLocale` | Full-app language switching as a selectable Morphe option (`app_language` meta `0`/`1`/label). Android 13+ calls framework `LocaleManager.setApplicationLocales` so Snapchat re-renders its entire native UI with bundled official `split_config.tr` resources (and returns to English on `en`); only active when the patch option or saved in-app choice exists, otherwise Snapchat keeps its system language. ChapChap UI uses the 4,267-entry EN→TR table + official label fallbacks, bilingual chat-sheet detection and localized HiderRules matching. |

## Still missing / not applicable

- Discord-only patches (Nitro/Quest/badge/heartbeat, server/channel menus, voice channel controls, Rich Presence, Hypesquad, Spotify, Snowflakes, external embed proxies, Tap mentions/Discord links) are intentionally excluded.
- Real friend-removal/activity alerts require native network hooks not present; not listed.
- App-wide font/icon replacement beyond ChapChap UI would need additional Snapchat view hooks; current implementation is panel-scoped and documented.
- Reaction/sticker/friend/group guards are self-tested state machines; native confirmation interception is only partially wired.
- Bettercord's telemetry/crash-reporting/install-attribution blockers are Discord SDK targets; Snapchat equivalents need 14.37 dex verification before shipping (only Blizzard analytics blocking is currently wired).
