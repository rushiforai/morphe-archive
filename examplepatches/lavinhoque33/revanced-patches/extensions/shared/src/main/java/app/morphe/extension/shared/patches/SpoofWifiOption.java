/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.patches;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.Utils;

/**
 * The in-app switch of the "Wi-Fi spoofing option" patch.
 */
public final class SpoofWifiOption {
    private static volatile Boolean enabled;

    private SpoofWifiOption() {}

    /**
     * Fixed by the first call that can read settings, so a network callback is unregistered the same way it was
     * registered. A changed switch applies after the app restarts. Earlier calls get the stock behavior.
     */
    public static boolean isEnabled() {
        Boolean value = enabled;
        if (value == null) {
            if (!Utils.isContextSet()) {
                return false;
            }
            enabled = value = BaseSettings.SPOOF_WIFI.get();
        }
        return value;
    }
}
