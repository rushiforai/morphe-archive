package app.dutchpharaoh.extension.gearslip;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rearranges Waze's map buttons in Gearslip so they don't cover Waze's own trip bar
 * on the right edge of the map.
 *
 * <ul>
 *   <li>The report button (the only map action Waze flags as primary) moves to the front
 *       of the top row, left of search.</li>
 *   <li>The pan button is dropped. Dragging the map still works.</li>
 *   <li>The remaining map buttons (zoom, and while zooming: zoom in, zoom out, re-centre)
 *       move to the bottom of the right edge.</li>
 *   <li>With the "Waze hide sound button" patch: the sound button goes, and its place at the
 *       right end of the top row stays empty, so the trip bar can start in that corner. In
 *       split screen the three-dots button the top row folds behind moves one place left.</li>
 * </ul>
 *
 * Other apps are left as they are. Gearslip's model classes are reached by reflection,
 * so a mismatch leaves Gearslip's own layout in place.
 *
 * Called from bytecode added by the "Waze map buttons" patch.
 */
@SuppressWarnings("unused")
public final class WazeMapControlsPatch {
    private static final String WAZE_PACKAGE = "com.waze";

    /** androidx.car.app.model.Action.TYPE_PAN */
    private static final int TYPE_PAN = 0x10004;
    /** androidx.car.app.model.Action.FLAG_PRIMARY */
    private static final int FLAG_PRIMARY = 1;

    /** Gearslip's ICON_BUTTON_SIZE (54 dp) plus the 8 dp between the buttons of a row. */
    private static final float BUTTON_SLOT_DP = 54f + 8f;

    private static boolean waze;
    private static boolean hideSound;

    /** Icon resource id to whether it is one of Waze's sound icons. */
    private static final Map<Integer, Boolean> SOUND_ICONS = new HashMap<>();

    private static Constructor<?> stripBuilder;
    private static Method addAction;
    private static Method build;
    private static Object fillMaxHeight;
    private static Method then;
    private static Object spaceBetween;
    private static Method padding;
    private static Object modifierCompanion;

    /** GsIconButton's defaults mask: the bit of its Modifier parameter (the fourth). */
    private static final int MODIFIER_DEFAULT_BIT = 1 << 3;

    private WazeMapControlsPatch() {
    }

    /**
     * @param connection Gearslip's CarAppConnection for the app these buttons belong to.
     */
    public static void setConnection(Object connection) {
        waze = false;
        if (connection == null) return;
        try {
            Object component = field(connection, "component");
            if (component == null) return;
            Object packageName = component.getClass().getMethod("getPackageName").invoke(component);
            waze = WAZE_PACKAGE.equals(packageName);
        } catch (Throwable ignored) {
        }
    }

    /** Called by the "Waze hide sound button" patch. */
    public static void enableHideSound() {
        hideSound = true;
    }

    /**
     * @return The top row with Waze's report button in front and, with "Waze hide sound button",
     * without the sound button; or {@code top}.
     */
    public static Object top(Object top, Object map) {
        if (!waze) return top;
        try {
            boolean changed = false;
            List<Object> row = new ArrayList<>();
            if (map != null) {
                for (Object action : actions(map)) {
                    if (type(action) != TYPE_PAN && (flags(action) & FLAG_PRIMARY) != 0) {
                        row.add(action);
                        changed = true;
                    }
                }
            }
            if (top != null) {
                for (Object action : actions(top)) {
                    if (hideSound && isSound(action)) {
                        changed = true;
                        continue;
                    }
                    row.add(action);
                }
            }
            if (!changed) return top;
            return row.isEmpty() ? null : strip(row);
        } catch (Throwable t) {
            return top;
        }
    }

    /**
     * @return The top row's modifier, with the sound button's place kept free at its right end
     * for Waze with "Waze hide sound button", so the other buttons stay where they were.
     */
    public static Object topRowModifier(Object modifier) {
        if (!waze || !hideSound || modifier == null) return modifier;
        try {
            if (padding == null) {
                Class<?> modifierClass = Class.forName("androidx.compose.ui.Modifier");
                padding = Class.forName("androidx.compose.foundation.layout.OffsetKt").getMethod(
                        "padding-qDBjuR0", modifierClass, float.class, float.class, float.class, float.class);
            }
            return padding.invoke(null, modifier, 0f, 0f, BUTTON_SLOT_DP, 0f);
        } catch (Throwable t) {
            return modifier;
        }
    }

