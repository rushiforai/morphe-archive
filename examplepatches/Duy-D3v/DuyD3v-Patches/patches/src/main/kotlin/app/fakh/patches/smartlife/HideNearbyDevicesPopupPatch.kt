/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.smartlife

import app.fakh.patches.shared.register
import app.fakh.patches.smartlife.shared.Constants.COMPATIBILITY_SMARTLIFE
import app.fakh.patches.smartlife.shared.Constants.HIDE_NEARBY_POPUP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PANEL_CALLER = "Lcom/thingclips/smart/panelcaller/api/AbsPanelCallerService;"

/**
 * The home screen's opening of a device that is reached over the network: it asks for the nearby devices permissions
 * first while one is missing, and opens the panel whatever the answer is. The NEARBY_WIFI_DEVICES string is only
 * reached through a helper since 7.14.0, so the method is found by the Bluetooth ones it checks next.
 */
private object OpenDeviceFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Lcom/thingclips/smart/sdk/bean/DeviceBean;"),
    filters = listOf(
        string("android.permission.BLUETOOTH_SCAN"),
        string("android.permission.BLUETOOTH_ADVERTISE"),
        string("android.permission.BLUETOOTH_CONNECT"),
        methodCall(definingClass = PANEL_CALLER, name = "goPanel"),
    ),
)

private const val NEARBY_DESCRIPTION = "Removes the \"Access to Nearby Devices\" popup that comes up when you open a device, and opens " +
    "the panel without asking for the permission. It stays off until its switch in Settings is turned on."

/** Jumps to the branch that opens the panel while the switch is on. That branch starts by fetching the panel service. */
private fun MutableMethod.skipNearbyCheck() {
    val panel = instructions.indexOfLast {
        val called = (it as? ReferenceInstruction)?.reference as? MethodReference
        called?.returnType == PANEL_CALLER
    }
    addInstructionsWithLabels(
        0,
        """
            const-string v0, "${HIDE_NEARBY_POPUP.id}"
            invoke-static { v0 }, Lapp/fakh/extension/smartlife/Switches;->on(Ljava/lang/String;)Z
            move-result v0
            if-nez v0, :panel
        """,
        ExternalLabel("panel", getInstruction(panel)),
    )
}

@Suppress("unused")
val hideNearbyDevicesPopupPatch = patch(
    name = "Hide Nearby Devices popup",
    description = NEARBY_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_SMARTLIFE)
    category("Layout")
    dependsOn(settingsSwitchesPatch)

    execute {
        register(HIDE_NEARBY_POPUP)
        OpenDeviceFingerprint.method.skipNearbyCheck()
    }
}

