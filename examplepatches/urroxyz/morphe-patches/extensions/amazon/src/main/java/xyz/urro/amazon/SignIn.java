package xyz.urro.amazon;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.UserHandle;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Keeps Amazon's account library (MAP) working in a renamed copy of the app.
 *
 * The library uses the package name for two things: finding its own components on the phone, which needs
 * the new name, and telling Amazon which app is signing in, which needs the original one. Only the second
 * is changed here, and only where the value is exactly this app's own name. Nothing is read, stored or logged.
 */
public final class SignIn {
    /** Request fields that name the app. Other fields, including every credential, pass through untouched. */
    private static final Set<String> APP_NAME_FIELDS = new HashSet<>(Arrays.asList(
        "app_name", "package", "ApplicationName", "appIdentifier", "platformIdentifier",
        "token_app_id", "calling_package_name", "appType"));

    private SignIn() {}

    /** The patch replaces this body with the package name of the unpatched app. */
    private static String originalPackageName() {
        return "";
    }

    private static String installedPackageName() {
        String process = Application.getProcessName();
        int suffix = process.indexOf(':');
        return suffix < 0 ? process : process.substring(0, suffix);
    }

    /** The name to report for {@code name}: the original one if it is this app, otherwise unchanged. */
    public static String reportedName(String name) {
        return name != null && name.equals(installedPackageName()) ? originalPackageName() : name;
    }

    public static String field(String key, String value) {
        return APP_NAME_FIELDS.contains(key) ? reportedName(value) : value;
    }

    private static Object field(String key, Object value) {
        return value instanceof String ? field(key, (String) value) : value;
    }

    public static JSONObject put(JSONObject json, String key, Object value) throws JSONException {
        return json.put(key, field(key, value));
    }

    public static JSONObject putOpt(JSONObject json, String key, Object value) throws JSONException {
        return json.putOpt(key, field(key, value));
    }

    /**
     * MAP only lets holders of a permission receive its "account added" broadcasts, and names that permission
     * in code. Renaming the app renames the permission it holds, so without this the app never hears about
     * its own sign-in.
     */
    private static String heldPermission(Context context, String name) {
        if (name == null || context.checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED) return name;
        try {
            PackageInfo own = context.getPackageManager()
                .getPackageInfo(context.getPackageName(), PackageManager.GET_PERMISSIONS);
            if (own.requestedPermissions != null) for (String held : own.requestedPermissions) {
                if ((held.endsWith("_" + name) || held.endsWith("." + name))
                    && context.checkSelfPermission(held) == PackageManager.PERMISSION_GRANTED) return held;
            }
        } catch (PackageManager.NameNotFoundException ignored) {
            // An app can always look itself up.
        }
        return name;
    }

    public static void sendBroadcast(Context context, Intent intent, String permission) {
        context.sendBroadcast(intent, heldPermission(context, permission));
    }

    public static void sendBroadcastAsUser(Context context, Intent intent, UserHandle user, String permission) {
        context.sendBroadcastAsUser(intent, user, heldPermission(context, permission));
    }

    public static void sendOrderedBroadcast(Context context, Intent intent, String permission,
            BroadcastReceiver result, Handler handler, int code, String data, Bundle extras) {
        context.sendOrderedBroadcast(intent, heldPermission(context, permission), result, handler, code, data, extras);
    }

    public static void sendOrderedBroadcastAsUser(Context context, Intent intent, UserHandle user, String permission,
            BroadcastReceiver result, Handler handler, int code, String data, Bundle extras) {
        context.sendOrderedBroadcastAsUser(intent, user, heldPermission(context, permission), result, handler, code, data, extras);
    }
}
