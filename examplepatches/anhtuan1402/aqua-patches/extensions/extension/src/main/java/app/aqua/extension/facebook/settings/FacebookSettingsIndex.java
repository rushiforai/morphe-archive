package app.aqua.extension.facebook.settings;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Pattern;

import app.aqua.extension.facebook.shared.FacebookUi;

/** One dialog owns its index and the original controls. Searching never rebuilds a row. */
final class FacebookSettingsIndex {
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private final Activity activity;
    private final boolean vi, dark;
    private final LinearLayout content;
    private final ArrayList<Section> sections = new ArrayList<>();
    private final TextView empty;
    private Section ads;
    private int previousY;

    FacebookSettingsIndex(Activity activity, LinearLayout root, ScrollView scroll,
                          LinearLayout content, boolean vi, boolean dark) {
        this.activity = activity;
        this.vi = vi;
        this.dark = dark;
        this.content = content;
        empty = FacebookUi.label(activity, vi ? "Không tìm thấy cài đặt" : "No matching settings",
            15, secondary(), false);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(16), dp(32), dp(16), dp(32));
        empty.setVisibility(View.GONE);
        content.addView(empty);

        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(FacebookUi.roundedRect(dark ? 0xFF202124 : 0xFFFFFFFF, dp(20)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(14), 0, dp(14), dp(8));
        root.addView(bar, lp);
        EditText search = new EditText(activity);
        search.setSingleLine(true);
        search.setTextSize(16);
        search.setBackground(null);
        search.setPadding(dp(18), dp(10), dp(12), dp(10));
        search.setMinHeight(dp(48));
        search.setHint(vi ? "Tìm trong cài đặt" : "Search settings");
        search.setTextColor(dark ? 0xFFF2F3F5 : 0xFF15171A);
        search.setHintTextColor(secondary());
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setOnEditorActionListener((v, action, event) -> {
            InputMethodManager ime = activity.getSystemService(InputMethodManager.class);
            if (ime != null) ime.hideSoftInputFromWindow(v.getWindowToken(), 0);
            return true;
        });
        bar.addView(search, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView clear = FacebookUi.label(activity, "×", 22, secondary(), false);
        clear.setContentDescription(vi ? "Xóa tìm kiếm" : "Clear search");
        clear.setGravity(Gravity.CENTER);
        clear.setVisibility(View.GONE);
        clear.setOnClickListener(v -> search.setText(""));
        bar.addView(clear, dp(48), dp(48));
        // Do not open the IME until the user taps the search field.
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        search.addTextChangedListener(new TextWatcher() {
            private boolean searching;
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) {
                clear.setVisibility(text.length() == 0 ? View.GONE : View.VISIBLE);
                String query = normalize(text.toString());
                if (!searching && !query.isEmpty()) previousY = scroll.getScrollY();
                searching = !query.isEmpty();
                boolean any = false;
                for (Section section : sections) any |= section.filter(query);
                empty.setVisibility(any ? View.GONE : View.VISIBLE);
                scroll.post(() -> scroll.scrollTo(0, searching ? 0 : previousY));
            }
        });
    }

    static String normalize(String text) {
        String lower = text.trim().toLowerCase(Locale.ROOT).replace('đ', 'd');
        return MARKS.matcher(Normalizer.normalize(lower, Normalizer.Form.NFD)).replaceAll("");
    }

    private int dp(int value) { return FacebookUi.dp(activity, value); }
    private int secondary() { return dark ? 0xFFB8BDC7 : 0xFF565E6A; }

    void add(String title, LinearLayout card) {
        sections.add(new Section(title, card));
    }

    void addAds(String title, LinearLayout card) {
        ads = new Section(title, card);
        sections.add(ads);
        refreshAds();
    }

    void refreshAds() {
        if (ads == null) return;
        int enabled = 0;
        int total = 0;
        for (int i = 0; i < ads.card.getChildCount(); i++) {
            View row = ads.card.getChildAt(i);
            if (!(row instanceof LinearLayout)) continue;
            LinearLayout group = (LinearLayout) row;
            View last = group.getChildAt(group.getChildCount() - 1);
            if (last instanceof CompoundButton) {
                total++;
                if (((CompoundButton) last).isChecked()) enabled++;
            }
        }
        ads.summary.setText(vi ? "Đang chặn " + enabled + "/" + total + " vị trí"
            : enabled + " of " + total + " placements blocked");
    }

