package app.dutchpharaoh.extension.gearslip;

import android.util.Log;

import java.util.Collections;
import java.util.List;

/**
 * The navigation template should show a step's lanes image, which takes priority over its lane list
 * (that list is meant for clusters and HUDs). Gearslip draws the list and uses the image only without
 * one. Waze sends a single placeholder lane in the list, so the lanes are hidden when there is an image.
 */
@SuppressWarnings("unused")
public final class LanesImagePatch {
    private LanesImagePatch() {
    }

    /** The last icon an app sent per maneuver type. */
    private static final java.util.Map<Integer, Object> lastIcons = new java.util.HashMap<>();

    /**
     * The maneuver's icon. Waze leaves the icon out once its lanes image starts, some 400 m before
     * the turn: the maneuver's earlier icon is kept then.
     */
    public static Object maneuverIcon(Object maneuver) {
        try {
            Object icon = maneuver.getClass().getMethod("getIcon").invoke(maneuver);
            int type = (Integer) maneuver.getClass().getMethod("getType").invoke(maneuver);
            if (icon != null) {
                lastIcons.put(type, icon);
                return icon;
            }
            return lastIcons.get(type);
        } catch (Throwable t) {
            Log.e("DutchPharaoh", "maneuverIcon", t);
            return null;
        }
    }

    /** @param step an androidx.car.app.navigation.model.Step */
    public static List<?> lanes(Object step) {
        try {
            if (step.getClass().getMethod("getLanesImage").invoke(step) != null) return Collections.emptyList();
            return (List<?>) step.getClass().getMethod("getLanes").invoke(step);
        } catch (Throwable t) {
            Log.e("DutchPharaoh", "lanes", t);
            return Collections.emptyList();
        }
    }
}
