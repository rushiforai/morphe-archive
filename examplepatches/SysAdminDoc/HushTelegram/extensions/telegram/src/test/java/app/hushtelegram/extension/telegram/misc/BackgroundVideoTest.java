/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.app.Application;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

/** Pause videos when you leave Telegram: what's paused, when, and what's left playing. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = BackgroundVideoTest.Player.class)
public class BackgroundVideoTest {
    private static final String VIDEO = "video", VOICE = "voice";
    private static final List<String> PAUSED = Arrays.asList("forget", "pause " + VIDEO);

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private final Application.ActivityLifecycleCallbacks watcher = new SettingsEntry.OpenWhenResumed();

    @Before public void setUp() {
        reset();
        PatchFamilyForTests.inBuild(PatchFamily.KEEP_VIDEOS_MUTED);
        RuntimeEnvironment.getApplication().registerActivityLifecycleCallbacks(watcher);
        Settings.PAUSE_BACKGROUND_VIDEO.save(true);
    }

    @After public void restore() {
        RuntimeEnvironment.getApplication().unregisterActivityLifecycleCallbacks(watcher);
        reset();
    }

    private static void reset() {
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.resetCapabilities();
        Settings.PAUSE_BACKGROUND_VIDEO.resetToDefault();
        BackgroundVideo.resetForTests();
        HookStatus.clear();
        Player.message = VIDEO;
        Player.stopped = Player.casts = Player.fails = false;
        Player.asked = 0;
        Player.calls.clear();
    }

    private static ActivityController<Activity> shown() {
        return Robolectric.buildActivity(Activity.class).create().start().resume();
    }

    @Test public void aVideoIsPausedOnceTelegramIsLeftAndNotBefore() {
        ActivityController<Activity> chat = shown();
        chat.pause();
        assertTrue("a dialog of another app in front doesn't count", Player.calls.isEmpty());
        chat.stop();
        assertEquals(PAUSED, Player.calls);
        assertTrue(String.join("\n", HookStatus.report()).contains("background video paused"));

        // Coming back starts nothing, and leaving again finds it paused.
        Player.stopped = true;
        Player.calls.clear();
        chat.restart().start().resume();
        assertTrue(Player.calls.isEmpty());
        chat.pause().stop();
        assertEquals("only the note to carry on is dropped", Collections.singletonList("forget"), Player.calls);
    }

    @Test public void anotherScreenOfTelegramsKeepsItGoing() {
        ActivityController<Activity> chat = shown();
        ActivityController<Activity> next = shown();
        chat.pause().stop();
        assertTrue(Player.calls.isEmpty());
        next.pause().stop();
        assertEquals(PAUSED, Player.calls);
    }

    @Test public void voiceMusicATvAndAnEmptyPlayerAreLeftAlone() {
        ActivityController<Activity> chat = shown();
        Player.message = VOICE;
        chat.pause().stop();
        Player.message = null;
        chat.restart().start().resume().pause().stop();
        Player.message = VIDEO;
        Player.casts = true;
        chat.restart().start().resume().pause().stop();
        assertTrue(Player.calls.toString(), Player.calls.isEmpty());
    }

    @Test public void aTurnedPhoneASmallWindowAndPictureInPictureKeepItGoing() {
        Seen seen = Robolectric.buildActivity(Seen.class).setup().get();
        for (int why = 0; why < 3; why++) {
            seen.turning = why == 0;
            seen.window = why == 1;
            seen.floating = why == 2;
            BackgroundVideo.screenStopped(seen);
            assertTrue(String.valueOf(why), Player.calls.isEmpty());
        }
        seen.floating = false;
        BackgroundVideo.screenStopped(seen);
        assertEquals(PAUSED, Player.calls);
    }

    @Test public void offPausedOrNotInTheBuildAsksThePlayerNothing() {
        ActivityController<Activity> chat = shown();
        Settings.PAUSE_BACKGROUND_VIDEO.resetToDefault();
        assertFalse("off by default", Settings.PAUSE_BACKGROUND_VIDEO.get());
        chat.pause().stop();
        Settings.PAUSE_BACKGROUND_VIDEO.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        chat.restart().start().resume().pause().stop();
        PauseForTests.resume();
        PatchFamilyForTests.installed();
        chat.restart().start().resume().pause().stop();
        assertTrue(Player.calls.toString(), Player.calls.isEmpty());
        assertEquals(0, Player.asked);
    }

    @Test public void aPlayerThatFailsLeavesTelegramAlone() {
        Player.fails = true;
        shown().pause().stop();
        assertTrue(String.join("\n", HookStatus.report()).contains("background video"));
    }

    public static class Seen extends Activity {
        boolean turning, window, floating;

        @Override public boolean isChangingConfigurations() { return turning; }
        @Override public boolean isInMultiWindowMode() { return window; }
        @Override public boolean isInPictureInPictureMode() { return floating; }
    }

    @Implements(value = BackgroundVideo.class, isInAndroidSdk = false)
    public static class Player {
        static String message;
        static boolean stopped, casts, fails;
        static int asked;
        static final List<String> calls = new ArrayList<>();

        @Implementation protected static Object playing() {
            asked++;
            if (fails) throw new IllegalStateException("no player");
            return message;
        }
        @Implementation protected static boolean video(Object message) { return VIDEO.equals(message); }
        @Implementation protected static boolean casting() { return casts; }
        @Implementation protected static void forgetFocus() { calls.add("forget"); }
        @Implementation protected static boolean paused() { return stopped; }
        @Implementation protected static boolean pause(Object message) { return calls.add("pause " + message); }
    }
}
