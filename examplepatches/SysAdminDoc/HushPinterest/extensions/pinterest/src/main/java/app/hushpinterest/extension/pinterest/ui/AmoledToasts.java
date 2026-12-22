/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/** Black toasts for {@link AmoledBlack}: Pinterest's white toast goes black, with its words and icons white. */
final class AmoledToasts {
    private AmoledToasts() {}

    /** See {@link AmoledBlack#toast}. */
    static void toast(View toast) {
        try {
            if (toast == null || !UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_TOASTS) || !AmoledPaint.night(toast)) return;
            paintToast(toast);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "toast", failure);
        }
    }

    private static void paintToast(View view) {
        String name = view.getClass().getName();
        if (view instanceof Button || name.endsWith(".GestaltThumbnail") || name.endsWith(".GestaltAvatar")) return;
        AmoledPaint.paintFill(view, true, true);
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(Color.WHITE);
        } else if (view instanceof ImageView && name.startsWith("com.pinterest.gestalt.icon")) {
            ((ImageView) view).setImageTintList(ColorStateList.valueOf(Color.WHITE));
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) paintToast(group.getChildAt(index));
    }
}
