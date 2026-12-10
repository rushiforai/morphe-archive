/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/ExactTimestampsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Exact timestamps patch

package app.zaxor.patches.locket.history

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: `shortDateString`, `createdAtString`, `getShortDateString`, and
 * `conversationsStateReducer` (`showsTimestamp`) in HBC v96.
 * Mechanism: Replaces fuzzy relative labels ("2h", "3d", "just now") with a compact age ladder
 * (`14:32` / `Mon 14:32` / `Dec 4` / `Dec 4, 2025`) supporting 12h/24h formatting, plus an
 * optional chat toggle that forces `showsTimestamp = true` on every DM bubble.
 * Constraint: Uses only pre-existing HBC identifiers; toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val exactTimestampsPatch = patch(
    name = "Exact timestamps",
    description = "Replaces fuzzy relative dates (2h, 3d, just now) with compact exact clock times & dates across History, Catch Up, and chat. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val use24Hour by booleanOption(
        key = "use24Hour",
        default = false,
        title = "24-hour clock",
        description = "Format exact timestamps using 24-hour time (14:32) instead of 12-hour AM/PM (can be changed in Locket Patches settings).",
        required = false,
    )

    val alwaysShowInChat by booleanOption(
        key = "alwaysShowInChat",
        default = false,
        title = "Always show chat timestamps",
        description = "Show a timestamp on every direct-message bubble instead of hiding timestamps between closely spaced messages.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.EXACT_TIMESTAMPS)

        val resolved24h = use24Hour ?: false
        val resolvedAlwaysChat = alwaysShowInChat ?: false
        applyPatchDefaultInMainApplication(PatchOptionId.TIMESTAMPS_24_HOUR, resolved24h.toString())
        applyPatchDefaultInMainApplication(
            PatchOptionId.TIMESTAMPS_ALWAYS_IN_CHAT,
            resolvedAlwaysChat.toString(),
        )

        queueBundleMutations(
            "Exact timestamps",
            HermesMutation.ExactTimestamps(
                configKey = "createdAtString",
                use24Hour = resolved24h,
                alwaysShowInChat = resolvedAlwaysChat,
                hour12ValueKey = "hour12",
                alwaysShowInChatValueKey = "showsTimestamp",
            ),
        )
    }
}
