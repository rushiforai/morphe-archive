// SPDX-License-Identifier: Apache-2.0
package app.lensenhanced;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import static app.lensenhanced.ReviewIcon.Symbol.*;

/** Platform dialogs and scrollable lists keep native focus, Back and choice semantics. */
final class UiDialogs {
    private final SearchActivity host;
    private final Appearance a;
    private final float density;

    UiDialogs(SearchActivity host, Appearance appearance) {
        this.host = host;
        a = appearance;
        density = host.getResources().getDisplayMetrics().density;
    }
    private int dp(int n) { return Math.round(n * density); }

    AlertDialog.Builder dialog(String title) {
        AlertDialog.Builder b = new AlertDialog.Builder(host, a.dark ?
                android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert);
        if (title != null) {
            TextView heading = label(title, 24, a.text);
            heading.setPaddingRelative(dp(24),dp(20),dp(24),dp(12));
            b.setCustomTitle(heading);
        }
        return b;
    }
    void style(AlertDialog d) {
        Window window = d.getWindow();
        window.setBackgroundDrawable(Appearance.round(a.sheet, dp(28)));
        int width = host.getResources().getDisplayMetrics().widthPixels;
        window.setLayout(Math.min(dp(400),width - dp(40)),WindowManager.LayoutParams.WRAP_CONTENT);
        ListView items = d.getListView();
        if (items != null) {
            items.setDivider(null);
            items.setSelector(Appearance.ripple(0, a.primary, dp(24)));
            items.setPadding(dp(8),0,dp(8),dp(16));
            items.setClipToPadding(true);
        }
        TextView message = d.findViewById(android.R.id.message);
        if (message != null) {
            message.setTextColor(a.text);
            message.setTextSize(16);
        }
        for (int which : new int[]{DialogInterface.BUTTON_NEGATIVE,DialogInterface.BUTTON_POSITIVE}) {
            Button b = d.getButton(which);
            if (b == null) continue;
            b.setAllCaps(false);
            b.setTypeface(Appearance.MEDIUM);
            b.setTextColor(a.primary);
            b.setLetterSpacing(0);
            b.setMinHeight(dp(48));
            b.setBackground(Appearance.ripple(0,a.primary,dp(28)));
        }
        Appearance.enter(window.getDecorView());
    }

    private TextView label(String title, int size, int color) {
        TextView t = new TextView(host);
        t.setText(title);
        t.setTextColor(color);
        t.setTextSize(size);
        return t;
    }
    AlertDialog.Builder list(String title, String[] labels, int checked, ReviewIcon.Symbol[] icons,
                             String[] values, boolean swatches, DialogInterface.OnClickListener listener) {
        return list(title, labels, checked, icons, values, swatches, -1, listener);
    }
    AlertDialog.Builder list(String title, String[] labels, int checked, ReviewIcon.Symbol[] icons,
                             String[] values, boolean swatches, int glassRow,
                             DialogInterface.OnClickListener listener) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(host, android.R.layout.simple_list_item_1, labels) {
            @Override public View getView(int i, View recycled, ViewGroup parent) {
                boolean selected = i == checked;
                LinearLayout row = new LinearLayout(host);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(dp(56));
                row.setPaddingRelative(dp(16),dp(8),dp(16),dp(8));
                if (selected) row.setBackground(Appearance.round(a.tone,dp(24)));
                if (swatches || icons != null) {
                    ImageView glyph = new ImageView(host);
                    if (swatches) {
                        GradientDrawable circle = Appearance.round(a.colors(i)[5],dp(12));
                        glyph.setBackground(circle);
                    } else {
                        glyph.setImageDrawable(new ReviewIcon(icons[i], selected ? a.onTone : a.primary, dp(22)));
                    }
                    row.addView(glyph,dp(24),dp(24));
                }
                LinearLayout column = new LinearLayout(host);
                column.setOrientation(LinearLayout.VERTICAL);
                column.setPaddingRelative(row.getChildCount() == 0 ? 0 : dp(16),0,dp(8),0);
                TextView text = label(labels[i],16,selected ? a.onTone : a.text);
                if (selected) text.setTypeface(Appearance.MEDIUM);
                column.addView(text);
                if (values != null && values[i] != null) column.addView(label(values[i],14,a.muted));
                row.addView(column,new LinearLayout.LayoutParams(0,-2,1));
                if (i == glassRow) {
                    // The entire list row is the one click target, including its switch.
                    Switch toggle = new Switch(host);
                    toggle.setChecked(a.glass);
                    toggle.setClickable(false);
                    toggle.setFocusable(false);
                    toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    toggle.setThumbTintList(ColorStateList.valueOf(a.glass ? a.onPrimary : a.muted));
                    toggle.setTrackTintList(ColorStateList.valueOf(a.glass ? a.primary : a.outline));
                    row.addView(toggle);
                } else if (selected || values != null && values[i] != null) {
                    ImageView end = new ImageView(host);
                    end.setImageDrawable(new ReviewIcon(selected ? CHECK : NEXT,
                            selected ? a.onTone : a.muted,dp(20)));
                    row.addView(end,dp(20),dp(20));
                }
                if (selected) row.setSelected(true);
                return row;
            }
        };
        return dialog(title).setAdapter(adapter,listener);
    }
}
