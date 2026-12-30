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
import android.widget.AbsSeekBar;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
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
 * Everything is attached at runtime, so no Instagram bytecode beyond the settings entry point is
 * touched. The pager is found in the view tree; gestures are read from the window, because the page
 * inside the pager takes every touch and a listener on the pager is never asked.
 */
public final class ReelsComfort {
    private static final String MAIN_ACTIVITY = "com.instagram.mainactivity.InstagramMainActivity";
    private static final long SCAN_INTERVAL_MS = 1000L;
    private static final long AUTO_SCROLL_COOLDOWN_MS = 2500L;
    private static final long AUTO_SCROLL_CHECK_MS = 250L;
    private static final int AUTO_SCROLL_END_SLACK_MS = 200;
    /** How much sooner than Instagram's own long press the clean view starts. */
    private static final int LONG_PRESS_LEAD_MS = 100;

    private static final String PAGER_ID = "clips_viewer_view_pager";

    private static final WeakHashMap<Window, Boolean> WRAPPED = new WeakHashMap<>();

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

    /** The callback under the gesture layer, or the callback itself when it isn't ours. */
    public static Window.Callback innerOf(Window.Callback callback) {
        if (callback != null && Proxy.isProxyClass(callback.getClass())
                && Proxy.getInvocationHandler(callback) instanceof WindowTouches) {
            return ((WindowTouches) Proxy.getInvocationHandler(callback)).inner;
        }
        return callback;
    }

