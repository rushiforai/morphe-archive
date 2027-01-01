package app.voidhack.extension.applemusic.smartplaylist;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;

final class SmartPlaylistPicker extends SmartPlaylistPage {
    private final List<Source> all = new ArrayList<>();
    private final List<Source> visible = new ArrayList<>();
    private final LinkedHashSet<Long> selected = new LinkedHashSet<>();
    private final Rows rows = new Rows();
    private final ListView list = new ListView(activity);
    private final TextView confirm;

    SmartPlaylistPicker(Activity activity, Map<Long, String> sources, Long single, Consumer<List<Long>> accept) {
        super(activity, "pick_playlist");
        Map<String, Source> previous = new HashMap<>();
        for (Map.Entry<Long, String> entry : sources.entrySet()) {
            Source source = new Source(entry.getKey(), entry.getValue());
            Source other = previous.put(source.title, source);
            if (other != null) {
                if (other.number == 0) other.number = 1;
                source.number = other.number + 1;
            }
            all.add(source);
        }
        if (single != null) selected.add(single);
        visible.addAll(all);
        addSearch();

        TextView empty = text(label(all.isEmpty() ? "empty_sources" : "no_matches"), 15, false, ui.secondary);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(24), 0, dp(24), 0);
        root.addView(empty, new LinearLayout.LayoutParams(-1, 0, 1));
        list.setEmptyView(empty);
        list.setBackgroundColor(ui.card);
        list.setDivider(new ColorDrawable(ui.divider));
        list.setDividerHeight(1);
        list.setAdapter(rows);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));

        if (single == null) {
            confirm = text("", 16, true, Color.luminance(ui.accent) > .179 ? Color.BLACK : Color.WHITE);
            confirm.setGravity(Gravity.CENTER);
            confirm.setMinimumHeight(dp(50));
            confirm.setBackground(ui.button(ui.accent, 25, 0));
            confirm.setFocusable(true);
            confirm.setOnClickListener(v -> {
                if (!dialog.isShowing() || selected.isEmpty()) return;
                dialog.dismiss();
                accept.accept(new ArrayList<>(selected));
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(dp(16), dp(12), dp(16), dp(12));
            root.addView(confirm, params);
            updateCount();
        } else {
            confirm = null;
        }
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (!dialog.isShowing()) return;
            if (single != null) {
                dialog.dismiss();
                accept.accept(Collections.singletonList(id));
                return;
            }
            if (!selected.add(id)) selected.remove(id);
            ((Row) view).check(selected.contains(id));
            updateCount();
        });
    }

    private void updateCount() {
        confirm.setText(label("add_count", selected.size()));
        confirm.setEnabled(!selected.isEmpty());
        confirm.setAlpha(selected.isEmpty() ? .4f : 1f);
    }

    private void addSearch() {
        LinearLayout bar = ui.group(false);
        bar.setBackground(round(ui.dark ? ui.card : 0xFFE5E5EA, 12));
        bar.setPaddingRelative(dp(12), 0, dp(2), 0);
        bar.addView(ui.icon(Symbol.SEARCH, ui.secondary, 18, 18));
        EditText search = new EditText(activity);
        search.setHint(label("search"));
        search.setHintTextColor(ui.secondary);
        search.setTextColor(ui.primary);
        search.setTextSize(16);
        search.setSingleLine();
        search.setImeOptions(EditorInfo.IME_ACTION_DONE);
        search.setBackground(null);
        search.setPadding(dp(8), dp(5), dp(8), dp(5));
        search.setMinimumHeight(dp(44));
        bar.addView(search, new LinearLayout.LayoutParams(0, -2, 1));
        ImageView clear = ui.icon(Symbol.CLEAR, ui.secondary, 18, 44);
        clear.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        clear.setContentDescription(label("clear"));
        clear.setFocusable(true);
        clear.setBackground(ui.button(Color.TRANSPARENT, 22, 0));
        clear.setOnClickListener(v -> search.setText(""));
        clear.setVisibility(View.GONE);
        bar.addView(clear);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dp(16), dp(4), dp(16), dp(12));
        root.addView(bar, params);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                clear.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
                String query = s.toString().trim().toLowerCase(Locale.ROOT);
                visible.clear();
                for (Source source : all) {
                    if (source.searchTitle.contains(query)) visible.add(source);
                }
                rows.notifyDataSetChanged();
                list.setSelection(0);
            }
        });
    }

    private static final class Source {
        final long id;
        final String title, searchTitle;
        int number;

        Source(long id, String title) {
            this.id = id;
            this.title = title;
            searchTitle = title.toLowerCase(Locale.ROOT);
        }
    }

    private final class Rows extends BaseAdapter {
        @Override public int getCount() { return visible.size(); }
        @Override public Source getItem(int position) { return visible.get(position); }
        @Override public long getItemId(int position) { return getItem(position).id; }

        @Override public View getView(int position, View recycled, ViewGroup parent) {
            Row row = recycled instanceof Row ? (Row) recycled : new Row();
            Source source = getItem(position);
            row.title.setText(source.title);
            row.number.setText(source.number == 0 ? "" : "· " + source.number);
            row.check(selected.contains(source.id));
            return row;
        }
    }

    private final class Row extends LinearLayout {
        final TextView title = text("", 16, false, ui.primary);
        final TextView number = text("", 14, false, ui.secondary);
        final ImageView mark = ui.icon(Symbol.CHECK, ui.link, 20, 28);

        Row() {
            super(activity);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(dp(56));
            setPadding(dp(16), dp(8), dp(16), dp(8));
            ImageView icon = ui.icon(Symbol.LIST, ui.link, 20, 34);
            icon.setBackground(round(ui.recessed, 8));
            addView(icon);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            title.setPaddingRelative(dp(12), 0, dp(8), 0);
            addView(title, new LayoutParams(0, -2, 1));
            addView(number);
            addView(mark);
        }

        void check(boolean checked) {
            mark.setVisibility(checked ? VISIBLE : INVISIBLE);
        }

        @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setCheckable(true);
            info.setChecked(mark.getVisibility() == VISIBLE);
        }
    }
}
