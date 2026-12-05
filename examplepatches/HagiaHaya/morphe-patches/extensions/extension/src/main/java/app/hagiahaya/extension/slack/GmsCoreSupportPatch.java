package app.hagiahaya.extension.slack;

import android.app.Activity;
import android.content.ContentProvider;
import android.content.Context;

import androidx.annotation.Nullable;

import java.net.URLConnection;

import app.hagiahaya.extension.shared.Logger;

/**
 * Injection points of the GmsCore support patch of Slack.
 */
@SuppressWarnings("unused")
public final class GmsCoreSupportPatch {

    /**
     * Header in which Firebase sends the SHA-1 of the certificate of the app to Google.
     */
    private static final String ANDROID_CERT_HEADER = "X-Android-Cert";

    /**
     * Preferences in which Slack keeps the push token it registers with its servers.
     */
    private static final String SLACK_PUSH_PREFERENCES_NAME = "GCM_PREFS";
    private static final String SLACK_PUSH_TOKEN_KEY = "KEY_GCM_REG_ID";

    private GmsCoreSupportPatch() {
    }

    /**
     * Injection point. Called when the sign in screen or the main screen is created.
     */
    public static void checkGmsCore(Activity activity) {
        GmsCoreSupport.checkGmsCore(activity);
    }

    /**
     * Injection point. Called before Firebase initializes.
     */
    public static void resetPushRegistration(ContentProvider firebaseInitProvider) {
        try {
            Context context = firebaseInitProvider.getContext();
            if (!GmsCoreSupport.resetPushRegistration(context)) return;

            // Without a stored token, Slack asks Firebase for a new one and registers it.
            context.getSharedPreferences(SLACK_PUSH_PREFERENCES_NAME, Context.MODE_PRIVATE)
                    .edit().remove(SLACK_PUSH_TOKEN_KEY).commit();
        } catch (Exception ex) {
            Logger.printException(() -> "resetPushRegistration failure", ex);
        }
    }

    /**
     * Injection point. Replaces setRequestProperty(String, String) of a URL connection in the methods
     * of Firebase that send the certificate of the app.
     */
    public static void setRequestProperty(URLConnection connection, String name, @Nullable String value) {
        connection.setRequestProperty(name, spoofCertificate(name, value));
    }

    /**
     * Injection point. Replaces addRequestProperty(String, String) of a URL connection in the methods
     * of Firebase that send the certificate of the app.
     */
    public static void addRequestProperty(URLConnection connection, String name, @Nullable String value) {
        connection.addRequestProperty(name, spoofCertificate(name, value));
    }

    /**
     * @return The SHA-1 of the certificate of the original app as the value of the certificate header,
     * so Google accepts the requests of the patched app, and the value as it is for any other header.
     */
    @Nullable
    private static String spoofCertificate(String name, @Nullable String value) {
        if (!ANDROID_CERT_HEADER.equals(name)) return value;

        String originalCertificateHash = getOriginalCertificateHash();
        return originalCertificateHash != null ? originalCertificateHash : value;
    }

    /**
     * The GmsCore support patch makes this return the SHA-1 of the certificate of the original app,
     * in uppercase hexadecimal digits as Firebase sends it.
     */
    @Nullable
    private static String getOriginalCertificateHash() {
        return null;
    }
}
