package dev.betteronenote.extension;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Offline-capable Liquid Glass popups for Font family (with live search) and Paragraph Styles,
 * driving ONMPageViewModel directly so they always open immediately without internet or a
 * hidden native ribbon fragment.
 */
public final class FontStylePopups {
    private static final class StyleSpec {
        final String label;
        final int ordinal;
        final float textSizeSp;
        final int lightColor;
        final int darkColor;
        final int textStyle;
        final boolean monospace;

        StyleSpec(String label, int ordinal, float textSizeSp, int lightColor, int darkColor, int textStyle, boolean monospace) {
            this.label = label;
            this.ordinal = ordinal;
            this.textSizeSp = textSizeSp;
            this.lightColor = lightColor;
            this.darkColor = darkColor;
            this.textStyle = textStyle;
            this.monospace = monospace;
        }
    }

    // Matches ONMPageViewModel.ParagraphStyle ordinals and native OneNote Styles menu ordering.
    private static final StyleSpec[] STYLES = {
        new StyleSpec("Heading 1", 3, 18.5f, 0xFF1E4E79, 0xFF8CC4FF, Typeface.NORMAL, false),
        new StyleSpec("Heading 2", 4, 16.5f, 0xFF2E75B5, 0xFF7CB7F5, Typeface.NORMAL, false),
        new StyleSpec("Heading 3", 5, 15.0f, 0xFF5B9BD5, 0xFF9AC5F0, Typeface.NORMAL, false),
        new StyleSpec("Heading 4", 6, 14.0f, 0xFF5B9BD5, 0xFF9AC5F0, Typeface.ITALIC, false),
        new StyleSpec("Heading 5", 7, 13.5f, 0xFF2E75B5, 0xFF7CB7F5, Typeface.NORMAL, false),
        new StyleSpec("Heading 6", 8, 13.0f, 0xFF2E75B5, 0xFF7CB7F5, Typeface.ITALIC, false),
        new StyleSpec("Page Title", 1, 20.0f, 0xFF1A1A20, 0xFFF2F2F8, Typeface.NORMAL, false),
        new StyleSpec("Citation", 10, 12.5f, 0xFF595968, 0xFFA8A8B8, Typeface.NORMAL, false),
        new StyleSpec("Quote", 9, 13.5f, 0xFF595968, 0xFFA8A8B8, Typeface.ITALIC, false),
        new StyleSpec("Code", 11, 13.0f, 0xFF1A1A20, 0xFFE6E6F0, Typeface.NORMAL, true),
        new StyleSpec("Normal", 0, 14.0f, 0xFF1A1A20, 0xFFF2F2F8, Typeface.NORMAL, false),
    };

    private FontStylePopups() {}

    public static PopupWindow showFontPicker(Activity activity, View anchor) {
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF2F2F8 : 0xFF1A1A20;
        int muted = dark ? 0xFF8E8E9E : 0xFF70707E;
        int accent = BetterTheme.accentBright(dark);

        View rootView = anchor != null ? anchor.getRootView() : null;
        int winH = (rootView != null && rootView.getHeight() > 0)
            ? rootView.getHeight()
            : activity.getResources().getDisplayMetrics().heightPixels;
        int popupW = TablePopups.dp(activity, 248);
        int popupH = Math.min(TablePopups.dp(activity, 340), Math.round(winH * 0.48f));

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = TablePopups.dp(activity, 8);
        root.setPadding(pad, pad, pad, pad);
        root.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        root.setClipToOutline(true);
        root.setElevation(TablePopups.dp(activity, 14));
        // Prevent auto-focusing the search box so the soft keyboard only appears if the user taps Search.
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);

