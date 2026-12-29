package app.morphe.extension.swiftkey.mods.theme;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import org.json.JSONObject;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.swiftkey.CustomLayoutsRuntime;
import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.mods.layout.LayoutPreviewRenderer;
import app.morphe.extension.swiftkey.mods.layout.LayoutStudioScreen;
import app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec;

/**
 * Searchable catalogue of every theme available in SwiftKey Reborn: built-in themes from
 * {@code assets/themes/} (including extra theme packs) and user themes from "My themes".
 * Supports name search, category filters and switchable grid/list layouts.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class ThemeCatalogScreen {
    private static final String HOST_ACTIVITY = "com.touchtype.installer.none.NoInstaller";
    public static final String EXTRA_THEME_CATALOG = "app.morphe.swiftkey.THEME_CATALOG";
    private static final String TAG = "SwiftKeyThemeCatalog";
    private static final String PREFS = "theme_catalog_ui";
    private static final String PREF_MODE = "view_mode";

    private static final int MODE_GRID2 = 0;
    private static final int MODE_GRID3 = 1;
    private static final int MODE_LIST = 2;

    private static final int FILTER_ALL = 0;
    private static final int FILTER_MINE = 1;
    private static final int FILTER_LIGHT = 2;
    private static final int FILTER_DARK = 3;

    private static final int TAB_THEMES = 0;
    private static final int TAB_LAYOUTS = 1;
    private static final int LAYOUT_FILTER_ALL = 0;
    private static final int LAYOUT_FILTER_RU = 1;
    private static final int LAYOUT_FILTER_EN = 2;
    private static final int LAYOUT_FILTER_MODIFIED = 3;

    private static final class LayoutItem {
        final String entryName;
        final String name;
        final boolean modified;
        final String lang; // "RU", "EN" or ""
        Bitmap preview;

        LayoutItem(String entryName, String name, boolean modified, String lang) {
            this.entryName = entryName;
            this.name = name;
            this.modified = modified;
            this.lang = lang;
        }
    }

    private static java.lang.ref.WeakReference<ThemeCatalogScreen> activeScreen = new java.lang.ref.WeakReference<>(null);

    private static final class Item {
        final String name;
        final String assetDir;
        final String galleryId;
        final String styleJson;
        final boolean builtin;
        final boolean dark;
        Bitmap preview;
        boolean requested;
        final List<ImageView> views = new ArrayList<>();

        Item(String name, String assetDir, String galleryId, String styleJson, boolean builtin, boolean dark) {
            this.name = name;
            this.assetDir = assetDir;
            this.galleryId = galleryId;
            this.styleJson = styleJson;
            this.builtin = builtin;
            this.dark = dark;
        }
    }

    private final Activity activity;
    private EditText searchField;
    private TextView countTv;
    private Button modeBtn;
    private Button resetBtn;
    private TextView themesTab;
    private TextView layoutsTab;
    private TextView previewHint;
    private String previewLayoutEntry = "";
    private String previewLayoutSignature = "";
    private String previewLayoutName = "";
    private volatile SwiftKeyLayoutCodec.Layout previewLayout;
    private LinearLayout tabsRow;
    private LinearLayout filterRow;
    private LinearLayout listHost;
    private ScrollView scroll;
    private final List<Item> all = new ArrayList<>();
    private final List<Item> shown = new ArrayList<>();
    private final List<LayoutItem> allLayouts = new ArrayList<>();
    private final List<LayoutItem> shownLayouts = new ArrayList<>();
    private int viewMode = MODE_GRID2;
    private int filter = FILTER_ALL;
    private int currentTab = TAB_THEMES;
    private int layoutFilter = LAYOUT_FILTER_ALL;
    private boolean layoutsLoaded;
    private boolean loadingLayouts;
    private boolean loading;
    private boolean applying;
    private int generation;
    private String query = "";

    private ThemeCatalogScreen(Activity activity) {
        this.activity = activity;
    }

    public static Intent intent(Context context) {
        return new Intent().setClassName(context, HOST_ACTIVITY).putExtra(EXTRA_THEME_CATALOG, true);
    }

    public static boolean isThemeCatalogIntent(Activity activity) {
        Intent intent = activity.getIntent();
        return intent != null && intent.getBooleanExtra(EXTRA_THEME_CATALOG, false);
    }

    public static void beforeCreate(Activity activity) {
        if (!isThemeCatalogIntent(activity)) return;
        activity.setTheme(Build.VERSION.SDK_INT >= 29
                ? android.R.style.Theme_DeviceDefault_DayNight
                : android.R.style.Theme_DeviceDefault_Light);
        activity.requestWindowFeature(Window.FEATURE_NO_TITLE);
    }

    public static boolean onCreate(Activity activity) {
        if (!isThemeCatalogIntent(activity)) return false;
        ThemeCatalogScreen screen = new ThemeCatalogScreen(activity);
        activeScreen = new java.lang.ref.WeakReference<>(screen);
        screen.build();
        return true;
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private boolean isSystemDark() {
        return (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    static int resolveThemeColor(Context context, int attr) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, tv, true)) {
            int color;
            if (tv.resourceId != 0) {
                color = context.getResources().getColor(tv.resourceId, context.getTheme());
            } else if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                color = tv.data;
            } else {
                color = 0;
            }
            if (((color >>> 24) & 0xFF) >= 0x20) return color;
        }
        if (attr == android.R.attr.colorAccent) {
            return app.morphe.extension.swiftkey.ModUiStyle.accentColor(context);
        }
        if (attr == android.R.attr.textColorSecondary) {
            return app.morphe.extension.swiftkey.ModUiStyle.secondaryTextColor(context);
        }
        return app.morphe.extension.swiftkey.ModUiStyle.primaryTextColor(context);
    }

    private int themeColor(int attr) {
        return resolveThemeColor(activity, attr);
    }

    private Drawable roundRect(int fill, int radius, int strokeWidth, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius);
        if (strokeWidth > 0) g.setStroke(strokeWidth, stroke);
        return g;
    }

    private TextView label(String text, int sizeSp, int colorAttr) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTextColor(themeColor(colorAttr));
        return tv;
    }

    private void build() {
        SharedPreferences ui = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        viewMode = Math.max(0, Math.min(2, ui.getInt(PREF_MODE, MODE_GRID2)));

        activity.setTitle(I18n.tr("Каталог тем", "Theme catalog", "Catálogo de temas"));
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        Toolbar toolbar = new Toolbar(activity);
        root.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Section tabs: Themes | Layouts
        tabsRow = new LinearLayout(activity);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsRow.setPadding(dp(10), dp(4), dp(10), dp(2));
        themesTab = makeTabView(I18n.tr("Темы", "Themes", "Temas"));
        themesTab.setOnClickListener(v -> switchTab(TAB_THEMES));
        tabsRow.addView(themesTab, new LinearLayout.LayoutParams(0, dp(40), 1f));
        layoutsTab = makeTabView(I18n.tr("Раскладки", "Layouts", "Distribuciones"));
        layoutsTab.setOnClickListener(v -> switchTab(TAB_LAYOUTS));
        LinearLayout.LayoutParams ltLp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        ltLp.setMargins(dp(6), 0, 0, 0);
        tabsRow.addView(layoutsTab, ltLp);
        root.addView(tabsRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        updateTabStyles();

        // Search bar
        LinearLayout searchBox = new LinearLayout(activity);
        searchBox.setOrientation(LinearLayout.HORIZONTAL);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        searchBox.setPadding(dp(10), dp(4), dp(10), dp(4));
        searchBox.setBackground(roundRect(
                isSystemDark() ? 0xFF1C1D22 : 0xFFFFFFFF,
                dp(12), dp(1), isSystemDark() ? 0xFF2B2D36 : 0xFFDCE1E8));
        TextView searchIcon = label("⌕", 16, android.R.attr.textColorSecondary);
        searchBox.addView(searchIcon, new LinearLayout.LayoutParams(dp(24), dp(32)));
        searchField = new EditText(activity);
        searchField.setSingleLine(true);
        searchField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        searchField.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchField.setBackground(null);
        searchField.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        searchField.setTextColor(themeColor(android.R.attr.textColorPrimary));
        searchField.setHintTextColor(themeColor(android.R.attr.textColorSecondary));
        searchField.setHint(I18n.tr("Поиск темы по названию…", "Search themes by name…", "Buscar temas por nombre…"));
        searchField.setPadding(dp(2), dp(6), dp(2), dp(6));
        searchField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                query = s == null ? "" : s.toString().trim().toLowerCase(java.util.Locale.ROOT);
                onQueryChanged();
            }
        });
        searchBox.addView(searchField, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView clear = label("×", 18, android.R.attr.textColorSecondary);
        clear.setGravity(Gravity.CENTER);
        clear.setPadding(dp(6), 0, dp(4), 0);
        clear.setOnClickListener(v -> searchField.setText(""));
        searchBox.addView(clear, new LinearLayout.LayoutParams(dp(32), dp(36)));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        searchLp.setMargins(dp(10), dp(6), dp(10), dp(4));
        root.addView(searchBox, searchLp);

        // Mode + reset row
        LinearLayout controls = new LinearLayout(activity);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(dp(10), dp(2), dp(10), dp(2));
        modeBtn = new Button(activity);
        modeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        modeBtn.setMinimumHeight(dp(38));
        modeBtn.setMinHeight(dp(38));
        modeBtn.setPadding(dp(8), dp(6), dp(8), dp(6));
        app.morphe.extension.swiftkey.ModUiStyle.styleSecondaryButton(modeBtn, activity, 10, app.morphe.extension.swiftkey.ModUiIcons.Icon.GRID);
        modeBtn.setOnClickListener(v -> {
            viewMode = (viewMode + 1) % 3;
            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(PREF_MODE, viewMode).apply();
            updateModeLabel();
            if (currentTab == TAB_LAYOUTS) renderLayouts();
            else render();
        });
        controls.addView(modeBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        countTv = label("", 12, android.R.attr.textColorSecondary);
        countTv.setGravity(Gravity.CENTER);
        controls.addView(countTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        resetBtn = new Button(activity);
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        resetBtn.setMinimumHeight(dp(38));
        resetBtn.setMinHeight(dp(38));
        resetBtn.setPadding(dp(8), dp(6), dp(8), dp(6));
        app.morphe.extension.swiftkey.ModUiStyle.styleSecondaryButton(resetBtn, activity, 10, app.morphe.extension.swiftkey.ModUiIcons.Icon.RESET);
        resetBtn.setText(I18n.tr("Встроенная тема", "Built-in theme", "Tema integrado"));
        resetBtn.setOnClickListener(v -> resetOverlay());
        controls.addView(resetBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(controls, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Filter chips
        HorizontalScrollView filterScroll = new HorizontalScrollView(activity);
        filterScroll.setHorizontalScrollBarEnabled(false);
        filterRow = new LinearLayout(activity);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setPadding(dp(10), dp(2), dp(10), dp(6));
        filterScroll.addView(filterRow);
        root.addView(filterScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        previewHint = label("", 11, android.R.attr.textColorSecondary);
        previewHint.setPadding(dp(14), 0, dp(14), dp(4));
        root.addView(previewHint, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        listHost = new LinearLayout(activity);
        listHost.setOrientation(LinearLayout.VERTICAL);
        listHost.setPadding(dp(8), dp(2), dp(8), dp(16));
        scroll.addView(listHost);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left = insets.getSystemWindowInsetLeft(), top = insets.getSystemWindowInsetTop();
            int right = insets.getSystemWindowInsetRight(), bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
                DisplayCutout cutout = insets.getDisplayCutout();
                left = Math.max(left, cutout.getSafeInsetLeft());
                top = Math.max(top, cutout.getSafeInsetTop());
                right = Math.max(right, cutout.getSafeInsetRight());
                bottom = Math.max(bottom, cutout.getSafeInsetBottom());
            }
            view.setPadding(left, top, right, 0);
            listHost.setPadding(dp(8), dp(2), dp(8), dp(16) + bottom);
            return insets;
        });

        activity.setContentView(root);
        activity.setActionBar(toolbar);
        ActionBar bar = activity.getActionBar();
        if (bar != null) {
            bar.setTitle(I18n.tr("Каталог тем", "Theme catalog", "Catálogo de temas"));
            bar.setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> activity.finish());
        root.requestApplyInsets();

        updateModeLabel();
        renderFilters();
        root.post(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                loadCatalog();
            }
        });
    }

    private TextView makeTabView(String title) {
        TextView tab = new TextView(activity);
        tab.setText(title);
        tab.setGravity(Gravity.CENTER);
        tab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        return tab;
    }

    private void updateTabStyles() {
        boolean layoutsEnabled = CustomLayoutsRuntime.isPatchEnabled() || LayoutStudioScreen.isPatchEnabled();
        layoutsTab.setVisibility(layoutsEnabled ? View.VISIBLE : View.GONE);
        for (int i = 0; i < 2; i++) {
            TextView tab = i == 0 ? themesTab : layoutsTab;
            boolean selected = currentTab == i;
            tab.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tab.setTextColor(selected
                    ? (isSystemDark() ? 0xFF0B0B0B : 0xFFFFFFFF)
                    : themeColor(android.R.attr.textColorPrimary));
            tab.setBackground(roundRect(
                    selected ? (isSystemDark() ? 0xFF9BD8FF : 0xFF1A73E8)
                            : (isSystemDark() ? 0xFF262832 : 0xFFEAECEF),
                    dp(12), dp(1), isSystemDark() ? 0xFF3A3D4A : 0xFFD0D7DE));
        }
    }

    private void switchTab(int tab) {
        if (tab == currentTab) {
            if (tab == TAB_LAYOUTS) loadLayouts();
            else refreshPreviewsIfLayoutChanged();
            return;
        }
        currentTab = tab;
        updateTabStyles();
        searchField.setText("");
        query = "";
        searchField.setHint(tab == TAB_LAYOUTS
                ? I18n.tr("Поиск раскладки…", "Search layouts…", "Buscar distribución…")
                : I18n.tr("Поиск темы по названию…", "Search themes by name…", "Buscar temas por nombre…"));
        boolean themeTab = tab == TAB_THEMES;
        modeBtn.setVisibility(View.VISIBLE);
        resetBtn.setVisibility(themeTab ? View.VISIBLE : View.GONE);
        if (previewHint != null) previewHint.setVisibility(themeTab ? View.VISIBLE : View.GONE);
        renderFilters();
        if (themeTab) {
            refreshPreviewsIfLayoutChanged();
            render();
        } else {
            if (!layoutsLoaded) loadLayouts();
            else renderLayouts();
        }
    }

    private synchronized boolean loadPreviewLayout() {
        String entry = "";
        try {
            entry = CustomLayoutsRuntime.resolveCurrentLayoutEntry(activity);
            if (entry == null) entry = "";
        } catch (Throwable ignored) {
        }
        long stamp = 0L;
        if (!entry.isEmpty()) {
            try {
                File override = new File(CustomLayoutsRuntime.getOverridesDir(activity), entry + ".json");
                if (override.isFile()) stamp = override.lastModified() ^ override.length();
            } catch (Throwable ignored) {
            }
        }
        String signature = entry + ":" + stamp;
        if (signature.equals(previewLayoutSignature)) return false;
        SwiftKeyLayoutCodec.Layout parsed = null;
        if (!entry.isEmpty()) {
            try {
                byte[] bytes = CustomLayoutsRuntime.readLayoutBytes(activity, entry);
                if (bytes != null && bytes.length > 0) parsed = SwiftKeyLayoutCodec.parseZlib(bytes);
            } catch (Throwable ignored) {
            }
        }
        previewLayoutEntry = entry;
        previewLayoutSignature = signature;
        previewLayout = parsed;
        try {
            previewLayoutName = entry.isEmpty() ? "" : CustomLayoutsRuntime.displayNameForEntry(entry);
        } catch (Throwable ignored) {
            previewLayoutName = entry;
        }
        return true;
    }

    private void updatePreviewHint() {
        if (previewHint == null) return;
        if (currentTab != TAB_THEMES) return;
        String text;
        if (previewLayoutName == null || previewLayoutName.isEmpty()) {
            text = I18n.tr("Превью тем: стандартная раскладка (выбор раскладки не найден)",
                    "Theme previews: default layout (selected layout not found)",
                    "Vistas previas: distribución estándar");
        } else {
            text = I18n.tr("Превью тем по вашей раскладке: ", "Theme previews use your layout: ", "Vistas previas con tu distribución: ")
                    + previewLayoutName;
        }
        previewHint.setText(text);
    }

    private void refreshPreviewsIfLayoutChanged() {
        new Thread(() -> {
            boolean changed = loadPreviewLayout();
            final String name = previewLayoutName;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (!changed) return;
                for (Item item : all) {
                    item.preview = null;
                    item.requested = false;
                }
                updatePreviewHint();
                if (currentTab == TAB_THEMES) render();
            });
        }).start();
    }

    private void onQueryChanged() {
        if (currentTab == TAB_LAYOUTS) renderLayouts();
        else render();
    }

    private void updateModeLabel() {
        String mode = viewMode == MODE_LIST
                ? I18n.tr("Список", "List", "Lista")
                : viewMode == MODE_GRID3
                ? I18n.tr("Сетка 3×", "Grid 3×", "Cuadrícula 3×")
                : I18n.tr("Сетка 2×", "Grid 2×", "Cuadrícula 2×");
        modeBtn.setText(mode);
    }

    private void renderFilters() {
        filterRow.removeAllViews();
        final boolean layouts = currentTab == TAB_LAYOUTS;
        final int[] ids = layouts
                ? new int[]{LAYOUT_FILTER_ALL, LAYOUT_FILTER_RU, LAYOUT_FILTER_EN, LAYOUT_FILTER_MODIFIED}
                : new int[]{FILTER_ALL, FILTER_MINE, FILTER_LIGHT, FILTER_DARK};
        String[] titles = layouts
                ? new String[]{
                        I18n.tr("Все", "All", "Todas"),
                        "RU",
                        "EN",
                        I18n.tr("Изменённые", "Modified", "Modificadas")}
                : new String[]{
                        I18n.tr("Все", "All", "Todos"),
                        I18n.tr("Мои темы", "My themes", "Mis temas"),
                        I18n.tr("Светлые", "Light", "Claros"),
                        I18n.tr("Тёмные", "Dark", "Oscuros")};
        int activeFilter = layouts ? layoutFilter : filter;
        for (int i = 0; i < ids.length; i++) {
            final int id = ids[i];
            TextView chip = new TextView(activity);
            chip.setText(titles[i]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            boolean selected = id == activeFilter;
            chip.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(selected ? (isSystemDark() ? 0xFF0B0B0B : 0xFFFFFFFF) : themeColor(android.R.attr.textColorPrimary));
            chip.setBackground(roundRect(
                    selected ? (isSystemDark() ? 0xFF9BD8FF : 0xFF1A73E8)
                            : (isSystemDark() ? 0xFF262832 : 0xFFEAECEF),
                    dp(16), dp(1), isSystemDark() ? 0xFF3A3D4A : 0xFFD0D7DE));
            chip.setPadding(dp(14), dp(6), dp(14), dp(6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dp(6), 0);
            chip.setOnClickListener(v -> {
                if (layouts) {
                    layoutFilter = id;
                    renderFilters();
                    renderLayouts();
                } else {
                    filter = id;
                    renderFilters();
                    render();
                }
            });
            filterRow.addView(chip, lp);
        }
    }

    private void loadLayouts() {
        if (loadingLayouts) return;
        loadingLayouts = true;
        new Thread(() -> {
            List<LayoutItem> loaded = new ArrayList<>();
            try {
                List<CustomLayoutsRuntime.LayoutSlot> slots = CustomLayoutsRuntime.getLayoutSlots();
                for (CustomLayoutsRuntime.LayoutSlot slot : slots) {
                    if (slot == null || slot.entryName == null || slot.entryName.isEmpty()) continue;
                    // Skip purely internal helper layers; keep everything with a readable layout.
                    if (slot.entryName.contains("_layer") || slot.entryName.contains("_popup")) continue;
                    String lower = (slot.displayName + " " + slot.entryName).toLowerCase(java.util.Locale.ROOT);
                    boolean isEn = lower.contains("(en") || lower.contains("_en_") || lower.contains(" en ")
                            || lower.contains("qwerty") || lower.contains("english") || lower.contains("+en");
                    boolean isRu = lower.contains("(ru") || lower.contains("_ru_") || lower.contains(" ru ")
                            || lower.contains("russian") || lower.contains("jazzuri") || lower.contains("ru+");
                    String lang = isEn ? "EN" : isRu ? "RU" : "";
                    boolean modified = CustomLayoutsRuntime.hasOverride(activity, slot.entryName);
                    LayoutItem item = new LayoutItem(slot.entryName, slot.displayName, modified, lang);
                    try {
                        byte[] bytes = CustomLayoutsRuntime.readLayoutBytes(activity, slot.entryName);
                        if (bytes == null || bytes.length == 0) continue;
                        SwiftKeyLayoutCodec.Layout parsed = SwiftKeyLayoutCodec.parseZlib(bytes);
                        if (parsed == null || parsed.rows == null || parsed.rows.isEmpty()) continue;
                        item.preview = LayoutPreviewRenderer.render(parsed, 480, 226);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    loaded.add(item);
                }
            } catch (Throwable e) {
                Log.e(TAG, "Cannot read layouts", e);
            }
            final List<LayoutItem> result = loaded;
            activity.runOnUiThread(() -> {
                loadingLayouts = false;
                if (activity.isFinishing() || activity.isDestroyed()) return;
                layoutsLoaded = true;
                allLayouts.clear();
                allLayouts.addAll(result);
                if (currentTab == TAB_LAYOUTS) renderLayouts();
            });
        }).start();
    }

    private List<LayoutItem> selectLayouts() {
        List<LayoutItem> out = new ArrayList<>();
        for (LayoutItem item : allLayouts) {
            if (layoutFilter == LAYOUT_FILTER_RU && !"RU".equals(item.lang)) continue;
            if (layoutFilter == LAYOUT_FILTER_EN && !"EN".equals(item.lang)) continue;
            if (layoutFilter == LAYOUT_FILTER_MODIFIED && !item.modified) continue;
            if (!query.isEmpty()) {
                String hay = (item.name + " " + item.entryName).toLowerCase(java.util.Locale.ROOT);
                if (!hay.contains(query)) continue;
            }
            out.add(item);
        }
        return out;
    }

    private void renderLayouts() {
        listHost.removeAllViews();
        shownLayouts.clear();
        shownLayouts.addAll(selectLayouts());
        countTv.setText(I18n.tr("Найдено: ", "Found: ", "Encontradas: ") + shownLayouts.size() + " / " + allLayouts.size());
        if (!layoutsLoaded && loadingLayouts) {
            TextView wait = label(I18n.tr("Загружаю раскладки…", "Loading layouts…", "Cargando distribuciones…"),
                    14, android.R.attr.textColorSecondary);
            wait.setGravity(Gravity.CENTER);
            wait.setPadding(dp(16), dp(40), dp(16), dp(40));
            listHost.addView(wait);
            return;
        }
        if (shownLayouts.isEmpty()) {
            TextView empty = label(I18n.tr("Раскладки не найдены.", "No layouts found.", "No se encontraron distribuciones."),
                    14, android.R.attr.textColorSecondary);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(40), dp(16), dp(40));
            listHost.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        if (viewMode == MODE_LIST) {
            for (LayoutItem item : shownLayouts) listHost.addView(buildLayoutRow(item));
            return;
        }
        int cols = viewMode == MODE_GRID3 ? 3 : 2;
        for (int i = 0; i < shownLayouts.size(); i += cols) {
            LinearLayout gridRow = new LinearLayout(activity);
            gridRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                if (i + c < shownLayouts.size()) {
                    gridRow.addView(buildLayoutGridCard(shownLayouts.get(i + c), cols), lp);
                } else {
                    gridRow.addView(new View(activity), lp);
                }
            }
            listHost.addView(gridRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private LinearLayout buildLayoutGridCard(LayoutItem item, int cols) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(cols == 3 ? 6 : 8), dp(cols == 3 ? 6 : 8), dp(cols == 3 ? 6 : 8), dp(cols == 3 ? 6 : 8));
        card.setBackground(roundRect(
                item.modified ? (isSystemDark() ? 0xFF1F3345 : 0xFFE3F0FF)
                        : (isSystemDark() ? 0xFF23252D : 0xFFF4F6F9),
                dp(12), dp(item.modified ? 2 : 1),
                item.modified ? (isSystemDark() ? 0xFF6FC3FF : 0xFF1A73E8)
                        : (isSystemDark() ? 0xFF343742 : 0xFFDCE1E8)));

        FrameLayout holder = new FrameLayout(activity);
        holder.setClipToOutline(true);
        holder.setBackground(roundRect(0xFF17191F, dp(8), 0, 0));
        ImageView iv = new ImageView(activity);
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        if (item.preview != null) iv.setImageBitmap(item.preview);
        holder.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        card.addView(holder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(cols == 3 ? 60 : 88)));

        TextView name = label(item.name, cols == 3 ? 11 : 13, android.R.attr.textColorPrimary);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setPadding(dp(2), dp(6), dp(2), 0);
        card.addView(name);

        String sub = item.lang.isEmpty() ? I18n.tr("Раскладка", "Layout", "Distribución") : item.lang;
        if (item.modified) sub += " · " + I18n.tr("изменена", "modified", "modificada");
        TextView meta = label(sub, cols == 3 ? 10 : 11, android.R.attr.textColorSecondary);
        meta.setGravity(Gravity.CENTER);
        meta.setSingleLine(true);
        meta.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(meta);

        card.setOnClickListener(v -> {
            if (LayoutStudioScreen.isPatchEnabled()) {
                activity.startActivity(LayoutStudioScreen.intent(activity, item.entryName));
            } else {
                Toast.makeText(activity,
                        I18n.tr("Редактор раскладок не включён в этой сборке", "Layout Studio is not enabled in this build", "Layout Studio no está activado"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        return card;
    }

    private LinearLayout buildLayoutRow(LayoutItem item) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(8), dp(10), dp(8));
        row.setBackground(roundRect(
                item.modified ? (isSystemDark() ? 0xFF1F3345 : 0xFFE3F0FF)
                        : (isSystemDark() ? 0xFF23252D : 0xFFF4F6F9),
                dp(12), dp(item.modified ? 2 : 1),
                item.modified ? (isSystemDark() ? 0xFF6FC3FF : 0xFF1A73E8)
                        : (isSystemDark() ? 0xFF343742 : 0xFFDCE1E8)));
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, dp(3), 0, dp(3));
        row.setLayoutParams(rowLp);

        FrameLayout holder = new FrameLayout(activity);
        holder.setClipToOutline(true);
        holder.setBackground(roundRect(0xFF17191F, dp(8), 0, 0));
        ImageView iv = new ImageView(activity);
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        if (item.preview != null) iv.setImageBitmap(item.preview);
        holder.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        row.addView(holder, new LinearLayout.LayoutParams(dp(136), dp(68)));

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(10), 0, dp(6), 0);
        TextView name = label(item.name, 15, android.R.attr.textColorPrimary);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(name);
        String sub = I18n.tr("Раскладка", "Layout", "Distribución");
        if (!item.lang.isEmpty()) sub += " · " + item.lang;
        if (item.modified) sub += " · " + I18n.tr("изменена", "modified", "modificada");
        TextView meta = label(sub, 12, android.R.attr.textColorSecondary);
        meta.setSingleLine(true);
        meta.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(meta);
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(label("›", 20, android.R.attr.textColorSecondary));

        row.setOnClickListener(v -> {
            if (LayoutStudioScreen.isPatchEnabled()) {
                activity.startActivity(LayoutStudioScreen.intent(activity, item.entryName));
            } else {
                Toast.makeText(activity,
                        I18n.tr("Редактор раскладок не включён в этой сборке", "Layout Studio is not enabled in this build", "Layout Studio no está activado"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        return row;
    }

    private void loadCatalog() {
        final ThemeGallery gallery;
        final List<ThemeStudioRuntime.ThemeSlot> builtins;
        try {
            gallery = new ThemeGallery(ThemeStudioRuntime.getStudioDir(activity));
        } catch (Exception e) {
            Log.e(TAG, "Cannot read gallery", e);
            return;
        }
        builtins = ThemeStudioRuntime.listThemes(activity);
        new Thread(() -> {
            loadPreviewLayout();
            List<Item> loaded = new ArrayList<>();
            // User themes first.
            for (String gid : gallery.ids()) {
                String style = gallery.style(gid);
                String gname = gallery.name(gid);
                boolean dark = isDarkStyle(style, gname);
                loaded.add(new Item(gname, null, gid, style, false, dark));
            }
            for (ThemeStudioRuntime.ThemeSlot slot : builtins) {
                if (slot.isGlobal || slot.assetDir == null || slot.assetDir.isEmpty()) continue;
                String style = readAssetStyle(slot.assetDir);
                loaded.add(new Item(slot.displayName, slot.assetDir, null, style, true, isDarkStyle(style, slot.displayName)));
            }
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                all.clear();
                all.addAll(loaded);
                updatePreviewHint();
                render();
            });
        }).start();
    }

    private String readAssetStyle(String dir) {
        try (InputStream in = activity.getAssets().open("themes/" + dir + "/style.json")) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return new String(out.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isDarkStyle(String style, String name) {
        String lowerName = name == null ? "" : name.toLowerCase(java.util.Locale.ROOT);
        if (style != null) {
            try {
                org.json.JSONObject root = new org.json.JSONObject(style);
                org.json.JSONObject palette = root.optJSONObject("palette");
                if (palette != null) {
                    // Best signal across bitmap/9-patch and vector themes: base key letter colour.
                    // Dark themes always draw bright letters (lum >= 0.5), light themes draw dark letters.
                    Integer fg = resolveBaseKeyTextColor(root, palette);
                    if (fg != null) {
                        return luminance(fg) >= 0.50;
                    }
                    Integer bg = firstOpaquePaletteColor(palette,
                            "background_color", "BG", "Background", "Keyboard Background");
                    if (bg != null) {
                        return luminance(bg) < 0.45;
                    }
                }
                if (looksDarkByName(lowerName)) return true;
                String shade = root.optString("shade", "");
                if ("DARK".equalsIgnoreCase(shade)) return true;
                if ("LIGHT".equalsIgnoreCase(shade)) return false;
            } catch (Throwable ignored) {
            }
        }
        return looksDarkByName(lowerName);
    }

    private static Integer resolveBaseKeyTextColor(org.json.JSONObject root, org.json.JSONObject palette) {
        try {
            org.json.JSONObject primary = root.optJSONObject("primary_layout");
            org.json.JSONObject keys = primary != null ? primary.optJSONObject("keyboard_keys") : null;
            org.json.JSONObject base = keys != null ? keys.optJSONObject("base") : null;
            org.json.JSONObject textStyle = base != null ? base.optJSONObject("text_style") : null;
            Object unpressed = textStyle != null ? textStyle.opt("unpressed") : null;
            String tsName = null;
            if (unpressed instanceof String) {
                tsName = (String) unpressed;
            } else if (unpressed instanceof org.json.JSONObject) {
                org.json.JSONObject uo = (org.json.JSONObject) unpressed;
                tsName = uo.optString("light", uo.optString("dark", null));
            }
            if (tsName != null) {
                org.json.JSONObject styles = root.optJSONObject("text_styles");
                org.json.JSONObject ts = styles != null ? styles.optJSONObject(tsName) : null;
                org.json.JSONObject colObj = ts != null ? ts.optJSONObject("color") : null;
                if (colObj != null) {
                    String cname = colObj.optString("color",
                            colObj.optString("light", colObj.optString("dark", null)));
                    if (cname != null && !cname.isEmpty()) {
                        Integer c = firstOpaquePaletteColor(palette, cname);
                        if (c != null) return c;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return firstOpaquePaletteColor(palette, "main_text", "Base Key", "Primary Text", "Text", "mk_label");
    }

    private static boolean looksDarkByName(String lowerName) {
        return lowerName.contains("dark") || lowerName.contains("black") || lowerName.contains("night")
                || lowerName.contains("amoled") || lowerName.contains("obsidian") || lowerName.contains("carbon")
                || lowerName.contains("темн") || lowerName.contains("тёмн") || lowerName.contains("черн")
                || lowerName.contains("чёрн") || lowerName.contains("ноч");
    }

    private static Integer firstOpaquePaletteColor(org.json.JSONObject palette, String... keys) {
        for (String k : keys) {
            if (!palette.has(k)) continue;
            Object v = palette.opt(k);
            if (v instanceof Number) {
                int argb = ((Number) v).intValue();
                if (((argb >>> 24) & 0xFF) >= 0x80) return argb;
            }
        }
        return null;
    }

    private static double luminance(int argb) {
        double r = ((argb >>> 16) & 0xFF) / 255.0;
        double g = ((argb >>> 8) & 0xFF) / 255.0;
        double b = (argb & 0xFF) / 255.0;
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private List<Item> selectItems() {
        List<Item> out = new ArrayList<>();
        for (Item item : all) {
            if (filter == FILTER_MINE && item.builtin) continue;
            if (filter == FILTER_LIGHT && item.dark) continue;
            if (filter == FILTER_DARK && !item.dark) continue;
            if (!query.isEmpty() && !item.name.toLowerCase(java.util.Locale.ROOT).contains(query)) continue;
            out.add(item);
        }
        return out;
    }

    private boolean isActive(Item item) {
        if (item.builtin) {
            String activeDir = ThemeStudioRuntime.getActiveCatalogDir(activity);
            return activeDir != null && activeDir.equals(item.assetDir);
        }
        try {
            ThemeGallery gallery = new ThemeGallery(ThemeStudioRuntime.getStudioDir(activity));
            return ThemeStudioRuntime.getActiveCatalogDir(activity) == null
                    && item.galleryId != null && item.galleryId.equals(gallery.active());
        } catch (Exception ignored) {
            return false;
        }
    }

    private void render() {
        generation++;
        int gen = generation;
        listHost.removeAllViews();
        for (Item item : all) item.views.clear();
        shown.clear();
        shown.addAll(selectItems());
        countTv.setText(I18n.tr("Найдено: ", "Found: ", "Encontrados: ") + shown.size() + " / " + all.size());

        if (shown.isEmpty()) {
            TextView empty = label(I18n.tr("Ничего не найдено. Попробуйте другой запрос или фильтр.",
                    "Nothing found. Try another query or filter.",
                    "Nada encontrado. Prueba otra búsqueda."), 14, android.R.attr.textColorSecondary);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(40), dp(16), dp(40));
            listHost.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else if (viewMode == MODE_LIST) {
            for (Item item : shown) listHost.addView(buildListRow(item));
        } else {
            listHost.addView(buildGrid(shown, viewMode == MODE_GRID3 ? 3 : 2));
        }
        scheduleThumbnails(gen);
    }

    private FrameLayout buildPreview(Item item) {
        FrameLayout holder = new FrameLayout(activity);
        holder.setClipToOutline(true);
        int radius = dp(8);
        holder.setBackground(roundRect(item.dark ? 0xFF1B1D22 : 0xFFDCE1E8, radius, 0, 0));
        ImageView iv = new ImageView(activity);
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        iv.setContentDescription(item.name);
        holder.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        item.views.add(iv);
        if (item.preview != null) iv.setImageBitmap(item.preview);
        holder.setOnClickListener(v -> apply(item));
        return holder;
    }

    private LinearLayout buildListRow(Item item) {
        boolean active = isActive(item);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(8), dp(10), dp(8));
        row.setBackground(roundRect(
                active ? (isSystemDark() ? 0xFF1F3345 : 0xFFE3F0FF)
                        : (isSystemDark() ? 0xFF23252D : 0xFFF4F6F9),
                dp(12), dp(active ? 2 : 1),
                active ? (isSystemDark() ? 0xFF6FC3FF : 0xFF1A73E8)
                        : (isSystemDark() ? 0xFF343742 : 0xFFDCE1E8)));
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, dp(3), 0, dp(3));
        row.setLayoutParams(rowLp);

        FrameLayout preview = buildPreview(item);
        row.addView(preview, new LinearLayout.LayoutParams(dp(136), dp(68)));
        row.setOnClickListener(v -> apply(item));

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(10), 0, dp(6), 0);
        TextView name = label((active ? "✓ " : "") + item.name, 15, android.R.attr.textColorPrimary);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(name);
        String sub = item.builtin
                ? I18n.tr("Встроенная тема SwiftKey", "Built-in SwiftKey theme", "Tema integrado de SwiftKey")
                : I18n.tr("Моя тема (My Keyboard / импорт)", "My theme (My Keyboard / imported)", "Mi tema (importado)");
        TextView meta = label(sub, 12, android.R.attr.textColorSecondary);
        meta.setSingleLine(true);
        meta.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(meta);
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (active) {
            TextView check = label("✓", 18, android.R.attr.colorAccent);
            check.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(check);
        }
        return row;
    }

    private android.widget.GridLayout buildGrid(List<Item> items, int columns) {
        android.widget.GridLayout grid = new android.widget.GridLayout(activity);
        grid.setColumnCount(columns);
        grid.setAlignmentMode(android.widget.GridLayout.ALIGN_BOUNDS);
        grid.setUseDefaultMargins(false);
        int gap = dp(3);
        for (Item item : items) {
            boolean active = isActive(item);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(6), dp(6), dp(6), dp(6));
            card.setBackground(roundRect(
                    active ? (isSystemDark() ? 0xFF1F3345 : 0xFFE3F0FF)
                            : (isSystemDark() ? 0xFF23252D : 0xFFF4F6F9),
                    dp(12), dp(active ? 2 : 1),
                    active ? (isSystemDark() ? 0xFF6FC3FF : 0xFF1A73E8)
                            : (isSystemDark() ? 0xFF343742 : 0xFFDCE1E8)));
            FrameLayout preview = buildPreview(item);
            card.addView(preview, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, columns == 3 ? dp(62) : dp(96)));
            TextView name = label((active ? "✓ " : "") + item.name, columns == 3 ? 11 : 13, android.R.attr.textColorPrimary);
            name.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            name.setEllipsize(TextUtils.TruncateAt.END);
            name.setPadding(0, dp(5), 0, dp(1));
            card.addView(name);
            TextView kind = label(item.builtin
                            ? (item.dark ? I18n.tr("Встроенная · тёмная", "Built-in · dark", "Integrado · oscuro")
                            : I18n.tr("Встроенная · светлая", "Built-in · light", "Integrado · claro"))
                            : I18n.tr("Моя тема", "My theme", "Mi tema"),
                    columns == 3 ? 9 : 10, android.R.attr.textColorSecondary);
            kind.setGravity(Gravity.CENTER);
            kind.setSingleLine(true);
            card.addView(kind);
            card.setOnClickListener(v -> apply(item));

            android.widget.GridLayout.LayoutParams lp = new android.widget.GridLayout.LayoutParams(
                    android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f),
                    android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.setMargins(gap, gap, gap, gap);
            grid.addView(card, lp);
        }
        return grid;
    }

    private void scheduleThumbnails(int gen) {
        if (loading) return;
        final List<Item> pending = new ArrayList<>();
        for (Item item : shown) {
            if (item.preview == null && !item.requested) {
                item.requested = true;
                pending.add(item);
            }
        }
        if (pending.isEmpty()) return;
        loading = true;
        new Thread(() -> {
            for (Item item : pending) {
                try {
                    item.preview = buildPreviewBitmap(item);
                } catch (Throwable ignored) {
                    item.preview = null;
                }
                final Item done = item;
                activity.runOnUiThread(() -> {
                    if (gen != generation || activity.isFinishing() || activity.isDestroyed()) return;
                    if (done.preview != null) {
                        for (ImageView view : done.views) view.setImageBitmap(done.preview);
                    }
                });
            }
            loading = false;
            activity.runOnUiThread(() -> {
                if (gen == generation && !activity.isFinishing() && !activity.isDestroyed()) {
                    // A later render may have queued more items while we were busy.
                    scheduleThumbnails(generation);
                }
            });
        }).start();
    }

    private Bitmap buildPreviewBitmap(Item item) throws Exception {
        if (item.styleJson == null) return null;
        StudioStyle style = new StudioStyle(new JSONObject(item.styleJson));
        StudioDrawable loader;
        if (item.builtin) {
            loader = new StudioDrawable(activity, item.assetDir, true);
        } else {
            File dir = ThemeStudioRuntime.getStudioDir(activity);
            try {
                ThemeGallery g = new ThemeGallery(dir);
                File slot = g.dir(item.galleryId);
                loader = new StudioDrawable(activity, slot);
            } catch (Exception e) {
                loader = new StudioDrawable(activity, item.assetDir == null ? "" : item.assetDir, true);
            }
        }
        return ThemePreviewRenderer.render(activity, style, loader, item.dark, 480, 226, previewLayout);
    }

    private void apply(Item item) {
        if (applying) return;
        applying = true;
        final String name = item.name;
        new Thread(() -> {
            boolean ok = false;
            try {
                synchronized (ThemeStudioRuntime.class) {
                    if (item.builtin) {
                        ok = ThemeStudioRuntime.selectCatalogTheme(activity, item.assetDir);
                    } else if (item.galleryId != null) {
                        ThemeGallery gallery = new ThemeGallery(ThemeStudioRuntime.getStudioDir(activity));
                        gallery.select(item.galleryId);
                        ThemeStudioRuntime.reloadFromDisk(activity);
                        ok = true;
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Catalog apply failed", e);
            }
            final boolean success = ok;
            activity.runOnUiThread(() -> {
                applying = false;
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (!success) {
                    Toast.makeText(activity, I18n.tr("Не удалось применить тему", "Could not apply theme", "No se pudo aplicar el tema"),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                boolean live = ThemeStudioRuntime.refreshKeyboard();
                String msg = name + (live ? "" : I18n.tr(". Если вид не изменился, откройте клавиатуру.", ". If unchanged, open the keyboard.", ". Si no cambia, abre el teclado."));
                Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
                final int savedScrollY = scroll != null ? scroll.getScrollY() : 0;
                render();
                if (scroll != null) {
                    scroll.post(() -> scroll.scrollTo(0, savedScrollY));
                }
            });
        }).start();
    }

    private void resetOverlay() {
        if (applying) return;
        applying = true;
        new Thread(() -> {
            boolean ok;
            synchronized (ThemeStudioRuntime.class) {
                ok = ThemeStudioRuntime.resetCatalogSelection(activity);
            }
            final boolean success = ok;
            activity.runOnUiThread(() -> {
                applying = false;
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (success) ThemeStudioRuntime.refreshKeyboard();
                Toast.makeText(activity, success
                                ? I18n.tr("Возвращена встроенная тема SwiftKey", "Back to the built-in SwiftKey theme", "Tema integrado de SwiftKey restaurado")
                                : I18n.tr("Не удалось сбросить выбор", "Could not reset selection", "No se pudo restablecer"),
                        Toast.LENGTH_SHORT).show();
                render();
            });
        }).start();
    }
}
