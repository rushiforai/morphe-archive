/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputFilter;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import app.zaxor.extension.zalo.call.CallMute;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

final class CallMuteSettings {
    private CallMuteSettings() {}
    static void add(LinearLayout box, Context context, boolean dark) {
        if (!CallMute.available() || CallMute.key(CallMute.account()) == null) return;
        String title = label(context, "Mute after connection", "Tắt mic sau khi kết nối");
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "phone", dark), true, dark, null);
        SettingsSearch.tagKeywords(row, "microphone mute voice video tat mic sau khi ket noi");
        row.setOnClickListener(v -> open(ZaloEnv.topActivity(context), title));
        box.addView(row);
    }

    private static void open(Activity a, String title) {
        if (a == null || a.isFinishing() || a.isDestroyed() || !CallMute.available()) return;
        String key = CallMute.key(CallMute.account());
        if (key == null) return;
        SharedPreferences prefs = ZaxorPrefs.of(a);
        int types = prefs.getInt(key, 0);
        ScrollView scroll = new ScrollView(a);
        LinearLayout box = new LinearLayout(a);
        scroll.addView(box);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * a.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        TextView note = new TextView(a);
        note.setText(label(a, "Only listed one-to-one calls with the call screen open. Audio may be heard before mute takes effect. Check the microphone button. This rule does not record calls.",
            "Chỉ áp dụng cho liên hệ đã chọn khi mở màn hình gọi riêng. Đầu cuộc gọi có thể lọt tiếng. Hãy kiểm tra nút mic. Quy tắc này không ghi âm."));
        box.addView(note);
        CheckBox voice = new CheckBox(a), video = new CheckBox(a);
        voice.setText(label(a, "Voice calls", "Cuộc gọi thoại"));
        video.setText(label(a, "Video calls", "Cuộc gọi video"));
        voice.setChecked((types & CallMute.VOICE) != 0);
        video.setChecked((types & CallMute.VIDEO) != 0);
        box.addView(voice);
        box.addView(video);
        EditText ids = new EditText(a);
        ids.setSaveEnabled(false);
        ids.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2100)});
        ids.setHint(label(a, "Up to 100 contact UIDs separated by commas", "Tối đa 100 UID liên hệ, cách nhau bằng dấu phẩy"));
        ids.setText(prefs.getString(key + ":ids", ""));
        box.addView(ids);
        AlertDialog dialog = new AlertDialog.Builder(a).setTitle(title).setView(scroll)
            .setPositiveButton(android.R.string.ok, null).setNegativeButton(android.R.string.cancel, null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!key.equals(CallMute.key(CallMute.account())) || !CallMute.available()) { dialog.dismiss(); return; }
            int selected = (voice.isChecked() ? CallMute.VOICE : 0) | (video.isChecked() ? CallMute.VIDEO : 0);
            String contacts = CallMute.contacts(ids.getText().toString());
            if (selected != 0 && contacts == null) {
                ids.setError(label(a, "Enter 1–100 valid numeric UIDs", "Nhập từ 1 đến 100 UID dạng số hợp lệ"));
                return;
            }
            SharedPreferences.Editor editor = prefs.edit();
            if (selected == 0) editor.remove(key).remove(key + ":ids");
            else editor.putInt(key, selected).putString(key + ":ids", contacts);
            editor.apply();
            dialog.dismiss();
        });
    }
}
