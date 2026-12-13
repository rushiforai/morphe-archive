package app.morphe.extension.pinedrama.interaction;

import static org.junit.Assert.*;

import app.morphe.extension.pinedrama.SettingsContextRule;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * The edge seek and the double-tap seeks reach the player through PlayerController's player
 * getter. TikTok names it getPlayerManager(); PineDrama 48.2.3's PlayerController renames it,
 * and its one no-argument method whose return type declares seek(float) is that getter. These
 * controllers have no getPlayerManager(), so a lookup by that name seeks nothing.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class FeedSeekTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After public void tearDown() {
        FeedSeek.forget();
    }

    /** The manager's type, an interface each build renames. */
    public interface Seekable {
        void seek(float percentage);
    }

    public static final class Engine implements Seekable {
        public float percentage = Float.NaN;
        @Override public void seek(float percentage) { this.percentage = percentage; }
    }

    /** Has a seek, but not one taking a float. */
    public static final class Scrubber {
        public void seek(int milliseconds) {}
    }

    /** A controller as a renamed build ships it, beside methods a looser match would take. */
    public static class RenamedController {
        public final Engine engine = new Engine();
        public String title() { return "clip"; }
        public Scrubber scrubber() { return new Scrubber(); }
        public Seekable managerFor(int index) { return null; }
        public static Seekable shared() { return null; }
        public final Seekable renamedManagerGetter() { return engine; }
    }

    /** The app's own controller extends PlayerController, so the getter sits on the parent. */
    public static final class RegionalController extends RenamedController {}

    /** Two differently named getters that both fit. */
    public static final class TwoGetters {
        public final Engine first = new Engine();
        public final Engine second = new Engine();
        public Seekable one() { return first; }
        public Engine two() { return second; }
    }

    @Test public void seeksThroughTheRenamedPlayerGetter() {
        RegionalController controller = new RegionalController();
        FeedSeek.recordProgress(controller, "clip-1", 10_000L, 40_000L);

        assertTrue("the getter returning a seek(float) type is found by its shape", FeedSeek.seekBy("clip-1", 5_000L));
        assertEquals(37.5f, controller.engine.percentage, 0.001f);
        assertTrue("a second press counts from where the first landed", FeedSeek.seekBy("clip-1", 5_000L));
        assertEquals(50f, controller.engine.percentage, 0.001f);
    }

    @Test public void twoGettersThatFitSeekNothing() {
        TwoGetters controller = new TwoGetters();
        FeedSeek.recordProgress(controller, "clip-2", 10_000L, 40_000L);

        assertFalse(FeedSeek.seekBy("clip-2", 5_000L));
        assertTrue(Float.isNaN(controller.first.percentage));
        assertTrue(Float.isNaN(controller.second.percentage));
    }
}
