/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraTextSafety.java
// Java / Android API 26+ / Diacritic-safe, zero-overlap, RTL-ready typography engine (Aurora v6.0)

package app.zaxor.aurora;

import android.content.Context;
import android.graphics.Paint;
import android.text.Layout;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Eliminates text clipping, Vietnamese/Thai/Arabic diacritic cropping, and horizontal text-on-switch
 * collisions across all 8 KazeXor applications and 222 supported languages.
 */
public final class AuroraTextSafety {

    private AuroraTextSafety() {}

    /**
     * Returns {@code true} when {@code text} contains non-ASCII glyphs (Vietnamese stacked accents,
     * Thai tone marks, Arabic/Hebrew RTL, Devanagari, CJK) that require {@code includeFontPadding=true}
     * to prevent top/bottom clipping.
     */
    public static boolean needsTallDiacriticPadding(CharSequence text) {
        if (text == null || text.length() == 0) return true;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) > 0x7F) return true;
        }
        return false;
    }

    /** Configures a title TextView with diacritic safety, 2-line wrap, and high-quality line breaking. */
    public static void configureTitle(TextView tv, int maxLines) {
        if (tv == null) return;
        tv.setIncludeFontPadding(true);
        tv.setMaxLines(Math.max(1, maxLines));
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setTextAlignment(TextView.TEXT_ALIGNMENT_VIEW_START);
        tv.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        float dp = tv.getResources() != null ? tv.getResources().getDisplayMetrics().density : 1f;
        tv.setLineSpacing(1.5f * dp, 1.04f);
        tv.setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY);
        tv.setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NORMAL);
    }

    /** Configures a description/subtitle TextView with generous vertical breathing room for stacked accents. */
    public static void configureSubtitle(TextView tv, int maxLines) {
        if (tv == null) return;
        tv.setIncludeFontPadding(true);
        tv.setMaxLines(Math.max(1, maxLines));
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setTextAlignment(TextView.TEXT_ALIGNMENT_VIEW_START);
        tv.setGravity(Gravity.START);
        float dp = tv.getResources() != null ? tv.getResources().getDisplayMetrics().density : 1f;
        tv.setLineSpacing(2.0f * dp, 1.08f);
        tv.setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY);
        tv.setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NORMAL);
    }

    /** Configures a pill/chip/button label safely: preserves font padding whenever tall diacritics exist. */
    public static void configureChipOrButton(TextView tv, CharSequence label) {
        if (tv == null) return;
        tv.setIncludeFontPadding(needsTallDiacriticPadding(label));
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        tv.setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED);
    }

    /**
     * Creates a zero-overlap text column {@link LinearLayout.LayoutParams} ({@code width=0dp, weight=1f})
     * with end margin separation from right-side controls (switches, chevrons, badges).
     */
    public static LinearLayout.LayoutParams createWeightedTextColumnParams(Context ctx, int marginEndDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        int px = Math.round(marginEndDp * (ctx != null ? ctx.getResources().getDisplayMetrics().density : 1f));
        lp.setMarginEnd(px);
        return lp;
    }

    /** Enforces WCAG / TalkBack minimum 48dp touch height and 60dp comfortable row height. */
    public static void enforceRowMinHeight(ViewGroup row, Context ctx) {
        if (row == null || ctx == null) return;
        float dp = ctx.getResources().getDisplayMetrics().density;
        row.setMinimumHeight(Math.round(AuroraGeometry.MIN_ROW_HEIGHT_DP * dp));
    }

    /**
     * Tofu Shield: verifies that the device's system typeface can render non-ASCII glyphs in
     * {@code text} via {@link Paint#hasGlyph(String)} (API 23+, AnimalSniffer API 26 clean).
     * Returns {@code false} if an unrenderable glyph (missing script font) is detected so callers
     * can cleanly fall back to English or transliterated text instead of rendering tofu boxes.
     */
    public static boolean canRenderSafely(Paint paint, CharSequence text) {
        if (paint == null || text == null || text.length() == 0) return true;
        try {
            int i = 0;
            int len = text.length();
            while (i < len) {
                int cp = Character.codePointAt(text, i);
                int count = Character.charCount(cp);
                if (cp > 0x7F && !Character.isWhitespace(cp)
                        && Character.getType(cp) != Character.FORMAT) {
                    String glyph = new String(Character.toChars(cp));
                    if (!paint.hasGlyph(glyph)) {
                        return false;
                    }
                }
                i += count;
            }
            return true;
        } catch (Throwable ignored) {
            return true;
        }
    }

    /**
     * Wraps mixed LTR technical tokens (versions, counts, URLs, ASCII IDs) inside Unicode
     * Left-to-Right Isolate ({@code U+2066..U+2069}) so RTL strings (Arabic, Hebrew, Persian, Urdu)
     * never invert version numbers or punctuation.
     */
    public static String isolateBiDi(String text) {
        if (text == null || text.isEmpty()) return "";
        return "\u2066" + text + "\u2069";
    }
}
