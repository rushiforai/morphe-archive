package app.polishapps.patches.biedronka.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.polishapps.patches.inpost.shared.findClasses
import app.polishapps.patches.inpost.shared.methodsOf
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.shared.Constants.COMPATIBILITY_BIEDRONKA
import app.polishapps.patches.shared.prependReturn
import app.polishapps.patches.shared.privacyManifestPatch
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private val firebaseManifestPatch = privacyManifestPatch(COMPATIBILITY_BIEDRONKA)

/** Sentry starts from a content provider that reads these flags, so nothing is initialised or uploaded. */
private val sentryManifestPatch = resourcePatch(
    description = "Turns off Sentry crash and performance reporting.",
) {
    compatibleWith(COMPATIBILITY_BIEDRONKA)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application>")
            val metaData = manifest.getElementsByTagName("meta-data").let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            if (metaData.none { it.getAttribute("android:name") == "io.sentry.dsn" }) {
                throw PatchException("io.sentry.dsn not found in AndroidManifest.xml")
            }
            mapOf(
                "io.sentry.auto-init" to "false",
                "io.sentry.enabled" to "false",
                "io.sentry.traces.sample-rate" to "0.0",
                "io.sentry.sample-rate" to "0.0",
            ).forEach { (name, value) ->
                val element = metaData.firstOrNull { it.getAttribute("android:name") == name }
                    ?: manifest.createElement("meta-data").also { created ->
                        created.setAttribute("android:name", name)
                        application.appendChild(created)
                    }
                element.setAttribute("android:value", value)
            }
        }
    }
}

@Suppress("unused")
val blockTelemetryPatch = bytecodePatch(
    name = "Block telemetry",
    description = "Blocks Firebase Analytics, Crashlytics and Performance, Sentry, the app's own analytics event " +
        "dispatcher and removes the advertising ID permissions. Push notifications are left on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BIEDRONKA)

    dependsOn(firebaseManifestPatch, sentryManifestPatch)

    execute {
        // Every analytics event (login, app_launch, carousel impressions, ...) goes through one static
        // `Analytics.send(event)` that hands it to each registered tracker.
        val analytics = findClasses { it.sourceFile == "Analytics.kt" }
        val dispatchers = analytics.flatMap { classDef ->
            methodsOf(classDef) { method ->
                AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "V" &&
                    method.parameterTypeNames().size == 1
            }
        }
        dispatchers.singleOrNull()?.prependReturn("return-void")
            ?: throw PatchException("Expected one analytics dispatcher, found ${dispatchers.size} in ${analytics.map { it.type }}")
    }
}
