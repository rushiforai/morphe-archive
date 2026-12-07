// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.GetRestrictionReasonFingerprint
import app.plus.patches.shared.ShowCantOpenAlertFingerprint
import app.plus.patches.shared.ShowSensitiveContentFingerprint
import app.plus.patches.shared.CheckCanOpenChatFingerprint
import app.plus.patches.shared.MessagesControllerIsSensitiveFingerprint

/**
 * Bypass channel restrictions.
 *
 * Заставляет MessagesController (Lco8) игнорировать ограничения каналов/чатов:
 * - getRestrictionReason (Lco8.W1) → всегда пусто (нет reason);
 * - isSensitive (Lco8.b3) → всегда false (не «sensitive»);
 * - showSensitiveContent (Lco8.F5) → всегда true (sensitive показывается);
 * - showCantOpenAlert (Lco8.D5) → ничего не показывает;
 * - checkCanOpenChat (Lco8.M) → всегда true (чат открыт).
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramBypassChannelRestrictionsPatch = bytecodePatch(
    name = "06 Bypass channel restrictions",
    description = "Отключает ограничения каналов и чатов: restriction_reason пусто, sensitive-поля " +
            "всегда доступны, окно запрета открытия чата не показывается, проверка открытия всегда успешна.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // getRestrictionReason → "" (нет причины запрета).
        GetRestrictionReasonFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const-string v0, ""
                return-object v0
            """)
        }

        // isSensitive (MessagesController.b3) → false.
        MessagesControllerIsSensitiveFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
        }

        // showSensitiveContent → true.
        ShowSensitiveContentFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x1
                return v0
            """)
        }

        // showCantOpenAlert → ничего не делает.
        ShowCantOpenAlertFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        // checkCanOpenChat → true.
        CheckCanOpenChatFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x1
                return v0
            """)
        }
    }
}
