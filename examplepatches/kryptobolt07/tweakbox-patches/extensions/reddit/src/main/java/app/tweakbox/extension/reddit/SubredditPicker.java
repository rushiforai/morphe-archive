package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static app.tweakbox.extension.reddit.ActivityFilters.str;
import static app.tweakbox.extension.reddit.ChatSearchUi.*;

/** Local search over the profile's known communities. Image work is limited to visible rows. */
final class SubredditPicker extends BaseAdapter {
    private final Activity host;
    private final String active;
    private List<String> visible;
    private boolean reset = true;

    private SubredditPicker(Activity host, String active, List<String> names) {
        this.host = host;
        this.active = active;
        visible = names;
    }

    static List<String> match(List<String> names, String raw) {
        String term = raw.trim().toLowerCase(Locale.ROOT);
        if (term.startsWith("r/")) term = term.substring(2).trim();
        if (term.isEmpty()) return names;
        List<String> matches = new ArrayList<>();
        for (String name : names) if (name.toLowerCase(Locale.ROOT).contains(term)) matches.add(name);
        return matches;
    }

    static void show(List<String> names, String active, Consumer<String> select) {
        Activity a = FeedCalendar.activity();
        if (!FeedCalendar.available() || a == null) return;
        SubredditPicker adapter = new SubredditPicker(a, active, names);
        Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        int margin = dp(a, 16), fg = color(a, "rdt_body_text_color"), meta = color(a, "rdt_meta_text_color");
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(color(a, "rdt_body_color"));
        surface.setCornerRadii(new float[]{margin, margin, margin, margin, 0, 0, 0, 0});
        body.setBackground(surface);
        body.setPadding(0, margin, 0, margin);
        TextView title = text(a, "Body");
        title.setText(str("filter_community", "Subreddit"));
        title.setTextColor(fg);
        title.setGravity(Gravity.CENTER);
        body.addView(title, -1, -2);

        LinearLayout bar = new LinearLayout(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable field = new GradientDrawable();
        field.setColor(color(a, "rdt_field_color"));
        field.setCornerRadius(dp(a, 24));
        bar.setBackground(field);
        bar.setPaddingRelative(margin, 0, 0, 0);
        LinearLayout.LayoutParams bounds = new LinearLayout.LayoutParams(-1, dp(a, 48));
        bounds.setMargins(margin, margin, margin, margin / 2);
        body.addView(bar, bounds);
        ImageView lens = new ImageView(a);
        lens.setImageResource(icon(a, "icon_search"));
        lens.setColorFilter(meta);
        bar.addView(lens, dp(a, 20), dp(a, 20));
        EditText input = new EditText(a);
        if (Diagnostics.RECORDING) Diagnostics.watch(input, "community.editor");
        input.setBackground(null);
        input.setSingleLine();
        input.setTextSize(16);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setTextColor(fg);
        input.setHintTextColor(meta);
        input.setHint(str("filter_search_communities", "Search subreddits"));
        input.setPaddingRelative(margin / 2, 0, margin / 2, 0);
        bar.addView(input, new LinearLayout.LayoutParams(0, -1, 1));
        ImageView clear = new ImageView(a);
        clear.setPadding(dp(a, 14), dp(a, 10), dp(a, 14), dp(a, 10));
        clear.setImageResource(icon(a, "icon_close"));
        clear.setContentDescription(str("filter_clear_search", "Clear search"));
        clear.setColorFilter(meta);
        clear.setVisibility(View.GONE);
        if (Diagnostics.RECORDING) Diagnostics.watch(clear, "community.clear");
        clear.setOnClickListener(v -> input.getText().clear());
        bar.addView(clear, dp(a, 48), -1);

        ListView list = new ListView(a);
        list.setDivider(null);
        list.setAdapter(adapter);
        body.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView empty = text(a, "Body");
        empty.setTextColor(meta);
        empty.setGravity(Gravity.CENTER);
        empty.setText(str("filter_no_communities", "No matching subreddits"));
        body.addView(empty, -1, dp(a, 64));
        list.setEmptyView(empty);
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                clear.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
                adapter.visible = match(names, s.toString());
                adapter.reset = adapter.visible == names;
                adapter.notifyDataSetChanged();
                list.setSelection(0);
            }
        });
        if (Diagnostics.RECORDING) Diagnostics.delegated(list, "community.results");
        list.setOnItemClickListener((parent, view, pos, id) -> {
            String next = adapter.getItem(pos);
            dialog.dismiss();
            if (!java.util.Objects.equals(active, next)) select.accept(next);
        });
        dialog.setContentView(body);
        Window window = dialog.getWindow();
        window.setGravity(Gravity.BOTTOM);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dialog.show();
        window.setLayout(-1, a.getWindow().getDecorView().getHeight() * 2 / 3);
    }

    static String iconUrl(String name) {
        if (name == null) return "";
        JSONObject record = AuthorIcons.community(name);
        if (record == null) record = Archive.session().knownCommunity(name);
        if (record == null) return "";
        return ActivityCards.sanitizeRedditUrl(record.optString("community_icon", record.optString("icon_img")));
    }

    @Override public int getCount() { return visible.size() + (reset ? 1 : 0); }
    @Override public long getItemId(int position) { return position; }
    @Override public String getItem(int position) {
        return reset && position == 0 ? null : visible.get(position - (reset ? 1 : 0));
    }

    @Override public View getView(int position, View convert, ViewGroup parent) {
        LinearLayout row = (LinearLayout) convert;
        if (row == null) {
            row = new LinearLayout(host);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int pad = dp(host, 16), size = dp(host, 32);
            row.setPadding(pad, 0, pad, 0);
            row.setMinimumHeight(dp(host, 52));
            row.addView(new ImageView(host), size, size);
            TextView label = text(host, "Body");
            label.setTextColor(color(host, "rdt_body_text_color"));
            label.setPaddingRelative(pad, 0, 0, 0);
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
            ImageView tick = new ImageView(host);
            tick.setImageResource(icon(host, "icon_checkmark"));
            tick.setColorFilter(color(host, "rdt_body_text_color"));
            row.addView(tick, -2, -2);
        }
        String name = getItem(position);
        ChatPeople.bindCommunity((ImageView) row.getChildAt(0), iconUrl(name), icon(host, "icon_community"));
        ((TextView) row.getChildAt(1)).setText(name == null ? str("filter_everywhere", "All subreddits") : ArchiveModel.prefixed(name));
        row.setSelected(java.util.Objects.equals(name, active));
        row.getChildAt(2).setVisibility(row.isSelected() ? View.VISIBLE : View.GONE);
        if (Diagnostics.RECORDING) Diagnostics.delegated(row, "community.row");
        return row;
    }
}
