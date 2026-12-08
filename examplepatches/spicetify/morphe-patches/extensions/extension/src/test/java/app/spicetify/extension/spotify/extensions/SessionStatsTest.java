package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ExtensionMenusTest.tap;
import static app.spicetify.extension.spotify.extensions.ExtensionMenusTest.texts;
import static app.spicetify.extension.spotify.extensions.SkipsTest.playing;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.util.Arrays;
import java.util.List;
import org.json.JSONException;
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

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class SessionStatsTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final long start = System.currentTimeMillis();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        SessionStats.clear(context);
        Extensions.setOn(context, SessionStats.ID, true);
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, SessionStats.ID, false);
        Extensions.setOn(context, SkipStats.ID, false);
        SessionStats.clear(context);
        SkipStats.COUNTS.clear(context);
    }

    @Test
    public void portsBojanraicsSessionStats() {
        assertEquals(SessionStats.ID,
                Extensions.port("bojanraic/spicetify-extensions/sesh-stats/dist/sesh-stats.js"));
    }

    @Test
    public void listeningAddsUpUntilAPauseOrTheSongsEnd() throws JSONException {
        at("a", 0, 0);
        paused("a", 10_000, 10_000);
        at("a", 60_000, 10_000);
        at("b", 500_000, 0); // a had 190 seconds left when it resumed

        assertEquals(200_000, session().getLong("listened"));
    }

    @Test
    public void countsSongsStartedFinishedSkippedAndHeard() throws JSONException {
        at("a", 0, 0);
        at("b", 40_000, 0);
        at("c", 240_000, 0);
        at("d", 245_000, 0);

        assertEquals(4, session().getInt("started"));
        assertEquals("b ran to its end", 1, session().getInt("finished"));
        assertEquals("a and c", 2, session().getInt("skipped"));
        assertEquals("c played for 5 seconds", 2, session().getJSONObject("songs").length());
    }

    @Test
    public void halfAnHourWithNothingPlayingStartsANewSession() throws JSONException {
        at("a", 0, 0);
        paused("a", 60_000, 60_000);
        long later = 60_000 + SessionStats.GAP_MILLIS;
        at("a", later, 60_000);
        assertEquals("30 minutes sharp is the same session", start, session().getLong("start"));

        paused("a", later + 1_000, 61_000);
        long muchLater = later + 1_000 + SessionStats.GAP_MILLIS + 1;
        at("a", muchLater, 61_000);

        assertEquals(start + muchLater, session().getLong("start"));
        assertEquals(0, session().getLong("listened"));
        assertEquals("the song it resumed counts", 1, session().getInt("started"));
    }

    @Test
    public void switchingSkipStatsMidSongDoesntCountTheSongTwice() throws Exception {
        router.next().callback.onResponse(200, SkipsTest.state("spotify:track:live", 0));
        SkipsTest.settle();

        Extensions.setOn(context, SkipStats.ID, true);
        Extensions.setOn(context, SkipStats.ID, false);

        assertEquals(1, session().getInt("started"));
    }

    @Test
    public void itsSheetShowsTheSessionAndStartsOver() {
        at("a", 0, 0);
        at("b", 40_000, 0);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout rows = new LinearLayout(activity);
        new SessionStats().settingsRows(rows, new LinearLayout(activity));

        List<String> shown = texts(rows);
        assertEquals("This session", shown.get(0));
        assertTrue(shown.toString(), shown.containsAll(Arrays.asList("Listening time", "00:40", "Songs started", "2",
                "Songs you skipped", "1", "1 heard for 30 seconds or more")));

        tap(rows, "Start over");
        tap(ShadowDialog.getLatestDialog(), "Clear");

        assertEquals(Arrays.asList("No session yet", "Play something while this is on."), texts(rows));
    }

    /** The song {@code name} is playing {@code position} ms in, as a state says {@code after} ms into the test. */
    private void at(String name, long after, long position) {
        Plays.onState(state(name, after, position), start + after);
    }

    private void paused(String name, long after, long position) {
        Esperanto.PlayerState state = state(name, after, position);
        state.paused = true;
        Plays.onState(state, start + after);
    }

    private Esperanto.PlayerState state(String name, long after, long position) {
        Esperanto.PlayerState state = playing(name, name);
        state.timestamp = start + after;
        state.positionAsOfTimestamp = position;
        return state;
    }

    private JSONObject session() {
        return SessionStats.session(context);
    }
}
