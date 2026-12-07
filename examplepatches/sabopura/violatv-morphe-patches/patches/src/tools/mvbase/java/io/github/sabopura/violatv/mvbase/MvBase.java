package io.github.sabopura.violatv.mvbase;

import android.app.Activity;
import android.app.Application;
import android.app.PictureInPictureParams;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Device check of the multiview stage-1 base (M3). Never ships: only the probe build carries it
 * (patches/src/tools/mvbase/mvbase.py). Driven from the PC by broadcasts (action ACTION, extra "cmd"), it calls the
 * product's public Multiview (open, sound, close) as the screen part will, and logs once a second, under the tag
 * ViolaTVMV3, the second stream as Multiview holds it and the stream on screen (its state and its live latency, the
 * reading stage 2 will need), reached by reflection into the product's package.
 */
public final class MvBase {
    static final String TAG = "ViolaTVMV3";
    static final String ACTION = "io.github.sabopura.violatv.MVBASE";
    private static final String PLAYBACK = "io.github.sabopura.violatv.playback.";
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> top = new WeakReference<>(null);
    private static final Runnable TICK = new Runnable() {
        @Override public void run() {
            tick();
        }
    };

    private MvBase() {
    }

    /** Hook: the start of TwitchApplication.onCreate. */
    public static void install() {
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            app.registerActivityLifecycleCallbacks(new Screens());
            IntentFilter filter = new IntentFilter(ACTION);
            if (Build.VERSION.SDK_INT >= 33) app.registerReceiver(new Receiver(), filter, 2 /* RECEIVER_EXPORTED */);
            else app.registerReceiver(new Receiver(), filter);
            main.postDelayed(TICK, 1000);
            Log.i(TAG, "installed pid=" + Process.myPid());
        } catch (Throwable error) {
            Log.e(TAG, "install failed", error);
        }
    }

    static final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityResumed(Activity activity) {
            top = new WeakReference<>(activity);
            Log.i(TAG, "resumed " + activity.getClass().getSimpleName());
        }
        @Override public void onActivityPaused(Activity activity) {
            Log.i(TAG, "paused " + activity.getClass().getSimpleName() + " pip=" + activity.isInPictureInPictureMode());
        }
        @Override public void onActivityStopped(Activity activity) {
            Log.i(TAG, "stopped " + activity.getClass().getSimpleName());
        }
        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }

    static final class Receiver extends BroadcastReceiver {
        @Override public void onReceive(Context context, Intent intent) {
            try {
                command(intent);
            } catch (Throwable error) {
                Log.e(TAG, "command failed", error);
            }
        }
    }

    private static int number(Intent intent, String key, int fallback) {
        String value = intent.getStringExtra(key);
        return value == null ? fallback : Integer.parseInt(value.trim());
    }

    private static void command(Intent intent) throws Exception {
        String cmd = intent.getStringExtra("cmd");
        Log.i(TAG, "cmd " + cmd + " t=" + System.currentTimeMillis());
        Class<?> multiview = Class.forName(PLAYBACK + "Multiview");
        if ("open".equals(cmd)) {
            Activity activity = top.get();
            if (activity == null) throw new IllegalStateException("no screen");
            ViewGroup host = activity.findViewById(android.R.id.content);
            FrameLayout.LayoutParams where = new FrameLayout.LayoutParams(number(intent, "w", 640), number(intent, "h", 360));
            where.leftMargin = number(intent, "x", 0);
            where.topMargin = number(intent, "y", 900);
            multiview.getMethod("open", String.class, ViewGroup.class, ViewGroup.LayoutParams.class)
                    .invoke(null, intent.getStringExtra("ch"), host, where);
        } else if ("close".equals(cmd)) {
            multiview.getMethod("close").invoke(null);
        } else if ("sound".equals(cmd)) {
            multiview.getMethod("sound", boolean.class).invoke(null, number(intent, "v", 1) == 1);
        } else if ("pip".equals(cmd)) {
            Activity activity = top.get();
            if (activity != null) Log.i(TAG, "pip entered=" + activity.enterPictureInPictureMode(new PictureInPictureParams.Builder().build()));
        }
    }

    private static Object call(String type, String name, Object... args) throws Exception {
        for (Method method : Class.forName(PLAYBACK + type).getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == args.length) {
                method.setAccessible(true);
                return method.invoke(null, args);
            }
        }
        throw new NoSuchMethodException(type + "." + name);
    }

    /** IVS's getPath() of the stream on screen, its first 80 characters: whether the screen part can read the channel from it. */
    private static String path(Object media) throws Exception {
        Method method = media.getClass().getMethod("getPath");
        method.setAccessible(true);
        String path = String.valueOf(method.invoke(media));
        int query = path.indexOf('?');
        return (query < 0 ? path : path.substring(0, query)).substring(0, Math.min(80, query < 0 ? path.length() : query));
    }

    private static Object field(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    private static void tick() {
        try {
            StringBuilder line = new StringBuilder("tick t=").append(System.currentTimeMillis());
            Object media = call("Multiview", "mainMedia");
            line.append(" | main st=").append(media == null ? null : call("PlayerEvents", "stateOf", media))
                    .append(" lat=").append(media == null ? -1 : call("PlayerEvents", "latencyOf", media))
                    .append(" mute=").append(media == null ? null : call("MultiviewPlayer", "isMuted", media))
                    .append(" path=").append(media == null ? null : path(media));
            Field held = Class.forName(PLAYBACK + "Multiview").getDeclaredField("sub");
            held.setAccessible(true);
            Object sub = held.get(null);
            if (sub != null) {
                Object player = field(sub, "player");
                Object quality = player == null ? null : call("MultiviewPlayer", "quality", player);
                line.append(" | sub ").append(field(sub, "login"))
                        .append(" st=").append(player == null ? null : call("PlayerEvents", "stateOf", player))
                        .append(" q=").append(quality == null ? 0 : call("MultiviewPlayer", "height", quality))
                        .append(" lat=").append(player == null ? -1 : call("PlayerEvents", "latencyOf", player))
                        .append(" mute=").append(player == null ? null : call("MultiviewPlayer", "isMuted", player))
                        .append(" view=").append(field(sub, "width")).append('x').append(field(sub, "height"))
                        .append(" playing=").append(field(sub, "playing"))
                        .append(" screenHeld=").append(field(sub, "screenHeld"))
                        .append(" mainHeld=").append(field(sub, "mainHeld"));
            } else {
                line.append(" | no sub");
            }
            Log.i(TAG, line.toString());
        } catch (Throwable error) {
            Log.e(TAG, "tick failed", error);
        } finally {
            main.postDelayed(TICK, 1000);
        }
    }
}
