package app.rimixyz.patches.xrecorder

import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_XRECORDER
import app.rimixyz.patches.shared.noOpVoid
import app.rimixyz.patches.shared.verifyTarget

/**
 * Mata anúncios no XRecorder 2.5.6.1. Pontos neutralizados:
 *  - `le.c` e `le.b`: app-open ads (AdMob e AppLovin);
 *  - `qe.h` e `qe.i`: load e show do AppOpenAd da AdMob.
 *
 * A inicialização `u5.d` NÃO é cortada: teste em aparelho mostrou que o splash
 * espera essa inicialização e fica em tela branca se ela for antecipada.
 * O IProChecker entregue a `u5.d` lê `w45.b("kmgJSgyY", false)`, então o
 * Disable ads depende do Unlock Pro para calar os anúncios do SDK.
 *
 * ATENÇÃO: o app tem o evento `ProWindowExportClick_WatchAd`, indicando um fluxo
 * "assista para continuar". Se testes futuros mostrarem que o reward libera recurso,
 * será preciso preservar o callback de recompensa em vez de cortar o show.
 */
@Suppress("unused")
val disableAdsInXRecorderPatch = patch(
    name = "Disable ads",
    description = "Blocks ads that appear when opening XRecorder.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_XRECORDER)

    execute {
        verifyTarget(COMPATIBILITY_XRECORDER)

        // NÃO cortar u5.d: o splash espera a inicialização do SDK. O flag Pro
        // (Unlock Pro) já informa ao SDK que não deve veicular anúncios.
        AppOpenShowFingerprint.noOpVoid()
        AppOpenByPositionFingerprint.noOpVoid()
        AppOpenLoadFingerprint.noOpVoid()
        AppOpenDisplayFingerprint.noOpVoid()
    }
}
