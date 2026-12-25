package app.purepatches.pure.promotions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.instanceOf
import app.morphe.patcher.string

internal object FeedPromoPositionFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        name = "toString",
        filters = listOf(string("PositionConfig(offset="))
    ),
    name = "<init>",
    parameters = listOf("I", "I")
)

internal object GiftPromoFrequencyFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        name = "toString",
        filters = listOf(string("GiftPromoHeadFrequencyExperimentConfig(variant="))
    ),
    name = "<init>",
    parameters = listOf(GIFT_PROMO_VARIANT_CLASS)
)

internal object PopupPromoFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        instanceOf(
            "Lcom/soulplatform/pure/screen/authorizedFlow/domain/promo/" +
                "PromoCheckerWrapper\$produceGlobalUIEventIfNeeds\$1;"
        )
    )
)

internal object ChatListBannersFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(instanceOf("Lapp/pure/core/chats/data/dao/BannersDaoImpl\$loadPromoBanners\$1;"))
)

internal object CallPromoFingerprint : Fingerprint(
    definingClass = "Lcom/soulplatform/pure/screen/chats/chatRoom/domain/ChatRoomInteractor\$isCallPromoAvailable\$2;",
    name = "invokeSuspend"
)
