package app.archivetune.microg.extension;

import android.net.Uri;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Support for the "Log playback token redirects" diagnostic patch.
 *
 * ArchiveTune makes playback tokens by fetching a YouTube page first. When YouTube keeps redirecting that request,
 * playback fails with "BotGuard request was redirected more than 5 times". This logs each response that request
 * gets: status code, where it came from and where it points to (scheme, host and path only, never the query, which
 * can carry identifiers), and the names of any cookies YouTube tries to set (never their values).
 *
 * The request it watches carries no account cookies, but nothing sensitive is logged anyway.
 */
public final class BotGuardDiagnostics {
    private static final String TAG = "ATMicroG";

    private BotGuardDiagnostics() {
    }

    /** Injected at the start of BotGuardHttp.outcomeOf(okhttp3.Response). Must never throw. */
    public static void logResponse(Object response) {
        try {
            if (response == null) return;
            int code = intField(response, "code");
            Object request = field(response, "request");
            Object url = request == null ? null : field(request, "url");
            if (code < 0 && url == null) return; // Not an OkHttp response.
            String from = url == null ? "?" : describe(String.valueOf(url));

            String location = null;
            List<String> cookies = new ArrayList<>();
            Object headers = field(response, "headers");
            Object namesAndValues = headers == null ? null : field(headers, "namesAndValues");
            if (namesAndValues instanceof String[]) {
                String[] pairs = (String[]) namesAndValues;
                for (int i = 0; i + 1 < pairs.length; i += 2) {
                    String name = pairs[i];
                    String value = pairs[i + 1];
                    if ("location".equalsIgnoreCase(name)) {
                        location = value;
                    } else if ("set-cookie".equalsIgnoreCase(name) && value != null) {
                        int eq = value.indexOf('=');
                        cookies.add(eq > 0 ? value.substring(0, eq).trim() : "(unnamed)");
                    }
                }
            }

            StringBuilder line = new StringBuilder("BotGuard response ").append(code).append(" from ").append(from);
            if (location != null) {
                String target = location;
                if (url != null) {
                    // Resolve relative redirects against the request's address.
                    Uri base = Uri.parse(String.valueOf(url));
                    Uri loc = Uri.parse(location);
                    if (loc.getScheme() == null) target = base.getScheme() + "://" + base.getHost() + location;
                }
                line.append(" -> ").append(describe(target));
            }
            if (!cookies.isEmpty()) line.append(" | sets cookies: ").append(String.join(", ", cookies));
            Log.i(TAG, line.toString());
        } catch (Throwable t) {
            Log.w(TAG, "could not log a BotGuard response", t);
        }
    }

    /** "scheme://host/path" without query or fragment. */
    static String describe(String url) {
        try {
            Uri uri = Uri.parse(url);
            String path = uri.getPath() == null ? "" : uri.getPath();
            return uri.getScheme() + "://" + uri.getHost() + path;
        } catch (Throwable t) {
            return "(unreadable)";
        }
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field field = findField(target.getClass(), name);
        return field == null ? null : field.get(target);
    }

    private static int intField(Object target, String name) throws ReflectiveOperationException {
        Field field = findField(target.getClass(), name);
        return field == null ? -1 : field.getInt(target);
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Try the superclass.
            }
        }
        return null;
    }
}
