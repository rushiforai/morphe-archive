package arpit.morphe.patches.calisteniapp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Only the arm64-v8a build of 26.11.0 (442) is supported: the patch locates a
     * pool slot in the Dart snapshot, and the snapshot layout differs per version
     * and ABI (26.11.1 armeabi-v7a uses a different pool slot, unverified).
     */
    val COMPATIBILITY_CALISTENIAPP = Compatibility(
        name = "Calisteniapp",
        packageName = "me.inakitajes.calisteniapp",
        // The container is a split bundle; the base APK is not installable alone.
        apkFileType = ApkFileType.XAPK,
        // Warm orange of the launcher icon artwork.
        appIconColor = 0xE65100,
        targets = listOf(
            AppTarget(
                version = "26.11.0",
                versionCode = 442,
                minSdk = 29,
            )
        )
    )
}
