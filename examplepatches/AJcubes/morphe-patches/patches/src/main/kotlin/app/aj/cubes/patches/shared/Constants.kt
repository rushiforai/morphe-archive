package app.aj.cubes.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    const val LOCKMEOUT_PACKAGE_NAME = "com.teqtic.lockmeout"
    const val LOCKMEOUT_PREF_LOCATION_LISTS = "jsonListLocationLists"

    val LOCKMEOUT_COMPATIBILITY = Compatibility(
        name = "LockMeOut",
        packageName = "com.teqtic.lockmeout",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x98373A, // Matches standard launcher theme overlays
        targets = listOf(
            // Setting version to null allows it to dynamically scan and target any latest version
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )

    val MACRODROID_COMPATIBILITY = Compatibility(
        name = "MacroDroid",
        packageName = "com.arlosoft.macrodroid",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        targets = listOf(
            AppTarget(version = "6.3.6")
        )
    )

    val CRICBUZZ_COMPATIBILITY = Compatibility(
        name = "Cricbuzz",
        packageName = "com.cricbuzz.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1B5E20,
        targets = listOf(
            AppTarget(version = "16.13.01")
        )
    )

    val BEAKYNEWS_COMPATIBILITY = Compatibility(
        name = "Beaky News",
        packageName = "net.smartlauncher.beakynews",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4D658B,
        targets = listOf(
            AppTarget(version = "6.6 build 026")
        )
    )

    val COMPATIBILITY_EXAMPLE = Compatibility(
        name = "XYZ app", // App name as it appears in the Android launcher.
        packageName = "com.example.app",
        //
        // IMPORTANT: This declaration must match the file type on APKMirror/UpToDown.
        //
        // If this is declared as one type such as APK, but the file type on APKMirror/UpToDown
        // is different such as APKM or XAPK, then Morphe Manager will _not_ send the user
        // to APKMirror/UpToDown.
        apkFileType = ApkFileType.APK,
        // Icon color in Morphe Manager. Should be the background or primary color of the app icon.
        appIconColor = 0xFF0045,
        targets = listOf(
            // "version = null" means the patch works with the latest app target
            // and is expected to work with all future app targets.
            //
            // It is highly recommended to always include the exact app version you used to develop
            // your patches so users have a version 100% confirmed as working.
            //
            // It is highly preferred to use app versions that are
            // available on apkmirror.com or uptodown.com, as Morphe web-search will
            // redirect users to these sites. If an app version is not available
            // on ApkMirror or UpToDown, then the user is sent to Google search.
            AppTarget(
                version = "2.0.0"
            ),
            AppTarget(
                version = "1.0.2"
            )
        )
    )

    val COMPATIBILITY_EXAMPLE_2 = Compatibility(
        name = "XYZ app",
        packageName = "com.example.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00FF45, // Icon color in Morphe Manager. Usually the same color as the icon background.
        targets = listOf(
            // 'any' version supported experimentally.
            AppTarget(
                version = null,
                isExperimental = true
            ),
            // App version confirmed 100% working.
            AppTarget(
                version = "1.0.2"
            )
        )
    )

    // Version code restriction.
    // Required for certain apps that can have multiple architecture releases with the same
    // version name (1.0.1) but different version codes (584009457).
    val COMPATIBILITY_EXAMPLE_3 = Compatibility(
        name = "XYZ app",
        packageName = "com.example.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00FF45,
        targets = listOf(
            AppTarget(
                version = "1.0.5",
                // Required version code. If the user tries to patch a different version code
                // then Manager will warn they have the wrong original file.
                //
                // This declaration is only required when multiple architecture releases have the
                // same version code but only 1 specific version code works or has been well tested.
                // If there is only 1 release for each architecture file type, then it's best
                // not to declare this.
                //
                // If you are unsure, then do not include a version code declaration.
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 584009457,
                    SupportedAbi.ARMEABI_V7A to 584119423
                )
            )
        )
    )
}