    /** The view that would react to a touch at this point of the window: the topmost, innermost one. */
    @Nullable
    static View touchTarget(View view, float x, float y) {
        if (view.getVisibility() != View.VISIBLE) return null;
        int[] at = new int[2];
        view.getLocationInWindow(at);
        if (x < at[0] || x >= at[0] + view.getWidth() || y < at[1] || y >= at[1] + view.getHeight()) return null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                View target = child == null ? null : touchTarget(child, x, y);
                if (target != null) return target;
            }
        }
        return view.isClickable() || view.isLongClickable() || view.isScrollContainer()
                || view instanceof AbsSeekBar ? view : null;
    }

    static int pagerId(Context context) {
        int id = context.getResources().getIdentifier(PAGER_ID, "id", context.getPackageName());
        // The clone has another package name, its resources keep Instagram's.
        return id != 0 ? id : context.getResources().getIdentifier(PAGER_ID, "id", "com.instagram.android");
    }

    /** Offers every touch of the main window to the active watcher before Instagram sees it. */
    private static final class WindowTouches implements InvocationHandler {
        final Window.Callback inner;
        private final WeakReference<Activity> activity;

        WindowTouches(Window.Callback inner, Activity activity) {
            this.inner = inner;
            this.activity = new WeakReference<>(activity);
        }

        static void install(Activity activity) {
            Window window = activity.getWindow();
            Window.Callback inner = window == null ? null : window.getCallback();
            if (inner == null || WRAPPED.containsKey(window)) return;
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    ReelsComfort.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class},
                    new WindowTouches(inner, activity)));
            WRAPPED.put(window, Boolean.TRUE);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (args != null && args.length == 1 && args[0] instanceof MotionEvent
                    && "dispatchTouchEvent".equals(method.getName())) {
                try {
                    ReelsWatcher watcher = ReelsWatcher.ACTIVE.get(activity.get());
                    if (watcher != null && watcher.handleTouch((MotionEvent) args[0], inner)) return true;
                } catch (Throwable failure) {
                    Logger.printException(() -> "Reels comfort: touch failed", failure);
                }
            }
            try {
                return method.invoke(inner, args);
            } catch (InvocationTargetException failure) {
                throw failure.getCause() == null ? failure : failure.getCause();
            }
        }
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
    private static final class ReelsWatcher implements ViewTreeObserver.OnPreDrawListener {
        private static final WeakHashMap<Activity, ReelsWatcher> ACTIVE = new WeakHashMap<>();

        private final Activity activity;
        private final View decor;
        private final int pagerId;
        private WeakReference<ViewGroup> pagerRef = new WeakReference<>(null);
        private long lastScanAt;
        private long lastAutoScrollAt;
        private long lastAutoCheckAt;

        // Touch gesture state.
        private int edge; // 0 none, 1 left (brightness), 2 right (volume)
        private float downX, downY;
        /** Instagram got a cancel and the rest of this gesture is ours. */
        private boolean claimed;
        private boolean cleanHidden;
        private float startBrightness;
        private int startVolume, maxVolume;
        /** The window's brightness before the gesture changed it, or null while it is untouched. */
        private Float hostBrightness;
        private final int[] location = new int[2];
        private final List<View> hiddenViews = new ArrayList<>();
        private final List<Float> hiddenAlphas = new ArrayList<>();
        private Runnable longPress;

        private ReelsWatcher(Activity activity, View decor) {
            this.activity = activity;
            this.decor = decor;
            this.pagerId = pagerId(activity);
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
                // Otherwise it fires after the app is left and hides the overlays.
                cancelLongPress();
                restoreCleanView();
                restoreBrightness();
            } catch (Throwable failure) {
                Logger.printException(() -> "Reels comfort: dispose failed", failure);
            }
        }

        @Override
        public boolean onPreDraw() {
            try {
                long now = SystemClock.uptimeMillis();
                ViewGroup pager = pagerRef.get();
                if (pager == null || !pager.isAttachedToWindow() || !pager.isShown() || !onScreen(pager)) {
                    restoreBrightness();
                    if (now - lastScanAt < SCAN_INTERVAL_MS) return true;
                    lastScanAt = now;
                    pager = findVerticalReelsPager(decor, pagerId);
                    pagerRef = new WeakReference<>(pager);
                    if (pager == null) return true;
                }
                if (Pref.reelsEdgeGestures() || Pref.reelsCleanView()) {
                    WindowTouches.install(activity);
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

        /** @return true when the event is ours and Instagram must not see it. */
        private boolean handleTouch(MotionEvent event, Window.Callback inner) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    endGesture();
                    startGesture(event, inner);
                    return false;
                case MotionEvent.ACTION_MOVE:
                    return moveGesture(event, inner);
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    boolean wasClaimed = claimed;
                    endGesture();
                    return wasClaimed;
                default:
                    // A second finger is a pinch, unless the gesture is already ours.
                    if (!claimed) endGesture();
                    return claimed;
            }
        }

        private void startGesture(MotionEvent event, Window.Callback inner) {
            boolean edges = Pref.reelsEdgeGestures();
            boolean cleanView = Pref.reelsCleanView();
            if (!edges && !cleanView) return;
            // Null too when a sheet or the tab bar covers the Reel here.
            View target = touchTarget(decor, event.getX(), event.getY());
            ViewGroup pager = pagerOf(target);
            if (pager == null) return;
            downX = event.getX();
            downY = event.getY();
            if (edges) {
                float edgeSize = 24 * decor.getResources().getDisplayMetrics().density;
                if (downX < edgeSize) edge = 1;
                else if (downX > decor.getWidth() - edgeSize) edge = 2;
                if (edge != 0) captureStart();
            }
            // Buttons, the caption and the seek bar keep their own long press.
            if (edge == 0 && cleanView && target.getHeight() >= pager.getHeight() * 0.5f) {
                scheduleLongPress(pager, inner);
            }
        }

        private boolean moveGesture(MotionEvent event, Window.Callback inner) {
            float dx = event.getX() - downX;
            float dy = event.getY() - downY;
            if (!claimed) {
                int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
                if (Math.abs(dx) <= slop && Math.abs(dy) <= slop) return false;
                cancelLongPress();
                if (edge == 0) return false;
                if (Math.abs(dy) <= Math.abs(dx) * 1.2f) {
                    edge = 0;
                    return false;
                }
                claim(inner);
            }
            float change = -dy / Math.max(1, decor.getHeight()) * 1.3f;
            if (edge == 1) setBrightness(startBrightness + change);
            else if (edge == 2) setVolume(Math.round(startVolume + change * maxVolume));
            return true;
        }

        private void endGesture() {
            claimed = false;
            edge = 0;
            cancelLongPress();
            restoreCleanView();
        }

        @Nullable
        private ViewGroup pagerOf(@Nullable View target) {
            ViewGroup known = pagerRef.get();
            for (Object at = target; at instanceof View; at = ((View) at).getParent()) {
                if (at instanceof ViewGroup && (at == known || pagerId != 0 && ((View) at).getId() == pagerId)) {
                    return (ViewGroup) at;
                }
            }
            return null;
        }

        /** Takes the running gesture over: Instagram must not scroll, tap or long press with it. */
        private void claim(Window.Callback inner) {
            claimed = true;
            long now = SystemClock.uptimeMillis();
            MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, downX, downY, 0);
            try {
                inner.dispatchTouchEvent(cancel);
            } finally {
                cancel.recycle();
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
            if (hostBrightness == null) hostBrightness = params.screenBrightness;
            params.screenBrightness = clamp(value, 0.02f, 1f);
            window.setAttributes(params);
        }

        /** The chosen brightness is for Reels only: the rest of the app follows the system again. */
        private void restoreBrightness() {
            if (hostBrightness == null) return;
            float brightness = hostBrightness;
            hostBrightness = null;
            Window window = activity.getWindow();
            if (window == null) return;
            WindowManager.LayoutParams params = window.getAttributes();
            params.screenBrightness = brightness;
            window.setAttributes(params);
        }

        // Tab pages stay attached and visible while they are swiped out of view.
        private boolean onScreen(View pager) {
            pager.getLocationInWindow(location);
            return location[0] + pager.getWidth() > 0 && location[0] < decor.getWidth();
        }

        private void setVolume(int value) {
            if (maxVolume <= 0) return;
            AudioManager audio = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (audio == null) return;
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, Math.max(0, Math.min(maxVolume, value)), 0);
        }

        // ----- clean view -----

        private void scheduleLongPress(ViewGroup pager, Window.Callback inner) {
            longPress = () -> {
                longPress = null;
                try {
                    // Without a video (photo Reels) Instagram's own long press stays.
                    if (hideOverlays(pager)) claim(inner);
                } catch (Throwable failure) {
                    Logger.printException(() -> "Reels comfort: clean view failed", failure);
                }
            };
            decor.postDelayed(longPress, Math.max(LONG_PRESS_LEAD_MS,
                    ViewConfiguration.getLongPressTimeout() - LONG_PRESS_LEAD_MS));
        }

        private void cancelLongPress() {
            if (longPress != null) {
                decor.removeCallbacks(longPress);
                longPress = null;
            }
        }

        private boolean hideOverlays(ViewGroup pager) {
            View page = currentPage(pager);
            View video = page == null ? null : findVideo(page);
            if (video == null) return false;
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
            return true;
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

        private static ViewGroup findVerticalReelsPager(View root, int pagerId) {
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
                    // A tall post makes the home feed look the same, so the id decides when it is known.
                    if ((pagerId == 0 || group.getId() == pagerId)
                            && group.getHeight() >= rootHeight * 0.7f && group.getChildCount() >= 1 && isPagerLike(group)) {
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
