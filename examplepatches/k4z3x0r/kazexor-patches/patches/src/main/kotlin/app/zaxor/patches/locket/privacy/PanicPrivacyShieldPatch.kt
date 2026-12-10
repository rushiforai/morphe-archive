/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/PanicPrivacyShieldPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Instant Panic Privacy Blur, Decoy Calculator & Rapid Double-Shake Shield

package app.zaxor.patches.locket.privacy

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
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_PANIC_STYLES = setOf("frosted_black", "decoy_calculator", "minimal_lock")

/**
 * Adds a foreground-only rapid double-shake Panic Privacy Shield (0% background battery drain) that
 * throws an instant FLAG_SECURE Obsidian Lock or interactive Decoy Calculator curtain over Locket,
 * with optional biometric/PIN unlock via `LocketAppLock`. Defaults OFF in Settings.
 */
@Suppress("unused")
val panicPrivacyShieldPatch = patch(
    name = "Panic privacy blur & shake-to-lock shield",
    description = "Double-shake while Locket is open (0% background drain) to throw an instant FLAG_SECURE Obsidian Lock or interactive Decoy Calculator curtain over photos & chats; defaults OFF. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, appChatLockPatch)

    val panicShieldStyle by stringOption(
        key = "panicShieldStyle",
        default = "frosted_black",
        values = mapOf(
            "Obsidian Frosted Lock (Default)" to "frosted_black",
            "Decoy Calculator (Hold '=' to unlock)" to "decoy_calculator",
            "Minimalist Dark Lock" to "minimal_lock",
        ),
        title = "Panic curtain appearance",
        description = "Visual disguise displayed when Panic Privacy Shield activates.",
        required = false,
    ) { value -> value in ALLOWED_PANIC_STYLES }

    val panicShakeTrigger by booleanOption(
        key = "panicShakeTrigger",
        default = true,
        title = "Foreground double-shake trigger",
        description = "Listens to the accelerometer only while Locket is open to trigger on a double-shake.",
        required = false,
    )

    val panicRequireBiometric by booleanOption(
        key = "panicRequireBiometric",
        default = false,
        title = "Require biometric / PIN to unlock",
        description = "Prompts fingerprint, face unlock, or device PIN before dismissing the Panic Shield.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PANIC_PRIVACY_SHIELD)

        val resolvedStyle = (panicShieldStyle ?: "frosted_black")
            .takeIf { it in ALLOWED_PANIC_STYLES } ?: "frosted_black"
        applyPatchDefaultInMainApplication(PatchOptionId.PANIC_SHIELD_STYLE, resolvedStyle)
        applyPatchDefaultInMainApplication(PatchOptionId.PANIC_SHAKE_TRIGGER, (panicShakeTrigger ?: true).toString())
        applyPatchDefaultInMainApplication(
            PatchOptionId.PANIC_REQUIRE_BIOMETRIC,
            (panicRequireBiometric ?: false).toString(),
        )
    }
}
