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
import android.widget.LinearLayout;
import android.widget.ListView;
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
 *
 * The grid is a list of rows with several cards each, so the large title, the search box and the
 * dropdowns are the header of the same list and scroll away with it like in Gboard's settings.
 */
public final class LearnedWordsListActivity extends Activity {
    /** Preferred width of one card; a row fits as many as the screen allows (3 or 4 on a phone). */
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
    private ListView list;
    private TextView languagePill;
    private TextView sortPill;
    private PopupWindow menu;
    private int columns = 3;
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
        LinearLayout header = ui.listHeader();

        countView = ui.hint(LOADING);
        header.addView(countView);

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
        header.addView(searchView, ui.headerParams(0, 10));

        header.addView(buildDropdownRow(), ui.headerParams(0, 12));

        // The list has 16dp of padding on each side; the rest of the width holds the cards.
        int widthDp = getResources().getConfiguration().screenWidthDp - 32;
        columns = Math.max(1, (widthDp + CELL_GAP_DP) / (CELL_WIDTH_DP + CELL_GAP_DP));

        list = new ListView(this);
        ui.attachList(root, list, header);
        list.setAdapter(adapter);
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
            list.setSelection(0);
        }));
        languagePill.setOnClickListener(v -> showMenu(languagePill, FILTER_LABELS, filterPosition,
                position -> {
                    filterPosition = position;
                    languageFilter = FILTER_VALUES[position];
                    updatePills();
                    applyFilter();
                    list.setSelection(0);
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
        LinearLayout options = new LinearLayout(this);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        GradientDrawable background = new GradientDrawable();
        background.setColor(ui.card);
        background.setCornerRadius(ui.dp(16));
        background.setStroke(ui.dp(1), ui.outline);
        options.setBackground(background);
        options.setPadding(ui.dp(6), ui.dp(6), ui.dp(6), ui.dp(6));

        final PopupWindow popup = new PopupWindow(options, anchor.getWidth(),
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
            options.addView(item, new LinearLayout.LayoutParams(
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
        final View card;
        final TextView word;
        final TextView times;

        Cell(View card, TextView word, TextView times) {
            this.card = card;
            this.word = word;
            this.times = times;
        }
    }

    /** One list row: a line of cards. */
    private static final class RowHolder {
        final Cell[] cells;

        RowHolder(Cell[] cells) {
            this.cells = cells;
        }
    }

    private Cell newCell() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(ui.dp(6), ui.dp(8), ui.dp(6), ui.dp(8));
        box.setBackground(ui.shape(ui.card, ui.dp(16)));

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
        return new Cell(box, word, times);
    }

    private final class WordAdapter extends BaseAdapter {
        private List<Integer> items = new ArrayList<>();

        void set(List<Integer> shown) {
            items = shown;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return (items.size() + columns - 1) / columns;
        }

        @Override
        public Object getItem(int position) {
            return position;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public boolean isEnabled(int position) {
            return false;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            RowHolder holder;
            View row;
            if (convertView != null && convertView.getTag() instanceof RowHolder) {
                row = convertView;
                holder = (RowHolder) convertView.getTag();
            } else {
                LinearLayout line = new LinearLayout(LearnedWordsListActivity.this);
                line.setOrientation(LinearLayout.HORIZONTAL);
                line.setPadding(0, 0, 0, ui.dp(CELL_GAP_DP));
                Cell[] cells = new Cell[columns];
                for (int i = 0; i < columns; i++) {
                    cells[i] = newCell();
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            0, ui.dp(CARD_HEIGHT_DP), 1f);
                    if (i < columns - 1) {
                        params.setMarginEnd(ui.dp(CELL_GAP_DP));
                    }
                    line.addView(cells[i].card, params);
                }
                holder = new RowHolder(cells);
                line.setTag(holder);
                line.setLayoutParams(new AbsListView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                row = line;
            }
            for (int i = 0; i < columns; i++) {
                int at = position * columns + i;
                Cell cell = holder.cells[i];
                if (at < items.size()) {
                    int index = items.get(at);
                    cell.word.setText(words.get(index));
                    cell.times.setText("\u00D7" + counts.get(index));
                    cell.card.setVisibility(View.VISIBLE);
                } else {
                    cell.card.setVisibility(View.INVISIBLE);
                }
            }
            return row;
        }
    }
}
