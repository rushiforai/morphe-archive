package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.awaitBridge;
import static app.spicetify.extension.spotify.extensions.SeeksTest.action;
import static app.spicetify.extension.spotify.extensions.SeeksTest.run;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;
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
public class BookmarkTest {
    private static final String SEEK_TO = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/SeekTo";

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final Bookmark port = new Bookmark();
    private FakeRequest stream;

    @Before
    public void setUp() throws Exception {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        Extensions.setOn(context, Bookmark.ID, true);
        stream = router.next();
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, Bookmark.ID, false);
        Bookmark.BOOKMARKS.clear(context);
    }

    @Test
    public void theMenuBookmarksAnySongAndWhereThePlayingOneIs() throws Exception {
        deliver(PlayerStates.of("spotify:track:bmA").position(83_000).context("spotify:playlist:p"));

        assertEquals("[Bookmark this song, Bookmark at 01:23]", titles(port.trackActions("spotify:track:bmA")));
        assertEquals("[Bookmark this song]", titles(port.trackActions("spotify:track:bmB")));
        assertEquals("a local file only plays inside a list", "[]", titles(port.trackActions("spotify:local:a:b:c:9")));
        run(action(port.trackActions("spotify:track:bmA"), "Bookmark at 01:23"));

        RandomSongTest.awaitToast("Bookmarked Unnamed song at 01:23");
        JSONObject bookmark = Bookmark.BOOKMARKS.all(context).values().iterator().next();
        assertEquals("spotify:playlist:p", bookmark.getString("list"));
        assertEquals(83_000, bookmark.getLong("at"));
    }

    @Test
    public void playingOnePlaysItsListFromTheSongThenMovesToItsTime() throws Exception {
        deliver(PlayerStates.of("spotify:track:bmZ"));
        play(bookmark().put("list", "spotify:playlist:p").put("at", 83_000),
                Esperanto.playContext("spotify:playlist:p", "spotify:track:bmA"));

        deliver(PlayerStates.of("spotify:track:bmA")); // the playback from before the play
        assertEquals(0, seeks());
        deliver(PlayerStates.of("spotify:track:bmA").playback("playback-2"));

        assertEquals(1, seeks());
        assertArrayEquals(Esperanto.seekTo(83_000, "playback-2".getBytes()), router.requests.get(router.requests.size() - 1).body);
    }

    @Test
    public void whereSpotifyForbidsSeekingItPlaysAndSaysWhyItDidntMove() throws Exception {
        play(bookmark().put("at", 83_000), Esperanto.playContext("spotify:track:bmA", null));

        deliver(PlayerStates.of("spotify:track:bmA").playback("playback-2").noSeeking("ad_disallow"));

        RandomSongTest.awaitToast("Spotify doesn't allow seeking now (ad_disallow)");
        assertEquals(0, seeks());
    }

    @Test
    public void aBookmarkWithoutATimeOnlyPlays() throws Exception {
        play(bookmark(), Esperanto.playContext("spotify:track:bmA", null));

        deliver(PlayerStates.of("spotify:track:bmA").playback("playback-2"));

        assertEquals(0, seeks());
    }

    @Test
    public void theSettingsListTheBookmarksNewestFirst() throws Exception {
        Bookmark.BOOKMARKS.put(context, "1", bookmark().put("name", "Older"));
        Bookmark.BOOKMARKS.put(context, "2", bookmark().put("name", "Newer").put("at", 5000).put("by", "Singer"));
        LinearLayout rows = SpotifyStyle.column(Robolectric.buildActivity(Activity.class).setup().get());

        port.settingsRows(rows, rows);

        List<String> texts = ReadHarness.texts(rows);
        assertTrue(texts.toString(), texts.indexOf("Newer") < texts.indexOf("Older"));
        assertTrue(texts.toString(), texts.contains("At 00:05 · Singer"));
    }

    private static JSONObject bookmark() throws Exception {
        return new JSONObject().put("uri", "spotify:track:bmA").put("name", "A song");
    }

    /** Plays {@code bookmark}, which must send {@code request}, and takes it. */
    private void play(JSONObject bookmark, byte[] request) throws Exception {
        Bookmark.play(context, bookmark);
        FakeRequest play = router.next();
        assertEquals(ReadHarness.PLAY, play.uri);
        assertArrayEquals(request, play.body);
        play.callback.onResponse(200, new byte[0]);
        awaitBridge();
    }

    private void deliver(PlayerStates state) throws Exception {
        stream.callback.onResponse(200, state.bytes());
        awaitBridge();
    }

    private long seeks() throws Exception {
        awaitBridge();
        return router.requests.stream().filter(request -> request.uri.equals(SEEK_TO)).count();
    }

    private static String titles(List<Port.Action> actions) {
        List<String> titles = new ArrayList<>();
        for (Port.Action action : actions) titles.add(action.title);
        return titles.toString();
    }
}
