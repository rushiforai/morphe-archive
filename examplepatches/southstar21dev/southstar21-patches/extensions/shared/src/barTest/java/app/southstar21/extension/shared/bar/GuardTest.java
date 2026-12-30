package app.southstar21.extension.shared.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class GuardTest {
    private final List<Throwable> told = new ArrayList<>();
    private final Guard guard = new Guard(told::add);

    @Test
    public void onlyTheFirstErrorIsTold() {
        assertFalse(guard.broken());
        Error first = new NoSuchFieldError("first");
        guard.caught(first);
        guard.caught(new IllegalStateException("second"));
        assertTrue(guard.broken());
        assertEquals(1, told.size());
        assertSame(first, told.get(0));
    }

    @Test
    public void aBarTakenAwayTellsNothingMore() {
        guard.close();
        assertTrue(guard.broken());
        guard.caught(new IllegalStateException("late"));
        assertTrue(told.isEmpty());
    }

    /** A bar in a window: how often it was asked, and what it does then. */
    private static final class Bar implements Guard.Frame {
        boolean host = true;
        int frames;
        Runnable does = () -> { };

        @Override
        public boolean there() {
            return host;
        }

        @Override
        public boolean beforeFrame() {
            frames++;
            does.run();
            return false;
        }
    }

    /** Taken down by the app in a pre-draw of its own, Android still calls the bar's for that frame. */
    @Test
    public void aBarTakenDownWithinAFrameSitsItOut() {
        Bar bar = new Bar();
        assertFalse(guard.frame(bar));
        guard.close();
        bar.host = false;
        assertTrue(guard.frame(bar));
        assertEquals(1, bar.frames);
        assertTrue(told.isEmpty());
    }

    @Test
    public void aBarWithoutAHostWaitsForOne() {
        Bar bar = new Bar();
        bar.host = false;
        assertTrue(guard.frame(bar));
        assertEquals(0, bar.frames);
        assertFalse(guard.broken());
        bar.host = true;
        assertFalse(guard.frame(bar));
        assertEquals(1, bar.frames);
    }

    @Test
    public void anErrorBeforeAFrameEndsTheBarAndLetsTheFrameThrough() {
        Bar bar = new Bar();
        bar.does = () -> {
            throw new IllegalStateException("broken");
        };
        assertTrue(guard.frame(bar));
        assertTrue(guard.frame(bar));
        assertEquals(1, bar.frames);
        assertEquals(1, told.size());
    }

    @Test
    public void takenDownByItselfWithinAFrameTellsNothing() {
        Bar bar = new Bar();
        bar.does = () -> {
            guard.close();
            throw new NullPointerException("gone");
        };
        assertTrue(guard.frame(bar));
        assertTrue(told.isEmpty());
    }
}
