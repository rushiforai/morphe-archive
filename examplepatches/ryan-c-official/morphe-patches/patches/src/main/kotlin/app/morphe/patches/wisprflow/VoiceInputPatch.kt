/*
 * Wispr Flow (com.wispr.flowapp) - register it as a system Voice Input method.
 *
 * Wispr Flow ships a foreground dictation service (FlowService, actions
 * com.wispr.flowapp.ACTION_SHOW / ACTION_HIDE) and an accessibility service that
 * inserts transcribed text at the cursor, but it declares nothing the platform knows
 * how to invoke: no RecognitionService, no VoiceInteractionService. So it never
 * appears in Settings -> System -> Languages & input -> Voice input, and a keyboard's
 * mic button can never hand it a session.
 *
 * This patch adds exactly that missing declaration, and nothing else:
 *
 *   - a resource patch injects a <service> into AndroidManifest.xml with
 *     android.permission.BIND_RECOGNITION_SERVICE, the
 *     android.speech.RecognitionService intent action, and the android.speech
 *     meta-data pointing at res/xml/wispr_recognition_service.xml (which the patch
 *     creates: an empty <recognition-service/> root, the platform default flags);
 *   - the service class itself (app.morphe.extensions.wisprflow.FlowVoiceInputService)
 *     ships in the extension dex that build.sh bundles as extensions/extension.mpe
 *     and that extendWith() merges into the patched APK.
 *
 * FlowVoiceInputService is a thin raw-Binder bridge: startListening starts FlowService with
 * ACTION_SHOW so the usual dictation bubble appears; onStopListening()/onCancel()
 * send ACTION_HIDE. Text insertion stays on Wispr's existing accessibility path, so
 * the RecognitionService callback is answered with ERROR_CLIENT ("handled
 * externally") rather than with results - the bubble has already put the text where
 * it belongs by then.
 *
 * No existing app bytecode is modified. The patch fails loudly at patch time if the
 * manifest has no <application> element or the metadata resource cannot be written.
 *
 * ANCHORING
 * There is no obfuscated name to anchor on - the integration point is the platform
 * contract (BIND_RECOGNITION_SERVICE + the RecognitionService action), and the
 * FlowService class/action strings are non-obfuscated literals verified in the
 * 2.9.0 / 2.9.1 dexes (com.wispr.flowapp.ACTION_SHOW, ACTION_HIDE, extra.SOURCE).
 */
package app.morphe.patches.wisprflow

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val COMPATIBLE_PACKAGE = "com.wispr.flowapp"

/** The RecognitionService implementation shipped in the extension dex. */
private const val EXTENSION_SERVICE_CLASS =
    "app.morphe.extensions.wisprflow.FlowVoiceInputService"

/** Metadata resource the platform reads for recognition-service feature flags. */
private const val RECOGNITION_METADATA_PATH = "res/xml/wispr_recognition_service.xml"

internal val COMPATIBILITY_WISPR_FLOW = Compatibility(
    packageName = COMPATIBLE_PACKAGE,
    name = "Wispr Flow",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1F1F1F,
    targets = listOf(
        AppTarget(version = "2.9.0", minSdk = 33),
        AppTarget(version = "2.9.1", minSdk = 33),
    ),
)

/**
 * Injects the `<service>` element for [EXTENSION_SERVICE_CLASS] into the target's
 * `AndroidManifest.xml`, declaring it with the `android.speech.RecognitionService`
 * intent action and `android.permission.BIND_RECOGNITION_SERVICE` permission so that
 * the Settings -> Voice input picker lists "Wispr Flow" as a selectable method.
 *
 * Also creates `res/xml/wispr_recognition_service.xml`, referenced by the service's
 * `android.speech` meta-data.
 */
private val voiceInputManifestPatch = resourcePatch {
    execute {
        // Create the recognition-service metadata XML resource.
        get(RECOGNITION_METADATA_PATH).writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <recognition-service xmlns:android="http://schemas.android.com/apk/res/android" />
            """.trimIndent(),
        )

        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: error("no <application> element in AndroidManifest.xml - unsupported build")

            val service = doc.createElement("service").apply {
                setAttribute("android:name", EXTENSION_SERVICE_CLASS)
                setAttribute("android:exported", "true")
                setAttribute("android:permission", "android.permission.BIND_RECOGNITION_SERVICE")
            }

            val intentFilter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.speech.RecognitionService")
            intentFilter.appendChild(action)
            service.appendChild(intentFilter)

            val metaData = doc.createElement("meta-data")
            metaData.setAttribute("android:name", "android.speech")
            metaData.setAttribute("android:resource", "@xml/wispr_recognition_service")
            service.appendChild(metaData)

            application.appendChild(service)
        }
    }
}

/**
 * Registers Wispr Flow as a system Voice Input method.
 *
 * After patching, "Wispr Flow" appears in Settings -> System -> Languages & input ->
 * Voice input. Selecting it makes the Wispr Flow dictation bubble appear whenever a
 * keyboard's mic button is pressed - the user speaks, Wispr transcribes, and text is
 * inserted at the cursor via the existing accessibility pipeline.
 *
 * INSTEAD it injects an extension service that speaks the platform's `IRecognitionService`
 * Binder protocol directly (it does not extend `RecognitionService`, whose pre-callback
 * PermissionChecker call fails when the recognizer and caller are different apps) and
 * bridges Android's SpeechRecognizer API to Wispr Flow's `FlowService`. No existing app
 * bytecode is modified.
 */
@Suppress("unused")
val voiceInputPatch: Patch = bytecodePatch(
    name = "Voice input method",
    description = "Registers Wispr Flow as a system Voice Input method, so it appears " +
        "in Settings -> Voice input. Selecting it makes the dictation bubble appear when " +
        "a keyboard mic is pressed.",
) {
    compatibleWith(COMPATIBILITY_WISPR_FLOW)

    dependsOn(voiceInputManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // The extension dex and manifest changes are the entire patch.
        // FlowVoiceInputService delegates to FlowService via intents - no bytecode hooks needed.
    }
}
