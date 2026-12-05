// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.themes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * PlusSettings.showPlusHint() (j0a.E()Z) — показывать ли баннер/подсказку
 * Plus (в т.ч. про приложение тем) в списке чатов.
 */
internal object ShowPlusHintFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("es.rafalense.telegram.themes"),
        methodCall(name = "getLaunchIntentForPackage"),
    )
)

/**
 * Runnable LaunchActivity (x24.run()V), который проверяет, установлено ли
 * приложение тем, и показывает диалог «Установите Plus Messenger Themes».
 */
internal object ThemesCheckFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("checkForThemes", "ThemesAppMsg"),
)

@Suppress("unused")
val hideThemesPromptPatch = patch(
    name = "Hide themes app prompt",
    description = "Убирает предложение установить приложение тем Plus Messenger " +
            "(диалог при запуске и баннер в списке чатов). Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        val plusConfig = ShowPlusHintFingerprint.classDef.type

        // Баннер в списке чатов никогда не показывается.
        ShowPlusHintFingerprint.method.returnEarly(false)

        // В проверке приложения тем:
        //   if (disableCheckForThemes || disableCheckForThemesLocal) -> не показывать диалог
        // Обе настройки читаются как true.
        ThemesCheckFingerprint.method.apply {
            val instructions = implementation!!.instructions

            fun isConfigBoolean(index: Int): Boolean {
                val instruction = instructions.getOrNull(index) ?: return false
                if (instruction.opcode != Opcode.SGET_BOOLEAN) return false
                val ref = (instruction as ReferenceInstruction).reference as FieldReference
                return ref.definingClass == plusConfig
            }

            fun ifNezTarget(index: Int, register: Int): Int? {
                val instruction = instructions.getOrNull(index) ?: return null
                if (instruction.opcode != Opcode.IF_NEZ) return null
                if ((instruction as OneRegisterInstruction).registerA != register) return null
                return (instruction as BuilderOffsetInstruction).target.location.index
            }

            // Ищем пару: sget-boolean A; if-nez A, :X; sget-boolean B; if-nez B, :X
            val start = (0 until instructions.size - 3).firstOrNull { i ->
                if (!isConfigBoolean(i) || !isConfigBoolean(i + 2)) return@firstOrNull false
                val r1 = (instructions[i] as OneRegisterInstruction).registerA
                val r2 = (instructions[i + 2] as OneRegisterInstruction).registerA
                val t1 = ifNezTarget(i + 1, r1)
                t1 != null && t1 == ifNezTarget(i + 3, r2)
            } ?: throw PatchException("Не найдена проверка disableCheckForThemes")

            listOf(start, start + 2).forEach { index ->
                val register = (instructions[index] as OneRegisterInstruction).registerA
                replaceInstruction(index, "const/16 v$register, 0x1")
            }
        }
    }
}
