package twitchster.extension.twitch;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * A text report of what the patches did and what is on screen, copied to the clipboard from
 * the settings screen. For finding out why a patch has no effect on a device.
 */
final class Diagnostics {
    static final AtomicInteger tabLists = new AtomicInteger();
    static final AtomicInteger openings = new AtomicInteger();
    static final AtomicInteger liveSpans = new AtomicInteger();
    static final AtomicInteger largeCards = new AtomicInteger();
    static final AtomicInteger sidebarAnswers = new AtomicInteger();
    static final AtomicInteger adDeclines = new AtomicInteger();
    static volatile String lastTabs = "-";
    static volatile String lastOpening = "-";
    static volatile int lastSpan = -1;

    private static final int MAX_LINES = 260;
    private static final StringBuilder ERRORS = new StringBuilder();

    /** A feature that stopped after an error, for the report. */
    static synchronized void error(String feature, Throwable error) {
        android.util.Log.w(Tweaks.TAG, feature + " failed", error);
        if (ERRORS.length() > 3000) return;
        ERRORS.append(feature).append(": ").append(error);
        StackTraceElement[] trace = error.getStackTrace();
        for (int i = 0; i < Math.min(trace.length, 6); i++) ERRORS.append("\n    at ").append(trace[i]);
        ERRORS.append('\n');
    }

    private static synchronized String errors() {
        return ERRORS.length() == 0 ? "none\n" : "\n" + ERRORS;
    }
    private static final String CRASH_FILE = "twitchster_last_crash.txt";

