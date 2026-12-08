package app.rimixyz.patches.easyvoicerecorder

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_EASY_VOICE_RECORDER
import app.rimixyz.patches.shared.verifyTarget

/**
 * Libera o estado Pro do Easy Voice Recorder 3.1.0 forçando o getter
 * master `Lek3;->d()Z` para true.
 *
 * Arquitetura do gate (confirmada por análise estática):
 * - `Lek3;` implementa `Leu;` e é instanciada só em
 *   `FreeGoogleApplication.onCreate`.
 * - `d()` = `AtomicBoolean(pw.b).get() || d.m() || e.m()` (SKUs
 *   `pro_version`/`play_pass`); `m()` de `Lvxa;` compara o expiry em
 *   SharedPreferences (now + ~30 dias, gravado por `Lnq3;->a` após a
 *   verificação RSA do recibo via `Lzq7;`).
 * - a() CloudUploads, b() Themes, c() Transcriptions e e() RemoveAds são
 *   todos `d() || ...`, então um único ponto abre Pro, uploads em nuvem,
 *   temas coloridos, transcrições completas e remove-ads.
 * - Consumidores confirmados: `Lui9;` monta `UpgradeToProPitchUiState`
 *   via `Lcf7;->l(ek3, 1, ...)` e `Lh35;->e()` devolve
 *   `TapShowsIapStore(areProFeaturesUnlocked = ek3.d())`.
 *
 * Não há fabricação de compra, token ou recibo; a verificação de recibo
 * (`Lzq7;`) só roda na escrita do cache e o fluxo real de compra (Play
 * Billing) permanece intacto.
 *
 * Sem PairIP nesta build.
 * Evidência: EasyVoiceRecorder-20261206-/reports/.
 * Testado em aparelho real: o download do modelo de transcrição não funciona.
 */
@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks all Pro features locally. Note: downloading the transcription model does not work.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EASY_VOICE_RECORDER)

    execute {
        verifyTarget(COMPATIBILITY_EASY_VOICE_RECORDER)

        ProMasterFingerprint.method.returnEarly(true)
    }
}
