package app.rimixyz.patches.daylio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_DAYLIO
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x

/**
 * Concede o estado premium local consultado pelo Daylio 1.72.0.
 *
 * Atualização do patch "Enable Premium" do repo epxec/android-patches
 * (versão antiga: classes f0/k0, wrapper ri.c). Na 1.72.0 o R8 remapeou
 * os nomes (ver Fingerprints.kt), mas a arquitetura é a mesma: um getter
 * único lê a preferência E (IS_PRO_VERSION_PURCHASED) do wrapper
 * Lq48;, e há um par getter/setter para o flag e1 (IS_PREMIUM_EXPIRED).
 *
 * Pontos ajustados:
 * 1. Lpv6;->x()Z (árbitro premium): persiste E=true via
 *    Lq48;->i(Lp48;Ljava/lang/Object;)V e retorna true. A persistência
 *    cobre os leitores diretos de E espalhados pelo app. O método tem
 *    apenas 1 registrador (v0 = this): o corpo é substituído com
 *    registerCount=2 (v0 = campo E, v1 = Boolean.TRUE; ver replaceBody).
 *    Prefixar com addInstructions não serviria: o método tem só v0 e
 *    findFreeRegister(0) devolve o próprio v0 — os dois sgets colidiriam
 *    e o invoke receberia (TRUE, TRUE) em vez de (E, TRUE).
 * 2. Ldw6;->m()Z: cópia estática do mesmo getter E; retorna true sem
 *    persistir (a persistência vem do ponto 1).
 * 3. Lpv6;->C(Lv44;)V ("onPremiumLost"): no-op, impedindo a revogação
 *    local de E quando a validação de billing falha/expira.
 * 4. Lw17;->A()Z (getter de e1): retorna false, suprimindo o diálogo de
 *    premium expirado mesmo com e1=true persistido.
 * 5. Lsz1;->f()V (handler "p_be_premium_expired"): no-op, para e1 não
 *    ser escrito como true por este caminho.
 *
 * Não há fabricação de compra, token ou recibo; o fluxo real de compra
 * (Play Billing) permanece intacto. Os writers de e1 em Ldw6;->o/p
 * (restore expirado/revogado) não são tocados: com o getter (ponto 4)
 * forçado, o flag persistido não tem efeito visível.
 *
 * Sem PairIP nesta build (0 tipos pairip, sem libpairipcore.so).
 * Evidência: análise estática dos âncoras e refs dos 4 métodos sobre o
 * base.apk exato 1.72.0 (Daylio-20261206-145750/analysis/).
 * Não testado em aparelho real ainda: nasce na branch dev.
 */
@Suppress("unused")
val unlockPremiumInDaylioPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all premium features in Daylio by forcing the local premium state the app checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DAYLIO)

    execute {
        verifyTarget(COMPATIBILITY_DAYLIO)

        // 1. Árbitro premium: persiste E=true e retorna true.
        // O corpo é substituído (não só prefixado) porque o método original
        // tem registerCount=1 e a escrita precisa de 2 registradores vivos;
        // addInstructions não expande o registerCount nesta versão do
        // patcher. Com registerCount=2: v0 = local (campo E), v1 = this
        // (não usado — o corpo original só faz chamadas estáticas), que o
        // sget do Boolean.TRUE sobrescreve antes do invoke.
        PremiumStatusFingerprint.method.replaceBody(
            registerCount = 2,
            smali = """
                sget-object v0, Lq48;->E:Lp48;
                sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-static {v0, v1}, Lq48;->i(Lp48;Ljava/lang/Object;)V
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 2. Getter estático equivalente em Ldw6;.
        PremiumStatusStaticFingerprint.method.returnEarly(true)

        // 3. Handler de perda de premium: nunca revoga a flag local.
        PreventPremiumRevokeFingerprint.method.returnEarly()

        // 4. Getter de expirado: o diálogo de expiração nunca aparece.
        PremiumExpiredGetterFingerprint.method.returnEarly(false)

        // 5. Handler de expiração: e1 nunca é escrito como true por aqui.
        PremiumExpiredSetterFingerprint.method.returnEarly()
    }
}

/**
 * Substitui o corpo inteiro do método por [smali] com [registerCount]
 * explícito (mesmo padrão de `replaceBody` em pocolauncher).
 * O NOP temporário só existe para o ImmutableMethod nascer com
 * implementação; é removido depois que o smali é inserido.
 */
private fun MutableMethod.replaceBody(registerCount: Int, smali: String) {
    val clazz = mutableClassDefBy(definingClass)
    val replacement = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.NOP)),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)
    replacement.removeInstruction(replacement.instructions.lastIndex)
    check(clazz.methods.remove(this)) {
        "Daylio: falha ao substituir corpo de $definingClass->$name"
    }
    clazz.methods.add(replacement)
}
