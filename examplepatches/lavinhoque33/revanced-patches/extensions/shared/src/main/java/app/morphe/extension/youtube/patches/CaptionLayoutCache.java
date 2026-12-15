/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

/** One generated paragraph per language, shared by every renderer window of the session. */
final class CaptionLayoutCache {
    private record Entry(long cue, String text, int width, TextPaint metrics, StaticLayout layout) {}

    private Entry primary, secondary;

    StaticLayout get(boolean first, long cue, String text, int width, TextPaint sourcePaint) {
        Entry previous = first ? primary : secondary;
        if (previous != null && previous.cue == cue && previous.width == width && previous.text.equals(text)
                && previous.metrics.equalsForTextMeasurement(sourcePaint)) return previous.layout;

        // StaticLayout retains its paint, and drawing can update the ink color, edge, and shadow.
        TextPaint metrics = new TextPaint(sourcePaint);
        StaticLayout layout = StableCaptionBlocks.generatedLayout(text, new TextPaint(metrics), width,
                (lines, sized) -> StaticLayout.Builder.obtain(lines, 0, lines.length(), sized, width)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED)
                        .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
                        .setIncludePad(true)
                        .build());
        Entry current = new Entry(cue, text, width, metrics, layout);
        if (first) primary = current;
        else secondary = current;
        return layout;
    }
}
