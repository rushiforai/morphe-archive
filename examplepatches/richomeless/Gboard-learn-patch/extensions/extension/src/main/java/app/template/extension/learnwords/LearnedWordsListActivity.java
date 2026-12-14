package app.template.extension.learnwords;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.template.extension.ui.GboardUi;

/**
 * Shows the words Gboard learned as a grid of small cards (the word and how many times it was
 * used), with a search box, a language dropdown (All / Arabic / English) and a sort dropdown
 * (most used / newest / A-Z). Opened from the "Learned words" screen. Display only: the learned
 * words themselves are never changed here.
 */
public final class LearnedWordsListActivity extends Activity {
    /** Preferred width of one card; the grid fits as many as the screen allows (3 or 4 on a phone). */
    private static final int CELL_WIDTH_DP = 84;
    private static final int CELL_GAP_DP = 8;
    /** Every card has the same height, so long words never make a card taller than the others. */
    private static final int CARD_HEIGHT_DP = 64;
    private static final int WORD_HEIGHT_DP = 24;
    private static final int WORD_MAX_SP = 16;
    private static final int WORD_MIN_SP = 10;
    private static final String LOADING = "Loading...";

    private static final int LANG_OTHER = 0;
    private static final int LANG_AR = 1;
    private static final int LANG_EN = 2;
    /** Filter value that shows every language. */
    private static final int FILTER_ALL = -1;

    private static final int SORT_USED = 0;
    private static final int SORT_NEWEST = 1;
    private static final int SORT_AZ = 2;

    private static final String[] FILTER_LABELS = {"All", "Arabic", "English"};
    private static final int[] FILTER_VALUES = {FILTER_ALL, LANG_AR, LANG_EN};
    private static final String[] SORT_LABELS = {"Most used", "Newest", "A-Z"};

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private GboardUi ui;
    private TextView countView;
    private EditText searchView;
    private GridView grid;
    private TextView languagePill;
    private TextView sortPill;
    private PopupWindow menu;
    private final WordAdapter adapter = new WordAdapter();

    private int filterPosition = 0;
    private int languageFilter = FILTER_ALL;
    private int sortMode = SORT_USED;

