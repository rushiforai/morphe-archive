package me.toidicakhia.patches.shopee

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

val ShopeeInAppUpdateResolveFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/inappupdate/a;",
    name = "a",
    parameters = listOf(
        "Lcom/shopee/inappupdate/store/a;",
        "Lcom/shopee/inappupdate/store/model/Version;",
    ),
    returnType = "Lcom/shopee/inappupdate/store/model/UpdateType;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

val ShopeeLegacyInAppUpdateFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/commonbiz/baseutils/inappupdate/internal/a;", name = "c", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeRootCheckFingerprint = Fingerprint(definingClass = "Lcom/shopee/addon/application/impl/c;",
    name = "getJai1br3akOrR00ted", parameters = listOf("Landroid/content/Context;"),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC))

// Legacy system-path / test-keys check (c() calls a()/b()). Matched by
// signature plus the unique "test-keys" literal in c(), because the holder
// class is R8-renamed per release (...infra/utils/t1 in 3.88.18).
val ShopeeLegacyRootCheckFingerprint = Fingerprint(name = "c",
    parameters = emptyList(), returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("test-keys"))

val ShopeeOkHttpPinnerCheckFingerprint = Fingerprint(definingClass = "Lokhttp3/CertificatePinner;", name = "check",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeShpSslTrustFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shpssdk/uuuvwwuuw/wwwuvvwvu/wwvwuwvuw/wwuuwwuvu\$uuuwwvwuu;",
    name = "checkServerTrusted", parameters = listOf("[Ljava/security/cert/X509Certificate;", "Ljava/lang/String;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeTrackerIsEnabledFingerprint = Fingerprint(definingClass = "Lcom/shopee/shopeetracker/ShopeeTracker;",
    name = "isEnabled", parameters = emptyList(), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeEventLoggerLogActionFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shopeetracker/eventhandler/EventLogger;", name = "logAction",
    parameters = listOf("Lcom/shopee/shopeetracker/model/UserAction;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeEventLoggerLogRealtimeFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shopeetracker/eventhandler/EventLogger;", name = "logRealtimeUserBehaviorBuilder",
    parameters = listOf("Lcom/shopee/realtime/a;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeEventLoggerLogUserBehaviorFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shopeetracker/eventhandler/EventLogger;", name = "logUserBehaviorBuilder",
    parameters = listOf("Lcom/shopee/ubt/model/b;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeEventLoggerSyncActionFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shopeetracker/eventhandler/EventLogger;", name = "syncLogAction",
    parameters = listOf("Lcom/shopee/shopeetracker/model/UserAction;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeEventLoggerSyncDataListFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shopeetracker/eventhandler/EventLogger;", name = "syncLogDataByType",
    parameters = listOf("I", "Ljava/util/List;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeEventLoggerSyncDataStringFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shopeetracker/eventhandler/EventLogger;", name = "syncLogDataByType",
    parameters = listOf("I", "Ljava/lang/String;"),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeEventLoggerSyncUserBehaviorFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shopeetracker/eventhandler/EventLogger;", name = "syncLogUserBehaviorBuilder",
    parameters = listOf("Lcom/shopee/ubt/model/b;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeEventLoggerValidateStrategyFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/shopeetracker/eventhandler/EventLogger;", name = "validateStrategy",
    parameters = listOf("I"), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeAppsflyerStartFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/commonbiz/appsflyer/AppsflyerUtils;", name = "startAppsflyer",
    parameters = emptyList(), returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeAppsflyerEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/commonbiz/appsflyer/AppsflyerUtils;", name = "isEnabled",
    parameters = emptyList(), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeAppsflyerSkippingFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/commonbiz/appsflyer/AppsflyerUtils;",
    name = "isSkippingAppsFlyerInit", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeFirebaseLogEventFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/manager/FirebaseAnalyticManager;",
    name = "logEventSafely",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Landroid/os/Bundle;",
        "Ljava/util/Map;",
        "Z",
        "Ljava/lang/String;",
        "Ljava/lang/Long;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
)

val ShopeeFirebaseLogLoginFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/manager/FirebaseAnalyticManager;",
    name = "logLoginEvent",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

val ShopeeFirebaseLogSignUpFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/manager/FirebaseAnalyticManager;",
    name = "logSignUpEvent",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

val ShopeeFirebaseSendDeepLinkFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/manager/FirebaseAnalyticManager;",
    name = "sendDeepLinkData",
    parameters = listOf(
        "Landroid/content/Intent;",
        "Landroid/app/Activity;",
        "Lkotlin/jvm/functions/Function2;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

val ShopeeFirebaseTransferReferrerFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/manager/FirebaseAnalyticManager;", name = "transferReferrer",
    parameters = listOf("Landroid/content/Intent;", "Landroid/app/Activity;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeFirebaseCollectionToggleFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/manager/FirebaseAnalyticManager;",
    name = "setAnalyticsCollectionEnabled", parameters = listOf("Ljava/lang/Boolean;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeFirebaseAdPersonalizationFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/shopeecommonbiz/manager/FirebaseAnalyticManager;",
    name = "allowAdPersonalizationSignals", parameters = listOf("Ljava/lang/Boolean;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

val ShopeeHomeFeedTransformFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/home/js/handler/d;",
    name = "a",
    parameters = listOf(
        "Lorg/json/JSONArray;",
        "Lorg/json/JSONObject;",
        "Lorg/json/JSONObject;",
        "Z",
    ),
    returnType = "Lorg/json/JSONArray;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

val ShopeeLiveItemsFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/home/ui/home/native_home/ShopeeLiveMappingRules;", name = "getItems",
    parameters = listOf("Lorg/json/JSONObject;", "Lorg/json/JSONObject;"),
    returnType = "Lorg/json/JSONArray;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val ShopeeLiveAdsRefreshFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/home/ui/home/native_home/experiment/HomepageFeatureToggleManager;",
    name = "isHomepageRefreshLiveAdsEnable", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Facebook LoginClient.Request primary constructor
 * (com.facebook.login.LoginClient$Request in 3.88.18). Stores the supplied
 * LoginBehavior into the request; the Facebook login patch forces the
 * stored value to WEB_ONLY before the original iput runs.
 */
val ShopeeFacebookLoginRequestFingerprint = Fingerprint(
    definingClass = "Lcom/facebook/login/LoginClient\$Request;",
    name = "<init>",
    parameters = listOf(
        "Lcom/facebook/login/LoginBehavior;",
        "Ljava/util/Set;",
        "Lcom/facebook/login/DefaultAudience;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/login/LoginTargetApp;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/login/CodeChallengeMethod;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)
 * in 3.88.18. GoogleApiAvailability, GoogleSignInClient and the bundled
 * AndroidX Credential Manager provider all delegate here, so returning
 * SUCCESS (0) makes every caller talk to the MicroG vendor package after
 * the GMS string rewrite instead of requiring stock Google Play services.
 * Pinned by the "GooglePlayServicesUtil" log tag plus the
 * "com.google.android.gms" literal.
 */
val ShopeeGooglePlayServicesCheckFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf(
        "GooglePlayServicesUtil",
        "com.google.android.gms",
    ),
)

/**
 * GoogleSignatureVerifier.zzb(PackageInfo, boolean) in 3.88.18. Validates
 * the GMS package certificate against Google's known signing certs; the
 * MicroG patch accepts the configured vendor GmsCore package before the
 * original check runs.
 */
val ShopeeGoogleSignatureVerifierFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "zzb",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    strings = listOf(
        "com.android.vending",
        "com.google.android.gms",
    ),
)

/**
 * HomepageComponentServiceImpl$a.a(RequestBody) in 3.88.18. The ad/UBT
 * Retrofit service (@POST("__t__")) is wrapped by this class so both the
 * home container bitracker adapter and HomepageComponentServiceImpl reach it
 * here. Returning Observable.empty() silences every POST /__t__ event batch.
 */
val ShopeeHomeTrackingApiPostFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/home/service/HomepageComponentServiceImpl\$a;",
    name = "a",
    parameters = listOf("Lokhttp3/RequestBody;"),
    returnType = "Lio/reactivex/l;",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Native-home tracker k.c(String) in 3.88.18: builds a text/plain body and
 * posts it straight to the @POST("__t__") home tracking API, bypassing the
 * HomepageComponentServiceImpl wrapper for Leego/native-home UBT events.
 */
val ShopeeHomeTrackerSendFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/app/biz/home/ui/home/native_home/tracker/k;",
    name = "c",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * com.shopee.sz.ssztracking.c.d(Message) in 3.88.18: single funnel for the
 * SZ tracking kit (reportPB network/performance and livestream/video events);
 * c.c and ssztracking.b both call it, and it is called directly by live/
 * video/MMS/loadtask reporters.
 */
val ShopeeSztrackingReportFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/sz/ssztracking/c;",
    name = "d",
    parameters = listOf("Lcom/squareup/wire/Message;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

/**
 * com.shopee.sz.logupprepare.a.run() in 3.88.18: LogUploaderContentProvider
 * schedules this runnable to initialize the xlog/Patronus uploader (fetch
 * app/get_log_config_list, upload logcat/crash/native logs).
 */
val ShopeeLogUploaderInitFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/sz/logupprepare/a;",
    name = "run",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * com.shopee.adstracking.b.c(AdsTrackingConfig, Continuation) in 3.88.18:
 * the ad/UBT tracking SDK sender. com.shopee.app.biz.shopeecommonbiz.biz.ads.c
 * builds it with trackingHost + "__t__" and home/live callers invoke b.c for
 * every banner, product card and livestream impression batch. Returning a
 * synthetic success result (b$a$b) stops the POST without touching callers.
 */
val ShopeeAdsTrackingSendFingerprint = Fingerprint(
    definingClass = "Lcom/shopee/adstracking/b;",
    name = "c",
    parameters = listOf(
        "Lcom/shopee/adstracking/models/AdsTrackingConfig;",
        "Lkotlin/coroutines/f;",
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Facebook SDK AppLinkData.fetchDeferredAppLinkData(Context, CompletionHandler)
 * in 3.88.18 (FBAndroidSDK 15.1.0). Shopee's tracker util d.a(Context) calls
 * it on launch, which posts the DEFERRED_APP_LINK activity with device/app
 * info to graph.facebook.com even when AutoLogAppEventsEnabled=false.
 */
val ShopeeFacebookDeferredAppLinkFingerprint = Fingerprint(
    definingClass = "Lcom/facebook/applinks/AppLinkData;",
    name = "fetchDeferredAppLinkData",
    parameters = listOf("Landroid/content/Context;", "Lcom/facebook/applinks/AppLinkData\$CompletionHandler;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)
