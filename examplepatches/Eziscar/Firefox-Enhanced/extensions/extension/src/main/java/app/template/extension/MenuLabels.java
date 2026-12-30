package app.template.extension;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayDeque;

/** Leaves the names off the menu's icon rows when the user asks for that. */
public final class MenuLabels {
    private MenuLabels() {}

    private static final String KEY = "hide_menu_labels";

    /**
     * The one place the choice is saved. Earlier builds used Firefox's two settings files, and
     * a "true" left in either one kept the names hidden whatever the switch said. That value is
     * moved here once and removed from both.
     */
    private static SharedPreferences prefs(Context context) {
        SharedPreferences mine = context.getSharedPreferences("firefox_mods", Context.MODE_PRIVATE);
        if (!mine.contains(KEY)) {
            boolean hidden = false;
            for (String name : new String[] {"fenix_preferences",
                    context.getPackageName() + "_preferences"}) {
                SharedPreferences old = context.getSharedPreferences(name, Context.MODE_PRIVATE);
                if (!old.contains(KEY)) continue;
                hidden |= old.getBoolean(KEY, false);
                old.edit().remove(KEY).apply();
            }
            mine.edit().putBoolean(KEY, hidden).apply();
        }
        return mine;
    }

    /** Firefox draws a grid button as an icon alone when its title is null. */
    public static Object title(Object title) {
        Application app = Reflect.app();
        return app != null && prefs(app).getBoolean(KEY, false) ? null : title;
    }

    /**
     * Called while the "Customize menu" list is being built, after its hidden sections: adds one
     * more item to the list, holding the switch.
     */
    public static void addRow(Object list) {
        try {
            ArrayDeque<Class<?>> types = new ArrayDeque<>();
            for (Class<?> c = list.getClass(); c != null; c = c.getSuperclass()) {
                for (Class<?> type : c.getInterfaces()) types.add(type);
            }
            while (!types.isEmpty()) {
                for (Method method : types.remove().getMethods()) {
                    Class<?>[] wanted = method.getParameterTypes();
                    // LazyListScope.item(key, contentType, content)
                    if (wanted.length != 3 || wanted[0] != Object.class || wanted[1] != Object.class
                            || !wanted[2].isInterface()) continue;
                    // The content is called with (itemScope, composer, changed).
                    Object content = Compose.proxy(wanted[2], (proxy, called, args) -> {
                        Compose.view(args[1], MenuLabels::row);
                        return null;
                    });
                    method.setAccessible(true);
                    method.invoke(list, "fxmods_menu_labels", null, content);
                    return;
                }
            }
            android.util.Log.w("FirefoxMods", "Customize menu list not recognised");
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not add the labels switch", e);
        }
    }

    /** A settings card with a Material 3 switch. */
    private static View row(Context context) {
        float dp = context.getResources().getDisplayMetrics().density;
        boolean night = Reflect.night(context);
        int text = color(context, "textColorPrimary", night ? 0xFFE6E1E5 : 0xFF1D1B20);
        int accent = color(context, "colorPrimary",
                Reflect.system(context, night ? "system_accent1_200" : "system_accent1_600", 0xFF7B61FF));
        int onAccent = color(context, "colorOnPrimary", night ? 0xFF381E72 : Color.WHITE);
        int outline = color(context, "colorOutline", night ? 0xFF938F99 : 0xFF79747E);
        int track = color(context, "colorSurfaceContainerHighest", night ? 0xFF36343B : 0xFFE6E0E9);
        // White in light mode, like the other cards on this page.
        int card = night ? color(context, "colorSurfaceContainerHigh", 0xFF2B2930) : Color.WHITE;

        Toggle toggle = new Toggle(context, accent, onAccent, track, outline);
        toggle.setChecked(prefs(context).getBoolean(KEY, false));

        TextView label = new TextView(context);
        label.setText("Remove menu labels");
        label.setTextSize(16);
        label.setTextColor(text);

        LinearLayout line = new LinearLayout(context);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setMinimumHeight((int) (56 * dp));
        line.setPadding((int) (16 * dp), (int) (8 * dp), (int) (16 * dp), (int) (8 * dp));
        GradientDrawable back = new GradientDrawable();
        back.setColor(card);
        back.setCornerRadius(16 * dp);
        line.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33888888), back, null));
        line.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        line.addView(toggle, new LinearLayout.LayoutParams((int) (52 * dp), (int) (32 * dp)));
        line.setContentDescription("Remove menu labels, " + (toggle.isChecked() ? "on" : "off"));
        line.setOnClickListener(v -> {
            boolean on = !toggle.isChecked();
            toggle.setChecked(on);
            line.setContentDescription("Remove menu labels, " + (on ? "on" : "off"));
            prefs(context).edit().putBoolean(KEY, on).apply();
        });

        FrameLayout outer = new FrameLayout(context);
        outer.setPadding((int) (16 * dp), (int) (16 * dp), (int) (16 * dp), (int) (8 * dp));
        outer.addView(line);
        outer.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return outer;
    }

    /** A 52 by 32 Material 3 switch: handle centres at 16 and 36. */
    private static final class Toggle extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int accent, onAccent, track, outline;
        private boolean checked;

        Toggle(Context context, int accent, int onAccent, int track, int outline) {
            super(context);
            this.accent = accent;
            this.onAccent = onAccent;
            this.track = track;
            this.outline = outline;
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean on) {
            checked = on;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float dp = getWidth() / 52f, middle = getHeight() / 2f, r = 16 * dp;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(checked ? accent : track);
            canvas.drawRoundRect(0, 0, getWidth(), getHeight(), r, r, paint);
            if (!checked) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2 * dp);
                paint.setColor(outline);
                canvas.drawRoundRect(dp, dp, getWidth() - dp, getHeight() - dp,
                        r - dp, r - dp, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            paint.setColor(checked ? onAccent : outline);
            boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            float x = (checked != rtl ? 36 : 16) * dp;
            canvas.drawCircle(x, middle, (checked ? 12 : 8) * dp, paint);
        }
    }

    /** A color of Firefox's theme, by name. */
    private static int color(Context context, String name, int fallback) {
        int attr = context.getResources().getIdentifier(name, "attr",
                name.startsWith("textColor") ? "android" : context.getPackageName());
        TypedValue value = new TypedValue();
        if (attr == 0 || !context.getTheme().resolveAttribute(attr, value, true)) return fallback;
        return value.resourceId != 0 ? context.getColor(value.resourceId) : value.data;
    }
}
