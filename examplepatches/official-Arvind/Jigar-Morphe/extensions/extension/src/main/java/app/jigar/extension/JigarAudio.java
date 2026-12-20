/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;

/**
 * Gboard: a connected Bluetooth headset's microphone records the dictation.
 *
 * Gboard decides which microphone to use from its own preference, and on this build that preference is never read on
 * the voice path at all (its own setting is simply not consulted), so the switch had nothing to answer. Jigar routes
 * the microphone at the system level instead: when a dictation starts and a headset with a microphone is connected,
 * it becomes the communication device, and when the dictation ends the phone's own microphone comes back.
 *
 * Car kits are skipped: their microphone is across the cabin, and dictation through one is worse than the phone's.
 */
public final class JigarAudio {
    /** Jigar Morphe -> Keyboard -> Bluetooth microphone. */
    public static final String SWITCH = "gboard_bluetooth_mic";

    private static volatile AudioDeviceInfo chosen;

    private JigarAudio() {
    }

    /** A dictation is starting: hand the microphone to the headset if one is connected. */
    public static void start() {
        try {
            if (!JigarSwitches.imo(SWITCH, true)) return;
            AudioManager audio = audio();
            if (audio == null) return;
            AudioDeviceInfo headset = headset(audio);
            if (headset == null) {
                JigarLog.debug("gboard bluetooth: no headset with a microphone is connected");
                return;
            }
            if (Build.VERSION.SDK_INT < 31) {
                JigarLog.debug("gboard bluetooth: routing needs Android 12 or newer");
                return;
            }
            boolean routed = audio.setCommunicationDevice(headset);
            chosen = routed ? headset : null;
            JigarLog.debug("gboard bluetooth: routed dictation to " + headset.getProductName() + " = " + routed);
        } catch (Throwable error) {
            JigarLog.error(null, "gboard bluetooth: routing failed", error);
        }
    }

    /** The dictation ended: the phone's own microphone comes back. */
    public static void end() {
        try {
            if (chosen == null) return;
            AudioManager audio = audio();
            if (audio == null) return;
            if (Build.VERSION.SDK_INT >= 31) audio.clearCommunicationDevice();
            JigarLog.debug("gboard bluetooth: dictation microphone back to the phone");
            chosen = null;
        } catch (Throwable ignored) {
            // The system does this by itself when the recording stops.
        }
    }

    private static AudioManager audio() {
        Context context = JigarLog.application();
        if (context == null) return null;
        return (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    /** The first connected headset input that is not a car kit. */
    private static AudioDeviceInfo headset(AudioManager audio) {
        AudioDeviceInfo[] devices = audio.getDevices(AudioManager.GET_DEVICES_INPUTS);
        if (devices == null) return null;
        for (AudioDeviceInfo device : devices) {
            int type = device.getType();
            boolean bluetooth = type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                    || (Build.VERSION.SDK_INT >= 31 && type == 26 /* TYPE_BLE_HEADSET */);
            if (!bluetooth) continue;
            CharSequence name = device.getProductName();
            String label = name == null ? "" : name.toString();
            String lower = label.toLowerCase();
            if (lower.contains("car") || lower.contains("auto") || lower.contains("vehicle")) continue;
            return device;
        }
        return null;
    }
}