        EditText search = new EditText(activity);
        search.setHint("Search fonts…");
        search.setHintTextColor(muted);
        search.setTextColor(fg);
        search.setTextSize(13f);
        search.setSingleLine(true);
        search.setBackground(TablePopups.roundedBox(
            dark ? 0x26FFFFFF : 0x14000000,
            dark ? 0x33FFFFFF : 0x22000000,
            TablePopups.dp(activity, 10),
            1
        ));
        int hp = TablePopups.dp(activity, 10);
        int vp = TablePopups.dp(activity, 7);
        search.setPadding(hp, vp, hp, vp);

        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        searchLp.bottomMargin = TablePopups.dp(activity, 6);
        root.addView(search, searchLp);

        final String activeFont = BetterPageBridge.getFontName();
        final FontListAdapter adapter = new FontListAdapter(activity, dark, fg, accent, activeFont);

        ListView lv = new ListView(activity);
        lv.setAdapter(adapter);
        lv.setDivider(null);
        lv.setDividerHeight(0);
        lv.setBackgroundColor(Color.TRANSPARENT);
        lv.setCacheColorHint(Color.TRANSPARENT);
        lv.setVerticalScrollBarEnabled(true);
        lv.setScrollbarFadingEnabled(false);
        root.addView(lv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final PopupWindow popup = new PopupWindow(root, popupW, popupH, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(TablePopups.dp(activity, 14));
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);

        lv.setOnItemClickListener((parent, view, position, id) -> {
            String chosen = adapter.getItem(position);
            popup.dismiss();
            if (chosen != null && !chosen.isEmpty()) {
                BetterPageBridge.setFont(chosen);
            }
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                adapter.setQuery(s != null ? s.toString() : "");
            }
        });

        final BetterPageBridge.FontListListener liveListener = adapter::reload;
        BetterPageBridge.addFontListListener(liveListener);
        popup.setOnDismissListener(() -> BetterPageBridge.removeFontListListener(liveListener));

        // Ask native OneNote to refresh the font list in the background if available,
        // without blocking or hiding our immediately-usable offline list.
        BetterPageBridge.requestFontsListUI();

