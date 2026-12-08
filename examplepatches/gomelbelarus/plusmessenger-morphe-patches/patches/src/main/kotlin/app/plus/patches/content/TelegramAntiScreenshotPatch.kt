// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21s
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Anti-screenshot.
 *
 * Объединяет две функции:
 * 1. Разрешение скриншотов и записи экрана — убирает флаг FLAG_SECURE (0x2000)
 *    из оконных параметров:
 *    - Часть 1: замена 0x2000 на 0x0 в Window.addFlags/setFlags;
 *    - Часть 2: замена 0x2000 на 0x0 в iput в LayoutParams.flags;
 *    - Часть 3: замена or-int/lit16 vX, vY, 0x2000 → 0x0 ТОЛЬКО в методах,
 *      где результат используется для View.setSystemUiVisibility (настоящий
 *      FLAG_SECURE). В остальных методах (TLRPC-протокольные флаги
 *      TL_messages_prolongWebView.flags, Message.flags2) замена не делается —
 *      иначе ломается протокол Telegram.
 * 2. Anti-screenshot notification — прекращает отправку уведомлений об
 *    снимке автору сообщения: ветка TL_messages_sendScreenshotNotification
 *    в Lwzb.l0 обходится через общий хвост.
 *
 * Адаптировано из инструкции MT Manager для Morphe Manager.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramAntiScreenshotPatch = bytecodePatch(
    name = "03 Anti-screenshot",
    description = "Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSystemUiVisibility) и прекращает отправку уведомлений об снимке автору сообщения.",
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

        // ─── Часть 3: or-int/lit16 vX, vY, 0x2000 → 0x0 ───────────────────
        // Сканируем все классы через глобальный classDefForEach.
        // ВАЖНО: заменяем ТОЛЬКО в методах, где есть вызов View.setSystemUiVisibility
        // (настоящий FLAG_SECURE). В методах с TLRPC-протокольными флагами
        // (TL_messages_prolongWebView.flags, Message.flags2 — в me2/eg) замена
        // НЕ делается: иначе бит протокола слетает и ломается приложение.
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

                // Фильтр: метод должен содержать View.setSystemUiVisibility
                // — это настоящий FLAG_SECURE. Иначе пропускаем (TLRPC-флаги).
                val hasSystemUiVisibility = instructions.any { instr ->
                    instr.opcode == Opcode.INVOKE_VIRTUAL &&
                        (instr as? ReferenceInstruction)?.reference is MethodReference &&
                        (instr as ReferenceInstruction).reference.let {
                            it as MethodReference
                        }.let { ref ->
                            ref.definingClass == "Landroid/view/View;" &&
                                ref.name == "setSystemUiVisibility"
                        }
                }
                if (!hasSystemUiVisibility) return@forEach

                instructions.indices.filter { index ->
                    val instr = instructions[index]
                    instr.opcode == Opcode.OR_INT_LIT16 &&
                        (instr as? Instruction31i)?.narrowLiteral == 0x2000
                }.sortedDescending().forEach { index ->
                    val instrStr = instructions[index].toString()
                    // Parse: "or-int/lit16 vA, vB, 0x2000" → replace literal
                    val parts = instrStr.split(",")
                    val regPart = parts.take(2).joinToString(", ")
                    method.replaceInstruction(index, "$regPart, 0x0")
                    orIntCount++
                }
            }
        }

        // ─── Anti-screenshot notification ─────────────────────────────────
        // В Lwzb.l0 — диспетчере действий сообщений — при TL_messageActionScreenshotTaken
        // в ветке «пользователь иной, не я» строится запрос
        // TL_messages_sendScreenshotNotification (уведомление автору о снимке).
        // Патч переключает поток сразу в общий хвост (сборка локального
        // TL_messageService + TL_messageActionScreenshotTaken),跳过 уведомления.
        val notificationMethod = requireNotNull(ScreenshotNotificationSenderFingerprint.methodOrNull) {
            "Не найден Lwzb.l0 (диспетчер действий сообщений с sendScreenshotNotification)"
        }
        val notificationInstructions = requireNotNull(notificationMethod.implementation) {
            "Lwzb.l0 не имеет кода"
        }.instructions.toList()

        // NEW_INSTANCE TL_messages_sendScreenshotNotification — начало ветки.
        // Объект уведомления создаётся в регистре v4; на него позже ссылается
        // общий хвост (:goto_252 — iput-wide v1, v4, ...->random_id и
        // move-object v1, v4 для N()). Прыжок делаем ПОСЛЕ new-instance +
        // invoke-direct <init> (notificationIndex + 2), а не в notificationIndex:
        // вставка до new-instance пропускает создание v4, и хвост получает
        // неинициализированный регистр → запись по мусорному указателю.
        val notificationIndex = notificationInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type ==
                    "Lorg/telegram/tgnet/TLRPC\$TL_messages_sendScreenshotNotification;"
        }
        require(notificationIndex >= 0) {
            "NEW_INSTANCE TL_messages_sendScreenshotNotification не найден"
        }
        require(notificationIndex + 1 < notificationInstructions.size) {
            "После new-instance TL_messages_sendScreenshotNotification нет invoke-direct <init>"
        }

        // Общий хвост — следующая NEW_INSTANCE TL_messageService после ветки.
        val tailIndex = (notificationIndex + 1 until notificationInstructions.size).firstOrNull { index ->
            val instruction = notificationInstructions[index]
            instruction.opcode == Opcode.NEW_INSTANCE &&
                ((instruction as ReferenceInstruction).reference as TypeReference).type ==
                    "Lorg/telegram/tgnet/TLRPC\$TL_messageService;"
        } ?: throw PatchException("Общий хвост (TL_messageService) не найден после ветки уведомления")
        val tailInstruction = notificationInstructions[tailIndex]

        notificationMethod.addInstructionsWithLabels(
            notificationIndex + 2,
            "goto :morphe_skip_screenshot_notification",
            ExternalLabel("morphe_skip_screenshot_notification", tailInstruction),
        )
    }
}
