package app.danielthemaniel.patches.googlemaps.extension.car;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps' obfuscated names, for the build this APK was patched from. Code names a class or member by its
 * 26.44.06 name ("besr", "besr.H"); the patch writes this build's differences into table() (see
 * NativeNavigationForAndroidAutoPatch's ABI_TABLES), so one extension works on every supported build.
 */
final class MapsAbi {
    private MapsAbi() {}

    private static volatile Map<String, String> names;

    /** Rewritten by the patch to "key=name;key=name…" (only what differs from 26.44.06). */
    static String table() {
        return "";
    }

    private static Map<String, String> names() {
        Map<String, String> map = names;
        if (map != null) return map;
        map = new HashMap<>();
        for (String entry : table().split(";")) {
            int at = entry.indexOf('=');
            if (at > 0) map.put(entry.substring(0, at), entry.substring(at + 1));
        }
        names = map;
        return map;
    }

    /** This build's name for a class ("besr") or a member ("besr.H" gives just the member name). */
    static String n(String key) {
        String found = names().get(key);
        if (found != null) return found;
        int dot = key.indexOf('.');
        return dot < 0 ? key : key.substring(dot + 1);
    }
}
