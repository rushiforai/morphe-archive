// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudPlayMode.java
// Java / Android API 26+ / Media notification update pacing & 5-state Play Mode controller (Order/Repeat/Shuffle)
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.ui.SoundCloudSquareWidget;

@SuppressWarnings("unused")
public final class SoundCloudPlayMode {

    public static final String ACTION_CYCLE_PLAY_MODE = "app.zaxor.soundcloud.ACTION_CYCLE_PLAY_MODE";
    private static final long MIN_NOTIFICATION_INTERVAL_MS = 220L;
    private static volatile Handler mainHandler;
    private static volatile WeakReference<Object> mediaServiceRef = new WeakReference<>(null);
    private static volatile Object lastPlaybackState;

    private static Handler mainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    private static final Object PACE_LOCK = new Object();
    private static long lastNotifPushMs;
    private static boolean notifPending;
    private static WeakReference<Object> pendingManager = new WeakReference<>(null);
    private static boolean pacingBypass;

    private static volatile WeakReference<Object> queueManagerRef = new WeakReference<>(null);

    private static final Runnable FLUSH_NOTIFICATION = () -> {
        Object mgr;
        synchronized (PACE_LOCK) {
            notifPending = false;
            mgr = pendingManager.get();
            lastNotifPushMs = SystemClock.elapsedRealtime();
        }
        if (mgr == null) return;
        try {
            pacingBypass = true;
            Method update = mgr.getClass().getMethod("d");
            update.setAccessible(true);
            update.invoke(mgr);
        } catch (Throwable ignored) {
        } finally {
            pacingBypass = false;
        }
    };

    private SoundCloudPlayMode() {
    }

    /** Captures SoundCloud's singleton {@code PlayQueueManager} at the end of its constructor. */
    public static void setQueueManager(Object manager) {
        if (manager != null) {
            queueManagerRef = new WeakReference<>(manager);
        }
    }

    /** Paces {@code MediaNotificationManager.d()} under Android's 5/sec notification rate limit. */
    public static boolean shouldDeferNotification(Object manager) {
        if (pacingBypass || manager == null || !SoundCloudSettings.isActive("play_mode_notification")) {
            return false;
        }
        long now = SystemClock.elapsedRealtime();
        long delay;
        synchronized (PACE_LOCK) {
            long elapsed = now - lastNotifPushMs;
            if (elapsed >= MIN_NOTIFICATION_INTERVAL_MS && !notifPending) {
                lastNotifPushMs = now;
                return false;
            }
            pendingManager = new WeakReference<>(manager);
            if (notifPending) {
                return true;
            }
            notifPending = true;
            delay = Math.max(40L, MIN_NOTIFICATION_INTERVAL_MS - elapsed);
        }
        mainHandler().postDelayed(FLUSH_NOTIFICATION, delay);
        return true;
    }

    public static void onNotificationStart() {
        synchronized (PACE_LOCK) {
            lastNotifPushMs = SystemClock.elapsedRealtime();
            notifPending = false;
        }
        mainHandler().removeCallbacks(FLUSH_NOTIFICATION);
    }

    public static void onNotificationStop() {
        synchronized (PACE_LOCK) {
            notifPending = false;
            pendingManager = new WeakReference<>(null);
        }
        mainHandler().removeCallbacks(FLUSH_NOTIFICATION);
    }

