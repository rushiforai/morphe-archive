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
// Upload videos from camera roll.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketLibraryImportLaunchFingerprint
import me.toidicakhia.patches.locket.LocketLibraryPickResultFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val VIDEO_UPLOAD =
    "Lme/toidicakhia/extension/locket/camera/LocketVideoUpload;"

@Suppress("unused")
val locketVideoUploadPatch = bytecodePatch(
    name = "Upload videos from camera roll",
    description = "Lets Locket's gallery button pick videos and sends them through the " +
            "recorded-video crop, preview and upload pipeline.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
        }

        val launchMethod = LocketLibraryImportLaunchFingerprint.matchSingle().method
        val launchImplementation = launchMethod.implementation
            ?: throw PatchException("Library import launch has no mutable implementation.")
        val launchBody = launchImplementation.instructions.toList()
        val launchSites = launchBody.indices.filter { index ->
            (launchBody[index] as? ReferenceInstruction)
                ?.reference
                ?.toString()
                ?.contains("Ldo9;->b()") == true
        }
        // 🐉 video-upload-patch-7fad79
        if (launchSites.size != 1) {
            throw PatchException(
                "Expected 1 library import launch in v7.invokeSuspend, " +
                        "found ${launchSites.size}."
            )
        }
        val callIndex = launchSites.single()
        if (launchBody[callIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected library import launch shape in v7.invokeSuspend.")
        }
        val requestRegister =
            (launchBody[callIndex + 1] as OneRegisterInstruction).registerA
        launchMethod.addInstructions(
            callIndex + 2,
            """
                sget-object v2, Lkp;->a:Lkp;
                iput-object v2, v$requestRegister, Lhib;->a:Lmp;
            """.trimIndent()
        )

        LocketLibraryPickResultFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static {p0, p1}, $VIDEO_UPLOAD->onPickResult(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :stock
                    return-void
                    :stock
                    nop
                """.trimIndent()
            )
        }
    }
}
