// patches/src/main/kotlin/app/zaxor/patches/discord/ui/DiscordCleanUiAndChatPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 19 Clean UI (9) & Chat Productivity (10) Patches

package app.zaxor.patches.discord.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CHAT
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CLEAN_UI
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied

// ==================== Clean UI & Anti-Upsell (9) ====================

@Suppress("unused")
val discordHideNitroUpsellsPatch = patch(
    name = "Hide Nitro upsells & Shop clutter",
    description = "Hides Nitro upsell banners, Shop nags, and decorative purchase prompts (pure UI cleanup; zero paid entitlement spoofing).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_NITRO_UPSELLS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordHideGiftButtonPatch = patch(
    name = "Hide Gift Nitro button",
    description = "Hides the Nitro gift box button beside the chat composer input via dynamic Hermes runtime hook.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_GIFT_BUTTON, jsDefaultOn = true) }
}

@Suppress("unused")
val discordHideQuestBannerPatch = patch(
    name = "Hide Quest promo banner",
    description = "Hides the QUEST_BAR_MOBILE promotional banner at the top of server channel lists.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_QUEST_BANNER, jsDefaultOn = true) }
}

@Suppress("unused")
val discordHideCosmeticsFlairPatch = patch(
    name = "Hide decorative cosmetics & clan flair",
    description = "Hides animated avatar decorations, profile effects, and noisy clan/guild tags in chat.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_COSMETICS_FLAIR, jsDefaultOn = false) }
}

@Suppress("unused")
val discordHideBlockedMessagesPatch = patch(
    name = "Hide blocked & ignored messages",
    description = "Removes 'N blocked messages' divider bars completely from chat timelines.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_BLOCKED_MESSAGES, jsDefaultOn = true) }
}

@Suppress("unused")
val discordHideSystemMessagesPatch = patch(
    name = "Hide system join & boost notices",
    description = "Filters noisy member-join and server-boost system notices in busy server channels.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIDE_SYSTEM_MESSAGES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordCleanChannelNamesPatch = patch(
    name = "Clean channel names",
    description = "Strips decorative leading emoji/symbols and replaces dashes with readable spaces in channel titles.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLEAN_CHANNEL_NAMES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordAlwaysExpandBiosPatch = patch(
    name = "Always expand profile bios",
    description = "Removes About Me line clamping on profile sheets so full bios are immediately readable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.ALWAYS_EXPAND_BIOS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordCollapseFoldersOnLaunchPatch = patch(
    name = "Auto-collapse server folders on launch",
    description = "Starts with all guild rail folders collapsed on launch so server navigation stays uncluttered.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COLLAPSE_FOLDERS_ON_LAUNCH, jsDefaultOn = false) }
}

// ==================== Chat & Productivity (10) ====================

@Suppress("unused")
val discordFixSocialEmbedsPatch = patch(
    name = "Fix social media embeds (3rd-party vx/fx/dd)",
    description = "Opt-in rewrite of outgoing X/Twitter, Instagram, TikTok, and Reddit URLs to third-party fxtwitter, ddinstagram, vxtiktok, and rxddit embed mirrors (skips fenced code blocks).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FIX_SOCIAL_EMBEDS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordSplitLongMessagesPatch = patch(
    name = "Split long messages automatically",
    description = "Automatically splits outgoing messages over 2000 characters on clean newline/word boundaries into sequential messages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SPLIT_LONG_MESSAGES, jsDefaultOn = true) }
}

@Suppress("unused")
val discordSendSafetyGuardPatch = patch(
    name = "Send safety & secret guard",
    description = "Blocks accidental outgoing leaks of Discord auth tokens, private keys, or payment card numbers before submission.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SEND_SAFETY_GUARD, jsDefaultOn = true) }
}

@Suppress("unused")
val discordConfirmCallsReactionsPatch = patch(
    name = "Confirm reactions & voice calls",
    description = "Adds a safety confirmation guard against accidental DM voice/video calls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CONFIRM_CALLS_REACTIONS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordQuickDeleteMessagesPatch = patch(
    name = "Quick delete without confirmation",
    description = "Skips the repetitive delete confirmation prompt when deleting your own chat messages.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.QUICK_DELETE_MESSAGES, jsDefaultOn = false) }
}

@Suppress("unused")
val discordQuietRepliesDefaultPatch = patch(
    name = "Quiet replies (default ping OFF)",
    description = "Defaults reply @Mention notifications to OFF so replies stay courteous unless explicitly pinged.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.QUIET_REPLIES_DEFAULT, jsDefaultOn = true) }
}

@Suppress("unused")
val discordSnowflakeCreationDatesPatch = patch(
    name = "Account & server creation dates",
    description = "Decodes Discord Snowflake IDs locally on-device to show exact account and server creation timestamps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SNOWFLAKE_CREATION_DATES, jsDefaultOn = true) }
}

@Suppress("unused")
val discordPersistentDraftsPatch = patch(
    name = "Persistent unsent drafts",
    description = "Preserves per-channel composer drafts locally across app restarts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PERSISTENT_DRAFTS, jsDefaultOn = true) }
}

@Suppress("unused")
val discordLocalBookmarksFilterPatch = patch(
    name = "Local message bookmarks & word filter",
    description = "Supports local on-device message bookmarking and automatic client-side spoiler wrapping for custom keywords.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LOCAL_BOOKMARKS_FILTER, jsDefaultOn = true) }
}

@Suppress("unused")
val discordTimestampShortcutsPatch = patch(
    name = "Discord timestamp & spoiler shortcuts",
    description = "Expands @now and @+Nm/@+Nh/@+Nd shorthand into dynamic Discord <t:unix:R> timestamps automatically.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.TIMESTAMP_SHORTCUTS, jsDefaultOn = true) }
}
