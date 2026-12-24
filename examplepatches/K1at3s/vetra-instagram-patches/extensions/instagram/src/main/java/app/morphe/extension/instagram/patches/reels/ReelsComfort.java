/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.reels;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Reels comfort: edge drag for brightness (left) and volume (right), long-press clean view and
 * auto-scroll to the next Reel when the current one finishes.
 * <p>
 * Everything is attached at runtime to the visible Reels pager found in the view tree, so no
 * Instagram bytecode beyond the settings entry point is touched.
 */
public final class ReelsComfort {
    private static final String MAIN_ACTIVITY = "com.instagram.mainactivity.InstagramMainActivity";
    private static final long SCAN_INTERVAL_MS = 1000L;
    private static final long AUTO_SCROLL_COOLDOWN_MS = 2500L;
    private static final long AUTO_SCROLL_CHECK_MS = 250L;
    private static final int AUTO_SCROLL_END_SLACK_MS = 200;

    private static volatile boolean registered;

    private ReelsComfort() {
    }

    /** Called once from settings initialization when the patch is included. */
    public static void register() {
        if (registered) return;
        try {
            Context context = Utils.getContext();
            if (context == null) return;
            Context appContext = context.getApplicationContext();
            if (!(appContext instanceof Application)) return;
            registered = true;
            ((Application) appContext).registerActivityLifecycleCallbacks(new Lifecycle());
        } catch (Throwable failure) {
            Logger.printException(() -> "Reels comfort: register failed", failure);
        }
    }

    /** True when the seek bar of the current Reel reached its end. */
    static boolean atEnd(int max, int progress) {
        return max > 0 && progress >= max - AUTO_SCROLL_END_SLACK_MS;
    }

    static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(@NonNull Activity activity) {
            if (MAIN_ACTIVITY.equals(activity.getClass().getName())) ReelsWatcher.attach(activity);
        }

        @Override
        public void onActivityPaused(@NonNull Activity activity) {
            if (MAIN_ACTIVITY.equals(activity.getClass().getName())) ReelsWatcher.detach(activity);
        }

        @Override
        public void onActivityDestroyed(@NonNull Activity activity) {
            if (MAIN_ACTIVITY.equals(activity.getClass().getName())) ReelsWatcher.detach(activity);
        }

