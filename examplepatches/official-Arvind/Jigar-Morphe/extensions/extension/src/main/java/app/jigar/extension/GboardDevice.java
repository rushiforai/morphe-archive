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

import android.os.Build;

import java.lang.reflect.Field;

/**
 * Gboard: tells Google's servers this phone is a Pixel 9 Pro. Writing Tools and Rambler are switched on per device
 * model on Google's side; Gboard sends Build.MODEL and friends with those requests. Only Gboard's own process sees
 * the new values: the phone, banking apps and Play keep the real model.
 */
public final class GboardDevice {
    public static final String SWITCH = "gboard_pixel_device";
    private static volatile boolean done;

    private GboardDevice() {}

    /** Called when Gboard's keyboard service starts, before it talks to Google. */
    public static void apply() {
        if (done) return;
        done = true;
        try {
            if (!JigarSwitches.imo(SWITCH, true)) return;
            set(Build.class, "MANUFACTURER", "Google");
            set(Build.class, "BRAND", "google");
            set(Build.class, "MODEL", "Pixel 9 Pro");
            set(Build.class, "DEVICE", "caiman");
            set(Build.class, "PRODUCT", "caiman");
            set(Build.class, "HARDWARE", "caiman");
            set(Build.class, "FINGERPRINT", "google/caiman/caiman:15/AP4A.250205.002/12821496:user/release-keys");
            JigarLog.debug("gboard device = Pixel 9 Pro");
        } catch (Throwable error) {
            JigarLog.error(null, "Gboard device check failed", error);
        }
    }

    private static void set(Class<?> type, String name, String value) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
