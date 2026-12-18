package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.awaitBridge;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class ContextSwitcherTest {
    private static final String UPDATE_CONTEXT =
            "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/UpdateContext";

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final ContextSwitcher port = new ContextSwitcher();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        Extensions.status(ContextSwitcher.ID, "not run");
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, ContextSwitcher.ID, false);
    }

    @Test
    public void aPlaylistsActionKeepsTheSongAndMakesThatListFollowIt() throws Exception {
        playing("spotify:track:now", "session-1");
        List<Port.Action> actions = port.playlistActions("spotify:playlist:next");
        assertEquals("Play after this song", actions.get(0).title);

        run(actions.get(0));

        FakeRequest update = router.next();
        assertEquals(UPDATE_CONTEXT, update.uri);
        assertArrayEquals(Esperanto.updateContext("session-1", "spotify:playlist:next"), update.body);
        update.callback.onResponse(200, new byte[0]);
        RandomSongTest.awaitToast("It plays after this song");
    }

    @Test
    public void withNothingPlayingItAsksForASongFirst() throws Exception {
        playing(null, "session-1");

        run(port.playlistActions("spotify:playlist:next").get(0));

        RandomSongTest.awaitToast("Play a song first, then choose what plays after it");
        awaitBridge();
        assertEquals("only the state stream", 1, router.requests.size());
    }

    @Test
    public void aRefusedSwitchIsTold() throws Exception {
        playing("spotify:track:now", "session-1");
        run(port.playlistActions(Esperanto.LIKED_SONGS).get(0));
        Wire.Writer refused = new Wire.Writer();
        refused.varint(1, Esperanto.FORBIDDEN);

        router.next().callback.onResponse(200, refused.toByteArray());

        RandomSongTest.awaitToast("Couldn't switch the list: Spotify refused it");
    }

    @Test
    public void turnedOffItStopsListening() throws Exception {
        FakeRequest stream = playing("spotify:track:now", "session-1");

        Extensions.setOn(context, ContextSwitcher.ID, false);

        assertTrue(stream.cancelled);
    }

    /** Turns it on, which opens the state stream, and answers it with {@code trackUri} in {@code sessionId}. */
    private FakeRequest playing(String trackUri, String sessionId) throws Exception {
        Extensions.setOn(context, ContextSwitcher.ID, true);
        FakeRequest stream = router.next();
        Wire.Writer state = new Wire.Writer();
        if (trackUri != null) {
            Wire.Writer contextTrack = new Wire.Writer();
            contextTrack.string(1, trackUri);
            Wire.Writer providedTrack = new Wire.Writer();
            providedTrack.message(1, contextTrack);
            state.message(7, providedTrack);
        }
        state.string(24, sessionId);
        stream.callback.onResponse(200, state.toByteArray());
        awaitBridge();
        return stream;
    }

    private static void run(Port.Action action) {
        action.run.accept(Robolectric.buildActivity(Activity.class).setup().get());
    }
}
