/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloInlineCalcBar.java
// Java / Android API 26+ / Non-focusable Floating Aurora Glass Inline Calculator Pill for Zalo ChatInputBar

package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Lightweight, non-focusable floating inline Vietnamese money calculator pill anchored above
 * Zalo's {@code ChatInputBar}. Zero overhead during normal typing (instant early-exit when no
 * {@code '='} character exists), never steals keyboard focus, and auto-dismisses on detach.
 */
public final class ZaloInlineCalcBar {

    private static final String TAG = "ZaloInlineCalcBar";
    private static final int ATTACH_TAG_KEY = 0x7E4E5C01;

    private ZaloInlineCalcBar() { }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.INLINE_CHAT_CALC, true);
    }

    /** Attaches the inline calculator watcher once to a Zalo chat composer {@link EditText}. */
    public static void attach(FrameLayout bar, EditText edit) {
        if (bar == null || edit == null) return;
        try {
            if (edit.getTag(ATTACH_TAG_KEY) != null) return;
            Holder holder = new Holder(bar, edit);
            edit.setTag(ATTACH_TAG_KEY, holder);
            edit.addTextChangedListener(holder);
            edit.addOnAttachStateChangeListener(holder);
        } catch (Throwable t) {
            ZaxorLog.swallowedOnce(Patch.RICH_TEXT_FORMATTING, TAG, "inline calc attach failed", t);
        }
    }

    private static final class Holder implements TextWatcher, View.OnAttachStateChangeListener {
        private final FrameLayout bar;
        private final EditText edit;
        private PopupWindow popup;
        private TextView resultBtn;
        private TextView eqBtn;
        private TextView qrBtn;
        private ZaloInlineCalculator.EvalResult current;
        private boolean mutating;

        Holder(FrameLayout bar, EditText edit) {
            this.bar = bar;
            this.edit = edit;
        }

        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

        @Override
        public void afterTextChanged(Editable s) {
            if (mutating) return;
            if (s == null || s.length() < 3) {
                dismiss();
                return;
            }
            // Fast O(N) character scan avoiding String allocation when no '=' is present
            boolean hasEq = false;
            for (int i = s.length() - 1; i >= 0; i--) {
                if (s.charAt(i) == '=') {
                    hasEq = true;
                    break;
                }
            }
            if (!hasEq) {
                dismiss();
                return;
            }
            Context ctx = edit.getContext();
            if (!isEnabled(ctx)) {
                dismiss();
                return;
            }
            ZaloInlineCalculator.EvalResult res = ZaloInlineCalculator.evaluateInput(s.toString());
            if (res == null) {
                dismiss();
                return;
            }
            current = res;
            showOrUpdate(res);
        }

        private void showOrUpdate(ZaloInlineCalculator.EvalResult res) {
            if (!edit.isAttachedToWindow() || edit.getWindowToken() == null) return;
            Context ctx = edit.getContext();
            boolean vi = ZaloEnv.isVietnamese(Patch.RICH_TEXT_FORMATTING, ctx);
            boolean dark = ZaloUi.isDarkMode(ctx, bar);

            if (popup == null) {
                AuroraTokens.AuroraPalette palette = ZaloUi.auroraPalette(ctx, dark);
                LinearLayout pill = new LinearLayout(ctx);
                pill.setOrientation(LinearLayout.HORIZONTAL);
                pill.setGravity(Gravity.CENTER_VERTICAL);
                pill.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(dark ? 0xF2151C2C : 0xF5FFFFFF);
                bg.setCornerRadius(dp(ctx, 18));
                bg.setStroke(Math.max(1, dp(ctx, 1)), dark ? 0x6638BDF8 : 0x440EA5E9);
                pill.setBackground(bg);
                pill.setElevation(dp(ctx, 6));

                resultBtn = makeChip(ctx, "", 0xFF10B981, Color.WHITE);
                resultBtn.setOnClickListener(v -> applyReplacement(false));

                eqBtn = makeChip(ctx, vi ? "K\u00e8m ph\u00e9p t\u00ednh" : "Keep expr",
                    palette.cardElevated, palette.textPrimary);
                eqBtn.setOnClickListener(v -> applyReplacement(true));

                qrBtn = makeChip(ctx, "VietQR", 0xFF0EA5E9, Color.WHITE);
                qrBtn.setOnClickListener(v -> launchQuickQr());

                LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp1.setMarginEnd(dp(ctx, 6));
                pill.addView(resultBtn, lp1);

                LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp2.setMarginEnd(dp(ctx, 6));
                pill.addView(eqBtn, lp2);

                pill.addView(qrBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                popup = new PopupWindow(pill, ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, false);
                popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                popup.setOutsideTouchable(false);
                popup.setFocusable(false);
                popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);
            }

            resultBtn.setText("= " + res.formatted);
            qrBtn.setVisibility(res.amountVnd >= 1000L ? View.VISIBLE : View.GONE);

            View content = popup.getContentView();
            content.measure(
                View.MeasureSpec.makeMeasureSpec(bar.getWidth() > 0 ? bar.getWidth() : 1080, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(dp(ctx, 80), View.MeasureSpec.AT_MOST));
            int popH = content.getMeasuredHeight();
            int popW = content.getMeasuredWidth();

            int[] loc = new int[2];
            bar.getLocationInWindow(loc);
            int x = loc[0] + dp(ctx, 10);
            int y = Math.max(dp(ctx, 24), loc[1] - popH - dp(ctx, 6));

            try {
                if (!popup.isShowing()) {
                    popup.showAtLocation(bar, Gravity.TOP | Gravity.START, x, y);
                } else {
                    popup.update(x, y, popW, popH);
                }
            } catch (Throwable ignored) {
                dismiss();
            }
        }

        private void applyReplacement(boolean withEquation) {
            ZaloInlineCalculator.EvalResult res = current;
            if (res == null) return;
            Editable ed = edit.getText();
            if (ed == null) return;
            String orig = ed.toString();
            String updated = withEquation ? res.applyWithEquation(orig) : res.applyResultOnly(orig);
            mutating = true;
            try {
                ed.replace(0, ed.length(), updated);
                int caret = Math.min(updated.length(),
                    res.triggerStart + (withEquation
                        ? (res.rawExpression.length() + 3 + res.formatted.length())
                        : res.formatted.length()));
                edit.setSelection(caret);
            } finally {
                mutating = false;
            }
            dismiss();
        }

        private void launchQuickQr() {
            ZaloInlineCalculator.EvalResult res = current;
            if (res == null || res.amountVnd < 1000L) return;
            Activity act = findActivity(edit.getContext());
            if (act == null) return;
            long amt = res.amountVnd;
            dismiss();
            ZaloVietQrStudio.openQuickAmount(act, amt, "");
        }

        private void dismiss() {
            current = null;
            if (popup != null) {
                try {
                    if (popup.isShowing()) popup.dismiss();
                } catch (Throwable ignored) { }
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) { }

        @Override
        public void onViewDetachedFromWindow(View v) {
            dismiss();
        }
    }

    private static TextView makeChip(Context ctx, String text, int bgColor, int textColor) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.8f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setSingleLine(true);
        tv.setPadding(dp(ctx, 11), dp(ctx, 6), dp(ctx, 11), dp(ctx, 6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(ctx, 12));
        tv.setBackground(bg);
        tv.setClickable(true);
        return tv;
    }

    private static Activity findActivity(Context ctx) {
        Context c = ctx;
        int guard = 0;
        while (c instanceof ContextWrapper && guard++ < 10) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return c instanceof Activity ? (Activity) c : null;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
