package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BLOCKOUT = Compatibility(
        name = "Block Out! - Color Sort Puzzle",
        packageName = "com.grandgames.catblockjam",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x18B8B0,
        targets = listOf(
            // Confirmed working with the 1533 build.
            AppTarget(version = "1533"),
            // Fingerprint-based patch: expected to work with future builds while the
            // InventoryService method bodies keep the same shape.
            AppTarget(version = null, isExperimental = true)
        )
    )
}
