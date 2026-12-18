// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.ConnectionsManagerPremiumFingerprint
import app.plus.patches.shared.PremiumCheckFingerprint
import com.android.tools.smali.dexlib2.Opcode

/**
 * Локальный премиум.
 *
 * Главная проверка статуса премиум в приложении — статический метод
 * wo8.b3(TLRPC$User)Z: он возвращает true, только если у объекта User
 * флаг premium и выполняется вспомогательная проверка g3. На него
 * ссылаются все премиум-гейты (ProfileActivity, h64, l72, wie, u4a,
 * sf4, ImageReceiver, iha, i14, eka, co6 — 12 вызывающих точек): лимиты
 * премиум-функций, облачные стикеры, премиум-эмодзи, скрытие рекламы и
 * т.п.
 *
 * Перезписываем начало метода на «не null → true, null → false»: любой
 * пользователь (включая текущий аккаунт) считается премиум локально,
 * все функции премиум доступны без подписки.
 *
 * Дополнительно форсим премиум в конструкторе ConnectionsManager
 * (iget-boolean v0, v0, Lorg/telegram/tgnet/TLRPC$User;->premium:Z →
 * const/4 v0, 0x1): статус премиум текущего пользователя при
 * инициализации соединений всегда true.
 *
 * Якорь проверен непосредственно в stock-смали Plus Messenger 13.4.6.1
 * (v2.8.1): wo8.smali, .method public static b3(Lorg/telegram/tgnet/TLRPC$User;)Z
 * и ConnectionsManager.smali, .method public constructor <init>(I)V.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramPremiumPatch = bytecodePatch(
    name = "11 Premium",
    description = "Локальный премиум: центральная проверка премиум wo8.b3(User) всегда возвращает true для ненулевого пользователя и премиум-флаг в конструкторе ConnectionsManager форсится в true — все премиум-функции доступны локально без подписки.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    category("Premium ⭐")

    execute {
        PremiumCheckFingerprint.methodOrNull?.apply {
            // Сохраняем оригинальное поведение для null (как в stock-коде: false),
            // для любого ненулевого пользователя — true. Остальной код метода
            // становится недостижимым.
            addInstructionsWithLabels(
                0,
                """
                    if-eqz p0, :premium_false
                    const/4 p0, 0x1
                    return p0
                    :premium_false
                    const/4 p0, 0x0
                    return p0
                """,
                ExternalLabel("premium_false", getInstruction(0)),
            )
        } ?: throw PatchException("Фингерпринт премиум-проверки wo8.b3 не найден")

        // Форсим премиум в конструкторе ConnectionsManager:
        // iget-boolean v0, v0, Lorg/telegram/tgnet/TLRPC$User;->premium:Z →
        // const/4 v0, 0x1 (результат уходит в :cond_7 → move/from16 v17, v0).
        ConnectionsManagerPremiumFingerprint.methodOrNull?.apply {
            val instructions = implementation?.instructions?.toList()
                ?: throw PatchException("Нет тела метода ConnectionsManager.<init>")

            val igetIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IGET_BOOLEAN &&
                    instruction.toString().contains(
                        "Lorg/telegram/tgnet/TLRPC\$User;->premium:Z"
                    )
            }
            if (igetIndex < 0) {
                throw PatchException("Фингерпринт премиум-проверки ConnectionsManager.<init> не найден")
            }

            replaceInstruction(igetIndex, "const/4 v0, 0x1")
        } ?: throw PatchException("Фингерпринт премиум-проверки ConnectionsManager.<init> не найден")
    }
}
