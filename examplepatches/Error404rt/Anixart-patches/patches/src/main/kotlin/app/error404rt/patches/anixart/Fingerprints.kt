package app.error404rt.patches.anixart

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val EPISODES_FRAGMENT =
    "Lcom/swiftsoft/anixartd/ui/fragment/main/episodes/EpisodesFragment;"
private const val INTERSTITIAL_AD = "Lcom/yandex/mobile/ads/interstitial/InterstitialAd;"
private const val INTERSTITIAL_LOADER = "Lcom/yandex/mobile/ads/interstitial/InterstitialAdLoader;"
private const val MAIN_PRESENTER = "Lcom/swiftsoft/anixartd/presentation/main/MainPresenter;"
private const val DISPLAY_COMPAT = "Lcom/swiftsoft/anixartd/utils/ui/DisplayCompat;"

internal const val KODIK_AD_ACTIVITY =
    "Lcom/swiftsoft/anixartd/ui/activity/kodik/KodikAdActivity;"

/**
 * MainPresenter.I11l11lll1(): Z in Anixart 11.3.
 *
 * This is the app's current "ads are suppressed for this user" predicate.
 * MainActivity uses true to collapse the banner container to zero height and hide
 * BannerAdView; its banner load paths also run only when this returns false.
 */
object AdsSuppressedFingerprint : Fingerprint(
    definingClass = MAIN_PRESENTER,
    name = "I11l11lll1",
    returnType = "Z",
)

/**
 * DisplayCompat.IIIIllIII1(Activity): rebuilds the fallback ad strip and its
 * centered "Реклама" label when the normal banner view is unavailable.
 */
object BannerPlaceholderFingerprint : Fingerprint(
    definingClass = DISPLAY_COMPAT,
    name = "IIIIllIII1",
    returnType = "V",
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
