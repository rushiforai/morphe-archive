// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.GetPromoDataFingerprint

/**
 * Remove ads.
 *
 * Отключает загрузку «промо»-данных: метод W(Z)V (getPromoData) в MessagesController
 * (Lco8) переписывается в return-void — приложение не запрашивает и не обрабатывает
 * спонсорские/промо-сообщения.
 *
 * Адаптировано из инструкции MT Manager: поиск .method public final W(Z)V,
 * замена тела метода на return-void.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramRemoveAdsPatch = bytecodePatch(
    name = "09 Remove ads",
    description = "Отключает загрузку промо-данных: getPromoData (Lco8.W) переписывается в return-void, спонсорские сообщения не запрашиваются.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // getPromoData → return-void.
        GetPromoDataFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }
    }
}
