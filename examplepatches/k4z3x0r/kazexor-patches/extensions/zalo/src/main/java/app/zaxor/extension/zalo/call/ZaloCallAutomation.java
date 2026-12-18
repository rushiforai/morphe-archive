/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Per-contact call automation rules: selective auto-record whitelist &amp; auto-mute mic on call join.
 */
public final class ZaloCallAutomation {
    private ZaloCallAutomation() { }

    public static Set<String> parseUidSet(String csv) {
        if (csv == null || csv.trim().isEmpty()) return Collections.emptySet();
        Set<String> out = new HashSet<>();
        for (String part : csv.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) out.add(trimmed);
        }
        return out;
    }

    public static String serializeUidSet(Set<String> uids) {
        if (uids == null || uids.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String u : uids) {
            if (u == null || u.trim().isEmpty()) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(u.trim());
        }
        return sb.toString();
    }

    public static boolean shouldAutoRecordContact(String whitelistCsv, boolean whitelistOnly, String contactUid) {
        if (!whitelistOnly) return true;
        if (contactUid == null || contactUid.trim().isEmpty()) return false;
        return parseUidSet(whitelistCsv).contains(contactUid.trim());
    }

    public static boolean shouldAutoRecord(Context context, String contactUid) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        boolean enabled = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_AUTOMATION_ENABLED, false);
        if (!enabled) return false;
        boolean whitelistOnly = ZaxorPrefs.bool(context, ZaxorPrefs.CALL_AUTO_RECORD_WHITELIST_ONLY, false);
        String csv = ZaxorPrefs.of(context).getString(ZaxorPrefs.CALL_AUTO_RECORD_WHITELIST_CSV, "");
        return shouldAutoRecordContact(csv, whitelistOnly, contactUid);
    }

    public static boolean shouldAutoMuteMicOnJoin(Context context) {
        return context != null
            && !ZaxorPrefs.isMasterPaused(context)
            && ZaxorPrefs.bool(context, ZaxorPrefs.CALL_AUTOMATION_ENABLED, false)
            && ZaxorPrefs.bool(context, ZaxorPrefs.CALL_AUTO_MUTE_MIC, false);
    }

    public static void openRulesDialog(Activity activity) {
        if (activity == null) return;
        boolean vi = Locale.getDefault().getLanguage().startsWith("vi");
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16f * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        CheckBox wlBox = new CheckBox(activity);
        wlBox.setText(vi ? "Chỉ tự ghi âm các UID trong danh sách ưu tiên" : "Auto-record only whitelisted contact UIDs");
        wlBox.setChecked(ZaxorPrefs.bool(activity, ZaxorPrefs.CALL_AUTO_RECORD_WHITELIST_ONLY, false));
        box.addView(wlBox);

        CheckBox muteBox = new CheckBox(activity);
        muteBox.setText(vi ? "Tự tắt mic khi vừa nhận/vào cuộc gọi" : "Auto-mute microphone on call join");
        muteBox.setChecked(ZaxorPrefs.bool(activity, ZaxorPrefs.CALL_AUTO_MUTE_MIC, false));
        box.addView(muteBox);

        EditText csvInput = new EditText(activity);
        csvInput.setHint(vi ? "Danh sách UID cách nhau bằng dấu phẩy" : "Comma-separated contact UIDs");
        csvInput.setText(ZaxorPrefs.of(activity).getString(ZaxorPrefs.CALL_AUTO_RECORD_WHITELIST_CSV, ""));
        box.addView(csvInput);

        new AlertDialog.Builder(activity)
            .setTitle(vi ? "Tự Động Hóa Cuộc Gọi" : "Call Automation Rules")
            .setView(box)
            .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                ZaxorPrefs.of(activity).edit()
                    .putBoolean(ZaxorPrefs.CALL_AUTO_RECORD_WHITELIST_ONLY, wlBox.isChecked())
                    .putBoolean(ZaxorPrefs.CALL_AUTO_MUTE_MIC, muteBox.isChecked())
                    .putString(ZaxorPrefs.CALL_AUTO_RECORD_WHITELIST_CSV,
                        serializeUidSet(parseUidSet(csvInput.getText().toString())))
                    .apply();
                Toast.makeText(activity, vi ? "Đã lưu quy tắc cuộc gọi" : "Call rules saved", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }
}
