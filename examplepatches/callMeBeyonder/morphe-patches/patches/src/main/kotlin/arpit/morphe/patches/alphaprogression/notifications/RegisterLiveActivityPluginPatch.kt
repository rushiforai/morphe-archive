package arpit.morphe.patches.alphaprogression.notifications

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.alphaprogression.shared.Constants.COMPATIBILITY_ALPHA_PROGRESSION

/** Capacitor's plugin registry inside the APK. */
private const val PLUGINS_JSON = "assets/capacitor.plugins.json"

/** Local Capacitor plugin class shipped in 7.7.1 but never registered. */
private const val PLUGIN_CLASS = "com.alphaprogression.alphaprogression.AlphaLiveActivityPlugin"

/** npm-style id for the local plugin; Capacitor keys plugins by the annotation name. */
private const val PLUGIN_PKG = "alphaprogression"

/**
 * Registers `AlphaLiveActivityPlugin` with the Capacitor bridge.
 *
 * Alpha Progression 7.7.1 ships `com.alphaprogression.alphaprogression.AlphaLiveActivityPlugin`
 * (`@CapacitorPlugin(name = "AlphaLiveActivity")`) and calls `Plugins.AlphaLiveActivity.upsert` /
 * `end` from its web layer, but `assets/capacitor.plugins.json` has no entry for it. Capacitor
 * only instantiates plugins listed there, so every JS call fails with
 * `"AlphaLiveActivity" plugin is not implemented on android` and the ongoing / Live Update
 * rest-timer notification is never posted (the rest-timer end alarm is a LocalNotifications
 * schedule and is unaffected).
 *
 * The native side is intact and works when triggered directly:
 * `AlphaLiveActivityService` -> `x5/b.f()` -> `a0/g.g()` posts a `PROMOTED_ONGOING`
 * foreground-service notification on the `live_workout_v2` channel. Adding the registry entry
 * is enough to make the real JS flow (`LiveActivity.sync()` during a rest timer) reach it.
 */
@Suppress("unused")
val registerLiveActivityPluginPatch = rawResourcePatch(
    name = "Enable Live Activity plugin",
    description = "Registers the app's unregistered local Capacitor plugin " +
        "(`AlphaLiveActivityPlugin`), so the persistent rest-timer / Live Update notification " +
        "is posted during workouts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ALPHA_PROGRESSION)

    execute {
        val pluginsJson = get(PLUGINS_JSON)
        if (!pluginsJson.isFile) throw PatchException("$PLUGINS_JSON not found.")

        val original = pluginsJson.readText(Charsets.UTF_8)
        if (original.contains(PLUGIN_CLASS)) {
            return@execute
        }

        val closeBracket = original.lastIndexOf(']')
        if (closeBracket < 0) {
            throw PatchException("Malformed $PLUGINS_JSON: missing closing `]`.")
        }
        val lastBrace = original.lastIndexOf('}', closeBracket)
        if (lastBrace < 0) {
            throw PatchException("Malformed $PLUGINS_JSON: no plugin object before `]`.")
        }

        val entry = ",\n\t{\n" +
            "\t\t\"pkg\": \"$PLUGIN_PKG\",\n" +
            "\t\t\"classpath\": \"$PLUGIN_CLASS\"\n" +
            "\t}\n"
        val patched = original.substring(0, lastBrace + 1) + entry + original.substring(closeBracket)

        val classpathsBefore = Regex("\"classpath\"").findAll(original).count()
        val classpathsAfter = Regex("\"classpath\"").findAll(patched).count()
        check(classpathsAfter == classpathsBefore + 1) {
            "Expected $PLUGINS_JSON to gain exactly one classpath entry, " +
                "got $classpathsBefore -> $classpathsAfter."
        }
        check(patched.contains("\"classpath\": \"$PLUGIN_CLASS\"")) {
            "Failed to add $PLUGIN_CLASS to $PLUGINS_JSON."
        }

        pluginsJson.writeText(patched, Charsets.UTF_8)
    }
}
