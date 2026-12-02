package io.github.kubkain.patches.rutube.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * RuTube target definition.
     *
     * Verified against ru.rutube.app 31.14.2-rustore taken off a device. That build
     * is a single base.apk (no split APKs), six dex files, and carries no Flutter or
     * React Native runtime.
     */
    val COMPATIBILITY_RUTUBE = Compatibility(
        name = "RuTube",
        packageName = "ru.rutube.app",
        apkFileType = ApkFileType.APK,
        // Close to the RUTUBE brand violet; tweak to match the real icon background.
        appIconColor = 0x7B2FF7,
        targets = listOf(
            // The build these patches were written and tested on. RuTube is not hosted
            // on apkmirror.com or uptodown.com (those only point at the app stores), so
            // in practice you get this exact apk by installing from RuStore and copying
            // it back off the device:
            //   adb shell pm path ru.rutube.app && adb pull <path>
            AppTarget(
                version = "31.14.2-rustore",
            ),
            // Later builds should keep working for as long as the ad SDK keeps its shape.
            AppTarget(
                version = null,
                isExperimental = true,
            ),
        ),
    )
}