        TablePopups.showAnchored(popup, root, anchor, false);
        return popup;
    }

    public static PopupWindow showStylesPicker(Activity activity, View anchor) {
        boolean dark = TablePopups.isDark(activity);
        int accent = BetterTheme.accentBright(dark);
        int activeStyle = BetterPageBridge.getParaStyle();

        View rootView = anchor != null ? anchor.getRootView() : null;
        int winH = (rootView != null && rootView.getHeight() > 0)
            ? rootView.getHeight()
            : activity.getResources().getDisplayMetrics().heightPixels;
        int popupW = TablePopups.dp(activity, 212);
        int maxH = Math.min(TablePopups.dp(activity, 420), Math.round(winH * 0.56f));

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = TablePopups.dp(activity, 8);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        card.setClipToOutline(true);
        card.setElevation(TablePopups.dp(activity, 14));

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setBackgroundColor(Color.TRANSPARENT);

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final PopupWindow popup = new PopupWindow(card, popupW, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(TablePopups.dp(activity, 14));

        int rowPadH = TablePopups.dp(activity, 12);
        int rowPadV = TablePopups.dp(activity, 7);
        int cornerPx = TablePopups.dp(activity, 10);

        for (final StyleSpec spec : STYLES) {
            boolean selected = (spec.ordinal == activeStyle);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(rowPadH, rowPadV, rowPadH, rowPadV);
            row.setBackground(rowBackground(dark, selected, cornerPx));

            TextView tv = new TextView(activity);
            tv.setText(spec.label);
            tv.setTextSize(spec.textSizeSp);
            tv.setTextColor(dark ? spec.darkColor : spec.lightColor);
            Typeface base = spec.monospace ? Typeface.MONOSPACE : Typeface.SANS_SERIF;
            tv.setTypeface(Typeface.create(base, spec.textStyle), spec.textStyle);
            tv.setSingleLine(true);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (selected) {
                TextView check = new TextView(activity);
                check.setText("✓");
                check.setTextSize(14f);
                check.setTextColor(accent);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(check, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }

            row.setOnClickListener(v -> {
                popup.dismiss();
                BetterPageBridge.applyParagraphStyle(spec.ordinal);
            });
            list.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Cap popup height on shorter/landscape screens while wrapping cleanly when everything fits.
        card.measure(
            View.MeasureSpec.makeMeasureSpec(popupW, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        if (card.getMeasuredHeight() > maxH) {
            popup.setHeight(maxH);
        }

        TablePopups.showAnchored(popup, card, anchor, false);
        return popup;
    }

    private static RippleDrawable rowBackground(boolean dark, boolean selected, int cornerPx) {
        int ripple = dark ? 0x2EFFFFFF : 0x1E000000;
        int fill = selected ? BetterTheme.accentSelectionFill(dark) : Color.TRANSPARENT;
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.RECTANGLE);
        content.setCornerRadius(cornerPx);
        content.setColor(fill);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(cornerPx);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(ripple), content, mask);
    }

    private static final class FontListAdapter extends BaseAdapter {
        private final Activity activity;
        private final boolean dark;
        private final int fg;
        private final int accent;
        private final String activeFont;
        private final List<String> allFonts = new ArrayList<>();
        private final List<String> visibleFonts = new ArrayList<>();
        private String query = "";

        FontListAdapter(Activity activity, boolean dark, int fg, int accent, String activeFont) {
            this.activity = activity;
            this.dark = dark;
            this.fg = fg;
            this.accent = accent;
            this.activeFont = activeFont;
            reload();
        }

        void reload() {
            allFonts.clear();
            allFonts.addAll(BetterPageBridge.getAvailableFonts());
            applyFilter();
        }

        void setQuery(String q) {
            this.query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
            applyFilter();
        }

        private void applyFilter() {
            visibleFonts.clear();
            for (String f : allFonts) {
                if (query.isEmpty() || f.toLowerCase(Locale.ROOT).contains(query)) {
                    visibleFonts.add(f);
                }
            }
            notifyDataSetChanged();
        }

        @Override public int getCount() { return visibleFonts.size(); }
        @Override public String getItem(int position) { return visibleFonts.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            TextView label;
            TextView check;
            if (convertView instanceof LinearLayout && convertView.getTag() instanceof TextView[]) {
                row = (LinearLayout) convertView;
                TextView[] holder = (TextView[]) convertView.getTag();
                label = holder[0];
                check = holder[1];
            } else {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                int hp = TablePopups.dp(activity, 10);
                int vp = TablePopups.dp(activity, 8);
                row.setPadding(hp, vp, hp, vp);

                label = new TextView(activity);
                label.setTextSize(14f);
                label.setSingleLine(true);
                row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                check = new TextView(activity);
                check.setText("✓");
                check.setTextSize(14f);
                check.setTextColor(accent);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(check, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                row.setTag(new TextView[]{label, check});
            }

            String name = visibleFonts.get(position);
            boolean selected = activeFont != null && activeFont.equalsIgnoreCase(name);
            label.setText(name);
            label.setTextColor(selected ? accent : fg);
            label.setTypeface(previewTypeface(name), selected ? Typeface.BOLD : Typeface.NORMAL);
            check.setVisibility(selected ? View.VISIBLE : View.GONE);
            row.setBackground(rowBackground(dark, selected, TablePopups.dp(activity, 10)));
            return row;
        }

        private static Typeface previewTypeface(String name) {
            String low = name.toLowerCase(Locale.ROOT);
            if (low.contains("mono") || low.contains("courier") || low.contains("consolas") || low.contains("console")) {
                return Typeface.MONOSPACE;
            }
            if (low.contains("serif") && !low.contains("sans")
                || low.contains("times") || low.contains("georgia")
                || low.contains("cambria") || low.contains("garamond")
                || low.contains("palatino") || low.contains("antiqua")) {
                return Typeface.SERIF;
            }
            return Typeface.SANS_SERIF;
        }
    }
}
