package app.morphe.patches.rustore

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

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

private val sduiPromoEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/sdui/promo/impl/domain/SduiPromoRemoteConfig;",
    name = "isEnabled",
    returnType = "Ljava/lang/Object;",
)

private val inAppNotificationEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/notification/inapp/impl/domain/InAppNotificationRemoteConfig;",
    name = "isEnabled",
    returnType = "Ljava/lang/Object;",
)

private val npsSurveyEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/nps/impl/domain/NpsRemoteConfig;",
    name = "isSurveyEnabled",
    returnType = "Ljava/lang/Object;",
)

private val reviewPromptPlacementsFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/storeapp/review/prompt/impl/domain/ReviewPromptRemoteConfig;",
    name = "placements",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureReviewPromptPlacements"),
)

private val onboardingBenefitsEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/onboarding/benefits/api/domain/OnboardingBenefitsRemoteConfig;",
    name = "isBenefitsEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureStartFlowBenefitsEnabled"),
)

private val onboardingInterestsEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/onboarding/interests/api/domain/OnboardingInterestsRemoteConfig;",
    name = "isInterestsEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureStartFlowInterestsEnabled"),
)

@Suppress("unused")
val hidePromoPatch = bytecodePatch(
    name = "Скрытие промо-баннеров и опросов",
    description = "Отключает промо-акции, бегущие строки, всплывающие уведомления, опросы (NPS), запросы на оценку и лишний онбординг.",
    default = true,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        reviewPromptPlacementsFingerprint.method.addInstructions(0, EMPTY_LIST_RESULT.trimIndent())

        listOf(
            promoEnabledFingerprint,
            promoRunningLineFingerprint,
            promoEasterEggFingerprint,
            promoInAppDeeplinkFingerprint,
            sduiPromoEnabledFingerprint,
            inAppNotificationEnabledFingerprint,
            npsSurveyEnabledFingerprint,
            onboardingBenefitsEnabledFingerprint,
            onboardingInterestsEnabledFingerprint,
        ).forEach { it.method.addInstructions(0, FALSE_RESULT.trimIndent()) }
    }
}
