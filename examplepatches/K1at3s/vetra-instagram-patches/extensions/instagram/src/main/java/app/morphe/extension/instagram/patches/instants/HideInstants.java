/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.instants;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;

/**
 * Makes Instagram's Instants check answer "no" while the switch is on, the same answer an account
 * without Instants gets. The check is read on every ask, so turning the switch off restores Instagram's
 * own behaviour.
 */
public final class HideInstants {
    private HideInstants() {}

    public static boolean hide() {
        return SettingsStatus.hideInstants && SharedPref.getBooleanPref(Settings.HIDE_INSTANTS);
    }
}
