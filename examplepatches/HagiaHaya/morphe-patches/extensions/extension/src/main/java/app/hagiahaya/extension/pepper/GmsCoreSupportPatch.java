package app.hagiahaya.extension.pepper;

import android.app.Activity;
import android.content.ContentProvider;

import androidx.annotation.Nullable;

import java.net.URLConnection;

/**
 * Injection points of the GmsCore support patch of Pepper.
 */
@SuppressWarnings("unused")
public final class GmsCoreSupportPatch {

    /**
     * Header in which Firebase sends the SHA-1 of the certificate of the app to Google.
     */
    private static final String ANDROID_CERT_HEADER = "X-Android-Cert";

    private GmsCoreSupportPatch() {
    }

    /**
     * Injection point. Called when the main activity is created.
     */
    public static void checkGmsCore(Activity activity) {
        GmsCoreSupport.checkGmsCore(activity);
    }

    /**
     * Injection point. Called before Firebase initializes.
     * <p>
     * Pepper sends the new push token to its servers itself, in place of the one of the device.
     */
    public static void resetPushRegistration(ContentProvider firebaseInitProvider) {
        GmsCoreSupport.resetPushRegistration(firebaseInitProvider.getContext());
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
