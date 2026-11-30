package dev.hyzor.patches.projectivy.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    // Projectivy publishes the same 4.74 code in two containers:
    //
    //  - the GitHub universal APK (spocky/miproja1,
    //    ProjectivyLauncher-4.74-c101-xda-release.apk, all four ABIs, minSdk 23), and
    //  - the APKMirror APKM (base.apk + arm64-v8a/xhdpi splits, Android 10+ / minSdk 29).
    //
    // `ApkFileType` is part of `Compatibility`, so one declaration cannot cover both.
    // The two builds do not share R8 names, which is why every fingerprint anchors on
    // structure (return types, parameters, string literals, field accesses) rather than on
    // obfuscated class or method names. Both were resolved for 4.74.
    private val TARGET_4_74 = AppTarget(version = "4.74", versionCode = 101)

    val PROJECTIVY_APK = Compatibility(
        name = "Projectivy Launcher",
        packageName = "com.spocky.projengmenu",
        apkFileType = ApkFileType.APK,
        formFactor = FormFactor.TV,
        appIconColor = 0xF08029,
        targets = listOf(TARGET_4_74),
    )

    /** The APKMirror bundle: `base.apk` plus arm64-v8a and xhdpi splits. */
    val PROJECTIVY_APKM = Compatibility(
        name = "Projectivy Launcher",
        packageName = "com.spocky.projengmenu",
        apkFileType = ApkFileType.APKM,
        formFactor = FormFactor.TV,
        appIconColor = 0xF08029,
        targets = listOf(TARGET_4_74),
    )
}
