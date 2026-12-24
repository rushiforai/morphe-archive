package fr.josselinonduty.snapchat.tools;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Disable confirmation dialogs: watches all app windows for Snapchat's AlertDialog style confirm
 * sheets (dialog_content / alert_dialog_title ids) and presses their positive action button.
 */
public final class DialogAutoConfirm {
    private static final String TAG = "SnapTweaksDialogAuto";
    private static final int DIALOG_CONTENT_ID = 0x7f0b0957;
    private static final int ALERT_TITLE_ID = 0x7f0b01ed;
    private static final Set<String> POSITIVE = new HashSet<>(Arrays.asList(
            "ok", "yes", "confirm", "continue", "erase", "remove", "block", "ignore", "hide",
            "clear", "delete", "leave", "unfriend", "turn off", "disable", "allow", "got it",
            "done", "log out", "logout", "reset", "replace", "accept", "update"));
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Runnable> tickers = new WeakHashMap<>();
    private static final Map<View, Long> lastClick = new WeakHashMap<>();
    private static Object wmg;
    private static java.lang.reflect.Field fViews;
    private static boolean reflTried;
    private static int resolvedContent, resolvedTitle;
    private static boolean idsResolved;

    private DialogAutoConfirm() {}

    public static void attach(final Activity activity) {
        if (activity == null) return;
        if (activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) return;
        synchronized (tickers) {
            if (tickers.containsKey(activity)) return;
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            final Runnable tick = new Runnable() {
                @Override
                public void run() {
                    Activity a = ref.get();
                    if (a == null || a.isFinishing() || a.isDestroyed()) return;
                    try {
                        if (Prefs.getBool(Prefs.DISABLE_CONFIRM_DIALOGS, false)) {
                            resolveIds(a);
                            scan();
                        }
                    } catch (Throwable ignored) {
                    }
                    main.postDelayed(this, 650L);
                }
            };
            tickers.put(activity, tick);
            main.postDelayed(tick, 700L);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        Runnable r;
        synchronized (tickers) {
            r = tickers.remove(activity);
        }
        if (r != null) main.removeCallbacks(r);
    }

    private static void resolveIds(Activity a) {
        if (idsResolved) return;
        idsResolved = true;
        try {
            int c = a.getResources().getIdentifier("id_0x7f0b0957", "id", a.getPackageName());
            int t = a.getResources().getIdentifier("id_0x7f0b01ed", "id", a.getPackageName());
            if (c != 0) resolvedContent = c; else resolvedContent = DIALOG_CONTENT_ID;
            if (t != 0) resolvedTitle = t; else resolvedTitle = ALERT_TITLE_ID;
        } catch (Throwable ignored) {
        }
    }

    private static void initRefl() {
        if (reflTried) return;
        reflTried = true;
        try {
            Class<?> cls = Class.forName("android.view.WindowManagerGlobal");
            wmg = cls.getMethod("getInstance").invoke(null);
            fViews = cls.getDeclaredField("mViews");
            fViews.setAccessible(true);
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private static void scan() {
        initRefl();
        if (wmg == null || fViews == null) return;
        List<View> roots;
        try {
            Object v = fViews.get(wmg);
            if (!(v instanceof List)) return;
            roots = new ArrayList<>((List<View>) v);
        } catch (Throwable ignored) {
            return;
        }
        for (View root : roots) {
            if (!(root instanceof ViewGroup)) continue;
            int content = resolvedContent == 0 ? DIALOG_CONTENT_ID : resolvedContent;
            int title = resolvedTitle == 0 ? ALERT_TITLE_ID : resolvedTitle;
            if (root.findViewById(content) == null && root.findViewById(title) == null) continue;
            Long prev = lastClick.get(root);
            long now = System.currentTimeMillis();
            if (prev != null && now - prev < 1200L) continue;
            View positive = findPositive(root, 0);
            if (positive == null) continue;
            try {
                lastClick.put(root, now);
                if (positive.isEnabled()) positive.performClick();
                android.util.Log.i(TAG, "auto-confirmed dialog button=" + labelOf(positive));
            } catch (Throwable ignored) {
            }
        }
    }

    private static String labelOf(View v) {
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) return cs.toString();
        }
        CharSequence cd = v.getContentDescription();
        return cd == null ? "" : cd.toString();
    }

    private static View findPositive(View v, int depth) {
        if (v == null || depth > 14) return null;
        View best = null;
        if (v instanceof TextView && v.isShown() && v.isClickable()) {
            String label = labelOf(v).trim().toLowerCase(Locale.ROOT);
            if (POSITIVE.contains(label)) return v;
        }
        if (v.getId() == android.R.id.button1 && v.isShown()) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 80);
            for (int i = 0; i < n; i++) {
                View hit = findPositive(g.getChildAt(i), depth + 1);
                if (hit != null) {
                    if (v instanceof TextView) continue;
                    best = hit;
                    break;
                }
            }
        }
        return best;
    }
}
