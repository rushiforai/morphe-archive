// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.checks

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
 * Отключает проверку root-доступа и проверку обновления приложения.
 *
 * Переносит ручную правку из смолии мода:
 * 1. Root-детекция. Приложения ищут бинарник root «su» и, если он найден,
 *    могут блокировать работу / показывать предупреждение. Строка «su»
 *    переписывается в «/no_su» (путь, который не существует):
 *    - b33.m()Z — new File("/system/xbin/su").exists() (проверка су-бинарника);
 *    - константная строка «su» во всех методах (в сборке 13.4.6.1 их 5:
 *      uy5, jae, zff — классы прежних сборок gae/wff переименованы в hae/xff).
 *      «/no_su» не существует → корень «не найден».
 * 2. Проверка обновления. tac.I(TL_help_appUpdate)Z — сравнивает версию
 *    приложения с предложением обновления; переписывается в
 *    const/4 v0, 0x0; return v0 — обновление «не требуется».
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val disableRootUpdateChecksPatch = bytecodePatch(
    name = "10 Disable root & update checks",
    description = "Отключает проверку root-доступа (строка «su» → «/no_su» во " +
            "всех константах: b33.m + все const-string «su» в сборке) и " +
            "проверку обновления приложения (tac.I → всегда «обновление не нужно»).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ─── Часть 1a: b33 — су-бинарник "/system/xbin/su" → "/no_su" ────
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
        // не затронуть «sq», «sr», «sw» и т.п. В stock-смали таких констант
        // ровно 5 (gae ×1, wff ×2, uy5 ×2) — все заменяются.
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

        // ─── Часть 2: проверка обновления — tac.I → return 0 ─────────────
        runCatching {
            AppUpdateCheckFingerprint.methodOrNull?.apply {
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
        }
    }
}

/**
 * Lb33; m()Z — проверка наличия су-бинарника: new File("/system/xbin/su").exists().
 */
internal object RootBinaryFingerprint : Fingerprint(
    definingClass = "Lb33;",
    name = "m",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("/system/xbin/su"),
)

/**
 * Ltac; I(TL_help_appUpdate)Z — проверка, нужно ли обновление приложения.
 */
internal object AppUpdateCheckFingerprint : Fingerprint(
    definingClass = "Ltac;",
    name = "I",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$TL_help_appUpdate;"),
)
