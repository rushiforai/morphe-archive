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
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.captions.LocketHsvColorPickerView;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketModal;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Colour of the full-screen light Locket shows as the front camera's flash. */
public final class LocketFrontFlashColor {
    public static final int WHITE = 0xFFFFFFFF;

    private LocketFrontFlashColor() {}

    /** Hook: the packed Compose colour of the flash overlay, before its fade is applied. */
    @SuppressWarnings("unused")
    public static long overlay(long stock) {
        try {
            return LocketSettings.FRONT_FLASH_COLOR_ENABLED.isActive()
                    ? pack(LocketSettings.FRONT_FLASH_COLOR.get()) : stock;
        } catch (Throwable error) {
            LocketLogger.w("LocketFrontFlashColor", "Flash colour unavailable", error);
            return stock;
        }
    }

    /** An sRGB Compose colour is ARGB in the upper 32 bits. The light itself is always opaque. */
    static long pack(int color) {
        return (long) (color | 0xFF000000) << 32;
    }

    public static String label() {
        return LocketHsvColorPickerView.formatHexRgb(LocketSettings.FRONT_FLASH_COLOR.get());
    }

    public static void showPicker(Activity host, Runnable onSaved) {
        LocketTheme theme = new LocketTheme(host);
        LocketHsvColorPickerView picker = new LocketHsvColorPickerView(host,
                host.getResources().getDisplayMetrics().density, theme.fontBold);
        int[] chosen = {LocketSettings.FRONT_FLASH_COLOR.get()};
        picker.setColor(chosen[0]);
        picker.setOnColorChangedListener(color -> chosen[0] = color);
        LocketModal modal = new LocketModal(host, "locket.front_flash_color_pick", null);
        LinearLayout.LayoutParams pickerParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        pickerParams.topMargin = theme.dp(12);
        modal.body().addView(picker, pickerParams);
        modal.addAction("locket.done", LocketUiKit.BUTTON_PRIMARY, () -> save(host, chosen[0], onSaved));
        modal.addAction("locket.front_flash_color_reset", LocketUiKit.BUTTON_OUTLINED,
                () -> save(host, WHITE, onSaved));
        modal.addAction("locket.cancel", LocketUiKit.BUTTON_TEXT_SECONDARY, null);
        modal.show();
    }

    private static void save(Activity host, int color, Runnable onSaved) {
        LocketSettings.FRONT_FLASH_COLOR.set(host, color | 0xFF000000);
        LocketPreferences.flush(host);
        onSaved.run();
    }
}
