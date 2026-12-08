package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ExtensionMenusTest.tap;
import static app.spicetify.extension.spotify.extensions.ExtensionMenusTest.texts;
import static app.spicetify.extension.spotify.extensions.SkipsTest.playing;
import static app.spicetify.extension.spotify.extensions.SkipsTest.settle;
import static app.spicetify.extension.spotify.extensions.SkipsTest.state;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.util.Arrays;
import java.util.Locale;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

/** SkipStats, and the play tracker that tells it which songs the user skipped. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class SkipStatsTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        SkipStats.COUNTS.clear(context);
        TrashBin.clear(context);
        Extensions.setOn(context, SkipStats.ID, true);
    }

    @After
    public void tearDown() {
        for (String id : new String[] {SkipStats.ID, AutoSkip.ID, Extensions.TRASH_BIN}) {
            Extensions.setOn(context, id, false);
        }
        SkipStats.COUNTS.clear(context);
        TrashBin.clear(context);
    }

    @Test
    public void portsHuhridgesSkipStats() {
        assertEquals(SkipStats.ID, Extensions.port("huhridge/huh-spicetify-extensions/skipStats/skipStats.js"));
    }

    @Test
    public void aSkipCountsForTheSongItsAlbumAndThePlaylistItPlayedFrom() throws Exception {
        heard(song("a"));
        heard(song("b"));
        Esperanto.PlayerState unnamed = song("c");
        unnamed.contextName = null;
        heard(unnamed);
        heard(song("a"));
        heard(song("d"));

        assertEquals(2, skips("spotify:track:a"));
        assertEquals(1, skips("spotify:track:b"));
        assertEquals("A", entry("spotify:track:a").getString("name"));
        assertEquals("Singer", entry("spotify:track:a").getString("by"));
        assertEquals("Record", entry("spotify:album:x").getString("name"));
        assertEquals(4, skips("spotify:album:x"));
        assertEquals(4, skips("spotify:playlist:p"));
        assertEquals("a state without the name keeps it", "Mix", entry("spotify:playlist:p").getString("name"));
    }

    @Test
    public void aSongThatRanToItsEndOrNeverPlayedWasNotSkipped() {
        Esperanto.PlayerState full = song("full");
        Plays.onState(full, full.timestamp);
        Plays.onState(song("next"), full.timestamp + 190_000);
        Esperanto.PlayerState alone = song("alone");
        Plays.onState(alone, alone.timestamp);
        Esperanto.PlayerState stopped = song("alone");
        stopped.paused = true; // back at its start
        Plays.onState(stopped, alone.timestamp + 200_000);
        Plays.onState(song("other"), alone.timestamp + 300_000);
        Esperanto.PlayerState loaded = song("loaded");
        loaded.paused = true;
        heard(loaded);
        Esperanto.PlayerState ad = song("ad");
        ad.advertisement = true;
        heard(ad);
        heard(song("last"));

        assertNull(SkipStats.COUNTS.get(context, "spotify:track:full"));
        assertNull(SkipStats.COUNTS.get(context, "spotify:track:alone"));
        assertNull(SkipStats.COUNTS.get(context, "spotify:track:loaded"));
        assertNull(SkipStats.COUNTS.get(context, "spotify:track:ad"));
    }

    @Test
    public void goingBackToTheSongBeforeIsNotASkip() {
        heard(song("one"));
        heard(song("two"));
        heard(song("one"));

        assertEquals(1, skips("spotify:track:one"));
        assertNull(SkipStats.COUNTS.get(context, "spotify:track:two"));
    }

    @Test
    public void skipsByTrashBinAndTheAutoSkipEngineDontCount() throws Exception {
        TrashBin.setSong(context, "spotify:track:trashed", true);
        Extensions.setOn(context, Extensions.TRASH_BIN, true);
        FakeRequest stream = router.next();
        stream.callback.onResponse(200, state("spotify:track:trashed", 1_000));
        stream.callback.onResponse(200, state("spotify:track:after", 0));
        settle();
        assertEquals("Trash Bin skipped it", 1, skipRequests());

        Extensions.preferences(context).edit().putBoolean("auto_skip:remix", true).commit();
        Extensions.setOn(context, AutoSkip.ID, true);
        Esperanto.PlayerState remix = playing("remix", "Song - Remix");
        Skips.onState(remix);
        heard(remix);
        heard(song("then"));
        assertEquals("the engine skipped it", 2, skipRequests());

        assertNull(SkipStats.COUNTS.get(context, "spotify:track:trashed"));
        assertNull(SkipStats.COUNTS.get(context, "spotify:track:remix"));
    }

    @Test
    public void aSkipOfOursThatNeverHappenedDoesntHideALaterOneOfTheUsers() {
        Esperanto.PlayerState refused = song("refused");
        Plays.onState(refused, refused.timestamp);
        Plays.skipNext(refused, RandomSong.step(body -> {}, (reason, e) -> {}));
        Plays.onState(song("later"), System.currentTimeMillis() + 60_000);

        assertEquals(1, skips("spotify:track:refused"));
    }

    @Test
    public void aPlaylistsMenuListsItsSkippedSongsMostSkippedFirst() throws Exception {
        SkipStats.count(context, song("a"));
        SkipStats.count(context, song("b"));
        SkipStats.count(context, song("b"));
        SkipStats.count(context, song("elsewhere"));
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        new SkipStats().playlistActions("spotify:playlist:p").get(0).run.accept(activity);
        FakeRequest get;
        do {
            get = router.next();
        } while (!get.uri.endsWith("PlaylistDataService/Get"));
        get.callback.onResponse(200, page("spotify:track:a", "spotify:track:b", "spotify:track:unskipped"));
        settle();
        shadowOf(Looper.getMainLooper()).idle();

        assertEquals(Arrays.asList("Skip stats",
                "4 skips while playing it. Below are its songs you've skipped, wherever they played.",
                "B", "2 skips · Singer", "A", "1 skip · Singer", "Close"), texts(ShadowDialog.getLatestDialog()));
    }

    @Test
    public void itsSheetListsTheCountsAndClearsThem() throws Exception {
        SkipStats.count(context, song("a"));
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout rows = new LinearLayout(activity);
        new SkipStats().settingsRows(rows, new LinearLayout(activity));
        assertEquals(Arrays.asList("Most skipped songs", "1 song", "Playlists you skip in", "1 playlist",
                "Most skipped albums", "1 album", "Clear skip stats"), texts(rows));

        tap(rows, "Playlists you skip in");
        assertEquals(Arrays.asList("Playlists you skip in", "Mix", "1 skip", "Close"),
                texts(ShadowDialog.getLatestDialog()));
        tap(rows, "Clear skip stats");
        tap(ShadowDialog.getLatestDialog(), "Clear");

        assertEquals(0, SkipStats.COUNTS.all(context).size());
        assertEquals("0 songs", texts(rows).get(1));
    }

    /** {@code state} arrives, as the stream would give it. */
    private static void heard(Esperanto.PlayerState state) {
        Plays.onState(state, System.currentTimeMillis());
    }

    private static Esperanto.PlayerState song(String name) {
        Esperanto.PlayerState state = playing(name, name.toUpperCase(Locale.ROOT));
        state.artistName = "Singer";
        state.albumUri = "spotify:album:x";
        state.albumName = "Record";
        state.contextUri = "spotify:playlist:p";
        state.contextName = "Mix";
        return state;
    }

    private JSONObject entry(String uri) {
        return SkipStats.COUNTS.get(context, uri);
    }

    private int skips(String uri) {
        return entry(uri).optInt("skips");
    }

    private int skipRequests() {
        int count = 0;
        for (FakeRequest request : router.requests) if (request.uri.endsWith("/SkipNext")) count++;
        return count;
    }

    /** A {@code PlaylistGetResponse} with the whole list. */
    private static byte[] page(String... uris) {
        Wire.Writer data = new Wire.Writer();
        for (String uri : uris) {
            Wire.Writer item = new Wire.Writer();
            item.string(18, uri);
            data.message(1, item);
        }
        data.varint(4, uris.length);
        Wire.Writer status = new Wire.Writer();
        status.varint(1, 200);
        Wire.Writer response = new Wire.Writer();
        response.message(1, status);
        response.message(2, data);
        return response.toByteArray();
    }
}
