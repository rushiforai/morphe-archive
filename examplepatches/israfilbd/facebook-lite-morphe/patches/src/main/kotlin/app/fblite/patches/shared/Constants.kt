package app.fblite.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException

object Constants {
    private const val VERSION = "544.0.0.11.106"

    val COMPATIBILITY_FACEBOOK_LITE = Compatibility(
        name = "Facebook Lite",
        packageName = "com.facebook.lite",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1877F2,
        targets = listOf(AppTarget(version = VERSION))
    )

    /**
     * Stops a patch that replaces obfuscated classes from applying to another build, even when the version check
     * is turned off. The names belong to unrelated classes there, and the app crashes with a VerifyError.
     */
    fun BytecodePatchContext.requireSupportedFacebookLite() {
        val version = packageMetadata.versionName
        if (version != VERSION) {
            throw PatchException("This patch supports only Facebook Lite $VERSION, not $version. Turn it off.")
        }
    }
}
