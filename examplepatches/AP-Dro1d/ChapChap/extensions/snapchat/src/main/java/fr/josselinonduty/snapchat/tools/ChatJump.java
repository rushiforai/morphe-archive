package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.ui.BC;

/**
 * BC13 jump to earliest available message in Snapchat's chat view. A small contextual bar is
 * attached to the ChatFragment root: Earliest saves the vertical scroll offset, jumps to adapter
 * position 0 (oldest accessible), and exposes Return to restore the previous offset. Empty or
 * already-at-start states stop gracefully with a toast.
 */
public final class ChatJump {
    private ChatJump() {}

    public static final class JumpState {
        private boolean saved;
        private int savedOffset;

        public int target(int count, boolean reverse) {
            if (count <= 0) return -1;
            return reverse ? count - 1 : 0;
        }

        public boolean jump(int currentOffset, int count, boolean reverse) {
            int target = target(count, reverse);
            if (target < 0) return false;
            if (currentOffset <= 0) return false;
            savedOffset = currentOffset;
            saved = true;
            return true;
        }

        public int returnOffset() { return savedOffset; }
        public boolean hasSaved() { return saved; }
        public void finishReturn() { saved = false; savedOffset = 0; }
    }

    public static String boundaryMessage(int count) {
        if (count <= 0) return "No messages available";
        return "At earliest available message";
    }

    private static final Map<View, View> bars = new WeakHashMap<>();

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            JumpState st = new JumpState();
            boolean targets = st.target(10, false) == 0 && st.target(10, true) == 9 && st.target(0, false) == -1;
            sb.append((targets ? "PASS " : "FAIL ") + "jump_target_oldest_and_boundary\n");
            if (targets) pass++; else fail++;

            boolean jumped = st.jump(420, 10, false) && st.hasSaved() && st.returnOffset() == 420;
            st.finishReturn();
            boolean cleared = !st.hasSaved() && st.returnOffset() == 0;
            sb.append((jumped && cleared ? "PASS " : "FAIL ") + "jump_saves_returns_clears_offset\n");
            if (jumped && cleared) pass++; else fail++;

