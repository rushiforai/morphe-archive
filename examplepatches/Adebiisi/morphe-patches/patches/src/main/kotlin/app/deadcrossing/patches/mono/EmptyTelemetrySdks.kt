package app.deadcrossing.patches.mono

import app.deadcrossing.patches.shared.Constants.UNITY_ANDROID_ACTIVITY
import app.adebisi.patches.shared.PUBLIC
import app.adebisi.patches.shared.STATIC
import app.adebisi.patches.shared.addStub
import app.adebisi.patches.shared.emptyClasses
import app.adebisi.patches.shared.collectSdkPrefixTypes
import app.adebisi.patches.shared.nopReferencesTo
import app.adebisi.patches.shared.removeExactClasses
import app.adebisi.patches.shared.removeMethod
import app.adebisi.patches.shared.removeSdkPrefixes
import app.adebisi.patches.shared.removeStaticInvokes
import app.adebisi.patches.shared.replaceBodyWithStub
import app.adebisi.patches.shared.stubCodedMethods
import app.adebisi.patches.shared.requireNoRefsTo
import app.adebisi.patches.shared.stubAllMethodsExceptInit
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass

/**
 * Java ad/analytics SDKs whose hosts sit in method and field string constants.
 * Feelingtouch wrappers are deleted with [FEELINGTOUCH_REMOVE]; remaining callers
 * are rewritten first so they no longer name those types. Youmi is deleted by
 * [app.deadcrossing.patches.compat.emptyYoumiSdksPatch], not here. Billing
 * (`Lcom/android/vending/`) stays.
 *
 * `FlurryAgent`, `AarkiContact` and `Apsalar` stay as empty shells.
 * C# still looks up `Apsalar.getDeviceId`
 * through JNI on boot.
 */
internal val TELEMETRY_SDK_PREFIXES = listOf(
    "Lcom/chartboost/" to 211,
    "Lcom/tapjoy/" to 166,
    "Lcom/applovin/" to 146,
    "Lcom/sponsorpay/" to 76,
    "Lcom/flurry/" to 49,
    "Lcom/aarki/" to 36,
    "Lcom/inmobi/" to 28,
    "Lcom/apsalar/" to 24,
    "Lcom/google/ads/" to 197,
)

internal const val FLURRY_AGENT = "Lcom/flurry/android/FlurryAgent;"
internal const val AARKI_CONTACT = "Lcom/aarki/AarkiContact;"
internal const val APSALAR = "Lcom/apsalar/sdk/Apsalar;"
internal const val APSALAR_DEVICE_ID = "getDeviceId"

internal val TELEMETRY_SDK_KEEP = setOf(FLURRY_AGENT, AARKI_CONTACT, APSALAR)

internal val TELEMETRY_WRAPPERS = listOf(
    "Lcom/feelingtouch/unityandroid/OfferWallUtil;",
    "Lcom/feelingtouch/felad/FelAdManager;",
)

internal val TELEMETRY_CONST_STRING_KEYS = listOf(
    "TAPJOY_ID",
    "TAPJOY_KEY",
    "CB_APPID",
    "CB_SIGNATURE",
    "AARKI_KEY",
    "AARKI_EVENT_ID",
    "SPONSORPAY_APP_ID",
    "SPONSORPAY_SECURITY_TOKEN",
)

internal val TELEMETRY_META_KEYS = TELEMETRY_CONST_STRING_KEYS + listOf(
    "AARKI_PLACEMENT_ID",
    "ADMOB_ID",
    "IGA_KEY",
    "applovin.sdk.key",
)

internal val TELEMETRY_ACTIVITIES = listOf(
    "com.aarki.AarkiOfferActivity",
    "com.apsalar.sdk.Activity",
    "com.chartboost.sdk.CBDialogActivity",
    "com.google.ads.AdActivity",
    "com.sponsorpay.sdk.android.publisher.ofw.OfferWallActivity",
    "com.tapjoy.TJAdUnitView",
    "com.tapjoy.TJCOffersWebView",
    "com.tapjoy.TapjoyDailyRewardAdWebView",
    "com.tapjoy.TapjoyFeaturedAppWebView",
    "com.tapjoy.TapjoyFullScreenAdWebView",
    "com.tapjoy.TapjoyVideoView",
    "com.tapjoy.mraid.view.ActionHandler",
    "com.tapjoy.mraid.view.Browser",
)

