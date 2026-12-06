/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.settings;

@SuppressWarnings("unused")
public final class SettingsUiBridge {
    private SettingsUiBridge() {
    }

    // Replaced at patch time with Sync's native fragment APIs.
    public static void showNative(Object owner, Object dialog) {
        throw new UnsupportedOperationException();
    }
}
