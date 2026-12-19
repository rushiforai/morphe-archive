package app.template.patches.rtenews.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_RTENEWS

// Raygun4Android (class names kept). MainActivity.onCreate calls RaygunClient.init, setVersion and
// enableCrashReporting; a coroutine reports handled errors through RaygunClient.send. init is left
// alone (it only stores the context, API key and version, which setVersion then updates), but its
// last step flushes stored reports, so that flush returns as well. XtremePush (push), OneTrust
// (consent) and Gigya (login) are untouched.
internal const val RAYGUN_CLIENT = "Lcom/raygun/raygun4android/RaygunClient;"
internal const val RAYGUN_CRASH_REPORTING = "Lcom/raygun/raygun4android/CrashReporting;"

// Every overload of these returns at once: no crash handler, no report, no real-user monitoring.
private val RAYGUN_CLIENT_VOIDS = mapOf("enableCrashReporting" to 2, "send" to 4, "enableRUM" to 2)

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off crash reporting.",
) {
    compatibleWith(COMPATIBILITY_RTENEWS)

    execute {
        // 1. RaygunClient: enableCrashReporting (no uncaught-exception handler), every send overload
        // and enableRUM. The Kotlin $default bridges call these, so they need no hook of their own.
        val client = mutableClassDefBy(RAYGUN_CLIENT)
        for ((name, count) in RAYGUN_CLIENT_VOIDS) {
            val methods = client.methods.filter { it.name == name && it.returnType == "V" && it.implementation != null }
            if (methods.size != count) {
                throw PatchException("Disable telemetry: expected $count $RAYGUN_CLIENT->$name overloads, found ${methods.size}")
            }
            methods.forEach { it.returnEarly() }
        }

        // 2. The stored-report flush that init (sharedSetup) and each send run.
        val flush = mutableClassDefBy(RAYGUN_CRASH_REPORTING).methods.singleOrNull {
            it.name == "postCachedMessages" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
        } ?: throw PatchException("Disable telemetry: no $RAYGUN_CRASH_REPORTING->postCachedMessages()V")
        flush.returnEarly()
    }
}
