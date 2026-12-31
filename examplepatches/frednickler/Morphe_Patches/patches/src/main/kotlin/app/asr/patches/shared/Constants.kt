package app.asr.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared target metadata for **ASR Voice Recorder** (`com.nll.asr`).
 *
 * Fingerprints target unobfuscated SKU/log strings rather than R8-obfuscated class names,
 * surviving R8 renaming across app updates.
 *
 * See `apps/asr/README.md` for full update instructions.
 */
object Constants {
    const val PACKAGE_NAME = "com.nll.asr"
    const val TARGET_VERSION = "555-arm64-v8a"

    val COMPATIBILITY_ASR = Compatibility(
        name = "ASR Voice Recorder",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xD32F2F,
        targets = listOf(
            AppTarget(version = TARGET_VERSION),
        ),
    )
}
