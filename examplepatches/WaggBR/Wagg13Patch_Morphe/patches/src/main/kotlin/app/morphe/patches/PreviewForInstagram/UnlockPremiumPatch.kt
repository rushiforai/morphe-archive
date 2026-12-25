package app.morphe.patches.previewforinstagram

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// ============================================================================
// Como o app decide se o usuário é Pro (2.12.1, nomes ofuscados):
//
//  - Lj66;->t(AdaptyProfile, Z, Continuation): recebe o perfil do Adapty, calcula
//      ativo = perfil.accessLevels["standard"]?.isActive
//      pro   = ativo || k66.f
//    e emite "pro" no fluxo que as telas observam. A flag k66.f é um interruptor interno de
//    "forçar assinante" (o menu de desenvolvedor do próprio app liga/desliga ela).
//  - Lk66;->b(): lê "subscribed" das SharedPreferences (cache do último estado real).
//  - Lj66;->r(): status em enum (NONE/EXPIRED/TRIAL/ACTIVE), usado pelo roteamento dos paywalls.
//
// O patch usa o interruptor que o app já tem e blinda os outros dois pontos:
//  1. construtor do gerenciador: k66.f = true  -> o fluxo passa a emitir "Pro" sempre;
//  2. k66.b() devolve sempre true               -> o cache nunca volta para "não assinante";
//  3. j66.r() devolve sempre ACTIVE             -> paywalls não são mais roteados.
//
// Os recursos que dependem de validação no servidor continuam exigindo compra real.
//
// Limite de fotos (antigo patch "Remove photo limit"): nas instalações novas o seletor aceita
// só 12 fotos e, ao passar disso, abre o paywall (Lm72;->l(), origem PHOTO_PICKER). O limite
// vem de Lyk4;->a()I: build de instalação > 262 -> 12, senão Integer.MAX_VALUE. Devolver
// MAX_VALUE é o mesmo valor que o app já usa para instalações antigas, então a interface já
// sabe lidar com ele. v0 é local (o método só tem "this").
// ============================================================================

@Suppress("unused")
val previewUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all Pro features without a subscription and removes the 12-photo limit of the photo picker.",
    default = true,
) {
    compatibleWith(PREVIEW_COMPATIBILITY)

    execute {
        // --- 1 e 2: gerenciador de compras -----------------------------------------------
        val getter = SubscribedFlagGetterFingerprint.match()
        val manager = mutableClassDefBy(classDefBy(getter.method.definingClass))

        // 2. cache "subscribed" sempre verdadeiro (v0 é local: o método só tem "this").
        getter.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 1. liga o interruptor "forçar assinante" no construtor. É o único campo boolean
        // de instância da classe (os demais são HashMap / SharedPreferences / String).
        val flag = manager.instanceFields.singleOrNull { it.type == "Z" }
            ?: throw PatchException(
                "Preview: esperava exatamente 1 campo boolean no gerenciador de compras " +
                    "(${manager.type}). Versão do app diferente de 2.12.1?",
            )
        val constructor = manager.methods.singleOrNull { it.name == "<init>" }
            ?: throw PatchException("Preview: esperava 1 construtor em ${manager.type}.")
        val returnIndex = constructor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0) throw PatchException("Preview: construtor sem return-void em ${manager.type}.")

        // p1 (o parâmetro do construtor) já foi usado antes do return-void, então pode ser
        // reaproveitado como registrador temporário.
        constructor.addInstructions(
            returnIndex,
            """
                const/4 p1, 0x1
                iput-boolean p1, p0, ${manager.type}->${flag.name}:Z
            """,
        )

        // --- 3: status em enum (reforço; não derruba o patch se mudar) ---------------------
        SubscriptionStatusFingerprint.methodOrNull?.let { status ->
            val active = status.instructions
                .mapNotNull { it.getReference<FieldReference>() }
                .firstOrNull { it.name == "ACTIVE" }

            if (active != null) {
                status.addInstructions(
                    0,
                    """
                        sget-object v0, ${active.definingClass}->ACTIVE:${active.type}
                        return-object v0
                    """,
                )
            } else {
                println("Preview Unlock Premium: constante ACTIVE não encontrada; status em enum mantido.")
            }
        }

        // --- 4: seletor de fotos sem limite ----------------------------------------------
        PhotoLimitFingerprint.method.addInstructions(
            0,
            """
                const v0, 0x7fffffff
                return v0
            """,
        )
    }
}
