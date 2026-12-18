package app.morphe.patches.claude

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ============================================================================
// O app já traz o seletor de contas completo (IdentitySwitcher, AddAccount, lista de troca
// rápida, contas lembradas, limite padrão de 3 contas). Ele só aparece quando o servidor liga
// a flag "mobile_account_switcher". Sem a flag, o app guarda uma conta só: ao entrar com outra,
// a anterior some do registro local (app_known_account_ids).
//
// A flag é lida de duas formas, conforme a versão:
//
// A) 1.261119.19: call-site booleano direto
//      const-string vA, "mobile_account_switcher"
//      invoke-interface {vFlags, vA}, <FeatureFlags>->k(Ljava/lang/String;)Z
//      move-result vR
//    O patch troca o move-result por "const/16 vR, 0x1" (3 pontos).
//
// B) 1.261120.19 em diante: a flag virou um objeto do sistema de feature flags, criado uma
//    vez no <clinit> de uma classe de flags:
//      const-string v0, "mobile_account_switcher"
//      invoke-static {v3, v0, ...}, <Factory>->G(...)<FlagType>
//      move-result-object v0
//      sput-object v0, <Flags>->F:<FlagType>
//    e lida nos pontos de uso por um getter estático + um avaliador estático (receptor, flag)Z:
//      invoke-static {}, <Flags>->J()<FlagType>
//      move-result-object v0
//      invoke-static {vStore, v0}, <Evaluator>->C(<Store>;<FlagType>)Z     (ou ->N, mesma forma)
//      move-result v0
//    O patch descobre o campo pelo próprio <clinit> (âncora = a string), descobre os getters
//    (método estático sem parâmetros cujo corpo é só "sget-object campo; return-object") e, em
//    cada ponto de uso, troca o move-result do avaliador por "const/16 vR, 0x1". Nenhum nome
//    ofuscado é fixado: tudo sai do campo e do tipo da flag.
//    Em 1.261209.19 são 5 pontos (nomes só para referência): Lh50/b6;->H e ->W (pode adicionar
//    conta), Ld51/cm;->invokeSuspend (registra a conta em app_known_account_ids) e
//    Lj41/n;->C9 (estado da UI do seletor, 2 chamadas: C e N).
//    Ld51/k;->D também lê a flag, mas pelo registro bruto (devolve objeto, não boolean) e só
//    emite o evento "add_account_limit"; é ignorado.
//
// O limite de 3 contas é o nativo (max_accounts), de propósito não é alterado. A configuração
// ausente cai no padrão 3 (Lh50/b6;->N trata null).
// ============================================================================

private const val FLAG_NAME = "mobile_account_switcher"
private const val EXPECTED_LEGACY_GATES = 3
private const val EXPECTED_FLAG_OBJECT_GATES = 5

// Distância máxima (em instruções) entre buscar o objeto da flag e passá-lo ao avaliador.
private const val EVALUATOR_WINDOW = 16

private object AccountSwitcherGateFingerprint : Fingerprint(
    strings = listOf(FLAG_NAME),
)

private data class FlagField(val definingClass: String, val name: String, val type: String)

/**
 * Lê, a partir do const-string da flag no <clinit>, o campo estático onde o objeto da flag é guardado:
 *   const-string -> invoke-static -> move-result-object vX -> sput-object vX, Campo
 */
private fun readFlagField(code: List<Instruction>, constStringIndex: Int): FlagField? {
    val last = minOf(code.size - 1, constStringIndex + 8)
    for (i in constStringIndex + 1..last) {
        val moveResult = code[i]
        if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) continue

        val register = (moveResult as OneRegisterInstruction).registerA
        for (k in i + 1..minOf(code.size - 1, i + 2)) {
            val put = code[k]
            if (put.opcode != Opcode.SPUT_OBJECT) continue
            if ((put as OneRegisterInstruction).registerA != register) continue
            val field = (put as ReferenceInstruction).reference as? FieldReference ?: return null
            return FlagField(field.definingClass, field.name, field.type)
        }
        return null
    }
    return null
}

/**
 * Dentro de um método, acha cada "move-result" do avaliador booleano (receptor, flag)Z aplicado
 * ao objeto da flag. Devolve pares (índice do move-result, registrador do resultado).
 */
private fun findFlagEvaluatorResults(
    code: List<Instruction>,
    field: FlagField,
    getters: List<Pair<String, String>>,
): List<Pair<Int, Int>> {
    val results = mutableListOf<Pair<Int, Int>>()

    for (index in code.indices) {
        val instruction = code[index]

        // Onde o objeto da flag entra num registrador.
        var flagRegister = -1
        var scanStart = -1

        if (instruction.opcode == Opcode.SGET_OBJECT) {
            val ref = (instruction as ReferenceInstruction).reference as? FieldReference
            if (ref != null && ref.definingClass == field.definingClass && ref.name == field.name) {
                flagRegister = (instruction as OneRegisterInstruction).registerA
                scanStart = index + 1
            }
        } else if (instruction.opcode == Opcode.INVOKE_STATIC) {
            val ref = (instruction as ReferenceInstruction).reference as? MethodReference
            val moveResult = code.getOrNull(index + 1)
            if (ref != null && ref.parameterTypes.isEmpty() &&
                getters.any { it.first == ref.definingClass && it.second == ref.name } &&
                moveResult != null && moveResult.opcode == Opcode.MOVE_RESULT_OBJECT
            ) {
                flagRegister = (moveResult as OneRegisterInstruction).registerA
                scanStart = index + 2
            }
        }
        if (flagRegister < 0) continue

        val end = minOf(code.size, scanStart + EVALUATOR_WINDOW)
        for (j in scanStart until end) {
            val current = code[j]

            if (current.opcode == Opcode.INVOKE_STATIC && current is FiveRegisterInstruction) {
                val ref = (current as ReferenceInstruction).reference as? MethodReference
                if (ref != null &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[1].toString() == field.type &&
                    current.registerCount == 2 &&
                    current.registerD == flagRegister
                ) {
                    val result = code.getOrNull(j + 1)
                    if (result != null && result.opcode == Opcode.MOVE_RESULT) {
                        results += (j + 1) to (result as OneRegisterInstruction).registerA
                    }
                    continue
                }
            }

            // O registrador da flag foi sobrescrito: este uso acabou (evita pegar outra flag do
            // mesmo tipo que caia no mesmo registrador logo depois).
            if (current is OneRegisterInstruction &&
                current.registerA == flagRegister &&
                current.opcode.setsRegister()
            ) {
                break
            }
        }
    }

    return results.distinctBy { it.first }
}

