/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.provider.Settings;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Categorized Aurora X0R Unicode emoji reaction studio with category filter pills, per-device
 * JSON-backed Recents bar, 120+ curated emojis, and validated free-form Unicode emoji input
 * (supporting skin tones, ZWJ sequences, regional flags, and keycap emojis).
 */
public final class EmojiReactionDialog {
    private static final int MAX_RECENTS = 18;
    private static final int MAX_EMOJI_UTF16 = 16;
    private static final int GRID_COLUMNS = 6;
    private static final int ALL_TAB = 1;
    /** Barely-there veil so the chat behind stays bright and readable; the theme default (0.6) buried it. */
    private static final float DIM_AMOUNT = 0.1f;

    public interface Callback {
        void onEmojiPicked(String emoji);
    }

    private static final class Category {
        final String labelVi;
        final String labelEn;
        final String[] emojis;

        Category(String labelVi, String labelEn, String[] emojis) {
            this.labelVi = labelVi;
            this.labelEn = labelEn;
            this.emojis = emojis;
        }
    }

    private static final Category[] CATEGORIES = {
        new Category("🔥 Phổ biến", "🔥 Popular", new String[] {
            "🔥", "💀", "😭", "🤣", "🥹", "😍", "🤩", "😎", "🥳", "🤯", "🫡", "🫶",
            "❤️", "💔", "💯", "✨", "⚡", "🎉", "🏆", "👑", "💎", "🌹", "🍀", "👀"
        }),
        new Category("😂 Biểu cảm", "😂 Faces", new String[] {
            "😂", "😊", "😇", "😉", "😏", "😒", "🙄", "😬", "😱", "😡", "🤬", "🤡",
            "🥺", "🫠", "🤭", "🤫", "🤔", "😴", "🤢", "🥶", "🥵", "😈", "👻", "👽"
        }),
        new Category("❤️ Tình cảm", "❤️ Hearts", new String[] {
            "❤️", "🩷", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "❤️‍🔥", "❤️‍🩹", "💖",
            "💘", "💝", "💞", "💕", "💋", "🥰", "😘", "🤗", "🫂", "💐", "🌷", "🌸"
        }),
        new Category("👍 Cử chỉ", "👍 Hands", new String[] {
            "👍", "👎", "👏", "🙌", "🤝", "🙏", "💪", "✌️", "👌", "🤌", "🫰", "🤙",
            "👋", "🫶", "👊", "✊", "🤞", "🤟", "🤘", "🫵", "👀", "🧠", "💃", "🕺"
        }),
        new Category("🐾 Đáng yêu", "🐾 Animals", new String[] {
            "🐱", "🐶", "🦊", "🐼", "🐨", "🐻", "🐸", "🐵", "🦄", "🦋", "🐉", "🦖",
            "🐧", "🐥", "🦆", "🦉", "🐝", "🐙", "🦈", "🐳", "🐢", "🐇", "🐹", "🦦"
        }),
        new Category("☕ Ăn & Chill", "☕ Food & Fun", new String[] {
            "☕", "🧋", "🍺", "🥂", "🍷", "🍕", "🍜", "🍣", "🍔", "🍟", "🎂", "🍰",
            "🍓", "🍉", "🍑", "🥑", "🚀", "🚗", "✈️", "🎵", "🎮", "⚽", "🎯", "🇻🇳"
        })
    };

    private EmojiReactionDialog() { }

    /** Pure helper to record a newly used emoji at the front of the bounded JSON recents array. */
    public static String prependRecent(String existingStored, String emoji) {
        String clean = sanitizeSingleEmoji(emoji);
        if (clean.isEmpty()) return existingStored == null ? "" : existingStored;
        List<String> list = parseRecents(existingStored);
        list.remove(clean);
        list.add(0, clean);
        while (list.size() > MAX_RECENTS) list.remove(list.size() - 1);
        return SimpleJson.stringify(list);
    }

