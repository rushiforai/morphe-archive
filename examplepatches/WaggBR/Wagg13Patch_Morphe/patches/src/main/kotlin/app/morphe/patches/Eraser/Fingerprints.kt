package app.morphe.patches.eraser

import app.morphe.patcher.Fingerprint

// ---------------------------------------------------------------------------------------------
// Banner
//
// Todas as telas usam a view PLsAdaptiveBannerLayout (36.0.0: com.handycloset.android.plslibrary).
// Ela é referenciada pelos layouts XML, então o nome da classe não é ofuscado; os métodos sim
// (b/c). onMeasure é um override do framework, nunca é renomeado: serve de âncora para chegar
// na classe.
// ---------------------------------------------------------------------------------------------
internal object BannerLayoutOnMeasureFingerprint : Fingerprint(
    definingClass = "Lcom/handycloset/android/plslibrary/PLsAdaptiveBannerLayout;",
    name = "onMeasure",
    returnType = "V",
    parameters = listOf("I", "I"),
)

// ---------------------------------------------------------------------------------------------
// Intersticial
//
// Ao salvar/compartilhar, SaveActivity chama um método sem parâmetros (36.0.0: SaveActivity.E)
// que lê o anúncio carregado (campo do gerenciador o3.z) e, se for null, segue direto para a
// ação (log "int_ad_m_show_null"); se não for null, mostra o anúncio. As duas strings de log
// de analytics são a âncora estável.
// ---------------------------------------------------------------------------------------------
internal object InterstitialShowFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("int_ad_m_show_try", "int_ad_m_show_null"),
)