@Suppress("unused")
val claudeAccountSwitcherPatch = bytecodePatch(
    name = "Account switcher",
    description = "Enables the app's built-in account switcher, so you can keep several accounts " +
        "(up to 3) and switch between them without signing out.",
    default = true,
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        val matches = AccountSwitcherGateFingerprint.matchAll(0..Int.MAX_VALUE).toList()
        if (matches.isEmpty()) {
            throw PatchException(
                "Flag $FLAG_NAME não encontrada (versão do app diferente de 1.261119.19/1.261120.19/1.261209.19?)",
            )
        }

        var legacyPatched = 0
        var flagField: FlagField? = null

        // Passo 1: forma A (call-site booleano direto) e descoberta do campo da flag (forma B).
        matches.forEach { match ->
            val method = match.method
            val code = method.instructions

            // Do fim para o início, para os índices ficarem estáveis.
            for (index in code.indices.reversed()) {
                val constString = code[index]
                if (constString.opcode != Opcode.CONST_STRING &&
                    constString.opcode != Opcode.CONST_STRING_JUMBO
                ) continue
                val text = ((constString as ReferenceInstruction).reference as StringReference).string
                if (text != FLAG_NAME) continue

                // Forma B: declaração da flag no <clinit>.
                if (flagField == null && method.name == "<clinit>") {
                    flagField = readFlagField(code, index)
                    continue
                }

                val call = code.getOrNull(index + 1) ?: continue
                val result = code.getOrNull(index + 2) ?: continue
                if (call.opcode != Opcode.INVOKE_INTERFACE) continue
                if (result.opcode != Opcode.MOVE_RESULT) continue

                // Interface de flags: método (String) -> boolean.
                val ref = (call as ReferenceInstruction).reference as? MethodReference ?: continue
                if (ref.returnType != "Z" || ref.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")) continue

                val register = (result as OneRegisterInstruction).registerA
                method.replaceInstruction(index + 2, "const/16 v$register, 0x1")
                legacyPatched++
            }
        }

        // Passo 2 (forma B): getters e pontos de uso do objeto da flag.
        var forced = 0
        val field = flagField
        if (field != null) {
            val getters = mutableListOf<Pair<String, String>>()
            classDefForEach { classDef ->
                for (method in classDef.methods) {
                    if (method.returnType != field.type || method.parameterTypes.isNotEmpty()) continue
                    if ((method.accessFlags and AccessFlags.STATIC.value) == 0) continue
                    val body = method.implementation?.instructions?.toList() ?: continue
                    if (body.size != 2) continue
                    if (body[0].opcode != Opcode.SGET_OBJECT || body[1].opcode != Opcode.RETURN_OBJECT) continue
                    val ref = (body[0] as ReferenceInstruction).reference as? FieldReference ?: continue
                    if (ref.definingClass == field.definingClass && ref.name == field.name) {
                        getters += classDef.type to method.name
                    }
                }
            }

            classDefForEach { classDef ->
                for (method in classDef.methods) {
                    val body = method.implementation?.instructions?.toList() ?: continue
                    val edits = findFlagEvaluatorResults(body, field, getters)
                    if (edits.isEmpty()) continue

                    val mutableMethod = mutableClassDefBy(classDef).findMutableMethodOf(method)
                    for ((index, register) in edits) {
                        mutableMethod.replaceInstruction(index, "const/16 v$register, 0x1")
                        forced++
                    }
                }
            }
        }

        when {
            legacyPatched == 0 && forced == 0 -> throw PatchException(
                "Account switcher: a flag $FLAG_NAME existe, mas nenhum ponto de leitura foi reconhecido " +
                    "(campo da flag: ${field ?: "não encontrado"}). Esta versão do app mudou a forma de ler flags.",
            )
            legacyPatched > 0 && legacyPatched != EXPECTED_LEGACY_GATES -> println(
                "Account switcher: ajustou $legacyPatched de $EXPECTED_LEGACY_GATES gates da flag $FLAG_NAME.",
            )
            forced > 0 && forced != EXPECTED_FLAG_OBJECT_GATES -> println(
                "Account switcher: forçou $forced pontos de leitura da flag $FLAG_NAME " +
                    "(esperado nesta forma: $EXPECTED_FLAG_OBJECT_GATES).",
            )
        }
    }
}
