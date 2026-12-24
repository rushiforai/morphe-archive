package fr.josselinonduty.snapchat.ui;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.tools.EmojiImages;

/**
 * Applies EmojiImages ImageSpans to every plain TextView in the resumed Snapchat activity (chat
 * list rows, status lines, profile text, ValdiTextView backing TextViews, ...). Tickers run per
 * activity every ~500 ms, remember the original CharSequence per TextView and restore it when the
 * feature is turned off, or when a recycled row is rebound with fresh text.
 */
public final class EmojiImageInjector {
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, State> STATES = new WeakHashMap<>();

    private static final class State {
        final WeakHashMap<TextView, CharSequence> original = new WeakHashMap<>();
        final WeakHashMap<TextView, CharSequence> applied = new WeakHashMap<>();
    }

    private EmojiImageInjector() {}

    public static void attach(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) return;
        synchronized (STATES) {
            if (STATES.containsKey(activity)) return;
            final State state = new State();
            STATES.put(activity, state);
            final Runnable tick = new Runnable() {
                @Override
                public void run() {
                    try {
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            synchronized (STATES) {
                                STATES.remove(activity);
                            }
                            return;
                        }
                        scan(activity, state);
                    } catch (Throwable ignored) {
                    }
                    main.postDelayed(this, 500L);
                }
            };
            main.postDelayed(tick, 600L);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        synchronized (STATES) {
            STATES.remove(activity);
        }
    }

    private static void scan(Activity activity, State state) {
        Window w = activity.getWindow();
        if (w == null) return;
        boolean on = Prefs.getBool(Prefs.CUSTOM_EMOJI_IMAGES_ON, false);
        if (!on && state.applied.isEmpty()) {
            state.original.clear();
            return;
        }
        View decor = w.getDecorView();
        if (decor != null) walk(decor, state, on, 0);
    }

    private static void walk(View v, State state, boolean on, int depth) {
        if (v == null || depth > 42) return;
        if (v instanceof TextView) {
            if (!(v instanceof EditText)) {
                try {
                    apply((TextView) v, state, on);
                } catch (Throwable ignored) {
                }
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 200);
            for (int i = 0; i < n; i++) {
                try {
                    walk(g.getChildAt(i), state, on, depth + 1);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void apply(TextView tv, State state, boolean on) {
        CharSequence cur = tv.getText();
        if (cur == null) return;
        if (on) {
            CharSequence last = state.applied.get(tv);
            if (last != null && (cur == last || cur.toString().equals(last.toString()))) return;
            CharSequence rendered = EmojiImages.render(cur, tv.getTextSize());
            if (rendered != cur) {
                state.original.put(tv, cur);
                state.applied.put(tv, rendered);
                tv.setText(rendered, TextView.BufferType.SPANNABLE);
            } else if (last != null) {
                state.applied.remove(tv);
                state.original.remove(tv);
            }
        } else {
            CharSequence last = state.applied.remove(tv);
            CharSequence orig = state.original.remove(tv);
            if (last != null && orig != null
                    && (cur == last || cur.toString().equals(last.toString()))) {
                tv.setText(orig);
            }
        }
    }
}
