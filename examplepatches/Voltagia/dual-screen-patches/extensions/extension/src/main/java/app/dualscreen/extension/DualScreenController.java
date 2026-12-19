package app.dualscreen.extension;

import static app.dualscreen.extension.DualScreenPatch.TAG;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Application;
import android.app.Presentation;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Display;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;

/**
 * Moves the YouTube video to the other display of a dual-screen device, and back.
 * <p>
 * The video part of the YouTube player is taken out of the player and put in a full screen window
 * on the other display. An empty view takes its place in the player, so the player controls,
 * the comments and the rest of the watch page stay where they are. All on the main thread.
 */
final class DualScreenController {

    private static final String EXTRA_MOVED_TO_SMALL_SCREEN = "app.dualscreen.MOVED_TO_SMALL_SCREEN";
    private static final String CONTROLS_OVERLAY_ID = "youtube_controls_overlay";
    private static final String[] RESOURCE_PACKAGES = {null, "com.google.android.youtube"};

    private static final long CHECK_DELAY_MS = 150;
    private static final long HEARTBEAT_MS = 1000;
    private static final long CLOSE_HOST_DELAY_MS = 4000;
    private static final long REMOVE_COOLDOWN_MS = 1500;
    private static final int MAX_PLAYER_ANCESTORS = 8;
    private static final int MAX_FAILURES = 3;
    /** Smallest width of the video, as part of the window width, to start moving it. */
    private static final float MIN_VIDEO_WIDTH_FRACTION = 0.4f;

    private static final Handler main = new Handler(Looper.getMainLooper());

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static WeakReference<View> decorRef = new WeakReference<>(null);
    private static boolean started;
    private static boolean callbacksRegistered;
    private static int failures;
    private static int controlsOverlayId = -1;

    // The moved video.
    private static View movedView;
    private static ViewGroup originalParent;
    private static View placeholder;
    private static long lastMoveTime;

    // The window on the other display.
    private static VideoHostLayout hostLayout;
    private static int hostDisplayId = Display.INVALID_DISPLAY;
    private static Presentation presentation;
    private static VideoHostActivity hostActivity;
    private static boolean hostActivityRequested;
    private static long hostActivityRequestTime;
    private static final long HOST_ACTIVITY_TIMEOUT_MS = 5000;
    private static boolean presentationRefused;
    private static boolean hostActivityRefused;

    private static final Runnable checkRunnable = DualScreenController::check;
    private static final Runnable heartbeat = new Runnable() {
        @Override
        public void run() {
            if (!started) return;
            check();
            main.postDelayed(this, HEARTBEAT_MS);
        }
    };
    private static final Runnable closeHostRunnable = DualScreenController::closeHost;
    private static final ViewTreeObserver.OnGlobalLayoutListener layoutListener =
            DualScreenController::scheduleCheck;

    private DualScreenController() {
    }

    // region Activity lifecycle

    static void onMainActivityCreate(Activity activity, Bundle savedInstanceState) {
        if (savedInstanceState == null && DualScreenPatch.moveUiToSmallScreen()
                && moveToSmallScreen(activity)) {
            return;
        }

        Activity previous = activityRef.get();
        if (previous != null && previous != activity) {
            restoreVideo();
        }
        activityRef = new WeakReference<>(activity);

        if (!callbacksRegistered) {
            callbacksRegistered = true;
            activity.getApplication().registerActivityLifecycleCallbacks(lifecycleCallbacks);
            DisplayManager displayManager = activity.getSystemService(DisplayManager.class);
            if (displayManager != null) displayManager.registerDisplayListener(displayListener, main);
        }
    }

