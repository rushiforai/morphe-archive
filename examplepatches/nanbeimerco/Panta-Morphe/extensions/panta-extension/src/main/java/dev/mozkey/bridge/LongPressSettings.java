package dev.mozkey.bridge;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "キーの長押し": the switch, a keyboard to pick a key on, and the picked key's slots (what each
 * types, an optional short name, order). Full screen over the settings list.
 */
final class LongPressSettings extends Dialog {
    /** A key of the keyboard drawn here. [func]: Gboard's own (Shift, Backspace…), not settable. */
    private static final class Key {
        final String id, label;
        final float flex;
        final boolean func;

        Key(String id, String label, float flex, boolean func) {
            this.id = id;
            this.label = label;
            this.flex = flex;
            this.func = func;
        }
    }

    private final SettingsActivity.Palette c;
    private final int tertiary;
    private final Map<String, List<String[]>> edits = new LinkedHashMap<>();  // {text, label}
    private boolean symbols;
    private String sel = "e";
    private KeyboardView keyboard;
    private ScrollView scroll;
    private EditText focusNext;
    private LinearLayout editor;
    private SettingsActivity.M3Switch sw;
    private final List<View> dimmed = new ArrayList<>();
    private final List<TextView> tabs = new ArrayList<>();

    LongPressSettings(Context ctx, SettingsActivity.Palette c) {
        super(ctx, android.R.style.Theme_DeviceDefault_DayNight);
        this.c = c;
        tertiary = sys(ctx, c.dark ? "system_tertiary_dark" : "system_tertiary_light", c.dark ? 0xFFEFB8C8 : 0xFF7D5260);
        for (Map.Entry<String, List<LongPress.Slot>> e : LongPress.load(ctx).entrySet()) {
            List<String[]> l = new ArrayList<>();
            for (LongPress.Slot s : e.getValue()) {
                l.add(new String[] {s.text, s.label, s.asIs ? "1" : "", s.inside ? "" : "0"});
            }
            edits.put(e.getKey(), l);
        }
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(build());
        Window w = getWindow();
        if (w != null) {
            w.setDecorFitsSystemWindows(false);
            w.setStatusBarColor(Color.TRANSPARENT);
            w.setNavigationBarColor(Color.TRANSPARENT);
            w.setBackgroundDrawable(new ColorDrawable(c.background));
            w.setLayout(-1, -1);
            w.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    private static int sys(Context ctx, String name, int fallback) {
        try {
            int id = ctx.getResources().getIdentifier(name, "color", "android");
            return id != 0 ? ctx.getColor(id) : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getContext().getResources().getDisplayMetrics()));
    }

    private boolean enabled() {
        return Settings.bool(getContext(), LongPress.ENABLED, false);
    }

    // ---- screen ----

    private View build() {
        Context ctx = getContext();
        FrameLayout root = new FrameLayout(ctx);
        scroll = new ScrollView(ctx);
        scroll.setClipToPadding(false);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(list);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout bar = new LinearLayout(ctx);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(c.background);
        FrameLayout back = new FrameLayout(ctx);
        GradientDrawable backBg = new GradientDrawable();
        backBg.setShape(GradientDrawable.OVAL);
        backBg.setColor(c.surfaceHighest);
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), backBg, null));
        ImageView arrow = new ImageView(ctx);
        arrow.setImageDrawable(new LucideIcon(LucideIcon.ARROW_LEFT, c.onSurface));
        back.addView(arrow, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        back.setContentDescription("戻る");
        back.setOnClickListener(v -> dismiss());
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        root.addView(bar, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets b = insets.getInsets(WindowInsets.Type.systemBars()
                | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            bar.setPadding(dp(8) + b.left, b.top + dp(8), dp(16) + b.right, dp(8));
            scroll.setPadding(b.left, b.top + dp(64), b.right, b.bottom + dp(24));
            // The keyboard came up: keep the field being typed in above it.
            if (insets.isVisible(WindowInsets.Type.ime())) scroll.postDelayed(this::revealFocus, 50);
            return WindowInsets.CONSUMED;
        });

        TextView title = new TextView(ctx);
        title.setText("キーの長押し");
        title.setTextColor(c.onSurface);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 34);
        title.setPadding(dp(8), dp(8), dp(8), dp(16));
        list.addView(title);

        list.addView(switchCard(), new LinearLayout.LayoutParams(-1, -2));

        list.addView(caption("キーを選ぶ"), captionLp());
        View tabRow = segmented(tabs, new String[] {"QWERTY", "記号（?123）"}, i -> {
            symbols = i == 1;
            sel = symbols ? "1" : "e";
            keyboard.requestLayout();
            keyboard.invalidate();
            refreshChips();
            rebuildEditor();
        });
        list.addView(tabRow, new LinearLayout.LayoutParams(-1, dp(52)));
        dimmed.add(tabRow);

        keyboard = new KeyboardView(ctx);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(-1, -2);
        klp.topMargin = dp(10);
        list.addView(keyboard, klp);
        dimmed.add(keyboard);

        TextView note = new TextView(ctx);
        note.setText("点線のキー（Shift・削除・?123・、・空白・改行など）は Gboard の機能が動くため対象外です。"
            + "印の付いたキーは編集済み。スロットのないキーは Gboard 標準の長押しのままです。");
        note.setTextColor(c.onSurfaceVariant);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setPadding(dp(8), dp(8), dp(8), dp(12));
        list.addView(note);

        editor = new LinearLayout(ctx);
        editor.setOrientation(LinearLayout.VERTICAL);
        editor.setPadding(dp(16), dp(16), dp(16), dp(16));
        editor.setBackground(round(c.surface, dp(28)));
        list.addView(editor, new LinearLayout.LayoutParams(-1, -2));
        dimmed.add(editor);

        refreshChips();
        rebuildEditor();
        refreshEnabled(false);
        return root;
    }

    /** Scrolls the focused field (and a little below it) into the part the keyboard leaves. */
    private void revealFocus() {
        View f = scroll.findFocus();
        if (f == null) return;
        android.graphics.Rect r = new android.graphics.Rect();
        f.getDrawingRect(r);
        scroll.offsetDescendantRectToMyCoords(f, r);
        int visibleTop = scroll.getScrollY() + scroll.getPaddingTop();
        int visibleBottom = scroll.getScrollY() + scroll.getHeight() - scroll.getPaddingBottom();
        if (r.bottom + dp(16) > visibleBottom) scroll.smoothScrollBy(0, r.bottom + dp(16) - visibleBottom);
        else if (r.top - dp(16) < visibleTop) scroll.smoothScrollBy(0, r.top - dp(16) - visibleTop);
    }

    private TextView caption(String s) {
        TextView t = new TextView(getContext());
        t.setText(s);
        t.setTextColor(c.primary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setPadding(dp(12), 0, dp(12), dp(8));
        return t;
    }

    private LinearLayout.LayoutParams captionLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(20);
        return lp;
    }

    private GradientDrawable round(int color, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(r);
        return g;
    }

    private View switchCard() {
        Context ctx = getContext();
        LinearLayout row = new LinearLayout(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(18), dp(18), dp(18));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), round(c.surface, dp(28)), null));
        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(ctx);
        t.setText("キーの長押しカスタム");
        t.setTextColor(c.onSurface);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        texts.addView(t);
        TextView s = new TextView(ctx);
        s.setText("スロットを入れたキーの長押しを Panta のポップアップにします。入力した語は後から打つ文字で変わりません");
        s.setTextColor(c.onSurfaceVariant);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        s.setPadding(0, dp(2), 0, 0);
        texts.addView(s);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        sw = new SettingsActivity.M3Switch(ctx, c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(52), dp(32));
        lp.setMarginStart(dp(16));
        row.addView(sw, lp);
        sw.set(enabled(), false);
        row.setOnClickListener(v -> {
            boolean on = !enabled();
            Settings.prefs(getContext()).edit().putBoolean(LongPress.ENABLED, on).apply();
            sw.set(on, true);
            refreshEnabled(true);
        });
        return row;
    }

    private void refreshEnabled(boolean animate) {
        float a = enabled() ? 1f : 0.45f;
        for (View v : dimmed) {
            if (animate) v.animate().alpha(a).setDuration(200).start();
            else v.setAlpha(a);
        }
    }

    private interface OnPick {
        void pick(int i);
    }

    /** A connected button group (M3 Expressive): the picked one filled and rounder. */
    private View segmented(List<TextView> out, String[] labels, OnPick onPick) {
        LinearLayout g = new LinearLayout(getContext());
        g.setPadding(dp(4), dp(4), dp(4), dp(4));
        g.setBackground(round(c.surfaceHigh, dp(26)));
        for (int i = 0; i < labels.length; i++) {
            final int which = i;
            TextView b = new TextView(getContext());
            b.setText(labels[i]);
            b.setGravity(Gravity.CENTER);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            b.setOnClickListener(v -> onPick.pick(which));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
            if (i > 0) lp.setMarginStart(dp(4));
            g.addView(b, lp);
            out.add(b);
        }
        return g;
    }

    private void refreshChips() {
        paintChips(tabs, symbols ? 1 : 0);
    }

    private void paintChips(List<TextView> chips, int on) {
        for (int i = 0; i < chips.size(); i++) {
            TextView b = chips.get(i);
            boolean picked = i == on;
            b.setTextColor(picked ? c.onPrimary : c.onSurfaceVariant);
            b.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed),
                round(picked ? c.primary : Color.TRANSPARENT, dp(picked ? 22 : 10)), null));
        }
    }

    // ---- the picked key ----

    private Key selectedKey() {
        for (List<Key> row : keyLayout()) for (Key k : row) if (k.id.equals(sel) && !k.func) return k;
        return null;
    }

    private void rebuildEditor() {
        editor.removeAllViews();
        Context ctx = getContext();
        Key k = selectedKey();
        String label = k != null ? k.label : sel;
        List<String[]> slots = edits.get(sel);

        LinearLayout head = new LinearLayout(ctx);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView glyph = new TextView(ctx);
        glyph.setText(label);
        glyph.setGravity(Gravity.CENTER);
        glyph.setTextColor(c.onPrimary);
        glyph.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        glyph.setTypeface(Typeface.DEFAULT_BOLD);
        glyph.setBackground(round(c.primary, dp(18)));
        head.addView(glyph, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(12), 0, 0, 0);
        TextView t = new TextView(ctx);
        t.setText("「" + label + "」の長押し");
        t.setTextColor(c.onSurface);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t);
        TextView st = new TextView(ctx);
        st.setText(slots == null ? "Gboard 標準のまま（スロットを追加すると Panta のポップアップに）"
            : "スロット " + slots.size() + " 件");
        st.setTextColor(c.onSurfaceVariant);
        st.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        texts.addView(st);
        head.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        editor.addView(head);

        preview = null;
        previewCaption = null;
        if (slots != null) {
            // there while the key has slots, shown once one of them has text
            boolean any = countText(slots) > 0;
            TextView cap = new TextView(ctx);
            cap.setText("ポップアップの見本（長押しでつかんで並べ替え。色付きが最初に選ばれる候補）");
            cap.setTextColor(c.onSurfaceVariant);
            cap.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
            clp.topMargin = dp(14);
            editor.addView(cap, clp);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
            plp.topMargin = dp(6);
            preview = new PreviewView(ctx, slots, label, keyFraction());
            previewCaption = cap;
            cap.setVisibility(any ? View.VISIBLE : View.GONE);
            preview.setVisibility(any ? View.VISIBLE : View.GONE);
            editor.addView(preview, plp);
        }

        if (slots != null) {
            for (int i = 0; i < slots.size(); i++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.topMargin = dp(10);
                editor.addView(slotRow(slots, i), lp);
            }
        }

        LinearLayout buttons = new LinearLayout(ctx);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = dp(14);
        buttons.addView(pill("スロットを追加", LucideIcon.PLUS, true, v -> {
            List<String[]> l = edits.get(sel);
            if (l == null) {
                l = new ArrayList<>();
                edits.put(sel, l);
            }
            l.add(new String[] {"", "", "", ""});
            save();
            rebuildEditor();
            // Straight to the new slot's text, the keyboard up and the field in view.
            EditText e = focusNext;
            if (e != null) {
                e.requestFocus();
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(e, 0);
                scroll.postDelayed(this::revealFocus, 350);
            }
            keyboard.invalidate();
        }));
        if (slots != null) {
            View reset = pill("初期値に戻す", LucideIcon.UNDO, false, v -> {
                edits.remove(sel);
                save();
                rebuildEditor();
                keyboard.invalidate();
            });
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-2, dp(48));
            rlp.setMarginStart(dp(8));
            buttons.addView(reset, rlp);
        }
        editor.addView(buttons, blp);
    }

    private View pill(String label, int icon, boolean filled, View.OnClickListener onClick) {
        Context ctx = getContext();
        LinearLayout b = new LinearLayout(ctx);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPadding(dp(18), 0, dp(20), 0);
        b.setMinimumHeight(dp(48));
        GradientDrawable bg = round(filled ? c.primary : Color.TRANSPARENT, dp(24));
        if (!filled) bg.setStroke(dp(1), c.outline);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), bg, null));
        int fg = filled ? c.onPrimary : c.onSurface;
        ImageView i = new ImageView(ctx);
        i.setImageDrawable(new LucideIcon(icon, fg));
        b.addView(i, new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView t = new TextView(ctx);
        t.setText(label);
        t.setTextColor(fg);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setPadding(dp(8), 0, 0, 0);
        b.addView(t);
        b.setOnClickListener(onClick);
        b.setLayoutParams(new LinearLayout.LayoutParams(-2, dp(48)));
        return b;
    }

    private View iconButton(int icon, String desc, boolean enabled, View.OnClickListener onClick) {
        FrameLayout f = new FrameLayout(getContext());
        GradientDrawable mask = round(Color.WHITE, dp(20));
        f.setBackground(new RippleDrawable(ColorStateList.valueOf(c.pressed), null, mask));
        ImageView i = new ImageView(getContext());
        i.setImageDrawable(new LucideIcon(icon, c.onSurfaceVariant));
        f.addView(i, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        f.setContentDescription(desc);
        f.setEnabled(enabled);
        f.setAlpha(enabled ? 1f : 0.3f);
        f.setOnClickListener(onClick);
        return f;
    }

    private View slotRow(List<String[]> slots, int i) {
        Context ctx = getContext();
        String[] slot = slots.get(i);
        LinearLayout row = new LinearLayout(ctx);
        // the order is set by dragging in the preview above
        row.setPadding(dp(14), dp(10), dp(4), dp(10));
        row.setBackground(round(c.surfaceHigh, dp(20)));

        LinearLayout fields = new LinearLayout(ctx);
        fields.setOrientation(LinearLayout.VERTICAL);
        if (i == 0) {
            TextView badge = new TextView(ctx);
            badge.setText("先頭：離すだけで入力");
            badge.setTextColor(c.onPrimary);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setPadding(dp(8), dp(2), dp(8), dp(2));
            badge.setBackground(round(c.primary, dp(8)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.bottomMargin = dp(6);
            fields.addView(badge, lp);
        }
        fields.addView(field("表示名（任意）", "例：署名", slot[1], false, s -> {
            slot[1] = s;
            save();
            refreshPreview();
        }));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.topMargin = dp(6);
        // shown only for a bracket pair, following what is written
        View insideRow = switchRow("カーソルを括弧の中に入れる",
            "（）や【】を入れたあと、カーソルを括弧の間に置きます。続けて打つ文字は括弧の中に入ります。",
            () -> !"0".equals(slot[3]), on -> slot[3] = on ? "" : "0");
        insideRow.setVisibility(LongPress.isBracketPair(slot[0]) ? View.VISIBLE : View.GONE);
        View textField = field("入力する文字", "例：よろしくお願いします。", slot[0], true, s -> {
            slot[0] = s;
            insideRow.setVisibility(LongPress.isBracketPair(s) ? View.VISIBLE : View.GONE);
            save();
            keyboard.invalidate();
            refreshPreview();
        });
        fields.addView(textField, tlp);
        focusNext = (EditText) ((LinearLayout) textField).getChildAt(1);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-1, -2);
        alp.topMargin = dp(8);
        fields.addView(asIsRow(slot), alp);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.topMargin = dp(8);
        fields.addView(insideRow, plp);
        row.addView(fields, new LinearLayout.LayoutParams(0, -2, 1f));

        row.addView(iconButton(LucideIcon.TRASH, "このスロットを削除", true, v -> {
            slots.remove(i);
            if (slots.isEmpty()) edits.remove(sel);
            save();
            rebuildEditor();
            keyboard.invalidate();
        }), new LinearLayout.LayoutParams(dp(44), dp(44)));
        return row;
    }

    private interface Flag {
        boolean get();
    }

    private interface SetFlag {
        void set(boolean on);
    }

    /** A title, a line under it and a switch; the whole row toggles it. */
    private View switchRow(String title, String sub, Flag get, SetFlag set) {
        Context ctx = getContext();
        LinearLayout row = new LinearLayout(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(c.onSurface);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        texts.addView(t);
        TextView s = new TextView(ctx);
        s.setText(sub);
        s.setTextColor(c.onSurfaceVariant);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        texts.addView(s);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        SettingsActivity.M3Switch w = new SettingsActivity.M3Switch(ctx, c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(52), dp(32));
        lp.setMarginStart(dp(12));
        row.addView(w, lp);
        w.set(get.get(), false);
        row.setOnClickListener(v -> {
            boolean on = !get.get();
            set.set(on);
            w.set(on, true);
            save();
        });
        row.setClickable(true);
        return row;
    }

    /** "そのまま確定して入力": the slot's text is committed plainly, outside the open sentence. */
    private View asIsRow(String[] slot) {
        Context ctx = getContext();
        LinearLayout row = new LinearLayout(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(ctx);
        t.setText("そのまま確定して入力");
        t.setTextColor(c.onSurface);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        texts.addView(t);
        TextView s = new TextView(ctx);
        s.setText("変換中の文に混ぜずに確定します。あとで一部を消しても区切り直されません。");
        s.setTextColor(c.onSurfaceVariant);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        texts.addView(s);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        SettingsActivity.M3Switch w = new SettingsActivity.M3Switch(ctx, c);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(52), dp(32));
        lp.setMarginStart(dp(12));
        row.addView(w, lp);
        w.set("1".equals(slot[2]), false);
        row.setOnClickListener(v -> {
            boolean on = !"1".equals(slot[2]);
            slot[2] = on ? "1" : "";
            w.set(on, true);
            save();
        });
        row.setClickable(true);
        return row;
    }

    private interface OnText {
        void changed(String s);
    }

    private View field(String caption, String hint, String value, boolean multi, OnText onText) {
        Context ctx = getContext();
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView cap = new TextView(ctx);
        cap.setText(caption);
        cap.setTextColor(c.onSurfaceVariant);
        cap.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        box.addView(cap);
        EditText e = new EditText(ctx);
        e.setText(value);
        e.setHint(hint);
        e.setHintTextColor(SettingsActivity.blend(c.onSurfaceVariant, c.surfaceHighest, 0.4f));
        e.setTextColor(c.onSurface);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        e.setBackground(round(c.surfaceHighest, dp(10)));
        e.setPadding(dp(10), dp(8), dp(10), dp(8));
        e.setInputType(InputType.TYPE_CLASS_TEXT | (multi ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
        if (multi) {
            e.setSingleLine(false);
            e.setMaxLines(6);
        } else {
            e.setSingleLine(true);
        }
        e.setOnFocusChangeListener((v, has) -> {
            if (has) scroll.postDelayed(this::revealFocus, 300);
        });
        e.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void afterTextChanged(Editable s) {
                onText.changed(s.toString());
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(2);
        box.addView(e, lp);
        return box;
    }

    private void save() {
        Map<String, List<LongPress.Slot>> m = new LinkedHashMap<>();
        for (Map.Entry<String, List<String[]>> e : edits.entrySet()) {
            List<LongPress.Slot> l = new ArrayList<>();
            for (String[] s : e.getValue()) {
                l.add(new LongPress.Slot(s[0], s[1], s.length > 2 && "1".equals(s[2]),
                    !(s.length > 3 && "0".equals(s[3]))));
            }
            m.put(e.getKey(), l);
        }
        LongPress.save(getContext(), m);
    }

    private PreviewView preview;
    private TextView previewCaption;

    /** The preview after a slot's text or label changed as it is typed. */
    private void refreshPreview() {
        if (preview == null) return;
        boolean any = countText(preview.slots) > 0;
        int v = any ? View.VISIBLE : View.GONE;
        if (previewCaption != null) previewCaption.setVisibility(v);
        preview.setVisibility(v);
        preview.reload();
    }

    private static int countText(List<String[]> slots) {
        int n = 0;
        for (String[] s : slots) if (!s[0].isEmpty()) n++;
        return n;
    }

    /** Where the picked key's centre is across the keyboard, 0..1. */
    private float keyFraction() {
        for (List<Key> row : keyLayout()) {
            float flex = 0, at = -1;
            for (Key k : row) {
                if (!k.func && k.id.equals(sel)) at = flex + k.flex / 2;
                flex += k.flex;
            }
            if (at >= 0) return at / flex;
        }
        return 0.5f;
    }

    /**
     * The picked key's popup as the keyboard shows it (the same placement, scaled from the
     * screen's width to this card), its first cell in the highlight. A long press lifts a cell,
     * the others spring aside as it is dragged, and it settles where it is dropped: the new
     * order is saved and the list below follows.
     */
    private final class PreviewView extends View {
        private final List<String[]> slots;
        private final List<Integer> order = new ArrayList<>();  // indexes into slots, as shown
        private final String keyLabel;
        private final float keyFrac, d, frameW;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.text.TextPaint text = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final android.text.TextPaint small = new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final LucideIcon mark;
        // the layout, in screen units: cells by position in [order]
        private LongPress.Placement pl;
        private float rowH, gap, pad, panelH, keyH;
        // the shown rect of each slot (by slot index), springing from where it was
        private final Map<Integer, RectF> from = new java.util.HashMap<>();
        private final Map<Integer, Long> since = new java.util.HashMap<>();
        // dragging
        private int dragged = -1;  // slot index
        private float fx, fy, grabDx, grabDy;  // finger, in screen units; grab offset
        private long liftAt, dropAt;
        private final RectF dropFrom = new RectF();
        private Runnable pendingLift;
        private float downX, downY;

        PreviewView(Context ctx, List<String[]> slots, String keyLabel, float keyFrac) {
            super(ctx);
            this.slots = slots;
            this.keyLabel = keyLabel;
            this.keyFrac = keyFrac;
            d = ctx.getResources().getDisplayMetrics().density;
            frameW = Math.max(1, ctx.getResources().getDisplayMetrics().widthPixels);
            float sd = ctx.getResources().getDisplayMetrics().scaledDensity;
            text.setTextSize(20 * sd);
            small.setTextSize(14 * sd);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(d);
            mark = new LucideIcon(LucideIcon.ARROW_UP_RIGHT, c.onSurface);
            for (int i = 0; i < slots.size(); i++) if (!slots.get(i)[0].isEmpty()) order.add(i);
            rowH = 48 * d;
            gap = 4 * d;
            pad = 8 * d;
            keyH = 46 * d;
            relayout();
        }

        private LongPress.Slot slot(int i) {
            String[] s = slots.get(i);
            return new LongPress.Slot(s[0], s[1]);
        }

        /** The slots' texts and labels as they are now: the order and the layout again. */
        void reload() {
            if (dragged >= 0) return;  // not under a drag
            order.clear();
            for (int i = 0; i < slots.size(); i++) if (!slots.get(i)[0].isEmpty()) order.add(i);
            from.clear();
            since.clear();
            relayout();
            requestLayout();
            invalidate();
        }

        private float cellWidth(LongPress.Slot s) {
            String t = LongPress.shown(s);
            boolean labelled = !s.label.isEmpty();
            float w = text.measureText(t) + (labelled ? 12 * d : 0);
            return Math.max(44 * d, w + 20 * d);
        }

        private void relayout() {
            float[] w = new float[order.size()];
            for (int i = 0; i < w.length; i++) w[i] = cellWidth(slot(order.get(i)));
            pl = LongPress.place(w, keyFrac * frameW, frameW, d);
            panelH = pad * 2 + pl.rows * rowH + (pl.rows - 1) * gap;
        }

        private float scale() {
            return getWidth() > 0 ? getWidth() / frameW : 1f;
        }

        /** The target rect of the cell at position [p] of [order], in screen units. */
        private RectF target(int p) {
            float bottom = 8 * d + panelH - pad - pl.row[p] * (rowH + gap);
            return new RectF(pl.x[p][0], bottom - rowH, pl.x[p][1], bottom);
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            int width = MeasureSpec.getSize(ws);
            float s = width / frameW;
            setMeasuredDimension(width, Math.round((8 * d + panelH + 6 * d + keyH + 8 * d) * s));
        }

        private RectF shown(int slotIndex, int p, long now) {
            RectF to = target(p);
            RectF f = from.get(slotIndex);
            Long t0 = since.get(slotIndex);
            if (f == null || t0 == null) return to;
            float e = LongPress.spring((now - t0) / 320f);
            if (now - t0 >= 700) {
                from.remove(slotIndex);
                return to;
            }
            return new RectF(f.left + (to.left - f.left) * e, f.top + (to.top - f.top) * e,
                f.right + (to.right - f.right) * e, f.bottom + (to.bottom - f.bottom) * e);
        }

        @Override
        protected void onDraw(Canvas cv) {
            long now = android.os.SystemClock.uptimeMillis();
            boolean anim = false;
            float s = scale();
            cv.save();
            cv.scale(s, s);
            // the held key under the popup
            float kcx = keyFrac * frameW;
            float kw = Math.min(frameW / 10f - 6 * d, 40 * d);
            RectF key = new RectF(kcx - kw / 2, 8 * d + panelH + 6 * d, kcx + kw / 2, 8 * d + panelH + 6 * d + keyH);
            fill.setColor(c.surface);
            cv.drawRoundRect(key, 20 * d, 20 * d, fill);
            text.setColor(c.onSurface);
            text.setFakeBoldText(false);
            Paint.FontMetrics fm = text.getFontMetrics();
            float kt = text.measureText(keyLabel);
            cv.drawText(keyLabel, key.centerX() - kt / 2, key.centerY() - (fm.ascent + fm.descent) / 2, text);
            // the panel
            RectF panel = new RectF(pl.left, 8 * d, pl.right, 8 * d + panelH);
            fill.setColor(c.surfaceHighest);
            cv.drawRoundRect(panel, 28 * d, 28 * d, fill);
            // cells; the dragged one last, over the others
            for (int p = 0; p < order.size(); p++) {
                int si = order.get(p);
                if (si == dragged) continue;
                RectF r = shown(si, p, now);
                if (from.containsKey(si)) anim = true;
                drawCell(cv, si, r, p == 0, 1f, false);
            }
            if (dragged >= 0) {
                int p = order.indexOf(dragged);
                float lift = Math.min(1f, LongPress.spring((now - liftAt) / 260f));
                RectF home = target(p);
                RectF r;
                if (dropAt > 0) {  // settling into its place
                    float e = LongPress.spring((now - dropAt) / 320f);
                    r = new RectF(dropFrom.left + (home.left - dropFrom.left) * e, dropFrom.top + (home.top - dropFrom.top) * e,
                        dropFrom.right + (home.right - dropFrom.right) * e, dropFrom.bottom + (home.bottom - dropFrom.bottom) * e);
                    lift = 1f - Math.min(1f, (now - dropAt) / 320f);
                    if (now - dropAt >= 420) {
                        dragged = -1;
                        dropAt = 0;
                        drawCell(cv, order.get(p), home, p == 0, 0f, false);
                        cv.restore();
                        post(LongPressSettings.this::rebuildEditor);
                        return;
                    }
                } else {
                    float w = home.width(), h = home.height();
                    r = new RectF(fx - grabDx, fy - grabDy, fx - grabDx + w, fy - grabDy + h);
                }
                drawCell(cv, dragged, r, p == 0, Math.max(0f, lift), true);
                anim = true;
            }
            cv.restore();
            if (anim) postInvalidateOnAnimation();
        }

        /** One cell at [r]; [first] in the highlight; [lift] 0..1: raised, swollen, a pill. */
        private void drawCell(Canvas cv, int si, RectF r, boolean first, float lift, boolean drag) {
            LongPress.Slot sl = slot(si);
            RectF b = new RectF(r);
            float sc = 1f + 0.08f * lift;
            b.set(r.centerX() - r.width() / 2 * sc, r.centerY() - r.height() / 2 * sc,
                r.centerX() + r.width() / 2 * sc, r.centerY() + r.height() / 2 * sc);
            float rad = 16 * d + (b.height() / 2 - 16 * d) * lift;
            int bg = first ? c.primary : drag ? c.surface : 0;
            if (bg != 0) {
                fill.setColor(bg);
                if (lift > 0f) fill.setShadowLayer(10 * d * lift, 0, 3 * d * lift, 0x55000000);
                cv.drawRoundRect(b, rad, rad, fill);
                fill.clearShadowLayer();
            }
            int fg = first ? c.onPrimary : c.onSurface;
            String t = LongPress.shown(sl);
            boolean labelled = !sl.label.isEmpty();
            text.setColor(fg);
            text.setFakeBoldText(first);
            float tw = text.measureText(t);
            float extra = labelled ? 12 * d : 0;
            float x0 = b.centerX() - (tw + extra) / 2;
            Paint.FontMetrics fm = text.getFontMetrics();
            float base = b.centerY() - (fm.ascent + fm.descent) / 2;
            cv.drawText(t, x0, base, text);
            if (labelled) {
                int sz = Math.round(11 * d);
                int mx = Math.round(x0 + tw + d), my = Math.round(base + fm.ascent * 0.8f);
                mark.setColor(fg);
                mark.setBounds(mx, my, mx + sz, my + sz);
                mark.draw(cv);
            }
            text.setFakeBoldText(false);
        }

        /** The position in [order] of the cell under (x, y), screen units, or -1. */
        private int cellAt(float x, float y, boolean nearest) {
            int best = -1;
            float bd = Float.MAX_VALUE;
            for (int p = 0; p < order.size(); p++) {
                RectF r = target(p);
                float dx = x < r.left ? r.left - x : x > r.right ? x - r.right : 0;
                float dy = y < r.top ? r.top - y : y > r.bottom ? y - r.bottom : 0;
                float dd = dx * dx + dy * dy * 4;  // rows weigh more: stay in the row
                if (dd < bd) {
                    bd = dd;
                    best = p;
                }
            }
            if (!nearest && bd > 0) return -1;
            return best;
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            float s = scale();
            float x = ev.getX() / s, y = ev.getY() / s;
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    if (dropAt > 0) return false;
                    int p = cellAt(x, y, false);
                    if (p < 0) return false;
                    downX = ev.getX();
                    downY = ev.getY();
                    fx = x;
                    fy = y;
                    final int si = order.get(p);
                    pendingLift = () -> {
                        pendingLift = null;
                        RectF r = target(order.indexOf(si));
                        dragged = si;
                        grabDx = fx - r.left;
                        grabDy = fy - r.top;
                        liftAt = android.os.SystemClock.uptimeMillis();
                        getParent().requestDisallowInterceptTouchEvent(true);
                        performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                        invalidate();
                    };
                    postDelayed(pendingLift, 220);
                    return true;
                }
                case MotionEvent.ACTION_MOVE:
                    fx = x;
                    fy = y;
                    if (dragged < 0) {
                        if (pendingLift != null && Math.hypot(ev.getX() - downX, ev.getY() - downY) > 8 * d) {
                            removeCallbacks(pendingLift);
                            pendingLift = null;
                        }
                        return pendingLift != null;
                    }
                    if (dropAt == 0) {
                        RectF home = target(order.indexOf(dragged));
                        float cx = fx - grabDx + home.width() / 2, cy = fy - grabDy + home.height() / 2;
                        int to = cellAt(cx, cy, true);
                        int at = order.indexOf(dragged);
                        if (to >= 0 && to != at) moveTo(at, to);
                    }
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (pendingLift != null) {
                        removeCallbacks(pendingLift);
                        pendingLift = null;
                    }
                    if (dragged >= 0 && dropAt == 0) {
                        RectF home = target(order.indexOf(dragged));
                        dropFrom.set(fx - grabDx, fy - grabDy, fx - grabDx + home.width(), fy - grabDy + home.height());
                        dropAt = android.os.SystemClock.uptimeMillis();
                        commit();
                        invalidate();
                    }
                    return true;
                default:
                    return true;
            }
        }

        /** The dragged cell from position [at] to [to]: the cells between spring aside. */
        private void moveTo(int at, int to) {
            long now = android.os.SystemClock.uptimeMillis();
            Map<Integer, RectF> was = new java.util.HashMap<>();
            for (int p = 0; p < order.size(); p++) was.put(order.get(p), shown(order.get(p), p, now));
            int si = order.remove(at);
            order.add(to, si);
            int lines = pl.rows;
            relayout();
            for (int p = 0; p < order.size(); p++) {
                int k = order.get(p);
                if (k == si) continue;
                RectF w = was.get(k);
                if (w != null && !w.equals(target(p))) {
                    from.put(k, w);
                    since.put(k, now);
                }
            }
            if (pl.rows != lines) requestLayout();
            performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
        }

        /** Saves the shown order: the slots with text take it, the empty ones keep their places. */
        private void commit() {
            List<String[]> before = new ArrayList<>(slots);
            List<String[]> filled = new ArrayList<>();
            for (int si : order) filled.add(slots.get(si));
            List<String[]> next = new ArrayList<>(slots);
            int k = 0;
            for (int i = 0; i < next.size(); i++) if (!next.get(i)[0].isEmpty()) next.set(i, filled.get(k++));
            slots.clear();
            slots.addAll(next);
            // [order] indexes the new list now
            order.clear();
            for (int i = 0; i < slots.size(); i++) if (!slots.get(i)[0].isEmpty()) order.add(i);
            // the slot indexes held while animating follow their slots
            if (dragged >= 0) dragged = slots.indexOf(before.get(dragged));
            Map<Integer, RectF> f = new java.util.HashMap<>();
            Map<Integer, Long> t = new java.util.HashMap<>();
            for (Map.Entry<Integer, RectF> e : from.entrySet()) {
                int n = slots.indexOf(before.get(e.getKey()));
                f.put(n, e.getValue());
                Long at = since.get(e.getKey());
                if (at != null) t.put(n, at);
            }
            from.clear();
            from.putAll(f);
            since.clear();
            since.putAll(t);
            save();
            keyboard.invalidate();
        }
    }

    // ---- the keyboard ----

    private List<List<Key>> keyLayout() {
        List<List<Key>> rows = new ArrayList<>();
        if (!symbols) {
            rows.add(keys("q w e r t y u i o p"));
            rows.add(keys("a s d f g h j k l ー"));
            List<Key> r3 = new ArrayList<>();
            r3.add(new Key("shift", "⇧", 1.5f, true));
            r3.addAll(keys("z x c v b n m"));
            r3.add(new Key("bs", "⌫", 1.5f, true));
            rows.add(r3);
            List<Key> r4 = new ArrayList<>();
            r4.add(new Key("sym", "?123", 1.5f, true));
            r4.add(new Key("comma", "、", 1f, true));
            r4.add(new Key("space", "空白", 4.2f, true));
            r4.add(new Key("。", "。", 1f, false));
            r4.add(new Key("enter", "改行", 1.5f, true));
            rows.add(r4);
        } else {
            rows.add(keys("1 2 3 4 5 6 7 8 9 0"));
            rows.add(keys("@ # ¥ _ & - + ( ) /"));
            List<Key> r3 = new ArrayList<>();
            r3.add(new Key("more", "=\\<", 1.5f, true));
            r3.addAll(keys("* \" ' : ; ! ?"));
            r3.add(new Key("bs", "⌫", 1.5f, true));
            rows.add(r3);
            List<Key> r4 = new ArrayList<>();
            r4.add(new Key("kana", "あa", 1.5f, true));
            r4.add(new Key(",", ",", 1f, false));
            r4.add(new Key("space", "空白", 4.2f, true));
            r4.add(new Key(".", ".", 1f, false));
            r4.add(new Key("enter", "改行", 1.5f, true));
            rows.add(r4);
        }
        return rows;
    }

    private static List<Key> keys(String s) {
        List<Key> out = new ArrayList<>();
        for (String k : s.split(" ")) out.add(new Key(k, k, 1f, false));
        return out;
    }

    private final class KeyboardView extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<RectF> rects = new ArrayList<>();
        private final List<Key> placed = new ArrayList<>();

        KeyboardView(Context ctx) {
            super(ctx);
            ring.setStyle(Paint.Style.STROKE);
            text.setTextAlign(Paint.Align.CENTER);
            setClickable(true);
        }

        @Override
        protected void onMeasure(int w, int h) {
            int width = MeasureSpec.getSize(w);
            setMeasuredDimension(width, dp(4 * 46 + 3 * 8 + 24));
        }

        private void place() {
            rects.clear();
            placed.clear();
            float pad = dp(8), gap = dp(5), kh = dp(46);
            float y = dp(12);
            for (List<Key> row : keyLayout()) {
                float flex = 0;
                for (Key k : row) flex += k.flex;
                float unit = (getWidth() - pad * 2 - gap * (row.size() - 1)) / flex;
                float x = pad;
                for (Key k : row) {
                    float w = unit * k.flex;
                    rects.add(new RectF(x, y, x + w, y + kh));
                    placed.add(k);
                    x += w + gap;
                }
                y += kh + dp(8);
            }
        }

        @Override
        protected void onDraw(Canvas cv) {
            place();
            fill.setColor(c.surfaceHigh);
            cv.drawRoundRect(0, 0, getWidth(), getHeight(), dp(24), dp(24), fill);
            float d = getResources().getDisplayMetrics().density;
            for (int i = 0; i < rects.size(); i++) {
                Key k = placed.get(i);
                RectF r = rects.get(i);
                boolean on = !k.func && k.id.equals(sel);
                if (k.func) {
                    ring.setColor(c.outline);
                    ring.setAlpha(110);
                    ring.setStrokeWidth(d);
                    ring.setPathEffect(new android.graphics.DashPathEffect(new float[] {4 * d, 3 * d}, 0));
                    RectF in = new RectF(r);
                    in.inset(d / 2, d / 2);
                    cv.drawRoundRect(in, dp(10), dp(10), ring);
                    ring.setPathEffect(null);
                    ring.setAlpha(255);
                } else {
                    fill.setColor(on ? c.primary : c.surface);
                    float rad = on ? dp(16) : dp(10);
                    cv.drawRoundRect(r, rad, rad, fill);
                    if (on) {
                        ring.setColor(c.primary);
                        ring.setStrokeWidth(2 * d);
                        RectF out = new RectF(r);
                        out.inset(-4 * d, -4 * d);
                        cv.drawRoundRect(out, dp(19), dp(19), ring);
                    }
                }
                int fg = k.func ? SettingsActivity.blend(c.onSurfaceVariant, c.surfaceHigh, 0.45f)
                    : on ? c.onPrimary : c.onSurface;
                text.setColor(fg);
                text.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,
                    k.label.length() > 1 ? 12 : 17, getResources().getDisplayMetrics()));
                text.setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                Paint.FontMetrics fm = text.getFontMetrics();
                cv.drawText(k.label, r.centerX(), r.centerY() - (fm.ascent + fm.descent) / 2, text);
                if (!k.func && edits.containsKey(k.id)) {
                    fill.setColor(on ? c.onPrimary : tertiary);
                    cv.drawCircle(r.right - 6 * d, r.top + 6 * d, 3 * d, fill);
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                for (int i = 0; i < rects.size(); i++) {
                    if (rects.get(i).contains(e.getX(), e.getY()) && !placed.get(i).func) {
                        sel = placed.get(i).id;
                        invalidate();
                        rebuildEditor();
                        performClick();
                        break;
                    }
                }
            }
            return true;
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }
    }
}
