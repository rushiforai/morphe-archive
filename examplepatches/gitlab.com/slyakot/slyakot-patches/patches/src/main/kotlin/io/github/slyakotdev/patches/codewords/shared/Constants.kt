package io.github.slyakotdev.patches.codewords.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CODEWORDS = Compatibility(
        name = "Codewords",
        packageName = "net.lrstudios.codewords",
        apkFileType = ApkFileType.XAPK,
        // Centre colour of the app icon (dark blue lettering on the white
        // ic_launcher_background).
        appIconColor = 0x214677,
        targets = listOf(
            AppTarget(
                version = "4.12",
            ),
        ),
    )
}
