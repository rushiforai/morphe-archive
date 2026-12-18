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
// Remove share watermarks.

package me.toidicakhia.patches.locket.share

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketShareComposerFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketRemoveShareWatermarksPatch = bytecodePatch(
    name = "Remove share watermarks",
    description = "Strips Locket overlays when sharing images. A Locket Extra switch can turn it off.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markRemoveShareWatermarksPatchApplied()V")
        }

        val method = LocketShareComposerFingerprint.matchSingle().method
        val body = method.instructions.toList()

        val scaledIndex = body.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Landroid/graphics/Bitmap;->createScaledBitmap(") == true
        }
        // 🐉 remove-share-watermarks-4cea1d
        if (scaledIndex < 0) {
            throw PatchException("Could not locate the watermark scaling call.")
        }
        val drawIndex = (scaledIndex..minOf(body.lastIndex, scaledIndex + 60)).firstOrNull { candidate ->
            (body[candidate] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V") == true
        } ?: throw PatchException("Could not locate the watermark draw call.")

        val bitmapRegister = (body[drawIndex] as FiveRegisterInstruction).registerD
        method.addInstructions(
            drawIndex,
            """
                invoke-static/range {v$bitmapRegister .. v$bitmapRegister}, $SETTINGS->applyShareWatermarkSetting(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                move-result-object v$bitmapRegister
            """.trimIndent()
        )
    }
}
