package app.morphe.patches.rustore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val adDelegateLoadSingleFingerprint = methodFingerprint(
    definingClass = "Le41/r;",
    name = "K1",
    returnType = "Ljava/lang/Object;",
)

private val adDelegateLoadMultiFingerprint = methodFingerprint(
    definingClass = "Le41/r;",
    name = "c7",
    returnType = "Ljava/lang/Object;",
)

private val adDelegateRefreshFingerprint = methodFingerprint(
    definingClass = "Le41/r;",
    name = "G5",
    returnType = "Ljava/lang/Object;",
)

private val adDelegatePrefetchFingerprint = methodFingerprint(
    definingClass = "Le41/r;",
    name = "r2",
    returnType = "V",
)

private val prefetchAdInteractorFingerprint = methodFingerprint(
    definingClass = "Ld41/q0;",
    name = "a",
    returnType = "Ljava/lang/Object;",
)

private val vkrAdInitFingerprint = methodFingerprint(
    definingClass = "Lb41/c1;",
    name = "c",
    returnType = "Ljava/lang/Object;",
)

private val rawAdvertisementRepositoryGetFingerprint = methodFingerprint(
    definingClass = "Lb41/v0;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/util/List;",
        "Lw31/c;",
        "Ljava/util/List;",
        "Lt31/d;",
        "Ljava/util/UUID;",
        "Z",
        "Z",
        "Ljava/lang/Boolean;",
        "Lru/vk/store/lib/benchmark/score/PerformanceRating;",
        "Lqp0/d;",
    ),
)

private val postViewAdActionFingerprint = methodFingerprint(
    definingClass = "Ln41/f;",
    name = "a",
    returnType = "Ljava/io/Serializable;",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/UUID;", "Lqp0/d;"),
)

private val postViewAdActionVkrFingerprint = methodFingerprint(
    definingClass = "Ln41/m;",
    name = "a",
    returnType = "Ljava/io/Serializable;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/UUID;", "Lqp0/d;"),
)

private val promoTrackingUrlFingerprint = methodFingerprint(
    definingClass = "Lly1/k;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "Lqp0/d;"),
)

private val adRemoteConfigRequestsDisabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    name = "areAdvertisementRequestsDisabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureAdvertisementRequestsDisabled"),
)

private val adRemoteConfigAdminEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    name = "isAdminAdEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureAdvertisementAdminEnabled"),
)

private val adRemoteConfigPreloadEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    name = "isPreloadEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureAdvertisementPreloadEnabled"),
)

private val adTunnelStateSendingEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/advertisement/api/domain/AdvertisementRemoteConfig;",
    name = "isTunnelStateSendingEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureAdvertisementTunnelStateSendingEnabled"),
)

private val selectionAdBackendEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/storeapp/selection/advertisement/api/domain/SelectionAdvertisementRemoteConfig;",
    name = "isBackendAdsEnabled",
    returnType = "Ljava/lang/Object;",
)

private val selectionAdSourceEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/storeapp/selection/advertisement/api/domain/SelectionAdvertisementRemoteConfig;",
    name = "isBackendAdSourceEnabled",
    returnType = "Ljava/lang/Object;",
)

private val paymentsPromotionsEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/payments/promotion/api/domain/PaymentsPromotionRemoteConfig;",
    name = "isPromotionsEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featurePaymentsPromotionsEnabled"),
)

private val directAutoInstallEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/storeapp/details/direct/impl/domain/StoreAppDetailsDirectRemoteConfig;",
    name = "isAutoInstallEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureStoreAppDetailsDirectAutoInstallEnabled"),
)

private val googleAdvertisingIdFingerprint = methodFingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;",
    name = "getAdvertisingIdInfo",
    returnType = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Creating AdvertisingIdClient"),
)

private val advertisementIdsClassFingerprint = Fingerprint(
    strings = listOf("AdvertisementIds(gaid=", ", hoaid=", ", androidId="),
)

private val advertisementIdsConstructorFingerprint = Fingerprint(
    classFingerprint = advertisementIdsClassFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = List(6) { "Ljava/lang/String;" },
)

private val settingClassFingerprint = Fingerprint(
    strings = listOf("Setting(settingId=", ", iconUrl=", ", value="),
)

private val settingConstructorFingerprint = Fingerprint(
    classFingerprint = settingClassFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Z"),
)

private val agreementSettingClassFingerprint = Fingerprint(
    strings = listOf("AgreementSetting(id=", ", value="),
)

private val agreementSettingConstructorFingerprint = Fingerprint(
    classFingerprint = agreementSettingClassFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf("J", "Z"),
)

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Отключение рекламы",
    description = "Отключает рекламные блоки (VK Реклама / MyTarget), post-view запросы, промо-пиксели, автоустановку с рекламы и обнуляет рекламный ID.",
    default = true,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        listOf(
            adDelegateLoadSingleFingerprint,
            adDelegateLoadMultiFingerprint,
            adDelegateRefreshFingerprint,
            prefetchAdInteractorFingerprint,
            promoTrackingUrlFingerprint,
        ).forEach { it.method.addInstructions(0, UNIT_RESULT.trimIndent()) }

        adDelegatePrefetchFingerprint.method.addInstruction(0, "return-void")

        vkrAdInitFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )

        rawAdvertisementRepositoryGetFingerprint.method.addInstructions(0, EMPTY_LIST_RESULT.trimIndent())
        postViewAdActionFingerprint.method.addInstructions(0, EMPTY_MAP_RESULT.trimIndent())
        postViewAdActionVkrFingerprint.method.addInstructions(0, EMPTY_MAP_RESULT.trimIndent())

        adRemoteConfigRequestsDisabledFingerprint.method.addInstructions(0, TRUE_RESULT.trimIndent())

        listOf(
            adRemoteConfigAdminEnabledFingerprint,
            adRemoteConfigPreloadEnabledFingerprint,
            adTunnelStateSendingEnabledFingerprint,
            selectionAdBackendEnabledFingerprint,
            selectionAdSourceEnabledFingerprint,
            paymentsPromotionsEnabledFingerprint,
            directAutoInstallEnabledFingerprint,
        ).forEach { it.method.addInstructions(0, FALSE_RESULT.trimIndent()) }

        googleAdvertisingIdFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lcom/google/android/gms/ads/identifier/AdvertisingIdClient${'$'}Info;
                const-string v1, "00000000-0000-0000-0000-000000000000"
                const/4 v2, 0x1
                invoke-direct {v0, v1, v2}, Lcom/google/android/gms/ads/identifier/AdvertisingIdClient${'$'}Info;-><init>(Ljava/lang/String;Z)V
                return-object v0
            """.trimIndent(),
        )

        advertisementIdsConstructorFingerprint.method.addInstructions(
            0,
            """
                const-string p1, "00000000-0000-0000-0000-000000000000"
                const-string p2, "00000000-0000-0000-0000-000000000000"
                const/4 p3, 0x0
                const/4 p4, 0x0
                const/4 p5, 0x0
            """.trimIndent(),
        )

        settingConstructorFingerprint.method.addInstruction(0, "const/4 p6, 0x0")
        agreementSettingConstructorFingerprint.method.addInstruction(0, "const/4 p3, 0x0")
    }
}
