package app.template.patches.fotmob.misc.screen

import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobActivityHooksPatch
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

internal const val KEEP_SCREEN_ON = "Lapp/template/extension/fotmob/KeepScreenOn;"
internal const val MATCH_ACTIVITY = "Lcom/fotmob/android/feature/match/ui/MatchActivity;"

internal val KEEP_SCREEN_ON_FEATURE = HevalFeature(
    id = "fotmob.keep_screen_on_match",
    name = "Keep screen on in matches",
    description = "Keeps the screen on while a match page is open.",
    category = FotMobControlsCategory.MATCH_PAGE,
    default = false,
)

// A Patch settings feature (2026-12-01, 243), extension-only: the activity hooks (registered from
// FotMobApp.onCreate by fotMobActivityHooksPatch) call KeepScreenOn.onResumed, which adds the window's
// FLAG_KEEP_SCREEN_ON on the match page while the switch is on and clears it (where it set it) when off.
// MatchActivity is a manifest-named activity, so its name is stable; the patch asserts it exists, so a
// rename fails here instead of leaving a switch that does nothing.
@Suppress("unused")
val keepScreenOnPatch = fotMobControls.featurePatch(
    KEEP_SCREEN_ON_FEATURE,
    default = false,
    dependencies = setOf(fotMobActivityHooksPatch),
) {
    // Loud failure when extensions/fotmob.mpe lacks the class or FotMob no longer has the activity.
    classDefBy(KEEP_SCREEN_ON)
    classDefBy(MATCH_ACTIVITY)
}
