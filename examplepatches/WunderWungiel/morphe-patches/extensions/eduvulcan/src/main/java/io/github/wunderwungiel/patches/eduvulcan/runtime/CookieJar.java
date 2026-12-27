package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** Cookies of one account's portal session, kept apart from the app's WebView and from other accounts. */
public final class CookieJar {
    private static final String[] DATES = {"EEE, dd MMM yyyy HH:mm:ss zzz", "EEE, dd-MMM-yyyy HH:mm:ss zzz", "EEE, dd-MMM-yy HH:mm:ss zzz"};
    private final List<Cookie> cookies = new ArrayList<>();

    private static final class Cookie {
        String name;
        String value;
        String host;
        String path;
        /** Only the exact host gets the cookie when the server named no domain. */
        boolean exact;
        long expires = Long.MAX_VALUE;

        boolean matches(String target, String targetPath) {
            return (target.equals(host) || !exact && target.endsWith("." + host)) &&
                (targetPath.equals(path) || targetPath.startsWith(path.endsWith("/") ? path : path + "/"));
        }
    }

    public synchronized void store(URI origin, List<String> headers, long now) {
        for (String header : headers) {
            Cookie cookie = read(origin, header, now);
            if (cookie == null) continue;
            cookies.removeIf(old -> old.name.equals(cookie.name) && old.host.equals(cookie.host) && old.path.equals(cookie.path));
            if (cookie.expires > now) cookies.add(cookie);
        }
    }

    public synchronized String header(URI target, long now) {
        String path = target.getPath().isEmpty() ? "/" : target.getPath();
        StringBuilder header = new StringBuilder();
        for (Cookie cookie : cookies) {
            if (cookie.expires <= now || !cookie.matches(target.getHost().toLowerCase(Locale.ROOT), path)) continue;
            if (header.length() != 0) header.append("; ");
            header.append(cookie.name).append('=').append(cookie.value);
        }
        return header.toString();
    }

    public synchronized boolean isEmpty() {
        return cookies.isEmpty();
    }

    public synchronized void clear() {
        cookies.clear();
    }

    public synchronized String toJson() {
        JsonArray all = new JsonArray();
        for (Cookie cookie : cookies) {
            JsonObject item = new JsonObject();
            item.addProperty("name", cookie.name);
            item.addProperty("value", cookie.value);
            item.addProperty("host", cookie.host);
            item.addProperty("path", cookie.path);
            item.addProperty("exact", cookie.exact);
            item.addProperty("expires", cookie.expires);
            all.add(item);
        }
        return all.toString();
    }

    /** @return an empty jar when the text is damaged: the session is then simply renewed */
    public static CookieJar parse(String json) {
        CookieJar jar = new CookieJar();
        try {
            for (JsonElement element : JsonParser.parseString(json).getAsJsonArray()) {
                JsonObject item = element.getAsJsonObject();
                Cookie cookie = new Cookie();
                cookie.name = item.get("name").getAsString();
                cookie.value = item.get("value").getAsString();
                cookie.host = item.get("host").getAsString();
                cookie.path = item.get("path").getAsString();
                cookie.exact = item.get("exact").getAsBoolean();
                cookie.expires = item.get("expires").getAsLong();
                jar.cookies.add(cookie);
            }
        } catch (RuntimeException ex) {
            ErrorLog.log("Cannot read the saved cookies", ex);
            jar.cookies.clear();
        }
        return jar;
    }

    @Nullable
    private static Cookie read(URI origin, String header, long now) {
        String[] parts = header.split(";");
        int split = parts[0].indexOf('=');
        if (split < 1) return null;
        Cookie cookie = new Cookie();
        cookie.name = parts[0].substring(0, split).trim();
        cookie.value = parts[0].substring(split + 1).trim();
        cookie.host = origin.getHost().toLowerCase(Locale.ROOT);
        cookie.exact = true;
        int slash = origin.getPath().lastIndexOf('/');
        cookie.path = slash <= 0 ? "/" : origin.getPath().substring(0, slash);
        boolean age = false;
        for (int i = 1; i < parts.length; i++) {
            int at = parts[i].indexOf('=');
            if (at < 0) continue;
            String value = parts[i].substring(at + 1).trim();
            switch (parts[i].substring(0, at).trim().toLowerCase(Locale.ROOT)) {
                case "domain":
                    String domain = (value.startsWith(".") ? value.substring(1) : value).toLowerCase(Locale.ROOT);
                    if (domain.isEmpty()) break;
                    if (!domain.contains(".") || !cookie.host.equals(domain) && !cookie.host.endsWith("." + domain)) return null;
                    cookie.host = domain;
                    cookie.exact = false;
                    break;
                case "path":
                    if (value.startsWith("/")) cookie.path = value;
                    break;
                case "max-age":
                    try {
                        cookie.expires = now + Long.parseLong(value) * 1000;
                        age = true;
                    } catch (NumberFormatException ignored) {
                        // an unreadable age leaves a session cookie
                    }
                    break;
                case "expires":
                    if (!age) cookie.expires = date(value);
                    break;
                default:
                    break;
            }
        }
        return cookie;
    }

    private static long date(String value) {
        for (String pattern : DATES) {
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("GMT"));
            format.setLenient(false);
            try {
                return format.parse(value).getTime();
            } catch (ParseException ignored) {
                // try the next form
            }
        }
        return Long.MAX_VALUE;
    }
}