    /**
     * Keeps the last crash of the app for the report: the error and where it happened are
     * written to a file in the app's own storage, then the crash goes on as it would have.
     */
    static void recordCrashes(Context context) {
        try {
            java.io.File file = new java.io.File(context.getFilesDir(), CRASH_FILE);
            Thread.UncaughtExceptionHandler next = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
                try {
                    java.io.StringWriter text = new java.io.StringWriter();
                    text.write(new java.util.Date() + " thread " + thread.getName() + "\n");
                    error.printStackTrace(new java.io.PrintWriter(text));
                    String trace = text.toString();
                    if (trace.length() > 6000) trace = trace.substring(0, 6000);
                    try (java.io.FileWriter out = new java.io.FileWriter(file)) {
                        out.write(trace);
                    }
                } catch (Throwable ignored) {
                }
                if (next != null) next.uncaughtException(thread, error);
            });
        } catch (Throwable ignored) {
        }
    }

    private static String lastCrash(Context context) {
        try {
            java.io.File file = new java.io.File(context.getFilesDir(), CRASH_FILE);
            if (!file.exists()) return "none recorded";
            byte[] bytes = new byte[(int) Math.min(file.length(), 6000)];
            try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
                int read = in.read(bytes);
                return new String(bytes, 0, Math.max(read, 0), java.nio.charset.StandardCharsets.UTF_8);
            }
        } catch (Throwable t) {
            return "unreadable: " + t;
        }
    }

    private Diagnostics() {
    }

    static void copy(Activity activity) {
        try {
            String report = report(activity);
            ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Twitchster report", report));
            Toast.makeText(activity, "Twitchster report copied", Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Toast.makeText(activity, "Twitchster report failed: " + t, Toast.LENGTH_LONG).show();
        }
    }

    private static String report(Activity activity) {
        StringBuilder out = new StringBuilder("Twitchster report\n");
        Configuration config = activity.getResources().getConfiguration();
        out.append("activity ").append(activity.getClass().getName()).append('\n');
        out.append("screen ").append(config.screenWidthDp).append('x').append(config.screenHeightDp)
                .append("dp orientation ").append(config.orientation).append('\n');
        out.append("on: sideBars=").append(Tweaks.blackSideBars).append(" popup=").append(Tweaks.hideChatModePopup)
                .append(" homeLandscape=").append(Tweaks.homeLandscape).append(" cutout=").append(Tweaks.drawUnderCutout)
                .append(" warnings=").append(Tweaks.hideContentWarnings).append(" topSwipe=").append(Tweaks.topSwipeGuard)
                .append(" classic=").append(Tweaks.classicHome).append(" liveTab=").append(Tweaks.removeLiveTab)
                .append(" sidebar=").append(Tweaks.hideSidebar).append(" cards=").append(Tweaks.largeCards)
                .append(" columns=").append(Tweaks.liveColumns).append('/').append(Settings.columns())
                .append(" compact=").append(Tweaks.compactHome).append(" declineAds=").append(Tweaks.declineAds).append(" exo=").append(Tweaks.exoBackend).append(" anonymous=").append(Tweaks.anonymousStream).append(" purpleHome=").append(Tweaks.purpleHome).append(" swipes=").append(Tweaks.playerSwipes).append('\n');
        out.append("calls: tabLists=").append(tabLists).append(" (").append(lastTabs).append(") openings=")
                .append(openings).append(" (").append(lastOpening).append(") liveSpans=").append(liveSpans)
                .append(" (last ").append(lastSpan).append(") largeCards=").append(largeCards)
                .append(" sidebarAnswers=").append(sidebarAnswers).append(" adDeclines=").append(adDeclines).append(" anonymousTokens=").append(Ads.swaps).append(" (").append(Ads.lastSwap).append(")").append('\n');
        if (Tweaks.purpleHome) {
            out.append("purple columns: ").append(PurpleHome.lastAnswer).append('\n');
            out.append("following list: filled ").append(PurpleHome.binds).append(" times, asked for more ")
                    .append(PurpleHome.moreRequests).append(" times, last filled ")
                    .append(PurpleHome.lastBindAt == 0 ? "never" : ((android.os.SystemClock.uptimeMillis() - PurpleHome.lastBindAt) / 1000) + " s ago")
                    .append('\n');
            out.append("while touching: ").append(DragWatch.describe()).append('\n');
            out.append("added cards: placed exactly ").append(PurpleHome.exactInserts)
                    .append(" times, whole list redrawn ").append(PurpleHome.fullRedraws).append(" times\n");
            View grid = activity.findViewById(Tweaks.id(activity, "live_channels_gridview"));
            if (grid != null) {
                try {
                    Object manager = grid.getClass().getMethod("getLayoutManager").invoke(grid);
                    Object spans = manager != null ? manager.getClass().getMethod("getSpanCount").invoke(manager) : null;
                    out.append("purple grid spans: ").append(spans).append(" padding ").append(grid.getPaddingLeft())
                            .append('/').append(grid.getPaddingRight());
                    int[] at = new int[2];
                    grid.getLocationOnScreen(at);
                    out.append(" on screen at ").append(at[0]).append(',').append(at[1]);
                    for (android.view.ViewParent p = grid.getParent(); p instanceof View; p = p.getParent()) {
                        View v = (View) p;
                        if (v.getPaddingLeft() != 0 || v.getPaddingRight() != 0) {
                            out.append(" | ").append(v.getId() != 0 ? v.getResources().getResourceEntryName(v.getId()) : v.getClass().getSimpleName())
                                    .append(" pad ").append(v.getPaddingLeft()).append('/').append(v.getPaddingRight());
                        }
                    }
                    out.append('\n');
                } catch (Throwable ignored) {
                }
            }
        }
        out.append("immersive: ").append(Cutout.state).append('\n');
        View decorView = activity.getWindow().getDecorView();
        if (decorView instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) decorView;
            out.append("window parts:");
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                String name = child.getId() != View.NO_ID ? child.getResources().getResourceEntryName(child.getId()) : child.getClass().getSimpleName();
                out.append(" | ").append(name).append(' ').append(child.getLeft()).append(',').append(child.getTop())
                        .append(' ').append(child.getWidth()).append('x').append(child.getHeight())
                        .append(" vis=").append(child.getVisibility()).append(" alpha=").append(child.getAlpha());
            }
            out.append(" | decor pad ").append(decorView.getPaddingLeft()).append('/').append(decorView.getPaddingRight()).append('\n');
        }
        out.append("last stream request: ").append(Ads.describeLastStream());
        out.append("feature errors: ").append(errors());
        out.append("last crash: ").append(lastCrash(activity)).append('\n');
        int[] lines = {0};
        dump(activity, activity.getWindow().getDecorView(), 0, out, lines, false);
        return out.toString();
    }

    /** Views that have a name, lists, and anything from React Native or Compose; a list's first row in full. */
    private static void dump(Activity activity, View view, int depth, StringBuilder out, int[] lines, boolean all) {
        if (lines[0] >= MAX_LINES || view.getVisibility() != View.VISIBLE) return;
        String type = view.getClass().getName();
        String name = null;
        if (view.getId() > 0) {
            try {
                name = activity.getResources().getResourceEntryName(view.getId());
            } catch (Throwable ignored) {
            }
        }
        boolean list = type.contains("RecyclerView");
        boolean foreign = type.contains("react") || type.contains("React") || type.contains("compose");
        if (all || name != null || list || foreign) {
            lines[0]++;
            for (int i = 0; i < Math.min(depth, 30); i++) out.append(' ');
            out.append(type.substring(type.lastIndexOf('.') + 1));
            if (name != null) out.append(" #").append(name);
            out.append(' ').append(view.getWidth()).append('x').append(view.getHeight())
                    .append(" @").append(view.getLeft()).append(',').append(view.getTop());
            if (list) {
                try {
                    Object manager = view.getClass().getMethod("getLayoutManager").invoke(view);
                    out.append(" manager=").append(manager == null ? "none" : manager.getClass().getName());
                } catch (Throwable ignored) {
                }
                out.append(" children=").append(((ViewGroup) view).getChildCount());
            }
            out.append('\n');
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                // Of a list, the first row with everything in it and the places of the next few.
                if (list && i >= 6) break;
                dump(activity, group.getChildAt(i), depth + 1, out, lines, all && !list || list && i == 0);
            }
        }
    }
}
