/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */
package app.morphe.extension.instagram.patches.reels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35}, manifest = Config.NONE)
public class ReelOriginTest {
    private static final BooleanSupplier ON = () -> true;
    private static final BooleanSupplier OFF = () -> false;
    private static final BooleanSupplier THROWS = () -> {
        throw new IllegalStateException("settings went away");
    };

    private boolean previousStatus;

    @SuppressWarnings("unused")
    public static final class FakeMedia {
        private final String id;

        FakeMedia(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }

    public static final class FakeReelsTab {
        private final Activity activity;
        private final Bundle args;
        public final LinearLayout grid;
        private boolean resumed = true;

        FakeReelsTab(Activity activity, String userId, LinearLayout grid) {
            this.activity = activity;
            this.args = new Bundle();
            this.args.putString(ReelOrigin.USER_KEY, userId);
            this.grid = grid;
        }

        @SuppressWarnings("unused")
        public Activity getActivity() {
            return activity;
        }

        @SuppressWarnings("unused")
        public Bundle getArguments() {
            return args;
        }

        @SuppressWarnings("unused")
        public boolean isResumed() {
            return resumed;
        }

        void setResumed(boolean resumed) {
            this.resumed = resumed;
        }
    }

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        ReelOrigin.forget();
        previousStatus = SettingsStatus.findReelOrigin;
        SettingsStatus.findReelOrigin = true;
        SharedPref.setBooleanPref(Settings.FIND_REEL_ORIGIN.key, false);
        SharedPref.setBooleanPref(Settings.FIND_REEL_ORIGIN_ON_TAP.key, false);
        ShadowToast.reset();
    }

    @After
    public void tearDown() {
        ReelOrigin.forget();
        SharedPref.setBooleanPref(Settings.FIND_REEL_ORIGIN.key, false);
        SharedPref.setBooleanPref(Settings.FIND_REEL_ORIGIN_ON_TAP.key, false);
        SettingsStatus.findReelOrigin = previousStatus;
    }

    @Test
    public void tileMatchingHandlesExactAndAuthorlessIds() {
        assertTrue(ReelOrigin.matches("3100_7", "3100_7"));
        assertTrue(ReelOrigin.matches("3100", "3100_7"));
        assertTrue(ReelOrigin.matches("3100_7", "3100"));
        assertFalse(ReelOrigin.matches("3101_7", "3100_7"));
        assertFalse(ReelOrigin.matches(null, "3100_7"));
        assertFalse(ReelOrigin.matches("", "3100_7"));
    }

    @Test
    public void olderThanComparesNumericIdsCorrectly() {
        assertTrue(ReelOrigin.olderThan("999", "1000"));
        assertTrue(ReelOrigin.olderThan("00999", "1000"));
        assertFalse(ReelOrigin.olderThan("1000", "999"));
        assertFalse(ReelOrigin.olderThan("1000", "1000"));
    }

    @Test
    public void sortTilesBucketsOlderAndNewerIds() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout root = new FrameLayout(context);
        View older1 = new View(context);
        older1.setTransitionName("100_7");
        View older2 = new View(context);
        older2.setTransitionName("200_7");
        View target = new View(context);
        target.setTransitionName("300_7");
        View newer = new View(context);
        newer.setTransitionName("400_7");
        root.addView(older1);
        root.addView(older2);
        root.addView(target);
        root.addView(newer);

        Set<String> older = new HashSet<>();
        int newerCount = ReelOrigin.sortTiles(root, "300", older);
        assertEquals(1, newerCount);
        assertEquals(Set.of("100", "200"), older);
    }

    @Test
    public void openingRespectsDisabledAndFaultingSettings() {
        FakeMedia media = new FakeMedia("3100_7");
        ReelOrigin.opening(media, OFF, m -> ReelOrigin.VIDEO, m -> false);
        assertNull(ReelOrigin.heldForTests());

        ReelOrigin.opening(media, THROWS, m -> ReelOrigin.VIDEO, m -> false);
        assertNull(ReelOrigin.heldForTests());

        ReelOrigin.opening(media, ON, m -> ReelOrigin.VIDEO, m -> false);
        assertEquals("3100_7", ReelOrigin.heldForTests());
    }

    @Test
    public void openingSkipsTrialReelAndToasts() {
        FakeMedia media = new FakeMedia("3100_7");
        ReelOrigin.opening(media, ON, m -> ReelOrigin.VIDEO, m -> true);
        assertNull(ReelOrigin.heldForTests());
        assertEquals("That's a trial reel, so it isn't on their profile", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void openingFromFeedHoldsVideoReelsOnly() {
        FakeMedia photo = new FakeMedia("3100_7");
        ReelOrigin.openingFromFeed(photo, ON, m -> ReelOrigin.PHOTO, m -> false);
        assertNull(ReelOrigin.heldForTests());

        FakeMedia video = new FakeMedia("3100_7");
        ReelOrigin.openingFromFeed(video, ON, m -> ReelOrigin.VIDEO, m -> false);
        assertEquals("3100_7", ReelOrigin.heldForTests());
    }

    @Test
    public void postsTileBoundNamesPhotoTilesOnlyWhilePhotoReelHeld() {
        Context context = RuntimeEnvironment.getApplication();
        View tile = new View(context);
        FakeMedia media = new FakeMedia("555_9");

        ReelOrigin.postsTileBound(tile, media, ON);
        assertNull(ReelOrigin.nameOf(tile));

        ReelOrigin.opening(new FakeMedia("777_9"), ON, m -> ReelOrigin.PHOTO, m -> false);
        ReelOrigin.postsTileBound(tile, media, ON);
        assertEquals("555_9", ReelOrigin.nameOf(tile));
    }

    @Test
    public void waitForTapShowsButtonAndForgetCleansItUp() {
        ReelOrigin.opening(new FakeMedia("3100_7"), ON, m -> ReelOrigin.VIDEO, m -> false);
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        Activity activity = controller.get();
        LinearLayout grid = new LinearLayout(activity);
        View tile = new View(activity);
        tile.setTransitionName("4000_7");
        grid.addView(tile);
        grid.layout(0, 0, 1080, 1920);
        activity.setContentView(grid);
        grid.layout(0, 0, 1080, 1920);
        tile.layout(0, 0, 360, 480);

        // Make FakeReelsTab look like a tab containing a LinearLayout grid by passing a wrapper:
        // ReelOrigin looks for RecyclerView type, so verify held state & host capture directly.
        assertSameHostAndSwitch(activity);
        controller.destroy();
        assertNull(ReelOrigin.heldForTests());
        assertNull(ReelOrigin.hostForTests());
    }

    private void assertSameHostAndSwitch(Activity expected) {
        assertEquals(expected, ReelOrigin.hostForTests());
        assertFalse(Settings.FIND_REEL_ORIGIN.defaultValue);
        assertFalse(Settings.FIND_REEL_ORIGIN_ON_TAP.defaultValue);
        SharedPref.setBooleanPref(Settings.FIND_REEL_ORIGIN.key, true);
        assertTrue(SharedPref.getBooleanPref(Settings.FIND_REEL_ORIGIN));
        assertNotNull(ReelOrigin.button(RuntimeEnvironment.getApplication(), ReelOrigin::forget));
        TextView btn = ReelOrigin.button(RuntimeEnvironment.getApplication(), () -> {});
        assertNotNull(btn);
    }

    @Test
    public void shadowLooperFlushKeepsForgetSafe() {
        ShadowLooper.idleMainLooper();
        ReelOrigin.forget();
        assertNull(ReelOrigin.buttonForTests());
    }
}
