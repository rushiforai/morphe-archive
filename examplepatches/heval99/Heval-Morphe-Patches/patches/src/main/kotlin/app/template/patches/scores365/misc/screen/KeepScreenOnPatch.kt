package app.template.patches.scores365.misc.screen

import app.morphe.patcher.Fingerprint
import app.template.patches.scores365.controls.SCORES365_SCREEN_ON
import app.template.patches.scores365.controls.Scores365ControlsCategory
import app.template.patches.scores365.controls.scores365Controls
import app.template.patches.scores365.spoiler.GAME_CENTER_ACTIVITY
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt

internal val KEEP_SCREEN_ON = HevalFeature(
    id = "scores365.keep_screen_on",
    name = "Keep screen on during matches",
    description = "Stops the screen from turning off while a match page is open.",
    category = Scores365ControlsCategory.MATCH_PAGE,
    default = false,
    icon = "eye",
)

// GameCenterBaseActivity is the manifest-declared match page (no subclass in 15.0.4) and keeps its
// name; onResume()V and onPause()V are framework overrides, so name, class and descriptor are stable.
internal object GameCenterOnResumeFingerprint : Fingerprint(
    definingClass = GAME_CENTER_ACTIVITY,
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

internal object GameCenterOnPauseFingerprint : Fingerprint(
    definingClass = GAME_CENTER_ACTIVITY,
    name = "onPause",
    returnType = "V",
    parameters = listOf(),
)

// A Heval Controls feature: the patch is on by default, its switch is off (stock until the user turns
// it on). The match page sets FLAG_KEEP_SCREEN_ON on its window in onResume while the switch is on and
// clears it in onPause, so a change applies the next time the page resumes. No app code sets the flag
// on this activity itself.
@Suppress("unused")
val keepScreenOnPatch = scores365Controls.featurePatch(
    KEEP_SCREEN_ON,
    description = "Keeps the screen on while a match page is open.",
) {
    classDefBy(SCORES365_SCREEN_ON)

    // Validate both sites before the first edit.
    val onResume = GameCenterOnResumeFingerprint.method
    val onPause = GameCenterOnPauseFingerprint.method
    onResume.requireNoBranchTargetAt(0, "Keep screen on (onResume)")
    onPause.requireNoBranchTargetAt(0, "Keep screen on (onPause)")

    // p0 is the activity; /range takes it at any register index.
    onResume.addInstructionsChecked(
        0,
        "invoke-static/range {p0 .. p0}, $SCORES365_SCREEN_ON->keepScreenOn(Landroid/app/Activity;)V",
    )
    onPause.addInstructionsChecked(
        0,
        "invoke-static/range {p0 .. p0}, $SCORES365_SCREEN_ON->releaseScreen(Landroid/app/Activity;)V",
    )
}
