package app.morphe.patches.rustoretv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val adRequestsDisabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    name = "areAdvertisementRequestsDisabled",
    returnType = "Ljava/lang/Object;",
)

private val adminAdEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    name = "isAdminAdEnabled",
    returnType = "Ljava/lang/Object;",
)

private val adPreloadEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    name = "isPreloadEnabled",
    returnType = "Ljava/lang/Object;",
)

private val adTunnelStateSendingEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    name = "isTunnelStateSendingEnabled",
    returnType = "Ljava/lang/Object;",
)

private val promoEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/promo/api/domain/PromoRemoteConfig;",
    name = "isEnabled",
    returnType = "Ljava/lang/Object;",
)

private val promoRunningLineFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/promo/api/domain/PromoRemoteConfig;",
    name = "isRunningLineEnabled",
    returnType = "Ljava/lang/Object;",
)

private val promoEasterEggFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/promo/api/domain/PromoRemoteConfig;",
    name = "isEasterEggPromoEnabled",
    returnType = "Ljava/lang/Object;",
)

private val promoInAppDeeplinkFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/promo/api/domain/PromoRemoteConfig;",
    name = "isInAppDeeplinkEnabled",
    returnType = "Ljava/lang/Object;",
)

private val startRecTvEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/storeapp/recommendation/start/tv/impl/domain/StoreAppRecommendationStartTvRemoteConfig;",
    name = "isEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkv/e;"),
)

private val shouldShowStartRecFingerprint = methodFingerprint(
    definingClass = "Lac0/l;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lmv/c;"),
)

@Suppress("unused")
val disableAdsAndPromoPatch = bytecodePatch(
    name = "Отключение рекламы и промо",
    description = "Отключает рекламные запросы, промо-баннеры и экран «Установите сразу» при запуске.",
    default = true,
) {
    compatibleWith(RUSTORE_TV_COMPATIBILITY)

    execute {
        adRequestsDisabledFingerprint.method.addInstructions(0, TRUE_RESULT.trimIndent())

        listOf(
            adminAdEnabledFingerprint,
            adPreloadEnabledFingerprint,
            adTunnelStateSendingEnabledFingerprint,
            promoEnabledFingerprint,
            promoRunningLineFingerprint,
            promoEasterEggFingerprint,
            promoInAppDeeplinkFingerprint,
            startRecTvEnabledFingerprint,
            shouldShowStartRecFingerprint,
        ).forEach { it.method.addInstructions(0, FALSE_RESULT.trimIndent()) }
    }
}
