package app.truesurf.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared target metadata for **True Surf** (`com.trueaxis.truesurf`).
 *
 * When updating for a new app version:
 * 1. Verify the 3 ARM64 native anchors in `libtrueaxis.so` using:
 *    `python3 scripts/verify-anchors.py truesurf <path-to-apkm-or-libtrueaxis.so>`
 * 2. Update [TARGET_VERSION] below once verified.
 * 3. See `apps/truesurf/README.md` for full disassembly & update instructions.
 */
object Constants {
    const val PACKAGE_NAME = "com.trueaxis.truesurf"
    const val TARGET_VERSION = "1.2.32"

    val COMPATIBILITY_TRUE_SURF = Compatibility(
        name = "True Surf",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0099CC,
        targets = listOf(
            AppTarget(version = TARGET_VERSION)
        )
    )
}
