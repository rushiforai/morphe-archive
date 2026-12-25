package app.morphe.patches.lightroom

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

// ============================================================================
// HIDE PREMIUM PROMOTIONS (visível ao usuário)
//
// As telas de oferta (UpsellActivity e PremiumFeaturesSheetActivity) sao
// abertas de varios pontos (vd/d, wd/b, MainActivity$c$a$a). Esvaziar os
// composables dentro delas so deixava a tela preta — porque o getAccountStatus
// forçado para Subscription faz kh.b.v() == true, e o onCreate decide
// renderizar a sheet em vez de redirecionar para o paywall.
//
// Aqui o corpo inteiro do onCreate das duas Activities e substituido por
// invoke-super + finish() + return-void, montado via API do dexlib2.
// Qualquer edicao (inserir/substituir) no corpo restaurado desloca os
// branches/payloads e o verifier rejeita a classe (VerifyError: branch
// offset of zero / target not at instruction start), entao nada do corpo
// original e mantido.
// ============================================================================

/** Substitui o corpo inteiro por super onCreate + finish + return. */
private fun MutableMethod.replaceWithFinish() {
    val impl = implementation
        ?: throw RuntimeException("Lightroom: $definingClass->$name sem implementacao")

    // getTryBlocks() expoe lista nao-modificavel; limpa a lista interna para
    // nenhum try range sobreviver ao corpo removido.
    MutableMethodImplementation::class.java
        .getDeclaredField("tryBlocks")
        .apply { isAccessible = true }
        .let { @Suppress("UNCHECKED_CAST") (it.get(impl) as MutableList<Any>).clear() }

    while (impl.instructions.isNotEmpty()) impl.removeInstruction(0)

    // onCreate(Landroid/os/Bundle;)V nao estatico: p0 e o penultimo registrador.
    val p0 = impl.registerCount - 2
    val p1 = impl.registerCount - 1

    impl.addInstruction(
        BuilderInstruction35c(
            Opcode.INVOKE_SUPER, 2, p0, p1, 0, 0, 0,
            ImmutableMethodReference(
                "Lqr/j;", "onCreate",
                listOf("Landroid/os/Bundle;"), "V",
            ),
        ),
    )
    impl.addInstruction(
        BuilderInstruction35c(
            Opcode.INVOKE_VIRTUAL, 1, p0, 0, 0, 0, 0,
            ImmutableMethodReference(
                "Landroid/app/Activity;", "finish",
                emptyList<String>(), "V",
            ),
        ),
    )
    impl.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
}

@Suppress("unused")
val lightroomHidePremiumPromotionsPatch = bytecodePatch(
    name = "Hide Premium promotions",
    description = "12.0.11 ONLY (APKMirror/Play build). patches for those.\n\nHides upsell banners and 'go premium' buttons so the app shows only your tools.",
    default = true,
) {
    dependsOn(lightroomPairipStripPatch)
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_0_11)

    execute {
        // Ambas estendem Lqr/j; (medido no stock 12.0.11).
        this.mutableClassDefBy("Lcom/adobe/lrmobile/application/upsell/paywall/UpsellActivity;")
            .methods.first { it.name == "onCreate" }
            .replaceWithFinish()

        this.mutableClassDefBy("Lcom/adobe/lrmobile/material/premiumfeaturessheet/PremiumFeaturesSheetActivity;")
            .methods.first { it.name == "onCreate" }
            .replaceWithFinish()
    }
}
