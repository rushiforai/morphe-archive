// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.checks

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.forEachMethodWithInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val NO_SU = "/no_su"

/** Точная константа «su»: const-string vX, "su" (не «sq», «sr» и т.п.). */
private val SU_CONST_RE = Regex("""^const-string\s+[vp]\d+,\s*"su"$""")

/**
 * Отключает проверку root-доступа.
 *
 * Переносит ручную правку из смолии мода:
 * 1. Root-детекция. Приложения ищут бинарник root «su» и, если он найден,
 *    могут блокировать работу / показывать предупреждение. Строка «su»
 *    переписывается в «/no_su» (путь, который не существует):
 *    - i33.o()Z — new File("/system/xbin/su").exists() (проверка су-бинарника);
 *    - константная строка «su» во всех методах сборки (в 13.5.0.0: zxg, n4i,
 *      f26). «/no_su» не существует → корень «не найден».
 * 2. Проверка обновления приложения в 13.5.0.0 переехала в zac.K(Li0f;)Z и
 *    в моде не затрагивалась — поэтому этот патч её не меняет.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val disableRootUpdateChecksPatch = bytecodePatch(
    name = "10 Disable root checks",
    description = "Отключает проверку root-доступа (строка «su» → «/no_su» во " +
            "всех константах: i33.o + все const-string «su» в сборке).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ─── Часть 1a: i33.o — су-бинарник "/system/xbin/su" → "/no_su" ───
        RootBinaryFingerprint.methodOrNull?.apply {
            val instructions = implementation!!.instructions.toList()
            instructions.indices
                .filter { index ->
                    instructions[index].opcode == Opcode.CONST_STRING &&
                        instructions[index].toString().contains("/system/xbin/su")
                }
                .sortedDescending()
                .forEach { index ->
                    val reg = (instructions[index] as OneRegisterInstruction).registerA
                    replaceInstruction(index, "const-string v$reg, \"$NO_SU\"")
                }
        }

        // ─── Часть 1b: «su» → «/no_su» во всех методах ──────────────────
        // Ищем ТОЛЬКО точную константу «su» (const-string vX, "su"), чтобы
        // не затронуть «sq», «sr», «sw» и т.п. В stock-смали 13.5.0.0 такие
        // константы есть в zxg, n4i, f26 — все заменяются.
        forEachMethodWithInstruction(
            predicate = { instruction ->
                instruction.opcode == Opcode.CONST_STRING &&
                    SU_CONST_RE.matches(instruction.toString().trim())
            },
        ) { method ->
            val instructions = method.implementation!!.instructions.toList()
            instructions.indices
                .filter { index ->
                    instructions[index].opcode == Opcode.CONST_STRING &&
                        SU_CONST_RE.matches(instructions[index].toString().trim())
                }
                .sortedDescending()
                .forEach { index ->
                    val reg = (instructions[index] as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-string v$reg, \"$NO_SU\"")
                }
        }
    }
}

/**
 * Li33; o()Z — проверка наличия су-бинарника: new File("/system/xbin/su").exists().
 */
internal object RootBinaryFingerprint : Fingerprint(
    definingClass = "Li33;",
    name = "o",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("/system/xbin/su"),
)
