/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/UnlimitedCaptionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unlimited multi-line captions patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: Caption limit getter closures (`MULTILINE_MAX_LINES`, `MULTILINE_MAX_CHARS`, `MAX_CHARS`).
 * Mechanism: Wraps the three exported getter closures with `RNFBConfigModule` guards returning the
 * configured higher caps when active and stock limits (`4` / `200` / `36`) when disabled.
 * Constraint: Options validated within UI-safe bounds; toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val unlimitedCaptionsPatch = patch(
    name = "Unlimited captions",
    description = "Raises Moment caption line/character caps and displays full multi-line captions in History without 4-line truncation. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val maxLines by intOption(
        key = "maxLines",
        default = 12,
        values = mapOf(
            "4 lines (Stock)" to 4,
            "8 lines" to 8,
            "12 lines (Default)" to 12,
            "20 lines" to 20,
        ),
        title = "Max caption lines",
        description = "Maximum visible lines for multi-line Moment captions (4–30).",
        required = true,
    ) { value -> value != null && value in 4..30 }

    val maxMultilineChars by intOption(
        key = "maxMultilineChars",
        default = 1000,
        values = mapOf(
            "200 chars (Stock)" to 200,
            "500 chars" to 500,
            "1000 chars (Default)" to 1000,
            "2500 chars" to 2500,
        ),
        title = "Max multi-line characters",
        description = "Maximum character count for multi-line Moment captions (200–5000).",
        required = true,
    ) { value -> value != null && value in 200..5000 }

    val maxSingleLineChars by intOption(
        key = "maxSingleLineChars",
        default = 240,
        values = mapOf(
            "36 chars (Stock)" to 36,
            "120 chars" to 120,
            "240 chars (Default)" to 240,
            "500 chars" to 500,
        ),
        title = "Max single-line characters",
        description = "Maximum character count for single-line overlay captions (36–1000).",
        required = true,
    ) { value -> value != null && value in 36..1000 }

    val uncapHistoryLines by booleanOption(
        key = "uncapHistoryLines",
        default = true,
        title = "Show full captions in History",
        description = "Uncaps the 4-line ellipsis truncation on History moment cards so long captions render in full.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLIMITED_CAPTIONS)

        val lines = maxLines ?: 12
        val multi = maxMultilineChars ?: 1000
        val single = maxSingleLineChars ?: 240
        if (lines !in 4..30) {
            throw PatchException("maxLines must be in 4..30 (got $lines).")
        }
        if (multi !in 200..5000) {
            throw PatchException("maxMultilineChars must be in 200..5000 (got $multi).")
        }
        if (single !in 36..1000) {
            throw PatchException("maxSingleLineChars must be in 36..1000 (got $single).")
        }

        val uncapHistory = uncapHistoryLines ?: true
        applyPatchDefaultInMainApplication(PatchOptionId.CAPTIONS_MAX_LINES, lines.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAPTIONS_MAX_MULTILINE_CHARS, multi.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAPTIONS_MAX_SINGLE_LINE_CHARS, single.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAPTIONS_UNCAP_HISTORY, uncapHistory.toString())

        queueBundleMutations(
            "Unlimited captions",
            HermesMutation.UnlockUnlimitedCaptions(
                configKey = "MULTILINE_MAX_CHARS",
                maxLines = lines,
                maxMultilineChars = multi,
                maxSingleLineChars = single,
                uncapHistoryLines = uncapHistory,
            ),
        )
    }
}
