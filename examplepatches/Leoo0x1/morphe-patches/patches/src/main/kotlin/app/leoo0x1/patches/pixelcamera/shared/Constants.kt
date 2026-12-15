package app.leoo0x1.patches.pixelcamera.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    /**
     * Pixel Camera 11.3.038 for Android.
     *
     * The APKM ships as a split bundle (base + feature/asset modules), which the
     * patcher merges. The version requires Android 17 (SDK 37).
     */
    val COMPATIBILITY_PIXEL_CAMERA = Compatibility(
        packageName = "com.google.android.GoogleCamera",
        name = "Pixel Camera",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4285F4, // Google blue.
        targets = listOf(
            AppTarget(
                version = "11.3.038.1034874806.21",
                minSdk = 37
            )
        )
    )
}