internal val TELEMETRY_ACTIVITY_METHODS = listOf(
    "getOfferWallPoints",
    "getAarkiPoints",
    "showSponsorPay",
    "showAarkiOffer",
    "showTapjoy",
    "showAdmob",
    "showApplovin",
    "showChartBoost",
    "hideAdmob",
    "initAdmob",
    "initInmobi",
    "setAdmobPos",
    "trackInit",
    "getUpdatePoints",
)

/**
 * Removed from onCreate / onStart / onResume / onStop / onDestroy rather than
 * stubbed. Youmi init is cut in
 * [app.deadcrossing.patches.compat.emptyYoumiSdksPatch] so it is gone even when
 * this toggle is off.
 */
internal val BOOT_SDK_INVOKES = listOf(
    "Lcom/feelingtouch/unityandroid/OfferWallUtil;" to "initTapjoy",
    "Lcom/aarki/AarkiContact;" to "registerApp",
    "Lcom/feelingtouch/felad/FelAdManager;" to "initFullScreenAds",
    "Lcom/feelingtouch/felad/FelAdManager;" to "trackStart",
    "Lcom/feelingtouch/felad/FelAdManager;" to "trackEnd",
    "Lcom/feelingtouch/felad/FelAdManager;" to "onDestroy",
    "Lcom/feelingtouch/unityandroid/net/NetUtils;" to "SubmitGameStart",
    "Lcom/sponsorpay/sdk/android/SponsorPay;" to "start",
    "Lcom/sponsorpay/sdk/android/advertiser/SponsorPayAdvertiser;" to "register",
)

internal const val NET_UTILS = "Lcom/feelingtouch/unityandroid/net/NetUtils;"
internal const val NET_UTILS_STUBBED_METHODS = 13
internal const val PAY_UTIL = "Lcom/feelingtouch/pay/PayUtil;"
internal const val PAY_UTIL_DOWNLOAD = "toDownload"
internal const val FAILURE_PROMPT = "Lcom/amazon/inapp/purchasing/FailurePrompt;"
internal const val FAILURE_PROMPT_ACTION = "doAction"
internal const val FAILURE_PROMPT_LINK = "LINK"

/**
 * HTTP targets that stay after the SDK classes are gone. [PAY_UTIL_DOWNLOAD] opens them
 * from a dialog click and returns false once stubbed, so Play checkout methods stay.
 * [FAILURE_PROMPT_LINK] is the field's initial value, and [FAILURE_PROMPT_ACTION] inlines
 * the same URL. Both have to go or the string pool keeps it.
 */
internal val STORE_DOWNLOAD_URLS = listOf(
    "http://www.amazon.com/gp/mas/dl/android?p=",
    "http://www.amazon.com/gp/mas/get-appstore/android/ref=mas_mx_mba_iap_dl",
    "http://www.feelingtouch.com/fgames/",
)
internal const val ADS_TRANSPORT = "Lcom/feelingtouch/rpc/ads/AdsTransport;"
internal const val ADS_TRANSPORT_CONFIG = "Lcom/feelingtouch/rpc/config/AdsTransportConfig;"

internal val ADS_TRANSPORT_URLS = listOf(
    "http://ads.feelingtouch.com:8080/ads-server/",
    "http://amazonads.feelingtouch.com:8080/ads-server/",
)

internal val SPONSORPAY_CALLBACKS = listOf(
    "onSPCurrencyDeltaReceived",
    "onSPCurrencyServerError",
)

private const val HANDLER = "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$1;"
private const val SHOW_TAPJOY_RUNNABLE = "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$6;"
private const val SHOW_SPONSORPAY_RUNNABLE = "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$7;"
private const val PAY_UTIL_SUBMIT = "Lcom/feelingtouch/pay/PayUtil\$3;"
private const val PAY_UTIL_OFFER = "Lcom/feelingtouch/pay/PayUtil\$4;"
private const val PUSH_AD_UTIL = "Lcom/feelingtouch/bannerad/pushAd/PushAdUtil;"
private const val ANDROID_UTIL = "Lcom/feelingtouch/util/AndroidUtil;"
private const val AARKI_OFFER = "Lcom/aarki/AarkiOfferActivity;"