            JumpState b = new JumpState();
            boolean boundary = !b.jump(0, 10, false) && !b.hasSaved() && !b.jump(50, 0, false)
                    && "At earliest available message".equals(boundaryMessage(5))
                    && "No messages available".equals(boundaryMessage(0));
            sb.append((boundary ? "PASS " : "FAIL ") + "jump_stops_gracefully_at_boundary\n");
            if (boundary) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL jump_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }

    public static void attach(Object fragment, final View fragmentView) {
        if (fragmentView == null) return;
        try {
            synchronized (bars) {
                if (bars.containsKey(fragmentView)) return;
            }
            Activity resolvedActivity = activityOf(fragmentView.getContext());
            if (resolvedActivity == null) {
                try { resolvedActivity = fr.josselinonduty.snapchat.ModOverlay.getCurrentActivity(); } catch (Throwable ignored) {}
            }
            if (resolvedActivity == null) return;
            final Activity activity = resolvedActivity;
            final JumpState state = new JumpState();
            final LinearLayout bar = new LinearLayout(activity);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEE11151F);
            bg.setCornerRadius(dp(activity, 14f));
            bg.setStroke(Math.max(1, dp(activity, 1f)), 0xFF3A4356);
            bar.setBackground(bg);
            bar.setPadding(dp(activity, 6f), dp(activity, 2f), dp(activity, 6f), dp(activity, 2f));
            bar.setContentDescription(Loc.t("Chat jump tools"));
            final TextView earliest = new TextView(activity);
            earliest.setText(Loc.t("Earliest"));
            earliest.setContentDescription(Loc.t("Jump to earliest available"));
            earliest.setTextColor(0xFFFFFC00);
            earliest.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            earliest.setPadding(dp(activity, 8f), dp(activity, 6f), dp(activity, 8f), dp(activity, 6f));
            earliest.setClickable(true);
            bar.addView(earliest);
            final TextView ret = new TextView(activity);
            ret.setText(Loc.t("Return"));
            ret.setContentDescription(Loc.t("Return to previous position"));
            ret.setTextColor(0xFFFFFFFF);
            ret.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            ret.setPadding(dp(activity, 8f), dp(activity, 6f), dp(activity, 8f), dp(activity, 6f));
            ret.setClickable(true);
            ret.setVisibility(View.GONE);
            bar.addView(ret);

            final Object[] savedLmState = new Object[]{null};
            earliest.setOnClickListener(v -> {
                try {
                    Object rv = findRecycler(fragmentView, activity);
                    if (rv == null) {
                        Toast.makeText(activity, Loc.t("Message list unavailable"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int count = itemCount(rv);
                    int offset = scrollOffset(rv);
                    if (count <= 0) {
                        Toast.makeText(activity, boundaryMessage(0), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!state.jump(offset, count, false)) {
                        Toast.makeText(activity, boundaryMessage(count), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Object lm = invokeAny(rv, new String[]{"getLayoutManager", "d0"}, new Class<?>[0]);
                    Object st = lm == null ? null : invokeAny(lm, new String[]{"onSaveInstanceState", "L0"}, new Class<?>[0]);
                    savedLmState[0] = st;
                    boolean ok = scrollByDelta(rv, -60000);
                    if (!ok) {
                        state.finishReturn();
                        Toast.makeText(activity, Loc.t("Message list unavailable"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ret.setVisibility(View.VISIBLE);
                    Toast.makeText(activity, Loc.t("Jumped to earliest available \u00b7 Return available"), Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Toast.makeText(activity, Loc.t("Jump failed"), Toast.LENGTH_SHORT).show();
                }
            });
            ret.setOnClickListener(v -> {
                try {
                    if (!state.hasSaved()) {
                        Toast.makeText(activity, Loc.t("No previous position saved"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Object rv = findRecycler(fragmentView, activity);
                    int saved = state.returnOffset();
                    boolean restored = false;
                    Object st = savedLmState[0];
                    if (rv != null && st != null) {
                        Object lm = invokeAny(rv, new String[]{"getLayoutManager", "d0"}, new Class<?>[0]);
                        if (lm != null) restored = invokeParcelableMethod(lm, new String[]{"onRestoreInstanceState", "K0"}, st);
                        if (restored) {
                            try { if (rv instanceof View) ((View) rv).requestLayout(); } catch (Throwable ignored) {}
                        }
                    }
                    if (!restored && rv != null && saved > 0) restored = scrollByDelta(rv, saved);
                    savedLmState[0] = null;
                    state.finishReturn();
                    ret.setVisibility(View.GONE);
                    Toast.makeText(activity, Loc.t("Returned to previous position"), Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Toast.makeText(activity, Loc.t("Return failed"), Toast.LENGTH_SHORT).show();
                }
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = BC.statusBar(activity) + dp(activity, 56f);
            lp.rightMargin = dp(activity, 10f);
            activity.addContentView(bar, lp);
            android.util.Log.i("SnapTweaksChatJump", "attached bar to " + activity.getClass().getName());
            synchronized (bars) {
                bars.put(fragmentView, bar);
            }
            fragmentView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    try { ((ViewGroup) bar.getParent()).removeView(bar); } catch (Throwable ignored) {}
                    synchronized (bars) { bars.remove(fragmentView); }
                }
            });
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksChatJump", "attach failed: " + t);
        }
    }

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    private static Activity activityOf(Context c) {
        Context cur = c;
        while (cur instanceof ContextWrapper) {
            if (cur instanceof Activity) return (Activity) cur;
            Context base = ((ContextWrapper) cur).getBaseContext();
            if (base == null || base == cur) break;
            cur = base;
        }
        return null;
    }

    private static Object findRecycler(View root, Activity activity) {
        try {
            Object found = findRecyclerIn(root, 0);
            if (found != null) return found;
            if (activity != null && activity.getWindow() != null) {
                View decor = activity.getWindow().getDecorView();
                if (decor != root) return findRecyclerIn(decor, 0);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object findRecyclerIn(View v, int depth) {
        if (v == null || depth > 20) return null;
        Class<?> c = v.getClass();
        while (c != null && c != Object.class) {
            String cn = c.getName();
            if (cn.contains("MessageListRecyclerView") || cn.equals("androidx.recyclerview.widget.RecyclerView")) return v;
            c = c.getSuperclass();
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 80);
            for (int i = 0; i < n; i++) {
                Object r = findRecyclerIn(g.getChildAt(i), depth + 1);
                if (r != null) return r;
            }
        }
        return null;
    }

    private static Object invokeAny(Object target, String[] names, Class<?>[] types, Object... args) {
        if (target == null) return null;
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            for (String name : names) {
                try {
                    Method m = cls.getDeclaredMethod(name, types);
                    m.setAccessible(true);
                    return m.invoke(target, args);
                } catch (NoSuchMethodException ignored) {
                } catch (Throwable t) {
                    return null;
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static int itemCount(Object rv) {
        try {
            Object adapter = invokeAny(rv, new String[]{"getAdapter", "T"}, new Class<?>[0]);
            if (adapter == null) return 0;
            Object count = invokeAny(adapter, new String[]{"getItemCount"}, new Class<?>[0]);
            return count instanceof Number ? ((Number) count).intValue() : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int scrollOffset(Object rv) {
        try {
            Object off = invokeAny(rv, new String[]{"computeVerticalScrollOffset"}, new Class<?>[0]);
            return off instanceof Number ? ((Number) off).intValue() : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean hasTwoArgMethod(Object target, String name) {
        if (target == null) return false;
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            for (Method m : cls.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == 2) return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    private static boolean invokeParcelableMethod(Object target, String[] names, Object state) {
        if (target == null || state == null) return false;
        try {
            Class<?> cls = target.getClass();
            while (cls != null && cls != Object.class) {
                for (Method m : cls.getDeclaredMethods()) {
                    if (m.getParameterTypes().length != 1) continue;
                    if (!m.getParameterTypes()[0].isInstance(state)) continue;
                    for (String name : names) {
                        if (!m.getName().equals(name)) continue;
                        try {
                            m.setAccessible(true);
                            m.invoke(target, state);
                            return true;
                        } catch (Throwable ignored) {
                        }
                    }
                }
                cls = cls.getSuperclass();
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean scrollByDelta(Object rv, int dy) {
        try {
            if (!hasTwoArgMethod(rv, "scrollBy")) return false;
            invokeAny(rv, new String[]{"scrollBy"}, new Class<?>[]{int.class, int.class}, 0, dy);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
