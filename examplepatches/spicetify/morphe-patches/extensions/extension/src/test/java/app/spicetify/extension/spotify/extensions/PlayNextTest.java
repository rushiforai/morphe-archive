package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.awaitBridge;
import static app.spicetify.extension.spotify.extensions.SeeksTest.action;
import static app.spicetify.extension.spotify.extensions.SeeksTest.run;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.util.Collections;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class PlayNextTest {
    private static final String PLAY_NEXT =
            "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/PlayAsNextInQueue";

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final PlayNext port = new PlayNext();
    private FakeRequest stream;

    @Before
    public void setUp() throws Exception {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        Extensions.setOn(context, PlayNext.ID, true);
        stream = router.next();
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, PlayNext.ID, false);
    }

    @Test
    public void putsTheSongFirstInTheQueue() throws Exception {
        deliver(PlayerStates.of("spotify:track:now"));

        run(action(port.trackActions("spotify:track:pnNext"), "Play next"));

        FakeRequest add = router.next();
        assertEquals(PLAY_NEXT, add.uri);
        assertArrayEquals(Esperanto.playNext(Collections.singletonList("spotify:track:pnNext")), add.body);
        add.callback.onResponse(200, new byte[0]);
        RandomSongTest.awaitToast("Unnamed song plays next");
    }

    @Test
    public void whereSpotifyForbidsAddingNothingIsSentAndItSaysWhy() throws Exception {
        deliver(PlayerStates.of("spotify:track:now").noPlayNext("ad_disallow"));

        run(action(port.trackActions("spotify:track:pnNext"), "Play next"));

        RandomSongTest.awaitToast("Spotify doesn't allow adding to the queue now (ad_disallow)");
        assertEquals("Spotify doesn't allow adding to the queue now (ad_disallow)", Extensions.latestStatus(PlayNext.ID));
        awaitBridge();
        assertEquals("only the state stream", 1, router.requests.size());
    }

    @Test
    public void aRefusalBySpotifyIsTold() throws Exception {
        deliver(PlayerStates.of("spotify:track:now"));
        run(action(port.trackActions("spotify:track:pnNext"), "Play next"));
        Wire.Writer refused = new Wire.Writer();
        refused.varint(1, Esperanto.FORBIDDEN);

        router.next().callback.onResponse(200, refused.toByteArray());

        RandomSongTest.awaitToast("Couldn't add it to the queue: Spotify refused it");
    }

    @Test
    public void withNothingLoadedItAsksForASongFirst() throws Exception {
        run(action(port.trackActions("spotify:track:pnNext"), "Play next"));

        RandomSongTest.awaitToast("Play a song first, then add songs to play next");
    }

    @Test
    public void onlySongsGetIt() {
        assertTrue(port.trackActions("spotify:episode:x").isEmpty());
    }

    private void deliver(PlayerStates state) throws Exception {
        stream.callback.onResponse(200, state.bytes());
        awaitBridge();
    }
}
