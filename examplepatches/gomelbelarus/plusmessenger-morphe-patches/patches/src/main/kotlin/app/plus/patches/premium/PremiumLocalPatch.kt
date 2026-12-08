// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.forEachMethodWithInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Класс-владелец поля premium. */
private const val USER_CLASS = "Lorg/telegram/tgnet/TLRPC\$User;"

/**
 * Premium (local).
 *
 * Локальный «премиум»: приложение само считает аккаунт премиум-пользователем,
 * без подключения к реальным премиум-сервисам Telegram. Адаптация двух MT Manager
 * regex'ов под bytecode Plus Messenger 13.4.3.0 (Morphe Manager).
 *
 * 1) MT Manager Regex 1 — форсит поле [TLRPC$User.premium] в `true`.
 *    Оригинальный regex искал `return v1 :cond_XXX` + `iget-boolean v0, v0,
 *    TLRPC$User;->premium:Z` и заменял на `const/4 v0, 0x1` + `return v0`.
 *    В 13.4.3.0 этой точной цепочки (`return v1 :cond_...` перед чтением) нет —
 *    premium читается через `iget-boolean <reg>, <reg>, TLRPC$User;->premium:Z`
 *    в нескольких методах (yx.compare, o4c.set, bga, ixc, …). Intent сохранён:
 *    каждое чтение поля premium переписывается в `const/4 <reg>, 0x1`, поэтому
 *    приложение везде видит премиум = true.
 *
 * 2) MT Manager Regex 2 — форсит `SharedPreferences.getBoolean("premiumLocked")`
 *    в `false`. Оригинальный regex искал `const-string vX, "premiumLocked"` +
 *    `invoke-interface ... SharedPreferences;->getBoolean(...)` + `move-result`.
 *    В 13.4.3.0 `premiumLocked` не читается через getBoolean — это только setter
 *    в `bw.<init>` (`const-string v4, "premiumLocked"` +
 *    `invoke-virtual {v2, v4}, Lr73;->t(Ljava/lang/String;)V`), который записывает
 *    флаг «премиум заблокирован» в локальные настройки. Intent сохранён: setter
 *    получает nop, поэтому флаг premiumLocked никогда не записывается как
 *    «заблокирован» и премиум локально не блокируется.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val premiumLocalPatch = bytecodePatch(
    name = "12 Premium (local)",
    description = "Локальный премиум: поле TLRPC\$User.premium фиксируется в true, " +
            "локальный флаг блокировки премиум (premiumLocked) никогда не записывается — " +
            "аккаунт считается премиумом без подключения к реальным премиум-сервисам.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ─── Regex 1: TLRPC$User.premium → всегда true ───────────────────────
        // Каждое чтение boolean-поля premium переписывается в const/4 0x1.
        val premiumReaders = forEachMethodWithInstruction(
            predicate = { instruction ->
                instruction.opcode == Opcode.IGET_BOOLEAN &&
                    (instruction as? ReferenceInstruction)?.reference is FieldReference &&
                    (instruction as ReferenceInstruction).reference.let { ref ->
                        (ref as FieldReference).definingClass == USER_CLASS &&
                            ref.name == "premium"
                    }
            },
            action = { method ->
                val instructions = method.implementation!!.instructions.toList()
                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.IGET_BOOLEAN) return@forEachIndexed
                    val ref = (instruction as ReferenceInstruction).reference as FieldReference
                    if (ref.definingClass != USER_CLASS ||
                        ref.name != "premium"
                    ) {
                        return@forEachIndexed
                    }
                    val register = (instruction as OneRegisterInstruction).registerA
                    // const/4 <reg>, 0x1 — premium всегда true.
                    method.replaceInstruction(index, "const/4 v$register, 0x1")
                }
            },
        )
        if (premiumReaders == 0) {
            throw PatchException("Чтения TLRPC\$User.premium не найдены — патч не применён")
        }

        // ─── Regex 2: premiumLocked setter → neutralize (никогда не блокирует) ──
        // В 13.4.3.0 setter premiumLocked живёт в bw.<init>:
        //   const-string v4, "premiumLocked"
        //   invoke-virtual {v2, v4}, Lr73;->t(Ljava/lang/String;)V
        // Заменяем invoke-virtual на nop: флаг premiumLocked никогда не записывается.
        // Ищем const-string "premiumLocked" по всем методам приложения и
        // нейтрализуем следующий за ним вызов t73.t(String) → nop.
        val premiumLockedNeutralized = forEachMethodWithInstruction(
            predicate = { instruction ->
                instruction.opcode == Opcode.CONST_STRING &&
                    (instruction as? ReferenceInstruction)?.reference.let { ref ->
                        ref is StringReference && ref.string == "premiumLocked"
                    }
            },
            action = { method ->
                val instructions = method.implementation!!.instructions.toList()
                for (i in instructions.indices) {
                    if (instructions[i].opcode != Opcode.CONST_STRING) continue
                    val ref = (instructions[i] as? ReferenceInstruction)?.reference
                    if (ref !is StringReference ||
                        ref.string != "premiumLocked"
                    ) {
                        continue
                    }
                    // Следующая инструкция должна быть invoke-virtual t73.t
                    // (debug-info .line не входит в список инструкций).
                    if (i + 1 >= instructions.size) continue
                    val next = instructions[i + 1]
                    if (next.opcode != Opcode.INVOKE_VIRTUAL) continue
                    val methodRef = (next as ReferenceInstruction).reference
                    if (methodRef is MethodReference &&
                        methodRef.definingClass == "Lr73;" &&
                        methodRef.name == "t"
                    ) {
                        method.replaceInstruction(i + 1, "nop")
                    }
                }
            },
        )
        if (premiumLockedNeutralized == 0) {
            throw PatchException("Setter premiumLocked не найден — патч premiumLocked не применён")
        }
    }
}