        @Override public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {}
        @Override public void onActivityStarted(@NonNull Activity activity) {}
        @Override public void onActivityStopped(@NonNull Activity activity) {}
        @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle state) {}
    }

    /** Per main-activity watcher: finds the visible Reels pager and drives the comfort features. */
    private static final class ReelsWatcher implements ViewTreeObserver.OnPreDrawListener, View.OnTouchListener {
        private static final WeakHashMap<Activity, ReelsWatcher> ACTIVE = new WeakHashMap<>();

        private final Activity activity;
        private final View decor;
        private final WeakHashMap<View, Boolean> touchInstalled = new WeakHashMap<>();
        private WeakReference<ViewGroup> pagerRef = new WeakReference<>(null);
        private long lastScanAt;
        private long lastAutoScrollAt;
        private long lastAutoCheckAt;

        // Touch gesture state.
        private int edge; // 0 none, 1 left (brightness), 2 right (volume)
        private float downX, downY;
        private boolean claimed;
        private boolean cancelling;
        private boolean cleanHidden;
        private float startBrightness;
        private int startVolume, maxVolume;
        private final List<View> hiddenViews = new ArrayList<>();
        private final List<Float> hiddenAlphas = new ArrayList<>();
        private Runnable longPress;

        private ReelsWatcher(Activity activity, View decor) {
            this.activity = activity;
            this.decor = decor;
        }

        static void attach(Activity activity) {
            if (activity == null || ACTIVE.containsKey(activity)) return;
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return;
            ReelsWatcher watcher = new ReelsWatcher(activity, decor);
            ACTIVE.put(activity, watcher);
            decor.getViewTreeObserver().addOnPreDrawListener(watcher);
        }

        static void detach(Activity activity) {
            ReelsWatcher watcher = ACTIVE.remove(activity);
            if (watcher != null) watcher.dispose();
        }

        private void dispose() {
            try {
                if (decor.getViewTreeObserver().isAlive()) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                }
                restoreCleanView();
            } catch (Throwable failure) {
                Logger.printException(() -> "Reels comfort: dispose failed", failure);
            }
        }

        @Override
        public boolean onPreDraw() {
            try {
                long now = SystemClock.uptimeMillis();
                ViewGroup pager = pagerRef.get();
                if (pager == null || !pager.isAttachedToWindow() || !pager.isShown()) {
                    if (now - lastScanAt < SCAN_INTERVAL_MS) return true;
                    lastScanAt = now;
                    pager = findVerticalReelsPager(decor);
                    pagerRef = new WeakReference<>(pager);
                    if (pager == null) return true;
                }
                if (Pref.reelsEdgeGestures() || Pref.reelsCleanView()) {
                    if (touchInstalled.put(pager, Boolean.TRUE) == null) {
                        pager.setOnTouchListener(this);
                    }
                }
                if (Pref.reelsAutoScroll()) autoScroll(pager, now);
            } catch (Throwable failure) {
                Logger.printException(() -> "Reels comfort: frame failed", failure);
            }
            return true;
        }

        private void autoScroll(ViewGroup pager, long now) {
            if (now - lastAutoCheckAt < AUTO_SCROLL_CHECK_MS) return;
            lastAutoCheckAt = now;
            if (now - lastAutoScrollAt < AUTO_SCROLL_COOLDOWN_MS) return;
            View page = currentPage(pager);
            if (page == null) return;
            SeekBar bar = findSeekBar(page);
            if (bar == null || !atEnd(bar.getMax(), bar.getProgress())) return;
            ViewGroup scrollable = recycler(pager);
            if (scrollable == null) scrollable = pager;
            if (!scrollable.canScrollVertically(1)) return;
            scrollable.scrollBy(0, scrollable.getHeight());
            lastAutoScrollAt = now;
        }

        // ----- touch -----

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            try {
                return handleTouch(view, event);
            } catch (Throwable failure) {
                Logger.printException(() -> "Reels comfort: touch failed", failure);
                return false;
            }
        }

        private boolean handleTouch(View view, MotionEvent event) {
            if (cancelling) return false;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = event.getRawX();
                downY = event.getRawY();
                claimed = false;
                edge = 0;
                if (Pref.reelsEdgeGestures()) {
                    int width = view.getRootView().getWidth();
                    float edgeSize = 24 * view.getResources().getDisplayMetrics().density;
                    if (downX < edgeSize) edge = 1;
                    else if (width > 0 && downX > width - edgeSize) edge = 2;
                    if (edge != 0) captureStart();
                }
                if (edge == 0 && Pref.reelsCleanView()) scheduleLongPress(view);
                return false;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                float dx = event.getRawX() - downX;
                float dy = event.getRawY() - downY;
                int slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                if (Math.abs(dx) > slop || Math.abs(dy) > slop) {
                    if (longPress != null) cancelLongPress(view);
                    if (cleanHidden) restoreCleanView();
                }
                if (edge == 0) return false;
                if (!claimed) {
                    if (Math.abs(dy) > slop * 2 && Math.abs(dy) > Math.abs(dx) * 1.2f) {
                        claimed = true;
                        sendCancel(view);
                    } else {
                        return false;
                    }
                }
                if (edge == 1) setBrightness(startBrightness
                        + (downY - event.getRawY()) / Math.max(1, decor.getHeight()) * 1.3f);
                else setVolume(Math.round(startVolume
                        + (downY - event.getRawY()) / Math.max(1, decor.getHeight()) * maxVolume * 1.3f));
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                boolean wasClaimed = claimed;
                claimed = false;
                edge = 0;
                cancelLongPress(view);
                if (cleanHidden) {
                    restoreCleanView();
                }
                return wasClaimed;
            }
            return false;
        }

        private void sendCancel(View view) {
            cancelling = true;
            try {
                MotionEvent cancel = MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(),
                        MotionEvent.ACTION_CANCEL, 0, 0, 0);
                view.dispatchTouchEvent(cancel);
                cancel.recycle();
            } finally {
                cancelling = false;
            }
        }

        private void captureStart() {
            if (edge == 2) {
                AudioManager audio = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
                if (audio != null) {
                    maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    startVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
                }
            } else {
                startBrightness = currentBrightness();
            }
        }

        private float currentBrightness() {
            Window window = activity.getWindow();
            if (window == null) return 0.5f;
            float value = window.getAttributes().screenBrightness;
            if (value >= 0) return value;
            try {
                return Settings.System.getInt(activity.getContentResolver(),
                        Settings.System.SCREEN_BRIGHTNESS) / 255f;
            } catch (Throwable ignored) {
                return 0.5f;
            }
        }

        private void setBrightness(float value) {
            Window window = activity.getWindow();
            if (window == null) return;
            WindowManager.LayoutParams params = window.getAttributes();
            params.screenBrightness = clamp(value, 0.02f, 1f);
            window.setAttributes(params);
        }

        private void setVolume(int value) {
            if (maxVolume <= 0) return;
            AudioManager audio = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (audio == null) return;
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, Math.max(0, Math.min(maxVolume, value)), 0);
        }

        // ----- clean view -----

        private void scheduleLongPress(final View view) {
            cancelLongPress(view);
            longPress = () -> {
                longPress = null;
                hideOverlays(view);
            };
            view.postDelayed(longPress, ViewConfiguration.getLongPressTimeout());
        }

        private void cancelLongPress(View view) {
            if (longPress != null) {
                view.removeCallbacks(longPress);
                longPress = null;
            }
        }

        private void hideOverlays(View view) {
            if (!(view instanceof ViewGroup)) return;
            View page = currentPage((ViewGroup) view);
            if (page == null) return;
            View video = findVideo(page);
            if (video == null) return;
            cleanHidden = true;
            View child = video;
            View parent = video.getParent() instanceof View ? (View) video.getParent() : null;
            while (parent != null) {
                if (parent instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) parent;
                    for (int i = 0; i < group.getChildCount(); i++) {
                        View sibling = group.getChildAt(i);
                        if (sibling == child || sibling.getVisibility() != View.VISIBLE) continue;
                        hiddenViews.add(sibling);
                        hiddenAlphas.add(sibling.getAlpha());
                        sibling.setAlpha(0f);
                    }
                }
                if (parent == page) break;
                child = parent;
                parent = parent.getParent() instanceof View ? (View) parent.getParent() : null;
            }
        }

        private void restoreCleanView() {
            if (!cleanHidden) return;
            cleanHidden = false;
            for (int i = hiddenViews.size() - 1; i >= 0; i--) {
                View view = hiddenViews.get(i);
                if (view != null) view.setAlpha(hiddenAlphas.get(i));
            }
            hiddenViews.clear();
            hiddenAlphas.clear();
        }

        // ----- view lookup -----

        private static View currentPage(ViewGroup pager) {
            int height = pager.getHeight();
            if (height <= 0) return null;
            for (int i = 0; i < pager.getChildCount(); i++) {
                View child = pager.getChildAt(i);
                if (child == null || child.getVisibility() != View.VISIBLE) continue;
                if (child.getHeight() < height * 0.7f) continue;
                if (Math.abs(child.getTop() + child.getTranslationY()) < height * 0.2f) return child;
            }
            return null;
        }

        private static SeekBar findSeekBar(View root) {
            ArrayDeque<View> queue = new ArrayDeque<>();
            queue.add(root);
            int visited = 0;
            while (!queue.isEmpty() && visited++ < 400) {
                View view = queue.poll();
                if (view == null || view.getVisibility() != View.VISIBLE) continue;
                if (view instanceof SeekBar) return (SeekBar) view;
                if (view instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) view;
                    for (int i = 0; i < group.getChildCount(); i++) queue.add(group.getChildAt(i));
                }
            }
            return null;
        }

        private static View findVideo(View page) {
            ArrayDeque<View> queue = new ArrayDeque<>();
            queue.add(page);
            int visited = 0;
            while (!queue.isEmpty() && visited++ < 800) {
                View view = queue.poll();
                if (view == null) continue;
                if (view instanceof TextureView || view instanceof SurfaceView) return view;
                if (view instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) view;
                    for (int i = 0; i < group.getChildCount(); i++) queue.add(group.getChildAt(i));
                }
            }
            return null;
        }

        private static ViewGroup recycler(ViewGroup pager) {
            if (isRecycler(pager)) return pager;
            ArrayDeque<View> queue = new ArrayDeque<>();
            queue.add(pager);
            int visited = 0;
            while (!queue.isEmpty() && visited++ < 200) {
                View view = queue.poll();
                if (view instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) view;
                    if (isRecycler(group)) return group;
                    for (int i = 0; i < group.getChildCount(); i++) queue.add(group.getChildAt(i));
                }
            }
            return null;
        }

        private static boolean isRecycler(ViewGroup group) {
            for (Class<?> c = group.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                if (c.getName().contains("RecyclerView")) return true;
            }
            return false;
        }

        private static ViewGroup findVerticalReelsPager(View root) {
            if (root == null) return null;
            int rootHeight = root.getHeight();
            int rootWidth = root.getWidth();
            if (rootHeight <= 0) return null;
            ArrayDeque<View> queue = new ArrayDeque<>();
            queue.add(root);
            int visited = 0;
            int[] location = new int[2];
            while (!queue.isEmpty() && visited++ < 800) {
                View view = queue.poll();
                if (view == null || view.getVisibility() != View.VISIBLE || !view.isShown()) continue;
                if (view instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) view;
                    if (group.getHeight() >= rootHeight * 0.7f && group.getChildCount() >= 1 && isPagerLike(group)) {
                        if (rootWidth > 0) {
                            group.getLocationInWindow(location);
                            if (location[0] + group.getWidth() <= 0 || location[0] >= rootWidth) continue;
                        }
                        View first = group.getChildAt(0);
                        if (first != null && first.getHeight() >= group.getHeight() * 0.7f
                                && (group.canScrollVertically(1) || group.canScrollVertically(-1))) {
                            return group;
                        }
                    }
                    for (int i = 0; i < group.getChildCount(); i++) queue.add(group.getChildAt(i));
                }
            }
            return null;
        }

        private static boolean isPagerLike(ViewGroup group) {
            for (Class<?> c = group.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                String name = c.getName();
                if (name.contains("RecyclerView") || name.contains("ViewPager")) return true;
            }
            return false;
        }
    }
}
