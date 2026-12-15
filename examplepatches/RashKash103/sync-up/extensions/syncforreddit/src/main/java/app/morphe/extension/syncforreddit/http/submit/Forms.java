package app.morphe.extension.syncforreddit.http.submit;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URLDecoder;
import java.net.URLEncoder;

import app.morphe.extension.shared.Logger;
import okhttp3.RequestBody;

/**
 * Reading and rewriting the form a request was built out of.
 *
 * <p>Both of the picture interceptors have to look at what the app is about to send and change
 * one part of it, and neither can do so the documented way: writing a body to a sink names okio,
 * which the app has under another name and which throws the first time it is reached. The bytes
 * are read off the body object instead, found by their type rather than by a field name, since
 * the names do not survive the minifier.
 */
public final class Forms {
    private Forms() {}

    /** @return The bytes the body was built from, or null where they cannot be reached. */
    @Nullable
    public static byte[] bytesOf(@Nullable RequestBody body) {
        if (body == null) {
            return null;
        }
        try {
            for (Class<?> held = body.getClass(); held != null; held = held.getSuperclass()) {
                for (Field field : held.getDeclaredFields()) {
                    if (field.getType() != byte[].class) {
                        continue;
                    }
                    field.setAccessible(true);
                    Object value = field.get(body);
                    if (value instanceof byte[]) {
                        return (byte[]) value;
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "forms: could not read what was sent: " + ex);
        }
        return null;
    }

    @Nullable
    public static String valueOf(String form, String name) {
        for (String pair : form.split("&")) {
            int equals = pair.indexOf('=');
            if (equals < 0 || !name.equals(pair.substring(0, equals))) {
                continue;
            }
            try {
                return URLDecoder.decode(pair.substring(equals + 1), "UTF-8");
            } catch (Throwable ex) {
                return pair.substring(equals + 1);
            }
        }
        return null;
    }

    /** @return The same form with that field taken out entirely. */
    static String without(String form, String name) {
        StringBuilder built = new StringBuilder();
        for (String pair : form.split("&")) {
            int equals = pair.indexOf('=');
            String had = equals < 0 ? pair : pair.substring(0, equals);
            if (name.equals(had)) {
                continue;
            }
            if (built.length() > 0) {
                built.append('&');
            }
            built.append(pair);
        }
        return built.toString();
    }

    /** @return The same form with that field's value replaced, or added where it had none. */
    static String with(String form, String name, String value) {
        return without(form, name) + (form.isEmpty() ? "" : "&") + name + "=" + encode(value);
    }

    static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (Throwable ex) {
            return value;
        }
    }

    static String read(@Nullable InputStream from) {
        if (from == null) {
            return "";
        }
        try {
            ByteArrayOutputStream held = new ByteArrayOutputStream();
            byte[] block = new byte[8192];
            int read;
            while ((read = from.read(block)) > 0) {
                held.write(block, 0, read);
            }
            return held.toString("UTF-8");
        } catch (Throwable ex) {
            return "";
        }
    }
}
