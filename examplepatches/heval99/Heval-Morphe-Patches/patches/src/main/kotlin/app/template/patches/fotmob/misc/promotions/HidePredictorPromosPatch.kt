package app.template.patches.fotmob.misc.promotions

import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.controls.hevalNullConfigObject
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

internal val HIDE_PREDICTOR_PROMOS = HevalFeature(
    id = "fotmob.hide_predictor_promos",
    calm = true,
    name = "Hide Predictor promos",
    description = "Hides the Predictor game link on match polls.",
    category = FotMobControlsCategory.POPUPS,
)

// A Patch settings feature (2026-12-14, 245): on by default, like the other promo switches. The match
// page reads the "predictor_onboarding" Remote Config object to decide whether the poll card offers the
// Predictor game ("click_play_predict"); while the switch is on, the cast result is null before the
// stock null check, which is the app's own "no onboarding config" path (the card is built without the
// link, as for a league the Predictor does not cover). Off, the stock value flows through. The weekly
// Predictor reminder only runs for users who joined the game, so it is left alone.
@Suppress("unused")
val hidePredictorPromosPatch = fotMobControls.featurePatch(HIDE_PREDICTOR_PROMOS) {
    val reader = PredictorOnboardingCardFingerprint.method
    if (reader.implementation == null) throw PatchException("FotMob Predictor onboarding reader has no implementation")
    reader.hevalNullConfigObject(HIDE_PREDICTOR_PROMOS.id, PREDICTOR_ONBOARDING)
}
