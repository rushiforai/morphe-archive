// patches/src/main/kotlin/app/zaxor/patches/discord/ui/DiscordWaveOProductivityPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 64 Wave O Navigation, Presentation, Composer, Actions & Guards Patches
// 100% Non-Root, Zero Paid-Nitro Bypasses, Zero Account-Risk ToS Exploits, Zero Outgoing Typing Suppression.

package app.zaxor.patches.discord.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CHAT
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CLEAN_UI
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_PRIVACY
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_SYSTEM
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied

// ==================== 1. Navigation, Inbox & Local Organization (9) ====================

@Suppress("unused")
val discordReadAllButtonPatch = patch(
    name = "Read all button",
    description = "Adds a Fabric-safe Read all pill under Direct Messages to acknowledge servers, DMs, or both via ReadStateActionCreators.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.READ_ALL_BUTTON, jsDefaultOn = true) }
}

@Suppress("unused")
val discordJumpToFirstMessagePatch = patch(
    name = "Jump to first message",
    description = "Adds a 1-tap action in channel, thread, and DM headers/menus to jump straight to message ID 0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.JUMP_TO_FIRST_MESSAGE, jsDefaultOn = true) }
}

@Suppress("unused")
val discordPinDmsToTopPatch = patch(
    name = "Pin DMs to top",
    description = "Wraps PrivateChannelSortStore to float locally pinned Direct Messages and Group DMs to the top of your Messages list.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PIN_DMS_TO_TOP, jsDefaultOn = true) }
}

@Suppress("unused")
val discordPinnedFavoriteChannelsPatch = patch(
    name = "Pinned favorite channels",
    description = "Stars favorite text or voice channels into a searchable 1-tap Favorites drawer via NavigationUtils.transitionTo.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PINNED_FAVORITE_CHANNELS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordRecentChannelsSwitcherPatch = patch(
    name = "Recent channels & DMs switcher",
    description = "Maintains a local 20-item MRU ring buffer of visited channels and DMs with 1-tap Jump to Previous Chat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.RECENT_CHANNELS_SWITCHER, jsDefaultOn = true) }
}

@Suppress("unused")
val discordUnreadMentionsInboxPatch = patch(
    name = "Unread & mentions unified inbox",
    description = "Aggregates all channels and DMs with unread messages or mentions locally from ReadStateStore into a unified jump sheet.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.UNREAD_MENTIONS_INBOX, jsDefaultOn = true) }
}

@Suppress("unused")
val discordAccordionServerFoldersPatch = patch(
    name = "Auto-close server folders (Accordion)",
    description = "Automatically collapses previously expanded server folders whenever you open another folder.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.ACCORDION_SERVER_FOLDERS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordEditServersLocallyPatch = patch(
    name = "Edit servers locally",
    description = "Applies local-only custom server names and icons via non-mutating WeakMap facades while keeping server settings untouched.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.EDIT_SERVERS_LOCALLY, jsDefaultOn = false) }
}

@Suppress("unused")
val discordLocalUserNicknamesPatch = patch(
    name = "Local user nicknames",
    description = "Stores offline custom nicknames per user (bounded <=1000 entries) rendered locally in chat without sending anything to Discord.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LOCAL_USER_NICKNAMES, jsDefaultOn = false) }
}

// ==================== 2. Local Chat Presentation & Metadata (10) ====================

@Suppress("unused")
val discordExactMessageTimestampsPatch = patch(
    name = "Exact message timestamps (seconds & edit)",
    description = "Appends exact HH:MM:SS timestamps and precise editedTimestamp formatting on chat rows.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.EXACT_MESSAGE_TIMESTAMPS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordShowStaffTagsPatch = patch(
    name = "Show owner & mod staff tags",
    description = "Resolves Owner, Admin, Manager, and Mod labels locally from GuildStore/GuildRoleStore permissions and renders compact pills.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SHOW_STAFF_TAGS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordShowTimeoutDurationPatch = patch(
    name = "Show timeout duration badges",
    description = "Reads communicationDisabledUntil locally from GuildMemberStore and shows remaining timeout duration next to timed-out users.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SHOW_TIMEOUT_DURATION, jsDefaultOn = true) }
}

