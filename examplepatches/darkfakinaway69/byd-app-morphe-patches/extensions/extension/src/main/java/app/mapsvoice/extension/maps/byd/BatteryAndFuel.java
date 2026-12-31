package app.mapsvoice.extension.maps.byd;

import android.text.SpannableStringBuilder;
import android.text.Spanned;

/**
 * What a hybrid has left on arrival, as Maps shows it: "[battery] 25% · [fuel] 62%", each icon before its number (owner,
 * 2026-12-27). Where Maps' value for the battery on arrival holds such a text, the patch takes Maps' own battery icon out
 * of it: it would stand behind the text, beside the fuel.
 */
public final class BatteryAndFuel extends SpannableStringBuilder {
    /** [before] and [after] are Maps' words around its percentage, [sign] its percent sign as the language writes it. */
    BatteryAndFuel(String before, int battery, String sign, String after, int fuel) {
        append(before);
        icon(BatteryGlyph.FALLBACK, new BatteryGlyph(battery)).append(battery + sign + after + " \u00B7 ");
        icon(FuelIcon.FALLBACK, new FuelIcon()).append(fuel + sign);
    }

    private SpannableStringBuilder icon(String letter, Object drawn) {
        append(letter, drawn, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return append(' ');
    }
}
