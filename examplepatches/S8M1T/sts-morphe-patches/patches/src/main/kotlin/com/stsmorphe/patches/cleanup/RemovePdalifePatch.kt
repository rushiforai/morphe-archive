package com.stsmorphe.patches.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import com.stsmorphe.patches.shared.Constants

private val PDALIFE_RESOURCE_ENTRIES = listOf(
    "assets/PDALIFE.bin",
    "assets/PDALIFE.conf",
    "lib/arm64-v8a/libPDALIFE.so",
)

@Suppress("unused")
val removePdalifePatch = patch(
    name = "Remove PDALIFE bloat",
    description = "Deletes unused PDALIFE native library, asset payloads, and com.android.support mod-menu classes.",
) {
    compatibleWith(Constants.COMPATIBILITY_SLAY_THE_SPIRE)
    category("Cleanup")

    execute {
        val entries = listApkEntries().toSet()
        PDALIFE_RESOURCE_ENTRIES.forEach { path ->
            if (path in entries) {
                deleteResource(path)
            }
        }

        removeClasses { classDef ->
            classDef.type.startsWith("Lcom/android/support/")
        }
    }
}
