package app.zdrgon.patches.digitaltoprintable.misc

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object IsPremiumUserFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/SubscriptionManager;",
    name = "isPremiumUser",
    strings = listOf("premium_user_id"),
)

object IntegrityCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    definingClass = "Lbc;",
    name = "b",
)

object VerifyDocOriginFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    definingClass = "Lcom/educate/pdfconverter/PDFConverterUtil;",
    name = "verifyDocOrigin",
    strings = listOf("SHA-256"),
)

object SetPremiumStatusFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z", "J"),
    accessFlags = listOf(AccessFlags.PRIVATE),
    definingClass = "Lcom/educate/pdfconverter/SubscriptionManager;",
    name = "setPremiumStatus",
    strings = listOf("premium_user_id"),
)

object CheckSubscriptionStatusFromFirebaseFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/SubscriptionManager;",
    name = "checkSubscriptionStatusFromFirebase",
)

object CheckSubscriptionExpirationFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/SubscriptionManager;",
    name = "checkSubscriptionExpiration",
)

object RevenueCatManagerConstructorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    definingClass = "Lfs2;",
    name = "<init>",
)

object RevenueCatCustomerInfoFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/CustomerInfo;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    definingClass = "Lfs2;",
    name = "l",
    strings = listOf("premium"),
)

object RevenueCatLogoutFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    definingClass = "Lfs2;",
    name = "f",
    strings = listOf("rc_purchase_state"),
)

object SubscriptionDataIsActiveFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/models/SubscriptionData;",
    name = "isActive",
)

object SubscriptionDataIsCurrentlyActiveFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/models/SubscriptionData;",
    name = "isCurrentlyActive",
)

object InitializeLicenseCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck"
)

object ProcessResponseFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
    accessFlags = listOf(AccessFlags.PRIVATE),
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse"
)

object StartPaywallActivityFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
    accessFlags = listOf(AccessFlags.PRIVATE),
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity"
)

object StartErrorDialogActivityFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startErrorDialogActivity"
)

object AnalyticsInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/analytics/AnalyticsTelemetry;",
    name = "init",
)

object AnalyticsInitNoArgFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/analytics/AnalyticsTelemetry;",
    name = "init",
)

object AnalyticsTrackFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/analytics/AnalyticsTelemetry;",
    name = "track",
)

object AnalyticsTrackParamFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Object;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/analytics/AnalyticsTelemetry;",
    name = "track",
)

object AnalyticsTrackMapFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/analytics/AnalyticsTelemetry;",
    name = "track",
)

object AnalyticsForceFlushFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/educate/pdfconverter/analytics/AnalyticsTelemetry;",
    name = "forceFlush",
)

object InstallAttributionCaptureFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    definingClass = "Lcom/educate/pdfconverter/analytics/InstallAttributionCapture;",
    name = "captureIfFirstLaunch",
)

object InstallAttributionSyncFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    definingClass = "Lcom/educate/pdfconverter/analytics/InstallAttributionCapture;",
    name = "syncPendingAttribution",
)
