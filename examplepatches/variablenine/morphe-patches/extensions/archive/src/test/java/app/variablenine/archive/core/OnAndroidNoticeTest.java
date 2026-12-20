package app.variablenine.archive.core;

import static org.junit.Assert.assertEquals;

import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.os.Looper;
import android.os.Process;
import android.widget.Toast;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import java.util.Collections;

/**
 * A message on the simulated Android: shown to somebody who has the app in front of
 * them, and to nobody else. What a real phone says about an app that is in front, and
 * how much of a message fits on its screen, this cannot tell.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class OnAndroidNoticeTest {

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        Notice.forget();
        Notice.attach(app);
    }

    @After
    public void tearDown() {
        Notice.detach();
        Notice.forget();
    }

    /** What Android says from now on about how much the app matters. */
    private void importance(int importance) {
        ActivityManager.RunningAppProcessInfo me = new ActivityManager.RunningAppProcessInfo();
        me.pid = Process.myPid();
        me.importance = importance;
        ActivityManager manager = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
        Shadows.shadowOf(manager).setProcesses(Collections.singletonList(me));
    }

    /** Shows a message and lets the app's main thread do what it was handed. */
    private static void show(String message) {
        Notice.show(message);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test
    public void aMessageIsShownForTheLongerOfAndroidsTwoTimes() {
        importance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
        show("One thing.");
        assertEquals(1, ShadowToast.shownToastCount());
        assertEquals("One thing.", ShadowToast.getTextOfLatestToast());
        assertEquals(Toast.LENGTH_LONG, ShadowToast.getLatestToast().getDuration());
    }

    @Test
    public void withMessagesSwitchedOffNoneIsShown() {
        importance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
        SwitchesTesting.off(Switches.Switch.MESSAGES);
        try {
            show("One thing.");
            assertEquals(0, ShadowToast.shownToastCount());
        } finally {
            SwitchesTesting.restore();
        }
        show("One thing.");
        assertEquals(1, ShadowToast.shownToastCount());
    }

    @Test
    public void anAppThatAndroidSaysNothingAboutIsTakenToBeInFront() {
        show("One thing.");
        assertEquals(1, ShadowToast.shownToastCount());
    }

    @Test
    public void aMessageIsNotShownOverAnotherApp() {
        int[] elsewhere = {
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND_SERVICE,
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_PERCEPTIBLE,
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE,
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_TOP_SLEEPING,
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED,
        };
        for (int importance : elsewhere) {
            importance(importance);
            show("One thing.");
        }
        assertEquals(0, ShadowToast.shownToastCount());
        // What was not shown does not count as shown a moment ago: back in the app, it is shown.
        importance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE);
        show("One thing.");
        assertEquals(1, ShadowToast.shownToastCount());
    }

    @Test
    public void theSameMessageIsShownOnceAndAnotherOneBesideIt() {
        importance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
        show("One thing.");
        show("One thing.");
        show("Another thing.");
        assertEquals(2, ShadowToast.shownToastCount());
        assertEquals("Another thing.", ShadowToast.getTextOfLatestToast());
    }
}
