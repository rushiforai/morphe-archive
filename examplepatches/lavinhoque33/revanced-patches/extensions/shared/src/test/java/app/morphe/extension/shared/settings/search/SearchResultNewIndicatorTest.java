/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.search;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.preference.Preference;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.regex.Pattern;

import app.morphe.extension.shared.settings.preference.NewIndicatorSpan;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@SuppressWarnings("deprecation")
public class SearchResultNewIndicatorTest {

    private static final Pattern QUERY = Pattern.compile("hold", Pattern.CASE_INSENSITIVE);

    /** A search item is built once, so its title must follow the dot being removed afterward. */
    @Test
    public void resultTitleLosesTheDotRemovedAfterTheSearchDataWasBuilt() {
        Preference preference = new Preference(RuntimeEnvironment.getApplication());
        preference.setKey("hold_gesture");
        preference.setTitle(NewIndicatorSpan.addTo("Hold gesture", 0xFF1DA1F2));
        BaseSearchResultItem.PreferenceSearchItem item =
                new BaseSearchResultItem.PreferenceSearchItem(preference, "", List.of());

        item.applyHighlighting(QUERY);
        assertTrue(NewIndicatorSpan.isIn(item.highlightedTitle));

        preference.setTitle(NewIndicatorSpan.removeFrom(preference.getTitle()));
        item.applyHighlighting(QUERY);
        assertFalse(NewIndicatorSpan.isIn(item.highlightedTitle));

        item.clearHighlighting();
        assertFalse(NewIndicatorSpan.isIn(item.highlightedTitle));
    }

    @Test
    public void resultTitleGainsADotAddedAfterTheSearchDataWasBuilt() {
        Preference preference = new Preference(RuntimeEnvironment.getApplication());
        preference.setKey("hold_gesture");
        preference.setTitle("Hold gesture");
        BaseSearchResultItem.PreferenceSearchItem item =
                new BaseSearchResultItem.PreferenceSearchItem(preference, "", List.of());

        preference.setTitle(NewIndicatorSpan.addTo(preference.getTitle(), 0xFF1DA1F2));
        item.refreshHighlighting();

        assertTrue(NewIndicatorSpan.isIn(item.highlightedTitle));
    }
}
