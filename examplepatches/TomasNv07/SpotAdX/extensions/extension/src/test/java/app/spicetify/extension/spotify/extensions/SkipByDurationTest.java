package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.SkipsTest.playing;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class SkipByDurationTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final SkipByDuration byDuration = new SkipByDuration();

    @Test
    public void portsBergboksExtensionFromItsRawUrlMain() {
        assertEquals(SkipByDuration.ID, Extensions.port("Bergbok/Spicetify-Creations/"
                + "Extensions/auto-skip-tracks-by-duration/dist/auto-skip-tracks-by-duration.js"));
    }

    @Test
    public void skipsSongsOutsideDesktopsDefaultLimits() {
        assertEquals("shorter than 00:10", byDuration.reason(context, lasting(9_000)));
        assertNull(byDuration.reason(context, lasting(10_000)));
        assertNull(byDuration.reason(context, lasting(720_000)));
        assertEquals("longer than 12:00", byDuration.reason(context, lasting(721_000)));
        assertEquals("no length yet", Skips.UNDECIDED, byDuration.reason(context, lasting(0)));
    }

    @Test
    public void theLongLimitCanBeTurnedOff_andTheShortOneMoved() {
        Extensions.preferences(context).edit().putBoolean("skip_by_duration:skip_long", false)
                .putLong("skip_by_duration:shortest", 90).commit();

        assertNull(byDuration.reason(context, lasting(1_000_000)));
        assertEquals("shorter than 01:30", byDuration.reason(context, lasting(89_000)));
    }

    private static Esperanto.PlayerState lasting(long duration) {
        Esperanto.PlayerState state = playing("a", "Song");
        state.duration = duration;
        return state;
    }
}
