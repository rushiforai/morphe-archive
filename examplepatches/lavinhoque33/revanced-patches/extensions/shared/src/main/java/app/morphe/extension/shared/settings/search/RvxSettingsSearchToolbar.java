/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.search;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.Toolbar;

/** The idle search affordance is a button; only the existing search overlay edits text. */
final class RvxSettingsSearchToolbar {
    private final Toolbar toolbar;
    private final Button pill;

    RvxSettingsSearchToolbar(Toolbar toolbar, CharSequence name, CharSequence searchDescription,
                             int foreground, Drawable icon, Runnable openSearch) {
        this.toolbar = toolbar;
        toolbar.setTitle("");

        pill = new Button(toolbar.getContext(), null, android.R.attr.borderlessButtonStyle);
        pill.setAllCaps(false);
        pill.setText(name);
        pill.setContentDescription(searchDescription);
        pill.setTextColor(foreground);
        pill.setTextSize(16);
        pill.setSingleLine();
        pill.setEllipsize(TextUtils.TruncateAt.END);
        pill.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        int horizontalPadding = dp(16);
        pill.setPaddingRelative(horizontalPadding, 0, horizontalPadding, 0);
        pill.setCompoundDrawablePadding(dp(8));
        pill.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);

        int rgb = foreground & 0x00ffffff;
        // Tonal overlay against the actual toolbar, including pure black and custom themes.
        var background = new GradientDrawable();
        background.setCornerRadius(dp(20));
        background.setColor(rgb | 0x20000000);
        pill.setBackgroundTintList(null);
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rgb | 0x30000000), background, null
        ));
        pill.setOnClickListener(view -> openSearch.run());

        Toolbar.LayoutParams params = new Toolbar.LayoutParams(
                Toolbar.LayoutParams.MATCH_PARENT, dp(40), Gravity.START | Gravity.CENTER_VERTICAL
        );
        params.setMarginEnd(dp(8));
        toolbar.addView(pill, params);
    }

    void setSearching(boolean searching) {
        pill.setVisibility(searching ? View.GONE : View.VISIBLE);
        toolbar.getMenu().setGroupVisible(Menu.NONE, !searching);
    }

    private int dp(int value) {
        return Math.round(value * toolbar.getResources().getDisplayMetrics().density);
    }
}
