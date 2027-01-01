package app.voidhack.extension.applemusic.glass;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

final class GlassPreferences {
    private static final Set<View> surfaces = Collections.newSetFromMap(new WeakHashMap<>());
    private static GlassAppearance current;

    private GlassPreferences() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("voidhack_liquid_glass", Context.MODE_PRIVATE);
    }

    static GlassAppearance load(Context context) {
        if (current == null) {
            SharedPreferences prefs = prefs(context);
            current = new GlassAppearance(prefs.getInt("blur", GlassAppearance.DEFAULT),
                    prefs.getInt("opacity", GlassAppearance.DEFAULT));
        }
        return current;
    }

    static void track(View surface) {
        surfaces.add(surface);
    }

    static void save(Context context, GlassAppearance appearance) {
        GlassAppearance saved = load(context);
        if (saved.blur == appearance.blur && saved.opacity == appearance.opacity) return;
        current = appearance;
        prefs(context).edit().putInt("blur", appearance.blur).putInt("opacity", appearance.opacity).apply();
        for (View surface : surfaces) surface.invalidate();
        GlassHaze.refresh();
    }
}
