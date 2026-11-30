package io.github.bryceaspringfield.morphe.extension.youtube;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

final class NavTapFix {

    private static final String[] BUTTONS = {"home", "inicio", "principal", "shorts", "subscriptions", "suscripciones", "you", "tú", "library", "biblioteca"};
    private static final java.util.Set<View> HOOKED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static final java.util.Set<View> DECORS = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static boolean registered;
    private static long lastScan;

    private NavTapFix() {
    }

    static synchronized void register() {
        if (registered) return;
        registered = true;
        try {
            ((Application) Utils.getContext().getApplicationContext()).registerActivityLifecycleCallbacks(new Callbacks());
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: nav tap fix not registered", t);
        }
    }

    private static String desc(View v) {
        CharSequence d = v.getContentDescription();
        return d == null ? "" : d.toString().toLowerCase(Locale.ROOT).trim();
    }

    private static boolean isButton(View v) {
        String d = desc(v);
        int colon = d.indexOf(':');
        if (colon > 0) d = d.substring(0, colon).trim();
        for (String b : BUTTONS) if (d.equals(b)) return true;
        return false;
    }

    private static void scan(View v, int bottomHalfFromY) {
        int[] xy = new int[2];
        v.getLocationOnScreen(xy);
        if (v.isClickable() && !HOOKED.contains(v) && xy[1] >= bottomHalfFromY && isButton(v)) {
            HOOKED.add(v);
        }
        if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) scan(g.getChildAt(i), bottomHalfFromY);
    }

    private static boolean downSelected;
    private static int touchSeq;
    private static java.lang.ref.WeakReference<View> downPage = new java.lang.ref.WeakReference<>(null);

    private static boolean onTouch(View v, MotionEvent e) {
        if (!XSettings.FIX_NAVIGATION_TAPS.get()) return false;
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downSelected = v.isSelected();
            touchSeq++;
            downPage = new java.lang.ref.WeakReference<>(page(v.getRootView()));
        } else if (e.getActionMasked() == MotionEvent.ACTION_UP && e.getEventTime() - e.getDownTime() < 400) {
            final View before = downPage.get();
            final int seq = touchSeq;
            check(v, before, seq, 400, true);
        }
        return false;
    }

    private static void check(View tapped, View before, int seq, long delay, boolean again) {
        final float x = touchX, y = touchY;
        Utils.runOnMainThreadDelayed(() -> {
            if (seq != touchSeq) return;
            View v = buttonAt(x, y);
            if (v == null) v = tapped;
            if (!v.isShown()) return;
            final View b = v;
            View now = page(v.getRootView());
            boolean samePage = before != null && now == before && before.isShown();
            boolean switched = before != null && now != null && now != before;
            if (switched && v.isSelected()) {
                if (again) check(b, before, seq, 800, false);
                return;
            }
            if (!v.isSelected() || (samePage && !downSelected)) {
                Logger.printDebug(() -> "YouTube Extras: bottom bar tap repeated for " + desc(b)
                        + (samePage ? " (same page shown)" : " (button not selected)") + " after " + delay + " ms");
                touchSeq++;
                b.performClick();
            } else if (again) {
                check(b, before, seq, 800, false);
            }
        }, delay);
    }

    private static View buttonAt(float x, float y) {
        int[] xy = new int[2];
        View found = null;
        for (View b : HOOKED.toArray(new View[0])) {
            if (b == null || !b.isShown() || !b.isAttachedToWindow()) continue;
            b.getLocationOnScreen(xy);
            if (x >= xy[0] && x < xy[0] + b.getWidth() && y >= xy[1] && y < xy[1] + b.getHeight()) {
                if (found == null || b.isSelected()) found = b;
            }
        }
        return found;
    }

    private static View touched;
    private static float touchX, touchY;

    static void onWindowTouch(MotionEvent e) {
        try {
            if (!XSettings.FIX_NAVIGATION_TAPS.get()) return;
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                touchX = e.getRawX();
                touchY = e.getRawY();
                touched = buttonAt(touchX, touchY);
            }
            View b = touched;
            if (b == null) return;
            if (e.getActionMasked() == MotionEvent.ACTION_UP && buttonAt(e.getRawX(), e.getRawY()) != b) return;
            onTouch(b, e);
            if (e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL) touched = null;
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: nav tap fix touch failed", t);
        }
    }

    private static void wrapCallback(Activity a) {
        android.view.Window w = a.getWindow();
        final android.view.Window.Callback inner = w.getCallback();
        if (inner == null || java.lang.reflect.Proxy.isProxyClass(inner.getClass())) return;
        Object proxy = java.lang.reflect.Proxy.newProxyInstance(android.view.Window.Callback.class.getClassLoader(),
                new Class<?>[]{android.view.Window.Callback.class}, (o, m, args) -> {
                    if ("dispatchTouchEvent".equals(m.getName()) && args != null && args[0] instanceof MotionEvent) {
                        onWindowTouch((MotionEvent) args[0]);
                        SwipeNotInterested.onWindowTouch((MotionEvent) args[0]);
                    }
                    try {
                        return m.invoke(inner, args);
                    } catch (java.lang.reflect.InvocationTargetException ite) {
                        throw ite.getCause();
                    }
                });
        w.setCallback((android.view.Window.Callback) proxy);
        Logger.printDebug(() -> "YouTube Extras: bottom bar touches watched through the window");
    }

    private static View page(View root) {
        View[] best = {null};
        int[] area = {0};
        findLists(root, best, area);
        return best[0];
    }

    private static void findLists(View v, View[] best, int[] area) {
        if (!v.isShown()) return;
        if (v.getClass().getName().endsWith("RecyclerView")) {
            int a = v.getWidth() * v.getHeight();
            if (a > area[0]) {
                area[0] = a;
                best[0] = v;
            }
            return;
        }
        if (v instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) findLists(g.getChildAt(i), best, area);
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity a) {
            try {
                wrapCallback(a);
                View decor = a.getWindow().getDecorView();
                if (!DECORS.add(decor)) return;
                decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                    if (!XSettings.FIX_NAVIGATION_TAPS.get()) return;
                    long now = android.os.SystemClock.uptimeMillis();
                    if (now - lastScan < 300) return;
                    lastScan = now;
                    scan(decor, decor.getHeight() * 3 / 4);
                });
            } catch (Throwable t) {
                Logger.printException(() -> "YouTube Extras: nav tap fix hook failed", t);
            }
        }

        @Override public void onActivityCreated(Activity a, Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityPaused(Activity a) {}
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        @Override public void onActivityDestroyed(Activity a) {}
    }
}
