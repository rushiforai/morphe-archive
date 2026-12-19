package app.template.extension;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Small quality menu that opens above the quality button, instead of the full width settings sheet.
 * Reads the qualities of the current video and picks one by calling the controller's own quality method.
 */
@SuppressWarnings("unused")
public final class QualityMenu {
    private static final int ACCENT = 0xFF9D7BFF;

    private static FrameLayout openScrim;

    private QualityMenu() {
    }

    /** Returns false when the menu could not be built, so the caller can fall back to the original sheet. */
    static boolean show(final Activity activity, View button, final View controller) {
        try {
            if (isOpen()) {
                close();
                return true;
            }
            Object video = callNoArg(controller, "getVideoModel");
            if (video == null) return false;
            Object listValue = readField(video, "qualities");
            if (!(listValue instanceof List) || ((List<?>) listValue).isEmpty()) return false;
            final List<?> qualities = (List<?>) listValue;
            Object wanted = readField(video, "wantedQuality");
            String current = wanted == null ? null : label(wanted);
            final Method select = findSelect(controller, qualities.get(0).getClass());
            if (select == null) return false;
            select.setAccessible(true);

            final FrameLayout scrim = new FrameLayout(activity);
            scrim.setClickable(true);
            scrim.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    close();
                }
            });

            LinearLayout list = new LinearLayout(activity);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(0, dp(activity, 6f), 0, dp(activity, 6f));
            for (final Object quality : qualities) {
                String text = label(quality);
                boolean isCurrent = current != null && current.equals(text);
                TextView row = new TextView(activity);
                row.setText(text);
                row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                row.setTextColor(isCurrent ? Appearance85.playerAccent(ACCENT) : Color.WHITE);
                row.setTypeface(isCurrent ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                row.setGravity(Gravity.CENTER);
                row.setMinWidth(dp(activity, 96f));
                row.setPadding(dp(activity, 18f), dp(activity, 11f), dp(activity, 18f), dp(activity, 11f));
                StateListDrawable background = new StateListDrawable();
                background.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(0x33FFFFFF));
                background.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
                row.setBackground(background);
                row.setClickable(true);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        close();
                        try {
                            select.invoke(controller, quality);
                        } catch (Throwable ignored) {
                        }
                        restartAutoHide(controller);
                    }
                });
                list.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }

            ScrollView scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.addView(list);

            GradientDrawable shape = new GradientDrawable();
            shape.setColor(0xE615151C);
            shape.setCornerRadius(dp(activity, Appearance85.radius(16f)));
            shape.setStroke(Math.max(1, dp(activity, 0.75f)), 0x24FFFFFF);
            FrameLayout panel = new FrameLayout(activity);
            panel.setBackground(shape);
            panel.setClipToOutline(true);
            panel.setElevation(dp(activity, 8f));
            panel.setClickable(true);
            panel.addView(scroll);

            list.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int width = Math.max(dp(activity, 96f), list.getMeasuredWidth());
            int margin = dp(activity, 8f);
            View content = activity.findViewById(android.R.id.content);
            int[] b = new int[2];
            int[] c = new int[2];
            button.getLocationOnScreen(b);
            content.getLocationOnScreen(c);
            int centerX = b[0] - c[0] + button.getWidth() / 2;
            int left = Math.max(margin, Math.min(centerX - width / 2, content.getWidth() - width - margin));
            int bottom = content.getHeight() - (b[1] - c[1]) + margin;

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    width, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.LEFT);
            params.leftMargin = left;
            params.bottomMargin = Math.max(margin, bottom);
            scrim.addView(panel, params);

            restartAutoHide(controller);
            activity.addContentView(scrim, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            openScrim = scrim;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isOpen() {
        return openScrim != null && openScrim.getParent() != null;
    }

    private static void close() {
        FrameLayout scrim = openScrim;
        openScrim = null;
        if (scrim != null && scrim.getParent() instanceof ViewGroup) {
            ((ViewGroup) scrim.getParent()).removeView(scrim);
        }
    }

    /** The label of a quality: its resolution, with a p added to plain numbers. */
    private static String label(Object quality) {
        String text = stringField(quality, "resolution");
        if (text.length() == 0) text = stringField(quality, "name");
        if (text.matches("\\d{3,4}")) text = text + "p";
        return text;
    }

    private static String stringField(Object target, String name) {
        try {
            Object value = readField(target, name);
            return value instanceof String ? ((String) value).trim() : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private static Object readField(Object target, String name) throws Exception {
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    /** The controller method that applies a quality: void, one parameter of the quality type. */
    private static Method findSelect(View controller, Class<?> qualityType) {
        for (Class<?> c = controller.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 1 && p[0] == qualityType && m.getReturnType() == void.class) return m;
            }
        }
        return null;
    }

    private static Object callNoArg(Object target, String name) throws Exception {
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m.invoke(target);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static void restartAutoHide(View controller) {
        try {
            callNoArg(controller, "D");
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Activity activity, float value) {
        return (int) (value * activity.getResources().getDisplayMetrics().density + 0.5f);
    }
}
