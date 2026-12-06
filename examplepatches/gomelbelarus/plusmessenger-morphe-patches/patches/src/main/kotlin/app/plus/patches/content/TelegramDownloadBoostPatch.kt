// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.FileLoadOperationUpdateParamsFingerprint
import com.android.tools.smali.dexlib2.Opcode

/**
 * Download speed boost.
 *
 * Увеличивает размер чанка загрузки до 1 МБ и параллельные запросы до 12.
 * В FileLoadOperation (Lq25).r() — updateParams — перед RETURN_VOID
 * перезаписываются финальные значения полей: n:I (размер чанка), o:B/p:B
 * (параллельные запросы), q:I (максимум CDN-частей). Stock decision tree
 * сохраняется, только финальные значения перекрываются.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramDownloadBoostPatch = bytecodePatch(
    name = "Download speed boost",
    description = "Увеличивает размер чанка загрузки до 1 МБ и максимальное число параллельных " +
            "запросов до 12 в FileLoadOperation.updateParams (Lq25.r).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        val method = requireNotNull(FileLoadOperationUpdateParamsFingerprint.methodOrNull) {
            "Не найден Lq25.r (FileLoadOperation.updateParams)"
        }
        val implementation = requireNotNull(method.implementation) {
            "Lq25.r не имеет кода"
        }
        val returnIndex = implementation.instructions.indexOfLast {
            it.opcode == Opcode.RETURN_VOID
        }
        require(returnIndex >= 0) { "В Lq25.r нет RETURN_VOID" }

        // registers=6, v5 = this; v0 свободен.
        method.addInstructions(returnIndex, """
            const/high16 v0, 0x100000
            iput v0, p0, Lq25;->n:I
            const/16 v0, 0xC
            iput v0, p0, Lq25;->o:B
            iput v0, p0, Lq25;->p:B
            const/16 v0, 0x7D0
            iput v0, p0, Lq25;->q:I
        """)
    }
}