    /**
     * @return The modifier for the three-dots button that the app's buttons fold behind in split
     * screen: for Waze with "Waze hide sound button", with the same free place at its right as the
     * top row in full screen, so the trip bar can start in that corner. Otherwise null, so the
     * button keeps its default modifier.
     */
    public static Object moreButtonModifier() {
        if (!waze || !hideSound) return null;
        try {
            if (padding == null) {
                Class<?> modifierClass = Class.forName("androidx.compose.ui.Modifier");
                padding = Class.forName("androidx.compose.foundation.layout.OffsetKt").getMethod(
                        "padding-qDBjuR0", modifierClass, float.class, float.class, float.class, float.class);
            }
            if (modifierCompanion == null) {
                modifierCompanion = Class.forName("androidx.compose.ui.Modifier$Companion")
                        .getField("$$INSTANCE").get(null);
            }
            return padding.invoke(null, modifierCompanion, 0f, 0f, BUTTON_SLOT_DP, 0f);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * @return The three-dots button's defaults mask: with its modifier no longer left at the
     * default when {@link #moreButtonModifier()} gave one.
     */
    public static int moreButtonDefaults(Object modifier, int defaults) {
        return modifier == null ? defaults : defaults & ~MODIFIER_DEFAULT_BIT;
    }

    /**
     * Called by GsIconButton where it picks its modifier. Gearslip's build drops the button's own
     * modifier and always takes Modifier.Companion there, because no Gearslip call passes one.
     *
     * @param current The modifier GsIconButton picked.
     * @param passed  The modifier its caller passed, or null.
     * @return {@code passed} when there is one, else {@code current}, else Modifier.Companion.
     */
    public static Object iconButtonModifier(Object current, Object passed) {
        if (passed != null) return passed;
        if (current != null) return current;
        try {
            if (modifierCompanion == null) {
                modifierCompanion = Class.forName("androidx.compose.ui.Modifier$Companion")
                        .getField("$$INSTANCE").get(null);
            }
        } catch (Throwable ignored) {
        }
        return modifierCompanion;
    }

    /** Whether the action shows one of Waze's sound icons (on, off, alerts only). */
    private static boolean isSound(Object action) {
        try {
            Object carIcon = action.getClass().getMethod("getIcon").invoke(action);
            if (carIcon == null) return false;
            Object icon = carIcon.getClass().getMethod("getIcon").invoke(carIcon);
            if (icon == null) return false;
            int resId = ((Number) icon.getClass().getMethod("getResId").invoke(icon)).intValue();

            synchronized (SOUND_ICONS) {
                Boolean known = SOUND_ICONS.get(resId);
                if (known != null) return known;
            }

            String resPackage = (String) icon.getClass().getMethod("getResPackage").invoke(icon);
            if (resPackage == null) resPackage = WAZE_PACKAGE;
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            Object packageManager = application.getClass().getMethod("getPackageManager").invoke(application);
            Object resources = packageManager.getClass()
                    .getMethod("getResourcesForApplication", String.class).invoke(packageManager, resPackage);
            String name = (String) resources.getClass()
                    .getMethod("getResourceEntryName", int.class).invoke(resources, resId);

            // Waze 5.27: car_lib_icon_outline_sound_on/off/alerts_only_24px.
            boolean sound = name != null && name.contains("sound");
            synchronized (SOUND_ICONS) {
                SOUND_ICONS.put(resId, sound);
            }
            return sound;
        } catch (Throwable t) {
            // Not a resource icon, or its name can't be read: keep the button.
            return false;
        }
    }

    /**
     * @return Waze's map buttons without pan and report, or {@code map}.
     */
    public static Object map(Object map) {
        if (!waze || map == null) return map;
        try {
            List<Object> rest = new ArrayList<>();
            for (Object action : actions(map)) {
                if (type(action) != TYPE_PAN && (flags(action) & FLAG_PRIMARY) == 0) rest.add(action);
            }
            return rest.isEmpty() ? null : strip(rest);
        } catch (Throwable t) {
            return map;
        }
    }

    /**
     * @return {@code modifier} filling the map's full height for Waze, so the
     * map buttons can sit at the bottom.
     */
    public static Object modifier(Object modifier) {
        if (!waze || modifier == null) return modifier;
        try {
            if (then == null) {
                Class<?> modifierClass = Class.forName("androidx.compose.ui.Modifier");
                then = modifierClass.getMethod("then", modifierClass);
                fillMaxHeight = Class.forName("androidx.compose.foundation.layout.SizeKt")
                        .getField("FillWholeMaxHeight").get(null);
            }
            return then.invoke(modifier, fillMaxHeight);
        } catch (Throwable t) {
            return modifier;
        }
    }

    /**
     * @return Space-between for Waze: the top row at the top, the map buttons at the bottom.
     */
    public static Object arrangement(Object arrangement) {
        if (!waze) return arrangement;
        try {
            if (spaceBetween == null) {
                spaceBetween = Class.forName("androidx.compose.foundation.layout.OffsetKt")
                        .getField("SpaceBetween").get(null);
            }
            return spaceBetween;
        } catch (Throwable t) {
            return arrangement;
        }
    }

    private static List<?> actions(Object strip) throws ReflectiveOperationException {
        Object actions = strip.getClass().getMethod("getActions").invoke(strip);
        return actions instanceof List ? (List<?>) actions : new ArrayList<>();
    }

    private static int type(Object action) throws ReflectiveOperationException {
        return ((Number) action.getClass().getMethod("getType").invoke(action)).intValue();
    }

    private static int flags(Object action) throws ReflectiveOperationException {
        return ((Number) action.getClass().getMethod("getFlags").invoke(action)).intValue();
    }

    private static Object strip(List<Object> actions) throws ReflectiveOperationException {
        if (stripBuilder == null) {
            Class<?> builderClass = Class.forName("androidx.car.app.model.ActionStrip$Builder");
            Class<?> actionClass = Class.forName("androidx.car.app.model.Action");
            stripBuilder = builderClass.getConstructor();
            addAction = builderClass.getMethod("addAction", actionClass);
            build = builderClass.getMethod("build");
        }
        Object builder = stripBuilder.newInstance();
        for (Object action : actions) addAction.invoke(builder, action);
        return build.invoke(builder);
    }

    private static Object field(Object instance, String name) throws ReflectiveOperationException {
        Class<?> type = instance.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(instance);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