    private List<String> words = new ArrayList<>();
    private List<Integer> counts = new ArrayList<>();
    private List<Long> firsts = new ArrayList<>();
    private List<Integer> langs = new ArrayList<>();
    private List<String> keys = new ArrayList<>();
    private List<String> lower = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ui = GboardUi.begin(this);
        super.onCreate(savedInstanceState);
        setTitle("Learned words list");
        ui.configureWindow();
        setContentView(buildContent());
        load();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (menu != null) {
            menu.dismiss();
        }
        io.shutdown();
    }

    // ---- UI ----

    private interface Picker {
        void pick(int position);
    }

    private View buildContent() {
        LinearLayout root = ui.root("Learned words list");

        countView = ui.hint(LOADING);
        root.addView(countView, ui.wrapParams(0, 0));

        searchView = ui.searchField("Search");
        searchView.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter();
            }
        });
        root.addView(searchView, ui.wrapParams(0, 10));

        root.addView(buildDropdownRow(), ui.wrapParams(0, 12));

        grid = new GridView(this);
        grid.setAdapter(adapter);
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth(ui.dp(CELL_WIDTH_DP));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setHorizontalSpacing(ui.dp(CELL_GAP_DP));
        grid.setVerticalSpacing(ui.dp(CELL_GAP_DP));
        grid.setVerticalScrollBarEnabled(false);
        grid.setSelector(new ColorDrawable(0x00000000));
        grid.setClipToPadding(false);
        grid.setPadding(0, 0, 0, ui.dp(24));
        root.addView(grid, ui.fillParams());
        return root;
    }

    /** Two dropdown fields side by side: sort on the left, language on the right. */
    private View buildDropdownRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        sortPill = newPill();
        languagePill = newPill();

        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        left.setMarginEnd(ui.dp(CELL_GAP_DP));
        row.addView(sortPill, left);
        row.addView(languagePill, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        sortPill.setOnClickListener(v -> showMenu(sortPill, SORT_LABELS, sortMode, position -> {
            sortMode = position;
            updatePills();
            applyFilter();
            grid.setSelection(0);
        }));
        languagePill.setOnClickListener(v -> showMenu(languagePill, FILTER_LABELS, filterPosition,
                position -> {
                    filterPosition = position;
                    languageFilter = FILTER_VALUES[position];
                    updatePills();
                    applyFilter();
                    grid.setSelection(0);
                }));
        updatePills();
        return row;
    }

    private TextView newPill() {
        TextView pill = ui.text("", 14, ui.textPrimary);
        pill.setGravity(Gravity.CENTER);
        pill.setSingleLine(true);
        pill.setEllipsize(TextUtils.TruncateAt.END);
        pill.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        pill.setBackground(ui.shape(ui.card, ui.dp(20)));
        pill.setClickable(true);
        return pill;
    }

    private void updatePills() {
        sortPill.setText("Sort: " + SORT_LABELS[sortMode] + "  \u25BE");
        languagePill.setText("Language: " + FILTER_LABELS[filterPosition] + "  \u25BE");
    }

    /** Drops a small list of options down from the field; the chosen option is highlighted. */
    private void showMenu(View anchor, String[] labels, int selected, Picker picker) {
        if (menu != null) {
            menu.dismiss();
        }
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        GradientDrawable background = new GradientDrawable();
        background.setColor(ui.card);
        background.setCornerRadius(ui.dp(16));
        background.setStroke(ui.dp(1), (ui.textSecondary & 0x00FFFFFF) | 0x55000000);
        list.setBackground(background);
        list.setPadding(ui.dp(6), ui.dp(6), ui.dp(6), ui.dp(6));

        final PopupWindow popup = new PopupWindow(list, anchor.getWidth(),
                ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(0x00000000));
        popup.setOutsideTouchable(true);
        popup.setElevation(ui.dp(8));
        for (int i = 0; i < labels.length; i++) {
            final int position = i;
            TextView item = ui.text(labels[i], 15, i == selected ? ui.accent : ui.textPrimary);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
            item.setClickable(true);
            item.setOnClickListener(v -> {
                popup.dismiss();
                picker.pick(position);
            });
            list.addView(item, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        menu = popup;
        popup.showAsDropDown(anchor, 0, ui.dp(6));
    }

    // ---- Data ----

    /** Arabic if it has an Arabic letter, English if it has a Latin letter, otherwise other. */
    private static int languageOf(String word) {
        if (WordText.hasArabic(word)) {
            return LANG_AR;
        }
        for (int i = 0; i < word.length(); ) {
            int cp = word.codePointAt(i);
            if (Character.isLetter(cp) && Character.UnicodeScript.of(cp) == Character.UnicodeScript.LATIN) {
                return LANG_EN;
            }
            i += Character.charCount(cp);
        }
        return LANG_OTHER;
    }

    private void load() {
        io.execute(() -> {
            final List<String> loaded = new ArrayList<>();
            final List<Integer> loadedCounts = new ArrayList<>();
            final List<Long> loadedFirsts = new ArrayList<>();
            final List<Integer> loadedLangs = new ArrayList<>();
            final List<String> loadedKeys = new ArrayList<>();
            final List<String> loadedLower = new ArrayList<>();
            String error = null;
            try {
                if (LearnWordsRuntime.prepareForBackup(this)) {
                    for (Object[] row : LearnWordsRuntime.learnedWordsWithCounts()) {
                        String word = (String) row[0];
                        loaded.add(word);
                        loadedCounts.add((Integer) row[1]);
                        loadedFirsts.add(row.length > 2 && row[2] instanceof Long ? (Long) row[2] : 0L);
                        loadedLangs.add(languageOf(word));
                        loadedKeys.add(WordText.key(word));
                        loadedLower.add(word.toLowerCase(Locale.ROOT));
                    }
                } else {
                    error = "Learned words are not loaded yet. Open this screen again in a moment.";
                }
            } catch (Throwable t) {
                error = "Learned words are not available.";
            }
            final String failure = error;
            main.post(() -> {
                if (isDestroyed()) {
                    return;
                }
                words = loaded;
                counts = loadedCounts;
                firsts = loadedFirsts;
                langs = loadedLangs;
                keys = loadedKeys;
                lower = loadedLower;
                if (failure != null) {
                    countView.setText(failure);
                }
                applyFilter();
            });
        });
    }

    private void applyFilter() {
        String query = searchView.getText().toString().trim();
        String queryKey = WordText.key(query);
        String queryLower = query.toLowerCase(Locale.ROOT);
        List<Integer> shown = new ArrayList<>();
        int inLanguage = 0;
        for (int i = 0; i < words.size(); i++) {
            if (languageFilter != FILTER_ALL && langs.get(i) != languageFilter) {
                continue;
            }
            inLanguage++;
            if (!query.isEmpty()) {
                boolean hit = lower.get(i).contains(queryLower)
                        || (!queryKey.isEmpty() && keys.get(i).contains(queryKey));
                if (!hit) {
                    continue;
                }
            }
            shown.add(i);
        }
        sort(shown);
        adapter.set(shown);

        if (!words.isEmpty() || countView.getText().toString().equals(LOADING)) {
            String language = languageFilter == LANG_AR ? "Arabic "
                    : languageFilter == LANG_EN ? "English " : "";
            if (query.isEmpty()) {
                String order = sortMode == SORT_NEWEST ? "newest first"
                        : sortMode == SORT_AZ ? "A-Z" : "most used first";
                countView.setText(shown.size() + " " + language + "learned words, " + order);
            } else {
                countView.setText(shown.size() + " of " + inLanguage + " " + language + "words");
            }
        }
    }

    /** Orders the indexes. The stored order is already most used first. */
    private void sort(List<Integer> shown) {
        if (sortMode == SORT_NEWEST) {
            Collections.sort(shown, (a, b) -> {
                int c = Long.compare(firsts.get(b), firsts.get(a));
                return c != 0 ? c : Integer.compare(a, b);
            });
        } else if (sortMode == SORT_AZ) {
            final Collator arabic = Collator.getInstance(Locale.forLanguageTag("ar"));
            final Collator latin = Collator.getInstance(Locale.ENGLISH);
            Collections.sort(shown, (a, b) -> {
                boolean arA = langs.get(a) == LANG_AR;
                boolean arB = langs.get(b) == LANG_AR;
                int c;
                if (arA != arB) {
                    c = arA ? -1 : 1; // Arabic words first, then the rest
                } else if (arA) {
                    c = arabic.compare(keys.get(a), keys.get(b));
                } else {
                    c = latin.compare(lower.get(a), lower.get(b));
                }
                return c != 0 ? c : Integer.compare(a, b);
            });
        }
    }

    /** One small card: the word, and below it how many times it was used. */
    private static final class Cell {
        final TextView word;
        final TextView times;

        Cell(TextView word, TextView times) {
            this.word = word;
            this.times = times;
        }
    }

    private final class WordAdapter extends BaseAdapter {
        private List<Integer> items = new ArrayList<>();

        void set(List<Integer> list) {
            items = list;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Object getItem(int position) {
            return words.get(items.get(position));
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Cell cell;
            View card;
            if (convertView != null && convertView.getTag() instanceof Cell) {
                card = convertView;
                cell = (Cell) convertView.getTag();
            } else {
                LinearLayout box = new LinearLayout(LearnedWordsListActivity.this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setGravity(Gravity.CENTER);
                box.setPadding(ui.dp(6), ui.dp(8), ui.dp(6), ui.dp(8));
                box.setBackground(ui.shape(ui.card, ui.dp(16)));
                box.setLayoutParams(new AbsListView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(CARD_HEIGHT_DP)));

                // One line only: long words shrink (down to WORD_MIN_SP) instead of wrapping.
                TextView word = ui.text("", WORD_MAX_SP, ui.textPrimary);
                word.setGravity(Gravity.CENTER);
                word.setMaxLines(1);
                word.setEllipsize(TextUtils.TruncateAt.END);
                word.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
                if (Build.VERSION.SDK_INT >= 26) {
                    word.setAutoSizeTextTypeUniformWithConfiguration(
                            WORD_MIN_SP, WORD_MAX_SP, 1, TypedValue.COMPLEX_UNIT_SP);
                }
                box.addView(word, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(WORD_HEIGHT_DP)));

                TextView times = ui.text("", 12, ui.textSecondary);
                times.setGravity(Gravity.CENTER);
                times.setSingleLine(true);
                LinearLayout.LayoutParams timesParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                timesParams.topMargin = ui.dp(2);
                box.addView(times, timesParams);

                cell = new Cell(word, times);
                box.setTag(cell);
                card = box;
            }
            int index = items.get(position);
            cell.word.setText(words.get(index));
            cell.times.setText("\u00D7" + counts.get(index));
            return card;
        }
    }
}
