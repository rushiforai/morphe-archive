/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.buglog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.shared.Browser;
import app.zaxor.extension.zalo.ui.ZaloUi;

/** Native-styled 1-tap feedback and bug-log submission dialog inside Zaxor Settings. */
public final class FeedbackDialog {
    private FeedbackDialog() { }

    public static void show(Context context, boolean darkMode, boolean vietnamese) {
        int waitMin = FeedbackReporter.cooldownRemainingMinutes(context);
        if (waitMin > 0) {
            Toast.makeText(context,
                vietnamese ? "Vui lòng đợi " + waitMin + " phút nữa trước khi gửi tiếp."
                    : "Please wait " + waitMin + " more minute(s) before sending another report.",
                Toast.LENGTH_LONG).show();
            return;
        }
        if (FeedbackReporter.dailyLimitReached(context)) {
            Toast.makeText(context,
                vietnamese ? "Bạn đã đạt giới hạn 3 báo cáo/ngày. Hãy thử lại vào ngày mai."
                    : "You've reached the daily limit of 3 reports. Please try again tomorrow.",
                Toast.LENGTH_LONG).show();
            return;
        }

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(px(context, 18), px(context, 18), px(context, 18), px(context, 16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(context, darkMode));
        bg.setCornerRadius(px(context, 14));
        root.setBackground(bg);

        TextView heading = ZaloUi.text(context,
            vietnamese ? "Gửi phản hồi & báo lỗi" : "Send feedback & bug report", darkMode);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(heading);

        TextView subtitle = ZaloUi.text(context,
            vietnamese ? "Gửi trực tiếp báo cáo đến nhà phát triển để xử lý nhanh."
                : "Sent directly to GitHub Issues + maintainer Telegram.", darkMode);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTextColor(ZaloUi.secondaryText(darkMode));
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = px(context, 3);
        subLp.bottomMargin = px(context, 12);
        root.addView(subtitle, subLp);

        // Mode selector tabs: Bug / Feedback
        final String[] selectedType = { "bug" };
        LinearLayout tabs = new LinearLayout(context);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        TextView bugTab = pillTab(context, vietnamese ? "Báo lỗi" : "Bug report");
        TextView fbTab = pillTab(context, vietnamese ? "Góp ý tính năng" : "Feature idea");
        LinearLayout.LayoutParams t1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        t1.rightMargin = px(context, 6);
        LinearLayout.LayoutParams t2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        t2.leftMargin = px(context, 6);
        tabs.addView(bugTab, t1);
        tabs.addView(fbTab, t2);
        root.addView(tabs, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Description input
        EditText messageInput = styledInput(context, darkMode,
            vietnamese ? "Mô tả chi tiết lỗi hoặc góp ý (tối thiểu 10 ký tự)..."
                : "Describe the bug or suggestion (at least 10 characters)...",
            4, FeedbackReporter.MAX_MESSAGE_LEN);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.topMargin = px(context, 12);
        root.addView(messageInput, msgLp);

        // Optional contact input
        EditText contactInput = styledInput(context, darkMode,
            vietnamese ? "Tài khoản liên hệ lại (Zalo / Telegram, không bắt buộc)"
                : "Telegram / GitHub handle (optional)",
            1, FeedbackReporter.MAX_CONTACT_LEN);
        contactInput.setSingleLine(true);
        LinearLayout.LayoutParams contactLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        contactLp.topMargin = px(context, 10);
        root.addView(contactInput, contactLp);

        // Attach anonymous log checkbox
        long logBytes = BugLogExport.totalBytes(context);
        String sizeLabel = logBytes < 1024 ? (logBytes + " B") : ((logBytes / 1024) + " KB");
        CheckBox attachLog = new CheckBox(context);
        attachLog.setChecked(true);
        attachLog.setText(vietnamese
            ? "Đính kèm nhật ký lỗi ẩn danh (" + sizeLabel + ")"
            : "Attach anonymous bug log (" + sizeLabel + ")");
        attachLog.setTextColor(darkMode ? 0xFFEAECEF : 0xFF1A1D24);
        attachLog.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        LinearLayout.LayoutParams chkLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chkLp.topMargin = px(context, 10);
        root.addView(attachLog, chkLp);

        TextView privacyNote = ZaloUi.text(context,
            vietnamese ? "Chỉ gửi tên máy, phiên bản và nhật ký kỹ thuật — không chứa nội dung tin nhắn hay SĐT."
                : "Only sends device model, version, and technical logs — never messages or phone numbers.",
            darkMode);
        privacyNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        privacyNote.setTextColor(ZaloUi.secondaryText(darkMode));
        LinearLayout.LayoutParams privLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        privLp.leftMargin = px(context, 4);
        privLp.bottomMargin = px(context, 14);
        root.addView(privacyNote, privLp);

        Runnable refreshTabs = () -> {
            boolean isBug = "bug".equals(selectedType[0]);
            styleTab(context, bugTab, isBug, darkMode);
            styleTab(context, fbTab, !isBug, darkMode);
        };
        bugTab.setOnClickListener(v -> {
            selectedType[0] = "bug";
            attachLog.setChecked(true);
            refreshTabs.run();
        });
        fbTab.setOnClickListener(v -> {
            selectedType[0] = "feedback";
            attachLog.setChecked(false);
            refreshTabs.run();
        });
        refreshTabs.run();

        // Action row
        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView cancel = ZaloUi.button(context, vietnamese ? "Đóng" : "Close", false, darkMode);
        TextView send = ZaloUi.button(context, vietnamese ? "Gửi ngay" : "Send now", true, darkMode);
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        b1.rightMargin = px(context, 6);
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        b2.leftMargin = px(context, 6);
        actions.addView(cancel, b1);
        actions.addView(send, b2);
        root.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        cancel.setOnClickListener(v -> dialog.dismiss());
        send.setOnClickListener(v -> {
            String msg = messageInput.getText().toString().trim();
            if (msg.length() < FeedbackReporter.MIN_MESSAGE_LEN) {
                Toast.makeText(context,
                    vietnamese ? "Vui lòng nhập ít nhất 10 ký tự mô tả."
                        : "Please enter at least 10 characters.",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            send.setEnabled(false);
            cancel.setEnabled(false);
            send.setText(vietnamese ? "Đang gửi..." : "Sending...");
            FeedbackReporter.submit(
                context,
                selectedType[0],
                msg,
                contactInput.getText().toString(),
                attachLog.isChecked(),
                outcome -> {
                    if (outcome.ok) {
                        dialog.dismiss();
                        showSuccess(context, darkMode, vietnamese, outcome);
                    } else {
                        send.setEnabled(true);
                        cancel.setEnabled(true);
                        send.setText(vietnamese ? "Gửi ngay" : "Send now");
                        if (FeedbackReporter.shouldOfferManualFallback(outcome.errorCode)) {
                            showFallbackOptions(
                                context,
                                vietnamese,
                                outcome.errorCode,
                                selectedType[0],
                                msg,
                                contactInput.getText().toString()
                            );
                        } else {
                            Toast.makeText(context, errorMessage(outcome.errorCode, vietnamese), Toast.LENGTH_LONG).show();
                        }
                    }
                }
            );
        });

        ScrollView scroll = new ScrollView(context);
        scroll.addView(root);
        dialog.setContentView(scroll);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - px(context, 36),
                px(context, 360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void showSuccess(Context context, boolean darkMode, boolean vietnamese,
            FeedbackReporter.Outcome outcome) {
        String id = outcome.reportId == null || outcome.reportId.isEmpty() ? "OK" : ("#" + outcome.reportId);
        String body = outcome.duplicate
            ? (vietnamese
                ? "Báo cáo đã được ghi nhận gộp vào lỗi cùng loại (" + id + "). Cảm ơn bạn!"
                : "Report recorded and merged with matching issue (" + id + "). Thank you!")
            : (vietnamese
                ? "Đã gửi thành công! Mã báo cáo: " + id + ". Nhà phát triển đã nhận được thông báo."
                : "Sent successfully! Report ID: " + id + ". The maintainer has been notified.");

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context)
            .setTitle(vietnamese ? "Đã gửi báo cáo" : "Report sent")
            .setMessage(body)
            .setPositiveButton(vietnamese ? "Đóng" : "Close", null);
        if (outcome.issueUrl != null && !outcome.issueUrl.isEmpty()) {
            builder.setNeutralButton(vietnamese ? "Xem báo cáo trực tuyến" : "Open GitHub Issue",
                (d, w) -> Browser.open(context, outcome.issueUrl, Patch.BUG_LOG));
        }
        try {
            builder.show();
        } catch (RuntimeException ignored) {
            Toast.makeText(context, body, Toast.LENGTH_LONG).show();
        }
    }

    private static void showFallbackOptions(
            Context context,
            boolean vietnamese,
            String errorCode,
            String type,
            String message,
            String contact
    ) {
        String body = errorMessage(errorCode, vietnamese) + "\n\n" + (vietnamese
            ? "Bạn có thể mở thẳng trang GitHub Issues đã điền sẵn mô tả, hoặc chia sẻ tệp nhật ký lỗi đã che thông tin riêng tư."
            : "You can open a pre-filled GitHub Issue directly or share the redacted bug log file.");
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context)
            .setTitle(vietnamese ? "Cổng gửi 1 chạm tạm không khả dụng" : "1-tap gateway unavailable")
            .setMessage(body)
            .setPositiveButton(vietnamese ? "Mở GitHub Issues" : "Open GitHub Issue", (d, w) -> {
                String url = FeedbackReporter.buildFallbackIssueUrl(context, type, message, contact);
                Browser.open(context, url, Patch.BUG_LOG);
            })
            .setNeutralButton(vietnamese ? "Chia sẻ tệp log" : "Share redacted log", (d, w) ->
                BugLogExport.share(context, vietnamese, saved -> {
                    if (saved == null) {
                        Toast.makeText(context,
                            vietnamese ? "Không thể xuất tệp nhật ký lỗi." : "Could not export bug log.",
                            Toast.LENGTH_SHORT).show();
                    }
                })
            )
            .setNegativeButton(vietnamese ? "Đóng" : "Close", null);
        try {
            builder.show();
        } catch (RuntimeException ignored) {
            Toast.makeText(context, errorMessage(errorCode, vietnamese), Toast.LENGTH_LONG).show();
        }
    }

    private static String errorMessage(String code, boolean vietnamese) {
        if ("gateway_unavailable".equals(code) || "gateway_not_deployed".equals(code)) {
            return vietnamese
                ? "Cổng gửi 1 chạm trực tuyến hiện đang ngoại tuyến hoặc không phân giải được tên miền."
                : "The 1-tap feedback gateway is currently offline or unreachable.";
        }
        if ("network_timeout".equals(code)) {
            return vietnamese
                ? "Hết thời gian kết nối tới cổng phản hồi."
                : "Timed out connecting to the feedback gateway.";
        }
        if ("rate_limited".equals(code) || "cooldown".equals(code)) {
            return vietnamese ? "Bạn gửi hơi nhanh, vui lòng thử lại sau ít phút."
                : "Rate limit reached. Please try again later.";
        }
        if ("daily_limit".equals(code)) {
            return vietnamese ? "Đã đạt giới hạn 3 báo cáo/ngày."
                : "Daily limit of 3 reports reached.";
        }
        if ("paused".equals(code) || "service_busy".equals(code)) {
            return vietnamese ? "Cổng nhận phản hồi đang tạm nghỉ. Hãy dùng nút Chia sẻ tệp nhật ký lỗi nhé!"
                : "Feedback gateway is temporarily paused. Please use Share log instead.";
        }
        if ("invalid_or_spam_message".equals(code)) {
            return vietnamese ? "Nội dung không hợp lệ hoặc bị bộ lọc chống thư rác chặn."
                : "Message rejected by validation/anti-spam filter.";
        }
        if ("gateway_not_deployed".equals(code)) {
            return vietnamese ? "Cổng tiếp nhận trực tuyến chưa được kích hoạt. Hãy dùng nút Chia sẻ tệp nhật ký lỗi!"
                : "Cloudflare Worker gateway is not deployed yet. Please use Share log.";
        }
        return vietnamese
            ? "Không gửi được (" + code + "). Hãy kiểm tra mạng hoặc dùng nút Chia sẻ tệp nhật ký lỗi."
            : "Could not send (" + code + "). Check network or use Share log.";
    }

    private static TextView pillTab(Context context, String label) {
        TextView view = new TextView(context);
        view.setText(label);
        view.setGravity(Gravity.CENTER);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setPadding(px(context, 10), px(context, 9), px(context, 10), px(context, 9));
        return view;
    }

    private static void styleTab(Context context, TextView tab, boolean active, boolean darkMode) {
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(px(context, 10));
        int accent = ZaloUi.accentColor(darkMode);
        if (active) {
            pill.setColor(accent);
            tab.setTextColor(Color.WHITE);
        } else {
            pill.setColor(ZaloUi.section(context, darkMode));
            tab.setTextColor(ZaloUi.secondaryText(darkMode));
        }
        tab.setBackground(pill);
    }

    private static EditText styledInput(Context context, boolean darkMode, String hint, int minLines, int maxLen) {
        EditText edit = new EditText(context);
        edit.setHint(hint);
        edit.setHintTextColor(ZaloUi.secondaryText(darkMode));
        edit.setTextColor(darkMode ? 0xFFF2F4F8 : 0xFF14181F);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        edit.setGravity(minLines > 1 ? (Gravity.TOP | Gravity.START) : Gravity.CENTER_VERTICAL);
        edit.setMinLines(minLines);
        edit.setMaxLines(minLines > 1 ? 6 : 1);
        edit.setInputType(minLines > 1
            ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
            : InputType.TYPE_CLASS_TEXT);
        edit.setFilters(new InputFilter[] { new InputFilter.LengthFilter(maxLen) });
        edit.setPadding(px(context, 12), px(context, 10), px(context, 12), px(context, 10));
        GradientDrawable box = new GradientDrawable();
        box.setCornerRadius(px(context, 10));
        box.setColor(ZaloUi.section(context, darkMode));
        box.setStroke(px(context, 1), darkMode ? 0xFF2E3440 : 0xFFDCE2EC);
        edit.setBackground(box);
        return edit;
    }

    private static int px(Context context, int dp) {
        return ZaloUi.px(context, dp);
    }
}