internal val HANDLER_DELETED_REFS = setOf(
    "Lcom/feelingtouch/felad/FelAdManager;",
    AARKI_OFFER,
)

internal val PUSH_AD_METHOD_NAMES = listOf(
    "generateJsonStringFromPushAd",
    "generatePushAd",
    "getBannnerFromFile",
    "savePushAd",
)

/**
 * Feelingtouch classes deleted that are not under an SDK prefix.
 * Count is locked against stock 1.06. Wrappers, ads RPC, contact helpers, and the
 * activity inner classes that only exist to talk to those SDKs.
 */
internal val FEELINGTOUCH_REMOVE = listOf(
    "Lcom/feelingtouch/ad/AdInfo;",
    "Lcom/feelingtouch/ad/MathUtil;",
    "Lcom/feelingtouch/ad/ProbabilityEvent;",
    "Lcom/feelingtouch/ad/Product;",
    "Lcom/feelingtouch/bannerad/pushAd/PushAd;",
    "Lcom/feelingtouch/bannerad/pushAd/PushAdClickReceiver;",
    "Lcom/feelingtouch/bannerad/pushAd/PushAdReceiver;",
    "Lcom/feelingtouch/bannerad/pushAd/PushAdService;",
    "Lcom/feelingtouch/felad/ConfigListener;",
    "Lcom/feelingtouch/felad/FelAd\$1;",
    "Lcom/feelingtouch/felad/FelAd;",
    "Lcom/feelingtouch/felad/FelAdManager\$1;",
    "Lcom/feelingtouch/felad/FelAdManager;",
    "Lcom/feelingtouch/felad/GameShowListener;",
    "Lcom/feelingtouch/felad/InitAction;",
    "Lcom/feelingtouch/felad/ShortcutListener;",
    "Lcom/feelingtouch/imagelazyload/ImageDisplayer;",
    "Lcom/feelingtouch/imagelazyload/ImageReceivedCallback;",
    "Lcom/feelingtouch/imagelazyload/ImageReceiver;",
    "Lcom/feelingtouch/imagelazyload/ListImageActivity;",
    "Lcom/feelingtouch/rpc/RpcChannel;",
    "Lcom/feelingtouch/rpc/RpcRequest;",
    "Lcom/feelingtouch/rpc/RpcResponse;",
    "Lcom/feelingtouch/rpc/ads/AdsTransport;",
    "Lcom/feelingtouch/rpc/ads/model/AdsPackage;",
    "Lcom/feelingtouch/rpc/ads/model/GameAdBanner;",
    "Lcom/feelingtouch/rpc/ads/model/GameAdMessage;",
    "Lcom/feelingtouch/rpc/ads/model/GameAdUpgrade;",
    "Lcom/feelingtouch/rpc/ads/model/Gift;",
    "Lcom/feelingtouch/rpc/ads/model/MoreGamesPackage;",
    "Lcom/feelingtouch/rpc/config/AdsTransportConfig;",
    "Lcom/feelingtouch/rpc/config/GameBoxTransportConfig;",
    "Lcom/feelingtouch/rpc/config/GameTransportConfig;",
    "Lcom/feelingtouch/rpc/config/TransportConfig;",
    "Lcom/feelingtouch/rpc/exception/RpcException;",
    "Lcom/feelingtouch/rpc/gamebox/GameBoxTransport;",
    "Lcom/feelingtouch/rpc/gamebox/calls/CreateUserRequest;",
    "Lcom/feelingtouch/rpc/gamebox/calls/CreateUserResponse;",
    "Lcom/feelingtouch/rpc/gamebox/calls/GetGameListRequest;",
    "Lcom/feelingtouch/rpc/gamebox/calls/GetGameListResponse;",
    "Lcom/feelingtouch/rpc/gamebox/calls/GetGameTopScoresRequest;",
    "Lcom/feelingtouch/rpc/gamebox/calls/GetGameTopScoresResponse;",
    "Lcom/feelingtouch/rpc/gamebox/calls/GetRankRequest;",
    "Lcom/feelingtouch/rpc/gamebox/calls/GetRankResponse;",
    "Lcom/feelingtouch/rpc/gamebox/calls/IncreaseGameClickRequest;",
    "Lcom/feelingtouch/rpc/gamebox/calls/SubmitScoreRequest;",
    "Lcom/feelingtouch/rpc/gamebox/model/Game;",
    "Lcom/feelingtouch/rpc/gamebox/model/GameAd;",
    "Lcom/feelingtouch/rpc/gamebox/model/GameBoxScore;",
    "Lcom/feelingtouch/rpc/gamebox/model/GameBoxUser;",
    "Lcom/feelingtouch/rpc/http/RpcHttpChannel\$RpcHttpContentProducer;",
    "Lcom/feelingtouch/rpc/http/RpcHttpChannel;",
    "Lcom/feelingtouch/rpc/logger/AbstractLogger;",
    "Lcom/feelingtouch/rpc/logger/AndroidLogger;",
    "Lcom/feelingtouch/rpc/logger/Logger;",
    "Lcom/feelingtouch/rpc/logger/LoggerFactory;",
    "Lcom/feelingtouch/rpc/logger/SystemOutLogger;",
    "Lcom/feelingtouch/rpc/util/DesUtil;",
    "Lcom/feelingtouch/rpc/util/MD5;",
    "Lcom/feelingtouch/rpc/util/StringUtil;",
    "Lcom/feelingtouch/rpc/util/TokenGenerator;",
    "Lcom/feelingtouch/unityandroid/OfferWallItem;",
    "Lcom/feelingtouch/unityandroid/OfferWallUtil;",
    "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$3\$1;",
    "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$3;",
    "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$4;",
    "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$5;",
    "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$8;",
    "Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$9;",
    "Lcom/feelingtouch/unityandroid/constant/FlurryLogConstant;",
    "Lcom/feelingtouch/unityandroid/net/NetUtils\$1;",
    "Lcom/feelingtouch/unityandroid/net/NetUtils\$2;",
    "Lcom/feelingtouch/util/CallLogHelper;",
    "Lcom/feelingtouch/util/ContactHelper;",
    "Lcom/feelingtouch/util/ContactInfo;",
    "Lcom/feelingtouch/util/ContactListHelper;",
    "Lcom/feelingtouch/util/ContactPreSDK5Helper;",
    "Lcom/feelingtouch/util/ContactSDK5Helper;",
    "Lcom/feelingtouch/util/RegisterHelper;",
    "Lcom/feelingtouch/util/SmsManagerHelper;",
    "Lcom/feelingtouch/util/SmsManagerPreSDK4Helper;",
    "Lcom/feelingtouch/util/SmsManagerSDK4Helper;",
)

