// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("unused")

package app.bliola.patches.discord.calls

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.EXTENSION_PACKAGE
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch
import app.bliola.patches.discord.misc.phoenix.redirectCall
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val PHONE_MIC = "${EXTENSION_PACKAGE}calls/PhoneMic;"
private const val ROUTER_PACKAGE = "Lcom/discord/media/audio/route/"

/** The calls of [name] on [definingClass] that Phoenix's call audio makes. React Native and ExoPlayer make their own. */
private fun phoenixAudioCalls(definingClass: String, name: String, parameters: List<String>? = null) = Fingerprint(
    filters = listOf(methodCall(definingClass = definingClass, name = name, parameters = parameters)),
    custom = { _, classDef -> classDef.type.startsWith(ROUTER_PACKAGE) || classDef.type.startsWith("Lcom/discord/nativeapp/voice/") }
)

val callsPatch = phoenixFeaturePatch(
    name = "Calls",
    description = "Adds switches in the Bliola menu to stay in DM calls nobody joins and to talk through your phone's " +
            "microphone while Bluetooth headphones play in media quality.",
    group = "Calls",
    features = listOf(
        SwitchedFeature(
            label = "Disable call idle",
            description = "Stays in a DM call nobody joins instead of leaving it after three minutes.",
            feature = "calls/Calls;->disableCallIdle",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Phone mic with Bluetooth",
            description = "Uses your phone's microphone in calls so Bluetooth headphones keep playing in media quality. " +
                    "Needs Android 12. DM calls no longer show up as phone calls, such as in your car or on your watch.",
            feature = "calls/PhoneMic;->phoneMicWithBluetooth",
            default = false,
            applies = Applies.AT_ONCE
        )
    )
) {
    listOf("setMode", "setCommunicationDevice", "clearCommunicationDevice").forEach { name ->
        phoenixAudioCalls("Landroid/media/AudioManager;", name)
            .matchAllMethodIndicesForEach { index -> redirectCall(index, PHONE_MIC) }
    }

    // The call takes two longs, then the id of the call's device.
    phoenixAudioCalls("${ROUTER_PACKAGE}NativeAudioRoute;", "nativeCommunicationDeviceChanged", listOf("J", "J", "I", "[I"))
        .matchAllMethodIndicesForEach { index ->
            val id = getInstruction<RegisterRangeInstruction>(index).startRegister + 4
            addInstructions(
                index,
                """
                    invoke-static/range { v$id .. v$id }, $PHONE_MIC->communicationDevice(I)I
                    move-result v$id
                """
            )
        }
}
