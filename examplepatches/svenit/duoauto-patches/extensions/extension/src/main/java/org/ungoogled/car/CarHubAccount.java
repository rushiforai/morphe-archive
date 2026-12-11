package org.ungoogled.car;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;

import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;

/** The sign-in to the DuoAuto server: the email an admin allowed, and the device token it hands out. */
public final class CarHubAccount {
    static final String BASE_URL = "https://carhub.stream";
    private static final String VERIFY = BASE_URL + "/api/auth/verify";
    private static final String EMAIL = "email", TOKEN = "device_token";

    /** What a sign-in ended with: null when it worked, otherwise the server's reason (email_not_found, ...). */
    public interface Result {
        void done(String error);
    }

    private CarHubAccount() {
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences("ungoogled_duoauto_account", Context.MODE_PRIVATE);
    }

    public static String email(Context context) {
        return preferences(context).getString(EMAIL, null);
    }

    static String token(Context context) {
        return preferences(context).getString(TOKEN, null);
    }

    public static boolean signedIn(Context context) {
        return email(context) != null && token(context) != null;
    }

    public static void signOut(Context context) {
        preferences(context).edit().remove(EMAIL).remove(TOKEN).apply();
    }

    static String deviceId(Context context) {
        String id = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        return "maps-" + (id == null ? "unknown" : id);
    }

    /** Signs [email] in on a worker thread; [result] runs there too. */
    public static void signIn(Context context, String email, Result result) {
        Context app = context.getApplicationContext();
        new Thread(() -> result.done(verify(app, email.trim().toLowerCase(Locale.ROOT))), "UA-duoauto-login").start();
    }

    private static String verify(Context context, String email) {
        try {
            JSONObject body = new JSONObject()
                    .put("email", email)
                    .put("device_id", deviceId(context))
                    .put("android_version", Build.VERSION.RELEASE)
                    .put("model", Build.MODEL);
            String raw = body.toString();
            String token = email.equals(email(context)) ? token(context) : null;
            String secret = token != null ? token : CarHubSecret.VALUE;
            if (secret.isEmpty()) return "not_configured";
            String timestamp = CarHubCrypto.timestamp();
            CarHubHttp.Response response = CarHubHttp.postJson(VERIFY, raw, timestamp,
                    CarHubCrypto.sign(secret, timestamp, raw));
            JSONObject parsed = new JSONObject(response.text());
            if (!parsed.optBoolean("ok", false)) {
                return response.code >= 500 ? "server_error" : parsed.optString("reason", "server_error");
            }
            String issued = parsed.optString("device_token", "");
            if (issued.isEmpty() && token == null) return "server_error";
            preferences(context).edit().putString(EMAIL, email)
                    .putString(TOKEN, issued.isEmpty() ? token : issued).apply();
            return null;
        } catch (IOException e) {
            return "offline";
        } catch (Exception e) {
            return "server_error";
        }
    }

    /** Plain words for a sign-in [error]. */
    public static String describe(String error) {
        switch (error) {
            case "email_not_found": return "This email has no access yet";
            case "user_blocked": return "This account is blocked";
            case "device_limit": return "This account has reached its device limit";
            case "offline": return "No connection to the server";
            case "not_configured": return "This build cannot sign in";
            default: return "Could not sign in, try again later";
        }
    }
}
