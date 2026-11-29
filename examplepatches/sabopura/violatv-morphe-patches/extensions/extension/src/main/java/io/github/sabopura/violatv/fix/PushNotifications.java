package io.github.sabopura.violatv.fix;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

import java.net.URLConnection;
import java.util.Locale;

/**
 * Feature B3. Firebase Installations tells Google which app is asking by two headers: the package
 * and the SHA-1 of the signing certificate. Twitch's API key accepts only the official pair, so a
 * re-signed (patched) app gets refused, never gets an installation, and never registers for push.
 * Sending the official pair restores the chain; nothing else in the request changes.
 */
public final class PushNotifications {
    /** Twitch's package and the SHA-1 of the certificate Twitch signs every release with (30.3.0 to 32.2.0). */
    static final String PACKAGE = "tv.twitch.android.app";
    static final String CERTIFICATE_SHA1 = "8c68c13822723a2b1fa844bed340031beb1f9463";

    private PushNotifications() {
    }

    /** Hook (ReplaceCalls of URLConnection.addRequestProperty in Firebase Installations' connection). */
    public static void addRequestProperty(URLConnection connection, String key, String value) {
        String sent = value;
        try {
            if (!Guard.failed(Features.FIX_PUSH_NOTIFICATIONS)) sent = official(key, value);
        } catch (Throwable error) {
            Guard.failed(Features.FIX_PUSH_NOTIFICATIONS, error);
        }
        connection.addRequestProperty(key, sent);
    }

    /**
     * The value the official app would send for [key]; any other header keeps its value. A null key
     * throws here and the header goes to the connection unchanged, which then fails as it would in
     * the official app.
     */
    static String official(String key, String value) {
        if (key.equalsIgnoreCase("X-Android-Package")) return PACKAGE;
        if (key.equalsIgnoreCase("X-Android-Cert")) {
            // Keep the case Firebase used, so the header looks like one it built itself.
            return value != null && value.equals(value.toLowerCase(Locale.ROOT)) ? CERTIFICATE_SHA1 : CERTIFICATE_SHA1.toUpperCase(Locale.ROOT);
        }
        return value;
    }
}
