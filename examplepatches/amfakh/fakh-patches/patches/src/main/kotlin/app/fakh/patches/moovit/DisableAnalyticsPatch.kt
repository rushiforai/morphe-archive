/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit

import app.fakh.patches.moovit.shared.Constants.COMPATIBILITY_MOOVIT
import app.fakh.patches.shared.disableFacebookAppEvents
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.fakh.patches.shared.methodsWith
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import org.w3c.dom.Element

/** The Button SDK (ride attribution) starts from an androidx.startup entry, which is removed so nothing starts it. */
private const val BUTTON_INITIALIZER = "com.moovit.app.taxi.providers.launch.ButtonSdkInitializer"

private val analyticsManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableFacebookAppEvents()
            val entries = manifest.getElementsByTagName("meta-data")
            val button = (0 until entries.length).map { entries.item(it) as Element }
                .filter { it.getAttribute("android:name") == BUTTON_INITIALIZER }
            if (button.size != 1) throw PatchException("Moovit: expected 1 Button SDK startup entry, found ${button.size}")
            button.single().parentNode.removeChild(button.single())
        }
    }
}

/**
 * The analytics recorder: every event the app records for its own backend and its trackers goes through this one static
 * (Context, flow, Boolean, events...) method, which logs "AnalyticsRecorder".
 */
private val recorderFingerprint = Fingerprint(
    returnType = "V",
    filters = listOf(string("AnalyticsRecorder")),
    custom = { method, _ ->
        method.parameterTypes.size == 4 && method.parameterTypes[0] == "Landroid/content/Context;" &&
            method.parameterTypes[3].startsWith("[")
    },
)

/**
 * RevenueCat's HTTP client (R8 class `tr4`) sends every request of the billing SDK (identify, offerings, diagnostics,
 * paywall events) from one `(URL, ...)` method, which carries the "X-Platform-Flavor" header. It fails as if the
 * network were down before anything is opened, so the SDK keeps its cached state and the app keeps working.
 */
private val revenueCatRequestFingerprint = Fingerprint(
    returnType = "Ldsa;",
    filters = listOf(string("X-Platform-Flavor")),
    custom = { method, _ -> method.parameterTypes.size == 9 && method.parameterTypes[0] == "Ljava/net/URL;" },
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off analytics and tracking (Moovit's own event recorder, Firebase, Facebook App Events, AppsFlyer, Braze, the Button SDK and RevenueCat).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    category("Privacy")
    dependsOn(firebaseManifestPatch(), analyticsManifestPatch)

    execute {
        recorderFingerprint.method.addInstructions(0, "return-void")
        revenueCatRequestFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/io/IOException;
                const-string v1, "RevenueCat is disabled"
                invoke-direct { v0, v1 }, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
                throw v0
            """,
        )

        // AppsFlyer is initialized and started by the app: it is the only caller of both.
        val appsFlyer = listOf("init", "start").flatMap { name ->
            methodsWith(methodCall(definingClass = "Lcom/appsflyer/AppsFlyerLib;", name = name)) { method, _ -> method.returnType == "V" }
        }.distinct()
        if (appsFlyer.size != 2) throw PatchException("Moovit: expected 2 AppsFlyer start methods, found ${appsFlyer.size}")
        appsFlyer.forEach { (classDef, method) ->
            mutableClassDefBy(classDef).methods.first { it == method }.addInstructions(0, "return-void")
        }

        // Every event goes through the app's tracker base class, whose own method sends it to Braze and whose
        // subclasses send it to AppsFlyer, Firebase and Braze: take the event type from the Braze call.
        val brazeLog = methodsWith(methodCall(definingClass = "Lcom/braze/Braze;", name = "logCustomEvent")) { method, _ ->
            method.returnType == "V" && method.parameterTypes.size == 1
        }.singleOrNull() ?: throw PatchException("Moovit: tracker base class not found.")
        val base = brazeLog.first.type
        val event = brazeLog.second.parameterTypes.single().toString()
        val isEventSink = { type: String, name: String, returnType: String, params: List<String> ->
            type.isNotEmpty() && name.isNotEmpty() && returnType == "V" && params == listOf(event)
        }
        var stubbed = 0
        classDefForEach { classDef ->
            if (classDef.type != base && classDef.superclass != base) return@classDefForEach
            mutableClassDefBy(classDef).methods.filter {
                it.implementation != null && isEventSink(classDef.type, it.name, it.returnType, it.parameterTypes.map(CharSequence::toString))
            }.forEach {
                it.addInstructions(0, "return-void")
                stubbed++
            }
        }
        if (stubbed < 3) throw PatchException("Moovit: expected the tracker methods, found $stubbed")
    }
}