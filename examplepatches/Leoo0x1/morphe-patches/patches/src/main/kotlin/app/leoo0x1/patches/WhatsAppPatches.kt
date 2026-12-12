package app.leoo0x1.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val WHATSAPP_PACKAGE = "com.whatsapp"

/**
 * SHA-1 of WhatsApp's original certificate (CN=Brian Acton, WhatsApp Inc.). WhatsApp has since rotated to a newer key
 * for Android 13+, but Android still reports the oldest certificate of a rotated app in `PackageInfo.signatures`, which
 * is what Play services and Firebase Installations send to Google.
 */
internal const val WHATSAPP_SIGNATURE_SHA1 = "38a0f7d505fe18fec64fbf343ecaaaf310dbd799"

internal val whatsApp = Compatibility(
    packageName = WHATSAPP_PACKAGE,
    name = "WhatsApp",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x25D366,
    targets = listOf(AppTarget(
        version = "2.26.48.78",
        versionCode = 264807811,
        minSdk = 23
    ))
)
