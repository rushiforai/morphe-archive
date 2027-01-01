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
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushtelegram.extension.shared.L10n;

/**
 * A switch's description, behind a small "?" at the end of its title so the page stays short. A tap
 * on the ? opens the {@link HelpSheet} with the description and, for a switch that changes how
 * Telegram looks, a picture of the change. A screen reader keeps the description under the title,
 * and the row offers "Show description" as an action too.
 *
 * <p>The ? sits at the far end of the title, which spans its row up to the switch or chevron, so
 * every ? on a page stands in one column just before them, as on HushGram's pages and the settings
 * template (device pass, 2026-12-30). Its touch area and the reach that grows it to 48 dp come from
 * HushGram's DescriptionInfo.
 */
final class DescriptionInfo {
    /** The row action that opens the sheet, for a screen reader. */
    static final int SHOW_ACTION = 0x48540101;
    /** The least a finger's target is each way, Android's 48 dp. */
    static final int TARGET_DP = 48;
    /** Between a title's last word and its ?. */
    private static final int GAP_DP = 6;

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
     * under the title says why ({@link ScreenColors#restingLine}). The ? is the title's end
     * drawable, so a long name wraps before it and it never leaves its column.
     */
    static void bind(View view, Preference row, ScreenColors colors) {
        TextView title = view.findViewById(android.R.id.title);
        if (title == null || TextUtils.isEmpty(row.getTitle())) return;
        // A little under the title's letters, so a larger font size grows it along with them.
        int size = Math.max(dp(title, 16), Math.round(title.getTextSize() * 0.9f));
        Mark mark = new Mark(colors.hint, size);
        mark.setBounds(0, 0, size, size);
        fillColumn(title);
        Drawable[] ends = title.getCompoundDrawablesRelative();
        title.setCompoundDrawablesRelative(ends[0], ends[1], mark, ends[3]);
        title.setCompoundDrawablePadding(dp(title, GAP_DP));
        title.setContentDescription(row.getTitle());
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
        // The title is one line of text high, so the row hands it a touch near the ? too. A greyed-out
        // row's title takes no touches, so it gets no reach either.
        if (view instanceof ViewGroup && view.isEnabled()) view.setTouchDelegate(new Reach((ViewGroup) view, title));
        else if (view.getTouchDelegate() instanceof Reach) view.setTouchDelegate(null);
        TextView summary = view.findViewById(android.R.id.summary);
        if (summary != null && row.isEnabled() && !descriptionsShown(view.getContext())) summary.setVisibility(View.GONE);
    }

    /**
     * Takes a ? an earlier bind left on a recycled [view] off again, with its touch, its reach and the
     * title's width, before the row it shows now is bound.
     */
    static void clear(View view) {
        TextView title = view.findViewById(android.R.id.title);
        if (title == null || !marked(title)) return;
        Drawable[] ends = title.getCompoundDrawablesRelative();
        title.setCompoundDrawablesRelative(ends[0], ends[1], null, ends[3]);
        title.setOnTouchListener(null);
        title.setContentDescription(null);
        if (view.getTouchDelegate() instanceof Reach) view.setTouchDelegate(null);
        if (title.getLayoutParams() instanceof RelativeLayout.LayoutParams
                && title.getLayoutParams().width == ViewGroup.LayoutParams.MATCH_PARENT) {
            ViewGroup.LayoutParams size = title.getLayoutParams();
            size.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            title.setLayoutParams(size);
        }
    }

    /**
     * Stretches a title Android's own row layout sizes to its words across its column, up to the
     * chevron, so the ? at its end lines up with the switches' ones. A switch row's title already
     * spans its row up to the switch.
     */
    private static void fillColumn(TextView title) {
        if (!(title.getLayoutParams() instanceof RelativeLayout.LayoutParams)) return;
        ViewGroup.LayoutParams size = title.getLayoutParams();
        if (size.width == ViewGroup.LayoutParams.MATCH_PARENT) return;
        size.width = ViewGroup.LayoutParams.MATCH_PARENT;
        title.setLayoutParams(size);
    }

    /** The label of the action a screen reader offers on the row. */
    static String actionLabel() {
        return L10n.t("Show description");
    }

    /** Whether [title] carries the ?. */
    static boolean marked(TextView title) {
        return title.getCompoundDrawablesRelative()[2] instanceof Mark;
    }

    /** How far from the title's end edge a touch still counts as the ?'s: its width, its gap, and 12 dp. */
    private static int reach(TextView title) {
        Drawable end = title.getCompoundDrawablesRelative()[2];
        return end == null ? 0 : end.getBounds().width() + title.getCompoundDrawablePadding() + dp(title, 12);
    }

    /** Whether [x] in [title] falls on its ?, with a finger's width of give before it. */
    static boolean onMark(TextView title, float x) {
        if (!marked(title)) return false;
        int reach = reach(title);
        boolean rtl = title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        return rtl ? x <= title.getPaddingLeft() + reach : x >= title.getWidth() - title.getPaddingRight() - reach;
    }

    /** The middle of [title]'s ? across, in the title's own coordinates. */
    private static float markX(TextView title) {
        Drawable end = title.getCompoundDrawablesRelative()[2];
        int side = end == null ? 0 : end.getBounds().width();
        boolean rtl = title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        return rtl ? title.getPaddingLeft() + side / 2f : title.getWidth() - title.getPaddingRight() - side / 2f;
    }

    /**
     * Where a touch opens the ? on [row]: the ?'s own reach on [title], grown to at least
     * {@link #TARGET_DP} each way around it, and running on to the switch or chevron but never onto
     * it. In [row]'s coordinates; empty with no ? or before the row is laid out.
     */
    static Rect target(ViewGroup row, TextView title) {
        Rect area = new Rect();
        if (!marked(title) || title.getWidth() == 0 || title.getParent() == null) return area;
        boolean rtl = title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int reach = reach(title);
        int least = dp(title, TARGET_DP);
        int middleX = Math.round(markX(title));
        int middleY = (title.getCompoundPaddingTop() + title.getHeight() - title.getCompoundPaddingBottom()) / 2;
        if (rtl) area.set(title.getPaddingLeft(), 0, title.getPaddingLeft() + reach, title.getHeight());
        else area.set(title.getWidth() - title.getPaddingRight() - reach, 0, title.getWidth() - title.getPaddingRight(), title.getHeight());
        area.union(middleX - least / 2, middleY - least / 2, middleX + least - least / 2, middleY + least - least / 2);
        row.offsetDescendantRectToMyCoords(title, area);
        // The title ends where the widget frame starts, and the frame's own padding before the switch
        // or chevron is still the row's, so a tap there, just past the ?, flipped the switch (device
        // pass, 2026-12-31). The area runs up to the switch or chevron itself and stays this side of
        // it, as wide.
        Rect own = new Rect(0, 0, title.getWidth(), title.getHeight());
        row.offsetDescendantRectToMyCoords(title, own);
        int end = widgetEdge(row, rtl, rtl ? own.left : own.right);
        int wide = area.width();
        if (!rtl && area.right > end) area.set(end - wide, area.top, end, area.bottom);
        if (rtl && area.left < end) area.set(end, area.top, end + wide, area.bottom);
        if (rtl) area.left = Math.min(area.left, end);
        else area.right = Math.max(area.right, end);
        // A touch above or below the row is the next row's, so the area stays inside a row tall enough.
        if (area.height() <= row.getHeight()) {
            if (area.top < 0) area.offset(0, -area.top);
            if (area.bottom > row.getHeight()) area.offset(0, row.getHeight() - area.bottom);
        }
        return area;
    }

    /**
     * Where the switch or chevron past [row]'s title starts, in [row]'s coordinates: the near edge of
     * what the row's widget frame shows, its left edge, or its right one in a right-to-left row.
     * [titleEnd] when the frame shows nothing, and never back over the title.
     */
    private static int widgetEdge(ViewGroup row, boolean rtl, int titleEnd) {
        View found = row.findViewById(android.R.id.widget_frame);
        if (!(found instanceof ViewGroup) || found.getVisibility() != View.VISIBLE || found.getWidth() == 0) return titleEnd;
        ViewGroup frame = (ViewGroup) found;
        Rect shown = null;
        for (int i = 0; i < frame.getChildCount(); i++) {
            View child = frame.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || child.getWidth() == 0) continue;
            Rect box = new Rect(child.getLeft(), child.getTop(), child.getRight(), child.getBottom());
            if (shown == null) shown = box;
            else shown.union(box);
        }
        if (shown == null) return titleEnd;
        row.offsetDescendantRectToMyCoords(frame, shown);
        return rtl ? Math.min(shown.right, titleEnd) : Math.max(shown.left, titleEnd);
    }

    /**
     * Hands a touch in {@link #target}'s area to the title as if the finger were on the ?, so a tap
     * a little above, below or beside it opens it too. A touch elsewhere stays the row's.
     */
    static final class Reach extends TouchDelegate {
        private final ViewGroup row;
        private final TextView title;
        private final int slop;
        private boolean held;

        Reach(ViewGroup row, TextView title) {
            super(new Rect(), title);
            this.row = row;
            this.title = title;
            slop = ViewConfiguration.get(row.getContext()).getScaledTouchSlop();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            Rect area = target(row, title);
            int x = (int) event.getX(), y = (int) event.getY();
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) held = area.contains(x, y);
            if (!held) return false;
            area.inset(-slop, -slop);
            boolean on = area.contains(x, y);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) held = false;
            MotionEvent sent = MotionEvent.obtain(event);
            // Off the area by now, the finger lands nowhere on the title, so nothing opens.
            if (on) sent.setLocation(markX(title), title.getHeight() / 2f);
            else sent.setLocation(-title.getWidth(), -title.getHeight());
            title.dispatchTouchEvent(sent);
            sent.recycle();
            return true;
        }
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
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
