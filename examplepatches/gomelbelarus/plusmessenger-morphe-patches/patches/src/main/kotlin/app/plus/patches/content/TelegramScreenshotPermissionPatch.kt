// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.LayoutParamsFlagsFingerprint
import app.plus.patches.shared.WindowSecureFlagFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21s
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Разрешение скроншотов и записи экрана.
 *
 * Убирает флаг FLAG_SECURE (0x2000) из оконных параметров, чтобы снимки и
 * запись экрана работали в приложении:
 * - Часть 1: замена 0x2000 на 0x0 в вызовах Window.addFlags/setFlags;
 * - Часть 2: замена 0x2000 на 0x0 в iput в LayoutParams.flags;
 * - Часть 3: замена or-int/lit16 vX, vY, 0x2000 → or-int/lit16 vX, vY, 0x0
 *   во всех методах (34 совпадения в 13.4.3.0).
 *
 * Адаптировано из инструкции MT Manager для Morphe Manager.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramScreenshotPermissionPatch = bytecodePatch(
    name = "Разрешение скроншотов и записи экрана",
    description = "Убирает флаг FLAG_SECURE (0x2000): скриншоты и запись экрана работают. Часть 1 — Window.addFlags/setFlags, Часть 2 — LayoutParams.flags, Часть 3 — or-int/lit16 0x2000.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ─── Часть 1: Window.addFlags/setFlags с 0x2000 → 0x0 ──────────────
        WindowSecureFlagFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions.toList()
            instructions.indices.filter { index ->
                val instr = instructions[index]
                instr.opcode == Opcode.CONST_16 || instr.opcode == Opcode.CONST_HIGH16
            }.forEach { constIndex ->
                val constInstr = instructions[constIndex] as OneRegisterInstruction
                // Проверяем, что дальше идёт Window.addFlags/setFlags
                val nextIdx = constIndex + 1
                val next = instructions.getOrNull(nextIdx)
                if (next != null && next.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = (next as ReferenceInstruction).reference as? MethodReference
                    if (ref?.definingClass == "Landroid/view/Window;" &&
                        (ref.name == "addFlags" || ref.name == "setFlags")
                    ) {
                        // Заменяем 0x2000 на 0x0 в константе
                        method.replaceInstruction(constIndex, "const/16 v${constInstr.registerA}, 0x0")
                    }
                }
            }
        }

        // ─── Часть 2: iput в LayoutParams.flags с 0x2000 → 0x0 ────────────
        LayoutParamsFlagsFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions.toList()
            instructions.indices.filter { index ->
                val instr = instructions[index]
                instr.opcode == Opcode.IPUT &&
                    (instr as ReferenceInstruction).reference is FieldReference &&
                    ((instr as ReferenceInstruction).reference as FieldReference).name == "flags" &&
                    ((instr as ReferenceInstruction).reference as FieldReference).definingClass ==
                        "Landroid/view/WindowManager\$LayoutParams;"
            }.sortedDescending().forEach { iputIndex ->
                // Проверяем, что значение в регистре содержит 0x2000
                // Ищем const/16 с 0x2000 до iput
                val valueReg = (instructions[iputIndex] as OneRegisterInstruction).registerA
                val found = instructions.take(iputIndex).indices.any { idx ->
                    val instr = instructions[idx]
                    instr.opcode == Opcode.CONST_16 &&
                        (instr as OneRegisterInstruction).registerA == valueReg &&
                        (instr as Instruction21s).narrowLiteral == 0x2000
                }
                if (found) {
                    // Заменяем const/16 vX, 0x2000 на const/16 vX, 0x0
                    instructions.take(iputIndex).indices.filter { idx ->
                        val instr = instructions[idx]
                        instr.opcode == Opcode.CONST_16 &&
                            (instr as OneRegisterInstruction).registerA == valueReg &&
                            (instr as Instruction21s).narrowLiteral == 0x2000
                    }.sortedDescending().forEach { idx ->
                        method.replaceInstruction(idx, "const/16 v$valueReg, 0x0")
                    }
                }
            }
        }

        // ─── Часть 3: or-int/lit16 vX, vY, 0x2000 → or-int/lit16 vX, vY, 0x0 ──
        // Сканируем все классы через глобальный classDefForEach — fingerprint с
        // custom-фильтром без definingClass не работает в Morphe (0 совпадений).
        // Класс делаем мутируемым только при наличии совпадений, чтобы не
        // перетягивать все классы APK в MutableClass (память на устройстве).
        var orIntCount = 0
        classDefForEach { classDef ->
            // Проверка: есть ли в классе хотя бы один or-int/lit16 с 0x2000
            val hasMatch = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instr ->
                    instr.opcode == Opcode.OR_INT_LIT16 &&
                        (instr as? Instruction31i)?.narrowLiteral == 0x2000
                } == true
            }
            if (!hasMatch) return@classDefForEach

            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.indices.filter { index ->
                    val instr = instructions[index]
                    instr.opcode == Opcode.OR_INT_LIT16 &&
                        (instr as? Instruction31i)?.narrowLiteral == 0x2000
                }.sortedDescending().forEach { index ->
                    val instrStr = instructions[index].toString()
                    // Parse: "or-int/lit16 vA, vB, 0x2000" → replace literal
                    // Use toString to get both registers, then rebuild with 0x0
                    val parts = instrStr.split(",")
                    val regPart = parts.take(2).joinToString(", ") // "or-int/lit16 vA, vB"
                    method.replaceInstruction(index, "$regPart, 0x0")
                    orIntCount++
                }
            }
        }
    }
}
