/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.foldable;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.content.pm.ActivityInfo;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.HushPinePause;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** A profile and a comment's picture turn with a tablet PineDrama lets turn, and nowhere else. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class TabletRotationTest {
    private static final int PORTRAIT = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
    private static final int FOLLOWS = ActivityInfo.SCREEN_ORIENTATION_FULL_USER;

    /** Counts the orientation requests that reach it. */
    public static class Screen extends Activity {
        final AtomicInteger requests = new AtomicInteger();

        @Override public void setRequestedOrientation(int requestedOrientation) {
            requests.incrementAndGet();
            super.setRequestedOrientation(requestedOrientation);
        }
    }

    private Screen screen;

    @Before public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        TabletRotation.resetForTests();
        screen = Robolectric.buildActivity(Screen.class).create().get();
        screen.setRequestedOrientation(PORTRAIT);
        screen.requests.set(0);
    }

    @After public void tearDown() throws Exception {
        TabletRotation.resetForTests();
        pause(HushPinePause.Reason.NONE);
    }

    private static void pause(HushPinePause.Reason why) throws Exception {
        Method pause = HushPinePause.class.getDeclaredMethod("pauseForTests", HushPinePause.Reason.class);
        pause.setAccessible(true);
        pause.invoke(null, why);
    }

    @Test public void onATabletPineDramaLetsTurnBothScreensFollowTheDevice() {
        TabletRotation.landscape = activity -> true;
        assertEquals(FOLLOWS, TabletRotation.orientation(screen, PORTRAIT));
        TabletRotation.follow(screen);
        assertEquals(FOLLOWS, screen.getRequestedOrientation());
        TabletRotation.follow(screen);
        assertEquals("asked again when it already follows the device", 1, screen.requests.get());
    }

    @Test public void aPhoneAnUnpatchedBridgeAndPauseKeepWhatPineDramaAsks() throws Exception {
        assertEquals("unpatched, the bridge says upright", PORTRAIT, TabletRotation.orientation(screen, PORTRAIT));
        TabletRotation.landscape = activity -> false;
        assertEquals(PORTRAIT, TabletRotation.orientation(screen, PORTRAIT));
        TabletRotation.follow(screen);
        TabletRotation.landscape = activity -> true;
        pause(HushPinePause.Reason.SWITCH);
        assertEquals(PORTRAIT, TabletRotation.orientation(screen, PORTRAIT));
        TabletRotation.follow(screen);
        assertEquals(PORTRAIT, screen.getRequestedOrientation());
        assertEquals(0, screen.requests.get());
    }
}
