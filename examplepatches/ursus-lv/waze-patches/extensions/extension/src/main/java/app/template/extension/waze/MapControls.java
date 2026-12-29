package app.template.extension.waze;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * Draws the vehicle dropdown and the 2D/3D switch under the compass, one below the other.
 *
 * Both have the shape of Waze's own vehicle dropdown, and the width and background of the compass.
 *
 * Reflection is used because most of these names are minified and differ between Waze versions.
 * The names below are for Waze 5.29.5.0.
 */
@SuppressWarnings("unused")
public final class MapControls {
    private static final String TAG = "MapControls";

    /** Name of the resource package, which stays the same if the app's package name is changed. */
    private static final String RESOURCE_PACKAGE = "com.waze";

    /** ConfigManager, where c() returns the instance, e(key) reads a text and t(key, text) sets it. */
    private static final String CONFIG_MANAGER = "com.waze.ConfigManager";
    private static final String CONFIG_VALUES = "com.waze.config.ConfigValues";
    /** Kotlin's Function1. */
    private static final String FUNCTION1 = "g.h.a.l";
    /** b.a() returns an object of type a, where c(id, arguments) returns a text in Waze's language. */
    private static final String STRINGS = "com.waze.shared_infra.o.";
    /** Holds which quick settings page is open. c(page, origin) opens one. */
    private static final String QUICK_SETTINGS = "com.waze.settings.gr";

    /** The values that Waze's settings write, in the order of the options there. */
    private static final String[] VIEWS = {"3D manual", "AUTO", "2D"};
    private static final String[] VIEW_NAMES = {"THREE_D", "AUTO", "TWO_D"};
    /** The default, which Waze's settings also call "Auto". */
    private static final int AUTO = 1;

    private static final int COMPASS_DP = 56;
    /** The space that Waze leaves between buttons. */
    private static final int SPACE_DP = 8;
    private static final float BELOW_COMPASS_DP = COMPASS_DP + SPACE_DP;

    private static final int WIDTH_DP = COMPASS_DP;
    /** Same as Waze's vehicle dropdown. */
    private static final int HEIGHT_DP = 36;
    private static final int SIDE_DP = 5;
    private static final int ICON_DP = 32;
    private static final int TEXT_DP = 18;
    /** Same as the other map buttons. */
    private static final int SHADOW_DP = 3;

    // Any numbers that differ from each other. Compose uses them to tell the two cases apart.
    private static final int GROUP_SHOWN = 0x2D3D0001;
    private static final int GROUP_HIDDEN = 0x2D3D0002;

    private static Composables composables;
    private static boolean failed;

    private MapControls() {
    }

    /** The patch for the vehicle dropdown changes this to true. */
    static boolean hasVehicleDropdown() {
        return false;
    }

    /** The patch for the 2D/3D switch changes this to true. */
    static boolean hasMapView() {
        return false;
    }

    /** Stays the same until Waze is restarted, as below. */
    private static boolean showsMapView() {
        return hasMapView() && PatchSettings.isMapViewEnabled();
    }

    /** Stays the same until Waze is restarted, which Compose needs. */
    private static boolean showsVehicleDropdown() {
        return hasVehicleDropdown() && PatchSettings.isVehicleDropdownEnabled();
    }

    /** Called by the patch when Waze decides whether to show its own dropdown. */
    public static boolean replacesVehicleDropdown() {
        return showsVehicleDropdown() && prepare();
    }

    /**
     * Called by the patch after Waze draws the compass, with the same values. The compass is null
     * if it is turned off in Waze's settings. This is for where Waze stacks its buttons in a column.
     */
    public static void drawInColumn(
            Object compass, Object modifier, boolean visible, int unused, Object composer, int flags) {
        draw(modifier, visible, false, 0, composer);
    }

    /** As above, for where Waze places the compass at a fixed position. */
    public static void drawBelow(
            Object compass, Object modifier, boolean visible, int unused, Object composer, int flags) {
        draw(modifier, visible, false, compass == null ? 0 : BELOW_COMPASS_DP, composer);
    }

