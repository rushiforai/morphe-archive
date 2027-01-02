package me.toidicakhia.extension.locket.extra;

import java.lang.reflect.Field;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocketMotionPhotoModeTest {
    private static final String[] FEATURES = {"motionPhotoStill", "motionPhotoVideo"};
    private final InMemorySharedPreferences prefs = new InMemorySharedPreferences();
    private Field cache;
    private Object previous;

    @BeforeEach
    void bind() throws ReflectiveOperationException {
        cache = LocketPreferences.class.getDeclaredField("cachedPreferences");
        cache.setAccessible(true);
        previous = cache.get(null);
        cache.set(null, prefs);
        for (String feature : FEATURES) LocketSettings.markApplied(feature);
    }

    @AfterEach
    void unbind() throws ReflectiveOperationException {
        cache.set(null, previous);
        for (String feature : FEATURES) LocketSettings.unmarkApplied(feature);
    }

    @Test
    void legacyStillWinsWithoutWrites() {
        seedBoth();
        assertEquals(LocketMotionPhotoMode.STILL, LocketMotionPhotoMode.current());
        assertTrue(LocketSettings.MOTION_PHOTO_STILL.get());
        assertTrue(LocketSettings.MOTION_PHOTO_VIDEO.get());
    }

    @Test
    void switchesModes() {
        seedBoth();
        LocketMotionPhotoMode.VIDEO.save(null);
        assertFalse(LocketSettings.MOTION_PHOTO_STILL.get());
        assertTrue(LocketSettings.MOTION_PHOTO_VIDEO.get());
        LocketMotionPhotoMode.DEFAULT.save(null);
        assertFalse(LocketSettings.MOTION_PHOTO_STILL.get());
        assertFalse(LocketSettings.MOTION_PHOTO_VIDEO.get());
    }

    @Test
    void ignoresUnavailableOverrides() {
        LocketSettings.unmarkApplied("motionPhotoStill");
        seedBoth();
        assertFalse(LocketMotionPhotoMode.STILL.isAvailable());
        LocketMotionPhotoMode.STILL.save(null);
        assertTrue(LocketSettings.MOTION_PHOTO_STILL.get());
        assertTrue(LocketSettings.MOTION_PHOTO_VIDEO.get());
        LocketMotionPhotoMode.DEFAULT.save(null);
        assertTrue(LocketSettings.MOTION_PHOTO_STILL.get());
        assertFalse(LocketSettings.MOTION_PHOTO_VIDEO.get());
        assertEquals(LocketMotionPhotoMode.DEFAULT, LocketMotionPhotoMode.current());
    }

    private void seedBoth() {
        prefs.edit().putBoolean(LocketSettings.MOTION_PHOTO_STILL.key(), true)
                .putBoolean(LocketSettings.MOTION_PHOTO_VIDEO.key(), true).apply();
    }
}