@Suppress("unused")
val discordShowDeviceIndicatorsPatch = patch(
    name = "Show device indicators",
    description = "Reads PresenceStore.getClientStatus to display status-colored desktop, mobile, and web indicators beside usernames.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SHOW_DEVICE_INDICATORS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordShowUserPronounsPatch = patch(
    name = "Show pronouns next to names",
    description = "Displays Discord's native profile pronouns field beside usernames directly inside chat rows (100% local by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SHOW_USER_PRONOUNS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordPersonalNoteBadgesPatch = patch(
    name = "Personal note badges in chat",
    description = "Reads your own private Discord notes from NoteStore and shows a compact badge/snippet next to noted users.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PERSONAL_NOTE_BADGES, jsDefaultOn = true) }
}

@Suppress("unused")
val discordUserLocalTimezonesPatch = patch(
    name = "User local timezones",
    description = "Stores per-user UTC/IANA timezones locally with minute-bucketed formatting and shows their current local time beside usernames.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.USER_LOCAL_TIMEZONES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordFullTypingUsernamesPatch = patch(
    name = "Full typing usernames",
    description = "Wraps useTypingText to display exact full usernames and counts instead of 'Several people are typing...'.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FULL_TYPING_USERNAMES, jsDefaultOn = true) }
}

@Suppress("unused")
val discordTypingBarAvatarsPatch = patch(
    name = "Avatars in typing bar",
    description = "Prepends compact overlapping circular user avatars (up to 6 + '+N' badge) to the incoming typing bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.TYPING_BAR_AVATARS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordFixUnknownMentionsPatch = patch(
    name = "Fix unknown mentions (@unknown-user)",
    description = "Detects uncached <@id> mentions with fast indexOf pre-checks and rate-paces single user lookups (400ms, capped cache) to resolve names.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FIX_UNKNOWN_MENTIONS, jsDefaultOn = true) }
}

// ==================== 3. Composer, Gestures & Text Ergonomics (10) ====================

@Suppress("unused")
val discordExpandMessageBarPatch = patch(
    name = "Expandable tall message bar",
    description = "Lifts composer max height cleanly with an expand/collapse toggle while keeping native EditText scrolling responsive.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.EXPAND_MESSAGE_BAR, jsDefaultOn = true) }
}

@Suppress("unused")
val discordLiveCharCounterPatch = patch(
    name = "Live character counter pill",
    description = "Tracks live draft length against 2000/4000 limits and exposes a color-coded non-interactive counter state.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LIVE_CHAR_COUNTER, jsDefaultOn = true) }
}

@Suppress("unused")
val discordDoubleTapGesturesPatch = patch(
    name = "Double-tap message gestures",
    description = "Configures double-tap message gestures (Reply, Edit own, Copy, Quote, Bookmark) while preserving TalkBack accessibility.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.DOUBLE_TAP_GESTURES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordClickableComposerMentionsPatch = patch(
    name = "Tap @mentions in composer",
    description = "Opens the user profile sheet when tapping an @mention or <@id> inside the chat input bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLICKABLE_COMPOSER_MENTIONS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordCustomTextMacrosPatch = patch(
    name = "Custom text macros & replacements",
    description = "Expands /shrug, /tableflip, /unflip, /lenny and user-defined literal word macros (<=100 rules, zero ReDoS) outside code blocks.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_TEXT_MACROS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordQuickTextTransformsPatch = patch(
    name = "Quick text transforms",
    description = "Supports composer transforms (/mock, /spoilchars, /code) safely outside mentions, URLs, and code blocks.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.QUICK_TEXT_TRANSFORMS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordTimestampBuilderSheetPatch = patch(
    name = "Discord timestamp builder sheet",
    description = "Formats and inserts Discord <t:unix:style> (t/T/d/D/f/F/R) timestamps with live preview directly into active drafts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.TIMESTAMP_BUILDER_SHEET, jsDefaultOn = true) }
}

