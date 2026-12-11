/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RAllFeedHelperTest {
    @Test
    public void preservesNonPopularTabTitles() {
        assertEquals("Home", RAllFeedHelper.resolveTabTitle("Home", new Object()));
        assertEquals("Latest", RAllFeedHelper.resolveTabTitle("Latest", null));
    }

    /** Mirrors HomePagerScreenTabUiModel's obfuscated tab-id field. */
    static final class FakeTab {
        final String a;
        FakeTab(String id) { this.a = id; }
    }

    @Test
    public void detectsRAllTabByIdAndRemembersOtherTabs() {
        assertEquals("home", RAllFeedHelper.tabId(new FakeTab("home")));
        assertTrue(RAllFeedHelper.isRAllTab(new FakeTab("popular")));
        assertFalse(RAllFeedHelper.isRAllTab(new FakeTab("home")));
        assertFalse(RAllFeedHelper.maybeOpenTrueRAll(null, null, new FakeTab("news")));
    }
}
