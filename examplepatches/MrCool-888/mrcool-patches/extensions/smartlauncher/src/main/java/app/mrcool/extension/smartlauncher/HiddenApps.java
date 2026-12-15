package app.mrcool.extension.smartlauncher;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public final class HiddenApps {
    private static final int HOLD_MILLIS = 2000;
    private static final String PREFS = "mrcool_hidden_apps";
    private static final String KEY_HIDE_MENU = "hide_menu";
    private static final String TOGGLE_TAG = "mrcool_hidden_apps_toggle";
    private static final int HIDDEN_APPS_ID = 0x7f13035a;
    private static final int HIDDEN_APPS_ID_031 = 0x7f130387;
    private static final int ALL_APPS_ID = 0x7f130076;
    private static final int ALL_APPS_ID_031 = 0x7f130078;
    private static final int APP_PAGE_TITLE_ID = 0x7f0a004e;

    private HiddenApps() {}

    public static boolean isEnabled(Context context) {
        return preferences(context).getBoolean(KEY_HIDE_MENU, true);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Adds the on/off switch at the top of the Manage hidden apps screen. */
    public static void installToggle(Activity activity) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;
        View root = content.getChildAt(0);
        if (!(root instanceof LinearLayout)) return;

        LinearLayout layout = (LinearLayout) root;
        if (layout.findViewWithTag(TOGGLE_TAG) != null) return;

        Switch toggle = new Switch(activity);
        toggle.setTag(TOGGLE_TAG);
        toggle.setText("Hide Hidden apps from the App page menu");
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        toggle.setPadding(pad, pad, pad, pad);
        toggle.setChecked(isEnabled(activity));
        toggle.setOnCheckedChangeListener((buttonView, checked) ->
                preferences(activity).edit().putBoolean(KEY_HIDE_MENU, checked).apply());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        layout.addView(toggle, Math.min(1, layout.getChildCount()), params);
    }

    public static List<?> filterSection(Context context, List<?> items) {
        return filterSection(context, items, HIDDEN_APPS_ID);
    }

    public static List<?> filterSection031(List<?> items) {
        Context context = application();
        return context == null ? items : filterSection(context, items, HIDDEN_APPS_ID_031);
    }

    /** The caller cannot spare a register for the context, so look up the running application. */
    private static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static List<?> filterSection(Context context, List<?> items, int hiddenAppsId) {
        if (!isEnabled(context)) return items;
        List<?> visible = new ArrayList<>(items);
        visible.removeIf(item -> isHiddenAppsItem(item, hiddenAppsId));
        return visible;
    }

    private static boolean isHiddenAppsItem(Object item, int hiddenAppsId) {
        Object label = readField(item, "f");
        if (label == null) return false;
        Object resource = readField(label, "a");
        return resource instanceof Integer && (Integer) resource == hiddenAppsId;
    }

    private static Object readField(Object target, String name) {
        if (target == null) return null;
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    public static boolean canOpenFromHold(View view) {
        return view.isShown() && view.hasWindowFocus() && isEnabled(view.getContext());
    }

    public static void openDrawer(View drawer) {
        drawer.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        // The patch appends the launcher's own Hidden apps action here.
    }

    public static void attachTitle(View drawer) {
        attachTitle(drawer, ALL_APPS_ID);
    }

    public static void attachTitle031(View drawer) {
        attachTitle(drawer, ALL_APPS_ID_031);
    }

    private static void attachTitle(View drawer, int allAppsId) {
        TextView title = drawer.findViewById(APP_PAGE_TITLE_ID);
        if (title == null) return;
        Context context = title.getContext();
        int slop = ViewConfiguration.get(context).getScaledTouchSlop();
        Runnable launch = () -> {
            if (canOpenFromHold(title)) openDrawer(drawer);
        };
        title.setOnTouchListener(new View.OnTouchListener() {
            private float downX;
            private float downY;
            private boolean tracking;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        title.removeCallbacks(launch);
                        tracking = isEnabled(context)
                                && context.getString(allAppsId).contentEquals(title.getText());
                        if (tracking) {
                            downX = event.getX();
                            downY = event.getY();
                            title.postDelayed(launch, HOLD_MILLIS);
                        }
                        return tracking;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(event.getX() - downX) > slop
                                || Math.abs(event.getY() - downY) > slop) {
                            title.removeCallbacks(launch);
                        }
                        return tracking;
                    case MotionEvent.ACTION_POINTER_DOWN:
                        title.removeCallbacks(launch);
                        return tracking;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        title.removeCallbacks(launch);
                        boolean handled = tracking;
                        tracking = false;
                        return handled;
                    default:
                        return tracking;
                }
            }
        });
    }
}
