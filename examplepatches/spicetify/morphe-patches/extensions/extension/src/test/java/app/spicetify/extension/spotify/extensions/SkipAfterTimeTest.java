package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.EsperantoTest.contextPlayerState;
import static app.spicetify.extension.spotify.extensions.SkipsTest.playing;
import static app.spicetify.extension.spotify.extensions.SkipsTest.settle;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class SkipAfterTimeTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final SkipAfterTime skipAfter = new SkipAfterTime();

    @After
    public void tearDown() {
        Extensions.setOn(context, SkipAfterTime.ID, false);
    }

    @Test
    public void portsAimarekinsSkipAfterTimestamp() {
        assertEquals(SkipAfterTime.ID,
                Extensions.port("Aimarekin/Aimarekins-Spicetify-Extensions/_dist/skip-after-timestamp.js"));
    }

    @Test
    public void takesSecondsMinutesOrAShareOfTheSong() {
        Esperanto.PlayerState song = playing("a", "Song"); // 200 seconds long
        assertEquals("no time set", -1, skipAfter.skipAt(context, song));

        assertTrue(SkipAfterTime.save(context, "1:30"));
        assertEquals(90_000, skipAfter.skipAt(context, song));
        assertTrue(SkipAfterTime.save(context, "45"));
        assertEquals(45_000, skipAfter.skipAt(context, song));
        assertTrue(SkipAfterTime.save(context, "50 %"));
        assertEquals(100_000, skipAfter.skipAt(context, song));
        assertTrue("0 turns it off", SkipAfterTime.save(context, "0"));
        assertEquals(-1, skipAfter.skipAt(context, song));
        for (String text : new String[] {"", "100%", "0%", "soon", "1.5"}) {
            assertFalse(text, SkipAfterTime.save(context, text));
        }
    }

    @Test
    public void neverSkipsInTheFirstSecondsOrAtTheEnd() {
        Esperanto.PlayerState song = playing("a", "Song");
        SkipAfterTime.save(context, "1");
        assertEquals(3_000, skipAfter.skipAt(context, song));
        SkipAfterTime.save(context, "3:19");
        assertEquals("a second before the end, it ends on its own", -1, skipAfter.skipAt(context, song));
    }

    @Test
    public void thePlayingSongsMenuOffersToLetItPlayPast() throws Exception {
        FakeRouter router = new FakeRouter();
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        SkipAfterTime.save(context, "90");
        Extensions.setOn(context, SkipAfterTime.ID, true);
        router.next().callback.onResponse(200, contextPlayerState("spotify:track:now", "uid-now"));
        settle();

        assertEquals("Let this song play past 01:30", skipAfter.trackActions("spotify:track:now").get(0).title);
        assertTrue(skipAfter.trackActions("spotify:track:other").isEmpty());
    }
}
