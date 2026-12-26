package app.danielthemaniel.patches.campfire.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;

/**
 * An FCM token only works with the MicroG install that issued it, but Firebase keeps using its
 * cached one until it is 7 days old or the app's version changes. After moving from MicroG 7 to 8
 * (another package), or reinstalling MicroG, pushes would silently stop until then. Remove the
 * cached token when the MicroG install changed, so Firebase requests a new one.
 */
@SuppressWarnings("unused")
public final class PushToken {
    private PushToken() {}

    private static final String TAG = "CampfirePushToken";
    private static final String MICROG_PACKAGE = "app.morphe.android.gms";

    /** Firebase Messaging's own store. Token keys are "<subtype>|T|<scope>|*". */
    private static final String FIREBASE_PREFS = "com.google.android.gms.appid";
    private static final String FIREBASE_TOKEN_KEY = "|T|";

    private static final String PREFS = "morphe_microg";
    private static final String KEY_ISSUER = "push_token_issuer";

    /** Hooked on JSInjector.getScriptString() only for its timing; returns the script unchanged. */
    public static String resetIfMicroGChanged(String script) {
        try {
            Context context = application();
            if (context != null) reset(context);
        } catch (Throwable t) {
            Log.w(TAG, "Could not check the push token", t);
        }
        return script;
    }

    private static void reset(Context context) {
        String issuer;
        try {
            // The install time stays the same when MicroG is updated, and changes on a reinstall.
            issuer = MICROG_PACKAGE + ":"
                    + context.getPackageManager().getPackageInfo(MICROG_PACKAGE, 0).firstInstallTime;
        } catch (PackageManager.NameNotFoundException e) {
            Log.w(TAG, MICROG_PACKAGE + " is not installed");
            return;
        }

        SharedPreferences own = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (issuer.equals(own.getString(KEY_ISSUER, null))) return;

        SharedPreferences firebase = context.getSharedPreferences(FIREBASE_PREFS, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = firebase.edit();
        int removed = 0;
        for (String key : firebase.getAll().keySet()) {
            // The same file holds the topic subscription queue, which must stay.
            if (key.contains(FIREBASE_TOKEN_KEY)) {
                editor.remove(key);
                removed++;
            }
        }
        editor.apply();
        own.edit().putString(KEY_ISSUER, issuer).apply();
        Log.i(TAG, "MicroG install changed, removed " + removed + " cached push token(s)");
    }

    private static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }
}
