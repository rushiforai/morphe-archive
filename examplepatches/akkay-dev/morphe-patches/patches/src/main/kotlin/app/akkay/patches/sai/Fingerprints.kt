package app.akkay.patches.sai

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// Synchronous SharedPreferences check for cached subscription entitlement ("has_active_subscription").
object HasActiveSubscriptionCachedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("has_active_subscription")
)

// Anchor class for PremiumSubscriptionStatus(isActive, plan, managementUrl).
object PremiumSubscriptionStatusToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("PremiumSubscriptionStatus(isActive=", ", plan=")
)

// RevenueCat CustomerInfo -> PremiumSubscriptionStatus mapper on the subscription manager.
object SubscriptionApplyCustomerInfoFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("SAI Premium", "lifetime", "monthly", "weekly")
)

// Fallback/reset method on the subscription manager that updates status StateFlows and persists cache.
object SubscriptionResetStatusFingerprint : Fingerprint(
    classFingerprint = SubscriptionApplyCustomerInfoFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Ljava/lang/Boolean;",
            name = "FALSE",
            opcode = Opcode.SGET_OBJECT
        ),
        literal(4, location = InstructionLocation.MatchAfterImmediately()),
        literal(0, location = InstructionLocation.MatchAfterImmediately()),
        methodCall(
            name = "<init>",
            parameters = listOf("Ljava/lang/Boolean;", "L", "I"),
            returnType = "V",
            location = InstructionLocation.MatchAfterImmediately()
        ),
        literal(0),
        methodCall(
            name = "<init>",
            parameters = listOf("Ljava/lang/Object;", "Z", "L", "B"),
            returnType = "V",
            location = InstructionLocation.MatchAfterImmediately()
        )
    )
)

// Anchor class for AdsConsentState (Ly7;) used by the app-wide ads consent StateFlow manager.
object AdsConsentStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("AdsConsentState(canRequestAds=")
)

// Initializes Google Mobile Ads Next-Gen SDK with the app's AdMob application ID.
object AdsSdkInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("ca-app-pub-6412462895177777~9827901208")
)

// Google UMP ConsentInformation.canRequestAds().
object UmpCanRequestAdsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("is_pub_misconfigured", "consent_status")
)

// Google UMP consent-update-success callback that loads and shows the GDPR consent form.
object UmpShowConsentFormFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("No available form can be built.")
)

// OneSignal SDK initialization in Application.onCreate().
object OneSignalInitFingerprint : Fingerprint(
    definingClass = "Lcom/mtv/sai/app/App;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("OneSignal initWithContext failed.")
)

// Anchor class for Google AppMeasurement / FirebaseAnalytics internal manager.
object FirebaseAnalyticsManagerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;", "Z", "Z"),
    strings = listOf("Data collection startup failed. No data will be collected.")
)

// FirebaseAnalytics internal logEvent dispatcher.
object FirebaseAnalyticsLogEventFingerprint : Fingerprint(
    classFingerprint = FirebaseAnalyticsManagerFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/os/Bundle;",
        "Z",
        "Z",
        "Ljava/lang/Long;",
        "Ljava/lang/Long;"
    )
)

// Anchor class for FirebaseCrashlytics wrapper.
object CrashlyticsGetInstanceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    strings = listOf("FirebaseCrashlytics component is not present.")
)

// FirebaseCrashlytics.recordException(Throwable).
object CrashlyticsRecordExceptionFingerprint : Fingerprint(
    classFingerprint = CrashlyticsGetInstanceFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;")
)

// Google Play Pairip license check entry point called at app startup.
object PairipCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

// Google Play Pairip license check initializer.
object PairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList()
)
