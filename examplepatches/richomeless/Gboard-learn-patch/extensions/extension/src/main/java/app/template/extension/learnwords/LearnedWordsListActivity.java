package app.template.extension.learnwords;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.template.extension.ui.GboardUi;

/**
 * Shows the words Gboard learned as a grid of small cards (3 to 4 per row on a phone, the word and
 * how many times it was used), most used first, with a search box. Opened from the "Learned words"
 * screen. Display only: the learned words themselves are never changed here.
 */
public final class LearnedWordsListActivity extends Activity {
    /** Preferred width of one card; the grid fits as many as the screen allows (3 or 4 on a phone). */
    private static final int CELL_WIDTH_DP = 84;
    private static final int CELL_GAP_DP = 8;
    private static final String LOADING = "Loading...";

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private GboardUi ui;
    private TextView countView;
    private EditText searchView;
    private final WordAdapter adapter = new WordAdapter();

    private List<String> words = new ArrayList<>();
    private List<Integer> counts = new ArrayList<>();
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
        io.shutdown();
    }

    // ---- UI ----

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
        root.addView(searchView, ui.wrapParams(0, 12));

        GridView grid = new GridView(this);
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

    // ---- Data ----

    private void load() {
        io.execute(() -> {
            final List<String> loaded = new ArrayList<>();
            final List<Integer> loadedCounts = new ArrayList<>();
            final List<String> loadedKeys = new ArrayList<>();
            final List<String> loadedLower = new ArrayList<>();
            String error = null;
            try {
                if (LearnWordsRuntime.prepareForBackup(this)) {
                    for (Object[] row : LearnWordsRuntime.learnedWordsWithCounts()) {
                        String word = (String) row[0];
                        loaded.add(word);
                        loadedCounts.add((Integer) row[1]);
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
        List<Integer> shown = new ArrayList<>();
        if (query.isEmpty()) {
            for (int i = 0; i < words.size(); i++) {
                shown.add(i);
            }
        } else {
            String queryKey = WordText.key(query);
            String queryLower = query.toLowerCase(Locale.ROOT);
            for (int i = 0; i < words.size(); i++) {
                boolean hit = lower.get(i).contains(queryLower)
                        || (!queryKey.isEmpty() && keys.get(i).contains(queryKey));
                if (hit) {
                    shown.add(i);
                }
            }
        }
        adapter.set(shown);
        if (!words.isEmpty() || countView.getText().toString().equals(LOADING)) {
            countView.setText(query.isEmpty()
                    ? words.size() + " learned words, most used first"
                    : shown.size() + " of " + words.size() + " words");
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
                box.setPadding(ui.dp(6), ui.dp(12), ui.dp(6), ui.dp(12));
                box.setBackground(ui.shape(ui.card, ui.dp(16)));

                TextView word = ui.text("", 16, ui.textPrimary);
                word.setGravity(Gravity.CENTER);
                word.setMaxLines(2);
                word.setEllipsize(TextUtils.TruncateAt.END);
                word.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
                box.addView(word, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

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
