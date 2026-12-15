package app.zdrgon.patches.imagesearchclassic.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {

    val COMPATIBILITY_IMAGE_SEARCH_CLASSIC = Compatibility(
        name = "Image Search Classic",
        packageName = "com.freresmensah.imagesearch_classic",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x3F51B5,
        targets = listOf(AppTarget("1.1.6")),
    )
}
