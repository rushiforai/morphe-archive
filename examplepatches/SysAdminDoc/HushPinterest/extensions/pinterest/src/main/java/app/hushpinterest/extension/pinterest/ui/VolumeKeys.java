/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.app.Activity;
import android.view.KeyEvent;

import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Volume buttons change pins (#48). With the switch on and a pin's page in front, volume down goes
 * to the next pin and volume up to the one before, the way the pin page arrows do, and the volume
 * stays as it was. View does the same in its own window. Everywhere else, and with the switch off
 * or Hush paused, the buttons change the volume as always.
 */
public final class VolumeKeys {
    private VolumeKeys() {}

    static final String FAMILY = FamilyNames.SWIPE_TO_CLOSE_PINS;
    /** What a hook answers for a key it took: no key code is below zero. */
    static final int TAKEN = -1;

    /** Buttons whose press went to a pin page, so their release goes there too. Main thread only. */
    private static final Set<Integer> HELD = new HashSet<>();

    /** True when the buttons change pins: their hooks went in and their switch is on. */
    public static boolean on() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.VOLUME_KEYS.installed()
                    && Settings.VOLUME_KEYS_CHANGE_PINS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "volume buttons switch read", failure);
            return false;
        }
    }

    /** 1 for volume down (the next pin), -1 for volume up (the one before), 0 for any other key. */
    public static int direction(int code) {
        if (code == KeyEvent.KEYCODE_VOLUME_DOWN) return 1;
        if (code == KeyEvent.KEYCODE_VOLUME_UP) return -1;
        return 0;
    }

    /**
     * Injected first in the onKeyDown of Pinterest's base activity. [TAKEN] when a pin page in
     * [activity] took the press, otherwise [code] unchanged, which Pinterest's own code goes on with.
     */
    public static int down(@Nullable Activity activity, int code, @Nullable KeyEvent event) {
        try {
            int direction = direction(code);
            if (direction == 0) return code;
            HookStatus.invoked(FAMILY);
            if (event != null && event.getRepeatCount() > 0) return HELD.contains(code) ? TAKEN : code;
            // A new press: a release the app never saw doesn't carry over to it.
            HELD.remove(code);
            if (!on()) return code;
            PinPageArrows.Arrows front = PinPageArrows.inFront(activity);
            if (front == null) {
                // #67: tells a press that found no pin page from one with the switch off.
                HookStatus.counted(FAMILY, "volume button found no pin page");
                return code;
            }
            HELD.add(code);
            front.step(direction);
            HookStatus.counted(FAMILY, "volume button changed the pin");
            return TAKEN;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "volume button on a pin page", failure);
            return code;
        }
    }

    /**
     * Injected first in the base activity's onKeyUp: the release of a press a pin page took goes
     * nowhere else while the buttons still change pins. With the switch gone off since the press,
     * Pinterest gets the release as usual.
     */
    public static int up(@Nullable Activity activity, int code, @Nullable KeyEvent event) {
        try {
            return direction(code) != 0 && HELD.remove(code) && on() ? TAKEN : code;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "volume button release on a pin page", failure);
            return code;
        }
    }
}
