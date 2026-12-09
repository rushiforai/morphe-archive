// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.LayoutParamsFlagsFingerprint
import app.plus.patches.shared.ScreenshotNotificationSenderFingerprint
import app.plus.patches.shared.WindowSecureFlagFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Anti-screenshot.
 *
 * Объединяет две функции:
 * 1. Разрешение скриншотов и записи экрана — убирает флаг FLAG_SECURE (0x2000)
 *    из оконных параметров. Адаптировано из проверенных MT Manager-реглаев
 *    для stock-смали Plus Messenger 13.4.4.0 (счеты совпадений 4 / 1 / 5):
 *    - Часть 1 (4): const 0x2000 → 0x0 перед Window.addFlags/setFlags, где
 *      между константой и вызовом могут лежать if-* к :cond_, invoke-* и
 *      move-result-object (старая логика смотрела только на следующую
 *      инструкцию и теряла rr4/i6e).
 *    - Часть 2 (1): const vX, -0x7ffedef8 → const vX, -0x7ffefef8 перед
 *      iput в LayoutParams.flags. Значение -0x7ffedef8 (0x80012108) имеет
 *      бит 0x2000; -0x7ffefef8 (0x80010108) — нет (старая логика искала
 *      const/16 0x2000 и не встречалась).
 *    - Часть 3 (5): or-int/lit16 vX, vY, 0x2000 → 0x0 ТОЛЬКО в методах, где
 *      дальше (до конца метода) есть LayoutParams;->flags:I, Window;-> или
 *      setSecure(Z)V. В TLRPC-протокольных методах (Message.flags2,
 *      TL_messages_prolongWebView.flags) замена НЕ делается.
 * 2. Anti-screenshot notification — прекращает отправку уведомлений об
 *    снимке автору сообщения: ветка TL_messages_sendScreenshotNotification
 *    в Lyzb.l0 обходится через общий хвост.
 *
 * Адаптировано из инструкции MT Manager для Morphe Manager.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramAntiScreenshotPatch = bytecodePatch(
    name = "03 Anti-screenshot",
    description = "Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSecure) и прекращает отправку уведомлений об снимке автору сообщения.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ─── Часть 1: Window.addFlags/setFlags с 0x2000 → 0x0 ──────────────
        // Логика повторяет MT Manager-регла: const 0x2000, затем (через
        // if-* :cond_, invoke-*, move-result-object) invoke-virtual
        // Landroid/view/Window;->addFlags/setFlags.
        WindowSecureFlagFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions.toList()
            instructions.indices.filter { index ->
                instructions[index].constLiteral() == 0x2000
            }.forEach { constIndex ->
                if (findWindowFlagsInvoke(instructions, constIndex)) {
                    val reg = instructions[constIndex].constRegister() ?: return@forEach
                    val opcode = instructions[constIndex].opcode
                    method.replaceInstruction(constIndex, constInstruction(opcode, reg, 0x0))
                }
            }
        }

        // ─── Часть 2: iput в LayoutParams.flags, const -0x7ffe...ef8 → -0x7ffefef8 ──
        // В stock-смали 13.4.4.0 (n62.smali) значение -0x7ffedef8 (signed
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

        // ─── Часть 3: or-int/lit16 vX, vY, 0x2000 → 0x0 ───────────────────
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

        // ─── Anti-screenshot notification ─────────────────────────────────
        // В Lyzb.l0 — диспетчере действий сообщений — при TL_messageActionScreenshotTaken
        // в ветке «пользователь иной, не я» строится запрос
        // TL_messages_sendScreenshotNotification (уведомление автору о снимке).
        // Патч переключает поток сразу в общий хвост (сборка локального
        // TL_messageService + TL_messageActionScreenshotTaken), пропуская
        // уведомление. Защищён try/catch: если指纹 не совпал, FLAG_SECURE-часть
        // (1–3) всё равно применяется — уведомление вспомогательная функция.
        runCatching {
            val notificationMethod = ScreenshotNotificationSenderFingerprint.methodOrNull
                ?: return@runCatching
            val notificationInstructions = notificationMethod.implementation?.instructions?.toList()
                ?: return@runCatching

            // NEW_INSTANCE TL_messages_sendScreenshotNotification — начало ветки.
            val notificationIndex = notificationInstructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.NEW_INSTANCE &&
                    ((instruction as ReferenceInstruction).reference as? TypeReference)?.type ==
                        "Lorg/telegram/tgnet/TLRPC\$TL_messages_sendScreenshotNotification;"
            }
            if (notificationIndex < 0) return@runCatching
            if (notificationIndex + 1 >= notificationInstructions.size) return@runCatching

            // Общий хвост — следующая NEW_INSTANCE TL_messageService после ветки.
            val tailIndex = (notificationIndex + 1 until notificationInstructions.size).firstOrNull { index ->
                val instruction = notificationInstructions[index]
                instruction.opcode == Opcode.NEW_INSTANCE &&
                    ((instruction as ReferenceInstruction).reference as? TypeReference)?.type ==
                        "Lorg/telegram/tgnet/TLRPC\$TL_messageService;"
            } ?: return@runCatching
            val tailInstruction = notificationInstructions[tailIndex]

            notificationMethod.addInstructionsWithLabels(
                notificationIndex + 2,
                "goto :morphe_skip_screenshot_notification",
                ExternalLabel("morphe_skip_screenshot_notification", tailInstruction),
            )
        }
    }
}

// ─── Вспомогательные функции (парсинг smali-представления инструкций) ────
// Используется toString() инструкций, чтобы не зависеть от специфичных
// классов форматов dexlib2, которые могут различаться между версиями.

private val CONST_RE = Regex("""^const(?:/16|/high16)?\s+[vp](\d+),\s*(-?0x[0-9a-fA-F]+)""")
private val ORINT_RE = Regex("""^or-int/lit16\s+[vp](\d+),\s*[vp](\d+),\s*(-?0x[0-9a-fA-F]+)""")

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
 * Повторяет MT Manager-реглу части 1: от константы 0x2000 шаг вперёд,
 * пропуская if-* к :cond_, invoke-*, move-result-object/move-result, nop.
 * Возвращает true, если найден invoke-virtual Window.addFlags/setFlags.
 * Проверка Window-invoke идёт ПЕРВОЙ — иначе он схлопывается в общий invoke.
 */
private fun findWindowFlagsInvoke(instructions: List<Instruction>, startIndex: Int): Boolean {
    for (index in startIndex + 1 until instructions.size) {
        val instr = instructions[index]
        if (instr.opcode == Opcode.INVOKE_VIRTUAL) {
            val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.definingClass == "Landroid/view/Window;" &&
                (ref.name == "addFlags" || ref.name == "setFlags")
            ) return true
            continue // любой другой invoke пропускаем (регла allow invoke-*)
        }
        if (isConditionalBranch(instr.opcode) || instr.opcode.isInvoke() ||
            instr.opcode == Opcode.MOVE_RESULT_OBJECT || instr.opcode == Opcode.MOVE_RESULT ||
            instr.opcode == Opcode.NOP
        ) continue
        return false // дошли до чего-то лишнего — не наш паттерн
    }
    return false
}

private fun isConditionalBranch(opcode: Opcode): Boolean = opcode in setOf(
    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
)

private fun Opcode.isInvoke(): Boolean = name.startsWith("INVOKE_")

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
