/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.messages.InboxFilter;
import app.zaxor.extension.zalo.messages.MessagesTab;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.shared.ZaloEnv;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Presentation-only local rules. No write to the host notification settings. */
public final class LocalNotificationRules {
    static final String TIMED = Studio.PREFIX + "quiet";
    private static final Patch PATCH = Patch.LOCAL_OA_TIMED_MUTE;
    private static final int MAX_RULES = 256;

    private LocalNotificationRules() {}

    public static String bakedBinding() { return ""; }
    public static boolean isApplied() { return "ready".equals(bakedBinding()); }

    static boolean supports(String key) {
        return DeviceTools.OA.equals(key) || TIMED.equals(key);
    }

    private static String account() { return ZaloEnv.currentAccount(PATCH); }

    private static Set<String> blocked(Context context, String account) {
        return ZaxorPrefs.of(context).getStringSet(ZaxorPrefs.OA_BLOCKED_UIDS + account, Collections.emptySet());
    }

    static boolean explicitlyBlocked(Set<String> blocked, String account, String id) {
        return ConversationTools.valid(account) && ConversationTools.valid(id)
            && !id.startsWith("group_") && !id.equals(account) && blocked.contains(id);
    }

    public static boolean suppressMessageAlert(Context context, String id) {
        if (!isApplied() || context == null || !ConversationTools.valid(id)) return false;
        String account = account();
        if (!ConversationTools.valid(account) || id.equals(account)
                || BiometricLock.isChatLockedForAccount(context, account, id)) return false;
        boolean mute = false;
        if (Wave901.on(context, TIMED)) {
            String key = Studio.key("until", account, id);
            mute = key != null && Studio.quiet(ZaxorPrefs.of(context).getLong(key, 0), System.currentTimeMillis());
        }
        return (mute || Wave901.on(context, DeviceTools.OA) && explicitlyBlocked(blocked(context, account), account, id))
            && account.equals(account());
    }

    public static List<?> filterRows(List<?> rows) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (!isApplied() || rows == null || rows.isEmpty() || !Wave901.on(context, DeviceTools.OA)) return rows;
            String account = account();
            if (!ConversationTools.valid(account)) return rows;
            Set<String> blocked = blocked(context, account);
            if (blocked.isEmpty()) return rows;
            ArrayList<Object> visible = new ArrayList<>(rows.size());
            for (Object row : rows) {
                String id = InboxFilter.boundConversationId(row);
                if (!explicitlyBlocked(blocked, account, id)
                        || BiometricLock.isChatLockedForAccount(context, account, id)) visible.add(row);
            }
            return visible.size() == rows.size() || !account.equals(account()) ? rows : visible;
        } catch (RuntimeException | LinkageError ignored) { return rows; }
    }

    static void rows(LinearLayout list, Context context, SharedPreferences prefs, boolean dark, String lang) {
        Wave901.row(list, context, prefs, dark, lang, DeviceTools.OA, "Strict local OA block list",
            "Chặn OA theo danh sách trên máy", "Hide listed IDs and their message alerts on this device only.",
            "Chỉ ẩn OA và thông báo tin nhắn theo ID trong danh sách trên máy này.");
        Studio.button(list, context, dark, Wave901.tr(lang, "Manage local OA IDs", "Quản lý ID OA chặn trên máy"),
            () -> editBlocked(context));
        Wave901.row(list, context, prefs, dark, lang, TIMED, "Timed chat notification mute",
            "Hẹn giờ tắt thông báo từng hội thoại", "Long press an unlocked chat and choose Chat tools.",
            "Nhấn giữ hội thoại chưa khóa rồi chọn Công cụ chat.");
    }

    private static void editBlocked(Context context) {
        Activity activity = ZaloEnv.resumedActivity(context);
        String account = account();
        if (activity == null || !ConversationTools.valid(account) || ZaxorPrefs.isMasterPaused(activity)) return;
        Set<String> captured = new HashSet<>(blocked(activity, account));
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setFilters(new android.text.InputFilter[]{ new android.text.InputFilter.LengthFilter(MAX_RULES * 33) });
        input.setHint(ConversationTools.label(activity, "One known OA ID per line", "Mỗi dòng một ID OA đã biết"));
        input.setText(String.join("\n", new java.util.TreeSet<>(captured)));
        new AlertDialog.Builder(activity)
            .setTitle(ConversationTools.label(activity, "Manage local OA IDs", "Quản lý ID OA chặn trên máy"))
            .setView(input).setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                if (activity != ZaloEnv.resumedActivity(activity) || !account.equals(account())
                        || ZaxorPrefs.isMasterPaused(activity) || !captured.equals(blocked(activity, account))) return;
                Set<String> updated = new HashSet<>();
                for (String line : input.getText().toString().split("[,\\s]+")) {
                    if (line.isEmpty()) continue;
                    if (!line.matches("[0-9]{1,32}") || "0".equals(line) || account.equals(line)
                            || updated.size() >= MAX_RULES && !updated.contains(line)) {
                        Wave901.note(activity, ConversationTools.label(activity,
                            "Invalid or too many OA IDs. No changes saved.", "ID không hợp lệ hoặc quá nhiều. Chưa lưu thay đổi."));
                        return;
                    }
                    updated.add(line);
                }
                ZaxorPrefs.of(activity).edit().putStringSet(ZaxorPrefs.OA_BLOCKED_UIDS + account, updated).apply();
                refresh();
            }).show();
    }

    static void refresh() { MessagesTab.refreshList(PATCH); }
}
