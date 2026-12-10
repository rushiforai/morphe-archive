/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/CustomQuickReactionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Custom quick-reaction bar patch

package app.zaxor.patches.locket.history

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.Wave2FeaturesRewriter
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private const val DEFAULT_EMOJIS = "❤️ 🔥 😂 😭 💀"

/**
 * Attachment: `quickReactionParams` consumed by `EmojiFrequencyProvider`.
 * Mechanism: Constructs the user's configured emoji array at runtime via `String.fromCodePoint`
 * (zero string-table mutation) and pins exact order (`suggestions_enabled = false`) when requested.
 * Constraint: Defaults OFF in `Locket Patches` Settings (Restart) so stock reaction ranking stays opt-in.
 */
@Suppress("unused")
val customQuickReactionsPatch = patch(
    name = "Custom quick reactions",
    description = "Replaces the Moment quick-reaction bar with your own custom emojis. [Toggle in Settings: Restart (defaults OFF)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val emojis by stringOption(
        key = "emojis",
        default = DEFAULT_EMOJIS,
        values = mapOf(
            "Classic (❤️ 🔥 😂 😭 💀)" to DEFAULT_EMOJIS,
            "Warm (❤️ 🥰 ✨ 🔥 😂)" to "❤️ 🥰 ✨ 🔥 😂",
            "Hype (🔥 💀 😭 💯 🫶)" to "🔥 💀 😭 💯 🫶",
        ),
        title = "Quick-reaction emojis",
        description = "Space- or comma-separated list of 1–9 emojis displayed on the Moment reaction bar.",
        required = true,
    ) { value ->
        value != null && runCatching { Wave2FeaturesRewriter.parseEmojiCodePoints(value) }.isSuccess
    }

    val pinOrder by booleanOption(
        key = "pinOrder",
        default = true,
        title = "Pin exact emoji order",
        description = "Keep your custom emojis in exact order instead of reordering by usage frequency.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_QUICK_REACTIONS)

        val rawEmojis = emojis ?: DEFAULT_EMOJIS
        val parsed = try {
            Wave2FeaturesRewriter.parseEmojiCodePoints(rawEmojis)
        } catch (ex: IllegalArgumentException) {
            throw PatchException("Invalid quick-reaction emojis option: ${ex.message}", ex)
        }
        val pin = pinOrder ?: true
        applyPatchDefaultInMainApplication(PatchOptionId.QUICK_REACTIONS_EMOJIS, rawEmojis.trim())
        applyPatchDefaultInMainApplication(PatchOptionId.QUICK_REACTIONS_PIN_ORDER, pin.toString())

        queueBundleMutations(
            "Custom quick reactions",
            HermesMutation.CustomQuickReactions(
                configKey = "quick_reaction_params",
                emojiCodePoints = parsed,
                pinOrder = pin,
            ),
        )
    }
}
