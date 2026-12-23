/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 */
package app.hushpinterest.extension.pinterest.settings;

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
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.shared.L10n;

/**
 * A switch's description, behind a small "?" at the end of its line so the page stays short. A tap
 * on the ? opens the {@link HelpSheet} with the description and, for a switch or a choice that
 * changes how Pinterest looks, a picture of the change. A screen reader keeps the description under
 * the title, and the row offers "Show description" as an action too. A choice keeps its summary,
 * which names what's picked, in sight.
 */
final class DescriptionInfo {
    /** The row action that opens the sheet, for a screen reader. */
    static final int SHOW_ACTION = 0x48500101;

    private DescriptionInfo() {
    }

    /**
     * Whether [row] has a ?: every switch with a description or a picture, and a choice (any other
     * row, such as a pick or a color) with a picture.
     */
    static boolean behindInfo(@Nullable Preference row) {
        if (row == null) return false;
        if (!(row instanceof TwoStatePreference)) return SettingPictures.has(row.getKey());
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
     * Puts the ? at the end of a bound [view]'s title line, beside the switch, opening [row]'s
     * sheet, and hides the description under it unless a screen reader is on or the row is greyed
     * out, where the description says what to turn on first.
     */
    static void bind(View view, Preference row, ScreenColors colors) {
        TextView title = view.findViewById(android.R.id.title);
        if (title == null || TextUtils.isEmpty(row.getTitle())) return;
        // As tall as the title's letters, so it grows with the text size.
        int size = Math.max(dp(title, 16), Math.round(title.getTextSize()));
        Mark mark = new Mark(colors, size);
        mark.setBounds(0, 0, size, size);
        title.setCompoundDrawablesRelative(null, null, mark, null);
        title.setCompoundDrawablePadding(dp(title, 6));
        TextView summary = view.findViewById(android.R.id.summary);
        if (summary != null && row instanceof TwoStatePreference && row.isEnabled()
                && !descriptionsShown(view.getContext())) {
            summary.setVisibility(View.GONE);
        }
        // Alone on its row, the title takes the switch's height, and the ? with it.
        boolean alone = (summary == null || summary.getVisibility() == View.GONE) && !PinterestSees.marked(row);
        title.setMinHeight(alone ? dp(title, 48) : 0);
        if (!title.isEnabled()) keepTappable(title);
        title.setOnTouchListener(new View.OnTouchListener() {
            private boolean down;

            @Override
            public boolean onTouch(View touched, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        down = onMark(title, event.getX());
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
    }

    /**
     * A disabled view never hears its touch listener, and a greyed-out row disables its title with
     * it, so its ? opened nothing. The title alone takes touches again in the greyed color it has,
     * and a touch off the ? still does nothing.
     */
    private static void keepTappable(TextView title) {
        title.setTextColor(title.getCurrentTextColor());
        title.setEnabled(true);
    }

    /** The label of the action a screen reader offers on the row. */
    static String actionLabel() {
        return L10n.t("Show description");
    }

    /** Whether [x] in [title] falls on the ? at its end, with a finger's width of give before it. */
    static boolean onMark(TextView title, float x) {
        Drawable mark = title.getCompoundDrawablesRelative()[2];
        if (mark == null) return false;
        int reach = mark.getBounds().width() + title.getCompoundDrawablePadding() + dp(title, 12);
        return title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? x <= title.getPaddingLeft() + reach
                : x >= title.getWidth() - title.getPaddingRight() - reach;
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    /** A "?" on a soft disc in the heading color. */
    static final class Mark extends Drawable {
        private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        Mark(ScreenColors colors, int size) {
            this.size = size;
            disc.setColor((colors.heading & 0x00FFFFFF) | 0x33000000);
            glyph.setColor(colors.heading);
            glyph.setTextAlign(Paint.Align.CENTER);
            glyph.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float diameter = Math.min(bounds.width(), bounds.height()) * 0.92f;
            float x = bounds.exactCenterX();
            float y = bounds.exactCenterY();
            canvas.drawCircle(x, y, diameter / 2, disc);
            glyph.setTextSize(diameter * 0.66f);
            Paint.FontMetrics metrics = glyph.getFontMetrics();
            canvas.drawText("?", x, y - (metrics.ascent + metrics.descent) / 2, glyph);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { disc.setAlpha(alpha); glyph.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { disc.setColorFilter(filter); glyph.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
