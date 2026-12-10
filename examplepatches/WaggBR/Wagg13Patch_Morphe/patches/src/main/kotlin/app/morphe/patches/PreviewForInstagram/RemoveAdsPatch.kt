package app.morphe.patches.previewforinstagram

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Os únicos anúncios de terceiros do app são banners AppLovin MAX (MaxAdView), no layout do
// feed. O data binding do app faz, nesta ordem: setVisibility(...) -> setListener(...) ->
// startAutoRefresh() -> loadAd().
//
// Em vez de mexer em código ofuscado, o patch neutraliza a própria view da biblioteca:
//  - loadAd(): esconde o banner (GONE, sem deixar espaço em branco) e não carrega nada;
//  - startAutoRefresh(): não faz nada.
// Como loadAd() é chamado depois de qualquer setVisibility() do app, o banner fica sempre
// escondido. Interstitial / app open / rewarded não são usados pelo código do app.
//
// Além do AppLovin, o feed mostra banners de divulgação próprios (tipos INPREVIEW e FLTR). O
// app esconde todos quando a preferência interna "disable_ads" é verdadeira, e é isso que o
// menu de desenvolvedor dele liga; o patch força esse getter para true.
// ============================================================================

@Suppress("unused")
val previewRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banner ads shown in the app.",
    default = true,
) {
    compatibleWith(PREVIEW_COMPATIBILITY)

    execute {
        val loadAd = MaxAdViewLoadAdFingerprint.method

        // Precisamos de 1 registrador local (v0) para o valor de visibilidade. Se a versão da
        // biblioteca mudar e não sobrar nenhum, melhor falhar do que gerar bytecode inválido.
        val locals = loadAd.implementation!!.registerCount - (loadAd.parameters.size + 1)
        if (locals < 1) {
            throw PatchException("Preview: MaxAdView.loadAd() sem registrador livre (locals=$locals).")
        }

        loadAd.addInstructions(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                return-void
            """,
        )

        MaxAdViewStartAutoRefreshFingerprint.method.addInstructions(0, "return-void")

        // Preferência interna "disable_ads": esconde os slots de anúncio e de divulgação do feed.
        DisableAdsFlagFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
