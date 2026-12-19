package app.chess.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

/** Chess.com 4.10.36-googleplay & 4.10.38-googleplay, verified directly from APK DEX. */
object Constants {
    const val PACKAGE = "com.chess"

    val COMPATIBILITY_CHESS = Compatibility(
        name = "Chess",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x7FA650,
        targets = listOf(
            AppTarget(version = "4.10.38-googleplay"),
            AppTarget(version = "4.10.36-googleplay"),
        ),
    )
}