    /** As above, for code that also runs in portrait, where Waze draws the compass elsewhere. */
    public static void drawBelowInLandscape(
            Object compass, Object modifier, boolean visible, int unused, Object composer, int flags) {
        draw(modifier, visible, true, compass == null ? 0 : BELOW_COMPASS_DP, composer);
    }

    /** Everything that can go wrong is done here, before anything is drawn. */
    private static synchronized boolean prepare() {
        if (failed) return false;
        try {
            if (composables == null) composables = new Composables();
            return true;
        } catch (Throwable t) {
            failed = true;
            Log.e(TAG, "Could not add the map controls", t);
            return false;
        }
    }

    private static void draw(
            Object modifier, boolean visible, boolean onlyLandscape, float top, Object composer) {
        if (!showsVehicleDropdown() && !showsMapView()) return;
        if (!prepare()) return;
        try {
            composables.draw(modifier, visible, onlyLandscape, top, composer);
        } catch (InvocationTargetException e) {
            // Compose can't continue after a failure halfway, and uses some exceptions itself.
            if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
            if (e.getCause() instanceof Error) throw (Error) e.getCause();
            throw new IllegalStateException(e.getCause());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** The parts of Compose and Waze that draw the controls. */
    private static final class Composables {
        private final Method startGroup;
        private final Method endGroup;
        private final Method consume;
        private final Object localConfiguration;
        private final Method collectAsState;
        private final Method stateValue;
        private final Method padding;
        private final Method androidView;
        private final Method colors;
        private final Method backgroundColor;
        private final Method textColor;

        private final Object vehicleFlow;
        private final Object viewFlow;
        private final Object factory;
        /** Always the same object for the same content, so Compose only updates after a change. */
        private final Map<String, Object> updates = new HashMap<>();

        Composables() throws Exception {
            Class<?> composer = Class.forName("androidx.compose.runtime.Composer");
            startGroup = composer.getMethod("startReplaceGroup", int.class);
            endGroup = composer.getMethod("endReplaceGroup");
            consume = composer.getMethod(
                    "consume", Class.forName("androidx.compose.runtime.CompositionLocal"));
            localConfiguration = Class
                    .forName("androidx.compose.ui.platform.AndroidCompositionLocals_androidKt")
                    .getMethod("getLocalConfiguration").invoke(null);

            // StateFlow, CoroutineContext.
            collectAsState = Class.forName("androidx.compose.runtime.SnapshotStateKt").getMethod(
                    "collectAsState",
                    Class.forName("kotlinx.coroutines.b.cd"),
                    Class.forName("g.d.k"),
                    Class.forName("androidx.compose.runtime.SnapshotMutationPolicy"),
                    composer, int.class, int.class);
            stateValue = Class.forName("androidx.compose.runtime.State").getMethod("getValue");

            Class<?> modifier = Class.forName("androidx.compose.ui.Modifier");
            padding = Class.forName("androidx.compose.foundation.layout.PaddingKt").getMethod(
                    "padding-qDBjuR0$default", modifier, float.class, float.class, float.class,
                    float.class, int.class, Object.class);

            Class<?> function = Class.forName(FUNCTION1);
            androidView = Class.forName("androidx.compose.ui.viewinterop.AndroidView_androidKt")
                    .getMethod("AndroidView", function, modifier, function, composer,
                            int.class, int.class);

            // The colors of Waze's current theme, light or dark.
            colors = Class.forName("com.waze.uid.r").getMethod("d", composer);
            // The background of the compass and the other buttons.
            backgroundColor = colors.getReturnType().getMethod("j");
            textColor = colors.getReturnType().getMethod("o");

            vehicleFlow = showsVehicleDropdown()
                    ? flowOf("CONFIG_VALUE_ROUTING_VEHICLE_TYPE_CHOICE") : null;
            viewFlow = showsMapView() ? flowOf("CONFIG_VALUE_MAP_PERSPECTIVE") : null;
            // Fail here if anything that the controls show is missing.
            if (vehicleFlow != null) {
                for (String vehicle : new String[]{"PRIVATE", "TAXI", "MOTORCYCLE"}) {
                    resource(iconName(vehicle), "drawable");
                }
                text("VEHICLE_TYPE");
            }
            if (viewFlow != null) {
                for (String name : VIEW_NAMES) text(name);
                text("MAP_CAMERA_TYPE");
            }

            boolean vehicleShown = vehicleFlow != null;
            boolean viewShown = viewFlow != null;
            factory = function(context -> new Controls((Context) context, vehicleShown, viewShown));
        }

        private static Object flowOf(String key) throws Exception {
            Object config = configKey(key);
            return config.getClass().getMethod("l").invoke(config);
        }

        void draw(Object modifier, boolean visible, boolean onlyLandscape, float top, Object composer)
                throws Exception {
            boolean shown = visible;
            if (onlyLandscape) {
                Configuration configuration =
                        (Configuration) consume.invoke(composer, localConfiguration);
                shown &= configuration.orientation == Configuration.ORIENTATION_LANDSCAPE;
            }
            startGroup.invoke(composer, shown ? GROUP_SHOWN : GROUP_HIDDEN);
            if (shown) {
                // These also change when something is changed in Waze's settings.
                String vehicle = vehicleFlow == null ? "" : valueOf(vehicleFlow, composer);
                int view = viewFlow == null ? AUTO : optionOf(valueOf(viewFlow, composer));
                Object theme = colors.invoke(null, composer);
                int background = argb(backgroundColor.invoke(theme));
                int foreground = argb(textColor.invoke(theme));

                String content = vehicle + " " + view + " " + background + " " + foreground;
                Object update = updates.get(content);
                if (update == null) {
                    update = function(controls -> ((Controls) controls)
                            .show(vehicle, view, background, foreground));
                    updates.put(content, update);
                }
                // 13: use the default values for all sides except the top.
                Object placed = top == 0 ? modifier
                        : padding.invoke(null, modifier, 0f, top, 0f, 0f, 13, null);
                androidView.invoke(null, factory, placed, update, composer, 0, 0);
            }
            endGroup.invoke(composer);
        }

        private String valueOf(Object flow, Object composer) throws Exception {
            // 3: use the default values for the second and third parameter.
            return String.valueOf(stateValue.invoke(
                    collectAsState.invoke(null, flow, null, null, composer, 0, 3)));
        }

        /** Compose keeps the ARGB value of a color in the upper half of a long. */
        private static int argb(Object color) {
            return (int) ((long) color >>> 32);
        }
    }

    private interface Function1 {
        Object call(Object argument) throws Exception;
    }

    private static Object function(Function1 action) throws Exception {
        Class<?> type = Class.forName(FUNCTION1);
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "invoke":
                    return action.call(args[0]);
                case "equals":
                    return proxy == args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "MapControls.Function1";
                default:
                    return null;
            }
        };
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }

