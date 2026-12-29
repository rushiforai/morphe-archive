package app.template.extension.waze;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Constructor;

/**
 * Lets Waze sign in with Google through MicroG RE.
 *
 * Google Play Services rejects the sign-in of a patched app, because the app is no longer signed with
 * Waze's own key. MicroG RE instead uses the package name and certificate that the patch puts in
 * the manifest.
 *
 * Waze normally asks for an ID token first, which it only writes to the log, and then for an
 * authorization code, which it sends to its server. Only the second step is needed. MicroG RE's
 * sign-in screen returns its result in the format that Waze already reads after that step.
 *
 * Reflection is used because most of these names are minified and differ between Waze versions.
 * The names below are for Waze 5.29.5.0.
 */
@SuppressWarnings("unused")
public final class GoogleSignIn {
    private static final String TAG = "GoogleSignIn";

    /** Package names of Morphe's MicroG: since version 8.0.0, and before it. */
    private static final String[] MICROG_PACKAGES = {
            "app.morphe.android.gms", "app.revanced.android.gms"
    };

    /** Base class of the sign-in flow's controllers. t() returns the services of the flow. */
    private static final String CONTROLLER = "com.waze.uid.b.m";
    /** Event that opens a PendingIntent and reads the authorization result it returns. */
    private static final String OPEN_AUTHORIZATION_EVENT = "com.waze.uid.state_impl.b.k";
    /** k() returns the instance and a() its application context. */
    private static final String SHARED_UI = "com.waze.sharedui.h";

    private static final String SIGN_IN_OPTIONS =
            "com.google.android.gms.auth.api.signin.GoogleSignInOptions";
    private static final String SIGN_IN_CONFIGURATION =
            "com.google.android.gms.auth.api.signin.internal.SignInConfiguration";

    private GoogleSignIn() {
    }

    /**
     * Called by the patch with the event that starts Waze's own Google sign-in.
     * Returns the event to use, which is the same one if MicroG RE can't be used.
     */
    public static Object replaceEvent(Object originalEvent) {
        try {
            Object sharedUi = Class.forName(SHARED_UI).getMethod("k").invoke(null);
            Context context = (Context) Class.forName(SHARED_UI).getMethod("a").invoke(sharedUi);

            Intent intent = signInIntent(context);
            if (intent == null) {
                Log.w(TAG, "MicroG is not installed");
                new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context,
                        "Install Morphe MicroG to sign in with Google", Toast.LENGTH_LONG).show());
                return originalEvent;
            }
            intent.putExtra("config", signInConfiguration(context.getPackageName()));

            PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Constructor<?> event = Class.forName(OPEN_AUTHORIZATION_EVENT)
                    .getDeclaredConstructor(PendingIntent.class);
            event.setAccessible(true);
            return event.newInstance(pendingIntent);
        } catch (Throwable t) {
            Log.e(TAG, "Could not start sign-in with MicroG RE", t);
            return originalEvent;
        }
    }

    /** Opens the sign-in screen of the newest MicroG that is installed. Null if there is none. */
    private static Intent signInIntent(Context context) {
        for (String microgPackage : MICROG_PACKAGES) {
            Intent intent = new Intent(microgPackage + ".auth.GOOGLE_SIGN_IN")
                    .setPackage(microgPackage);
            if (intent.resolveActivity(context.getPackageManager()) != null) return intent;
        }
        return null;
    }

    /** The same request that Waze makes to Google Play Services. */
    private static Parcelable signInConfiguration(String packageName) throws Exception {
        JSONArray scopes = new JSONArray();
        for (String scope : scopes().split(",")) {
            if (!scope.trim().isEmpty()) scopes.put(scope.trim());
        }
        String json = new JSONObject()
                .put("scopes", scopes)
                .put("idTokenRequested", false)
                .put("serverAuthRequested", true)
                .put("forceCodeForRefreshToken", true)
                .put("serverClientId", serverClientId())
                .toString();

        Class<?> optionsClass = Class.forName(SIGN_IN_OPTIONS);
        Object options = optionsClass.getMethod("b", String.class).invoke(null, json);
        return (Parcelable) Class.forName(SIGN_IN_CONFIGURATION)
                .getConstructor(String.class, optionsClass)
                .newInstance(packageName, options);
    }

    private static String scopes() throws Exception {
        Object config = Class.forName("com.waze.config.ConfigValues")
                .getField("CONFIG_VALUE_SIGNUP_UID_GOOGLE_LOGIN_SCOPES").get(null);
        return (String) config.getClass().getMethod("b").invoke(config);
    }

    private static String serverClientId() throws Exception {
        Object services = Class.forName(CONTROLLER).getMethod("t").invoke(null);
        Object constants = services.getClass().getField("g").get(services);
        return (String) constants.getClass().getMethod("a").invoke(constants);
    }
}
