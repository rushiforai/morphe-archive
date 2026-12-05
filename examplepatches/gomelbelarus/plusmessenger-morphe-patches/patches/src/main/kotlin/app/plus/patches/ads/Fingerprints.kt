// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance

/**
 * MessagesController.getSponsoredMessages(long dialogId) — запрос рекламы
 * в каналах и ботах (в этой сборке: co8.f2(J)Lzn8;).
 */
internal object GetSponsoredMessagesFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("J"),
    filters = listOf(
        newInstance("Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;")
    )
)

/**
 * Загрузка рекламы в ленте/поиске каналов (sz8.e1(I)V).
 */
internal object GetFeedSponsoredMessagesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        newInstance("Lorg/telegram/tgnet/tl/TL_feed\$TL_feed_getSponsoredMessages;")
    )
)

/**
 * MessagesController.checkPromoInfo / loadPromoData — закреплённый
 * «спонсорский» канал от прокси (co8.W(Z)V).
 */
internal object GetPromoDataFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        newInstance("Lorg/telegram/tgnet/TLRPC\$TL_help_getPromoData;")
    )
)

/** Реклама в видеоплеере. Имя класса не обфусцировано. */
internal object VideoAdsLoadFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/messenger/video/VideoAds;",
    name = "load",
    returnType = "V",
    parameters = listOf()
)
