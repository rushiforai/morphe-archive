/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class PlayMeterTest {
    private final PlayMeter meter = new PlayMeter();

    /** Plays the song from one position to another with a report every second; returns what was counted. */
    private List<String> play(String id, long fromMs, long toMs) {
        List<String> counted = new ArrayList<>();
        for (long position = fromMs; position <= toMs; position += 1_000) {
            String played = meter.sample(id, position);
            if (played != null) counted.add(played);
        }
        return counted;
    }

    @Test public void aSongCountsOnceAfterThirtySecondsWereHeard() {
        assertEquals(List.of(), play("a", 0, 29_000));
        assertEquals(List.of("a"), play("a", 30_000, 30_000));
        assertEquals(List.of(), play("a", 31_000, 240_000));
    }

    @Test public void aPausedSongDoesNotCount() {
        play("a", 0, 10_000);
        for (int second = 0; second < 600; second++) assertEquals(null, meter.sample("a", 10_000));
    }

    @Test public void seekingIsNotListening() {
        play("a", 0, 10_000);
        assertEquals(null, meter.sample("a", 200_000));
        assertEquals(List.of(), play("a", 201_000, 219_000));
        // Ten seconds before the seek and twenty after it.
        assertEquals(List.of("a"), play("a", 220_000, 220_000));
    }

    @Test public void seekingBackBeforeItCountedKeepsWhatWasHeard() {
        play("a", 0, 20_000);
        assertEquals(List.of("a"), play("a", 0, 10_000));
    }

    @Test public void theNextSongStartsFromNothing() {
        assertEquals(List.of(), play("a", 0, 25_000));
        // Its first report may still carry the position of the song before it.
        assertEquals(null, meter.sample("b", 26_000));
        assertEquals(List.of(), play("b", 0, 29_000));
        assertEquals(List.of("b"), play("b", 30_000, 30_000));
    }

    @Test public void aSongThatStartsOverCountsAgain() {
        assertEquals(List.of("a"), play("a", 0, 180_000));
        assertEquals(List.of("a"), play("a", 0, 180_000));
    }

    @Test public void seekingBackInsideACountedSongIsNotASecondPlay() {
        assertEquals(List.of("a"), play("a", 0, 120_000));
        assertEquals(List.of(), play("a", 60_000, 180_000));
    }

    @Test public void noSongIsNeverCounted() {
        assertEquals(List.of(), play("", 0, 120_000));
    }
}
