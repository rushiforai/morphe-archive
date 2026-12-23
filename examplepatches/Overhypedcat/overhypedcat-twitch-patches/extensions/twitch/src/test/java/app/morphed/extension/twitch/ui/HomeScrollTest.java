package app.morphed.extension.twitch.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HomeScrollTest {
    @Test
    public void aJumpInAListBeingScrolledIsAnAnswerToIt() {
        assertTrue(HomeScroll.answers(false, true, 0));
        assertTrue(HomeScroll.answers(false, true, HomeScroll.ANSWER_MS - 1));
    }

    @Test
    public void aListAtRestTakesTheJump() {
        assertFalse(HomeScroll.answers(false, true, HomeScroll.ANSWER_MS));
    }

    @Test
    public void anotherListTakesTheJump() {
        assertFalse(HomeScroll.answers(false, false, 0));
    }

    @Test
    public void anAnimatedScrollToTheTopGoesThrough() {
        assertFalse(HomeScroll.answers(true, true, 0));
    }
}
