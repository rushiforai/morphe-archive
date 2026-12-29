package app.yair.extension.runcam;

import android.os.Build;

import java.util.Map;

/**
 * Lets the app search for the camera over Bluetooth without the location permission.
 *
 * The app starts its search with the flutter_blue_plus option "use location" on. The plugin then asks Android for
 * location first, and gives up when that is denied. Android 12 and newer don't need location for a Bluetooth search
 * (the manifest promises it isn't used for that), so the option is turned off before the plugin reads it.
 * Android 11 and older do need it, so nothing is changed there.
 */
@SuppressWarnings("unused")
public final class BluetoothSearch {
    private static final String[] LOCATION_OPTIONS = {"android_uses_fine_location", "android_check_location_services"};

    private BluetoothSearch() {
    }

    /** flutter_blue_plus onMethodCall(), before the plugin handles the request. */
    @SuppressWarnings("unchecked")
    public static void withoutLocation(Object methodCall) {
        try {
            if (Build.VERSION.SDK_INT < 31 || !"startScan".equals(FlutterCall.method(methodCall))) return;
            Object arguments = methodCall.getClass().getField("arguments").get(methodCall);
            if (!(arguments instanceof Map)) return;
            Map<String, Object> options = (Map<String, Object>) arguments;
            for (String option : LOCATION_OPTIONS) {
                if (Boolean.TRUE.equals(options.get(option))) options.put(option, Boolean.FALSE);
            }
        } catch (Throwable error) {
            ConnectionLog.add("Bluetooth: couldn't turn off the location request (" + error + ")");
        }
    }
}