    /** The controls, from top to bottom. */
    @SuppressLint("ViewConstructor")
    private static final class Controls extends LinearLayout {
        // Null if not shown.
        private ImageView vehicleIcon;
        private TextView viewName;

        Controls(Context context, boolean vehicleShown, boolean viewShown) throws Exception {
            super(context);
            setOrientation(VERTICAL);
            // Do not cut off the shadows.
            setClipChildren(false);

            if (vehicleShown) {
                vehicleIcon = new ImageView(context);
                addPill(view -> openVehicleChoice()).addView(vehicleIcon, new FrameLayout.LayoutParams(
                        dp(ICON_DP), dp(ICON_DP), Gravity.CENTER));
            }
            if (viewShown) {
                viewName = new TextView(context);
                viewName.setTypeface(Typeface.DEFAULT_BOLD);
                viewName.setSingleLine();
                viewName.setGravity(Gravity.CENTER);
                viewName.setIncludeFontPadding(false);
                addPill(view -> selectNextView()).addView(viewName, new FrameLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            }
        }

        private FrameLayout addPill(OnClickListener action) {
            FrameLayout pill = new FrameLayout(getContext());
            pill.setPadding(dp(SIDE_DP), 0, dp(SIDE_DP), 0);
            GradientDrawable background = new GradientDrawable();
            background.setCornerRadius(dp(HEIGHT_DP) / 2f);
            pill.setBackground(background);
            pill.setElevation(dp(SHADOW_DP));

            // The space below also reacts to a tap, because the pill itself is not very high.
            FrameLayout tapArea = new FrameLayout(getContext());
            tapArea.setPadding(0, 0, 0, dp(SPACE_DP));
            tapArea.setClipToPadding(false);
            tapArea.setClipChildren(false);
            tapArea.setOnClickListener(action);
            tapArea.addView(pill, new FrameLayout.LayoutParams(dp(WIDTH_DP), dp(HEIGHT_DP)));
            addView(tapArea, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
            return pill;
        }

        Object show(String vehicle, int view, int background, int foreground) throws Exception {
            try {
                if (vehicleIcon != null) {
                    vehicleIcon.setImageResource(resource(iconName(vehicle), "drawable"));
                    colorPill(vehicleIcon, background, text("VEHICLE_TYPE"));
                }
                if (viewName != null) {
                    String name = text(VIEW_NAMES[view]);
                    viewName.setText(name);
                    viewName.setTextColor(foreground);
                    fitText(viewName, name);
                    colorPill(viewName, background, text("MAP_CAMERA_TYPE") + ": " + name);
                }
            } catch (Exception e) {
                Log.e(TAG, "Could not update the map controls", e);
            }
            return WazeTypes.unit();
        }

        private static void colorPill(View content, int background, String description) {
            View pill = (View) content.getParent();
            ((GradientDrawable) pill.getBackground()).setColor(background);
            ((View) pill.getParent()).setContentDescription(description);
        }

        /** "Auto" is longer in some languages, and the width must stay the same. */
        private void fitText(TextView view, String text) {
            float size = dp(TEXT_DP);
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
            float width = view.getPaint().measureText(text);
            float available = dp(WIDTH_DP - 2 * SIDE_DP);
            if (width > available) {
                view.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * available / width * 0.98f);
            }
        }

        private int dp(int value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }
    }

