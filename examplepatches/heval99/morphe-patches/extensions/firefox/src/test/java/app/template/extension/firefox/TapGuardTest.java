package app.template.extension.firefox;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TapGuardTest {
    private final TapGuard guard = new TapGuard();

    @Test public void dropsAQuickSecondTapOnTheSameTab() {
        assertTrue(guard.accept("a", 5000));
        assertFalse(guard.accept("a", 5000));
        assertFalse(guard.accept("a", 5000 + TapGuard.REPEAT_MS - 1));
    }

    @Test public void takesTheNextTabAtOnce() {
        assertTrue(guard.accept("a", 5000));
        assertTrue(guard.accept("b", 5001));
    }

    @Test public void takesATabThatCameBackLater() {
        assertTrue(guard.accept("a", 5000));
        assertTrue(guard.accept("a", 5000 + TapGuard.REPEAT_MS));
    }

    @Test public void takesTheFirstTapAtTimeZero() {
        assertTrue(guard.accept("a", 0));
    }
}
