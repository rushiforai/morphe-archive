package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** What Twitch's read of the background audio setting falls back to: "always" while on. */
public class BackgroundAudioTest extends Switches.TestCase {
    private static final String KEY = "background_audio_setting";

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
    public void offTwitchsFallbackStands() {
        Switches.defaultsWithOff(Features.PLAYBACK_BACKGROUND_AUDIO);
        assertEquals("never", fallbackPassed());
    }

    @Test
    public void aFailureKeepsTwitchsFallback() {
        assertTrue(Features.CORE_SELF_REPAIR < Features.PLAYBACK_BACKGROUND_AUDIO);
        Switches.truncateAt(Features.PLAYBACK_BACKGROUND_AUDIO);
        assertEquals("never", fallbackPassed());
        Switches.replace(Features.DEFAULT_ON.clone());
        assertTrue(Guard.failed(Features.PLAYBACK_BACKGROUND_AUDIO));
        // The bridge itself is empty on the JVM.
        assertEquals(null, BackgroundAudio.read(new Object(), KEY, "never"));
    }
}
