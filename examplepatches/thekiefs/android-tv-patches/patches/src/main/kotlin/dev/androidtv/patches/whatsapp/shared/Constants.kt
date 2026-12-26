package dev.androidtv.patches.whatsapp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    /**
     * WhatsApp 2.27.1.71 (version code 270107149), sideloaded on Android TV from a single APK
     * containing all ABIs.
     *
     * NVIDIA SHIELD (arm64-v8a), 2026-12-24: the USB-camera patch is verified on-device (video
     * calls work with the Logitech BRIO); the TV banner patch is still pending an on-device check.
     * Keep this target experimental until the banner patch is confirmed on-device.
     */
    val COMPATIBILITY = Compatibility(
        name = "WhatsApp",
        packageName = "com.whatsapp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x25D366,
        formFactor = FormFactor.TV,
        targets = listOf(
            AppTarget(
                version = "2.27.1.71",
                versionCode = 270107149,
                isExperimental = true,
                minSdk = 23,
                description = "Universal APK (arm64-v8a on the test SHIELD) run on Android TV with a USB camera.",
            )
        )
    )
}