    /** Hooked at start of {@code MediaService.p(PlaybackStateCompat)} so tapping notification icon can refresh state. */
    public static void rememberMediaService(Object mediaService, Object playbackState) {
        if (mediaService != null) mediaServiceRef = new WeakReference<>(mediaService);
        if (playbackState != null) {
            lastPlaybackState = playbackState;
            try {
                Method getState = playbackState.getClass().getMethod("getState");
                Object st = getState.invoke(playbackState);
                if (st instanceof Integer) {
                    SoundCloudSquareWidget.onPlayingStateChanged(((Integer) st) == 3);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Hook replacing {@code MediaSessionCompat.setPlaybackState(PlaybackStateCompat)} in {@code MediaService.p}.
     * Appends a live 1-tap Play Mode custom action (with dynamic vector icon) right after SoundCloud's Like action.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void setPlaybackState(Object mediaSession, Object playbackState) {
        if (mediaSession == null) return;
        Object finalState = playbackState;
        if (playbackState != null && SoundCloudSettings.isActive("play_mode_notification")) {
            try {
                Context ctx = SoundCloudSettings.getAppContext();
                int modeIdx = getCurrentModeIndex();
                int iconRes = resolveModeIconRes(ctx, modeIdx);
                if (iconRes != 0) {
                    ClassLoader cl = playbackState.getClass().getClassLoader();
                    Class<?> stateCls = playbackState.getClass();
                    Class<?> builderCls = Class.forName(stateCls.getName() + "$Builder", false, cl);
                    Constructor<?> bCtor = builderCls.getConstructor(stateCls);
                    bCtor.setAccessible(true);
                    Object builder = bCtor.newInstance(playbackState);

                    Object customAction = buildCustomAction(cl, stateCls.getName(), iconRes, modeLabel(modeIdx));
                    if (customAction != null) {
                        for (Field f : builderCls.getDeclaredFields()) {
                            if (List.class.isAssignableFrom(f.getType())) {
                                f.setAccessible(true);
                                List list = (List) f.get(builder);
                                if (list != null) {
                                    list.add(customAction);
                                    break;
                                }
                            }
                        }
                        for (Method m : builderCls.getMethods()) {
                            if (m.getParameterTypes().length == 0 && m.getReturnType() == stateCls) {
                                m.setAccessible(true);
                                Object built = m.invoke(builder);
                                if (built != null) finalState = built;
                                break;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        invokeSetPlaybackState(mediaSession, finalState);
    }

    /** Hooked at start of SoundCloud's media session custom-action dispatcher (ACTION_LIKE_TRACK / ACTION_STOP_CAST). */
    public static boolean onCustomAction(String action) {
        if (!ACTION_CYCLE_PLAY_MODE.equals(action) || !SoundCloudSettings.isActive("play_mode_notification")) {
            return false;
        }
        String label = cyclePlayMode();
        if (label != null) {
            refreshMediaServiceState();
        }
        return true;
    }

    private static void refreshMediaServiceState() {
        Object svc = mediaServiceRef.get();
        Object st = lastPlaybackState;
        if (svc == null || st == null) return;
        mainHandler().post(() -> {
            try {
                Method m = svc.getClass().getMethod("p", st.getClass());
                m.setAccessible(true);
                m.invoke(svc, st);
            } catch (Throwable ignored) {
            }
        });
    }

    private static void invokeSetPlaybackState(Object mediaSession, Object state) {
        if (mediaSession == null || state == null) return;
        try {
            Class<?> stateCls = state.getClass();
            for (Method m : mediaSession.getClass().getDeclaredMethods()) {
                Class<?>[] pts = m.getParameterTypes();
                if (m.getReturnType() == void.class && pts.length == 1 && pts[0].isAssignableFrom(stateCls)) {
                    m.setAccessible(true);
                    m.invoke(mediaSession, state);
                    return;
                }
            }
            for (Method m : mediaSession.getClass().getMethods()) {
                Class<?>[] pts = m.getParameterTypes();
                if (m.getReturnType() == void.class && pts.length == 1 && pts[0].isAssignableFrom(stateCls)) {
                    m.setAccessible(true);
                    m.invoke(mediaSession, state);
                    return;
                }
            }
        } catch (Throwable t) {
            SoundCloudLogger.warn("PlayMode.invokeSetPlaybackState failed", t);
        }
    }

    private static Object buildCustomAction(ClassLoader cl, String stateClassName, int iconRes, String label) {
        try {
            Class<?> caCls = Class.forName(stateClassName + "$CustomAction", false, cl);
            for (Constructor<?> c : caCls.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 4 && p[0] == String.class && p[1] == CharSequence.class
                        && p[2] == int.class && p[3] == Bundle.class) {
                    c.setAccessible(true);
                    return c.newInstance(ACTION_CYCLE_PLAY_MODE, label, iconRes, null);
                }
            }
            Class<?> cbCls = Class.forName(stateClassName + "$CustomAction$Builder", false, cl);
            for (Constructor<?> c : cbCls.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 3) {
                    Object b = null;
                    c.setAccessible(true);
                    if (p[0] == int.class && p[1] == CharSequence.class && p[2] == String.class) {
                        b = c.newInstance(iconRes, label, ACTION_CYCLE_PLAY_MODE);
                    } else if (p[0] == String.class && p[1] == CharSequence.class && p[2] == int.class) {
                        b = c.newInstance(ACTION_CYCLE_PLAY_MODE, label, iconRes);
                    }
                    if (b != null) {
                        for (Method m : cbCls.getMethods()) {
                            if (m.getParameterTypes().length == 0 && m.getReturnType() == caCls) {
                                m.setAccessible(true);
                                return m.invoke(b);
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int resolveModeIconRes(Context ctx, int modeIndex) {
        if (ctx == null) return 0;
        String name;
        switch (modeIndex) {
            case 1: name = "zaxor_sc_mode_repeat_all"; break;
            case 2: name = "zaxor_sc_mode_repeat_one"; break;
            case 3: name = "zaxor_sc_mode_shuffle"; break;
            case 4: name = "zaxor_sc_mode_shuffle_repeat"; break;
            default: name = "zaxor_sc_mode_order"; break;
        }
        return ctx.getResources().getIdentifier(name, "drawable", ctx.getPackageName());
    }

    public static int getCurrentModeIndex() {
        Object qm = queueManagerRef.get();
        if (qm == null) return 0;
        try {
            Object queue = invokeNoArg(qm, "k");
            if (queue == null) return 0;
            boolean shuffled = queue.getClass().getName().endsWith("PlayQueue$Shuffled");
            Object repeat = invokeNoArg(queue, "getRepeatMode");
            String repName = repeat != null ? repeat.toString() : "REPEAT_NONE";
            return currentModeIndex(shuffled, repName);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Pure state-machine helper mapping (shuffled, repeatName) -> next mode index:
     * 0=Order, 1=Repeat All, 2=Repeat One, 3=Shuffle, 4=Shuffle + Repeat All.
     */
    public static int nextPlayModeIndex(boolean shuffled, String repeatName) {
        int current = currentModeIndex(shuffled, repeatName);
        return (current + 1) % 5;
    }

    public static int currentModeIndex(boolean shuffled, String repeatName) {
        boolean repAll = "REPEAT_ALL".equalsIgnoreCase(repeatName);
        boolean repOne = "REPEAT_ONE".equalsIgnoreCase(repeatName);
        if (!shuffled && !repAll && !repOne) return 0;
        if (!shuffled && repAll) return 1;
        if (!shuffled && repOne) return 2;
        if (shuffled && !repAll) return 3;
        return 4;
    }

    public static String modeLabel(int modeIndex) {
        switch (modeIndex) {
            case 1:
                return SoundCloudI18n.t("Repeat all", "Lặp danh sách");
            case 2:
                return SoundCloudI18n.t("Repeat one", "Lặp 1 bài");
            case 3:
                return SoundCloudI18n.t("Shuffle", "Trộn bài");
            case 4:
                return SoundCloudI18n.t("Shuffle + Repeat", "Trộn + Lặp");
            default:
                return SoundCloudI18n.t("In order", "Theo thứ tự");
        }
    }

    public static String getCurrentModeSummary() {
        Object qm = queueManagerRef.get();
        if (qm == null) return SoundCloudI18n.t("Ready", "Sẵn sàng");
        try {
            Object queue = invokeNoArg(qm, "k");
            if (queue == null) return SoundCloudI18n.t("In order", "Theo thứ tự");
            boolean shuffled = queue.getClass().getName().endsWith("PlayQueue$Shuffled");
            Object repeat = invokeNoArg(queue, "getRepeatMode");
            String repName = repeat != null ? repeat.toString() : "REPEAT_NONE";
            return modeLabel(currentModeIndex(shuffled, repName));
        } catch (Throwable ignored) {
            return SoundCloudI18n.t("Ready", "Sẵn sàng");
        }
    }

    /** Cycles through the 5 play modes (Order -> Repeat All -> Repeat One -> Shuffle -> Shuffle + Repeat). */
    public static String cyclePlayMode() {
        Object qm = queueManagerRef.get();
        if (qm == null) return null;
        try {
            Object queue = invokeNoArg(qm, "k");
            if (queue == null) return null;
            boolean shuffled = queue.getClass().getName().endsWith("PlayQueue$Shuffled");
            Object repeat = invokeNoArg(queue, "getRepeatMode");
            String repName = repeat != null ? repeat.toString() : "REPEAT_NONE";
            int next = nextPlayModeIndex(shuffled, repName);

            Class<?> repeatCls = Class.forName("com.soundcloud.android.foundation.domain.playqueue.RepeatMode",
                    false, qm.getClass().getClassLoader());
            Object repNone = repeatCls.getField("REPEAT_NONE").get(null);
            Object repAll = repeatCls.getField("REPEAT_ALL").get(null);
            Object repOne = repeatCls.getField("REPEAT_ONE").get(null);

            Method setRepeat = qm.getClass().getMethod("E", repeatCls, boolean.class);
            setRepeat.setAccessible(true);

            boolean wantShuffle = (next == 3 || next == 4);
            if (wantShuffle && !shuffled) {
                int pos = ((Integer) invokeNoArg(qm, "i"));
                Method shuffleMethod = queue.getClass().getMethod("shuffle", int.class);
                shuffleMethod.setAccessible(true);
                Object newQueue = shuffleMethod.invoke(queue, pos);
                if (newQueue != null) {
                    Class<?> playQueueCls = Class.forName("com.soundcloud.android.foundation.playqueue.PlayQueue",
                            false, qm.getClass().getClassLoader());
                    Method setQueue = qm.getClass().getMethod("C", playQueueCls);
                    setQueue.setAccessible(true);
                    setQueue.invoke(qm, newQueue);
                }
            } else if (!wantShuffle && shuffled) {
                Method unshuffle = qm.getClass().getMethod("F");
                unshuffle.setAccessible(true);
                unshuffle.invoke(qm);
            }

            Object targetRepeat = (next == 1 || next == 4) ? repAll : (next == 2 ? repOne : repNone);
            setRepeat.invoke(qm, targetRepeat, true);
            String label = modeLabel(next);
            SoundCloudLogger.info("Play mode switched to: " + label);
            return label;
        } catch (Throwable t) {
            SoundCloudLogger.warn("PlayMode.cyclePlayMode failed", t);
            return null;
        }
    }

    /** Queues a single {@code TrackUrn} as Play Next via {@code PlayQueueManager.p(String, TrackUrn[])}. */
    public static boolean playNextTrackUrn(Object trackUrn) {
        Object qm = queueManagerRef.get();
        if (qm == null || trackUrn == null) return false;
        try {
            Class<?> trackUrnCls = Class.forName("com.soundcloud.android.foundation.domain.TrackUrn",
                    false, qm.getClass().getClassLoader());
            if (!trackUrnCls.isInstance(trackUrn)) return false;
            Object arr = Array.newInstance(trackUrnCls, 1);
            Array.set(arr, 0, trackUrn);
            Method playNext = qm.getClass().getMethod("p", String.class, arr.getClass());
            playNext.setAccessible(true);
            playNext.invoke(qm, "zaxor_queue_swipe", arr);
            return true;
        } catch (Throwable t) {
            SoundCloudLogger.warn("PlayMode.playNextTrackUrn failed", t);
            return false;
        }
    }

    private static Object invokeNoArg(Object target, String name) throws Exception {
        Method m = target.getClass().getMethod(name);
        m.setAccessible(true);
        return m.invoke(target);
    }
}
