package app.mapsvoice.extension.maps.byd;

import android.content.Context;
import android.os.Build;

import java.util.regex.Pattern;

/** What the BYD patches for Google Maps Automotive need to know about the head unit. */
final class BydCar {
    private static volatile Context app;

    private BydCar() {
    }

    /** A BYD head unit (DiLink): its maker, brand or model begins with BYD, in capitals or not. */
    private static final boolean BYD = Pattern.compile("^BYD", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE)
            .matcher(Build.MANUFACTURER + "\n" + Build.BRAND + "\n" + Build.MODEL).find();

    static boolean isByd() {
        return BYD;
    }

    /** DiLink 3 runs Android 10. */
    static boolean isDiLink3() {
        return isByd() && Build.VERSION.SDK_INT == 29;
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
