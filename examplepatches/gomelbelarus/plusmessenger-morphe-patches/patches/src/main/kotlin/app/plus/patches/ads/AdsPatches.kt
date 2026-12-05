// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS

@Suppress("unused")
val hideSponsoredMessagesPatch = patch(
    name = "Hide sponsored messages",
    description = "Убирает рекламные (спонсорские) посты в каналах и ботах. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Запрос рекламы никогда не отправляется, вызывающий код получает null
        // (как будто реклама ещё не загружена).
        GetSponsoredMessagesFingerprint.method.returnEarly(null)
        // Реклама в ленте каналов.
        GetFeedSponsoredMessagesFingerprint.methodOrNull?.returnEarly()
    }
}

@Suppress("unused")
val hideProxySponsorPatch = patch(
    name = "Hide proxy sponsor",
    description = "Убирает спонсорский канал, который закрепляет прокси (promo data). Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        GetPromoDataFingerprint.method.returnEarly()
    }
}

@Suppress("unused")
val hideVideoAdsPatch = patch(
    name = "Hide video ads",
    description = "Убирает рекламу в видео. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        VideoAdsLoadFingerprint.method.returnEarly()
    }
}
