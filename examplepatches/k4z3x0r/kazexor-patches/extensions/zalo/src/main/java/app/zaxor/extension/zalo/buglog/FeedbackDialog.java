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
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.PersistableBundle;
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

        // Live Log Readiness Banner (clearly explains log state & offers 1-tap enable if Bug Log is OFF)
        final LinearLayout logStatusCard = new LinearLayout(context);
        logStatusCard.setOrientation(LinearLayout.VERTICAL);
        logStatusCard.setPadding(px(context, 12), px(context, 10), px(context, 12), px(context, 10));
        LinearLayout.LayoutParams lscLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lscLp.topMargin = px(context, 10);
        root.addView(logStatusCard, lscLp);

        // Quick 3-bullet description tip (shown in Bug mode)
        TextView bugTip = ZaloUi.text(context,
            vietnamese
                ? "M\u1eb9o gi\u00fap Dev s\u1eeda nhanh: (1) B\u1ea5m v\u00e0o \u0111\u00e2u b\u1ecb l\u1ed7i? \u2022 (2) Hi\u1ec7n t\u01b0\u1ee3ng g\u00ec? \u2022 (3) \u0110\u00ednh k\u00e8m log b\u00ean d\u01b0\u1edbi."
                : "Tip for fast fix: (1) What did you tap? \u2022 (2) What happened? \u2022 (3) Keep bug log attached below.",
            darkMode);
        bugTip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        bugTip.setTextColor(ZaloUi.secondaryText(darkMode));
        LinearLayout.LayoutParams tipLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tipLp.topMargin = px(context, 8);
        root.addView(bugTip, tipLp);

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

        Runnable[] refreshLogStatus = new Runnable[1];
        refreshLogStatus[0] = () -> {
            logStatusCard.removeAllViews();
            boolean logOff = ZaxorLog.isAvailable() && ZaxorLog.isOff();
            long bytesNow = BugLogExport.totalBytes(context);
            String szNow = bytesNow < 1024 ? (bytesNow + " B") : ((bytesNow / 1024) + " KB");
            attachLog.setText(vietnamese
                ? "\u0110\u00ednh k\u00e8m nh\u1eadt k\u00fd l\u1ed7i \u1ea9n danh (" + szNow + ")"
                : "Attach anonymous bug log (" + szNow + ")");

            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setCornerRadius(px(context, 10));
            TextView stTitle = ZaloUi.text(context, "", darkMode);
            stTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            stTitle.setTypeface(Typeface.DEFAULT_BOLD);
            TextView stBody = ZaloUi.text(context, "", darkMode);
            stBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            stBody.setTextColor(ZaloUi.secondaryText(darkMode));
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sbLp.topMargin = px(context, 3);

            if (logOff) {
                cardBg.setColor(darkMode ? 0x33F59E0B : 0x1FF59E0B);
                cardBg.setStroke(px(context, 1), 0x88F59E0B);
                stTitle.setTextColor(darkMode ? 0xFFFBBF24 : 0xFFB45309);
                stTitle.setText(vietnamese
                    ? "\u26a0 Nh\u1eadt k\u00fd l\u1ed7i \u0111ang T\u1eaeT (" + szNow + ")"
                    : "\u26a0 Bug Log is currently OFF (" + szNow + ")");
                stBody.setText(vietnamese
                    ? "Thi\u1ebfu log s\u1ebd r\u1ea5t kh\u00f3 t\u00ecm d\u00f2ng code g\u00e2y v\u0103ng/l\u1ed7i. B\u1ea5m b\u1eadt ghi log ngay, g\u00e2y l\u1ea1i l\u1ed7i 1 l\u1ea7n r\u1ed3i quay l\u1ea1i g\u1eedi nh\u00e9!"
                    : "Without logs it's hard to pinpoint crashes. Enable logging below, trigger the bug once, then send!");
                logStatusCard.addView(stTitle);
                logStatusCard.addView(stBody, sbLp);
                TextView enableBtn = ZaloUi.button(context,
                    vietnamese ? "B\u1eadt ghi nh\u1eadt k\u00fd l\u1ed7i ngay (1 ch\u1ea1m)" : "Enable Bug Log Now (1-Tap)",
                    true, darkMode);
                LinearLayout.LayoutParams ebLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ebLp.topMargin = px(context, 8);
                enableBtn.setOnClickListener(ev -> {
                    ZaxorLog.setOff(context, false);
                    attachLog.setChecked(true);
                    Toast.makeText(context,
                        vietnamese ? "\u0110\u00e3 b\u1eadt ghi nh\u1eadt k\u00fd l\u1ed7i! H\u00e3y g\u00e2y l\u1ea1i l\u1ed7i 1 l\u1ea7n r\u1ed3i g\u1eedi nh\u00e9."
                            : "Bug log enabled! Reproduce the issue once, then send.",
                        Toast.LENGTH_LONG).show();
                    refreshLogStatus[0].run();
                });
                logStatusCard.addView(enableBtn, ebLp);
            } else if (bytesNow > 0) {
                cardBg.setColor(darkMode ? 0x2622C55E : 0x1A16A34A);
                cardBg.setStroke(px(context, 1), 0x8022C55E);
                stTitle.setTextColor(darkMode ? 0xFF4ADE80 : 0xFF15803D);
                stTitle.setText(vietnamese
                    ? "\u2713 \u0110\u00e3 s\u1eb5n s\u00e0ng log \u1ea9n danh (" + szNow + ")"
                    : "\u2713 Redacted Bug Log Ready (" + szNow + ")");
                stBody.setText(vietnamese
                    ? "T\u1ef1 \u0111\u1ed9ng g\u1eedi k\u00e8m d\u1ea5u v\u1ebft l\u1ed7i \u0111\u1ec3 Dev s\u1eeda nhanh (cam k\u1ebft che s\u1ea1ch tin nh\u1eafn, S\u0110T, m\u1eadt kh\u1ea9u & token)."
                    : "Automatically attaches technical trace for fast fixes (messages, phone numbers & tokens stripped).");
                logStatusCard.addView(stTitle);
                logStatusCard.addView(stBody, sbLp);
            } else {
                cardBg.setColor(darkMode ? 0x263B82F6 : 0x1A2563EB);
                cardBg.setStroke(px(context, 1), 0x703B82F6);
                stTitle.setTextColor(darkMode ? 0xFF60A5FA : 0xFF1D4ED8);
                stTitle.setText(vietnamese
                    ? "\u24d8 \u0110\u00e3 b\u1eadt ghi log (ch\u01b0a c\u00f3 d\u1eef li\u1ec7u l\u1ed7i m\u1edbi)"
                    : "\u24d8 Bug Log Active (no new error recorded yet)");
                stBody.setText(vietnamese
                    ? "M\u1eb9o: th\u1eed g\u00e2y l\u1ea1i l\u1ed7i 1 l\u1ea7n r\u1ed3i m\u1edf l\u1ea1i b\u1ea3ng n\u00e0y \u0111\u1ec3 k\u00e8m \u0111\u00fang d\u00f2ng l\u1ed7i cho Dev."
                    : "Tip: reproduce the issue once, then reopen this dialog so the exact trace is included.");
                logStatusCard.addView(stTitle);
                logStatusCard.addView(stBody, sbLp);
            }
            logStatusCard.setBackground(cardBg);
        };

        Runnable refreshTabs = () -> {
            boolean isBug = "bug".equals(selectedType[0]);
            styleTab(context, bugTab, isBug, darkMode);
            styleTab(context, fbTab, !isBug, darkMode);
            logStatusCard.setVisibility(isBug ? View.VISIBLE : View.GONE);
            bugTip.setVisibility(isBug ? View.VISIBLE : View.GONE);
        };
        bugTab.setOnClickListener(v -> {
            selectedType[0] = "bug";
            attachLog.setChecked(true);
            refreshTabs.run();
            refreshLogStatus[0].run();
        });
        fbTab.setOnClickListener(v -> {
            selectedType[0] = "feedback";
            attachLog.setChecked(false);
            refreshTabs.run();
        });
        refreshLogStatus[0].run();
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

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                context, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                        app.zaxor.extension.zalo.ui.ZaloUi.auroraPalette(context,
                                app.zaxor.extension.zalo.ui.ZaloUi.isDarkMode(context)).dark))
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
            ? "2 c\u00e1ch g\u1eedi k\u00e8m Log \u0111\u1ec3 Dev s\u1eeda nhanh nh\u1ea5t:\n"
                + "1. B\u1ea5m [Ch\u00e9p Log + M\u1edf GitHub]: h\u1ec7 th\u1ed1ng t\u1ef1 ch\u00e9p log \u1ea9n danh v\u00e0o B\u1ed9 nh\u1edb t\u1ea1m & m\u1edf GitHub \u0111i\u1ec1n s\u1eb5n (ch\u1ec9 c\u1ea7n D\u00e1n / Paste v\u00e0o \u00f4 n\u1ed9i dung).\n"
                + "2. Ho\u1eb7c b\u1ea5m [L\u01b0u & Chia s\u1ebb t\u1ec7p log]: l\u01b0u zaxor-log-*.txt v\u00e0o Download/Zaxor/ \u0111\u1ec3 \u0111\u00ednh k\u00e8m l\u00ean GitHub ho\u1eb7c Telegram."
            : "2 easy ways to send your clean log for a fast fix:\n"
                + "1. Tap [Copy Log + Open GitHub]: copies the redacted log to Clipboard & opens a pre-filled GitHub Issue (just Paste).\n"
                + "2. Or tap [Save & Share Log File]: exports zaxor-log-*.txt to Download/Zaxor/ so you can attach it on GitHub or Telegram.");
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                context, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                        app.zaxor.extension.zalo.ui.ZaloUi.auroraPalette(context,
                                app.zaxor.extension.zalo.ui.ZaloUi.isDarkMode(context)).dark))
            .setTitle(vietnamese ? "G\u1eedi qua GitHub / T\u1ec7p Log (C\u1ed5ng 1 ch\u1ea1m t\u1ea1m ngh\u1ec9)" : "Send via GitHub / Log File")
            .setMessage(body)
            .setPositiveButton(vietnamese ? "Ch\u00e9p Log + M\u1edf GitHub" : "Copy Log + Open GitHub", (d, w) -> {
                String excerpt = "";
                try {
                    BugLogExport.Snapshot snap = BugLogExport.captureForUpload(context, 4000);
                    String combined = (snap.summary != null ? snap.summary : "")
                        + (snap.logText != null && !snap.logText.isEmpty() ? "\n" + snap.logText : "");
                    excerpt = combined.trim();
                    if (!excerpt.isEmpty()) {
                        copySensitiveToClipboard(context, "Zalo Aurora Bug Log", excerpt);
                        Toast.makeText(context,
                            vietnamese ? "\u0110\u00e3 ch\u00e9p log \u1ea9n danh! Khi GitHub m\u1edf ra, ch\u1ec9 c\u1ea7n D\u00e1n (Paste) v\u00e0o b\u00e0i."
                                : "Redacted log copied! Paste it into the GitHub issue box.",
                            Toast.LENGTH_LONG).show();
                    }
                } catch (Throwable ignored) { }
                String url = FeedbackReporter.buildFallbackIssueUrl(context, type, message, contact, excerpt);
                Browser.open(context, url, Patch.BUG_LOG);
            })
            .setNeutralButton(vietnamese ? "L\u01b0u & Chia s\u1ebb t\u1ec7p log" : "Save & Share Log File", (d, w) ->
                BugLogExport.share(context, vietnamese, saved -> {
                    if (saved == null) {
                        Toast.makeText(context,
                            vietnamese ? "Kh\u00f4ng th\u1ec3 xu\u1ea5t t\u1ec7p nh\u1eadt k\u00fd l\u1ed7i." : "Could not export bug log.",
                            Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context,
                            vietnamese ? "\u0110\u00e3 l\u01b0u log t\u1ea1i: " + saved : "Saved log to: " + saved,
                            Toast.LENGTH_LONG).show();
                    }
                })
            )
            .setNegativeButton(vietnamese ? "\u0110\u00f3ng" : "Close", null);
        try {
            builder.show();
        } catch (RuntimeException ignored) {
            Toast.makeText(context, errorMessage(errorCode, vietnamese), Toast.LENGTH_LONG).show();
        }
    }

    private static void copySensitiveToClipboard(Context context, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText(label, text);
            if (Build.VERSION.SDK_INT >= 33) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable ignored) { }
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