@Suppress("unused")
val discordTranslateIncomingMessagesPatch = patch(
    name = "Translate incoming messages",
    description = "Masks mentions, emojis, links, code, and timestamps before keyless on-demand translation with 8s timeout and bounded local cache.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.TRANSLATE_INCOMING_MESSAGES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordTranslateOutgoingMessagesPatch = patch(
    name = "Translate outgoing messages (/tr)",
    description = "Translates messages prefixed with /tr <lang> before sending while preserving mentions, emojis, links, timestamps, and code.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.TRANSLATE_OUTGOING_MESSAGES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordCustomWaveMessagePatch = patch(
    name = "Custom wave & welcome message",
    description = "Wraps sendGreetMessage to send a customizable welcome template ({name}, {mention}, {server}, {channel}) instead of the default Wave sticker.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CUSTOM_WAVE_MESSAGE, jsDefaultOn = false) }
}

// ==================== 4. Message, Profile, Server & Role Actions (19) ====================

@Suppress("unused")
val discordCopyCodeBlocksPatch = patch(
    name = "Copy code blocks cleanly",
    description = "Linearly extracts fenced code blocks from messages for clean 1-tap clipboard copying without surrounding prose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COPY_CODE_BLOCKS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordCopyMessageEmbedsPatch = patch(
    name = "Copy bot & webhook embeds",
    description = "Extracts embed author, title, description, fields, and URLs cleanly to clipboard from message hold menus.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COPY_MESSAGE_EMBEDS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordSelectiveCopyQuotePatch = patch(
    name = "Selective copy & quote to draft",
    description = "Supports selecting partial text from a message to copy or quote ('> ...') straight into the active channel draft.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SELECTIVE_COPY_QUOTE, jsDefaultOn = true) }
}

@Suppress("unused")
val discordShareMessageQuotePatch = patch(
    name = "Share message as formatted quote",
    description = "Formats messages with author and timestamp and invokes Android's native Share sheet cleanly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SHARE_MESSAGE_QUOTE, jsDefaultOn = true) }
}

@Suppress("unused")
val discordMessageLinksListPatch = patch(
    name = "Message links extractor sheet",
    description = "Extracts every URL from message text, embeds, and attachments into a deduplicated 1-tap open/copy list.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MESSAGE_LINKS_LIST, jsDefaultOn = true) }
}

@Suppress("unused")
val discordSearchMessageWebPatch = patch(
    name = "Search message on web",
    description = "Builds safe encoded search URLs for Google, DuckDuckGo, Wikipedia, or YouTube directly from message hold menus.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SEARCH_MESSAGE_WEB, jsDefaultOn = false) }
}

@Suppress("unused")
val discordPreviewMessageLinksPatch = patch(
    name = "Preview Discord message links",
    description = "Parses discord.com/channels/<g>/<c>/<m> links to preview cached message content or jump straight to the target message.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PREVIEW_MESSAGE_LINKS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordInviteLinkInspectorPatch = patch(
    name = "Invite link inspector",
    description = "Inspects discord.gg invite codes via Discord's standard read-only invite metadata endpoint before joining a server.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.INVITE_LINK_INSPECTOR, jsDefaultOn = true) }
}

@Suppress("unused")
val discordHideSingleMessageLocalPatch = patch(
    name = "Hide individual message locally",
    description = "Filters locally hidden message IDs out of createChannelStream without deleting anything on Discord (with 1-tap unhide).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_SINGLE_MESSAGE_LOCAL, jsDefaultOn = false) }
}

@Suppress("unused")
val discordEditMessageLocalPatch = patch(
    name = "Edit message text locally",
    description = "Supports strictly on-device in-memory message annotations and overrides (never transmitted to Discord; reversible anytime).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.EDIT_MESSAGE_LOCAL, jsDefaultOn = false) }
}

