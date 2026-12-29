package app.template.patches.cricfy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// CRICFy TV 7.6 (versionCode 56) fingerprints.

internal object AppCashRavenEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/android/vending/App;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("cashraven_enabled"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean"),
    ),
)

internal object AppConsentFlowFingerprint : Fingerprint(
    definingClass = "Lcom/android/vending/App;",
    name = "f",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Z", "Ltz0;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/android/vending/App;", name = "d"),
        methodCall(definingClass = "Lcom/android/vending/App;", name = "b"),
        methodCall(definingClass = "Lio/cashraven/sdk/CashRaven;", name = "requestConsent"),
    ),
)

internal object AppConsentDeclineHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/android/vending/App;",
    name = "h",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Lio/cashraven/sdk/CashRaven;", name = "optOut"),
        methodCall(
            definingClass = "Lio/cashraven/sdk/CashRavenService\$Companion;",
            name = "stop",
        ),
    ),
)

internal object SplashConsentStartupFingerprint : Fingerprint(
    definingClass = "Lcom/android/vending/activities/Splash;",
    name = "b0",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lp30;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/android/vending/App;", name = "f"),
    ),
)

internal object MainActivityConsentMenuFingerprint : Fingerprint(
    definingClass = "Lan1;",
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/content/DialogInterface;", "I"),
    filters = listOf(
        methodCall(definingClass = "Lcom/android/vending/App;", name = "f"),
    ),
)

internal object CashRavenDeclineWrapperFingerprint : Fingerprint(
    definingClass = "Lio/cashraven/sdk/CashRaven;",
    name = "a",
    returnType = "Lrl3;",
    parameters = listOf(
        "Lio/cashraven/sdk/CashRaven;",
        "Lio/cashraven/sdk/CrConsentListener;",
        "Lio/cashraven/sdk/CrConsentResult;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lio/cashraven/sdk/CashRaven;",
            name = "requestConsent\$lambda\$4\$lambda\$3\$lambda\$2",
        ),
    ),
)

internal object CashRavenDeclineMapperFingerprint : Fingerprint(
    definingClass = "Lio/cashraven/sdk/CashRaven;",
    name = "requestConsent\$lambda\$4\$lambda\$3\$lambda\$2",
    returnType = "Lrl3;",
    parameters = listOf(
        "Lio/cashraven/sdk/CashRaven;",
        "Lio/cashraven/sdk/CrConsentListener;",
        "Lio/cashraven/sdk/CrConsentResult;",
    ),
    filters = listOf(
        methodCall(definingClass = "Luniffi/cr_android/CrShare;", name = "optOut"),
        methodCall(definingClass = "Luniffi/cr_android/CrShare;", name = "optIn"),
        methodCall(definingClass = "Lio/cashraven/sdk/CrConsentListener;", name = "onConsent"),
    ),
)

internal object CashRavenSwitchTableFingerprint : Fingerprint(
    definingClass = "Lio/cashraven/sdk/CashRaven\$WhenMappings;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lio/cashraven/sdk/CrConsentResult;", name = "values"),
        methodCall(definingClass = "Ljava/lang/Enum;", name = "ordinal"),
    ),
)

internal object CashRavenListenerSwitchTableFingerprint : Fingerprint(
    definingClass = "Lo9;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lio/cashraven/sdk/CrConsentResult;", name = "values"),
        methodCall(definingClass = "Ljava/lang/Enum;", name = "ordinal"),
    ),
)

internal object CashRavenListenerFingerprint : Fingerprint(
    definingClass = "Lkx1;",
    name = "onConsent",
    returnType = "V",
    parameters = listOf("Lio/cashraven/sdk/CrConsentResult;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/android/vending/App;", name = "h"),
        methodCall(definingClass = "Ltz0;", name = "invoke"),
    ),
)

internal object CashRavenListenerConstructorFingerprint : Fingerprint(
    definingClass = "Lkx1;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
)

internal object CashRavenServiceStartFingerprint : Fingerprint(
    definingClass = "Lio/cashraven/sdk/CashRavenService;",
    name = "onStartCommand",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Intent;", "I", "I"),
)

internal object CashRavenBootReceiverFingerprint : Fingerprint(
    definingClass = "Lio/cashraven/sdk/CrBootReceiver;",
    name = "onReceive",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
)

internal object AdMavenManagerFingerprint : Fingerprint(
    definingClass = "Lt6;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/app/Application;", "Landroid/content/SharedPreferences;", "Led1;"),
)

internal object AdMavenEligibilityFingerprint : Fingerprint(
    classFingerprint = AdMavenManagerFingerprint,
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Le5;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/System;", name = "currentTimeMillis"),
    ),
)

internal object SponsorBannerEnabledFingerprint : Fingerprint(
    classFingerprint = AdMavenManagerFingerprint,
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lt6;", name = "b"),
    ),
)

internal object SponsorBannerRenderFingerprint : Fingerprint(
    classFingerprint = AdMavenManagerFingerprint,
    name = "f",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/widget/LinearLayout;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/webkit/WebView;", name = "setWebViewClient"),
    ),
)

internal object SponsorGateDispatcherFingerprint : Fingerprint(
    classFingerprint = AdMavenManagerFingerprint,
    name = "j",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lcom/android/vending/activities/MainActivity;", "Ljava/lang/String;", "Lrz0;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/cricfytv/sports/databinding/UnlockDilaogBinding;", name = "inflate"),
    ),
)

internal object MainActivityStartupPromosFingerprint : Fingerprint(
    definingClass = "Lcom/android/vending/activities/MainActivity;",
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("dialog_alert"),
        methodCall(definingClass = "Lcom/cricfytv/sports/databinding/DialogTgJoinBinding;", name = "inflate"),
        string("fullTries"),
        methodCall(definingClass = "Lcom/cricfytv/sports/databinding/CustomAdFullBinding;", name = "inflate"),
    ),
)

internal object PromoMessageLoaderFingerprint : Fingerprint(
    definingClass = "Ly82;",
    name = "R",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lcom/cricfytv/sports/databinding/MessageLyBinding;"),
    filters = listOf(
        string("message"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getString"),
    ),
)

internal object EnvironmentSnifferCheckFingerprint : Fingerprint(
    definingClass = "Ly82;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lt9;"),
    filters = listOf(
        string("UmVxYWJsZQ=="),
        string("SHR0cCBDYW5hcnk="),
        string("YXBwLmdyZXlzaGlydHMuc3NsY2FwdHVyZQ=="),
    ),
)

internal object SplashEnvironmentGateFingerprint : Fingerprint(
    definingClass = "Lcom/android/vending/activities/Splash;",
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("com.cricfytv.sports"),
        string("999"),
        methodCall(definingClass = "Ly82;", name = "v"),
        methodCall(definingClass = "Ly82;", name = "e"),
        methodCall(definingClass = "Landroid/app/Activity;", name = "finishAffinity"),
    ),
)

internal object SplashUpdateObserverFingerprint : Fingerprint(
    definingClass = "Lp63;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("forceUpdate"),
        methodCall(definingClass = "Landroid/os/BaseBundle;", name = "putBoolean"),
        methodCall(definingClass = "Landroidx/fragment/app/Fragment;", name = "setArguments"),
    ),
)

internal object PushNotificationHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/android/vending/helpers/PushService;",
    name = "c",
    returnType = "V",
    parameters = listOf("Las2;"),
    filters = listOf(
        string("PUSH_RC"),
        methodCall(definingClass = "Landroid/content/SharedPreferences\$Editor;", name = "apply"),
        string("rtstv"),
        string("android.intent.action.VIEW"),
    ),
)
