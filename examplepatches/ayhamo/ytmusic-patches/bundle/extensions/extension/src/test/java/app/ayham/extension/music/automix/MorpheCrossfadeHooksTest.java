package app.ayham.extension.music.automix;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/**
 * Morphe 2.5.0's "Fade on pause and resume" and "Crossfade on seek" are held off only while a mix
 * runs (checked live on the emulator, 2026-12-08: a pause mid-mix stopped it within 0.7 s with the
 * pause fade on; a seek mid-mix got no seek crossfade and aborted the mix as before; a seek with no
 * mix kept Morphe's crossfade). With no mix, both stay Morphe's.
 */
public class MorpheCrossfadeHooksTest {
    @Test
    public void noMixLeavesThePauseFadeAndTheSeekCrossfadeToMorphe() {
        assertFalse(Automix.mixRunning());
        assertNull(Automix.seekCrossfadeBlocker());
    }
}
