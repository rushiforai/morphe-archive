package app.southstar21.extension.shared.bar;

import android.content.Context;
import android.graphics.Color;

import app.southstar21.extension.shared.settings.SystemColors;

/**
 * The colors of a button that goes with the bar: the bar's own on glass and solid ones, the open tab's on an
 * Expressive one, as those stand out from it. Doesn't change.
 */
public final class SideLook {
    /** Both opaque. */
    public final int fill, ink;

    private SideLook(int fill, int ink) {
        this.fill = fill | 0xFF000000;
        this.ink = ink | 0xFF000000;
    }

    /** For a button of the app's own, as the bar is set now. Reads resources: not for every frame. */
    public static SideLook now(Context context, boolean dark) {
        BarStyle style = BarStyle.get();
        if (style.expressive == ExpressiveLayout.NONE) return new SideLook(style.material(dark, 255), ink(dark));
        return of(ExpressiveColors.now(context, dark), style.expressive, style.expressiveLook.fill);
    }

    static SideLook of(ExpressiveColors colors, int kind, int fill) {
        if (kind == ExpressiveLayout.GLOW) return new SideLook(colors.mark, colors.onMark);
        // The docked bar's open tab is a pale one, and the button stands on the page: Material's own for that.
        if (kind == ExpressiveLayout.DOCKED) return new SideLook(colors.primaryContainer, colors.onPrimaryContainer);
        ExpressiveColors.Bar bar = colors.bar(kind, fill);
        return new SideLook(bar.mark, bar.on);
    }

    /** The open tab's icon on a glass or solid bar. */
    static int ink(boolean dark) {
        int own = BarKit.app().ink(dark, true);
        return own != 0 ? own : dark ? Color.WHITE : SystemColors.INK_ON_LIGHT;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SideLook && ((SideLook) other).fill == fill && ((SideLook) other).ink == ink;
    }

    @Override
    public int hashCode() {
        return 31 * fill + ink;
    }
}
