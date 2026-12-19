package dev.senatorhaa.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    /** Package name of Google Clock, shared by the phone and the Wear OS app. */
    const val ORIGINAL_PACKAGE_NAME = "com.google.android.deskclock"

    /**
     * Package name of the patched apps. The phone and the watch app must use the same name and the
     * same signing key, because the Wear OS Data Layer only connects apps that match in both.
     */
    const val CLONE_PACKAGE_NAME = "dev.senatorhaa.clocksync"

    val COMPATIBILITY_CLOCK_PHONE = Compatibility(
        name = "Clock",
        packageName = ORIGINAL_PACKAGE_NAME,
        description = "Google Clock for phones.",
        // APKMirror has the phone app as a bundle (base + density split).
        apkFileType = ApkFileType.APKM,
        // The launcher icon background layer is white.
        appIconColor = 0xFFFFFF,
        signatures = setOf("7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053"),
        targets = listOf(
            // Tested on a Pixel 10 Pro XL. The app has no native code, so one version code covers all ABIs.
            AppTarget(version = "9.3 (1033234942)", versionCode = 76133281, minSdk = 32),
        ),
        formFactor = FormFactor.MOBILE,
    )

    val COMPATIBILITY_CLOCK_WATCH = Compatibility(
        name = "Clock",
        packageName = ORIGINAL_PACKAGE_NAME,
        description = "Google Clock for Wear OS.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFFFFF,
        signatures = setOf("f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83"),
        targets = listOf(
            // Tested on a OnePlus Watch 4 (Wear OS 6).
            AppTarget(
                version = "6.12.195.877790408",
                versionCodes = mapOf(SupportedAbi.ARMEABI_V7A to 60326770),
                minSdk = 36,
            ),
        ),
        formFactor = FormFactor.WEARABLE,
    )
}
