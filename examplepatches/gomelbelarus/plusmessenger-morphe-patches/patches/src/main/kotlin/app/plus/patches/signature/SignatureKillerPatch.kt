// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.indicesOfString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Ключевой хэш подписи клона/репака, с которым сравнивается подпись приложения. */
private const val CLONE_SIGNATURE_HASH = "7907B891941A"

/**
 * w2a.p()Ljava/lang/String; (classes3.dex) — вычисление подписи приложения:
 * PackageManager.getPackageInfo(..., GET_SIGNATURES) → Signature.toByteArray →
 * X509Certificate → хэш, затем сравнивается с [CLONE_SIGNATURE_HASH].
 * При совпадении в строку результирующих данных добавляется «\nIsClone: True».
 * Это и есть проверка подписи (обнаружение клона/репака).
 */
internal object SignatureVerificationFingerprint : Fingerprint(
    definingClass = "Lb5a;",
    name = "q",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf(CLONE_SIGNATURE_HASH),
)

/**
 * Signature Killer Hook.
 *
 * Удаляет проверку подписи приложения (как классический «Signature Killer» из MT Manager):
 * переписывает хэш подписи (приёмник String.contains) в пустую строку до вызова contains,
 * поэтому contains всегда ложна и «IsClone: True» никогда не добавляется — приложение
 * никогда не определяет себя как клон/репак.
 *
 * Имя патча начинается на «0», чтобы он сортировался и выполнялся самым первым
 * (патчи выполняются в порядке sortedBy { name }).
 */
@Suppress("unused")
val signatureKillerPatch = patch(
    name = "01 Signature Killer",
    description = "Удаляет проверку подписи приложения (Signature Killer): хэш подписи всегда сравнивается с пустой строкой, IsClone: True никогда не появляется. Выполняется самым первым. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        SignatureVerificationFingerprint.method.apply {
            val instructions = implementation!!.instructions

            // const-string vX, "7907B891941A" — аргумент contains().
            val hashIndex = indicesOfString(CLONE_SIGNATURE_HASH).firstOrNull()
                ?: throw PatchException("Хэш подписи не найден в w2a.p()")

            // contains-вызов идёт сразу после const-string с хэшем.
            val containsInstruction = instructions[hashIndex + 1]
            if (containsInstruction.opcode != Opcode.INVOKE_VIRTUAL) {
                throw PatchException("String.contains не найден после хэша подписи")
            }
            val reference = (containsInstruction as ReferenceInstruction).reference as MethodReference
            if (reference.definingClass != "Ljava/lang/String;" || reference.name != "contains") {
                throw PatchException("После хэша подписи — не String.contains")
            }
            // Регистр-приёмник contains (хэш подписи): для invoke-virtual {vX, vY} — registerC (vX).
            val receiver = (containsInstruction as FiveRegisterInstruction).registerC

            // Переписываем хэш подписи (приёмник) в пустую строку до вызова contains:
            // пустая строка не содержит хэш клона → contains всегда ложна → IsClone: True
            // никогда не добавляется. Приёмник после contains переиспользуется
            // (в него записывается boolean-результат), поэтому перезапись безопасна.
            //
            // ВАЖНО: вставляем в hashIndex + 1 (перед invoke-virtual contains), а не в
            // hashIndex (перед const-string v4, «hash»). Индекс hashIndex принадлежит
            // инструкции const-string v4, на которую наведён ярлык :goto_95 — вставка
            // до неё попадает в ветку :catchall_92 (обработчик исключений), а не в
            // основную ветку. Основная ветка делает goto :goto_95 и пропускает
            // вставленную инструкцию, поэтому contains всё ещё видит реальный хэш.
            addInstruction(hashIndex + 1, "const-string v$receiver, \"\"")
        }
    }
}
