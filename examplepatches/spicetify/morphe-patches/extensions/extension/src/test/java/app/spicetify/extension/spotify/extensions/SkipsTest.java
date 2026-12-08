package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** The engine behind the skip extensions, through Auto Skip's remix filter and Skip after timestamp. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class SkipsTest {
    private static final String SKIP_NEXT = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/SkipNext";

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        Extensions.preferences(context).edit().putBoolean("auto_skip:remix", true).commit();
        Extensions.setOn(context, AutoSkip.ID, true);
        Extensions.status(AutoSkip.ID, "not run");
    }

    @After
    public void tearDown() {
        for (String id : new String[] {AutoSkip.ID, SkipAfterTime.ID, Extensions.TRASH_BIN}) {
            Extensions.setOn(context, id, false);
        }
        TrashBin.clear(context);
    }

    @Test
    public void skipsAMatchingSongOnceAndSaysWhy() throws Exception {
        Skips.onState(playing("a", "Song - Remix"));
        Skips.onState(playing("a", "Song - Remix"));

        assertEquals(1, skips());
        router.requests.get(1).callback.onResponse(200, new byte[0]);
        settle();
        assertEquals("Skipped Song - Remix: remixes", Extensions.latestStatus(AutoSkip.ID));
    }

    @Test
    public void aSongThatDoesntMatchPlays() {
        Skips.onState(playing("a", "Song"));

        assertEquals(0, skips());
    }

    @Test
    public void goingBackToASkippedSongLetsItPlay() {
        Skips.onState(playing("b", "B remix"));
        Skips.onState(playing("c", "C"));

        Skips.onState(playing("b", "B remix"));

        assertEquals("only the first time", 1, skips());
    }

    @Test
    public void aListOnRepeatSkipsItAgain() {
        Skips.onState(playing("b", "B remix"));
        Esperanto.PlayerState ending = playing("c", "C");
        ending.positionAsOfTimestamp = ending.duration - 500;
        Skips.onState(ending);

        Skips.onState(playing("b", "B remix"));

        assertEquals("C ran to its end, so nobody went back", 2, skips());
    }

    @Test
    public void afterTooManyInARowTheNextPlaysAndItSaysSo_thenSkippingGoesOn() {
        for (int i = 0; i <= Skips.MAX_IN_A_ROW; i++) Skips.onState(playing("t" + i, "Remix " + i));

        assertEquals(Skips.MAX_IN_A_ROW, skips());
        assertEquals("Auto Skip stopped skipping after 10 songs in a row", Extensions.latestStatus(AutoSkip.ID));

        Skips.onState(playing("last", "Remix again"));
        assertEquals("the one that played ends the run", Skips.MAX_IN_A_ROW + 1, skips());
    }

    @Test
    public void nothingIsSkippedWhilePaused() {
        Esperanto.PlayerState paused = playing("a", "Remix");
        paused.paused = true;
        Skips.onState(paused);
        assertEquals(0, skips());

        Skips.onState(playing("a", "Remix"));

        assertEquals(1, skips());
    }

    @Test
    public void adsEpisodesAndTrashedSongsAreLeftAlone() {
        Esperanto.PlayerState ad = playing("ad", "Remix");
        ad.advertisement = true;
        Skips.onState(ad);
        Esperanto.PlayerState episode = playing("episode", "Remix");
        episode.episode = true;
        Skips.onState(episode);
        Extensions.setOn(context, Extensions.TRASH_BIN, true);
        TrashBin.setSong(context, "spotify:track:trashed", true);
        Skips.onState(playing("trashed", "Remix"));

        assertEquals("Trash Bin skips its own", 0, skips());
    }

    @Test
    public void aTimePassedWhenPausedOrSparedDoesNotSkip() {
        Extensions.setOn(context, SkipAfterTime.ID, true);
        SkipAfterTime.save(context, "30");
        Skips.onState(at("a", 10_000));
        Esperanto.PlayerState paused = at("a", 40_000);
        paused.paused = true;
        Skips.onState(paused);
        Skips.onState(at("a", 40_000));
        assertEquals("paused past it", 0, skips());

        Skips.onState(at("b", 10_000));
        Skips.spare();
        Skips.onState(at("b", 40_000));
        assertEquals("its menu let it play", 0, skips());

        Skips.onState(at("c", 10_000));
        Skips.onState(at("c", 40_000));
        assertEquals("seeking past it skips", 1, skips());
    }

    @Test
    public void aSongAlreadyPastTheTimeWhenWatchingStartsPlaysOn_andTheNextOneSkips() {
        Extensions.setOn(context, SkipAfterTime.ID, true);
        SkipAfterTime.save(context, "30");
        Skips.onState(at("a", 40_000));
        Skips.onState(at("a", 41_000));
        assertEquals(0, skips());

        Skips.onState(at("b", 40_000));

        assertEquals(1, skips());
    }

    @Test
    public void aSongSkipsWhenItReachesTheTime() throws Exception {
        Extensions.setOn(context, SkipAfterTime.ID, true);
        SkipAfterTime.save(context, "3");
        FakeRequest stream = router.next();

        stream.callback.onResponse(200, state("spotify:track:timed", 2_800));

        assertEquals("the clock reached the time", SKIP_NEXT, router.next().uri);
        assertEquals(1, skips());
    }

    private int skips() {
        int count = 0;
        for (FakeRequest request : router.requests) if (SKIP_NEXT.equals(request.uri)) count++;
        return count;
    }

    /** Waits for the bridge thread to run everything posted to it so far. */
    static void settle() throws InterruptedException {
        CountDownLatch done = new CountDownLatch(1);
        PlayerBridge.post(done::countDown);
        assertTrue(done.await(PlayerBridgeTest.CEILING_SECONDS, TimeUnit.SECONDS));
    }

    /** A song with the uri spotify:track:{@code name}, playing from its start. */
    static Esperanto.PlayerState playing(String name, String title) {
        Esperanto.PlayerState state = new Esperanto.PlayerState();
        state.trackUri = "spotify:track:" + name;
        state.trackUid = "uid-" + name;
        state.title = title;
        state.duration = 200_000;
        state.playbackSpeed = 1;
        state.timestamp = System.currentTimeMillis();
        return state;
    }

    private static Esperanto.PlayerState at(String name, long position) {
        Esperanto.PlayerState state = playing(name, "Song");
        state.positionAsOfTimestamp = position;
        return state;
    }

    /** A {@code ContextPlayerState} playing {@code uri}, {@code position} ms in, at normal speed. */
    static byte[] state(String uri, long position) {
        Wire.Writer track = new Wire.Writer();
        track.string(1, uri);
        track.string(2, "uid-timed");
        Wire.Writer provided = new Wire.Writer();
        provided.message(1, track);
        Wire.Writer at = new Wire.Writer();
        at.varint(1, position);
        Wire.Writer duration = new Wire.Writer();
        duration.varint(1, 200_000);
        Wire.Writer state = new Wire.Writer();
        state.varint(1, System.currentTimeMillis());
        state.message(7, provided);
        // Wire.Writer writes no doubles: OptionalDouble's tag for field 1, then 8 little-endian bytes.
        state.bytes(10, ByteBuffer.allocate(9).order(ByteOrder.LITTLE_ENDIAN).put((byte) 0x09).putDouble(1).array());
        state.message(11, at);
        state.message(12, duration);
        return state.toByteArray();
    }
}
