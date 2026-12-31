/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.view.View;
import android.view.ViewGroup;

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
            for (int i = 0; i < lines.length; i++) widths[i] = shown(lines[i]) ? textWidth(lines[i]) : 0;
            if (center(bar.getMeasuredWidth(), lines, widths)) {
                HookStatus.counted(FamilyNames.HOLIDAY_LOOK, "title centered");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HOLIDAY_LOOK, "centered title", failure);
        }
    }

    /**
     * Moves each shown line of [lines], whose text is [widths] wide, so its text sits in the middle
     * of a bar [barWidth] wide, keeping its right edge. Either every shown line with text moves or
     * none does, when one of them wouldn't fit inside the room it has. Answers whether they moved.
     * Telegram draws the title lines from their left edge (its top bar sets them to start on the
     * left), so moving that edge moves the text.
     */
    static boolean center(int barWidth, View[] lines, float[] widths) {
        int[] starts = new int[lines.length];
        boolean any = false;
        for (int i = 0; i < lines.length; i++) {
            View line = lines[i];
            starts[i] = NO_ROOM;
            int width = (int) Math.ceil(widths[i]);
            if (!shown(line) || width <= 0) continue;
            int start = centeredStart(barWidth, line.getLeft() + line.getPaddingLeft(),
                    line.getRight() - line.getPaddingRight(), width);
            if (start == NO_ROOM) return false;
            starts[i] = start;
            any = true;
        }
        if (!any) return false;
        for (int i = 0; i < lines.length; i++) {
            if (starts[i] == NO_ROOM) continue;
            View line = lines[i];
            line.layout(starts[i] - line.getPaddingLeft(), line.getTop(), line.getRight(), line.getBottom());
        }
        return true;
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
}
