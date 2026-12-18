package app.morphe.patches.tinder.consent

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch

// ============================================================================
// VERSÃO SUPORTADA: 17.44.0 (travada via TinderCompatibility)
//
// Pop-up "Privacy preference centre" (TCF), do gerenciador de consentimento
// próprio do Tinder (com.tinder.cmp). Ideia do repo Kirby1997/morphe-patches
// (17.15.0), re-derivada na 17.41.0.
//
// CmpLifecycleObserver.promptIfNeccesary() compila para o método estático
//   Lcom/tinder/cmp/trigger/a;->d(Lcom/tinder/cmp/trigger/a;ZZ)Lbbc;
// Se o 1º booleano é true e há Activity em primeiro plano, ele monta
// CmpLifecycleObserver$promptIfNeccesaryInput$1 e põe na fila de exibição.
// Senão, cai no ramo da instrução 0x28:
//   sget-object Lfca;->a:Lfca;   (fluxo vazio; Lfca; implementa Lbbc;)
//   return-object
// O patch toma esse ramo sempre. É um caminho que o app já trata, então nada
// quebra; como o prompt não aparece, nenhum consentimento é concedido.
//
// Mudou desde a 17.15.0: o tipo de retorno (era kotlinx.coroutines.flow.j,
// agora Lbbc;) e o singleton do fluxo vazio (era flow.i, agora Lfca;).
// Método estático: p0 = 1º parâmetro (v3 de 6 registradores), então
// "sget-object p0" cabe na forma de 8 bits.
// ============================================================================

/**
 * 17.44.0: `Lcom/tinder/cmp/trigger/a;->d(this, Z, Z)` (promptIfNecessary).
 * 17.46.1: o trigger sumiu; a tela é aberta por um helper estático (`Ludo;->a`) que escolhe
 * `TcfConsentActivity`/`ConsentActivity` e põe `EXTRA_IS_FROM_SETTING`. Achado pela string, sem nome ofuscado.
 *
 * Assinatura: (Ludo, Context, fromSettings:Z, tcf:Z)V. Só bloqueamos quando NÃO vem de Configurações,
 * para o usuário ainda conseguir abrir a tela manualmente.
 */
private object CmpPromptIfNecessaryFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("EXTRA_IS_FROM_SETTING"),
    custom = { method, _ ->
        method.parameterTypes.drop(1).map { it.toString() } ==
            listOf("Landroid/content/Context;", "Z", "Z")
    },
)

@Suppress("unused")
val tinderDisableConsentPromptPatch = bytecodePatch(
    name = "Tinder Disable Consent Prompt",
    description = "Suppresses Tinder's in-house privacy/consent (TCF) pop-up. No consent is granted.",
    default = false,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)

    execute {
        CmpPromptIfNecessaryFingerprint.method.apply {
            val original = getInstruction(0)
            addInstructionsWithLabels(
                0,
                """
                    if-nez p2, :morphe_consent_continue
                    return-void
                """,
                ExternalLabel("morphe_consent_continue", original),
            )
        }
    }
}

/*
 * OBSERVAÇÕES:
 *
 * 1. NÃO TESTADO — conferido por leitura do bytecode da 17.41.0.
 *
 * 2. DESLIGADO POR PADRÃO
 *    Não é monetização, é privacidade/consentimento, e pode nem aparecer
 *    na sua região. Ligue só se o pop-up te incomoda.
 */