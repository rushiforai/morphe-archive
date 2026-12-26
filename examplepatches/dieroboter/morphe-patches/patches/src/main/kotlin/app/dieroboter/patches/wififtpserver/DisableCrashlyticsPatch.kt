package app.dieroboter.patches.wififtpserver

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_WIFI_FTP_SERVER
import org.w3c.dom.Element

/**
 * Internal resource step for "Disable Crashlytics reporting":
 * the documented Firebase kill switch, evaluated by the SDK itself at startup.
 */
private val disableCrashlyticsCollectionResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document
                .getElementsByTagName("application")
                .item(0) as? Element
                ?: throw PatchException(
                    "WiFi FTP Server anchor failed: no application element " +
                        "in AndroidManifest.xml."
                )

            // Update the flag in place if the build already ships it;
            // appending a second meta-data with the same name would leave
            // duplicate entries for one key.
            // Update every existing entry: if duplicates are already
            // present, leaving one stale would keep collection on.
            val existing = (0 until application.childNodes.length)
                .map { application.childNodes.item(it) }
                .filterIsInstance<Element>()
                .filter {
                    it.tagName == "meta-data" &&
                        it.getAttribute("android:name") == "firebase_crashlytics_collection_enabled"
                }
            val targets = existing.ifEmpty {
                listOf(document.createElement("meta-data").also {
                    it.setAttribute(
                        "android:name",
                        "firebase_crashlytics_collection_enabled"
                    )
                    application.appendChild(it)
                })
            }
            for (metaData in targets) {
                metaData.setAttribute("android:value", "false")
            }
        }
    }
}

/**
 * Patch 6 (analysis list): disable Firebase Crashlytics reporting.
 *
 * Two layers:
 * - The manifest flag turns off Crashlytics (and Firebase Sessions) data collection,
 *   which also stops the SDK's own uncaught-exception reporting.
 * - The app's Crashlytics wrapper methods b(String) log / c(Throwable) recordException
 *   are emptied, so the app stops sending its breadcrumbs (server URL, SSL mode,
 *   start/stop events) and caught exceptions. The wrapper itself is left in place:
 *   its accessor can return null when the component is absent and callers do not
 *   null-check it, so removing the component instead would risk crashes.
 */
@Suppress("unused")
val disableCrashlyticsPatch = bytecodePatch(
    name = "Disable Crashlytics reporting",
    description = "Disables Firebase Crashlytics data collection and empties the app's " +
        "Crashlytics log/exception calls, which otherwise report the server URL and " +
        "configuration on every start and stop.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WIFI_FTP_SERVER)
    dependsOn(disableCrashlyticsCollectionResourcePatch)

    execute {
        val wrapperClassType = CrashlyticsWrapperFingerprint.method.definingClass
        val wrapperClass = mutableClassDefBy(wrapperClassType)

        // Both sinks must match exactly, counted per method: an
        // aggregate count would let two copies of one sink mask the
        // absence of the other. If R8 renames b or c in a future
        // build, fail loudly instead of silently leaving reporting on.
        val bTargets = wrapperClass.methods.filter { method ->
            method.returnType == "V" && method.name == "b" &&
                method.parameterTypes.map { it.toString() } ==
                listOf("Ljava/lang/String;")
        }
        val cTargets = wrapperClass.methods.filter { method ->
            method.returnType == "V" && method.name == "c" &&
                method.parameterTypes.map { it.toString() } ==
                listOf("Ljava/lang/Throwable;")
        }
        if (bTargets.size != 1 || cTargets.size != 1) {
            throw PatchException(
                "Crashlytics wrapper anchor failed: matched " +
                    "b=${bTargets.size}, c=${cTargets.size} (expected 1 each)",
            )
        }
        (bTargets + cTargets).forEach { method ->
            method.addInstructions(0, "return-void")
        }
    }
}
