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
internal const val KODIK_AD_ACTIVITY =
    "Lcom/swiftsoft/anixartd/ui/activity/kodik/KodikAdActivity;"

// The only ()Z method in MainPresenter suppresses banners in both 11.1 and 11.3.
object AdsSuppressedFingerprint : Fingerprint(
    definingClass = "Lcom/swiftsoft/anixartd/presentation/main/MainPresenter;",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * DisplayCompat (Activity) -> void: programmatically re-creates/measures the banner strip
 * when the main fragment is hidden. Patched to return immediately.
 */
object DisplayCompatStripFingerprint : Fingerprint(
    definingClass = DISPLAY_COMPAT,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

/**
 * ViewportSizeCalculator (Activity) -> void: second place that programmatically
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
