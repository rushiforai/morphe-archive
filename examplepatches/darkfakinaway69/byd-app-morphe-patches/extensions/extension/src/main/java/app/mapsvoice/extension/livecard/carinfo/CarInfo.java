package app.mapsvoice.extension.livecard.carinfo;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

/**
 * "Live card: Car info": the car's battery, fuel, fuel use, distance, doors, windows and tyres, read from the BYD
 * Destroyer Services app (its CarApi, API 4; read only). The user allows Maps there once.
 * <p>
 * Logcat tag: {@code MapsCarInfo}.
 */
public final class CarInfo {
    static final String TAG = "MapsCarInfo";
    public static final String TITLE = "Car info";
    /** Whether the card may appear (in the Live cards' preferences). Off until turned on, like the music cards. */
    public static final String KEY = "card_shown_car_info";

    static final String SERVICES = "com.gil.byd.destroyer.services";
    private static final Uri PROVIDER = Uri.parse("content://" + SERVICES + ".car");
    private static final String REQUEST_ACCESS = SERVICES + ".action.REQUEST_ACCESS";
    /** The first API with get_car_info. */
    private static final int API = 4;

    private CarInfo() {
    }

    /** Turned on by the patch: this Maps has the card. */
    public static boolean patched() {
        return false;
    }

    /** The card is in this Maps and turned on. */
    public static boolean on(SharedPreferences preferences) {
        return patched() && preferences.getBoolean(KEY, false);
    }

    /**
     * Reads the car, for the card: "status" (ok, missing, old, off, not_allowed, unavailable, error) and, with ok,
     * "car" (the app's reply as it is) and "info" (what {@link #info} gives). Not on the main thread: it waits for the other app.
     */
    static Bundle read(Context context) {
        Bundle result = new Bundle();
        String status;
        try {
            if (context.getPackageManager().resolveContentProvider(PROVIDER.getAuthority(), 0) == null) {
                status = "missing";
            } else {
                Bundle car = call(context, "get_car_info");
                status = car == null ? "error" : car.getBoolean("ok") ? "ok" : reason(context, car.getString("error"));
                if ("ok".equals(status)) {
                    theme = car.getString("theme");
                    result.putBundle("car", car);
                    result.putBundle("info", infoSometimes(context));
                }
            }
        } catch (Throwable error) {
            Log.w(TAG, "could not read the car", error);
            status = "error";
        }
        result.putString("status", status);
        return result;
    }

    /** The colours chosen in BYD Destroyer Services, from the last reading; null until then (or from an older app). */
    static volatile String theme;

    private static Bundle known;
    private static long knownAt;

    /** {@link #info}, asked again only every half minute while the card reads every 2 s: the car picked there seldom changes. */
    private static synchronized Bundle infoSometimes(Context context) {
        long now = android.os.SystemClock.elapsedRealtime();
        if (known == null || now - knownAt > 30_000) {
            known = info(context);
            knownAt = now;
        }
        return known;
    }

    /** Which car it is, by BYD Destroyer Services ("car_model", "car_trim", "has_sunroof"…), or null. Needs no access there. Not on the main thread. */
    static Bundle info(Context context) {
        try {
            return call(context, "info");
        } catch (Throwable missing) {   // the app isn't installed
            return null;
        }
    }

    private static String reason(Context context, String error) {
        if (error == null) return "error";
        switch (error) {
            case "unknown_method":
                return "old";
            case "not_allowed":
                // An older app also says this before it looks at the method: don't ask for access it can't use.
                Bundle info = call(context, "info");
                return info != null && info.getInt("api") < API ? "old" : "not_allowed";
            case "off":
            case "unavailable":
                return error;
            default:
                return "error";
        }
    }

    private static Bundle call(Context context, String method) {
        return context.getContentResolver().call(PROVIDER, method, null, null);
    }

    /** Asks for access (not on the main thread), then opens the app's screen where the user allows it. */
    static void requestAccess(Context context) {
        try {
            call(context, "request_access");
        } catch (Throwable error) {
            Log.w(TAG, "could not ask for access", error);
        }
        open(context, new Intent(REQUEST_ACCESS).setPackage(SERVICES));
    }

    static void openApp(Context context) {
        open(context, context.getPackageManager().getLaunchIntentForPackage(SERVICES));
    }

    private static void open(Context context, Intent intent) {
        try {
            if (intent != null) context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable error) {
            Log.w(TAG, "could not open BYD Destroyer Services", error);
        }
    }
}
