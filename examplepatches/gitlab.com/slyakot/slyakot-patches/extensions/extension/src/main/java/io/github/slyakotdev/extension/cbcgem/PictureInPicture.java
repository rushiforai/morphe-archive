package io.github.slyakotdev.extension.cbcgem;

import android.app.Activity;
import android.app.PendingIntent;
import android.app.PictureInPictureParams;
import android.app.RemoteAction;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Rational;

import java.util.Collections;

/**
 * Picture-in-picture for the CBC Gem player.
 *
 * The app pauses the video in the player screen's onPause. While the video is playing that is put
 * off until the screen is really stopped, because Android pauses an activity before (and for as
 * long as) it shows it in the small window.
 */
@SuppressWarnings("unused")
public final class PictureInPicture {
    private static final String ACTION_TOGGLE = "io.github.slyakotdev.gem.PIP_TOGGLE";

    private static boolean registered;
    /** onPause was skipped, so the matching onResume has to be skipped too. */
    private static boolean pauseSkipped;
    private static boolean active;
    private static boolean stopped;
    private static int replacedActivity;

    private PictureInPicture() {
    }

    // region Hooks

    /** Start of the player screen's onPause. True when the app's own pause handling must not run. */
    public static boolean onPause(Activity activity) {
        if (activity.isFinishing() || !supported(activity)) {
            return false;
        }
        pauseSkipped = activity.isInPictureInPictureMode() || PlayerHooks.playing();
        return pauseSkipped;
    }

    /** Player screen's onResume, after super. True when the app's own resume handling must not run. */
    public static boolean onResume(Activity activity) {
        boolean skip = pauseSkipped;
        pauseSkipped = false;
        return skip;
    }

    /**
     * Start of the player screen's onDestroy. True when a newer player screen has taken over: the
     * player is shared, so resetting it here would stop the new video.
     */
    public static boolean isReplaced(Activity activity) {
        return System.identityHashCode(activity) == replacedActivity;
    }

    /** Every activity's onUserLeaveHint: Android 8 to 11 have no automatic entry. */
    public static void onUserLeaveHint(Activity activity) {
        if (Build.VERSION.SDK_INT >= 26 && Build.VERSION.SDK_INT < 31
                && activity == PlayerHooks.currentActivity() && PlayerHooks.playing() && supported(activity)) {
            PlayerHooks.guard("enter picture-in-picture",
                    () -> activity.enterPictureInPictureMode(params(activity)));
        }
    }

    /** Every activity's onPictureInPictureModeChanged. */
    public static void onModeChanged(Activity activity, boolean inPictureInPicture) {
        if (activity != PlayerHooks.currentActivity()) {
            return;
        }
        active = inPictureInPicture;
        if (inPictureInPicture) {
            PlaybackSpeed.closeMenu();
            update();
            return;
        }
        // Expanding the window resumes the activity; closing it leaves the activity stopped.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (stopped && !activity.isFinishing()) {
                activity.finish();
            }
        }, 500);
    }

    // endregion

    static boolean isActive() {
        return active;
    }

    static void onActivityCreated(Activity activity, Activity previous) {
        active = false;
        stopped = false;
        pauseSkipped = false;
        if (previous != null && previous != activity && !previous.isFinishing() && !previous.isDestroyed()) {
            replacedActivity = System.identityHashCode(previous);
            previous.finish();
        }
        if (!supported(activity)) {
            return;
        }
        if (!registered) {
            registered = true;
            register(activity.getApplicationContext());
            activity.getApplication().registerActivityLifecycleCallbacks(new PlayerHooks.LifecycleAdapter() {
                @Override
                public void onActivityStarted(Activity started) {
                    if (started == PlayerHooks.currentActivity()) {
                        stopped = false;
                    }
                }

                @Override
                public void onActivityStopped(Activity stoppedActivity) {
                    if (stoppedActivity == PlayerHooks.currentActivity()) {
                        stopped = true;
                        if (pauseSkipped) {
                            PlayerHooks.guard("pause", PlayerHooks::pause);
                        }
                    }
                }
            });
        }
        update();
    }

    /** Keeps the automatic entry and the play/pause button in step with the player. */
    static void update() {
        Activity activity = PlayerHooks.currentActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !supported(activity)) {
            return;
        }
        activity.setPictureInPictureParams(params(activity));
    }

    private static PictureInPictureParams params(Activity activity) {
        boolean playing = PlayerHooks.playing();
        PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
                .setAspectRatio(new Rational(16, 9));
        String label = playing ? "Pause" : "Play";
        Icon icon = Icon.createWithResource("android",
                playing ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
        PendingIntent toggle = PendingIntent.getBroadcast(activity, 0,
                new Intent(ACTION_TOGGLE).setPackage(activity.getPackageName()),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        builder.setActions(Collections.singletonList(new RemoteAction(icon, label, label, toggle)));
        if (Build.VERSION.SDK_INT >= 31) {
            builder.setAutoEnterEnabled(playing);
        }
        return builder.build();
    }

    private static void register(Context context) {
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                PlayerHooks.guard("toggle", PlayerHooks::togglePlayback);
            }
        };
        IntentFilter filter = new IntentFilter(ACTION_TOGGLE);
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            context.registerReceiver(receiver, filter);
        }
    }

    private static boolean supported(Activity activity) {
        return Build.VERSION.SDK_INT >= 26 && activity.getPackageManager()
                .hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE);
    }
}
