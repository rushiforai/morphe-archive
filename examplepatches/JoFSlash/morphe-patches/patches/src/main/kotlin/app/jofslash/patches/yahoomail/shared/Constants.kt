package app.jofslash.patches.yahoomail.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.yahoo.mobile.client.android.mail"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "bef32362c09f50807e025fad8e1f78a8c34a3805"

    val COMPATIBILITY_YAHOO_MAIL = Compatibility(
        name = "Yahoo Mail",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x6001D2,
        targets = listOf(
            AppTarget(version = "26.49.3"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