    private static void openVehicleChoice() {
        try {
            Class.forName(QUICK_SETTINGS).getMethod("c", String.class, String.class)
                    .invoke(null, "quick_navigation", "MAP");
        } catch (Throwable t) {
            Log.e(TAG, "Could not open the vehicle choice", t);
        }
    }

    private static void selectNextView() {
        try {
            Object manager = Class.forName(CONFIG_MANAGER).getMethod("c").invoke(null);
            Object key = configKey("CONFIG_VALUE_MAP_PERSPECTIVE");
            Object view = manager.getClass().getMethod("e", key.getClass()).invoke(manager, key);
            manager.getClass().getMethod("t", key.getClass(), String.class)
                    .invoke(manager, key, VIEWS[(optionOf(view) + 1) % VIEWS.length]);
        } catch (Throwable t) {
            Log.e(TAG, "Could not switch the map view", t);
        }
    }

    private static int optionOf(Object view) {
        for (int i = 0; i < VIEWS.length; i++) {
            if (VIEWS[i].equals(view)) return i;
        }
        return AUTO;
    }

    /** The icons that Waze shows on the route overview screen. */
    private static String iconName(String vehicle) {
        switch (vehicle) {
            case "TAXI":
                return "t2_type_taxi_active";
            case "MOTORCYCLE":
                return "t2_type_motorbike_active";
            default:
                // Waze also shows a car when the type is not known.
                return "t2_type_car_active";
        }
    }

    private static Object configKey(String name) throws Exception {
        return Class.forName(CONFIG_VALUES).getField(name).get(null);
    }

    @SuppressLint("DiscouragedApi")
    private static int resource(String name, String type) throws Exception {
        int id = ThemePacks.application().getResources()
                .getIdentifier(name, type, RESOURCE_PACKAGE);
        if (id == 0) throw new Resources.NotFoundException(name);
        return id;
    }

    /** Waze's texts do not follow the phone's language, but the one chosen in Waze. */
    private static String text(String name) throws Exception {
        Object strings = Class.forName(STRINGS + "b").getMethod("a").invoke(null);
        return (String) Class.forName(STRINGS + "a").getMethod("c", int.class, Object[].class)
                .invoke(strings, resource(name, "string"), new Object[0]);
    }
}
