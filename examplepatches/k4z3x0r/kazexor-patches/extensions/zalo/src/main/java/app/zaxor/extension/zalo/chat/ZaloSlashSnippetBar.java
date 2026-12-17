/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Floating non-focusable Quick Reply Slash Snippet suggestion bar attached above Zalo's
 * {@code ChatInputBar} (zero new bytecode hooks — attached right beside {@link ZaloInlineCalcBar}
 * inside {@code RichTextToolbar.onInputBarCreated}) plus full in-app Snippet Manager UI.
 */
public final class ZaloSlashSnippetBar {
    private static final String TAG = "ZaloSlashSnippetBar";
    private static final int ATTACHED_TAG_KEY = 0x7E4E5A41;

    private ZaloSlashSnippetBar() { }

    public static void attach(FrameLayout bar, EditText composer) {
        if (bar == null || composer == null) return;
        try {
            if (Boolean.TRUE.equals(composer.getTag(ATTACHED_TAG_KEY))) return;
            composer.setTag(ATTACHED_TAG_KEY, Boolean.TRUE);
            final Controller ctrl = new Controller(bar, composer);
            composer.addTextChangedListener(ctrl);
            bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) { }
                @Override public void onViewDetachedFromWindow(View v) { ctrl.dismiss(); }
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RICH_TEXT_FORMATTING, TAG, "attach slash snippet bar failed", failure);
        }
    }

    private static final class Controller implements TextWatcher {
        private final FrameLayout bar;
        private final EditText composer;
        private PopupWindow popup;
        private LinearLayout pillContainer;
        private boolean applying;

        Controller(FrameLayout bar, EditText composer) {
            this.bar = bar;
            this.composer = composer;
        }

        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

        @Override
        public void afterTextChanged(Editable s) {
            if (applying) return;
            try {
                if (s == null || s.length() == 0) {
                    dismiss();
                    return;
                }
                int cursor = composer.getSelectionStart();
                if (cursor <= 0 || cursor > s.length()) {
                    dismiss();
                    return;
                }
                // Fast-path check before touching SharedPreferences
                ZaloSlashSnippets.ActiveToken token = ZaloSlashSnippets.detectSlashQuery(s, cursor);
                if (token == null) {
                    dismiss();
                    return;
                }
                Context ctx = bar.getContext();
                if (!ZaloSlashSnippets.isEnabled(ctx)) {
                    dismiss();
                    return;
                }
                boolean vi = ZaloEnv.isVietnamese(Patch.RICH_TEXT_FORMATTING, ctx);
                List<ZaloSlashSnippets.Snippet> matches = ZaloSlashSnippets.matchSnippets(
                    ZaloSlashSnippets.load(ctx, vi), token.query, 6);
                if (matches.isEmpty()) {
                    dismiss();
                    return;
                }
                showSuggestions(ctx, vi, token, matches);
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.RICH_TEXT_FORMATTING, TAG, "slash detect failed", failure);
                dismiss();
            }
        }

        private void showSuggestions(Context ctx, boolean vi, ZaloSlashSnippets.ActiveToken token,
                List<ZaloSlashSnippets.Snippet> matches) {
            if (!bar.isAttachedToWindow()) return;
            boolean dark = ZaloUi.isDarkMode(ctx, bar);
            if (popup == null) {
                HorizontalScrollView hsv = new HorizontalScrollView(ctx);
                hsv.setHorizontalScrollBarEnabled(false);
                hsv.setPadding(ZaloUi.px(ctx, 8), ZaloUi.px(ctx, 4), ZaloUi.px(ctx, 8), ZaloUi.px(ctx, 4));
                pillContainer = new LinearLayout(ctx);
                pillContainer.setOrientation(LinearLayout.HORIZONTAL);
                pillContainer.setGravity(Gravity.CENTER_VERTICAL);
                hsv.addView(pillContainer);

                popup = new PopupWindow(hsv, ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, false);
                popup.setFocusable(false);
                popup.setTouchable(true);
                popup.setOutsideTouchable(false);
                popup.setBackgroundDrawable(new ColorDrawable(0x00000000));
                popup.setElevation(ZaloUi.px(ctx, 6));
            }
            pillContainer.removeAllViews();
            int bgColor = dark ? 0xEE182232 : 0xF5FFFFFF;
            int strokeColor = dark ? 0xFF334155 : 0xFFCBD5E1;
            int textColor = dark ? 0xFFE2E8F0 : 0xFF0F172A;
            int accentColor = dark ? 0xFF60A5FA : 0xFF0068FF;

            for (ZaloSlashSnippets.Snippet snip : matches) {
                TextView pill = new TextView(ctx);
                String preview = snip.body.replace('\n', ' ');
                if (preview.length() > 26) preview = preview.substring(0, 26) + "…";
                pill.setText(snip.slashTrigger() + "  ·  " + preview);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setTextColor(textColor);
                pill.setSingleLine(true);
                pill.setEllipsize(TextUtils.TruncateAt.END);
                pill.setPadding(ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 7), ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 7));

                GradientDrawable pillBg = new GradientDrawable();
                pillBg.setCornerRadius(ZaloUi.px(ctx, 18));
                pillBg.setColor(bgColor);
                pillBg.setStroke(Math.max(1, ZaloUi.px(ctx, 1)), strokeColor);
                pill.setBackground(pillBg);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMarginEnd(ZaloUi.px(ctx, 6));
                pill.setOnClickListener(v -> applySnippet(token, snip, vi));
                pillContainer.addView(pill, lp);
            }

            // Tiny accent hint chip for quick manager access
            TextView hint = new TextView(ctx);
            hint.setText(vi ? "✎ Sửa" : "✎ Edit");
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            hint.setTypeface(Typeface.DEFAULT_BOLD);
            hint.setTextColor(accentColor);
            hint.setPadding(ZaloUi.px(ctx, 10), ZaloUi.px(ctx, 7), ZaloUi.px(ctx, 10), ZaloUi.px(ctx, 7));
            GradientDrawable hintBg = new GradientDrawable();
            hintBg.setCornerRadius(ZaloUi.px(ctx, 18));
            hintBg.setColor(bgColor);
            hintBg.setStroke(Math.max(1, ZaloUi.px(ctx, 1)), accentColor);
            hint.setBackground(hintBg);
            hint.setOnClickListener(v -> {
                dismiss();
                showManagerDialog(ctx, dark, vi);
            });
            pillContainer.addView(hint);

            int[] loc = new int[2];
            bar.getLocationInWindow(loc);
            int yOff = Math.max(ZaloUi.px(ctx, 48), loc[1] - ZaloUi.px(ctx, 48));
            int maxW = Math.max(ZaloUi.px(ctx, 200), ctx.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(ctx, 16));
            popup.setWidth(maxW);
            if (!popup.isShowing()) {
                popup.showAtLocation(bar, Gravity.TOP | Gravity.START, ZaloUi.px(ctx, 8), yOff);
            } else {
                popup.update(ZaloUi.px(ctx, 8), yOff, maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        }

        private void applySnippet(ZaloSlashSnippets.ActiveToken token, ZaloSlashSnippets.Snippet snip, boolean vi) {
            try {
                Editable editable = composer.getText();
                if (editable == null) return;
                int start = Math.max(0, Math.min(token.start, editable.length()));
                int end = Math.max(start, Math.min(token.end, editable.length()));
                String expanded = ZaloSlashSnippets.expandVariables(
                    snip.body, System.currentTimeMillis(), TimeZone.getDefault(), vi);
                applying = true;
                editable.replace(start, end, expanded);
                composer.setSelection(Math.min(start + expanded.length(), editable.length()));
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.RICH_TEXT_FORMATTING, TAG, "apply slash snippet failed", failure);
            } finally {
                applying = false;
                dismiss();
            }
        }

        void dismiss() {
            try {
                if (popup != null && popup.isShowing()) {
                    popup.dismiss();
                }
            } catch (Throwable ignored) { }
        }
    }

    /** Full-screen Zaxor Settings page for adding, editing, deleting, or resetting slash snippets. */
    public static void showManagerDialog(Context context, boolean darkMode, boolean vi) {
        if (context == null) return;
        Dialog page = ZaloUi.page(context, vi ? "Mẫu trả lời nhanh (/lenh)" : "Quick Reply Slash Snippets", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        if (list == null) return;

        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            list.removeAllViews();
            List<ZaloSlashSnippets.Snippet> items = new ArrayList<>(ZaloSlashSnippets.load(context, vi));

            TextView intro = new TextView(context);
            intro.setText(vi
                ? "Gõ /stk, /dc, /baogia... ngay trong ô chat để chèn mẫu 1 chạm. Hỗ trợ biến động: {ngay}, {gio}, {thu}, {nam}."
                : "Type /bank, /addr, /quote... in any chat box for 1-tap insertion. Dynamic variables: {ngay}, {gio}, {thu}, {nam}.");
            intro.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            intro.setTextColor(ZaloUi.secondaryText(darkMode));
            intro.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 10), ZaloUi.px(context, 16), ZaloUi.px(context, 10));
            list.addView(intro);

            ZaloUi.addGroup(list, context,
                (vi ? "Danh sách mẫu (" : "Saved snippets (") + items.size() + ")", darkMode);

            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setBackgroundColor(ZaloUi.surface(context, darkMode));
            box.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 8), ZaloUi.px(context, 14), ZaloUi.px(context, 12));

            for (int i = 0; i < items.size(); i++) {
                final int idx = i;
                final ZaloSlashSnippets.Snippet s = items.get(i);
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.VERTICAL);
                GradientDrawable card = new GradientDrawable();
                card.setCornerRadius(ZaloUi.px(context, 12));
                card.setColor(darkMode ? 0xFF1E2634 : 0xFFF1F5F9);
                row.setBackground(card);
                row.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 10), ZaloUi.px(context, 12), ZaloUi.px(context, 10));

                LinearLayout top = new LinearLayout(context);
                top.setOrientation(LinearLayout.HORIZONTAL);
                top.setGravity(Gravity.CENTER_VERTICAL);

                TextView trig = new TextView(context);
                trig.setText(s.slashTrigger());
                trig.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                trig.setTypeface(Typeface.DEFAULT_BOLD);
                trig.setTextColor(darkMode ? 0xFF60A5FA : 0xFF0068FF);
                top.addView(trig, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView editBtn = new TextView(context);
                editBtn.setText(vi ? "Sửa" : "Edit");
                editBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                editBtn.setTypeface(Typeface.DEFAULT_BOLD);
                editBtn.setTextColor(darkMode ? 0xFF93C5FD : 0xFF2563EB);
                editBtn.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 4), ZaloUi.px(context, 10), ZaloUi.px(context, 4));
                editBtn.setOnClickListener(v -> showEditDialog(context, vi, s, updated -> {
                    items.set(idx, updated);
                    ZaloSlashSnippets.save(context, items);
                    rebuild[0].run();
                }));
                top.addView(editBtn);

                TextView delBtn = new TextView(context);
                delBtn.setText(vi ? "Xóa" : "Delete");
                delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                delBtn.setTypeface(Typeface.DEFAULT_BOLD);
                delBtn.setTextColor(0xFFEF4444);
                delBtn.setPadding(ZaloUi.px(context, 8), ZaloUi.px(context, 4), ZaloUi.px(context, 4), ZaloUi.px(context, 4));
                delBtn.setOnClickListener(v -> {
                    items.remove(idx);
                    ZaloSlashSnippets.save(context, items);
                    rebuild[0].run();
                });
                top.addView(delBtn);
                row.addView(top);

                TextView body = new TextView(context);
                body.setText(s.body);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                body.setTextColor(ZaloUi.secondaryText(darkMode));
                body.setMaxLines(3);
                body.setEllipsize(TextUtils.TruncateAt.END);
                body.setPadding(0, ZaloUi.px(context, 4), 0, 0);
                row.addView(body);

                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = ZaloUi.px(context, 8);
                box.addView(row, rlp);
            }

            LinearLayout actions = new LinearLayout(context);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setPadding(0, ZaloUi.px(context, 4), 0, 0);

            TextView addBtn = new TextView(context);
            addBtn.setText(vi ? "+ Thêm mẫu mới" : "+ Add snippet");
            addBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            addBtn.setTypeface(Typeface.DEFAULT_BOLD);
            addBtn.setTextColor(0xFFFFFFFF);
            addBtn.setGravity(Gravity.CENTER);
            addBtn.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10), ZaloUi.px(context, 14), ZaloUi.px(context, 10));
            GradientDrawable addBg = new GradientDrawable();
            addBg.setCornerRadius(ZaloUi.px(context, 10));
            addBg.setColor(0xFF0068FF);
            addBtn.setBackground(addBg);
            addBtn.setOnClickListener(v -> showEditDialog(context, vi, null, created -> {
                items.add(created);
                ZaloSlashSnippets.save(context, items);
                rebuild[0].run();
            }));
            LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            addLp.setMarginEnd(ZaloUi.px(context, 8));
            actions.addView(addBtn, addLp);

            TextView resetBtn = new TextView(context);
            resetBtn.setText(vi ? "Mặc định" : "Reset");
            resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
            resetBtn.setTextColor(darkMode ? 0xFFCBD5E1 : 0xFF334155);
            resetBtn.setGravity(Gravity.CENTER);
            resetBtn.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10), ZaloUi.px(context, 14), ZaloUi.px(context, 10));
            GradientDrawable resetBg = new GradientDrawable();
            resetBg.setCornerRadius(ZaloUi.px(context, 10));
            resetBg.setColor(darkMode ? 0xFF283244 : 0xFFE2E8F0);
            resetBtn.setBackground(resetBg);
            resetBtn.setOnClickListener(v -> {
                ZaloSlashSnippets.save(context, ZaloSlashSnippets.defaults(vi));
                rebuild[0].run();
            });
            actions.addView(resetBtn);

            box.addView(actions);
            list.addView(box);
        };

        rebuild[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    private interface SnippetCallback {
        void onSave(ZaloSlashSnippets.Snippet snippet);
    }

    private static void showEditDialog(Context ctx, boolean vi, ZaloSlashSnippets.Snippet existing, SnippetCallback cb) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(ctx, 20), ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 20), ZaloUi.px(ctx, 8));

        EditText triggerEt = new EditText(ctx);
        triggerEt.setHint(vi ? "Từ khóa (VD: stk, dc, baogia)" : "Shortcut (e.g. bank, addr)");
        triggerEt.setSingleLine(true);
        if (existing != null) triggerEt.setText(existing.trigger);
        box.addView(triggerEt);

        EditText bodyEt = new EditText(ctx);
        bodyEt.setHint(vi ? "Nội dung mẫu (hỗ trợ {ngay}, {gio}, {thu}, {nam})"
            : "Snippet body (supports {ngay}, {gio}, {thu}, {nam})");
        bodyEt.setMinLines(3);
        bodyEt.setMaxLines(6);
        if (existing != null) bodyEt.setText(existing.body);
        box.addView(bodyEt);

        new AlertDialog.Builder(ctx, app.zaxor.extension.zalo.ui.ZaloUi.dialogTheme(
                app.zaxor.extension.zalo.ui.ZaloUi.isDarkMode(ctx)))
            .setTitle(existing == null
                ? (vi ? "Thêm mẫu trả lời nhanh" : "Add quick reply snippet")
                : (vi ? "Sửa mẫu " + existing.slashTrigger() : "Edit " + existing.slashTrigger()))
            .setView(box)
            .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                String t = ZaloSlashSnippets.normalizeTrigger(triggerEt.getText().toString());
                String b = ZaloSlashSnippets.sanitizeBody(bodyEt.getText().toString());
                if (t.isEmpty() || b.isEmpty()) {
                    Toast.makeText(ctx,
                        vi ? "Vui lòng nhập từ khóa (chữ/số) và nội dung mẫu" : "Please enter shortcut and body",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                cb.onSave(new ZaloSlashSnippets.Snippet(t, b));
            })
            .setNegativeButton(vi ? "Hủy" : "Cancel", null)
            .show();
    }
}
