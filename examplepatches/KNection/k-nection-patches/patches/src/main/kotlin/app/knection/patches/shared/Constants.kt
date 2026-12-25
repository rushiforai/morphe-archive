package app.knection.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_YAHOO_MAIL = Compatibility(
        name = "Yahoo Mail",
        packageName = "com.yahoo.mobile.client.android.mail",
        // The app has to come as a bundle (APKS or APKM), because the plain APK on APKMirror only shows
        // Yahoo's website (see WebsiteBuild.kt). This does not change the download page, versionCodes below does.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6001D2, // Yahoo purple.
        targets = listOf(
            // The patch looks for ad code by package and method name instead of by
            // obfuscated names, so it is not tied to one app version.
            AppTarget(
                version = "26.49.3",
                // Morphe Manager looks up the download page by the build number for the phone's architecture.
                // On APKMirror, 2005680 is both the website APK and the right bundle, and the lookup picks the
                // website APK. 2005690 is only the real app, and opens APKCube (Android 10 and newer). Any number listed here is accepted for patching,
                // so the bundle from APKMirror still works.
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 2005690,
                    SupportedAbi.ARMEABI_V7A to 2005680,
                    SupportedAbi.X86_64 to 2005680,
                    SupportedAbi.X86 to 2005680
                ),
                minSdk = 29,
                description = "Use the APKS or APKM file, not the plain APK"
            ),
            // Any other version may work, but has not been tested.
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 29
            )
        )
    )
}
