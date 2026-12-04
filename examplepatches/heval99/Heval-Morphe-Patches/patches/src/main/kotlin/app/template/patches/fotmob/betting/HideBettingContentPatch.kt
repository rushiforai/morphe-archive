package app.template.patches.fotmob.betting

import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.remoteconfig.remoteConfigOverridesPatch
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch

internal val HIDE_BETTING_CONTENT = HevalFeature(
    id = "fotmob.hide_betting_content",
    calm = true,
    name = "Hide betting content",
    description = "Hides odds the same way as turning odds off in FotMob's settings, and hides the betting insight on match pages.",
    category = FotMobControlsCategory.BETTING,
)

// A Patch settings feature (2026-11-03): off, the odds gate runs its stock code. Off in Manager by
// default, as before; on in Patch settings once the patch is selected.
// Scope (2026-11-22 audit): only the odds gate is forced, the one FotMob's own "no odds" setting uses
// (242: wl9.b, consulted by the match odds, odds tab, odds promo and betting offers paths). The other
// odds readers (242: wl9.c/d/f/g/k and the tk9/mj9 config readers) are not gated, as with the stock
// setting, so the description promises only what the setting does.
@Suppress("unused")
val hideBettingContentPatch = fotMobControls.featurePatch(
    HIDE_BETTING_CONTENT,
    default = false,
    dependencies = setOf(remoteConfigOverridesPatch),
) {
    // 2026-11-29: the match page betting insight reads the Remote Config boolean
    // "betting_insight_enabled" (242: i48.invokeSuspend answers BettingInsightState.NotApplicable when
    // it is false, e48 only shows insights while one of its flags is true). While this switch is on the
    // shared Remote Config hook (RemoteConfigRules) answers false for that key.
    // The odds gate answers Boolean.FALSE straight away, the result it gives when the user turned
    // odds off. A plain value is a finished suspend result, so callers go on without suspending.
    // The odds format setting is left alone: it also feeds the account settings sync, and forcing
    // it would push "No odds" to the user's server-side settings.
    val gate = OddsGateFingerprint.method
    if (gate.implementation == null) {
        throw PatchException("FotMob odds gate has no implementation")
    }
    gate.addHevalGate(HIDE_BETTING_CONTENT.id) { v ->
        """
            sget-object $v, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            return-object $v
        """
    }
}
