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
// Raise gallery photo upload size and quality (up to 8K) and Locket's config limit.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/** Locket's upload config parser (`Ltib;->b`) caps android_upload_thumbnail_image_size at 4096. */
private object LocketUploadConfigParserFingerprint : Fingerprint(
    definingClass = "Ltib;",
    name = "b",
    parameters = listOf("Lfm3;"),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val locketPhotoUploadSizePatch = patch(
    name = "Large photo uploads (4K/8K)",
    description = "Adds an upload size choice up to 7680 px (4K/8K) and a JPEG quality setting " +
        "for gallery photos in Locket Extra, and raises Locket's upload config limit so the " +
        "larger sizes are accepted. Applies after restart.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch, locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markPhotoUploadSizePatchApplied()V")
        }

        val parser = LocketUploadConfigParserFingerprint.matchSingle().method
        val body = parser.instructions.toList()
        val limit = body.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CONST_WIDE_16 &&
                (instruction as? WideLiteralInstruction)?.wideLiteral == 4097L
        }
        if (limit < 0) {
            throw PatchException("Could not locate Locket's 4096 px upload thumbnail image size limit.")
        }
        val register = (body[limit] as OneRegisterInstruction).registerA
        // 0x2001 = 8193: allow the largest 8K (7680 px) option while keeping Locket's guard.
        parser.replaceInstruction(limit, "const-wide/16 v$register, 8193")
    }
}
