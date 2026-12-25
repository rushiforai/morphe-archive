package app.morphe.patches.eraser

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ============================================================================
// Background Eraser (36.0.0) não tem Premium nem compras dentro do app: todos os recursos
// (borracha, mágica, auto, recorte, suavizar) já são liberados. Só existem anúncios AdMob:
//
//  1. Banner: PLsAdaptiveBannerLayout.b(Activity, unitId) registra o listener de layout e
//     .c(Activity, unitId) cria o AdView e chama loadAd. Os métodos de ciclo de vida
//     (a/d/e = destroy/pause/resume) já checam null no AdView, então basta neutralizar b e c.
//     Eles viram "esconde a view (GONE) e retorna", sem deixar faixa em branco.
//
//  2. Intersticial (ao salvar/compartilhar): SaveActivity.E() lê o anúncio carregado
//     (o3.z.a) e faz "if-eqz -> segue sem anúncio". Forçamos esse registrador a null logo
//     antes do if, então o app cai no ramo "sem anúncio" e continua a ação normalmente.
//     Também desligamos o carregamento do intersticial (método do gerenciador que usa o ad
//     unit "ca-app-pub-...") para não gastar dados à toa.
// ============================================================================

@Suppress("unused")
val eraserRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banner ads and the full-screen ads shown when saving or sharing.",
    default = true,
) {
    compatibleWith(ERASER_COMPATIBILITY)

    execute {
        // --- 1. Banner -------------------------------------------------------------------
        val bannerClass = BannerLayoutOnMeasureFingerprint.classDef
        val bannerMethods = bannerClass.methods.filter { method ->
            method.name != "<init>" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[1].toString() == "Ljava/lang/String;"
        }
        if (bannerMethods.size != 2) {
            throw PatchException(
                "Eraser: esperava 2 métodos (Activity, String) em ${bannerClass.type}, " +
                    "achei ${bannerMethods.size}. Versão do app diferente de 36.0.0?",
            )
        }
        bannerMethods.forEach { method ->
            // p1 (a Activity) não é mais usado depois do return, então serve de temporário.
            method.addInstructions(
                0,
                """
                    const/16 p1, 0x8
                    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V
                    return-void
                """,
            )
        }

        // --- 2. Intersticial -------------------------------------------------------------
        val show = InterstitialShowFingerprint.method
        val ifIndex = show.instructions.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        if (ifIndex < 1) throw PatchException("Eraser: if-eqz do intersticial não encontrado.")

        val load = show.instructions[ifIndex - 1]
        val adField = load.getReference<FieldReference>()
        if (load.opcode != Opcode.IGET_OBJECT || adField == null) {
            throw PatchException("Eraser: esperava iget-object do anúncio antes do if-eqz.")
        }
        val adRegister = (show.instructions[ifIndex] as OneRegisterInstruction).registerA

        // Anúncio "carregado" = null -> ramo "int_ad_m_show_null": segue sem anúncio.
        show.addInstructions(ifIndex, "const/4 v$adRegister, 0x0")

        // Carregamento do intersticial: método sem parâmetros do mesmo gerenciador que contém
        // um ad unit id. Se não achar, o patch continua valendo (o anúncio já nunca é mostrado).
        val manager = mutableClassDefBy(classDefBy(adField.definingClass))
        val loader = manager.methods.firstOrNull { method ->
            method.name != "<init>" &&
                method.name != "<clinit>" &&
                method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.instructions.any { instruction ->
                    instruction.getReference<StringReference>()?.string?.startsWith("ca-app-pub-") == true
                }
        }
        if (loader != null) {
            loader.addInstructions(0, "return-void")
        } else {
            println("Eraser Remove ads: método de carregamento do intersticial não encontrado; ignorado.")
        }
    }
}
