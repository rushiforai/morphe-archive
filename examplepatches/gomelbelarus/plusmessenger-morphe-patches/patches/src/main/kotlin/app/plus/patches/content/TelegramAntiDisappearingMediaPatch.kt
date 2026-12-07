// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.SecretMediaCloseListenerFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Anti-disappearing media.
 *
 * В SecretMediaViewer при закрытии проигрывателя (Lzpb.onAnimationEnd) по
 * окончании анимации вызывается Runnable D0 — callback уничтожения секретного
 * медиа (удаление файла и скрытие сообщения). Патч обараивает каждый вызов
 * Runnable.run(): перед выполнением читаем MessageObject из поля
 * SecretMediaViewer.w0 и, если это секретное медиа (Lif8.p4 — isSecretMedia),
 * пропускает callback (но поле D0 всё равно обнуляется, чтобы callback не
 * сработал повторно). Файл и сообщение остаются в хранилище.
 */
@Suppress("unused")
val telegramAntiDisappearingMediaPatch = bytecodePatch(
    name = "03 Anti-disappearing media",
    description = "Сохраняет секретные медиа (фото/видео с таймером) в устройстве после " +
            "просмотра: callback уничтожения при закрытии проигрывателя пропускается для секретных сообщений.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        val method = requireNotNull(SecretMediaCloseListenerFingerprint.methodOrNull) {
            "Не найден Lzpb.onAnimationEnd (закрывающая анимация SecretMediaViewer)"
        }
        val instructions = requireNotNull(method.implementation) {
            "Lzpb.onAnimationEnd не имеет кода"
        }.instructions.toList()

        // Индексы вызовов Runnable.run() в методе.
        val runIndexes = instructions.indices.filter { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Ljava/lang/Runnable;" &&
                reference.name == "run" && reference.parameterTypes.isEmpty() && reference.returnType == "V"
        }
        require(runIndexes.isNotEmpty()) {
            "В Lzpb.onAnimationEnd не найден вызов Runnable.run()"
        }

        // По каждому вызову находим регистр принимателя (регистры invoke-interface)
        // и регистр SecretMediaViewer (источник IGET_OBJECT D0).
        // Итерируем в обратном порядке: вставка addInstructionsWithLabels сдвигает
        // индексы, поэтому при прямом обходе последующие runIndex становятся неверными.
        runIndexes.sortedDescending().forEach { runIndex ->
            require(instructions[runIndex].opcode == Opcode.INVOKE_INTERFACE) {
                "Ожидался invoke-interface Runnable.run"
            }
            val receiver = when (val invokeInstruction = instructions[runIndex]) {
                is FiveRegisterInstruction -> invokeInstruction.registerC
                is RegisterRangeInstruction -> invokeInstruction.startRegister
                else -> throw PatchException("Неожиданный формат invoke-interface Runnable.run")
            }

            val viewerIndex = (0 until runIndex).lastOrNull { i ->
                val ref = (instructions[i] as? ReferenceInstruction)?.reference?.toString()
                ref?.contains("SecretMediaViewer;->D0") == true &&
                    instructions[i].opcode == Opcode.IGET_OBJECT
            } ?: throw PatchException("Регистр SecretMediaViewer не найден перед Runnable.run()")
            val viewer = (instructions[viewerIndex] as TwoRegisterInstruction).registerB

            // Вставляем проверку BEFORE invoke: читаем MessageObject из поля w0,
            // если медиа секретное (if8.p4), пропускаем вызов run() через ExternalLabel
            // после invoke. Если не секретное — падаем через :morphe_ad_run_callback
            // к original invoke. Читаем w0 заново в блоке — гарантирует, что v0
            // корректно заполнен даже если stock iget-object был оптимизирован.
            val afterInvoke = instructions.getOrNull(runIndex + 1)
                ?: throw PatchException("После Runnable.run() нет инструкции для ExternalLabel")

            method.addInstructionsWithLabels(
                runIndex,
                """
                    iget-object v0, v$viewer, Lorg/telegram/ui/SecretMediaViewer;->w0:Lif8;
                    if-eqz v0, :morphe_ad_run_callback
                    invoke-virtual {v0}, Lif8;->p4()Z
                    move-result v0
                    if-nez v0, :morphe_ad_skip_callback
                    :morphe_ad_run_callback
                """.trimIndent(),
                ExternalLabel("morphe_ad_skip_callback", afterInvoke),
            )
        }
    }
}
