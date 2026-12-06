// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/AntiUnsendPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Anti-unsend (keep retracted DM & Group messages) patch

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
 * `modifyConversations`, `deleteMessage/start`, and `deletedMessageUids` splice closures), and Group Chat
 * SQLite `pageMessages` + row mapper inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Keeps remotely unsent DM and Group Chat messages (with selectable 1-on-1 DM persistence
 * across restarts via `LocketUnsentStore` and configurable auto-delete retention interval on both
 * 1-on-1 DMs and Group Chats), while leaving your own deletes unaffected.
 * Constraint: Runtime toggleable via `Locket Patches` Settings (applies on restart).
 */
@Suppress("unused")
val antiUnsendPatch = patch(
    name = "Anti-unsend (keep retracted messages)",
    description = "Keeps DM and Group Chat messages visible when the other person unsends them, with persistent 1-on-1 DM storage across restarts, configurable auto-delete interval, and optional [unsent] badge. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
    ) { value -> value != null && value in setOf("vault", "live_unsent", "memory") }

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
    ) { value -> value != null && value in 0..8760 }

    val showUnsentBadge by booleanOption(
        key = "showUnsentBadge",
        default = true,
        title = "Mark kept messages as [unsent]",
        description = "Prepends an [unsent] prefix to text messages the other person retracted.",
        required = false,
    )

    execute {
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
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_RETENTION_HOURS, resolvedHours.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.ANTI_UNSEND_SHOW_BADGE, badgeEnabled.toString())

        queueBundleMutations(
            "Anti-unsend (keep retracted messages)",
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
        )
    }
}
