package app.morphe.patches.claude

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ============================================================================
// O app já traz o seletor de contas completo (IdentitySwitcher, AddAccount, lista de troca
// rápida, contas lembradas, limite padrão de 3 contas). Ele só aparece quando o servidor liga
// a flag "mobile_account_switcher". Sem a flag, o app guarda uma conta só: ao entrar com outra,
// a anterior some do registro local (app_known_account_ids).
//
// Os pontos que leem a flag têm sempre a mesma forma:
//   const-string vA, "mobile_account_switcher"
//   invoke-interface {vFlags, vA}, <FeatureFlags>->k(Ljava/lang/String;)Z
//   move-result vR
// O patch troca o move-result por "const/16 vR, 0x1". A chamada continua acontecendo
// (a flag ainda é registrada para telemetria), só o resultado é forçado.
//
// Nesta versão são 3 pontos (nomes ofuscados só para referência):
//   Lu20/s;->j, Ldj0/n6;->a e Laq/q;->invokeSuspend.
// Lxh/k;->a também cita a string, mas devolve objeto (MOVE_RESULT_OBJECT), não booleano, e é ignorado.
//
// O limite de 3 contas é o nativo (max_accounts), de propósito não é alterado.
// ============================================================================

private const val FLAG_NAME = "mobile_account_switcher"
private const val EXPECTED_GATES = 3

private object AccountSwitcherGateFingerprint : Fingerprint(
    strings = listOf(FLAG_NAME),
)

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
        var patched = 0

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

                val call = code.getOrNull(index + 1) ?: continue
                val result = code.getOrNull(index + 2) ?: continue
                if (call.opcode != Opcode.INVOKE_INTERFACE) continue
                if (result.opcode != Opcode.MOVE_RESULT) continue

                // Interface de flags: método (String) -> boolean.
                val ref = (call as ReferenceInstruction).reference as? MethodReference ?: continue
                if (ref.returnType != "Z" || ref.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")) continue

                val register = (result as OneRegisterInstruction).registerA
                method.replaceInstruction(index + 2, "const/16 v$register, 0x1")
                patched++
            }
        }

        when {
            patched == EXPECTED_GATES -> Unit
            patched > 0 -> println(
                "Account switcher: ajustou $patched de $EXPECTED_GATES gates da flag $FLAG_NAME.",
            )
            matches.isEmpty() -> throw PatchException(
                "Flag $FLAG_NAME não encontrada (versão do app diferente de 1.261119.19?)",
            )
            // 1.261120.19 em diante: a flag virou objeto do sistema de feature flags
            // (Lpe/c.<clinit> cria o FeatureFlag com a string, sem call-site booleano).
            else -> println(
                "Account switcher: flag $FLAG_NAME é gerenciada pela camada de feature flags " +
                    "nesta versão (sem gate booleano para forçar); mantendo o padrão do app.",
            )
        }
    }
}
