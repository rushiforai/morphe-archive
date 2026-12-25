/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.zaxor.extension.zalo.ui.ZaloUi;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Percentages of each native measurement, never of a previously scaled value. */
public final class TextBubbleLayout {
    private TextBubbleLayout() { }
    private static final int[] WIDTH = {0, 65, 70, 75, 80, 85, 90, 95};
    private static final int[] SPACING = {0, 50, 75, 125, 150, 175, 200};

    static int normalize(int value, boolean width) {
        for (int choice : width ? WIDTH : SPACING) if (choice == value) return value;
        return 0;
    }

    static int scale(int original, int percent, int floor, boolean width) {
        int valid = normalize(percent, width);
        if (valid == 0 || original <= 0) return original;
        long adjusted = (original * (long) valid + 50) / 100;
        int minimum = Math.min(original, Math.max(1, floor));
        return (int) Math.min(Integer.MAX_VALUE, Math.max(minimum, adjusted));
    }

    public static int width(View row, int original) { return measure(row, original, true); }
    public static int spacing(View row, int original) { return measure(row, original, false); }

    private static int measure(View row, int original, boolean width) {
        if (row == null || original <= 0) return original;
        try {
            Context context = row.getContext();
            if (context == null || ZaxorPrefs.isMasterPaused(context)) return original;
            String key = width ? ZaxorPrefs.TEXT_BUBBLE_WIDTH : ZaxorPrefs.TEXT_BUBBLE_SPACING;
            int value = ZaxorPrefs.integer(context, key, 0);
            if (value == 0) return original;
            return scale(original, value, ZaloUi.px(context, width ? 160 : 1), width);
        } catch (RuntimeException | LinkageError unavailable) {
            return original;
        }
    }

    static void addRows(LinearLayout list, Context context, boolean dark) {
        LinearLayout group = ZaloUi.linkedRows(list, context, dark);
        addChoice(group, context, dark, true);
        addChoice(group, context, dark, false);
    }

    private static void addChoice(LinearLayout group, Context context, boolean dark, boolean width) {
        String key = width ? ZaxorPrefs.TEXT_BUBBLE_WIDTH : ZaxorPrefs.TEXT_BUBBLE_SPACING;
        String title = width ? label(context, "Text bubble width", "Độ rộng bong bóng tin chữ")
            : label(context, "Text bubble spacing", "Khoảng cách giữa các tin chữ");
        String note = width ? label(context,
            "Percentage of the usual maximum width. Reopen the chat to refresh existing messages.",
            "Tính theo độ rộng tối đa mặc định. Mở lại cuộc trò chuyện để cập nhật các tin đang hiển thị.")
            : label(context, "Scale the space above and below text messages. Reopen the chat to refresh.",
                "Chỉnh khoảng trống trên và dưới tin chữ. Mở lại cuộc trò chuyện để cập nhật.");
        int[] choices = width ? WIDTH : SPACING;
        String[] labels = new String[choices.length];
        labels[0] = label(context, "Zalo default", "Mặc định của Zalo");
        for (int i = 1; i < choices.length; i++) labels[i] = choices[i] + "%";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "edit", dark), true, dark, null);
        TextView text = ZaloUi.rowTitle(row);
        java.util.function.IntSupplier index = () -> java.util.Arrays.binarySearch(choices,
            normalize(ZaxorPrefs.integer(context, key, 0), width));
        Runnable refresh = () -> ZaloUi.setRowNote(text, title, labels[index.getAsInt()], dark);
        refresh.run();
        row.setOnClickListener(v -> ZaloUi.showGlassSingleChoice(context, title, note, labels, index.getAsInt(), i -> {
            if (i < 0 || i >= choices.length) return;
            ZaxorPrefs.of(context).edit().putInt(key, choices[i]).apply();
            refresh.run();
        }));
        SettingsSearch.tagKeywords(row, width ? "bubble width text do rong bong bong tin chu"
            : "bubble spacing margin gap khoang cach gian dong tin nhan");
        group.addView(row);
    }
}
