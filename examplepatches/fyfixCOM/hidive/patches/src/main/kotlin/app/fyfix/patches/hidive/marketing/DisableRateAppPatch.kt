package app.fyfix.patches.hidive.marketing

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.RateAppFingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * react-native-rate shows the Google Play in-app review flow from this
 * method. The prompt that leads to it is drawn by the app's JavaScript, so
 * stubbing the method stops the Play dialog from opening but leaves the
 * prompt itself on screen. That is why this patch is off by default.
 *
 * The JavaScript callback is left unresolved, which the rate library does not
 * wait for.
 */
@Suppress("unused")
val disableRateAppPatch = patch(
    name = "Disable rate app dialog",
    description = "Stops the Google Play review dialog from opening when the app's own 'rate " +
        "this app' prompt is accepted. The prompt itself is drawn by the app's JavaScript " +
        "and still appears; accepting it simply does nothing.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        RateAppFingerprint.method.returnEarly()
    }
}
