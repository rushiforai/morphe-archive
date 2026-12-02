/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.shared.settings.search;

import android.preference.Preference;

import androidx.annotation.Nullable;

/**
 * Runs the change listener that a preference already has, then the listener of the settings search.
 * <p>
 * The search is set up after the screens, so setting its listener on the preference would replace the one
 * of the screen, such as the SponsorBlock rows that apply their change to the player.
 */
@SuppressWarnings("deprecation")
final class ChainedPreferenceChangeListener implements Preference.OnPreferenceChangeListener {

    @Nullable
    private final Preference.OnPreferenceChangeListener ownListener;
    private final Preference.OnPreferenceChangeListener searchListener;

    private ChainedPreferenceChangeListener(@Nullable Preference.OnPreferenceChangeListener ownListener,
                                            Preference.OnPreferenceChangeListener searchListener) {
        this.ownListener = ownListener;
        this.searchListener = searchListener;
    }

    /**
     * Sets a listener on the preference that runs its current listener before {@code searchListener}.
     * Calling this again, as the search data is collected again, replaces the previous search listener.
     */
    static void install(Preference preference, Preference.OnPreferenceChangeListener searchListener) {
        Preference.OnPreferenceChangeListener current = preference.getOnPreferenceChangeListener();
        if (current instanceof ChainedPreferenceChangeListener chained) {
            current = chained.ownListener;
        }

        preference.setOnPreferenceChangeListener(new ChainedPreferenceChangeListener(current, searchListener));
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (ownListener != null && !ownListener.onPreferenceChange(preference, newValue)) {
            return false;
        }

        return searchListener.onPreferenceChange(preference, newValue);
    }
}
