package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/**
 * Twitch's own type and icons, taken from the app's resources by name, so the settings screen looks
 * like Twitch's settings. Measured on Twitch 32.2.0's settings (on a phone, 2026-11-25):
 *  - row titles are Roobert SemiBold at 16sp, their descriptions Roobert Regular at 14sp, and the
 *    bar's title 18sp; Japanese falls back to the system's font at the same weight, as in Twitch;
 *  - the bar's back icon is Twitch's 24dp chevron 16dp from the edge, and its title starts at 72dp.
 * When Twitch drops a font or an icon, the system's font or ViolaTV's own drawing stands in.
 */
final class TwitchStyle {
    /** Twitch's type sizes in sp: the bar's title, a row's title, a row's description. */
    static final float BAR = 18, TITLE = 16, BODY = 14;

    final Typeface regular;
    final Typeface semibold;
    /** The chat's type: Inter, as Twitch's chat lines use it, and its semibold (the Nocturne look's two weights). */
    final Typeface chat;
    final Typeface chatSemibold;
    private final Resources resources;
    private final String owner;

    private TwitchStyle(Resources resources, String owner) {
        this.resources = resources;
        this.owner = owner;
        regular = font("roobert_regular", Typeface.DEFAULT);
        semibold = font("roobert_semibold", Typeface.DEFAULT_BOLD);
        chat = font("inter_regular", Typeface.DEFAULT);
        chatSemibold = font("inter_semibold", Typeface.DEFAULT_BOLD);
    }

    static TwitchStyle of(Context context) {
        Resources resources = context.getResources();
        try {
            // The resource table keeps Twitch's package name when the app is installed under another one.
            return new TwitchStyle(resources, resources.getResourcePackageName(context.getApplicationInfo().icon));
        } catch (Resources.NotFoundException noIcon) {
            return new TwitchStyle(resources, null);
        }
    }

    /** Twitch's icon [name] in [color], or ViolaTV's own [glyph] when Twitch has no such icon. */
    Drawable icon(String name, int glyph, int color) {
        int id = id(name, "drawable");
        try {
            if (id != 0) {
                Drawable icon = resources.getDrawable(id, null).mutate();
                icon.setTintList(ColorStateList.valueOf(color));
                return icon;
            }
        } catch (Resources.NotFoundException missing) {
            // ViolaTV's own drawing below.
        }
        return new Glyph(glyph, color);
    }

    /** Twitch's picture [name] as it is (an emote, a badge), or null when Twitch has no such picture. */
    Drawable image(String name) {
        int id = id(name, "drawable");
        try {
            return id == 0 ? null : resources.getDrawable(id, null).mutate();
        } catch (Resources.NotFoundException missing) {
            return null;
        }
    }

    private Typeface font(String name, Typeface fallback) {
        int id = id(name, "font");
        try {
            return id == 0 ? fallback : resources.getFont(id);
        } catch (Resources.NotFoundException missing) {
            return fallback;
        }
    }

    private int id(String name, String type) {
        return owner == null ? 0 : resources.getIdentifier(name, type, owner);
    }
}
