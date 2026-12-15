package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

// Pins the pure logic of the 2026-11-29 FotMob switches: the Remote Config override table, the links
// "Open articles in browser" may send to the browser and the Settings rows that get hidden.
public class FotMobIdeasTest {

    @Test
    public void remoteConfigRulesForceOnlyTheListedKeysToFalse() {
        assertEquals("fotmob.hide_betting_content", RemoteConfigRules.featureFor("betting_insight_enabled"));
        assertEquals("fotmob.disable_live_match_notification",
            RemoteConfigRules.featureFor("android_enable_live_update_notifications"));
        assertEquals(0, RemoteConfigRules.valueFor("betting_insight_enabled"));
        assertEquals(0, RemoteConfigRules.valueFor("android_enable_live_update_notifications"));
        // The FotMob+ resubscribe sheet follows the FotMob+ promo popup switch (2026-12-14).
        assertEquals("fotmob.disable_plus_promo_popup", RemoteConfigRules.featureFor("fotmobplus_show_expire_sheet"));
        assertEquals(0, RemoteConfigRules.valueFor("fotmobplus_show_expire_sheet"));
        // Everything else (including version selectors such as enable_totw_v4) stays stock.
        assertNull(RemoteConfigRules.featureFor("enable_totw_v4"));
        assertNull(RemoteConfigRules.featureFor("match_insights_enabled"));
        assertNull(RemoteConfigRules.featureFor(null));
        assertEquals(-1, RemoteConfigRules.valueFor("enable_totw_v4"));
        assertEquals(-1, RemoteConfigRules.valueFor(null));
    }

    @Test
    public void everyRuleHasAUniqueKeyAndABooleanValue() {
        Set<String> keys = new HashSet<>();
        for (String[] rule : RemoteConfigRules.RULES) {
            assertEquals(3, rule.length);
            assertTrue("duplicate key " + rule[0], keys.add(rule[0]));
            assertTrue(rule[1].startsWith("fotmob."));
            assertTrue(rule[2].equals("0") || rule[2].equals("1"));
        }
    }

    @Test
    public void onlyExternalWebLinksGoToTheBrowser() {
        assertTrue(ArticleLinks.isExternalWebUrl("https://www.theguardian.com/football/live"));
        assertTrue(ArticleLinks.isExternalWebUrl("http://example.org/a?b=c"));
        assertTrue(ArticleLinks.isExternalWebUrl("  HTTPS://Example.org/x  "));
        assertFalse(ArticleLinks.isExternalWebUrl(null));
        assertFalse(ArticleLinks.isExternalWebUrl(""));
        assertFalse(ArticleLinks.isExternalWebUrl("javascript:alert(1)"));
        assertFalse(ArticleLinks.isExternalWebUrl("intent://scan/#Intent;scheme=zxing;end"));
        assertFalse(ArticleLinks.isExternalWebUrl("file:///sdcard/x.html"));
        assertFalse(ArticleLinks.isExternalWebUrl("https://"));
        assertFalse(ArticleLinks.isExternalWebUrl("https://exa mple.org"));
        // FotMob's own pages stay in the app.
        assertFalse(ArticleLinks.isExternalWebUrl("https://www.fotmob.com/news/1"));
        assertFalse(ArticleLinks.isExternalWebUrl("https://fotmob.com/"));
        assertTrue(ArticleLinks.isExternalWebUrl("https://notfotmob.com/"));
    }

    @Test
    public void settingsRowsAreResolvedByNameOnTheSettingsScreenOnly() {
        assertTrue(SettingsRows.isSettingsActivity("com.fotmob.android.feature.setting.ui.SettingsActivity"));
        assertFalse(SettingsRows.isSettingsActivity("com.fotmob.android.ui.MainActivity"));
        assertFalse(SettingsRows.isSettingsActivity(null));
        assertEquals(2, SettingsRows.ROWS.length);
        assertEquals("layout_social", SettingsRows.ROWS[0]);
        assertEquals("layout_advertise_with_us", SettingsRows.ROWS[1]);
    }
}
