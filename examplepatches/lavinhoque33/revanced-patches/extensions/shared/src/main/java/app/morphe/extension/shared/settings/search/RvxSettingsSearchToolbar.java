/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.shared.settings.search;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

/** The idle search affordance is a button; only the existing search overlay edits text. */
final class RvxSettingsSearchToolbar {
    /** The height of the idle pill and of the search field that replaces it, so tapping does not resize it. */
    private static final int FIELD_HEIGHT_DP = 40;
    /** Half the height, a fully rounded end for both. */
    private static final int FIELD_CORNER_RADIUS_DP = FIELD_HEIGHT_DP / 2;

    private final Toolbar toolbar;
    private final Button pill;
    private List<MenuItem> hiddenShortcuts;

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
        setIcon(icon);

        int rgb = foreground & 0x00ffffff;
        // Tonal overlay against the actual toolbar, including pure black and custom themes.
        var background = new GradientDrawable();
        background.setCornerRadius(dp(FIELD_CORNER_RADIUS_DP));
        background.setColor(rgb | 0x20000000);
        pill.setBackgroundTintList(null);
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rgb | 0x30000000), background, null
        ));
        pill.setOnClickListener(view -> openSearch.run());

        Toolbar.LayoutParams params = new Toolbar.LayoutParams(
                Toolbar.LayoutParams.MATCH_PARENT, dp(FIELD_HEIGHT_DP), Gravity.START | Gravity.CENTER_VERTICAL
        );
        params.setMarginEnd(dp(8));
        toolbar.addView(pill, params);
    }

    void setIcon(Drawable icon) {
        pill.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);
    }

    void setSearching(boolean searching) {
        pill.setVisibility(searching ? View.GONE : View.VISIBLE);
        Menu menu = toolbar.getMenu();
        if (searching) {
            for (int index = 0, count = menu.size(); index < count; index++) {
                MenuItem item = menu.getItem(index);
                if (item.isVisible()) {
                    if (hiddenShortcuts == null) hiddenShortcuts = new ArrayList<>(count);
                    hiddenShortcuts.add(item);
                    item.setVisible(false);
                }
            }
        } else if (hiddenShortcuts != null) {
            for (MenuItem item : hiddenShortcuts) {
                item.setVisible(true);
            }
            hiddenShortcuts.clear();
        }
    }

    /**
     * Gives the search field the height and corner radius of the idle pill. Left alone, the field takes what
     * remains of the toolbar after its margins, which is a little shorter than the pill.
     */
    void sizeSearchField(SearchView searchField) {
        ViewGroup.LayoutParams params = searchField.getLayoutParams();
        params.height = dp(FIELD_HEIGHT_DP);
        searchField.setLayoutParams(params);

        if (searchField.getBackground() instanceof GradientDrawable background) {
            background.setCornerRadius(dp(FIELD_CORNER_RADIUS_DP));
        }
    }

    private int dp(int value) {
        return Math.round(value * toolbar.getResources().getDisplayMetrics().density);
    }
}
