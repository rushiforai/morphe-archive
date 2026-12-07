package io.github.bryceaspringfield.morphe.extension.youtube;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;

import java.lang.reflect.Method;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.PlayerType;

final class SwipeNotInterested {

    private static final String[] OVERFLOW = {"more options", "más opciones", "outras opções", "mais opções",
            "autres options", "weitere optionen", "ulteriori opzioni", "추가 옵션", "その他のオプション", "更多选项",
            "дополнительные параметры"};
    private static final String[] ROW = {"not interested", "no me interesa"};
    private static final int MAX_POLLS = 6;
    private static final long POLL_MS = 300;
    private static final long BUSY_LIMIT_MS = 10000;

    private static final java.util.Set<View> DECORS = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static boolean registered;
    private static long lastScan;
    private static volatile NavigationBar.NavigationButton tab;
    private static volatile boolean busy;
    private static volatile long busySince;
    private static Activity resumed;

    private static View trackedRv;
    private static View trackedCard;
    private static View trackedOverflow;
    private static float downX;
    private static float downY;
    private static int direction;
    private static boolean dragging;

    private SwipeNotInterested() {
    }

    static synchronized void register() {
        if (registered) return;
        registered = true;
        try {
            NavigationBar.addOnNavigationButtonChangedListener(t -> tab = t);
            ((Application) Utils.getContext().getApplicationContext()).registerActivityLifecycleCallbacks(new Callbacks());
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: swipe not interested not registered", t);
        }
    }

    private static boolean enabled() {
        return XSettings.SWIPE_NOT_INTERESTED.get()
                && (tab == null || NavigationBar.NavigationButton.HOME.equals(tab))
                && !PlayerType.getCurrent().isMaximizedOrFullscreen()
                && !NavigationBar.isSearchBarActive();
    }

    private static boolean busy() {
        return busy && SystemClock.uptimeMillis() - busySince < BUSY_LIMIT_MS;
    }

    private static int slop() {
        try {
            return ViewConfiguration.get(Utils.getContext()).getScaledTouchSlop();
        } catch (Throwable t) {
            return 16;
        }
    }

    private static String desc(View v) {
        CharSequence d = v.getContentDescription();
        return d == null ? "" : d.toString().toLowerCase(Locale.ROOT).trim();
    }

    private static boolean isOneOf(String d, String[] options) {
        for (String o : options) if (d.equals(o) || d.startsWith(o + ", ") || d.startsWith(o + ";")) return true;
        return false;
    }

    private static boolean isExact(String s, String[] names) {
        for (String n : names) if (s.equals(n)) return true;
        return false;
    }

    private static View findOverflow(View v) {
        if (!v.isShown()) return null;
        if (isOneOf(desc(v), OVERFLOW)) {
            View c = v;
            while (c != null && !c.isClickable()) c = c.getParent() instanceof View p ? p : null;
            if (c != null) return c;
        }
        if (v instanceof ViewGroup g && !v.getClass().getName().endsWith("RecyclerView")) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findOverflow(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    private static boolean isVerticalRv(View rv) {
        try {
            Object lm = rv.getClass().getMethod("getLayoutManager").invoke(rv);
            if (lm != null) {
                Object o = lm.getClass().getMethod("getOrientation").invoke(lm);
                if (o instanceof Integer i) return i == 1;
            }
        } catch (Throwable ignored) {
        }
        return rv.getHeight() >= rv.getWidth();
    }

    private static View childUnder(View rv, float x, float y) {
        if (!(rv instanceof ViewGroup g)) return null;
        for (int k = g.getChildCount() - 1; k >= 0; k--) {
            View c = g.getChildAt(k);
            if (c.getVisibility() != View.VISIBLE) continue;
            int[] rvAt = new int[2];
            int[] cAt = new int[2];
            rv.getLocationOnScreen(rvAt);
            c.getLocationOnScreen(cAt);
            float sx = rvAt[0] + x, sy = rvAt[1] + y;
            if (sx >= cAt[0] && sx <= cAt[0] + c.getWidth() && sy >= cAt[1] && sy <= cAt[1] + c.getHeight()) return c;
        }
        return null;
    }

    private static java.lang.ref.WeakReference<View> feedRef = new java.lang.ref.WeakReference<>(null);

    private static void attach(View rv) {
        if (feedRef.get() == rv) return;
        feedRef = new java.lang.ref.WeakReference<>(rv);
        Logger.printDebug(() -> "YouTube Extras: swipe watches the home feed list");
    }

    static void onWindowTouch(MotionEvent e) {
        View rv = feedRef.get();
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) Logger.printDebug(() -> "YouTube Extras: swipe touch, list " + (feedRef.get() != null) + ", switch " + XSettings.SWIPE_NOT_INTERESTED.get());
        if (rv == null || !XSettings.SWIPE_NOT_INTERESTED.get()) return;
        try {
            if (!rv.isAttachedToWindow() || !rv.isShown()) return;
            int[] at = new int[2];
            rv.getLocationOnScreen(at);
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                float x = e.getRawX() - at[0];
                float y = e.getRawY() - at[1];
                if (x < 0 || y < 0 || x > rv.getWidth() || y > rv.getHeight()) {
                    View fresh = findFeed(rv.getRootView());
                    if (fresh != null && fresh != rv) {
                        attach(fresh);
                        rv = fresh;
                        rv.getLocationOnScreen(at);
                        x = e.getRawX() - at[0];
                        y = e.getRawY() - at[1];
                    }
                }
                if (x < 0 || y < 0 || x > rv.getWidth() || y > rv.getHeight()) { View lv = rv; int lx = at[0], ly = at[1]; float rx = e.getRawX(), ry = e.getRawY(); Logger.printDebug(() -> "YouTube Extras: swipe outside the list " + lv.getClass().getName() + " at " + lx + "," + ly + " size " + lv.getWidth() + "x" + lv.getHeight() + " touch " + (int) rx + "," + (int) ry); return; }
                if (sidewaysUnder(rv, e.getRawX(), e.getRawY())) { Logger.printDebug(() -> "YouTube Extras: swipe on a sideways list"); return; }
            }
            MotionEvent local = MotionEvent.obtain(e);
            local.setLocation(e.getRawX() - at[0], e.getRawY() - at[1]);
            onTouch(rv, local);
            local.recycle();
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: swipe not interested touch failed", t);
        }
    }

