package me.toidicakhia.patches.proxyman

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * LicenseEntitlement.toString(), which prints the entitlement's premium flag,
 * active plan and status. The obfuscated data class name changes between
 * builds, so match the generated toString() by its output strings.
 */
internal object LicenseEntitlementToStringFingerprint : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf(
        "LicenseEntitlement(isPremium=",
        ", activePlan=",
        ", status=",
    ),
)

internal object ProxymanAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/proxyman/proxymanandroid/ProxymanApp;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal object ProxymanSettingsPrefsFingerprint : Fingerprint(
    definingClass = "Lha/c;",
    name = "<init>",
    parameters = listOf("Lcom/proxyman/proxymanandroid/ProxymanApp;"),
    returnType = "V",
    strings = listOf("analytics_enabled", "crash_report_enabled"),
)

internal object ProxymanAnalyticsToggleFingerprint : Fingerprint(
    definingClass = "Lsa/o7;",
    name = "invoke",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    strings = listOf("analytics_enabled", "crash_report_enabled"),
)

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/proxyman/proxymanandroid/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal object MainActivityOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/proxyman/proxymanandroid/MainActivity;",
    name = "onStart",
    parameters = emptyList(),
    returnType = "V",
)

internal object ProxymanRootComposableFingerprint : Fingerprint(
    definingClass = "Lva/l3;",
    name = "a",
    parameters = listOf(
        "Lgb/c;",
        "Led/a;",
        "Ljava/lang/String;",
        "Led/a;",
        "Le1/s;",
        "I",
    ),
    returnType = "V",
)

internal object ProxymanMoreRowsFingerprint : Fingerprint(
    definingClass = "Lya/w1;",
    name = "l",
    parameters = List(19) { "Led/a;" } + listOf("Lya/f5;", "Lya/a2;", "Le1/s;", "I"),
    returnType = "V",
    strings = listOf("Proxyman PRO", "Manage Subscription", "Certificates"),
)

internal object ProxymanRateRowsFingerprint : Fingerprint(
    definingClass = "Lya/c2;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
    strings = listOf("Enjoy using Proxyman?", "Report Bug via Email"),
)

internal object ProxymanMoreRowClickFingerprint : Fingerprint(
    definingClass = "Lya/u4;",
    name = "invoke",
    parameters = emptyList(),
    returnType = "Ljava/lang/Object;",
)

internal object ProxymanBillingEventEmitFingerprint : Fingerprint(
    definingClass = "La1/f8;",
    name = "emit",
    parameters = listOf("Ljava/lang/Object;", "Luc/c;"),
    returnType = "Ljava/lang/Object;",
)

internal object ProxymanBillingStateEmitFingerprint : Fingerprint(
    definingClass = "La6/h;",
    name = "emit",
    parameters = listOf("Ljava/lang/Object;", "Luc/c;"),
    returnType = "Ljava/lang/Object;",
)

internal object ProxymanAutoPaywallFingerprint : Fingerprint(
    definingClass = "Lx9/b;",
    name = "c",
    parameters = listOf("Lx9/o1;", "J"),
    returnType = "V",
)

internal object ProxymanBlackFridayFingerprint : Fingerprint(
    definingClass = "Lx9/n;",
    name = "c",
    parameters = listOf("Lx9/o1;", "J"),
    returnType = "V",
)
