package app.morphe.patches.stickerly

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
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
// A falha entregue é a que o próprio SDK usa quando não pode carregar:
// DaroAdLoader$load$1 ("Daro.init() must be called before load()", code -2). Antes disso
// marcamos f=true para que onAdLoadFail repasse a falha na hora, sem agendar retry, e já
// devolva e=false para o próximo load() não ser ignorado. O restante do load() fica intacto.
@Suppress("unused")
val stickerlyRemoveAdsPatch = bytecodePatch(
    name = "Remove Ads",
    description = "Removes all ads from the app. Works only on version 3.40.1.",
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

        // p1 already holds the DaroAdLoader at this point; v0 is the only local register.
        method.replaceInstruction(callIndex, "nop")
        method.addInstructions(
            callIndex,
            """
                const/4 v0, 0x1
                iput-boolean v0, p1, Ldroom/daro/loader/DaroAdLoader;->f:Z
                new-instance v0, Ldroom/daro/loader/DaroAdLoader${'$'}load${'$'}1;
                invoke-direct {v0}, Ldroom/daro/loader/DaroAdLoader${'$'}load${'$'}1;-><init>()V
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

        // Download de figurinha: o gate de anúncio acima responde, mas o callback de
        // "anúncio concluído" (z70.j0, caso 1) só marca t0.U = true. Quem inicia o download
        // é o p0 caso default, executado no onStart() — por isso o arquivo só aparecia ao
        // minimizar e voltar. Disparamos o mesmo pedido no próprio callback:
        //   d0.D(t0, null, null, new p0(t0, null, 0), 3)
        val callback = AdDownloadCallbackFingerprint.method
        val callbackIndex = callback.instructions.indexOfFirst { it.opcode == com.android.tools.smali.dexlib2.Opcode.IPUT_BOOLEAN }
        if (callbackIndex >= 0) {
            callback.addInstructions(
                callbackIndex + 1,
                """
                    iget-object p2, p0, Ldroom/daro/a/z70/j0;->b:Ldroom/daro/a/z70/t0;
                    const/4 v7, 0x0
                    new-instance v8, Ldroom/daro/a/z70/p0;
                    invoke-direct {v8, p2, v7, v7}, Ldroom/daro/a/z70/p0;-><init>(Ldroom/daro/a/z70/t0;Ldroom/daro/a/vc0/d;I)V
                    const/4 v9, 0x3
                    invoke-static {p2, v7, v7, v8, v9}, Ldroom/daro/a/vd0/d0;->D(Ldroom/daro/a/vd0/b0;Ldroom/daro/a/vc0/i;Ldroom/daro/a/vd0/c0;Ldroom/daro/a/gd0/p;I)Ldroom/daro/a/vd0/t1;
                """.trimIndent(),
            )
        }
    }
}
