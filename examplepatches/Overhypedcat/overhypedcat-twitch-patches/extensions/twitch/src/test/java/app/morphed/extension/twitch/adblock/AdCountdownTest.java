package app.morphed.extension.twitch.adblock;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AdCountdownTest {
    @Test
    public void countsDownToTheAdsEndByTheClock() {
        AdCountdown count = new AdCountdown();
        count.told(62_000, 0);
        assertEquals("ad ends in 1:02", count.text(0));
        assertEquals("ad ends in 0:32", count.text(30_000));
        assertEquals("ad ending, the stream is coming back", count.text(62_000));
    }

    @Test
    public void itNeverGoesUp() {
        AdCountdown count = new AdCountdown();
        count.told(30_000, 0);
        count.told(40_000, 2_000); // (a poll says longer: the count stays)
        assertEquals("ad ends in 0:28", count.text(2_000));
        count.told(29_000, 2_000); // (a little shorter: the playlist's unevenness, no jump)
        assertEquals("ad ends in 0:28", count.text(2_000));
        count.told(10_000, 4_000); // (much shorter: a real correction, down)
        assertEquals("ad ends in 0:10", count.text(4_000));
    }

    @Test
    public void pastItsEndItStaysAStateUntilCleared() {
        AdCountdown count = new AdCountdown();
        count.told(5_000, 0);
        count.told(20_000, 6_000); // (the ad's still on past the count: no new number)
        assertEquals("ad ending, the stream is coming back", count.text(6_000));
        assertEquals(-1, count.nextTick(6_000));
        count.clear();
        count.told(20_000, 7_000);
        assertEquals("ad ends in 0:20", count.text(7_000));
    }

    @Test
    public void anEndNotGivenKeepsTheRunningCountOrSaysItWaitsForIt() {
        AdCountdown count = new AdCountdown();
        count.told(Long.MIN_VALUE, 0);
        assertEquals("waiting for the ad to end", count.text(0));
        count.told(20_000, 0);
        count.told(Long.MIN_VALUE, 5_000);
        assertEquals("ad ends in 0:15", count.text(5_000));
    }

    @Test
    public void ticksAtTheNextWholeSecond() {
        AdCountdown count = new AdCountdown();
        count.told(10_500, 0);
        assertEquals(505, count.nextTick(0));
    }
}
