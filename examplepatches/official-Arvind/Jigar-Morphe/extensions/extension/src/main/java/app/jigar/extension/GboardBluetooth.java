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

import java.util.function.Supplier;

/**
 * Gboard: dictation through a Bluetooth headset's microphone whenever one is connected.
 *
 * Gboard already asks Android which input devices exist (its dictation audio class) and validates the headset
 * itself; what it cannot do without being told is decide. This class answers that question: when a headset with a
 * microphone is connected and the Jigar switch is on, the answer is "use Bluetooth" no matter what Gboard's own
 * setting says, and when it disconnects the original answer comes back.
 *
 * Car kits are skipped on purpose: their microphone sits across the cabin, so dictation through one is worse than
 * the phone's own microphone.
 */
public final class GboardBluetooth {
    /** Jigar Morphe -> Keyboard -> Bluetooth microphone. */
    public static final String SWITCH = "gboard_bluetooth_mic";

    private GboardBluetooth() {
    }

    private static long lastReport = 0L;

    /** Called where Gboard asks its own setting: returns the original answer unless a headset is connected. */
    public static Object use(Supplier<?> setting) {
        Object answer = null;
        try {
            boolean on = JigarSwitches.imo(SWITCH, true);
            boolean headset = on && connected();
            if (headset) answer = Boolean.TRUE;
            report(on, headset, answer == null ? "gboad's own setting" : "bluetooth");
        } catch (Throwable ignored) {
            // Fall through to Gboard's own answer.
        }
        if (answer != null) return answer;
        return setting == null ? Boolean.FALSE : setting.get();
    }

    /** Proves in the diagnostic report what the switch and the devices were at the moment dictation asked. */
    private static void report(boolean on, boolean headset, String chosen) {
        long now = System.currentTimeMillis();
        if (now - lastReport < 4000L) return;
        lastReport = now;
        JigarLog.debug("gboard bluetooth: switch=" + on + " headset=" + headset + " chose=" + chosen
                + " inputs=" + describe());
    }

    /** Every input device Gboard could pick, so a wrong pick is visible in the report. */
    private static String describe() {
        Context context = JigarLog.application();
        if (context == null) return "no context";
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audio == null) return "no audio manager";
        AudioDeviceInfo[] devices = audio.getDevices(AudioManager.GET_DEVICES_INPUTS);
        if (devices == null) return "no devices";
        StringBuilder out = new StringBuilder();
        for (AudioDeviceInfo device : devices) {
            if (out.length() > 0) out.append(',');
            out.append(device.getType()).append(':').append(device.getProductName());
        }
        return out.toString();
    }

    /** True when an input device with a microphone over Bluetooth is attached and it is not a car kit. */
    static boolean connected() {
        Context context = JigarLog.application();
        if (context == null) return false;
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audio == null) return false;
        AudioDeviceInfo[] devices = audio.getDevices(AudioManager.GET_DEVICES_INPUTS);
        if (devices == null) return false;
        for (AudioDeviceInfo device : devices) {
            int type = device.getType();
            boolean bluetooth = type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                    || (Build.VERSION.SDK_INT >= 31 && type == 26 /* TYPE_BLE_HEADSET */);
            if (!bluetooth) continue;
            CharSequence name = device.getProductName();
            if (name != null && isCar(name.toString())) continue;
            JigarLog.debug("gboard bluetooth mic available: " + name);
            return true;
        }
        return false;
    }

    /** Car kits name themselves; Gboard skips them too, for the same reason. */
    private static boolean isCar(String name) {
        String lower = name.toLowerCase();
        return lower.contains("car") || lower.contains("auto") || lower.contains("vehicle");
    }
}
