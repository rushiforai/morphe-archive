// patches/src/main/kotlin/app/zaxor/patches/discord/ui/DiscordWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 12 Wave V Discord Patches (Bettercord/Fifix/JaPatch + Original)
// 100% Non-Root, Local-Only, Zero Paid-Nitro Bypasses, Zero Account-Risk ToS Exploits.

package app.zaxor.patches.discord.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CHAT
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CLEAN_UI
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied

// 1. Detailed message reactors sheet (Bettercord parity)
@Suppress("unused")
val discordDetailedMessageReactorsPatch = patch(
    name = "Detailed message reactors sheet",
    description = "Enriches message reaction metadata with local count breakdowns, super-vs-standard tallies, and sortable reactor summaries.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.DETAILED_MESSAGE_REACTORS, jsDefaultOn = true) }
}

// 2. Muted voice join & speaking reminder (Fifix parity)
@Suppress("unused")
val discordMutedVoiceJoinReminderPatch = patch(
    name = "Muted voice join & speaking reminder",
    description = "Tracks local self-mute state on VOICE_STATE_UPDATES and surfaces a non-intrusive reminder pill when joining muted or speaking while muted.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MUTED_VOICE_JOIN_REMINDER, jsDefaultOn = true) }
}

// 3. Show voice participant count before joining (Fifix parity)
@Suppress("unused")
val discordVoiceParticipantCountBadgePatch = patch(
    name = "Show voice participant count before joining",
    description = "Computes active voice-channel participant counts locally from VoiceStateStore and surfaces count badges before join confirmation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_PARTICIPANT_COUNT_BADGE, jsDefaultOn = true) }
}

// 4. Cumulative local voice time tracker (Fifix parity)
@Suppress("unused")
val discordCumulativeVoiceTimeLedgerPatch = patch(
    name = "Cumulative local voice time tracker",
    description = "Persists cumulative on-device personal voice session seconds and hours across disconnects locally with zero tracking of other users.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CUMULATIVE_VOICE_TIME_LEDGER, jsDefaultOn = true) }
}

// 5. Post-call voice summary card (Fifix parity)
@Suppress("unused")
val discordPostCallVoiceSummaryPatch = patch(
    name = "Post-call voice summary card",
    description = "Computes a local duration, channel, and peak-participant summary card when disconnecting from a voice call.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.POST_CALL_VOICE_SUMMARY, jsDefaultOn = true) }
}

// 6. Role options & quick copy sheet (JaPatch parity)
@Suppress("unused")
val discordRoleOptionsQuickCopyPatch = patch(
    name = "Role options & quick copy sheet",
    description = "Adds quick role hex color, ID, position, and human-readable permission summary copy helpers on member and role inspection sheets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.ROLE_OPTIONS_QUICK_COPY, jsDefaultOn = true) }
}

// 7. Per-channel quiet notification filter (Original)
@Suppress("unused")
val discordPerChannelQuietFilterPatch = patch(
    name = "Per-channel quiet notification filter",
    description = "Local per-channel allow/quiet notification filter via /x0r-quiet or API without mutating Discord server notification settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PER_CHANNEL_QUIET_FILTER, jsDefaultOn = false) }
}

// 8. Compact thread & forum preview cards (Original)
@Suppress("unused")
val discordCompactThreadForumCardsPatch = patch(
    name = "Compact thread & forum preview cards",
    description = "Collapses verbose thread and forum post preview bodies to single-line summaries for denser channel scanning.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COMPACT_THREAD_FORUM_CARDS, jsDefaultOn = false) }
}

// 9. Quick pin & active thread jump helper (Original)
@Suppress("unused")
val discordQuickPinThreadJumpBarPatch = patch(
    name = "Quick pin & active thread jump helper",
    description = "Tracks the latest pinned message ID and active thread ID per channel locally for instant 1-tap navigation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.QUICK_PIN_THREAD_JUMP_BAR, jsDefaultOn = true) }
}

// 10. Local voice audio-level & clipping indicator (Original)
@Suppress("unused")
val discordVoiceAudioClippingGuardPatch = patch(
    name = "Local voice audio-level & clipping indicator",
    description = "Monitors local microphone speaking/clipping bursts in calls and surfaces a non-intrusive warning before audio distortion.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_AUDIO_CLIPPING_GUARD, jsDefaultOn = false) }
}

// 11. Offline channel & server directory notes (Original)
@Suppress("unused")
val discordOfflineChannelNotesPatch = patch(
    name = "Offline channel & server directory notes",
    description = "Stores private local annotations keyed by guild or channel ID in bounded on-device LRU storage with zero network traffic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CHAT)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.OFFLINE_CHANNEL_NOTES, jsDefaultOn = true) }
}

// 12. Zero-clutter compact member sidebar (Original)
@Suppress("unused")
val discordCompactMemberSidebarPatch = patch(
    name = "Zero-clutter compact member sidebar",
    description = "Strips decorative activity subtext, custom status clutter, and flair from member sidebar rows for denser, smoother scrolling.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_CLEAN_UI)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COMPACT_MEMBER_SIDEBAR, jsDefaultOn = false) }
}
