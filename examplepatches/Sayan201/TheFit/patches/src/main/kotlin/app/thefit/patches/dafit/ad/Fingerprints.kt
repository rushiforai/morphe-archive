package app.thefit.patches.dafit.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches `BandExtendProvider.getExtendList()Ljava/util/List;` which loads `ExtendMenuModel`
 * ad and promotional entries from `BandConfig.getExtendMenu()`.
 * Present in v2.8.4, v2.9.25 and v2.9.26 (`classes7.dex`).
 */
internal object BandExtendListFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/model/band/provider/BandExtendProvider;",
    name = "getExtendList",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/util/List;",
    parameters = emptyList()
)

/**
 * Centralized AdConfig manager (`Lcom/crrepa/band/my/ad/a;`) boolean and lifecycle methods.
 * Unchanged name/shape in v2.9.25 and v2.9.26 (`classes7.dex`).
 */
internal object AdConfigIsShowAdFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "isShowAd",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList()
)

internal object AdConfigShowOpenAdFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "showOpenAd",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList()
)

internal object AdConfigShowColdOpenAdFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "showColdOpenAd",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList()
)

internal object AdConfigShowDeviceBannerFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "showDeviceBannerAD",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList()
)

internal object AdConfigShowTodayBannerFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "showTodayBannerAD",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList()
)

internal object AdConfigShowWatchFaceBannerFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "showWatchFaceBannerAD",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList()
)

internal object AdConfigUseAdquantaFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "useAdquantaSdk",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList()
)

internal object AdConfigPrepareOpenAdFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "prepareOpenAd",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList()
)

internal object AdConfigUpdateConfigFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/a;",
    name = "updateConfig",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList()
)

/**
 * Google MobileAds & mediation initialization manager
 * (`Lcom/crrepa/band/my/ad/AdInitializationManager;`).
 * v2.9.26 adds a WebView lock probe before `MobileAds.initialize()`; the signatures are unchanged.
 */
internal object AdInitializationCanLoadFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/AdInitializationManager;",
    name = "canLoadGoogleAds",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;")
)

internal object AdInitializationInitFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/AdInitializationManager;",
    name = "initialize",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object AdInitializationDelayFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/AdInitializationManager;",
    name = "initializeAfterDelay",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "J")
)

internal object AdInitializationStartMobileAdsFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/ad/AdInitializationManager;",
    name = "startMobileAds",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = emptyList()
)

/**
 * v2.9.26: UI ad rendering methods across Device Settings, Today health tab and Watch Face Store.
 *
 * The view interfaces (`hD`, `fE`) declare the same method names with the same signatures, so a
 * fingerprint without a filter resolves to *two* matches and fails patcher validation. Each
 * fingerprint below is pinned to the concrete fragment with a filter on an instruction that only
 * the implementation contains.
 */

/**
 * Device Settings promo banner renderer (`Ez.renderAdView(RequestCreator, String)`).
 * Filter: `ImageView.setOnClickListener(...)` at the end of the body.
 */
internal object BandSettingRenderAdViewFingerprint : Fingerprint(
    name = "renderAdView",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Lcom/squareup/picasso/RequestCreator;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, name = "setOnClickListener")
    )
)

/**
 * Device Settings Google/AdQuanta banner container renderer (`Ez.renderGoogleAdView(boolean)`).
 * Filter: the `AdInitializationManager.canLoadGoogleAds` gate in the implementation body.
 */
internal object BandSettingRenderGoogleAdViewFingerprint : Fingerprint(
    name = "renderGoogleAdView",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, name = "canLoadGoogleAds")
    )
)

/**
 * Today tab banner renderer (`cE.renderAdView(boolean)`).
 * Filter: the `BaseAdView.setAdUnitId` call in the implementation body.
 */
internal object BandTodayRenderAdViewFingerprint : Fingerprint(
    name = "renderAdView",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, name = "setAdUnitId")
    )
)

internal object StoreWatchFaceRenderAdViewFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/device/watchface/StoreWatchFaceDetailActivity;",
    name = "renderAdView",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList()
)

/**
 * v2.9.26: promotional `BannerView` loader used by Home > Training, User Settings and the watch
 * face list (`classes12.dex`). `loadInto` is the only entry point the UI callers use; returning
 * void leaves every `BannerView` hidden (it hides itself on attach when it has no data).
 */
internal object BannerAdLoaderLoadIntoFingerprint : Fingerprint(
    definingClass = "Lcom/moyoung/dafit/module/common/adbanner/c;",
    name = "loadInto",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/moyoung/dafit/module/common/adbanner/BannerView;"
    )
)

/**
 * v2.8.4: Matches the `BandSettingFragment` presenter method (`La8/a;->d()V`) that iterates over
 * `BandExtendProvider.getExtendList()`, checks for `ExtendMenuModel.AD` (`type == 4`),
 * downloads the ad banner via Picasso, and invokes the view callback.
 */
internal object BandSettingPresenterAdFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Lcom/crrepa/band/my/model/band/provider/BandExtendProvider;",
            name = "getExtendList"
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Lcom/crrepa/band/my/model/ExtendMenuModel;",
            name = "getType"
        )
    )
)

/**
 * v2.8.4: Matches `BandSettingFragment->X(Lcom/squareup/picasso/t;Ljava/lang/String;)V` which sets
 * `ivAdPreview.setVisibility(View.VISIBLE)` and attaches the ad URL click listener.
 */
internal object BandSettingShowAdFingerprint : Fingerprint(
    definingClass = "Lcom/crrepa/band/my/home/device/BandSettingFragment;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            smali = "Lcom/crrepa/band/my/home/device/BandSettingFragment;->ivAdPreview:Landroid/widget/ImageView;"
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/widget/ImageView;",
            name = "setVisibility"
        )
    )
)
