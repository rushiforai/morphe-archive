package dev.electroundead.gboardvoice.iosemoji;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ReplacementSpan;
import android.util.Log;

import android.app.Application;

/**
 * Runtime hooks for rendering Gboard's emoji picker, popups, keys, and suggestions with the
 * bundled Apple Color Emoji font while leaving regular text untouched.
 */
public final class GboardIosEmojiRuntime {
    static final String FONT_ASSET_PATH = "fonts/AppleColorEmoji.ttf";
    private static final String TAG = "GboardPatches";
    private static final char ZWJ = '\u200D';
    private static final char VS15 = '\uFE0E';
    private static final char VS16 = '\uFE0F';
    private static final char KEYCAP = '\u20E3';

    private static final Object FONT_LOCK = new Object();
    private static final Object GLYPH_LOCK = new Object();

    private static volatile boolean fontLoadAttempted;
    private static volatile Typeface rawAppleTypeface;
    private static volatile Typeface drawAppleTypeface;
    private static volatile Paint glyphProbePaint;
    private static volatile Boolean cachedEnabled;

    private GboardIosEmojiRuntime() {
    }

    public static void onPreferenceChanged(boolean enabled) {
        cachedEnabled = Boolean.valueOf(enabled);
    }

    /** Used by unit tests to reset cached state. */
    static void resetForTesting() {
        synchronized (FONT_LOCK) {
            fontLoadAttempted = false;
            rawAppleTypeface = null;
            drawAppleTypeface = null;
            glyphProbePaint = null;
        }
        cachedEnabled = null;
    }

