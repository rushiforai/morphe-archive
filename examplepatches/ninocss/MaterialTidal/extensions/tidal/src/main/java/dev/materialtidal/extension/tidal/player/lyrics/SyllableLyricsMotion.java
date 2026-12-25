package dev.materialtidal.extension.tidal.player.lyrics;

/**
 * Pure-Java math and script-safety helpers for syllable-, word-, and line-synced lyric motion.
 * Zero Android dependencies so JVM unit tests verify sweep, wave, and timing logic directly.
 */
public final class SyllableLyricsMotion {

    private SyllableLyricsMotion() {
    }

    /**
     * Ensures consecutive syllable slices within a word are strictly monotonic
     * ({@code starts[i] >= ends[i - 1]}) and have at least 1 ms duration.
     * Overlapping AI-aligned timestamps are split at their clamped midpoint.
     */
    public static void normalizeSliceTimings(long[] starts, long[] ends) {
        if (starts == null || ends == null) {
            return;
        }
        int n = Math.min(starts.length, ends.length);
        if (n == 0) {
            return;
        }
        if (starts[0] < 0L) {
            starts[0] = 0L;
        }
        if (ends[0] < starts[0] + 1L) {
            ends[0] = starts[0] + 1L;
        }
        for (int i = 1; i < n; i++) {
            if (starts[i] < 0L) {
                starts[i] = 0L;
            }
            if (ends[i] < starts[i] + 1L) {
                ends[i] = starts[i] + 1L;
            }
            if (starts[i] < ends[i - 1]) {
                long rawMid = starts[i] + (ends[i - 1] - starts[i]) / 2L;
                long minMid = starts[i - 1] + 1L;
                long maxMid = ends[i] - 1L;
                if (minMid <= maxMid) {
                    long mid = Math.max(minMid, Math.min(maxMid, rawMid));
                    ends[i - 1] = mid;
                    starts[i] = mid;
                } else {
                    long boundary = ends[i - 1];
                    starts[i] = boundary;
                    if (ends[i] < boundary + 1L) {
                        ends[i] = boundary + 1L;
                    }
                }
            }
            if (ends[i] < starts[i] + 1L) {
                ends[i] = starts[i] + 1L;
            }
        }
    }

    /**
     * Computes eased intra-slice progress in {@code [0..1]}.
     * Short syllables stay nearly linear for crisp beat-locking, while sustained
     * slices glide smoothly across long words.
     */
    public static float computeSliceProgress(long posMs, long startMs, long endMs) {
        if (posMs <= startMs) {
            return 0f;
        }
        if (posMs >= endMs) {
            return 1f;
        }
        long dur = Math.max(1L, endMs - startMs);
        float t = clamp01((posMs - startMs) / (float) dur);
        // Smootherstep has zero first and second derivatives at both ends. Keeping a
        // mostly-linear component avoids a noticeable pause at every syllable boundary.
        float smooth = t * t * t * (t * (t * 6f - 15f) + 10f);
        if (dur < 280L) {
            return 0.94f * t + 0.06f * smooth;
        }
        return 0.86f * t + 0.14f * smooth;
    }

    /**
     * Smooths a visual sweep frontier without overshoot. The caller snaps large jumps
     * (seeks or track changes), while normal playback gets a short, stable easing tail.
     */
    public static float smoothSweepPosition(
            float currentPx,
            float targetPx,
            float dtSeconds,
            boolean snap
    ) {
        if (snap || dtSeconds <= 0f) {
            return targetPx;
        }
        float alpha = 1f - (float) Math.exp(-34f * clamp01(dtSeconds));
        float next = currentPx + (targetPx - currentPx) * alpha;
        return Math.abs(targetPx - next) < 0.05f ? targetPx : next;
    }

    /**
     * Returns {@code true} for BMP text whose glyphs can be measured independently
     * (Latin incl. umlauts, Cyrillic, Greek, digits, punctuation). The renderer uses
     * unshaped per-glyph advances so kerning/ligature prefix widths cannot misalign
     * the drawing. Returns {@code false} for emoji/surrogates, combining marks,
     * ZWJ/variation selectors, RTL, Indic, SE-Asian, and Hangul Jamo.
     */
    public static boolean supportsPerGlyphWave(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        int i = 0;
        int len = text.length();
        while (i < len) {
            int cp = text.codePointAt(i);
            if (cp > 0xFFFF) {
                return false;
            }
            int type = Character.getType(cp);
            if (type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) {
                return false;
            }
            if (cp == 0x200C || cp == 0x200D || (cp >= 0xFE00 && cp <= 0xFE0F)) {
                return false;
            }
            // Hebrew, Arabic, Syriac/Thaana, Indic/Myanmar/Thai/Lao/Tibetan/Khmer, Hangul Jamo
            if ((cp >= 0x0590 && cp <= 0x05FF)
                    || (cp >= 0x0600 && cp <= 0x06FF)
                    || (cp >= 0x0700 && cp <= 0x07BF)
                    || (cp >= 0x08A0 && cp <= 0x08FF)
                    || (cp >= 0x0900 && cp <= 0x109F)
                    || (cp >= 0x1100 && cp <= 0x11FF)
                    || (cp >= 0x1780 && cp <= 0x17FF)
                    || (cp >= 0xFB50 && cp <= 0xFDFF)
                    || (cp >= 0xFE70 && cp <= 0xFEFF)) {
                return false;
            }
            i += Character.charCount(cp);
        }
        return true;
    }

