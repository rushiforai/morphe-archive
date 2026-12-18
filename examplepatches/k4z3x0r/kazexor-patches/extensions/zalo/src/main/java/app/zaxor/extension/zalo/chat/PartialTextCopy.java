/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.PersistableBundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Replaces Zalo's all-or-nothing Copy message action with a selectable text sheet when enabled in
 * Zaxor Settings, allowing users to highlight and copy just an OTP, account number, phone number,
 * or specific paragraph—plus a 1-tap "Copy all" button.
 */
public final class PartialTextCopy {
    private PartialTextCopy() { }

    private static final String TAG = "PartialTextCopy";
    private static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";
    private static final ThreadLocal<String> PENDING_TEXT = new ThreadLocal<>();

    public static void capturePendingText(String text) {
        PENDING_TEXT.set(text);
    }

    public static boolean tryShowCaptured(Context context) {
        String text = PENDING_TEXT.get();
        PENDING_TEXT.remove();
        return tryShow(context, text);
    }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.PARTIAL_TEXT_COPY, false);
    }

    /** Pure gate for unit tests: skips blank text and raw internal JSON wire payloads. */
    public static boolean isSelectableCandidate(boolean enabled, String text) {
        if (!enabled || text == null) return false;
        String trimmed = text.trim();
        if (trimmed.isEmpty() || looksLikeWireJson(trimmed)) return false;
        return true;
    }

    private static boolean looksLikeWireJson(String trimmed) {
        if (trimmed.length() < 4) return false;
        char first = trimmed.charAt(0);
        char last = trimmed.charAt(trimmed.length() - 1);
        return ((first == '{' && last == '}') || (first == '[' && last == ']'))
            && trimmed.contains("\":");
    }

    /**
     * Hooked at entry of Zalo's message Copy handler. Returns true when the selectable copy dialog
     * was presented (skipping Zalo's default immediate copy), or false to fall through unchanged.
     */
    public static boolean tryShow(Context context, String text) {
        try {
            if (context == null || !isSelectableCandidate(isEnabled(context), text)) return false;
            Activity activity = ZaloEnv.activityOf(context);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;

            boolean darkMode = ZaloUi.isDarkMode(activity, activity.getWindow() == null ? null : activity.getWindow().getDecorView());
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.SELECTABLE_PARTIAL_TEXT_COPY, activity);

            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
                ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(ZaloUi.dialogColor(activity, darkMode));
            bg.setCornerRadius(ZaloUi.px(activity, 16));
            box.setBackground(bg);

            TextView title = ZaloUi.text(activity,
                vietnamese ? "Chọn đoạn văn bản để sao chép" : "Select text to copy", darkMode);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            box.addView(title);

            TextView hint = ZaloUi.text(activity,
                vietnamese
                    ? "Nhấn giữ vào chữ bên dưới để bôi đen đoạn cần lấy"
                    : "Long-press text below to highlight any portion",
                darkMode);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            hint.setTextColor(ZaloUi.secondaryText(darkMode));
            LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hintLp.topMargin = ZaloUi.px(activity, 4);
            hintLp.bottomMargin = ZaloUi.px(activity, 12);
            box.addView(hint, hintLp);

            int maxHeight = Math.max(ZaloUi.px(activity, 220),
                (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.45f));
            ScrollView scroll = new ScrollView(activity) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    super.onMeasure(widthMeasureSpec,
                        View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST));
                }
            };
            GradientDrawable textBg = new GradientDrawable();
            textBg.setColor(darkMode ? 0xFF1F2228 : 0xFFF3F5F8);
            textBg.setCornerRadius(ZaloUi.px(activity, 12));
            scroll.setBackground(textBg);
            scroll.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
                ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));

            TextView body = new TextView(activity) {
                @Override
                public boolean onTextContextMenuItem(int id) {
                    if (id == android.R.id.copy) {
                        int start = getSelectionStart();
                        int end = getSelectionEnd();
                        CharSequence src = getText();
                        if (src != null && start >= 0 && end >= 0 && start != end) {
                            String selected = src.subSequence(Math.min(start, end), Math.max(start, end)).toString();
                            copySensitive(activity, selected);
                            clearFocus();
                            Toast.makeText(activity,
                                vietnamese ? "Đã sao chép đoạn đã chọn" : "Copied selected text",
                                Toast.LENGTH_SHORT).show();
                            return true;
                        }
                    }
                    return super.onTextContextMenuItem(id);
                }
            };
            body.setText(text);
            body.setTextColor(ZaloUi.primaryText(activity, darkMode));
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            body.setLineSpacing(0f, 1.28f);
            body.setTextIsSelectable(true);
            scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            box.addView(scroll, scrollLp);

            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            actionsLp.topMargin = ZaloUi.px(activity, 14);

            TextView closeBtn = ZaloUi.text(activity, vietnamese ? "Đóng" : "Close", darkMode);
            closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
            closeBtn.setTextColor(ZaloUi.secondaryText(darkMode));
            closeBtn.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
                ZaloUi.px(activity, 14), ZaloUi.px(activity, 10));
            closeBtn.setOnClickListener(v -> dialog.dismiss());
            actions.addView(closeBtn);

            TextView copyAllBtn = ZaloUi.text(activity, vietnamese ? "Sao chép tất cả" : "Copy all", darkMode);
            copyAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            copyAllBtn.setTypeface(Typeface.DEFAULT_BOLD);
            copyAllBtn.setTextColor(ZaloUi.accentColor(darkMode));
            copyAllBtn.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
                ZaloUi.px(activity, 10), ZaloUi.px(activity, 10));
            copyAllBtn.setOnClickListener(v -> {
                copySensitive(activity, text);
                Toast.makeText(activity,
                    vietnamese ? "Đã sao chép toàn bộ tin nhắn" : "Copied entire message",
                    Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
            actions.addView(copyAllBtn);
            box.addView(actions, actionsLp);

            dialog.setContentView(box);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
                dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            dialog.show();
            ZaxorLog.i(Patch.SELECTABLE_PARTIAL_TEXT_COPY, TAG, "opened selectable copy dialog len=" + text.length());
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.SELECTABLE_PARTIAL_TEXT_COPY, TAG, "tryShow failed", failure);
            return false;
        }
    }

    private static void copySensitive(Context context, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText("ZaxorCopy", text);
            if (Build.VERSION.SDK_INT >= 33) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean(EXTRA_IS_SENSITIVE, true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.SELECTABLE_PARTIAL_TEXT_COPY, TAG, "copySensitive failed", failure);
        }
    }
}
