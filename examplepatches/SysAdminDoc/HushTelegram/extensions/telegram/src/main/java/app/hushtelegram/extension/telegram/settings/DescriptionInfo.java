/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. HushGram's settings look
 * (https://github.com/SysAdminDoc/HushGram), by way of HushThreads.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 *
 */
package app.hushtelegram.extension.telegram.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.preference.Preference;
import android.preference.TwoStatePreference;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.DynamicDrawableSpan;
import android.text.style.ImageSpan;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushtelegram.extension.shared.L10n;

/**
 * A switch's description, behind a small "?" at the end of its title so the page stays short. A tap
 * on the ? opens the {@link HelpSheet} with the description and, for a switch that changes how
 * Telegram looks, a picture of the change. A screen reader keeps the description under the title,
 * and the row offers "Show description" as an action too.
 */
final class DescriptionInfo {
    /** The row action that opens the sheet, for a screen reader. */
    static final int SHOW_ACTION = 0x48540101;

    private DescriptionInfo() {
    }

    /** Whether [row] keeps its description behind a ?: every switch that has one, or a picture. */
    static boolean behindInfo(@Nullable Preference row) {
        if (!(row instanceof TwoStatePreference)) return false;
        return !TextUtils.isEmpty(row.getSummary()) || SettingPictures.has(row.getKey());
    }

    /** Whether a screen reader explores by touch, which keeps descriptions shown. */
    static boolean descriptionsShown(Context context) {
        AccessibilityManager manager = context.getSystemService(AccessibilityManager.class);
        return manager != null && manager.isEnabled() && manager.isTouchExplorationEnabled();
    }

    /** Opens [row]'s sheet. */
    static void open(Context context, Preference row) {
        HelpSheet.show(context, row.getTitle(), row.getSummary(), row.getKey());
    }

    /**
     * Puts the ? at the end of a bound [view]'s title, opening [row]'s sheet, and hides the
     * description under it unless a screen reader is on or the row is greyed out, where the line
     * under the title says why ({@link ScreenColors#restingLine}). The ? draws over an object
     * replacement character: over a space it vanished whenever something after it wrapped, since a
     * line doesn't draw the spaces at its end (S22, 2026-12-22).
     */
    static void bind(View view, Preference row, ScreenColors colors) {
        TextView title = view.findViewById(android.R.id.title);
        if (title == null || TextUtils.isEmpty(row.getTitle())) return;
        // A little under the title's letters, so a larger font size grows it along with them.
        float density = view.getResources().getDisplayMetrics().density;
        int size = Math.max(Math.round(16 * density), Math.round(title.getTextSize() * 0.9f));
        Mark mark = new Mark(colors.hint, size);
        mark.setBounds(0, 0, size, size);
        SpannableStringBuilder text = new SpannableStringBuilder(row.getTitle()).append((char) 0xA0).append(NewRowDots.HOLDER);
        text.setSpan(new ImageSpan(mark, DynamicDrawableSpan.ALIGN_BASELINE), text.length() - 1, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        title.setText(text);
        title.setContentDescription(row.getTitle());
        int reach = Math.max(size, Math.round(48 * density));
        title.setOnTouchListener(new View.OnTouchListener() {
            private boolean down;

            @Override
            public boolean onTouch(View touched, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        down = onMark(title, event.getX(), event.getY(), size, reach);
                        return down;
                    case MotionEvent.ACTION_UP:
                        if (down) open(touched.getContext(), row);
                        boolean was = down;
                        down = false;
                        return was;
                    case MotionEvent.ACTION_CANCEL:
                        was = down;
                        down = false;
                        return was;
                    default:
                        return down;
                }
            }
        });
        TextView summary = view.findViewById(android.R.id.summary);
        if (summary != null && row.isEnabled() && !descriptionsShown(view.getContext())) summary.setVisibility(View.GONE);
    }

    /** The label of the action a screen reader offers on the row. */
    static String actionLabel() {
        return L10n.t("Show description");
    }

    /** Where the ? sits in a title's [text], or -1 when it has none. */
    static int markAt(CharSequence text) {
        if (!(text instanceof Spanned)) return -1;
        Spanned spanned = (Spanned) text;
        for (ImageSpan span : spanned.getSpans(0, spanned.length(), ImageSpan.class)) {
            if (span.getDrawable() instanceof Mark) return spanned.getSpanStart(span);
        }
        return -1;
    }

    /** Whether a touch at [x], [y] on [title] lands within [reach] of its ?. */
    static boolean onMark(TextView title, float x, float y, int size, int reach) {
        Layout layout = title.getLayout();
        int mark = markAt(title.getText());
        if (layout == null || mark < 0) return false;
        int line = layout.getLineForOffset(mark);
        float edge = layout.getPrimaryHorizontal(mark) + title.getTotalPaddingLeft() - title.getScrollX();
        float centre = layout.isRtlCharAt(mark) ? edge - size / 2f : edge + size / 2f;
        float top = layout.getLineTop(line) + title.getTotalPaddingTop() - title.getScrollY();
        float bottom = layout.getLineBottom(line) + title.getTotalPaddingTop() - title.getScrollY();
        float slack = Math.max(0, (reach - (bottom - top)) / 2f);
        return Math.abs(x - centre) <= reach / 2f && y >= top - slack && y <= bottom + slack;
    }

    /**
     * A plain "?" in the hint gray (the 2026-12-28 review): no disc behind it, so a page of switches
     * doesn't grow a second column of badges beside them.
     */
    static final class Mark extends Drawable {
        /** The color the "?" is drawn in. */
        final int color;
        private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        Mark(int color, int size) {
            this.color = color;
            this.size = size;
            glyph.setColor(color);
            glyph.setTextAlign(Paint.Align.CENTER);
            glyph.setTextSize(size * 0.95f);
            glyph.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            Paint.FontMetrics metrics = glyph.getFontMetrics();
            canvas.drawText("?", bounds.exactCenterX(), bounds.exactCenterY() - (metrics.ascent + metrics.descent) / 2, glyph);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { glyph.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { glyph.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
