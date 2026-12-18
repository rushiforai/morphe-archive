package app.morphe.patches.tinder.paywall

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ============================================================================
// Dois patches OPCIONAIS (desligados por padrão).
//
// A) FLUXO CENTRAL DE PAYWALL — LaunchPaywallFlow.
//    17.44.0: Lcom/tinder/feature/paywallflow/internal/delegates/b;->c(Lioo;Lq81;)V
//    17.46.1: âncora dinâmica (mesma do kazexor-patches): método com
//    (Context, ...) que lê FailureContext.UNKNOWN e chama getVALUE_PAYWALL_DETAILS.
//    CUSTO: também bloqueia telas de upgrade que você abra por conta própria.
//
// B) "ASSISTA UM ANÚNCIO PARA CONTINUAR" (ads bouncer + modal de rewind).
//    Classes achadas pelo <clinit> (strings dos KProperty getters, estáveis entre
//    builds): LaunchRewardedVideo$Source (bouncer) e RewardedVideoModalType (rewind).
//    Fechamos via onViewCreated próprio quando existe; senão via onCreateView.
//    LIMITE: só esconde a folha. O limite de curtidas/rewinds é decidido pelo servidor.
// ============================================================================

private object LaunchPaywallFlowInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/feature/paywallflow/internal/delegates/b;",
    name = "c",
    returnType = "V",
    parameters = listOf("Lioo;", "Lq81;"),
)

private object BouncerRewardedVideoOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/feature/adsbouncerpaywall/internal/presentation/BouncerRewardedVideoBottomSheetFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private object RewindRewardedVideoOnCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/rewardedvideomodal/internal/ui/RewardedVideoBottomSheetFragment;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val tinderDisablePaywallFlowPatch = bytecodePatch(
    name = "Tinder Disable Paywall Flow",
    description = "Short-circuits Tinder's central paywall launcher so no paywall screen opens. " +
        "Also blocks upgrade screens you open yourself.",
    default = false,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)

    execute {
        fun methodRef(insn: Instruction) =
            (insn as? ReferenceInstruction)?.reference as? MethodReference
        fun fieldRef(insn: Instruction) =
            (insn as? ReferenceInstruction)?.reference as? FieldReference

        // Âncora dinâmica 17.46.1: (Context, ...) + FailureContext.UNKNOWN + getVALUE_PAYWALL_DETAILS
        val failureContextType = "Lcom/tinder/purchasemodel/model/FailureContext;"
        val dynamicHits = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            cls.methods.forEach { m ->
                val impl = m.implementation ?: return@forEach
                if (m.parameterTypes.size != 2 || m.parameterTypes[0].toString() != "Landroid/content/Context;") return@forEach
                val hasUnknown = impl.instructions.any { insn ->
                    fieldRef(insn)?.let { it.definingClass == failureContextType && it.name == "UNKNOWN" } == true
                }
                val hasPaywallDetails = impl.instructions.any { insn ->
                    methodRef(insn)?.name == "getVALUE_PAYWALL_DETAILS"
                }
                if (hasUnknown && hasPaywallDetails) dynamicHits += cls.type to m.name
            }
        }

        if (dynamicHits.size == 1) {
            val (clsType, methodName) = dynamicHits.single()
            val launchMethod = mutableClassDefBy(clsType).methods.single { it.name == methodName }
            when {
                launchMethod.returnType == "V" ->
                    launchMethod.addInstructions(0, "return-void")
                launchMethod.returnType.startsWith("L") || launchMethod.returnType.startsWith("[") -> {
                    val impl = launchMethod.implementation
                        ?: throw PatchException("Tinder Disable Paywall Flow: $clsType->$methodName sem implementação")
                    val paramWords = launchMethod.parameterTypes.sumOf { p ->
                        if (p.toString() == "J" || p.toString() == "D") 2 else 1
                    }
                    val thisSlot = if (AccessFlags.STATIC.isSet(launchMethod.accessFlags)) 0 else 1
                    if (impl.registerCount - (thisSlot + paramWords) < 1) {
                        throw PatchException("Tinder Disable Paywall Flow: $clsType->$methodName sem registrador local para return-null")
                    }
                    launchMethod.addInstructions(
                        0,
                        """
                            const/4 v0, 0x0
                            return-object v0
                        """,
                    )
                }
                else -> throw PatchException(
                    "Tinder Disable Paywall Flow: retorno inesperado '${launchMethod.returnType}' em $clsType->$methodName"
                )
            }
        } else {
            // Fallback 17.44.0 (fingerprint legada)
            val legacy = LaunchPaywallFlowInvokeFingerprint.methodOrNull
                ?: throw PatchException(
                    "Tinder Disable Paywall Flow: launcher não encontrado " +
                        "(dinâmico=${dynamicHits.size}, legado ausente)"
                )
            legacy.addInstructions(0, "return-void")
        }
    }
}

