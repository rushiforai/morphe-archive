package app.patches.drwolf

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val SUBSCRIPTION_STATE =
        "Lcom/chess/chesscoach/SubscriptionState;"

    val COMPATIBILITY = Compatibility(
        name = "Dr. Wolf",
        packageName = "com.chess.chesscoach",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3F51B5,
        targets = listOf(AppTarget(version = "1.59.0", versionCode = 1543, minSdk = 21)),
    )
}
