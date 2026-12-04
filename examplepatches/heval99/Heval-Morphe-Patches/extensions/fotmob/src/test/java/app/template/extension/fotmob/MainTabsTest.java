package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Pins which bottom tabs can be hidden, the fallback tab and the start tab, and the prompt tags that
// "Hide onboarding sheets" drops.
public class MainTabsTest {

    @Test
    public void onlyNewsLeaguesAndFollowingCanBeHidden() {
        assertFalse(MainTabs.hideable(MainTabs.MATCHES));
        assertTrue(MainTabs.hideable(MainTabs.NEWS));
        assertTrue(MainTabs.hideable(MainTabs.LEAGUES));
        assertTrue(MainTabs.hideable(MainTabs.FOLLOWING));
        assertFalse(MainTabs.hideable(MainTabs.MORE));
        // Even with every switch on, Matches and More stay.
        assertFalse(MainTabs.hidden(MainTabs.MATCHES, true, true, true));
        assertFalse(MainTabs.hidden(MainTabs.MORE, true, true, true));
    }

    @Test
    public void tabItemNamesFollowTheTabNumbers() {
        assertEquals("navigation_matches", MainTabs.ITEM_NAMES[MainTabs.MATCHES]);
        assertEquals("navigation_news", MainTabs.ITEM_NAMES[MainTabs.NEWS]);
        assertEquals("navigation_leagues", MainTabs.ITEM_NAMES[MainTabs.LEAGUES]);
        assertEquals("navigation_favorites", MainTabs.ITEM_NAMES[MainTabs.FOLLOWING]);
        assertEquals("navigation_more", MainTabs.ITEM_NAMES[MainTabs.MORE]);
    }

    @Test
    public void aRequestedHiddenTabFallsBackToMatches() {
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.NEWS, false, true, false, false, false));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.LEAGUES, false, false, true, false, false));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.FOLLOWING, true, false, false, true, true));
        // A visible tab, Matches and More are kept.
        assertEquals(MainTabs.LEAGUES, MainTabs.resolveTab(true, MainTabs.LEAGUES, false, true, false, true, false));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.MATCHES, false, true, true, true, true));
        assertEquals(MainTabs.MORE, MainTabs.resolveTab(true, MainTabs.MORE, false, true, true, true, true));
    }

    @Test
    public void startOnFollowingOnlyChangesALauncherStartWithoutATab() {
        assertEquals(MainTabs.FOLLOWING, MainTabs.resolveTab(false, 0, true, false, false, false, true));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, true, false, false, false, false));
        // Not a launcher start (a deep link without a tab), or Following is hidden.
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, false, false, false, false, true));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, true, false, false, true, true));
        // An intent that names a tab (a notification with matches_time asks for tab 0) is not redirected.
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.MATCHES, true, false, false, false, true));
        assertEquals(MainTabs.NEWS, MainTabs.resolveTab(true, MainTabs.NEWS, true, false, false, false, true));
    }

    @Test
    public void onlyTheOnboardingTagsAreDropped() {
        for (String tag : new String[] {"WearOnboardingBottomSheet", "video-onboarding", "onboarding-dialog", "card-offer"}) {
            assertTrue(tag, PromptQueue.isOnboardingTag(tag));
        }
        for (String tag : new String[] {"age-gate", "plus-promo-bottom-sheet", "resubscribe-bottom-sheet", "", null}) {
            assertFalse(String.valueOf(tag), PromptQueue.isOnboardingTag(tag));
        }
    }
}
