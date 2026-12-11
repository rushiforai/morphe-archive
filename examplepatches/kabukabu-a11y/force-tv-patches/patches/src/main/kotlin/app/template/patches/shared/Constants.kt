package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ZANGETSU = Compatibility(
        name = "Zangetsu",
        packageName = "com.spyou.watch_app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B1B1F,
        targets = listOf(
            // Universal target: no version pin. The fingerprints anchor on
            // stable string literals in Zangetsu's own (unobfuscated) code,
            // so the patch is expected to keep working across app updates,
            // which Zangetsu ships frequently.
            AppTarget(
                version = null
            ),
            // Developed and verified against the official 2.3.6 arm64 build.
            AppTarget(
                version = "2.3.6"
            )
        )
    )

    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = "com.google.android.inputmethod.latin",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4888F4,
        targets = listOf(
            // The leanback (Android TV) build of Gboard. It shares the
            // phone build's package name, but only this variant
            // contains the TV keyboard UI; the phone build has no TV
            // interface at all. Pinning the exact leanback
            // versionName steers Morphe Manager's APK guidance to
            // this variant instead of the phone build.
            AppTarget(
                version = "14.5.08.646428777-tv_release-arm64-v8a"
            )
        )
    )
}
