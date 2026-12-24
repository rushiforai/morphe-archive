package io.github.slyakotdev.extension.codewords;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.widget.Button;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Runtime helper for the Codewords "True black OLED" patch.
 *
 * The app's theme list is a fixed array of obfuscated theme descriptors
 * (name, styleRes, titleStringRes) built in the Application class. The patch
 * adds the CWAppTheme.TrueBlack style and its title string as resources, but a
 * newly added resource has no stable ID for patch-time bytecode, so this
 * helper resolves both IDs by name at runtime and appends a descriptor for the
 * new theme (constructed reflectively, since the descriptor class is app
 * bytecode) to the array. On any failure the original array is returned
 * unchanged, leaving the theme list exactly as shipped.
 *
 * Called from the patched Application.onCreate() right after the built-in
 * themes array is created.
 */
@SuppressWarnings("unused")
public final class ThemeHelper {

    private ThemeHelper() {
    }

    /**
     * Whether the user selected the True Black OLED theme. The selection is
     * stored by the app itself as the `app_theme` preference (in the
     * `<package>_preferences` file) holding the theme's internal name.
     */
    static boolean isTrueBlackTheme(Context context) {
        try {
            String theme = context.getSharedPreferences(
                    context.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                    .getString("app_theme", null);
            return "true_black".equals(theme);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * MainActivity sets its window background from the `card_container_background`
     * color resource in code, bypassing the theme. Return pure black when the
     * True Black OLED theme is selected, the original color otherwise.
     */
    public static int windowBackground(Context context, int color) {
        return isTrueBlackTheme(context) ? 0xFF000000 : color;
    }

    /**
     * Main-screen pack rows set their title/description text colors in code via
     * Color.parseColor with hardcoded light-theme colors. Map those to
     * light-on-black equivalents when the True Black OLED theme is selected;
     * every other theme (and color) is returned unchanged. `self` is the
     * calling fragment, whose Context is read reflectively.
     */
    public static String adjustColor(Object self, String color) {
        try {
            Context context = contextOf(self);
            if (context == null || !isTrueBlackTheme(context) || color == null) {
                return color;
            }
            switch (color) {
                case "#222222":
                    return "#f0f0f0";
                case "#777777":
                    return "#bdbdbd";
                case "#999999":
                    return "#8a8a8a";
                default:
                    return color;
            }
        } catch (Throwable ignored) {
            return color;
        }
    }

    private static Context contextOf(Object self) {
        if (self instanceof Context) {
            return (Context) self;
        }
        if (self instanceof View) {
            return ((View) self).getContext();
        }
        if (self == null) {
            return null;
        }
        // Fragments: androidx Fragment.getContext() is obfuscated away in this
        // app (Fragment is merged into an obfuscated class whose context
        // accessors are named j() / R()), so try the known names in order.
        String[] names = {"getContext", "j", "R"};
        for (String name : names) {
            try {
                Object result = self.getClass().getMethod(name).invoke(self);
                if (result instanceof Context) {
                    return (Context) result;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static double luminance(int color) {
        double r = Color.red(color) / 255.0;
        double g = Color.green(color) / 255.0;
        double b = Color.blue(color) / 255.0;
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    /**
     * Darkens a main-screen pack row (or daily-puzzle item) for the True Black
     * OLED theme: black panel background, any CardView ancestor's card
     * background black, and dark text colors in the subtree lifted to light
     * ones (near-black to #f0f0f0, mid greys to #bdbdbd; already-light colors
     * are kept). `panelOrHolder` is either the row's panel view or the app's
     * row holder object (whose panel is read reflectively from its `c` field).
     * No-op for every other theme.
     */
    public static void darkenRow(Object self, Object panelOrHolder) {
        try {
            Context context = contextOf(self);
            if (context == null || !isTrueBlackTheme(context)) {
                return;
            }
            View panel = null;
            if (panelOrHolder instanceof View) {
                panel = (View) panelOrHolder;
            } else if (panelOrHolder != null) {
                Object field = panelOrHolder.getClass().getField("c").get(panelOrHolder);
                if (field instanceof View) {
                    panel = (View) field;
                }
            }
            if (panel == null) {
                return;
            }
            panel.setBackgroundColor(Color.BLACK);
            int bestTimeId = context.getResources().getIdentifier(
                    "txt_best_time", "id", context.getPackageName());
            darkenTextColors(panel, bestTimeId, context.getResources());
            ViewGroup ancestor = (ViewGroup) panel.getParent();
            while (ancestor != null) {
                if (ancestor.getClass().getName().endsWith("CardView")) {
                    try {
                        Method setter = ancestor.getClass()
                                .getMethod("setCardBackgroundColor", int.class);
                        setter.invoke(ancestor, Color.BLACK);
                    } catch (Throwable ignored) {
                    }
                    break;
                }
                ancestor = (ViewGroup) ancestor.getParent();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void darkenTextColors(View view, int bestTimeId, Resources resources) {
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            if (bestTimeId != 0 && view.getId() == bestTimeId) {
                // Completion-time label sits on top of the daily thumbnail,
                // which renders near-white when solved; give it its own dark
                // backing so it reads over any part of the image.
                float density = resources.getDisplayMetrics().density;
                textView.setBackgroundColor(0xE6000000);
                textView.setTextColor(0xFFDEDEDE);
                textView.setPadding((int) (8 * density), (int) (2 * density),
                        (int) (8 * density), (int) (2 * density));
            } else {
                double lum = luminance(textView.getCurrentTextColor());
                if (lum < 0.05) {
                    textView.setTextColor(0xFFF0F0F0);
                } else if (lum < 0.35) {
                    textView.setTextColor(0xFFBDBDBD);
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                darkenTextColors(group.getChildAt(i), bestTimeId, resources);
            }
        }
    }

    /**
     * Overflow menus use the toolbar layout's pinned light popup theme. When
     * the True Black OLED theme is selected, switch the toolbar's popup theme
     * to AppCompat's dark overlay (dark floating background, light text).
     */
    public static void applyPopupTheme(Object toolbar) {
        try {
            Context context = contextOf(toolbar);
            if (context == null || !isTrueBlackTheme(context)) {
                return;
            }
            int styleId = context.getResources().getIdentifier(
                    "ThemeOverlay.AppCompat.Dark", "style", context.getPackageName());
            if (styleId != 0 && toolbar != null) {
                toolbar.getClass().getMethod("setPopupTheme", int.class).invoke(toolbar, styleId);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * The About screen does not go through AppActivity's setTheme (it extends
     * LRActivity directly) and its layout uses light color resources for the
     * page/panel backgrounds. After the theme is applied, darken any light
     * ColorDrawable surface and near-black text in the content tree (buttons
     * keep their theme-provided styling). No-op for other themes.
     */
    public static void darkenAboutScreen(Activity activity) {
        try {
            if (activity == null || !isTrueBlackTheme(activity)) {
                return;
            }
            View root = activity.findViewById(android.R.id.content);
            if (root != null) {
                darkenAboutView(root);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Darkens light surfaces in a store-screen tree for the True Black OLED
     * theme (same walk as the About screen). No-op for other themes.
     */
    public static void darkenLightSurfaces(Object self, View root) {
        try {
            Context context = contextOf(self);
            if (context == null || !isTrueBlackTheme(context) || root == null) {
                return;
            }
            darkenAboutView(root);
        } catch (Throwable ignored) {
        }
    }

    /**
     * The daily-stats chart keeps MPAndroidChart's default black axis/label
     * colors, which vanish on the dark dialog. Recolor axes, grid and data
     * set to light/steel-blue when True Black OLED is selected. All chart
     * access is reflective (the chart library is app bytecode); each call is
     * best-effort.
     */
    public static void darkenChart(Object self, Object chart) {
        try {
            Context context = contextOf(self);
            if (context == null || !isTrueBlackTheme(context) || chart == null) {
                return;
            }
            setChartTextColor(chart, "getXAxis");
            setChartTextColor(chart, "getAxisLeft");
            try {
                Object legend = chart.getClass().getMethod("getLegend").invoke(chart);
                legend.getClass().getMethod("setTextColor", int.class)
                        .invoke(legend, 0xFFDEDEDE);
            } catch (Throwable ignored) {
            }
            try {
                Object data = chart.getClass().getMethod("getData").invoke(chart);
                Object sets = data.getClass().getMethod("getDataSets").invoke(data);
                if (sets instanceof Iterable) {
                    for (Object set : (Iterable<?>) sets) {
                        try {
                            set.getClass().getMethod("setColor", int.class)
                                    .invoke(set, 0xFF64B5F6);
                        } catch (Throwable ignored) {
                        }
                        try {
                            set.getClass().getMethod("setValueTextColor", int.class)
                                    .invoke(set, 0xFFDEDEDE);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Axis-label paint color for the daily-stats chart. This chart fork
     * hardcodes black label paints (renderer constructor + per-draw reset),
     * so the draw sites call this instead: light grey under True Black OLED,
     * black otherwise. The renderer reaches its chart (and thus a Context)
     * through whichever of its fields holds the chart view.
     */
    public static int axisLabelColor(Object renderer) {
        try {
            Class<?> type = renderer.getClass();
            while (type != null) {
                for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(renderer);
                        if (value instanceof View) {
                            Context context = ((View) value).getContext();
                            if (context != null && isTrueBlackTheme(context)) {
                                return 0xFFDEDEDE;
                            }
                            return 0xFF000000;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                type = type.getSuperclass();
            }
        } catch (Throwable ignored) {
        }
        return 0xFF000000;
    }

    /**
     * The stats dialog's difficulty spinner uses a white rounded drawable
     * background; replace it with dark grey under True Black OLED (the
     * selected item's text follows the theme's light text color).
     */
    public static void darkenSpinner(Object spinner) {
        try {
            Context context = contextOf(spinner);
            if (context != null && isTrueBlackTheme(context) && spinner instanceof View) {
                ((View) spinner).setBackgroundColor(0xFF262626);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void setChartTextColor(Object chart, String axisGetter) {
        try {
            Object axis = chart.getClass().getMethod(axisGetter).invoke(chart);
            axis.getClass().getMethod("setTextColor", int.class).invoke(axis, 0xFFDEDEDE);
            try {
                axis.getClass().getMethod("setGridColor", int.class).invoke(axis, 0xFF3D3D3D);
            } catch (Throwable ignored) {
            }
            try {
                axis.getClass().getMethod("setAxisLineColor", int.class).invoke(axis, 0xFF3D3D3D);
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private static void darkenAboutView(View view) {
        Drawable background = view.getBackground();
        if (view instanceof ViewGroup && background instanceof ColorDrawable
                && luminance(((ColorDrawable) background).getColor()) > 0.5) {
            view.setBackgroundColor(0xFF1E1E1E);
        }
        if (view instanceof Button) {
            // Theme buttons keep their light DayNight background; on the dark
            // page they need a dark ground and light text/icons.
            Button button = (Button) view;
            button.setBackgroundColor(0xFF262626);
            button.setTextColor(0xFFDEDEDE);
            for (Drawable drawable : button.getCompoundDrawables()) {
                if (drawable != null) {
                    drawable.mutate().setTint(0xFFDEDEDE);
                }
            }
        } else if (view instanceof TextView) {
            TextView textView = (TextView) view;
            if (luminance(textView.getCurrentTextColor()) < 0.1) {
                textView.setTextColor(0xFFDEDEDE);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                darkenAboutView(group.getChildAt(i));
            }
        }
    }

    public static Object addTrueBlackTheme(Context context, Object themes, String name) {
        try {
            Resources resources = context.getResources();
            String packageName = context.getPackageName();
            int styleId = resources.getIdentifier("CWAppTheme.TrueBlack", "style", packageName);
            if (styleId == 0) {
                styleId = resources.getIdentifier("CWAppTheme_TrueBlack", "style", packageName);
            }
            int titleId = resources.getIdentifier("app_theme_true_black", "string", packageName);
            if (styleId == 0 || titleId == 0 || themes == null) {
                return themes;
            }
            Class<?> descriptorClass = Class.forName("np1");
            Constructor<?> constructor =
                    descriptorClass.getConstructor(String.class, int.class, int.class);
            Object trueBlack = constructor.newInstance(name, styleId, titleId);

            int length = Array.getLength(themes);
            Object extended = Array.newInstance(descriptorClass, length + 1);
            System.arraycopy(themes, 0, extended, 0, length);
            Array.set(extended, length, trueBlack);
            return extended;
        } catch (Throwable ignored) {
            return themes;
        }
    }
}
