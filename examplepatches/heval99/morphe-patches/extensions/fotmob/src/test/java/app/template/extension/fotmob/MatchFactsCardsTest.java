package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

// Pins "Hide match facts cards": a hidden object card becomes null, a hidden list card an empty list,
// a shown or missing card stays as it is, and every switch has its own id.
public class MatchFactsCardsTest {

    @Test
    public void aHiddenCardBecomesNullAndAHiddenListEmpty() {
        Object card = new Object();
        assertNull(MatchFactsCards.card(card, true));
        assertSame(card, MatchFactsCards.card(card, false));
        assertNull(MatchFactsCards.card(null, true));

        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Object hidden = MatchFactsCards.list(list, true);
        assertTrue(hidden instanceof List && ((List<?>) hidden).isEmpty());
        assertSame(list, MatchFactsCards.list(list, false));
        assertNull(MatchFactsCards.list(null, true));
    }

    @Test
    public void everyCardHasItsOwnSwitch() {
        String[] ids = {
            MatchFactsCards.HIGHLIGHTS, MatchFactsCards.STORIES, MatchFactsCards.INSIGHTS,
            MatchFactsCards.PLAYER_OF_THE_MATCH, MatchFactsCards.PREVIEW_ARTICLES, MatchFactsCards.REVIEW_ARTICLE,
            MatchFactsCards.POLL, MatchFactsCards.STADIUM, MatchFactsCards.REFEREE, MatchFactsCards.TV,
            MatchFactsCards.RELATED_NEWS,
        };
        Set<String> unique = new HashSet<>();
        for (String id : ids) {
            assertTrue(id, id.startsWith("fotmob.hide_facts_"));
            assertTrue("duplicate " + id, unique.add(id));
        }
        assertEquals(11, unique.size());
    }
}
