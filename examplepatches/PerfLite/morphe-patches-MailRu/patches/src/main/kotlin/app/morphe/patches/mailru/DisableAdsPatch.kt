package app.morphe.patches.mailru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private object SubscriptionIsAdsEnabledFingerprint : Fingerprint(
    definingClass = "Lru/mail/SubscriptionManager;",
    name = "isAdsEnabled",
    returnType = "Z",
)

private object SubscriptionIsCurrentAccountFullAdsFingerprint : Fingerprint(
    definingClass = "Lru/mail/SubscriptionManager;",
    name = "isCurrentAccountFullAdsUser",
    returnType = "Z",
)

private object SubscriptionIsShowMeAdsDisabledFingerprint : Fingerprint(
    definingClass = "Lru/mail/SubscriptionManager;",
    name = "isShowMeAdsDisabled",
    returnType = "Z",
)

private object AdFloorIsAdsEnabledFingerprint : Fingerprint(
    definingClass = "Lru/mail/ads/banner/floor/impl/domain/AdFloorIsAdsEnabledUseCaseImpl;",
    name = "invoke",
    returnType = "Z",
)

private object KotlettLaunchLoadFingerprint : Fingerprint(
    definingClass = "Lru/mail/ads/kotlett/data/impl/AdPlaceLoadSessionImpl;",
    name = "launchLoad",
    returnType = "V",
)

private object MyTargetLoadAdsFingerprint : Fingerprint(
    definingClass = "Lru/mail/logic/mytarget/MyTargetAdsManagerImpl;",
    name = "loadAds",
    returnType = "V",
)

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Отключение рекламы",
    description = "Отключает рекламные баннеры в списке писем, нижний рекламный блок (AdFloor), полноэкранную рекламу и блоки MyTarget.",
    default = true,
) {
    compatibleWith(MAIL_RU_COMPATIBILITY)

    execute {
        SubscriptionIsAdsEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        SubscriptionIsCurrentAccountFullAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        SubscriptionIsShowMeAdsDisabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        AdFloorIsAdsEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        KotlettLaunchLoadFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )

        MyTargetLoadAdsFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )
    }
}
