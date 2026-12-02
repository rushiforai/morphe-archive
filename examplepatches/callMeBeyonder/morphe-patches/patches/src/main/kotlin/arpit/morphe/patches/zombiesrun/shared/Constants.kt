package arpit.morphe.patches.zombiesrun.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ZOMBIES_RUN = Compatibility(
        name = "Zombies, Run!",
        packageName = "com.sixtostart.zombiesrunclient",
        // APKPure ships Zombies, Run! as an XAPK split container: the base APK plus
        // arm64-v8a, xxhdpi, 17 locale splits and an install-time asset pack. The base
        // manifest declares `requiredSplitTypes="base__abi,base__density"` and
        // `com.android.vending.splits.required=true`, so a bare base APK is neither
        // installable nor runnable — the container has to be patched.
        //
        // Only the base APK carries DEX code (`classes.dex` + `classes2.dex`); the 20
        // splits contain resources and native support libraries only.
        apkFileType = ApkFileType.XAPK,
        // Blood red of `@color/color_main_red`, which `@color/color_primary` points at
        // (the app's brand colour).
        appIconColor = 0xBF0000,
        targets = listOf(
            AppTarget(
                // Version and versionCode as reported by the XAPK manifest.json and the
                // binary manifest of the base APK.
                version = "12.5.4",
                versionCode = 2036,
                // The APK declares `minSdkVersion 29`.
                minSdk = 29,
            )
        )
    )
}
