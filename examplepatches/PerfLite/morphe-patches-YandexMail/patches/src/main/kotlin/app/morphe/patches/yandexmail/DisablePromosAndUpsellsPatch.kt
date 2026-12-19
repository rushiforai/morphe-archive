package app.morphe.patches.yandexmail

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch

private object PromozavrLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/promozavr/e;",
    name = "d",
    returnType = "V",
)

private object PromoViewModelStartContributorsFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/promo_framework/presentation/c;",
    name = "e",
    returnType = "V",
)

private object PromoTipPresenterInitFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/ui/presenters/promos/a;",
    name = "<init>",
    returnType = "V",
)

private object PromoTipPresenterUpdateOptInFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/ui/presenters/promos/a;",
    name = "n",
    returnType = "V",
)

private object PurchaseDebtBannerUiStateFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/maillist/purchase_debt/PurchaseDebtBannerViewModel\$uiState\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
)

private object StoriesShouldShowFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/ui/presenters/t;",
    name = "l",
    returnType = "Z",
    parameters = listOf("Lcom/yandex/mail/message_container/Container2;"),
)

@Suppress("unused")
val disablePromosAndUpsellsPatch = bytecodePatch(
    name = "Отключение промо-баннеров и апселов Яндекс 360",
    description = "Отключает всплывающие промо-окна Promozavr, промо-баннеры, Stories, подсказки в списке писем и баннер оплаты Яндекс 360.",
    default = true,
) {
    compatibleWith(YANDEX_MAIL_COMPATIBILITY)

    execute {
        // 1. Disable Promozavr fullscreen/onboarding upsells
        PromozavrLaunchFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )

        // 2. Disable inline promo-framework banners (EmailList + Compose)
        PromoViewModelStartContributorsFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )

        // 3. Clear PromoTipPresenter strategies map so loadPromoTip() cleanly skips tips
        PromoTipPresenterInitFingerprint.method.apply {
            val returnIndex = instructions.lastIndex
            addInstructions(
                returnIndex,
                """
                    iget-object v0, p0, Lcom/yandex/mail/ui/presenters/promos/a;->n:Ljava/util/LinkedHashMap;
                    invoke-virtual {v0}, Ljava/util/LinkedHashMap;->clear()V
                """.trimIndent(),
            )
        }

        // 4. Disable opt-in promo updates
        PromoTipPresenterUpdateOptInFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )

        // 5. Hide Yandex 360 subscription debt banner
        PurchaseDebtBannerUiStateFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lu6m;
                const/4 v1, 0x0
                sget-object v2, Lr6m;->c:Lr6m;
                invoke-direct {v0, v1, v2}, Lu6m;-><init>(ZLo9k;)V
                return-object v0
            """.trimIndent(),
        )

        // 6. Hide top Stories strip ("Красивый адрес", "Телемост в Почте", etc.)
        StoriesShouldShowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
