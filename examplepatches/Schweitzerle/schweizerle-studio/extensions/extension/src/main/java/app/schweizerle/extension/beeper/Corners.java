package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;

/** Scales the corner radii of the app. Called for every corner, so the factor is read only once. */
@SuppressWarnings("unused")
public final class Corners {

    private static final float UNSET = -1f;

    private static volatile float factor = UNSET;

    static void resetSettings() {
        factor = UNSET;
    }

    private Corners() {
    }

    /** The corner factor of the settings, for corners the patch draws itself. */
    static float factor() {
        float current = factor;
        return current == UNSET ? loadFactor() : current;
    }

    public static float scale(float radiusPx) {
        float current = factor;
        if (current == UNSET) {
            current = loadFactor();
        }
        return radiusPx * current;
    }

    private static float loadFactor() {
        Host.ensureTracking();
        SharedPreferences preferences = PatchSettings.preferences();
        if (preferences == null) {
            // Too early for a Context. Leave the factor unset so the next call tries again.
            return PatchSettings.DEFAULT_CORNER_SCALE;
        }
        float loaded = preferences.getFloat(PatchSettings.KEY_CORNER_SCALE, PatchSettings.DEFAULT_CORNER_SCALE);
        factor = loaded;
        return loaded;
    }
}
