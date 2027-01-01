package app.archivetune.microg.extension;

import android.util.Log;

import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Support for the "Keep playback token cookies" patch.
 *
 * Before playback, ArchiveTune loads youtube.com to make a playback token. It sends one fixed cookie and throws away
 * every cookie YouTube sets, so each attempt looks like a brand-new visitor. When Google's "unusual traffic" check
 * steps in, it lets the request through by setting GOOGLE_ABUSE_EXEMPTION and redirecting back; without that cookie
 * the next request is sent to the check again, until the app gives up with "BotGuard request was redirected more
 * than 5 times".
 *
 * This keeps the cookies youtube.com sets on those requests, in memory only, and sends them back on the app's next
 * youtube.com token requests, as a browser would. Nothing else in the app uses them, none are saved to storage, and
 * values are never logged. The app's own SOCS cookie is always kept as it is.
 */
public final class TokenCookies {
    /** More than YouTube sets (about six); a cap so a misbehaving server can't grow this without limit. */
    private static final int MAX_COOKIES = 30;

    /** name -> cookie, in the order YouTube set them. Guarded by itself. */
    private static final Map<String, Kept> KEPT = new LinkedHashMap<>();

    private static final class Kept {
        final String value;
        final long expiresAt; // Long.MAX_VALUE: until the app closes

        Kept(String value, long expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }

    private TokenCookies() {
    }

    /** Injected at the start of BotGuardHttp.outcomeOf(okhttp3.Response). Must never throw. */
    public static void remember(Object response) {
        try {
            if (response == null) return;
            Object request = field(response, "request");
            Object url = request == null ? null : field(request, "url");
            String host = url == null ? null : (String) field(url, "host");
            if (!isYouTube(host)) return;

            Object headers = field(response, "headers");
            Object namesAndValues = headers == null ? null : field(headers, "namesAndValues");
            if (!(namesAndValues instanceof String[])) return;
            String[] pairs = (String[]) namesAndValues;
            long now = System.currentTimeMillis();
            synchronized (KEPT) {
                for (int i = 0; i + 1 < pairs.length; i += 2) {
                    if ("set-cookie".equalsIgnoreCase(pairs[i])) store(pairs[i + 1], now);
                }
            }
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "could not keep playback token cookies", t);
        }
    }

    /**
     * Injected right after the app loads its "SOCS=CAE=" Cookie header value for a youtube.com token request. Returns
     * that value with the kept cookies added. builder is the okhttp3.Request.Builder being filled in. Must never
     * throw: on any problem it returns the app's own value unchanged.
     */
    public static String header(Object builder, String appValue) {
        try {
            Object url = builder == null ? null : field(builder, "url");
            String host = url == null ? null : (String) field(url, "host");
            if (!isYouTube(host)) return appValue;
            String result = withKept(appValue, System.currentTimeMillis());
            if (!result.equals(appValue)) {
                Log.i(MicroGAuth.TAG, "BotGuard request to " + host + " sends kept cookies: " + names(appValue, result));
            }
            return result;
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "could not add playback token cookies", t);
            return appValue;
        }
    }

    /** appValue plus every live kept cookie whose name appValue doesn't already set. */
    static String withKept(String appValue, long now) {
        String base = appValue == null ? "" : appValue.trim();
        List<String> own = cookieNames(base);
        StringBuilder out = new StringBuilder(base);
        synchronized (KEPT) {
            Iterator<Map.Entry<String, Kept>> it = KEPT.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Kept> entry = it.next();
                if (entry.getValue().expiresAt <= now) {
                    it.remove();
                    continue;
                }
                if (own.contains(entry.getKey())) continue;
                if (out.length() > 0) out.append("; ");
                out.append(entry.getKey()).append('=').append(entry.getValue().value);
            }
        }
        return out.toString();
    }

    /** One Set-Cookie header. Caller holds KEPT. */
    static void store(String setCookie, long now) {
        if (setCookie == null) return;
        String[] parts = setCookie.split(";");
        int eq = parts[0].indexOf('=');
        if (eq <= 0) return;
        String name = parts[0].substring(0, eq).trim();
        String value = parts[0].substring(eq + 1).trim();
        if (name.isEmpty() || name.indexOf(' ') >= 0) return;

        long expiresAt = Long.MAX_VALUE;
        boolean maxAgeSeen = false;
        for (int i = 1; i < parts.length; i++) {
            String attr = parts[i].trim();
            int aeq = attr.indexOf('=');
            String key = (aeq < 0 ? attr : attr.substring(0, aeq)).trim().toLowerCase(Locale.US);
            String val = aeq < 0 ? "" : attr.substring(aeq + 1).trim();
            if (key.equals("max-age")) {
                try {
                    long seconds = Long.parseLong(val);
                    expiresAt = seconds <= 0 ? now : now + Math.min(seconds, 400L * 24 * 3600) * 1000L;
                    maxAgeSeen = true;
                } catch (NumberFormatException ignored) {
                    // Ignore a malformed Max-Age, as browsers do.
                }
            } else if (key.equals("expires") && !maxAgeSeen) {
                long when = parseDate(val);
                if (when != Long.MIN_VALUE) expiresAt = when;
            } else if (key.equals("domain")) {
                String domain = val.startsWith(".") ? val.substring(1) : val;
                if (!isYouTube(domain)) return; // only youtube.com cookies are ever kept
            }
        }

        KEPT.remove(name); // so that a re-set cookie moves to the end
        if (expiresAt <= now) return; // YouTube deleting it
        KEPT.put(name, new Kept(value, expiresAt));
        while (KEPT.size() > MAX_COOKIES) KEPT.remove(KEPT.keySet().iterator().next());
    }

    static void clear() {
        synchronized (KEPT) {
            KEPT.clear();
        }
    }

    /** The same hosts the app adds its own cookie for: youtube.com and its subdomains. */
    static boolean isYouTube(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.US);
        return h.equals("youtube.com") || h.endsWith(".youtube.com");
    }

    private static long parseDate(String value) {
        String[] formats = {"EEE, dd MMM yyyy HH:mm:ss zzz", "EEE, dd-MMM-yyyy HH:mm:ss zzz", "EEE, dd-MMM-yy HH:mm:ss zzz"};
        for (String format : formats) {
            try {
                SimpleDateFormat parser = new SimpleDateFormat(format, Locale.US);
                parser.setTimeZone(TimeZone.getTimeZone("GMT"));
                Date date = parser.parse(value);
                if (date != null) return date.getTime();
            } catch (ParseException ignored) {
                // Try the next format.
            }
        }
        return Long.MIN_VALUE;
    }

    private static List<String> cookieNames(String header) {
        List<String> names = new ArrayList<>();
        for (String part : header.split(";")) {
            int eq = part.indexOf('=');
            if (eq > 0) names.add(part.substring(0, eq).trim());
        }
        return names;
    }

    /** Names of the cookies result adds to appValue, for the log. Never values. */
    private static String names(String appValue, String result) {
        List<String> added = cookieNames(result);
        added.removeAll(cookieNames(appValue == null ? "" : appValue));
        return String.join(", ", added);
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                // Try the superclass.
            }
        }
        return null;
    }
}