internal fun skipBootSdkInvokes() {
    val wanted = BOOT_SDK_INVOKES.toSet()
    val found = HashSet<Pair<String, String>>()
    val activity = mutableClassDefBy(UNITY_ANDROID_ACTIVITY)
    val methods = buildList {
        add(ActivityOnCreateFingerprint.method)
        add(ActivityOnResumeFingerprint.method)
        for (name in listOf("onStart", "onStop", "onDestroy")) {
            add(
                activity.methods.singleOrNull { it.name == name && it.implementation != null }
                    ?: throw PatchException("$UNITY_ANDROID_ACTIVITY has no code for $name"),
            )
        }
    }
    for (method in methods) {
        found += method.removeStaticInvokes(wanted)
    }
    if (found != wanted) {
        throw PatchException("Boot SDK invokes: expected $wanted, found $found")
    }
}

internal fun stubActivityAdMethods() {
    for (name in TELEMETRY_ACTIVITY_METHODS) {
        stubCodedMethods(UNITY_ANDROID_ACTIVITY, name)
    }
}

internal fun stubNetUtilsAds() {
    stubAllMethodsExceptInit(NET_UTILS, NET_UTILS_STUBBED_METHODS)
}

internal fun stubStoreDownloadLinks() {
    stubCodedMethods(PAY_UTIL, PAY_UTIL_DOWNLOAD, expected = 1, returnType = "Z")

    val prompt = mutableClassDefBy(FAILURE_PROMPT)
    val links = prompt.fields.filter { it.name == FAILURE_PROMPT_LINK } +
        prompt.staticFields.filter { it.name == FAILURE_PROMPT_LINK }
    if (links.isEmpty()) throw PatchException("$FAILURE_PROMPT $FAILURE_PROMPT_LINK missing")
    for (field in links) field.setInitialValue(null)
    stubCodedMethods(FAILURE_PROMPT, FAILURE_PROMPT_ACTION, expected = 1)
}

