package app.morphe.extension.nicovideo;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Playback gate for the "Force PiP mode" patch.
 *
 * Stock behaviour (verified in 9.20.0-9.22.1): PictureInPictureDelegate
 * is created in VideoPlayerFragment.onCreateView and immediately sets
 * PictureInPictureParams with setAutoEnterEnabled(datastoreFlag &&
 * notDraggedOutOfMiniPlayer). Nothing in that computation checks
 * whether a video is actually playing, so forcing the datastore flag
 * to true (the old patch) makes the system auto-enter PiP on the home
 * gesture even when playback is paused / finished / never started, as
 * long as the player fragment exists.
 *
 * This class tracks the fragment's own is-playing check
 * (VideoPlayerFragment.b0(): cast remote playing, else ExoPlayer
 * isPlaying, else the seamless player state; name and semantics are
 * identical in 9.20.0, 9.21.0 and 9.22.x) and:
 * - answers isPlaying() for the patched gate method, which covers
 *   the pre-Android-13 onUserLeaveHint path, and
 * - keeps the delegate builder's autoEnterEnabled in sync with the
 *   playing state (Android 13+ seamless auto-enter), mutating the
 *   app's own cached Builder so aspect ratio, source rect hint and
 *   remote actions are preserved.
 */
public final class PipGate {

    private static final long POLL_MS = 400;

    private static volatile boolean playing = false;
    private static WeakReference<Object> fragmentRef = new WeakReference<Object>(null);
    private static boolean watching = false;
    private static Boolean lastApplied = null;

    private PipGate() {
    }

    /** Called from the patched gate method (static ()Z datastore read). */
    public static boolean isPlaying() {
        return playing;
    }

    /** Entry point patched into VideoPlayerFragment.onStart. */
    public static synchronized void onPlayerStart(Object fragment) {
        fragmentRef = new WeakReference<Object>(fragment);
        lastApplied = null; // Re-apply on (re)start even if state is same.
        if (watching) {
            return;
        }
        watching = true;
        final Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (!tick()) {
                    synchronized (PipGate.class) {
                        watching = false;
                        playing = false;
                        lastApplied = null;
                    }
                    return;
                }
                handler.postDelayed(this, POLL_MS);
            }
        });
    }

    /** Returns false when the watcher should stop. */
    private static boolean tick() {
        try {
            Object fragment = fragmentRef.get();
            if (fragment == null) {
                return false;
            }
            Activity activity = activityOf(fragment);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return false;
            }
            boolean nowPlaying = isFragmentPlaying(fragment);
            playing = nowPlaying;
            if (lastApplied == null || lastApplied.booleanValue() != nowPlaying) {
                if (applyAutoEnter(fragment, activity, nowPlaying)) {
                    lastApplied = Boolean.valueOf(nowPlaying);
                }
            }
            return true;
        } catch (Throwable ignored) {
            // Never break the host app; keep watching unless the
            // fragment/activity is gone (handled above).
            return fragmentRef.get() != null;
        }
    }

    private static Activity activityOf(Object fragment) throws Exception {
        Method getActivity = fragment.getClass().getMethod("getActivity");
        return (Activity) getActivity.invoke(fragment);
    }

    private static boolean isFragmentPlaying(Object fragment) {
        try {
            Method b0 = fragment.getClass().getMethod("b0");
            return Boolean.TRUE.equals(b0.invoke(fragment));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Sets autoEnterEnabled on the app delegate's cached Builder.
     * The delegate is found structurally (a fragment field whose value
     * holds a PictureInPictureParams.Builder field), so no obfuscated
     * class or field name is assumed. Returns false if not found yet
     * (e.g. PiP unavailable), so the caller retries on the next tick.
     */
    private static boolean applyAutoEnter(Object fragment, Activity activity,
                                          boolean enabled) {
        if (Build.VERSION.SDK_INT < 33) {
            // The app only uses seamless auto-enter on Android 13+;
            // below that the patched gate + onUserLeaveHint decides.
            return true;
        }
        try {
            PictureInPictureParams.Builder builder = findBuilder(fragment);
            if (builder == null) {
                return false;
            }
            // setAutoEnterEnabled is API 31+; call reflectively so the
            // extension still compiles against older SDK stubs.
            Method setAutoEnter = PictureInPictureParams.Builder.class
                    .getMethod("setAutoEnterEnabled", boolean.class);
            setAutoEnter.invoke(builder, Boolean.valueOf(enabled));
            activity.setPictureInPictureParams(builder.build());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static PictureInPictureParams.Builder findBuilder(Object fragment) {
        for (Field field : fragment.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object value = field.get(fragment);
                if (value == null) {
                    continue;
                }
                for (Field inner : value.getClass().getDeclaredFields()) {
                    if (inner.getType() == PictureInPictureParams.Builder.class) {
                        inner.setAccessible(true);
                        Object builder = inner.get(value);
                        if (builder != null) {
                            return (PictureInPictureParams.Builder) builder;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
