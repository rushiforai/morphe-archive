/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.captions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.TimeZone;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketStrings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketCaptionTagsTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void useEnglish() {
        LocketStrings.setLanguage(LocketStrings.LANG_EN);
        prefs = new InMemorySharedPreferences();
        LocketCaptionTags.setPreferencesForTest(prefs);
        LocketCaptionTags.resetInMemoryForTest();
    }

    @AfterEach
    void tearDown() {
        LocketCaptionTags.resetForTest();
    }

    @Test
    void fillsTimeDateAndStreakAtFixedZone() {
        long millis = Instant.parse("2024-01-02T03:04:05Z").toEpochMilli();
        assertEquals("03:04 · 02/01/2024 · 365 days",
                LocketCaptionTags.fillAt("{time} · {date} · {streak}", millis, 365,
                        TimeZone.getTimeZone("UTC")));
        assertEquals("03:04 / 02/01/2024 / ?",
                LocketCaptionTags.fillAt("{time} / {date} / {streak}", millis, 0,
                        TimeZone.getTimeZone("UTC")));
        assertNull(LocketCaptionTags.fillAt(null, millis, 1, TimeZone.getTimeZone("UTC")));
    }

    @Test
    void fillsSongArtistAndAlbumAtFixedZone() {
        long millis = Instant.parse("2024-01-02T03:04:05Z").toEpochMilli();
        assertEquals("Song - Artist · Album",
                LocketCaptionTags.fillAt("{song} - {artist} · {album}", millis, 1,
                        "Song", "Artist", "Album", TimeZone.getTimeZone("UTC")));
        assertEquals(" -  · ",
                LocketCaptionTags.fillAt("{song} - {artist} · {album}", millis, 1,
                        "", "", "", TimeZone.getTimeZone("UTC")));
    }

    @Test
    void detectsEveryDynamicPlaceholder() {
        assertTrue(LocketCaptionTags.hasPlaceholder("hi {battery}"));
        assertTrue(LocketCaptionTags.hasPlaceholder("{time}"));
        assertTrue(LocketCaptionTags.hasPlaceholder("on {date}"));
        assertTrue(LocketCaptionTags.hasPlaceholder("{streak} days"));
        assertTrue(LocketCaptionTags.hasPlaceholder("{song} - {artist}"));
        assertTrue(LocketCaptionTags.hasPlaceholder("{album}"));
        assertFalse(LocketCaptionTags.hasPlaceholder("plain caption"));
        assertFalse(LocketCaptionTags.hasPlaceholder(null));
    }

    @Test
    void formatsUnknownAndKnownStreak() {
        assertEquals("?", LocketCaptionTags.formatStreak(0));
        assertEquals("365 days", LocketCaptionTags.formatStreak(365));
    }

    @Test
    void snapshotStaysStableForSameDraftAndRefreshesForNewDraft() {
        LocketCaptionTags.handleCaptureState(true, "draft-1", 1_000L, 5L);
        assertEquals(1_000L, LocketCaptionTags.activeMillisForTest());
        assertEquals(5L, LocketCaptionTags.activeStreakForTest());

        LocketCaptionTags.handleCaptureState(false, null, 2_000L, 7L);
        assertEquals(-1L, LocketCaptionTags.activeMillisForTest());

        // Reopening the same draft keeps the original capture values.
        LocketCaptionTags.handleCaptureState(true, "draft-1", 3_000L, 8L);
        assertEquals(1_000L, LocketCaptionTags.activeMillisForTest());
        assertEquals(5L, LocketCaptionTags.activeStreakForTest());

        // A retake while still reviewing is a new draft and gets fresh values.
        LocketCaptionTags.handleCaptureState(true, "draft-2", 4_000L, 10L);
        assertEquals(4_000L, LocketCaptionTags.activeMillisForTest());
        assertEquals(10L, LocketCaptionTags.activeStreakForTest());
    }

    @Test
    void savedDraftReloadRestoresSnapshotAcrossRestart() {
        LocketCaptionTags.handleCaptureState(true, "draft-live", 1_111L, 12L);
        LocketCaptionTags.onDraftSaved("saved-record");
        LocketCaptionTags.handleCaptureState(false, null, 5_000L, 20L);

        // Simulate process restart: in-memory state gone, persisted preferences remain.
        LocketCaptionTags.resetInMemoryForTest();
        LocketCaptionTags.onDraftReloaded("draft-reloaded", "saved-record");
        LocketCaptionTags.handleCaptureState(true, "draft-reloaded", 9_999L, 99L);
        assertEquals(1_111L, LocketCaptionTags.activeMillisForTest());
        assertEquals(12L, LocketCaptionTags.activeStreakForTest());

        // Unknown saved drafts fall back to the current capture values.
        LocketCaptionTags.handleCaptureState(false, null, 5_000L, 20L);
        LocketCaptionTags.onDraftReloaded("draft-unknown", "missing-record");
        LocketCaptionTags.handleCaptureState(true, "draft-unknown", 6_000L, 30L);
        assertEquals(6_000L, LocketCaptionTags.activeMillisForTest());
        assertEquals(30L, LocketCaptionTags.activeStreakForTest());
    }
}
