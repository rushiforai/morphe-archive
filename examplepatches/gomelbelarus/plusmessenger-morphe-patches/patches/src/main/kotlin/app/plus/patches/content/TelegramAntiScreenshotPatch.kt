// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.CadSecureSwitchFingerprint
import app.plus.patches.shared.LayoutParamsFlagsFingerprint
import app.plus.patches.shared.WindowSecureFlagFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Anti-screenshot.
 *
 * Разрешает скриншоты и запись экрана — убирает флаг FLAG_SECURE (0x2000)
 * из оконных параметров. Якоря перепроверены непосредственно в stock-смали
 * Plus Messenger 13.4.6.0 (v2.8.0, decompiled APK):
 *    - Часть 1: в методах с вызовами Window.addFlags/setFlags любой const 0x2000,
 *      регистр которого проходит в аргументы addFlags/setFlags, заменяется на 0x0.
 *      Проверка по использованию регистра (а не по «следующей инструкции») —
 *      покрывает q8e.L0, BubbleActivity.onCreate, p.onResume,
 *      ExternalActionActivity.onCreate, cad.b. Константа 0x2000, идущая в
 *      setSystemUiVisibility (kdf.q) или в Paint.setFlags (ood.a), НЕ заменяется:
 *      её регистр не попадает в аргументы Window.addFlags/setFlags.
 *    - Часть 2: const vX, -0x7ffedef8 → const vX, -0x7ffefef8 перед iput в
 *      LayoutParams.flags. -0x7ffedef8 (0x80012108) содержит бит 0x2000,
 *      -0x7ffefef8 (0x80010108) — нет. В 13.4.6.0 совпадение: v62.l1
 *      (SecretMediaViewer — окно секретного медиавозврата).
 *    - Часть 3: or-int/lit16 vX, vY, 0x2000 → 0x0 ТОЛЬКО в методах, где дальше
 *      (до конца метода) есть LayoutParams;->flags:I, Window;-> или setSecure(Z)V.
 *      Покрывает ch9.onCreate, n50.onCreate, s61.c0, PhotoViewer.n1, wg5.u.
 *      В TLRPC-протокольных методах (Message.flags2 и т.п.) замена НЕ делается.
 *    - Часть 4: центральный переключатель cad.b(Z)V — нопится оба вызова
 *      setSecure (SurfaceView + gg7), оставшиеся const 0x2000 заменяются на 0x0
 *      (addFlags(0x2000) → addFlags(0), or-int/2addr |= 0x2000 → |= 0).
 * Адаптировано из инструкции MT Manager для Morphe Manager.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramAntiScreenshotPatch = bytecodePatch(
    name = "03 Anti-screenshot",
    description = "Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSecure).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ─── Часть 1: const 0x2000 в аргументы Window.addFlags/setFlags → 0x0 ──
        // Логика по использованию регистра: собираем регистры, которые
        // попадают в аргументы Window.addFlags/setFlags в методе, и заменяем
        // только константы 0x2000 именно этих регистров.
        WindowSecureFlagFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions.toList()

            val windowFlagsRegisters = instructions
                .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
                .mapNotNull { instr ->
                    val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.let { r ->
                        if (r.definingClass == "Landroid/view/Window;" &&
                            (r.name == "addFlags" || r.name == "setFlags")
                        ) invokeRegisters(instr) else null
                    }
                }
                .flatten()
                .toSet()
            if (windowFlagsRegisters.isEmpty()) return@forEach

            instructions.indices
                .filter { index -> instructions[index].constLiteral() == 0x2000 }
                .forEach { constIndex ->
                    val reg = instructions[constIndex].constRegister() ?: return@forEach
                    if (reg in windowFlagsRegisters) {
                        val opcode = instructions[constIndex].opcode
                        method.replaceInstruction(constIndex, constInstruction(opcode, reg, 0x0))
                    }
                }
        }

        // ─── Часть 2: iput в LayoutParams.flags, const -0x7ffe...ef8 ────────
        // В stock-смали 13.4.6.0 (v62.smali) значение -0x7ffedef8 (signed
        // 0x80012108) содержит бит 0x2000. Замена на -0x7ffefef8 (0x80010108)
        // убирает FLAG_SECURE, не затрагивая остальные биты.
        LayoutParamsFlagsFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions.toList()
            instructions.indices.filter { index ->
                val literal = instructions[index].constLiteral()
                literal != null && (literal == -0x7ffedef8 || literal == -0x7ffefef8)
            }.sortedDescending().forEach { constIndex ->
                val reg = instructions[constIndex].constRegister() ?: return@forEach
                method.replaceInstruction(constIndex, "const v$reg, -0x7ffefef8")
            }
        }

        // ─── Часть 3: or-int/lit16 vX, vY, 0x2000 → 0x0 ─────────────────────
        // Сканируем все классы. Заменяем ТОЛЬКО в методах, где после
        // or-int до конца метода есть LayoutParams;->flags:I, Window;-> или
        // setSecure(Z)V (настоящий FLAG_SECURE). В TLRPC-протокольных
        // методах (Message.flags2 и т.п.) замена НЕ делается.
        classDefForEach { classDef ->
            val hasOrInt = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instr ->
                    instr.opcode == Opcode.OR_INT_LIT16 &&
                        instr.orIntLiteral() == 0x2000
                } == true
            }
            if (!hasOrInt) return@classDefForEach

            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach

                instructions.indices.filter { index ->
                    instructions[index].opcode == Opcode.OR_INT_LIT16 &&
                        instructions[index].orIntLiteral() == 0x2000
                }.sortedDescending().forEach { orIntIndex ->
                    if (!hasSecureFlagContext(instructions, orIntIndex)) return@forEach
                    val regs = instructions[orIntIndex].orIntRegisters() ?: return@forEach
                    method.replaceInstruction(
                        orIntIndex,
                        "or-int/lit16 v${regs.first}, v${regs.second}, 0x0",
                    )
                }
            }
        }

        // ─── Часть 4: центральный переключатель cad.b(Z)V ─────────────────
        // Носим вызовы setSecure (SurfaceView + gg7) и заменяем оставшиеся
        // const 0x2000 на 0x0: addFlags(0x2000) → addFlags(0), а
        // or-int/2addr p1, v1 на LayoutParams.flags |= 0x2000 → |= 0.
        CadSecureSwitchFingerprint.methodOrNull?.apply {
            val instructions = implementation?.instructions?.toList() ?: return@apply

            instructions.indices.filter { index ->
                val instr = instructions[index]
                instr.opcode.name.startsWith("INVOKE_") &&
                    (instr as? ReferenceInstruction)?.reference is MethodReference &&
                    (instr.reference as MethodReference).name == "setSecure"
            }.sortedDescending().forEach { index ->
                replaceInstruction(index, "nop")
            }

            instructions.indices.filter { index ->
                instructions[index].constLiteral() == 0x2000
            }.sortedDescending().forEach { constIndex ->
                val reg = instructions[constIndex].constRegister() ?: return@forEach
                val opcode = instructions[constIndex].opcode
                replaceInstruction(constIndex, constInstruction(opcode, reg, 0x0))
            }
        }
    }
}

