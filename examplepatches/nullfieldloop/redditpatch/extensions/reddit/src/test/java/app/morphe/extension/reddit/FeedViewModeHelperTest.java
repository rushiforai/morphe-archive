/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Test;

public class FeedViewModeHelperTest {
    @After
    public void reset() {
        FeedViewModeHelper.reset();
    }

    @Test
    public void usesPatchDefaultUntilAModeIsSeen() {
        assertEquals("CLASSIC", FeedViewModeHelper.defaultViewMode("CLASSIC"));
    }

    @Test
    public void newSessionFallsBackToTheLastSeenMode() {
        // Logged-in session reads the user's Card choice...
        FeedViewModeHelper.rememberViewMode("CARD");
        // ...an empty Incognito store then falls back to it instead of the patch default.
        assertEquals("CARD", FeedViewModeHelper.defaultViewMode("CLASSIC"));

        FeedViewModeHelper.rememberViewMode("CLASSIC");
        assertEquals("CLASSIC", FeedViewModeHelper.defaultViewMode("CARD"));
    }

    @Test
    public void ignoresBlankModes() {
        FeedViewModeHelper.rememberViewMode("CARD");
        FeedViewModeHelper.rememberViewMode(" ");
        FeedViewModeHelper.rememberViewMode(null);
        assertEquals("CARD", FeedViewModeHelper.defaultViewMode("CLASSIC"));
    }
}
