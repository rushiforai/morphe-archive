package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.CEILING_SECONDS;
import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.awaitBridge;
import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.onBridge;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.time.Duration;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class AutoplayTest {
    private static final String RESUME = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/Resume";
    private static final String LEFT_ALONE = "Left it alone: something was already playing";

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    /** A port of its own: it only ever runs once. */
    private final Autoplay autoplay = new Autoplay();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        ActivityTracker.install(context); // a new one, with no Activity on screen yet
        Extensions.setOn(context, Autoplay.ID, true); // on the main thread, which starts nothing
        Extensions.status(Autoplay.ID, "not run");
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, Autoplay.ID, false);
    }

    @Test
    public void aFreshStartResumesTheLastSongOnThisDeviceOnly() throws Exception {
        onScreen();
        coreStarts();
        FakeRequest stream = answerState(true, true); // loaded and paused

        FakeRequest resume = router.next();
        assertEquals(RESUME, resume.uri);
        assertArrayEquals(Esperanto.resumeHere(), resume.body);
        assertTrue("done listening", stream.cancelled);
        resume.callback.onResponse(200, new byte[0]);
        RandomSongTest.awaitToast("Autoplay: playing your last song");
    }

    @Test
    public void nothingIsResumedWhileSomethingPlays() throws Exception {
        onScreen();
        coreStarts();

        answerState(true, false);

        RandomSongTest.awaitStatus(Autoplay.ID, LEFT_ALONE);
        assertEquals("only the stream", 1, router.requests.size());
    }

    @Test
    public void norWhileAnotherAppPlays() throws Exception {
        shadowOf((AudioManager) context.getSystemService(Context.AUDIO_SERVICE)).setIsMusicActive(true);
        onScreen();
        coreStarts();

        answerState(true, true);

        RandomSongTest.awaitStatus(Autoplay.ID, LEFT_ALONE);
        assertEquals("only the stream", 1, router.requests.size());
    }

    @Test
    public void itWaitsForSpotifyToBeOnScreen() throws Exception {
        coreStarts();
        answerState(true, true);

        FutureTask<Integer> later = new FutureTask<>(router.requests::size);
        PlayerBridge.postDelayed(later, 3000); // past the first look
        assertEquals("a start in the background plays nothing", 1, (int) later.get(CEILING_SECONDS, TimeUnit.SECONDS));

        onScreen();
        assertEquals(RESUME, router.next().uri);
    }

    @Test
    public void theSettingsSwitchStartsNothing() throws Exception {
        onScreen();

        autoplay.onSwitch(context, true); // on the main thread, as the settings switch calls it

        awaitBridge();
        assertTrue(router.requests.isEmpty());
    }

    @Test
    public void aStartLongAfterTheProcessWasMadeIsNotAFreshOne() throws Exception {
        onScreen();
        ShadowSystemClock.advanceBy(Duration.ofSeconds(31));

        coreStarts();

        awaitBridge();
        assertTrue(router.requests.isEmpty());
    }

    @Test
    public void aLaterStartOfTheCoreDoesNothing() throws Exception {
        onScreen();
        coreStarts();
        answerState(true, false);
        RandomSongTest.awaitStatus(Autoplay.ID, LEFT_ALONE);

        coreStarts();

        awaitBridge();
        assertEquals("no second stream", 1, router.requests.size());
    }

    private static void onScreen() {
        Robolectric.buildActivity(Activity.class).setup();
    }

    /** As {@link Extensions#startEnabled} calls it, on the bridge thread. */
    private void coreStarts() throws Exception {
        onBridge(() -> {
            autoplay.onSwitch(context, true);
            return null;
        });
    }

    /** Answers the state stream Autoplay opened with the last song, loaded, playing or paused. */
    private FakeRequest answerState(boolean playing, boolean paused) throws InterruptedException {
        FakeRequest stream = router.next();
        Wire.Writer contextTrack = new Wire.Writer();
        contextTrack.string(1, "spotify:track:last");
        Wire.Writer providedTrack = new Wire.Writer();
        providedTrack.message(1, contextTrack);
        Wire.Writer state = new Wire.Writer();
        state.message(7, providedTrack);
        state.bool(13, playing);
        state.bool(14, paused);
        stream.callback.onResponse(200, state.toByteArray());
        return stream;
    }
}