// ─── Вспомогательные функции (парсинг smali-представления инструкций) ────
// Используется toString() инструкций, чтобы не зависеть от специфичных
// классов форматов dexlib2, которые могут различаться между версиями.

private val CONST_RE = Regex("""^const(?:/16|/high16)?\s+[vp](\d+),\s*(-?0x[0-9a-fA-F]+)""")
private val ORINT_RE = Regex("""^or-int/lit16\s+[vp](\d+),\s*[vp](\d+),\s*(-?0x[0-9a-fA-F]+)""")
private val INVOKE_RE = Regex("""^invoke-\w+(?:/\w+)?\s*\{([^}]*)\}""")
private val REGISTER_RE = Regex("""[vp]\d+""")

/** Литерал константной инструкции (const/const-16/const-high16), или null. */
private fun Instruction.constLiteral(): Int? {
    if (opcode != Opcode.CONST && opcode != Opcode.CONST_16 && opcode != Opcode.CONST_HIGH16)
        return null
    val m = CONST_RE.find(toString()) ?: return null
    return parseHex(m.groupValues[2])
}

/** Регистр константной инструкции, или null. */
private fun Instruction.constRegister(): Int? {
    if (opcode != Opcode.CONST && opcode != Opcode.CONST_16 && opcode != Opcode.CONST_HIGH16)
        return null
    val m = CONST_RE.find(toString()) ?: return null
    return m.groupValues[1].toInt()
}

/** Литерал or-int/lit16, или null (если не or-int/lit16). */
private fun Instruction.orIntLiteral(): Int? {
    if (opcode != Opcode.OR_INT_LIT16) return null
    val m = ORINT_RE.find(toString()) ?: return null
    return parseHex(m.groupValues[3])
}

/** Пары регистров (A, B) or-int/lit16, или null. */
private fun Instruction.orIntRegisters(): Pair<Int, Int>? {
    if (opcode != Opcode.OR_INT_LIT16) return null
    val m = ORINT_RE.find(toString()) ?: return null
    return m.groupValues[1].toInt() to m.groupValues[2].toInt()
}

/** Регистры, передаваемые в аргументах invoke-* инструкции. */
private fun invokeRegisters(instruction: Instruction): List<Int> {
    val m = INVOKE_RE.find(instruction.toString()) ?: return emptyList()
    return REGISTER_RE.findAll(m.groupValues[1])
        .map { it.groupValues[0].drop(1).toInt() }
        .toList()
}

/** Собирает smali-строку константной инструкции для замены, сохраняя опкод. */
private fun constInstruction(opcode: Opcode, register: Int, literal: Int): String = when (opcode) {
    Opcode.CONST -> "const v$register, 0x${literal.toHex()}"
    Opcode.CONST_16 -> "const/16 v$register, 0x${literal.toHex()}"
    Opcode.CONST_HIGH16 -> "const/high16 v$register, 0x${literal.toHex()}"
    else -> "const/16 v$register, 0x${literal.toHex()}"
}

private fun Int.toHex(): String {
    val s = Integer.toHexString(this)
    return if (this < 0) "-$s" else s
}

private fun parseHex(s: String): Int {
    val neg = s.startsWith("-")
    val v = s.removePrefix("-").removePrefix("0x").toLong(16).toInt()
    return if (neg) -v else v
}

/**
 * Повторяет MT Manager-реглу части 3: после or-int/lit16 0x2000 до конца
 * метода есть LayoutParams;->flags:I, Window;-> или setSecure(Z)V.
 */
private fun hasSecureFlagContext(instructions: List<Instruction>, orIntIndex: Int): Boolean {
    for (index in orIntIndex + 1 until instructions.size) {
        val instr = instructions[index]
        val ref = (instr as? ReferenceInstruction)?.reference ?: continue
        when (ref) {
            is FieldReference -> {
                if (ref.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
                    ref.name == "flags"
                ) return true
            }
            is MethodReference -> {
                if (ref.definingClass == "Landroid/view/Window;") return true
                if (ref.name == "setSecure" && instr.toString().contains("setSecure(Z)V"))
                    return true
            }
            else -> {}
        }
    }
    return false
}
