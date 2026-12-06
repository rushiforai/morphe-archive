/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit;

import app.mix.extension.syncforreddit.settings.SyncPreferences;

public final class CurrentAccount {
    private CurrentAccount() {}

    public static String name() {
        String name = SyncPreferences.global().getString("username", "Logged out");
        return name == null || name.isEmpty() || "Logged out".equalsIgnoreCase(name) ? null : name;
    }
}
