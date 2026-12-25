package app.morphe.patches.stickerly

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Segunda camada de proteção. O "Unlock Plus" já faz o app tratar o usuário como assinante
// (isso desliga os intersticiais), mas nem todo espaço de anúncio (banners e nativos)
// consulta o estado Plus. Aqui o carregador de anúncios do SDK Daro simplesmente não pede
// anúncio nenhum: nenhum banner, nativo, intersticial, recompensado ou de abertura é
// carregado, e o app nem chega a consultar as redes de anúncio.
//
// O ponto de corte é o corpo do coroutine que o load() dispara (o único lugar que chama
// loadAdOnceInternal()), e NÃO o load() em si:
//
// - load() é síncrono e roda dentro do próprio clique. Entregar onAdLoadFail ali faz o
//   callback chegar antes de o fluxo do app se inscrever no resultado; a falha é descartada
//   e o fluxo só destrava no próximo evento de ciclo de vida (minimizar e voltar). Era
//   exatamente o sintoma do download: a animação de salvar só aparecia ao retomar o app.
// - O corpo do coroutine é despachado no Main depois que o clique retorna, então o fluxo já
//   está esperando quando a falha chega.
//
// A falha entregue usa o erro z/e com a mensagem que o próprio SDK usa quando não pode
// carregar ("Daro.init() must be called before load()"). Antes marcamos f=true e g=true no
// loader para que onAdLoadFail repasse a falha na hora (notificando o listener) sem agendar
// retry. O restante do load() fica intacto. (Na 3.43.1 o DaroAdLoader$load$1 da 3.40.1 não
// existe mais; z/e é a subclasse de DaroAdLoadError com construtor mais simples.)
@Suppress("unused")
val stickerlyRemoveAdsPatch = bytecodePatch(
    name = "Remove Ads",
    description = "Removes all ads from the app. Works only on version 3.43.1.",
    default = true,
) {
    compatibleWith(STICKERLY_COMPATIBILITY)

    dependsOn(stickerlyUnlockPlusPatch)

    execute {
        val method = DaroAdLoadOnceInternalCallFingerprint.method
        val callIndex = method.instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference &&
                reference.definingClass == "Ldroom/daro/loader/DaroAdLoader;" &&
                reference.name == "loadAdOnceInternal"
        }
        if (callIndex < 0) {
            throw PatchException("loadAdOnceInternal() call not found in the Daro load coroutine")
        }

        // p1 já segura o DaroAdLoader neste ponto; v0/v1 são registradores locais livres.
        // Na 3.43.1 o onAdLoadFail só agenda retry quando (h < threshold && !g && canLoadAd);
        // marcando g=true o retry é pulado e o método segue para o caminho que NOTIFICA o
        // listener (goto_1) e reseta f. f=true é o flag de " já carregando" do load().
        // O erro é z/e (código -1, precisa só de uma mensagem) porque z/k exigiria montar um
        // DaroError via Companion e estouraria os registradores do invokeSuspend (.locals 9).
        // DaroAdLoader$load$1 da 3.40.1 não existe mais nesta versão.
        // loadAdOnceInternal() retornava Object e era seguido de move-result-object. Trocando a
        // chamada por um onAdLoadFail void, esse move-result leria um resultado indefinido
        // (VerifyError: "copyRes type=Undefined" — crash ao carregar a classe). NOPamos os dois;
        // p1 continua com o loader e o método segue retornando pelos ramos existentes.
        if (callIndex + 1 >= method.instructions.size ||
            method.instructions[callIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Sticker.ly: estrutura inesperada após loadAdOnceInternal() (esperava move-result-object).")
        }
        method.replaceInstruction(callIndex, "nop")
        method.replaceInstruction(callIndex + 1, "nop")
        method.addInstructions(
            callIndex,
            """
                const/4 v0, 0x1
                iput-boolean v0, p1, Ldroom/daro/loader/DaroAdLoader;->f:Z
                iput-boolean v0, p1, Ldroom/daro/loader/DaroAdLoader;->g:Z
                new-instance v0, Ldroom/daro/mediation/sdk/z/e;
                const-string v1, "Daro.init() must be called before load()"
                invoke-direct {v0, v1}, Ldroom/daro/mediation/sdk/z/e;-><init>(Ljava/lang/String;)V
                invoke-virtual {p1, v0}, Ldroom/daro/loader/DaroAdLoader;->onAdLoadFail(Ldroom/daro/core/model/DaroAdLoadError;)V
            """,
        )

        // Gate de anúncio: além de não pedir anúncio, é preciso RESPONDER ao fluxo que espera
        // o resultado. O caminho normal (load -> onAdLoadFail -> yw.h -> yw.k.c) descarta a
        // resposta quando o contador global de tentativas (yw.l.f) mudou no meio — foi por isso
        // que o download só concluía ao minimizar e voltar: no resume o fluxo era reexecutado.
        // Aqui o gate responde na hora, como se o anúncio tivesse sido exibido e fechado:
        // chama o callback de "anúncio exibido" e depois o de continuar (false, true).
        val gate = AdGateShowAdFingerprint.method
        val adShownCallback = gate.parameterTypes[1].toString()
        val proceedCallback = gate.parameterTypes[2].toString()
        gate.addInstructions(
            0,
            """
                move-object/from16 v0, p3
                sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {p2}, $adShownCallback->invoke()Ljava/lang/Object;
                invoke-interface {v0, v1, v2}, $proceedCallback->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                return-void
            """,
        )

        // Download de figurinha: o gate acima responde, mas o callback de "anúncio concluído"
        // (qo/l0, caso 1) só marca u0.U = true. Quem inicia o download é o caso default de
        // qo/r0, executado no onStart() — por isso o arquivo só aparecia ao minimizar e voltar.
        // Reproduzimos aqui o caso default do qo/r0 no próprio callback: disparamos o r0 caso 0
        // via nu/d0.D e consumimos a flag (U = false) para o onStart() seguinte não disparar de
        // novo. Na 3.40.1 era z70.j0 + z70.p0 + vd0.d0.D; a re-ofuscação renomeou tudo.
        // Registradores: p0/p2 são parâmetros (p2 = estado qo/u0); v0..v3 são locais livres
        // (o caso 1 do qo/l0.invoke só usa p0/p1/p2, .locals 12).
        val callback = AdDownloadCallbackFingerprint.method
        val callbackIndex = callback.instructions.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN }
        if (callbackIndex < 0) {
            throw PatchException("Sticker.ly: iput-boolean do callback de anúncio concluído não encontrado")
        }
        callback.addInstructions(
            callbackIndex + 1,
            """
                iget-object p2, p0, Lqo/l0;->b:Lqo/u0;
                new-instance v0, Lqo/r0;
                const/4 v1, 0x0
                const/4 v3, 0x0
                invoke-direct {v0, p2, v1, v3}, Lqo/r0;-><init>(Lqo/u0;Lqt/d;I)V
                const/4 v2, 0x3
                invoke-static {p2, v1, v1, v0, v2}, Lnu/d0;->D(Lnu/b0;Lqt/i;Lnu/c0;Lcu/g;I)Lnu/y1;
                iput-boolean v3, p2, Lqo/u0;->U:Z
            """.trimIndent(),
        )
    }
}
