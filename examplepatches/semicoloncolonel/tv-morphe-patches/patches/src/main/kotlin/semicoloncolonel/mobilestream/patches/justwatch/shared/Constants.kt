package semicoloncolonel.mobilestream.patches.justwatch.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "JustWatch",
        packageName = "com.justwatch.justwatch",
        description = "The JustWatch streaming guide app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFBC500,
        targets = listOf(
            // Two Android TV builds of 26.43.8 exist: APKMirror's bundle (2643008, with
            // 32-bit and 64-bit splits) and the single 32-bit APK Google Play gives an
            // NVIDIA Shield (12643008). Both are listed so Morphe Manager accepts either.
            AppTarget(
                version = "26.43.8",
                versionCodes = mapOf(
                    SupportedAbi.ARMEABI_V7A to 12643008,
                    SupportedAbi.ARM64_V8A to 2643008,
                ),
            ),
            // Matched by version name alone, so both the APKMirror bundle and the
            // copy Google Play gives a Shield are accepted. Tested on an NVIDIA
            // Shield (Android 11) on 2026-11-16.
            AppTarget("26.44.5"),
            AppTarget("26.45.4", versionCode = 2645004),
            AppTarget("26.48.2", versionCode = 2648002),
            AppTarget("26.48.9", versionCode = 2648009),
            AppTarget("26.49.8", versionCode = 2649008),
        ),
        formFactor = FormFactor.TV,
    )
}
