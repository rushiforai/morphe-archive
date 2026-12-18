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
