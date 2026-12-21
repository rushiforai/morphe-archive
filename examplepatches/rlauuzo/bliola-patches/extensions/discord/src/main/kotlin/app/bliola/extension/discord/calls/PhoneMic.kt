// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("PhoneMic")

package app.bliola.extension.discord.calls

import android.annotation.TargetApi
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Voice

// Android plays to Bluetooth in media quality (A2DP) only outside call mode, and records from the phone's own
// microphone then. So while the call's route is a headset, Discord's router believes the headset is the call's
// device, and Android has neither the device nor the call mode. The router retries a device it does not get,
// then moves the call to the speaker.
private val lock = Any()

@Volatile
private var phoneMic: Switch? = null
private var heldHeadset: AudioDeviceInfo? = null
private var requestedMode = AudioManager.MODE_NORMAL

fun phoneMicWithBluetooth(switch: Switch) {
    // The requests the patch redirects exist from Android 12 on.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    phoneMic = switch
    // Android routes DM calls itself when Discord reports them as phone calls.
    switch.gated {
        Host.edit(Voice.Session) { if (it.nativePhoneIntegration == true) it.nativePhoneIntegration = false }
        Host.edit(Voice.Ring) { it.nativePhoneIntegration = false }
    }
}

/** The patch calls this in place of [AudioManager.setMode]. */
fun setMode(audio: AudioManager, mode: Int) = synchronized(lock) {
    requestedMode = mode
    if (heldHeadset == null || mode != AudioManager.MODE_IN_COMMUNICATION) audio.mode = mode
}

/** The patch calls this in place of [AudioManager.setCommunicationDevice], which Discord calls from Android 12 on. */
@TargetApi(Build.VERSION_CODES.S)
fun setCommunicationDevice(audio: AudioManager, device: AudioDeviceInfo): Boolean = synchronized(lock) {
    val released = heldHeadset != null
    heldHeadset = device.takeIf { phoneMic?.enabled == true && it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO && audio.playsMediaToBluetooth() }
    if (heldHeadset != null) {
        audio.clearCommunicationDevice()
        audio.mode = AudioManager.MODE_NORMAL
        return true
    }
    if (released) audio.mode = requestedMode
    audio.setCommunicationDevice(device)
}

/** The patch calls this in place of [AudioManager.clearCommunicationDevice], which Discord calls from Android 12 on. */
@TargetApi(Build.VERSION_CODES.S)
fun clearCommunicationDevice(audio: AudioManager) = synchronized(lock) {
    heldHeadset = null
    audio.clearCommunicationDevice()
}

/** The id of the call's device for Discord's router, which Android reports as [id]. */
fun communicationDevice(id: Int): Int = synchronized(lock) { heldHeadset?.id ?: id }

private fun AudioManager.playsMediaToBluetooth() =
    getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP }
