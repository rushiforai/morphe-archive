package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class KeepRepeatOneTest {
    private static final String GET_STATE = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/GetState";
    private static final String SET_REPEATING_TRACK =
            "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/SetRepeatingTrack";
    private static final String SET_OPTIONS = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/SetOptions";
    private static final byte[] SET_OPTIONS_BODY = {0x0a, 0x02, 0x08, 0x01, 0x12, 0x02, 0x08, 0x01};
    private static final long WINDOW = KeepRepeatOne.SWITCH_WINDOW_MILLIS;

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final KeepRepeatOne.Decider decider = new KeepRepeatOne.Decider();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, Extensions.KEEP_REPEAT_ONE, false);
    }

    // ---- Decider ----

    @Test
    public void nothingHappensWhileRepeatOneWasNeverOn() {
        assertFalse(decider.onState("a", false, false, 0));
        assertFalse(decider.onState("b", false, false, 100));
    }

    @Test
    public void aSongThatArrivesWithRepeatOneOffAfterItWasOnGetsItBack() {
        decider.onState("a", true, false, 0);

        assertTrue(decider.onState("b", false, false, 100));
    }

    @Test
    public void repeatOneOffFirstThenANewSongSoonAfterIsASwitch() {
        decider.onState("a", true, false, 0);

        assertFalse("the same song: wait to see", decider.onState("a", false, false, 1000));
        assertTrue(decider.onState("b", false, false, 1000 + WINDOW));
    }

    @Test
    public void turningRepeatOneOffAndLettingTheSongEndEndsTheWish() {
        decider.onState("a", true, false, 0);
        decider.onState("a", false, false, 1000);

        assertFalse("the next song played on its own", decider.onState("b", false, false, 1000 + WINDOW + 1));
        assertFalse("and the wish stays ended", decider.onState("c", false, false, 999_000));
    }

    @Test
    public void spotifyTurningItOffAgainRightAfterARestoreGetsAtMostTwoRetries() {
        decider.onState("a", true, false, 0);

        assertTrue(decider.onState("b", false, false, 100));
        assertTrue("Spotify's own reset landed after ours", decider.onState("b", false, false, 300));
        assertTrue(decider.onState("b", false, false, 600));
        assertFalse("two retries at most", decider.onState("b", false, false, 900));
        assertFalse(decider.onState("b", true, false, 1200));
        assertTrue("the next switch restores again", decider.onState("c", false, false, 60_000));
    }

    @Test
    public void repeatOneTurnedOffLongAfterARestoreIsTheUser() {
        decider.onState("a", true, false, 0);
        assertTrue(decider.onState("b", false, false, 100));
        decider.onState("b", true, false, 200);

        assertFalse(decider.onState("b", false, false, 100 + KeepRepeatOne.Decider.RETRY_WINDOW_MILLIS + 1));
        assertFalse("the next song played on its own",
                decider.onState("c", false, false, 100 + KeepRepeatOne.Decider.RETRY_WINDOW_MILLIS + WINDOW + 2));
    }

    @Test
    public void adsAreLeftAlone() {
        decider.onState("a", true, false, 0);

        assertFalse(decider.onState("ad", false, true, 100));
        assertTrue("the song after the ad gets repeat one", decider.onState("b", false, false, 200));
    }

    @Test
    public void resetForgetsTheWish() {
        decider.onState("a", true, false, 0);
        decider.reset();

        assertFalse(decider.onState("b", false, false, 100));
    }

    // ---- Esperanto ----

    @Test
    public void parseStateReadsRepeatOne() throws IOException {
        assertTrue(Esperanto.parseState(state("spotify:track:a", "uid-1", true)).repeatingTrack);
        assertFalse(Esperanto.parseState(state("spotify:track:a", "uid-1", false)).repeatingTrack);
        assertFalse("no options", Esperanto.parseState(EsperantoTest.contextPlayerState("spotify:track:a")).repeatingTrack);
    }

    @Test
    public void unexpectedOptionsDoNotBreakTheRestOfTheState() throws IOException {
        Wire.Writer state = new Wire.Writer();
        state.message(7, providedTrack("spotify:track:a", "uid-1"));
        state.varint(17, 5); // not a message
        Esperanto.PlayerState parsed = Esperanto.parseState(state.toByteArray());

        assertEquals("spotify:track:a", parsed.trackUri);
        assertFalse(parsed.repeatingTrack);
    }

    @Test
    public void setOptionsTurnsOnRepeatOneAndRepeatContextAsOptionalBooleans() {
        assertArrayEquals(SET_OPTIONS_BODY, Esperanto.setOptionsRepeatOne());
    }

    @Test
    public void setRepeatingTrackWritesField1() {
        assertArrayEquals(new byte[] {0x08, 0x01}, Esperanto.setRepeatingTrack(true));
    }

    // ---- Through the bridge ----

    @Test
    public void switchingSongsSendsSetOptionsAndFallsBackToSetRepeatingTrack() throws Exception {
        Extensions.setOn(context, Extensions.KEEP_REPEAT_ONE, true);
        FakeRequest stream = router.next();
        assertEquals(GET_STATE, stream.uri);

        stream.callback.onResponse(200, state("spotify:track:a", "uid-1", true));
        stream.callback.onResponse(200, state("spotify:track:b", "uid-2", false));

        FakeRequest options = router.next();
        assertEquals("POST", options.action);
        assertEquals(SET_OPTIONS, options.uri);
        assertArrayEquals(SET_OPTIONS_BODY, options.body);
        options.callback.onResponse(404, new byte[0]);

        FakeRequest repeating = router.next();
        assertEquals(SET_REPEATING_TRACK, repeating.uri);
        assertArrayEquals(new byte[] {0x08, 0x01}, repeating.body);
        repeating.callback.onResponse(200, new byte[0]);
        waitFor(() -> Extensions.latestStatus(Extensions.KEEP_REPEAT_ONE).contains("已自動開回 1 次（SetRepeatingTrack）"));

        stream.callback.onResponse(200, state("spotify:track:b", "uid-2", true));
        stream.callback.onResponse(200, state("spotify:track:c", "uid-3", false));
        assertEquals("the command that worked goes first next time", SET_REPEATING_TRACK, router.next().uri);
    }

    @Test
    public void offSendsNothing() throws Exception {
        Extensions.setOn(context, Extensions.KEEP_REPEAT_ONE, true);
        FakeRequest stream = router.next();
        Extensions.setOn(context, Extensions.KEEP_REPEAT_ONE, false);

        stream.callback.onResponse(200, state("spotify:track:a", "uid-1", true));
        stream.callback.onResponse(200, state("spotify:track:b", "uid-2", false));
        PlayerBridgeTest.awaitBridge();

        assertEquals(1, router.requests.size());
    }

    // ---- Where Spotify locks repeat one ----

    private static final List<String> AUTOPLAY = Collections.singletonList("autoplay");
    private static final KeepRepeatOne.Action LOOP = KeepRepeatOne.Action.LOOP;
    private static final KeepRepeatOne.Action NONE = KeepRepeatOne.Action.NONE;
    private static final KeepRepeatOne.Action BACK = KeepRepeatOne.Action.BACK;

    @Test
    public void autoplayLocksLoopTheSongInsteadOfSendingACommandSpotifyRefuses() {
        decider.onState("a", true, false, 0);

        assertEquals(LOOP, decider.onState("b", false, false, AUTOPLAY, 200_000, 100));
        assertEquals("another state for it plans the loop again", LOOP, decider.onState("b", false, false, AUTOPLAY, 200_000, 50_000));
    }

    @Test
    public void aSkipInAutoplayLoopsTheNewSong() {
        decider.onState("a", true, false, 0);
        decider.onState("b", false, false, AUTOPLAY, 200_000, 100);

        assertEquals("skipped mid-song", LOOP, decider.onState("c", false, false, AUTOPLAY, 400_000, 60_000));
    }

    @Test
    public void aLoopedSongThatRanOutGoesBackOnce() {
        decider.onState("a", true, false, 0);
        decider.onState("b", false, false, AUTOPLAY, 200_000, 100);

        assertEquals(BACK, decider.onState("c", false, false, AUTOPLAY, 400_000, 200_500));
        assertEquals("waits for the skip back", NONE, decider.onState("c", false, false, AUTOPLAY, 400_000, 201_000));
        assertEquals(LOOP, decider.onState("b", false, false, AUTOPLAY, 450_000, 201_500));
    }

    @Test
    public void aPausedLoopNeverCountsAsRunningOut() {
        decider.onState("a", true, false, 0);
        decider.onState("b", false, false, AUTOPLAY, Long.MAX_VALUE, 100);

        assertEquals(LOOP, decider.onState("c", false, false, AUTOPLAY, 400_000, 900_000));
    }

    @Test
    public void otherLocksAreLeftAlone() {
        decider.onState("a", true, false, 0);

        assertEquals(NONE, decider.onState("b", false, false, Arrays.asList("autoplay", "something_else"), 200_000, 100));
        assertTrue(decider.note().contains("something_else"));
    }

    @Test
    public void backFromAutoplayToALockFreeListTurnsRepeatOneBackOn() {
        decider.onState("a", true, false, 0);
        decider.onState("b", false, false, AUTOPLAY, 200_000, 100);

        assertEquals(KeepRepeatOne.Action.RESTORE, decider.onState("c", false, false, Collections.emptyList(), 300_000, 500_000));
    }

    @Test
    public void nothingLoopsUntilRepeatOneWasWanted() {
        assertEquals(NONE, decider.onState("b", false, false, AUTOPLAY, 200_000, 100));
    }

    @Test
    public void parseStateReadsTheLockThePositionAndWhetherItPlays() throws IOException {
        Esperanto.PlayerState state = Esperanto.parseState(lockedState("spotify:track:a", "uid-1", 1_000, 5_000, 230_000));

        assertEquals(AUTOPLAY, state.repeatTrackLocked);
        assertEquals(1_000, state.timestamp);
        assertEquals(5_000, state.position);
        assertEquals(230_000, state.duration);
        assertTrue(state.playing);
        assertFalse(state.paused);
        assertEquals(1_000 + 225_000, KeepRepeatOne.endAt(state, 99));
    }

    @Test
    public void seekToStartWritesPosition0() {
        assertArrayEquals(new byte[] {0x18, 0x00}, Esperanto.seekToStart());
    }

    @Test
    public void inAutoplayTheSongSeeksBackJustBeforeItEnds() throws Exception {
        Extensions.setOn(context, Extensions.KEEP_REPEAT_ONE, true);
        FakeRequest stream = router.next();

        stream.callback.onResponse(200, state("spotify:track:a", "uid-1", true));
        long now = System.currentTimeMillis();
        // b has 600 ms left, so the seek is due about 200 ms from now.
        stream.callback.onResponse(200, lockedState("spotify:track:b", "uid-2", now, 9_400, 10_000));

        FakeRequest seek = router.next();
        assertEquals("sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/SeekTo", seek.uri);
        assertArrayEquals(new byte[] {0x18, 0x00}, seek.body);
        seek.callback.onResponse(200, new byte[0]);
        waitFor(() -> Extensions.latestStatus(Extensions.KEEP_REPEAT_ONE).contains("推薦內容重播 1 次"));
    }

    /** A playing state for {@code uri}, with repeat one off and locked by autoplay. */
    static byte[] lockedState(String uri, String uid, long timestamp, long position, long duration) {
        Wire.Writer restrictions = new Wire.Writer();
        restrictions.string(9, "autoplay");
        Wire.Writer positionValue = new Wire.Writer();
        positionValue.varint(1, position);
        Wire.Writer durationValue = new Wire.Writer();
        durationValue.varint(1, duration);
        Wire.Writer state = new Wire.Writer();
        state.varint(1, timestamp);
        state.message(7, providedTrack(uri, uid));
        state.message(11, positionValue);
        state.message(12, durationValue);
        state.bool(13, true);
        state.bool(14, false);
        state.message(18, restrictions);
        return state.toByteArray();
    }

    private static Wire.Writer providedTrack(String uri, String uid) {
        Wire.Writer contextTrack = new Wire.Writer();
        contextTrack.string(1, uri);
        contextTrack.string(2, uid);
        Wire.Writer providedTrack = new Wire.Writer();
        providedTrack.message(1, contextTrack);
        return providedTrack;
    }

    static byte[] state(String uri, String uid, boolean repeatingTrack) {
        Wire.Writer options = new Wire.Writer();
        options.bool(1, false);
        options.bool(2, repeatingTrack);
        options.bool(3, repeatingTrack);
        Wire.Writer state = new Wire.Writer();
        state.message(7, providedTrack(uri, uid));
        state.message(17, options);
        return state.toByteArray();
    }

    private static void waitFor(java.util.function.BooleanSupplier condition) throws InterruptedException {
        long end = System.currentTimeMillis() + 5000;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > end) throw new AssertionError("timed out");
            Thread.sleep(10);
        }
    }
}
