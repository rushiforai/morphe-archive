package app.morphe.extension.tiktok.stickers;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** Small reflective factory for TikTok's native Tux widgets. */
final class NativeTux {
    private static final String TAG = "MorpheStickers";
    private static final int ICON_CHEVRON_RIGHT = 0x7f0103d5;

    private NativeTux() {}

    static View createNavigationBar(Activity activity, String title) throws Exception {
        Class<?> navClass = Class.forName("com.bytedance.tux.navigation.TuxNavBar");
        Constructor<?> constructor = navClass.getConstructor(Context.class);
        View nav = (View) constructor.newInstance(activity);

        Class<?> actionsClass = Class.forName("X.0BZx");
        Object actions = actionsClass.getDeclaredConstructor().newInstance();

        // Build the back action directly instead of using X.0kLi.LIZ: its content-description
        // string resource (0x7f110c36) is absent from the shipped resource table and makes
        // TuxNavBar throw Resources.NotFoundException.
        Class<?> actionClass = Class.forName("X.0KOZ");
        Object backAction = actionClass.getDeclaredConstructor().newInstance();
        actionClass.getMethod("LIZLLL").invoke(backAction);
        setField(backAction, "LIZJ", 0x7f0101ce); // raw/icon_arrow_left_ltr
        setField(backAction, "LJII", Integer.valueOf(0x7f111d2f)); // string/exb = "Back"
        Class<?> function0Class = Class.forName("kotlin.jvm.functions.Function0");
        actionClass.getMethod("LIZJ", function0Class).invoke(
                backAction, createFunction0(activity::onBackPressed));

        Class<?> baseActionClass = Class.forName("X.0JxD");
        Object actionArray = java.lang.reflect.Array.newInstance(baseActionClass, 1);
        java.lang.reflect.Array.set(actionArray, 0, backAction);
        actionsClass.getMethod("LJ", actionArray.getClass()).invoke(actions, actionArray);

        Class<?> titleClass = Class.forName("X.0JxX");
        Object titleItem = titleClass.getDeclaredConstructor().newInstance();
        setField(titleItem, "LIZJ", title);
        setField(actions, "LIZJ", titleItem);
        setField(actions, "LIZLLL", Boolean.TRUE);

        navClass.getMethod("setNavActions", actionsClass).invoke(nav, actions);
        navClass.getMethod("setNavBackground", int.class).invoke(nav, StickersTheme.pageBackground(activity));
        // Native settings subpages hide the nav divider.
        navClass.getMethod("LJIIZILJ", boolean.class).invoke(nav, false);
        return nav;
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                java.lang.reflect.Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException missing) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object createFunction0(final Runnable callback) throws Exception {
        Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0");
        final Object unit = kotlinUnit();
        return Proxy.newProxyInstance(
                function0.getClassLoader(), new Class<?>[]{function0},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        if (method.getDeclaringClass() == Object.class) {
                            switch (method.getName()) {
                                case "equals":
                                    return args != null && args.length == 1 && proxy == args[0];
                                case "hashCode":
                                    return System.identityHashCode(proxy);
                                default:
                                    return "StickerNavBackClick";
                            }
                        }
                        if ("invoke".equals(method.getName())
                                && (args == null || args.length == 0)) {
                            if (callback != null) callback.run();
                            return unit;
                        }
                        return null;
                    }
                });
    }

    static TextView createPrimaryButton(Context context, String label) {
        try {
            Class<?> buttonClass = Class.forName("com.bytedance.tux.button.TuxButton");
            Constructor<?> constructor = buttonClass.getConstructor(Context.class);
            Object button = constructor.newInstance(context);
            buttonClass.getMethod("setButtonSize", int.class).invoke(button, 2); // large
            buttonClass.getMethod("setButtonVariant", int.class).invoke(button, 0); // primary
            TextView text = (TextView) button;
            text.setText(label);
            text.setAllCaps(false);
            text.setMaxLines(2);
            text.setEllipsize(null);
            text.setGravity(Gravity.CENTER);
            text.setSingleLine(false);
            text.setPaddingRelative(dp(context, 16), 0, dp(context, 16), 0);
            try {
                // The style owns size/color; this only keeps the exact label readable at 200% scale.
                text.setIncludeFontPadding(false);
            } catch (Throwable ignored) {
                // Keep default font padding.
            }
            return text;
        } catch (Throwable throwable) {
            Log.w(TAG, "Falling back to framework primary button", throwable);
            TextView text = new TextView(context);
            text.setText(label);
            text.setAllCaps(false);
            text.setGravity(Gravity.CENTER);
            text.setTypeface(Typeface.DEFAULT_BOLD);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            text.setMaxLines(2);
            text.setPaddingRelative(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
            TypedValue color = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.colorAccent, color, true)) {
                text.setBackgroundColor(color.data);
            }
            return text;
        }
    }

    static LinearLayout createRoundedCard(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setColor(StickersTheme.cardBackground(context));
        background.setCornerRadius(dp(context, 12));
        background.setStroke(Math.max(1, dp(context, 1)),
                0x22000000 | (StickersTheme.secondaryTextColor(context) & 0x00ffffff));
        card.setBackground(background);
        card.setClipToOutline(true);
        card.setPadding(0, dp(context, 2), 0, dp(context, 2));
        return card;
    }

    static View createPackRow(Context context, String title, String subtitle, boolean last,
                              final Runnable click) {
        try {
            Class<?> cellClass = Class.forName("X.03NF");
            Constructor<?> constructor = cellClass.getConstructor(Context.class, android.util.AttributeSet.class);
            Object cell = constructor.newInstance(context, null);
            cellClass.getMethod("setTitle", CharSequence.class).invoke(cell, title);
            cellClass.getMethod("setSubtitle", CharSequence.class).invoke(cell, subtitle);
            cellClass.getMethod("setWithSeparator", boolean.class).invoke(cell, !last);
            try {
                Class<?> accessoryFactoryClass = Class.forName("X.0r14");
                Object factory = accessoryFactoryClass.getField("LIZIZ").get(null);
                Object accessory = accessoryFactoryClass
                        .getMethod("LIZ", Context.class, android.util.AttributeSet.class)
                        .invoke(factory, context, null);
                Object iconView = ReflectUtil.readField(accessory, "LIZLLL");
                if (iconView != null) {
                    try {
                        iconView.getClass().getMethod("setIconRes", int.class)
                                .invoke(iconView, ICON_CHEVRON_RIGHT);
                    } catch (Throwable ignored) {
                        // Native default tint still applies if the icon cannot be replaced.
                    }
                    try {
                        iconView.getClass().getMethod("setTintColor", int.class)
                                .invoke(iconView, StickersTheme.secondaryTextColor(context));
                    } catch (Throwable ignored) {
                        // Keep the Tux default tint.
                    }
                }
                cellClass.getMethod("setAccessory", Class.forName("X.0r19"))
                        .invoke(cell, accessory);
            } catch (Throwable ignored) {
                // The row still works if the native accessory is unavailable.
            }
            setFunction1ClickListener(cellClass, cell, click);
            return (View) cell;
        } catch (Throwable throwable) {
            Log.w(TAG, "Falling back to framework pack row", throwable);
            return createFallbackPackRow(context, title, subtitle, click);
        }
    }

    private static void setFunction1ClickListener(Class<?> cellClass, Object cell,
                                                   final Runnable click) throws Exception {
        Class<?> function1 = Class.forName("kotlin.jvm.functions.Function1");
        final Object unit = kotlinUnit();
        Object listener = Proxy.newProxyInstance(
                function1.getClassLoader(), new Class<?>[]{function1},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        if (method.getDeclaringClass() == Object.class) {
                            switch (method.getName()) {
                                case "equals":
                                    return args != null && args.length == 1 && proxy == args[0];
                                case "hashCode":
                                    return System.identityHashCode(proxy);
                                default:
                                    return "StickerPackRowClick";
                            }
                        }
                        if ("invoke".equals(method.getName())) {
                            if (click != null) click.run();
                            return unit;
                        }
                        return null;
                    }
                });
        cellClass.getMethod("setOnClickListener", function1).invoke(cell, listener);
    }

    private static Object kotlinUnit() {
        try {
            Class<?> unitClass = Class.forName("kotlin.Unit");
            for (java.lang.reflect.Field field : unitClass.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                        && field.getType() == unitClass) {
                    field.setAccessible(true);
                    return field.get(null);
                }
            }
        } catch (Throwable ignored) {
            // Returning null is still safe for a Unit-returning callback.
        }
        return null;
    }

    private static LinearLayout createFallbackPackRow(Context context, String title, String subtitle,
                                                      final Runnable click) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setPaddingRelative(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        row.setOnClickListener(view -> {
            if (click != null) click.run();
        });

        LinearLayout textColumn = new LinearLayout(context);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = createText(context, title, 16, true);
        TextView subtitleView = createText(context, subtitle, 13, false);
        subtitleView.setAlpha(0.7f);
        textColumn.addView(titleView);
        textColumn.addView(subtitleView);

        TextView chevron = createText(context, "\u203A", 24, false);
        chevron.setGravity(Gravity.CENTER);
        chevron.setAlpha(0.55f);
        LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chevronParams.setMarginStart(dp(context, 8));
        chevron.setLayoutParams(chevronParams);

        row.addView(textColumn);
        row.addView(chevron);
        return row;
    }

    private static TextView createText(Context context, String value, int sp, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(StickersTheme.textColor(context));
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
