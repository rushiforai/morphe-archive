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
 * Комментирует вызовы VideoAds.load()V, VideoAds.show()V и
 * VideoAds.showPremium()V — видео-реклама не загружается, не показывается
 * и не предлагается.
 *
 * Якоря перепроверены непосредственно в stock-смали Plus Messenger 13.4.6.0
 * (v2.8.0): все вызывающие точки находятся внутри VideoAds.smali —
 * load()V @303, show()V @2074, showPremium()V @319/521/654/1575
 * (invoke-direct {p0}). Адаптировано из инструкции MT Manager: поиск
 * invoke-* VideoAds;->load/show/showPremium()V, замена на # (комментарий) —
 * в Morphe замена на nop.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramVideoAdsRemovalPatch = bytecodePatch(
    name = "08 Remove VideoAds",
    description = "Комментирует вызовы VideoAds.load(), VideoAds.show() и VideoAds.showPremium() — видео-реклама не загружается и не показывается.",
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
                        (ref.name == "load" || ref.name == "show" || ref.name == "showPremium")
                    ) {
                        method.replaceInstruction(index, "nop")
                        patched++
                    }
                }
        }
    }
}
