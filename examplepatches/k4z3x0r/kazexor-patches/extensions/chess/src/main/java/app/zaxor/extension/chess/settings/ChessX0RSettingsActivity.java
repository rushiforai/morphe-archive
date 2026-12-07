/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.settings;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.arcade.ArcadePreview;
import app.zaxor.extension.chess.board.Blindfold;
import app.zaxor.extension.chess.board.BoardColors;
import app.zaxor.extension.chess.board.Coordinates;
import app.zaxor.extension.chess.gamereview.GameReview;
import app.zaxor.extension.chess.gamereview.LichessSecurity;
import app.zaxor.extension.chess.home.HomeLayout;
import app.zaxor.extension.chess.home.HomeTabs;
import app.zaxor.extension.chess.lichesspuzzle.LichessPuzzles;
import app.zaxor.extension.chess.misc.KeepScreenOn;
import app.zaxor.extension.chess.stockfish.Analysis;
import app.zaxor.extension.chess.stockfish.ApiEngine;
import app.zaxor.extension.chess.theme.Accent;
import app.zaxor.extension.chess.theme.Amoled;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import app.zaxor.extension.chess.x0r.CuratedPalettes;
import app.zaxor.extension.chess.x0r.DisplayControls;
import app.zaxor.extension.chess.x0r.HighRefreshRate;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.ZenMode;

/**
 * The Chess X0R screens, built in code in chess.com's dark settings style. Features with
 * options open their own page (Intent extra {@link #EXTRA_PAGE}).
 */
public final class ChessX0RSettingsActivity extends Activity {
    public static final String EXTRA_PAGE = "morphe_page";

    private static final String TITLE = "Chess X0R";
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_SECONDARY = 0xFFB4B2B0;
    /** Features that take effect when the app starts. */
    private static final List<String> NEED_RESTART = Arrays.asList(
        Features.AMOLED, Features.CURATED_PALETTES, Features.ACCENT, Features.NO_ADS,
        Features.CUSTOM_TABS, Features.CUSTOM_HOME, Features.TYPOGRAPHY, Features.LOCAL_CUSTOM_TITLE);

    private String searchQuery = "";
    private LinearLayout mainFeaturesContainer;

    /** A change waits for the app to restart; kept across these screens until it does. */
    private static boolean restartPending;

