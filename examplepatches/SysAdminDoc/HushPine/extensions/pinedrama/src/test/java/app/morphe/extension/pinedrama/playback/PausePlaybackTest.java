package app.morphe.extension.pinedrama.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.blockauthor.FeedVisibility;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * The feed keeps playing behind an open comment sheet, and it starts itself again every time
 * the app comes back. Neither is something the reader asked for, so both ask for the audio focus,
 * which is how one app tells another to stop. These cover the focus, the sheet and the catcher;
 * the pause on PineDrama's own player is in wellbeing.PauseSwitchPlaybackTest.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class PausePlaybackTest {
    public static class HostActivity extends Activity {
    }

    @Before public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        SettingsStatus.screenTimeEnabled = true;
        Settings.NO_RESUME_ON_FOREGROUND.resetToDefault();
        Settings.PAUSE_FIRST_VIDEO.resetToDefault();
        Settings.SESSION_BUDGET_VIDEOS.resetToDefault();
        Settings.SESSION_BUDGET_MINUTES.resetToDefault();
        Settings.SESSION_BUDGET_STATE.resetToDefault();
        // Both switches stand down under a hold, and the budget's state is static and shared
        // with every other suite in this sandbox, so without this the class passes or fails on
        // whichever suite happened to run before it. Not clear(): that arms the undo, and the
        // Playback page then says something different, which is another suite's business.
        org.robolectric.util.ReflectionHelpers.callStaticMethod(
                app.morphe.extension.pinedrama.wellbeing.SessionBudget.class, "resetForTests");
        PausePlayback.resetForTests();
    }

    @After public void tearDown() {
        SettingsStatus.screenTimeEnabled = false;
        PausePlayback.resetForTests();
        Settings.NO_RESUME_ON_FOREGROUND.resetToDefault();
        Settings.PAUSE_FIRST_VIDEO.resetToDefault();
    }

    /**
     * Back from one of PineDrama's own screens, the feed resumes before that screen stops. Taking
     * that stop for leaving the app froze the hold's countdown and gated the feed behind a tap.
     */
    @Test public void aScreenOfPineDramasOwnClosingIsNotLeavingTheApp() {
        try (var feedOwner = Robolectric.buildActivity(HostActivity.class).create();
             var other = Robolectric.buildActivity(Activity.class)) {
            PausePlayback.install(feedOwner.get());
            feedOwner.start().resume().visible();

            feedOwner.pause();
            other.create().start().resume();
            feedOwner.stop();
            assertFalse("opening a screen over the feed counted as leaving", PausePlayback.wasAwayForTests());

            other.pause();
            feedOwner.restart().resume();
            other.stop().destroy();
            assertFalse("closing it after the feed came back counted as leaving", PausePlayback.wasAwayForTests());

            feedOwner.pause().stop();
            assertTrue("leaving the app was not noticed", PausePlayback.wasAwayForTests());
        }
    }

    /**
     * Coming back to the app holds the feed until one tap. The tap is taken and does nothing but
     * hand the feed back: the sound, and the video if the cover paused it.
     */
    @Test public void comingBackHoldsTheFeedUntilATap() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            int before = root.getChildCount();

            PausePlayback.setWasAwayForTests(true);
            PausePlayback.onForeground(activity);

            assertTrue("returning did not hold the feed", PausePlayback.quietenedForTests());
            View catcher = PausePlayback.catcherForTests();
            assertNotNull("nothing was waiting for the tap", catcher);
            assertTrue("the catcher does not take a tap", catcher.isClickable());

            catcher.performClick();
            assertFalse("the tap did not start the feed", PausePlayback.quietenedForTests());
            assertNull("the catcher stayed on the feed", PausePlayback.catcherForTests());
            assertEquals("the catcher was left behind", before, root.getChildCount());
        }
    }

    /** A mouse wheel over the catcher leaves the paused feed where it is until the tap. */
    @Test public void aWheelOverTheCatcherNeverReachesTheFeed() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            View feed = new View(activity);
            root.addView(feed, new FrameLayout.LayoutParams(-1, -1));
            int[] turns = app.morphe.extension.pinedrama.Wheel.count(feed);

            PausePlayback.setWasAwayForTests(true);
            PausePlayback.onForeground(activity);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            View catcher = PausePlayback.catcherForTests();
            assertNotNull(catcher);
            assertTrue("nothing took the wheel", app.morphe.extension.pinedrama.Wheel.turn(root));
            assertEquals("a wheel over the catcher scrolled the feed", 0, turns[0]);

            catcher.performClick();
            assertTrue(app.morphe.extension.pinedrama.Wheel.turn(root));
            assertEquals("the fixture's wheel never reaches the feed", 1, turns[0]);
        }
    }

    /**
     * The stop says what it is and what ends it, and it is the only thing on the page.
     *
     * <p>The catcher was a transparent view, so coming back to the app looked like a frozen,
     * silent feed with nothing to say why. And a screen reader could swipe straight through it
     * to the like and comment buttons underneath, the way it cannot through the hold panel.
     */
    @Test public void comingBackSaysWhatToDoAndCurtainsTheFeed() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            View feed = new View(activity);
            root.addView(feed);
            PausePlayback.setWasAwayForTests(true);
            PausePlayback.onForeground(activity);

            View catcher = PausePlayback.catcherForTests();
            assertNotNull(catcher);
            assertTrue("the catcher has nothing drawn in it", catcher instanceof ViewGroup);
            android.widget.TextView hint = null;
            for (int i = 0; i < ((ViewGroup) catcher).getChildCount(); i++) {
                View child = ((ViewGroup) catcher).getChildAt(i);
                if (child instanceof android.widget.TextView) hint = (android.widget.TextView) child;
            }
            assertNotNull("the catcher shows no label", hint);
            assertEquals("Tap to start the feed", hint.getText().toString());
            assertEquals(View.VISIBLE, hint.getVisibility());
            assertEquals("the label is a second stop for a screen reader",
                    View.IMPORTANT_FOR_ACCESSIBILITY_NO, hint.getImportantForAccessibility());
            if (android.os.Build.VERSION.SDK_INT >= 28) {
                assertEquals("the stop is not announced when it arrives",
                        "Tap to start the feed", String.valueOf(catcher.getAccessibilityPaneTitle()));
            }
            assertEquals("a screen reader can still reach the feed under the catcher",
                    View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS,
                    feed.getImportantForAccessibility());

            catcher.performClick();
            assertNull(PausePlayback.catcherForTests());
            assertEquals("the feed was left hidden from a screen reader after the tap",
                    View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, feed.getImportantForAccessibility());
        }
    }

    /**
     * Leaving the feed takes the catcher with it and hands the sound back.
     *
     * <p>The tab bar is kept clear so Profile and Inbox are one tap away, but the page that
     * opens is drawn under the same content root, and the catcher stayed over it: the first
     * tap there was eaten and the sound was held for a feed nobody was looking at.
     */
    @Test public void leavingTheFeedTakesTheCatcherAndHandsBackTheSound() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            View homeTab = new View(activity);
            homeTab.setId(0x7f0a4b89);
            homeTab.setSelected(true);
            root.addView(homeTab, new FrameLayout.LayoutParams(60, 40));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", homeTab.getId());
            try {
                PausePlayback.setWasAwayForTests(true);
                PausePlayback.onForeground(activity);
                assertNotNull(PausePlayback.catcherForTests());
                assertTrue(PausePlayback.quietenedForTests());

                // A layout pass on the feed itself changes nothing.
                root.getViewTreeObserver().dispatchOnGlobalLayout();
                assertNotNull("a layout on the feed took the catcher down",
                        PausePlayback.catcherForTests());

                // The reader taps Profile: the Home tab is no longer the selected one.
                homeTab.setSelected(false);
                root.getViewTreeObserver().dispatchOnGlobalLayout();
                assertNull("the catcher stayed up over a page that is not the feed",
                        PausePlayback.catcherForTests());
                assertFalse("the sound was held for a feed nobody is looking at",
                        PausePlayback.quietenedForTests());
            } finally {
                FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", 0);
            }
        }
    }

    /**
     * A catcher PineDrama took off the page goes back over the feed.
     *
     * <p>A content root PineDrama rebuilds loses the catcher with everything else. It was still
     * held, so the feed stayed curtained with nothing left to tap, and the curtain would have
     * stayed for good once the catcher was collected. Dropping it instead would start the feed
     * without the tap Pause first video asks for.
     */
    @Test public void aCatcherPineDramaTookOffGoesBackOverTheFeed() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            View feed = new View(activity);
            root.addView(feed);
            View homeTab = new View(activity);
            homeTab.setId(0x7f0a4b89);
            homeTab.setSelected(true);
            root.addView(homeTab, new FrameLayout.LayoutParams(60, 40));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", homeTab.getId());
            try {
                PausePlayback.setWasAwayForTests(true);
                PausePlayback.onForeground(activity);
                View catcher = PausePlayback.catcherForTests();
                assertNotNull(catcher);
                assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS,
                        feed.getImportantForAccessibility());

                root.removeView(catcher);
                View rebuilt = new View(activity);
                root.addView(rebuilt, 0);
                root.getViewTreeObserver().dispatchOnGlobalLayout();
                assertTrue("the catcher wasn't put back over the feed",
                        catcher.getParent() == root
                                && root.indexOfChild(catcher) == root.getChildCount() - 1);
                assertTrue("a different catcher went up", PausePlayback.catcherForTests() == catcher);
                assertEquals("the page drawn since isn't behind the catcher",
                        View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS,
                        rebuilt.getImportantForAccessibility());
                assertTrue("the feed started without its tap", PausePlayback.quietenedForTests());

                catcher.performClick();
                assertNull(PausePlayback.catcherForTests());
                assertEquals("the feed stayed curtained after the tap",
                        View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, feed.getImportantForAccessibility());
                assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, rebuilt.getImportantForAccessibility());
            } finally {
                FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", 0);
            }
        }
    }

    /**
     * A root that takes off what it doesn't know on every layout pass would loop with the catcher
     * going back, each addView asking for another pass, for as long as the feed waits. After a
     * few tries the catcher and its curtain go, and the feed isn't started for the reader.
     */
    @Test public void aCatcherTakenOffOnEveryPassIsLetGo() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            View feed = new View(activity);
            root.addView(feed);
            View homeTab = new View(activity);
            homeTab.setId(0x7f0a4b89);
            homeTab.setSelected(true);
            root.addView(homeTab, new FrameLayout.LayoutParams(60, 40));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", homeTab.getId());
            View[] seen = new View[1];
            // PineDrama's own listener, there before the catcher: whatever isn't its own comes off.
            android.view.ViewTreeObserver.OnGlobalLayoutListener strip = () -> {
                if (seen[0] != null && seen[0].getParent() == root) root.removeView(seen[0]);
            };
            root.getViewTreeObserver().addOnGlobalLayoutListener(strip);
            int[] putBack = new int[1];
            root.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(View parent, View child) {
                    if (child == seen[0]) putBack[0]++;
                }

                @Override public void onChildViewRemoved(View parent, View child) {}
            });
            try {
                PausePlayback.setWasAwayForTests(true);
                PausePlayback.onForeground(activity);
                seen[0] = PausePlayback.catcherForTests();
                assertNotNull(seen[0]);

                root.getViewTreeObserver().dispatchOnGlobalLayout();
                assertTrue("the first time it was taken off, it wasn't put back",
                        seen[0].getParent() == root && PausePlayback.catcherForTests() == seen[0]);
                assertTrue(PausePlayback.quietenedForTests());
                for (int pass = 0; pass < 20; pass++) root.getViewTreeObserver().dispatchOnGlobalLayout();

                assertEquals("the catcher kept going back", PausePlayback.MAX_PUTS_BACK, putBack[0]);
                assertNull(PausePlayback.catcherForTests());
                assertNull(seen[0].getParent());
                assertEquals("the feed stayed curtained with nothing over it",
                        View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, feed.getImportantForAccessibility());
                assertFalse("the feed kept its sound held", PausePlayback.quietenedForTests());
            } finally {
                root.getViewTreeObserver().removeOnGlobalLayoutListener(strip);
                root.setOnHierarchyChangeListener(null);
                FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", 0);
            }
        }
    }

    /**
     * The feed lock's hold has to stay on top. A catcher put up over it took the first tap and
     * Tab stop, which could start the feed behind the lock, and its curtain hid the hold's title
     * and way out from a reader and a keyboard.
     */
    @Test public void aCatcherGoesUnderTheFeedLocksHold() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        Settings.FEED_LOCK.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            View feed = new View(activity);
            root.addView(feed);
            View homeTab = new View(activity);
            homeTab.setId(0x7f0a4b89);
            homeTab.setSelected(true);
            root.addView(homeTab, new FrameLayout.LayoutParams(60, 40));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", homeTab.getId());
            try {
                app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay.sync();
                assertEquals("the feed lock put up no hold", 3, root.getChildCount());
                ViewGroup hold = (ViewGroup) root.getChildAt(2);

                PausePlayback.setWasAwayForTests(true);
                PausePlayback.onForeground(activity);
                View catcher = PausePlayback.catcherForTests();
                assertNotNull(catcher);
                assertTrue("the catcher went up over the hold",
                        root.indexOfChild(catcher) < root.indexOfChild(hold));
                assertHoldInReach(hold);
                // From the moment it's added, not from the hold's next layout pass.
                assertBehindTheHold(catcher);

                root.removeView(catcher);
                root.getViewTreeObserver().dispatchOnGlobalLayout();
                assertTrue("the catcher was put back over the hold",
                        catcher.getParent() == root && root.indexOfChild(catcher) < root.indexOfChild(hold));
                assertHoldInReach(hold);
                assertBehindTheHold(catcher);
            } finally {
                FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", 0);
                Settings.FEED_LOCK.resetToDefault();
                app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay.sync();
                // The hold's countdown is static: finished here so no later suite finds it ticking.
                Runnable tick = org.robolectric.util.ReflectionHelpers.getStaticField(
                        app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay.class, "TICK");
                android.os.Handler handler = org.robolectric.util.ReflectionHelpers.getStaticField(
                        app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay.class, "MAIN");
                handler.removeCallbacks(tick);
                tick.run();
            }
        }
    }

    private static void assertHoldInReach(ViewGroup hold) {
        assertTrue("the catcher's curtain hid the hold from a reader",
                hold.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        assertTrue("the catcher's curtain took the hold's buttons out of Tab's reach",
                hold.getDescendantFocusability() != ViewGroup.FOCUS_BLOCK_DESCENDANTS);
    }

    private static void assertBehindTheHold(View catcher) {
        assertEquals("a reader can reach the catcher under the hold",
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS, catcher.getImportantForAccessibility());
        assertFalse("the catcher under the hold is a Tab stop", catcher.isFocusable());
    }

    /**
     * Two curtains over one root: the later one lifting must not hand the feed back while the
     * earlier one is still up. The hold panel and the tap catcher share the curtain.
     */
    @Test public void aLaterCurtainLiftingLeavesTheEarlierOnesCover() {
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            ViewGroup root = activity.findViewById(android.R.id.content);
            View feed = new View(activity);
            View catcher = new View(activity);
            View panel = new View(activity);
            root.addView(feed);
            root.addView(catcher);
            root.addView(panel);

            app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay.hideBehind(root, catcher, true);
            app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay.hideBehind(root, panel, true);
            assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS,
                    catcher.getImportantForAccessibility());

            app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay.hideBehind(root, panel, false);
            assertEquals("the hold lifting handed the feed back under the catcher",
                    View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS,
                    feed.getImportantForAccessibility());
            assertEquals("the catcher itself was left curtained",
                    View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, catcher.getImportantForAccessibility());

            app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay.hideBehind(root, catcher, false);
            assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO, feed.getImportantForAccessibility());
        }
    }

    /** A resume that follows no stop is a dialog closing, not the reader coming back. */
    @Test public void aResumeWithoutHavingLeftIsNotAReturn() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);

            PausePlayback.onForeground(activity);

            assertFalse("a resume that never left held the feed",
                    PausePlayback.quietenedForTests());
            assertNull(PausePlayback.catcherForTests());
        }
    }

    /**
     * And the app going away hands everything back, whatever state it was in. A sheet dismissed
     * while nobody was looking, or a catcher on an activity that is being torn down, would
     * otherwise leave the feed quiet for the life of the process.
     */
    @Test public void theAppGoingAwayHandsBackTheSoundAndTheCatcher() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            PausePlayback.setWasAwayForTests(true);
            PausePlayback.onForeground(activity);
            assertTrue(PausePlayback.quietenedForTests());
            assertNotNull(PausePlayback.catcherForTests());

            PausePlayback.onBackground();
            Shadows.shadowOf(Looper.getMainLooper()).idle();

            assertFalse("the feed stayed quiet after the app went away",
                    PausePlayback.quietenedForTests());
            assertNull("the catcher outlived the screen it was on",
                    PausePlayback.catcherForTests());
        }
    }

    /** And with the switch off, returning is left exactly as it was. */
    @Test public void withTheSwitchOffReturningChangesNothing() {
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            PausePlayback.setWasAwayForTests(true);
            PausePlayback.onForeground(activity);
            assertFalse(PausePlayback.quietenedForTests());
            assertNull(PausePlayback.catcherForTests());
        }
    }

    /**
     * The tab bar keeps its own tap. A reader who comes back to open their messages should not
     * have to spend a tap on the feed first, which is the same courtesy the session hold owes.
     */
    @Test public void theCatcherLeavesTheTabBarAlone() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            PausePlayback.setWasAwayForTests(true);
            PausePlayback.onForeground(activity);

            View catcher = PausePlayback.catcherForTests();
            assertNotNull(catcher);
            var params = (FrameLayout.LayoutParams) catcher.getLayoutParams();
            assertEquals("the catcher does not ask the overlay where the tabs are",
                    app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay
                            .navigationHeight(activity, root),
                    params.bottomMargin);
        }
    }

    /** What a launcher sends for a tap on the icon. */
    private static Intent launcher() {
        return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
    }

    /**
     * Opened from its icon, the feed's first video waits for one tap (#83), and only the first:
     * coming back from another of PineDrama's own screens later in the same run isn't a start.
     */
    @Test public void aStartFromTheLauncherHoldsTheFirstVideoUntilATapOnce() {
        Settings.PAUSE_FIRST_VIDEO.save(true);
        try (var feedOwner = Robolectric.buildActivity(HostActivity.class, launcher()).create();
             var other = Robolectric.buildActivity(Activity.class)) {
            Utils.setActivity(feedOwner.get());
            PausePlayback.install(feedOwner.get());
            feedOwner.start().resume().visible();

            var audio = org.robolectric.Shadows.shadowOf((android.media.AudioManager)
                    RuntimeEnvironment.getApplication().getSystemService(android.content.Context.AUDIO_SERVICE));
            assertNull("waiting for the tap paused another app's music", audio.getLastAudioFocusRequest());
            View catcher = PausePlayback.catcherForTests();
            assertNotNull("nothing was waiting for the tap", catcher);
            catcher.performClick();
            assertFalse("the tap did not start the feed", PausePlayback.quietenedForTests());
            assertNull(PausePlayback.catcherForTests());

            feedOwner.pause();
            other.create().start().resume();
            feedOwner.stop();
            other.pause();
            feedOwner.restart().resume();
            other.stop().destroy();
            assertNull("a later return to the feed was held as a start", PausePlayback.catcherForTests());
            assertFalse(PausePlayback.quietenedForTests());
        }
    }

    /** A link, a notification or a shortcut starts PineDrama to open something, and that plays. */
    @Test public void aStartThatCameToOpenSomethingIsNotHeld() {
        Settings.PAUSE_FIRST_VIDEO.save(true);
        Intent link = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.tiktok.com/@creator_name/video/7312345678901234567"));
        try (var feedOwner = Robolectric.buildActivity(HostActivity.class, link).create()) {
            Utils.setActivity(feedOwner.get());
            PausePlayback.install(feedOwner.get());
            feedOwner.start().resume().visible();

            assertFalse("a link's video was held", PausePlayback.quietenedForTests());
            assertNull(PausePlayback.catcherForTests());
        }

        assertTrue(PausePlayback.startedFromTheLauncher(launcher()));
        assertFalse("a shortcut with a page to open",
                PausePlayback.startedFromTheLauncher(launcher().setData(Uri.parse("snssdk1233://search"))));
        assertFalse("a notification's own action", PausePlayback.startedFromTheLauncher(
                new Intent("com.ss.android.ugc.aweme.push").addCategory(Intent.CATEGORY_DEFAULT)));
        assertFalse("ACTION_MAIN alone, without the launcher's category",
                PausePlayback.startedFromTheLauncher(new Intent(Intent.ACTION_MAIN)));
        assertFalse(PausePlayback.startedFromTheLauncher(null));
        assertFalse("a notification sent as the launcher's intent, marked by PineDrama's push extra",
                PausePlayback.startedFromTheLauncher(launcher().putExtra("from_notification", true)));
        assertFalse("a notification sent as the launcher's intent with a tab to open",
                PausePlayback.startedFromTheLauncher(launcher().putExtra(
                        "com.ss.android.ugc.aweme.intent.extra.EXTRA_AWEME_PUSH_TAB", "inbox")));
        assertFalse("a reopen from Recents after Android closed PineDrama",
                PausePlayback.startedFromTheLauncher(launcher().addFlags(Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY)));
    }

    /**
     * Android closed PineDrama in the background and builds its screen again for a reopen from
     * Recents: the intent is the launcher's from the first start, without the history flag, and
     * the saved state is what says the reader was already watching.
     */
    @Test public void aScreenBuiltAgainFromSavedStateIsNotHeld() {
        Settings.PAUSE_FIRST_VIDEO.save(true);
        try (var feedOwner = Robolectric.buildActivity(HostActivity.class, launcher()).create(new Bundle())) {
            Utils.setActivity(feedOwner.get());
            PausePlayback.install(feedOwner.get(), new Bundle());
            feedOwner.start().resume().visible();

            assertFalse("a rebuilt screen was held as a start", PausePlayback.quietenedForTests());
            assertNull(PausePlayback.catcherForTests());
        }
    }

    @Test public void withTheFirstVideoSwitchOffAStartFromTheLauncherPlays() {
        try (var feedOwner = Robolectric.buildActivity(HostActivity.class, launcher()).create()) {
            Utils.setActivity(feedOwner.get());
            PausePlayback.install(feedOwner.get());
            feedOwner.start().resume().visible();

            assertFalse(PausePlayback.quietenedForTests());
            assertNull(PausePlayback.catcherForTests());
        }
    }

    /**
     * On a cold start the catcher goes up before PineDrama has drawn its tab bar, so the room it
     * leaves for the tabs is measured again as they arrive. Measured once, it covered them.
     */
    @Test public void theCatcherMakesRoomForATabBarDrawnAfterIt() {
        Settings.NO_RESUME_ON_FOREGROUND.save(true);
        try (var owner = Robolectric.buildActivity(HostActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setActivity(activity);
            ViewGroup root = activity.findViewById(android.R.id.content);
            PausePlayback.setWasAwayForTests(true);
            PausePlayback.onForeground(activity);
            View catcher = PausePlayback.catcherForTests();
            assertNotNull(catcher);
            assertEquals("no tab bar yet, so nothing to keep clear", 0,
                    ((FrameLayout.LayoutParams) catcher.getLayoutParams()).bottomMargin);

            android.widget.LinearLayout bar = new android.widget.LinearLayout(activity);
            View home = new View(activity);
            home.setId(0x7f0a4b89);
            home.setSelected(true);
            bar.addView(home, new android.widget.LinearLayout.LayoutParams(80, 60));
            root.addView(bar, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 60, android.view.Gravity.BOTTOM));
            FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", home.getId());
            try {
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                root.getViewTreeObserver().dispatchOnGlobalLayout();

                int tabs = app.morphe.extension.pinedrama.wellbeing.SessionLockOverlay
                        .navigationHeight(activity, root);
                assertTrue("the fixture has no tab row to keep clear: " + tabs, tabs > 0);
                assertNotNull("the catcher left the feed", PausePlayback.catcherForTests());
                assertEquals("the catcher covers the tabs that arrived after it", tabs,
                        ((FrameLayout.LayoutParams) catcher.getLayoutParams()).bottomMargin);
            } finally {
                FeedVisibility.resolveForTests(activity.getPackageName(), "48.3.3:hhw", 0);
            }
        }
    }

    // ------------------------------------------------------------------------------- fixture
}
