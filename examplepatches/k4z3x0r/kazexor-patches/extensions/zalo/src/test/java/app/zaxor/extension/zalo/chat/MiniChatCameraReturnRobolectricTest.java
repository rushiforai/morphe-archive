package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

/**
 * Mini Chat redirects its camera to the main Zalo activity. Opening it must only hide Mini Chat,
 * without collapsing it, and closing it finishes Zalo's last task: Zalo's own "activity stopped"
 * tracker then finds no task of its own in {@code getRunningTasks(1)}, takes the app for still in
 * the foreground, never marks it stopped and never shows Mini Chat again. Zalo also shows Mini
 * Chat only once the camera has stopped, after its close animation, so Mini Chat is shown as soon
 * as the camera starts closing. That animation plays under Mini Chat and shows through its
 * transparent parts, so the closing camera is hidden once Mini Chat has drawn over it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class MiniChatCameraReturnRobolectricTest {

    @Test
    public void leftTheForegroundWhenTheStoppedActivityClosedZalosLastTask() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.finish();
        runningTasks(activity);

        assertTrue(ChatHeadAction.leftForegroundByClosingLastTask(activity));
    }

    @Test
    public void leavesTheCheckToZaloWhileAZaloTaskIsStillRunning() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.finish();
        ActivityManager.RunningTaskInfo task = new ActivityManager.RunningTaskInfo();
        task.topActivity = new ComponentName(activity, Activity.class);
        runningTasks(activity, task);

        assertFalse(ChatHeadAction.leftForegroundByClosingLastTask(activity));
    }

    @Test
    public void leavesTheCheckToZaloWhenTheActivityIsOnlyStopped() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        runningTasks(activity);

        assertFalse(ChatHeadAction.leftForegroundByClosingLastTask(activity));
    }

    @Test
    public void leavesTheCheckToZaloWhenItsAndroidBubblesAreInUse() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.USE_LEGACY_MINI_CHAT, false).commit();
        activity.finish();
        runningTasks(activity);

        assertFalse(ChatHeadAction.leftForegroundByClosingLastTask(activity));
    }

    @Test
    public void leavesTheCheckToZaloWhilePatchesArePaused() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        ZaxorPrefs.setMasterPaused(activity, true);
        activity.finish();
        runningTasks(activity);

        assertFalse(ChatHeadAction.leftForegroundByClosingLastTask(activity));
    }

    @Test
    public void ignoresAMissingActivity() {
        assertFalse(ChatHeadAction.leftForegroundByClosingLastTask(null));
    }

    @Test
    public void lastTaskClosedOnlyWhenFinishingWithNoTaskLeft() {
        assertTrue(ChatHeadAction.lastTaskClosed(true, Collections.emptyList()));
        assertTrue(ChatHeadAction.lastTaskClosed(true, null));
        assertFalse(ChatHeadAction.lastTaskClosed(true, Collections.singletonList(new Object())));
        assertFalse(ChatHeadAction.lastTaskClosed(false, Collections.emptyList()));
        assertFalse(ChatHeadAction.lastTaskClosed(false, null));
    }

    @Before
    public void forgetAnEarlierCamera() {
        ChatHeadAction.keepMiniChatOpenBehindCamera();
        MiniChatRestMode.resetForTest();
        frames = new Frames();
        ChatHeadAction.setFrameWaiterForTest(frames);
    }

    @After
    public void removeMiniChat() {
        ChatHeadAction.setFrameWaiterForTest(null);
        if (overlays != null && host != null && host.getParent() != null) {
            ChatHeadAction.safeRemoveOverlayView(overlays, host);
        }
        MiniChatRestMode.resetForTest();
    }

    @Test
    public void launchesTheCameraWithoutTheAppCollapsingMiniChat() {
        Context app = RuntimeEnvironment.getApplication();
        CollapsingAppContext zaloApp = new CollapsingAppContext(app);
        Intent camera = new Intent(app, Activity.class);

        assertTrue(ChatHeadAction.launchRedirectIntent(zaloApp, camera));

        assertFalse("Zalo's application startActivity collapses Mini Chat", zaloApp.startedThroughApp);
        Intent started = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertEquals(camera, started);
        assertTrue((started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }

    @Test
    public void keepsMiniChatOpenOnceForTheRedirectedCameraStart() {
        Context app = RuntimeEnvironment.getApplication();
        assertTrue(ChatHeadAction.launchRedirectIntent(app, new Intent(app, Activity.class)));

        assertTrue(ChatHeadAction.keepMiniChatOpenBehindCamera());
        assertFalse(ChatHeadAction.keepMiniChatOpenBehindCamera());
    }

    @Test
    public void collapsesMiniChatForOtherActivityStarts() {
        assertFalse(ChatHeadAction.keepMiniChatOpenBehindCamera());
    }

    @Test
    public void collapsesMiniChatWhenTheCameraStartsTooLate() {
        Context app = RuntimeEnvironment.getApplication();
        assertTrue(ChatHeadAction.launchRedirectIntent(app, new Intent(app, Activity.class)));

        ShadowSystemClock.advanceBy(Duration.ofMillis(ChatHeadAction.CAMERA_START_WINDOW_MS + 1));

        assertFalse(ChatHeadAction.keepMiniChatOpenBehindCamera());
    }

    @Test
    public void aFailedLaunchDoesNotKeepMiniChatOpen() {
        Context app = RuntimeEnvironment.getApplication();
        Context failing = new ContextWrapper(new ContextWrapper(app) {
            @Override
            public void startActivity(Intent intent) {
                throw new SecurityException("blocked");
            }
        });

        assertFalse(ChatHeadAction.launchRedirectIntent(failing, new Intent(app, Activity.class)));
        assertFalse(ChatHeadAction.keepMiniChatOpenBehindCamera());
    }

    @Test
    public void showsMiniChatAsTheCameraItIsOpenBehindCloses() {
        keepMiniChatOpenBehindTheCamera();
        Activity camera = Robolectric.buildActivity(Activity.class).setup().get();
        camera.finish();
        runningTasks(camera);

        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));
        assertFalse(ChatHeadAction.showMiniChatAsCameraCloses(camera));
    }

    @Test
    public void keepsMiniChatHiddenWhileTheCameraIsOnlyPaused() {
        keepMiniChatOpenBehindTheCamera();
        Activity camera = Robolectric.buildActivity(Activity.class).setup().get();
        runningTasks(camera);

        assertFalse(ChatHeadAction.showMiniChatAsCameraCloses(camera));

        camera.finish();
        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));
    }

    @Test
    public void leavesMiniChatToZaloWhenTheCameraClosesIntoAnotherZaloTask() {
        keepMiniChatOpenBehindTheCamera();
        Activity camera = Robolectric.buildActivity(Activity.class).setup().get();
        camera.finish();
        ActivityManager.RunningTaskInfo task = new ActivityManager.RunningTaskInfo();
        task.topActivity = new ComponentName(camera, Activity.class);
        runningTasks(camera, task);

        assertFalse(ChatHeadAction.showMiniChatAsCameraCloses(camera));
    }

    @Test
    public void doesNotShowMiniChatWhenOtherActivitiesClose() {
        addMiniChat(1.0f);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.finish();
        runningTasks(activity);

        assertFalse(ChatHeadAction.showMiniChatAsCameraCloses(activity));
        assertFalse(ChatHeadAction.showMiniChatAsCameraCloses(null));
        assertEquals("no frame is awaited", 0, frames.pending.size());
        assertEquals(1.0f, activity.getWindow().getAttributes().alpha, 0.0f);
    }

    @Test
    public void hidesTheClosingCameraOnlyAfterMiniChatHasDrawnTwice() {
        addMiniChat(1.0f);
        Activity camera = closingCamera();

        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));
        assertEquals("waits for Mini Chat's frame", 1, frames.pending.size());
        assertEquals(host, frames.pending.get(0).view);
        assertEquals(1.0f, cameraAlpha(camera), 0.0f);

        frames.next();
        assertEquals("waits for one more frame", 1, frames.pending.size());
        assertEquals(1.0f, cameraAlpha(camera), 0.0f);

        frames.next();
        assertEquals(0.0f, cameraAlpha(camera), 0.0f);
        assertEquals(0, frames.pending.size());
    }

    @Test
    public void keepsTheCameraWhileMiniChatIsStillHidden() {
        addMiniChat(1.0f);
        Activity camera = closingCamera();
        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));

        host.setVisibility(View.GONE);
        frames.next();
        frames.next();

        assertEquals(1.0f, cameraAlpha(camera), 0.0f);
    }

    @Test
    public void keepsTheCameraWhenMiniChatIsTransparent() {
        addMiniChat(0.0f);
        Activity camera = closingCamera();
        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));

        frames.next();
        frames.next();

        assertEquals(1.0f, cameraAlpha(camera), 0.0f);
    }

    @Test
    public void keepsTheCameraWithoutAMiniChatWindow() {
        Activity camera = closingCamera();

        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));

        assertEquals("nothing to wait for", 0, frames.pending.size());
        assertEquals(1.0f, cameraAlpha(camera), 0.0f);
    }

    @Test
    public void ignoresAFrameThatComesTooLate() {
        addMiniChat(1.0f);
        Activity camera = closingCamera();
        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));

        frames.next();
        ShadowSystemClock.advanceBy(Duration.ofMillis(ChatHeadAction.CAMERA_HIDE_WINDOW_MS + 1));
        frames.next();

        assertEquals(1.0f, cameraAlpha(camera), 0.0f);
    }

    @Test
    public void ignoresACameraThatIsAlreadyDestroyed() {
        addMiniChat(1.0f);
        org.robolectric.android.controller.ActivityController<Activity> controller =
            Robolectric.buildActivity(Activity.class).setup();
        Activity camera = controller.get();
        camera.finish();
        runningTasks(camera);
        keepMiniChatOpenBehindTheCamera();
        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));

        controller.pause().stop().destroy();
        frames.next();
        frames.next();

        assertEquals(1.0f, cameraAlpha(camera), 0.0f);
    }

    @Test
    public void leavesAMultiWindowCameraAlone() {
        addMiniChat(1.0f);
        Activity camera = closingCamera();
        shadowOf(camera).setInMultiWindowMode(true);

        assertTrue(ChatHeadAction.showMiniChatAsCameraCloses(camera));

        assertEquals(0, frames.pending.size());
        assertEquals(1.0f, cameraAlpha(camera), 0.0f);
    }

    @Test
    public void hidesTheCameraOnce() {
        addMiniChat(1.0f);
        Activity camera = closingCamera();
        long closingAt = android.os.SystemClock.uptimeMillis();

        assertTrue(ChatHeadAction.hideClosingCamera(camera, host, closingAt));
        assertFalse(ChatHeadAction.hideClosingCamera(camera, host, closingAt));
        assertFalse(ChatHeadAction.hideClosingCamera(null, host, closingAt));
        assertFalse(ChatHeadAction.hideClosingCamera(camera, null, closingAt));
        assertEquals(0.0f, cameraAlpha(camera), 0.0f);
    }

    @Test
    public void neverHidesACameraThatIsNotClosing() {
        addMiniChat(1.0f);
        Activity camera = Robolectric.buildActivity(Activity.class).setup().get();

        assertFalse(ChatHeadAction.hideClosingCamera(camera, host, android.os.SystemClock.uptimeMillis()));
        assertEquals(1.0f, cameraAlpha(camera), 0.0f);
    }

    @Test
    public void forgetsTheCameraOnceAnotherZaloActivityStarts() {
        keepMiniChatOpenBehindTheCamera();
        // Zalo collapses Mini Chat for this start.
        assertFalse(ChatHeadAction.keepMiniChatOpenBehindCamera());
        Activity camera = Robolectric.buildActivity(Activity.class).setup().get();
        camera.finish();
        runningTasks(camera);

        assertFalse(ChatHeadAction.showMiniChatAsCameraCloses(camera));
    }

    private Frames frames;
    private OverlayWindows overlays;
    private HostFrameLayout host;

    /** Adds Mini Chat's full-screen window, as Zalo does, with the given window alpha. */
    private void addMiniChat(float alpha) {
        Activity zalo = Robolectric.buildActivity(Activity.class).setup().get();
        overlays = new OverlayWindows(zalo);
        zalo.setContentView(overlays);
        host = new HostFrameLayout(zalo);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            ChatHeadAction.TYPE_APPLICATION_OVERLAY, 0, PixelFormat.TRANSLUCENT);
        params.alpha = alpha;
        ChatHeadAction.safeAddOverlayView(overlays, host, params);
        assertTrue(host.isAttachedToWindow());
    }

    /** The camera Mini Chat is open behind, finishing Zalo's last task. */
    private static Activity closingCamera() {
        Activity camera = Robolectric.buildActivity(Activity.class).setup().get();
        camera.finish();
        runningTasks(camera);
        keepMiniChatOpenBehindTheCamera();
        return camera;
    }

    private static float cameraAlpha(Activity camera) {
        return camera.getWindow().getAttributes().alpha;
    }

    /** Frames of the windows, run one at a time by the test. */
    private static final class Frames implements ChatHeadAction.FrameWaiter {
        static final class Waiting {
            final View view;
            final Runnable action;

            Waiting(View view, Runnable action) {
                this.view = view;
                this.action = action;
            }
        }

        final List<Waiting> pending = new ArrayList<>();

        @Override
        public void afterNextFrame(View view, Runnable action) {
            pending.add(new Waiting(view, action));
        }

        /** Draws the next frame: runs what waited for it. */
        void next() {
            List<Waiting> drawn = new ArrayList<>(pending);
            pending.clear();
            for (Waiting waiting : drawn) waiting.action.run();
        }
    }

    /** Stands in for the window manager: overlay windows become children that keep their window params. */
    private static final class OverlayWindows extends ViewGroup {
        OverlayWindows(Context context) {
            super(context);
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            for (int i = 0; i < getChildCount(); i++) {
                getChildAt(i).layout(0, 0, right - left, bottom - top);
            }
        }

        @Override
        protected boolean checkLayoutParams(ViewGroup.LayoutParams params) {
            return params instanceof WindowManager.LayoutParams;
        }
    }

    private static void keepMiniChatOpenBehindTheCamera() {
        Context app = RuntimeEnvironment.getApplication();
        assertTrue(ChatHeadAction.launchRedirectIntent(app, new Intent(app, Activity.class)));
        assertTrue(ChatHeadAction.keepMiniChatOpenBehindCamera());
    }

    /** Like Zalo's application: its own startActivity collapses Mini Chat. */
    private static final class CollapsingAppContext extends ContextWrapper {
        boolean startedThroughApp;

        CollapsingAppContext(Context base) {
            super(base);
        }

        @Override
        public void startActivity(Intent intent) {
            startedThroughApp = true;
            super.startActivity(intent);
        }
    }

    private static void runningTasks(Activity activity, ActivityManager.RunningTaskInfo... tasks) {
        ActivityManager manager = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
        shadowOf(manager).setTasks(java.util.Arrays.asList(tasks));
    }
}
