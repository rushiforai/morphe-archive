package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

// The pure paths of the Facts, team widget and bracket helpers: no match, unmarked or unreadable
// input and a tie that cannot be read all leave the stock value alone and never throw. The hidden
// path needs the settings engine (Android), so it is checked by the smoke test's bytecode asserts.
public class SpoilerFreeFactsTest {

    /** A tie with one List field of legs, like PlayOffMatchups. */
    @SuppressWarnings("unused")
    private static final class Tie {
        private final List<Object> legs = new ArrayList<>();
    }

    /** A tie that has no List field at all. */
    @SuppressWarnings("unused")
    private static final class NoLegs {
        private final int a = 1;
    }

    /** A tie with two List fields: ambiguous, so unreadable. */
    @SuppressWarnings("unused")
    private static final class TwoLists {
        private final List<Object> a = new ArrayList<>();
        private final List<Object> b = new ArrayList<>();
    }

    @Before
    public void reset() {
        SpoilerFailures.reset();
    }

    @Test
    public void cardsAndListsPassThroughWithoutAMatch() {
        Object card = new Object();
        assertSame(card, SpoilerFree.factsCard(card, null));
        assertNull(SpoilerFree.factsCard(null, null));
        List<Object> list = Collections.singletonList("x");
        assertSame(list, SpoilerFree.factsList(list, null));
        assertNull(SpoilerFree.factsList(null, new Object()));
    }

    @Test
    public void factsRuleIsFalseWithoutAMatch() {
        assertEquals(false, SpoilerFree.hidesFacts(null));
    }

    @Test
    public void bracketScoreIsKeptWhenNothingIsHidden() {
        assertEquals("2", SpoilerFree.maskBracketScore("2", null));
        assertEquals("2", SpoilerFree.maskBracketScore("2", new Tie()));
    }

    @Test
    public void bracketScoreIsKeptWhenTheLegsCannotBeRead() {
        // No List field, or two of them: unreadable, so the stock score stays and nothing throws.
        assertEquals("2", SpoilerFree.maskBracketScore("2", new NoLegs()));
        assertEquals("2", SpoilerFree.maskBracketScore("2", new TwoLists()));
        assertEquals("2", SpoilerFree.maskBracketScore("2", "not a tie"));
    }

    @Test
    public void composeBracketIsShownWhenNothingIsHidden() {
        assertEquals(false, SpoilerFree.hidesBracketScore(null));
        assertEquals(false, SpoilerFree.hidesBracketScore(new Tie()));
        assertEquals(false, SpoilerFree.hidesBracketScore(new NoLegs()));
    }

    @Test
    public void resultWordIsKeptWithoutAMatch() {
        assertEquals("won", SpoilerFree.resultTextInLists("won", null));
        assertNull(SpoilerFree.resultTextInLists(null, new Object()));
    }

    @Test
    public void teamWidgetScoreIsKeptWithoutAMatch() {
        assertEquals("3", SpoilerFree.maskScoreInTeamWidget("3", null));
    }

    @Test
    public void formLineSearchAndPreviousMatchAreKeptWithoutAMark() {
        assertEquals("2 - 1", SpoilerFree.maskScoreInLists("2 - 1", null));
        assertNull(SpoilerFree.matchInTeamWidget(null));
        assertNull(SpoilerFree.scoreInSearch(null, "1", "47", null));
        // No settings engine here: whether the match is marked is unknown, so its score stays.
        Integer score = 2;
        assertSame(score, SpoilerFree.scoreInSearch(score, "1", "47", null));
        assertSame(score, SpoilerFree.scoreInSearch(score, null, "not a number", null));
    }
}
