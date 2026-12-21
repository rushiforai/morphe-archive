package app.error404rt.patches.anixart

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val EPISODES_FRAGMENT =
    "Lcom/swiftsoft/anixartd/ui/fragment/main/episodes/EpisodesFragment;"
private const val INTERSTITIAL_AD = "Lcom/yandex/mobile/ads/interstitial/InterstitialAd;"
private const val INTERSTITIAL_LOADER = "Lcom/yandex/mobile/ads/interstitial/InterstitialAdLoader;"
private const val DISPLAY_COMPAT = "Lcom/swiftsoft/anixartd/utils/ui/DisplayCompat;"
private const val VIEWPORT_SIZE_CALCULATOR =
    "Lcom/swiftsoft/anixartd/utils/ui/ViewportSizeCalculator;"
private const val MAIN_ACTIVITY = "Lcom/swiftsoft/anixartd/ui/activity/MainActivity;"
private const val VISIBILITY_EVENT =
    "Lcom/swiftsoft/anixartd/utils/events/lI1lIl11Il;"
private const val REFRESH_EVENT =
    "Lcom/swiftsoft/anixartd/utils/events/IlIlIlIlI1;"

internal const val MAIN_PRESENTER =
    "Lcom/swiftsoft/anixartd/presentation/main/MainPresenter;"
internal const val AD_PREDICATE_METHOD = "IIlI1Il111"

internal const val KODIK_AD_ACTIVITY =
    "Lcom/swiftsoft/anixartd/ui/activity/kodik/KodikAdActivity;"

/**
 * MainPresenter.IIlI1Il111(): Z in Anixart 11.1 (name is obfuscated, class name is not).
 * It is the only Boolean-returning method in MainPresenter and the app's banner-ad gate:
 *  - MainActivity.onCreate hides the strip and skips the banner setup when it is true;
 *  - the fragment-visible event handler only loads a banner when it is true;
 *  - the fragment-visibility handler shows the strip on a hidden main fragment when it is true.
 *
 * Patching it to return false keeps the strip hidden in the visibility handler and makes the
 * refresh handler skip banner loading.
 */
object AdsSuppressedFingerprint : Fingerprint(
    definingClass = MAIN_PRESENTER,
    returnType = "Z",
)

/**
 * MainActivity.onCreate(Bundle): sets up and loads the banner unless the ad gate is true.
 * Patched to always take the hide-strip branch.
 */
object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * MainActivity.Il111llIll(lI1lIl11Il): fragment visibility handler. It shows the banner strip
 * (height 50dp, "Реклама" label, BannerAdView visible) when the ad gate is true and the main
 * fragment becomes hidden. Patched to always take the hide-strip branch.
 */
object MainActivityVisibilityEventFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    returnType = "V",
    parameters = listOf(VISIBILITY_EVENT),
)

/**
 * MainActivity.ll1Il11IIl(IlIlIlIlI1): banner refresh handler, only reloads the banner ad.
 * Patched to return immediately.
 */
object MainActivityRefreshEventFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    returnType = "V",
    parameters = listOf(REFRESH_EVENT),
)

/**
 * DisplayCompat.IlIllIllll(Activity): programmatically re-creates/measures the banner strip
 * when the main fragment is hidden. Patched to return immediately.
 */
object DisplayCompatStripFingerprint : Fingerprint(
    definingClass = DISPLAY_COMPAT,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

/**
 * ViewportSizeCalculator.lII1II1I1I(Activity): second place that programmatically
 * re-creates the banner strip when the main fragment is hidden. Patched to return immediately.
 */
object ViewportStripFingerprint : Fingerprint(
    definingClass = VIEWPORT_SIZE_CALCULATOR,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

/**
 * KodikAdActivity.onCreate(Bundle). Anchored by the "KodikInterface" string,
 * which is passed to WebView.addJavascriptInterface in this method.
 */
object KodikAdOnCreateFingerprint : Fingerprint(
    definingClass = KODIK_AD_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    strings = listOf(
        "KodikInterface",
    )
)

/**
 * EpisodesFragment.onShowKodikAd(Episode, int, int) - not obfuscated (MVP view callback).
 * Shows a one-time "ad info" disclaimer dialog, then launches KodikAdActivity.
 */
object KodikAdShowFingerprint : Fingerprint(
    definingClass = EPISODES_FRAGMENT,
    name = "onShowKodikAd",
    returnType = "V",
)

object InterstitialLoadFingerprint : Fingerprint(
    definingClass = EPISODES_FRAGMENT,
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = INTERSTITIAL_LOADER,
            name = "loadAd",
        )
    )
)

object InterstitialShowFingerprint : Fingerprint(
    definingClass = EPISODES_FRAGMENT,
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = INTERSTITIAL_AD,
            name = "show",
        )
    )
)

private const val STREAMING_CONTROLLER =
    "Lcom/swiftsoft/anixartd/ui/controller/main/streaming/ReleaseStreamingPlatformUiController"
private const val RELEASE_ENTITY =
    "Lcom/swiftsoft/anixartd/database/entity/release/Release;"

internal object StreamingResultsFingerprint : Fingerprint(
    definingClass = STREAMING_CONTROLLER + ";",
    name = "buildModels",
    returnType = "V",
    parameters = listOf("J", "Ljava/util/List;", "Z", "J", STREAMING_CONTROLLER + "\$Listener;"),
    strings = listOf("releaseThirdPartyPlatform"),
)

/**
 * Release.isThirdPartyPlatformsDisabled(): Z. ReleaseWatchAccess treats a release with
 * third-party platforms disabled as restricted, which makes EpisodesPresenter refuse to play
 * or download episodes. Forcing it to false keeps the watch access unrestricted.
 */
internal object ThirdPartyPlatformsDisabledFingerprint : Fingerprint(
    definingClass = RELEASE_ENTITY,
    name = "isThirdPartyPlatformsDisabled",
    returnType = "Z",
)
