package app.morphed.extension.twitch.ui;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.lang.reflect.Proxy;
import java.util.Set;

import app.morphed.extension.twitch.App;
import app.morphed.extension.twitch.patches.DebugLog;
import app.morphed.extension.twitch.settings.PatchSettings;

/**
 * The Interface and Behaviour pages' work on the views of Twitch's React Native screens (InterfacePrelude leaves
 * elements out before layout): Home's Following tab picked at each start of React Native's screens, and a check that
 * what's left out is gone; found by their test ids on layout passes of a screen.
 */
public final class InterfaceTweaks {
    static final String FOLLOWING_TAB = "feed-tabs-following";
    static final String TABS = "feed-tabs-bar";
    /** A stream's screen: when one shows, Home is under it and takes no tap. */
    static final String STREAM_PREFIX = "theatre-";
    /** Home's own elements (feed-...); the others are a stream's. */
    static final String HOME_PREFIX = "feed-";
    /** How long after a start Home's Following tab is picked: a later visit to Home is the viewer's own. */
    static final long FOLLOW_WINDOW_MS = 15_000;
    /** How often what's left out is looked for on a screen. */
    static final long CHECK_GAP_MS = 5_000;

    private static volatile long followFrom = -1;
    /** When Home's window was first in front since the start (-1: not yet): the window counts from there. */
    private static volatile long followShownAt = -1;
    /** The longest after a start the tap waits for Home's window to come to the front (Settings over it, say). */
    static final long FOLLOW_MAX_MS = 60_000;
    private static volatile boolean fingerDown;
    private static volatile long touchedAt;
    /** A finger "down" without a touch for this long has gone (its lift went elsewhere, to a lock's shield say). */
    static final long FINGER_MS = 3_000;
    static final String STILL_SHOWN = "Twitch still shows ";
    /** Whether what still showed was on a stream's screen (else Home's): only that screen, shown without it, clears it. */
    private static volatile boolean stillOnStream;
    private static int testIdKey = -1;
    private static long lastCheck;

    private InterfaceTweaks() {
    }

    /** React Native's screens start (the app's start, or their restart after a change): Following is picked again. */
    static void newStart() {
        followShownAt = -1;
        followFrom = SystemClock.uptimeMillis();
    }

    /**
     * Whether the tap's time is over: FOLLOW_WINDOW_MS after the window was first in front (a later visit to Home is
     * the viewer's own), or FOLLOW_MAX_MS after the start if it never was.
     */
    static boolean followOver(long now, long from, long shownAt) {
        return now - from > FOLLOW_MAX_MS || (shownAt >= 0 && now - shownAt > FOLLOW_WINDOW_MS);
    }

    /** A layout pass of a screen's window. */
    public static void apply(Activity activity, View root) {
        dumpNow(activity, root);
        if (!InterfacePrelude.patched()) return;
        FullScreenStart.safely(() -> FullScreenStart.look(activity, root));
        long now = SystemClock.uptimeMillis();
        boolean follow = followFrom >= 0 && PatchSettings.get(PatchSettings.OPEN_FOLLOWING);
        if (follow) {
            boolean front = activity.hasWindowFocus();
            if (followOver(now, followFrom, followShownAt)) {
                followFrom = -1; // (not shown in time: the app opened elsewhere, a stream say; nothing to pick)
                follow = false;
            } else if (!front) {
                follow = false; // (Settings or another window over it: the tap waits)
            }
        }
        Set<String> leftOut = InterfacePrelude.leftOutNow();
        boolean check = !leftOut.isEmpty() && now - lastCheck >= CHECK_GAP_MS;
        if (!follow && !check) return;
        if (testId(activity, root) == null && testIdKey == 0) {
            InterfacePrelude.report("Twitch's screens have no test ids in this version");
            return;
        }
        if (check) lastCheck = now;
        Found found = new Found(check ? leftOut : java.util.Collections.<String>emptySet());
        find(activity, root, found);
        // (Home itself in front: the window counts from here; Settings' own focus doesn't count)
        if (follow && (found.tab != null || found.tabs) && followShownAt < 0) followShownAt = now;
        if (found.stillShown != null) {
            stillOnStream = !found.stillShown.startsWith(HOME_PREFIX); // (the element's own screen, not what's around)
            InterfacePrelude.report(STILL_SHOWN + found.stillShown + ": its hiding didn't take");
        } else if (check && clears(found, stillOnStream)) {
            InterfacePrelude.cleared(STILL_SHOWN);
        }
        if (follow) {
            watchFinger(activity); // (Open on Following turned on after the window was first seen)
            pickFollowing(activity, found);
        }
    }

