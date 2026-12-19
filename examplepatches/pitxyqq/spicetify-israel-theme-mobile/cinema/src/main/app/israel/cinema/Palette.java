package app.israel.cinema;

import android.content.Context;
import app.israel.theme.ThemeEngine;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/** The colours in use: this patch's palette, or those of the theme Spicetify has applied. */
final class Palette {
    final int accent;
    final int bright;
    final int hi;
    final int deep;
    final int ink;
    final int surface;
    final int text;
    final int muted;

    private Palette(int accent, int bright, int deep, int main, int surface, int text, int muted) {
        this.accent = accent;
        this.bright = bright;
        this.hi = mix(bright, 0xFFFFFFFF, 0.7f);
        this.deep = deep;
        this.ink = mix(main, 0xFF000000, 0.6f);
        this.surface = surface;
        this.text = text;
        this.muted = muted;
    }

    static Palette load(Context context) {
        return ThemeEngine.active() ? of(new JSONObject(ThemeEngine.theme(context).roles)) : of(spicetify(context));
    }

    static Palette of(Map<String, Integer> roles) {
        return of(new JSONObject(roles));
    }

    /** The role colours that Spicetify's Theme colors patch saves for the chosen theme. */
    private static JSONObject spicetify(Context context) {
        try {
            return new JSONObject(context.getSharedPreferences("spicetify_theme", Context.MODE_PRIVATE)
                    .getString("colors", "{}"));
        } catch (JSONException | ClassCastException unreadable) {
            return new JSONObject();
        }
    }

    private static Palette of(JSONObject roles) {
        return new Palette(role(roles, "button", 0xFF3D7BFF), role(roles, "button-active", 0xFFA9CEFF),
                role(roles, "highlight", 0xFF12295A), role(roles, "main", 0xFF040A18),
                role(roles, "main-elevated", 0xFF0E1D3D), role(roles, "text", 0xFFEDF3FF),
                role(roles, "subtext", 0xFF9DB2D8));
    }

    private static int role(JSONObject roles, String name, int fallback) {
        return 0xFF000000 | (int) roles.optLong(name, fallback & 0xFFFFFFFFL);
    }

    static int mix(int from, int to, float amount) {
        int red = Math.round(((from >> 16) & 255) + (((to >> 16) & 255) - ((from >> 16) & 255)) * amount);
        int green = Math.round(((from >> 8) & 255) + (((to >> 8) & 255) - ((from >> 8) & 255)) * amount);
        int blue = Math.round((from & 255) + ((to & 255) - (from & 255)) * amount);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    static int alpha(int color, float alpha) {
        return Math.round(Math.max(0, Math.min(1, alpha)) * 255) << 24 | color & 0xFFFFFF;
    }
}
