package app.akkay.patches.filemanager

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

// Reads the app's own "Usage & diagnostics" opt-out preference.
object UsageDiagnosticsEnabledFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("usage_diagnostics")
)

// Device blocklist check that gates the Firebase Remote Config fetch.
object RemoteConfigSupportedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("LG-E615f")
)

object FirebaseAnalyticsInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("INIT_EVENT")
)

object RecordExceptionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
    strings = listOf("A null value was passed to recordException. Ignoring.")
)

// Has no string of its own, but its signature is unique within the class above.
object RecordTaggedExceptionFingerprint : Fingerprint(
    classFingerprint = RecordExceptionFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Throwable;")
)

object ShowDiagnosticsSettingFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("show_diagnostics_settings")
)

// Initializes PaymentActivity views and conditionally sets up Google Play Billing.
object PaymentActivityInitFingerprint : Fingerprint(
    definingClass = "Lcom/alphainventor/filemanager/activity/PaymentActivity;",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(
        "https://www.alphainventor.com/file-manager-plus-terms-of-service",
        "https://www.alphainventor.com/file-manager-plus-privacy-policy"
    )
)

// Checks whether the active license for a product category is a one-time (lifetime) purchase.
// Also directly invokes the primary isLicenseValid(String)Z method on the same LicenseManager class.
object IsOnetimeLicenseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("LICENSETOKEN IS NULL", "has premium:")
)

// Startup Google Play Billing connection & license sync in LicenseManager.
object BillingSyncFingerprint : Fingerprint(
    classFingerprint = IsOnetimeLicenseFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("NO CLASS DEF FOUND ERROR")
)

// Remote config gate for Google UMP consent flow (onboarding + home screen).
object ShowUmpConsentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("show_ump_consent")
)

// Google UMP ConsentInformation.requestConsentInfoUpdate(...) network call.
object UmpRequestConsentInfoFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "Landroid/app/Activity;" &&
            method.parameterTypes.drop(1).all { it.startsWith("L") } &&
            method.implementation?.instructions?.any {
                (it as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("Ljava/util/Queue;->add(") == true
            } == true
    }
)
