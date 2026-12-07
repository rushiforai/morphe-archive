package app.intothedead2.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared target metadata for **Into the Dead 2** (`com.pikpok.dr2.play`).
 *
 * When updating for a new game release:
 * 1. Verify all 12 native hex anchors in [app.intothedead2.patches.il2cpp.nativeIapStaticPatch]
 *    using `python3 scripts/verify-anchors.py intothedead2 <path-to-bundle-or-libil2cpp.so>`.
 * 2. Update [AppTarget.version] below (or append the new version if anchors remain identical).
 * 3. Test patching + cold boot on device; see `apps/intothedead2/README.md` for full update steps.
 */
object Constants {
    const val PACKAGE_NAME = "com.pikpok.dr2.play"
    const val TARGET_VERSION = "1.89.0"

    val COMPATIBILITY_INTO_THE_DEAD_2 = Compatibility(
        name = "Into the Dead 2",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x8B0000,
        targets = listOf(
            AppTarget(version = TARGET_VERSION)
        )
    )
}
