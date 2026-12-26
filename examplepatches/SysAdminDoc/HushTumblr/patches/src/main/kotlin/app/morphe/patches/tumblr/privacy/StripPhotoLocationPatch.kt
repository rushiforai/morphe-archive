/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.ui.resolveClientBuild

private const val PATCH = "Strip photo location"
internal const val PHOTO_METADATA_HOOK = "$EXTENSION_PACKAGE/privacy/PhotoMetadata;->install(Lokhttp3/OkHttpClient\$Builder;)V"

/**
 * Tumblr sends a photo for a post in its save's multipart request as the file has it, EXIF and all.
 * The extension's interceptor, put in front of every OkHttp client the app builds, blanks the
 * location and camera details in each JPEG of a post save on its way out, while the switch is on.
 */
@Suppress("unused")
val stripPhotoLocationPatch = bytecodePatch(
    name = PATCH,
    description = "Takes the location, the camera's serial numbers and its maker notes out of the JPEG photos you post," +
        " on their way to Tumblr. The photo keeps its rotation, and the file on your phone isn't changed. PNG, GIF and" +
        " video go up as before. Starts off. Turn it on in Tumblr settings > HushTumblr > Privacy.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("stripPhotoLocation")
        requireStatusMethod("photoUploads")
        val clientBuild = resolveClientBuild(PATCH, PHOTO_METADATA_HOOK, "the photo interceptor")
        clientBuild.addInstructions(0, "invoke-static { p0 }, $PHOTO_METADATA_HOOK")
        enableCapability("photoUploads")
        enableStatus("stripPhotoLocation")
    }
}
