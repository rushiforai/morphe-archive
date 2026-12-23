package io.github.jordanwoodson.extension.shared.twitch;

import android.app.Activity;
import android.app.Application;
import android.app.PendingIntent;
import android.app.RemoteAction;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.util.List;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * A button in the native player's picture-in-picture window that closes the window and keeps the audio.
 *
 * <p>The button sends the window's task to the back, which Android handles like the window's own close button:
 * the activity is stopped while still in picture-in-picture, then leaves picture-in-picture while stopped. On
 * that stop Twitch's theatre skips background audio because it is in picture-in-picture, and when the window
 * ends while the activity is stopped Twitch closes the theatre the next time the app is opened. For the
 * button's leave the theatre sees neither, and reads "Continue Playing Audio in the Background" as Always, so it
 * leaves the way it does on Home with picture-in-picture off. The leave lasts until the activity starts again.
 */
@SuppressWarnings("unused")
public final class TwitchPipAudio {
    private static final String KEY = "pip_audio_button";
    /** The button's broadcast. Before Android 13 the receiver is exported: another app could press the button. */
    private static final String ACTION = "io.github.jordanwoodson.lurk.twitch.PIP_AUDIO";
    private static final int REQUEST = 0x4c55;

    /** The activity whose picture-in-picture window has the button. */
    private static WeakReference<Activity> host = new WeakReference<>(null);
    private static boolean registered;
    /** From a press until the activity starts again (or is destroyed): the theatre is in the button's leave. */
    private static volatile boolean leaving;
    /** Whether this leave has logged its background audio choice (Twitch reads it every few seconds). */
    private static boolean choiceLogged;

    private TwitchPipAudio() {
    }

    /**
     * Injection point: Twitch's picture-in-picture actions, before it hands them to Android. Adds the button
     * after Twitch's own when it has any (it shows none behind a mature-content warning).
     */
    public static void actions(List<Object> actions, Activity activity) {
        try {
            if (actions == null || activity == null || actions.isEmpty() || !Settings.isEnabled(KEY)) return;
            if (actions.size() >= activity.getMaxNumPictureInPictureActions()) return;
            Context app = activity.getApplicationContext();
            int icon = app.getResources().getIdentifier("lurk_pip_audio", "drawable", app.getPackageName());
            if (icon == 0) return;
            register(activity.getApplication());
            host = new WeakReference<>(activity);
            String title = Strings.t("Audio only");
            PendingIntent press = PendingIntent.getBroadcast(app, REQUEST,
                    new Intent(ACTION).setPackage(app.getPackageName()),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            actions.add(new RemoteAction(Icon.createWithResource(app, icon), title, title, press));
            Logger.d("pip audio: button shown");
        } catch (RuntimeException e) {
            Logger.w("pip audio: no button: " + e.getClass().getSimpleName());
        }
    }

    private static synchronized void register(Application app) {
        if (registered) return;
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                pressed();
            }
        };
        IntentFilter filter = new IntentFilter(ACTION);
        if (Build.VERSION.SDK_INT >= 33) {
            app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            app.registerReceiver(receiver, filter);
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityStarted(Activity activity) {
                back(activity, "opened again");
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                back(activity, "destroyed");
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }
        });
        registered = true;
    }

    /** Ends the button's leave when its activity comes back or goes away. */
    private static void back(Activity activity, String how) {
        if (!leaving || activity != host.get()) return;
        leaving = false;
        Logger.d("pip audio: activity " + how + ", background audio choice as saved");
    }

    private static void pressed() {
        try {
            Activity activity = host.get();
            if (activity == null || activity.isFinishing() || !activity.isInPictureInPictureMode()
                    || !Settings.isEnabled(KEY)) {
                Logger.d("pip audio: pressed with no picture-in-picture window");
                return;
            }
            choiceLogged = false;
            leaving = true;
            boolean moved = activity.moveTaskToBack(true);
            Logger.d("pip audio: window sent away: " + moved);
            if (!moved) leaving = false;
        } catch (RuntimeException e) {
            leaving = false;
            Logger.w("pip audio: press failed: " + e.getClass().getSimpleName());
        }
    }

    /**
     * Injection point: the theatre being left, where Twitch skips background audio while it is in
     * picture-in-picture. Twitch's answer, or false for the button's leave.
     */
    public static boolean inPictureInPicture(boolean inPictureInPicture) {
        if (!inPictureInPicture || !leaving) return inPictureInPicture;
        Logger.d("pip audio: theatre left by the button: background audio");
        return false;
    }

    /**
     * Injection point: picture-in-picture ended, where the activity notes a window closed while it is stopped and
     * closes the theatre the next time it starts. Twitch's "stopped", or false for the button's leave.
     */
    public static boolean closed(boolean stopped) {
        if (!stopped || !leaving) return stopped;
        Logger.d("pip audio: window closed by the button: theatre kept");
        return false;
    }

    /**
     * Injection point: Twitch's saved "Continue Playing Audio in the Background" choice as it reads it (null
     * when none is saved). "always" during the button's leave.
     */
    public static String backgroundAudioChoice(String saved) {
        if (!leaving) return saved;
        if (!"always".equals(saved) && !choiceLogged) {
            choiceLogged = true;
            Logger.d("pip audio: background audio choice " + saved + " counts as always until the app is opened");
        }
        return "always";
    }
}
