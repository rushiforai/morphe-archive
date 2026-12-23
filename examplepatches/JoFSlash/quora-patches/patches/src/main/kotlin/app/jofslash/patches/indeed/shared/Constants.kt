package app.jofslash.patches.indeed.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.indeed.android.jobsearch"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "eab047f15a75547e6193d92f394198aace931c15"

    val COMPATIBILITY_INDEED = Compatibility(
        name = "Indeed",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x003A9B,
        targets = listOf(
            AppTarget(version = "307.0.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