    private static final Application.ActivityLifecycleCallbacks lifecycleCallbacks =
            new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityStarted(Activity activity) {
                    if (activity != activityRef.get()) return;
                    started = true;
                    View decor = activity.getWindow().getDecorView();
                    if (decorRef.get() != decor) {
                        View oldDecor = decorRef.get();
                        if (oldDecor != null) {
                            oldDecor.getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener);
                        }
                        decor.getViewTreeObserver().addOnGlobalLayoutListener(layoutListener);
                        decorRef = new WeakReference<>(decor);
                    }
                    main.removeCallbacks(heartbeat);
                    main.post(heartbeat);
                }

                @Override
                public void onActivityStopped(Activity activity) {
                    if (activity != activityRef.get()) return;
                    started = false;
                    main.removeCallbacks(heartbeat);
                    restoreVideo();
                    closeHost();
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    if (activity != activityRef.get()) return;
                    started = false;
                    main.removeCallbacks(heartbeat);
                    restoreVideo();
                    closeHost();
                    activityRef = new WeakReference<>(null);
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    if (activity == activityRef.get()) scheduleCheck();
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (activity == activityRef.get()) scheduleCheck();
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                }
            };

    private static final DisplayManager.DisplayListener displayListener = new DisplayManager.DisplayListener() {
        @Override
        public void onDisplayAdded(int displayId) {
            scheduleCheck();
        }

        @Override
        public void onDisplayRemoved(int displayId) {
            if (displayId == hostDisplayId) {
                restoreVideo();
                closeHost();
            }
            scheduleCheck();
        }

        @Override
        public void onDisplayChanged(int displayId) {
            scheduleCheck();
        }
    };

    // endregion

    // region Moving YouTube to the small screen

    /**
     * If YouTube opens on the bigger display, open it again on the smaller one.
     *
     * @return If YouTube is opening again on the smaller display, and this activity is finishing.
     */
    private static boolean moveToSmallScreen(Activity activity) {
        try {
            Intent intent = activity.getIntent();
            if (intent != null && intent.getBooleanExtra(EXTRA_MOVED_TO_SMALL_SCREEN, false)) return false;

            Display current = displayOf(activity);
            if (current == null) return false;
            Display smallest = null;
            for (Display display : usableDisplays(activity)) {
                if (display.getDisplayId() == current.getDisplayId()) continue;
                if (area(display) >= area(current)) continue;
                if (smallest == null || area(display) < area(smallest)) smallest = display;
            }
            if (smallest == null) return false;

            Intent relaunch = intent == null
                    ? new Intent(activity, activity.getClass())
                    : new Intent(intent);
            relaunch.setComponent(activity.getComponentName());
            relaunch.putExtra(EXTRA_MOVED_TO_SMALL_SCREEN, true);
            final int mode = launchMode(activity);
            final boolean newTaskEveryTime = mode == ActivityInfo.LAUNCH_MULTIPLE
                    || mode == ActivityInfo.LAUNCH_SINGLE_TOP;
            relaunch.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | (newTaskEveryTime ? Intent.FLAG_ACTIVITY_MULTIPLE_TASK : 0));
            ActivityOptions options = ActivityOptions.makeBasic();
            options.setLaunchDisplayId(smallest.getDisplayId());

            Log.i(TAG, "Moving YouTube from display " + current.getDisplayId()
                    + " to display " + smallest.getDisplayId() + ", launch mode " + mode);
            if (newTaskEveryTime) {
                activity.startActivity(relaunch, options.toBundle());
                activity.finishAndRemoveTask();
            } else {
                // The system would reuse this task on this display. Remove it first.
                activity.finishAndRemoveTask();
                try {
                    activity.startActivity(relaunch, options.toBundle());
                } catch (Throwable ex) {
                    Log.e(TAG, "Relaunch on the small screen failed, opening it here again", ex);
                    activity.startActivity(relaunch);
                }
            }
            activity.overridePendingTransition(0, 0);
            return true;
        } catch (Throwable ex) {
            Log.e(TAG, "moveToSmallScreen failure", ex);
            return false;
        }
    }

    private static int launchMode(Activity activity) {
        try {
            return activity.getPackageManager().getActivityInfo(activity.getComponentName(), 0).launchMode;
        } catch (Exception ex) {
            return ActivityInfo.LAUNCH_MULTIPLE;
        }
    }

    // endregion

    // region Finding and moving the video

    private static void scheduleCheck() {
        main.removeCallbacks(checkRunnable);
        main.postDelayed(checkRunnable, CHECK_DELAY_MS);
    }

    private static void check() {
        if (failures >= MAX_FAILURES) return;
        try {
            checkNow();
        } catch (Throwable ex) {
            failures++;
            Log.e(TAG, "check failure " + failures, ex);
            try {
                restoreVideo();
                closeHost();
            } catch (Throwable ex2) {
                Log.e(TAG, "restore failure", ex2);
            }
        }
    }

    private static void checkNow() {
        Activity activity = activityRef.get();
        if (activity == null || !started || activity.isFinishing() || isInPip(activity)) {
            restoreVideo();
            closeHost();
            return;
        }

        Display target = findVideoDisplay(activity);
        if (target == null) {
            restoreVideo();
            closeHost();
            return;
        }
        if (hostLayout != null && hostDisplayId != target.getDisplayId()) {
            restoreVideo();
            closeHost();
        }

        View decor = activity.getWindow().peekDecorView();
        if (decor == null) return;

        if (movedView != null) {
            if (!placeholderShown()) {
                Log.i(TAG, "Player closed or hidden, moving video back");
                restoreVideo();
                scheduleCloseHost();
                return;
            }
            Candidate candidate = findVideo(activity, decor);
            if (candidate != null && candidate.video != placeholder
                    && System.currentTimeMillis() - lastMoveTime > REMOVE_COOLDOWN_MS) {
                Log.i(TAG, "YouTube made a new video view, moving it instead");
                restoreVideo();
                scheduleCheck();
                return;
            }
            main.removeCallbacks(closeHostRunnable);
            return;
        }

        Candidate candidate = findVideo(activity, decor);
        if (candidate == null) {
            scheduleCloseHost();
            return;
        }
        if (candidate.surface.getWidth() < decor.getWidth() * MIN_VIDEO_WIDTH_FRACTION) return;

        main.removeCallbacks(closeHostRunnable);
        if (!ensureHost(activity, target)) return; // Waiting for the window.
        moveVideo(candidate);
    }

    private static final class Candidate {
        final ViewGroup parent;
        final View video;
        final View surface;

        Candidate(ViewGroup parent, View video, View surface) {
            this.parent = parent;
            this.video = video;
            this.surface = surface;
        }
    }

    /**
     * Finds the part of the player that holds the video: the child of the player that holds the
     * video surface, next to the child that holds the controls.
     */
    private static Candidate findVideo(Activity activity, View decor) {
        View overlay = findControlsOverlay(activity, decor);
        if (overlay == null || !overlay.isAttachedToWindow()) return null;

        ViewParent parent = overlay.getParent();
        View below = overlay;
        for (int i = 0; i < MAX_PLAYER_ANCESTORS && parent instanceof ViewGroup group; i++) {
            for (int c = 0; c < group.getChildCount(); c++) {
                View child = group.getChildAt(c);
                if (child == below) continue;
                if (child == placeholder) return new Candidate(group, placeholder, placeholder);
                View surface = VideoHostLayout.findSurface(child);
                if (surface != null && surface.isShown() && surface.getWidth() > 0 && surface.getHeight() > 0) {
                    return new Candidate(group, child, surface);
                }
            }
            below = group;
            parent = group.getParent();
        }
        return null;
    }

    private static View findControlsOverlay(Activity activity, View decor) {
        if (controlsOverlayId == -1) {
            controlsOverlayId = 0;
            for (String pkg : RESOURCE_PACKAGES) {
                int id = activity.getResources().getIdentifier(CONTROLS_OVERLAY_ID, "id",
                        pkg == null ? activity.getPackageName() : pkg);
                if (id != 0) {
                    controlsOverlayId = id;
                    break;
                }
            }
            if (controlsOverlayId == 0) Log.e(TAG, "Player controls overlay id not found");
        }
        return controlsOverlayId == 0 ? null : decor.findViewById(controlsOverlayId);
    }

    private static boolean placeholderShown() {
        return placeholder != null && originalParent != null
                && placeholder.getParent() == originalParent
                && placeholder.isAttachedToWindow() && placeholder.isShown();
    }

    private static void moveVideo(Candidate candidate) {
        final ViewGroup parent = candidate.parent;
        final View video = candidate.video;
        final int index = parent.indexOfChild(video);
        if (index < 0) return;

        float aspect = 0;
        if (candidate.surface.getWidth() > 0 && candidate.surface.getHeight() > 0) {
            aspect = candidate.surface.getWidth() / (float) candidate.surface.getHeight();
        }

        Log.i(TAG, "Moving video " + video.getClass().getName() + " to display " + hostDisplayId);
        FrameLayout stub = new FrameLayout(parent.getContext());
        stub.setBackgroundColor(Color.BLACK);

        ViewGroup.LayoutParams params = video.getLayoutParams();
        parent.removeViewAt(index);
        parent.addView(stub, index, params);

        placeholder = stub;
        originalParent = parent;
        movedView = video;
        lastMoveTime = System.currentTimeMillis();

        hostLayout.setAspect(aspect);
        hostLayout.addView(video, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /**
     * Puts the video back in the player.
     */
    static void restoreVideo() {
        final View video = movedView;
        if (video == null) return;
        movedView = null;

        try {
            if (video.getParent() instanceof ViewGroup host) host.removeView(video);

            if (originalParent != null && placeholder != null && placeholder.getParent() == originalParent) {
                final int index = originalParent.indexOfChild(placeholder);
                ViewGroup.LayoutParams params = placeholder.getLayoutParams();
                originalParent.removeViewAt(index);
                originalParent.addView(video, index, params);
            } else if (originalParent != null) {
                // YouTube changed the player. Put the video below everything else.
                originalParent.addView(video, 0);
            }
            Log.i(TAG, "Video moved back");
        } finally {
            originalParent = null;
            placeholder = null;
        }
    }

    // endregion

    // region Displays

    private static Display findVideoDisplay(Activity activity) {
        Display current = displayOf(activity);
        if (current == null) return null;
        Display largest = null;
        for (Display display : usableDisplays(activity)) {
            if (display.getDisplayId() == current.getDisplayId()) continue;
            if (largest == null || area(display) > area(largest)) largest = display;
        }
        return largest;
    }

    private static Display[] usableDisplays(Context context) {
        DisplayManager displayManager = context.getSystemService(DisplayManager.class);
        if (displayManager == null) return new Display[0];
        Display[] all = displayManager.getDisplays();
        int count = 0;
        Display[] usable = new Display[all.length];
        for (Display display : all) {
            if ((display.getFlags() & Display.FLAG_PRIVATE) != 0) continue;
            if (display.getState() == Display.STATE_OFF) continue;
            usable[count++] = display;
        }
        Display[] result = new Display[count];
        System.arraycopy(usable, 0, result, 0, count);
        return result;
    }

    @SuppressWarnings("deprecation")
    private static Display displayOf(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                return activity.getDisplay();
            } catch (Exception ignored) {
                // Not attached yet.
            }
        }
        return activity.getWindowManager().getDefaultDisplay();
    }

    @SuppressWarnings("deprecation")
    private static long area(Display display) {
        Point size = new Point();
        display.getRealSize(size);
        return (long) size.x * size.y;
    }

    private static boolean isInPip(Activity activity) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInPictureInPictureMode();
    }

    // endregion

    // region Window on the other display

    /**
     * @return If the window on the target display is ready for the video.
     */
    private static boolean ensureHost(Activity activity, Display target) {
        if (hostLayout != null && hostDisplayId == target.getDisplayId()) return true;
        if (hostActivityRequested && hostDisplayId == target.getDisplayId()) {
            if (System.currentTimeMillis() - hostActivityRequestTime < HOST_ACTIVITY_TIMEOUT_MS) return false;
            hostActivityRefused = true;
            Log.w(TAG, "Video window did not open, giving up");
        }

        closeHost();
        hostDisplayId = target.getDisplayId();

        if (!presentationRefused) {
            try {
                Presentation window = new Presentation(activity, target);
                VideoHostLayout layout = new VideoHostLayout(window.getContext());
                window.setContentView(layout);
                window.setCancelable(false);
                Window w = window.getWindow();
                if (w != null) {
                    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                            // Keep buttons and gamepad input with YouTube.
                            | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
                }
                window.setOnDismissListener(d -> {
                    if (presentation == window) {
                        restoreVideo();
                        presentation = null;
                        hostLayout = null;
                        hostDisplayId = Display.INVALID_DISPLAY;
                    }
                });
                window.show();
                if (w != null) hideSystemBars(w);
                presentation = window;
                hostLayout = layout;
                Log.i(TAG, "Showing video window on display " + hostDisplayId);
                return true;
            } catch (Throwable ex) {
                presentationRefused = true;
                Log.w(TAG, "Presentation refused, using an activity instead", ex);
            }
        }

        if (hostActivityRefused) return false;
        try {
            Intent intent = new Intent(activity, VideoHostActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                    | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            ActivityOptions options = ActivityOptions.makeBasic();
            options.setLaunchDisplayId(target.getDisplayId());
            activity.startActivity(intent, options.toBundle());
            hostActivityRequested = true;
            hostActivityRequestTime = System.currentTimeMillis();
        } catch (Throwable ex) {
            hostActivityRefused = true;
            Log.e(TAG, "Could not open the video window", ex);
        }
        return false;
    }

    static void onHostActivityCreated(VideoHostActivity activity, VideoHostLayout layout) {
        Activity youtube = activityRef.get();
        Display youtubeDisplay = youtube == null ? null : displayOf(youtube);
        Display hostDisplay = displayOf(activity);
        if (!hostActivityRequested || youtube == null
                || (youtubeDisplay != null && hostDisplay != null
                && youtubeDisplay.getDisplayId() == hostDisplay.getDisplayId())) {
            if (hostActivityRequested) {
                // The system opened it on the same display as YouTube.
                hostActivityRefused = true;
                hostActivityRequested = false;
                Log.w(TAG, "Video window opened on the YouTube display, giving up");
            }
            activity.finish();
            return;
        }
        hostActivity = activity;
        hostLayout = layout;
        hostDisplayId = hostDisplay == null ? hostDisplayId : hostDisplay.getDisplayId();
        hostActivityRequested = false;
        scheduleCheck();
    }

    static void onHostActivityDestroyed(VideoHostActivity activity) {
        if (hostActivity != activity) return;
        restoreVideo();
        hostActivity = null;
        hostLayout = null;
        hostDisplayId = Display.INVALID_DISPLAY;
    }

    private static void scheduleCloseHost() {
        if (hostLayout == null && !hostActivityRequested) return;
        main.removeCallbacks(closeHostRunnable);
        main.postDelayed(closeHostRunnable, CLOSE_HOST_DELAY_MS);
    }

    private static void closeHost() {
        main.removeCallbacks(closeHostRunnable);
        if (movedView != null) restoreVideo();

        Presentation window = presentation;
        presentation = null;
        if (window != null) {
            try {
                window.dismiss();
            } catch (Throwable ex) {
                Log.w(TAG, "dismiss failure", ex);
            }
        }
        VideoHostActivity host = hostActivity;
        hostActivity = null;
        if (host != null) host.finish();

        hostLayout = null;
        hostActivityRequested = false;
        hostDisplayId = Display.INVALID_DISPLAY;
    }

    @SuppressWarnings("deprecation")
    static void hideSystemBars(Window window) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.hide(WindowInsets.Type.systemBars());
                    controller.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            } else {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
            }
        } catch (Throwable ex) {
            Log.w(TAG, "hideSystemBars failure", ex);
        }
    }

    // endregion
}
