/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.backup;

/** Keep the service namespace and Android account type together. Declaration order is preference. */
enum MicroGProvider {
    MORPHE("app.morphe"),
    REVANCED("app.revanced");

    final String accountType;
    final String packageName;

    MicroGProvider(String accountType) {
        this.accountType = accountType;
        this.packageName = accountType + ".android.gms";
    }

    static MicroGProvider select(boolean modernEnabled, boolean legacyEnabled) {
        if (modernEnabled) return MORPHE;
        return legacyEnabled ? REVANCED : null;
    }
}
