package app.template.patches.onedm

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal const val BROWSER_APP = "Lacr/browser/lightning/app/BrowserApp;"
internal const val MYAPP = "Lacr/browser/lightning/activity/MyAppCompatActivity;"
internal const val BROWSER_ACTIVITY = "Lacr/browser/lightning/activity/BrowserActivity;"
internal const val BANNER_MANAGER = "Lacr/browser/lightning/view/BannerManager;"
internal const val MAIN_ACTIVITY = "Lidm/internet/download/manager/MainActivity;"
internal const val MAIN_ACTIVITY_FRAGMENT = "Lidm/internet/download/manager/MainActivity\$a;"
internal const val AMAZON_SERVICE = "Lidm/internet/download/manager/amazon/AmazonService;"
internal const val LEGACY_START_PAGE = "Lacr/browser/lightning/constant/StartPage2;"
internal const val SPONSORED_SHORTCUT = "Li/yb;"
internal const val TORRENT_DETAILS = "Lidm/internet/download/manager/TorrentDetails;"
internal const val MAX_HEIGHT_LINEAR_LAYOUT = "Lidm/internet/download/manager/MaxHeightLinearLayout;"
internal const val BANNER_INFO = "Lcom/aspsine/multithreaddownload/core/BannerInfo;"
internal const val CONTEXT = "Landroid/content/Context;"

object MyAppIsShowBannerFingerprint : Fingerprint(
    definingClass = MYAPP,
    name = "isShowBanner",
    returnType = "Z",
    parameters = emptyList()
)

object MyAppLoadBannerAdFingerprint : Fingerprint(
    definingClass = MYAPP,
    name = "loadBannerAd",
    returnType = "V",
    parameters = emptyList()
)

object MyAppInitializeConsentAndAdsFingerprint : Fingerprint(
    definingClass = MYAPP,
    name = "initializeConsentAndAds",
    returnType = "Z",
    parameters = listOf("Ljava/lang/Runnable;")
)

object MyAppInitializeAdsAndRunFingerprint : Fingerprint(
    definingClass = MYAPP,
    name = "initializeAdsAndRun",
    returnType = "V",
    parameters = listOf("Ljava/lang/Runnable;")
)

object MyAppStartBannerManagerFingerprint : Fingerprint(
    definingClass = MYAPP,
    name = "startBannerManager",
    returnType = "V",
    parameters = emptyList()
)

object MyAppShowBannerAdFingerprint : Fingerprint(
    definingClass = MYAPP,
    name = "showBannerAd",
    returnType = "V",
    parameters = emptyList()
)

object MyAppShowBannerAdIfNecessaryFingerprint : Fingerprint(
    definingClass = MYAPP,
    name = "showBannerAdIfNecessary",
    returnType = "V",
    parameters = emptyList()
)

object BrowserIsShowBannerFingerprint : Fingerprint(
    definingClass = BROWSER_ACTIVITY,
    name = "isShowBanner",
    returnType = "Z",
    parameters = emptyList()
)

object MainIsShowBannerFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "isShowBanner",
    returnType = "Z",
    parameters = emptyList()
)

object TorrentDetailsIsShowBannerFingerprint : Fingerprint(
    definingClass = TORRENT_DETAILS,
    name = "isShowBanner",
    returnType = "Z",
    parameters = emptyList()
)

object AmazonServiceIsInitializedFingerprint : Fingerprint(
    definingClass = AMAZON_SERVICE,
    name = "isInitialized",
    returnType = "Z",
    parameters = emptyList()
)

object AmazonServiceHasAdFingerprint : Fingerprint(
    definingClass = AMAZON_SERVICE,
    name = "hasAd",
    returnType = "Z",
    parameters = listOf("F")
)

object AmazonServiceStartFingerprint : Fingerprint(
    definingClass = AMAZON_SERVICE,
    name = "start",
    returnType = "V",
    parameters = listOf("Z")
)

object AmazonServiceFetchFingerprint : Fingerprint(
    definingClass = AMAZON_SERVICE,
    name = "fetch",
    returnType = "V",
    parameters = emptyList()
)

