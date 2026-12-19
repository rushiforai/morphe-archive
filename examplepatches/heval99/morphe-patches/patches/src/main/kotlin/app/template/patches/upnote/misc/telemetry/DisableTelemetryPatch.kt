package app.template.patches.upnote.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_UPNOTE
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

/**
 * UpNote bundles Crashlytics and Firebase Sessions, no Firebase Analytics or other analytics SDK
 * (9.22.8). App.onCreate turns Crashlytics collection on at every start
 * (setCrashlyticsCollectionEnabled(true)), which only stores the value the arbiter's getter reads:
 * the getter itself answers false, so no crash report is sent whatever is stored. The Sessions
 * local override reads false. Sync, billing and Play Integrity are untouched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off crash reporting.",
) {
    compatibleWith(COMPATIBILITY_UPNOTE)

    execute {
        // The key holders are App.onCreate (the forced TRUE write) and the arbiter's constructor;
        // App has no synchronized ()Z, so the helper's search resolves the arbiter's getter alone
        // and fails if that ever becomes ambiguous.
        forceFirebaseManifestSwitches(
            app = "UpNote",
            analytics = false,
            crashlytics = true,
            sessions = true,
            performance = false,
        )
    }
}
