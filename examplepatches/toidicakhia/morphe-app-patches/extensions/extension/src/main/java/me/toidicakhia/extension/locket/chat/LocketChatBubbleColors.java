/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.captions.LocketHsvColorPickerView;
import me.toidicakhia.extension.locket.settings.FeatureHandle;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.settings.IntSetting;

/** Local colors for the stock conversation message renderer. */
public final class LocketChatBubbleColors {
    public static final FeatureHandle FEATURE = new FeatureHandle("chatBubbleColors");

    private static final int STOCK = 0;
    private static final int OPAQUE = 0xFF000000;
    private static final IntSetting SENT = new IntSetting(
            "locket_extra_chat_bubble_sent_color", STOCK, LocketPreferences.PROVIDER);
    private static final IntSetting RECEIVED = new IntSetting(
            "locket_extra_chat_bubble_received_color", STOCK, LocketPreferences.PROVIDER);

    private LocketChatBubbleColors() {}

    public static void markApplied() {
        FEATURE.markApplied();
    }

    /** Returns an opaque ARGB override, or zero to keep the stock rendering path. */
    public static int background(boolean ownMessage, boolean emojiOnly) {
        if (emojiOnly || !FEATURE.isApplied()) return STOCK;
        LocketComposeBridge.observeSettingsTick();
        return FEATURE.isActive() ? savedColor(ownMessage) : STOCK;
    }

    /** Packs the higher-contrast foreground in Compose's sRGB representation. */
    public static long foreground(int background) {
        int white = 0xFFFFFFFF;
        int black = OPAQUE;
        int text = LocketUiKit.contrastRatio(white, background)
                >= LocketUiKit.contrastRatio(black, background) ? white : black;
        return (long) text << 32;
    }

    public static boolean hasCustomColor(boolean sent) {
        return savedColor(sent) != STOCK;
    }

    public static String title(boolean sent) {
        return LocketStrings.t(sent ? "locket.chat_bubble_color_sent" : "locket.chat_bubble_color_received");
    }

    public static String label(boolean sent) {
        int color = savedColor(sent);
        return color == STOCK ? LocketStrings.t("locket.chat_bubble_color_stock")
                : LocketHsvColorPickerView.formatHexRgb(color);
    }

    public static void showPicker(Activity host, boolean sent, Runnable onSaved) {
        LocketTheme theme = new LocketTheme(host);
        LocketHsvColorPickerView picker = new LocketHsvColorPickerView(host,
                host.getResources().getDisplayMetrics().density, theme.fontBold);
        int current = savedColor(sent);
        int[] chosen = {current == STOCK ? (sent ? 0xFFE6E6E6 : 0xFF333333) : current};
        picker.setColor(chosen[0]);
        picker.setOnColorChangedListener(color -> chosen[0] = color);

        LinearLayout content = new LinearLayout(host);
        int padding = theme.dp(20);
        content.setPadding(padding, theme.dp(12), padding, 0);
        content.addView(picker);
        ScrollView scroll = new ScrollView(host);
        scroll.addView(content);
        LocketUiKit.showIfAlive(host, new AlertDialog.Builder(host)
                .setTitle(title(sent))
                .setView(scroll)
                .setNegativeButton(LocketStrings.t("locket.cancel"), null)
                .setNeutralButton(LocketStrings.t("locket.chat_bubble_color_stock"),
                        (dialog, which) -> save(host, sent, STOCK, onSaved))
                .setPositiveButton(LocketStrings.t("locket.done"),
                        (dialog, which) -> save(host, sent, chosen[0] | OPAQUE, onSaved))
                .create());
    }

    private static IntSetting setting(boolean sent) {
        return sent ? SENT : RECEIVED;
    }

    private static int savedColor(boolean sent) {
        int value = setting(sent).get();
        return (value & OPAQUE) == OPAQUE ? value : STOCK;
    }

    private static void save(Activity host, boolean sent, int color, Runnable onSaved) {
        setting(sent).set(host, color);
        LocketPreferences.flush(host);
        LocketComposeBridge.notifySettingsChanged();
        onSaved.run();
    }
}
