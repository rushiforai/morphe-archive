package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shows what an AI edit changed, above the quick actions: removed words are struck through, new
 * ones underlined, all in the grays of the keyboard theme.
 */
final class RamblerChangesView {
    static final String TAG = "rambler_post_ai_changes";
    private static final int MAX_HEIGHT_DP = 92;
    /** Above this many word pairs, comparing would take too long for a tap. */
    private static final long MAX_COMPARED_PAIRS = 1_000_000L;

    enum Kind { SAME, REMOVED, ADDED }

    static final class Part {
        final Kind kind;
        final String text;

        Part(Kind kind, String text) {
            this.kind = kind;
            this.text = text;
        }
    }

    private static final class Word {
        final String text;
        final String key;
        /** What stood before the word: nothing, a space or a line break. */
        final String gap;

        Word(String text, String gap) {
            this.text = text;
            this.gap = gap;
            this.key = keyOf(text);
        }
    }

    private RamblerChangesView() {
    }

    static boolean differs(String before, String after) {
        return before != null && after != null
                && !before.trim().isEmpty() && !before.trim().equals(after.trim());
    }

    /**
     * The edit as one text, or null when too little is left of the original to mark single words,
     * as in a translation.
     */
    static List<Part> compare(String before, String after) {
        List<Word> a = split(before);
        List<Word> b = split(after);
        int n = a.size();
        int m = b.size();
        if (n == 0 || m == 0) {
            return null;
        }
        int start = 0;
        while (start < n && start < m && a.get(start).key.equals(b.get(start).key)) {
            start++;
        }
        int end = 0;
        while (end < n - start && end < m - start
                && a.get(n - 1 - end).key.equals(b.get(m - 1 - end).key)) {
            end++;
        }
        int rows = n - start - end;
        int cols = m - start - end;
        if ((long) rows * cols > MAX_COMPARED_PAIRS) {
            return null;
        }
        int[][] common = new int[rows + 1][cols + 1];
        for (int i = rows - 1; i >= 0; i--) {
            for (int j = cols - 1; j >= 0; j--) {
                common[i][j] = a.get(start + i).key.equals(b.get(start + j).key)
                        ? common[i + 1][j + 1] + 1
                        : Math.max(common[i + 1][j], common[i][j + 1]);
            }
        }
        int kept = start + end + common[0][0];
        if (kept * 2 < Math.min(n, m)) {
            return null;
        }

        List<Part> parts = new ArrayList<Part>();
        for (int k = 0; k < start; k++) {
            addKept(parts, a.get(k), b.get(k));
        }
        int i = 0;
        int j = 0;
        while (i < rows || j < cols) {
            List<Word> added = new ArrayList<Word>();
            while ((i < rows || j < cols) && !(i < rows && j < cols
                    && a.get(start + i).key.equals(b.get(start + j).key))) {
                if (j >= cols || (i < rows && common[i + 1][j] >= common[i][j + 1])) {
                    add(parts, Kind.REMOVED, a.get(start + i++));
                } else {
                    added.add(b.get(start + j++));
                }
            }
            for (Word word : added) {
                add(parts, Kind.ADDED, word);
            }
            if (i < rows && j < cols) {
                addKept(parts, a.get(start + i++), b.get(start + j++));
            }
        }
        for (int k = end; k > 0; k--) {
            addKept(parts, a.get(n - k), b.get(m - k));
        }
        return parts;
    }

    /** A word that only got a capital letter or a comma counts as new, without the old one. */
    private static void addKept(List<Part> parts, Word before, Word after) {
        add(parts, before.text.equals(after.text) ? Kind.SAME : Kind.ADDED, after);
    }

    private static void add(List<Part> parts, Kind kind, Word word) {
        Part last = parts.isEmpty() ? null : parts.get(parts.size() - 1);
        String gap = last == null ? "" : word.gap;
        if (last != null && last.kind == Kind.REMOVED && gap.isEmpty()
                && !isWrittenWithoutSpaces(last.text.codePointBefore(last.text.length()))
                && !isWrittenWithoutSpaces(word.text.codePointAt(0))) {
            // The first word of the new text has no space before it, but now follows an old word.
            gap = " ";
        }
        if (last != null && last.kind == kind) {
            parts.set(parts.size() - 1, new Part(kind, last.text + gap + word.text));
            return;
        }
        if (!gap.isEmpty()) {
            // Kept apart, so the space between two parts is never struck through or underlined.
            parts.add(new Part(Kind.SAME, gap));
        }
        parts.add(new Part(kind, word.text));
    }