@Suppress("unused")
val tinderDisableBouncerRewardedVideoPatch = bytecodePatch(
    name = "Tinder Disable Watch-an-Ad Sheet",
    description = "Hides the \"watch an ad\" bottom sheets shown when you are out of likes or rewinds.",
    default = false,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)

    execute {
        fun resolveDismissOwner(startType: String): String {
            var cursor: String? = startType
            while (cursor != null && cursor != "Ljava/lang/Object;") {
                val def = classDefByOrNull(cursor) ?: break
                if (def.methods.any {
                        it.name == "dismissAllowingStateLoss" && it.parameterTypes.isEmpty() && it.returnType == "V"
                    }
                ) return def.type
                cursor = def.superclass
            }
            throw PatchException("Tinder Disable Watch-an-Ad: dismissAllowingStateLoss não achado na hierarquia de $startType")
        }

        fun findByClinitString(needle: String): String? {
            var found: String? = null
            classDefForEach { cls ->
                if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
                val hit = cls.methods.any { m ->
                    m.name == "<clinit>" && m.implementation?.instructions?.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == needle
                    } == true
                }
                if (hit) found = cls.type
            }
            return found
        }

        fun dismissSheet(clsType: String) {
            val dismissOwner = resolveDismissOwner(clsType)
            val cls = mutableClassDefBy(clsType)
            val onViewCreated = cls.methods.firstOrNull {
                it.name == "onViewCreated" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                    it.implementation != null
            }
            if (onViewCreated != null) {
                onViewCreated.addInstructions(
                    0,
                    """
                        invoke-virtual {p0}, $dismissOwner->dismissAllowingStateLoss()V
                        return-void
                    """,
                )
                return
            }
            val onCreateView = cls.methods.firstOrNull {
                it.name == "onCreateView" && it.returnType == "Landroid/view/View;" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(
                        "Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;",
                    ) && it.implementation != null
            } ?: throw PatchException(
                "Tinder Disable Watch-an-Ad: $clsType sem onViewCreated/onCreateView próprio"
            )
            onCreateView.addInstructions(
                0,
                """
                    invoke-virtual {p0}, $dismissOwner->dismissAllowingStateLoss()V
                    const/4 p1, 0x0
                    return-object p1
                """,
            )
        }

        // Bouncer (ads): âncora <clinit> ou fingerprint legada
        val bouncerType = findByClinitString(
            "getSource()Lcom/tinder/adsbouncerpaywall/domain/LaunchRewardedVideo\$Source;"
        )
        if (bouncerType != null) {
            dismissSheet(bouncerType)
        } else {
            val legacy = BouncerRewardedVideoOnViewCreatedFingerprint.methodOrNull
                ?: throw PatchException("Tinder Disable Watch-an-Ad: folha do bouncer não encontrada")
            legacy.addInstructions(
                0,
                """
                    invoke-virtual {p0}, Landroidx/fragment/app/i;->dismissAllowingStateLoss()V
                    return-void
                """,
            )
        }

        // Rewind modal: âncora <clinit> ou fingerprint legada
        val rewindType = findByClinitString(
            "getModalType()Lcom/tinder/rewardedvideomodal/model/RewardedVideoModalType;"
        )
        if (rewindType != null) {
            dismissSheet(rewindType)
        } else {
            val legacy = RewindRewardedVideoOnCreateViewFingerprint.methodOrNull
                ?: throw PatchException("Tinder Disable Watch-an-Ad: folha de rewind não encontrada")
            legacy.addInstructions(
                0,
                """
                    invoke-virtual {p0}, Landroidx/fragment/app/i;->dismissAllowingStateLoss()V
                    const/4 p1, 0x0
                    return-object p1
                """,
            )
        }
    }
}

/*
 * OBSERVAÇÕES:
 *
 * 1. Com o Tinder Unlimited Rewind ligado o modal de rewind nem chega a abrir;
 *    o ajuste vale para quem usa esta opção sem ele.
 *
 * 2. LIKES YOU + PAYWALL FLOW
 *    O Kirby documenta um crash: com o paywall suprimido, tocar num rosto do
 *    teaser "Likes You" (Gold) quebra o app. O TinderRemoveUpsellsPatch já
 *    impede o teaser de abrir, então deixe-o ligado se usar o patch A.
 */