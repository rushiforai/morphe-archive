package com.waze.gw;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
import static com.waze.gw.SettingsCatalog.tr;

/** Home and search share a catalog and never create the detail views as a side effect. */
final class SettingsHome {
    interface Host {
        String title(String id);
        void back();
        void search();
        void open(String id);
        void choose(SettingsCatalog.Result result);
    }

    private final Host host;
    private final Context context;
    private final SettingsRows rows;
    private final SettingsTheme theme;
    private final Map<String,View> items = new HashMap<>();
    private List<SettingsCatalog.Result> index;
    private EditText input;
    private LinearLayout results;
    private ScrollView resultsScroll;
    private String query = "";
    private int resultY;
    private final Runnable filter = this::updateResults;

    SettingsHome(Context context, SettingsRows rows, Host host) {
        this.context = context;
        this.rows = rows;
        this.theme = rows.theme;
        this.host = host;
    }

    private int dp(int n) { return theme.dp(n); }

    LinearLayout build(ScrollView scroll, boolean wide) {
        LinearLayout panel = rows.layout(false);
        panel.setBackgroundColor(theme.background);
        int edge = dp(wide ? 12 : 16);
        panel.setPadding(edge,dp(6),edge,0);
        LinearLayout top = rows.layout(true);
        top.addView(rows.iconButton("arrow_back", I18n.tr(wide ? "hud_link.back" : "settings.back_to_waze"),
                v -> host.back()));
        TextView title = rows.label(I18n.tr("settings.waze_mod_settings"), wide ? 21 : 24, theme.text, true);
        title.setAccessibilityHeading(true);
        top.addView(title, new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        panel.addView(top);
        LinearLayout search = rows.layout(true);
        search.setMinimumHeight(dp(54));
        search.setPadding(dp(18),dp(8),dp(16),dp(8));
        rows.ripple(search, theme.raised, 28, 28);
        search.addView(rows.icon("search",24,theme.secondary));
        TextView prompt = rows.label(tr("search"),16,theme.secondary,false);
        prompt.setPaddingRelative(dp(14),0,0,0);
        search.addView(prompt);
        search.setOnClickListener(v -> host.search());
        search.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT);
        lp.setMargins(0,dp(10),0,dp(10));
        panel.addView(search,lp);

        LinearLayout list = rows.layout(false);
        list.setPadding(0,0,0,dp(20));
        items.clear();
        String group = "";
        for (SettingsCatalog.Page p : SettingsCatalog.PAGES) {
            if (!group.equals(p.group)) {
                group = p.group;
                rows.section(list, tr(group));
            }
            String hint = p.id.equals("device") ? tr("device_hint")
                    : p.id.equals("apps") ? tr("apps_hint") : null;
            SettingsRows.Item item = entry(list,p,host.title(p.id),hint);
            item.setOnClickListener(v -> host.open(p.id));
            items.put(p.id,item);
        }
        rows.group(list);
        TextView version = rows.label(ModBuildInfo.versionLabel(context), 13, theme.secondary, true);
        version.setGravity(Gravity.CENTER);
        version.setPadding(dp(6),dp(16),dp(6),dp(16));
        list.addView(version, MATCH_PARENT, WRAP_CONTENT);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(list);
        panel.addView(scroll,new LinearLayout.LayoutParams(MATCH_PARENT,0,1));
        return panel;
    }

