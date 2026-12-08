package app.rimixyz.patches.readest

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_READEST
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/rimixyz/extension/ReadestPremiumHelper;"
private const val RUST_BRIDGE = "Lcom/bilingify/readest/Rust;"

/**
 * Destrava os recursos do Readest 0.12.26 gated pelo plano da conta.
 *
 * Arquitetura confirmada no frontend (chunks Next.js embutidos em
 * `libreadestlib.so`, capturados em runtime via interceptação do WebView):
 * - o plano (`free`/`plus`/`pro`/`purchase`) é lido do payload do JWT de
 *   acesso por decode-only, sem verificar assinatura (módulo `703209`), e
 *   todos os predicados `is*Allowed` delegam a um portão único
 *   (`selfHosted || customization_purchased || plan in [plus, pro]`);
 * - tradutores customizados também são marcados `premiumRequired=true`.
 *
 * Não há esse código no DEX: a decisão mora no JS servido por
 * `RustWebViewClient.shouldInterceptRequest`, que delega ao nativo
 * `Rust.handleRequest(...)`. O patch injeta, logo após esse invoke e o
 * `move-result-object` seguinte, uma chamada ao helper da extension
 * (`ReadestPremiumHelper.rewriteResponse`) que lê o corpo dos chunks JS,
 * injeta `plan:"pro"`/`customization_purchased:true` no decode do JWT e
 * desliga `premiumRequired`, devolvendo stream íntegro (sem match, devolve
 * a resposta original). O mecanismo de substituir o corpo da resposta foi
 * provado em runtime: todos os chunks iniciais foram lidos e reconstruídos
 * sem quebrar o carregamento do app.
 *
 * Limite: quotas validadas no servidor (tradução DeepL, storage do Readest
 * Cloud) e a validação de compra continuam server-side; o patch destrava o
 * enforcement local (sync em nuvem própria, Anki, tradutores/TTS
 * customizados, download offline ABS, nearby pairing, vozes por tier).
 */
@Suppress("unused")
val unlockPremiumInReadestPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium features gated by the account plan, including cloud sync providers, Anki, and custom translators and voices.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_READEST)

    extendWith("extensions/extension.mpe")

    execute {
        verifyTarget(COMPATIBILITY_READEST)

        val method = RustWebViewInterceptRequestFingerprint.method
        val impl = checkNotNull(method.implementation) {
            "Readest: shouldInterceptRequest sem implementação"
        }
        // Parâmetros ocupam os últimos registradores: p2 (request) é o último.
        val requestReg = impl.registerCount - 1

        val ins = method.instructions
        val handleIdx = ins.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == RUST_BRIDGE && it.name == "handleRequest"
                } == true
        }
        check(handleIdx >= 0) { "Readest: invoke de Rust.handleRequest não encontrado" }

        val resultIns = ins[handleIdx + 1]
        check(resultIns.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Readest: move-result-object após handleRequest não encontrado"
        }
        val responseReg = (resultIns as OneRegisterInstruction).registerA

        method.addInstructions(
            handleIdx + 2,
            """
                invoke-static { v$responseReg, v$requestReg }, $EXTENSION_CLASS->rewriteResponse(Landroid/webkit/WebResourceResponse;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;
                move-result-object v$responseReg
            """.trimIndent(),
        )
    }
}
