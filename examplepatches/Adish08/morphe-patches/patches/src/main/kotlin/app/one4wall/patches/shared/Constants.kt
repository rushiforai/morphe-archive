package app.one4wall.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "one4studio.wallpaper.one4wall"

    val ONE4WALL = Compatibility(
        name = "One4Wall",
        packageName = PACKAGE_NAME,
        // Prefer .apks; non-required also allows .xapk bundles (e.g. from APKPure).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x12102A,
        targets = listOf(
            AppTarget(version = "5.2.44", description = "Verified build for this proof of concept"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
