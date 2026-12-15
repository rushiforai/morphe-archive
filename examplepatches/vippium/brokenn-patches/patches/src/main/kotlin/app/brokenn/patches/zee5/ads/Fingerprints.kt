package app.brokenn.patches.zee5.ads

import app.morphe.patcher.Fingerprint

// ZEE5 ads DTOs + config — definingClass makes version-robust against obfuscation/internal renames.
internal object AdTagUrlFingerprint : Fingerprint(
    definingClass = "Lcom/zee/mediaplayer/config/a;",
    name = "getAdTagUrl",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

internal object VideoAdTagFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/InterstitialAdsDto;",
    name = "getVideoAdTag",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

internal object SplashAdTagFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/InterstitialAdsDto;",
    name = "getSplashAdTag",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

internal object AppExitAdTagFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/InterstitialAdsDto;",
    name = "getAppExitAdTag",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

internal object MastheadAdsFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdsConfigDto;",
    name = "getMastheadAds",
    parameters = listOf(),
    returnType = "Lcom/zee5/data/network/dto/AdConfigDto;",
)

internal object MastheadImageFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdsConfigDto;",
    name = "getMastheadImage",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

internal object MastheadVideoFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdsConfigDto;",
    name = "getMastheadVideo",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

internal object NativeTagsAdsFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdsConfigDto;",
    name = "getNativeTagsAds",
    parameters = listOf(),
    returnType = "Lcom/zee5/data/network/dto/AdConfigDto;",
)

internal object InterstitialAdsFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdsConfigDto;",
    name = "getInterstitialAds",
    parameters = listOf(),
    returnType = "Lcom/zee5/data/network/dto/InterstitialAdsDto;",
)

internal object DisplayAdsKeyValueFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdsConfigDto;",
    name = "getDisplayAdsKeyValue",
    parameters = listOf(),
    returnType = "Lcom/zee5/data/network/dto/DisplayAdKeyValue;",
)

internal object AdDetailsVideoAdsFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdDetailsDto;",
    name = "getVideoAds",
    parameters = listOf(),
    returnType = "Ljava/util/List;",
)

internal object AdDetailsCompanionAdsFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdDetailsDto;",
    name = "getCompanionAds",
    parameters = listOf(),
    returnType = "Ljava/util/List;",
)

internal object AdDetailsNativeCarouselFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdDetailsDto;",
    name = "getNativeCarousel",
    parameters = listOf(),
    returnType = "Lcom/zee5/data/network/dto/ads/NativeCarouselDto;",
)

internal object AdDetailsOverlayAdsFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdDetailsDto;",
    name = "getOverlayAds",
    parameters = listOf(),
    returnType = "Lcom/zee5/data/network/dto/ads/OverlayAdsDto;",
)

internal object AdDetailsZasPromoAdsFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdDetailsDto;",
    name = "getZasPromoAds",
    parameters = listOf(),
    returnType = "Ljava/util/List;",
)

internal object AdDetailsPreRollDaiUrlFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/data/network/dto/AdDetailsDto;",
    name = "getPreRollDaiSlateUrl",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

internal object PlayerAdBannerFingerprint : Fingerprint(
    definingClass = "Lcom/zee/mediaplayer/exo/i;",
    name = "d",
    parameters = listOf("Ljava/util/List;", "I", "J"),
    returnType = "V",
)

internal object PlaybackViewAttachFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/presentation/player/core/d;",
    name = "attachPlaybackView",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

internal object AdsVisibilityFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/domain/entities/ads/a;",
    name = "isAdVisible",
    parameters = listOf(),
    returnType = "Z",
)

internal object OverlayAdsVisibleFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/presentation/consumption/OverlayAdsState;",
    name = "isOverlayAdsVisible",
    parameters = listOf(),
    returnType = "Z",
)

internal object ShowInterstitialFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/presentation/widget/ad/a;",
    name = "tryToShowInterstitialAd",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/zee5/domain/entities/ads/i;",
        "Lkotlin/jvm/functions/Function1;",
    ),
    returnType = "Z",
)

internal object CleverTapNudgeComposableFingerprint : Fingerprint(
    definingClass = "Lcom/zee5/presentation/widget/cell/view/overlay/composables/q;",
    name = "CTNativeDisplayNudgeView",
    returnType = "V",
)