@Suppress("unused")
val discordMessageRemindersPatch = patch(
    name = "Message reminders (Remind me later)",
    description = "Schedules local persistent message reminders (1h / 8h / Tomorrow / 1 week / custom) with due alerts and jump-back links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MESSAGE_REMINDERS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordOfflineChatExporterPatch = patch(
    name = "Offline cached chat exporter",
    description = "Exports already-loaded MessageStore messages offline to HTML, TXT, or JSON (strictly cached-only; zero REST history scraping).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.OFFLINE_CHAT_EXPORTER, jsDefaultOn = true) }
}

@Suppress("unused")
val discordCopyProfileBiosPatch = patch(
    name = "Copy profile bios (selectable)",
    description = "Sets selectable=true on UserProfileBio text elements so users can highlight and copy any portion of a bio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COPY_PROFILE_BIOS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordCopyProfileDetailsPatch = patch(
    name = "Copy profile info & connections",
    description = "Formats username, display name, bio, pronouns, banner URL, status, connections, user ID, and creation date for 1-tap copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COPY_PROFILE_DETAILS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordMutualGroupDmsPatch = patch(
    name = "Mutual group DMs on profiles",
    description = "Filters local ChannelStore private channels (type 3) to list shared Group DMs on user profiles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MUTUAL_GROUP_DMS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordPermissionsViewerPatch = patch(
    name = "Permissions viewer",
    description = "Decodes Discord PermissionStore bitmasks into readable Granted and Denied permission lists with 1-tap copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PERMISSIONS_VIEWER, jsDefaultOn = true) }
}

@Suppress("unused")
val discordRoleInfoMembersPatch = patch(
    name = "Role info, copy & cached members",
    description = "Inspects role hex colors, IDs, mentions, and locally cached members in GuildMemberStore plus 1-tap Copy Roles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.ROLE_INFO_MEMBERS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordServerInfoMemberCountPatch = patch(
    name = "Server info & member count sheet",
    description = "Reads GuildMemberCountStore and GuildStore locally to display online/total counts, creation date, boosts, features, and cached friends.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SERVER_INFO_MEMBER_COUNT, jsDefaultOn = true) }
}

@Suppress("unused")
val discordViewRawJsonDataPatch = patch(
    name = "View raw JSON data (PII-redacted)",
    description = "Inspects raw message, channel, server, profile, and role JSON locally with email, phone, and token fields redacted by default.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VIEW_RAW_JSON_DATA, jsDefaultOn = false) }
}

// ==================== 5. Alerts, Privacy Guards & Utilities (16) ====================

@Suppress("unused")
val discordKeywordHighlightAlertsPatch = patch(
    name = "Local keyword highlights & alerts",
    description = "Escaped literal word-boundary keyword matcher (<=40 keywords, zero ReDoS) highlighting rows and firing local toast alerts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.KEYWORD_HIGHLIGHT_ALERTS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordUserActivityNotifsPatch = patch(
    name = "User activity watchlist alerts",
    description = "100% passive local Flux subscriber firing toasts when watched friends come online, start typing, or post (zero extra API calls).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.USER_ACTIVITY_NOTIFS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordRemovedConnectionAlertsPatch = patch(
    name = "Alert when removed (friend/server)",
    description = "Passively diffs local RelationshipStore and GuildStore snapshots (ignoring self-initiated removals) to alert when removed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.REMOVED_CONNECTION_ALERTS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordSafeScreenshotsRedactorPatch = patch(
    name = "Safe screenshots redactor",
    description = "Anonymizes visible usernames (User 1, User 2), strips avatars, and redacts tokens, payment cards, emails, phones, and IPs locally.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SAFE_SCREENSHOTS_REDACTOR, jsDefaultOn = false) }
}

@Suppress("unused")
val discordConfirmLeaveGroupDmPatch = patch(
    name = "Confirm leaving group DMs",
    description = "Intercepts ChannelActionCreators.closePrivateChannel on Group DMs (type 3) to confirm with group name and member count.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CONFIRM_LEAVE_GROUP_DM, jsDefaultOn = true) }
}