    /** Splits at spaces, and between the characters of scripts that don't use them. */
    private static List<Word> split(String text) {
        List<Word> words = new ArrayList<Word>();
        if (text == null) {
            return words;
        }
        StringBuilder current = new StringBuilder();
        String gap = "";
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            boolean space = Character.isWhitespace(cp) || Character.isSpaceChar(cp);
            boolean single = !space && isWrittenWithoutSpaces(cp);
            if ((space || single) && current.length() > 0) {
                words.add(new Word(current.toString(), gap));
                current.setLength(0);
                gap = "";
            }
            if (space) {
                gap = cp == '\n' || "\n".equals(gap) ? "\n" : " ";
            } else if (single) {
                words.add(new Word(new String(Character.toChars(cp)), gap));
                gap = "";
            } else {
                current.appendCodePoint(cp);
            }
        }
        if (current.length() > 0) {
            words.add(new Word(current.toString(), gap));
        }
        return words;
    }

    private static boolean isWrittenWithoutSpaces(int cp) {
        if (Character.isIdeographic(cp)) {
            return true;
        }
        Character.UnicodeBlock block = Character.UnicodeBlock.of(cp);
        return block == Character.UnicodeBlock.HIRAGANA
                || block == Character.UnicodeBlock.KATAKANA
                || block == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS;
    }

    /** The word without case and punctuation, so "today" and "Today." are the same word. */
    private static String keyOf(String word) {
        StringBuilder key = new StringBuilder(word.length());
        for (int i = 0; i < word.length(); ) {
            int cp = word.codePointAt(i);
            i += Character.charCount(cp);
            int type = Character.getType(cp);
            if (Character.isLetterOrDigit(cp)
                    || type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK) {
                key.appendCodePoint(cp);
            }
        }
        return key.length() == 0 ? word : key.toString().toLowerCase(Locale.ROOT);
    }

    static View create(
            Context context, float density, int background, int textColor, String before, String after) {
        final int maxHeight = Math.round(MAX_HEIGHT_DP * density);
        ScrollView scroll = new ScrollView(context) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST));
            }
        };
        scroll.setTag(TAG);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(Math.round(16f * density));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(18f * density);
        bg.setColor(background);
        scroll.setBackground(bg);

        TextView text = new TextView(context);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        text.setLineSpacing(3f * density, 1f);
        text.setTextColor(withAlpha(textColor, 0.72f));
        int side = Math.round(14f * density);
        int top = Math.round(9f * density);
        text.setPadding(side, top, side, top);
        text.setText(style(context, density, textColor, before, after));
        scroll.addView(text, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private static CharSequence style(
            Context context, float density, int textColor, String before, String after) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        List<Part> parts = compare(before, after);
        if (parts == null) {
            out.append(RamblerText.get(context, R.string.rambler_pd_undo_chip_original))
                    .append(": ");
            int from = out.length();
            out.append(before.trim());
            out.setSpan(new ForegroundColorSpan(textColor),
                    from, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return out;
        }
        for (Part part : parts) {
            int from = out.length();
            out.append(part.text);
            if (part.kind == Kind.REMOVED) {
                out.setSpan(new StrikethroughSpan(),
                        from, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                out.setSpan(new ForegroundColorSpan(withAlpha(textColor, 0.62f)),
                        from, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else if (part.kind == Kind.ADDED) {
                out.setSpan(new AddedSpan(textColor, withAlpha(textColor, 0.55f), density),
                        from, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return out;
    }

    static int withAlpha(int color, float alpha) {
        return (color & 0x00FFFFFF) | (Math.round((color >>> 24) * alpha) << 24);
    }

    private static final class AddedSpan extends CharacterStyle {
        private final int color;
        private final int lineColor;
        private final float lineWidth;

        AddedSpan(int color, int lineColor, float lineWidth) {
            this.color = color;
            this.lineColor = lineColor;
            this.lineWidth = lineWidth;
        }

        @Override
        public void updateDrawState(TextPaint paint) {
            paint.setColor(color);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                paint.underlineColor = lineColor;
                paint.underlineThickness = lineWidth;
            } else {
                paint.setUnderlineText(true);
            }
        }
    }

    /** The small arrow behind the label of the action whose changes can be opened. */
    static final class Arrow extends Drawable {
        private final TextView label;
        private final boolean open;
        private final int width;
        private final int height;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        /** Takes its color from {@code label}, so it follows when the label is recolored. */
        Arrow(TextView label, boolean open, float density) {
            this.label = label;
            this.open = open;
            this.width = Math.round(9f * density);
            this.height = Math.round(5f * density);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.5f * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        boolean isOpen() {
            return open;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float inset = paint.getStrokeWidth() * 0.5f;
            float outer = open ? b.bottom - inset : b.top + inset;
            float tip = open ? b.top + inset : b.bottom - inset;
            path.rewind();
            path.moveTo(b.left + inset, outer);
            path.lineTo(b.exactCenterX(), tip);
            path.lineTo(b.right - inset, outer);
            paint.setColor(withAlpha(label.getCurrentTextColor(), 0.8f));
            canvas.drawPath(path, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return width;
        }

        @Override
        public int getIntrinsicHeight() {
            return height;
        }

        @Override
        public void setAlpha(int alpha) {
            // The label decides.
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
