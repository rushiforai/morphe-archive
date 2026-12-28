package dev.hyzor.patches.solidexplorer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** The licence state enum. R8 keeps the class name in every build, but not its field names. */
    const val LICENSE_STATE = "Lpl/solidexplorer/licensing/LicenseState;"

    /** Solid Explorer's `Application` subclass, which owns the analytics switch. */
    const val SE_APP = "Lpl/solidexplorer/SEApp;"

    // Each version names the type of its best file. `_REQUIRED` steers Morphe's download link (see the handbook).

    /** The latest stable. Uptodown's XAPK includes the FTP Server and cloud modules; APKMirror's APKM doesn't. */
    val SOLID_EXPLORER_STABLE = Compatibility(
        name = "Solid Explorer",
        packageName = "pl.solidexplorer2",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x039BE5,
        targets = listOf(
            AppTarget(
                version = "3.6.9",
                versionCode = 306091,
                minSdk = 23,
                description = "Use Uptodown's file to include FTP Server, pCloud, S3 and WebFS",
            ),
        ),
    )

    /** The newer beta. */
    val SOLID_EXPLORER_BETA = Compatibility(
        name = "Solid Explorer",
        packageName = "pl.solidexplorer2",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x039BE5,
        targets = listOf(
            AppTarget(
                version = "3.7.3b",
                versionCode = 307031,
                minSdk = 29,
                description = "APKMirror's file lacks FTP Server, pCloud, S3 and WebFS",
            ),
        ),
    )
}