    /** Parses JSON-array recents (with graceful fallback for legacy comma-separated lists). */
    public static List<String> parseRecents(String stored) {
        List<String> out = new ArrayList<>();
        if (stored == null) return out;
        String trimmed = stored.trim();
        if (trimmed.isEmpty()) return out;
        if (trimmed.startsWith("[")) {
            try {
                List<Object> arr = SimpleJson.parseArray(trimmed);
                for (Object elem : arr) {
                    if (!(elem instanceof String)) continue;
                    String clean = sanitizeSingleEmoji((String) elem);
                    if (!clean.isEmpty() && !out.contains(clean)) {
                        out.add(clean);
                        if (out.size() >= MAX_RECENTS) break;
                    }
                }
                return out;
            } catch (SimpleJson.ParseException ignored) {
                return out;
            }
        }
        for (String part : trimmed.split(",")) {
            String clean = sanitizeSingleEmoji(part);
            if (!clean.isEmpty() && !out.contains(clean)) {
                out.add(clean);
                if (out.size() >= MAX_RECENTS) break;
            }
        }
        return out;
    }

    /**
     * Validates and bounds a single Unicode emoji cluster (<= 16 UTF-16 units), rejecting plain
     * ASCII text, commas, Bidi/format overrides, and dangling ZWJ sequences.
     */
    public static String sanitizeSingleEmoji(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        boolean hasEmojiSymbol = false;
        int i = 0;
        while (i < trimmed.length()) {
            int cp = trimmed.codePointAt(i);
            int charCount = Character.charCount(cp);
            i += charCount;
            if (Character.isISOControl(cp) || Character.isWhitespace(cp)) break;
            if (cp == ',' || isDisallowedFormatOrBidi(cp)) return "";
            if ((cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z')) return "";
            if (sb.length() + charCount > MAX_EMOJI_UTF16) break;
            sb.appendCodePoint(cp);
            int type = Character.getType(cp);
            if (type == Character.OTHER_SYMBOL
                    || type == Character.MODIFIER_SYMBOL
                    || cp == 0x20E3
                    // Emoji presentation selector: ↔️ ‼️ ℹ️ are emojis even though their base isn't a symbol.
                    || cp == 0xFE0F
                    // ◽ ◾ default to emoji presentation but are math symbols (Sm) in Unicode.
                    || cp == 0x25FD || cp == 0x25FE
                    || (cp >= 0x1F1E6 && cp <= 0x1F1FF)
                    // Emoji blocks: newer emojis are still UNASSIGNED in older runtimes' tables.
                    || (cp >= 0x1F000 && cp <= 0x1FAFF)) {
                hasEmojiSymbol = true;
            }
        }
        while (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\u200D') {
            sb.setLength(sb.length() - 1);
        }
        return hasEmojiSymbol ? sb.toString() : "";
    }

    private static boolean isDisallowedFormatOrBidi(int cp) {
        if (cp == 0x200D || cp == 0xFE0F || cp == 0xFE0E) return false; // ZWJ & variation selectors
        if (cp == 0x061C || cp == 0xFEFF) return true;
        if (cp >= 0x200B && cp <= 0x200F) return true;
        if (cp == 0x2028 || cp == 0x2029) return true;
        if (cp >= 0x202A && cp <= 0x202E) return true;
        if (cp >= 0x2060 && cp <= 0x206F) return true;
        return cp >= 0xE0000 && cp <= 0xE007F;
    }

    static Activity resolveHostActivity(Context context) {
        Context cur = context;
        for (int i = 0; i < 8 && cur instanceof ContextWrapper; i++) {
            if (cur instanceof Activity) {
                Activity act = (Activity) cur;
                return (!act.isFinishing() && !act.isDestroyed()) ? act : null;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return null;
    }

    /** The sheet is fully opaque, so chat text never bleeds under the emojis (issue #252). */
    public static int resolveDialogRootBackgroundColor(int surfaceColor) {
        return surfaceColor | 0xFF000000;
    }

    public static void show(Context context, boolean darkMode, boolean vietnamese, Callback callback) {
        show(context, darkMode, vietnamese, callback, null);
    }

    static boolean showAnchored(View owner, boolean darkMode, boolean vietnamese, Callback callback) {
        if (owner == null || !owner.isAttachedToWindow() || owner.getWindowToken() == null) return false;
        return show(owner.getContext(), darkMode, vietnamese, callback, owner);
    }

    private static boolean show(Context context, boolean darkMode, boolean vietnamese, Callback callback, View owner) {
        if (context == null || callback == null) return false;
        Activity hostActivity = resolveHostActivity(context);
        Context uiContext = hostActivity != null ? hostActivity : context;
        LinearLayout root = new LinearLayout(uiContext);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(uiContext, 16);
        root.setPadding(pad, ZaloUi.px(uiContext, 14), pad, pad);
        AuroraTokens.AuroraPalette palette = ZaloUi.auroraPalette(uiContext, darkMode);
        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setCornerRadius(ZaloUi.px(uiContext, 20));
        // Opaque Aurora surface: any see-through lets chat text bleed under the emojis (issue #252).
        rootBg.setColor(resolveDialogRootBackgroundColor(palette.cardElevated));
        rootBg.setStroke(ZaloUi.px(uiContext, 1), palette.cardBorder);
        root.setBackground(rootBg);

        // Header
        TextView titleView = new TextView(context);
        titleView.setText(vietnamese ? "✨ Thả Emoji Bất Kỳ" : "✨ Pick Any Emoji");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(ZaloUi.primaryText(context, darkMode));
        root.addView(titleView);

        TextView subView = new TextView(context);
        subView.setText(vietnamese
            ? "Chạm để thả ngay hoặc nhập bất kỳ biểu tượng nào từ bàn phím"
            : "Tap any emoji or enter any Unicode emoji from your keyboard");
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subView.setTextColor(ZaloUi.secondaryText(darkMode));
        subView.setPadding(0, ZaloUi.px(context, 2), 0, ZaloUi.px(context, 10));
        root.addView(subView);

        // Custom input row
        LinearLayout inputRow = new LinearLayout(context);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setCornerRadius(ZaloUi.px(context, 14));
        inputBg.setColor(darkMode ? 0xFF1D2433 : 0xFFF3F6FC);
        inputBg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF303F5C : 0xFFD4E0F5);
        inputRow.setBackground(inputBg);
        inputRow.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 4), ZaloUi.px(context, 6), ZaloUi.px(context, 4));

        EditText customInput = new EditText(context);
        customInput.setSingleLine(true);
        customInput.setBackground(null);
        customInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(MAX_EMOJI_UTF16) });
        customInput.setHint(vietnamese ? "Nhập emoji bất kỳ..." : "Type any emoji...");
        customInput.setTextColor(ZaloUi.primaryText(context, darkMode));
        customInput.setHintTextColor(ZaloUi.secondaryText(darkMode));
        customInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        inputRow.addView(customInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView sendBtn = new TextView(context);
        sendBtn.setText(vietnamese ? "Thả ngay" : "React");
        sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sendBtn.setTypeface(Typeface.DEFAULT_BOLD);
        sendBtn.setTextColor(0xFFFFFFFF);
        GradientDrawable sendBg = new GradientDrawable();
        sendBg.setCornerRadius(ZaloUi.px(context, 11));
        sendBg.setColor(ZaloUi.accentColor(darkMode));
        sendBtn.setBackground(sendBg);
        sendBtn.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 8), ZaloUi.px(context, 14), ZaloUi.px(context, 8));
        inputRow.addView(sendBtn);
        root.addView(inputRow);

        // Category tab chips
        HorizontalScrollView tabScroll = new HorizontalScrollView(context);
        tabScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabRow = new LinearLayout(context);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setPadding(0, ZaloUi.px(context, 10), 0, ZaloUi.px(context, 6));
        tabScroll.addView(tabRow);
        root.addView(tabScroll);

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 280));
        scrollLp.topMargin = ZaloUi.px(context, 4);
        root.addView(scroll, scrollLp);

        // Close button
        TextView closeBtn = new TextView(context);
        closeBtn.setText(vietnamese ? "Đóng" : "Close");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setTextColor(ZaloUi.secondaryText(darkMode));
        closeBtn.setPadding(0, ZaloUi.px(context, 10), 0, ZaloUi.px(context, 2));
        root.addView(closeBtn);

        int dialogTheme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        AlertDialog dialog = new AlertDialog.Builder(uiContext, dialogTheme)
            .setView(root)
            .create();
        Window preWin = dialog.getWindow();
        if (preWin != null) {
            preWin.setBackgroundDrawableResource(android.R.color.transparent);
            applyLightBackdrop(preWin);
            // Chat heads draw from Zalo's service: with no Activity behind them an ordinary
            // dialog has no window token and Android refuses it (issue #252).
            if (hostActivity == null && owner != null && owner.getApplicationWindowToken() != null) {
                WindowManager.LayoutParams attrs = preWin.getAttributes();
                attrs.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
                attrs.token = owner.getApplicationWindowToken();
                preWin.setAttributes(attrs);
            } else if (hostActivity == null && Build.VERSION.SDK_INT >= 26 && Settings.canDrawOverlays(uiContext)) {
                preWin.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
                preWin.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);
            }
        }
        closeBtn.setOnClickListener(v -> dialog.dismiss());

        Callback dispatch = chosen -> {
            String clean = sanitizeSingleEmoji(chosen);
            if (clean.isEmpty()) {
                Toast.makeText(context, vietnamese ? "Hãy nhập 1 emoji hợp lệ" : "Enter a valid emoji",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            String prev = ZaxorPrefs.of(context).getString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, "");
            ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, prependRecent(prev, clean)).apply();
            dialog.dismiss();
            callback.onEmojiPicked(clean);
        };

        sendBtn.setOnClickListener(v -> dispatch.onEmojiPicked(
            customInput.getText() == null ? "" : customInput.getText().toString()));

        List<String> recents = parseRecents(ZaxorPrefs.of(context).getString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, ""));
        final int[] activeTab = { 0 };
        final int[] renderGeneration = { 0 };
        final List<TextView> tabChips = new ArrayList<>();

        Runnable renderGrid = () -> {
            int generation = ++renderGeneration[0];
            content.removeAllViews();
            if (activeTab[0] == ALL_TAB) {
                appendAllGroup(content, context, darkMode, vietnamese, dispatch, 0, generation, renderGeneration);
            } else {
                if (activeTab[0] == 0 && !recents.isEmpty()) {
                    addSection(content, context, darkMode, vietnamese ? "Gần đây" : "Recent", recents, dispatch);
                }
                Category cat = categoryForTab(activeTab[0]);
                addSection(content, context, darkMode, vietnamese ? cat.labelVi : cat.labelEn,
                    Arrays.asList(cat.emojis), dispatch);
            }
            scroll.scrollTo(0, 0);
            for (int idx = 0; idx < tabChips.size(); idx++) {
                styleTabChip(tabChips.get(idx), context, darkMode, idx == activeTab[0]);
            }
        };

        for (int idx = 0; idx < CATEGORIES.length + 1; idx++) {
            final int tabIdx = idx;
            TextView chip = new TextView(context);
            if (idx == ALL_TAB) {
                chip.setText(vietnamese ? "😀 Tất cả" : "😀 All");
            } else {
                Category cat = categoryForTab(idx);
                chip.setText(vietnamese ? cat.labelVi : cat.labelEn);
            }
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 6), ZaloUi.px(context, 12), ZaloUi.px(context, 6));
            chip.setOnClickListener(v -> {
                activeTab[0] = tabIdx;
                renderGrid.run();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (idx > 0) clp.leftMargin = ZaloUi.px(context, 6);
            tabRow.addView(chip, clp);
            tabChips.add(chip);
        }

        renderGrid.run();
        dialog.show();
        if (owner != null) {
            View.OnAttachStateChangeListener guard = new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) { }
                @Override public void onViewDetachedFromWindow(View view) {
                    view.removeOnAttachStateChangeListener(this);
                    dialog.dismiss();
                }
            };
            owner.addOnAttachStateChangeListener(guard);
            dialog.setOnDismissListener(d -> owner.removeOnAttachStateChangeListener(guard));
            if (!owner.isAttachedToWindow()) { dialog.dismiss(); return false; }
        }
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawableResource(android.R.color.transparent);
            // Again after show(): the dialog theme sets its own dim and blur when the window is laid out.
            applyLightBackdrop(win);
        }
        return dialog.isShowing();
    }

    /** No blur (HyperOS tints it dark, leaving the chat murky) and a light dim instead of the theme's 0.6. */
    private static void applyLightBackdrop(Window win) {
        win.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        win.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        win.setDimAmount(DIM_AMOUNT);
    }

    /** Tab 0 is Popular, then "All", then the remaining curated categories. */
    private static Category categoryForTab(int tab) {
        return CATEGORIES[tab == 0 ? 0 : tab - 1];
    }

    /**
     * Adds one Unicode group of the "All" tab, then queues the next one for the following frame,
     * so the ~1,900 emojis never block the tab switch. A newer tab render cancels the chain.
     */
    private static void appendAllGroup(LinearLayout content, Context context, boolean darkMode,
            boolean vietnamese, Callback onPick, int index, int generation, int[] currentGeneration) {
        List<EmojiCatalog.Group> groups = EmojiCatalog.groups();
        if (index >= groups.size() || generation != currentGeneration[0]) return;
        EmojiCatalog.Group group = groups.get(index);
        List<String> shown = renderable(group.emojis);
        if (!shown.isEmpty()) {
            addSection(content, context, darkMode, vietnamese ? group.labelVi : group.labelEn, shown, onPick);
        }
        content.post(() -> appendAllGroup(content, context, darkMode, vietnamese, onPick,
            index + 1, generation, currentGeneration));
    }

    /** Drops emojis this device's fonts cannot draw as one glyph (newer Unicode on older Android). */
    private static List<String> renderable(String[] emojis) {
        Paint paint = new Paint();
        // If even a 2010 emoji reports no glyph, the check itself is unusable here: keep everything.
        if (!paint.hasGlyph("😀")) return Arrays.asList(emojis);
        List<String> out = new ArrayList<>(emojis.length);
        for (String emoji : emojis) {
            if (paint.hasGlyph(emoji)) out.add(emoji);
        }
        return out;
    }

    private static void styleTabChip(TextView chip, Context context, boolean darkMode, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 14));
        if (active) {
            bg.setColor(ZaloUi.accentColor(darkMode));
            chip.setTextColor(0xFFFFFFFF);
        } else {
            bg.setColor(darkMode ? 0xFF1F2737 : 0xFFEEF3FA);
            chip.setTextColor(ZaloUi.secondaryText(darkMode));
        }
        chip.setBackground(bg);
    }

    static void addSection(LinearLayout parent, Context context, boolean darkMode,
            String title, List<String> emojis, Callback onPick) {
        TextView hdr = new TextView(context);
        hdr.setText(title);
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(ZaloUi.secondaryText(darkMode));
        hdr.setPadding(ZaloUi.px(context, 4), ZaloUi.px(context, 8), 0, ZaloUi.px(context, 6));
        parent.addView(hdr);

        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(GRID_COLUMNS);
        int cellSize = ZaloUi.px(context, 46);
        for (String emoji : emojis) {
            TextView cell = new TextView(context);
            cell.setText(emoji);
            cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 23);
            // Opaque colour: colour emojis inherit the text alpha, and the theme default (~70%) faded them.
            cell.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF000000);
            cell.setGravity(Gravity.CENTER);
            cell.setOnClickListener(v -> onPick.onEmojiPicked(emoji));
            grid.addView(cell, weightedCell(cellSize));
        }
        // Empty cells keep a short row (e.g. 4 recents) on the same 6 columns as full rows.
        int remainder = emojis.size() % GRID_COLUMNS;
        for (int i = 0; remainder > 0 && i < GRID_COLUMNS - remainder; i++) {
            grid.addView(new View(context), weightedCell(cellSize));
        }
        parent.addView(grid, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** Equal-weight column cell, so the 6 columns spread across the whole panel width. */
    private static GridLayout.LayoutParams weightedCell(int heightPx) {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
            GridLayout.spec(GridLayout.UNDEFINED),
            GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        lp.height = heightPx;
        return lp;
    }
}