    private SettingsRows.Item entry(LinearLayout list, SettingsCatalog.Page page, String title, String hint) {
        SettingsRows.Item row = rows.item(list,true);
        row.setFocusable(true);
        row.setPaddingRelative(dp(14),dp(12),dp(12),dp(12));
        int tint;
        switch (page.group) {
            case "driving": tint = theme.light ? 0xff904805 : 0xffffb77c; break;
            case "connections": tint = theme.light ? 0xff6146a8 : 0xffcbb5ff; break;
            case "system": tint = theme.light ? 0xff235f99 : 0xff9dcaff; break;
            default: tint = theme.primary;
        }
        row.addView(rows.pageIcon(page.icon,tint));
        LinearLayout labels = rows.layout(false);
        labels.setPaddingRelative(dp(14),0,dp(5),0);
        labels.addView(rows.label(title,16,theme.text,true));
        if (hint != null) {
            TextView sub = rows.label(hint,13,theme.secondary,false);
            sub.setPadding(0,dp(5),0,0);
            labels.addView(sub);
        }
        row.addView(labels,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        row.addView(rows.icon("chevron_right",20,theme.secondary));
        return row;
    }

    void select(String page) {
        int i = 0;
        for (SettingsCatalog.Page p : SettingsCatalog.PAGES) {
            View item = items.get(p.id);
            boolean checked = p.id.equals(page);
            boolean first = i == 0 || !SettingsCatalog.PAGES[i-1].group.equals(p.group);
            boolean last = ++i == SettingsCatalog.PAGES.length || !SettingsCatalog.PAGES[i].group.equals(p.group);
            if (item == null) continue;
            item.setSelected(checked);
            rows.ripple(item, checked ? theme.container : theme.surface, first ? 20 : SettingsRows.INNER_RADIUS, last ? 20 : SettingsRows.INNER_RADIUS);
        }
    }

    LinearLayout searchPanel(boolean focus) {
        LinearLayout panel = rows.layout(false);
        panel.setBackgroundColor(theme.background);
        panel.setPadding(dp(14),dp(12),dp(14),0);
        LinearLayout bar = rows.layout(true);
        bar.setBackground(theme.shape(theme.raised,28,28));
        bar.setPadding(dp(4),dp(4),dp(4),dp(4));
        bar.addView(rows.iconButton("arrow_back", I18n.tr("hud_link.back"), v -> host.back()));
        input = new EditText(context);
        input.setBackground(null);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        input.setTextSize(16);
        input.setTextColor(theme.text);
        input.setHintTextColor(theme.secondary);
        input.setHint(tr("search"));
        input.setText(query);
        input.setSelection(query.length());
        bar.addView(input,new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));
        ImageView clear = rows.iconButton("close", tr("clear"), v -> input.setText(""));
        clear.setVisibility(query.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        bar.addView(clear);
        panel.addView(bar);
        resultsScroll = new ScrollView(context);
        results = rows.layout(false);
        results.setPadding(0,dp(12),0,dp(16));
        resultsScroll.addView(results);
        panel.addView(resultsScroll,new LinearLayout.LayoutParams(MATCH_PARENT,0,1));
        index = SettingsCatalog.index(host::title, Gateway.canReport());
        updateResults();
        ScrollView scroller = resultsScroll;
        scroller.post(() -> scroller.scrollTo(0, resultY));
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                query = s.toString();
                resultY = 0;
                resultsScroll.scrollTo(0,0);
                clear.setVisibility(query.isEmpty() ? View.INVISIBLE : View.VISIBLE);
                results.removeCallbacks(filter);
                results.removeAllViews();
                results.postDelayed(filter, query.isEmpty() ? 0 : 100);
            }
        });
        input.setOnEditorActionListener((v, action, event) -> {
            hideKeyboard();
            return true;
        });
        if (focus) {
            input.requestFocus();
            input.post(() -> {
                if (input != null && input.isAttachedToWindow())
                    context.getSystemService(InputMethodManager.class).showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
            });
        }
        return panel;
    }

    private void updateResults() {
        results.removeAllViews();
        String term = SettingsCatalog.fold(query);
        String[] tokens = term.split(" ");
        for (SettingsCatalog.Result result : index) {
            if (term.isEmpty() ? !result.key.isEmpty() : !result.matches(tokens)) continue;
            SettingsRows.Item row = entry(results,result.page,result.label,
                    result.key.isEmpty() ? null : host.title(result.page.id));
            row.setOnClickListener(v -> host.choose(result));
        }
        if (results.getChildCount() == 0) {
            TextView empty = rows.label(tr("empty"),16,theme.secondary,false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(10),dp(32),dp(10),dp(20));
            results.addView(empty);
        }
        rows.group(results);
    }

    void hideKeyboard() {
        if (input != null) context.getSystemService(InputMethodManager.class)
                .hideSoftInputFromWindow(input.getWindowToken(),0);
    }

    String query() { return query; }
    int position() { return resultsScroll == null ? resultY : resultsScroll.getScrollY(); }
    void restore(String term, int y) { query = term; resultY = y; }
    void leave(boolean reset) {
        hideKeyboard();
        if (results != null) results.removeCallbacks(filter);
        resultY = reset ? 0 : position();
        if (reset) query = "";
        input = null;
        resultsScroll = null;
        results = null;
        index = null;
    }
}
