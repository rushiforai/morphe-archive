/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.ZOOM_IMAGES
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val ZOOM_IMAGE_VIEW = "Lapp/fakh/extension/github/ZoomImageView;"

private const val IMAGE_VIEW = "Landroid/widget/ImageView;"

@Suppress("unused")
val zoomImagesPatch = patch(
    name = "Enable zoom on images",
    description = "Lets you pinch, drag and double tap an image file to zoom it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(ZOOM_IMAGES)

        // The method of the file screen that creates the view of an image and loads the image into it.
        val create = mutableClassDefBy("Lcom/github/android/repository/file/RepositoryFileFragment;").methods
            .singleOrNull { it.returnType == IMAGE_VIEW }
            ?: throw PatchException("GitHub: the image of the file screen not found")
        val newAt = create.instructions.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.typeReference == IMAGE_VIEW }
        val initAt = create.instructions.indexOfFirst {
            it.method?.definingClass == IMAGE_VIEW && it.method?.name == "<init>"
        }
        if (newAt < 0 || initAt < 0) throw PatchException("GitHub: the image view of the file screen not found")
        val view = (create.instructions[newAt] as OneRegisterInstruction).registerA
        val init = create.instructions[initAt] as FiveRegisterInstruction
        create.replaceInstruction(newAt, "new-instance v$view, $ZOOM_IMAGE_VIEW")
        create.replaceInstruction(
            initAt,
            "invoke-direct { v${init.registerC}, v${init.registerD} }, " +
                "$ZOOM_IMAGE_VIEW-><init>(Landroid/content/Context;)V",
        )
    }
}
