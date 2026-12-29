package me.toidicakhia.extension.locket.displaytime;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PostCaptureTimeTest {
    private static final class MemoryStore implements PostCaptureTimeSettings.Store {
        boolean hasEpoch;
        boolean enabled;
        long epoch;
        int writes;
        MemoryStore(boolean hasEpoch, boolean enabled, long epoch) {
            this.hasEpoch = hasEpoch;
            this.enabled = enabled;
            this.epoch = epoch;
        }
        @Override public Boolean readEnabled() { return enabled; }
        @Override public long readEpochSeconds() { return epoch; }
        @Override public boolean hasEpochSeconds() { return hasEpoch; }
        @Override public void write(boolean value, long seconds) {
            enabled = value;
            epoch = seconds;
            hasEpoch = true;
            writes++;
        }
    }

    private MemoryStore store;

    @BeforeEach
    void setUp() {
        PostCaptureTimeSettings.resetForTest();
        store = new MemoryStore(true, false, 1_700_000_000L);
        PostCaptureTimeSettings.initialize(null);
        PostCaptureTimeSettings.replaceStoreForTest(store);
    }

    @AfterEach void tearDown() { PostCaptureTimeSettings.resetForTest(); }

    @Test void pastAndFutureEpochAreStrictSupportedValues() {
        assertEquals(-2_208_988_800L, PostCaptureTimeMath.parseEpochSeconds("-2208988800"));
        assertEquals(4_102_444_800L, PostCaptureTimeMath.parseEpochSeconds("+4102444800"));
        assertEquals(0L, PostCaptureTimeMath.parseEpochSeconds("000"));
        assertEquals(4_102_444_800L,
                PostCaptureTimeMath.parseLocalDateTime("2100-01-01 00:00", ZoneId.of("UTC")));
        assertEquals(-2_208_988_800L,
                PostCaptureTimeMath.parseLocalDateTime("1900-01-01 00:00", ZoneId.of("UTC")));
        assertEquals("2100-01-01 00:00",
                PostCaptureTimeMath.formatLocalEditor(4_102_444_800L, ZoneId.of("UTC")));
        assertTrue(PostCaptureTimeMath.previewDate(4_102_444_800L, ZoneId.of("UTC")).contains("2100"));
    }

    @Test void overflowInvalidInputAndLocalCalendarErrorsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.checkedInstant(Instant.MAX.getEpochSecond()));
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.checkedInstant(Instant.MIN.getEpochSecond()));
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.parseEpochSeconds("9223372036854775807"));
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.parseEpochSeconds("-9223372036854775808"));
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.parseEpochSeconds("1700000000000ms"));
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.parseEpochSeconds("9223372036854775808"));
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.parseEpochSeconds("1700000000.7"));
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.parseLocalDateTime("2100-02-29 12:00", ZoneId.of("UTC")));
        assertThrows(IllegalArgumentException.class, () -> PostCaptureTimeMath.parseLocalDateTime("2026-03-08 02:30", ZoneId.of("America/New_York")));
        assertEquals("2024-01-01 00:00", PostCaptureTimeMath.formatLocalEditor(1704067200L, ZoneId.of("UTC")));
    }

    @Test void offAlwaysReturnsOriginalObjectAndSavedValueIsIndependent() {
        Instant first = Instant.ofEpochSecond(-2_208_988_800L);
        Instant second = Instant.ofEpochSecond(4_102_444_800L);
        PostCaptureTimeSettings.saveEpochSeconds(4_102_444_800L);
        assertSame(first, PostCaptureTimeBridge.captureTime(first));
        PostCaptureTimeSettings.markPatchApplied();
        assertSame(first, PostCaptureTimeBridge.captureTime(first));
        assertTrue(PostCaptureTimeSettings.setEnabled(true));
        Instant firstCopy = Instant.ofEpochSecond(-2_208_988_800L);
        Instant replacement = PostCaptureTimeBridge.captureTime(first);
        assertNotSame(first, replacement);
        assertNotSame(replacement, PostCaptureTimeBridge.captureTime(replacement));
        assertEquals(replacement, PostCaptureTimeBridge.captureTime(replacement));
        assertEquals(4_102_444_800L, replacement.getEpochSecond());
        assertEquals(-2_208_988_800L, first.getEpochSecond());
        assertEquals(-2_208_988_800L, firstCopy.getEpochSecond());
        assertFalse(PostCaptureTimeSettings.snapshot().epochSeconds == first.getEpochSecond());
        assertTrue(PostCaptureTimeSettings.setEnabled(false));
        assertSame(first, PostCaptureTimeBridge.captureTime(first));
        assertSame(second, PostCaptureTimeBridge.captureTime(second));
        PostCaptureTimeSettings.reset();
        assertSame(first, PostCaptureTimeBridge.captureTime(first));
        assertSame(second, PostCaptureTimeBridge.captureTime(second));
    }

    @Test void persistedStateSurvivesReloadAndRejectsCorruptDataFailClosed() {
        PostCaptureTimeSettings.reset();
        PostCaptureTimeSettings.replaceStoreForTest(store);
        int revision = PostCaptureTimeSettings.captureTimeRevision();
        PostCaptureTimeSettings.saveEpochSeconds(4_102_444_800L);
        PostCaptureTimeSettings.setEnabled(true);
        assertTrue(store.hasEpoch);
        assertEquals(4_102_444_800L, store.epoch);
        assertTrue(store.writes >= 2);
        assertNotEquals(revision, PostCaptureTimeSettings.captureTimeRevision());
        PostCaptureTimeSettings.resetForTest();
        PostCaptureTimeSettings.replaceStoreForTest(store);
        assertEquals(4_102_444_800L, PostCaptureTimeSettings.snapshot().epochSeconds);
        PostCaptureTimeSettings.markPatchApplied();
        assertTrue(PostCaptureTimeSettings.isActive());

        PostCaptureTimeSettings.resetForTest();
        PostCaptureTimeSettings.replaceStoreForTest(new MemoryStore(true, true, Long.MAX_VALUE));
        Instant original = Instant.ofEpochSecond(123L);
        assertFalse(PostCaptureTimeSettings.setEnabled(true));
        PostCaptureTimeSettings.markPatchApplied();
        assertSame(original, PostCaptureTimeBridge.captureTime(original));
        assertSame(original, PostCaptureTimeBridge.captureTime(original));
    }

    @Test void disclosureCannotMistakeLocalValueForServerTruth() {
        assertTrue(PostCaptureTimeSettings.disclosure().contains("real server timestamp"));
        assertTrue(PostCaptureTimeSettings.disclosure().contains("does not alter the actual capture time"));
        assertTrue(PostCaptureTimeSettings.disclosure().contains("No upload"));
        assertTrue(PostCaptureTimeSettings.disclosure().contains("device clock"));
    }
}
