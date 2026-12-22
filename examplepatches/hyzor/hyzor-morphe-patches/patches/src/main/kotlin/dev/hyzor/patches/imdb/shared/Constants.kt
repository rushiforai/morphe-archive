/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.imdb.mobile"

    /**
     * SHA-1 of IMDb's original signing certificate (APKMirror "a773", matching APKPure).
     * GmsCore support spoofs it to MicroG-RE so Google sign-in sees IMDb's real signature.
     */
    const val SIGNATURE = "a773ecf7e3304a9482d4c3df40b12a49b7b2a002"

    /** Package prefix of MicroG-RE, the GmsCore build Morphe and ReVanced use. */
    const val VENDOR = "app.revanced"

    /** The MicroG-RE package Google sign-in and push notifications are routed through. */
    const val GMS_CORE_PACKAGE = "$VENDOR.android.gms"

    /** The Java extension folded into the patched app by [EXTENSION_FILE]. */
    const val EXTENSION_FILE = "extensions/imdb.mpe"

    /** `GmsCoreCheck.check(Context)V`: warns once when MicroG-RE is missing. */
    const val GMS_CORE_CHECK = "Ldev/hyzor/extension/imdb/GmsCoreCheck;"

    // Ad hooks.
    const val AMAZON_AD_INITTER = "Lcom/imdb/advertising/AmazonAdInitter;"
    const val APS_COORDINATOR =
        "Lcom/imdb/advertising/amazonpublisherservice/AmazonPublisherServiceCoordinator;"
    const val CONSUMER_ADS_SERVICE =
        "Lcom/imdb/advertising/network/ConsumerIMDbAdsZukoDataService;"
    const val IMDB_ADS_DATA_SERVICE = "Lcom/imdb/advertising/network/IMDbAdsDataService;"
    const val INLINE_AD_LAYOUT = "Lcom/imdb/advertising/InlineAdLayout;"
    const val IDENTIFIER = "Lcom/imdb/mobile/consts/Identifier;"
    const val AD_PARAMETERS_APP = "Ltype/AdParametersApp;"
    const val FLOW = "Lkotlinx/coroutines/flow/Flow;"
    const val FLOW_EMPTY =
        "Lkotlinx/coroutines/flow/FlowKt;->emptyFlow()Lkotlinx/coroutines/flow/Flow;"
    const val JAVA_STRING = "Ljava/lang/String;"
    const val JAVA_LIST = "Ljava/util/List;"
    const val BOXED_BOOLEAN = "Ljava/lang/Boolean;"

    // Tracking hooks.
    const val COMSCORE = "Lcom/imdb/mobile/metrics/Comscore;"
    const val BRANCH_INJECTABLE = "Lcom/imdb/mobile/metrics/BranchInjectable;"
    const val PINPOINT_EVENT_COORDINATOR =
        "Lcom/imdb/mobile/notifications/PinpointEventCoordinator;"
    const val PINPOINT_COORDINATOR = "Lcom/imdb/mobile/notifications/PinpointCoordinator;"
    const val CLICKSTREAM_TIMER =
        "Lcom/imdb/mobile/imdbloggingsystem/tr/ClickstreamTimer;"
    const val CLICKSTREAM_BUFFER = "Lcom/imdb/mobile/metrics/ClickStreamBufferImpl;"
    const val INSTALL_REFERRER_RETRIEVER =
        "Lcom/imdb/mobile/metrics/InstallReferrerRetriever;"
    const val COROUTINE_SCOPE = "Lkotlinx/coroutines/CoroutineScope;"
    const val CONTINUATION = "Lkotlin/coroutines/Continuation;"
    const val JAVA_OBJECT = "Ljava/lang/Object;"
    const val PINPOINT_MANAGER =
        "Lcom/amazonaws/mobileconnectors/pinpoint/PinpointManager;"
    const val CLICK_STREAM_INFO = "Lcom/imdb/mobile/metrics/ClickStreamInfo;"
    const val KOTLIN_UNIT_INSTANCE = "Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;"

    // Braze, rating prompt and application hooks.
    const val USER_PRIVACY = "Lcom/imdb/mobile/user/privacy/UserPrivacy;"
    const val RATE_APP_DIALOG = "Lcom/imdb/mobile/rateapp/RateAppDialog;"
    const val IMDB_APPLICATION = "Lcom/imdb/mobile/IMDbApplication;"

    /**
     * The tested artifact is the APKMirror APK for 9.3.8.109380300 (minSdk 30, arm64-v8a
     * and armeabi-v7a, nodpi). IMDb ships a single APK, not a split bundle.
     */
    val IMDB = Compatibility(
        name = "IMDb",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF5C518,

        targets = listOf(
            // IMDb declares minSdkVersion 30 (Android 11); Morphe needs the target to match.
            AppTarget(version = "9.3.8.109380300", versionCode = 109380300, minSdk = 30),
        ),
    )
}
