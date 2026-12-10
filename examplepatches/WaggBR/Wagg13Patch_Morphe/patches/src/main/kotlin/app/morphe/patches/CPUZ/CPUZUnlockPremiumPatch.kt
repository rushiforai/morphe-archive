package app.morphe.patches.cpuz

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

// ============================================================================
// VERSÃO SUPORTADA: 1.60 (versionCode 60), NÃO TESTADO em aparelho.
//
// O CPU-Z só vende uma coisa: o produto "remove_ads" (Google Play Billing).
// MainActivity.O (boolean) = "compra do remove_ads confirmada". É escrito uma única vez, pelo
// callback do billing quando a lista de compras traz "remove_ads", e lido em:
//   - d00.b   -> pula a exibição do anúncio intersticial
//   - c00.run -> esconde o botão "Remove Ads"
//   - menu    -> esconde o item de compra (visível só se produto disponível && !O)
//   - u()     -> deixa de consultar as compras no Play
// Então basta nascer com O = true. O anúncio em si (AdMob) é desligado no patch "Remove ads".
//
// Inserção no fim do construtor (índice do return-void): o construtor é linha reta, sem
// desvios, com .locals 4, então v0 está livre ali.
// ============================================================================

internal const val CPUZ_MAIN_ACTIVITY = "Lcom/cpuid/cpu_z/MainActivity;"

private object MainActivityInitFingerprint : Fingerprint(
    definingClass = CPUZ_MAIN_ACTIVITY,
    name = "<init>",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val cpuzUnlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Marks the \"Remove Ads\" purchase as owned: hides the purchase button/menu and the full-screen ad.",
    default = true,
) {
    compatibleWith(CPUZCompatibility.CPUZ)

    execute {
        val method = MainActivityInitFingerprint.method
        val last = method.implementation!!.instructions.size - 1
        if (method.getInstruction(last).opcode != Opcode.RETURN_VOID) {
            throw PatchException("CPU-Z: MainActivity.<init> does not end with return-void (unsupported version)")
        }

        method.addInstructions(
            last,
            """
                const/4 v0, 0x1
                iput-boolean v0, p0, $CPUZ_MAIN_ACTIVITY->O:Z
            """,
        )
    }
}
