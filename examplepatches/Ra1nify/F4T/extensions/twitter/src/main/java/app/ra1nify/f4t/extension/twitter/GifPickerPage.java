package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Harpy-styled GIF picker surface supporting trending GIFs, debounced search,
 * quick category chips, adaptive 2/3-column preview grid, and local cache download
 * on selection.
 */
final class GifPickerPage implements HarpyPage {

    interface Host {
        void onGifPickerCancel();

        void onGifSelected(Uri localGifUri, String altText);
    }

    private static final String TAG = "F4THarpyGifPicker";
    private static final long SEARCH_DEBOUNCE_MS = 300L;
    private static final int SHIMMER_ROWS = 4;

    private static final String CHIP_TRENDING = "trending";
    private static final String CHIP_RECENT = "recent";
    private static final String PREFS_NAME = "harpy_gif_picker";
    private static final String KEY_RECENT_ITEMS = "recent_items";
    private static final int MAX_RECENT_ITEMS = 12;
    private static final String[] QUICK_CHIPS = {
            CHIP_TRENDING, CHIP_RECENT, "happy", "laugh", "clap", "wow",
            "yes", "no", "love", "cat", "thinking"
    };

    private static final String[] QUICK_CHIP_I18N_KEYS = {
            "gif.chip_trending", "gif.chip_recent",
            "gif.chip_happy", "gif.chip_laugh", "gif.chip_clap", "gif.chip_wow",
            "gif.chip_yes", "gif.chip_no", "gif.chip_love", "gif.chip_cat", "gif.chip_thinking"
    };

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private FrameLayout outerView;
    private LinearLayout rootView;
    private View headerDivider;
    private ImageView backButton;
    private TextView titleView;
    private LinearLayout searchBox;
    private ImageView searchIcon;
    private EditText searchInput;
    private ImageView clearButton;
    private final List<TextView> chipViews = new ArrayList<>();

    private FrameLayout contentFrame;
    private ListView listView;
    private GifRowAdapter adapter;
    private LinearLayout loadingContainer;
    private LinearLayout emptyContainer;
    private ImageView emptyIcon;
    private TextView emptyTitle;
    private TextView emptyHint;
    private ErrorRetryView errorView;

    private FrameLayout downloadOverlay;
    private LinearLayout downloadPill;
    private HarpySpinner downloadSpinner;
    private TextView downloadLabel;

    private final List<BackendTypes.GifItem> items = new ArrayList<>();
    private String activeQuery = "";
    private String activeChip = CHIP_TRENDING;
    private boolean suppressTextWatcher;
    private boolean downloading;
    private int requestGen;
    private int downloadGen;
    private int tileHeightPx;
    private int gridColumns = 2;
    private boolean destroyed;

    private final Runnable pendingSearch = new Runnable() {
        @Override
        public void run() {
            if (destroyed || searchInput == null) return;
            String q = searchInput.getText() != null ? searchInput.getText().toString().trim() : "";
            activeQuery = q;
            activeChip = matchChip(q);
            updateChipStyles();
            loadGifs(q);
        }
    };

    GifPickerPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
    }

    @Override
    public View onCreateView() {
        if (outerView != null) return outerView;
        destroyed = false;
        gridColumns = computeColumnCount();
        tileHeightPx = computeTileHeightPx();

        FrameLayout outer = new FrameLayout(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.background);

        View topSpacer = new View(activity);
        root.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        root.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(52)));

        headerDivider = new View(activity);
        headerDivider.setBackgroundColor(HarpyTheme.withAlpha(theme.divider, 0x66));
        root.addView(headerDivider, new LinearLayout.LayoutParams(-1, Math.max(1, dp(0.5f))));

        root.addView(buildSearchSection(), new LinearLayout.LayoutParams(-1, -2));
        root.addView(buildChipStrip(), new LinearLayout.LayoutParams(-1, -2));
        root.addView(buildContentArea(), new LinearLayout.LayoutParams(-1, 0, 1f));

        outer.addView(root, new FrameLayout.LayoutParams(-1, -1));
        downloadOverlay = buildDownloadOverlay();
        outer.addView(downloadOverlay, new FrameLayout.LayoutParams(-1, -1));

        outerView = outer;
        rootView = root;
        loadGifs("");
        return outerView;
    }

    @Override
    public boolean onBackPressed() {
        if (downloading) {
            downloadGen++;
            setDownloading(false);
            return true;
        }
        hideKeyboard();
        if (host != null) {
            host.onGifPickerCancel();
            return true;
        }
        return false;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        this.theme = newTheme;
        if (rootView == null) return;

        rootView.setBackgroundColor(theme.background);
        if (headerDivider != null) {
            headerDivider.setBackgroundColor(HarpyTheme.withAlpha(theme.divider, 0x66));
        }
        if (backButton != null) {
            HarpyIcons.setColor(backButton, theme.text);
            backButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        }
        if (titleView != null) {
            titleView.setTextColor(theme.text);
            titleView.setTextSize(18 + theme.fontDelta);
        }
        if (searchBox != null && searchInput != null) {
            HarpyInputs.applyBorder(activity, searchBox, theme, 12, searchInput.hasFocus());
        }
        if (searchIcon != null) {
            HarpyIcons.setColor(searchIcon, theme.subtext);
        }
        if (searchInput != null) {
            searchInput.setTextColor(theme.text);
            searchInput.setHintTextColor(theme.subtext);
            searchInput.setHighlightColor(HarpyTheme.withAlpha(theme.primary, 0x44));
        }
        if (clearButton != null) {
            HarpyIcons.setColor(clearButton, theme.subtext);
            clearButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
        }
        updateChipStyles();
        if (emptyIcon != null) {
            HarpyIcons.setColor(emptyIcon, HarpyTheme.withAlpha(theme.subtext, 0xAA));
        }
        if (emptyTitle != null) {
            emptyTitle.setTextColor(theme.text);
            emptyTitle.setTextSize(16 + theme.fontDelta);
        }
        if (emptyHint != null) {
            emptyHint.setTextColor(theme.subtext);
            emptyHint.setTextSize(13 + theme.fontDelta);
        }
        if (errorView != null) {
            errorView.applyTheme(theme);
        }
        if (downloadPill != null) {
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(theme.solidCard1);
            pillBg.setCornerRadius(dp(14));
            pillBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x55));
            downloadPill.setBackground(pillBg);
        }
        if (downloadSpinner != null) {
            downloadSpinner.setTheme(theme);
        }
        if (downloadLabel != null) {
            downloadLabel.setTextColor(theme.text);
        }
        if (loadingContainer != null && loadingContainer.getVisibility() == View.VISIBLE) {
            rebuildLoadingPlaceholders();
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        requestGen++;
        downloadGen++;
        mainHandler.removeCallbacks(pendingSearch);
        hideKeyboard();
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), 0, dp(16), 0);

        backButton = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        int backSize = dp(40);
        int backPad = dp(10);
        backButton.setPadding(backPad, backPad, backPad, backPad);
        backButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(backButton, HarpyI18n.t("common.back", "back"));
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                if (host != null) host.onGifPickerCancel();
            }
        });
        header.addView(backButton, new LinearLayout.LayoutParams(backSize, backSize));

        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("gif.picker_title", "choose a GIF"));
        titleView.setTextSize(18 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaa(activity, true));
        titleView.setTextColor(theme.text);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, -2, 1f);
        titleLp.leftMargin = dp(8);
        header.addView(titleView, titleLp);

        return header;
    }

    private View buildSearchSection() {
        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(16), dp(12), dp(16), dp(6));

        searchBox = new LinearLayout(activity);
        searchBox.setOrientation(LinearLayout.HORIZONTAL);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        HarpyInputs.applyBorder(activity, searchBox, theme, 12, false);

        searchIcon = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH, dp(18), theme.subtext);
        HarpyA11y.decorative(searchIcon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        iconLp.leftMargin = dp(12);
        searchBox.addView(searchIcon, iconLp);

        searchInput = new EditText(activity);
        searchInput.setBackground(null);
        searchInput.setHint(HarpyI18n.t("gif.search_hint", "search GIFs"));
        searchInput.setTextColor(theme.text);
        searchInput.setHintTextColor(theme.subtext);
        searchInput.setHighlightColor(HarpyTheme.withAlpha(theme.primary, 0x44));
        searchInput.setTextSize(15 + theme.fontDelta);
        searchInput.setTypeface(Fonts.openSans(activity, false));
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setPadding(dp(10), dp(10), dp(4), dp(10));
        searchInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (searchBox != null) {
                    HarpyInputs.applyBorder(activity, searchBox, theme, 12, hasFocus);
                }
            }
        });
        searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    mainHandler.removeCallbacks(pendingSearch);
                    String q = searchInput.getText() != null
                            ? searchInput.getText().toString().trim() : "";
                    activeQuery = q;
                    activeChip = matchChip(q);
                    updateChipStyles();
                    hideKeyboard();
                    loadGifs(q);
                    return true;
                }
                return false;
            }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (clearButton != null) {
                    clearButton.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (suppressTextWatcher) return;
                mainHandler.removeCallbacks(pendingSearch);
                mainHandler.postDelayed(pendingSearch, SEARCH_DEBOUNCE_MS);
            }
        });
        searchBox.addView(searchInput, new LinearLayout.LayoutParams(0, -2, 1f));

        clearButton = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(16), theme.subtext);
        int clearSize = dp(36);
        int clearPad = dp(10);
        clearButton.setPadding(clearPad, clearPad, clearPad, clearPad);
        clearButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
        clearButton.setVisibility(View.GONE);
        HarpyA11y.button(clearButton, HarpyI18n.t("common.clear", "clear"));
        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainHandler.removeCallbacks(pendingSearch);
                setSearchTextSilently("");
                activeQuery = "";
                activeChip = CHIP_TRENDING;
                updateChipStyles();
                loadGifs("");
            }
        });
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(clearSize, clearSize);
        clearLp.rightMargin = dp(4);
        searchBox.addView(clearButton, clearLp);

        wrap.addView(searchBox, new LinearLayout.LayoutParams(-1, -2));
        return wrap;
    }

    private View buildChipStrip() {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(dp(16), dp(6), dp(16), dp(10));

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        chipViews.clear();
        for (int i = 0; i < QUICK_CHIPS.length; i++) {
            final String chipKey = QUICK_CHIPS[i];
            String label = HarpyI18n.t(QUICK_CHIP_I18N_KEYS[i], chipKey);
            TextView chip = new TextView(activity);
            chip.setText(label);
            chip.setTag(chipKey);
            chip.setTextSize(13 + theme.fontDelta);
            chip.setTypeface(Fonts.comfortaa(activity, false));
            chip.setSingleLine(true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(14), dp(7), dp(14), dp(7));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onChipTapped(chipKey);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.leftMargin = dp(8);
            row.addView(chip, lp);
            chipViews.add(chip);
        }

        scroll.addView(row, new HorizontalScrollView.LayoutParams(-2, -2));
        updateChipStyles();
        return scroll;
    }

    private void onChipTapped(String chipKey) {
        mainHandler.removeCallbacks(pendingSearch);
        hideKeyboard();
        activeChip = chipKey;
        if (CHIP_TRENDING.equals(chipKey)) {
            setSearchTextSilently("");
            activeQuery = "";
            updateChipStyles();
            loadGifs("");
        } else if (CHIP_RECENT.equals(chipKey)) {
            setSearchTextSilently("");
            activeQuery = "";
            updateChipStyles();
            loadRecentGifs();
        } else {
            setSearchTextSilently(chipKey);
            activeQuery = chipKey;
            updateChipStyles();
            loadGifs(chipKey);
        }
    }

    private void loadRecentGifs() {
        items.clear();
        items.addAll(readRecentGifs());
        if (adapter != null) adapter.notifyDataSetChanged();
        showState(items.isEmpty() ? 2 : 1);
    }

    private List<BackendTypes.GifItem> readRecentGifs() {
        List<BackendTypes.GifItem> result = new ArrayList<>();
        try {
            android.content.SharedPreferences prefs = activity.getSharedPreferences(
                    PREFS_NAME, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_RECENT_ITEMS, "");
            if (raw == null || raw.trim().isEmpty()) return result;
            org.json.JSONArray arr = new org.json.JSONArray(raw);
            for (int i = 0; i < arr.length() && result.size() < MAX_RECENT_ITEMS; i++) {
                org.json.JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                BackendTypes.GifItem item = new BackendTypes.GifItem();
                item.id = obj.optString("id", "");
                item.title = obj.optString("title", "");
                item.previewUrl = obj.optString("previewUrl", "");
                item.mediaUrl = obj.optString("mediaUrl", "");
                item.altText = obj.optString("altText", "");
                item.width = obj.optInt("width", 0);
                item.height = obj.optInt("height", 0);
                item.source = obj.optString("source", "");
                if (!resolvePreviewUrl(item).isEmpty()) result.add(item);
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    private void rememberGif(BackendTypes.GifItem item) {
        if (item == null) return;
        try {
            List<BackendTypes.GifItem> recent = readRecentGifs();
            String key = !item.mediaUrl.isEmpty() ? item.mediaUrl : item.previewUrl;
            List<BackendTypes.GifItem> merged = new ArrayList<>();
            merged.add(item);
            for (BackendTypes.GifItem existing : recent) {
                if (existing == null) continue;
                String existingKey = !existing.mediaUrl.isEmpty()
                        ? existing.mediaUrl : existing.previewUrl;
                if (key != null && key.equals(existingKey)) continue;
                merged.add(existing);
                if (merged.size() >= MAX_RECENT_ITEMS) break;
            }
            org.json.JSONArray arr = new org.json.JSONArray();
            for (BackendTypes.GifItem it : merged) {
                org.json.JSONObject obj = new org.json.JSONObject();
                obj.put("id", it.id != null ? it.id : "");
                obj.put("title", it.title != null ? it.title : "");
                obj.put("previewUrl", it.previewUrl != null ? it.previewUrl : "");
                obj.put("mediaUrl", it.mediaUrl != null ? it.mediaUrl : "");
                obj.put("altText", it.altText != null ? it.altText : "");
                obj.put("width", it.width);
                obj.put("height", it.height);
                obj.put("source", it.source != null ? it.source : "");
                arr.put(obj);
            }
            activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putString(KEY_RECENT_ITEMS, arr.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    private void setSearchTextSilently(String text) {
        if (searchInput == null) return;
        suppressTextWatcher = true;
        try {
            searchInput.setText(text);
            if (text != null) {
                searchInput.setSelection(text.length());
            }
            if (clearButton != null) {
                clearButton.setVisibility(text != null && !text.isEmpty() ? View.VISIBLE : View.GONE);
            }
        } finally {
            suppressTextWatcher = false;
        }
    }

    private String matchChip(String query) {
        if (query == null || query.isEmpty()) return CHIP_TRENDING;
        String lower = query.toLowerCase(Locale.ROOT);
        for (int i = 1; i < QUICK_CHIPS.length; i++) {
            if (CHIP_RECENT.equals(QUICK_CHIPS[i])) continue;
            if (QUICK_CHIPS[i].equals(lower)) {
                return QUICK_CHIPS[i];
            }
        }
        return "";
    }

    private void updateChipStyles() {
        int strokePx = Math.max(1, dp(1));
        for (int i = 0; i < chipViews.size(); i++) {
            TextView chip = chipViews.get(i);
            String key = String.valueOf(chip.getTag());
            boolean selected = key.equals(activeChip);
            int bg = selected ? theme.primary : theme.card;
            int stroke = selected ? 0 : strokePx;
            int strokeColor = selected ? Color.TRANSPARENT : HarpyTheme.withAlpha(theme.divider, 0x55);
            int ripple = selected
                    ? HarpyTheme.withAlpha(theme.onPrimary, 0x3D)
                    : HarpyTheme.withAlpha(theme.secondary, 0x1A);
            chip.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, bg, strokeColor, stroke, 16, ripple));
            chip.setTextColor(selected ? theme.onPrimary : theme.text);
            chip.setTypeface(Fonts.comfortaa(activity, selected));
            HarpyA11y.tab(chip, chip.getText(), selected);
        }
    }

    private View buildContentArea() {
        contentFrame = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), dp(4), dp(16), resolveNavBarHeight() + dp(16));
        adapter = new GifRowAdapter();
        listView.setAdapter(adapter);
        contentFrame.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        loadingContainer = new LinearLayout(activity);
        loadingContainer.setOrientation(LinearLayout.VERTICAL);
        loadingContainer.setPadding(dp(16), dp(4), dp(16), dp(16));
        rebuildLoadingPlaceholders();
        contentFrame.addView(loadingContainer, new FrameLayout.LayoutParams(-1, -1));

        emptyContainer = new LinearLayout(activity);
        emptyContainer.setOrientation(LinearLayout.VERTICAL);
        emptyContainer.setGravity(Gravity.CENTER);
        emptyContainer.setPadding(dp(24), dp(24), dp(24), dp(24));
        emptyIcon = HarpyIcons.create(activity, HarpyIcons.Icon.GIF, dp(42),
                HarpyTheme.withAlpha(theme.subtext, 0xAA));
        HarpyA11y.decorative(emptyIcon);
        emptyContainer.addView(emptyIcon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        emptyTitle = new TextView(activity);
        emptyTitle.setText(HarpyI18n.t("gif.empty_title", "no GIFs found"));
        emptyTitle.setTextSize(16 + theme.fontDelta);
        emptyTitle.setTypeface(Fonts.comfortaa(activity, false));
        emptyTitle.setTextColor(theme.text);
        emptyTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(-2, -2);
        etLp.topMargin = dp(12);
        emptyContainer.addView(emptyTitle, etLp);

        emptyHint = new TextView(activity);
        emptyHint.setText(HarpyI18n.t("gif.empty_hint", "try another search term"));
        emptyHint.setTextSize(13 + theme.fontDelta);
        emptyHint.setTypeface(Fonts.openSans(activity, false));
        emptyHint.setTextColor(theme.subtext);
        emptyHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ehLp = new LinearLayout.LayoutParams(-2, -2);
        ehLp.topMargin = dp(6);
        emptyContainer.addView(emptyHint, ehLp);
        emptyContainer.setVisibility(View.GONE);
        contentFrame.addView(emptyContainer, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme,
                HarpyI18n.t("gif.load_failed", "could not load GIFs"),
                new Runnable() {
                    @Override
                    public void run() {
                        loadGifs(activeQuery);
                    }
                });
        errorView.setVisibility(View.GONE);
        contentFrame.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

        return contentFrame;
    }

    private void rebuildLoadingPlaceholders() {
        if (loadingContainer == null) return;
        loadingContainer.removeAllViews();
        int gap = dp(8);
        int radius = dp(12);
        for (int r = 0; r < SHIMMER_ROWS; r++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            int cols = Math.max(2, gridColumns);
            for (int c = 0; c < cols; c++) {
                View tile = new View(activity);
                tile.setBackground(Shimmer.create(theme, radius));
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                        0, tileHeightPx, 1f);
                if (c > 0) tlp.leftMargin = gap / 2;
                if (c < cols - 1) tlp.rightMargin = gap / 2;
                row.addView(tile, tlp);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            if (r > 0) rlp.topMargin = gap;
            loadingContainer.addView(row, rlp);
        }
    }

    private FrameLayout buildDownloadOverlay() {
        FrameLayout overlay = new FrameLayout(activity);
        overlay.setBackgroundColor(0x66000000);
        overlay.setClickable(true);
        overlay.setFocusable(true);
        overlay.setVisibility(View.GONE);

        downloadPill = new LinearLayout(activity);
        downloadPill.setOrientation(LinearLayout.HORIZONTAL);
        downloadPill.setGravity(Gravity.CENTER_VERTICAL);
        downloadPill.setPadding(dp(20), dp(14), dp(22), dp(14));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(theme.solidCard1);
        pillBg.setCornerRadius(dp(14));
        pillBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x55));
        downloadPill.setBackground(pillBg);

        downloadSpinner = new HarpySpinner(activity, theme);
        downloadPill.addView(downloadSpinner, new LinearLayout.LayoutParams(dp(22), dp(22)));

        downloadLabel = new TextView(activity);
        downloadLabel.setText(HarpyI18n.t("gif.downloading", "loading GIF..."));
        downloadLabel.setTextSize(14 + theme.fontDelta);
        downloadLabel.setTypeface(Fonts.comfortaa(activity, false));
        downloadLabel.setTextColor(theme.text);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-2, -2);
        llp.leftMargin = dp(12);
        downloadPill.addView(downloadLabel, llp);

        overlay.addView(downloadPill, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));
        return overlay;
    }

    private void showState(int state) {
        // 0 = loading, 1 = list, 2 = empty, 3 = error
        if (loadingContainer != null) {
            loadingContainer.setVisibility(state == 0 ? View.VISIBLE : View.GONE);
        }
        if (listView != null) {
            listView.setVisibility(state == 1 ? View.VISIBLE : View.GONE);
        }
        if (emptyContainer != null) {
            emptyContainer.setVisibility(state == 2 ? View.VISIBLE : View.GONE);
        }
        if (errorView != null) {
            errorView.setVisibility(state == 3 ? View.VISIBLE : View.GONE);
        }
    }

    private void loadGifs(final String query) {
        if (destroyed) return;
        final int gen = ++requestGen;
        showState(0);

        HarpyBackend.Provider provider = HarpyBackend.get();
        BackendServices.ComposeService compose = provider != null ? provider.compose() : null;
        if (compose == null) {
            showError(HarpyI18n.t("gif.backend_unavailable", "GIF service unavailable"));
            return;
        }

        BackendTypes.Callback<List<BackendTypes.GifItem>> callback =
                new BackendTypes.Callback<List<BackendTypes.GifItem>>() {
                    @Override
                    public void onSuccess(final List<BackendTypes.GifItem> result) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != requestGen) return;
                                items.clear();
                                if (result != null) {
                                    for (BackendTypes.GifItem item : result) {
                                        if (item != null && !resolvePreviewUrl(item).isEmpty()) {
                                            items.add(item);
                                        }
                                    }
                                }
                                if (adapter != null) adapter.notifyDataSetChanged();
                                showState(items.isEmpty() ? 2 : 1);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        Log.w(TAG, "GIF load failed: " + error);
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != requestGen) return;
                                String msg = (error != null && !error.message.isEmpty())
                                        ? error.message
                                        : HarpyI18n.t("gif.load_failed", "could not load GIFs");
                                showError(msg);
                            }
                        });
                    }
                };

        if (query == null || query.isEmpty()) {
            compose.fetchTrendingGifs(callback);
        } else {
            compose.searchGifs(query, callback);
        }
    }

    private void showError(String message) {
        if (errorView != null) {
            errorView.setMessage(message);
        }
        showState(3);
    }

    private void onGifTapped(final BackendTypes.GifItem item) {
        if (destroyed || downloading || item == null) return;
        final String downloadUrl = resolveMediaUrl(item);
        if (downloadUrl.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("gif.download_failed", "could not download GIF"), false);
            return;
        }
        HarpyBackend.Provider provider = HarpyBackend.get();
        BackendServices.MediaService media = provider != null ? provider.media() : null;
        if (media == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("gif.backend_unavailable", "GIF service unavailable"), false);
            return;
        }

        String lowerUrl = downloadUrl.toLowerCase(Locale.ROOT);
        String ext = lowerUrl.contains(".mp4") ? ".mp4" : ".gif";
        final File dest = new File(activity.getCacheDir(),
                "harpy_gif_" + System.currentTimeMillis() + ext);
        final int gen = ++downloadGen;
        setDownloading(true);

        media.downloadToFile(downloadUrl, dest,
                new BackendTypes.Callback<BackendTypes.BinaryDownloadResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.BinaryDownloadResult result) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != downloadGen
                                        || activity.isFinishing() || activity.isDestroyed()) {
                                    safeDelete(dest);
                                    return;
                                }
                                setDownloading(false);
                                boolean ok = result != null
                                        && result.code >= 200 && result.code < 300
                                        && result.bytesWritten > 0L
                                        && dest.exists() && dest.length() > 0L;
                                if (!ok) {
                                    safeDelete(dest);
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("gif.download_failed",
                                                    "could not download GIF"),
                                            false);
                                    return;
                                }
                                if (host != null) {
                                    rememberGif(item);
                                    host.onGifSelected(Uri.fromFile(dest),
                                            item.altText != null ? item.altText : "");
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        Log.w(TAG, "GIF download failed: " + error);
                        safeDelete(dest);
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != downloadGen
                                        || activity.isFinishing() || activity.isDestroyed()) {
                                    return;
                                }
                                setDownloading(false);
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("gif.download_failed",
                                                "could not download GIF"),
                                        false);
                            }
                        });
                    }
                });
    }

    private void setDownloading(boolean active) {
        downloading = active;
        if (downloadOverlay != null) {
            downloadOverlay.setVisibility(active ? View.VISIBLE : View.GONE);
        }
    }

    private static String resolvePreviewUrl(BackendTypes.GifItem item) {
        if (item == null) return "";
        if (item.previewUrl != null && !item.previewUrl.isEmpty()) return item.previewUrl;
        if (item.mediaUrl != null && !item.mediaUrl.isEmpty()
                && !item.mediaUrl.toLowerCase(Locale.ROOT).contains(".mp4")) {
            return item.mediaUrl;
        }
        return "";
    }

    private static String resolveMediaUrl(BackendTypes.GifItem item) {
        if (item == null) return "";
        if (item.mediaUrl != null && !item.mediaUrl.isEmpty()) return item.mediaUrl;
        if (item.previewUrl != null && !item.previewUrl.isEmpty()) return item.previewUrl;
        return "";
    }

    private static void safeDelete(File file) {
        if (file == null) return;
        try {
            if (file.exists()) file.delete();
        } catch (Throwable ignored) {
        }
    }

    private int computeColumnCount() {
        HarpyLayout layout = HarpyLayout.active(activity);
        return layout != null && layout.isTablet() ? 3 : 2;
    }

    private int computeTileHeightPx() {
        int widthPx = HarpyLayout.pageContentWidthPx(activity);
        if (widthPx <= 0) widthPx = HarpyLayout.windowWidthPx(activity);
        int cols = Math.max(2, computeColumnCount());
        int tileW = (widthPx - dp(32) - dp(8) * (cols - 1)) / cols;
        int h = Math.round(tileW * 0.78f);
        return Math.max(dp(90), Math.min(dp(180), h));
    }

    @Override
    public void onWindowSizeChanged(HarpyLayout layout) {
        if (destroyed || outerView == null) return;
        int nextColumns = computeColumnCount();
        int nextHeight = computeTileHeightPx();
        if (nextColumns == gridColumns && nextHeight == tileHeightPx) return;
        int oldColumns = Math.max(1, gridColumns);
        int firstVisible = listView != null ? listView.getFirstVisiblePosition() : 0;
        int firstItem = firstVisible * oldColumns;
        gridColumns = nextColumns;
        tileHeightPx = nextHeight;
        if (loadingContainer != null && loadingContainer.getVisibility() == View.VISIBLE) {
            rebuildLoadingPlaceholders();
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
            if (listView != null) {
                listView.setSelectionFromTop(firstItem / gridColumns, 0);
            }
        }
    }

    private void hideKeyboard() {
        if (searchInput == null) return;
        searchInput.clearFocus();
        try {
            InputMethodManager imm = (InputMethodManager)
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private int resolveNavBarHeight() {
        int id = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        return id > 0 ? activity.getResources().getDimensionPixelSize(id) : 0;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private final class GifRowAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            int cols = Math.max(1, gridColumns);
            return (items.size() + cols - 1) / cols;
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
        public View getView(int position, View convertView, ViewGroup parent) {
            int cols = Math.max(2, gridColumns);
            int gap = dp(8);
            LinearLayout row;
            RowHolder holder;
            RowHolder recycled = convertView instanceof LinearLayout
                    && convertView.getTag() instanceof RowHolder
                    ? (RowHolder) convertView.getTag() : null;
            if (recycled != null && recycled.tiles != null
                    && recycled.tiles.length == cols) {
                row = (LinearLayout) convertView;
                holder = recycled;
            } else {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, gap / 2, 0, gap / 2);
                holder = new RowHolder();
                holder.tiles = new TileHolder[cols];
                for (int c = 0; c < cols; c++) {
                    TileHolder tile = createTileHolder();
                    holder.tiles[c] = tile;
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            0, tileHeightPx, 1f);
                    if (c > 0) lp.leftMargin = gap / 2;
                    if (c < cols - 1) lp.rightMargin = gap / 2;
                    row.addView(tile.container, lp);
                }
                row.setTag(holder);
            }
            for (int c = 0; c < cols; c++) {
                View tileView = holder.tiles[c].container;
                ViewGroup.LayoutParams tlp = tileView.getLayoutParams();
                if (tlp != null && tlp.height != tileHeightPx) {
                    tlp.height = tileHeightPx;
                    tileView.setLayoutParams(tlp);
                }
                int itemIndex = position * cols + c;
                bindTile(holder.tiles[c],
                        itemIndex < items.size() ? items.get(itemIndex) : null);
            }
            return row;
        }

        private TileHolder createTileHolder() {
            TileHolder tile = new TileHolder();
            FrameLayout card = new FrameLayout(activity);
            final int radius = dp(12);
            card.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            card.setClipToOutline(true);
            card.setClickable(true);
            card.setFocusable(true);

            ImageView img = new ImageView(activity);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            HarpyA11y.decorative(img);
            card.addView(img, new FrameLayout.LayoutParams(-1, -1));

            FrameLayout badge = new FrameLayout(activity);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(0x99000000);
            badgeBg.setCornerRadius(dp(6));
            badge.setBackground(badgeBg);
            badge.setPadding(dp(4), dp(1), dp(4), dp(1));
            ImageView gifIcon = HarpyIcons.create(activity, HarpyIcons.Icon.GIF, dp(20), 0xFFFFFFFF);
            HarpyA11y.decorative(gifIcon);
            badge.addView(gifIcon, new FrameLayout.LayoutParams(dp(22), dp(18), Gravity.CENTER));
            FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.START);
            badgeLp.leftMargin = dp(8);
            badgeLp.bottomMargin = dp(8);
            card.addView(badge, badgeLp);

            View rippleOverlay = new View(activity);
            card.addView(rippleOverlay, new FrameLayout.LayoutParams(-1, -1));

            tile.container = card;
            tile.image = img;
            tile.ripple = rippleOverlay;
            return tile;
        }

        private void bindTile(TileHolder tile, final BackendTypes.GifItem item) {
            if (item == null) {
                tile.container.setVisibility(View.INVISIBLE);
                tile.container.setOnClickListener(null);
                tile.image.setTag(null);
                tile.image.setImageDrawable(null);
                return;
            }
            tile.container.setVisibility(View.VISIBLE);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(theme.card);
            cardBg.setCornerRadius(dp(12));
            tile.container.setBackground(cardBg);
            tile.ripple.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));

            ImageLoader.load(resolvePreviewUrl(item), tile.image, theme);
            String desc = !TextUtils.isEmpty(item.altText) ? item.altText
                    : (!TextUtils.isEmpty(item.title) ? item.title : "GIF");
            HarpyA11y.button(tile.container, desc);
            tile.container.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onGifTapped(item);
                }
            });
        }
    }

    private static final class RowHolder {
        TileHolder[] tiles;
    }

    private static final class TileHolder {
        FrameLayout container;
        ImageView image;
        View ripple;
    }
}
