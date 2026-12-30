package app.template.extension.monefy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ForegroundTest {
    private final Foreground foreground = new Foreground();
    private final Object main = new Object();
    private final Object search = new Object();

    @Test
    public void leavingTheAppCounts() {
        foreground.resumed(main);
        foreground.paused(main);
        assertTrue(foreground.leftOnStop(false));
    }

    @Test
    public void anotherScreenOfTheAppDoesNot() {
        foreground.resumed(main);
        foreground.paused(main);
        foreground.resumed(search);
        assertFalse(foreground.leftOnStop(false));
        foreground.paused(search);
        foreground.resumed(main);
        assertFalse(foreground.leftOnStop(false));
    }

    @Test
    public void aRotationDoesNot() {
        foreground.resumed(main);
        foreground.paused(main);
        assertFalse(foreground.leftOnStop(true));
    }

    @Test
    public void worksWhenTheFirstResumeWasMissed() {
        foreground.paused(main);
        assertTrue(foreground.leftOnStop(false));
    }
}
