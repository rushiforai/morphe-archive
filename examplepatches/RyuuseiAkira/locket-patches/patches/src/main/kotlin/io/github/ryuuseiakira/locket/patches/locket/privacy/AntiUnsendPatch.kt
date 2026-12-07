// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/AntiUnsendPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Anti-unsend (retracted messages & deleted Lockets) patch
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (commit 79ee42de: Keep deleted Lockets History reducer discovery)

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `ConversationsProvider` (`authUserId` sync), `conversationsStateReducer` (`syncMessages`,
 * `modifyConversations`, `deleteMessage/start`, and `deletedMessageUids` splice closures), Group Chat
 * SQLite `pageMessages` + row mapper, History `deletedMoments` reducer mutators (`setDeletedMoments` /
 * `addDeletedMoments`), `deleteMoment` self-delete passthrough, and `HistoryCell` inside
 * `assets/index.android.bundle` (HBC v96).
 * Mechanism: Keeps remotely unsent DM & Group Chat messages (with selectable 1-on-1 DM persistence
 * across restarts via `LocketUnsentStore`, configurable auto-delete retention interval, and optional
 * `[unsent]` badge) AND keeps cached History Locket moments visible after friends delete them with a
 * persistent top-left `Deleted` badge pill (persisted via `LocketDeletedMomentsStore`), while leaving
 * your own manual chat & moment deletes unaffected.
 * Constraint: Runtime toggleable via `Akira Patches` Settings with independent chat and moment switches
 * (applies on restart).
 */
@Suppress("unused")
val antiUnsendPatch = patch(
    name = "Anti-unsend & keep deleted Lockets",
    description = "Keeps retracted DM & Group Chat messages and deleted History Locket moments visible (with an optional top-left Deleted badge on kept Lockets, leaving your own deletes unaffected), plus persistent 1-on-1 DM storage, configurable auto-delete interval, and optional [unsent] chat badge. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val keepUnsentMessages by booleanOption(
        key = "keepUnsentMessages",
        default = true,
        title = "Keep retracted chat messages",
        description = "Preserve 1-on-1 DM and Group Chat messages when the other person unsends them.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val keepDeletedLockets by booleanOption(
        key = "keepDeletedLockets",
        default = true,
        title = "Keep deleted Lockets",
        description = "Keep cached History moments visible after friends delete them, while your own manual deletes still work normally.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val showDeletedLocketBadge by booleanOption(
        key = "showDeletedLocketBadge",
        default = true,
        title = "Show Deleted badge on kept Lockets",
        description = "Displays a top-left 'Deleted' badge pill on preserved History moments that the sender deleted.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val dmPersistenceMode by stringOption(
        key = "dmPersistenceMode",
        default = "vault",
        values = mapOf(
            "Full vault (offline + restart)" to "vault",
            "Live unsends (keep on restart)" to "live_unsent",
            "Session only (RAM)" to "memory",
        ),
        title = "1-on-1 DM persistence mode",
        description = "Full vault caches incoming friend DMs to catch offline unsends across restarts; Live unsends saves caught unsends to disk; Session only stays in memory.",
        required = false,
    ) { value -> value == null || value in setOf("vault", "live_unsent", "memory") }

    val autoDeleteHours by intOption(
        key = "autoDeleteHours",
        default = 168,
        values = mapOf(
            "Never (keep forever)" to 0,
            "1 hour" to 1,
            "24 hours" to 24,
            "3 days" to 72,
            "7 days (Default)" to 168,
            "30 days" to 720,
        ),
        title = "Auto-delete kept messages (hours)",
        description = "Automatically expire saved 1-on-1 & Group unsent messages after N hours (0 = Never, up to 8760 hours).",
        required = false,
    ) { value -> value == null || value in 0..8760 }

    val showUnsentBadge by booleanOption(
        key = "showUnsentBadge",
        default = true,
        title = "Mark kept messages as [unsent]",
        description = "Prepends an [unsent] prefix to text messages the other person retracted.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        val chatEnabled = keepUnsentMessages ?: true
        val locketsEnabled = keepDeletedLockets ?: true
        val locketBadgeEnabled = showDeletedLocketBadge ?: true
        val resolvedMode = (dmPersistenceMode ?: "vault").takeIf {
            it in setOf("vault", "live_unsent", "memory")
        } ?: "vault"
        val resolvedHours = (autoDeleteHours ?: 168).coerceIn(0, 8760)
        val badgeEnabled = showUnsentBadge ?: true
        val modeCode = when (resolvedMode) {
            "memory" -> 0
            "live_unsent" -> 1
            else -> 2
        }

        markFeatureAppliedInMainApplication(PatchFeatureId.ANTI_UNSEND)
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_CHAT_ENABLED, chatEnabled.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_KEEP_LOCKETS, locketsEnabled.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_SHOW_LOCKET_BADGE, locketBadgeEnabled.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_RETENTION_HOURS, resolvedHours.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_SHOW_BADGE, badgeEnabled.toString())

        queueBundleMutations(
            "Anti-unsend & keep deleted Lockets",
            HermesMutation.AntiUnsend(
                configKey = "deletedMessageUids",
                showBadge = badgeEnabled,
                badgeValueKey = "deletedAt",
                defaultModeCode = modeCode,
                modeValueKey = "pendingDeletions",
                defaultRetentionHours = resolvedHours,
                retentionValueKey = "ttl",
                vaultDataKey = "deletedMoment",
            ),
            HermesMutation.KeepDeletedLockets(
                configKey = "deletedMoments",
                badgeValueKey = "deleted_moment",
                uidsDataKey = "deletedMomentUids",
            ),
        )
    }
}