internal fun emptyTelemetrySdks() {
    rewriteRemainingCallers()
    val doomed = collectSdkPrefixTypes(TELEMETRY_SDK_PREFIXES, TELEMETRY_SDK_KEEP).toSet() +
        FEELINGTOUCH_REMOVE.toSet()
    requireNoRefsTo(doomed, TELEMETRY_SDK_KEEP)
    removeSdkPrefixes(TELEMETRY_SDK_PREFIXES, TELEMETRY_SDK_KEEP)
    emptyClasses(TELEMETRY_SDK_KEEP.map { mutableClassDefBy(it) })
    stubKeptEntryPoints()
    removeExactClasses(FEELINGTOUCH_REMOVE)
}

private fun stubKeptEntryPoints() {
    mutableClassDefBy(AARKI_CONTACT).addStub(
        name = "registerApp",
        parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
        access = PUBLIC or STATIC,
        registerCount = 3,
        smali = "return-void",
    )
    mutableClassDefBy(APSALAR).addStub(
        name = APSALAR_DEVICE_ID,
        returnType = "Ljava/lang/String;",
        access = PUBLIC or STATIC,
        registerCount = 1,
        smali = """
            const-string v0, "None"
            return-object v0
        """,
    )
}

private fun rewriteRemainingCallers() {
    dropSponsorPaySurface(mutableClassDefBy(UNITY_ANDROID_ACTIVITY))
    val handleMessage = mutableClassDefBy(HANDLER).methods.single {
        it.name == "handleMessage" && it.implementation != null
    }
    handleMessage.nopReferencesTo(HANDLER_DELETED_REFS)
    stubCodedMethods(SHOW_TAPJOY_RUNNABLE, "run")
    stubCodedMethods(SHOW_SPONSORPAY_RUNNABLE, "run")
    stubCodedMethods(PAY_UTIL_SUBMIT, "run")
    stubCodedMethods(PAY_UTIL_OFFER, "run")
    stripPushAdUtil()
    stubAndroidUtilContact()
}

private fun dropSponsorPaySurface(c: MutableClass) {
    c.interfaces.clear()
    val doomed = c.methods.filter { it.name in SPONSORPAY_CALLBACKS }
    if (doomed.size != 2) {
        throw PatchException("$UNITY_ANDROID_ACTIVITY SponsorPay callbacks: found ${doomed.map { it.name }}")
    }
    for (method in doomed) c.removeMethod(method)
}

private fun stripPushAdUtil() {
    val c = mutableClassDefBy(PUSH_AD_UTIL)
    val doomed = c.methods.filter { it.name in PUSH_AD_METHOD_NAMES }
    if (doomed.size != 4) {
        throw PatchException("$PUSH_AD_UTIL expected 4 PushAd methods, found ${doomed.map { it.name }}")
    }
    for (method in doomed) c.removeMethod(method)
    for (method in c.methods.toList()) {
        if (method.name == "<init>" || method.implementation == null) continue
        method.replaceBodyWithStub()
    }
}

private fun stubAndroidUtilContact() {
    val c = mutableClassDefBy(ANDROID_UTIL)
    val getId = c.methods.filter { it.name == "getIdByNumber" && it.implementation != null }
    val local = c.methods.filter {
        it.name == "isLocalContact" &&
            it.parameters.size == 2 &&
            it.parameterTypes[0].toString() == "Landroid/content/ContentResolver;" &&
            it.implementation != null
    }
    if (getId.isEmpty() || local.isEmpty()) {
        throw PatchException("$ANDROID_UTIL missing ContactHelper wrappers")
    }
    for (method in getId + local) method.replaceBodyWithStub()
}
