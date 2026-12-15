package app.musescore.patches.protection

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * PairIP entry point, called from com.pairip.application.Application.attachBaseContext:
 * compares the SHA-256 of the installed certificate with the stock one and throws
 * SignatureTamperedException when they differ, which kills a re-signed build.
 */
object SignatureCheckVerifyFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

/**
 * Play licensing check (com.android.vending.licensing.ILicensingService), also
 * invoked from Application.attachBaseContext. On a sideloaded build the service
 * is not available and the client retries, then shuts the process down.
 */
object LicenseClientCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)
