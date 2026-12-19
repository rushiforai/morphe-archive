package app.template.patches.vesselfinder.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_VESSELFINDER
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import app.template.patches.vesselfinder.misc.license.disableLicenseCheckPatch
import com.android.tools.smali.dexlib2.iface.Method

// The Capacitor plugin (@capacitor-community/firebase-analytics) behind the web layer's
// FirebaseAnalytics bridge. Like the Advert plugin, its classpath is listed in
// assets/capacitor.plugins.json and loaded reflectively, and the JS side calls the @PluginMethod
// handlers by name, so R8 keeps both.
private const val ANALYTICS_PLUGIN = "Lcom/getcapacitor/community/firebaseanalytics/FirebaseAnalytics;"
private const val PLUGIN_CALL = "Lcom/getcapacitor/PluginCall;"
private const val PLUGIN_METHOD = "Lcom/getcapacitor/PluginMethod;"

// The handlers the web layer uses: its analytics service sets the user id (the login e-mail) and
// user properties and logs events.
private val REQUIRED_HANDLERS = listOf("setUserId", "setUserProperty", "logEvent")

// VesselFinder's only telemetry is Firebase Analytics (no Crashlytics, Sessions or Performance),
// driven from the Angular web layer through the Capacitor plugin above.
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics."
) {
    compatibleWith(COMPATIBILITY_VESSELFINDER)

    // Every patched build is re-signed and would otherwise stop at the license paywall.
    dependsOn(disableLicenseCheckPatch)

    execute {
        // 1. Firebase Analytics, as the values the measurement SDK reads from the manifest.
        forceFirebaseManifestSwitches(
            app = "VesselFinder",
            analytics = true,
            crashlytics = false,
            sessions = false,
            performance = false,
        )

        // 2. Every @PluginMethod handler of the analytics plugin (setUserId, setUserProperty,
        // logEvent, setScreenName, reset, enable/disable, ...) resolves its call and returns, so
        // nothing reaches the SDK and every JS promise still settles. load() stays stock: it only
        // takes the SDK instance, which step 1 keeps from measuring.
        val handlers = mutableClassDefBy(ANALYTICS_PLUGIN).methods.filter { it.isPluginMethod() }
        val missing = REQUIRED_HANDLERS - handlers.map { it.name }.toSet()
        if (missing.isNotEmpty()) {
            throw PatchException("Disable telemetry: $ANALYTICS_PLUGIN has no @PluginMethod $missing (found ${handlers.map { it.name }})")
        }
        handlers.forEach {
            it.addInstructionsChecked(
                0,
                """
                    invoke-virtual {p1}, $PLUGIN_CALL->resolve()V
                    return-void
                """,
            )
        }
    }
}

// Public void handler(PluginCall) annotated @PluginMethod, with a body.
private fun Method.isPluginMethod() =
    returnType == "V" && implementation != null &&
        parameterTypes.map(CharSequence::toString) == listOf(PLUGIN_CALL) &&
        annotations.any { it.type == PLUGIN_METHOD }
