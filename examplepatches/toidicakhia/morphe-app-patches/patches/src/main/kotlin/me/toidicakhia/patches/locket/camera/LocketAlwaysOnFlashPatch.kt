/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Always-on flash (hold icon) with CameraX torch and front camera brightness boost.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketCameraControlsPatch
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS =
    "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val ALWAYS_ON_FLASH =
    "Lme/toidicakhia/extension/locket/camera/LocketAlwaysOnFlash;"

/**
 * CameraX bind/rebind torch-off helper in Locket 2.5.2 (`Lza2;->h1()V`), which checks
 * `hasFlashUnit` on `Lja2.P0` (`Lk49`) and invokes `Lls;->i(Z)Lg99;` with `false`.
 */
private object LocketCameraRebindTorchOffFingerprint : Fingerprint(
    definingClass = "Lza2;",
    name = "h1",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

@Suppress("unused")
val locketAlwaysOnFlashPatch = bytecodePatch(
    name = "Always-on flash (hold icon)",
    description = "Hold the viewfinder flash icon to latch continuous rear CameraX LED torch " +
            "or front-camera 100% screen brightness boost, with 1-tap off and automatic " +
            "safety cleanup on review, camera flip, leaving camera, or backgrounding.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(
        locketSettingsInitPatch,
        locketExtraMenuPatch,
        locketCameraControlsPatch,
        locketCameraZoomClampPatch
    )
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(
                1,
                "invoke-static {}, $SETTINGS->markAlwaysOnFlashPatchApplied()V"
            )
        }

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = onCreate.implementation!!.instructions
            .indexOfLast { it.opcode == Opcode.RETURN_VOID }
        onCreate.addInstruction(
            returnIndex,
            // Range form required: MainActivity.onCreate has .locals 16 (p0 == v16).
            "invoke-static/range {p0 .. p0}, $ALWAYS_ON_FLASH->install(Landroid/app/Activity;)V"
        )

        LocketCameraRebindTorchOffFingerprint.matchSingle().method.apply {
            val hasTorchOffCall = implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null &&
                        ref.definingClass == "Lls;" &&
                        ref.name == "i" &&
                        ref.parameterTypes == listOf("Z") &&
                        ref.returnType == "Lg99;"
            } == true
            if (!hasTorchOffCall) {
                throw PatchException(
                    "Lza2;->h1()V does not invoke Lls;->i(Z)Lg99; as expected in Locket 2.5.2."
                )
            }
            // Lja2.h1()V has registers=2, ins=1 (v0 is dead local, v1 == p0).
            addInstructions(
                0,
                """
                    invoke-static {}, $ALWAYS_ON_FLASH->shouldKeepTorchOnRebind()Z
                    move-result v0
                    if-eqz v0, :proceed_torch_off
                    return-void
                    :proceed_torch_off
                """.trimIndent()
            )
        }
    }
}
