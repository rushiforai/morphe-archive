package com.akshaykadam.pixelboard.extension.rambler;

import android.content.Context;
import android.content.res.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.List;

/** Reversible wrapper around the stock clip list adding Recent | History tabs and a History list. */
final class ClipHistoryPanel {
    private static final int PREVIEW_CHARS = 300, MENU_PIN = 1, MENU_UNPIN = 2, MENU_DELETE = 3;
    final View stock;
    boolean history;
    private final ViewGroup parent;
    private final int index, color;
    private final ViewGroup.LayoutParams originalParams;
    private final FrameLayout wrapper, stockHolder;
    private final LinearLayout tabs, rows;
    private final ScrollView scroll;
    private final TextView recentTab, historyTab;
    private boolean installed;
    private PopupMenu menu;

    ClipHistoryPanel(View stock) {
        this.stock = stock;
        parent = (ViewGroup) stock.getParent();
        if (parent == null || !parent.getClass().getName().equals("androidx.constraintlayout.widget.ConstraintLayout"))
            throw new IllegalArgumentException("Unexpected clipboard parent");
        index = parent.indexOfChild(stock); originalParams = stock.getLayoutParams(); color = textColor(parent);
        Context ctx = stock.getContext();
        wrapper = new FrameLayout(ctx); wrapper.setId(View.generateViewId()); wrapper.setSaveEnabled(false);
        stockHolder = new FrameLayout(ctx); stockHolder.setSaveEnabled(false);
        tabs = new LinearLayout(ctx); tabs.setGravity(Gravity.CENTER); tabs.setPadding(dp(8), dp(6), dp(8), dp(6));
        recentTab = tab("Recent"); historyTab = tab("History");
        LinearLayout.LayoutParams first = new LinearLayout.LayoutParams(dp(104), dp(32)); first.rightMargin = dp(8);
        tabs.addView(recentTab, first); tabs.addView(historyTab, new LinearLayout.LayoutParams(dp(104), dp(32)));
        rows = new LinearLayout(ctx); rows.setOrientation(LinearLayout.VERTICAL); rows.setPadding(dp(8), dp(4), dp(8), dp(8));
        scroll = new ScrollView(ctx); scroll.setFillViewport(true); scroll.setSaveEnabled(false);
        scroll.addView(rows, new ScrollView.LayoutParams(-1, -2)); scroll.setVisibility(View.GONE);
        recentTab.setOnClickListener(v -> guard(this::recent));
        historyTab.setOnClickListener(v -> guard(() -> {
            if (history) return;
            history = true; rows.removeAllViews(); rows.addView(label("Loading history…"));
            stockHolder.setVisibility(View.INVISIBLE); scroll.scrollTo(0, 0); scroll.setVisibility(View.VISIBLE);
            selectTabs(); GboardRamblerClipHistory.load(this);
        }));
    }

    boolean installed() { return installed; }
    void recent() { history = false; scroll.setVisibility(View.GONE); rows.removeAllViews(); stockHolder.setVisibility(View.VISIBLE); selectTabs(); }

    void install() {
        try {
            parent.removeView(stock);
            installed = true; // Allows rollback if a subsequent addView fails.
            parent.addView(wrapper, index, originalParams);
            stockHolder.addView(stock, new FrameLayout.LayoutParams(-1, -1));
            wrapper.addView(stockHolder, below()); wrapper.addView(scroll, below());
            wrapper.addView(tabs, new FrameLayout.LayoutParams(-1, dp(44), Gravity.TOP));
            recent();
        } catch (Throwable failure) { restore(); throw failure; }
    }

    void showRows(List<String> clips, List<String> pinned, boolean canPin) {
        if (!installed || !history) return;
        rows.removeAllViews();
        if (clips.isEmpty()) rows.addView(label("No clipboard history yet"));
        for (String text : clips) {
            boolean isPinned = pinned.contains(text);
            String preview = text.length() > PREVIEW_CHARS ? text.substring(0, PREVIEW_CHARS) + "…" : text;
            TextView row = label(isPinned ? "📌 " + preview : preview);
            row.setMaxLines(3); row.setEllipsize(TextUtils.TruncateAt.END); row.setMinHeight(dp(48));
            row.setBackground(pill(isPinned ? 0x1c : 0x10)); row.setContentDescription((isPinned ? "Pinned clip: " : "Clip: ") + preview);
            row.setOnClickListener(v -> guard(() -> GboardRamblerClipHistory.paste(text)));
            row.setOnLongClickListener(v -> showRowMenu(row, text, isPinned, canPin));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(4); rows.addView(row, lp);
        }
    }

