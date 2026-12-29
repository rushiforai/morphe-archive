package e.e.a;

import android.os.Build;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.cert.Certificate;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Read-only, explicitly requested TLS diagnostics; never used for trust decisions. */
public final class WebTlsDevice267 {
    private static final String R46 = "4fa3126d8d3a11d1c4855a4f807cbad6cf919d3a5a88b03bea2c6372d93c40c9";
    private static final String R3 = "cbb522d7b7f127ad6a0113865bdf1cd4102e7d0759af635a7cf4720dc963c53b";
    private WebTlsDevice267() {}

    static String utc(long now) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.ROOT);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date(now));
    }
    static String eventClock() {
        try {
            return "\nDevice clock at SSL callback: " + utc(System.currentTimeMillis());
        } catch (RuntimeException | LinkageError e) {
            return "\nDevice clock at SSL callback: unavailable";
        }
    }
    static String patch(String value) {
        return value != null && value.length() == 10
            && value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") ? value : "unknown";
    }
    // AndroidCAStore exposes public system CA aliases using the subject's
    // OpenSSL legacy hash. Check only these two known public roots, with
    // bounded collision slots. Do not enumerate or read user CA certificates.
    // A missing match is a diagnostic hint, not a WebView trust verdict, nor
    // an assertion about other Android certificate stores.
    static String knownSystemRoot(KeyStore store, String nameHash, String expected) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            for (int i = 0; i < 4; i++) {
                Certificate c = store.getCertificate("system:" + nameHash + "." + i);
                if (c == null) continue;
                byte[] digest = sha.digest(c.getEncoded());
                StringBuilder hex = new StringBuilder(64);
                for (byte b : digest) {
                    int v = b & 255;
                    hex.append("0123456789abcdef".charAt(v >>> 4));
                    hex.append("0123456789abcdef".charAt(v & 15));
                }
                if (expected.contentEquals(hex)) return "present";
            }
            return "not found in checked system aliases";
        } catch (Exception | LinkageError e) {
            return "unavailable";
        }
    }
    static String details() {
        String patch = "unknown";
        try { patch = patch(Build.VERSION.SECURITY_PATCH); }
        catch (RuntimeException | LinkageError e) {}
        String r46 = "unavailable", r3 = "unavailable";
        try {
            KeyStore store = KeyStore.getInstance("AndroidCAStore");
            store.load(null);
            r46 = knownSystemRoot(store, "1b0f7e5c", R46);
            r3 = knownSystemRoot(store, "1e8e7201", R3);
        } catch (Exception | LinkageError e) {}
        return "\nAndroid security patch: " + patch
            + "\nPublic system CA lookup (SHA-256 match; aliases .0-.3): GlobalSign R46 " + r46
            + "; R3 " + r3
            + "\nThis lookup is not the WebView's certificate-path result.";
    }
}
