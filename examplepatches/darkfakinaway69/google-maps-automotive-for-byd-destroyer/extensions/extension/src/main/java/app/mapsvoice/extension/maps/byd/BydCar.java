package app.mapsvoice.extension.maps.byd;

import android.content.Context;
import android.os.Build;

/** What the BYD patches for Google Maps Automotive need to know about the head unit. */
final class BydCar {
    private static volatile Context app;

    private BydCar() {
    }

    /** A BYD head unit (DiLink): BYD in the maker, brand or model. */
    static boolean isByd() {
        return startsWithByd(Build.MANUFACTURER) || startsWithByd(Build.BRAND) || startsWithByd(Build.MODEL);
    }

    /** DiLink 3 runs Android 10. */
    static boolean isDiLink3() {
        return isByd() && Build.VERSION.SDK_INT == 29;
    }

    private static boolean startsWithByd(String value) {
        return value != null && value.regionMatches(true, 0, "BYD", 0, 3);
    }

    /** The app's context, from any thread, without a hook in Maps' Application. */
    static Context context() {
        Context c = app;
        if (c != null) return c;
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (application instanceof Context) {
                c = ((Context) application).getApplicationContext();
                app = c;
            }
        } catch (Throwable ignored) {
        }
        return c;
    }
}
