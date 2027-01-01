/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The one helper of HushGram's SettingsDialog that the Save Instants pages use.
 */
package app.saveinstants.extension;

import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

final class SettingsDialog {
    private SettingsDialog() {
    }

    /** Pads [root] by the system bars and the keyboard, so a page drawn edge to edge stays clear of them. */
    static void keepOffTheBars(View root) {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                // Android 9 and 10 report the bars through the calls Android 11 replaced.
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
    }
}