    private static boolean sidewaysUnder(View v, float rawX, float rawY) {
        if (!v.isShown()) return false;
        int[] at = new int[2];
        v.getLocationOnScreen(at);
        if (rawX < at[0] || rawY < at[1] || rawX > at[0] + v.getWidth() || rawY > at[1] + v.getHeight()) return false;
        if (v.canScrollHorizontally(1) || v.canScrollHorizontally(-1)) return true;
        if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) if (sidewaysUnder(g.getChildAt(i), rawX, rawY)) return true;
        return false;
    }

    private static View findFeed(View v) {
        View[] best = {null};
        int[] area = {0};
        findFeeds(v, best, area);
        return best[0];
    }

    private static void findFeeds(View v, View[] best, int[] area) {
        if (!v.isShown()) return;
        if (v.getClass().getName().endsWith("RecyclerView") && isVerticalRv(v)) {
            int a = v.getWidth() * v.getHeight();
            if (a > area[0]) {
                area[0] = a;
                best[0] = v;
            }
            return;
        }
        if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) findFeeds(g.getChildAt(i), best, area);
    }

    private static void clearTracking() {
        trackedRv = null;
        trackedCard = null;
        trackedOverflow = null;
        dragging = false;
        direction = 0;
    }

    private static void abortDrag() {
        View card = trackedCard;
        clearTracking();
        if (card != null && card.isAttachedToWindow() && card.getTranslationX() != 0f)
            card.animate().translationX(0f).setDuration(100).start();
    }

    private static void onTouch(View rv, MotionEvent e) {
        try {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                abortDrag();
                if (!XSettings.SWIPE_NOT_INTERESTED.get() || !enabled() || busy() || !isVerticalRv(rv)) { Logger.printDebug(() -> "YouTube Extras: swipe gate enabled=" + enabled() + " busy=" + busy() + " vertical=" + isVerticalRv(rv) + " tab=" + tab); return; }
                downX = e.getX();
                downY = e.getY();
                View card = childUnder(rv, downX, downY);
                Logger.printDebug(() -> "YouTube Extras: swipe down at " + (int) downX + "," + (int) downY + " card " + (card == null ? "none" : card.getClass().getSimpleName()));
                if (card == null) return;
                View overflow = findOverflow(card);
                Logger.printDebug(() -> "YouTube Extras: swipe card menu " + (overflow != null));
                if (overflow == null) return;
                trackedRv = rv;
                trackedCard = card;
                trackedOverflow = overflow;
                return;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                if (trackedRv != rv || trackedCard == null || !trackedCard.isAttachedToWindow()) return;
                float dx = e.getX() - downX;
                float dy = e.getY() - downY;
                if (!dragging && Math.abs(dx) > slop() * 2 && Math.abs(dx) > 1.5f * Math.abs(dy)) {
                    dragging = true;
                    direction = dx < 0 ? -1 : 1;
                }
                if (dragging) trackedCard.setTranslationX(direction * Math.min(Math.abs(dx), trackedCard.getWidth() * 1.2f));
                return;
            }
            if (action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL) return;
            if (trackedRv != rv) return;
            View card = trackedCard;
            View overflow = trackedOverflow;
            int dir = direction;
            float dx = e.getX() - downX;
            boolean fired = dragging
                    && action == MotionEvent.ACTION_UP
                    && card.isAttachedToWindow()
                    && Math.abs(dx) >= 0.6f * card.getWidth()
                    && enabled()
                    && !busy();
            clearTracking();
            if (fired) fire(card, dir, overflow);
            else if (card.isAttachedToWindow() && card.getTranslationX() != 0f)
                card.animate().translationX(0f).setDuration(100).start();
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: swipe not interested touch failed", t);
        }
    }

    private static void fire(View card, int dir, View overflow) {
        busy = true;
        busySince = SystemClock.uptimeMillis();
        Logger.printDebug(() -> "YouTube Extras: swipe, sending Not interested for the card");
        if (!card.isAttachedToWindow()) {
            tap(overflow, false);
            pollRow(0, overflow);
            return;
        }
        card.animate()
                .translationX(dir * (card.getWidth() + 80f))
                .setDuration(150)
                .setInterpolator(new LinearInterpolator())
                .withEndAction(() -> card.animate().translationX(0f).setDuration(120)
                        .withEndAction(() -> {
                            tap(overflow, false);
                            pollRow(0, overflow);
                        })
                        .start())
                .start();
    }

    private static void pollRow(int attempt, View overflow) {
        Utils.runOnMainThreadDelayed(() -> {
            try {
                View row = null;
                for (View root : rootViews()) {
                    row = findNamed(root, ROW);
                    if (row != null) break;
                }
                if (row != null) {
                    Logger.printDebug(() -> "YouTube Extras: swipe, tapping the Not interested row");
                    tap(row, false);
                    busy = false;
                    return;
                }
                if (attempt >= MAX_POLLS) {
                    Logger.printDebug(() -> "YouTube Extras: swipe, the Not interested row never appeared");
                    busy = false;
                    return;
                }
                if (overflow != null && attempt < 2) tap(overflow, true);
                pollRow(attempt + 1, overflow);
            } catch (Throwable t) {
                Logger.printException(() -> "YouTube Extras: swipe not interested poll failed", t);
                busy = false;
            }
        }, POLL_MS);
    }

    private static void tap(View v, boolean click) {
        if (v == null || !v.isAttachedToWindow()) return;
        if (!click) {
            try {
                float x = v.getWidth() / 2f;
                float y = v.getHeight() / 2f;
                long down = SystemClock.uptimeMillis();
                MotionEvent downEvent = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x, y, 0);
                v.dispatchTouchEvent(downEvent);
                downEvent.recycle();
                MotionEvent up = MotionEvent.obtain(down, down + 80, MotionEvent.ACTION_UP, x, y, 0);
                v.dispatchTouchEvent(up);
                up.recycle();
                return;
            } catch (Throwable t) {
                Logger.printException(() -> "YouTube Extras: swipe not interested tap failed", t);
            }
        }
        v.performClick();
    }

    private static View[] rootViews() {
        try {
            Class<?> wmg = Class.forName("android.view.WindowManagerGlobal");
            Object g = wmg.getMethod("getInstance").invoke(null);
            String[] names = (String[]) wmg.getMethod("getViewRootNames").invoke(g);
            View[] out = new View[names.length];
            for (int i = 0; i < names.length; i++) out[i] = (View) wmg.getMethod("getRootView", String.class).invoke(g, names[i]);
            return out;
        } catch (Throwable t) {
            View decor = resumed == null ? null : resumed.getWindow().getDecorView();
            return decor == null ? new View[0] : new View[]{decor};
        }
    }

    private static View findNamed(View v, String[] names) {
        if (v == null || !v.isShown()) return null;
        String text = v instanceof android.widget.TextView tv && tv.getText() != null
                ? tv.getText().toString().toLowerCase(Locale.ROOT).trim()
                : "";
        if (isExact(desc(v), names) || isExact(text, names)) {
            View c = v;
            while (c != null && !c.isClickable()) c = c.getParent() instanceof View p ? p : null;
            if (c != null) return c;
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findNamed(g.getChildAt(i), names);
                if (r != null) return r;
            }
        }
        return null;
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity a) {
            resumed = a;
            try {
                View decor = a.getWindow().getDecorView();
                if (!DECORS.add(decor)) return;
                decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                    if (!XSettings.SWIPE_NOT_INTERESTED.get()) return;
                    long now = SystemClock.uptimeMillis();
                    if (now - lastScan < 300) return;
                    lastScan = now;
                    try {
                        View feed = findFeed(decor);
                        if (feed != null) attach(feed);
                    } catch (Throwable t) {
                        Logger.printException(() -> "YouTube Extras: swipe not interested scan failed", t);
                    }
                });
            } catch (Throwable t) {
                Logger.printException(() -> "YouTube Extras: swipe not interested hook failed", t);
            }
        }

        @Override public void onActivityCreated(Activity a, Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityPaused(Activity a) { if (a == resumed) resumed = null; }
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        @Override public void onActivityDestroyed(Activity a) {}
    }
}
