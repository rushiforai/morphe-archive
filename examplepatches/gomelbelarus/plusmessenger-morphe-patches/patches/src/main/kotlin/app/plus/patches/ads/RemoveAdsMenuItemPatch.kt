// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * l9h.<init> (classes2.dex) — конструктор, который собирает меню настроек: каждый пункт
 * создается как объект hmg и добавляется в список/адаптер методом Laqg.g(...).
 *
 * Пункт «Реклама» — это hmg, созданный конструктором <init>(Lu8h;Lxfh;...), который
 * жёстко задает индекс 6 (поле hmg.a:B = 6); case 6 в hmg.zzb() создает экран h9i
 * (самый верхний пункт «Реклама»). Этот hmg лежит в регистре v85 и добавляется в меню
 * вызовом Laqg.g(v85) сразу после `move-object/from16 <reg>, v85`.
 */
private const val MENU_BUILDER_CLASS = "Laqg;"
private const val MENU_ADD_METHOD = "g"
/** Регистр, в котором лежит hmg пункта «Реклама» (индекс 6 → экран h9i). */
private const val AD_ITEM_REGISTER = 85

private object MenuBuilderFingerprint : Fingerprint(
    definingClass = "Ll9h;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf(
        "Li9h;", "Lhfe;", "Lfmh;", "Ljhh;", "Lzug;", "Lrei;", "Lbei;",
    ),
)

/**
 * Удаление пункта «Реклама» из меню настроек.
 *
 * Пункт «Реклама» в меню настроек (обведен зелёным на скриншоте) — это объект hmg с
 * индексом 6, который добавляется в список настроек вызовом Laqg.g(...). Патч удаляет
 * именно это добавление, поэтому пункт «Реклама» не появляется в меню. Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val removeAdsMenuItemPatch = patch(
    name = "Remove ads menu item",
    description = "Удаляет из меню настроек пункт «Реклама» (рекламный экран). Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        MenuBuilderFingerprint.method.apply {
            val instructions = implementation!!.instructions

            // Ищем добавление рекламного пункта: move-object/from16 <dest>, v85,
            // за которым следует invoke-virtual {menu, <dest>}, Laqg->g(Lvmj;)V.
            for (i in instructions.indices.minus(1)) {
                val prev = instructions[i]
                val next = instructions[i + 1]

                // Движение объекта из регистра v85 (ads hmg) в <dest>.
                if (prev.opcode != Opcode.MOVE_OBJECT_FROM16 && prev.opcode != Opcode.MOVE_OBJECT) {
                    continue
                }
                val move = prev as TwoRegisterInstruction
                if (move.registerB != AD_ITEM_REGISTER) {
                    continue
                }

                // Следующая инструкция — добавление в меню.
                if (next.opcode != Opcode.INVOKE_VIRTUAL) continue
                val ref = (next as ReferenceInstruction).reference as MethodReference
                if (ref.definingClass != MENU_BUILDER_CLASS || ref.name != MENU_ADD_METHOD) {
                    continue
                }
                val add = next as FiveRegisterInstruction
                // Проверка: регистр-аргумент добавления (registerD) совпадает с <dest> движения.
                if (add.registerD != move.registerA) {
                    continue
                }

                // Удаляем вызов добавления — пункт «Реклама» не попадет в меню.
                removeInstruction(i + 1)
                return@apply
            }

            throw PatchException("Добавление пункта «Реклама» в меню настроек не найдено")
        }
    }
}
