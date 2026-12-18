package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.awaitBridge;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** The engine behind Loopy Loop and Skip song part. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class SeeksTest {
    private static final String SEEK_TO = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/SeekTo";
    private static final byte[] PLAYBACK = "playback-1".getBytes();

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final LoopyLoop loops = new LoopyLoop();
    private final SkipSongPart parts = new SkipSongPart();
    private FakeRequest stream;

    @Before
    public void setUp() throws Exception {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        Extensions.setOn(context, LoopyLoop.ID, true);
        Extensions.setOn(context, SkipSongPart.ID, true);
        stream = router.next();
        Extensions.status(LoopyLoop.ID, "not run");
        Extensions.status(SkipSongPart.ID, "not run");
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, LoopyLoop.ID, false);
        Extensions.setOn(context, SkipSongPart.ID, false);
        LoopyLoop.LOOPS.clear(context);
        SkipSongPart.PARTS.clear(context);
    }

    @Test
    public void aLoopMarkedFromTheMenuSendsTheSongBackAtItsEnd() throws Exception {
        deliver(state("spotify:track:a", 10_000, 0));
        run(action(loops.trackActions("spotify:track:a"), "Set loop start at 00:10"));
        RandomSongTest.awaitToast("Now set the loop's end from the same menu");

        deliver(state("spotify:track:a", 60_000, 0));
        run(action(loops.trackActions("spotify:track:a"), "Set loop end at 01:00"));

        assertSeek(10_000);
        deliver(state("spotify:track:a", 60_000, 0));
        awaitBridge();
        assertEquals("one seek, however many states come before it takes", 1, seeks());
    }

    @Test
    public void theLoopsEndComesOnATimer() throws Exception {
        loop("spotify:track:a", 10_000, 20_000);

        deliver(state("spotify:track:a", 19_900, 1));

        assertSeek(10_000);
    }

    @Test
    public void aLoopEndingWithTheSongJumpsBackBeforeTheNextOneStarts() throws Exception {
        loop("spotify:track:a", 10_000, 180_000);

        deliver(state("spotify:track:a", 179_100, 0));

        assertSeek(10_000);
    }

    @Test
    public void aLoopShorterThanThreeSecondsIsRefused() throws Exception {
        deliver(state("spotify:track:a", 10_000, 0));
        run(action(loops.trackActions("spotify:track:a"), "Set loop start at 00:10"));
        deliver(state("spotify:track:a", 12_000, 0));

        run(action(loops.trackActions("spotify:track:a"), "Set loop end at 00:12"));

        RandomSongTest.awaitToast("A loop must end at least 3 seconds after it starts");
        assertEquals(false, LoopyLoop.LOOPS.get(context, "spotify:track:a").has("end"));
        assertEquals(0, seeks());
    }

    @Test
    public void aPartMarkedFromTheMenuIsJumpedOver() throws Exception {
        deliver(state("spotify:track:p", 30_000, 0));
        run(action(parts.trackActions("spotify:track:p"), "Mark skip start at 00:30"));
        deliver(state("spotify:track:p", 60_000, 0));
        run(action(parts.trackActions("spotify:track:p"), "Skip from 00:30 to 01:00"));
        RandomSongTest.awaitToast("It now skips 00:30 to 01:00");
        assertEquals("at its end already", 0, seeks());

        deliver(state("spotify:track:p", 40_000, 0));

        assertSeek(60_000);
    }

    @Test
    public void almostAtAPartsEndNothingMoves() throws Exception {
        part("spotify:track:p", 30_000, 60_000);

        deliver(state("spotify:track:p", 59_600, 0));
        deliver(state("spotify:track:p", 20_000, 0));

        assertEquals(0, seeks());
    }

    @Test
    public void whereSpotifyForbidsSeekingNothingIsSentAndItSaysWhy() throws Exception {
        loop("spotify:track:a", 10_000, 20_000);
        part("spotify:track:p", 30_000, 60_000);

        deliver(state("spotify:track:a", 25_000, 0, "no_seek_here"));
        deliver(state("spotify:track:p", 40_000, 0, "no_seek_here"));
        awaitBridge();

        assertEquals(0, seeks());
        assertEquals("Spotify doesn't allow seeking now (no_seek_here)", Extensions.latestStatus(LoopyLoop.ID));
        assertEquals("Spotify doesn't allow seeking now (no_seek_here)", Extensions.latestStatus(SkipSongPart.ID));
    }

    @Test
    public void markingWhereSeekingIsForbiddenSaysSo() throws Exception {
        deliver(state("spotify:track:a", 10_000, 0, "ad_disallow"));

        run(action(loops.trackActions("spotify:track:a"), "Set loop start at 00:10"));

        RandomSongTest.awaitToast("Now set the loop's end from the same menu. Spotify doesn't allow seeking now (ad_disallow)");
    }

    @Test
    public void anAdOrAPausedSongIsLeftAlone() throws Exception {
        part("spotify:ad:x", 0, 60_000);
        part("spotify:track:p", 0, 60_000);

        deliver(state("spotify:ad:x", 10_000, 0, true, false));
        deliver(state("spotify:track:p", 10_000, 0, false, true));

        assertEquals(0, seeks());
        assertTrue("no menu actions for an ad", loops.trackActions("spotify:ad:x").isEmpty());
    }

    @Test
    public void movesThatKeepComingBackGiveUp() throws Exception {
        for (int i = 0; i < 6; i++) {
            part("spotify:track:" + i, 0, 10_000);
            deliver(state("spotify:track:" + i, 1000, 0));
        }
        awaitBridge();

        assertEquals(5, seeks());
        RandomSongTest.awaitToast("Skip song part stopped after 5 seeks in 10 seconds");
    }

    @Test
    public void turnedOffNothingMovesAndTheStreamEnds() throws Exception {
        part("spotify:track:p", 0, 60_000);
        Extensions.setOn(context, LoopyLoop.ID, false);
        Extensions.setOn(context, SkipSongPart.ID, false);

        assertTrue(stream.cancelled);
    }

    @Test
    public void theSettingsListWhatsKeptAndForgetItWhenAsked() throws Exception {
        loop("spotify:track:a", 10_000, 20_000);
        part("spotify:track:p", 30_000, 60_000);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout rows = SpotifyStyle.column(activity);

        loops.settingsRows(rows, rows);
        parts.settingsRows(rows, rows);

        List<String> texts = ReadHarness.texts(rows);
        assertTrue(texts.toString(), texts.contains("00:10 to 00:20") && texts.contains("00:30 to 01:00"));
        run(action(loops.trackActions("spotify:track:a"), "Clear loop"));
        run(action(parts.trackActions("spotify:track:p"), "Remove its skipped parts"));
        assertNull(LoopyLoop.LOOPS.get(context, "spotify:track:a"));
        assertNull(SkipSongPart.PARTS.get(context, "spotify:track:p"));
    }

    private void loop(String uri, long start, long end) throws Exception {
        LoopyLoop.LOOPS.put(context, uri, new JSONObject().put("start", start).put("end", end).put("name", "A song"));
    }

    private void part(String uri, long start, long end) throws Exception {
        SkipSongPart.PARTS.put(context, uri, new JSONObject()
                .put("ranges", new JSONArray().put(new JSONArray().put(start).put(end))).put("name", "A song"));
    }

    private void deliver(byte[] state) throws Exception {
        stream.callback.onResponse(200, state);
        awaitBridge();
    }

    private int seeks() throws Exception {
        awaitBridge();
        return (int) router.requests.stream().filter(request -> request.uri.equals(SEEK_TO)).count();
    }

    private void assertSeek(long to) throws Exception {
        FakeRequest seek = router.next();
        assertEquals(SEEK_TO, seek.uri);
        assertArrayEquals(Esperanto.seekTo(to, PLAYBACK), seek.body);
        seek.callback.onResponse(200, new byte[0]);
        awaitBridge();
    }

    static Port.Action action(List<Port.Action> actions, String title) {
        for (Port.Action action : actions) if (action.title.equals(title)) return action;
        throw new AssertionError("no action " + title + " among " + actions.stream().map(a -> a.title).collect(java.util.stream.Collectors.toList()));
    }

    static void run(Port.Action action) {
        action.run.accept(Robolectric.buildActivity(Activity.class).setup().get());
    }

    private static byte[] state(String uri, long position, double speed, String... noSeeking) {
        return state(uri, position, speed, false, false, noSeeking);
    }

    private static byte[] state(String uri, long position, double speed, boolean advertisement, boolean paused,
            String... noSeeking) {
        return PlayerStates.of(uri).position(position).speed(speed).advertisement(advertisement).paused(paused)
                .noSeeking(noSeeking).bytes();
    }
}
