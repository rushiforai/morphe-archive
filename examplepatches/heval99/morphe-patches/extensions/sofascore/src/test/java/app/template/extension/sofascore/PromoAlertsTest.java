package app.template.extension.sofascore;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The pure rule of the promo alerts, the Details module and quick link filters, and the tip answers. */
public class PromoAlertsTest {

    private static String push(String target) {
        return "{\"id\":1,\"open\":{\"target\":\"" + target + "\",\"id\":5},\"title\":\"x\"}";
    }

    @Test
    public void promoTargetsAreBlocked() {
        String[] targets = {
            "subscriptions", "survey", "ticket-selection", "weekly-challenge-leaderboard", "fantasy-competition",
            "fantasy-competition-create", "sofascore-season", "featured-tournament", "historical-season",
            "pots-highest-rating", "pots-most-awards", "pots-top-leagues",
        };
        for (String target : targets) assertTrue(target, PromoAlerts.blocksPush(push(target)));
    }

    @Test
    public void matchAndLinkTargetsPass() {
        for (String target : new String[] {"details", "highlights", "lineups", "url", "login", ""}) {
            assertFalse(target, PromoAlerts.blocksPush(push(target)));
        }
    }

    @Test
    public void messagesWithoutAPromoPayloadPass() {
        assertFalse(PromoAlerts.blocksPush((String) null));
        assertFalse(PromoAlerts.blocksPush(""));
        assertFalse(PromoAlerts.blocksPush("not json"));
        assertFalse(PromoAlerts.blocksPush("{\"title\":\"x\"}"));
        assertFalse(PromoAlerts.blocksPush("{\"open\":\"subscriptions\"}"));
        assertFalse(PromoAlerts.blocksPush("{\"open\":{}}"));
    }

    private enum Module { TV_CHANNELS, PREDICTIONS, TEAM_FORM, MATCH_INFO, STATISTICS_SUMMARY }

    private static java.util.List<Object> modules() {
        return new java.util.ArrayList<Object>(java.util.Arrays.asList((Object[]) Module.values()));
    }

    @Test
    public void modulesAreDroppedByNameAndReason() {
        java.util.List<Object> all = modules();
        // Nothing on: the very same list.
        assertTrue(DetailModules.withoutModules(all, false, false, false) == all);
        assertTrue(DetailModules.withoutModules(all, false, false, true) != all);
        assertTrue(DetailModules.withoutModules(all, true, false, false)
            .equals(java.util.Arrays.asList(Module.PREDICTIONS, Module.TEAM_FORM, Module.MATCH_INFO, Module.STATISTICS_SUMMARY)));
        assertTrue(DetailModules.withoutModules(all, false, true, false)
            .equals(java.util.Arrays.asList(Module.TV_CHANNELS, Module.TEAM_FORM, Module.MATCH_INFO, Module.STATISTICS_SUMMARY)));
        assertTrue(DetailModules.withoutModules(all, false, false, true)
            .equals(java.util.Arrays.asList(Module.TV_CHANNELS, Module.PREDICTIONS, Module.MATCH_INFO)));
        assertTrue(DetailModules.withoutModules(all, true, true, true)
            .equals(java.util.Arrays.asList(Module.MATCH_INFO)));
        // The input is never changed.
        assertTrue(all.size() == 5);
        // A list with nothing to drop comes back as it is.
        java.util.List<Object> plain = new java.util.ArrayList<Object>(java.util.Arrays.asList((Object) Module.MATCH_INFO));
        assertTrue(DetailModules.withoutModules(plain, true, true, true) == plain);
        assertTrue(DetailModules.withoutModules(null, true, true, true) == null);
    }

    @Test
    public void thePeriodScoreTableIsASpoilerModule() {
        // TABLE_VIEW holds every sport's period score table (baseball and ice hockey included).
        assertTrue(DetailModules.dropsModule("TABLE_VIEW", false, false, true));
        assertFalse(DetailModules.dropsModule("TABLE_VIEW", true, true, false));
        assertFalse(DetailModules.hidesMediaBanner(null));
        assertFalse(DetailModules.hidesMediaBanner(new Object()));
    }

    @Test
    public void quickLinksAreDroppedByName() {
        assertTrue(DetailModules.dropsQuickLink("TV_SCHEDULE", true, false));
        assertFalse(DetailModules.dropsQuickLink("TV_SCHEDULE", false, true));
        assertTrue(DetailModules.dropsQuickLink("PICKEM", false, true));
        assertFalse(DetailModules.dropsQuickLink("PICKEM", true, false));
        assertFalse(DetailModules.dropsQuickLink("DROPPING_ODDS", true, true));
        assertFalse(DetailModules.dropsQuickLink("POTS", true, true));
        assertFalse(DetailModules.dropsQuickLink(null, true, true));
    }

    @Test
    public void tipsAreStockWhileTheSwitchIsOff() {
        // HevalSettings answers false without an app: stock values pass through.
        assertTrue(SofascoreControls.tipWanted(true));
        assertFalse(SofascoreControls.tipWanted(false));
    }

    @Test
    public void spoilerModulesStayWhenTheSwitchesAreOff() {
        // No settings engine: the master and match page switches read false, so nothing is marked.
        assertFalse(SpoilerFree.marksPage(null, null));
        assertFalse(SpoilerFree.marksPage(new Object(), null));
    }

    @Test
    public void newPromoKeysHaveSwitches() {
        // Removed 2026-12-14 (over or already covered): no switch any more.
        for (String removed : new String[] {"featured_tournament_afcon_tab_enabled", "featured_tournament_popular_players_enabled",
                "show_world_cup_calendar", "should_show_world_cup", "nba_banner", "promotion_sfl", "promotion_utr"}) {
            assertTrue(removed, SofascoreControls.promoSectionFeature(removed) == null);
        }
        assertTrue("sofascore.hide_popup_translate".equals(SofascoreControls.promoSectionFeature("chat_translate_showDialog")));
        assertTrue("sofascore.hide_promo_air_cash".equals(SofascoreControls.promoStringFeature("air_cash_promotion")));
        assertTrue("sofascore.hide_popup_sign_in".equals(SofascoreControls.promoStringFeature("social_sign_in_prompt_countries")));
        assertTrue(SofascoreControls.promoStringFeature("social_enabled") == null);
        assertTrue(SofascoreControls.promoSectionFeature("social_enabled") == null);
    }
}
