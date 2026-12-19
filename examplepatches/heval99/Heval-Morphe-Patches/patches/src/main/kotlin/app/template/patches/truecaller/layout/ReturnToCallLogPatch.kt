package app.template.patches.truecaller.layout

import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import app.template.patches.truecaller.shared.overrideReadFeatureToggles

private const val FEATURE = "truecaller.return_to_call_log"

// A Heval Controls feature (GitHub issue #232), off until the user turns it on. Since 26.48.x a server
// experiment opens the contact details page after every call placed from Truecaller (saved and unsaved
// numbers): the end-of-call paths ask one decision method, which starts the main screen on the Calls tab
// with the details page on top (DetailsViewSource.AfterInAppOutgoingCall). That check runs before the
// after-call screen rules, so the after-call patches cannot reach it. While the feature is on, both
// experiment toggles read false and the stock end-of-call path runs, which never shows the after-call
// screen for calls placed from the app. The toggles are read at the end of each call, so no restart.
@Suppress("unused")
val returnToCallLogPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = FEATURE,
        name = "Return to call log after calls",
        description = "Stops the contact page from opening after calls you make in Truecaller.",
        category = TruecallerControlsCategory.CALL_LOG,
        default = false,
    ),
    default = true,
) {
    overrideReadFeatureToggles(listOf("showDVPostInAppCall_53449", "showDVPostPSTNCallFromACS_56352"), false, FEATURE)
}
