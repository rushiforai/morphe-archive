package app.gogamid.morphed.extension.speexx;

import android.util.Log;
import android.webkit.CookieManager;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sets the Speexx portal authentication cookie before the Cordova WebView
 * loads its start page. Mirrors the portal cookie seen in the app:
 * AUTHENTICATION_TOKEN, domain .portal.speexx.com, path /, Secure, HttpOnly,
 * SameSite=None.
 */
public final class AuthCookie {

    private static final String TAG = "MorphedSpeexx";
    private static final String PORTAL_URL = "https://portal.speexx.com/embedded-app";
    private static final Pattern ISO_UTC = Pattern.compile(
            "(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2}):(\\d{2})(?:\\.(\\d{1,3}))?Z");

    private AuthCookie() {
    }

    public static void install(String token, String expires) {
        if (token == null || token.isEmpty()) {
            return;
        }
        StringBuilder cookie = new StringBuilder()
                .append("AUTHENTICATION_TOKEN=").append(token)
                .append("; Domain=.portal.speexx.com; Path=/; Secure; HttpOnly; SameSite=None");
        long expiresMs = parseExpiry(expires);
        if (expiresMs > 0) {
            cookie.append("; Expires=").append(httpDate(expiresMs));
        } else if (expires != null && !expires.trim().isEmpty()) {
            Log.w(TAG, "Ignoring unparseable cookie expiry: " + expires);
        }

        try {
            CookieManager manager = CookieManager.getInstance();
            manager.setAcceptCookie(true);
            manager.setCookie(PORTAL_URL, cookie.toString());
            manager.flush();
        } catch (Throwable throwable) {
            Log.w(TAG, "Unable to set Speexx auth cookie", throwable);
        }
    }

    private static long parseExpiry(String value) {
        if (value == null) {
            return -1L;
        }
        String trimmed = value.trim();
        if (trimmed.matches("\\d{10,}")) {
            try {
                return Long.parseLong(trimmed);
            } catch (NumberFormatException ignored) {
                return -1L;
            }
        }
        Matcher matcher = ISO_UTC.matcher(trimmed);
        if (!matcher.matches()) {
            return -1L;
        }
        try {
            String fraction = matcher.group(7);
            int millis = 0;
            if (fraction != null) {
                while (fraction.length() < 3) {
                    fraction += "0";
                }
                millis = Integer.parseInt(fraction);
            }
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.US);
            calendar.clear();
            calendar.setLenient(false);
            calendar.set(
                    Integer.parseInt(matcher.group(1)),
                    Integer.parseInt(matcher.group(2)) - 1,
                    Integer.parseInt(matcher.group(3)),
                    Integer.parseInt(matcher.group(4)),
                    Integer.parseInt(matcher.group(5)),
                    Integer.parseInt(matcher.group(6)));
            calendar.set(Calendar.MILLISECOND, millis);
            return calendar.getTimeInMillis();
        } catch (RuntimeException ignored) {
            return -1L;
        }
    }

    private static String httpDate(long epochMillis) {
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date(epochMillis));
    }
}