    /**
     * Decides whether a word merits per-character traveling wave animation.
     */
    public static boolean shouldUsePerGlyphWave(String text, long durationMs, int syllableCount) {
        return supportsPerGlyphWave(text)
                && text.length() >= 4
                && (text.length() >= 7 || durationMs >= 650L || syllableCount >= 2);
    }

    /**
     * Computes the feathered gradient frontier width in pixels for a sweeping word.
     * Wide/long words get a wider luminous band so internal progress stays unmistakable.
     */
    public static float computeSweepFeatherPx(float wordWidth, float textSize, float density) {
        if (wordWidth >= textSize * 2.2f) {
            return clamp(textSize * 0.62f, 15f * density, 24f * density);
        }
        return clamp(wordWidth * 0.55f, 9f * density, Math.max(9f * density, textSize * 0.58f));
    }

    /**
     * Fraction of a single glyph span that has been swept by the progress frontier.
     */
    public static float computeGlyphSungFraction(float glyphStartX, float glyphAdvance, float sweepPx) {
        return clamp01((sweepPx - glyphStartX) / Math.max(1f, glyphAdvance));
    }

    /**
     * Traveling wave lift multiplier for a character at {@code glyphCenterX} when the
     * word progress front is at {@code sweepPx}. Characters well ahead of the front
     * rest at baseline until the wave arrives.
     */
    public static float computeGlyphWaveLift(
            float glyphCenterX,
            float sweepPx,
            float wordWidth,
            float baseLift,
            boolean isLongSwell,
            float waveSpreadPx
    ) {
        float spread = Math.max(1f, waveSpreadPx);
        float dx = glyphCenterX - sweepPx;
        float norm = dx / spread;
        float crest = (float) Math.exp(-0.5 * norm * norm);
        float sungEnv = clamp01(1f - dx / (spread * 0.85f));
        float crestGain = isLongSwell ? 0.52f : 0.34f;
        return Math.max(0f, Math.min(1.42f, baseLift * (0.80f * sungEnv + crestGain * crest)));
    }

    /**
     * Traveling wave scale factor for a character at {@code glyphCenterX} relative to
     * the moving progress frontier {@code sweepPx}.
     */
    public static float computeGlyphWaveScale(
            float glyphCenterX,
            float sweepPx,
            float baseLift,
            boolean isLongSwell,
            float waveSpreadPx,
            float maxScaleBoost
    ) {
        float spread = Math.max(1f, waveSpreadPx);
        float dx = glyphCenterX - sweepPx;
        float norm = dx / (spread * 0.90f);
        float crest = (float) Math.exp(-0.5 * norm * norm);
        float sungTail = dx < 0f ? 0.45f : 0f;
        float swellMult = isLongSwell ? 1.32f : 1.0f;
        return 1.0f + Math.max(0f, baseLift) * maxScaleBoost * swellMult * (sungTail + 0.85f * crest);
    }

    /**
     * Estimates smooth reading sweep progress in {@code [0..1]} for line-synced lyrics
     * (TIDAL native and LRCLIB LRC fallback).
     */
    public static float estimateLineReadProgress(
            long posMs,
            long lineStartMs,
            long nextLineStartMs,
            int charCount
    ) {
        if (posMs <= lineStartMs) {
            return 0f;
        }
        long gapMs = nextLineStartMs > lineStartMs ? (nextLineStartMs - lineStartMs) : 4500L;
        long naturalMs = Math.max(900L, Math.min(7000L, Math.max(1, charCount) * 72L + 420L));
        long capMs = Math.max(900L, Math.round(gapMs * 0.88f));
        long effectiveDurMs = Math.min(naturalMs, capMs);
        float t = clamp01((posMs - lineStartMs) / (float) Math.max(1L, effectiveDurMs));
        float smooth = t * t * (3f - 2f * t);
        return 0.82f * t + 0.18f * smooth;
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
