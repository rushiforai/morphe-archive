package app.pebblepatches.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_UDISC = Compatibility(
        name = "UDisc",
        packageName = "com.regasoftware.udisc",
        // Must match the file type on APKMirror/UpToDown, or Morphe Manager won't link users there.
        // UDisc is only on UpToDown, as a split bundle.
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xEE7124,
        targets = listOf(
            AppTarget(version = "24.3.10"),
            AppTarget(version = "24.3.4"),
        ),
    )

    val COMPATIBILITY_PDGA_LIVE = Compatibility(
        name = "PDGA Live",
        packageName = "com.pdga.mobile",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x008E6F,
        targets = listOf(
            AppTarget(version = "1.10.1"),
        ),
    )
}