    private boolean showRowMenu(TextView row, String text, boolean isPinned, boolean canPin) {
        try {
            if (menu != null) menu.dismiss();
            PopupMenu pm = menu = new PopupMenu(stock.getContext(), row);
            if (isPinned) pm.getMenu().add(Menu.NONE, MENU_UNPIN, Menu.NONE, "Unpin");
            else if (canPin) pm.getMenu().add(Menu.NONE, MENU_PIN, Menu.NONE, "Pin");
            pm.getMenu().add(Menu.NONE, MENU_DELETE, Menu.NONE, "Delete");
            pm.setOnMenuItemClickListener(item -> { int id = item.getItemId(); guard(() -> { if (id == MENU_DELETE) GboardRamblerClipHistory.delete(text); else GboardRamblerClipHistory.pin(text, id == MENU_PIN); }); return true; });
            pm.show(); return true;
        } catch (Throwable ignored) { return false; }
    }

    void restore() {
        if (!installed) return;
        if (menu != null) { menu.dismiss(); menu = null; }
        if (stock.getParent() == stockHolder) stockHolder.removeView(stock);
        if (wrapper.getParent() == parent) parent.removeView(wrapper);
        if (stock.getParent() == null) parent.addView(stock, Math.min(index, parent.getChildCount()), originalParams);
        installed = false; history = false; rows.removeAllViews();
    }

    private FrameLayout.LayoutParams below() { FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-1, -1); p.topMargin = dp(44); return p; }
    private GradientDrawable pill(int alpha) { GradientDrawable bg = new GradientDrawable(); bg.setCornerRadius(dp(16)); bg.setColor((color & 0xffffff) | (alpha << 24)); return bg; }
    private int dp(int value) { return Math.round(value * stock.getResources().getDisplayMetrics().density); }
    private void guard(Runnable action) { try { action.run(); } catch (Throwable ignored) { GboardRamblerClipHistory.closePanel(); } }

    private TextView label(String text) {
        TextView v = new TextView(stock.getContext());
        v.setText(text); v.setTextColor(color); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        v.setGravity(Gravity.CENTER_VERTICAL); v.setPadding(dp(12), dp(10), dp(12), dp(10)); v.setSaveEnabled(false); return v;
    }

    private TextView tab(String text) {
        TextView v = label(text);
        v.setPadding(dp(10), 0, dp(10), 0); v.setGravity(Gravity.CENTER); v.setSingleLine(true); v.setFocusable(true); v.setContentDescription(text + " clipboard tab"); return v;
    }

    private void selectTabs() {
        recentTab.setSelected(!history); historyTab.setSelected(history);
        recentTab.setTypeface(null, history ? Typeface.NORMAL : Typeface.BOLD); historyTab.setTypeface(null, history ? Typeface.BOLD : Typeface.NORMAL);
        recentTab.setBackground(pill(history ? 0x0a : 0x2a)); historyTab.setBackground(pill(history ? 0x2a : 0x0a));
    }

    private static int textColor(View view) {
        TextView found = findText(view);
        if (found != null) return found.getCurrentTextColor();
        TypedArray colors = view.getContext().obtainStyledAttributes(new int[] {android.R.attr.textColorPrimary});
        try { ColorStateList value = colors.getColorStateList(0); if (value == null) throw new IllegalStateException("No panel text color"); return value.getDefaultColor(); }
        finally { colors.recycle(); }
    }

    private static TextView findText(View view) {
        if (view instanceof TextView && view.getVisibility() == View.VISIBLE) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) { TextView found = findText(g.getChildAt(i)); if (found != null) return found; }
        }
        return null;
    }
}
