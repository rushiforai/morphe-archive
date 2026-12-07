package io.github.bryceaspringfield.morphe.extension.youtube;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.RadioButton;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

public final class AutoReason {

    private static final long WAIT_MS = 5000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<View, Runnable> WAITING = new WeakHashMap<>();
    private static final Set<View> ANSWERED = java.util.Collections.newSetFromMap(new WeakHashMap<>());

    private AutoReason() {
    }

    public static void onNotice(View root) {
        try {
            if (root == null) return;
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    arm(v);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    disarm(v);
                    ANSWERED.remove(v);
                }
            });
            if (root.isAttachedToWindow()) arm(root);
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: automatic reason, notice not watched", t);
        }
    }

    private static void arm(View root) {
        disarm(root);
        if (!XSettings.AUTO_REASON.get()) return;
        Runnable r = () -> fire(root);
        WAITING.put(root, r);
        MAIN.postDelayed(r, WAIT_MS);
    }

    private static void disarm(View root) {
        Runnable r = WAITING.remove(root);
        if (r != null) MAIN.removeCallbacks(r);
    }

    private static void fire(View root) {
        try {
            WAITING.remove(root);
            if (!XSettings.AUTO_REASON.get() || !root.isAttachedToWindow() || !root.isShown()) return;
            View why = byName(root, "dismissal_reasons_text");
            View notice = byName(root, "success_response_text");
            String key = notice == null || notice.getContentDescription() == null ? null : notice.getContentDescription().toString();
            if (why == null || !why.isShown() || !why.isEnabled()) {
                Logger.printDebug(() -> "YouTube Extras: automatic reason skipped, Tell us why is not shown");
                return;
            }
            if (!root.hasWindowFocus()) {
                Logger.printDebug(() -> "YouTube Extras: automatic reason skipped, another window is open");
                return;
            }
            if (!ANSWERED.add(root)) return;
            Logger.printDebug(() -> "YouTube Extras: automatic reason, tapping Tell us why after " + WAIT_MS + " ms (" + key + ")");
            why.performClick();
            MAIN.postDelayed(() -> pick(0), 600);
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: automatic reason failed", t);
        }
    }


    private static final String[] TELL_WHY = {"Tell us why", "Cuéntanos por qué", "Dinos por qué"};
    private static final String[] DONT_LIKE = {"I don't like the video", "I don’t like the video", "No me gusta el video", "No me gusta el vídeo"};
    private static final String[] SUBMIT_TEXT = {"Submit", "Enviar", "Send", "Done", "Listo"};
    private static final java.util.Set<View> DECORS = java.util.Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<String, Long> SEEN = new java.util.HashMap<>();
    private static final Set<String> TAPPED = new java.util.HashSet<>();
    private static boolean registered;
    private static long lastScan;

    static synchronized void register() {
        if (registered) return;
        registered = true;
        try {
            ((android.app.Application) app.morphe.extension.shared.Utils.getContext().getApplicationContext())
                    .registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
                        @Override
                        public void onActivityResumed(android.app.Activity a) {
                            try {
                                View decor = a.getWindow().getDecorView();
                                if (!DECORS.add(decor)) return;
                                decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> scan(decor));
                            } catch (Throwable t) {
                                Logger.printException(() -> "YouTube Extras: automatic reason, window not watched", t);
                            }
                        }

                        @Override public void onActivityCreated(android.app.Activity a, android.os.Bundle b) {}
                        @Override public void onActivityStarted(android.app.Activity a) {}
                        @Override public void onActivityPaused(android.app.Activity a) {}
                        @Override public void onActivityStopped(android.app.Activity a) {}
                        @Override public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) {}
                        @Override public void onActivityDestroyed(android.app.Activity a) {}
                    });
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: automatic reason not registered", t);
        }
    }

    private static List<android.graphics.Rect> findText(View root, String[] texts) {
        List<android.graphics.Rect> out = new ArrayList<>();
        for (String text : texts) {
            ArrayList<View> hosts = new ArrayList<>();
            root.findViewsWithText(hosts, text, View.FIND_VIEWS_WITH_TEXT | View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION | 0x4);
            for (View h : hosts) {
                if (!h.isShown()) continue;
                android.view.accessibility.AccessibilityNodeProvider provider = h.getAccessibilityNodeProvider();
                if (provider != null) {
                    List<android.view.accessibility.AccessibilityNodeInfo> infos =
                            provider.findAccessibilityNodeInfosByText(text, android.view.accessibility.AccessibilityNodeProvider.HOST_VIEW_ID);
                    if (infos != null) for (android.view.accessibility.AccessibilityNodeInfo info : infos) {
                        CharSequence t = info.getText() != null ? info.getText() : info.getContentDescription();
                        if (t == null || !t.toString().trim().equalsIgnoreCase(text)) continue;
                        android.graphics.Rect r = new android.graphics.Rect();
                        info.getBoundsInScreen(r);
                        if (!r.isEmpty()) out.add(r);
                    }
                } else {
                    int[] xy = new int[2];
                    h.getLocationOnScreen(xy);
                    android.graphics.Rect r = new android.graphics.Rect(xy[0], xy[1], xy[0] + h.getWidth(), xy[1] + h.getHeight());
                    if (!r.isEmpty()) out.add(r);
                }
            }
        }
        return out;
    }

    private static void tapAt(View root, android.graphics.Rect r) {
        int[] xy = new int[2];
        root.getLocationOnScreen(xy);
        float x = r.exactCenterX() - xy[0], y = r.exactCenterY() - xy[1];
        long t = android.os.SystemClock.uptimeMillis();
        android.view.MotionEvent down = android.view.MotionEvent.obtain(t, t, android.view.MotionEvent.ACTION_DOWN, x, y, 0);
        android.view.MotionEvent up = android.view.MotionEvent.obtain(t, t + 60, android.view.MotionEvent.ACTION_UP, x, y, 0);
        root.dispatchTouchEvent(down);
        root.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
    }

    private static void scan(View decor) {
        try {
            if (!XSettings.AUTO_REASON.get()) return;
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastScan < 700) return;
            lastScan = now;
            List<android.graphics.Rect> found = findText(decor, TELL_WHY);
            Set<String> present = new java.util.HashSet<>();
            for (android.graphics.Rect r : found) {
                String key = r.toShortString();
                present.add(key);
                Long first = SEEN.get(key);
                if (first == null) {
                    SEEN.put(key, now);
                    MAIN.postDelayed(() -> scan(decor), WAIT_MS + 200);
                } else if (now - first >= WAIT_MS && !TAPPED.contains(key) && decor.hasWindowFocus()) {
                    TAPPED.add(key);
                    Logger.printDebug(() -> "YouTube Extras: automatic reason, tapping Tell us why at " + key);
                    tapAt(decor, r);
                    MAIN.postDelayed(() -> pick(0), 800);
                }
            }
            SEEN.keySet().retainAll(present);
            TAPPED.retainAll(present);
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: automatic reason scan failed", t);
        }
    }

    private static boolean tapTextInWindows(String[] texts, String what) {
        for (View w : windows()) {
            List<android.graphics.Rect> found = findText(w, texts);
            if (!found.isEmpty()) {
                Logger.printDebug(() -> "YouTube Extras: automatic reason, tapping " + what);
                tapAt(w, found.get(0));
                return true;
            }
        }
        return false;
    }

    private static void pick(int attempt) {
        try {
            List<RadioButton> shown = new ArrayList<>();
            for (View w : windows()) collect(w, shown);
            if (shown.isEmpty()) {
                if (tapTextInWindows(DONT_LIKE, "I don't like the video")) {
                    MAIN.postDelayed(() -> submit(0), 500);
                    return;
                }
                if (attempt < 4) MAIN.postDelayed(() -> pick(attempt + 1), 500);
                else Logger.printDebug(() -> "YouTube Extras: automatic reason, no reasons list appeared");
                return;
            }
            RadioButton choice = null;
            for (RadioButton b : shown) {
                if (dontLike(label(b))) {
                    choice = b;
                    break;
                }
            }
            if (choice == null && shown.size() >= 2) choice = shown.get(1);
            if (choice == null) {
                Logger.printDebug(() -> "YouTube Extras: automatic reason, no matching reason among " + shown.size());
                return;
            }
            final CharSequence text = label(choice);
            Logger.printDebug(() -> "YouTube Extras: automatic reason sent: " + text + " (of " + shown.size() + " reasons)");
            choice.performClick();
            MAIN.postDelayed(() -> submit(0), 400);
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: automatic reason, pick failed", t);
        }
    }

    private static final String[] SUBMIT = {"submit", "enviar", "send", "done", "listo"};

    private static void submit(int attempt) {
        try {
            for (View w : windows()) {
                View b = findButton(w);
                if (b != null) {
                    Logger.printDebug(() -> "YouTube Extras: automatic reason, tapping Submit");
                    b.performClick();
                    return;
                }
            }
            if (tapTextInWindows(SUBMIT_TEXT, "Submit")) return;
            if (attempt < 4) MAIN.postDelayed(() -> submit(attempt + 1), 400);
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: automatic reason, submit failed", t);
        }
    }

    private static View findButton(View v) {
        if (v == null || !v.isShown()) return null;
        CharSequence d = v.getContentDescription();
        CharSequence x = v instanceof android.widget.TextView ? ((android.widget.TextView) v).getText() : null;
        for (CharSequence c : new CharSequence[]{d, x}) {
            if (c == null) continue;
            String t = c.toString().toLowerCase(Locale.ROOT).trim();
            for (String n : SUBMIT) {
                if (t.equals(n)) {
                    View p = v;
                    while (p != null && !p.isClickable()) p = p.getParent() instanceof View ? (View) p.getParent() : null;
                    if (p != null && p.isEnabled()) return p;
                }
            }
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findButton(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    static boolean dontLike(CharSequence reason) {
        if (reason == null) return false;
        String t = reason.toString().toLowerCase(Locale.ROOT);
        boolean watched = t.contains("watched") || t.contains("miré") || t.contains("vi el") || t.contains("visto");
        return !watched && (t.contains("like") || t.contains("gusta"));
    }

    private static CharSequence label(RadioButton b) {
        CharSequence d = b.getContentDescription();
        return d != null && d.length() > 0 ? d : b.getText();
    }

    private static View byName(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    @SuppressWarnings("unchecked")
    private static List<View> windows() {
        try {
            Class<?> g = Class.forName("android.view.WindowManagerGlobal");
            Object inst = g.getMethod("getInstance").invoke(null);
            Field f = g.getDeclaredField("mViews");
            f.setAccessible(true);
            return new ArrayList<>((List<View>) f.get(inst));
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: automatic reason, windows not read", t);
            return new ArrayList<>();
        }
    }

    private static void collect(View v, List<RadioButton> out) {
        if (v == null || !v.isShown()) return;
        if (v instanceof RadioButton) {
            out.add((RadioButton) v);
            return;
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), out);
        }
    }
}
