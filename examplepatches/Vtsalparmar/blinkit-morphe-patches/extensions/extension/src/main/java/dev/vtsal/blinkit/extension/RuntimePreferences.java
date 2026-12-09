package dev.vtsal.blinkit.extension;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
public final class RuntimePreferences {
    private static volatile SharedPreferences prefs;
    private RuntimePreferences() {}
    public static void install(Application a) {
        if (prefs == null) prefs = a.getSharedPreferences("blinkit_community_runtime", Context.MODE_PRIVATE);
    }
    public static boolean enabled(String key) {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(key, true);
    }
    public static void set(Context c, String key, boolean value) {
        SharedPreferences p = c.getSharedPreferences("blinkit_community_runtime", Context.MODE_PRIVATE);
        p.edit().putBoolean(key, value).apply(); prefs = p;
    }
    public static boolean haptics() { return enabled("haptics"); }
}
