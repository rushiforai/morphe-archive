package app.template.extension.scores365;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.junit.Test;

/** Which competition page cards Hide competition cards drops, by the app's card type names. */
public class CompetitionCardsTest {

    private enum Type { CompetitionDetails, FeaturedMatch, TopPlayers, Newcomers, Outright, None }

    private static Map<Integer, Object> cards() {
        Map<Integer, Object> cards = new HashMap<>();
        for (Type type : Type.values()) cards.put(type.ordinal(), type);
        return cards;
    }

    @Test
    public void onlyTheSwitchedOffCardsGo() {
        Map<Integer, Object> cards = cards();
        CompetitionCards.hide(cards, card -> (Type) card, "scores365.hide_competition_card_top_players"::equals);
        Map<Integer, Object> expected = cards();
        expected.remove(Type.TopPlayers.ordinal());
        assertEquals(expected, cards);
    }

    @Test
    public void detailsOddsAndUnknownCardsAlwaysStay() {
        Map<Integer, Object> cards = cards();
        CompetitionCards.hide(cards, card -> (Type) card, id -> true);
        assertEquals(new HashSet<Object>(Arrays.asList(Type.CompetitionDetails, Type.Outright, Type.None)), new HashSet<>(cards.values()));
        assertFalse(CompetitionCards.hides(null, id -> true));
    }
}
