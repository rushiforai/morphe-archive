package app.ra1nify.f4t.extension.keyboard;

import android.content.Context;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Localized string lookup by resource name, with fallback. */
final class KbStrings {

    private static final Map<String, Integer> CACHE =
            Collections.synchronizedMap(new HashMap<>());

    private KbStrings() {
    }

    static String get(Context context, String name, String fallback) {
        try {
            Integer cached;
            synchronized (CACHE) {
                cached = CACHE.get(name);
            }
            int id;
            if (cached != null) {
                id = cached;
            } else {
                id = context.getResources().getIdentifier(name, "string",
                        context.getPackageName());
                synchronized (CACHE) {
                    CACHE.put(name, id);
                }
            }
            if (id != 0) {
                String value = context.getString(id);
                if (value != null && !value.isEmpty()) return value;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }
}
