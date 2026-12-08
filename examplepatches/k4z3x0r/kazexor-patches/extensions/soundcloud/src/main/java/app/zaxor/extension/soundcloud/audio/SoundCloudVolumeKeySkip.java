// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudVolumeKeySkip.java
// Java / Android API 26+ / Long-press Volume Up/Down to skip Next/Previous tracks while SoundCloud is foreground

package app.zaxor.extension.soundcloud.audio;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;

import app.zaxor.extension.soundcloud.SoundCloudAppLock;
import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.SoundCloudSettingsActivity;

/**
 * Intercepts foreground hardware volume buttons cleanly during normal playback:
 * - Passes through untouched during phone/VoIP calls or ringing (AudioManager.MODE_NORMAL only).
 * - Honors KeyEvent.isCanceled() so Power+VolumeDown screenshot chords never alter media volume.
 * - Short tap (< 450 ms): adjusts STREAM_MUSIC normally with system volume HUD.
 * - Long press (>= 450 ms): skips to Next Track (Volume Up) or Previous Track (Volume Down).
 */
@SuppressWarnings("unused")
public final class SoundCloudVolumeKeySkip {

    public static final long LONG_PRESS_MS = 450L;
    public static final int ACTION_NONE = 0;
    public static final int ACTION_NEXT = 1;
    public static final int ACTION_PREV = -1;

    private static volatile Handler mainHandler;
    private static final Object LOCK = new Object();
    private static int activeKeyCode;
    private static long pressDownMonoMs;
    private static boolean longPressFired;
    private static Runnable pendingRunnable;

    private SoundCloudVolumeKeySkip() {
    }

    private static Handler mainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    /** Pure-JVM mapping helper (unit-tested). */
    public static int resolveDirectionForKey(int keyCode) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) return ACTION_NEXT;
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) return ACTION_PREV;
        return ACTION_NONE;
    }

    /** Pure-JVM hold duration predicate (unit-tested & used by runnable sanity guard). */
    public static boolean isLongPressDuration(long heldMs) {
        return heldMs >= LONG_PRESS_MS;
    }

    /** Hooked on MainActivity.dispatchKeyEvent(KeyEvent)Z. */
    public static boolean onDispatchKeyEvent(Activity activity, KeyEvent event) {
        if (activity == null || event == null) return false;
        if (!SoundCloudSettings.isActive("volume_key_track_skip")) return false;
        if (activity instanceof SoundCloudSettingsActivity) return false;
        if (SoundCloudAppLock.isLocked()) return false;

        int keyCode = event.getKeyCode();
        int direction = resolveDirectionForKey(keyCode);
        if (direction == ACTION_NONE) return false;

        // Never hijack volume keys during phone calls, VoIP calls, or ringtone
        if (!isNormalAudioMode(activity)) {
            cancelPending();
            return false;
        }

        int action = event.getAction();
        if (action == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) {
                cancelPending();
                final Context appCtx = activity.getApplicationContext();
                final WeakReference<View> decorRef = new WeakReference<>(
                        activity.getWindow() != null ? activity.getWindow().getDecorView() : null);
                final long downMs = SystemClock.uptimeMillis();
                Runnable r = () -> {
                    synchronized (LOCK) {
                        if (activeKeyCode != keyCode) return;
                        if (!isLongPressDuration(SystemClock.uptimeMillis() - pressDownMonoMs + 20L)) return;
                        longPressFired = true;
                        pendingRunnable = null;
                    }
                    if (!SoundCloudSettings.isActive("volume_key_track_skip") || SoundCloudAppLock.isLocked()) return;
                    if (appCtx != null && !isNormalAudioMode(appCtx)) return;
                    if (direction == ACTION_NEXT) {
                        SoundCloudPlaybackSpeed.skipToNext();
                    } else {
                        SoundCloudPlaybackSpeed.skipToPrevious();
                    }
                    View decor = decorRef.get();
                    if (decor != null) {
                        try {
                            decor.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        } catch (Throwable ignored) {
                        }
                    }
                    if (appCtx != null) {
                        String msg = direction == ACTION_NEXT
                                ? SoundCloudI18n.t("Next track", "Chuyển bài kế tiếp")
                                : SoundCloudI18n.t("Previous track", "Quay lại bài trước");
                        Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show();
                    }
                };
                synchronized (LOCK) {
                    activeKeyCode = keyCode;
                    pressDownMonoMs = downMs;
                    longPressFired = false;
                    pendingRunnable = r;
                }
                mainHandler().postDelayed(r, LONG_PRESS_MS);
            }
            return true;
        }

        if (action == KeyEvent.ACTION_UP) {
            boolean wasLong;
            boolean matched;
            synchronized (LOCK) {
                matched = activeKeyCode == keyCode;
                wasLong = longPressFired;
                if (pendingRunnable != null) {
                    mainHandler().removeCallbacks(pendingRunnable);
                    pendingRunnable = null;
                }
                activeKeyCode = 0;
                pressDownMonoMs = 0L;
                longPressFired = false;
            }
            if (matched && !wasLong && !event.isCanceled()) {
                adjustMusicVolume(activity, direction == ACTION_NEXT
                        ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER);
            }
            return matched;
        }

        cancelPending();
        return false;
    }

    public static void cancelPending() {
        Runnable toCancel;
        synchronized (LOCK) {
            toCancel = pendingRunnable;
            pendingRunnable = null;
            activeKeyCode = 0;
            pressDownMonoMs = 0L;
            longPressFired = false;
        }
        if (toCancel != null) {
            try {
                mainHandler().removeCallbacks(toCancel);
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isNormalAudioMode(Context ctx) {
        try {
            Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            return am == null || am.getMode() == AudioManager.MODE_NORMAL;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static void adjustMusicVolume(Context ctx, int adjustDir) {
        try {
            Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am == null || am.isVolumeFixed()) return;
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, adjustDir, AudioManager.FLAG_SHOW_UI);
        } catch (Throwable ignored) {
        }
    }
}
