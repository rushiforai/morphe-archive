/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/misc/NativeUxPolishPackPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Native UI Polish & Hidden Non-Paywall UX Flags Pack

package app.zaxor.patches.locket.misc

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: 4 unique Remote Config UI/UX flag getters inside `assets/index.android.bundle` (HBC v96):
 * - `androidCatchUpSkeletonDismissEnabled` (`android_catch_up_skeleton_dismiss_enabled`) -> `true`
 * - `androidQrCodeDiscoveryTooltipsEnabled` (`android_qr_code_discovery_tooltips_enabled`) -> `false`
 * - `androidUsernameSuggestionsEnabled` (`android_username_suggestions_enabled`) -> `true`
 * - `androidYearOfTheHorseIconEnabled` (`android_year_of_the_horse_icon_enabled`) -> `true`
 * Mechanism: Guards each getter behind its own `RNFBConfigModule` flag with independent runtime
 * sub-toggles in Settings (and a master toggle disabling all 4 cleanly when switched OFF).
 */
@Suppress("unused")
val nativeUxPolishPackPatch = patch(
    name = "Native UI Polish & Hidden UX Flags",
    description = "Enables smooth Catch Up skeleton dismissal, smart username suggestions, native festive Year of the Horse icon & suppresses repetitive QR discovery tooltips with independent Settings toggles. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val hideQrTooltips by booleanOption(
        key = "hideQrTooltips",
        default = true,
        title = "Hide QR discovery tooltips",
        description = "Suppresses repetitive QR code onboarding tooltip popups on Home and Profile.",
        required = false,
    )

    val usernameSuggestions by booleanOption(
        key = "usernameSuggestions",
        default = true,
        title = "Enable smart username suggestions",
        description = "Enables Locket's native smart @username suggestions UI.",
        required = false,
    )

    val festiveHorseIcon by booleanOption(
        key = "festiveHorseIcon",
        default = true,
        title = "Enable festive Year of the Horse icon",
        description = "Enables the native Lunar New Year Horse icon flag in Locket's icon picker.",
        required = false,
    )

    execute {
        val resolvedHideQr = hideQrTooltips ?: true
        val resolvedUsername = usernameSuggestions ?: true
        val resolvedHorse = festiveHorseIcon ?: true

        markFeatureAppliedInMainApplication(PatchFeatureId.NATIVE_UX_POLISH_PACK)
        applyPatchDefaultInMainApplication(PatchOptionId.UX_HIDE_QR_TOOLTIPS, resolvedHideQr.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.UX_USERNAME_SUGGESTIONS, resolvedUsername.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.UX_FESTIVE_HORSE_ICON, resolvedHorse.toString())

        queueBundleMutations(
            "Native UI Polish & Hidden UX Flags",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCatchUpSkeletonDismissEnabled",
                configKey = "android_catch_up_skeleton_dismiss_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                requiredStrings = listOf("android_catch_up_skeleton_dismiss_enabled"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidQrCodeDiscoveryTooltipsEnabled",
                configKey = "android_qr_code_discovery_tooltips_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                requiredStrings = listOf("android_qr_code_discovery_tooltips_enabled"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUsernameSuggestionsEnabled",
                configKey = "android_username_suggestions_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                requiredStrings = listOf("android_username_suggestions_enabled"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidYearOfTheHorseIconEnabled",
                configKey = "android_year_of_the_horse_icon_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                requiredStrings = listOf("android_year_of_the_horse_icon_enabled"),
            ),
        )
    }
}
