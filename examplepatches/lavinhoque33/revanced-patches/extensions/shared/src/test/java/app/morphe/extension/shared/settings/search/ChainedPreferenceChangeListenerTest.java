/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.shared.settings.search;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.preference.ListPreference;
import android.preference.Preference;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ChainedPreferenceChangeListenerTest {

    private final List<String> calls = new ArrayList<>();

    private ListPreference preferenceWithOwnListener(boolean ownResult) {
        ListPreference preference = new ListPreference(RuntimeEnvironment.getApplication());
        preference.setOnPreferenceChangeListener((changed, newValue) -> {
            calls.add("own");
            return ownResult;
        });
        return preference;
    }

    private Preference.OnPreferenceChangeListener searchListener(String name) {
        return (changed, newValue) -> {
            calls.add(name);
            return true;
        };
    }

    @Test
    public void thePreferenceKeepsItsOwnListenerWhenTheSearchSetsUp() {
        ListPreference preference = preferenceWithOwnListener(true);

        ChainedPreferenceChangeListener.install(preference, searchListener("search"));
        boolean accepted = preference.getOnPreferenceChangeListener().onPreferenceChange(preference, "LEFT");

        assertTrue(accepted);
        assertEquals(List.of("own", "search"), calls);
    }

    @Test
    public void aChangeTheOwnListenerRefusesDoesNotReachTheSearch() {
        ListPreference preference = preferenceWithOwnListener(false);

        ChainedPreferenceChangeListener.install(preference, searchListener("search"));
        boolean accepted = preference.getOnPreferenceChangeListener().onPreferenceChange(preference, "LEFT");

        assertFalse(accepted);
        assertEquals(List.of("own"), calls);
    }

    @Test
    public void settingUpTheSearchAgainRunsTheOwnListenerOnceAndTheNewSearchListener() {
        ListPreference preference = preferenceWithOwnListener(true);

        ChainedPreferenceChangeListener.install(preference, searchListener("first search"));
        ChainedPreferenceChangeListener.install(preference, searchListener("second search"));
        preference.getOnPreferenceChangeListener().onPreferenceChange(preference, "LEFT");

        assertEquals(List.of("own", "second search"), calls);
    }

    @Test
    public void aPreferenceWithoutAListenerOnlyRunsTheSearch() {
        ListPreference preference = new ListPreference(RuntimeEnvironment.getApplication());

        ChainedPreferenceChangeListener.install(preference, searchListener("search"));
        boolean accepted = preference.getOnPreferenceChangeListener().onPreferenceChange(preference, "LEFT");

        assertTrue(accepted);
        assertEquals(List.of("search"), calls);
    }
}
