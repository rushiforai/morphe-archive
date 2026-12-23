/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.spotistats

import app.fakh.patches.shared.spoofBuildReads
import app.fakh.patches.spotistats.shared.Constants.COMPATIBILITY_SPOTISTATS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val UDID_PLUGIN = "Lde/gigadroid/flutter_udid/FlutterUdidPlugin;"
private const val DEVICE_INFO_HANDLER = "Ldev/fluttercommunity/plus/device_info/MethodCallHandlerImpl;"

/**
 * stats.fm registers each phone with its API under `FlutterUdid.consistentUdid` (the `ANDROID_ID`) and the model
 * `device_info_plus` reports. Both plugins are replaced with the random per-install ID and phone profile of
 * `DeviceId`.
 */
@Suppress("unused")
val spotistatsSpoofDeviceIdPatch = patch(
    name = "Spoof device ID",
    description = "Replaces the device ID and model stats.fm sends with a random per-install ID and a generic phone model.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTISTATS)
    category("Privacy")
    extendWith("extensions/extension.mpe")

    execute {
        val plugin = mutableClassDefBy(UDID_PLUGIN)
        val contextField = plugin.fields.singleOrNull { it.type == "Landroid/content/Context;" }
            ?: throw PatchException("flutter_udid: context field not found.")
        plugin.methods.singleOrNull { it.name == "getUDID" && it.returnType == "Ljava/lang/String;" }
            ?.addInstructions(
                0,
                """
                    iget-object v0, p0, $UDID_PLUGIN->${contextField.name}:Landroid/content/Context;
                    invoke-static { v0 }, Lapp/fakh/extension/shared/DeviceId;->get(Landroid/content/Context;)Ljava/lang/String;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            ) ?: throw PatchException("flutter_udid: getUDID not found.")

        if (mutableClassDefBy(DEVICE_INFO_HANDLER).spoofBuildReads() == 0) {
            throw PatchException("device_info_plus: no Build reads found.")
        }
    }
}
