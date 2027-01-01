// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.VideoAdsCallFingerprint

/**
 * Удаление видеорекламы.
 *
 * Комментирует вызовы VideoAds.load()V и VideoAds.show()V — видео-реклама не
 * загружается и не показывается. (showPremium в 13.5.0.0 не трогается —
 * способ модификации изменился.)
 *
 * Якоря перепроверены непосредственно в stock-смали Plus Messenger 13.5.0.0
 * (build 22908): все вызывающие точки находятся внутри VideoAds.smali —
 * load()V @1906, show()V @2180 (invoke-direct {p0}). Адаптировано из
 * инструкции MT Manager: поиск invoke-* VideoAds;->load/show()V, замена на #
 * (комментарий) — в Morphe замена на nop.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramVideoAdsRemovalPatch = bytecodePatch(
    name = "08 Remove VideoAds",
    description = "Комментирует вызовы VideoAds.load() и VideoAds.show() — видео-реклама не загружается и не показывается.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        var patched = 0
        VideoAdsCallFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions.toList()
            instructions.indices
                .filter { index ->
                    val instr = instructions[index]
                    instr.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT ||
                        instr.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL ||
                        instr.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC
                }
                .sortedDescending()
                .forEach { index ->
                    val instr = instructions[index] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
                    val ref = instr.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
                    if (ref.definingClass == "Lorg/telegram/messenger/video/VideoAds;" &&
                        (ref.name == "load" || ref.name == "show")
                    ) {
                        method.replaceInstruction(index, "nop")
                        patched++
                    }
                }
        }
    }
}
