package app.rimixyz.patches.cleanx

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_CLEANX
import app.rimixyz.patches.shared.verifyTarget

/**
 * Esconde o banner de upsell do trial gratuito do CleanX 1.0.10.
 *
 * São dois componentes puramente visuais e incondicionais (confirmados por
 * descompilação REA/jadx — nenhum dos dois consulta o entitlement Adapty nem
 * bloqueia recurso):
 * - o badge "Teste grátis" no topo da home (`Lr32;->T`, texto
 *   `clean_free_trial_badge_label`);
 * - o card "pro" de Ajustes com a lista de features e o CTA
 *   `settings_get_trial` (`Lxn7;->j`).
 *
 * O patch retorna cedo no início dos dois composables, então nada deles é
 * composto. Telas de paywall continuam existindo no app (os gates é que não
 * disparam com o Unlock premium aplicado); este patch é apenas cosmético.
 */
@Suppress("unused")
val hideTrialBannerInCleanXPatch = patch(
    name = "Hide trial banner",
    description = "Hides the free-trial upsell pill on the home screen and the pro card in Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLEANX)

    execute {
        verifyTarget(COMPATIBILITY_CLEANX)

        TrialBadgeFingerprint.method.addInstructions(0, "return-void")
        SettingsProCardFingerprint.method.addInstructions(0, "return-void")
    }
}
