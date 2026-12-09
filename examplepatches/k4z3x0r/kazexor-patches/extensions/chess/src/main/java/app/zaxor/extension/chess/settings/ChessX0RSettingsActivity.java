/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.settings;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGlobalStrings;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraSupportCenterDialog;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.chess.BuildConfig;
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
import app.zaxor.extension.chess.logs.LogsActivity;
import app.zaxor.extension.chess.misc.KeepScreenOn;
import app.zaxor.extension.chess.stockfish.Analysis;
import app.zaxor.extension.chess.stockfish.ApiEngine;
import app.zaxor.extension.chess.theme.Accent;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import app.zaxor.extension.chess.x0r.ChessWaveVStudio;
import app.zaxor.extension.chess.x0r.DisplayControls;
import app.zaxor.extension.chess.x0r.HighRefreshRate;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.ZenMode;

/**
 * Chess X0R Studio v2 ("Royal Atelier") Settings & Dashboard Activity.
 * Responsive centered rail on wide/landscape displays, live Theme/Light/AMOLED/Material You support,
 * preserved scroll position, zero cold-launch double-render, 48dp accessibility targets, and strict App Lock safety.
 */
public final class ChessX0RSettingsActivity extends Activity {
    public static final String EXTRA_PAGE = "morphe_page";

    private static final String TITLE = "Chess X0R";
    private static final String FILTER_ALL = "all";
    private static final String FILTER_FAVORITES = "favorites";
    private static final String FILTER_NEW = "new";
    private static final String FILTER_RECENT = "recent";

    private static final List<String> NEED_RESTART = Arrays.asList(
        Features.AMOLED, Features.CURATED_PALETTES, Features.ACCENT, Features.NO_ADS,
        Features.CUSTOM_TABS, Features.CUSTOM_HOME, Features.TYPOGRAPHY, Features.LOCAL_CUSTOM_TITLE);

    private String searchQuery = "";
    private String activeFilter = FILTER_ALL;
    private LinearLayout mainFeaturesContainer;
    private LinearLayout chipBarContainer;
    private boolean firstRender = true;
    private boolean skipNextResumeRender;
    private int pendingRestoreScrollY;

    private static boolean restartPending;

