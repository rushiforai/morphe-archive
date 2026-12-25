package app.vectorbotmenu.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VECTOR = Compatibility(
        name = "Vector Free",
        packageName = "com.nekki.vector",
        apkFileType = ApkFileType.APKS,
        // Compatibility requires 0xRRGGBB format: the alpha byte must be 0x00
        // (an 0xFF-prefixed value fails init with "must be 0xRRGGBB format").
        appIconColor = 0x0B3D54,
        targets = listOf(
            // Version the patch anchors were verified against.
            AppTarget(
                version = "3.2.0"
            ),
            // Other versions may work if the anchors still match, but are untested:
            // the patch fails loudly instead of corrupting the game if they do not.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
