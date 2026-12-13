/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.messages;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.zaxor.extension.zalo.ui.ZaloUi;

/** Full-screen Zaxor Settings page for managing Custom Notification Allow/Block Rules. */
public final class NotificationRulesPage {
    private NotificationRulesPage() { }

    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        if (context == null) return;
        Dialog page = ZaloUi.page(context, vietnamese ? "Quy tắc lọc thông báo" : "Notification rules", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        if (list == null) return;

        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            list.removeAllViews();
            NotificationRules.RuleSet rules = NotificationRules.load(context);

            addRuleSection(list, context, darkMode, vietnamese,
                vietnamese ? "Radar từ khóa khẩn cấp (vượt tắt chuông)" : "Urgent Keyword Radar (breaks quiet/muted)",
                vietnamese ? "Phát chuông cảnh báo khẩn riêng ngay khi tin nhắn chứa từ khóa này (VD: lương, họp, gấp, stk) — vượt cả lịch yên lặng"
                    : "Fires a dedicated high-priority alert when a message contains these keywords — breaks through quiet hours",
                rules.radarKeywords,
                updated -> {
                    NotificationRules.save(context, new NotificationRules.RuleSet(
                        rules.blockKeywords, rules.allowKeywords, rules.blockSenders, rules.allowSenders, updated));
                    if (onChanged != null) onChanged.run();
                    rebuild[0].run();
                });

            addRuleSection(list, context, darkMode, vietnamese,
                vietnamese ? "Chặn theo từ khóa" : "Block keywords",
                vietnamese ? "Ẩn thông báo nếu tiêu đề/nội dung chứa từ khóa này"
                    : "Block notifications containing these keywords",
                rules.blockKeywords,
                updated -> {
                    NotificationRules.save(context, new NotificationRules.RuleSet(
                        updated, rules.allowKeywords, rules.blockSenders, rules.allowSenders, rules.radarKeywords));
                    if (onChanged != null) onChanged.run();
                    rebuild[0].run();
                });

            addRuleSection(list, context, darkMode, vietnamese,
                vietnamese ? "Ngoại lệ từ khóa (luôn hiện)" : "Allow keywords (exceptions)",
                vietnamese ? "Luôn cho qua nếu khớp từ khóa này, kể cả khi trùng danh sách chặn"
                    : "Always allow when matched, overriding block rules",
                rules.allowKeywords,
                updated -> {
                    NotificationRules.save(context, new NotificationRules.RuleSet(
                        rules.blockKeywords, updated, rules.blockSenders, rules.allowSenders, rules.radarKeywords));
                    if (onChanged != null) onChanged.run();
                    rebuild[0].run();
                });

            addRuleSection(list, context, darkMode, vietnamese,
                vietnamese ? "Chặn theo người gửi / OA" : "Block senders / accounts",
                vietnamese ? "Ẩn thông báo từ người gửi hoặc tài khoản OA có tên khớp"
                    : "Block notifications from matching senders or OAs",
                rules.blockSenders,
                updated -> {
                    NotificationRules.save(context, new NotificationRules.RuleSet(
                        rules.blockKeywords, rules.allowKeywords, updated, rules.allowSenders, rules.radarKeywords));
                    if (onChanged != null) onChanged.run();
                    rebuild[0].run();
                });

            addRuleSection(list, context, darkMode, vietnamese,
                vietnamese ? "Ngoại lệ người gửi VIP" : "Allow senders (VIP exceptions)",
                vietnamese ? "Luôn hiển thị thông báo từ người gửi này"
                    : "Always deliver notifications from these senders",
                rules.allowSenders,
                updated -> {
                    NotificationRules.save(context, new NotificationRules.RuleSet(
                        rules.blockKeywords, rules.allowKeywords, rules.blockSenders, updated, rules.radarKeywords));
                    if (onChanged != null) onChanged.run();
                    rebuild[0].run();
                });
        };

        rebuild[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    private interface ListUpdater {
        void apply(List<String> updated);
    }

    private static void addRuleSection(LinearLayout parent, Context context, boolean darkMode, boolean vietnamese,
            String heading, String description, List<String> items, ListUpdater updater) {
        ZaloUi.addGroup(parent, context, heading + " (" + items.size() + ")", darkMode);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(ZaloUi.surface(context, darkMode));
        box.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 6), ZaloUi.px(context, 16), ZaloUi.px(context, 12));

        TextView desc = new TextView(context);
        desc.setText(description);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        desc.setTextColor(ZaloUi.secondaryText(darkMode));
        desc.setPadding(0, 0, 0, ZaloUi.px(context, 8));
        box.addView(desc);

        for (String rule : items) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable pill = new GradientDrawable();
            pill.setCornerRadius(ZaloUi.px(context, 10));
            pill.setColor(darkMode ? 0xFF222733 : 0xFFF1F4F9);
            row.setBackground(pill);
            row.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 8), ZaloUi.px(context, 10), ZaloUi.px(context, 8));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = ZaloUi.px(context, 6);

            TextView tv = new TextView(context);
            tv.setText(rule);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            tv.setTextColor(ZaloUi.primaryText(context, darkMode));
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView rm = new TextView(context);
            rm.setText("✕");
            rm.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            rm.setTypeface(Typeface.DEFAULT_BOLD);
            rm.setTextColor(darkMode ? 0xFFFF7B8B : 0xFFC81E32);
            rm.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 2), ZaloUi.px(context, 6), ZaloUi.px(context, 2));
            rm.setOnClickListener(v -> {
                List<String> next = new ArrayList<>(items);
                next.remove(rule);
                updater.apply(next);
            });
            row.addView(rm);
            box.addView(row, rlp);
        }

        TextView addBtn = new TextView(context);
        addBtn.setText(vietnamese ? "+ Thêm quy tắc" : "+ Add rule");
        addBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        addBtn.setTypeface(Typeface.DEFAULT_BOLD);
        addBtn.setTextColor(0xFF0068FF);
        addBtn.setPadding(0, ZaloUi.px(context, 6), ZaloUi.px(context, 12), ZaloUi.px(context, 4));
        addBtn.setOnClickListener(v -> {
            EditText input = new EditText(context);
            input.setSingleLine(true);
            input.setHint(vietnamese ? "Nhập từ khóa hoặc tên..." : "Enter keyword or sender name...");
            ZaloUi.styleDialogEditText(input, context, darkMode);
            int p = ZaloUi.px(context, 18);
            LinearLayout wrap = new LinearLayout(context);
            wrap.setPadding(p, ZaloUi.px(context, 8), p, 0);
            wrap.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            new AlertDialog.Builder(context,
                    darkMode ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(heading)
                .setView(wrap)
                .setPositiveButton(vietnamese ? "Thêm" : "Add", (dlg, which) -> {
                    String val = input.getText() == null ? "" : input.getText().toString().trim();
                    if (val.isEmpty()) {
                        Toast.makeText(context, vietnamese ? "Không được để trống" : "Cannot be empty",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }
                    List<String> next = new ArrayList<>(items);
                    next.add(val);
                    updater.apply(next);
                })
                .setNegativeButton(vietnamese ? "Hủy" : "Cancel", null)
                .show();
        });
        box.addView(addBtn);

        parent.addView(box, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}
