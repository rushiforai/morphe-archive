/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

internal const val IMAGE_SIZE_HOOK = "$EXTENSION_PACKAGE/ui/PostedDate;->showSize(Landroid/view/View;Ljava/lang/Object;)V"

@Suppress("unused")
val showImageSizePatch = patch(
    name = "Show image size",
    description = "Shows a picture's width and height, its file size or both under it when you open a pin, with its " +
        "file type, beside the posted date when that's on. Those are for the largest copy Pinterest sends the app, marked Original when " +
        "that's the original upload. Pick the original a download saves instead and it reads the start of that file, " +
        "the original when Pinterest's media host has it. A file size takes one HEAD request to Pinterest's media " +
        "host per pin, and the original a few HEAD requests and one partial download. Videos show nothing. Starts " +
        "off. Turn it on in HushPinterest settings > Interface.",
) {
    category("Pin page")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("showImageSize")
        requireStatusMethod("imageSize")
        // The same title module and spot as the posted date, which shares the line this adds to.
        mutable(titleModuleUpdate()).addInstructions(0, "invoke-static/range { p0 .. p1 }, $IMAGE_SIZE_HOOK")
        enableCapability("imageSize")
        enableStatus("showImageSize")
    }
}
