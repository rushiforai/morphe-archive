/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import static app.morphe.extension.shared.settings.BaseSettings.SETTINGS_SEARCH_ENTRIES;
import static app.morphe.extension.shared.settings.BaseSettings.SETTINGS_SEARCH_HISTORY;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SettingsSearchSubmissionTest {
    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        SETTINGS_SEARCH_HISTORY.save(true);
        SETTINGS_SEARCH_ENTRIES.resetToDefault();
    }

    @Test
    public void submittingInBothModesUpdatesRecentsWithoutSharingOnDeviceQueries() {
        SearchQueryPrivacy privacy = new SearchQueryPrivacy();
        BaseSearchViewController.submitSearchQuery(" navigation ", false, privacy, query -> { });
        BaseSearchViewController.submitSearchQuery("caption style", true, privacy,
                query -> assertFalse(privacy.mayShare()));

        assertEquals("caption style\nnavigation", storedHistory());

        BaseSearchViewController.submitSearchQuery("navigation", true, privacy, query -> { });

        assertEquals("navigation\ncaption style", storedHistory());
    }

    @Test
    public void onDeviceHistoryDoesNotLeaveWithExportedSettings() {
        BaseSearchViewController.submitSearchQuery("caption style", true, new SearchQueryPrivacy(), query -> { });
        assertEquals("caption style", storedHistory());

        SETTINGS_SEARCH_HISTORY.save(false);
        String exportedSettings = Setting.exportToJson(null);

        assertTrue(exportedSettings.contains("settings_search_history"));
        assertFalse(exportedSettings.contains("caption style"));
    }

    @Test
    public void disabledHistoryDoesNotPreventAssistantSubmission() {
        SETTINGS_SEARCH_HISTORY.save(false);
        List<String> submittedQueries = new ArrayList<>();
        BaseSearchViewController.submitSearchQuery("caption style", true, new SearchQueryPrivacy(),
                submittedQueries::add);

        assertEquals(List.of("caption style"), submittedQueries);
        assertEquals("", storedHistory());
    }

    @Test
    public void blankSubmissionDoesNotReplaceRecentsOrStartAssistant() {
        SearchQueryPrivacy privacy = new SearchQueryPrivacy();
        BaseSearchViewController.submitSearchQuery("captions", false, privacy, query -> { });
        BaseSearchViewController.submitSearchQuery("  ", true, privacy, query -> fail("Blank query reached assistant"));

        assertEquals("captions", storedHistory());
    }

    private static String storedHistory() {
        return Setting.preferences.getString(SETTINGS_SEARCH_ENTRIES.key, "");
    }
}
