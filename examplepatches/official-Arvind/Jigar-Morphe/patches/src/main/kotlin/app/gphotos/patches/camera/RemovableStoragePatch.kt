/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gphotos.patches.camera

import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Flag plus a receiver for drives being mounted: PhotosRemovable takes a new drive's folders out of backup before
 * Photos starts uploading. ACTION_MEDIA_MOUNTED is one of the broadcasts Android still delivers to manifest receivers.
 */
private val removableManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.addMenuFlag("app.jigar.menu.removable")
            val application = document.getElementsByTagName("application").item(0) as Element
            val receiver = document.createElement("receiver")
            receiver.setAttribute("android:name", "app.jigar.extension.PhotosRemovable")
            receiver.setAttribute("android:exported", "true")
            val filter = document.createElement("intent-filter")
            filter.appendChild(document.createElement("action").apply {
                setAttribute("android:name", "android.intent.action.MEDIA_MOUNTED")
            })
            filter.appendChild(document.createElement("data").apply { setAttribute("android:scheme", "file") })
            receiver.appendChild(filter)
            application.appendChild(receiver)
        }
    }
}

@Suppress("unused")
val removableStoragePatch = resourcePatch(
    name = "Removable storage (Google Photos)",
    description = "Photos on an SD card or USB drive show in Photos but are not backed up, unless you switch it on in " +
        "Jigar settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Backup")
    dependsOn(menuPatch, removableManifest, photosFolderRuleHook)
}
