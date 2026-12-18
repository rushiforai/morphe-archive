package app.packpatches.patches.deliveries.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DELIVERIES = Compatibility(
        name = "Deliveries",
        packageName = "de.orrs.deliveries",
        // APKMirror only publishes this app as an APKM bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xB48C5C,
        targets = listOf(
            AppTarget(version = "6.0.2")
        )
    )
}
