package app.ayufa.patches.simeji.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {

    /**
     * Simeji (Japanese keyboard + emoji) by Baidu Japan.
     *
     * Starting with 22.6, the native conversion engine (libbaiduime.so)
     * validates the app signing certificate via PackageManager from JNI
     * during JpImeShellInitialize(Context, ...). The
     * fixConversionEnginePatch wraps the Context passed to that call so
     * libbaiduime.so sees Baidu Japan's original signing certificate,
     * allowing conversion to keep working in re-signed 24.0.1 builds.
     * 24.0.1 is distributed as split APKs (XAPK), which Morphe Manager
     * merges automatically.
     */
    val COMPATIBILITY_SIMEJI = Compatibility(
        name = "Simeji",
        packageName = "com.adamrocker.android.input.simeji",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0033,
        signatures = setOf(
            // Baidu Japan signing certificate (SHA-256)
            "4e5a78c0450316e38afab3ecb6bac9932c095f2b34360c40129857b78657e24f"
        ),
        targets = listOf(
            AppTarget(
                version = "24.0.1",
                minSdk = 23
            )
        )
    )
}
