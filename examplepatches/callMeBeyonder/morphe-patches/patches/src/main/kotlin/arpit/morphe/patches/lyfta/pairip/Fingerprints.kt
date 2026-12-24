package arpit.morphe.patches.lyfta.pairip

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `com.pairip.SignatureCheck.verifyIntegrity(Context)`
 * (`analysis/lyfta/smali/classes/com/pairip/SignatureCheck.smali:34-134`).
 *
 * Hashes the APK signing certificate with SHA-256 and throws
 * `SignatureCheck$SignatureTamperedException` ("Apk signature is invalid.") when it
 * matches neither the stored Play digest nor the test/known digests. Called from
 * `com.pairip.application.Application.attachBaseContext`.
 */
object SignatureCheckVerifyIntegrityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Apk signature is invalid.", "Signature check ok"),
)

/**
 * Matches `com.pairip.licensecheck.LicenseClient.checkLicense(Context)`
 * (`analysis/lyfta/smali/classes/com/pairip/licensecheck/LicenseClient.smali:545-595`).
 *
 * On a `NOT_LICENSED` verdict the PairIP paywall is opened and an app shutdown is
 * scheduled (`LicenseClient$1.run` -> `System.exit(0)`). Called from
 * `com.pairip.application.Application.attachBaseContext` and
 * `LicenseContentProvider.onCreate`.
 */
object LicenseClientCheckLicenseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "Cannot check license with null context.",
        "Skipping license check in isolated process.",
    ),
)
