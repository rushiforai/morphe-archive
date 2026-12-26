/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.locket.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val LOW_DATA = "Lme/toidicakhia/extension/locket/network/LocketLowData;"

/** Plays the video of one Locket on a TextureView above its still picture. */
private object MomentVideoFingerprint : Fingerprint(definingClass = "Lj7a;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")

@Suppress("unused")
val locketLowDataPatch = patch(
    name = "Low-data mode",
    description = "On mobile data and hotspots, video Lockets show their still picture and load only when you tap " +
        "Play. Photos are unaffected because Locket serves them in one size. Turn it on in Locket Extra.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.NETWORK)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, $SETTINGS->markLowDataPatchApplied()V")

        MomentVideoFingerprint.matchSingle().method.apply {
            val body = instructions.toList()
            fun only(reference: String): Int = body.indices.filter {
                (body[it] as? ReferenceInstruction)?.reference?.toString() == reference
            }.singleOrNull() ?: throw PatchException("Low-data mode: expected one $reference.")

            val setItem = body[only("Lv65;->A(Lav9;)V")] as FiveRegisterInstruction
            val setTexture = body[only("Lv65;->F(Landroid/view/TextureView;)V")] as FiveRegisterInstruction
            val prepare = only("Lv65;->t()V")
            val play = only("Lv65;->C(Z)V")
            if (play != prepare + 1) throw PatchException("Low-data mode: the video start has changed.")
            val player = setItem.registerC
            // The media item register is free again after setMediaItem.
            val held = setItem.registerD
            addInstructionsWithLabels(prepare, """
                invoke-static {v$player, v${setTexture.registerD}}, $LOW_DATA->hold(Ljava/lang/Object;Landroid/view/TextureView;)Z
                move-result v$held
                if-nez v$held, :held
            """.trimIndent(), ExternalLabel("held", body[play + 1]))
        }
    }
}
