package app.ayham.extension.music.features;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class EqPresetsTest {
    private static final String US = "com.google.android.apps.youtube.music";

    @Test
    public void ourOwnSessionIsOurs() {
        assertTrue(EqPresets.fromUs(US, US));
    }

    @Test
    public void anotherAppsSessionIsLeftAlone() {
        assertFalse(EqPresets.fromUs("com.spotify.music", US));
    }

    @Test
    public void roomIsTheReverbByItself() {
        assertTrue(EqPresets.reverbOnly("room"));
        for (String p : new String[]{"bass", "vocals", "night", "flat"}) assertFalse(p, EqPresets.reverbOnly(p));
    }

    @Test
    public void onlyOlderAndroidsKeepTheBoostOffNextToAnEqualizer() {
        for (String p : new String[]{"bass", "vocals", "night", "flat"}) {
            assertTrue(p, EqPresets.alone(p, 28));
            assertTrue(p, EqPresets.alone(p, 34));
            assertFalse(p, EqPresets.alone(p, 35));
        }
        // switched off, or a reverb without an equalizer: the boost stays
        assertFalse(EqPresets.alone("", 34));
        assertFalse(EqPresets.alone("room", 34));
    }

    @Test
    public void aSessionNamingNoAppIsLeftAlone() {
        assertFalse(EqPresets.fromUs(null, US));
    }
}
