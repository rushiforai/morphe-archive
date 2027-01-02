package org.classicbudget.patch;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Colours and small pieces of the budgeting windows; the same look as the Plus windows in light and dark mode. */
final class BudgetUi {
    private BudgetUi() { }

    static boolean dark(Context c) { return PlusTheme.isNight(c); }
    static int text(Context c) { return dark(c) ? 0xffe8eaed : 0xff212121; }
    static int muted(Context c) { return dark(c) ? 0xffa9b1b7 : 0xff5f686e; }
    static int red(Context c) { return dark(c) ? 0xfff28b82 : 0xffb93a2b; }
    static int accent(Context c) { return dark(c) ? 0xff9adbe8 : 0xff14424f; }
    static int box(Context c) { return dark(c) ? 0xff30383c : 0xffe6eef1; }

    static TextView text(Context c, CharSequence value, float size, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    static TextView heading(BudgetActivity a, String value) {
        TextView t = text(a, value, 13, accent(a), true);
        t.setPadding(0, a.px(12), 0, a.px(2));
        return t;
    }

    static LinearLayout column(BudgetActivity a, int side) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(a.px(side), a.px(2), a.px(side), a.px(8));
        return l;
    }

    /** Width left for the content of a window with 24 dp at the sides. */
    static int inner(BudgetActivity a) { return a.px(Math.min(a.getResources().getConfiguration().screenWidthDp, 560) - 32 - 48); }

    /** Lets a long name go to the next line after its hyphen; Android would cut the word at any letter. */
    static String breaking(String name) { return name.replaceAll("(?<=\\p{L}-)(?=\\p{L})", "\u200B"); }

    /** Name, old amount → new amount; the amounts of all lines of a list end at the same place. */
    static LinearLayout change(BudgetActivity a, String name, String before, String after, boolean negative, int[] widths) {
        LinearLayout l = new LinearLayout(a);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setMinimumHeight(a.px(30));
        TextView n = text(a, breaking(name), 14, text(a), false);
        n.setPadding(0, a.px(3), a.px(8), a.px(3));
        l.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        TextView old = text(a, before, 13, muted(a), false), arrow = text(a, "→", 13, muted(a), false);
        TextView now = text(a, after, 13, negative ? red(a) : text(a), true);
        for (TextView t : new TextView[]{old, now}) { t.setGravity(Gravity.END); t.setSingleLine(true); }
        a.fitAmount(old, widths[0]);
        a.fitAmount(now, widths[1]);
        arrow.setGravity(Gravity.CENTER);
        l.addView(old, new LinearLayout.LayoutParams(widths[0], -2));
        l.addView(arrow, new LinearLayout.LayoutParams(a.px(22), -2));
        l.addView(now, new LinearLayout.LayoutParams(widths[1], -2));
        l.setContentDescription(name + ": " + before + " → " + after);
        return l;
    }

    /** A category an operation leaves alone: its amount stands under the new amounts, but grey. */
    static LinearLayout kept(BudgetActivity a, String name, String amount) {
        LinearLayout l = new LinearLayout(a);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setMinimumHeight(a.px(30));
        TextView n = text(a, breaking(name), 14, muted(a), false), value = text(a, amount, 13, muted(a), false);
        n.setPadding(0, a.px(3), a.px(8), a.px(3));
        value.setSingleLine(true);
        l.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        l.addView(value);
        return l;
    }

    static int width(BudgetActivity a, String value) {
        return (int) Math.ceil(text(a, value, 13, 0, true).getPaint().measureText(value)) + 1;
    }
}