    /** What a walk of a screen found. */
    static final class Found {
        final Set<String> leftOut;
        View tab;
        boolean tabs, stream;
        /** The stream screens' views shown: one over the tab keeps it from the tap (a mini player beside it doesn't). */
        final java.util.List<View> streams = new java.util.ArrayList<>();
        String stillShown;

        Found(Set<String> leftOut) {
            this.leftOut = leftOut;
        }

        /** A view's test id seen (shown: on screen, with a size). */
        void saw(String id, View view, boolean shown) {
            if (!shown) return;
            if (id.equals(FOLLOWING_TAB)) tab = view;
            else if (id.equals(TABS)) tabs = true;
            else if (id.startsWith(STREAM_PREFIX)) {
                stream = true;
                if (view != null) streams.add(view);
            }
            if (stillShown == null && leftOut.contains(id)) stillShown = id;
        }
    }

    private static void find(Context context, View view, Found found) {
        String id = testId(context, view);
        if (id != null) found.saw(id, view, view.isShown() && view.getWidth() > 0 && view.getHeight() > 0);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) find(context, group.getChildAt(i), found);
    }

    /**
     * Home's Following tab, picked once a start: a tap on it, as React Native takes taps (its tabs take no clicks);
     * only on Home itself (no stream's screen over it) and not while a finger is on the screen.
     */
    private static void pickFollowing(Activity activity, Found found) {
        if (found.tab == null) {
            if (found.tabs) {
                followFrom = -1;
                Behaviour.failed(PatchSettings.OPEN_FOLLOWING, "Home's Following tab wasn't found");
            }
            return;
        }
        if (covered(found) || fingerOn(SystemClock.uptimeMillis())) return; // (on a later pass, within the window)
        followFrom = -1;
        Behaviour.worked(PatchSettings.OPEN_FOLLOWING);
        View tab = found.tab;
        if (tab.isSelected()) return;
        int[] at = new int[2];
        tab.getLocationInWindow(at);
        float x = at[0] + tab.getWidth() / 2f, y = at[1] + tab.getHeight() / 2f;
        View window = tab.getRootView();
        long down = SystemClock.uptimeMillis();
        MotionEvent press = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent release = MotionEvent.obtain(down, down + 50, MotionEvent.ACTION_UP, x, y, 0);
        try {
            if (window.dispatchTouchEvent(press) & window.dispatchTouchEvent(release)) {
                DebugLog.log("Behaviour: opened on Following");
            } else {
                Behaviour.failed(PatchSettings.OPEN_FOLLOWING, "Home didn't take the tap on its Following tab");
            }
        } finally {
            press.recycle();
            release.recycle();
        }
    }

    /** Whether a stream's screen lies over the middle of Home's Following tab. */
    private static boolean covered(Found found) {
        int[] at = new int[2];
        found.tab.getLocationInWindow(at); // (the window's own coordinates, as getGlobalVisibleRect's)
        int x = at[0] + found.tab.getWidth() / 2, y = at[1] + found.tab.getHeight() / 2;
        android.graphics.Rect area = new android.graphics.Rect();
        for (View stream : found.streams) {
            if (stream.getGlobalVisibleRect(area) && area.contains(x, y)) return true;
        }
        return false;
    }

    /** Whether a walk saw the screen where something still showed, now without it. */
    static boolean clears(Found found, boolean onStream) {
        return found.stillShown == null && (onStream ? found.stream : found.tabs);
    }

    static boolean fingerOn(long now) {
        return fingerDown && now - touchedAt < FINGER_MS;
    }

    /** Follows whether a finger is on an activity's window, from its first pass (touches pass through, untouched). */
    static void watchFinger(Activity activity) {
        Window window = activity.getWindow();
        View decor = window.getDecorView();
        if (decor.getTag(FINGER_KEY) != null) return;
        decor.setTag(FINGER_KEY, Boolean.TRUE);
        Window.Callback original = window.getCallback();
        if (original == null) return;
        window.setCallback((Window.Callback) Proxy.newProxyInstance(Window.Callback.class.getClassLoader(),
                new Class<?>[]{Window.Callback.class}, (proxy, method, args) -> {
                    if ("dispatchTouchEvent".equals(method.getName()) && args != null && args[0] instanceof MotionEvent) {
                        int action = ((MotionEvent) args[0]).getActionMasked();
                        touchedAt = SystemClock.uptimeMillis();
                        // (any other event, a move say, means a finger is on: one down before the watch counts too)
                        fingerDown = action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL;
                    }
                    try {
                        return method.invoke(original, args);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw e.getCause();
                    }
                }));
    }

    /** A key for our tag on a window's root view (an id-like constant outside the app's own ids). */
    private static final int FINGER_KEY = 0x7e000110;

    /** The test id React Native gives a view (a tag), or null: how Twitch's React Native screens are found. */
    static String testId(Context context, View view) {
        if (testIdKey == -1) {
            testIdKey = context.getResources().getIdentifier("react_test_id", "id", context.getPackageName());
            if (testIdKey == 0) DebugLog.log("Interface: Twitch has no react_test_id in this version");
        }
        Object tag = testIdKey == 0 ? null : view.getTag(testIdKey);
        return tag instanceof String ? (String) tag : null;
    }

    private static final long DUMP_GAP_MS = 10_000;
    private static final int DUMP_MAX_LINES = 600;
    private static long lastDump;

    /**
     * Debug mode: the screen's React Native test ids, as a tree (at most every DUMP_GAP_MS), to the log: what the
     * Interface changes look for, and what to look for when a Twitch update renames it.
     */
    private static void dumpNow(Activity activity, View root) {
        long now = SystemClock.uptimeMillis();
        if (now - lastDump < DUMP_GAP_MS || !DebugMode.isOn(activity)) return;
        lastDump = now;
        StringBuilder out = new StringBuilder("Interface: test ids on " + activity.getClass().getSimpleName() + "\n");
        dump(activity, root, 0, out, new int[]{0});
        for (String line : out.toString().split("\n")) android.util.Log.d(App.TAG, line);
    }

    private static void dump(Context context, View view, int depth, StringBuilder out, int[] lines) {
        if (lines[0] >= DUMP_MAX_LINES) return;
        String id = testId(context, view);
        int next = depth;
        if (id != null) {
            int[] at = new int[2];
            view.getLocationOnScreen(at);
            out.append(dumpLine(id, depth, at[0], at[1], view.getWidth(), view.getHeight(),
                    view.getVisibility() == View.VISIBLE)).append('\n');
            lines[0]++;
            next = depth + 1;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        String previous = null;
        int repeats = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            String childId = testId(context, child);
            // (a list's rows, chat lines say, alike after the first three: left out, not each dumped)
            if (childId != null && childId.equals(previous)) {
                if (++repeats >= 3) continue;
            } else {
                repeats = 0;
            }
            previous = childId;
            dump(context, child, next, out, lines);
        }
    }

    static String dumpLine(String id, int depth, int x, int y, int width, int height, boolean visible) {
        StringBuilder line = new StringBuilder();
        for (int i = Math.min(depth, 40); i > 0; i--) line.append("  ");
        return line.append(id).append(' ').append(x).append(',').append(y).append(' ').append(width).append('x')
                .append(height).append(visible ? "" : " hidden").toString();
    }
}
