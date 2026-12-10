package app.morphed.extension.twitch.adblock;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AdCountdownTest {
    @Test
    public void countsDownToTheAdsEndByTheClock() {
        AdCountdown c = new AdCountdown();
        c.told(62_000, 0);
        assertEquals("Ad ends in 1:02", c.text(0));
        assertEquals("Ad ends in 1:01", c.text(1_000));
        assertEquals("Ad ends in 0:01", c.text(61_500));
        assertEquals("past its count it waits for the stream", "Ad over, waiting for the stream", c.text(62_000));
    }

    @Test
    public void aNewCountWithinASegmentOrSoIsNotNewsARealChangeIsTaken() {
        AdCountdown c = new AdCountdown();
        c.told(30_000, 0);
        c.told(27_500, 0); // 2.5 s shorter: the playlist's unevenness
        assertEquals("Ad ends in 0:30", c.text(0));
        c.told(30_900, 0); // 0.9 s longer
        assertEquals("Ad ends in 0:30", c.text(0));
        c.told(31_000, 0); // a second longer: taken (the count mustn't end before the ad)
        assertEquals("Ad ends in 0:31", c.text(0));
        c.told(20_000, 0); // the break's next ad told shorter: taken
        assertEquals("Ad ends in 0:20", c.text(0));
    }

    @Test
    public void anEndNotGivenKeepsTheRunningCountOrSaysItWaitsForIt() {
        AdCountdown c = new AdCountdown();
        c.told(Long.MIN_VALUE, 0);
        assertEquals("Waiting for the ad to end", c.text(0));
        assertEquals(-1, c.nextTick(0));
        c.told(10_000, 0);
        c.told(Long.MIN_VALUE, 1_000);
        assertEquals("Ad ends in 0:09", c.text(1_000));
        c.clear();
        assertEquals("Waiting for the ad to end", c.text(1_000));
    }

    @Test
    public void ticksAtTheNextSecond() {
        AdCountdown c = new AdCountdown();
        c.told(10_000, 0);
        assertEquals(1_005, c.nextTick(0));
        assertEquals(305, c.nextTick(700));
        assertEquals(-1, c.nextTick(10_000));
    }
}
