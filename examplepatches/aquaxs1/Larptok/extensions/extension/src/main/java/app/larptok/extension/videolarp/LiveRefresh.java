package app.larptok.extension.videolarp;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Locale;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokLog;

/**
 * TikTok only re-reads a video's counts and caption when the video is bound again, which the
 * video on screen isn't after the editor closes. So when TikTok's screen comes back, the counts
 * the editor just changed are rewritten in the visible right-hand rail, and the caption view is
 * handed its layout again so the caption hook applies. The next real bind draws the same values.
 */
public final class LiveRefresh {
    /** Counts are only touched in the right part of the screen, where the rail is. */
    private static final float RAIL_START = 0.7f;

    private static volatile long[] from;
    private static volatile String[] to;
    private static volatile boolean caption;
    private static volatile boolean following;

    private LiveRefresh() {
    }

    /** After a save or reset: what the rail showed before and should show now, per kind. */
    public static void afterChange(Larp before, Larp after, long[] real) {
        long[] was = new long[Larp.KINDS];
        String[] now = new String[Larp.KINDS];
        for (int i = 0; i < Larp.KINDS; i++) {
            long r = real != null && i < real.length ? real[i] : -1;
            long old = before != null ? VideoLarp.shown(before, i, r) : r;
            long next = after != null ? VideoLarp.shown(after, i, r) : r;
            was[i] = -1;
            if (old >= 0 && next >= 0 && old != next) {
                was[i] = old;
                now[i] = tiktok(next);
            }
        }
        from = was;
        to = now;
        caption = true;
        follow();
    }

    private static synchronized void follow() {
        if (following) return;
        Context context = LarptokApp.context();
        if (!(context instanceof Application)) return;
        following = true;
        ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(final Activity activity) {
                if (from == null || activity.getClass().getName().startsWith("app.larptok.")) return;
                final View root = activity.getWindow().getDecorView();
                root.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        apply(root);
                    }
                }, 200);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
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

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void apply(View root) {
        long[] was = from;
        String[] now = to;
        boolean redrawCaption = caption;
        from = null;
        to = null;
        caption = false;
        if (was == null) return;
        try {
            java.util.List<TextView> rail = new java.util.ArrayList<TextView>();
            walk(root, rail, redrawCaption, root.getWidth());
            boolean[] used = new boolean[rail.size()];
            for (int kind = 0; kind < was.length; kind++) {
                if (was[kind] < 0) continue;
                int best = -1;
                double bestError = 0.06;
                for (int i = 0; i < rail.size(); i++) {
                    if (used[i]) continue;
                    long shown;
                    try {
                        shown = Counts.parse(rail.get(i).getText().toString());
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    if (shown < 0) continue;
                    // TikTok rounds "1.1M" its own way, so a near match is the same count.
                    double error = Math.abs(shown - was[kind]) / (double) Math.max(1, was[kind]);
                    if (error < bestError) {
                        best = i;
                        bestError = error;
                    }
                }
                if (best >= 0) {
                    used[best] = true;
                    rail.get(best).setText(now[kind]);
                }
            }
        } catch (Throwable t) {
            LarptokLog.e("Could not refresh the visible video", t);
        }
    }

    /** Collects the visible text views in the right-hand rail, and redraws caption views on the way. */
    private static void walk(View view, java.util.List<TextView> rail, boolean redrawCaption, int width) {
        if (view.getVisibility() != View.VISIBLE) return;
        Rect rect = new Rect();
        boolean visible = view.getGlobalVisibleRect(rect);
        if (view instanceof TextView) {
            if (visible && rect.left > width * RAIL_START) rail.add((TextView) view);
        } else if (redrawCaption && visible) {
            redrawCaption(view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), rail, redrawCaption, width);
        }
    }

    /** The caption view: hand it its own layout again, which now passes the caption hook. */
    private static void redrawCaption(View view) {
        try {
            view.getClass().getMethod("getTextLayout");
        } catch (NoSuchMethodException e) {
            return;
        }
        CaptionLayout.redraw(view);
    }

    /** A count the way TikTok's rail prints it: 3,604 / 22.2K / 1.5M. */
    static String tiktok(long count) {
        if (count < 10000) return String.format(Locale.US, "%,d", count);
        return Counts.format(count);
    }
}
