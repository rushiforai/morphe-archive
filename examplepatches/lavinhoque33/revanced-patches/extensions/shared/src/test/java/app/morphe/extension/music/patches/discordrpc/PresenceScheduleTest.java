/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

import static app.morphe.extension.music.patches.discordrpc.PresenceSchedule.MAX_DEFER_MS;
import static app.morphe.extension.music.patches.discordrpc.PresenceSchedule.MIN_INTERVAL_MS;
import static app.morphe.extension.music.patches.discordrpc.PresenceSchedule.SETTLE_MS;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PresenceScheduleTest {
    private static final long NOW = 1_000_000;
    private static final long NEVER_SENT = 0;

    @Test
    public void aChangeWaitsForTheStateToSettle() {
        assertEquals(SETTLE_MS, PresenceSchedule.delayMs(NOW, NOW, NOW, NEVER_SENT));
        assertEquals(SETTLE_MS - 500, PresenceSchedule.delayMs(NOW + 500, NOW, NOW, NEVER_SENT));
    }

    @Test
    public void aSettledStateIsSentNow() {
        assertEquals(0, PresenceSchedule.delayMs(NOW + SETTLE_MS, NOW, NOW, NEVER_SENT));
        assertEquals(0, PresenceSchedule.delayMs(NOW + SETTLE_MS + 1_000, NOW, NOW, NEVER_SENT));
    }

    @Test
    public void everyNewChangeRestartsTheSettleTime() {
        // A run of skips, one every second, is still settling after the third one.
        final long lastChange = NOW + 2_000;
        assertEquals(SETTLE_MS, PresenceSchedule.delayMs(lastChange, NOW, lastChange, NEVER_SENT));
    }

    @Test
    public void aStateThatKeepsChangingIsSentAfterTheMaximumDelay() {
        final long now = NOW + MAX_DEFER_MS;
        // The newest change is right now, but the oldest one waited long enough.
        assertEquals(0, PresenceSchedule.delayMs(now, NOW, now, NEVER_SENT));
        assertEquals(1_000, PresenceSchedule.delayMs(now - 1_000, NOW, now - 1_000, NEVER_SENT));
    }

    @Test
    public void updatesAreNeverCloserThanTheMinimumInterval() {
        final long lastSent = NOW - 1_000;
        // Settled long ago, but the last update was only a second ago.
        assertEquals(MIN_INTERVAL_MS - 1_000, PresenceSchedule.delayMs(NOW, NOW - 20_000, NOW - 20_000, lastSent));
        assertEquals(0, PresenceSchedule.delayMs(NOW + MIN_INTERVAL_MS, NOW - 20_000, NOW - 20_000, lastSent));
    }

    @Test
    public void theIntervalAndTheSettleTimeAddNoDelayTogether() {
        // The later of the two wins, they do not add up.
        final long lastSent = NOW - 4_000;
        assertEquals(SETTLE_MS, PresenceSchedule.delayMs(NOW, NOW, NOW, lastSent));
        assertEquals(MIN_INTERVAL_MS - 4_000, PresenceSchedule.delayMs(NOW, NOW - 1_900, NOW - 1_900, lastSent));
    }

    @Test
    public void anUpdateThatIsNoPlaybackChangeOnlyWaitsForTheInterval() {
        assertEquals(0, PresenceSchedule.intervalDelayMs(NOW, NEVER_SENT));
        assertEquals(MIN_INTERVAL_MS - 1_000, PresenceSchedule.intervalDelayMs(NOW, NOW - 1_000));
        assertEquals(0, PresenceSchedule.intervalDelayMs(NOW, NOW - MIN_INTERVAL_MS - 1));
    }
}
