package semicoloncolonel.mobilestream.patches.alexa.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.requireNativeLibsPatch

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Amazon Alexa",
        packageName = "com.amazon.dee.app",
        description = "Amazon Alexa companion app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0094D8,
        targets = listOf(
            AppTarget("2.2.739222.0", versionCode = 967522205),
        )
    )

    // Alexa's native libraries are only in the ABI split, so a base.apk alone
    // would crash at launch. Every Alexa patch depends on this check.
    internal const val NATIVE_LIBRARY = "libalexamobilereactnative.so"
    internal val REQUIRE_NATIVE_LIBS = requireNativeLibsPatch("Amazon Alexa", NATIVE_LIBRARY)
}
