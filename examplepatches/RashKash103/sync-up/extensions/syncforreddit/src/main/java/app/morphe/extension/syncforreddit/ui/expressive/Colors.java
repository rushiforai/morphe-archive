package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Color;

import app.morphe.extension.syncforreddit.ui.theme.Tones;

/**
 * The Material roles the Expressive style draws its own parts in. On Android 12 and later each is
 * read off the wallpaper's tonal palettes; below that, Sync's own palette stands in for it.
 */
final class Colors {
    private Colors() {}

    private static int sync(boolean dark, int light, int night) {
        return dark ? night : light;
    }

    /** The screen behind everything. */
    static int surface(boolean dark) {
        int tone = Tones.surface(dark);
        if (tone != 0) return tone;
        try {
            return gb.i.Q(dark);
        } catch (Throwable ex) {
            return sync(dark, 0xFFFFFBFE, 0xFF1C1B1F);
        }
    }

    /** A segment of a settings group or a menu: brighter than the screen it sits on. */
    static int segment(boolean dark) {
        int tone = dark ? Tones.surfaceContainerHigh(true) : Tones.surfaceContainer(false);
        if (tone != 0) return tone;
        try {
            return gb.i.f();
        } catch (Throwable ex) {
            return sync(dark, 0xFFFFFFFF, 0xFF2B2930);
        }
    }

    /** A segment of a list in a sheet: brighter than the sheet in either mode. */
    static int surfaceBright(boolean dark) {
        return Parts.or(Tones.tone(Tones.NEUTRAL, dark ? 24 : 98), sync(dark, 0xFFFEF7FF, 0xFF3B383E));
    }

    /** A sheet's or a menu's own container. */
    static int containerLow(boolean dark) {
        return Parts.or(Tones.surfaceContainerLow(dark), sync(dark, 0xFFF7F2FA, 0xFF1D1B20));
    }

    static int container(boolean dark) {
        return Parts.or(Tones.surfaceContainer(dark), sync(dark, 0xFFF3EDF7, 0xFF211F26));
    }

    static int containerHigh(boolean dark) {
        return Parts.or(Tones.surfaceContainerHigh(dark), sync(dark, 0xFFECE6F0, 0xFF2B2930));
    }

    static int containerHighest(boolean dark) {
        return Parts.or(Tones.surfaceContainerHighest(dark), sync(dark, 0xFFE6E0E9, 0xFF36343B));
    }

    static int onSurface(boolean dark) {
        return Parts.or(Tones.onSurface(dark), sync(dark, 0xFF1D1B20, 0xFFE6E0E9));
    }

    static int onSurfaceVariant(boolean dark) {
        return Parts.or(Tones.onSurfaceVariant(dark), sync(dark, 0xFF49454F, 0xFFCAC4D0));
    }

    static int outline(boolean dark) {
        return Parts.or(Tones.outline(dark), sync(dark, 0xFF79747E, 0xFF938F99));
    }

    static int outlineVariant(boolean dark) {
        return Parts.or(Tones.outlineVariant(dark), sync(dark, 0xFFCAC4D0, 0xFF49454F));
    }

    /** The accent: the wallpaper's primary, or Sync's own accent. */
    static int primary(boolean dark) {
        int tone = Tones.primary(dark);
        if (tone != 0) return tone;
        try {
            return gb.i.q();
        } catch (Throwable ex) {
            return sync(dark, 0xFF6750A4, 0xFFD0BCFF);
        }
    }

    static int onPrimary(boolean dark) {
        return Parts.or(Tones.onPrimary(dark), sync(dark, 0xFFFFFFFF, 0xFF381E72));
    }

    static int primaryContainer(boolean dark) {
        int tone = Tones.primaryContainer(dark);
        if (tone != 0) return tone;
        return blend(primary(dark), surface(dark), dark ? 0.6f : 0.75f);
    }

    static int onPrimaryContainer(boolean dark) {
        int tone = Tones.onPrimaryContainer(dark);
        if (tone != 0) return tone;
        return dark ? 0xFFEADDFF : 0xFF21005D;
    }

    static int secondaryContainer(boolean dark) {
        int tone = Tones.secondaryContainer(dark);
        if (tone != 0) return tone;
        return blend(primary(dark), surface(dark), dark ? 0.7f : 0.82f);
    }

    static int onSecondaryContainer(boolean dark) {
        return Parts.or(Tones.onSecondaryContainer(dark), onSurface(dark));
    }

    static int secondary(boolean dark) {
        return Parts.or(Tones.secondary(dark), primary(dark));
    }

    static int tertiaryContainer(boolean dark) {
        int tone = Tones.tertiaryContainer(dark);
        if (tone != 0) return tone;
        return secondaryContainer(dark);
    }

    static int onTertiaryContainer(boolean dark) {
        return Parts.or(Tones.onTertiaryContainer(dark), onSecondaryContainer(dark));
    }

    /** Material's pressed state layer: the ink at a tenth. */
    static int stateLayer(boolean dark) {
        return withAlpha(onSurface(dark), 0x1A);
    }

    static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    static int blend(int from, int to, float share) {
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * share),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * share),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * share));
    }
}
