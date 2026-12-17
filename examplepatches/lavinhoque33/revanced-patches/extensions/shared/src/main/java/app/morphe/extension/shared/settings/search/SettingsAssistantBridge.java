/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import android.app.Activity;

/** The optional assistant patch supplies the attach implementation in the APK. */
final class SettingsAssistantBridge {
    private SettingsAssistantBridge() {
    }

    static void attach(Activity activity, BaseSearchViewController controller) {
        // No assistant DEX is present unless the patch replaces this method body.
    }
}
