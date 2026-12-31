/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shopee;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Small settings screen for the Shopee dark / AMOLED theme, opened from the "Shopee Theme"
 * launcher shortcut. The mode is stored at runtime so users can turn the theme off if a screen
 * has contrast issues.
 */
public class ShopeeThemeActivity extends Activity {
    private static final int ACCENT = 0xFFEE4D2D;
    private static final int LIGHT_BACKGROUND = 0xFFF4F5F5;
    private static final int LIGHT_CARD = 0xFFFFFFFF;
    private static final int LIGHT_TEXT = 0xFF1B1B1B;
    private static final int LIGHT_MUTED = 0xFF646464;
    private static final int LIGHT_SELECTED = 0xFFFFF1EC;

    private int selectedMode = ShopeeThemeColors.MODE_DARK;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        selectedMode = ShopeeTheme.getMode(this);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        int current = ShopeeTheme.getMode(this);
        if (current != selectedMode) {
            selectedMode = current;
            render();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int fill, int radius, int strokeWidth, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radius));
        if (strokeWidth > 0) {
            drawable.setStroke(dp(strokeWidth), strokeColor);
        }
        return drawable;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setLineSpacing(dp(3), 1f);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private void space(LinearLayout parent, int height) {
        View view = new View(this);
        parent.addView(view, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private void applySystemBars(int background, boolean darkIcons) {
        try {
            Window window = getWindow();
            window.setStatusBarColor(background);
            window.setNavigationBarColor(background);
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(darkIcons ? mask : 0, mask);
                    return;
                }
            }
            int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) {
                mask |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            decor.setSystemUiVisibility(darkIcons ? (flags | mask) : (flags & ~mask));
        } catch (Throwable ignored) {
        }
    }

    private void render() {
        final int mode = selectedMode;
        final boolean active = ShopeeThemeColors.isActive(mode);
        final int background = active ? ShopeeThemeColors.surfaceColor(mode) : LIGHT_BACKGROUND;
        final int cardColor = active ? ShopeeThemeColors.raisedSurfaceColor(mode) : LIGHT_CARD;
        final int textColor = active ? ShopeeThemeColors.DARK_TEXT : LIGHT_TEXT;
        final int mutedColor = active ? ShopeeThemeColors.MUTED_TEXT : LIGHT_MUTED;
        final int borderColor = active ? 0xFF2A2A2A : 0xFFE1E3E3;
        final int selectedColor = active
                ? (mode == ShopeeThemeColors.MODE_AMOLED ? 0xFF1A120E : 0xFF261A15)
                : LIGHT_SELECTED;

        applySystemBars(background, !active);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(background);
        scroll.setFillViewport(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(28), dp(20), dp(36));
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            int top;
            int bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            content.setPadding(dp(20), dp(28) + top, dp(20), dp(36) + bottom);
            return insets;
        });
        scroll.addView(content);
        setContentView(scroll);
        scroll.requestApplyInsets();

        content.addView(text("SHOPEE THEME", 11, mutedColor, true));
        space(content, 8);
        content.addView(text("Dark mode / AMOLED", 27, textColor, true));
        space(content, 6);
        content.addView(text(
                "Recolours Shopee native backgrounds, cards, text and system bars. Product images, "
                        + "banners and icons are left intact.",
                13, mutedColor, false));
        space(content, 22);

        content.addView(modeRow("Off", "Keep Shopee's original appearance.", ShopeeThemeColors.MODE_OFF,
                mode, cardColor, borderColor, selectedColor, textColor, mutedColor));
        space(content, 12);
        content.addView(modeRow("Dark", "Dark grey surfaces with light text and accent colours preserved.",
                ShopeeThemeColors.MODE_DARK, mode, cardColor, borderColor, selectedColor, textColor, mutedColor));
        space(content, 12);
        content.addView(modeRow("AMOLED", "True-black #000000 surfaces for OLED displays.",
                ShopeeThemeColors.MODE_AMOLED, mode, cardColor, borderColor, selectedColor, textColor, mutedColor));
        space(content, 20);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(18), dp(16), dp(18), dp(16));
        info.setBackground(rounded(cardColor, 16, 1, borderColor));
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        infoParams.bottomMargin = dp(16);
        content.addView(info, infoParams);
        info.addView(text("Scope and fallback", 15, textColor, true));
        space(info, 6);
        info.addView(text(
                "Only native Android surfaces are themed. WebView pages (including some checkout and "
                        + "payment screens) keep Shopee's original appearance.\n\n"
                        + "If any screen is hard to read, choose Off. Shopee is recreated when you return to it, "
                        + "or restart Shopee to restore the original theme immediately.",
                12, mutedColor, false));

        Button close = new Button(this);
        close.setText("Close");
        close.setAllCaps(false);
        close.setTextSize(15);
        close.setTextColor(0xFFFFFFFF);
        close.setBackground(rounded(ACCENT, 14, 0, ACCENT));
        close.setMinHeight(dp(50));
        close.setOnClickListener(view -> finish());
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        closeParams.topMargin = dp(4);
        content.addView(close, closeParams);

        space(content, 14);
        content.addView(text(
                "Reopen this screen by long-pressing the Shopee icon and choosing Shopee Theme.",
                12, mutedColor, false));
    }

    private View modeRow(
            String title,
            String description,
            int mode,
            int selected,
            int cardColor,
            int borderColor,
            int selectedColor,
            int textColor,
            int mutedColor
    ) {
        boolean isSelected = mode == selected;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(18), dp(15), dp(18), dp(15));
        row.setBackground(rounded(
                isSelected ? selectedColor : cardColor,
                16,
                isSelected ? 2 : 1,
                isSelected ? ACCENT : borderColor
        ));
        row.setClickable(true);
        row.setOnClickListener(view -> selectMode(mode));

        row.addView(text((isSelected ? "● " : "○ ") + title, 17, isSelected ? ACCENT : textColor, true));
        space(row, 4);
        row.addView(text(description, 12, mutedColor, false));
        return row;
    }

    private void selectMode(int mode) {
        ShopeeTheme.setMode(this, mode);
        selectedMode = mode;
        render();
        String label;
        if (mode == ShopeeThemeColors.MODE_OFF) {
            label = "Shopee theme off";
        } else if (mode == ShopeeThemeColors.MODE_AMOLED) {
            label = "AMOLED theme enabled";
        } else {
            label = "Dark theme enabled";
        }
        Toast.makeText(this, label, Toast.LENGTH_SHORT).show();
    }
}
