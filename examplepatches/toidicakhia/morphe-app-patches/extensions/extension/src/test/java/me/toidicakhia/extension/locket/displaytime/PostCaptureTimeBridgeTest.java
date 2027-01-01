package me.toidicakhia.extension.locket.displaytime;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

public final class PostCaptureTimeBridgeTest {
    private static void pause(Boolean value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketSettings.class, "pausedOverrideForTest");
        field.set(null, value);
    }

    public static final class Composer {
        int revision = -1;
        public boolean i(Object value) { revision = (Integer)value; return true; }
    }

    @AfterEach public void clean() throws Exception {
        PostCaptureTimeSettings.resetForTest();
        pause(null);
    }

    @Test public void revisionIsObservedWhileFreshCaptureArgumentIsTransformed() throws Exception {
        pause(false);
        PostCaptureTimeSettings.replaceStoreForTest(new PostCaptureTimeSettings.Store() {
            long epoch;
            boolean enabled;
            @Override public Boolean readEnabled() { return enabled; }
            @Override public long readEpochSeconds() { return epoch; }
            @Override public boolean hasEpochSeconds() { return true; }
            @Override public void write(boolean on, long seconds) { enabled = on; epoch = seconds; }
        });
        PostCaptureTimeSettings.markPatchApplied();
        PostCaptureTimeSettings.saveEpochSeconds(1700000000L);
        assertTrue(PostCaptureTimeSettings.setEnabled(true));
        Composer composer = new Composer();
        Instant changed = PostCaptureTimeBridge.captureTimeWithRevision(composer, Instant.EPOCH);
        assertEquals(1700000000L, changed.getEpochSecond());
        assertEquals(PostCaptureTimeSettings.captureTimeRevision(), composer.revision);
        PostCaptureTimeSettings.reset();
        Instant epoch = Instant.EPOCH;
        assertSame(epoch, PostCaptureTimeBridge.captureTimeWithRevision(new Composer(), epoch));
        assertSame(epoch, PostCaptureTimeBridge.captureTimeWithRevision(new Object(), epoch));
    }
}