    private static void collectText(View v, StringBuilder out) {
        if (v instanceof TextView) out.append(' ').append(((TextView) v).getText());
        if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) v;
            for (int i = 0; i < group.getChildCount(); i++) collectText(group.getChildAt(i), out);
        }
    }

    private final class Section {
        final LinearLayout panel, card, heading;
        final TextView summary, arrow;
        final String name;
        final String[] labels;
        boolean expanded;

        Section(String title, LinearLayout card) {
            this.card = card;
            name = normalize(title);
            panel = FacebookUi.makeCard(activity, dark);
            ((LinearLayout.LayoutParams) panel.getLayoutParams()).bottomMargin = dp(9);
            heading = new LinearLayout(activity);
            heading.setGravity(Gravity.CENTER_VERTICAL);
            heading.setMinimumHeight(dp(56));
            heading.setPadding(dp(18), dp(14), dp(16), dp(14));
            LinearLayout text = new LinearLayout(activity);
            text.setOrientation(LinearLayout.VERTICAL);
            text.addView(FacebookUi.label(activity, title, 16, dark ? 0xFFF3F4F6 : 0xFF15171A, true));
            summary = FacebookUi.label(activity, "", 13, secondary(), false);
            summary.setPadding(0, dp(3), 0, 0);
            summary.setSingleLine(true);
            summary.setEllipsize(android.text.TextUtils.TruncateAt.END);
            text.addView(summary);
            heading.addView(text, new LinearLayout.LayoutParams(0, -2, 1f));
            arrow = FacebookUi.label(activity, "›", 26, FacebookUi.accent(dark), false);
            arrow.setGravity(Gravity.CENTER);
            heading.addView(arrow, dp(32), dp(32));
            panel.addView(heading);
            card.setBackground(null);
            card.setPadding(0, 0, 0, dp(4));
            panel.addView(card);
            content.addView(panel);
            labels = new String[card.getChildCount()];
            StringBuilder preview = new StringBuilder();
            for (int i = 0; i < labels.length; i++) {
                View row = card.getChildAt(i);
                if (!(row instanceof ViewGroup)) continue; // divider
                StringBuilder words = new StringBuilder();
                collectText(row, words);
                labels[i] = normalize(words.toString());
                View col = ((ViewGroup) row).getChildAt(0);
                if (col instanceof LinearLayout && ((LinearLayout) col).getChildAt(0) instanceof TextView) {
                    if (preview.length() > 0) preview.append(" · ");
                    preview.append(((TextView) ((LinearLayout) col).getChildAt(0)).getText());
                }
            }
            summary.setText(preview);
            heading.setOnClickListener(v -> {
                expanded = !expanded;
                filter("");
            });
            filter("");
        }

        boolean filter(String query) {
            boolean searching = !query.isEmpty();
            boolean whole = name.contains(query) || (this == ads &&
                (query.equals("ads") || query.equals("quang cao") || query.equals("chan qc")));
            boolean shown = false;
            View divider = null;
            for (int i = 0; i < labels.length; i++) {
                View row = card.getChildAt(i);
                if (labels[i] == null) {
                    divider = row;
                    row.setVisibility(View.GONE);
                    continue;
                }
                boolean match = whole || labels[i].contains(query);
                row.setVisibility(match ? View.VISIBLE : View.GONE);
                if (shown && match && divider != null) divider.setVisibility(View.VISIBLE);
                divider = null;
                shown |= match;
            }
            panel.setVisibility(shown ? View.VISIBLE : View.GONE);
            heading.setClickable(!searching);
            heading.setFocusable(!searching);
            arrow.setVisibility(searching ? View.GONE : View.VISIBLE);
            arrow.setRotation(expanded ? 90 : 0);
            arrow.setContentDescription(expanded ? (vi ? "Thu gọn" : "Collapse") : (vi ? "Mở rộng" : "Expand"));
            summary.setVisibility(searching || summary.length() == 0 ? View.GONE : View.VISIBLE);
            card.setVisibility(searching || expanded ? View.VISIBLE : View.GONE);
            return shown;
        }
    }
}
