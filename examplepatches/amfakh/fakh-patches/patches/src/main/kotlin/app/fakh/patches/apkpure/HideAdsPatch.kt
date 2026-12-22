/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

/**
 * The ad system's startup: it loads the saved ad config, starts the splash, interstitial, banner and native ad
 * managers, registers the config listener, then creates the TopOn ad plugin (by class name) and the San SDK reporter.
 */
private val adsStartupFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("com.apkpure.aegon.plugin.topon.TopOnService")),
)

/**
 * The loader of the TopOn ad plugin, which the ad system also starts on its own: its `(Context, Function0, Function1)`
 * method downloads and starts the plugin, and the class's descriptor method names the plugin's entry class.
 */
private val topOnPluginLoaderFingerprint = Fingerprint(
    parameters = listOf(),
    filters = listOf(string("com.apkpure.aegon.plugin.topon.TopOnPluginEntry")),
    custom = { _, classDef -> classDef.methods.any { loaderParameters(it.parameterTypes) } },
)

private fun loaderParameters(types: List<CharSequence>): Boolean =
    types.map { it.toString() } == listOf("Landroid/content/Context;", "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function1;")

private val adSystemPatch = patch {
    execute {
        adsStartupFingerprint.method.addInstructions(0, "return-void")
        val loader = mutableClassDefBy(topOnPluginLoaderFingerprint.classDef).methods
            .singleOrNull { it.returnType == "V" && loaderParameters(it.parameterTypes) }
            ?: throw PatchException("APKPure: TopOn plugin loader not found.")
        loader.addInstructions(0, "return-void")
    }
}

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes the splash ad, the sponsored banner on app pages, the sponsored apps marked \"AD\" and every other ad slot.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Ads")
    dependsOn(adSystemPatch, skipSplashAdPatch, hideAppDetailAdsPatch, hideSponsoredRowsPatch)
}
