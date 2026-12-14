package app.bensonheimer.patches.threecx.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_3CX = Compatibility(
        name = "3CX",
        packageName = "com.tcx.sipphone14",
        // Google Play only delivers 3CX as split APKs.
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0895D3,
        targets = listOf(
            AppTarget(version = "20.8.0"),
            // Other versions may work: each patch fails if it does not find exactly what it changes.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
