package me.toidicakhia.patches.azota

import me.toidicakhia.patches.shared.Constants

/**
 * Shared metadata constants for Azota Student (`azt.azt`) patches.
 *
 * Target builds: Azota Student 9.7.3 (versionCode 125, minSdk 27) and 9.7.2 (versionCode 124,
 * minSdk 27), distributed as XAPK bundles containing `azt.azt.apk`, `config.arm64_v8a.apk`,
 * `config.xxhdpi.apk`, `config.en.apk`, and `config.vi.apk`.
 */
object AzotaConstants {
    const val PACKAGE_NAME = "azt.azt"
    const val ORIGINAL_CERT_SHA1 = "4dd44e7559fee08dbee6be77f2c1348bd0c33c26"

    /**
     * Firebase API key embedded in Azota Student 9.7.2 (Firebase project `1003853726747`,
     * app `80c725959279494c1424be`). The 9.7.3 APK publishes the literal placeholder
     * [REDACTED_FIREBASE_API_KEY] instead; the "Fix Firebase API key" patch swaps in this
     * project key at the Firebase Auth URL builder.
     */
    const val FIREBASE_PROJECT_API_KEY = "AIzaSyCWkdtZ69PPywDclhxnDbpUkySQAMP7juw"
    const val REDACTED_FIREBASE_API_KEY = "***REMOVED***"

    val COMPATIBILITY = Constants.AZOTA_COMPATIBILITY
}
