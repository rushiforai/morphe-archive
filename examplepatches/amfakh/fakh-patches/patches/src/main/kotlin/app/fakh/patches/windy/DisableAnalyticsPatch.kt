/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.windy

import app.fakh.patches.shared.disableFacebookAppEvents
import app.fakh.patches.shared.facebookAppEventsPatch
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.fakh.patches.windy.shared.Constants.COMPATIBILITY_WINDY
import app.fakh.patches.windy.shared.JsPatch
import app.fakh.patches.windy.shared.patchBundle
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val APPSFLYER_LISTENER = "Lcom/appsflyer/attribution/AppsFlyerRequestListener;"

/** AppsFlyerLib's calls that report a session, an event, ad revenue or the location. */
private val APPSFLYER_SENDS = setOf("start", "logEvent", "logAdRevenue", "logLocation")

/** Windy's own statistics and error reports, both sent by the web app to node.windy.com/sedlina. */
private val REPORTS = listOf(
    // A call that takes the same arguments and does nothing replaces the request.
    JsPatch(
        label = "usage statistics",
        pattern = """[\w$]+\((`/sedlina/ga/\$\{[\w$]+\}\?\$\{[\w$]+\}`)""",
    ) { "((..._)=>0)(${it.groupValues[1]}" },
    JsPatch(
        label = "error reports",
        pattern = """fetch\((`https://node\.windy\.com/sedlina/errors`)""",
    ) { "((..._)=>0)(${it.groupValues[1]}" },
)

/** Windy's own reports, and the Facebook SDK's App Events through its manifest switches. */
private val webReportsPatch = patch {
    execute {
        patchBundle(REPORTS)
        document("AndroidManifest.xml").use { it.disableFacebookAppEvents() }
    }
}

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Stops AppsFlyer, Facebook App Events and Windy's own usage statistics and error reports.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WINDY)
    category("Privacy")
    dependsOn(firebaseManifestPatch(), webReportsPatch, facebookAppEventsPatch)

    execute {
        var stopped = 0
        classDefForEach { classDef ->
            if (classDef.superclass != "Lcom/appsflyer/AppsFlyerLib;") return@classDefForEach
            mutableClassDefBy(classDef).methods
                .filter { it.name in APPSFLYER_SENDS && it.returnType == "V" && it.implementation != null }
                .forEach { method ->
                    // The web app waits for the listener's answer, so a call that has one reports success.
                    val listener = "p${method.parameterTypes.size}"
                    val answer = if (method.parameterTypes.lastOrNull()?.toString() != APPSFLYER_LISTENER) {
                        ""
                    } else {
                        """
                            if-eqz $listener, :done
                            invoke-interface { $listener }, $APPSFLYER_LISTENER->onSuccess()V
                            :done
                        """
                    }
                    method.addInstructionsWithLabels(0, "$answer\nreturn-void")
                    stopped++
                }
        }
        if (stopped != 7) throw PatchException("Windy: expected 7 AppsFlyer calls, found $stopped")
    }
}