    private static Context resolveAppContext() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app instanceof Application) {
                return ((Application) app).getApplicationContext();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static boolean isEnabled() {
        Boolean cached = cachedEnabled;
        if (cached != null) {
            return cached.booleanValue();
        }
        Context ctx = resolveAppContext();
        if (ctx != null) {
            boolean enabled = dev.electroundead.gboardvoice.VoiceSettings.isIosEmojiEnabled(ctx);
            cachedEnabled = Boolean.valueOf(enabled);
            return enabled;
        }
        return true;
    }

    /**
     * Applies Apple Color Emoji typeface to an EmojiView background TextPaint.
     * Returns true when Gboard should skip EmojiCompat span wrapping and draw directly.
     */
    public static boolean applyEmojiTypeface(Paint paint) {
        try {
            if (paint == null || !isEnabled()) {
                return false;
            }
            Typeface tf = getDrawTypeface();
            if (tf == null) {
                return false;
            }
            paint.setTypeface(tf);
            return true;
        } catch (Throwable failure) {
            Log.w(TAG, "applyEmojiTypeface failed", failure);
            return false;
        }
    }

    /**
     * Replaces EmojiCompat ReplacementSpan rendering so any EmojiSpan draws with Apple Color Emoji.
     */
    public static boolean drawEmojiSpan(
            Canvas canvas,
            CharSequence text,
            int start,
            int end,
            float x,
            int top,
            int y,
            int bottom,
            Paint paint) {
        try {
            if (!isEnabled()
                    || canvas == null
                    || text == null
                    || paint == null
                    || start < 0
                    || end <= start
                    || end > text.length()) {
                return false;
            }
            Typeface tf = getDrawTypeface();
            if (tf == null) {
                return false;
            }
            Typeface prev = paint.getTypeface();
            paint.setTypeface(tf);
            canvas.drawText(text, start, end, x, (float) y, paint);
            paint.setTypeface(prev);
            return true;
        } catch (Throwable failure) {
            Log.w(TAG, "drawEmojiSpan failed", failure);
            return false;
        }
    }

    /**
     * TransformationMethod hook for TransformationTextViewHelper.
     * Returns null when disabled so stock EmojiCompat logic runs; otherwise returns a
     * CharSequence with IosEmojiSpan applied only to emoji runs (leaving plain text untouched).
     */
    public static CharSequence transformText(CharSequence text) {
        try {
            if (!isEnabled()) {
                return null;
            }
            if (TextUtils.isEmpty(text)) {
                return text;
            }
            if (text instanceof Spanned spanned
                    && spanned.getSpans(0, spanned.length(), IosEmojiSpan.class).length > 0) {
                return text;
            }
            if (!mightContainEmoji(text) || getDrawTypeface() == null) {
                return text;
            }
            return applyIosEmojiSpans(text, GboardIosEmojiRuntime::hasAppleGlyph);
        } catch (Throwable failure) {
            Log.w(TAG, "transformText failed", failure);
            return null;
        }
    }

    /**
     * Used by AutoCenterScaleTextView.setText so keys/candidates containing emojis route through
     * TextView + TransformationMethod instead of raw Canvas.drawText.
     */
    public static boolean shouldUsePlatformTextViewForEmoji(CharSequence text) {
        try {
            if (!isEnabled() || TextUtils.isEmpty(text) || !mightContainEmoji(text)) {
                return false;
            }
            if (getDrawTypeface() == null) {
                return false;
            }
            return findNextEmojiRun(text, 0, GboardIosEmojiRuntime::hasAppleGlyph) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * UnicodeRenderableChecker hook: returns 1 when AppleColorEmoji supports the emoji,
     * -1 when disabled or unknown (deferring to stock checker), 0 for empty input.
     */
    public static int hasGlyphIfEnabled(String text) {
        try {
            if (!isEnabled()) {
                return -1;
            }
            if (text == null || text.isEmpty()) {
                return 0;
            }
            if (getRawTypeface() == null) {
                return -1;
            }
            return hasAppleGlyph(text) ? 1 : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static Typeface getDrawTypeface() {
        ensureTypefacesLoaded();
        return drawAppleTypeface;
    }

    static Typeface getRawTypeface() {
        ensureTypefacesLoaded();
        return rawAppleTypeface;
    }

    private static void ensureTypefacesLoaded() {
        if (fontLoadAttempted) {
            return;
        }
        synchronized (FONT_LOCK) {
            if (fontLoadAttempted) {
                return;
            }
            Context context = resolveAppContext();
            if (context == null) {
                return;
            }
            fontLoadAttempted = true;
            try {
                AssetManager assets = context.getAssets();
                if (assets == null) {
                    return;
                }
                Typeface raw = Typeface.createFromAsset(assets, FONT_ASSET_PATH);
                rawAppleTypeface = raw;
                Paint probe = new Paint();
                probe.setTypeface(raw);
                glyphProbePaint = probe;

                Typeface draw = raw;
                if (Build.VERSION.SDK_INT >= 29) {
                    try {
                        Font font = new Font.Builder(assets, FONT_ASSET_PATH).build();
                        FontFamily family = new FontFamily.Builder(font).build();
                        draw = new Typeface.CustomFallbackBuilder(family)
                                .setSystemFallback("sans-serif")
                                .build();
                    } catch (Throwable fallbackIgnored) {
                        draw = raw;
                    }
                }
                drawAppleTypeface = draw;
            } catch (Throwable failure) {
                Log.w(TAG, "Failed to load " + FONT_ASSET_PATH, failure);
            }
        }
    }

    private static boolean hasAppleGlyph(String sequence) {
        Paint probe = glyphProbePaint;
        if (probe == null || sequence == null || sequence.isEmpty()) {
            return false;
        }
        synchronized (GLYPH_LOCK) {
            return probe.hasGlyph(sequence);
        }
    }

    interface GlyphChecker {
        boolean hasGlyph(String sequence);
    }

    static boolean mightContainEmoji(CharSequence text) {
        int len = text.length();
        for (int i = 0; i < len; i++) {
            char ch = text.charAt(i);
            if (ch >= 0x203C || ch == 0x00A9 || ch == 0x00AE || ch == KEYCAP
                    || Character.isHighSurrogate(ch)) {
                return true;
            }
        }
        return false;
    }

    static CharSequence applyIosEmojiSpans(CharSequence text, GlyphChecker checker) {
        int len = text.length();
        SpannableString spannable = null;
        int index = 0;
        while (index < len) {
            long packed = findEmojiRunAt(text, index, checker);
            if (packed >= 0L) {
                int start = (int) (packed >>> 32);
                int end = (int) packed;
                if (spannable == null) {
                    spannable = new SpannableString(text);
                }
                spannable.setSpan(new IosEmojiSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                index = end;
            } else {
                int cp = Character.codePointAt(text, index);
                index += Character.charCount(cp);
            }
        }
        return spannable != null ? spannable : text;
    }

    static long[] findNextEmojiRun(CharSequence text, int fromIndex, GlyphChecker checker) {
        int len = text.length();
        int i = fromIndex;
        while (i < len) {
            long packed = findEmojiRunAt(text, i, checker);
            if (packed >= 0L) {
                return new long[]{packed >>> 32, (int) packed};
            }
            int cp = Character.codePointAt(text, i);
            i += Character.charCount(cp);
        }
        return null;
    }

    /**
     * Attempts to match an emoji sequence starting at {@code start} without matching bare ASCII
     * digits/punctuation or text-presentation symbols.
     *
     * @return packed {@code ((long) start << 32) | (end & 0xFFFFFFFFL)} or {@code -1L}
     */
    static long findEmojiRunAt(CharSequence text, int start, GlyphChecker checker) {
        int len = text.length();
        if (start >= len) {
            return -1L;
        }

        int cp = Character.codePointAt(text, start);
        int end = start + Character.charCount(cp);

        // 1. Keycap sequences: [0-9#*] + optional FE0F + 20E3
        if (isKeycapBase(cp)) {
            int pos = end;
            if (pos < len && text.charAt(pos) == VS16) {
                pos++;
            }
            if (pos < len && text.charAt(pos) == KEYCAP) {
                pos++;
                if (checker.hasGlyph(text.subSequence(start, pos).toString())) {
                    return packRange(start, pos);
                }
            }
            return -1L;
        }

        // 2. Regional Indicator flag pairs (U+1F1E6..U+1F1FF)
        if (isRegionalIndicator(cp)) {
            if (end < len) {
                int nextCp = Character.codePointAt(text, end);
                if (isRegionalIndicator(nextCp)) {
                    int flagEnd = end + Character.charCount(nextCp);
                    if (checker.hasGlyph(text.subSequence(start, flagEnd).toString())) {
                        return packRange(start, flagEnd);
                    }
                }
            }
            return -1L;
        }

        // 3. Tag sequences (e.g., England/Scotland/Wales flags starting with U+1F3F4)
        if (cp == 0x1F3F4 && end < len) {
            int pos = end;
            int firstTag = Character.codePointAt(text, pos);
            if (firstTag >= 0xE0020 && firstTag <= 0xE007E) {
                while (pos < len) {
                    int tagCp = Character.codePointAt(text, pos);
                    int tagLen = Character.charCount(tagCp);
                    if (tagCp >= 0xE0020 && tagCp <= 0xE007E) {
                        pos += tagLen;
                    } else if (tagCp == 0xE007F) {
                        pos += tagLen;
                        if (checker.hasGlyph(text.subSequence(start, pos).toString())) {
                            return packRange(start, pos);
                        }
                        break;
                    } else {
                        break;
                    }
                }
            }
        }

        // 4. Supplementary emoji blocks or BMP emoji / VS16 / ZWJ sequences
        boolean supplementary = cp >= 0x1F000 && cp <= 0x1FAFF;
        boolean bmpDefaultEmoji = isBmpEmojiPresentation(cp);
        boolean bmpOptional = !supplementary && !bmpDefaultEmoji && isBmpOptionalEmoji(cp);
        if (!supplementary && !bmpDefaultEmoji && !bmpOptional) {
            return -1L;
        }

        int pos = end;
        boolean hasVs16 = false;
        boolean hasVs15 = false;
        if (pos < len) {
            char next = text.charAt(pos);
            if (next == VS16) {
                hasVs16 = true;
                pos++;
            } else if (next == VS15) {
                hasVs15 = true;
            }
        }

        if (hasVs15) {
            return -1L;
        }

        // Optional skin tone modifier (U+1F3FB..U+1F3FF)
        if (pos < len) {
            int modCp = Character.codePointAt(text, pos);
            if (isSkinToneModifier(modCp)) {
                pos += Character.charCount(modCp);
                if (pos < len && text.charAt(pos) == VS16) {
                    hasVs16 = true;
                    pos++;
                }
            }
        }

        // ZWJ sequences
        boolean hasZwj = false;
        while (pos < len && text.charAt(pos) == ZWJ) {
            int afterZwj = pos + 1;
            if (afterZwj >= len) {
                break;
            }
            int nextCp = Character.codePointAt(text, afterZwj);
            if (!isEmojiComponent(nextCp)) {
                break;
            }
            hasZwj = true;
            pos = afterZwj + Character.charCount(nextCp);
            if (pos < len && text.charAt(pos) == VS16) {
                pos++;
            }
            if (pos < len) {
                int modCp = Character.codePointAt(text, pos);
                if (isSkinToneModifier(modCp)) {
                    pos += Character.charCount(modCp);
                    if (pos < len && text.charAt(pos) == VS16) {
                        pos++;
                    }
                }
            }
        }

        if (bmpOptional && !hasVs16 && !hasZwj) {
            return -1L;
        }

        String candidate = text.subSequence(start, pos).toString();
        if (checker.hasGlyph(candidate)) {
            return packRange(start, pos);
        }
        return -1L;
    }

    private static long packRange(int start, int end) {
        return (((long) start) << 32) | (end & 0xFFFFFFFFL);
    }

    private static boolean isKeycapBase(int cp) {
        return (cp >= '0' && cp <= '9') || cp == '#' || cp == '*';
    }

    private static boolean isRegionalIndicator(int cp) {
        return cp >= 0x1F1E6 && cp <= 0x1F1FF;
    }

    private static boolean isSkinToneModifier(int cp) {
        return cp >= 0x1F3FB && cp <= 0x1F3FF;
    }

    private static boolean isEmojiComponent(int cp) {
        return (cp >= 0x1F000 && cp <= 0x1FAFF)
                || isBmpEmojiPresentation(cp)
                || isBmpOptionalEmoji(cp)
                || (cp >= 0x2600 && cp <= 0x27BF);
    }

    private static boolean isBmpEmojiPresentation(int cp) {
        return cp == 0x231A || cp == 0x231B
                || (cp >= 0x23E9 && cp <= 0x23EC)
                || cp == 0x23F0 || cp == 0x23F3
                || cp == 0x25FD || cp == 0x25FE
                || cp == 0x2614 || cp == 0x2615
                || (cp >= 0x2648 && cp <= 0x2653)
                || cp == 0x267F || cp == 0x2693 || cp == 0x26A1
                || cp == 0x26AA || cp == 0x26AB
                || cp == 0x26BD || cp == 0x26BE
                || cp == 0x26C4 || cp == 0x26C5 || cp == 0x26CE
                || cp == 0x26D4 || cp == 0x26EA
                || cp == 0x26F2 || cp == 0x26F3 || cp == 0x26F5 || cp == 0x26FA || cp == 0x26FD
                || cp == 0x2705 || cp == 0x270A || cp == 0x270B || cp == 0x2728
                || cp == 0x274C || cp == 0x274E
                || (cp >= 0x2753 && cp <= 0x2755) || cp == 0x2757
                || cp == 0x2764
                || (cp >= 0x2795 && cp <= 0x2797)
                || cp == 0x27B0 || cp == 0x27BF
                || cp == 0x2B1B || cp == 0x2B1C || cp == 0x2B50 || cp == 0x2B55;
    }

    private static boolean isBmpOptionalEmoji(int cp) {
        return cp == 0x00A9 || cp == 0x00AE
                || cp == 0x203C || cp == 0x2049
                || cp == 0x2122 || cp == 0x2139
                || (cp >= 0x2194 && cp <= 0x2199)
                || cp == 0x21A9 || cp == 0x21AA
                || cp == 0x2328 || cp == 0x23CF
                || (cp >= 0x23ED && cp <= 0x23EF)
                || cp == 0x23F1 || cp == 0x23F2
                || (cp >= 0x23F8 && cp <= 0x23FA)
                || cp == 0x24C2
                || cp == 0x25AA || cp == 0x25AB || cp == 0x25B6 || cp == 0x25C0
                || cp == 0x25FB || cp == 0x25FC
                || (cp >= 0x2600 && cp <= 0x27BF)
                || cp == 0x2934 || cp == 0x2935
                || (cp >= 0x2B05 && cp <= 0x2B07)
                || cp == 0x3030 || cp == 0x303D
                || cp == 0x3297 || cp == 0x3299;
    }

    public static final class IosEmojiSpan extends ReplacementSpan {
        @Override
        public int getSize(
                Paint paint,
                CharSequence text,
                int start,
                int end,
                Paint.FontMetricsInt fm) {
            if (fm != null) {
                paint.getFontMetricsInt(fm);
            }
            Typeface tf = getDrawTypeface();
            if (tf == null) {
                return Math.max(1, Math.round(paint.measureText(text, start, end)));
            }
            Typeface prev = paint.getTypeface();
            paint.setTypeface(tf);
            int width = Math.round(paint.measureText(text, start, end));
            paint.setTypeface(prev);
            return Math.max(1, width);
        }

        @Override
        public void draw(
                Canvas canvas,
                CharSequence text,
                int start,
                int end,
                float x,
                int top,
                int y,
                int bottom,
                Paint paint) {
            Typeface tf = getDrawTypeface();
            Typeface prev = paint.getTypeface();
            if (tf != null) {
                paint.setTypeface(tf);
            }
            canvas.drawText(text, start, end, x, (float) y, paint);
            paint.setTypeface(prev);
        }
    }
}
