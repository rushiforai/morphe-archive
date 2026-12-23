package app.morphe.extension.pinedrama.wellbeing;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import app.morphe.extension.pinedrama.blockauthor.FeedVisibility;
import app.morphe.extension.pinedrama.playback.PausePlayback;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.Setting;

import com.ss.android.ugc.aweme.detail.ui.DetailActivity;
import com.ss.android.ugc.aweme.main.MainActivity;
import com.ss.android.ugc.aweme.series.innerfeed.activity.SeriesInnerFeedActivity;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

/**
 * An episode that ends in the feed carries on in PineDrama's episode player, a screen of its own,
 * with nobody touching anything. The hold, the feed lock and the fade used to stay behind on the
 * feed while the rest of the drama played (S22, 48.3.3, 2026-12-22).
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class FeedEpisodesTest {
    private final AtomicLong now = new AtomicLong(1_797_930_000_000L);
    private boolean screenTime;

    @Before public void setUp() throws Exception {
        Utils.setContext(RuntimeEnvironment.getApplication());
        screenTime = SettingsStatus.screenTimeEnabled;
        SettingsStatus.screenTimeEnabled = true;
        clear();
        SessionBudget.setClockForTests(now::get);
    }

    @After public void tearDown() throws Exception {
        SessionBudget.setClockForTests(null);
        clear();
        SettingsStatus.screenTimeEnabled = screenTime;
    }

    private static void clear() throws Exception {
        android.os.Handler handler = ReflectionHelpers.getStaticField(SessionLockOverlay.class, "MAIN");
        handler.removeCallbacksAndMessages(null);
        SessionBudget.awaitWritesForTests();
        // Named here, not in a static field: Settings can't load before setUp gives it a context.
        for (Setting<?> setting : new Setting<?>[]{Settings.SESSION_BUDGET_VIDEOS,
                Settings.SESSION_BUDGET_MINUTES, Settings.SESSION_BUDGET_LOCK_MINUTES,
                Settings.SESSION_BUDGET_RAMP, Settings.SESSION_BUDGET_FINISH_VIDEO,
                Settings.SESSION_BUDGET_STATE, Settings.FEED_LOCK}) setting.resetToDefault();
        SessionBudget.resetForTests();
        FinishLastVideo.resetForTests();
        FeedLock.resetForTests();
        FeedEpisodes.resetForTests();
        HoldRamp.resetForTests();
        SessionLockOverlay.resetForTests();
        ReflectionHelpers.callStaticMethod(PausePlayback.class, "resetForTests");
        seedHomeTab(null);
        SessionLockOverlay.sync();
    }

    /** The last video ends, PineDrama opens the next episode by itself, and the hold is there. */
    @Test public void theHoldFollowsTheEpisodeTheLastVideoRunsInto() {
        Settings.SESSION_BUDGET_FINISH_VIDEO.save(true);
        try (var main = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            openTheFeed(main.get());
            spendTheBudgetOn("episode-1");
            SessionBudgetNotice.show("episode-1");
            idle();
            assertTrue("the hold didn't wait for the last video", FinishLastVideo.pending());

            FinishLastVideo.onPlayCompleted("episode-1");
            try (var player = open(SeriesInnerFeedActivity.class, main)) {
                assertCovers("the next episode played on past the budget", player.get());
            }
            main.resume();
            idle();
            assertCovers("the hold didn't come back with the feed", main.get());
        }
    }

    /** The budget running out in that player, episodes later, holds it there too. */
    @Test public void aBudgetThatRunsOutInTheEpisodePlayerHoldsItThere() {
        try (var main = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            openTheFeed(main.get());
            try (var player = open(SeriesInnerFeedActivity.class, main)) {
                spendTheBudgetOn("episode-7");
                SessionLockOverlay.sync();
                idle();
                assertCovers("the hold stayed behind on the feed", player.get());

                // A rotation builds the screen again with the feed under it.
                player.recreate();
                idle();
                assertCovers("a rotation dropped the hold", player.get());
            }
        }
    }

    @Test public void theFeedLockFollowsAnEpisodeFromTheFeed() {
        try (var main = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            openTheFeed(main.get());
            try (var player = open(SeriesInnerFeedActivity.class, main)) {
                Settings.FEED_LOCK.save(true);
                SessionLockOverlay.sync();
                assertCovers("the lock stayed behind on the feed", player.get());

                player.recreate();
                idle();
                assertCovers("a rotation dropped the lock", player.get());
            }
        }
    }

    /**
     * The lock covers the feed only when it's sure of it, and the budget covers what looks like it.
     * An episode opened while the Home tab is unknown follows the same split.
     */
    @Test public void theFeedLockLeavesAnEpisodeAloneThatMayNotBeFromTheFeed() {
        try (var main = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            openTheFeed(main.get());
            seedHomeTab(null);
            assertTrue("the budget no longer takes an unknown tab for the feed",
                    FeedVisibility.isOnFeed(main.get()));
            try (var player = open(SeriesInnerFeedActivity.class, main)) {
                Settings.FEED_LOCK.save(true);
                assertUncovered("the lock covered an episode it can't place", player.get());

                spendTheBudgetOn("episode-4");
                SessionLockOverlay.sync();
                assertCovers("the hold left it alone too", player.get());
            }
        }
    }

    /**
     * Android closes PineDrama in the background and brings back the episode that was on top, with
     * no main activity under it. The hold started from the main activity's onCreate alone, so the
     * episode played on through it (S25, 48.3.3, 2026-12-22).
     */
    @Test public void anEpisodeAndroidBringsBackAloneIsHeldToo() {
        Utils.setActivity(null);
        ScreenTime.onApplication(RuntimeEnvironment.getApplication());
        spendTheBudgetOn("episode-5");

        Bundle fromTheFeed = new Bundle();
        fromTheFeed.putBoolean("hushpine_episode_from_feed", true);
        try (var player = Robolectric.buildActivity(SeriesInnerFeedActivity.class)
                .setup(fromTheFeed).visible()) {
            idle();
            assertCovers("the episode came back without the hold", player.get());
            assertTrue("the held episode kept its sound", quietened());
        }
    }

    /** One from a profile or search that comes back the same way plays, sound and all. */
    @Test public void anotherEpisodeAndroidBringsBackAloneKeepsPlaying() {
        Utils.setActivity(null);
        ScreenTime.onApplication(RuntimeEnvironment.getApplication());
        spendTheBudgetOn("episode-6");

        try (var player = Robolectric.buildActivity(SeriesInnerFeedActivity.class)
                .setup(new Bundle()).visible()) {
            idle();
            assertUncovered("an episode from a profile was covered", player.get());
            assertFalse("an episode from a profile lost its sound", quietened());
        }
    }

    @Test public void theFadeFollowsAnEpisodeFromTheFeed() {
        Settings.SESSION_BUDGET_RAMP.save(true);
        Settings.SESSION_BUDGET_MINUTES.save(1);
        Settings.SESSION_BUDGET_LOCK_MINUTES.save(10);
        try (var main = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            openTheFeed(main.get());
            try (var player = open(SeriesInnerFeedActivity.class, main)) {
                SessionBudget.noteVideo("episode-2");
                for (int second = 0; second <= 40; second++) {
                    SessionBudget.noteWatching();
                    now.addAndGet(1_000L);
                }
                HoldRamp.syncNowForTests();
                idle();
                assertNotNull("nothing faded with twenty seconds left", HoldRamp.coverForTests());
                assertSame(root(player.get()), HoldRamp.coverForTests().getParent());
            }
            // Nothing asks about the fade again until the next video plays.
            assertNull("the fade still holds the closed player", HoldRamp.coverForTests());
        }
    }

    /** One the reader picked on another tab, on a profile or in search keeps playing. */
    @Test public void anEpisodeFromAnotherTabOrAProfileKeepsPlaying() {
        try (var main = Robolectric.buildActivity(MainActivity.class).setup().visible()) {
            View home = openTheFeed(main.get());
            spendTheBudgetOn("before");
            home.setSelected(false);
            try (var player = open(SeriesInnerFeedActivity.class, main)) {
                assertUncovered("an episode from Discover was covered", player.get());
            }
            home.setSelected(true);
            try (var profile = open(DetailActivity.class, main);
                 var player = open(SeriesInnerFeedActivity.class, profile)) {
                assertUncovered("an episode from a profile's video was covered", player.get());
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private static View openTheFeed(MainActivity main) {
        View home = new View(main);
        root(main).addView(home, new android.widget.FrameLayout.LayoutParams(96, 100,
                android.view.Gravity.BOTTOM));
        home.setSelected(true);
        seedHomeTab(home);
        Utils.setActivity(main);
        PausePlayback.install(main);
        idle();
        assertTrue("the fixture isn't on the feed", FeedVisibility.isOnFeed(main));
        return home;
    }

    /** Opens a screen over another the way Android does: created while the old one is in front. */
    private static <T extends Activity> ActivityController<T> open(
            Class<T> screen, ActivityController<?> over) {
        over.pause();
        ActivityController<T> opened = Robolectric.buildActivity(screen).setup().visible();
        idle();
        return opened;
    }

    private static void spendTheBudgetOn(String last) {
        Settings.SESSION_BUDGET_VIDEOS.save(1);
        Settings.SESSION_BUDGET_LOCK_MINUTES.save(10);
        SessionBudget.noteVideo(last);
        assertTrue("the budget didn't run out", SessionBudget.claimNotice());
        assertTrue("no hold started", SessionBudget.isLocked());
    }

    private static void assertCovers(String message, Activity screen) {
        View panel = overlay();
        assertNotNull(message, panel);
        assertSame(message, root(screen), panel.getParent());
        assertEquals(message, View.VISIBLE, panel.getVisibility());
    }

    private static void assertUncovered(String message, Activity screen) {
        SessionLockOverlay.sync();
        View panel = overlay();
        assertFalse(message, panel != null && panel.getParent() == root(screen));
        assertFalse(message, panel != null && panel.getVisibility() == View.VISIBLE);
    }

    private static ViewGroup root(Activity activity) {
        return activity.findViewById(android.R.id.content);
    }

    private static View overlay() {
        WeakReference<View> reference =
                ReflectionHelpers.getStaticField(SessionLockOverlay.class, "overlayReference");
        return reference.get();
    }

    private static boolean quietened() {
        return ReflectionHelpers.<Boolean>getStaticField(SessionLockOverlay.class, "quietened");
    }

    private static void seedHomeTab(View home) {
        ReflectionHelpers.setStaticField(FeedVisibility.class, "homeTabReference", new WeakReference<>(home));
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }
}
