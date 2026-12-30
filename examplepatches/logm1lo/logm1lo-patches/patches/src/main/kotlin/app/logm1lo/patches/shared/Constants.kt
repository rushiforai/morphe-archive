package app.logm1lo.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val COMPATIBILITY_CALISTREE = Compatibility(
    name = "Calistree",
    packageName = "com.calistree.calistree",
    appIconColor = 0x4CAF50,
    apkFileType = ApkFileType.APK,
    targets = listOf(
        AppTarget(version = "5.8.5"),
        AppTarget(version = "5.9.1"),
        AppTarget(version = "5.10.3"),
        AppTarget(version = "6.1.5"),
        AppTarget(version = "6.1.6"),
        AppTarget(version = "6.1.7"),
        AppTarget(version = "6.2.4"),
        AppTarget(version = "6.2.5"),
    )
)

val COMPATIBILITY_CUBESOLVER = Compatibility(
    name = "Cube Solver",
    packageName = "com.jeffprod.cubesolver",
    appIconColor = 0x4CAF50,
    apkFileType = ApkFileType.APK,
    targets = listOf(
        AppTarget(version = "5.0.3"),
    )
)

val COMPATIBILITY_MTOOLS = Compatibility(
    name = "MTools",
    packageName = "tk.toolkeys.mtools",
    appIconColor = 0x4CAF50,
    apkFileType = ApkFileType.APKS,
    targets = listOf(
        AppTarget(version = "20261126_R1"),
    )
)
