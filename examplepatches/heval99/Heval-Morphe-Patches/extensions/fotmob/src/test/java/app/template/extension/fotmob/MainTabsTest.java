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
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.NEWS, false, true, false, false, MainTabs.MATCHES));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.LEAGUES, false, false, true, false, MainTabs.MATCHES));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.FOLLOWING, true, false, false, true, MainTabs.FOLLOWING));
        // A visible tab, Matches and More are kept.
        assertEquals(MainTabs.LEAGUES, MainTabs.resolveTab(true, MainTabs.LEAGUES, false, true, false, true, MainTabs.MATCHES));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.MATCHES, false, true, true, true, MainTabs.FOLLOWING));
        assertEquals(MainTabs.MORE, MainTabs.resolveTab(true, MainTabs.MORE, false, true, true, true, MainTabs.FOLLOWING));
    }

    @Test
    public void theStartTabOnlyChangesALauncherStartWithoutATab() {
        for (int tab : new int[] {MainTabs.FOLLOWING, MainTabs.LEAGUES, MainTabs.NEWS}) {
            assertEquals(tab, MainTabs.resolveTab(false, 0, true, false, false, false, tab));
            // Not a launcher start (a deep link without a tab).
            assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, false, false, false, false, tab));
            // An intent that names a tab (a notification with matches_time asks for tab 0) is not redirected.
            assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(true, MainTabs.MATCHES, true, false, false, false, tab));
            assertEquals(MainTabs.MORE, MainTabs.resolveTab(true, MainTabs.MORE, true, false, false, false, tab));
        }
        // Stock (no choice) stays on Matches; More is never a start tab.
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, true, false, false, false, MainTabs.MATCHES));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, true, false, false, false, MainTabs.MORE));
        // A chosen tab that is hidden falls back to Matches.
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, true, false, false, true, MainTabs.FOLLOWING));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, true, false, true, false, MainTabs.LEAGUES));
        assertEquals(MainTabs.MATCHES, MainTabs.resolveTab(false, 0, true, true, false, false, MainTabs.NEWS));
        assertEquals(MainTabs.NEWS, MainTabs.resolveTab(false, 0, true, false, true, true, MainTabs.NEWS));
    }

    @Test
    public void theStartTabChoiceKeepsTheFollowingIdAndPicksOneTab() {
        // The Following option is the id of the earlier "Start on Following" switch (saved choices stay).
        assertEquals("fotmob.start_on_following", MainTabs.START_ON_FOLLOWING);
        assertEquals("fotmob.start_on_leagues", MainTabs.START_ON_LEAGUES);
        assertEquals("fotmob.start_on_news", MainTabs.START_ON_NEWS);
        assertEquals(MainTabs.MATCHES, MainTabs.startTab(false, false, false));
        assertEquals(MainTabs.FOLLOWING, MainTabs.startTab(true, false, false));
        assertEquals(MainTabs.LEAGUES, MainTabs.startTab(false, true, false));
        assertEquals(MainTabs.NEWS, MainTabs.startTab(false, false, true));
        assertEquals(MainTabs.FOLLOWING, MainTabs.startTab(true, true, true));
    }

    @Test
    public void onlyTheOnboardingTagsAreDropped() {
        for (String tag : new String[] {"WearOnboardingBottomSheet", "video-onboarding", "onboarding-dialog", "card-offer",
                "pass-map-intro"}) {
            assertTrue(tag, PromptQueue.isOnboardingTag(tag));
        }
        for (String tag : new String[] {"age-gate", "plus-promo-bottom-sheet", "resubscribe-bottom-sheet", "", null}) {
            assertFalse(String.valueOf(tag), PromptQueue.isOnboardingTag(tag));
        }
    }
}
