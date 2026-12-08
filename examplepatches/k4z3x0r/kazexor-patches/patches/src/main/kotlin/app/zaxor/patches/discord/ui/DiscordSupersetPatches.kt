// patches/src/main/kotlin/app/zaxor/patches/discord/ui/DiscordSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 26 Wave M Policy-Clean Superset Patches for Discord X0R
// 100% Non-Root, Zero Paid-Nitro Bypasses, Zero Account-Risk ToS Exploits.

package app.zaxor.patches.discord.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CHAT
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CLEAN_UI
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_PRIVACY
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied

// ==================== 1. Privacy & Safety (+5) ====================

@Suppress("unused")
val discordInviteGuardPatch = patch(
    name = "Invite link send guard",
    description = "Guards accidental sends containing discord.gg or discord.com/invite links outside code blocks (confirm on second tap within 4s).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.INVITE_GUARD, jsDefaultOn = true) }
}

@Suppress("unused")
val discordMentionGuardPatch = patch(
    name = "Mass mention & role ping guard",
    description = "Guards accidental @everyone, @here, or role pings outside code blocks (confirm on second tap within 4s).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MENTION_GUARD, jsDefaultOn = true) }
}

@Suppress("unused")
val discordDuplicateSendGuardPatch = patch(
    name = "Duplicate message send guard",
    description = "Prevents accidental double-tap re-sends of identical message text to the same channel within 4 seconds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.DUPLICATE_SEND_GUARD, jsDefaultOn = true) }
}

@Suppress("unused")
val discordCapsLockGuardPatch = patch(
    name = "Accidental ALL-CAPS normalizer",
    description = "Normalizes accidental ALL-CAPS paragraphs (>=12 letters, >=85% uppercase) outside code blocks and URLs into sentence case before send.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CAPS_LOCK_GUARD, jsDefaultOn = false) }
}

@Suppress("unused")
val discordCleanCopiedLinksPatch = patch(
    name = "Strip trackers from copied links",
    description = "Removes utm_*, fbclid, gclid, si, and igsh tracking parameters whenever copying links to the clipboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLEAN_COPIED_LINKS, jsDefaultOn = true) }
}

// ==================== 2. Clean UI & Reading (+6) ====================

@Suppress("unused")
val discordReduceChatAnimationsPatch = patch(
    name = "Reduce chat & sticker motion",
    description = "Enables reduced-motion hints in Discord UI stores to calm heavy chat shimmer animations and save battery.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.REDUCE_CHAT_ANIMATIONS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordFreezeAnimatedStickersPatch = patch(
    name = "Freeze animated stickers in chat",
    description = "Renders animated stickers as static first frames inside chat timelines to reduce visual clutter and GPU usage.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FREEZE_ANIMATED_STICKERS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordSuppressLinkEmbedsPatch = patch(
    name = "Suppress link previews on send",
    description = "Wraps bare outgoing URLs outside code blocks in <url> so Discord omits large link preview cards.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SUPPRESS_LINK_EMBEDS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordHideServerOnboardingPatch = patch(
    name = "Hide server onboarding checklists",
    description = "Hides repetitive server onboarding checklist prompts at the top of guild channel lists.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_SERVER_ONBOARDING, jsDefaultOn = true) }
}

@Suppress("unused")
val discordSkipPinConfirmationPatch = patch(
    name = "Skip pin & unpin confirmation",
    description = "Skips the repetitive confirmation popup when pinning or unpinning chat messages.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SKIP_PIN_CONFIRMATION, jsDefaultOn = false) }
}

@Suppress("unused")
val discordHideTypingClutterPatch = patch(
    name = "Hide incoming typing indicator bar",
    description = "Hides the incoming 'is typing...' bar at the bottom of busy channels (pure client-side UI cleanup; does not alter outgoing events).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_TYPING_CLUTTER, jsDefaultOn = false) }
}

// ==================== 3. Chat Composer & Productivity (+9) ====================

@Suppress("unused")
val discordCapitalizeFirstLetterPatch = patch(
    name = "Capitalize sentence start on send",
    description = "Auto-capitalizes the leading letter of outgoing prose messages (skips slash commands, URLs, mentions, and code).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CAPITALIZE_FIRST_LETTER, jsDefaultOn = false) }
}

