package fr.josselinonduty.snapchat.tools;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;

/** Hides Snapchat call / friend action button views when the runtime toggle is on. */
public final class CallButtonsHider {
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Runnable> tickers = new WeakHashMap<>();
    private static final Map<View, Boolean> hidden = new WeakHashMap<>();

    private CallButtonsHider() {}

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
                        pass(a);
                    } catch (Throwable ignored) {
                    }
                    main.postDelayed(this, 650L);
                }
            };
            tickers.put(activity, tick);
            main.postDelayed(tick, 500L);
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

    private static void pass(Activity activity) {
        boolean on = Prefs.getBool(Prefs.HIDE_CALL_BUTTONS, false);
        if (!on) {
            if (hidden.isEmpty()) return;
            List<View> restore = new ArrayList<>(hidden.keySet());
            hidden.clear();
            for (View v : restore) {
                try {
                    if (v != null) v.setVisibility(View.VISIBLE);
                } catch (Throwable ignored) {
                }
            }
            return;
        }
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null) return;
        scan(decor, 0);
    }

    private static void scan(View v, int depth) {
        if (v == null || depth > 40) return;
        String cls = v.getClass().getName();
        if (cls.equals("com.snap.talk.CallButtonsView")
                || cls.equals("com.snap.profile.shared.view.FriendActionButton")) {
            if (v.getVisibility() != View.GONE) {
                hidden.put(v, Boolean.TRUE);
                v.setVisibility(View.GONE);
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 120);
            for (int i = 0; i < n; i++) scan(g.getChildAt(i), depth + 1);
        }
    }
}
