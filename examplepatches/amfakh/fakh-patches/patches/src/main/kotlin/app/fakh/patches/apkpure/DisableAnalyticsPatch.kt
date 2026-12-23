/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.fakh.patches.shared.disableFacebookAppEvents
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.fakh.patches.shared.methodsWith
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import org.w3c.dom.Element

/** Tencent's RMonitor starts from a content provider before the app's own code runs. */
private const val RMONITOR_PROVIDER = "com.tencent.rmonitor.launch.AppLaunchMonitorInstaller"

private val analyticsManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableFacebookAppEvents()
            val providers = manifest.getElementsByTagName("provider")
            val rmonitor = (0 until providers.length).map { providers.item(it) as Element }
                .filter { it.getAttribute("android:name") == RMONITOR_PROVIDER }
            if (rmonitor.size != 1) throw PatchException("APKPure: expected 1 RMonitor provider, found ${rmonitor.size}")
            rmonitor.single().setAttribute("android:enabled", "false")
        }
    }
}

/** TDDiag's context getter, which throws until Bugly's init has set up TDDiag. */
private val tdDiagContextFingerprint = Fingerprint(
    returnType = "Landroid/content/Context;",
    filters = listOf(string("must call TDDiag.initialize() first")),
)

/** Stubs the one method of the app that starts an SDK, found by its only call to [name] in [definingClass]. */
private fun stubStarterOf(definingClass: String, name: String, label: String) {
    val starters = methodsWith(methodCall(definingClass = definingClass, name = name)) { method, classDef ->
        method.returnType == "V" && !classDef.type.startsWith("Lcom/tencent/")
    }
    if (starters.size != 1) throw PatchException("APKPure: expected 1 $label starter, found ${starters.size}")
    val (classDef, method) = starters.single()
    mutableClassDefBy(classDef).methods.first { it == method }.addInstructions(0, "return-void")
}

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off analytics and tracking (Firebase, Facebook App Events, AppMetrica, Tencent Bugly, RMonitor, Beacon and Qimei device IDs) and removes the dialog that asks to send Android device info.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Privacy")
    dependsOn(firebaseManifestPatch(), analyticsManifestPatch, hideImprovementPlanPatch)

    execute {
        stubStarterOf("Lio/appmetrica/analytics/AppMetrica;", "activate", "AppMetrica")
        // Bugly's init is followed by RMonitor's, both in the same method.
        stubStarterOf("Lcom/tencent/bugly/library/Bugly;", "init", "Bugly")
        // The app's lifecycle callbacks report to TDDiag, which now throws because it was never set up.
        val guard = tdDiagContextFingerprint.method
        val tdDiagCallers = methodsWith(methodCall(definingClass = guard.definingClass, name = guard.name)) { method, classDef ->
            method.returnType == "V" && !classDef.type.startsWith(guard.definingClass.substringBeforeLast('/') + "/")
        }
        if (tdDiagCallers.isEmpty()) throw PatchException("APKPure: no TDDiag callers found.")
        tdDiagCallers.forEach { (classDef, method) ->
            mutableClassDefBy(classDef).methods.first { it == method }.addInstructions(0, "return-void")
        }
        // Beacon starts together with the Qimei and hydeviceid device identifiers.
        stubStarterOf("Lcom/tencent/beacon/event/open/BeaconReport;", "start", "Beacon")
    }
}