@Suppress("unused")
val discordEmoticonsToEmojiPatch = patch(
    name = "Convert text emoticons to shortcodes",
    description = "Converts standalone ASCII emoticons such as :), :(, :D, ;), :P, and <3 outside code and URLs into Discord emoji shortcodes.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.EMOTICONS_TO_EMOJI, jsDefaultOn = false) }
}

@Suppress("unused")
val discordTidyOutgoingTextPatch = patch(
    name = "Tidy extra spaces & blank lines",
    description = "Trims trailing whitespace per line and collapses 3+ consecutive blank lines outside fenced code blocks before send.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.TIDY_OUTGOING_TEXT, jsDefaultOn = true) }
}

@Suppress("unused")
val discordClampRepeatedCharsPatch = patch(
    name = "Clamp accidental repeated characters",
    description = "Clamps accidental runs of more than 5 identical ASCII letters outside URLs and code blocks down to 5.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLAMP_REPEATED_CHARS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordDiceAndCoinShortcutsPatch = patch(
    name = "Local @roll & @flip shortcuts",
    description = "Expands @flip and @roll / @roll NdM locally on-device into formatted dice and coin toss results.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.DICE_AND_COIN_SHORTCUTS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordSpoilerWrapShortcutPatch = patch(
    name = "Quick spoiler shortcut (!!text!!)",
    description = "Converts quick !!secret!! shorthand outside code blocks into native Discord ||secret|| spoiler tags.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SPOILER_WRAP_SHORTCUT, jsDefaultOn = true) }
}

@Suppress("unused")
val discordQuickReplySnippetsPatch = patch(
    name = "Quick reply text snippets",
    description = "Expands standalone ;brb, ;omw, ;ty, ;afk, ;gtg, and ;lgtm macros outside code blocks into full replies before send.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.QUICK_REPLY_SNIPPETS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordSilentMessagesDefaultPatch = patch(
    name = "Send messages silently (@silent)",
    description = "Prepends Discord's official @silent prefix to outgoing messages so recipients are not pinged with notification sounds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SILENT_MESSAGES_DEFAULT, jsDefaultOn = false) }
}

@Suppress("unused")
val discordCopyWithMetadataPatch = patch(
    name = "Copy message with author & time",
    description = "Formats copied message payloads as [YYYY-MM-DD HH:mm] Author: content for clean notes and quotes.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COPY_WITH_METADATA, jsDefaultOn = false) }
}

// ==================== 4. Voice, Media & QoL (+6) ====================

@Suppress("unused")
val discordAutoMuteNewServersPatch = patch(
    name = "Auto-mute newly joined servers",
    description = "Automatically mutes notifications and suppresses @everyone on newly joined servers after startup.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.AUTO_MUTE_NEW_SERVERS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordLeaveEmptyVoicePatch = patch(
    name = "Auto-leave empty voice calls",
    description = "Automatically disconnects from a voice channel after a 90-second grace window when everyone else leaves.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LEAVE_EMPTY_VOICE, jsDefaultOn = false) }
}

@Suppress("unused")
val discordLeaveWhenDeafenedPatch = patch(
    name = "Auto-leave voice after long deafen",
    description = "Automatically disconnects from voice if you remain self-deafened for 15 continuous minutes to save battery.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LEAVE_WHEN_DEAFENED, jsDefaultOn = false) }
}

@Suppress("unused")
val discordQuietCallNotificationsPatch = patch(
    name = "Quiet notification banners in calls",
    description = "Suppresses distracting in-app notification popups while you are actively connected to a voice channel.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.QUIET_CALL_NOTIFICATIONS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordOpenSpotifyInAppPatch = patch(
    name = "Open Spotify links directly in app",
    description = "Converts tapped open.spotify.com track, album, playlist, and artist links into native spotify: URIs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.OPEN_SPOTIFY_IN_APP, jsDefaultOn = true) }
}

@Suppress("unused")
val discordPastelRoleColorsPatch = patch(
    name = "Soften harsh dark role colors",
    description = "Gently lifts low-contrast dark role colors toward legible pastel tones on OLED dark backgrounds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PASTEL_ROLE_COLORS, jsDefaultOn = false) }
}
