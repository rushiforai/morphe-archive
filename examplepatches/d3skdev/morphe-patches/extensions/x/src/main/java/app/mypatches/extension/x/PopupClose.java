// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.mypatches.extension.x.settings.Setting;

/**
 * "Close popup when video ends": closes the popup of a video that played to its end. X has two:
 * its own docked player inside the app, and Android's picture-in-picture window outside it.
 */
@SuppressWarnings("unused")
public final class PopupClose {
    private static final int STATE_ENDED = 4;
    private static final int PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM = 5;

    private static final Object LOCK = new Object();
    /** Player -> {playbackState, playWhenReady ? 1 : 0} last reported. */
    private static final Map<Object, int[]> LAST_STATE = new WeakHashMap<>();
    /** Player -> X's docked video showing it. The docked video holds the player, so keep it weak too. */
    private static final Map<Object, WeakReference<Object>> DOCKED = new WeakHashMap<>();
    /** Main thread only. */
    private static final Set<Activity> ACTIVITIES = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private PopupClose() {
    }

    /** Called at the start of X's Application.onCreate. */
    public static void init(Context application) {
        if (application instanceof Application) {
            ((Application) application).registerActivityLifecycleCallbacks(new ActivityTracker());
        }
    }

    /** Injected into the constructor of X's docked video. */
    public static void onDocked(Object dockedVideo, Object player) {
        if (dockedVideo == null || player == null) return;
        synchronized (LOCK) {
            DOCKED.put(player, new WeakReference<>(dockedVideo));
        }
    }

    /** Injected into Media3 ExoPlayerImpl.updatePlaybackInfo after the new state is applied. */
    public static void onPlaybackInfo(Object player, int state, boolean playWhenReady, int reason) {
        int[] previous;
        synchronized (LOCK) {
            previous = LAST_STATE.put(player, new int[]{state, playWhenReady ? 1 : 0});
        }
        if (previous == null) return;
        boolean pausedAtEnd = previous[1] == 1 && !playWhenReady
                && reason == PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM;
        boolean ended = previous[0] != STATE_ENDED && state == STATE_ENDED;
        if (!pausedAtEnd && !ended) return;
        if (!Setting.CLOSE_POPUP.get()) return;

        WeakReference<Object> player0 = new WeakReference<>(player);
        MAIN.post(() -> close(player0.get(), pausedAtEnd));
    }

    /**
     * @param pausedAtEnd the video stops here for good. Otherwise the player reached STATE_ENDED, where
     *                    X's video tab advances to the next video in the same window, so only a docked
     *                    video, which has no next one, is closed.
     */
    private static void close(Object player, boolean pausedAtEnd) {
        try {
            boolean wasDocked = closeDocked(player);
            if (wasDocked || pausedAtEnd) closePictureInPicture();
        } catch (Throwable ignored) {
        }
    }

    private static boolean closeDocked(Object player) {
        WeakReference<Object> reference;
        synchronized (LOCK) {
            reference = player == null ? null : DOCKED.remove(player);
        }
        Object dockedVideo = reference == null ? null : reference.get();
        return dockedVideo != null && dismiss(dockedVideo, null);
    }

    /**
     * Replaced by the patch: completes the docked video's dismissal with {@code result}, where null means
     * closed, like X does itself.
     * Returns false when it was already closed or expanded.
     */
    public static boolean dismiss(Object dockedVideo, Object result) {
        return false;
    }

    /** Sends the popup's task to the back: the window closes and X keeps its state. */
    private static void closePictureInPicture() {
        List<Activity> activities = new ArrayList<>(ACTIVITIES);
        for (Activity activity : activities) {
            if (activity != null && !activity.isFinishing() && activity.isInPictureInPictureMode()) {
                activity.moveTaskToBack(true);
            }
        }
    }

    private static final class ActivityTracker implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
            ACTIVITIES.add(activity);
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            ACTIVITIES.remove(activity);
        }

        @Override
        public void onActivityStarted(Activity activity) {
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
    }
}
