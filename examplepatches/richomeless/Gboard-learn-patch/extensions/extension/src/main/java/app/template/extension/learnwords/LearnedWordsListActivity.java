package app.template.extension.learnwords;

import android.app.Activity;
import android.content.res.Configuration;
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
import android.view.Window;
import android.view.WindowInsets;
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

/**
 * Shows the words Gboard learned as a grid of small cards (3 to 4 per row on a phone, the word and
 * how many times it was used), most used first, with a search box. Opened from the "Learned words"
 * screen. Display only: the learned words themselves are never changed here.
 */
public final class LearnedWordsListActivity extends Activity {
    /** Preferred width of one card; the grid fits as many as the screen allows (3 or 4 on a phone). */
    private static final int CELL_WIDTH_DP = 84;
    private static final int CELL_GAP_DP = 8;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private boolean night;
    private TextView countView;
    private EditText searchView;
    private final WordAdapter adapter = new WordAdapter();

    private List<String> words = new ArrayList<>();
    private List<Integer> counts = new ArrayList<>();
    private List<String> keys = new ArrayList<>();
    private List<String> lower = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        setTheme(night
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        setTitle("Learned words list");
        configureWindow();
        setContentView(buildContent());
        load();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }

    // ---- UI ----

    private void configureWindow() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
        }
        window.setStatusBarColor(background());
        window.setNavigationBarColor(background());
        View decor = window.getDecorView();
        if (!night && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int flags = decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    private int background() {
        return night ? 0xFF1B1B1F : 0xFFFFFFFF;
    }

    private int textPrimary() {
        return night ? 0xFFEAEAEA : 0xFF1B1B1F;
    }

    private int textSecondary() {
        return night ? 0xFFB5B5BC : 0xFF5F6368;
    }

    private int cardColor() {
        return night ? 0xFF2A2A30 : 0xFFF1F3F6;
    }

    private View buildContent() {
        final int pad = dp(20);
        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background());
        root.setPadding(pad, pad, pad, pad);

        TextView title = text("Learned words list", 24, true, textPrimary());
        root.addView(title, wrap(0, 0, 0, dp(8)));

        countView = text("Loading...", 15, false, textSecondary());
        root.addView(countView, wrap(0, 0, 0, dp(12)));

        searchView = new EditText(this);
        searchView.setHint("Search");
        searchView.setSingleLine(true);
        searchView.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchView.setTextColor(textPrimary());
        searchView.setHintTextColor(textSecondary());
        searchView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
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
        root.addView(searchView, wrap(0, 0, 0, dp(12)));

        GridView grid = new GridView(this);
        grid.setAdapter(adapter);
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth(dp(CELL_WIDTH_DP));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setHorizontalSpacing(dp(CELL_GAP_DP));
        grid.setVerticalSpacing(dp(CELL_GAP_DP));
        grid.setVerticalScrollBarEnabled(true);
        grid.setSelector(new android.graphics.drawable.ColorDrawable(0x00000000));
        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(grid, gridParams);

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            applyInsets(root, pad, insets);
            return insets;
        });
        return root;
    }

    @SuppressWarnings("deprecation")
    private static void applyInsets(View root, int pad, WindowInsets insets) {
        int left;
        int top;
        int right;
        int bottom;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                            | WindowInsets.Type.ime());
            left = bars.left;
            top = bars.top;
            right = bars.right;
            bottom = bars.bottom;
        } else {
            left = insets.getSystemWindowInsetLeft();
            top = insets.getSystemWindowInsetTop();
            right = insets.getSystemWindowInsetRight();
            bottom = insets.getSystemWindowInsetBottom();
        }
        root.setPadding(pad + left, pad + top, pad + right, pad + bottom);
    }

    private TextView text(String value, int sp, boolean bold, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        }
        return view;
    }

    private static LinearLayout.LayoutParams wrap(int l, int t, int r, int b) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(l, t, r, b);
        return params;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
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
        if (!words.isEmpty() || countView.getText().toString().equals("Loading...")) {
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
                box.setPadding(dp(6), dp(10), dp(6), dp(10));
                GradientDrawable background = new GradientDrawable();
                background.setColor(cardColor());
                background.setCornerRadius(dp(12));
                box.setBackground(background);

                TextView word = text("", 16, false, textPrimary());
                word.setGravity(Gravity.CENTER);
                word.setMaxLines(2);
                word.setEllipsize(TextUtils.TruncateAt.END);
                word.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
                box.addView(word, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                TextView times = text("", 11, false, textSecondary());
                times.setGravity(Gravity.CENTER);
                times.setSingleLine(true);
                LinearLayout.LayoutParams timesParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                timesParams.topMargin = dp(2);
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
