package app.template.extension;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** Arbitration only on the flattened tablet-landscape details scroll, not other app screens. */
public final class DetailsTouch {
    private static final WeakHashMap<View, Gesture> gestures = new WeakHashMap<>();
    private static final int UNDECIDED = 0, HORIZONTAL = 1, VERTICAL = 2;
    private DetailsTouch() {}

    private static final class Gesture {
        float x, y;
        long downTime;
        int direction, slop;
        boolean active, logged;
    }

    /** Run before both native scroll callbacks. The original scroll implementation stays in charge. */
    public static void observe(View scroll, MotionEvent event) {
        try {
            if (!DetailsFrame.isFlat(scroll) || event == null) return;
            Gesture g = gestures.get(scroll);
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                if (g != null && g.active && g.downTime == event.getDownTime()) return;
                g = new Gesture();
                g.active = true;
                g.downTime = event.getDownTime();
                g.x = event.getRawX(); g.y = event.getRawY();
                g.slop = ViewConfiguration.get(scroll.getContext()).getScaledTouchSlop();
                gestures.put(scroll, g);
                // A horizontal RecyclerView in SETTLING state otherwise locks its parents
                // immediately on DOWN, before the vertical scroll can classify the gesture.
                stopTouchedFling(scroll, g.x, g.y);
            } else if (g != null && g.active) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    g.active = false;
                } else if (action == MotionEvent.ACTION_MOVE && g.direction == UNDECIDED) {
                    float dx = Math.abs(event.getRawX() - g.x);
                    float dy = Math.abs(event.getRawY() - g.y);
                    if (Math.max(dx, dy) > g.slop) g.direction = dx > dy ? HORIZONTAL : VERTICAL;
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Before NestedScrollView forwards a child's request to its ancestors. */
    public static boolean allowDisallow(View scroll, boolean requested) {
        if (!requested) return false;
        try {
            if (!DetailsFrame.isFlat(scroll)) return true;
            Gesture g = gestures.get(scroll);
            if (g == null || !g.active || g.direction == HORIZONTAL) return true;
            if (!g.logged) {
                g.logged = true;
                DebugLog.log(scroll.getContext(), "Details38: premature/vertical touch lock suppressed");
            }
            return false;
        } catch (Throwable ignored) { return requested; }
    }

    private static void stopTouchedFling(View v, float x, float y) throws Exception {
        if (!v.isShown()) return;
        if ("androidx.recyclerview.widget.RecyclerView".equals(v.getClass().getName())
                && isDetailsRow(v)) {
            int[] xy = new int[2];
            v.getLocationOnScreen(xy);
            if (x >= xy[0] && x < xy[0] + v.getWidth() && y >= xy[1] && y < xy[1] + v.getHeight()) {
                Method state = v.getClass().getMethod("getScrollState");
                if (((Number) state.invoke(v)).intValue() == 2) {
                    // APK RecyclerView.setScrollState(0) stops its ViewFlinger and SmoothScroller.
                    Method stop = v.getClass().getDeclaredMethod("setScrollState", int.class);
                    stop.setAccessible(true); // package-private in Cinemana 5.3.3
                    stop.invoke(v, 0);
                    DebugLog.log(v.getContext(), "Details38: interrupted settling row before touch");
                }
            }
            return; // don't traverse individual cards
        }
        // The pager has an internal RecyclerView: descend to find its actual episode row.
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) stopTouchedFling(group.getChildAt(i), x, y);
        }
    }

    private static boolean isDetailsRow(View v) {
        return named(v, "video_info_episodes_recycler") || named(v, "video_info_actors_recycler")
                || named(v, "videos_recycler"); // confined to the details scroll's descendants
    }

    private static boolean named(View v, String name) {
        int id = v.getResources().getIdentifier(name, "id", v.getContext().getPackageName());
        return id != 0 && v.getId() == id;
    }
}
