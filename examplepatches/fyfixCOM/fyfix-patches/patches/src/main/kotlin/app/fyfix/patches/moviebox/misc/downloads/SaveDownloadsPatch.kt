/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.moviebox.misc.downloads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val SAVE_DOWNLOADS_ASSET = "assets/hx_save_downloads"

@Suppress("unused")
val saveDownloadsPatch = patch(
    name = "Save downloads to phone",
    description = "Adds Save to phone to Downloads. It copies finished movies and episodes to " +
        "Movies/MovieBox, where any video player can open them.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        resourceFile(SAVE_DOWNLOADS_ASSET, copy = false).writeText(
            "transfer_button_id=${viewId("tv_transfer")}\n" +
                "speed_up_button_id=${viewId("speedUpTip")}\n" +
                "title_id=${viewId("tv_title")}\n" +
                "save_icon_id=${resourceIdHex(ResourceType.DRAWABLE, "ic_post_download_new")}\n",
        )
    }
}

private fun resourceIdHex(type: ResourceType, name: String) = "0x" + resourceId(type, name).toString(16)

private fun viewId(name: String) = resourceIdHex(ResourceType.ID, name)
