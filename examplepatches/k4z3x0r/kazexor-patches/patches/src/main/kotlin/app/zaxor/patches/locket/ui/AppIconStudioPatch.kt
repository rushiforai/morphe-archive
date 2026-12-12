/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/AppIconStudioPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / 35-Icon App Icon Studio & anti-reset lock

package app.zaxor.patches.locket.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_APP_ICON_MANAGER_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.ensureNative223AppIconGuardInstalled
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val changeIconFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/Modules/ChangeIconModule;",
    name = "changeIcon",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Ljava/lang/String;",
)

/**
 * Attachment: `com.locket.Locket.Modules.ChangeIconModule.changeIcon(String)String`.
 * Mechanism: Exposes all 35 built-in `MainActivity*` launcher icon aliases inside Locket Patches'
 * visual `LocketAppIconDialog` and prevents Locket's JS `ChangeAppIconSheet` from silently
 * resetting a user-locked custom icon back to `"Default"` on startup.
 */
@Suppress("unused")
val appIconStudioPatch = patch(
    name = "App icon studio (35 icons)",
    description = "[35 Icons] • Visual 35-Icon Launcher Picker (Gold, 3D Pastel, Neon, Waves, Flowers, Gems & Year of the Horse) live inside Settings + prevents auto icon reset",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.APP_ICON_STUDIO)
        ensureNative223AppIconGuardInstalled()

        val method = changeIconFingerprint.methodOrNull ?: return@execute
        if (method.localRegisterCount() < 1) {
            throw PatchException("ChangeIconModule.changeIcon needs >= 1 local register for anti-reset guard.")
        }
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $LOCKET_APP_ICON_MANAGER_CLASS->shouldBlockStockReset(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :cond_allow_change_icon
                return-object p1
                :cond_allow_change_icon
            """.trimIndent(),
        )
    }
}