    private StudioThemeEngine.Tokens tokens;
    private String page;
    private LinearLayout root, bar, list;
    private ScrollView scroll;
    private View toolbarDivider;
    private FrameLayout backWrap, themeWrap, infoWrap;
    private TextView toolbarTitle;
    private ImageView backIconView, themeIconView, infoIconView;
    private View restartBar;
    private TextView restartText, restartButton;
    private boolean mounted;
    private int welcomeStep;
    private LinearLayout welcomeBar;
    private TextView welcomeButton;
    private static final String WELCOME_THANKS = "thanks", WELCOME_REVIEWS = "reviews", WELCOME_PUZZLES = "puzzles";
    private final Runnable pollRender = this::render;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BiometricAppLock.applyRecentsShield(this);
        page = getIntent().getStringExtra(EXTRA_PAGE);
        if (savedInstanceState != null) {
            welcomeStep = savedInstanceState.getInt("welcome_step");
            activeFilter = savedInstanceState.getString("active_filter", FILTER_ALL);
            searchQuery = savedInstanceState.getString("search_query", "");
            pendingRestoreScrollY = savedInstanceState.getInt("scroll_y", 0);
        }
        if (!BiometricAppLock.isLocked()) {
            ensureMounted();
        }
    }

    /** Mounts the Settings Studio UI only once App Lock is verified unlocked (never behind lock). */
    public void ensureMounted() {
        if (mounted || isFinishing() || isDestroyed() || BiometricAppLock.isLocked()) return;
        mounted = true;
        skipNextResumeRender = true;
        tokens = StudioThemeEngine.resolve(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        root.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);

        bar = toolbar(title());
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        toolbarDivider = new View(this);
        toolbarDivider.setAlpha(0f);
        root.addView(toolbarDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));

        scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.setOnScrollChangeListener((v, scrollX, scrollY, oldX, oldY) -> {
            if (toolbarDivider != null) {
                float a = Math.min(1f, scrollY / (float) Math.max(1, dp(12)));
                toolbarDivider.setAlpha(a);
            }
        });

        // Responsive centered rail (maxWidth = 760dp on landscape / tablet displays)
        FrameLayout railWrap = new FrameLayout(this);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 0, 0, dp(24));
        int railWidth = contentRailWidthPx();
        FrameLayout.LayoutParams listLp = new FrameLayout.LayoutParams(railWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.gravity = Gravity.CENTER_HORIZONTAL;
        railWrap.addView(list, listLp);
        scroll.addView(railWrap, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        welcomeBar = new LinearLayout(this);
        welcomeBar.setGravity(Gravity.CENTER_HORIZONTAL);
        welcomeBar.setPadding(dp(16), dp(10), dp(16), dp(16));
        welcomeButton = StudioComponents.text(this, "", 16f, Color.WHITE, true);
        welcomeButton.setGravity(Gravity.CENTER);
        welcomeButton.setPadding(0, dp(14), 0, dp(14));
        int wBtnW = railWidth == ViewGroup.LayoutParams.MATCH_PARENT
            ? ViewGroup.LayoutParams.MATCH_PARENT
            : Math.min(railWidth - dp(28), dp(520));
        welcomeBar.addView(welcomeButton, new LinearLayout.LayoutParams(wBtnW, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(welcomeBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        restartBar = restartBar(railWidth);
        root.addView(restartBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        // Edge-to-edge + landscape left/right & displayCutout insets across API 26–36
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top, bottom, left, right;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets sys = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                top = sys.top;
                bottom = sys.bottom;
                left = sys.left;
                right = sys.right;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            bar.setPadding(left, top, right, 0);
            root.setPadding(0, 0, 0, bottom);
            scroll.setPadding(left, 0, right, 0);
            return insets;
        });
        setContentView(root);
        root.requestFocus();
        if (Features.PAGE_WELCOME.equals(page) && Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                this::goBack);
        }
        render();
    }

    private int contentRailWidthPx() {
        int swDp = getResources().getConfiguration().screenWidthDp;
        return swDp >= 720 ? dp(760) : ViewGroup.LayoutParams.MATCH_PARENT;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!BiometricAppLock.isLocked()) {
            if (!mounted) {
                ensureMounted();
            } else if (skipNextResumeRender) {
                skipNextResumeRender = false;
            } else {
                render();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        skipNextResumeRender = false;
        if (BiometricAppLock.enabled() || BiometricAppLock.isLocked()) {
            AuroraComponents.dismissAllForActivity(this);
        }
    }

    @Override
    protected void onDestroy() {
        if (list != null) list.removeCallbacks(pollRender);
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("welcome_step", welcomeStep);
        outState.putString("active_filter", activeFilter);
        outState.putString("search_query", searchQuery);
        outState.putInt("scroll_y", scroll != null ? scroll.getScrollY() : 0);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (Features.PAGE_WELCOME.equals(page) && welcomeStep > 0) {
            goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    public void finish() {
        super.finish();
        if (tokens != null && tokens.animScale > 0f) {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    private void goBack() {
        if (Features.PAGE_WELCOME.equals(page) && welcomeStep > 0) {
            welcomeStep--;
            pendingRestoreScrollY = 0;
            if (scroll != null) scroll.scrollTo(0, 0);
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
        list.removeCallbacks(pollRender);
        final int savedScrollY = pendingRestoreScrollY > 0
            ? pendingRestoreScrollY
            : (scroll != null ? scroll.getScrollY() : 0);
        pendingRestoreScrollY = 0;
        AuroraComponents.registerSecureHost(this,
            BiometricAppLock.enabled() || BiometricAppLock.recentsShieldEnabled());
        if (AuroraConfig.hasLanguageModeStored(this)) {
            String globalLang = AuroraConfig.getLanguageMode(this);
            if (!globalLang.equals(ChessI18n.getLanguageMode())) {
                ChessI18n.setLanguageMode(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(root, AuroraI18n.resolveForAurora(this, ChessI18n.isVietnamese()));

        tokens = StudioThemeEngine.resolve(this);
        StudioThemeEngine.Tokens t = tokens;

        if (t.headerGradient && !t.isAmoled) {
            root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[] {t.statusBarColor, t.bg, t.bg}));
        } else {
            root.setBackgroundColor(t.bg);
        }
        bar.setBackgroundColor(Color.TRANSPARENT);
        if (toolbarDivider != null) toolbarDivider.setBackgroundColor(t.divider);

        if (toolbarTitle != null) {
            toolbarTitle.setText(title());
            toolbarTitle.setTextColor(t.textPrimary);
            toolbarTitle.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT);
        }
        // Re-theme ALL toolbar action containers live so Light/Dark/Gold switches never leave stale tiles!
        if (backWrap != null) backWrap.setBackground(StudioComponents.ripple(t, null, dp(24)));
        if (backIconView != null) backIconView.setImageDrawable(StudioIcons.create(StudioIcons.IC_BACK, t.textPrimary));
        if (themeWrap != null) {
            themeWrap.setBackground(StudioComponents.ripple(t,
                StudioComponents.roundedRect(t.accentContainer, dp(14), Math.max(1, dp(1)), t.accentBorder), dp(14)));
        }
        if (themeIconView != null) themeIconView.setImageDrawable(StudioIcons.create(StudioIcons.IC_PALETTE, t.accent));
        if (infoWrap != null) {
            infoWrap.setBackground(StudioComponents.ripple(t,
                StudioComponents.roundedRect(t.card, dp(14), Math.max(1, dp(1)), t.border), dp(14)));
        }
        if (infoIconView != null) infoIconView.setImageDrawable(StudioIcons.create(StudioIcons.IC_INFO, t.textPrimary));

        restartBar.setBackground(StudioComponents.roundedRect(t.card, 0, Math.max(1, dp(1)), t.border));
        restartBar.setVisibility(restartPending ? View.VISIBLE : View.GONE);
        if (restartText != null) restartText.setTextColor(t.textPrimary);
        if (restartButton != null) {
            float r = dp(Math.min(18, t.cornerDp));
            restartButton.setBackground(StudioComponents.ripple(t,
                StudioComponents.gradientRect(t.pillGradStart, t.pillGradEnd, r, 0, 0), r));
            restartButton.setTextColor(t.onPillGrad);
        }

        welcomeBar.setBackgroundColor(t.bg);
        welcomeBar.setVisibility(Features.PAGE_WELCOME.equals(page) ? View.VISIBLE : View.GONE);
        float wRad = dp(Math.min(18, t.cornerDp));
        welcomeButton.setBackground(StudioComponents.ripple(t,
            StudioComponents.gradientRect(t.pillGradStart, t.pillGradEnd, wRad, 0, 0), wRad));
        welcomeButton.setTextColor(t.onPillGrad);
        StudioComponents.applySystemBars(this, t, t.statusBarColor, restartPending ? t.card : t.bg);

        list.removeAllViews();
        ChessX0RStudioPages.Host studioHost = new ChessX0RStudioPages.Host() {
            @Override public Activity activity() { return ChessX0RSettingsActivity.this; }
            @Override public LinearLayout list() { return list; }
            @Override public StudioThemeEngine.Tokens tokens() { return tokens; }
            @Override public void refresh() { render(); }
            @Override public void restartNeeded() { ChessX0RSettingsActivity.this.restartNeeded(); }
        };
        if (page != null && ChessX0RStudioPages.render(page, studioHost)) {
            restoreScroll(savedScrollY);
            firstRender = false;
            return;
        }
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

        restoreScroll(savedScrollY);
        firstRender = false;
    }

    private void restoreScroll(int targetY) {
        if (scroll != null && targetY > 0) {
            scroll.post(() -> {
                if (scroll != null && !isFinishing() && !isDestroyed()) {
                    scroll.scrollTo(0, targetY);
                }
            });
        }
    }

    private void open(String target) {
        startActivity(new Intent(this, ChessX0RSettingsActivity.class).putExtra(EXTRA_PAGE, target));
        if (tokens != null && tokens.animScale > 0f) {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    private void syncAuroraConfigToStudio() {
        AuroraConfig cfg = AuroraConfig.load(this);
        // Surface mode
        switch (cfg.surfaceMode) {
            case AuroraConfig.SURFACE_LIGHT:
                StudioThemeEngine.setThemeMode(StudioThemeEngine.MODE_LIGHT);
                break;
            case AuroraConfig.SURFACE_DARK:
                StudioThemeEngine.setThemeMode(StudioThemeEngine.MODE_DARK);
                break;
            case AuroraConfig.SURFACE_AMOLED:
                StudioThemeEngine.setThemeMode(StudioThemeEngine.MODE_AMOLED);
                break;
            case AuroraConfig.SURFACE_AUTO:
            default:
                if (cfg.themePreset == AuroraConfig.THEME_AMOLED_OBSIDIAN) {
                    StudioThemeEngine.setThemeMode(StudioThemeEngine.MODE_AMOLED);
                } else if (cfg.themePreset == AuroraConfig.THEME_FROSTED_LIGHT
                        || cfg.themePreset == AuroraConfig.THEME_PASTEL_LIGHT
                        || cfg.themePreset == AuroraConfig.THEME_SOLAR_LIGHT_GLASS) {
                    StudioThemeEngine.setThemeMode(StudioThemeEngine.MODE_LIGHT);
                } else {
                    StudioThemeEngine.setThemeMode(StudioThemeEngine.MODE_SYSTEM);
                }
                break;
        }
        // Preset mapping (plus Material You override)
        if (cfg.materialYou || cfg.themePreset == AuroraConfig.THEME_SYSTEM_AURORA) {
            StudioThemeEngine.setPresetId(StudioThemeEngine.PRESET_MATERIAL_YOU);
        } else {
            switch (cfg.themePreset) {
                case AuroraConfig.THEME_AURORA_COSMOS:
                case AuroraConfig.THEME_CYBER_NEON:
                case AuroraConfig.THEME_VIBRANT_SPECTRUM:
                    StudioThemeEngine.setPresetId(StudioThemeEngine.PRESET_AURORA);
                    break;
                case AuroraConfig.THEME_HOLOGRAPHIC:
                case AuroraConfig.THEME_FROSTED_DARK:
                    StudioThemeEngine.setPresetId(StudioThemeEngine.PRESET_TOKYO);
                    break;
                case AuroraConfig.THEME_LUXURY_GOLD:
                case AuroraConfig.THEME_SOLAR_LIGHT_GLASS:
                    StudioThemeEngine.setPresetId(StudioThemeEngine.PRESET_GOLD);
                    break;
                case AuroraConfig.THEME_PASTEL_LIGHT:
                    StudioThemeEngine.setPresetId(StudioThemeEngine.PRESET_SAKURA);
                    break;
                case AuroraConfig.THEME_FROSTED_LIGHT:
                case AuroraConfig.THEME_NORDIC_FROST:
                    StudioThemeEngine.setPresetId(StudioThemeEngine.PRESET_NORD);
                    break;
                case AuroraConfig.THEME_MINIMAL_MONO:
                    StudioThemeEngine.setPresetId(StudioThemeEngine.PRESET_MINIMAL);
                    break;
                case AuroraConfig.THEME_AMOLED_OBSIDIAN:
                case AuroraConfig.THEME_APP_SIGNATURE:
                default:
                    StudioThemeEngine.setPresetId(StudioThemeEngine.PRESET_EMERALD);
                    break;
            }
        }
        // Custom accent, corner radius, density, icon style, surface glass, motion & haptics
        if (cfg.customAccent != 0) {
            StudioThemeEngine.setCustomAccentColor(cfg.customAccent);
        } else {
            StudioThemeEngine.setUseCustomAccent(false);
        }
        StudioThemeEngine.setCornerDp(cfg.cornerRadiusDp);
        if (cfg.density == AuroraConfig.DENSITY_COMPACT) {
            StudioThemeEngine.setDensity(StudioThemeEngine.DENSITY_COMPACT);
        } else if (cfg.density == AuroraConfig.DENSITY_SPACIOUS) {
            StudioThemeEngine.setDensity(StudioThemeEngine.DENSITY_SPACIOUS);
        } else {
            StudioThemeEngine.setDensity(StudioThemeEngine.DENSITY_COMFORTABLE);
        }
        if (cfg.iconStyle == AuroraConfig.ICON_CIRCLE_FILL) {
            StudioThemeEngine.setIconStyle(StudioThemeEngine.ICON_CIRCLE);
        } else if (cfg.iconStyle == AuroraConfig.ICON_OUTLINE_MINIMAL) {
            StudioThemeEngine.setIconStyle(StudioThemeEngine.ICON_OUTLINED);
        } else if (cfg.iconStyle == AuroraConfig.ICON_HOLOGRAPHIC) {
            StudioThemeEngine.setIconStyle(StudioThemeEngine.ICON_GRADIENT);
        } else {
            StudioThemeEngine.setIconStyle(StudioThemeEngine.ICON_SQUIRCLE);
        }
        int glass = cfg.effectiveGlassPct();
        if (glass >= 35) {
            StudioThemeEngine.setSurfaceStyle(StudioThemeEngine.SURFACE_GLASS);
        } else if (glass <= 10) {
            StudioThemeEngine.setSurfaceStyle(StudioThemeEngine.SURFACE_FLAT);
        } else {
            StudioThemeEngine.setSurfaceStyle(StudioThemeEngine.SURFACE_ELEVATED);
        }
        if (cfg.perfMode == AuroraConfig.PERF_MINIMAL || cfg.motionIntensity == AuroraConfig.MOTION_OFF) {
            StudioThemeEngine.setAnimationMode(StudioThemeEngine.ANIM_REDUCED);
        } else if (cfg.perfMode == AuroraConfig.PERF_PERFORMANCE || cfg.motionIntensity == AuroraConfig.MOTION_SUBTLE) {
            StudioThemeEngine.setAnimationMode(StudioThemeEngine.ANIM_SNAPPY);
        } else {
            StudioThemeEngine.setAnimationMode(StudioThemeEngine.ANIM_SMOOTH);
        }
        StudioThemeEngine.setHapticsEnabled(cfg.haptics);
    }

    private AuroraTokens.BrandSpec chessBrandSpec() {
        return new AuroraTokens.BrandSpec(
            "Chess X0R",
            "Royal Atelier & Aurora X0R Suite",
            BuildConfig.BUNDLE_VERSION,
            AuroraHubChrome.resolveHostVersion(this),
            0xFF22C55E, 0xFF38BDF8, 0xFFF59E0B,
            "https://github.com/k4z3x0r/kazexor-patches",
            new String[] {
                "Chess X0R Royal Atelier v2 + Aurora X0R v3.0 (38 Languages, RTL & Support Center)",
                "14 futuristic themes, AGSL shaders, Adaptive Visual Performance & 120Hz physics",
                "100% Non-Root Fair-Play Suite with Stockfish, Game Review & Biometric App Lock"
            });
    }

    private void restartNeeded() {
        restartPending = true;
        render();
    }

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

    // =========================================================================
    // MAIN DASHBOARD HUB (ROYAL ATELIER)
    // =========================================================================

    private void renderMain() {
        StudioThemeEngine.Tokens t = tokens;
        List<Features.Feature> features = Features.patched();
        if (features.isEmpty()) {
            list.addView(StudioComponents.caption(this, t, ChessI18n.t(
                "Chưa có bản vá nào được chọn khi vá APK.",
                "No features were selected when this app was patched.")));
            return;
        }

        boolean wide = getResources().getConfiguration().screenWidthDp >= 600;
        int enabledCount = Features.enabledCount();
        int patchedCount = Features.patchedCount();
        float pct = patchedCount > 0 ? (float) enabledCount / patchedCount : 0f;
        int pctInt = Math.round(pct * 100f);

        // 1. Compact Premium Gradient Hero Dashboard Card
        LinearLayout hero = StudioComponents.heroCard(this, t);
        hero.setPadding(dp(16), dp(13), dp(16), dp(12));
        int heroTitleColor = t.headerGradient ? Color.WHITE : t.textPrimary;
        int heroSubColor = t.headerGradient ? 0xE0FFFFFF : t.textSecondary;

        LinearLayout heroTop = new LinearLayout(this);
        heroTop.setOrientation(LinearLayout.HORIZONTAL);
        heroTop.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout heroLeft = new LinearLayout(this);
        heroLeft.setOrientation(LinearLayout.VERTICAL);

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView crown = new ImageView(this);
        crown.setImageDrawable(StudioIcons.create(StudioIcons.IC_CROWN, t.headerGradient ? 0xFFFDE68A : t.accent));
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(dp(20), dp(20));
        crLp.setMarginEnd(dp(7));
        brandRow.addView(crown, crLp);
        brandRow.addView(StudioComponents.text(this, "Chess X0R Studio", 18.5f, heroTitleColor, true));
        heroLeft.addView(brandRow);

        String hostVer = "";
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (pi.versionName != null) hostVer = pi.versionName.replace("-googleplay", "");
        } catch (Throwable ignored) {}

        TextView heroSub = StudioComponents.text(this,
            "v" + BuildConfig.BUNDLE_VERSION + (hostVer.isEmpty() ? "" : " · Chess " + hostVer)
                + " · 100% Non-Root · Fair-Play", 12f, heroSubColor, false);
        heroSub.setPadding(0, dp(3), 0, dp(4));
        heroLeft.addView(heroSub);

        TextView heroStats = StudioComponents.text(this,
            ChessI18n.t(
                enabledCount + "/" + patchedCount + " tính năng đang bật · " + (patchedCount - enabledCount) + " đang tắt",
                enabledCount + "/" + patchedCount + " active · " + (patchedCount - enabledCount) + " off"
            ), 12.5f, heroTitleColor, true);
        heroLeft.addView(heroStats);
        heroTop.addView(heroLeft, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        StudioComponents.StudioProgressRing ring = new StudioComponents.StudioProgressRing(
            this, t, pct, pctInt + "%", ChessI18n.t("BẬT", "ON"), true);
        LinearLayout.LayoutParams ringLp = new LinearLayout.LayoutParams(dp(60), dp(60));
        ringLp.setMarginStart(dp(10));
        heroTop.addView(ring, ringLp);
        hero.addView(heroTop);

        // Quick Action Capsules (deduplicated from top toolbar so zero crowding even on 360dp phones!)
        HorizontalScrollView pillScroll = new HorizontalScrollView(this);
        pillScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout pills = new LinearLayout(this);
        pills.setOrientation(LinearLayout.HORIZONTAL);
        pills.setPadding(0, dp(10), 0, 0);

        String langMode = ChessI18n.getLanguageMode();
        AuroraI18n.syncActiveLanguageMode(langMode);
        String effLang = AuroraI18n.resolveForAurora(this, ChessI18n.isVietnamese());
        AuroraTokens.BrandSpec chessBrand = chessBrandSpec();
        String langText = AuroraI18n.LANG_AUTO.equals(langMode)
            ? AuroraGlobalStrings.findLocale(effLang).nativeName
            : AuroraI18n.displayLabel(langMode);
        pills.addView(heroPill(StudioIcons.IC_GLOBE, langText, v ->
            AuroraLanguagePickerDialog.show(this, chessBrand, langMode, chosen -> {
                ChessI18n.setLanguageMode(chosen);
                render();
            })));
        pills.addView(heroPill(StudioIcons.IC_INFO,
            AuroraI18n.s(effLang, AuroraGlobalStrings.K_SUPPORT_CENTER), v ->
                AuroraSupportCenterDialog.show(this, chessBrand, enabledCount, patchedCount, langMode)));
        pills.addView(heroPill(StudioIcons.IC_SPARKLES, "Aurora Studio", v -> {
            boolean viUi = ChessI18n.isVietnamese();
            AuroraThemeStudioDialog.show(this, chessBrand, viUi, () -> {
                syncAuroraConfigToStudio();
                render();
            });
        }));
        pills.addView(heroPill(StudioIcons.IC_BACKUP, ChessI18n.t("Sao lưu", "Backup"), v -> open(Features.PAGE_BACKUP)));
        if (Features.cacheManagerPatched() && Features.isEnabled(Features.CACHE_MANAGER)) {
            pills.addView(heroPill(StudioIcons.IC_BROOM, ChessI18n.t("Bộ nhớ", "Cache"), v -> open(Features.PAGE_CACHE)));
        }
        if (Features.localPgnNotesVaultPatched() && Features.isEnabled(Features.CHESS_LOCAL_PGN_NOTES_VAULT)) {
            pills.addView(heroPill(StudioIcons.IC_BOARD, ChessI18n.t("Kho PGN", "PGN Vault"), v ->
                ChessWaveVStudio.openPgnStudyVaultDialog(this)));
        }
        if (Features.logsPatched()) {
            pills.addView(heroPill(StudioIcons.IC_INFO, ChessI18n.t("Nhật ký", "Logs"), v ->
                startActivity(new Intent(this, LogsActivity.class))));
        }

        pillScroll.addView(pills);
        hero.addView(pillScroll);
        list.addView(hero, StudioComponents.cardParams(this, t, 4));
        if (firstRender) StudioComponents.animateEntrance(hero, t, 0);

        // 2 & 3. Master Pause + 1-Tap Recommended Profiles (2-column side-by-side on wide screens for instant above-the-fold density!)
        boolean paused = Features.isMasterPaused();
        LinearLayout pauseCard = StudioComponents.card(this, t);
        if (paused) {
            pauseCard.setBackground(StudioComponents.roundedRect(
                t.statusWarnCard, dp(t.cornerDp), Math.max(1, dp(1.5f)), t.statusWarn));
        }
        LinearLayout pauseRow = new LinearLayout(this);
        pauseRow.setOrientation(LinearLayout.HORIZONTAL);
        pauseRow.setGravity(Gravity.CENTER_VERTICAL);
        pauseRow.setPadding(dp(14), dp(9), dp(12), dp(9));
        pauseRow.setBackground(StudioComponents.rowRipple(t));
        FrameLayout pauseBadge = StudioComponents.iconBadge(this, t,
            StudioIcons.create(paused ? StudioIcons.IC_PLAY : StudioIcons.IC_PAUSE, Color.WHITE),
            paused ? t.statusWarn : 0xFF64748B, paused ? 0xFFEA580C : 0xFF475569, 34);
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        pbLp.setMarginEnd(dp(11));
        pauseRow.addView(pauseBadge, pbLp);
        pauseRow.addView(texts(
            ChessI18n.t("Tạm dừng tổng (Master Pause)", "Master Pause"),
            paused
                ? ChessI18n.t("ĐANG TẠM DỪNG — Mọi bản vá đang nghỉ", "PAUSED — Runtime patches suspended")
                : ChessI18n.t("Tắt tạm thời mà giữ nguyên cài đặt", "Pause runtime patches safely")
        ), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        StudioComponents.StudioSwitch pauseSw = new StudioComponents.StudioSwitch(
            this, t, paused, paused ? t.statusWarn : t.accent, isPaused -> {
                Features.setMasterPaused(isPaused);
                render();
            });
        pauseSw.setContentDescription(ChessI18n.t("Tạm dừng tổng (Master Pause)", "Master Pause"));
        LinearLayout.LayoutParams pSwLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pSwLp.setMarginStart(dp(8));
        pauseRow.addView(pauseSw, pSwLp);
        pauseRow.setOnClickListener(v -> pauseSw.toggle());
        pauseCard.addView(pauseRow);

        LinearLayout profBody = new LinearLayout(this);
        profBody.setOrientation(LinearLayout.HORIZONTAL);
        profBody.setPadding(dp(10), dp(8), dp(10), dp(10));
        profBody.addView(profileChip(
            ChessI18n.t("Thi đấu", "Tournament"),
            ChessI18n.t("Zen · 120Hz", "Zen · 120Hz"),
            0xFF3B82F6, StudioThemeEngine.PROFILE_TOURNAMENT),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        profBody.addView(new View(this), new LinearLayout.LayoutParams(dp(6), 1));
        profBody.addView(profileChip(
            ChessI18n.t("Nghiên cứu", "Study"),
            ChessI18n.t("SF19 · ECO", "SF19 · ECO"),
            0xFF10B981, StudioThemeEngine.PROFILE_STUDY),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        profBody.addView(new View(this), new LinearLayout.LayoutParams(dp(6), 1));
        profBody.addView(profileChip(
            ChessI18n.t("Cờ đêm", "Night Owl"),
            ChessI18n.t("AMOLED · Dịu", "AMOLED · Dim"),
            0xFF8B5CF6, StudioThemeEngine.PROFILE_NIGHT),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout profCard = StudioComponents.expandableCard(this, t,
            ChessI18n.t("Hồ sơ thiết lập nhanh (1 chạm)", "1-Tap Profiles"),
            ChessI18n.t("Thi đấu, Nghiên cứu hoặc Cờ đêm", "Tournament, Study, or Night Owl"),
            StudioIcons.IC_BOLT, 0xFFF59E0B, 0xFFEC4899, false, profBody);

        if (wide) {
            LinearLayout utilRow = new LinearLayout(this);
            utilRow.setOrientation(LinearLayout.HORIZONTAL);
            utilRow.addView(pauseCard, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            utilRow.addView(new View(this), new LinearLayout.LayoutParams(dp(10), 1));
            utilRow.addView(profCard, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            list.addView(utilRow, StudioComponents.cardParams(this, t, 8));
        } else {
            list.addView(pauseCard, StudioComponents.cardParams(this, t, 8));
            list.addView(profCard, StudioComponents.cardParams(this, t, 8));
        }

        // 4. Floating Pill Search Bar with Search Icon & 48dp Clear Button
        LinearLayout searchCard = StudioComponents.card(this, t);
        searchCard.setOrientation(LinearLayout.HORIZONTAL);
        searchCard.setGravity(Gravity.CENTER_VERTICAL);
        searchCard.setPadding(dp(14), dp(2), dp(6), dp(2));

        ImageView searchIc = new ImageView(this);
        searchIc.setImageDrawable(StudioIcons.create(StudioIcons.IC_SEARCH, t.accent));
        LinearLayout.LayoutParams sIcLp = new LinearLayout.LayoutParams(dp(19), dp(19));
        sIcLp.setMarginEnd(dp(10));
        searchCard.addView(searchIc, sIcLp);

        EditText searchInput = new EditText(this);
        searchInput.setBackground(null);
        searchInput.setTextColor(t.textPrimary);
        searchInput.setHintTextColor(t.textMuted);
        searchInput.setTextSize(14f);
        searchInput.setSingleLine(true);
        searchInput.setMinHeight(dp(44));
        searchInput.setHint(ChessI18n.t("Tìm kiếm không dấu (VD: zen, stockfish, amoled...)", "Search features (zen, stockfish, amoled...)"));
        searchInput.setText(searchQuery);
        searchInput.setSelection(searchQuery.length());
        searchCard.addView(searchInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView clearBtn = new ImageView(this);
        clearBtn.setImageDrawable(StudioIcons.create(StudioIcons.IC_CLEAR, t.textSecondary));
        clearBtn.setContentDescription(ChessI18n.t("Xóa tìm kiếm", "Clear search"));
        clearBtn.setPadding(dp(12), dp(12), dp(12), dp(12));
        clearBtn.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
        clearBtn.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            searchInput.setText("");
        });
        searchCard.addView(clearBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString();
                clearBtn.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                populateMainFeatureGroups(features);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        list.addView(searchCard, StudioComponents.cardParams(this, t, 8));

        // 5. Horizontal Category & Smart Filter Chip Bar
        HorizontalScrollView chipScroll = new HorizontalScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipBarContainer = new LinearLayout(this);
        chipBarContainer.setOrientation(LinearLayout.HORIZONTAL);
        int mh = dp(t.cardMarginH());
        chipBarContainer.setPadding(mh, dp(8), mh, dp(2));
        chipScroll.addView(chipBarContainer);
        list.addView(chipScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        rebuildFilterChips(features);

        mainFeaturesContainer = new LinearLayout(this);
        mainFeaturesContainer.setOrientation(LinearLayout.VERTICAL);
        list.addView(mainFeaturesContainer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        populateMainFeatureGroups(features);
        if (searchQuery.isEmpty()) root.requestFocus();
    }

    private View profileChip(String title, String sub, int c1, String profileId) {
        StudioThemeEngine.Tokens t = tokens;
        int readable = t.isLight ? StudioThemeEngine.ensureLightBgContrast(c1) : c1;
        LinearLayout chip = new LinearLayout(this);
        chip.setOrientation(LinearLayout.VERTICAL);
        chip.setGravity(Gravity.CENTER_HORIZONTAL);
        float r = dp(Math.min(14, t.cornerDp));
        chip.setBackground(StudioComponents.ripple(t,
            StudioComponents.roundedRect(StudioThemeEngine.withAlpha(readable, t.isLight ? 0x18 : 0x24),
                r, Math.max(1, dp(1)), StudioThemeEngine.withAlpha(readable, 0x55)), r));
        chip.setPadding(dp(8), dp(8), dp(8), dp(8));
        chip.addView(StudioComponents.text(this, title, 12.5f, readable, true));
        TextView subTv = StudioComponents.text(this, sub, 10.5f, t.textSecondary, false);
        subTv.setPadding(0, dp(2), 0, 0);
        chip.addView(subTv);
        StudioComponents.attachPressSpring(chip, t);
        chip.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            String msg = StudioThemeEngine.applyRecommendedProfile(profileId);
            if (msg != null && !msg.isEmpty()) Utils.toast(msg);
            render();
        });
        return chip;
    }

    private View heroPill(int iconId, String label, View.OnClickListener click) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setMinimumHeight(dp(44));
        pill.setPadding(dp(11), dp(8), dp(12), dp(8));
        app.zaxor.aurora.AuroraComponents.setButtonRole(pill);
        int bgCol = t.headerGradient ? 0x2AFFFFFF : t.accentContainer;
        int fgCol = t.headerGradient ? Color.WHITE : t.accent;
        int borderCol = t.headerGradient ? 0x38FFFFFF : t.accentBorder;
        float r = dp(99);
        pill.setBackground(StudioComponents.ripple(t,
            StudioComponents.roundedRect(bgCol, r, Math.max(1, dp(1)), borderCol), r));

        ImageView iv = new ImageView(this);
        iv.setImageDrawable(StudioIcons.create(iconId, fgCol));
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(15), dp(15));
        iLp.setMarginEnd(dp(6));
        pill.addView(iv, iLp);
        pill.addView(StudioComponents.text(this, label, 12.5f, fgCol, true));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(8));
        pill.setLayoutParams(lp);
        StudioComponents.attachPressSpring(pill, t);
        pill.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            click.onClick(v);
        });
        return pill;
    }

    private void rebuildFilterChips(List<Features.Feature> features) {
        if (chipBarContainer == null) return;
        chipBarContainer.removeAllViews();
        StudioThemeEngine.Tokens t = tokens;
        Set<String> favs = StudioThemeEngine.favorites();
        List<String> recents = StudioThemeEngine.recentFeatures();

        int favCount = 0, newCount = 0, recCount = 0;
        for (Features.Feature f : features) {
            if (favs.contains(f.id)) favCount++;
            if (Features.isNewFeature(f.id)) newCount++;
            if (recents.contains(f.id)) recCount++;
        }
        if (FILTER_RECENT.equals(activeFilter) && recCount == 0) {
            activeFilter = FILTER_ALL;
        }

        addFilterChip(FILTER_ALL, ChessI18n.t("Tất cả", "All") + " (" + features.size() + ")", t.pillGradStart, t.pillGradEnd, features);
        addFilterChip(FILTER_FAVORITES, "★ " + ChessI18n.t("Yêu thích", "Favorites") + (favCount > 0 ? " (" + favCount + ")" : ""), 0xFFF59E0B, 0xFFEA580C, features);
        addFilterChip(FILTER_NEW, "✦ " + ChessI18n.t("Mới", "New") + " (" + newCount + ")", 0xFFEC4899, 0xFF8B5CF6, features);
        if (recCount > 0) {
            addFilterChip(FILTER_RECENT, ChessI18n.t("Gần đây", "Recent") + " (" + recCount + ")", 0xFF06B6D4, 0xFF3B82F6, features);
        }
        String[] shortVi = {"Phân tích", "Bàn cờ", "Giao diện", "Dọn dẹp", "Bảo mật"};
        String[] shortEn = {"Analysis", "Board", "Themes", "Declutter", "Privacy"};
        for (int i = 0; i < Features.SECTIONS.length; i++) {
            String sec = Features.SECTIONS[i];
            int[] cols = t.categoryColors(sec);
            addFilterChip(sec, ChessI18n.t(shortVi[i], shortEn[i]), cols[0], cols[1], features);
        }
    }

    private void addFilterChip(String filterId, String label, int c1, int c2, List<Features.Feature> features) {
        StudioThemeEngine.Tokens t = tokens;
        boolean selected = filterId.equals(activeFilter);
        int[] grad = StudioThemeEngine.harmonizeGradientWithInk(c1, c2);
        TextView tv = StudioComponents.text(this, label, 12.5f, selected ? grad[2] : t.textPrimary, selected);
        tv.setPadding(dp(13), dp(7), dp(13), dp(7));
        tv.setSelected(selected);
        float r = dp(99);
        if (selected) {
            tv.setBackground(StudioComponents.gradientRect(grad[0], grad[1], r, 0, 0));
        } else {
            tv.setBackground(StudioComponents.ripple(t,
                StudioComponents.roundedRect(t.card, r, Math.max(1, dp(1)), t.border), r));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(8));
        tv.setLayoutParams(lp);
        tv.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            activeFilter = filterId;
            rebuildFilterChips(features);
            populateMainFeatureGroups(features);
        });
        chipBarContainer.addView(tv);
    }

    private void populateMainFeatureGroups(List<Features.Feature> features) {
        if (mainFeaturesContainer == null) return;
        mainFeaturesContainer.removeAllViews();
        StudioThemeEngine.Tokens t = tokens;
        Set<String> favs = StudioThemeEngine.favorites();
        List<String> recents = StudioThemeEngine.recentFeatures();
        boolean searching = searchQuery != null && !searchQuery.trim().isEmpty();

        int matched = 0;
        int animIdx = 1;

        if (!searching && FILTER_RECENT.equals(activeFilter)) {
            LinearLayout group = null;
            for (String recentId : recents) {
                for (Features.Feature f : features) {
                    if (!recentId.equals(f.id)) continue;
                    matched++;
                    if (group == null) {
                        mainFeaturesContainer.addView(StudioComponents.sectionHeader(this, t,
                            ChessI18n.t("Sử dụng gần đây", "Recently Used"), 0xFF06B6D4, 0xFF3B82F6, null));
                        group = StudioComponents.card(this, t);
                        mainFeaturesContainer.addView(group, StudioComponents.cardParams(this, t, 2));
                    } else {
                        group.addView(StudioComponents.divider(this, t, 68));
                    }
                    group.addView(featureRow(f, favs, features));
                }
            }
        } else {
            for (String section : Features.SECTIONS) {
                if (!searching && !FILTER_ALL.equals(activeFilter)
                    && !FILTER_FAVORITES.equals(activeFilter)
                    && !FILTER_NEW.equals(activeFilter)
                    && !section.equals(activeFilter)) {
                    continue;
                }
                List<Features.Feature> secItems = new ArrayList<>();
                int secOn = 0;
                for (Features.Feature f : features) {
                    if (!section.equals(f.section)) continue;
                    if (!searching) {
                        if (FILTER_FAVORITES.equals(activeFilter) && !favs.contains(f.id)) continue;
                        if (FILTER_NEW.equals(activeFilter) && !Features.isNewFeature(f.id)) continue;
                    }
                    if (!ChessI18n.matches(searchQuery, f.titleEn, f.titleVi, f.summaryEn, f.summaryVi, f.id)) {
                        continue;
                    }
                    secItems.add(f);
                    if (Features.isEnabled(f.id)) secOn++;
                }
                if (secItems.isEmpty()) continue;
                matched += secItems.size();
                int[] cols = t.categoryColors(section);
                mainFeaturesContainer.addView(StudioComponents.sectionHeader(this, t,
                    Features.sectionTitle(section), cols[0], cols[1], secOn + "/" + secItems.size()));
                LinearLayout group = StudioComponents.card(this, t);
                for (int i = 0; i < secItems.size(); i++) {
                    if (i > 0) group.addView(StudioComponents.divider(this, t, 68));
                    group.addView(featureRow(secItems.get(i), favs, features));
                }
                mainFeaturesContainer.addView(group, StudioComponents.cardParams(this, t, 2));
                if (firstRender) StudioComponents.animateEntrance(group, t, animIdx++);
            }
        }

        if (matched == 0) {
            String emptyMsg = FILTER_FAVORITES.equals(activeFilter) && !searching
                ? ChessI18n.t("Chưa có tính năng yêu thích nào. Chạm biểu tượng ★ trên bất kỳ dòng nào để ghim nhanh!",
                    "No favorites yet. Tap the ★ icon on any feature to pin it here!")
                : ChessI18n.t("Không tìm thấy tính năng phù hợp.", "No matching features found.");
            mainFeaturesContainer.addView(StudioComponents.caption(this, t, emptyMsg));
        } else {
            mainFeaturesContainer.addView(StudioComponents.caption(this, t, ChessI18n.t(
                "Chạm biểu tượng ★ để ghim tính năng yêu thích. Tắt công tắc bất kỳ để khôi phục hành vi gốc của Chess.com.",
                "Tap ★ to pin favorites. Toggle any switch off to restore stock Chess.com behavior.")));
        }
    }

    private View featureRow(Features.Feature feature, Set<String> favs, List<Features.Feature> allFeatures) {
        StudioThemeEngine.Tokens t = tokens;
        boolean paused = Features.isMasterPaused();
        int[] cols = t.categoryColors(feature.section);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(t.rowMinHeightDp()));
        // Biometric App Lock stays active under Master Pause, so never dim it
        if (paused && !Features.BIOMETRIC_LOCK.equals(feature.id)) row.setAlpha(0.72f);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.HORIZONTAL);
        main.setGravity(Gravity.CENTER_VERTICAL);
        main.setPadding(dp(14), dp(t.rowPadV()), dp(6), dp(t.rowPadV()));
        main.setMinimumHeight(dp(t.rowMinHeightDp()));
        main.setBackground(StudioComponents.rowRipple(t));

        Drawable glyph = StudioComponents.hostOrStudioIcon(this, feature.icon, StudioIcons.IC_SPARKLES, Color.WHITE);
        FrameLayout badge = StudioComponents.iconBadge(this, t, glyph, cols[0], cols[1], 40);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        bLp.setMarginEnd(dp(13));
        main.addView(badge, bLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.addView(StudioComponents.text(this, feature.title(), 15f, t.textPrimary, true));

        if (feature.summary() != null) {
            TextView detail = StudioComponents.text(this, feature.summary(), 12.5f, t.textSecondary, false);
            detail.setPadding(0, dp(2), 0, 0);
            detail.setLineSpacing(dp(1.5f), 1f);
            textCol.addView(detail);
        }

        // Inline metadata row: NEW badge (aligned neatly right next to Configure ›, NEVER floating 900px away!)
        boolean isNew = Features.isNewFeature(feature.id);
        if (isNew || feature.page != null) {
            LinearLayout metaRow = new LinearLayout(this);
            metaRow.setOrientation(LinearLayout.HORIZONTAL);
            metaRow.setGravity(Gravity.CENTER_VERTICAL);
            metaRow.setPadding(0, dp(4), 0, 0);
            if (isNew) {
                int newCol = t.isLight ? 0xFFBE185D : 0xFFF472B6;
                TextView newTag = StudioComponents.badgePill(this, ChessI18n.t("MỚI", "NEW"),
                    StudioThemeEngine.withAlpha(newCol, t.isLight ? 0x1D : 0x2A), newCol);
                LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (feature.page != null) nLp.setMarginEnd(dp(8));
                metaRow.addView(newTag, nLp);
            }
            if (feature.page != null) {
                metaRow.addView(StudioComponents.text(this,
                    ChessI18n.t("Tùy chỉnh chi tiết ›", "Configure ›"), 12f, cols[0], true));
            }
            textCol.addView(metaRow);
        }
        main.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(main, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // 44x48dp Favorite Star Button with dynamic TalkBack description
        boolean isFav = favs.contains(feature.id);
        ImageView starBtn = new ImageView(this);
        starBtn.setImageDrawable(StudioIcons.create(
            isFav ? StudioIcons.IC_STAR_FILLED : StudioIcons.IC_STAR_OUTLINE,
            isFav ? 0xFFF59E0B : t.textMuted));
        starBtn.setPadding(dp(11), dp(13), dp(11), dp(13));
        starBtn.setBackground(StudioComponents.rowRipple(t));
        starBtn.setContentDescription(isFav
            ? ChessI18n.t("Bỏ yêu thích ", "Remove favorite ") + feature.title()
            : ChessI18n.t("Thêm yêu thích ", "Favorite ") + feature.title());
        starBtn.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            boolean added = StudioThemeEngine.toggleFavorite(feature.id);
            starBtn.setImageDrawable(StudioIcons.create(
                added ? StudioIcons.IC_STAR_FILLED : StudioIcons.IC_STAR_OUTLINE,
                added ? 0xFFF59E0B : t.textMuted));
            starBtn.setContentDescription(added
                ? ChessI18n.t("Bỏ yêu thích ", "Remove favorite ") + feature.title()
                : ChessI18n.t("Thêm yêu thích ", "Favorite ") + feature.title());
            rebuildFilterChips(allFeatures);
            if (FILTER_FAVORITES.equals(activeFilter)) populateMainFeatureGroups(allFeatures);
        });
        row.addView(starBtn, new LinearLayout.LayoutParams(dp(42), dp(48)));

        StudioComponents.StudioSwitch[] toggleHolder = new StudioComponents.StudioSwitch[1];
        StudioComponents.StudioSwitch toggle = new StudioComponents.StudioSwitch(this, t,
            Features.isRawEnabled(feature.id), checked -> {
                if (Features.BIOMETRIC_LOCK.equals(feature.id) && !checked) {
                    BiometricAppLock.confirmSensitiveChange(
                        this,
                        () -> {
                            Features.setEnabled(feature.id, false);
                            BiometricAppLock.applyRecentsShield(this);
                            StudioThemeEngine.recordRecent(feature.id);
                        },
                        () -> {
                            if (toggleHolder[0] != null) toggleHolder[0].setChecked(true);
                        }
                    );
                    return;
                }
                if (Features.BIOMETRIC_LOCK.equals(feature.id) && checked
                        && BiometricAppLock.requiresBackupPinOnApi(android.os.Build.VERSION.SDK_INT)
                        && !BiometricAppLock.hasPin()) {
                    if (toggleHolder[0] != null) toggleHolder[0].setChecked(false);
                    Utils.toast(ChessI18n.t(
                        "Android 9 yêu cầu đặt mã PIN dự phòng trước khi bật Khóa ứng dụng",
                        "Android 9 requires setting a backup PIN before enabling App Lock"
                    ));
                    return;
                }
                Features.setEnabled(feature.id, checked);
                StudioThemeEngine.recordRecent(feature.id);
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
        toggle.setContentDescription(feature.title());
        toggleHolder[0] = toggle;

        if (feature.page != null) {
            main.setOnClickListener(v -> {
                StudioComponents.hapticTap(v, t);
                StudioThemeEngine.recordRecent(feature.id);
                open(feature.page);
            });
        } else {
            main.setOnClickListener(v -> toggle.toggle());
        }
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchParams.setMarginStart(dp(2));
        switchParams.setMarginEnd(dp(12));
        row.addView(toggle, switchParams);
        return row;
    }

    // =========================================================================
    // NATIVE SUB-PAGES (HOME, TABS, BOARD COLORS, ARCADE, ACCENT, STOCKFISH, REVIEW, PUZZLES, WELCOME)
    // =========================================================================

    private void renderHome() {
        StudioThemeEngine.Tokens t = tokens;
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Các thẻ tính năng", "Tiles"), t.accent, t.accentSecondary, null));
        LinearLayout tiles = StudioComponents.card(this, t);
        list.addView(tiles, StudioComponents.cardParams(this, t, 2));
        List<String> order = HomeLayout.tileOrder();
        Set<String> hidden = HomeLayout.hiddenTiles();
        for (int i = 0; i < order.size(); i++) {
            String id = order.get(i);
            int index = i;
            if (i > 0) tiles.addView(StudioComponents.divider(this, t, 16));
            tiles.addView(reorderRow(HomeLayout.tileTitle(id), !hidden.contains(id),
                checked -> {
                    HomeLayout.setTileHidden(id, !checked);
                    restartNeeded();
                },
                index > 0 ? () -> moveTile(order, index, -1) : null,
                index < order.size() - 1 ? () -> moveTile(order, index, 1) : null));
        }
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Các mục hiển thị", "Sections"), t.accent, t.accentSecondary, null));
        LinearLayout sections = StudioComponents.card(this, t);
        list.addView(sections, StudioComponents.cardParams(this, t, 2));
        Set<String> hiddenSections = HomeLayout.hiddenSections();
        for (int i = 0; i < HomeLayout.SECTIONS.length; i++) {
            String id = HomeLayout.SECTIONS[i];
            if (i > 0) sections.addView(StudioComponents.divider(this, t, 16));
            sections.addView(switchRow(HomeLayout.SECTION_TITLES[i], null, !hiddenSections.contains(id),
                checked -> {
                    HomeLayout.setSectionHidden(id, !checked);
                    restartNeeded();
                }));
        }
        list.addView(StudioComponents.caption(this, t, ChessI18n.t(
            "Khởi động lại ứng dụng để áp dụng thay đổi. Các cài đặt Trang chủ mặc định của Chess.com (chuỗi ngày, Chess TV, gợi ý) vẫn giữ nguyên trong Cài đặt gốc.",
            "Restart the app to apply your changes. chess.com's own Home settings (streak, Chess TV, recommendations) stay in its Settings.")));
    }

    private void moveTile(List<String> order, int index, int delta) {
        List<String> moved = new ArrayList<>(order);
        String id = moved.remove(index);
        moved.add(index + delta, id);
        HomeLayout.setTileOrder(moved);
        restartNeeded();
    }

    private void renderTabs() {
        StudioThemeEngine.Tokens t = tokens;
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Giữa Trang chủ và Thêm nữa", "Between Home and More"), t.accent, t.accentSecondary, null));
        LinearLayout tabs = StudioComponents.card(this, t);
        list.addView(tabs, StudioComponents.cardParams(this, t, 2));
        List<String> order = HomeTabs.order();
        List<String> shown = HomeTabs.shownTabs();
        for (int i = 0; i < order.size(); i++) {
            String name = order.get(i);
            int index = i;
            if (i > 0) tabs.addView(StudioComponents.divider(this, t, 16));
            tabs.addView(reorderRow(tabTitle(name), shown.contains(name),
                checked -> toggleTab(name, checked),
                index > 0 ? () -> moveTab(order, index, -1) : null,
                index < order.size() - 1 ? () -> moveTab(order, index, 1) : null));
        }
        list.addView(StudioComponents.caption(this, t, ChessI18n.t(
            "Tối đa " + HomeTabs.MAX_MIDDLE_TABS + " tab. Một số tab như Bot hay Luyện tập chỉ hiện ở các bản thử nghiệm của Chess.com. Thanh điều hướng mới có hiệu lực sau khi khởi động lại.",
            "Up to " + HomeTabs.MAX_MIDDLE_TABS + " tabs. Bots and Train are tabs chess.com shows only in some experiments. The new bar shows after a restart.")));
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
                Toast.makeText(this, ChessI18n.t("Tối đa " + HomeTabs.MAX_MIDDLE_TABS + " tab", "Up to " + HomeTabs.MAX_MIDDLE_TABS + " tabs"), Toast.LENGTH_SHORT).show();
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

    private void saveTabs(List<String> order, List<String> shown) {
        List<String> ordered = new ArrayList<>();
        for (String name : order) if (shown.contains(name)) ordered.add(name);
        HomeTabs.save(order, ordered);
    }

    private void renderBoardColors() {
        StudioThemeEngine.Tokens t = tokens;
        int dark = BoardColors.dark(), light = BoardColors.light();
        boolean appTheme = BoardColors.appTheme();

        if (appTheme) {
            list.addView(StudioComponents.caption(this, t, ChessI18n.t(
                "Đang dùng bàn cờ gốc từ Thêm nữa → Chủ đề → Bàn cờ. Chọn một màu bên dưới để dùng màu tùy chỉnh.",
                "Using the board from More → Theme → Board. Pick a colour below to use these colours instead.")));
        } else {
            LinearLayout preview = StudioComponents.card(this, t);
            preview.setPadding(dp(12), dp(12), dp(12), dp(12));
            preview.addView(boardPreview(dark, light), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(88)));
            list.addView(preview, StudioComponents.cardParams(this, t, 10));
        }

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Chủ đề bàn cờ gốc", "chess.com theme"), t.accent, t.accentSecondary, null));
        LinearLayout appThemeCard = StudioComponents.card(this, t);
        appThemeCard.addView(switchRow(
            ChessI18n.t("Dùng chủ đề bàn cờ của ứng dụng", "Use the app's board theme"),
            ChessI18n.t("Bàn cờ đã chọn trong Thêm nữa → Chủ đề → Bàn cờ.", "The board chosen in More → Theme → Board."),
            appTheme, checked -> {
                BoardColors.setAppTheme(checked);
                render();
            }));
        list.addView(appThemeCard, StudioComponents.cardParams(this, t, 2));

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Bảng màu phổ biến", "chess.com colors"), t.accent, t.accentSecondary, null));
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
        list.addView(grid(4, presets), StudioComponents.cardParams(this, t, 2));

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Tự pha màu riêng", "Your own"), t.accent, t.accentSecondary, null));
        LinearLayout custom = StudioComponents.card(this, t);
        list.addView(custom, StudioComponents.cardParams(this, t, 2));
        custom.addView(colorRow(ChessI18n.t("Ô cờ sáng", "Light squares"), light, color -> {
            BoardColors.setAppTheme(false);
            BoardColors.set(BoardColors.rawDark(), color);
        }));
        custom.addView(StudioComponents.divider(this, t, 56));
        custom.addView(colorRow(ChessI18n.t("Ô cờ tối", "Dark squares"), dark, color -> {
            BoardColors.setAppTheme(false);
            BoardColors.set(color, BoardColors.rawLight());
        }));
        list.addView(StudioComponents.caption(this, t, ChessI18n.t(
            "Mọi bàn cờ sẽ dùng màu này khi bật Màu bàn cờ, trừ khi bật \"Dùng chủ đề bàn cờ của ứng dụng\". Các bàn cờ đang mở sẽ đổi ngay lần vẽ tiếp theo.",
            "Every board uses these colours while Board colors is on, unless \"Use the app's board theme\" above is switched on. Boards already open change when they next redraw.")));
    }

    private void renderArcade() {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout preview = StudioComponents.card(this, t);
        preview.setPadding(dp(12), dp(12), dp(12), dp(12));
        preview.addView(new ArcadePreview(this), new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(160)));
        list.addView(preview, StudioComponents.cardParams(this, t, 10));
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Phạm vi áp dụng", "Where it applies"), t.accent, t.accentSecondary, null));
        list.addView(noteCard(ChessI18n.t(
            "Bàn cờ cổ điển của Chess.com: ván trực tiếp, Puzzle Rush, Puzzle Battle, Học và Xem lại bài tập. Đấu Bot, Câu đố hàng ngày và Lichess Puzzles dùng bàn cờ V2 nên chưa áp dụng hiệu ứng này.",
            "chess.com's classic board: live games and the Puzzle Rush, Puzzle Battle, Learning and Review puzzle modes. Bot games, the Daily Puzzle, Solve Puzzles and Lichess Puzzles use the newer board, where these effects do not run yet.")),
            StudioComponents.cardParams(this, t, 2));
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Hiệu ứng hiển thị", "What it does"), t.accent, t.accentSecondary, null));
        list.addView(StudioComponents.caption(this, t, ChessI18n.t(
            "Vệt sáng theo từng nước đi, ô đích phát sáng và hiệu ứng nổ khi ăn quân. Trong trận, quân cờ chớp sáng khi nhấc/đặt, Vua bị chiếu nhấp nháy và gợi ý nước đi có hoạt ảnh.",
            "A light trail follows each move, the square lights up where the piece lands and captures burst. In games, pieces also flash as you pick them up and drop them, a king in check flashes and move hints are animated.")));
        list.addView(StudioComponents.caption(this, t, ChessI18n.t(
            "Hiệu ứng sử dụng chính gói hình Arcade từ máy chủ Chess.com, tải một lần và lưu đệm ngay trong ứng dụng.",
            "The effects are chess.com's own Arcade images from its website, downloaded once and kept in the app.")));
    }

    private void renderAccent() {
        StudioThemeEngine.Tokens t = tokens;
        int chosen = Accent.color();
        LinearLayout preview = StudioComponents.card(this, t);
        preview.setPadding(dp(16), dp(16), dp(16), dp(16));
        preview.addView(accentPreview(chosen));
        list.addView(preview, StudioComponents.cardParams(this, t, 10));

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Màu có sẵn", "Colors"), t.accent, t.accentSecondary, null));
        List<View> presets = new ArrayList<>();
        for (String[] preset : Accent.PRESETS) {
            int color = Color.parseColor(preset[1]);
            boolean selected = (color | 0xFF000000) == (chosen | 0xFF000000);
            presets.add(choice(dot(color, selected), 44, preset[0], selected, () -> setAccent(color)));
        }
        list.addView(grid(5, presets), StudioComponents.cardParams(this, t, 2));

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Tự chọn màu riêng", "Your own"), t.accent, t.accentSecondary, null));
        LinearLayout custom = StudioComponents.card(this, t);
        list.addView(custom, StudioComponents.cardParams(this, t, 2));
        custom.addView(colorRow(ChessI18n.t("Màu nhấn", "Accent color"), chosen, this::setAccent));

        String note = ChessI18n.t(
            "Màu xanh mặc định của Chess.com sẽ chuyển sang màu này cùng các sắc độ sáng/tối: nút bấm, viền nổi, biểu tượng và chữ. Hiệu lực toàn ứng dụng sau khi khởi động lại.",
            "chess.com's green becomes this colour, with its lighter and darker shades: buttons, highlights, icons and text. It shows everywhere after a restart.");
        if (!Features.isEnabled(Features.ACCENT)) {
            note = ChessI18n.t("Màu nhấn đang tắt ở trang chính. ", "Accent color is switched off on the main page. ") + note;
        }
        list.addView(StudioComponents.caption(this, t, note));
    }

    private void setAccent(int color) {
        Accent.setColor(color);
        restartNeeded();
    }

    private void renderStockfish() {
        StudioThemeEngine.Tokens t = tokens;
        list.addView(StudioComponents.sectionHeader(this, t,
            ChessI18n.t("Hiển thị phân tích (Chỉ sau ván đấu)", "Show (Post-Game Only)"), t.accent, t.accentSecondary, "Fair-Play"));
        LinearLayout show = StudioComponents.card(this, t);
        list.addView(show, StudioComponents.cardParams(this, t, 2));
        show.addView(switchRow(
            ChessI18n.t("Mũi tên nước đi tối ưu", "Best-move arrows"),
            ChessI18n.t("Mũi tên xanh dương hiển thị các biến tốt nhất của Stockfish.", "Blue arrows for Stockfish's best lines."),
            Analysis.arrows(), Analysis::setArrows));
        show.addView(StudioComponents.divider(this, t, 16));
        show.addView(switchRow(
            ChessI18n.t("Thanh đánh giá (Eval bar)", "Eval bar"),
            ChessI18n.t("Hiển thị ưu thế ở cạnh trái bàn cờ khi Chess.com không có sẵn.", "Who's better, and by how much, on the board's left edge."),
            Analysis.bar(), Analysis::setBar));
        show.addView(StudioComponents.divider(this, t, 16));
        show.addView(switchRow(
            ChessI18n.t("Mũi tên đe dọa đối thủ (Đỏ)", "Opponent threat arrow (Red)"),
            ChessI18n.t("Hiển thị mối đe dọa nguy hiểm nhất của đối phương bằng mũi tên đỏ.", "Highlight the opponent's strongest threat with a red arrow."),
            Analysis.threatArrow(), Analysis::setThreatArrow));
        show.addView(StudioComponents.divider(this, t, 16));
        show.addView(switchRow(
            ChessI18n.t("Ẩn mũi tên lượt đối thủ", "Hide opponent-turn arrows"),
            ChessI18n.t("Chỉ hiện mũi tên ở lượt của bên dưới bàn cờ.", "Only show arrows when it is the bottom side's turn."),
            Analysis.hideOpponentArrows(), Analysis::setHideOpponentArrows));
        show.addView(StudioComponents.divider(this, t, 16));
        show.addView(switchRow(
            ChessI18n.t("Biểu ngữ chiếu bí bắt buộc (Mate)", "Forced mate banner"),
            ChessI18n.t("Hiển thị biểu ngữ M1, M2, M3... khi phát hiện chuỗi chiếu hết.", "Show a Mate-in-N banner when forced checkmate is detected."),
            Analysis.mateAnnouncement(), Analysis::setMateAnnouncement));

        // Harmonized accent headers + smooth self-contained sliding SegmentedBars (no unnecessary full render rebuild!)
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Số biến (MultiPV)", "Lines (MultiPV)"), t.accent, t.accentSecondary, null));
        list.addView(StudioComponents.segmentedControl(this, t, new String[]{"1", "2", "3"}, Analysis.lines() - 1,
            index -> Analysis.setLines(index + 1)), StudioComponents.cardParams(this, t, 2));

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Độ sâu tìm kiếm", "Search Depth"), t.accent, t.accentSecondary, null));
        String[] depthNamesLocalized = {
            ChessI18n.t("Nhanh", "Quick"),
            ChessI18n.t("Bình thường", "Normal"),
            ChessI18n.t("Sâu", "Deep")
        };
        String[] depths = new String[Analysis.DEPTHS.length];
        for (int i = 0; i < depths.length; i++) {
            String dn = i < depthNamesLocalized.length ? depthNamesLocalized[i] : Analysis.DEPTH_NAMES[i];
            depths[i] = dn + " (" + Analysis.DEPTHS[i] + ")";
        }
        list.addView(StudioComponents.segmentedControl(this, t, depths, Analysis.depthIndex(),
            Analysis::setDepthIndex), StudioComponents.cardParams(this, t, 2));

        if (Features.stockfishPatched()) {
            list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Giới hạn sức mạnh Elo (UCI_Elo)", "Engine Elo Cap (UCI_Elo)"), t.accent, t.accentSecondary, null));
            int currentElo = Analysis.elo();
            int eloIdx = Analysis.SF_ELO_PRESETS.length - 1;
            String[] eloLabels = new String[Analysis.SF_ELO_PRESETS.length];
            for (int i = 0; i < Analysis.SF_ELO_PRESETS.length; i++) {
                int preset = Analysis.SF_ELO_PRESETS[i];
                eloLabels[i] = preset >= Analysis.SF_ELO_MAX ? "Max" : String.valueOf(preset);
                if (currentElo == preset) eloIdx = i;
            }
            list.addView(StudioComponents.segmentedControl(this, t, eloLabels, eloIdx,
                index -> Analysis.setElo(Analysis.SF_ELO_PRESETS[index])), StudioComponents.cardParams(this, t, 2));
        }

        if (Features.cloudEvalPatched()) {
            list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Nguồn Cloud Eval & Syzygy", "Cloud Eval & Syzygy Provider"), t.accent, t.accentSecondary, null));
            list.addView(StudioComponents.segmentedControl(this, t, ApiEngine.PROVIDER_NAMES, ApiEngine.getProviderIndex(), idx -> {
                ApiEngine.setProviderIndex(idx);
                Features.setEnabled(Features.CLOUD_EVAL, true);
                render();
            }), StudioComponents.cardParams(this, t, 2));
            LinearLayout cloudCard = StudioComponents.card(this, t);
            list.addView(cloudCard, StudioComponents.cardParams(this, t, 8));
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

        list.addView(noteCard(ChessI18n.t(
            "Bảo đảm Fair-Play tuyệt đối: Stockfish 19 và Cloud Eval CHỈ chạy ở ván đã kết thúc, Kho lưu trữ, "
                + "Bàn phân tích độc lập, Trình khám phá ván đấu và Game Review. Tuyệt đối KHÔNG bao giờ kích hoạt "
                + "trong ván trực tiếp, ván ngày, bài tập hay đấu Bot.",
            "Strict Fair-Play Guarantee: Stockfish 19 and Cloud Eval ONLY run on finished/archived games, "
                + "Standalone Analysis, Game Explorer, and Game Review. Never active during live, daily, puzzle, or bot matches.")),
            StudioComponents.cardParams(this, t, 12));
    }

    private void renderGameReview() {
        StudioThemeEngine.Tokens t = tokens;
        lichessMethodChoice();
        boolean stockfish = Features.stockfishPatched();
        if (stockfish) {
            reviewDepthChoice();
            list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Số luồng Stockfish ngoại tuyến", "Local Stockfish engines"), t.accent, t.accentSecondary, null));
            list.addView(StudioComponents.segmentedControl(this, t,
                new String[]{ChessI18n.t("Tự động", "Auto"), "1", "2", "3", "4"},
                GameReview.reviewEnginesSetting(), GameReview::setReviewEngines), StudioComponents.cardParams(this, t, 2));
            list.addView(StudioComponents.caption(this, t, ChessI18n.t(
                "Số engine Stockfish 19 chạy song song khi xem lại ván. Nhiều luồng xong nhanh hơn nhưng tốn RAM/pin hơn; chế độ Tự động chạy " + GameReview.reviewEngines(this) + " luồng trên máy này.",
                "Stockfish 19 engines working on a review at once. More finish sooner but use more memory and battery; Auto runs " + GameReview.reviewEngines(this) + " on this phone. chess.com's own Game Review settings only change Review on chess.com.")));
        }

        if (Features.greatMovesPatched()) {
            list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Phân loại nước đi nâng cao", "Advanced Move Classification"), t.accent, t.accentSecondary, null));
            LinearLayout greatCard = StudioComponents.card(this, t);
            list.addView(greatCard, StudioComponents.cardParams(this, t, 2));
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
            list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t(
                "Nước Thiên tài (!!) đã lưu (" + brilliants.moves.size() + ")",
                "Saved Brilliant (!!) Moves (" + brilliants.moves.size() + ")"
            ), t.accent, t.accentSecondary, String.valueOf(brilliants.moves.size())));
            LinearLayout brilCard = StudioComponents.card(this, t);
            list.addView(brilCard, StudioComponents.cardParams(this, t, 2));
            int shown = Math.min(brilliants.moves.size(), 12);
            for (int i = 0; i < shown; i++) {
                GameReview.Brilliants.Move m = brilliants.moves.get(i);
                if (i > 0) brilCard.addView(StudioComponents.divider(this, t, 16));
                brilCard.addView(actionRow(
                    "!!  " + m.label,
                    m.game != null ? m.game : ChessI18n.t("Ván cờ đã phân tích", "Analyzed game"),
                    () -> {
                        if (m.url != null && LichessSecurity.isSafeExternalBrowserUrl(m.url)) {
                            try {
                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(m.url));
                                intent.addCategory(Intent.CATEGORY_BROWSABLE);
                                startActivity(intent);
                            } catch (Throwable ignored) {}
                        }
                    }
                ));
            }
        }

        if (Features.localPgnNotesVaultPatched()) {
            list.addView(StudioComponents.sectionHeader(this, t,
                ChessI18n.t("Kho PGN & Ghi chú hậu-ván", "Post-Game PGN Study Vault"),
                t.accent, t.accentSecondary, "Fair-Play"));
            LinearLayout vaultCard = StudioComponents.card(this, t);
            list.addView(vaultCard, StudioComponents.cardParams(this, t, 2));
            vaultCard.addView(actionRow(
                ChessI18n.t("Mở Kho PGN & Ghi chú học cờ", "Open Post-Game PGN Study Vault"),
                ChessI18n.t("Xem, quản lý và xuất bộ ghi chú PGN ngoại tuyến (khóa tuyệt đối khi đang đấu).",
                    "Inspect, manage, and export offline post-game PGN study notes (blocked during live matches)."),
                () -> ChessWaveVStudio.openPgnStudyVaultDialog(this)));
        }

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Phân tích đã lưu trên máy", "Saved reviews"), t.accent, t.accentSecondary, null));
        int saved = GameReview.savedReviews();
        if (saved > 0) {
            LinearLayout reviews = StudioComponents.card(this, t);
            list.addView(reviews, StudioComponents.cardParams(this, t, 2));
            reviews.addView(actionRow(
                ChessI18n.t("Xóa các phân tích đã lưu", "Delete saved reviews"),
                saved == 1 ? ChessI18n.t("1 ván đấu", "1 game") : ChessI18n.t(saved + " ván đấu", saved + " games"),
                () -> {
                    GameReview.deleteSavedReviews();
                    render();
                }));
        }
        list.addView(StudioComponents.caption(this, t, stockfish
            ? ChessI18n.t(
                "Ván cờ phân tích bằng Stockfish cục bộ hoặc máy chủ Lichess sẽ được lưu lại trên máy để mở tức thì lần sau. Chọn độ sâu cao hơn sẽ phân tích lại.",
                "A game you review with Local Stockfish or Lichess's servers is saved on this phone and opens straight away the next time. Choosing a deeper depth than it was saved with analyses it again.")
            : ChessI18n.t(
                "Ván cờ phân tích bằng máy chủ Lichess sẽ được lưu lại trên máy để mở tức thì lần sau.",
                "A game you review with Lichess's servers is saved on this phone and opens straight away the next time.")));
    }

    private void lichessMethodChoice() {
        StudioThemeEngine.Tokens t = tokens;
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Phân tích bằng Lichess", "Analyze with Lichess"), t.accent, t.accentSecondary, null));
        boolean board = GameReview.LICHESS_BOARD.equals(GameReview.lichessMethod());
        list.addView(StudioComponents.segmentedControl(this, t, new String[]{
                ChessI18n.t("Máy chủ Lichess", "Lichess's servers"),
                ChessI18n.t("Bàn phân tích", "Analysis board")
            }, board ? 1 : 0,
            index -> {
                GameReview.setLichessMethod(index == 1 ? GameReview.LICHESS_BOARD : GameReview.LICHESS_SERVERS);
                render();
            }), StudioComponents.cardParams(this, t, 2));
        list.addView(StudioComponents.caption(this, t, board
            ? ChessI18n.t(
                "Ván cờ được gửi sang Lichess (không cần đăng nhập) và mở trên bàn phân tích Lichess ngay trong ứng dụng.",
                "Your game is imported to Lichess (no account needed) and opens on Lichess's own analysis board inside the app, where Lichess's engine looks at it in your phone's browser.")
            : ChessI18n.t(
                "Máy chủ Lichess phân tích cho tài khoản Lichess của bạn và hiển thị ngay trong giao diện Game Review gốc (tối đa 40 ván/ngày).",
                "Lichess's servers analyse your game for your Lichess account and the review shows in chess.com's own screen. You log in to Lichess once. Lichess allows 40 analyses a day.")));
    }

    private void reviewDepthChoice() {
        StudioThemeEngine.Tokens t = tokens;
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Độ sâu Stockfish cục bộ", "Local Stockfish depth"), t.accent, t.accentSecondary, null));
        int depth = GameReview.reviewDepthIndex();
        String[] depthLabels = {
            ChessI18n.t("Nhanh", "Fast"),
            ChessI18n.t("Tiêu chuẩn", "Standard"),
            ChessI18n.t("Sâu", "Deep"),
            ChessI18n.t("Tối đa", "Maximum")
        };
        list.addView(StudioComponents.segmentedControl(this, t, depthLabels, depth, idx -> {
            GameReview.setReviewDepthIndex(idx);
            render();
        }), StudioComponents.cardParams(this, t, 2));
        String[] meaning = {
            ChessI18n.t("Nhanh nhất: 100.000 thế cờ mỗi nước.", "The quickest: 100,000 positions a move."),
            ChessI18n.t("300.000 thế cờ mỗi nước, tương đương chuẩn tự động của Lichess.", "300,000 positions a move, as Lichess's own automatic analysis."),
            ChessI18n.t("1.000.000 thế cờ mỗi nước, khớp số liệu Lichess Server (lâu gấp ~3 lần Tiêu chuẩn).", "1,000,000 positions a move, matching Lichess server analysis. About three times as long as Standard."),
            ChessI18n.t("5.000.000 thế cờ mỗi nước — sâu nhất (lâu gấp ~5 lần Sâu).", "5,000,000 positions a move, the most. About five times as long as Deep."),
        };
        list.addView(StudioComponents.caption(this, t, meaning[depth] + " " + ChessI18n.t(
            "Stockfish cục bộ chạy hoàn toàn ngoại tuyến ngay trên điện thoại của bạn.",
            "Local Stockfish works offline on this phone. It judges moves the Lichess way and marks the rest Best, Excellent or Good, as chess.com does.")));
    }

    private void renderPuzzles() {
        StudioThemeEngine.Tokens t = tokens;
        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Elo bài tập của bạn", "Your rating"), t.accent, t.accentSecondary, "Glicko-2"));
        LinearLayout rating = StudioComponents.card(this, t);
        list.addView(rating, StudioComponents.cardParams(this, t, 2));
        TextView value = StudioComponents.text(this, LichessPuzzles.ratingText(), 34f, t.accent, true);
        value.setPadding(dp(16), dp(14), dp(16), 0);
        rating.addView(value);
        TextView record = StudioComponents.text(this,
            ChessI18n.t(
                LichessPuzzles.solvedCount() + " đúng, " + LichessPuzzles.failedCount() + " sai",
                LichessPuzzles.solvedCount() + " solved, " + LichessPuzzles.failedCount() + " failed"),
            13f, t.textSecondary, false);
        record.setPadding(dp(16), dp(2), dp(16), dp(12));
        rating.addView(record);
        rating.addView(StudioComponents.divider(this, t, 16));
        rating.addView(actionRow(
            ChessI18n.t("Đặt lại Elo bài tập", "Reset rating"),
            ChessI18n.t("Bắt đầu lại từ 1500 như tài khoản Lichess mới.", "Start over from 1500 and let it settle again, as on a new Lichess account."),
            () -> {
                LichessPuzzles.resetRating();
                render();
            }));

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Độ khó bài tập", "Puzzles"), t.accent, t.accentSecondary, null));
        int target = LichessPuzzles.targetRating();
        list.addView(StudioComponents.segmentedControl(this, t, new String[]{
                ChessI18n.t("Theo Elo của tôi", "Match my rating"),
                ChessI18n.t("Tự chọn mức Elo", "Choose a rating")
            }, target > 0 ? 1 : 0,
            index -> {
                LichessPuzzles.setTargetRating(index == 1 ? Math.max(target, LichessPuzzles.rating()) : 0);
                render();
            }), StudioComponents.cardParams(this, t, 2));
        if (target > 0) list.addView(ratingSlider(target), StudioComponents.cardParams(this, t, 8));

        list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Kho bài tập ngoại tuyến", "Offline puzzles"), t.accent, t.accentSecondary, "CC0"));
        list.addView(offlinePuzzles(), StudioComponents.cardParams(this, t, 2));
        list.addView(StudioComponents.caption(this, t, ChessI18n.t(
            "Bài tập lấy từ kho nguồn mở Lichess CC0 và giải ngoại tuyến ngay trên bàn cờ gốc. Điểm Elo (Glicko-2) tính hoàn toàn trên máy, không gửi gì về Chess.com.",
            "Puzzles come from Lichess's open puzzle database and are solved offline in chess.com's own puzzle screen. Your rating is worked out on this phone (Glicko-2); nothing is sent to chess.com.")));
    }

    private LinearLayout offlinePuzzles() {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout offline = StudioComponents.card(this, t);
        Integer progress = LichessPuzzles.downloadProgress();
        boolean deleting = LichessPuzzles.deleting();
        if (deleting) progress = -1;
        int[] counts = progress == null ? LichessPuzzles.counts(pollRender) : null;
        String status = deleting ? ChessI18n.t("Đang xóa…", "Deleting…")
            : progress != null ? ChessI18n.t("Đang tải xuống…", "Downloading…") + (progress >= 0 ? " " + progress + "%" : "")
            : counts == null ? ChessI18n.t("Đang đếm số bài tập trên máy…", "Counting the puzzles on this phone…")
            : counts[0] == 0 ? ChessI18n.t("Chưa tải gói bài tập nào", "None on this phone yet")
            : String.format(Locale.ROOT,
                ChessI18n.t("%,d bài tập trên máy, %,d bài đã giải", "%,d puzzles on this phone, %,d solved"),
                counts[0], counts[1]);
        TextView statusText = StudioComponents.text(this, status, 15f, t.textPrimary, true);
        statusText.setPadding(dp(16), dp(14), dp(16), dp(14));
        offline.addView(statusText);
        if (progress != null) {
            ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setIndeterminate(progress < 0);
            bar.setMax(100);
            bar.setProgress(Math.max(0, progress));
            bar.setProgressTintList(ColorStateList.valueOf(t.accent));
            bar.setIndeterminateTintList(ColorStateList.valueOf(t.accent));
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            barParams.setMargins(dp(16), 0, dp(16), dp(14));
            offline.addView(bar, barParams);
            list.postDelayed(pollRender, 500);
        } else {
            String[] names = LichessPuzzles.packNames();
            String[] sizes = LichessPuzzles.packSizes();
            for (int i = 0; i < names.length; i++) {
                int pack = i;
                offline.addView(StudioComponents.divider(this, t, 16));
                offline.addView(actionRow(
                    ChessI18n.t("Tải gói bài tập " + names[i], "Download " + names[i] + " puzzles"),
                    sizes[i], () -> {
                        LichessPuzzles.download(pack);
                        render();
                    }));
            }
            if (counts != null && counts[0] > 0) {
                offline.addView(StudioComponents.divider(this, t, 16));
                offline.addView(actionRow(
                    ChessI18n.t("Xóa kho bài tập", "Delete puzzles"),
                    ChessI18n.t("Giải phóng dung lượng; Elo của bạn vẫn được giữ nguyên.", "Frees the space; your rating stays."),
                    () -> {
                        LichessPuzzles.deletePuzzles(pollRender);
                        render();
                    }));
            }
        }
        return offline;
    }

    // ---- Redesigned Premium Welcome Wizard ----

    private List<String> welcomeSteps() {
        List<String> steps = new ArrayList<>();
        steps.add(WELCOME_THANKS);
        if (Features.gameReviewPatched()) steps.add(WELCOME_REVIEWS);
        if (Features.lichessPuzzlesPatched()) steps.add(WELCOME_PUZZLES);
        return steps;
    }

    private void renderWelcome() {
        StudioThemeEngine.Tokens t = tokens;
        List<String> steps = welcomeSteps();
        welcomeStep = Math.max(0, Math.min(welcomeStep, steps.size() - 1));
        String step = steps.get(welcomeStep);
        if (steps.size() > 1) list.addView(stepDots(steps.size(), welcomeStep));
        if (WELCOME_THANKS.equals(step)) {
            LinearLayout hero = StudioComponents.heroCard(this, t);
            hero.setPadding(dp(22), dp(20), dp(22), dp(20));
            int onHero = t.headerGradient ? Color.WHITE : t.textPrimary;
            int onHeroSub = t.headerGradient ? 0xE0FFFFFF : t.textSecondary;
            try {
                FrameLayout iconFrame = new FrameLayout(this);
                iconFrame.setBackground(StudioComponents.roundedRect(
                    0x24FFFFFF, dp(16), Math.max(1, dp(1)), 0x48FFFFFF));
                iconFrame.setPadding(dp(5), dp(5), dp(5), dp(5));
                iconFrame.setClipToOutline(true);
                ImageView appIcon = new ImageView(this);
                appIcon.setImageDrawable(getPackageManager().getApplicationIcon(getApplicationInfo()));
                iconFrame.addView(appIcon, new FrameLayout.LayoutParams(dp(54), dp(54)));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(64), dp(64));
                params.bottomMargin = dp(14);
                hero.addView(iconFrame, params);
            } catch (Throwable ignored) {}
            hero.addView(StudioComponents.text(this, ChessI18n.t("Chào mừng đến Chess X0R!", "Thanks for patching!"), 24f, onHero, true));
            TextView intro = StudioComponents.text(this, ChessI18n.t(
                "Chess X0R Studio v2 đã sẵn sàng với 10 bộ chủ đề, phân tích Stockfish 19 hậu-ván, 6 gói âm thanh và bảo vệ Fair-Play tuyệt đối.",
                "Chess X0R Studio v2 is ready with 10 themes, post-game Stockfish 19, 6 sound packs, and strict Fair-Play guarantees."
            ), 14.5f, onHeroSub, false);
            intro.setPadding(0, dp(8), 0, 0);
            intro.setLineSpacing(dp(2), 1f);
            hero.addView(intro);

            // Highlight pill strip inside welcome hero
            HorizontalScrollView hScroll = new HorizontalScrollView(this);
            hScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout hRow = new LinearLayout(this);
            hRow.setOrientation(LinearLayout.HORIZONTAL);
            hRow.setPadding(0, dp(14), 0, 0);
            String[] tags = {
                "Stockfish 19",
                ChessI18n.t("10 Bộ chủ đề", "10 Themes"),
                ChessI18n.t("6 Bộ âm thanh", "6 Sound Packs"),
                "100% Fair-Play"
            };
            for (int i = 0; i < tags.length; i++) {
                if (i > 0) hRow.addView(new View(this), new LinearLayout.LayoutParams(dp(8), 1));
                hRow.addView(StudioComponents.badgePill(this, tags[i],
                    t.headerGradient ? 0x2EFFFFFF : t.accentContainer,
                    t.headerGradient ? Color.WHITE : t.accent));
            }
            hScroll.addView(hRow);
            hero.addView(hScroll);
            list.addView(hero, StudioComponents.cardParams(this, t, 14));

            list.addView(noteCard(ChessI18n.t(
                "Mọi tính năng đều nằm tại Thêm nữa → Chess X0R để bạn bật/tắt, ghim yêu thích và tinh chỉnh giao diện theo ý thích.",
                "Everything lives in More → Chess X0R, where you can toggle features, pin favorites, and personalize your Studio theme.")),
                StudioComponents.cardParams(this, t, 12));
            if (steps.size() > 1) {
                list.addView(StudioComponents.caption(this, t, ChessI18n.t(
                    "Trước tiên, hãy chọn nhanh vài thiết lập.", "First, a couple of quick choices.")));
            }
        } else if (WELCOME_REVIEWS.equals(step)) {
            if (GameReview.lichessMethod() == null) GameReview.setLichessMethod(GameReview.LICHESS_SERVERS);
            list.addView(headline(ChessI18n.t("Phân tích ván đấu", "Game reviews")));
            if (Features.stockfishPatched()) {
                list.addView(lead(ChessI18n.t(
                    "Mỗi khi bấm Game Review, bạn có thể chọn phân tích bằng Chess.com, Stockfish 19 cục bộ (ngoại tuyến) hoặc Lichess (trực tuyến).",
                    "Game Review asks who reviews each game: chess.com, Local Stockfish on this phone (offline) or Lichess (online). Local Stockfish and Lichess judge moves the Lichess way.")));
                reviewDepthChoice();
            } else {
                list.addView(lead(ChessI18n.t(
                    "Mỗi khi bấm Game Review, bạn có thể chọn phân tích bằng Chess.com hoặc Lichess (trực tuyến).",
                    "Game Review asks who reviews each game: chess.com or Lichess (online). Lichess's reviews show in chess.com's own screen.")));
            }
            lichessMethodChoice();
            list.addView(StudioComponents.caption(this, t, ChessI18n.t(
                "Bạn có thể đổi lại bất cứ lúc nào tại Thêm nữa → Chess X0R → Phân tích ván đấu.",
                "You can change these any time in More → Chess X0R → Game Review.")));
        } else {
            list.addView(headline(ChessI18n.t("Bài tập Lichess ngoại tuyến", "Lichess puzzles")));
            list.addView(lead(ChessI18n.t(
                "Giải kho bài tập Lichess hoàn toàn ngoại tuyến ngay trên bàn cờ gốc với Elo tính riêng trên máy. Bạn có thể tải ngay hoặc bỏ qua.",
                "Puzzles from Lichess are solved offline in chess.com's own puzzle screen, with a rating worked out on this phone. Download some now? You can also skip this.")));
            list.addView(StudioComponents.sectionHeader(this, t, ChessI18n.t("Kho bài tập ngoại tuyến", "Offline puzzles"), t.accent, t.accentSecondary, "CC0"));
            list.addView(offlinePuzzles(), StudioComponents.cardParams(this, t, 2));
            list.addView(StudioComponents.caption(this, t, ChessI18n.t(
                "Bạn có thể tải thêm hoặc xóa bất cứ lúc nào tại Thêm nữa → Chess X0R → Bài tập Lichess.",
                "You can download more or delete them any time in More → Chess X0R → Lichess Puzzles.")));
        }
        boolean last = welcomeStep == steps.size() - 1;
        welcomeButton.setText(last ? ChessI18n.t("Hoàn tất", "Done") : ChessI18n.t("Tiếp tục", "Next"));
        welcomeButton.setOnClickListener(view -> {
            StudioComponents.hapticTap(view, t);
            if (last) {
                finish();
            } else {
                welcomeStep++;
                pendingRestoreScrollY = 0;
                if (scroll != null) scroll.scrollTo(0, 0);
                render();
            }
        });
    }

    /** Modern pill progress indicators (visible in Flat mode too!). */
    private View stepDots(int count, int current) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, dp(10), 0, dp(2));
        int inactiveDot = StudioThemeEngine.withAlpha(t.textMuted, 0x55);
        for (int i = 0; i < count; i++) {
            boolean active = i == current;
            View dot = new View(this);
            dot.setBackground(active
                ? StudioComponents.gradientRect(t.pillGradStart, t.pillGradEnd, dp(4), 0, 0)
                : StudioComponents.roundedRect(inactiveDot, dp(4), 0, 0));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(active ? 26 : 8), dp(8));
            params.setMargins(dp(4), 0, dp(4), 0);
            row.addView(dot, params);
        }
        return row;
    }

    private TextView headline(String value) {
        TextView headline = StudioComponents.text(this, value, 26f, tokens.textPrimary, true);
        headline.setPadding(dp(22), dp(16), dp(22), dp(4));
        return headline;
    }

    private TextView lead(String value) {
        TextView lead = StudioComponents.text(this, value, 15f, tokens.textSecondary, false);
        lead.setPadding(dp(22), dp(6), dp(22), dp(4));
        lead.setLineSpacing(dp(2), 1f);
        return lead;
    }

    private View ratingSlider(int rating) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout row = StudioComponents.card(this, t);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        String labelStr = ChessI18n.t("Bài tập quanh mức Elo", "Target Puzzle Rating");
        top.addView(StudioComponents.text(this, labelStr, 14.5f, t.textPrimary, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pill = StudioComponents.badgePill(this, String.valueOf(rating), t.accentContainer, t.accent);
        top.addView(pill);
        row.addView(top);
        SeekBar slider = new SeekBar(this);
        slider.setContentDescription(labelStr);
        slider.setMax((3000 - 400) / 25);
        slider.setProgress((Math.max(400, Math.min(3000, rating)) - 400) / 25);
        slider.setProgressTintList(ColorStateList.valueOf(t.accent));
        slider.setThumbTintList(ColorStateList.valueOf(t.accent));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                pill.setText(String.valueOf(400 + value * 25));
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {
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
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(t.rowPadV()), dp(16), dp(t.rowPadV()));
        row.setMinimumHeight(dp(56));
        row.setBackground(StudioComponents.rowRipple(t));
        LinearLayout txts = new LinearLayout(this);
        txts.setOrientation(LinearLayout.VERTICAL);
        txts.addView(StudioComponents.text(this, title, 15f, t.accent, true));
        if (summary != null) {
            TextView detail = StudioComponents.text(this, summary, 12.5f, t.textSecondary, false);
            detail.setPadding(0, dp(2), 0, 0);
            txts.addView(detail);
        }
        row.addView(txts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chev = new ImageView(this);
        chev.setImageDrawable(StudioIcons.create(StudioIcons.IC_CHEVRON_RIGHT, t.accent));
        row.addView(chev, new LinearLayout.LayoutParams(dp(18), dp(18)));
        row.setOnClickListener(view -> {
            StudioComponents.hapticTap(view, t);
            action.run();
        });
        return row;
    }

    private View boardPreview(int dark, int light) {
        return new View(this) {
            private final Paint paint = new Paint();
            private final Path clip = new Path();
            private final RectF bounds = new RectF();
            @Override protected void onDraw(Canvas canvas) {
                float size = Math.min(getWidth() / 8f, getHeight() / 2f);
                float left = (getWidth() - size * 8) / 2;
                bounds.set(left, 0, left + size * 8, size * 2);
                clip.reset();
                clip.addRoundRect(bounds, dp(8), dp(8), Path.Direction.CW);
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

    private View miniBoard(int dark, int light, boolean selected) {
        int ringColor = tokens.accent;
        return new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path clip = new Path();
            private final RectF bounds = new RectF();
            @Override protected void onDraw(Canvas canvas) {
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
                    paint.setColor(ringColor);
                    bounds.inset(-ring, -ring);
                    canvas.drawRoundRect(bounds, dp(8), dp(8), paint);
                }
            }
        };
    }

    private View dot(int color, boolean selected) {
        int ringCol = tokens.textPrimary;
        return new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path check = new Path();
            @Override protected void onDraw(Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float radius = Math.min(getWidth(), getHeight()) / 2f - dp(3);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(color | 0xFF000000);
                canvas.drawCircle(cx, cy, selected ? radius - dp(4) : radius, paint);
                if (!selected) return;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2.5f));
                paint.setColor(ringCol);
                canvas.drawCircle(cx, cy, radius, paint);
                float s = radius * 0.32f;
                check.reset();
                check.moveTo(cx - s, cy);
                check.lineTo(cx - s * 0.25f, cy + s * 0.75f);
                check.lineTo(cx + s * 1.1f, cy - s * 0.7f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(StudioThemeEngine.contrastInk(color));
                canvas.drawPath(check, paint);
            }
        };
    }

    private View accentPreview(int color) {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int[] ladder = Accent.ladder(color);

        TextView button = StudioComponents.text(this, ChessI18n.t("Chơi", "Play"), 17f, StudioThemeEngine.contrastInk(color), true);
        button.setGravity(Gravity.CENTER);
        GradientDrawable edge = new GradientDrawable();
        edge.setColor(ladder[7]);
        edge.setCornerRadius(dp(12));
        GradientDrawable face = new GradientDrawable();
        face.setColor(color | 0xFF000000);
        face.setCornerRadius(dp(12));
        LayerDrawable shape = new LayerDrawable(new Drawable[] {edge, face});
        shape.setLayerInset(1, 0, 0, 0, dp(4));
        button.setBackground(shape);
        button.setPadding(dp(28), dp(10), dp(28), dp(14));
        row.addView(button);

        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setGravity(Gravity.END);
        int readableColor = tokens.isLight ? StudioThemeEngine.ensureLightBgContrast(color) : (color | 0xFF000000);
        TextView link = StudioComponents.text(this, ChessI18n.t("Nước tốt nhất", "Best move"), 15f, readableColor, true);
        side.addView(link, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView hexTag = StudioComponents.badgePill(this, String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF),
            StudioThemeEngine.withAlpha(readableColor, 0x24), readableColor);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.topMargin = dp(6);
        side.addView(hexTag, hLp);
        row.addView(side, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        column.addView(row);

        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable rounded = new GradientDrawable();
        rounded.setCornerRadius(dp(10));
        rounded.setColor(Color.TRANSPARENT);
        strip.setBackground(rounded);
        strip.setClipToOutline(true);
        for (int shade : ladder) {
            View swatch = new View(this);
            swatch.setBackgroundColor(shade);
            strip.addView(swatch, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        LinearLayout.LayoutParams stripParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(22));
        stripParams.topMargin = dp(16);
        column.addView(strip, stripParams);
        return column;
    }

    private LinearLayout texts(String title, String summary) {
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(StudioComponents.text(this, title, 14.5f, tokens.textPrimary, true));
        if (summary != null) {
            TextView detail = StudioComponents.text(this, summary, 12f, tokens.textSecondary, false);
            detail.setPadding(0, dp(2), 0, 0);
            detail.setLineSpacing(dp(1.5f), 1f);
            texts.addView(detail);
        }
        return texts;
    }

    private View switchRow(String title, String summary, boolean checked, StudioComponents.OnToggle onChecked) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(t.rowPadV()), dp(14), dp(t.rowPadV()));
        row.setMinimumHeight(dp(56));
        row.setBackground(StudioComponents.rowRipple(t));
        row.addView(texts(title, summary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        StudioComponents.StudioSwitch toggle = new StudioComponents.StudioSwitch(this, t, checked, onChecked);
        toggle.setContentDescription(title);
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchParams.setMarginStart(dp(12));
        row.addView(toggle, switchParams);
        row.setOnClickListener(view -> toggle.toggle());
        return row;
    }

    private View reorderRow(String title, boolean checked, StudioComponents.OnToggle onChecked, Runnable up, Runnable down) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(6), dp(8), dp(6));
        row.setMinimumHeight(dp(54));

        TextView label = StudioComponents.text(this, title, 15f, checked ? t.textPrimary : t.textMuted, checked);
        StudioComponents.StudioSwitch toggle = new StudioComponents.StudioSwitch(this, t, checked, isChecked -> {
            label.setTextColor(isChecked ? t.textPrimary : t.textMuted);
            onChecked.onChanged(isChecked);
        });
        toggle.setContentDescription(title);
        row.addView(toggle);

        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.setMarginStart(dp(12));
        row.addView(label, labelParams);
        label.setOnClickListener(view -> toggle.toggle());

        row.addView(arrow(true, up));
        row.addView(arrow(false, down));
        return row;
    }

    private View colorRow(String title, int color, ColorPicker.Listener onColor) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        row.setMinimumHeight(dp(56));
        row.setBackground(StudioComponents.rowRipple(t));
        View box = new View(this);
        box.setBackground(StudioComponents.roundedRect(color | 0xFF000000, dp(8), Math.max(1, dp(1)), t.border));
        row.addView(box, new LinearLayout.LayoutParams(dp(28), dp(28)));
        TextView label = StudioComponents.text(this, title, 15f, t.textPrimary, true);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.setMarginStart(dp(14));
        row.addView(label, labelParams);
        row.addView(StudioComponents.badgePill(this, String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF), t.cardElevated, t.textSecondary));
        row.setOnClickListener(view -> {
            StudioComponents.hapticTap(view, t);
            ColorPicker.show(this, title, color, picked -> {
                onColor.onColor(picked);
                render();
            });
        });
        return row;
    }

    private View choice(View swatch, int sizeDp, String name, boolean selected, Runnable onClick) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);
        cell.setPadding(dp(4), dp(10), dp(4), dp(8));
        cell.setBackground(StudioComponents.rowRipple(t));
        cell.addView(swatch, new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        TextView label = StudioComponents.text(this, name, 12f, selected ? t.accent : t.textSecondary, selected);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        label.setPadding(0, dp(4), 0, 0);
        cell.addView(label, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        cell.setOnClickListener(view -> {
            StudioComponents.hapticTap(view, t);
            onClick.run();
        });
        return cell;
    }

    private LinearLayout grid(int columns, List<View> cells) {
        LinearLayout grid = StudioComponents.card(this, tokens);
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
        for (int i = cells.size() % columns; i > 0 && i < columns; i++) {
            row.addView(new View(this), new LinearLayout.LayoutParams(0, 0, 1f));
        }
        return grid;
    }

    private View arrow(boolean up, Runnable action) {
        StudioThemeEngine.Tokens t = tokens;
        int color = action == null ? StudioThemeEngine.withAlpha(t.textMuted, 0x44) : t.textPrimary;
        TextView tv = StudioComponents.text(this, up ? "▲" : "▼", 14f, color, true);
        tv.setGravity(Gravity.CENTER);
        tv.setContentDescription(up ? ChessI18n.t("Đưa lên", "Move up") : ChessI18n.t("Đưa xuống", "Move down"));
        tv.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        if (action != null) {
            tv.setBackground(StudioComponents.rowRipple(t));
            tv.setOnClickListener(view -> {
                StudioComponents.hapticTap(view, t);
                action.run();
            });
        }
        return tv;
    }

    private View restartBar(int railWidth) {
        FrameLayout wrap = new FrameLayout(this);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(12), dp(10));
        restartText = StudioComponents.text(this,
            ChessI18n.t("Khởi động lại để áp dụng thay đổi", "Restart the app to apply your changes"),
            13.5f, tokens.textPrimary, true);
        row.addView(restartText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        restartButton = StudioComponents.text(this, ChessI18n.t("Khởi động lại", "Restart"), 14f, tokens.onPillGrad, true);
        restartButton.setPadding(dp(16), dp(9), dp(16), dp(9));
        restartButton.setOnClickListener(view -> restartApp());
        row.addView(restartButton);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(railWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        wrap.addView(row, lp);
        return wrap;
    }

    private LinearLayout toolbar(String titleText) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_HORIZONTAL);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setMinimumHeight(dp(56));
        content.setPadding(dp(8), dp(4), dp(10), dp(4));

        // 48x48dp accessible Back button
        backWrap = new FrameLayout(this);
        backWrap.setBackground(StudioComponents.ripple(t, null, dp(24)));
        backWrap.setContentDescription(ChessI18n.t("Quay lại", "Back"));
        backIconView = new ImageView(this);
        backIconView.setImageDrawable(StudioIcons.create(StudioIcons.IC_BACK, t.textPrimary));
        backWrap.addView(backIconView, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        backWrap.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, tokens);
            goBack();
        });
        content.addView(backWrap, new LinearLayout.LayoutParams(dp(48), dp(48)));

        toolbarTitle = StudioComponents.text(this, titleText, page == null ? 21f : 19f, t.textPrimary, true);
        toolbarTitle.setPadding(dp(6), dp(6), dp(8), dp(6));
        toolbarTitle.setSingleLine(true);
        content.addView(toolbarTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (page == null) {
            themeWrap = new FrameLayout(this);
            themeWrap.setBackground(StudioComponents.ripple(t,
                StudioComponents.roundedRect(t.accentContainer, dp(14), Math.max(1, dp(1)), t.accentBorder), dp(14)));
            themeWrap.setContentDescription(ChessI18n.t("Giao diện Studio", "Studio Appearance"));
            themeIconView = new ImageView(this);
            themeIconView.setImageDrawable(StudioIcons.create(StudioIcons.IC_PALETTE, t.accent));
            themeWrap.addView(themeIconView, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
            themeWrap.setOnClickListener(v -> {
                StudioComponents.hapticTap(v, tokens);
                open(Features.PAGE_STUDIO_THEME);
            });
            LinearLayout.LayoutParams thLp = new LinearLayout.LayoutParams(dp(44), dp(44));
            thLp.setMarginEnd(dp(8));
            content.addView(themeWrap, thLp);

            infoWrap = new FrameLayout(this);
            infoWrap.setBackground(StudioComponents.ripple(t,
                StudioComponents.roundedRect(t.card, dp(14), Math.max(1, dp(1)), t.border), dp(14)));
            infoWrap.setContentDescription(ChessI18n.t("Thông tin", "About"));
            infoIconView = new ImageView(this);
            infoIconView.setImageDrawable(StudioIcons.create(StudioIcons.IC_INFO, t.textPrimary));
            infoWrap.addView(infoIconView, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
            infoWrap.setOnClickListener(v -> {
                StudioComponents.hapticTap(v, tokens);
                open(Features.PAGE_ABOUT);
            });
            content.addView(infoWrap, new LinearLayout.LayoutParams(dp(44), dp(44)));
        }

        toolbar.addView(content, new LinearLayout.LayoutParams(contentRailWidthPx(),
            ViewGroup.LayoutParams.WRAP_CONTENT));
        return toolbar;
    }

    private View noteCard(String value) {
        StudioThemeEngine.Tokens t = tokens;
        LinearLayout card = StudioComponents.card(this, t);
        card.setBackground(StudioComponents.roundedRect(t.accentContainer, dp(t.cornerDp), Math.max(1, dp(1)), t.accentBorder));
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView body = StudioComponents.text(this, value, 13.5f, t.textPrimary, false);
        body.setLineSpacing(dp(2), 1f);
        card.addView(body);
        return card;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
