package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.junit.Test;

public class MatchCardsTest {

    /** Stands in for the Details module enum (R8-renamed in the app; only the names matter). */
    enum Module { EVENT_INFORMATION, PREMATCH_H2H, TEAM_FORM, COMPARE_TEAMS, TENNIS_RANKING, OFFERS_BANNER, TV_CHANNELS }

    private static List<Object> all() {
        return new ArrayList<Object>(Arrays.asList((Object[]) Module.values()));
    }

    @Test
    public void nothingHiddenAnswersTheSameList() {
        List<Object> modules = all();
        Set<String> none = DetailModules.hiddenCards(card -> false);
        assertTrue(none.isEmpty());
        assertSame(modules, DetailModules.withoutModules(modules, false, false, false, none));
    }

    @Test
    public void hiddenCardsDropTheirModulesOnly() {
        Set<String> cards = DetailModules.hiddenCards(card -> card.equals("head_to_head") || card.equals("offer_banners"));
        assertTrue(cards.containsAll(Arrays.asList("PREMATCH_H2H", "OFFERS_BANNER", "PROMOTION_BANNER")));
        List<Object> modules = all();
        List<Object> kept = DetailModules.withoutModules(modules, false, false, false, cards);
        assertEquals(Arrays.<Object>asList(Module.EVENT_INFORMATION, Module.TEAM_FORM, Module.COMPARE_TEAMS,
            Module.TENNIS_RANKING, Module.TV_CHANNELS), kept);
        assertEquals(Module.values().length, modules.size());
    }

    @Test
    public void unknownNamesAreKept() {
        List<Object> modules = all();
        assertSame(modules, DetailModules.withoutModules(modules, false, false, false, Collections.singleton("RENAMED_CARD")));
    }

    @Test
    public void everyCardHasAKeyAndModules() {
        for (String[] card : DetailModules.CARDS) {
            assertTrue(card.length >= 2);
            assertTrue(card[0].matches("[a-z_]+"));
        }
    }
}
