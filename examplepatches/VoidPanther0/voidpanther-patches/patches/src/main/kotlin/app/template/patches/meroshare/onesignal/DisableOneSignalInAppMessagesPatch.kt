package app.template.patches.meroshare.onesignal

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableOneSignalInAppMessagesPatch = patch(
    name = "Disable OneSignal in-app messages",
    description = "Disables local OneSignal in-app message prompt display.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        ShowMultiplePromptsFingerprint.method.returnEarly()
    }
}