object BannerManagerLoadFingerprint : Fingerprint(
    definingClass = BANNER_MANAGER,
    name = "load",
    returnType = "V",
    parameters = listOf("Z")
)

object BannerManagerResumeFingerprint : Fingerprint(
    definingClass = BANNER_MANAGER,
    name = "resume",
    returnType = "V",
    parameters = emptyList()
)

object BannerManagerPostAdFingerprint : Fingerprint(
    definingClass = BANNER_MANAGER,
    name = "postAd",
    returnType = "V",
    parameters = emptyList()
)

object BannerManagerRepostAdFingerprint : Fingerprint(
    definingClass = BANNER_MANAGER,
    name = "repostAd",
    returnType = "V",
    parameters = emptyList()
)

object BannerManagerSetNetworkAdShowingAndNotifyFingerprint : Fingerprint(
    definingClass = BANNER_MANAGER,
    name = "setNetworkAdShowingAndNotify",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Z")
)

object BannerManagerGetCurrentAdFingerprint : Fingerprint(
    definingClass = BANNER_MANAGER,
    name = "getCurrentAd",
    returnType = BANNER_INFO,
    parameters = emptyList()
)

object MainActivityOnCreateNavUpgradeFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "nav_upgrade"),
        methodCall(
            definingClass = "Landroidx/appcompat/app/AppCompatActivity;",
            name = "findViewById",
            parameters = listOf("I"),
            returnType = "Landroid/view/View;",
            location = MatchAfterImmediately()
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately())
    )
)

object MainActivityTitleFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    returnType = "L",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "update_app"),
        resourceLiteral(ResourceType.STRING, "idm_plus_on_sale")
    )
)

object MaxHeightConstructorTwoArgsFingerprint : Fingerprint(
    definingClass = MAX_HEIGHT_LINEAR_LAYOUT,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
)

object MaxHeightConstructorThreeArgsFingerprint : Fingerprint(
    definingClass = MAX_HEIGHT_LINEAR_LAYOUT,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I")
)

object MaxHeightOnMeasureFingerprint : Fingerprint(
    definingClass = MAX_HEIGHT_LINEAR_LAYOUT,
    name = "onMeasure",
    returnType = "V",
    parameters = listOf("I", "I")
)

object MainActivityPromoBarFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_FRAGMENT,
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "install_shoppers_search_desc"),
        resourceLiteral(ResourceType.STRING, "info_help_telegram"),
        resourceLiteral(ResourceType.STRING, "vpn_offer_x")
    )
)

object BannerInfoIsTileAdFingerprint : Fingerprint(
    definingClass = BANNER_INFO,
    name = "isTileAd",
    returnType = "Z",
    parameters = emptyList()
)

object LegacyStartPageHomepageFingerprint : Fingerprint(
    definingClass = LEGACY_START_PAGE,
    name = "getHomepage",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = LEGACY_START_PAGE,
            name = "getIconCss",
            parameters = listOf(SPONSORED_SHORTCUT),
            returnType = "Ljava/lang/String;",
            opcode = Opcode.INVOKE_STATIC
        ),
        methodCall(
            definingClass = LEGACY_START_PAGE,
            name = "getIconCss",
            parameters = listOf(SPONSORED_SHORTCUT),
            returnType = "Ljava/lang/String;",
            opcode = Opcode.INVOKE_STATIC
        )
    )
)

private val BROWSER_SETTINGS_LOADER_STRINGS = listOf(
    "search",
    "search_inc",
    "suggestions_choice",
    "suggestions_choice_inc",
    "rv_img_srch",
    "rv_img_srch_inc",
    "SUGGESTION_GOOGLE"
)

object BrowserSettingsLoaderFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf(CONTEXT, "Z"),
    strings = BROWSER_SETTINGS_LOADER_STRINGS
)

object BrowserSettingsImportLoaderFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf(CONTEXT, "L", "J"),
    strings = BROWSER_SETTINGS_LOADER_STRINGS
)
