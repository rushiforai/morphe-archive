package app.morphe.patches.lightroom

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

// ============================================================================
// HIDE PREMIUM PROMOTIONS (visivel ao usuario) — Lightroom 12.1.02
//
// Mesmo desenho da 12.0.11: o corpo inteiro do onCreate das telas de oferta
// e substituido por invoke-super + finish() + return-void via API do
// dexlib2 (nada do corpo original e mantido, para nao invalidar branches).
// Na 12.1.02 as duas Activities estendem Lkue;.
// ============================================================================

/** Substitui o corpo inteiro por super onCreate + finish + return. */
private fun MutableMethod.replaceWithFinish1202() {
    val impl = implementation
        ?: throw RuntimeException("Lightroom 12.1.02: $definingClass->$name sem implementacao")

    MutableMethodImplementation::class.java
        .getDeclaredField("tryBlocks")
        .apply { isAccessible = true }
        .let { @Suppress("UNCHECKED_CAST") (it.get(impl) as MutableList<Any>).clear() }

    while (impl.instructions.isNotEmpty()) impl.removeInstruction(0)

    val p0 = impl.registerCount - 2
    val p1 = impl.registerCount - 1

    // 12.1.02: onCreate tem registerCount alto (p0 pode passar de v15), o
    // que o formato 35c (nibble) rejeita — usar invoke/range (3rc).
    impl.addInstruction(
        BuilderInstruction3rc(
            Opcode.INVOKE_SUPER_RANGE, p0, 2,
            ImmutableMethodReference(
                "Lkue;", "onCreate",
                listOf("Landroid/os/Bundle;"), "V",
            ),
        ),
    )
    impl.addInstruction(
        BuilderInstruction3rc(
            Opcode.INVOKE_VIRTUAL_RANGE, p0, 1,
            ImmutableMethodReference(
                "Landroid/app/Activity;", "finish",
                emptyList<String>(), "V",
            ),
        ),
    )
    impl.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
}

@Suppress("unused")
val lightroomHidePremiumPromotionsPatch1202 = bytecodePatch(
    name = "Hide Premium promotions (Samsung Store 12.1.03)",
    description = "Samsung Galaxy Store build ONLY (12.1.03). Hides upsell banners and 'go premium' buttons so the app shows only your tools.\n\nTIP: log in with your Adobe account in the app for the premium features to show.",
    default = true,
) {
    dependsOn(lightroom1202PairipStripPatch)
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_1_02_SAMSUNG)

    execute {
        this.mutableClassDefBy("Lcom/adobe/lrmobile/application/upsell/paywall/UpsellActivity;")
            .methods.first { it.name == "onCreate" }
            .replaceWithFinish1202()

        this.mutableClassDefBy("Lcom/adobe/lrmobile/material/premiumfeaturessheet/PremiumFeaturesSheetActivity;")
            .methods.first { it.name == "onCreate" }
            .replaceWithFinish1202()
    }
}
