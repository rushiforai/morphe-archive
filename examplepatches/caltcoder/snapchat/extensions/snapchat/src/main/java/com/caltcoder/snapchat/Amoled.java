package com.caltcoder.snapchat;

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

    public static void applyTheme(Context context, Resources.Theme theme) {
        TypedValue value = new TypedValue();
        dark = theme.resolveAttribute(surfaceAttribute(context), value, true)
                && value.data == (0xFF000000 | SURFACE);
        if (!dark || !Features.isOn(Features.AMOLED)) return;
        int overlay = context.getResources()
                .getIdentifier("morphe_amoled", "style", context.getPackageName());
        if (overlay != 0) theme.applyStyle(overlay, true);
    }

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

    private static int surfaceAttribute(Context context) {
        try {
            return context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA)
                    .metaData
                    .getInt("com.caltcoder.snapchat.amoled.attribute");
        } catch (PackageManager.NameNotFoundException error) {
            return 0;
        }
    }
}
