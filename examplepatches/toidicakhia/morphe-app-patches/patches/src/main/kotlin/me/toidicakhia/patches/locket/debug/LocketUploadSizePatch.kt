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
// Upload size debug.

package me.toidicakhia.patches.locket.debug

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketStoragePutFileFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val UPLOAD_DEBUG =
    "Lme/toidicakhia/extension/locket/debug/LocketUploadDebug;"

@Suppress("unused")
val locketUploadSizePatch = bytecodePatch(
    name = "Upload size debug",
    description = "Shows the size of the file being uploaded as a toast and in logcat. " +
            "Useful for checking photo/video compression before sending. Off by default; " +
            "enable it in Locket Extra.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.DEBUG)
    dependsOn(locketExtraMenuPatch, locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 upload-size-patch-360075
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markUploadDebugPatchApplied()V")
        }

        LocketStoragePutFileFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
                    move-result-object v0
                    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;
                    move-result-object v1
                    invoke-static {v0, v1}, $UPLOAD_DEBUG->onPutFilePath(Ljava/lang/String;Ljava/lang/String;)V
                """.trimIndent()
            )
        }
    }
}
