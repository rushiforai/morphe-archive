package io.github.sabopura.violatv.playback;

import android.content.Context;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Twitch's view ids by resource name, looked up once each (0 for a name the app doesn't have). */
final class Ids {
    private static final Map<String, Integer> KNOWN = new ConcurrentHashMap<>();

    private Ids() {
    }

    static int of(Context context, String name) {
        Integer known = KNOWN.get(name);
        if (known != null) return known;
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        KNOWN.put(name, id);
        return id;
    }
}
