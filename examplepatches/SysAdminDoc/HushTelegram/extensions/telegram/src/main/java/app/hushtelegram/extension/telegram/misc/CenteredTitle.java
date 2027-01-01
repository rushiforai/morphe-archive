/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.DynamicDrawableSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Centered titles (survey #81, #82, issue #14), a switch of New Year look all year. Telegram's top
 * bar puts a screen's title just past the back arrow and gives it the room up to the buttons at
 * the other end. With the switch on, the title and the subtitle under it move to the middle of the
 * bar, each as wide as its own text, but only when every line fits there inside the room Telegram
 * gave it: a line that would run under the back arrow or the buttons leaves the whole bar as
 * Telegram laid it out. The room is the stock layout's own, so a bar that sits the other way round
 * stays centered too.
 *
 * <p>The hook runs at the end of the bar's layout, after Telegram placed everything. A bar Telegram
 * centers by itself (its glass look) and a bar showing its second subtitle or its overlay line are
 * left alone.
 */
public final class CenteredTitle {
    /** What {@link #centeredStart} answers when centered text would leave the room it was given. */
    static final int NO_ROOM = Integer.MIN_VALUE;

    private CenteredTitle() {}

    /** Asked at the end of the top bar's layout, with the bar. Never throws. */
    public static void layOut(View bar) {
        if (bar == null || !on()) return;
        try {
            if (telegramCenters(bar) != 0 || shown(extraSubtitle(bar)) || holdsSomething(overlay(bar))) return;
            View[] lines = {title(bar), secondTitle(bar), subtitle(bar)};
            float[] widths = new float[lines.length];
            for (int i = 0; i < lines.length; i++) {
                widths[i] = shown(lines[i]) ? lineWidth(lines[i]) : 0;
            }
            if (center(bar, bar.getMeasuredWidth(), lines, widths)) {
                HookStatus.counted(FamilyNames.HOLIDAY_LOOK, "title centered");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HOLIDAY_LOOK, "centered title", failure);
        }
    }

    /**
     * Moves each shown line of [lines], whose text is [widths] wide, so its text sits in the middle
     * of [bar], [barWidth] wide, keeping its right edge. Either every shown line with text moves or
     * none does, when one of them wouldn't fit inside the room it has. Answers whether they moved.
     * Telegram draws the title lines from their left edge (its top bar sets them to start on the
     * left), so moving that edge moves the text. A line inside a holder that sits or is shifted
     * away from the bar's left edge is placed by where it shows on the bar.
     */
    static boolean center(View bar, int barWidth, View[] lines, float[] widths) {
        int[] starts = new int[lines.length];
        int[] shifts = new int[lines.length];
        boolean any = false;
        for (int i = 0; i < lines.length; i++) {
            View line = lines[i];
            starts[i] = NO_ROOM;
            int width = (int) Math.ceil(widths[i]);
            if (!shown(line) || width <= 0) continue;
            shifts[i] = Math.round(shiftOnBar(line, bar));
            int start = centeredStart(barWidth, shifts[i] + line.getLeft() + line.getPaddingLeft(),
                    shifts[i] + line.getRight() - line.getPaddingRight(), width);
            if (start == NO_ROOM) return false;
            starts[i] = start;
            any = true;
        }
        if (!any) return false;
        for (int i = 0; i < lines.length; i++) {
            if (starts[i] == NO_ROOM) continue;
            View line = lines[i];
            line.layout(starts[i] - shifts[i] - line.getPaddingLeft(), line.getTop(), line.getRight(), line.getBottom());
        }
        return true;
    }

    /**
     * How far right of [bar]'s left edge [line]'s holders put it: each holder's place in the one
     * around it and its shift, up to the bar. A line that isn't inside the bar gets none. Telegram
     * 13.4 keeps the top bar's titles in a holder and shifts it 4 dp right on the chat list, so a
     * title centered by its place in the holder showed 4 dp right of the middle (device pass 4,
     * 2026-12-31). The line's own shift is left out: Telegram animates a title by it.
     */
    static float shiftOnBar(View line, View bar) {
        float shift = 0;
        ViewParent holder = line.getParent();
        while (holder instanceof View && holder != bar) {
            View view = (View) holder;
            shift += view.getLeft() + view.getTranslationX();
            holder = view.getParent();
        }
        return holder == bar ? shift : 0;
    }

    /**
     * Where text [width] wide starts once it's centered on a bar [barWidth] wide, or {@link #NO_ROOM}
     * when it would then start before [from] or end after [to], the room the bar gave it.
     */
    static int centeredStart(int barWidth, int from, int to, int width) {
        if (barWidth <= 0 || width <= 0 || to <= from) return NO_ROOM;
        int start = (barWidth - width) / 2;
        return start >= from && start + width <= to ? start : NO_ROOM;
    }

    /** How wide [line], one of the bar's title lines, draws its text and the icons beside it. */
    private static float lineWidth(View line) {
        CharSequence text = text(line);
        TextPaint paint = textPaint(line);
        Drawable status = rightDrawable(line);
        int empty = status != null && noStatus(status) != 0 ? rightDrawableWidth(line) : 0;
        boolean others = leftDrawable(line) != null || secondRightDrawable(line) != null;
        return drawnWidth(withoutEmptySlot(textWidth(line), text, paint, empty, others), text, paint);
    }

    /**
     * getExactWidth's [exact] for a title line with [text] measured by [paint], less an emoji status
     * slot that draws nothing. getExactWidth counts each icon beside the text at its own width and
     * one drawable padding, takes one padding off when there's any icon, and counts the chat list's
     * emoji status slot, Telegram's right icon there, even for an account with no emoji status and
     * no Premium star, where it draws nothing: the empty 26 dp slot put the wordmark half its width
     * left of the middle (device pass 4, 2026-12-31). [empty] is that slot's share (getRightDrawableWidth), or 0
     * when the slot shows something or isn't there, and [others] says whether the line has another
     * icon. With no other icon the line is its letters alone.
     */
    static float withoutEmptySlot(float exact, CharSequence text, Paint paint, int empty, boolean others) {
        if (empty <= 0) return exact;
        if (others) return exact - empty;
        return text == null || paint == null ? exact : paint.measureText(text.toString());
    }

    /**
     * How wide a title line whose whole text and icons measure [exact] (getExactWidth) draws, with
     * [text] in it measured by [paint]. getExactWidth measures the letters, but a picture spanned
     * over some of them draws in their place at its own width: the chat list's title is Telegram's
     * wordmark spanned over the app name, in every language, so the wordmark sat 7 dp left of the
     * middle in English and German and about 4 dp right of it in Arabic (device pass, 2026-12-31).
     * A line with no picture in it keeps [exact].
     */
    static float drawnWidth(float exact, CharSequence text, Paint paint) {
        if (!(text instanceof Spanned) || paint == null) return exact;
        Spanned spanned = (Spanned) text;
        float width = exact;
        for (DynamicDrawableSpan picture : spanned.getSpans(0, spanned.length(), DynamicDrawableSpan.class)) {
            int start = spanned.getSpanStart(picture), end = spanned.getSpanEnd(picture);
            if (start < 0 || end <= start) continue;
            width += picture.getSize(paint, spanned, start, end, null) - paint.measureText(spanned, start, end);
        }
        return width;
    }

    private static boolean shown(View view) {
        return view != null && view.getVisibility() == View.VISIBLE && view.getWidth() > 0;
    }

    /** Whether the bar's overlay line shows something of its own over the subtitle. */
    private static boolean holdsSomething(View overlay) {
        if (!shown(overlay) || !(overlay instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) overlay;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (shown(group.getChildAt(i))) return true;
        }
        return false;
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.CENTERED_TITLES.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HOLIDAY_LOOK, "centered titles switch", failure);
            return false;
        }
    }

    /** The bar's title, or null. Replaced when patching. */
    public static View title(View bar) { return null; }

    /** The bar's second title, the one Telegram fades to when the title changes, or null. Replaced when patching. */
    public static View secondTitle(View bar) { return null; }

    /** The bar's subtitle, or null. Replaced when patching. */
    public static View subtitle(View bar) { return null; }

    /** The bar's second subtitle, or null. Replaced when patching. */
    public static View extraSubtitle(View bar) { return null; }

    /** The line the bar can show over its subtitle, or null. Replaced when patching. */
    public static View overlay(View bar) { return null; }

    /** Non-zero while Telegram centers [bar]'s title itself. Replaced when patching. */
    public static int telegramCenters(View bar) { return 0; }

    /** How wide [text], one of the bar's title lines, draws its whole text and icons. Replaced when patching. */
    public static float textWidth(View text) { return 0; }

    /** The text [line], one of the bar's title lines, shows, pictures spanned over it included, or null. Replaced when patching. */
    public static CharSequence text(View line) { return null; }

    /** The paint [line], one of the bar's title lines, measures its text with, or null. Replaced when patching. */
    public static TextPaint textPaint(View line) { return null; }

    /** The icon [line], one of the bar's title lines, shows before its text, or null. Replaced when patching. */
    public static Drawable leftDrawable(View line) { return null; }

    /** The icon [line], one of the bar's title lines, shows after its text (the chat list's emoji status slot), or null. Replaced when patching. */
    public static Drawable rightDrawable(View line) { return null; }

    /** The second icon [line], one of the bar's title lines, can show after its text, or null. Replaced when patching. */
    public static Drawable secondRightDrawable(View line) { return null; }

    /** How much of getExactWidth the icon after [line]'s text takes, padding included. Replaced when patching. */
    public static int rightDrawableWidth(View line) { return 0; }

    /** Non-zero when [icon] is the emoji status slot with no emoji status or Premium star in it. Replaced when patching. */
    public static int noStatus(Drawable icon) { return 0; }
}
