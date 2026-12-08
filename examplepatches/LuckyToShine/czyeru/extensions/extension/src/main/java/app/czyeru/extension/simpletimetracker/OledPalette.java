package app.czyeru.extension.simpletimetracker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Appends OLED-friendly neon, pastel, and dark slate swatches as opaque ARGB ints ({@code < 0})
 * to {@code ColorMapper.availableColors}. {@code ResourceRepo.getColor} returns negative values directly.
 */
@SuppressWarnings("unused")
public final class OledPalette {
    private static final int[] EXTRA_SWATCHES = {
        0xFF0D0D0D, // OLED Pitch
        0xFF1E293B, // Dark Slate
        0xFFFF1744, // Neon Crimson
        0xFFFF6E40, // Warm Coral
        0xFFFFD740, // Electric Gold
        0xFF00E676, // Neon Mint
        0xFF00E5FF, // Electric Cyan
        0xFF40C4FF, // Sky Neon
        0xFF7C4DFF, // Electric Violet
        0xFFE040FB, // Neon Magenta
        0xFFFF80AB, // Pastel Rose
        0xFFB388FF  // Pastel Lavender
    };

    private OledPalette() {
    }

    public static List<Integer> extend(List<Integer> base) {
        List<Integer> combined = new ArrayList<>(base.size() + EXTRA_SWATCHES.length);
        combined.addAll(base);
        for (int argb : EXTRA_SWATCHES) {
            combined.add(argb);
        }
        return Collections.unmodifiableList(combined);
    }
}
