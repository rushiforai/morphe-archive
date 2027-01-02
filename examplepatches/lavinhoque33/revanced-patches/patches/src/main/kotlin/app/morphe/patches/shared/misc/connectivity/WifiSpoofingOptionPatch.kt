/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.shared.misc.connectivity

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.connectivity.wifi.spoof.EXTENSION_CLASS_DESCRIPTOR
import app.morphe.patches.all.misc.connectivity.wifi.spoof.MethodCall
import app.morphe.patches.all.misc.connectivity.wifi.spoof.replaceConnectivityCalls
import app.morphe.patches.all.misc.connectivity.wifi.spoof.spoofWifiExtensionPatch
import app.morphe.patches.all.misc.connectivity.wifi.spoof.wifiSpoofingOptionRuns
import app.morphe.patches.shared.extension.Constants.EXTENSION_UTILS_CLASS_DESCRIPTOR
import app.morphe.util.findMethodOrThrow

private const val OPTION_CLASS = "Lapp/morphe/extension/shared/patches/SpoofWifiOption;"

/**
 * The calls the option changes: what the app reads about its connection, and the requests it builds.
 * getSystemService, registering and unregistering stay stock, so the system delivers every callback.
 */
private val OPTION_CALLS = setOf(
    MethodCall.GetActiveNetworkInfo,
    MethodCall.IsConnected,
    MethodCall.IsConnectedOrConnecting,
    MethodCall.IsAvailable,
    MethodCall.GetState,
    MethodCall.GetDetailedState,
    MethodCall.IsActiveNetworkMetered,
    MethodCall.GetNetworkInfo,
    MethodCall.HasTransport,
    MethodCall.HasCapability,
    MethodCall.BuildNetworkRequest,
)

/**
 * The runtime switch of "Spoof Wi-Fi connection", for apps with RVX settings.
 */
internal fun wifiSpoofingOptionPatch(
    title: String,
    summary: String,
    block: BytecodePatchBuilder.() -> Unit,
    executeBlock: BytecodePatchContext.() -> Unit,
) = bytecodePatch(title, summary) {
    block()
    dependsOn(spoofWifiExtensionPatch)

    execute {
        wifiSpoofingOptionRuns.add(this)

        gateExtension("isEnabled", "invoke-static {}, $OPTION_CLASS->isEnabled()Z", "move-result", "return")
        gateExtension(
            "optionContext",
            "invoke-static {}, $EXTENSION_UTILS_CLASS_DESCRIPTOR->getContext()Landroid/content/Context;",
            "move-result-object",
            "return-object",
        )

        replaceConnectivityCalls { it in OPTION_CALLS }

        executeBlock()
    }
}

/** Makes a method of the spoof extension return the result of [invoke]. */
private fun BytecodePatchContext.gateExtension(
    methodName: String,
    invoke: String,
    moveResult: String,
    returnResult: String,
) {
    findMethodOrThrow(EXTENSION_CLASS_DESCRIPTOR) { name == methodName }.addInstructions(
        0,
        """
            $invoke
            $moveResult v0
            $returnResult v0
        """,
    )
}
