// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/ChatExportPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Chat conversation export patch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.PatchException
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

internal val VALID_CHAT_EXPORT_FORMATS = setOf("txt", "json")

/**
 * Attachment:
 * - HBC (`ConversationsProvider` `fn#44936`, `FriendsProvider` sync `fn#43104`, and `MainNavigator`
 *   `CommandChannel` `fn#36102` inside `assets/index.android.bundle`, HBC v96).
 * - Extension (`LocketChatExporter` + `LocketChatExportDialog`): opens `files/SQLite/groups.db`
 *   read-only (`SQLiteDatabase.OPEN_READONLY`) for full Group Chat history and merges JS-streamed
 *   1-on-1 DM conversations (`"locket:chat:"`) with `LocketUnsentStore` disk vault entries, tagging
 *   retracted messages `[unsent]` and sharing `.txt` or `.json` files via `FileProvider`.
 * Constraint: Dormant until triggered from `Locket Patches`; gated live via `LocketPatchesSettings.isActive`
 * and closes SQLite cursors/handles on every exit path.
 */
@Suppress("unused")
val chatExportPatch = patch(
    name = "Chat conversation export",
    description = "Exports 1-on-1 DM threads (merging loaded messages and kept unsent vault entries) and full Group Chat histories to formatted .txt or structured .json files. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val defaultFormat by stringOption(
        key = "defaultFormat",
        default = "txt",
        values = mapOf(
            "Formatted text (.txt)" to "txt",
            "Structured JSON (.json)" to "json",
        ),
        title = "Default export format",
        description = "Output file format when exporting DM and Group Chat threads.",
        required = true,
    ) { value -> value in VALID_CHAT_EXPORT_FORMATS }

    execute {
        val resolvedFormat = defaultFormat ?: "txt"
        if (resolvedFormat !in VALID_CHAT_EXPORT_FORMATS) {
            throw PatchException(
                "defaultFormat must be one of $VALID_CHAT_EXPORT_FORMATS (got '$resolvedFormat').",
            )
        }

        markFeatureAppliedInMainApplication(PatchFeatureId.CHAT_EXPORT)
        applyPatchDefaultInMainApplication(PatchOptionId.CHAT_EXPORT_FORMAT, resolvedFormat)

        queueBundleMutations(
            "Chat conversation export",
            HermesMutation.CommandChannel,
            HermesMutation.FriendDirectorySync,
            HermesMutation.ChatExport,
        )
    }
}
