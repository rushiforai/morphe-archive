package app.template.patches.flashscore.misc.screen

import app.morphe.patcher.Fingerprint
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt

internal const val FLASHSCORE_SCREEN_ON = "Lapp/template/extension/flashscore/ScreenOn;"

/**
 * The app's main activity: match lists, match pages and news all run inside it (26.12.1 declares no
 * other match or news activity; settings, sign-in and web pages are separate activities).
 */
private const val EVENT_LIST_ACTIVITY = "Leu/livesport/LiveSport_cz/EventListActivity;"

internal val KEEP_SCREEN_ON = HevalFeature(
    id = "flashscore.keep_screen_on",
    name = "Keep screen on",
    description = "Keeps the screen on while the app is open.",
    category = FlashscoreControlsCategory.BEHAVIOUR,
    default = false,
    icon = "eye",
)

// EventListActivity is manifest-declared and keeps its name; onResume()V and onPause()V are
// framework overrides, so name, class and descriptor are all stable.
internal object EventListActivityOnResumeFingerprint : Fingerprint(
    definingClass = EVENT_LIST_ACTIVITY,
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

internal object EventListActivityOnPauseFingerprint : Fingerprint(
    definingClass = EVENT_LIST_ACTIVITY,
    name = "onPause",
    returnType = "V",
    parameters = listOf(),
)

// A Patch settings feature, off by default: the main activity sets FLAG_KEEP_SCREEN_ON on its window
// in onResume while the switch is on and clears it in onPause, so a change applies the next time the
// app comes to the front. No app code sets the flag itself.
@Suppress("unused")
val keepScreenOnPatch = flashscoreControls.featurePatch(KEEP_SCREEN_ON, default = false) {
    classDefBy(FLASHSCORE_SCREEN_ON)

    // Validate both sites before the first edit.
    val onResume = EventListActivityOnResumeFingerprint.method
    val onPause = EventListActivityOnPauseFingerprint.method
    onResume.requireNoBranchTargetAt(0, "Keep screen on (onResume)")
    onPause.requireNoBranchTargetAt(0, "Keep screen on (onPause)")

    // p0 is the activity; /range takes it at any register index.
    onResume.addInstructionsChecked(
        0,
        "invoke-static/range {p0 .. p0}, $FLASHSCORE_SCREEN_ON->keepScreenOn(Landroid/app/Activity;)V",
    )
    onPause.addInstructionsChecked(
        0,
        "invoke-static/range {p0 .. p0}, $FLASHSCORE_SCREEN_ON->releaseScreen(Landroid/app/Activity;)V",
    )
}
