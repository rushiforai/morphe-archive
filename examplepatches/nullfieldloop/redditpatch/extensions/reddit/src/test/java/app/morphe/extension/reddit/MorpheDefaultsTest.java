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

public class MorpheDefaultsTest {
    @Test
    public void writesOnlyOnFirstLaunchWithMorpheAndNoUserChoice() {
        assertTrue(MorpheDefaults.shouldWrite(false, true, false));
        assertFalse(MorpheDefaults.shouldWrite(true, true, false));
        assertFalse(MorpheDefaults.shouldWrite(false, false, false));
        assertFalse(MorpheDefaults.shouldWrite(false, true, true));
    }

    @Test
    public void recommendsHomeFeedTabs() {
        assertEquals("morphe_home_feed_tabs", MorpheDefaults.RECOMMENDED[0][0]);
        assertEquals("true", MorpheDefaults.RECOMMENDED[0][1]);
        assertEquals("HOME_FEED_TABS", MorpheDefaults.RECOMMENDED[0][2]);
    }

    @Test
    public void navigationBarShowsRefreshAndAnonWithinMorpheLimit() {
        int shown = 0;
        boolean inbox = false;
        for (String tab : MorpheDefaults.RECOMMENDED_NAVIGATION_BAR.split(",")) {
            if (tab.startsWith("-")) continue;
            // Reddit has one of UnifiedInbox / Inbox, never both.
            if (tab.endsWith("Inbox")) { if (inbox) continue; inbox = true; }
            shown++;
        }
        assertTrue("Morphe shows at most 5 tabs", shown <= 5);
        assertTrue(MorpheDefaults.RECOMMENDED_NAVIGATION_BAR.startsWith("Home,Answers,Games,Profile,-"));
    }

    @Test
    public void applyButtonHidesRedditProFromTheSidebar() {
        boolean found = false;
        for (String[] setting : MorpheDefaults.RECOMMENDED_ON_APPLY) {
            assertEquals(3, setting.length);
            assertTrue(setting[0].startsWith("morphe_"));
            if (setting[0].equals("morphe_hide_reddit_pro_shelf")) found = "true".equals(setting[1]);
            if (setting[0].equals("morphe_hide_recently_visited_shelf")) assertEquals("false", setting[1]);
        }
        assertTrue(found);
    }
}
