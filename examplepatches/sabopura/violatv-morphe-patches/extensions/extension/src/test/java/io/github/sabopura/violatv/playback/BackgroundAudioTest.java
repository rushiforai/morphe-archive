package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** What Twitch's read of the background audio setting falls back to: "always" while on. */
public class BackgroundAudioTest {
    private static final String KEY = "background_audio_setting";

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** The fallback the read passes on to Twitch's store, with the store answering with it. */
    private static String fallbackPassed() {
        try (MockedStatic<BackgroundAudio> audio = mockStatic(BackgroundAudio.class, CALLS_REAL_METHODS)) {
            audio.when(() -> BackgroundAudio.stored(any(), anyString(), anyString()))
                    .thenAnswer(call -> call.getArgument(2));
            return BackgroundAudio.read(new Object(), KEY, "never");
        }
    }

    @Test
    public void onAnUnchosenSettingReadsAlways() {
        assertEquals("always", fallbackPassed());
    }

    @Test
    public void offTwitchsFallbackStands() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PLAYBACK_BACKGROUND_AUDIO] = false;
        switches(values);
        assertEquals("never", fallbackPassed());
    }

    @Test
    public void aFailureKeepsTwitchsFallback() throws ReflectiveOperationException {
        assertTrue(Features.CORE_SELF_REPAIR < Features.PLAYBACK_BACKGROUND_AUDIO);
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PLAYBACK_BACKGROUND_AUDIO));
        assertEquals("never", fallbackPassed());
        switches(Features.DEFAULT_ON.clone());
        assertTrue(Guard.failed(Features.PLAYBACK_BACKGROUND_AUDIO));
        // The bridge itself is empty on the JVM.
        assertEquals(null, BackgroundAudio.read(new Object(), KEY, "never"));
    }
}
