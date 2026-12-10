/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/KeepBrightnessPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Keep system screen brightness (live-toggleable)
// Portions derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object ScreenBrightnessFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "F"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.IPUT &&
                ((instruction as ReferenceInstruction).reference as? FieldReference)?.let { field ->
                    field.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
                        field.name == "screenBrightness"
                } == true
        } == true
    },
)

@Suppress("unused")
val keepBrightnessPatch = bytecodePatch(
    name = "Keep screen brightness",
    description = "Stops Netflix from overriding your system screen brightness during playback. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.KEEP_BRIGHTNESS)

        val method = ScreenBrightnessFingerprint.methodOrNull
            ?: throw PatchException("Netflix screenBrightness writer method not found")

        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $RUNTIME_CLASS->shouldKeepBrightness()Z
                move-result v0
                if-eqz v0, :zaxor_allow_brightness
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_allow_brightness", method.getInstruction(0)),
        )
    }
}
