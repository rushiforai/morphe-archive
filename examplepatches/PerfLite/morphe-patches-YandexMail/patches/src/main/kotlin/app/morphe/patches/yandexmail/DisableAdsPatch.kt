package app.morphe.patches.yandexmail

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private object IsAdEnabledSuspendFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/ads/availability/usecase/b;",
    name = "b",
    returnType = "Ljava/lang/Object;",
)

private object IsAdEnabledFlowFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/ads/availability/usecase/IsAdEnabledUseCase\$getIsAdEnabledFlow\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
)

private object CleanAdsAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/ads/b;",
    name = "b",
    returnType = "Z",
)

private object NativeAdsProviderReloadFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/ads/h;",
    name = "b",
    returnType = "Lcy;",
)

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Отключение рекламы",
    description = "Отключает рекламные баннеры, нижний рекламный блок и нативную рекламу в списке писем.",
    default = true,
) {
    compatibleWith(YANDEX_MAIL_COMPATIBILITY)

    execute {
        IsAdEnabledSuspendFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent(),
        )

        IsAdEnabledFlowFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent(),
        )

        CleanAdsAvailabilityFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        NativeAdsProviderReloadFingerprint.method.addInstructions(
            0,
            """
                return-object p0
            """.trimIndent(),
        )
    }
}