    private int backgroundColor, cardColor, lineColor, accent;
    private String page;
    private LinearLayout root, bar, list;
    private boolean mounted;
    private View restartBar;
    private TextView restartButton;
    /** The welcome screens: which one is showing, and the button that goes on. */
    private int welcomeStep;
    private LinearLayout welcomeBar;
    private TextView welcomeButton;
    private static final String WELCOME_THANKS = "thanks", WELCOME_REVIEWS = "reviews", WELCOME_PUZZLES = "puzzles";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BiometricAppLock.applyRecentsShield(this);
        page = getIntent().getStringExtra(EXTRA_PAGE);
        if (savedInstanceState != null) welcomeStep = savedInstanceState.getInt("welcome_step");
        if (!BiometricAppLock.isLocked()) {
            ensureMounted();
        }
    }

    /** Mounts the Settings Studio UI only once App Lock is verified unlocked (never behind lock). */
    public void ensureMounted() {
        if (mounted || isFinishing() || isDestroyed() || BiometricAppLock.isLocked()) return;
        mounted = true;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        root.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);

        bar = toolbar(title());
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 0, 0, dp(16));
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        welcomeBar = new LinearLayout(this);
        welcomeBar.setPadding(dp(16), dp(10), dp(16), dp(14));
        welcomeButton = text("", 16, TEXT);
        welcomeButton.setTypeface(Typeface.DEFAULT_BOLD);
        welcomeButton.setGravity(Gravity.CENTER);
        welcomeButton.setPadding(0, dp(14), 0, dp(14));
        welcomeBar.addView(welcomeButton, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(welcomeBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        restartBar = restartBar();
        root.addView(restartBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        // The app targets an SDK where activities draw edge to edge: keep content off the bars.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top;
            int bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            bar.setPadding(bar.getPaddingLeft(), top, bar.getPaddingRight(), 0);
            root.setPadding(0, 0, 0, bottom);
            return insets;
        });
        setContentView(root);
        root.requestFocus();
        // The system back goes a welcome screen back too (Android 13 and later; before that it closes them).
        if (Features.PAGE_WELCOME.equals(page) && Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                this::goBack);
        }
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!BiometricAppLock.isLocked()) {
            if (!mounted) {
                ensureMounted();
            } else {
                render();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("welcome_step", welcomeStep);
    }

    /** Back: a screen back on the welcome screens, otherwise this page closes. */
    private void goBack() {
        if (Features.PAGE_WELCOME.equals(page) && welcomeStep > 0) {
            welcomeStep--;
            render();
        } else {
            finish();
        }
    }

    private String title() {
        String studioTitle = ChessX0RStudioPages.titleFor(page);
        if (studioTitle != null) return studioTitle;
        if (Features.PAGE_HOME.equals(page)) return ChessI18n.t("Trang chủ", "Home screen");
        if (Features.PAGE_TABS.equals(page)) return ChessI18n.t("Thanh điều hướng dưới", "Bottom bar");
        if (Features.PAGE_BOARD_COLORS.equals(page)) return ChessI18n.t("Màu bàn cờ", "Board colors");
        if (Features.PAGE_ARCADE.equals(page)) return ChessI18n.t("Hiệu ứng Arcade", "Arcade animations");
        if (Features.PAGE_ACCENT.equals(page)) return ChessI18n.t("Màu nhấn", "Accent color");
        if (Features.PAGE_STOCKFISH.equals(page)) return ChessI18n.t("Phân tích Stockfish", "Stockfish analysis");
        if (Features.PAGE_PUZZLES.equals(page)) return ChessI18n.t("Bài tập Lichess", "Lichess Puzzles");
        if (Features.PAGE_GAME_REVIEW.equals(page)) return ChessI18n.t("Phân tích ván đấu", "Game Review");
        if (Features.PAGE_WELCOME.equals(page)) return ChessI18n.t("Chào mừng", "Welcome");
        return TITLE;
    }

    private void render() {
        if (list == null || isFinishing() || isDestroyed()) return;
        boolean amoled = Amoled.enabled();
        if (amoled && Features.curatedPalettesPatched() && Features.isEnabled(Features.CURATED_PALETTES)) {
            CuratedPalettes.Palette pal = CuratedPalettes.current();
            backgroundColor = pal.background;
            cardColor = pal.card;
            lineColor = pal.elevated;
        } else {
            backgroundColor = amoled ? 0xFF000000 : 0xFF262421;
            cardColor = amoled ? 0xFF161616 : 0xFF312E2B;
            lineColor = amoled ? 0xFF262626 : 0xFF3C3A37;
        }
        accent = Accent.current();
        root.setBackgroundColor(backgroundColor);
        bar.setBackgroundColor(backgroundColor);
        restartBar.setBackgroundColor(cardColor);
        restartBar.setVisibility(restartPending ? View.VISIBLE : View.GONE);
        welcomeBar.setBackgroundColor(backgroundColor);
        welcomeBar.setVisibility(Features.PAGE_WELCOME.equals(page) ? View.VISIBLE : View.GONE);
        GradientDrawable next = new GradientDrawable();
        next.setColor(accent | 0xFF000000);
        next.setCornerRadius(dp(14));
        welcomeButton.setBackground(next);
        welcomeButton.setTextColor(contrast(accent));
        GradientDrawable button = new GradientDrawable();
        button.setColor(accent | 0xFF000000);
        button.setCornerRadius(dp(18));
        restartButton.setBackground(button);
        restartButton.setTextColor(contrast(accent));
        getWindow().setStatusBarColor(backgroundColor);
        getWindow().setNavigationBarColor(restartPending ? cardColor : backgroundColor);

        list.removeAllViews();
        ChessX0RStudioPages.Host studioHost = new ChessX0RStudioPages.Host() {
            @Override public Activity activity() { return ChessX0RSettingsActivity.this; }
            @Override public LinearLayout list() { return list; }
            @Override public int cardColor() { return cardColor; }
            @Override public int lineColor() { return lineColor; }
            @Override public int accent() { return accent; }
            @Override public void refresh() { render(); }
            @Override public void restartNeeded() { ChessX0RSettingsActivity.this.restartNeeded(); }
        };
        if (page != null && ChessX0RStudioPages.render(page, studioHost)) return;
        if (Features.PAGE_HOME.equals(page)) renderHome();
        else if (Features.PAGE_TABS.equals(page)) renderTabs();
        else if (Features.PAGE_BOARD_COLORS.equals(page)) renderBoardColors();
        else if (Features.PAGE_ARCADE.equals(page)) renderArcade();
        else if (Features.PAGE_ACCENT.equals(page)) renderAccent();
        else if (Features.PAGE_STOCKFISH.equals(page)) renderStockfish();
        else if (Features.PAGE_PUZZLES.equals(page)) renderPuzzles();
        else if (Features.PAGE_GAME_REVIEW.equals(page)) renderGameReview();
        else if (Features.PAGE_WELCOME.equals(page)) renderWelcome();
        else renderMain();
    }

    private void open(String target) {
        startActivity(new Intent(this, ChessX0RSettingsActivity.class).putExtra(EXTRA_PAGE, target));
    }

    private void restartNeeded() {
        restartPending = true;
        render();
    }

    /** Starts the app afresh, as Settings would after a force stop. */
    private void restartApp() {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launch == null || launch.getComponent() == null) return;
            Intent restart = Intent.makeRestartActivityTask(launch.getComponent());
            restart.setPackage(getPackageName());
            startActivity(restart);
            Runtime.getRuntime().exit(0);
        } catch (Throwable throwable) {
            Utils.logError("Restart failed", throwable);
        }
    }

    private void renderMain() {
        List<Features.Feature> features = Features.patched();
        if (features.isEmpty()) {
            list.addView(caption(ChessI18n.t("Chưa có bản vá nào được chọn khi vá APK.",
                "No features were selected when this app was patched.")));
            return;
        }

        // 1. Chess X0R Studio Hero Card (Bilingual + Fair-Play Certified + Quick Pills)
        LinearLayout hero = card();
        hero.setPadding(dp(16), dp(14), dp(16), dp(14));
        TextView heroTitle = text("Chess X0R Studio", 18, accent);
        heroTitle.setTypeface(Typeface.DEFAULT_BOLD);
        hero.addView(heroTitle);
        TextView heroSub = text(
            ChessI18n.t(
                "100% Non-Root · Fair-Play Chuẩn Mực · " + Features.enabledCount() + "/" + Features.patchedCount() + " tính năng đang bật",
                "100% Non-Root · Fair-Play Certified · " + Features.enabledCount() + "/" + Features.patchedCount() + " active"
            ),
            12.5f, TEXT_SECONDARY
        );
        heroSub.setPadding(0, dp(3), 0, dp(10));
        hero.addView(heroSub);

        LinearLayout pills = new LinearLayout(this);
        pills.setOrientation(LinearLayout.HORIZONTAL);
        String langMode = ChessI18n.getLanguageMode();
        String langText = ChessI18n.LANG_VI.equals(langMode) ? "VI" : (ChessI18n.LANG_EN.equals(langMode) ? "EN" : "Auto VI/EN");
        pills.addView(heroPill("🌐 " + langText, v -> {
            String next = ChessI18n.LANG_AUTO.equals(langMode) ? ChessI18n.LANG_VI
                : (ChessI18n.LANG_VI.equals(langMode) ? ChessI18n.LANG_EN : ChessI18n.LANG_AUTO);
            ChessI18n.setLanguageMode(next);
            render();
        }));
        pills.addView(heroPill("💾 " + ChessI18n.t("Sao lưu", "Backup"), v -> open(Features.PAGE_BACKUP)));
        if (Features.cacheManagerPatched() && Features.isEnabled(Features.CACHE_MANAGER)) {
            pills.addView(heroPill("🧹 " + ChessI18n.t("Bộ nhớ", "Cache"), v -> open(Features.PAGE_CACHE)));
        }
        hero.addView(pills);
        list.addView(hero, cardParams(4));

        // 2. Master Pause Banner
        LinearLayout pauseCard = card();
        pauseCard.addView(switchRow(
            ChessI18n.t("Tạm dừng tổng (Master Pause)", "Master Pause"),
            ChessI18n.t("Tắt tạm thời mọi bản vá runtime mà không mất cấu hình",
                "Temporarily disable all runtime patches while keeping saved settings"),
            Features.isMasterPaused(),
            paused -> {
                Features.setMasterPaused(paused);
                render();
            }
        ));
        list.addView(pauseCard, cardParams(10));

        // 3. Diacritic-Insensitive Live Search Bar
        LinearLayout searchCard = card();
        searchCard.setPadding(dp(14), dp(4), dp(14), dp(4));
        EditText searchInput = new EditText(this);
        searchInput.setBackground(null);
        searchInput.setTextColor(TEXT);
        searchInput.setHintTextColor(TEXT_SECONDARY);
        searchInput.setTextSize(14.5f);
        searchInput.setSingleLine(true);
        searchInput.setHint(ChessI18n.t("🔍 Tìm kiếm không dấu (VD: zen, stockfish, amoled...)", "🔍 Search features (zen, stockfish, amoled...)"));
        searchInput.setText(searchQuery);
        searchInput.setSelection(searchQuery.length());
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString();
                populateMainFeatureGroups(features);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        searchCard.addView(searchInput, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        list.addView(searchCard, cardParams(10));

        mainFeaturesContainer = new LinearLayout(this);
        mainFeaturesContainer.setOrientation(LinearLayout.VERTICAL);
        list.addView(mainFeaturesContainer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        populateMainFeatureGroups(features);
        if (searchQuery.isEmpty()) root.requestFocus();
    }

    private View heroPill(String label, View.OnClickListener click) {
        TextView tv = text(label, 12.5f, TEXT);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x28FFFFFF);
        bg.setCornerRadius(dp(10));
        tv.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(8));
        tv.setLayoutParams(lp);
        tv.setOnClickListener(click);
        return tv;
    }

    private void populateMainFeatureGroups(List<Features.Feature> features) {
        if (mainFeaturesContainer == null) return;
        mainFeaturesContainer.removeAllViews();
        int matched = 0;
        for (String section : Features.SECTIONS) {
            LinearLayout group = null;
            for (Features.Feature feature : features) {
                if (!section.equals(feature.section)) continue;
                if (!ChessI18n.matches(searchQuery, feature.titleEn, feature.titleVi, feature.summaryEn, feature.summaryVi, feature.id)) {
                    continue;
                }
                matched++;
                if (group == null) {
                    mainFeaturesContainer.addView(header(Features.sectionTitle(section)));
                    group = card();
                    mainFeaturesContainer.addView(group, cardParams());
                } else {
                    group.addView(divider(56));
                }
                group.addView(featureRow(feature));
            }
        }
        if (matched == 0) {
            mainFeaturesContainer.addView(caption(ChessI18n.t("Không tìm thấy tính năng phù hợp.", "No matching features found.")));
        } else {
            mainFeaturesContainer.addView(caption(ChessI18n.t(
                "Chỉ hiển thị các bản vá đã chọn khi vá APK. Tắt công tắc để khôi phục hành vi gốc.",
                "Only features selected at patch time are shown. Toggle any switch off to restore stock behavior."
            )));
        }
    }

    private void renderHome() {
        list.addView(header("Tiles"));
        LinearLayout tiles = card();
        list.addView(tiles, cardParams());
        List<String> order = HomeLayout.tileOrder();
        Set<String> hidden = HomeLayout.hiddenTiles();
        for (int i = 0; i < order.size(); i++) {
            String id = order.get(i);
            int index = i;
            if (i > 0) tiles.addView(divider(16));
            tiles.addView(reorderRow(HomeLayout.tileTitle(id), !hidden.contains(id),
                checked -> {
                    HomeLayout.setTileHidden(id, !checked);
                    restartNeeded();
                },
                index > 0 ? () -> moveTile(order, index, -1) : null,
                index < order.size() - 1 ? () -> moveTile(order, index, 1) : null));
        }
        list.addView(header("Sections"));
        LinearLayout sections = card();
        list.addView(sections, cardParams());
        Set<String> hiddenSections = HomeLayout.hiddenSections();
        for (int i = 0; i < HomeLayout.SECTIONS.length; i++) {
            String id = HomeLayout.SECTIONS[i];
            if (i > 0) sections.addView(divider(16));
            sections.addView(switchRow(HomeLayout.SECTION_TITLES[i], null, !hiddenSections.contains(id),
                checked -> {
                    HomeLayout.setSectionHidden(id, !checked);
                    restartNeeded();
                }));
        }
        list.addView(caption("Restart the app to apply your changes. chess.com's own "
            + "Home settings (streak, Chess TV, recommendations) stay in its Settings."));
    }

    private void moveTile(List<String> order, int index, int delta) {
        List<String> moved = new ArrayList<>(order);
        String id = moved.remove(index);
        moved.add(index + delta, id);
        HomeLayout.setTileOrder(moved);
        restartNeeded();
    }

    private void renderTabs() {
        list.addView(header("Between Home and More"));
        LinearLayout tabs = card();
        list.addView(tabs, cardParams());
        List<String> order = HomeTabs.order();
        List<String> shown = HomeTabs.shownTabs();
        for (int i = 0; i < order.size(); i++) {
            String name = order.get(i);
            int index = i;
            if (i > 0) tabs.addView(divider(16));
            tabs.addView(reorderRow(tabTitle(name), shown.contains(name),
                checked -> toggleTab(name, checked),
                index > 0 ? () -> moveTab(order, index, -1) : null,
                index < order.size() - 1 ? () -> moveTab(order, index, 1) : null));
        }
        list.addView(caption("Up to " + HomeTabs.MAX_MIDDLE_TABS + " tabs. Bots and Train are tabs "
            + "chess.com shows only in some experiments. The new bar shows after a restart."));
    }

    private String tabTitle(String name) {
        int index = Arrays.asList(HomeTabs.TABS).indexOf(name);
        return index < 0 ? name : HomeTabs.TAB_TITLES[index];
    }

    private void toggleTab(String name, boolean checked) {
        List<String> order = HomeTabs.order();
        List<String> shown = new ArrayList<>(HomeTabs.shownTabs());
        if (checked && !shown.contains(name)) {
            if (shown.size() >= HomeTabs.MAX_MIDDLE_TABS) {
                Toast.makeText(this, "Up to " + HomeTabs.MAX_MIDDLE_TABS + " tabs", Toast.LENGTH_SHORT).show();
                render();
                return;
            }
            shown.add(name);
        } else if (!checked) {
            shown.remove(name);
        }
        saveTabs(order, shown);
        restartNeeded();
    }

    private void moveTab(List<String> order, int index, int delta) {
        List<String> moved = new ArrayList<>(order);
        String name = moved.remove(index);
        moved.add(index + delta, name);
        saveTabs(moved, HomeTabs.shownTabs());
        restartNeeded();
    }

    /** Shown tabs follow the order of the full list. */
    private void saveTabs(List<String> order, List<String> shown) {
        List<String> ordered = new ArrayList<>();
        for (String name : order) if (shown.contains(name)) ordered.add(name);
        HomeTabs.save(order, ordered);
    }

    private void renderBoardColors() {
        int dark = BoardColors.dark(), light = BoardColors.light();
        boolean appTheme = BoardColors.appTheme();

        if (appTheme) {
            list.addView(caption("Using the board from More → Theme → Board. Pick a colour below to "
                + "use these colours instead."));
        } else {
            LinearLayout preview = card();
            preview.setPadding(dp(12), dp(12), dp(12), dp(12));
            preview.addView(boardPreview(dark, light), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(84)));
            list.addView(preview, cardParams(16));
        }

        // The app's own Theme → Board choice, so both can be used without turning the feature off.
        list.addView(header("chess.com theme"));
        LinearLayout appThemeCard = card();
        appThemeCard.addView(optionRow(
            "Use the app's board theme",
            "The board chosen in More → Theme → Board.",
            appTheme, checked -> {
                BoardColors.setAppTheme(checked);
                render();
            }));
        list.addView(appThemeCard, cardParams());

        list.addView(header("chess.com colors"));
        List<View> presets = new ArrayList<>();
        for (String[] preset : BoardColors.PRESETS) {
            int presetDark = Color.parseColor(preset[1]), presetLight = Color.parseColor(preset[2]);
            boolean selected = !appTheme && presetDark == dark && presetLight == light;
            presets.add(choice(miniBoard(presetDark, presetLight, selected), 56, preset[0], selected, () -> {
                BoardColors.setAppTheme(false);
                BoardColors.set(presetDark, presetLight);
                render();
            }));
        }
        list.addView(grid(4, presets), cardParams());

        list.addView(header("Your own"));
        LinearLayout custom = card();
        list.addView(custom, cardParams());
        custom.addView(colorRow("Light squares", light, color -> {
            BoardColors.setAppTheme(false);
            BoardColors.set(BoardColors.dark(), color);
        }));
        custom.addView(divider(56));
        custom.addView(colorRow("Dark squares", dark, color -> {
            BoardColors.setAppTheme(false);
            BoardColors.set(color, BoardColors.light());
        }));
        list.addView(caption("Every board uses these colours while Board colors is on, unless \"Use the "
            + "app's board theme\" above is switched on. Boards already open change when they next "
            + "redraw."));
    }

    private void renderArcade() {
        LinearLayout preview = card();
        preview.setPadding(dp(12), dp(12), dp(12), dp(12));
        preview.addView(new ArcadePreview(this), new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(156)));
        list.addView(preview, cardParams(16));
        list.addView(header("Where it applies"));
        list.addView(noteCard("chess.com's classic board: live games and the Puzzle Rush, Puzzle "
            + "Battle, Learning and Review puzzle modes. Bot games, the Daily Puzzle, Solve Puzzles "
            + "and Lichess Puzzles use the newer board, where these effects do not run yet."),
            cardParams());
        list.addView(header("What it does"));
        list.addView(caption("A light trail follows each move, the square lights up where the piece "
            + "lands and captures burst. In games, pieces also flash as you pick them up and drop "
            + "them, a king in check flashes and move hints are animated."));
        list.addView(caption("The effects are chess.com's own Arcade images from its website, "
            + "downloaded once and kept in the app."));
    }

    private void renderAccent() {
        int chosen = Accent.color();
        LinearLayout preview = card();
        preview.setPadding(dp(16), dp(16), dp(16), dp(16));
        preview.addView(accentPreview(chosen));
        list.addView(preview, cardParams(16));

        list.addView(header("Colors"));
        List<View> presets = new ArrayList<>();
        for (String[] preset : Accent.PRESETS) {
            int color = Color.parseColor(preset[1]);
            boolean selected = (color | 0xFF000000) == (chosen | 0xFF000000);
            presets.add(choice(dot(color, selected), 44, preset[0], selected, () -> setAccent(color)));
        }
        list.addView(grid(5, presets), cardParams());

        list.addView(header("Your own"));
        LinearLayout custom = card();
        list.addView(custom, cardParams());
        custom.addView(colorRow("Accent color", chosen, this::setAccent));

        String note = "chess.com's green becomes this colour, with its lighter and darker shades: "
            + "buttons, highlights, icons and text. It shows everywhere after a restart.";
        if (!Features.isEnabled(Features.ACCENT)) note = "Accent color is switched off on the main page. " + note;
        list.addView(caption(note));
    }

    private void setAccent(int color) {
        Accent.setColor(color);
        restartNeeded();
    }

    private void renderStockfish() {
        list.addView(header(ChessI18n.t("Hiển thị phân tích (Chỉ sau ván đấu)", "Show (Post-Game Only)")));
        LinearLayout show = card();
        list.addView(show, cardParams());
        show.addView(switchRow(
            ChessI18n.t("Mũi tên nước đi tối ưu", "Best-move arrows"),
            ChessI18n.t("Mũi tên xanh dương hiển thị các biến tốt nhất của Stockfish.", "Blue arrows for Stockfish's best lines."),
            Analysis.arrows(), Analysis::setArrows));
        show.addView(divider(16));
        show.addView(switchRow(
            ChessI18n.t("Thanh đánh giá (Eval bar)", "Eval bar"),
            ChessI18n.t("Hiển thị ưu thế ở cạnh trái bàn cờ khi Chess.com không có sẵn.", "Who's better, and by how much, on the board's left edge."),
            Analysis.bar(), Analysis::setBar));
        show.addView(divider(16));
        show.addView(switchRow(
            ChessI18n.t("Mũi tên đe dọa đối thủ (Đỏ)", "Opponent threat arrow (Red)"),
            ChessI18n.t("Hiển thị mối đe dọa nguy hiểm nhất của đối phương bằng mũi tên đỏ.", "Highlight the opponent's strongest threat with a red arrow."),
            Analysis.threatArrow(), Analysis::setThreatArrow));
        show.addView(divider(16));
        show.addView(switchRow(
            ChessI18n.t("Ẩn mũi tên lượt đối thủ", "Hide opponent-turn arrows"),
            ChessI18n.t("Chỉ hiện mũi tên ở lượt của bên dưới bàn cờ.", "Only show arrows when it is the bottom side's turn."),
            Analysis.hideOpponentArrows(), Analysis::setHideOpponentArrows));
        show.addView(divider(16));
        show.addView(switchRow(
            ChessI18n.t("Biểu ngữ chiếu bí bắt buộc (Mate)", "Forced mate banner"),
            ChessI18n.t("Hiển thị biểu ngữ M1, M2, M3... khi phát hiện chuỗi chiếu hết.", "Show a Mate-in-N banner when forced checkmate is detected."),
            Analysis.mateAnnouncement(), Analysis::setMateAnnouncement));

        list.addView(header(ChessI18n.t("Số biến (MultiPV)", "Lines (MultiPV)")));
        list.addView(segments(new String[]{"1", "2", "3"}, Analysis.lines() - 1, index -> Analysis.setLines(index + 1)),
            cardParams());

        list.addView(header(ChessI18n.t("Độ sâu tìm kiếm", "Search Depth")));
        String[] depths = new String[Analysis.DEPTHS.length];
        for (int i = 0; i < depths.length; i++) depths[i] = Analysis.DEPTH_NAMES[i] + " (" + Analysis.DEPTHS[i] + ")";
        list.addView(segments(depths, Analysis.depthIndex(), Analysis::setDepthIndex), cardParams());

        if (Features.stockfishPatched()) {
            list.addView(header(ChessI18n.t("Giới hạn sức mạnh Elo (UCI_Elo)", "Engine Elo Cap (UCI_Elo)")));
            int currentElo = Analysis.elo();
            int eloIdx = Analysis.SF_ELO_PRESETS.length - 1;
            String[] eloLabels = new String[Analysis.SF_ELO_PRESETS.length];
            for (int i = 0; i < Analysis.SF_ELO_PRESETS.length; i++) {
                int preset = Analysis.SF_ELO_PRESETS[i];
                eloLabels[i] = preset >= Analysis.SF_ELO_MAX ? "Max" : String.valueOf(preset);
                if (currentElo == preset) eloIdx = i;
            }
            list.addView(segments(eloLabels, eloIdx, index -> Analysis.setElo(Analysis.SF_ELO_PRESETS[index])), cardParams());
        }

        if (Features.cloudEvalPatched()) {
            list.addView(header(ChessI18n.t("Nguồn Cloud Eval & Syzygy", "Cloud Eval & Syzygy Provider")));
            list.addView(segments(ApiEngine.PROVIDER_NAMES, ApiEngine.getProviderIndex(), idx -> {
                ApiEngine.setProviderIndex(idx);
                Features.setEnabled(Features.CLOUD_EVAL, true);
            }), cardParams());
            LinearLayout cloudCard = card();
            list.addView(cloudCard, cardParams(8));
            cloudCard.addView(actionRow(
                ChessI18n.t("Đo tốc độ máy chủ Cloud Eval (Ping Race)", "Test Cloud Eval Speed (Ping Race)"),
                ApiEngine.getActiveProviderDescription(),
                () -> {
                    Utils.toast(ChessI18n.t("Đang đo tốc độ máy chủ đám mây...", "Pinging Cloud Eval servers..."));
                    ApiEngine.runPingRaceAsync(summary -> runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        Utils.toast(summary);
                        render();
                    }));
                }
            ));
        }

        list.addView(caption(ChessI18n.t(
            "Bảo đảm Fair-Play tuyệt đối: Stockfish 19 và Cloud Eval CHỈ chạy ở ván đã kết thúc, Kho lưu trữ, "
                + "Bàn phân tích độc lập, Trình khám phá ván đấu và Game Review. Tuyệt đối KHÔNG bao giờ kích hoạt "
                + "trong ván trực tiếp, ván ngày, bài tập hay đấu Bot.",
            "Strict Fair-Play Guarantee: Stockfish 19 and Cloud Eval ONLY run on finished/archived games, "
                + "Standalone Analysis, Game Explorer, and Game Review. Never active during live, daily, puzzle, or bot matches.")));
    }

    private void renderGameReview() {
        lichessMethodChoice();
        // Local Stockfish needs the engine, which comes with the Stockfish analysis patch.
        boolean stockfish = Features.stockfishPatched();
        if (stockfish) {
            reviewDepthChoice();
            list.addView(header("Local Stockfish engines"));
            list.addView(segments(new String[]{"Auto", "1", "2", "3", "4"}, GameReview.reviewEnginesSetting(),
                GameReview::setReviewEngines), cardParams());
            list.addView(caption("Stockfish 19 engines working on a review at once. More finish sooner but use "
                + "more memory and battery; Auto runs " + GameReview.reviewEngines(this) + " on this phone. "
                + "chess.com's own Game Review settings (Chess Engine, Analysis Depth) only change Review on "
                + "chess.com; its Torch Human engine only runs on chess.com's servers."));
        }

        if (Features.greatMovesPatched()) {
            list.addView(header(ChessI18n.t("Phân loại nước đi nâng cao", "Advanced Move Classification")));
            LinearLayout greatCard = card();
            list.addView(greatCard, cardParams());
            greatCard.addView(switchRow(
                ChessI18n.t("Chấm nước Tuyệt vời (!) & Thiên tài (!!)", "Mark Great (!) & Brilliant (!!) moves"),
                ChessI18n.t("Chạy MultiPV-2 khi phân tích bằng Stockfish cục bộ hoặc PC để phát hiện nước thí quân thiên tài.",
                    "Uses MultiPV-2 in Local Stockfish and PC bridge reviews to identify Great and Brilliant sacrifices."),
                GameReview.rawGreatMoves(),
                GameReview::setGreatMoves
            ));
        }

        GameReview.Brilliants brilliants = GameReview.savedBrilliants();
        if (!brilliants.moves.isEmpty()) {
            list.addView(header(ChessI18n.t(
                "Nước Thiên tài (!!) đã lưu (" + brilliants.moves.size() + ")",
                "Saved Brilliant (!!) Moves (" + brilliants.moves.size() + ")"
            )));
            LinearLayout brilCard = card();
            list.addView(brilCard, cardParams());
            int shown = Math.min(brilliants.moves.size(), 12);
            for (int i = 0; i < shown; i++) {
                GameReview.Brilliants.Move m = brilliants.moves.get(i);
                if (i > 0) brilCard.addView(divider(16));
                brilCard.addView(actionRow(
                    "!!  " + m.label,
                    m.game != null ? m.game : ChessI18n.t("Ván cờ đã phân tích", "Analyzed game"),
                    () -> {
                        if (m.url != null && LichessSecurity.isSafeExternalBrowserUrl(m.url)) {
                            try {
                                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(m.url)));
                            } catch (Throwable ignored) {}
                        }
                    }
                ));
            }
        }

        list.addView(header("Saved reviews"));
        int saved = GameReview.savedReviews();
        if (saved > 0) {
            LinearLayout reviews = card();
            list.addView(reviews, cardParams());
            reviews.addView(actionRow("Delete saved reviews", saved == 1 ? "1 game" : saved + " games", () -> {
                GameReview.deleteSavedReviews();
                render();
            }));
        }
        list.addView(caption(stockfish
            ? "A game you review with Local Stockfish or Lichess's servers is saved on this phone and opens "
                + "straight away the next time. Choosing a deeper depth than it was saved with analyses it again."
            : "A game you review with Lichess's servers is saved on this phone and opens straight away the next time."));
    }

    private void lichessMethodChoice() {
        list.addView(header("Analyze with Lichess"));
        boolean board = GameReview.LICHESS_BOARD.equals(GameReview.lichessMethod());
        list.addView(segments(new String[]{"Lichess's servers", "Analysis board"}, board ? 1 : 0,
            index -> GameReview.setLichessMethod(index == 1 ? GameReview.LICHESS_BOARD : GameReview.LICHESS_SERVERS)),
            cardParams());
        list.addView(caption(board
            ? "Your game is imported to Lichess (no account needed) and opens on Lichess's own analysis "
                + "board inside the app, where Lichess's engine looks at it in your phone's browser."
            : "Lichess's servers analyse your game for your Lichess account and the review shows in "
                + "chess.com's own screen. You log in to Lichess once. Lichess allows 40 analyses a day."));
    }

    /** How hard Local Stockfish looks: each depth is a budget Lichess's own servers use. */
    private void reviewDepthChoice() {
        list.addView(header("Local Stockfish depth"));
        int depth = GameReview.reviewDepthIndex();
        list.addView(segments(GameReview.REVIEW_DEPTH_NAMES, depth, GameReview::setReviewDepthIndex), cardParams());
        String[] meaning = {
            "The quickest: 100,000 positions a move.",
            "300,000 positions a move, as Lichess's own automatic analysis.",
            "1,000,000 positions a move, what Lichess spends when you ask it to analyse, so the numbers "
                + "match Analyze with Lichess. About three times as long as Standard.",
            "5,000,000 positions a move, the most. About five times as long as Deep.",
        };
        list.addView(caption(meaning[depth] + " Local Stockfish works offline on this phone. It judges moves "
            + "the Lichess way and marks the rest Best, Excellent or Good, as chess.com does."));
    }

    private void renderPuzzles() {
        list.addView(header("Your rating"));
        LinearLayout rating = card();
        list.addView(rating, cardParams());
        TextView value = text(LichessPuzzles.ratingText(), 34, TEXT);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        value.setPadding(dp(16), dp(14), dp(16), 0);
        rating.addView(value);
        TextView record = text(LichessPuzzles.solvedCount() + " solved, " + LichessPuzzles.failedCount() + " failed",
            13, TEXT_SECONDARY);
        record.setPadding(dp(16), dp(2), dp(16), dp(12));
        rating.addView(record);
        rating.addView(divider(16));
        rating.addView(actionRow("Reset rating", "Start over from 1500 and let it settle again, as on a new Lichess account.",
            () -> {
                LichessPuzzles.resetRating();
                render();
            }));

        list.addView(header("Puzzles"));
        int target = LichessPuzzles.targetRating();
        list.addView(segments(new String[]{"Match my rating", "Choose a rating"}, target > 0 ? 1 : 0,
            index -> LichessPuzzles.setTargetRating(index == 1 ? Math.max(target, LichessPuzzles.rating()) : 0)),
            cardParams());
        if (target > 0) list.addView(ratingSlider(target), cardParams(8));

        list.addView(header("Offline puzzles"));
        list.addView(offlinePuzzles(), cardParams());
        list.addView(caption("Puzzles come from Lichess's open puzzle database and are solved offline in "
            + "chess.com's own puzzle screen. Your rating is worked out on this phone the way Lichess "
            + "rates puzzles (Glicko-2); a ? means it is still settling. Nothing is sent to chess.com."));
    }

    /** What is on the phone, a download's progress, or the packs to download. */
    private LinearLayout offlinePuzzles() {
        LinearLayout offline = card();
        Integer progress = LichessPuzzles.downloadProgress();
        boolean deleting = LichessPuzzles.deleting();
        if (deleting) progress = -1;
        // Counted in the background: the page shows again once they are.
        int[] counts = progress == null ? LichessPuzzles.counts(this::render) : null;
        String status = deleting ? "Deleting…"
            : progress != null ? "Downloading…" + (progress >= 0 ? " " + progress + "%" : "")
            : counts == null ? "Counting the puzzles on this phone…"
            : counts[0] == 0 ? "None on this phone yet"
            : String.format(Locale.ROOT, "%,d puzzles on this phone, %,d solved", counts[0], counts[1]);
        TextView statusText = text(status, 15, TEXT);
        statusText.setPadding(dp(16), dp(14), dp(16), dp(14));
        offline.addView(statusText);
        if (progress != null) {
            ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setIndeterminate(progress < 0);
            bar.setMax(100);
            bar.setProgress(Math.max(0, progress));
            bar.setProgressTintList(ColorStateList.valueOf(accent | 0xFF000000));
            bar.setIndeterminateTintList(ColorStateList.valueOf(accent | 0xFF000000));
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            barParams.setMargins(dp(16), 0, dp(16), dp(14));
            offline.addView(bar, barParams);
            list.postDelayed(this::render, 500);
        } else {
            String[] names = LichessPuzzles.packNames();
            String[] sizes = LichessPuzzles.packSizes();
            for (int i = 0; i < names.length; i++) {
                int pack = i;
                offline.addView(divider(16));
                offline.addView(actionRow("Download " + names[i] + " puzzles", sizes[i], () -> {
                    LichessPuzzles.download(pack);
                    render();
                }));
            }
            if (counts != null && counts[0] > 0) {
                offline.addView(divider(16));
                offline.addView(actionRow("Delete puzzles", "Frees the space; your rating stays.", () -> {
                    LichessPuzzles.deletePuzzles(this::render);
                    render();
                }));
            }
        }
        return offline;
    }

    /** The welcome screens' steps, for the features this app was patched with. */
    private List<String> welcomeSteps() {
        List<String> steps = new ArrayList<>();
        steps.add(WELCOME_THANKS);
        if (Features.gameReviewPatched()) steps.add(WELCOME_REVIEWS);
        if (Features.lichessPuzzlesPatched()) steps.add(WELCOME_PUZZLES);
        return steps;
    }

    private void renderWelcome() {
        List<String> steps = welcomeSteps();
        welcomeStep = Math.max(0, Math.min(welcomeStep, steps.size() - 1));
        String step = steps.get(welcomeStep);
        if (steps.size() > 1) list.addView(stepDots(steps.size(), welcomeStep));
        if (WELCOME_THANKS.equals(step)) {
            try {
                ImageView appIcon = new ImageView(this);
                appIcon.setImageDrawable(getPackageManager().getApplicationIcon(getApplicationInfo()));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(72), dp(72));
                params.setMargins(dp(28), dp(24), 0, 0);
                list.addView(appIcon, params);
            } catch (Throwable ignored) {
                // No icon to show.
            }
            list.addView(headline("Thanks for patching!"));
            list.addView(lead("Chess X0R is ready. Everything it adds is in More → Chess X0R, "
                + "where each part can be turned on or off and set up."));
            if (steps.size() > 1) list.addView(lead("First, a couple of quick choices."));
        } else if (WELCOME_REVIEWS.equals(step)) {
            // What these screens show is what is used, so the Lichess method is set from the start.
            if (GameReview.lichessMethod() == null) GameReview.setLichessMethod(GameReview.LICHESS_SERVERS);
            list.addView(headline("Game reviews"));
            if (Features.stockfishPatched()) {
                list.addView(lead("Game Review asks who reviews each game: chess.com, Local Stockfish on this "
                    + "phone (offline) or Lichess (online). Local Stockfish and Lichess judge moves the Lichess way."));
                reviewDepthChoice();
            } else {
                list.addView(lead("Game Review asks who reviews each game: chess.com or Lichess (online). Lichess's "
                    + "reviews show in chess.com's own screen."));
            }
            lichessMethodChoice();
            list.addView(caption("You can change these any time in More → Chess X0R → Game Review."));
        } else {
            list.addView(headline("Lichess puzzles"));
            list.addView(lead("Puzzles from Lichess are solved offline in chess.com's own puzzle screen, with "
                + "a rating worked out on this phone. Download some now? You can also skip this."));
            list.addView(header("Offline puzzles"));
            list.addView(offlinePuzzles(), cardParams());
            list.addView(caption("You can download more or delete them any time in More → Chess X0R → Lichess Puzzles."));
        }
        boolean last = welcomeStep == steps.size() - 1;
        welcomeButton.setText(last ? "Done" : "Next");
        welcomeButton.setOnClickListener(view -> {
            if (last) {
                finish();
            } else {
                welcomeStep++;
                render();
            }
        });
    }

    /** Where the welcome screens are: a dot for each, the current one in the accent colour. */
    private View stepDots(int count, int current) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, dp(8), 0, 0);
        for (int i = 0; i < count; i++) {
            View dot = new View(this);
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(i == current ? accent | 0xFF000000 : lineColor);
            dot.setBackground(shape);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(8), dp(8));
            params.setMargins(dp(4), 0, dp(4), 0);
            row.addView(dot, params);
        }
        return row;
    }

    private TextView headline(String value) {
        TextView headline = text(value, 28, TEXT);
        headline.setTypeface(Typeface.DEFAULT_BOLD);
        headline.setPadding(dp(28), dp(20), dp(28), dp(6));
        return headline;
    }

    private TextView lead(String value) {
        TextView lead = text(value, 16, TEXT_SECONDARY);
        lead.setPadding(dp(28), dp(8), dp(28), dp(4));
        lead.setLineSpacing(dp(2), 1f);
        return lead;
    }

    /** A rating picker for the puzzles, 400 to 3000 in steps of 25. */
    private View ratingSlider(int rating) {
        LinearLayout row = card();
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView label = text("Puzzles near " + rating, 15, TEXT);
        row.addView(label);
        SeekBar slider = new SeekBar(this);
        slider.setMax((3000 - 400) / 25);
        slider.setProgress((Math.max(400, Math.min(3000, rating)) - 400) / 25);
        slider.setProgressTintList(ColorStateList.valueOf(accent | 0xFF000000));
        slider.setThumbTintList(ColorStateList.valueOf(accent | 0xFF000000));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                label.setText("Puzzles near " + (400 + value * 25));
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                LichessPuzzles.setTargetRating(400 + bar.getProgress() * 25);
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        row.addView(slider, params);
        return row;
    }

    private View actionRow(String title, String summary, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setMinimumHeight(dp(56));
        row.setBackground(ripple());
        TextView titleText = text(title, 16, accent);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(titleText);
        if (summary != null) {
            TextView detail = text(summary, 13, TEXT_SECONDARY);
            detail.setPadding(0, dp(2), 0, 0);
            texts.addView(detail);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setOnClickListener(view -> action.run());
        return row;
    }

    /** Two ranks of a board in the given colours. */
    private View boardPreview(int dark, int light) {
        return new View(this) {
            private final Paint paint = new Paint();
            private final Path clip = new Path();
            private final RectF bounds = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                float size = Math.min(getWidth() / 8f, getHeight() / 2f);
                float left = (getWidth() - size * 8) / 2;
                bounds.set(left, 0, left + size * 8, size * 2);
                clip.reset();
                clip.addRoundRect(bounds, dp(6), dp(6), Path.Direction.CW);
                canvas.save();
                canvas.clipPath(clip);
                for (int row = 0; row < 2; row++) {
                    for (int column = 0; column < 8; column++) {
                        paint.setColor((row + column) % 2 == 0 ? light : dark);
                        canvas.drawRect(left + column * size, row * size, left + (column + 1) * size,
                            (row + 1) * size, paint);
                    }
                }
                canvas.restore();
            }
        };
    }

    /** A 3×3 corner of a board, ringed in the accent colour when chosen. */
    private View miniBoard(int dark, int light, boolean selected) {
        return new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path clip = new Path();
            private final RectF bounds = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                float side = Math.min(getWidth(), getHeight());
                float ring = dp(3);
                float left = (getWidth() - side) / 2 + ring * 1.5f, top = (getHeight() - side) / 2 + ring * 1.5f;
                float inner = side - ring * 3, square = inner / 3;
                bounds.set(left, top, left + inner, top + inner);
                clip.reset();
                clip.addRoundRect(bounds, dp(6), dp(6), Path.Direction.CW);
                canvas.save();
                canvas.clipPath(clip);
                paint.setStyle(Paint.Style.FILL);
                for (int row = 0; row < 3; row++) {
                    for (int column = 0; column < 3; column++) {
                        paint.setColor((row + column) % 2 == 0 ? light : dark);
                        canvas.drawRect(left + column * square, top + row * square,
                            left + (column + 1) * square, top + (row + 1) * square, paint);
                    }
                }
                canvas.restore();
                if (selected) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(ring);
                    paint.setColor(accent);
                    bounds.inset(-ring, -ring);
                    canvas.drawRoundRect(bounds, dp(8), dp(8), paint);
                }
            }
        };
    }

    /** A round swatch, with a ring and a check when chosen. */
    private View dot(int color, boolean selected) {
        return new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path check = new Path();

            @Override
            protected void onDraw(Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float radius = Math.min(getWidth(), getHeight()) / 2f - dp(3);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(color | 0xFF000000);
                canvas.drawCircle(cx, cy, selected ? radius - dp(4) : radius, paint);
                if (!selected) return;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2.5f));
                paint.setColor(TEXT);
                canvas.drawCircle(cx, cy, radius, paint);
                float s = radius * 0.32f;
                check.reset();
                check.moveTo(cx - s, cy);
                check.lineTo(cx - s * 0.25f, cy + s * 0.75f);
                check.lineTo(cx + s * 1.1f, cy - s * 0.7f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(contrast(color));
                canvas.drawPath(check, paint);
            }
        };
    }

    /** What the accent looks like: a chess.com button, a switch, a link and the shades. */
    private View accentPreview(int color) {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int[] ladder = Accent.ladder(color);

        TextView button = text("Play", 17, contrast(color));
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setGravity(Gravity.CENTER);
        GradientDrawable edge = new GradientDrawable();
        edge.setColor(ladder[7]);
        edge.setCornerRadius(dp(10));
        GradientDrawable face = new GradientDrawable();
        face.setColor(color | 0xFF000000);
        face.setCornerRadius(dp(10));
        LayerDrawable shape = new LayerDrawable(new Drawable[] {edge, face});
        shape.setLayerInset(1, 0, 0, 0, dp(4));
        button.setBackground(shape);
        button.setPadding(dp(28), dp(10), dp(28), dp(14));
        row.addView(button);

        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setGravity(Gravity.END);
        Switch sample = new Switch(this);
        tint(sample, color);
        sample.setChecked(true);
        sample.setClickable(false);
        sample.setFocusable(false);
        side.addView(sample, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView link = text("Best move", 15, color | 0xFF000000);
        link.setTypeface(Typeface.DEFAULT_BOLD);
        link.setPadding(0, dp(6), 0, 0);
        side.addView(link, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(side, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        column.addView(row);

        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable rounded = new GradientDrawable();
        rounded.setCornerRadius(dp(8));
        rounded.setColor(Color.TRANSPARENT);
        strip.setBackground(rounded);
        strip.setClipToOutline(true);
        for (int shade : ladder) {
            View swatch = new View(this);
            swatch.setBackgroundColor(shade);
            strip.addView(swatch, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        LinearLayout.LayoutParams stripParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(20));
        stripParams.topMargin = dp(16);
        column.addView(strip, stripParams);
        return column;
    }

    /** Black or white, whichever reads better on the colour. */
    private static int contrast(int color) {
        double luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255;
        return luminance > 0.62 ? 0xFF262421 : TEXT;
    }

    private interface OnChecked {
        void onChecked(boolean checked);
    }

    private interface OnIndex {
        void onIndex(int index);
    }

    /** One of a few choices, as a row of pills. */
    private View segments(String[] names, int selected, OnIndex onIndex) {
        LinearLayout row = card();
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(6), dp(6), dp(6), dp(6));
        for (int i = 0; i < names.length; i++) {
            int index = i;
            boolean chosen = i == selected;
            TextView pill = text(names[i], 14, chosen ? contrast(accent) : TEXT);
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(dp(8), dp(10), dp(8), dp(10));
            if (chosen) {
                GradientDrawable shape = new GradientDrawable();
                shape.setColor(accent | 0xFF000000);
                shape.setCornerRadius(dp(10));
                pill.setBackground(shape);
            } else {
                pill.setBackground(ripple());
            }
            pill.setOnClickListener(view -> {
                onIndex.onIndex(index);
                render();
            });
            row.addView(pill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return row;
    }

    private View featureRow(Features.Feature feature) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.HORIZONTAL);
        main.setGravity(Gravity.CENTER_VERTICAL);
        main.setPadding(dp(16), dp(12), dp(8), dp(12));
        main.setMinimumHeight(dp(64));
        main.setBackground(ripple());
        View icon = icon(feature.icon, accent);
        if (icon != null) main.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textParams.setMarginStart(icon != null ? dp(16) : 0);
        main.addView(texts(feature.title(), feature.summary()), textParams);
        if (feature.page != null) {
            View chevron = icon("glyph_arrow_chevron_right", TEXT_SECONDARY);
            if (chevron == null) chevron = text("›", 22, TEXT_SECONDARY);
            LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(dp(20), dp(20));
            chevronParams.setMarginStart(dp(8));
            main.addView(chevron, chevronParams);
        }
        row.addView(main, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch[] toggleHolder = new Switch[1];
        Switch toggle = toggle(Features.isRawEnabled(feature.id), checked -> {
            if (Features.BIOMETRIC_LOCK.equals(feature.id) && !checked) {
                BiometricAppLock.confirmSensitiveChange(
                    this,
                    () -> {
                        Features.setEnabled(feature.id, false);
                        BiometricAppLock.applyRecentsShield(this);
                    },
                    () -> {
                        if (toggleHolder[0] != null) toggleHolder[0].setChecked(true);
                    }
                );
                return;
            }
            Features.setEnabled(feature.id, checked);
            if (Features.BLINDFOLD.equals(feature.id)) Blindfold.setEnabled(checked);
            else if (Features.COORDINATES.equals(feature.id)) Coordinates.setEnabled(checked);
            else if (Features.KEEP_SCREEN_ON.equals(feature.id)) KeepScreenOn.setEnabled(checked);
            else if (Features.NIGHT_DIMMER.equals(feature.id)) NightDimmer.apply(this);
            else if (Features.HIGH_REFRESH_RATE.equals(feature.id)) HighRefreshRate.apply(this);
            else if (Features.DISPLAY_CONTROLS.equals(feature.id)) DisplayControls.apply(this);
            else if (Features.BIOMETRIC_LOCK.equals(feature.id)) BiometricAppLock.applyRecentsShield(this);
            else if (Features.ZEN_MODE.equals(feature.id)) ZenMode.applyToActivity(this);
            else if (Features.CACHE_MANAGER.equals(feature.id)) render();
            if (NEED_RESTART.contains(feature.id)) restartNeeded();
        });
        toggleHolder[0] = toggle;
        if (feature.page != null) {
            View separator = new View(this);
            separator.setBackgroundColor(lineColor);
            row.addView(separator, new LinearLayout.LayoutParams(Math.max(1, dp(1)), dp(36)));
            main.setOnClickListener(view -> open(feature.page));
        } else {
            main.setOnClickListener(view -> toggle.toggle());
        }
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchParams.setMarginStart(dp(12));
        switchParams.setMarginEnd(dp(12));
        row.addView(toggle, switchParams);
        return row;
    }

    private LinearLayout texts(String title, String summary) {
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(title, 16, TEXT));
        if (summary != null) {
            TextView detail = text(summary, 13, TEXT_SECONDARY);
            detail.setPadding(0, dp(2), 0, 0);
            texts.addView(detail);
        }
        return texts;
    }

    private View switchRow(String title, String summary, boolean checked, OnChecked onChecked) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(12), dp(12));
        row.setMinimumHeight(dp(56));
        row.setBackground(ripple());
        row.addView(texts(title, summary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = toggle(checked, onChecked);
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchParams.setMarginStart(dp(12));
        row.addView(toggle, switchParams);
        row.setOnClickListener(view -> toggle.toggle());
        return row;
    }

    private View reorderRow(String title, boolean checked, OnChecked onChecked, Runnable up, Runnable down) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(4), dp(8), dp(4));
        row.setMinimumHeight(dp(52));

        TextView label = text(title, 16, checked ? TEXT : TEXT_SECONDARY);
        Switch toggle = toggle(checked, isChecked -> {
            label.setTextColor(isChecked ? TEXT : TEXT_SECONDARY);
            onChecked.onChecked(isChecked);
        });
        row.addView(toggle);

        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.setMarginStart(dp(12));
        row.addView(label, labelParams);
        label.setOnClickListener(view -> toggle.toggle());

        row.addView(arrow(true, up));
        row.addView(arrow(false, down));
        return row;
    }

    /** A colour with its hex value; tapping it opens the colour picker. */
    private View colorRow(String title, int color, ColorPicker.Listener onColor) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(8), dp(16), dp(8));
        row.setMinimumHeight(dp(56));
        row.setBackground(ripple());
        GradientDrawable swatch = new GradientDrawable();
        swatch.setColor(color | 0xFF000000);
        swatch.setCornerRadius(dp(6));
        swatch.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
        View box = new View(this);
        box.setBackground(swatch);
        row.addView(box, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView label = text(title, 16, TEXT);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.setMarginStart(dp(16));
        row.addView(label, labelParams);
        row.addView(text(String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF), 15, TEXT_SECONDARY));
        row.setOnClickListener(view -> ColorPicker.show(this, title, color, picked -> {
            onColor.onColor(picked);
            render();
        }));
        return row;
    }

    /** A tappable swatch with its name below. */
    private View choice(View swatch, int sizeDp, String name, boolean selected, Runnable onClick) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);
        cell.setPadding(dp(4), dp(10), dp(4), dp(8));
        cell.setBackground(ripple());
        cell.addView(swatch, new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        TextView label = text(name, 12, selected ? accent : TEXT_SECONDARY);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        label.setPadding(0, dp(4), 0, 0);
        cell.addView(label, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        cell.setOnClickListener(view -> onClick.run());
        return cell;
    }

    /** Cells in rows of {@code columns}, on a card. */
    private LinearLayout grid(int columns, List<View> cells) {
        LinearLayout grid = card();
        grid.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout row = null;
        for (int i = 0; i < cells.size(); i++) {
            if (i % columns == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                grid.addView(row);
            }
            row.addView(cells.get(i), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        // Keep the last row's cells the same width as the others.
        for (int i = cells.size() % columns; i > 0 && i < columns; i++) {
            row.addView(new View(this), new LinearLayout.LayoutParams(0, 0, 1f));
        }
        return grid;
    }

    private Switch toggle(boolean checked, OnChecked onChecked) {
        Switch toggle = new Switch(this);
        tint(toggle, accent);
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener((button, isChecked) -> onChecked.onChecked(isChecked));
        return toggle;
    }

    private static void tint(Switch toggle, int color) {
        int[][] states = {new int[] {android.R.attr.state_checked}, new int[] {}};
        toggle.setThumbTintList(new ColorStateList(states, new int[] {color | 0xFF000000, 0xFFD0CFCD}));
        toggle.setTrackTintList(new ColorStateList(states, new int[] {(color & 0xFFFFFF) | 0x80000000, 0x55FFFFFF}));
    }

    private View arrow(boolean up, Runnable action) {
        int color = action == null ? 0x33FFFFFF : TEXT;
        View arrow = icon(up ? "glyph_arrow_chevron_top" : "glyph_arrow_chevron_bottom", color);
        if (arrow != null) {
            ((ImageView) arrow).setScaleType(ImageView.ScaleType.CENTER);
        } else {
            TextView text = text(up ? "▲" : "▼", 16, color);
            text.setGravity(Gravity.CENTER);
            arrow = text;
        }
        arrow.setContentDescription(up ? "Move up" : "Move down");
        arrow.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        if (action != null) {
            arrow.setBackground(ripple());
            arrow.setOnClickListener(view -> action.run());
        }
        return arrow;
    }

    private View restartBar() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(12), dp(10));
        row.addView(text("Restart the app to apply your changes", 14, TEXT),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        restartButton = text("Restart", 15, TEXT);
        restartButton.setTypeface(Typeface.DEFAULT_BOLD);
        restartButton.setPadding(dp(18), dp(8), dp(18), dp(8));
        restartButton.setOnClickListener(view -> restartApp());
        row.addView(restartButton);
        return row;
    }

    private LinearLayout toolbar(String titleText) {
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout content = new LinearLayout(this);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setMinimumHeight(dp(56));

        View back = backButton();
        back.setOnClickListener(view -> goBack());
        content.addView(back, new LinearLayout.LayoutParams(dp(page == null ? 48 : 56), dp(56)));

        TextView title = text(titleText, 20, TEXT);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        if (page == null) glow(title);
        content.addView(title);

        toolbar.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        return toolbar;
    }

    /** The main title glows in the accent colour using a crisp static shadow. */
    private void glow(TextView title) {
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        // Room around the text so the glow isn't cut off at the view's edges.
        title.setPadding(dp(12), dp(12), dp(24), dp(12));
        // Static accent shadow glow (0% idle CPU/GPU spin on 120Hz displays & clean Android 15 a11y idle state).
        title.setShadowLayer(dp(8), 0, 0, (0xCC << 24) | (Accent.current() & 0xFFFFFF));
    }

    private View backButton() {
        View icon = icon("glyph_arrow_chevron_left", TEXT);
        if (icon instanceof ImageView) {
            ((ImageView) icon).setScaleType(ImageView.ScaleType.CENTER);
            icon.setContentDescription("Back");
            icon.setBackground(ripple());
            return icon;
        }
        TextView text = text("‹", 28, TEXT);
        text.setGravity(Gravity.CENTER);
        text.setContentDescription("Back");
        return text;
    }

    /** One of the app's own glyphs, tinted; null if the app doesn't have it. */
    private ImageView icon(String name, int tint) {
        int id = Utils.resourceId(name, "drawable");
        if (id == 0) return null;
        try {
            Drawable drawable = getDrawable(id);
            if (drawable == null) return null;
            drawable = drawable.mutate();
            drawable.setTint(tint);
            ImageView image = new ImageView(this);
            image.setImageDrawable(drawable);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            return image;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** A card row with a switch, for a choice that is on or off. */
    private View optionRow(String title, String summary, boolean checked, OnChecked onChecked) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(12), dp(12));
        row.setMinimumHeight(dp(64));
        row.setBackground(ripple());

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(title, 16, TEXT));
        if (summary != null) {
            TextView detail = text(summary, 13, TEXT_SECONDARY);
            detail.setPadding(0, dp(2), 0, 0);
            texts.addView(detail);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = toggle(checked, onChecked);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(dp(12));
        row.addView(toggle, params);
        row.setOnClickListener(view -> toggle.toggle());
        return row;
    }

    /** A card that sets a note apart from the page's plain captions. */
    private View noteCard(String value) {
        LinearLayout card = card();
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(cardColor);
        shape.setCornerRadius(dp(14));
        shape.setStroke(dp(1), (accent & 0x00FFFFFF) | 0x55000000);
        card.setBackground(shape);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView body = text(value, 14, TEXT);
        body.setLineSpacing(dp(2), 1f);
        card.addView(body);
        return card;
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(cardColor);
        shape.setCornerRadius(dp(14));
        card.setBackground(shape);
        card.setClipToOutline(true);
        return card;
    }

    private LinearLayout.LayoutParams cardParams() {
        return cardParams(0);
    }

    private LinearLayout.LayoutParams cardParams(int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(12), dp(topDp), dp(12), 0);
        return params;
    }

    private Drawable ripple() {
        return new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, new ColorDrawable(Color.WHITE));
    }

    private TextView header(String value) {
        TextView header = text(value, 14, accent);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setPadding(dp(28), dp(22), dp(16), dp(8));
        return header;
    }

    private View divider(int startDp) {
        View divider = new View(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2));
        params.setMarginStart(dp(startDp));
        divider.setLayoutParams(params);
        divider.setBackgroundColor(lineColor);
        return divider;
    }

    private TextView caption(String value) {
        TextView caption = text(value, 13, TEXT_SECONDARY);
        caption.setPadding(dp(28), dp(14), dp(28), dp(4));
        return caption;
    }

    private TextView text(String value, float sp, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        return text;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
