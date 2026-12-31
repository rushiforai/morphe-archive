package io.github.jibrilfr.truequeue.extension.queue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ListeningTest {

    private static final long MINUTE = 60_000, HOUR = 60 * MINUTE;
    private static final long START = 1_000 * HOUR;

    private final Listening listening = new Listening();

    @Test
    public void theAbsenceStartsWhenTheMusicStops() {
        listening.update(true, START);
        assertFalse("still playing", listening.isAway(START + 5 * HOUR, 2 * HOUR));

        listening.update(false, START + 5 * HOUR);
        assertFalse(listening.isAway(START + 7 * HOUR - 1, 2 * HOUR));
        assertTrue(listening.isAway(START + 7 * HOUR, 2 * HOUR));
        assertFalse("never", listening.isAway(START + 900 * HOUR, Long.MAX_VALUE));
    }

    @Test
    public void onlyMusicEndsTheAbsence() {
        listening.restore(START);
        // The app opens, loads, and tells that it is paused.
        assertFalse(listening.update(false, START + 3 * HOUR));
        assertEquals(START, listening.lastHeard());
        assertTrue(listening.isAway(START + 3 * HOUR, 2 * HOUR));

        final long back = START + 3 * HOUR;
        assertTrue(listening.update(true, back));
        assertFalse(listening.isAway(back + Listening.START_PERIOD, 2 * HOUR));
    }

    @Test
    public void theQueueCanArriveALittleAfterTheMusic() {
        listening.restore(START);
        final long back = START + 3 * HOUR;
        listening.update(true, back);
        assertTrue(listening.isAway(back + 100, 2 * HOUR));
        assertFalse("a shorter absence", listening.isAway(back + 100, 4 * HOUR));
        assertEquals("the same absence", START, listening.absenceStart(back + 100));

        // The song loads again.
        listening.update(false, back + 200);
        listening.update(true, back + 900);
        assertTrue(listening.isAway(back + 1000, 2 * HOUR));
        assertFalse(listening.isAway(back + Listening.START_PERIOD, 2 * HOUR));
    }

    @Test
    public void withoutAKnownTimeThereIsNoAbsence() {
        assertFalse(listening.isAway(START, 2 * HOUR));
    }

    @Test
    public void theTimeIsSavedOnChangesAndEveryMinute() {
        assertTrue(listening.update(true, START));
        assertFalse(listening.update(true, START + 1000));
        assertTrue(listening.update(true, START + MINUTE));
        assertTrue(listening.update(false, START + MINUTE + 1000));
        assertFalse(listening.update(false, START + 2 * HOUR));
    }

    @Test
    public void aClockThatGoesBackIsNotAnAbsence() {
        listening.restore(START);
        assertFalse(listening.isAway(START - 10 * HOUR, 2 * HOUR));
    }
}
