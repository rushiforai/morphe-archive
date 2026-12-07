package app.artur9010.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Glovo ships as an XAPK on APKPure (base APK plus ABI and density splits).
     *
     * The patches below target obfuscated class names, which R8 renames on every release, so the
     * compatibility is pinned to the exact version and version code the patches were written for.
     */
    val COMPATIBILITY_GLOVO = Compatibility(
        name = "Glovo",
        packageName = "com.glovo",
        description = "Food, groceries and courier delivery",
        apkFileType = ApkFileType.XAPK,
        // Background color of the Glovo launcher icon.
        appIconColor = 0xFFC333,
        targets = listOf(
            AppTarget(version = "2026.49.0", versionCode = 430120),
        ),
    )

    /**
     * Anker Make (eufyMake) ships as an XAPK with the arm64 split holding `libapp.so`.
     *
     * The app is written in Flutter and its DEX is encrypted by the Ijiami (爱加密) packer, so
     * there is no smali to target. The patches edit the manifest and patch string literals in the
     * Dart AOT snapshot, which is why the version is pinned to the build they were verified on.
     */
    val COMPATIBILITY_EUFYMAKE = Compatibility(
        name = "Anker Make",
        packageName = "com.oceanwing.FDMPrint",
        description = "Control and print with Anker Make UV and 3D printers",
        apkFileType = ApkFileType.XAPK,
        // Background color of the Anker Make launcher icon.
        appIconColor = 0x1C1C1E,
        targets = listOf(
            AppTarget(version = "v5.1.0_9454", versionCode = 9454),
        ),
    )
}