@Suppress("unused")
val discordUnfriendRequestGuardPatch = patch(
    name = "Unfriend & friend request guard",
    description = "Wraps UserProfileAlertUtils.confirmRemoveFriend and confirmCancelFriendRequest for strict confirmation safety.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.UNFRIEND_REQUEST_GUARD, jsDefaultOn = true) }
}

@Suppress("unused")
val discordPiiSendGuardRailPatch = patch(
    name = "PII & payment check before sending",
    description = "Checks outgoing messages for Luhn-validated payment cards, emails, and phone numbers before submission and preserves draft on guard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PII_SEND_GUARD_RAIL, jsDefaultOn = true) }
}

@Suppress("unused")
val discordLongMessageGuardPatch = patch(
    name = "Long message wall guard",
    description = "Guards accidental walls of text over 1200 characters before sending (confirm on second tap within 4s).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LONG_MESSAGE_GUARD, jsDefaultOn = false) }
}

@Suppress("unused")
val discordAutoSpoilerUploadsPatch = patch(
    name = "Auto-spoiler media uploads",
    description = "Wraps UploadUtils.getAttachmentPayload and CloudUploaderUtils.getUploadPayload to set is_spoiler=true and SPOILER_ prefix.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.AUTO_SPOILER_UPLOADS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordSkipBlockIgnoreConfirmPatch = patch(
    name = "Skip block & ignore confirmation",
    description = "Streamlines BlockConfirmationActionSheet and IgnoreConfirmationActionSheet for rapid anti-spam/harassment blocking.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SKIP_BLOCK_IGNORE_CONFIRM, jsDefaultOn = false) }
}

@Suppress("unused")
val discordAlwaysTrustLinksFilesPatch = patch(
    name = "Always trust links & files (opt-in)",
    description = "Power-user opt-in wrapping MaskedLinkStore.isTrustedDomain and SuspiciousDownloadUtils while keeping Discord's malicious-domain blocklist.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.ALWAYS_TRUST_LINKS_FILES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordEnhancedDevModePatch = patch(
    name = "Enhanced developer mode",
    description = "Keeps native UserSettings.DeveloperMode active and adds quick Copy Mention (<@id>) and Copy Link + ID utilities.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.ENHANCED_DEV_MODE, jsDefaultOn = false) }
}

@Suppress("unused")
val discordModPauseInvitesPatch = patch(
    name = "Mod raid protection: pause invites",
    description = "Shown only when PermissionStore grants MANAGE_GUILD: toggles server invite pause via Discord's standard incident API.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MOD_PAUSE_INVITES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordLocalActivityTrackersPatch = patch(
    name = "Passive local last-seen & Go-Live",
    description = "100% passive local memory of contact activity observed in live Flux events plus local Go-Live session duration tracking.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LOCAL_ACTIVITY_TRACKERS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordDirectFriendInvitesPatch = patch(
    name = "Direct friend invite links manager",
    description = "Wraps Discord's official /users/@me/invites and revokeAllFriendInvites endpoints for 1-tap friend invite link management.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.DIRECT_FRIEND_INVITES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordLocalMilestonesSocialPatch = patch(
    name = "Local milestones & friendly actions",
    description = "Tracks client-side personal milestone trophies (messages, reactions, call hours) and provides pure-text friendly quick templates.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LOCAL_MILESTONES_SOCIAL, jsDefaultOn = false) }
}

@Suppress("unused")
val discordMuteKeywordsLongMessagesPatch = patch(
    name = "Mute keywords & long messages",
    description = "Hides or collapses incoming messages matching ReDoS-safe keyword rules or exceeding character/line caps without mutating raw MessageRecords, with 1-tap reveal (GPL-3.0 upstream credit: fyfixCOM/fifix).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MUTE_KEYWORDS_LONG_MESSAGES, jsDefaultOn = false) }
}
