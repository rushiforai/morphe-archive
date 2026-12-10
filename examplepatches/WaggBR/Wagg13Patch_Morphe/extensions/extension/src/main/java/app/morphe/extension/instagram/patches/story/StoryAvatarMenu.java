/*
 * "Archive current story" row for the long-press menu of the own-story avatar in the home tray.
 *
 * Registered on every IgFragmentActivity: it wraps the window callback, and after touches looks at
 * all windows for a context menu holding the two rows of that menu ("Add to your story" and
 * "Edit Close Friends list", en/pt/es; both must be present so no other popup is touched). When
 * found it appends one row styled from an existing item. The idea of watching the popup windows and
 * styling the row from a native one comes from the OpenPrime menu code of this author's main bundle.
 */
package app.morphe.extension.wagg13.stories;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class StoryAvatarMenu {
    private static final String TAG = "Wagg13Stories";
    private static final String ROW_TAG = "wagg13_archive_story_row";
    /** Tag used by the same row in the author's main bundle; never inject next to it. */
    private static final String LEGACY_ROW_TAG = "openprime_dm_plus_row";
    private static final String[][] STORY_GROUPS = {
            {"add to your story", "adicionar ao seu story", "agregar a tu historia", "añadir a tu historia"},
            {"close friends", "amigos próximos", "amigos proximos", "amigos cercanos", "mejores amigos"}};
    private static final Handler H = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Window, Boolean> WRAPPED = new WeakHashMap<>();

    private StoryAvatarMenu() {
    }

    /** Called at the start of IgFragmentActivity.onCreate. */
    public static void register(final Activity activity) {
        try {
            final Window w = activity.getWindow();
            if (w == null || WRAPPED.containsKey(w)) return;
            final Window.Callback orig = w.getCallback();
            if (orig == null) return;
            WRAPPED.put(w, true);
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class[]{Window.Callback.class},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object p, Method m, Object[] a) throws Throwable {
                            try {
                                if (m.getName().equals("dispatchTouchEvent") && a != null
                                        && a[0] instanceof MotionEvent) {
                                    int act = ((MotionEvent) a[0]).getActionMasked();
                                    if (act == MotionEvent.ACTION_DOWN) {
                                        // the popup opens while the finger is still down (long press)
                                        for (int t = 300; t <= 1600; t += 50) H.postDelayed(() -> scan(activity), t);
                                    } else if (act == MotionEvent.ACTION_UP) {
                                        H.postDelayed(() -> scan(activity), 100);
                                        H.postDelayed(() -> scan(activity), 400);
                                        H.postDelayed(() -> scan(activity), 1000);
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            try {
                                return m.invoke(orig, a);
                            } catch (java.lang.reflect.InvocationTargetException e) {
                                throw e.getCause() != null ? e.getCause() : e;
                            }
                        }
                    });
            w.setCallback(proxy);
        } catch (Throwable t) {
            Log.w(TAG, "register failed", t);
        }
    }

    private static List<View> roots() {
        List<View> out = new ArrayList<>();
        try {
            Class<?> c = Class.forName("android.view.WindowManagerGlobal");
            Object g = c.getMethod("getInstance").invoke(null);
            String[] names = (String[]) c.getMethod("getViewRootNames").invoke(g);
            Method get = c.getMethod("getRootView", String.class);
            for (String n : names) {
                Object v = get.invoke(g, n);
                if (v instanceof View) out.add((View) v);
            }
        } catch (Throwable t) {
            Log.w(TAG, "WindowManagerGlobal unavailable: " + t);
        }
        return out;
    }

    private static int id(Activity a, String name) {
        return a.getResources().getIdentifier(name, "id", a.getPackageName());
    }

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    private static int groupOf(CharSequence s) {
        if (s == null) return -1;
        String t = s.toString().toLowerCase();
        for (int g = 0; g < STORY_GROUPS.length; g++)
            for (String k : STORY_GROUPS[g]) if (t.contains(k)) return g;
        return -1;
    }

    private static void scan(Activity activity) {
        try {
            int listId = id(activity, "context_menu_options_list");
            int itemId = id(activity, "context_menu_item");
            int labelId = id(activity, "context_menu_item_label");
            if (listId == 0 || itemId == 0) return;
            for (View root : roots()) {
                View list = root.findViewById(listId);
                if (!(list instanceof ViewGroup) || !(list.getParent() instanceof LinearLayout)) continue;
                ViewGroup rv = (ViewGroup) list;
                LinearLayout menu = (LinearLayout) rv.getParent();
                boolean[] seen = new boolean[STORY_GROUPS.length];
                View sample = null;
                for (int i = 0; i < rv.getChildCount(); i++) {
                    View item = rv.getChildAt(i);
                    CharSequence text = item.getContentDescription();
                    if (text == null && labelId != 0) {
                        View l = item.findViewById(labelId);
                        if (l instanceof TextView) text = ((TextView) l).getText();
                    }
                    int g = groupOf(text);
                    if (g >= 0) seen[g] = true;
                    if (sample == null) sample = item;
                }
                if (sample == null || !(seen[0] && seen[1])) continue;
                for (int i = 0; i < menu.getChildCount(); i++) {
                    Object tag = menu.getChildAt(i).getTag();
                    if (ROW_TAG.equals(tag) || LEGACY_ROW_TAG.equals(tag)) return;
                }
                inject(activity, root, menu, sample, labelId);
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "scan failed", t);
        }
    }

    private static void inject(final Activity activity, View root, LinearLayout menu, View sample, int labelId) {
        Context ctx = menu.getContext();
        TextView label = labelId == 0 ? null : (TextView) sample.findViewById(labelId);
        int[] sw = new int[2];
        sample.getLocationInWindow(sw);
        int labelLeft = dp(ctx, 16);
        if (label != null) {
            int[] lw = new int[2];
            label.getLocationInWindow(lw);
            labelLeft = Math.max(0, lw[0] - sw[0]);
        }
        int height = sample.getHeight() > 0 ? sample.getHeight() : dp(ctx, 52);

        final LinearLayout row = new LinearLayout(ctx);
        row.setTag(ROW_TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        // native rows of this menu have no icon: the label sits exactly in the native label column
        row.setPadding(labelLeft, 0, dp(ctx, 16), 0);
        row.setClickable(true);
        row.setFocusable(true);
        try {
            Drawable bg = sample.getBackground();
            if (bg != null && bg.getConstantState() != null) {
                row.setBackground(bg.getConstantState().newDrawable().mutate());
            }
        } catch (Throwable ignored) {
        }
        final TextView tv = new TextView(ctx);
        tv.setText(Locale.getDefault().getLanguage().equals("pt") ? "Arquivar story atual" : "Archive current story");
        tv.setSingleLine(true);
        tv.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        if (label != null) {
            tv.setTextColor(label.getTextColors());
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, label.getTextSize());
            tv.setTypeface(label.getTypeface());
        } else {
            tv.setTextSize(16);
            tv.setTextColor(0xFFFFFFFF);
        }
        row.addView(tv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOnClickListener(v -> {
            if (ArchiveStory.cooldownLeft() > 0) return;
            if (ArchiveStory.run(activity)) {
                greyForCooldown(row, tv);
                ArchiveStory.refreshFeedLater(activity);
            }
        });
        menu.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));
        if (ArchiveStory.cooldownLeft() > 0) greyForCooldown(row, tv);
        root.requestLayout();
    }

    /** Text greyed and row inert until the archive cooldown ends. */
    private static void greyForCooldown(final View row, final TextView tv) {
        final long left = ArchiveStory.cooldownLeft();
        if (left <= 0) return;
        tv.setAlpha(0.38f);
        row.setEnabled(false);
        H.postDelayed(() -> {
            try {
                tv.setAlpha(1f);
                row.setEnabled(true);
            } catch (Throwable ignored) {
            }
        }, left + 50);
    }
}
