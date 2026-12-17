/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SearchQueryPrivacyTest {
    @Test
    public void savedQueryAndEditsStayLocalUntilTheFieldIsCleared() {
        SearchQueryPrivacy privacy = new SearchQueryPrivacy();
        // Saved state and old history do not say which model originally handled the query.
        privacy.protect();
        privacy.onQueryChanged("saved settings query", false);
        assertFalse(privacy.mayShare());

        privacy.onQueryChanged("saved settings query amended after restart", false);
        assertFalse(privacy.mayShare());

        privacy.onQueryChanged("", false);
        privacy.onQueryChanged("unrelated fresh query", false);
        assertTrue(privacy.mayShare());
    }

    @Test
    public void turningOffOnDeviceSearchDoesNotReleaseTheCurrentDraft() {
        SearchQueryPrivacy privacy = new SearchQueryPrivacy();
        privacy.onQueryChanged("private draft", true);
        assertFalse(privacy.mayShare());

        privacy.onQueryChanged("private draft", false);
        assertFalse(privacy.mayShare());

        privacy.reset();
        privacy.onQueryChanged("new search after reopening", false);
        assertTrue(privacy.mayShare());
    }
}
