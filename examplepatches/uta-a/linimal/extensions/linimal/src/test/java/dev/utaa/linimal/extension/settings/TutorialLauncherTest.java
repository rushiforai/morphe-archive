package dev.utaa.linimal.extension.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class TutorialLauncherTest {
    @Test
    public void launchesOnceWhenMainActivityResumesAndConditionIsTrue() {
        List<Runnable> posted = new ArrayList<>();
        List<Object> launched = new ArrayList<>();
        TutorialLauncher.Controller controller = new TutorialLauncher.Controller(
                () -> true,
                activity -> true,
                (activity, task) -> posted.add(task),
                launched::add);

        Object loginActivity = new Object();
        controller.onActivityResumed(loginActivity, "jp.naver.line.android.activity.SplashActivity");
        assertTrue(posted.isEmpty());

        Object mainActivity = new Object();
        controller.onActivityResumed(mainActivity, TutorialLauncher.MAIN_ACTIVITY_CLASS_NAME);
        assertEquals(1, posted.size());
        posted.get(0).run();
        assertEquals(1, launched.size());
        assertEquals(mainActivity, launched.get(0));

        // 同じプロセスでは再度 resume しても二重起動しません。
        controller.onActivityResumed(mainActivity, TutorialLauncher.MAIN_ACTIVITY_CLASS_NAME);
        assertEquals(1, posted.size());
        assertEquals(1, launched.size());
    }

    @Test
    public void cancelsPendingLaunchWhenMainActivityPausesBeforeFrame() {
        List<Runnable> posted = new ArrayList<>();
        List<Object> launched = new ArrayList<>();
        TutorialLauncher.Controller controller = new TutorialLauncher.Controller(
                () -> true,
                activity -> true,
                (activity, task) -> posted.add(task),
                launched::add);

        Object mainActivity = new Object();
        controller.onActivityResumed(mainActivity, TutorialLauncher.MAIN_ACTIVITY_CLASS_NAME);
        controller.onActivityPaused(mainActivity);
        assertEquals(1, posted.size());
        posted.get(0).run();
        assertTrue(launched.isEmpty());

        // 後で再び MainActivity へ戻ってきたら起動できます。
        controller.onActivityResumed(mainActivity, TutorialLauncher.MAIN_ACTIVITY_CLASS_NAME);
        assertEquals(2, posted.size());
        posted.get(1).run();
        assertEquals(1, launched.size());
    }

    @Test
    public void doesNotLaunchWhenConditionTurnsFalseOrActivityIsFinishing() {
        List<Runnable> posted = new ArrayList<>();
        List<Object> launched = new ArrayList<>();
        AtomicBoolean shouldShow = new AtomicBoolean(true);
        AtomicBoolean active = new AtomicBoolean(true);
        TutorialLauncher.Controller controller = new TutorialLauncher.Controller(
                shouldShow::get,
                activity -> active.get(),
                (activity, task) -> posted.add(task),
                launched::add);

        Object mainActivity = new Object();
        controller.onActivityResumed(mainActivity, TutorialLauncher.MAIN_ACTIVITY_CLASS_NAME);
        active.set(false);
        posted.get(0).run();
        assertTrue(launched.isEmpty());

        active.set(true);
        shouldShow.set(false);
        controller.onActivityResumed(mainActivity, TutorialLauncher.MAIN_ACTIVITY_CLASS_NAME);
        assertEquals(1, posted.size());
        assertTrue(launched.isEmpty());
    }

    @Test
    public void failsOpenWhenConditionOrLauncherThrows() {
        List<Runnable> posted = new ArrayList<>();
        TutorialLauncher.Controller throwingCondition = new TutorialLauncher.Controller(
                () -> {
                    throw new IllegalStateException("broken");
                },
                activity -> true,
                (activity, task) -> posted.add(task),
                activity -> {
                });
        throwingCondition.onActivityResumed(new Object(), TutorialLauncher.MAIN_ACTIVITY_CLASS_NAME);
        assertTrue(posted.isEmpty());

        TutorialLauncher.Controller throwingLaunch = new TutorialLauncher.Controller(
                () -> true,
                activity -> true,
                (activity, task) -> task.run(),
                activity -> {
                    throw new RuntimeException("startActivity failed");
                });
        throwingLaunch.onActivityResumed(new Object(), TutorialLauncher.MAIN_ACTIVITY_CLASS_NAME);
    }

    @Test
    public void registrationRetriesAfterFailureAndRunsOnlyOnceAfterSuccess() {
        TutorialLauncher.Registration registration = new TutorialLauncher.Registration();

        assertFalse(registration.ensure(() -> {
            throw new RuntimeException("failed");
        }));
        assertFalse(registration.isRegistered());

        int[] count = {0};
        assertTrue(registration.ensure(() -> count[0]++));
        assertTrue(registration.isRegistered());
        assertTrue(registration.ensure(() -> count[0]++));
        assertEquals(1, count[0]);
    }
}
