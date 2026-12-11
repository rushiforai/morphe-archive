package app.jaydenlu.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * LINE (jp.naver.line.android). LINE ships as a split app bundle, so the file type is APKM.
     *
     * 26.14.0 is the version the other LINE patch bundles pin. The font patch edits resources
     * only and reads no obfuscated name, so it also allows any other version as experimental.
     */
    val COMPATIBILITY_LINE = Compatibility(
        name = "LINE",
        packageName = "jp.naver.line.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x06C755, // LINE brand green.
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true,
            ),
            AppTarget(
                version = "26.14.0",
            ),
        ),
    )

    /**
     * Gboard (com.google.android.inputmethod.latin), the version GboardWu (Gboard Patches 5.0.1)
     * supports, so both sources can patch one APK. Other versions are experimental: the emoji
     * patch finds its code by what it does, not by obfuscated names.
     */
    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = "com.google.android.inputmethod.latin",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1A73E8, // Gboard blue.
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true,
            ),
            AppTarget(
                version = "18.8.3.1022711984-release-arm64-v8a",
            ),
        ),
    )
}
