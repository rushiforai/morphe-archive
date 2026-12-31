/*
 * Copyright (C) 2026 BadFella
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.badfella.patches.wisprflow

import app.badfella.patches.wisprflow.Constants.COMPATIBILITY_WISPR_FLOW
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val EXTENSION_SERVICE_CLASS =
    "app.badfella.extension.wisprflow.FlowVoiceInputService"
private const val EXTENSION_SERVICE_DESCRIPTOR =
    "Lapp/badfella/extension/wisprflow/FlowVoiceInputService;"

internal object DictationControllerRegistryRegisterFingerprint : Fingerprint(
    definingClass = "Lcom/wispr/data/flowbar/DictationControllerRegistry;",
    name = "register",
    returnType = "V",
    parameters = listOf("Lcom/wispr/data/flowbar/DictationController;"),
)

internal object DictationControllerRegistryUnregisterFingerprint : Fingerprint(
    definingClass = "Lcom/wispr/data/flowbar/DictationControllerRegistry;",
    name = "unregister",
    returnType = "V",
    parameters = listOf("Lcom/wispr/data/flowbar/DictationController;"),
)

internal object DictationSessionStateHolderFinishFingerprint : Fingerprint(
    definingClass = "Lcom/wispr/data/flowbar/DictationSessionStateHolder;",
    name = "finish",
    returnType = "V",
    parameters = listOf(
        "Lcom/wispr/data/flowbar/DictationSessionState${'$'}Session;",
        "Lcom/wispr/data/flowbar/DictationOutcome;",
    ),
)

/**
 * Injects the `<service>` element for [EXTENSION_SERVICE_CLASS] into the target's
 * `AndroidManifest.xml`, declaring it with the `android.speech.RecognitionService`
 * intent action and `android.permission.BIND_RECOGNITION_SERVICE` permission so that
 * Android's Settings → Voice input picker lists "Wispr Flow" as a selectable method.
 *
 * Also creates the optional `res/xml/wispr_recognition_service.xml` metadata resource
 * that the picker reads for feature flags.
 */
private val voiceInputManifestPatch = resourcePatch {
    execute {
        // Create the recognition-service metadata XML resource.
        get("res/xml/wispr_recognition_service.xml").writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <recognition-service xmlns:android="http://schemas.android.com/apk/res/android" />
            """.trimIndent(),
        )

        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element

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
 * Adds a system-level Voice Input method to Wispr Flow.
 *
 * After patching, "Wispr Flow" appears in Settings → System → Languages & input →
 * Voice input. Selecting it makes the Wispr Flow dictation bubble appear whenever a
 * keyboard's mic button is pressed — the user speaks, Wispr transcribes, and text is
 * inserted at the cursor via the existing accessibility pipeline.
 *
 * The patch injects a `RecognitionService` implementation (compiled in the extension
 * module) that bridges Android's SpeechRecognizer API to Wispr Flow's `FlowService`.
 * No existing app bytecode is modified.
 */
@Suppress("unused")
val voiceInputPatch = bytecodePatch(
    name = "Voice input method",
    description = "Registers Wispr Flow as a system Voice Input method, so it appears " +
        "in Settings → Voice input. Selecting it makes the dictation bubble appear when " +
        "a keyboard mic is pressed.",
) {
    compatibleWith(COMPATIBILITY_WISPR_FLOW)

    dependsOn(voiceInputManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        DictationControllerRegistryRegisterFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $EXTENSION_SERVICE_DESCRIPTOR->onControllerRegistered(Ljava/lang/Object;)V
            """,
        )

        DictationControllerRegistryUnregisterFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $EXTENSION_SERVICE_DESCRIPTOR->onControllerUnregistered(Ljava/lang/Object;)V
            """,
        )

        DictationSessionStateHolderFinishFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1, p2}, $EXTENSION_SERVICE_DESCRIPTOR->onDictationFinished(Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )
    }
}
