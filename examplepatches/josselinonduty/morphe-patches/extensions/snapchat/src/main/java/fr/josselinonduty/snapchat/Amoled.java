package fr.josselinonduty.snapchat;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.util.TypedValue;

/** Turns the greys of Snapchat's dark theme black. */
public final class Amoled {
    private Amoled() {}

    private static final int SURFACE = 0x121212;
    private static final int RAISED = 0x1E1E1E;

    private static volatile boolean dark;

    /** Hook: Snapchat has just set a theme on its main activity. */
    public static void applyTheme(Context context, Resources.Theme theme) {
        TypedValue value = new TypedValue();
        dark = theme.resolveAttribute(surfaceAttribute(context), value, true)
                && value.data == (0xFF000000 | SURFACE);
        if (!dark || !Features.isOn(Features.AMOLED)) return;
        int overlay = context.getResources()
                .getIdentifier("morphe_amoled", "style", context.getPackageName());
        if (overlay != 0) theme.applyStyle(overlay, true);
    }

    /**
     * Hook: a fill color of a Valdi background. Cards take the former page grey so that they still
     * stand out on black.
     */
    public static int fill(int color) {
        if (!dark || !Features.isOn(Features.AMOLED)) return color;
        int alpha = color & 0xFF000000;
        switch (color & 0xFFFFFF) {
            case SURFACE:
                return alpha;
            case RAISED:
                return alpha | SURFACE;
            default:
                return color;
        }
    }

    /** A theme attribute that is SURFACE in the dark theme only, found at patch time. */
    private static int surfaceAttribute(Context context) {
        try {
            return context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA)
                    .metaData
                    .getInt("fr.josselinonduty.snapchat.amoled.attribute");
        } catch (PackageManager.NameNotFoundException error) {
            return 0;
        }
    }
}
