/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.audible.upselling

import app.morphe.patcher.Fingerprint

// Maps the bookwall sections — membership upsell card is produced here.
internal object BookwallSectionMapperFingerprint : Fingerprint(
    definingClass = "Lcom/audible/application/orchestration/bookwallSection/BookwallSectionMapper;",
    returnType = "Lcom/audible/business/common/orchestration/OrchestrationWidgetModel;",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Lcom/audible/business/common/orchestration/PageSectionData;",
        "Lcom/audible/common/orchestration/OrchestrationScreenContext;",
    ),
)

// Decides whether the free-trial upsell bottom sheet should be shown on app home.
internal object AppHomeBottomSheetCoordinatorFingerprint : Fingerprint(
    definingClass = "Lcom/audible/application/apphome/domain/AppHomeBottomSheetCoordinatorUseCase;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Z", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)
