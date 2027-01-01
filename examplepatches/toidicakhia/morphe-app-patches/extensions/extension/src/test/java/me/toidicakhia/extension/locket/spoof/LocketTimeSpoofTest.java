package me.toidicakhia.extension.locket.spoof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketTimeSpoofTest {

    private static final long SPOOFED_MILLIS = 1_798_607_640_000L;

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        setPrefs(prefs);
        LocketSettings.markTimeSpoofPatchApplied();
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), false).apply();
        prefs.edit()
                .putBoolean(LocketSettings.TIME_SPOOF_ENABLED.key(), true)
                .putLong(LocketSettings.TIME_SPOOF_MILLIS.key(), SPOOFED_MILLIS)
                .apply();
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketSettings.unmarkApplied("timeSpoof");
        setPrefs(null);
    }

    @Test
    void clockAndInstantHelpersFollowTheFrozenTime() {
        Instant expected = Instant.ofEpochMilli(SPOOFED_MILLIS);
        assertEquals(SPOOFED_MILLIS, LocketSpoofs.nowMillis());
        assertEquals(expected, LocketSpoofs.nowInstant());
        assertEquals(expected, LocketSpoofs.spoofInstant(Instant.EPOCH));
        assertEquals(expected, LocketSpoofs.clockUTC().instant());
        assertEquals(expected, LocketSpoofs.clockDefaultZone().instant());
        Clock utc = LocketSpoofs.clockUTC();
        assertEquals(ZoneOffset.UTC, utc.getZone());
        assertEquals(expected, utc.withZone(ZoneOffset.ofHours(7)).instant());
        assertEquals(
                expected.atZone(ZoneId.systemDefault()).toLocalDate(),
                LocketSpoofs.nowLocalDate());
        assertEquals(
                expected.atZone(ZoneId.systemDefault()),
                LocketSpoofs.nowZonedDateTime());
    }

    @Test
    void helpersFallBackToTheSystemClockWhenDisabledOrUnset() {
        long before = System.currentTimeMillis();
        prefs.edit().putBoolean(LocketSettings.TIME_SPOOF_ENABLED.key(), false).apply();
        long afterDisable = LocketSpoofs.nowMillis();
        assertTrue(afterDisable >= before && afterDisable <= System.currentTimeMillis());
        Instant original = Instant.ofEpochMilli(123L);
        assertSame(original, LocketSpoofs.spoofInstant(original));
        assertTrue(LocketSpoofs.nowInstant().toEpochMilli() >= before);
        assertTrue(LocketSpoofs.clockUTC().instant().toEpochMilli() >= before);

        prefs.edit()
                .putBoolean(LocketSettings.TIME_SPOOF_ENABLED.key(), true)
                .putLong(LocketSettings.TIME_SPOOF_MILLIS.key(), 0L)
                .apply();
        assertTrue(LocketSpoofs.nowMillis() >= before);
        assertTrue(LocketSpoofs.clockUTC().instant().toEpochMilli() >= before);
    }

    private static void setPrefs(SharedPreferences prefs) throws Exception {
        ReflectField f = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        f.set(null, prefs);
    }
}
