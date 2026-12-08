package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class PlayWithoutContextTest {
    private static final String PLAY = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/Play";

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final PlayWithoutContext port = new PlayWithoutContext();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        Extensions.status(PlayWithoutContext.ID, "not run");
    }

    @Test
    public void aSongsActionPlaysItWithItselfAsTheContext() throws Exception {
        List<Port.Action> actions = port.trackActions("spotify:track:a");
        assertEquals(1, actions.size());
        assertEquals("Play without context", actions.get(0).title);

        actions.get(0).run.accept(Robolectric.buildActivity(Activity.class).setup().get());

        FakeRequest play = router.next();
        assertEquals(PLAY, play.uri);
        assertArrayEquals(Esperanto.playContext("spotify:track:a", null), play.body);
        play.callback.onResponse(200, new byte[0]);
        RandomSongTest.awaitStatus(PlayWithoutContext.ID, "Played spotify:track:a on its own");
    }

    @Test
    public void episodesPlayAloneTooAndLocalFilesGetNoAction() {
        assertEquals(1, port.trackActions("spotify:episode:e").size());
        assertTrue(port.trackActions("spotify:local:artist:album:title:200").isEmpty());
        assertTrue(port.trackActions("spotify:album:a").isEmpty());
    }

    @Test
    public void aRefusalIsTold() throws Exception {
        port.trackActions("spotify:track:a").get(0).run.accept(Robolectric.buildActivity(Activity.class).setup().get());
        Wire.Writer refused = new Wire.Writer();
        refused.varint(1, Esperanto.FORBIDDEN);

        router.next().callback.onResponse(200, refused.toByteArray());

        RandomSongTest.awaitToast("Couldn't play it: Spotify refused it");
        RandomSongTest.awaitStatus(PlayWithoutContext.ID, "Couldn't play it: Spotify refused it");
    }
}
