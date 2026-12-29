/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 */
package app.morphe.extension.hushthreads.settings;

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
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.L10n;

/**
 * A switch's description, behind a small "?" at the end of its title's line so the page stays short. A tap
 * on the ? opens the {@link HelpSheet} with the description and, for a switch that changes how
 * Threads looks, a picture of the change. A screen reader keeps the description under the title,
 * and the row offers "Show description" as an action too.
 */
final class DescriptionInfo {
    /** The row action that opens the sheet, for a screen reader. */
    static final int SHOW_ACTION = 0x48540101;
    /** The title's tag while it carries the ?, so a recycled row can be put back. */
    static final String TAG = "hushthreads_description_info";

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
     * under the title says why ({@link ScreenColors#restingLine}). The ? is the title's end drawable
     * and the title fills its column, so the ? sits by the switch and the marks line up down the
     * card (HushGram's DescriptionInfo and ScreenColors.paintRow), not right after the name.
     */
    static void bind(View view, Preference row, ScreenColors colors) {
        TextView title = view.findViewById(android.R.id.title);
        if (title == null || TextUtils.isEmpty(row.getTitle())) return;
        // A little under the title's letters, so a larger font size grows it along with them.
        float density = view.getResources().getDisplayMetrics().density;
        int size = Math.max(Math.round(16 * density), Math.round(title.getTextSize() * 0.9f));
        Mark mark = new Mark(colors.hint, size);
        mark.setBounds(0, 0, size, size);
        title.setCompoundDrawablesRelative(null, null, mark, null);
        title.setCompoundDrawablePadding(Math.round(6 * density));
        title.setTag(TAG);
        ViewGroup.LayoutParams across = title.getLayoutParams();
        if (across != null && across.width != ViewGroup.LayoutParams.MATCH_PARENT) {
            across.width = ViewGroup.LayoutParams.MATCH_PARENT;
            title.setLayoutParams(across);
        }
        title.setContentDescription(row.getTitle());
        int reach = Math.max(size, Math.round(48 * density));
        title.setOnTouchListener(new View.OnTouchListener() {
            private boolean down;

            @Override
            public boolean onTouch(View touched, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        down = onMark(title, event.getX(), reach);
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

    /**
     * Takes the ? off a recycled [view] bound to a switch without one, with the tap that opened the
     * sheet of the row the view showed before.
     */
    static void clear(View view) {
        TextView title = view.findViewById(android.R.id.title);
        if (title == null || !TAG.equals(title.getTag())) return;
        title.setCompoundDrawablesRelative(null, null, null, null);
        title.setOnTouchListener(null);
        title.setContentDescription(null);
        title.setTag(null);
    }

    /** Whether [view]'s title carries the ?. */
    static boolean marked(View view) {
        TextView title = view.findViewById(android.R.id.title);
        return title != null && TAG.equals(title.getTag());
    }

    /** The ? at the end of [title], or null. */
    @Nullable
    static Mark mark(TextView title) {
        Drawable end = title.getCompoundDrawablesRelative()[2];
        return end instanceof Mark ? (Mark) end : null;
    }

    /** Whether a touch at [x] on [title] lands within [reach] of the ? at its end. */
    static boolean onMark(TextView title, float x, int reach) {
        Mark mark = mark(title);
        if (mark == null) return false;
        int size = mark.getBounds().width();
        boolean rtl = title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        float centre = rtl ? title.getPaddingLeft() + size / 2f : title.getWidth() - title.getPaddingRight() - size / 2f;
        return Math.abs(x - centre) <= reach / 2f;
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
