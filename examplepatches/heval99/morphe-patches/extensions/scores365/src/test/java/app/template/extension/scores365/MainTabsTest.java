package app.template.extension.scores365;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import org.junit.Test;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.TestSettings;

/** The pure rules of Hide main tabs: the patch-written id table and the tab-to-switch mapping. */
public class MainTabsTest {

    @Test
    public void parsesThePatchTable() {
        Map<Integer, String> ids = MainTabs.parse("SCORES=2131362384;MEDIA=2131362375;bad;X=;=5;Y=notanumber");
        assertEquals(2, ids.size());
        assertEquals("SCORES", ids.get(2131362384));
        assertEquals("MEDIA", ids.get(2131362375));
    }

    @Test
    public void unpatchedTableIsEmpty() {
        // The stub table() returns "" in a JVM test: nothing is known, so nothing is hidden.
        assertTrue(MainTabs.parse(MainTabs.table()).isEmpty());
    }

    @Test
    public void aFailureShowsOnTheTabsThatAreSwitchedOff() {
        TestSettings.start(new String[] {MainTabs.PICKS}, new String[0], () -> false);
        try {
            MainTabs.reportFailure(new IllegalStateException());
            assertNotNull(HevalSettings.failureOf(MainTabs.PICKS));
            assertNull(HevalSettings.failureOf(MainTabs.NEWS));
        } finally {
            TestSettings.reset();
        }
    }

    @Test
    public void scoresAndMoreNeverHaveASwitch() {
        assertNull(MainTabs.featureOf("SCORES"));
        assertNull(MainTabs.featureOf("MORE"));
        assertNull(MainTabs.featureOf("SOMETHING_NEW"));
        assertNull(MainTabs.featureOf(null));
        assertEquals(MainTabs.NEWS, MainTabs.featureOf("MEDIA"));
        assertEquals(MainTabs.FOLLOWING, MainTabs.featureOf("FOLLOWING"));
        assertEquals(MainTabs.PICKS, MainTabs.featureOf("PICKS"));
        assertEquals(MainTabs.BETTING, MainTabs.featureOf("BETTING_FIFTH_BTN"));
        for (String promo : new String[] {"FIFTH_BTN", "SPECIAL", "SPECIAL_FIFTH"}) {
            assertEquals(MainTabs.PROMOTIONS, MainTabs.featureOf(promo));
        }
    }
}
