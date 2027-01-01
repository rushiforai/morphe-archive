package app.notknownn.patches.youcut

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// ============================================================
// PATCH A - Enable pro
// ============================================================

// BillingPreferences.d(Context)Z - the single local entitlement read (101 invoke sites / 63 classes).
// The three literals only coexist inside this one method:
//   "SubscribePro" (billing/c.d only, of the files that carry "...trimmer.vip"),
//   "com.camerasideas.trimmer.vip" (billing/b, billing/c, SkuDefinition),
//   "SubscribeProOfHw" (r0, SettingActivity, billing/c, hh/b, ua/O).
// Intersection = billing/c.d(). The shape filter makes an obfuscated rename of the class or method
// irrelevant - only the literals and the (Context) -> boolean signature are used.
object ProEntitlementFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "SubscribePro",
        "com.camerasideas.trimmer.vip",
        "SubscribeProOfHw",
    ),
)

// Fallback anchor if a future build drops one of the three literals from the method body.
// The two MMKV one-time-unlock SKUs + the Huawei SKU appear together only in billing/c.d and
// hh/b.a; the (Context) -> Z shape excludes hh/b.a, whose descriptor is ()Ljava/util/Map;.
object ProEntitlementFallbackFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "SubscribeProOfHw",
        "com.camerasideas.trimmer.fup",
        "com.camerasideas.trimmer.redeem",
    ),
)

// BannerAds.b(ViewGroup, String)V - the only banner entry point, and the one place where the pro
// hook is provably not enough (2 of its 5 call sites consult neither AdDeploy nor billing/c.d).
// "app_ad_info_list" occurs exactly once in the whole APK, inside this method body
// (1.731.1227: smali_classes3/com/camerasideas/mobileads/d.smali; 1.730.1226: mobileads/c).
object BannerLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;", "Ljava/lang/String;"),
    strings = listOf("app_ad_info_list"),
)

// Fallback anchor: "banner_refresh_time_millis" and "view_binder" both live in the same method
// body (c.smali:676 / :649); the ViewGroup+String shape excludes the other literal owner.
object BannerLoadFallbackFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;", "Ljava/lang/String;"),
    strings = listOf("banner_refresh_time_millis", "view_binder"),
)

// ============================================================
// PATCH B - Disable telemetry
// ============================================================

// UtAnalyticsFirebaseImpl.a(Bundle, String)V - the app's GA4 event sink.
// "FirebaseCrashlytics init failed" occurs twice in the whole APK, both in fi.1/a (the early-out
// branch of a() at :196 and of b() at :254). The parameter list separates the two unambiguously,
// so the obfuscated class name "di" and the rewritten method names are never anchors.
object AnalyticsEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
    strings = listOf("FirebaseCrashlytics init failed"),
)

// UtAnalyticsFirebaseImpl.b(UtAnalyticsException)V - the app's Crashlytics recordException bridge.
object AnalyticsExceptionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/yuvcraft/code/analytics/UtAnalyticsException;"),
    strings = listOf("FirebaseCrashlytics init failed"),
)

// ISFirebaseListener.a(String, Object[], Object[])V (1.731.1227; 1.730.1226 had a leading Context
// parameter) is a SECOND, independent GA4 sink that writes straight to FirebaseAnalytics ->
// zzy(event, bundle), bypassing fi.1/a entirely. Identified structurally: the only two methods in
// the APK that reach zzy() are fi.1/a.a (via the field) and this one (via
// FirebaseAnalytics.getInstance), so requiring both calls in one method is unique.
object SecondaryAnalyticsSinkFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "[Ljava/lang/Object;",
        "[Ljava/lang/Object;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "getInstance",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/internal/measurement/zzff;",
            name = "zzy",
        ),
    ),
)

// AppTrack.kt facade - a(String, String, Map)V. "aigc_task" is hard-coded as the GA content group by
// this method (the first parameter is overwritten with the literal before the delegate call); it also
// occurs in D5/q0, so the 3-parameter shape is part of the anchor.
object AppTrackEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
    strings = listOf("aigc_task"),
)

// AppTrack.kt facade - b(String, String)V. Distinguished from the identical-shaped c(...) by its
// Kotlin null-check literals; c(...) has no literals at all and is therefore not fingerprinted
// (it is a pure delegate to a sink we already kill).
object AppTrackContentFingerprint : Fingerprint(
    classFingerprint = AppTrackEventFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    strings = listOf("event", "content"),
)

// ============================================================
// Enable pro - hidden cloud-only AI tool entries (merged into PATCH A)
// ============================================================

// VideoToolsMenuLayout.<init>(Context, AttributeSet)V - builds the editor primary tool strip.
// The layout is inflated from res/layout/video_edit_tools_layout.xml (@id/video_menu_rv) and
// builds its own ArrayList<LD9/z> for VideoToolsMenuAdapter, so it is patched separately from
// the D9/w model (which builds the secondary menu).
object VideoToolsMenuLayoutCtorFingerprint : Fingerprint(
    definingClass = "Lcom/camerasideas/instashot/video_edit/ui/menu/VideoToolsMenuLayout;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

// D9/w.getMenuList()Ljava/util/List; - builds the editor secondary tool menu (shown on clip
// selection). `.source "VideoSecondaryMenuRv.java"`; it clears and rebuilds the delegate lists.
// (1.730.1226: C9/w.)
object SecondaryToolsMenuListFingerprint : Fingerprint(
    definingClass = "LD9/w;",
    name = "getMenuList",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

// D9/h.getMenuList()Ljava/util/List; - builds the PIP secondary tool menu.
// `.source "PipSecondaryMenuRv.java"`. (1.730.1226: C9/h.)
object PipToolsMenuListFingerprint : Fingerprint(
    definingClass = "LD9/h;",
    name = "getMenuList",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

// ============================================================
// PATCH D - Disable ad consent prompt
// ============================================================

// com.google.android.gms.internal.consent_sdk.zzj.getConsentStatus()I - the Google UMP consent
// status accessor. The class is a bundled, precompiled Google library class
// (`.source "com.google.android.ump:user-messaging-platform@@4.0.0"`), so its real class/method
// names survive R8 on the app and are a stable anchor.
object ConsentStatusFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/consent_sdk/zzj;",
    name = "getConsentStatus",
    returnType = "I",
    parameters = emptyList(),
)

// com.google.android.gms.internal.consent_sdk.zzj.isConsentFormAvailable()Z - gates the consent
// form download. Same intact library class as above.
object ConsentFormAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/consent_sdk/zzj;",
    name = "isConsentFormAvailable",
    returnType = "Z",
    parameters = emptyList(),
)
