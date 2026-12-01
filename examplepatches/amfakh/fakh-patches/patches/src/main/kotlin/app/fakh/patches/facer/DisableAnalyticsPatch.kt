/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.facer

import app.fakh.patches.facer.shared.Constants.COMPATIBILITY_FACER_PHONE
import app.fakh.patches.facer.shared.Constants.COMPATIBILITY_FACER_WEAR
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off Firebase Analytics, Crashlytics, Performance and Sessions, plus AppsFlyer and Google Analytics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACER_PHONE)
    compatibleWith(COMPATIBILITY_FACER_WEAR)
    category("Privacy")
    dependsOn(firebaseManifestPatch())

    execute {
        var appsFlyerStarts = 0
        var purchaseObservers = 0
        var analyticsSends = 0
        classDefForEach { classDef ->
            when {
                classDef.superclass == "Lcom/appsflyer/AppsFlyerLib;" -> {
                    mutableClassDefBy(classDef).methods
                        .filter { it.name == "start" && it.returnType == "V" && it.implementation != null }
                        .forEach {
                            it.addInstructions(0, "return-void")
                            appsFlyerStarts++
                        }
                }
                classDef.type == "Lcom/google/android/gms/analytics/Tracker;" -> {
                    // Tracker.send(Map), which R8 renames: the only instance method that takes just the hit.
                    mutableClassDefBy(classDef).methods
                        .filter {
                            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Map;") &&
                                it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags)
                        }
                        .forEach {
                            it.addInstructions(0, "return-void")
                            analyticsSends++
                        }
                }
                classDef.type == "Lcom/appsflyer/api/PurchaseClientImpl;" -> {
                    mutableClassDefBy(classDef).methods
                        .filter { it.name == "startObservingTransactions" && it.returnType == "V" && it.implementation != null }
                        .forEach {
                            it.addInstructions(0, "return-void")
                            purchaseObservers++
                        }
                }
            }
        }
        if (appsFlyerStarts == 0) throw PatchException("AppsFlyerLib.start implementation not found")
        // Google Analytics, like PurchaseClientImpl, is not in every APK.
        if (analyticsSends > 1) throw PatchException("Expected at most 1 Tracker.send, found $analyticsSends")
        // PurchaseClientImpl ships in the phone APK only, not in the Wear OS companion.
        if (purchaseObservers > 1) {
            throw PatchException("Expected at most 1 PurchaseClientImpl.startObservingTransactions, found $purchaseObservers")
        }
    }
}
