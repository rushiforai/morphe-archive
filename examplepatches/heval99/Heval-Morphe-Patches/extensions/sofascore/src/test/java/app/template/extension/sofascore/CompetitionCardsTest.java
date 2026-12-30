package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

public class CompetitionCardsTest {

    /** Stands in for the card enum (R8-renamed in the app; only the names matter). */
    enum Card { HEADER_VIEW, PLAYER_OF_THE_SEASON, PLAYER_OF_THE_SEASON_RACE, TOTW, FEATURED_EVENT, FANTASY_BANNER, FOOTER_VIEW }

    private static List<Object> all() {
        return new ArrayList<Object>(Arrays.asList((Object[]) Card.values()));
    }

    @Test
    public void nothingHiddenAnswersTheSameList() {
        List<Object> cards = all();
        Set<String> none = CompetitionCards.hidden(card -> false);
        assertTrue(none.isEmpty());
        assertSame(cards, CompetitionCards.without(cards, none));
        assertSame(cards, CompetitionCards.without(cards, Collections.singleton("RENAMED_CARD")));
        assertNull(CompetitionCards.without(null, none));
    }

    @Test
    public void hiddenCardsAreDroppedFromACopy() {
        List<Object> cards = all();
        Set<String> hidden = CompetitionCards.hidden(card -> card.equals("player_of_the_season") || card.equals("featured_match"));
        assertEquals(Arrays.<Object>asList(Card.HEADER_VIEW, Card.TOTW, Card.FANTASY_BANNER, Card.FOOTER_VIEW),
            CompetitionCards.without(cards, hidden));
        assertEquals(Card.values().length, cards.size());
    }

    @Test
    public void everySwitchOnKeepsTheHeaderTheFooterAndOtherCards() {
        assertEquals(Arrays.<Object>asList(Card.HEADER_VIEW, Card.FANTASY_BANNER, Card.FOOTER_VIEW),
            CompetitionCards.without(all(), CompetitionCards.hidden(card -> true)));
    }

    @Test
    public void everyCardBelongsToOneSwitch() {
        Set<String> seen = new HashSet<>();
        for (String[] card : CompetitionCards.CARDS) {
            assertTrue(card.length >= 2);
            assertTrue(card[0].matches("[a-z_]+"));
            for (int i = 1; i < card.length; i++) assertTrue(card[i], seen.add(card[i]));
        }
    }
}
