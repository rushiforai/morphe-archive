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
public class AutoSkipTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final AutoSkip autoSkip = new AutoSkip();

    @Test
    public void portsDaksh2ksAutoSkip() {
        assertEquals(AutoSkip.ID, Extensions.port("daksh2k/Spicetify-stuff/Extensions/Wrappers/autoSkipWrapper.js"));
    }

    @Test
    public void nothingIsSkippedUntilAFilterIsPicked() {
        assertNull(autoSkip.reason(context, playing("a", "Song - Remix")));
    }

    @Test
    public void eachPickedFilterSkipsTitlesWithItsWords_inAnyCase() {
        pick("remix");
        pick("live");

        assertEquals("remixes", autoSkip.reason(context, playing("a", "Song - REMIX")));
        assertEquals("live songs", autoSkip.reason(context, playing("b", "Song (Live)")));
        assertNull("not picked", autoSkip.reason(context, playing("c", "Song (Acoustic)")));
        assertNull("alive isn't live", autoSkip.reason(context, playing("d", "Alive")));
    }

    @Test
    public void explicitAndLikedComeFromTheTrack() {
        Esperanto.PlayerState song = playing("a", "Song");
        pick("explicit");
        song.explicit = true;
        assertEquals("explicit songs", autoSkip.reason(context, song));

        song.explicit = false;
        pick("not_liked");
        assertEquals("songs you haven't liked", autoSkip.reason(context, song));
        song.liked = true;
        assertNull(autoSkip.reason(context, song));
    }

    @Test
    public void withoutATitleItWaits() {
        Esperanto.PlayerState song = playing("a", null);

        assertEquals(Skips.UNDECIDED, autoSkip.reason(context, song));
    }

    private void pick(String filter) {
        Extensions.preferences(context).edit().putBoolean("auto_skip:" + filter, true).commit();
    }
}
