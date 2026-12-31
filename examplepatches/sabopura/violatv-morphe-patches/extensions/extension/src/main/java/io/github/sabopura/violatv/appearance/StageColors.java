package io.github.sabopura.violatv.appearance;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The colours and type Clear Stage draws with, read from Twitch's own named resources as the screen sees them: the
 * message box's face, the main and second texts, the accent and a raised surface. With Nocturne on those names carry
 * Nocturne's ink and Inter, with it off Twitch's own colours and Roobert, in dark and light mode alike, so the buttons
 * always match the message box beside them. The corners follow the look too.
 */
final class StageColors {
    /** Ids looked up once each, by type and name (0 for a name the app doesn't have). */
    private static final Map<String, Integer> IDS = new ConcurrentHashMap<>();
    final int base;
    final int face;
    final int text;
    final int text2;
    final int accent;
    final int sheet;
    final Typeface semibold;
    final Typeface regular;
    /** The buttons' corners, in pixels: Nocturne's 14dp, or the message box's own (Twitch's card corner) in Twitch's look. */
    final float corner;

    StageColors(Context context) {
        face = color(context, "message_input_view_bg_color", 0xFF1F1F23);
        base = color(context, "background_body", face);
        text = color(context, "text_base", 0xFFEFEFF1);
        text2 = color(context, "text_alt", 0xFFADADB8);
        accent = color(context, "text_link", 0xFFBF94FF);
        sheet = color(context, "background_float", 0xFF1F1F23);
        semibold = font(context, "roobert_semibold", Typeface.DEFAULT_BOLD);
        regular = font(context, "roobert_regular", Typeface.DEFAULT);
        float density = context.getResources().getDisplayMetrics().density;
        corner = Nocturne.on() ? 14 * density : dimension(context, "card_radius", 4 * density);
    }

    private static float dimension(Context context, String name, float fallback) {
        int id = id(context, "dimen", name);
        if (id == 0) return fallback;
        try {
            return context.getResources().getDimension(id);
        } catch (Resources.NotFoundException none) {
            return fallback;
        }
    }

    String text(String english, String japanese) {
        return "ja".equals(Locale.getDefault().getLanguage()) ? japanese : english;
    }

    /** [from] moved toward [to] by [amount] (0 to 1), channel by channel. */
    static int mix(int from, int to, float amount) {
        if (amount <= 0) return from;
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = from >>> shift & 0xFF, b = to >>> shift & 0xFF;
            out |= Math.round(a + (b - a) * amount) << shift;
        }
        return out;
    }

    /** The id of Twitch's resource [name] of [type], also where the app is installed under another package name. */
    static int id(Context context, String type, String name) {
        Integer known = IDS.get(type + "/" + name);
        if (known != null) return known;
        int id = lookUp(context, type, name);
        IDS.put(type + "/" + name, id);
        return id;
    }

    private static int lookUp(Context context, String type, String name) {
        Resources resources = context.getResources();
        int id = resources.getIdentifier(name, type, context.getPackageName());
        if (id != 0) return id;
        try {
            // The resource table keeps Twitch's package name when the app is installed under another one (see Nocturne).
            String owner = resources.getResourcePackageName(context.getApplicationInfo().icon);
            return resources.getIdentifier(name, type, owner);
        } catch (Resources.NotFoundException none) {
            return 0;
        }
    }

    private static int color(Context context, String name, int fallback) {
        int id = id(context, "color", name);
        if (id == 0) return fallback;
        try {
            return context.getColor(id);
        } catch (Resources.NotFoundException none) {
            return fallback;
        }
    }

    private static Typeface font(Context context, String name, Typeface fallback) {
        int id = id(context, "font", name);
        if (id == 0) return fallback;
        try {
            Typeface found = context.getResources().getFont(id);
            return found != null ? found : fallback;
        } catch (Resources.NotFoundException none) {
            return fallback;
        }
    }
}
