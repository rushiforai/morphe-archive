package app.showshin.extension.chesscom.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.UiKit;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.account.AccountSwitcher;
import app.showshin.extension.chesscom.account.AccountVault;
import app.showshin.extension.chesscom.arcade.Arcade;
import app.showshin.extension.chesscom.arcade.ArcadePreview;
import app.showshin.extension.chesscom.arrows.Arrows;
import app.showshin.extension.chesscom.board.BoardColors;
import app.showshin.extension.chesscom.board.MoveDots;
import app.showshin.extension.chesscom.board.MoveHighlights;
import app.showshin.extension.chesscom.discord.DiscordAuth;
import app.showshin.extension.chesscom.discord.DiscordPresence;
import app.showshin.extension.chesscom.discord.DiscordSettings;
import app.showshin.extension.chesscom.gamereview.GameReview;
import app.showshin.extension.chesscom.gamereview.ReviewChooser;
import app.showshin.extension.chesscom.home.HomeLayout;
import app.showshin.extension.chesscom.home.HomeTabs;
import app.showshin.extension.chesscom.lichesspuzzle.LichessPuzzles;
import app.showshin.extension.chesscom.logs.AppLog;
import app.showshin.extension.chesscom.logs.LogsActivity;
import app.showshin.extension.chesscom.misc.FlagSecure;
import app.showshin.extension.chesscom.stockfish.Analysis;
import app.showshin.extension.chesscom.stockfish.BridgeBenchmark;
import app.showshin.extension.chesscom.stockfish.BridgeDiscovery;
import app.showshin.extension.chesscom.stockfish.BridgeSettings;
import app.showshin.extension.chesscom.stockfish.NetEngine;
import app.showshin.extension.chesscom.theme.Accent;

/**
 * Showshin's Patches screens in the Chess Studio design language (Bento Command main hub +
 * unified subpages, Welcome onboarding with Give a star, and Chess Studio sheets). Works inside
 * both {@link MorpheSettingsActivity} and {@link SettingsDialog} (root mount).
 */
public final class SettingsScreen extends ContextWrapper {
    private static final String TITLE = "Showshin's Patches";
    private static final String REPORT_BRILLIANT =
        UiKit.REPO_URL + "/issues/new?title=Wrong%20Brilliant%20mark&body=Game%3A%20%0AMove%3A%20%0AWhat%20chess.com%20says%3A%20%0A";
    private static final String ISSUES_URL = UiKit.REPO_URL + "/issues/new";
    private static final List<String> NEED_RESTART = Arrays.asList(
        Features.ACCENT, Features.AMOLED, Features.NO_ADS, Features.CUSTOM_TABS, Features.LOGS, Features.DISABLE_TELEMETRY);

    private static final String GRP_ADV_REVIEW = "Advanced analysis";
    private static final String GRP_LOOK = "Board & Look";
    private static final String GRP_PLAY = "Play & Unlocks";
    private static final String GRP_PRIVACY = "Clean & Privacy";
    private static final String GRP_SUPPORT = "Connect & Support";

    private static final String[][] GROUP_DEFS = {
        {GRP_ADV_REVIEW, Features.GREAT_MOVES, Features.COMPUTER_REVIEW, Features.NETWORK_SCAN},
        {GRP_LOOK, Features.AMOLED, Features.THEME_UNLOCK, Features.ARCADE, Features.ARROWS, Features.ARROWS_REVIEWS,
            Features.COORDINATES, Features.CUSTOM_HOME, Features.CUSTOM_TABS},
        {GRP_PLAY, Features.PREMIUM_UNLOCK, Features.BOT_UNLOCK, Features.UNLIMITED_COACH,
            Features.SHORT_TIME_CONTROLS},
        {GRP_PRIVACY, Features.NO_ADS, Features.HIDE_PREMIUM, Features.LIMIT_TOASTS,
            Features.NO_RATING_PROMPTS, Features.DISABLE_TELEMETRY, Features.DISABLE_FLAG_SECURE},
        {GRP_SUPPORT, Features.ACCOUNT_SWITCHER, Features.DISCORD, Features.LOGS},
    };

    private static final Set<String> HERO_IDS = new HashSet<>(Arrays.asList(
        Features.GAME_REVIEW, Features.LICHESS_PUZZLES,
        Features.BOARD_COLORS, Features.ACCENT, Features.STOCKFISH));

    /** Remembers which collapsible groups are open across re-renders in the same process. */
    private static final Set<String> openGroups = new HashSet<>(Arrays.asList(GRP_ADV_REVIEW, GRP_SUPPORT));
    private static boolean restartPending;

    private final Handler main = new Handler(Looper.getMainLooper());
    private Window window;
    private Runnable close;
    private boolean closed;
    private Thread computerWorker;
    private boolean benchmarkingComputer;
    private BridgeBenchmark.Report lastBenchmark;
    private String lastBenchmarkError;
    private Boolean lastPingOk;
    private String lastPingMessage;
    private boolean scanningNetwork;
    private BridgeDiscovery.Result lastScanResult;
    private int lastScanPort;
    private int topInset;

    private int accent;
    private String page;
    private LinearLayout root, bar, list;
    private View sparkleWrap;
    private TextView titleView, subtitleView, langPill;
    private View restartBar;
    private TextView restartMessage, restartButton;
    private int welcomeStep;
    private LinearLayout welcomeBar;
    private TextView welcomeButton;
    private static final String WELCOME_THANKS = "thanks", WELCOME_REVIEWS = "reviews", WELCOME_PUZZLES = "puzzles";

    interface Pages {
        void open(String page);
    }

    private Pages pages;

    SettingsScreen(Context base) {
        super(base);
    }

    void window(Window window) { this.window = window; }
    void onClose(Runnable close) { this.close = close; }
    void pages(Pages pages) { this.pages = pages; }
    int welcomeStep() { return welcomeStep; }

    void resume() { render(); }
    void pause() {}

    void destroy() {
        closed = true;
        if (computerWorker != null) computerWorker.interrupt();
    }

    View create(String startPage, int startWelcomeStep) {
        page = startPage;
        welcomeStep = startWelcomeStep;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        bar = buildToolbar();
        root.addView(bar, matchWrap());

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 0, 0, dp(20));
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        welcomeBar = new LinearLayout(this);
        welcomeBar.setPadding(dp(16), dp(10), dp(16), dp(14));
        root.addView(welcomeBar, matchWrap());

        restartBar = buildRestartBar();
        root.addView(restartBar, matchWrap());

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
            topInset = top;
            applyTopInset();
            root.setPadding(0, 0, 0, bottom);
            return insets;
        });
        render();
        return root;
    }

    private void applyTopInset() {
        if (bar == null || list == null) return;
        boolean isWelcome = Features.PAGE_WELCOME.equals(page);
        bar.setPadding(dp(14), topInset + dp(10), dp(14), dp(10));
        list.setPadding(0, isWelcome ? topInset + dp(8) : 0, 0, dp(28));
    }

    boolean goBack() {
        if (Features.PAGE_WELCOME.equals(page) && welcomeStep > 0) {
            welcomeStep--;
            render();
            return true;
        }
        return false;
    }

    private String title() {
        if (Features.PAGE_HOME.equals(page)) return Strings.t("Home screen");
        if (Features.PAGE_TABS.equals(page)) return Strings.t("Bottom bar");
        if (Features.PAGE_BOARD_COLORS.equals(page)) return Strings.t("Board colors");
        if (Features.PAGE_ARCADE.equals(page)) return Strings.t("Arcade animations");
        if (Features.PAGE_ACCENT.equals(page)) return Strings.t("Accent color");
        if (Features.PAGE_STOCKFISH.equals(page)) return Strings.t("Stockfish analysis");
        if (Features.PAGE_PUZZLES.equals(page)) return Strings.t("Lichess Puzzles");
        if (Features.PAGE_GAME_REVIEW.equals(page)) return Strings.t("Game Review");
        if (Features.PAGE_COMPUTER_REVIEW.equals(page)) return Strings.t("Game Review on your computer");
        if (Features.PAGE_NETWORK_SCAN.equals(page)) return Strings.t("Find the computer");
        if (Features.PAGE_GREAT_MOVES.equals(page)) return Strings.t("Great and Brilliant moves");
        if (Features.PAGE_ACCOUNT_SWITCHER.equals(page)) return Strings.t("Account switcher");
        if (Features.PAGE_DISCORD.equals(page)) return Strings.t("Discord Rich Presence");
        if (Features.PAGE_LOGS.equals(page)) return Strings.t("App logs");
        if (Features.PAGE_REPORT_BUG.equals(page)) return Strings.t("Report a bug");
        if (Features.PAGE_REQUEST_FEATURE.equals(page)) return Strings.t("Request a feature");
        if (Features.PAGE_WELCOME.equals(page)) return Strings.t("Welcome");
        return TITLE;
    }

    private void render() {
        if (list == null) return;
        accent = Accent.current();
        boolean isMain = page == null;
        boolean isWelcome = Features.PAGE_WELCOME.equals(page);

        root.setBackgroundColor(UiKit.bg());
        bar.setBackgroundColor(UiKit.bg());
        if (bar.getChildCount() > 0) {
            bar.getChildAt(0).setBackground(UiKit.ripple(this, UiKit.surface(), 10, UiKit.line()));
        }
        bar.setVisibility(isWelcome ? View.GONE : View.VISIBLE);
        applyTopInset();

        // Update toolbar state cleanly for both Activity and SettingsDialog (root mount).
        if (titleView != null) titleView.setText(title());
        if (sparkleWrap != null) {
            sparkleWrap.setVisibility(isMain ? View.VISIBLE : View.GONE);
            if (isMain && sparkleWrap instanceof LinearLayout) {
                ((LinearLayout) sparkleWrap).removeAllViews();
                ((LinearLayout) sparkleWrap).addView(UiKit.sparkleIcon(this, 16, accent));
            }
        }
        if (subtitleView != null) {
            if (isMain) {
                List<Features.Feature> patched = Features.patched();
                int enabled = 0;
                for (Features.Feature f : patched) if (Features.isEnabled(f.id)) enabled++;
                subtitleView.setText("v" + patchVersion() + " · " + enabled + "/" + patched.size() + " " + Strings.t("on"));
                subtitleView.setVisibility(View.VISIBLE);
            } else {
                subtitleView.setVisibility(View.GONE);
            }
        }
        if (langPill != null) {
            langPill.setVisibility(isMain ? View.VISIBLE : View.GONE);
            langPill.setText(Strings.resolved().toUpperCase(Locale.ROOT));
            langPill.setBackground(UiKit.ripple(this, UiKit.surface(), 10, UiKit.line()));
        }

        restartBar.setBackgroundColor(UiKit.surface());
        restartBar.setVisibility(restartPending && !isWelcome ? View.VISIBLE : View.GONE);
        if (restartMessage != null) restartMessage.setText(Strings.t("Restart the app to apply your changes"));
        if (restartButton != null) {
            LinearLayout parent = (LinearLayout) restartButton.getParent();
            int idx = parent.indexOfChild(restartButton);
            parent.removeView(restartButton);
            restartButton = UiKit.cta(this, Strings.t("Restart"), accent);
            restartButton.setPadding(dp(16), dp(8), dp(16), dp(11));
            restartButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            restartButton.setOnClickListener(v -> restartApp());
            parent.addView(restartButton, idx);
        }

        welcomeBar.setBackgroundColor(UiKit.bg());
        welcomeBar.setVisibility(isWelcome ? View.VISIBLE : View.GONE);
        if (isWelcome) {
            welcomeBar.removeAllViews();
            welcomeButton = UiKit.cta(this, "", accent);
            welcomeBar.addView(welcomeButton, matchWrap());
        }

        if (window != null) {
            window.setStatusBarColor(UiKit.bg());
            window.setNavigationBarColor(restartPending && !isWelcome ? UiKit.surface() : UiKit.bg());
        }

        list.removeAllViews();
        if (Features.PAGE_HOME.equals(page)) renderHome();
        else if (Features.PAGE_TABS.equals(page)) renderTabs();
        else if (Features.PAGE_BOARD_COLORS.equals(page)) renderBoardColors();
        else if (Features.PAGE_ARCADE.equals(page)) renderArcade();
        else if (Features.PAGE_ACCENT.equals(page)) renderAccent();
        else if (Features.PAGE_STOCKFISH.equals(page)) renderStockfish();
        else if (Features.PAGE_PUZZLES.equals(page)) renderPuzzles();
        else if (Features.PAGE_GAME_REVIEW.equals(page)) renderGameReview();
        else if (Features.PAGE_COMPUTER_REVIEW.equals(page)) renderComputerReview();
        else if (Features.PAGE_NETWORK_SCAN.equals(page)) renderNetworkScan();
        else if (Features.PAGE_GREAT_MOVES.equals(page)) renderGreatMoves();
        else if (Features.PAGE_ACCOUNT_SWITCHER.equals(page)) renderAccountSwitcher();
        else if (Features.PAGE_DISCORD.equals(page)) renderDiscord();
        else if (Features.PAGE_LOGS.equals(page)) renderLogs();
        else if (Features.PAGE_REPORT_BUG.equals(page)) renderFeedback(true);
        else if (Features.PAGE_REQUEST_FEATURE.equals(page)) renderFeedback(false);
        else if (isWelcome) renderWelcome();
        else renderMain();
    }

    private void open(String target) {
        if (pages != null) pages.open(target);
        else showPage(target);
    }

    void showPage(String target) {
        page = target;
        render();
    }

    private void runOnUiThread(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) action.run();
        else main.post(action);
    }

    private void close() {
        if (close != null) close.run();
    }

    private Activity activity() {
        Context base = getBaseContext();
        return base instanceof Activity ? (Activity) base : Utils.topActivity();
    }

    private void browse(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable t) {
            Utils.logError("Could not open " + url, t);
            Utils.toast(Strings.t("No app on this phone can open that link."));
        }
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

    private void onFeatureToggled(String id, boolean checked) {
        Features.setEnabled(id, checked);
        if (Features.DISABLE_FLAG_SECURE.equals(id) && checked) FlagSecure.applyAll();
        if (Features.COORDINATES.equals(id)) Arrows.invalidateAll();
        if (NEED_RESTART.contains(id)) restartNeeded();
        else render();
    }

    // ==================== MAIN BENTO HUB ====================

    private void renderMain() {
        List<Features.Feature> patched = Features.patched();
        if (patched.isEmpty()) {
            list.addView(caption("No features were selected when this app was patched."));
            return;
        }
        Map<String, Features.Feature> byId = new HashMap<>();
        for (Features.Feature f : patched) byId.put(f.id, f);

        // Tier 1: 2 Main Hero Bento Tiles (Game Review + Lichess Puzzles)
        List<View> tier1 = new ArrayList<>();
        if (byId.containsKey(Features.GAME_REVIEW)) tier1.add(buildReviewHero(byId.get(Features.GAME_REVIEW)));
        if (byId.containsKey(Features.LICHESS_PUZZLES)) tier1.add(buildPuzzlesHero(byId.get(Features.LICHESS_PUZZLES)));
        if (!tier1.isEmpty()) list.addView(bentoRow(tier1, 12), cardParams(8));

        // Tier 2: 3 Compact Core Bento Tiles (Board colors · Accent · Stockfish analysis)
        List<View> tier2 = new ArrayList<>();
        if (byId.containsKey(Features.BOARD_COLORS)) tier2.add(buildBoardTile(byId.get(Features.BOARD_COLORS)));
        if (byId.containsKey(Features.ACCENT)) tier2.add(buildAccentTile(byId.get(Features.ACCENT)));
        if (byId.containsKey(Features.STOCKFISH)) tier2.add(buildStockfishTile(byId.get(Features.STOCKFISH)));
        if (!tier2.isEmpty()) list.addView(bentoRow(tier2, 12), cardParams(12));

        // Tier 3: 5 Collapsible Accordion Groups holding all remaining patched features + support actions
        Map<String, List<Features.Feature>> grouped = new LinkedHashMap<>();
        Set<String> placed = new HashSet<>(HERO_IDS);
        int remainingCount = 0;
        for (String[] def : GROUP_DEFS) {
            List<Features.Feature> items = new ArrayList<>();
            for (int i = 1; i < def.length; i++) {
                Features.Feature f = byId.get(def[i]);
                if (f != null) {
                    items.add(f);
                    placed.add(f.id);
                    remainingCount++;
                }
            }
            if (!items.isEmpty() || GRP_SUPPORT.equals(def[0])) grouped.put(def[0], items);
        }
        // Any feature not listed in GROUP_DEFS still appears under Connect & Support so nothing is ever hidden.
        for (Features.Feature f : patched) {
            if (!placed.contains(f.id)) {
                List<Features.Feature> sup = grouped.get(GRP_SUPPORT);
                if (sup == null) {
                    sup = new ArrayList<>();
                    grouped.put(GRP_SUPPORT, sup);
                }
                sup.add(f);
                remainingCount++;
            }
        }

        // Expand/Collapse all toolbar
        LinearLayout toolbarRow = new LinearLayout(this);
        toolbarRow.setOrientation(LinearLayout.HORIZONTAL);
        toolbarRow.setGravity(Gravity.CENTER_VERTICAL);
        toolbarRow.setPadding(dp(20), dp(22), dp(20), dp(10));
        TextView othersLabel = text(Strings.t("Other features") + " (" + remainingCount + ")", 12.5f, UiKit.MUTED);
        othersLabel.setTypeface(Typeface.DEFAULT_BOLD);
        toolbarRow.addView(othersLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        boolean allOpen = openGroups.containsAll(grouped.keySet());
        TextView toggleAll = text(Strings.t(allOpen ? "Collapse all" : "Expand all"), 12.5f, accent);
        toggleAll.setTypeface(Typeface.DEFAULT_BOLD);
        toggleAll.setPadding(dp(8), dp(4), dp(4), dp(4));
        toggleAll.setOnClickListener(v -> {
            if (openGroups.containsAll(grouped.keySet())) openGroups.clear();
            else openGroups.addAll(grouped.keySet());
            render();
        });
        toolbarRow.addView(toggleAll);
        list.addView(toolbarRow, matchWrap());

        for (Map.Entry<String, List<Features.Feature>> entry : grouped.entrySet()) {
            list.addView(buildAccordionGroup(entry.getKey(), entry.getValue()), cardParams(12));
        }
    }

    private LinearLayout bentoRow(List<View> tiles, int gapDp) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int gap = dp(gapDp);
        for (int i = 0; i < tiles.size(); i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i > 0) lp.setMarginStart(gap);
            row.addView(tiles.get(i), lp);
        }
        return row;
    }

    private View buildReviewHero(Features.Feature feature) {
        boolean on = Features.isEnabled(feature.id);
        LinearLayout card = card();
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setMinimumHeight(dp(126));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout logos = new LinearLayout(this);
        logos.setOrientation(LinearLayout.HORIZONTAL);
        logos.setGravity(Gravity.CENTER_VERTICAL);
        addMiniLogo(logos, "morphe_logo_chesscom", 0);
        addMiniLogo(logos, "morphe_logo_lichess", -4);
        addMiniLogo(logos, "morphe_logo_chessigma", -4);
        addMiniLogo(logos, "morphe_logo_chessbird", -4);
        if (logos.getChildCount() == 0) {
            View fallback = UiKit.glyph(this, feature.icon, accent);
            if (fallback != null) logos.addView(fallback, new LinearLayout.LayoutParams(dp(22), dp(22)));
        }
        top.addView(logos, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(new UiKit.PillSwitch(this, on, true, accent, c -> onFeatureToggled(feature.id, c)));
        card.addView(top, matchWrap());

        View spacer = new View(this);
        card.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = text(Strings.t("Game Review"), 14.5f, UiKit.TEXT);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(text("›", 16, UiKit.MUTED));
        LinearLayout.LayoutParams tp = matchWrap();
        tp.topMargin = dp(12);
        card.addView(titleRow, tp);

        GameReview.Mode[] availModes = GameReview.availableModes();
        GameReview.Mode[] enabledModes = GameReview.enabledModes();
        String reviewSub = enabledModes.length == 1
            ? ReviewChooser.modeTitle(enabledModes[0])
            : (enabledModes.length == availModes.length
                ? Strings.t("5 sources · Unlimited")
                : enabledModes.length + "/" + availModes.length);
        TextView sub = text(reviewSub, 11.5f, on ? accent : UiKit.MUTED);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        sub.setPadding(0, dp(2), 0, 0);
        card.addView(sub);

        card.setOnClickListener(v -> open(feature.page));
        return card;
    }

    private View buildPuzzlesHero(Features.Feature feature) {
        boolean on = Features.isEnabled(feature.id);
        LinearLayout card = card();
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setMinimumHeight(dp(126));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout logoWrap = new LinearLayout(this);
        addMiniLogo(logoWrap, "morphe_logo_lichess", 0);
        if (logoWrap.getChildCount() == 0) {
            View fallback = UiKit.glyph(this, feature.icon, accent);
            if (fallback != null) logoWrap.addView(fallback, new LinearLayout.LayoutParams(dp(22), dp(22)));
        }
        top.addView(logoWrap, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(new UiKit.PillSwitch(this, on, true, accent, c -> onFeatureToggled(feature.id, c)));
        card.addView(top, matchWrap());

        View spacer = new View(this);
        card.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = text(Strings.t("Lichess Puzzles"), 14.5f, UiKit.TEXT);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titleRow.addView(text("›", 16, UiKit.MUTED));
        LinearLayout.LayoutParams tp = matchWrap();
        tp.topMargin = dp(12);
        card.addView(titleRow, tp);

        TextView sub = text("ELO " + LichessPuzzles.ratingText() + " · " + Strings.t("Offline"), 11.5f, UiKit.MUTED);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        sub.setPadding(0, dp(2), 0, 0);
        card.addView(sub);

        card.setOnClickListener(v -> open(feature.page));
        return card;
    }

    private View buildBoardTile(Features.Feature feature) {
        boolean on = Features.isEnabled(feature.id);
        View swatch = mini2x2Board(BoardColors.dark(), BoardColors.light());
        return buildCompactBentoTile(feature, swatch, Strings.t("Board"), Strings.t("Custom") + " ›", on);
    }

    private View buildAccentTile(Features.Feature feature) {
        boolean on = Features.isEnabled(feature.id);
        int chosen = Accent.color();
        View circle = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(chosen | 0xFF000000);
        g.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
        circle.setBackground(g);
        circle.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        String hex = String.format(Locale.ROOT, "#%06X", chosen & 0xFFFFFF);
        return buildCompactBentoTile(feature, circle, Strings.t("Accent"), hex, on);
    }

    private View buildStockfishTile(Features.Feature feature) {
        boolean on = Features.isEnabled(feature.id);
        View glyph = UiKit.glyph(this, feature.icon, on ? accent : UiKit.MUTED);
        if (glyph == null) glyph = UiKit.sparkleIcon(this, 20, on ? accent : UiKit.MUTED);
        else glyph.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        return buildCompactBentoTile(feature, glyph, "Stockfish", Strings.t("Arrows · Eval"), on);
    }

    private View buildCompactBentoTile(Features.Feature feature, View iconView, String label, String subText, boolean on) {
        LinearLayout card = card();
        card.setPadding(dp(13), dp(13), dp(13), dp(13));
        card.setMinimumHeight(dp(98));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout iconHolder = new LinearLayout(this);
        iconHolder.setGravity(Gravity.CENTER_VERTICAL);
        iconHolder.addView(iconView);
        top.addView(iconHolder, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(new UiKit.PillSwitch(this, on, true, accent, c -> onFeatureToggled(feature.id, c)));
        card.addView(top, matchWrap());

        View spacer = new View(this);
        card.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));

        TextView title = text(label, 12.5f, UiKit.TEXT);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(0, dp(8), 0, 0);
        card.addView(title);

        TextView sub = text(subText, 10.5f, UiKit.MUTED);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        sub.setPadding(0, dp(1), 0, 0);
        card.addView(sub);

        card.setOnClickListener(v -> open(feature.page));
        return card;
    }

    private View buildAccordionGroup(String groupKey, List<Features.Feature> items) {
        boolean open = openGroups.contains(groupKey);
        int enabledCount = 0;
        for (Features.Feature f : items) if (Features.isEnabled(f.id)) enabledCount++;

        LinearLayout group = card();

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(dp(16), dp(15), dp(15), dp(15));
        headerRow.setBackground(UiKit.ripple(this));

        TextView label = text(Strings.t(groupKey), 13.5f, UiKit.TEXT);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        headerRow.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (!items.isEmpty()) {
            TextView count = text(enabledCount + "/" + items.size(), 11, UiKit.MUTED);
            count.setTypeface(Typeface.MONOSPACE);
            count.setPadding(dp(7), dp(2), dp(7), dp(2));
            count.setBackground(UiKit.rounded(this, UiKit.elevated(), 6, 0));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.setMarginEnd(dp(8));
            headerRow.addView(count, cp);
        }

        View chev = UiKit.glyph(this, open ? "glyph_arrow_chevron_top" : "glyph_arrow_chevron_bottom", UiKit.MUTED);
        if (chev != null) headerRow.addView(chev, new LinearLayout.LayoutParams(dp(16), dp(16)));
        else headerRow.addView(text(open ? "▴" : "▾", 14, UiKit.MUTED));

        headerRow.setOnClickListener(v -> {
            if (openGroups.contains(groupKey)) openGroups.remove(groupKey);
            else openGroups.add(groupKey);
            render();
        });
        group.addView(headerRow, matchWrap());

        if (open) {
            for (Features.Feature feature : items) {
                group.addView(divider(0));
                group.addView(featureRow(feature));
            }
            if (GRP_SUPPORT.equals(groupKey)) {
                group.addView(divider(0));
                group.addView(supportActionRow(UiKit.starIcon(this, 18, accent),
                    "Give a star", "Showshin/Showshin-Patches", () -> browse(UiKit.REPO_URL)));
                group.addView(divider(0));
                group.addView(supportActionRow(UiKit.glyph(this, "glyph_circle_block_megaphone", accent),
                    "Report a bug", "Send a bug report via GitHub Issues.", () -> open(Features.PAGE_REPORT_BUG)));
                group.addView(divider(0));
                group.addView(supportActionRow(UiKit.sparkleIcon(this, 18, accent),
                    "Request a feature", "Suggest a new feature via GitHub Issues.", () -> open(Features.PAGE_REQUEST_FEATURE)));
            }
        }
        return group;
    }

    private View supportActionRow(View iconView, String title, String summary, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(15), dp(14));
        row.setMinimumHeight(dp(60));
        row.setBackground(UiKit.ripple(this));

        if (iconView != null) {
            row.addView(iconView, new LinearLayout.LayoutParams(dp(18), dp(18)));
        }
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = text(Strings.t(title), 14, accent);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t);
        if (summary != null) {
            TextView s = text(Strings.t(summary), 11.5f, UiKit.MUTED);
            s.setPadding(0, dp(2), 0, 0);
            texts.addView(s);
        }
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.setMarginStart(iconView != null ? dp(12) : 0);
        row.addView(texts, tp);
        row.addView(text("›", 18, UiKit.MUTED));
        row.setOnClickListener(v -> action.run());
        return row;
    }

    private void addMiniLogo(LinearLayout parent, String resName, int startMarginDp) {
        ImageView iv = UiKit.glyph(this, resName, 0);
        if (iv == null) return;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(22), dp(22));
        if (startMarginDp != 0 && parent.getChildCount() > 0) lp.setMarginStart(dp(startMarginDp));
        parent.addView(iv, lp);
    }

    private View mini2x2Board(int dark, int light) {
        View v = new View(this) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path clip = new Path();
            private final RectF r = new RectF();

            @Override
            protected void onDraw(Canvas c) {
                float w = getWidth(), h = getHeight();
                r.set(0, 0, w, h);
                clip.reset();
                clip.addRoundRect(r, dp(5), dp(5), Path.Direction.CW);
                c.save();
                c.clipPath(clip);
                p.setColor(light | 0xFF000000);
                c.drawRect(0, 0, w / 2f, h / 2f, p);
                c.drawRect(w / 2f, h / 2f, w, h, p);
                p.setColor(dark | 0xFF000000);
                c.drawRect(w / 2f, 0, w, h / 2f, p);
                c.drawRect(0, h / 2f, w / 2f, h, p);
                c.restore();
            }
        };
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        return v;
    }

    private void pickLanguage() {
        Activity owner = activity();
        if (owner == null) return;
        String current = Strings.language();
        String[] labels = Strings.labels();

        LinearLayout grid = new LinearLayout(owner);
        grid.setOrientation(LinearLayout.VERTICAL);
        final AlertDialog[] holder = new AlertDialog[1];
        LinearLayout row = null;
        for (int i = 0; i < Strings.CODES.length; i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(owner);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rp = matchWrap();
                if (i > 0) rp.topMargin = dp(8);
                grid.addView(row, rp);
            }
            int idx = i;
            boolean selected = Strings.CODES[i].equals(current);
            TextView chip = text(labels[i], 13, selected ? accent : UiKit.TEXT);
            chip.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setSingleLine(true);
            chip.setEllipsize(TextUtils.TruncateAt.END);
            chip.setPadding(dp(12), dp(10), dp(12), dp(10));
            chip.setBackground(UiKit.ripple(owner,
                selected ? UiKit.alpha(accent, 0x26) : UiKit.elevated(), 10,
                selected ? (accent | 0xFF000000) : UiKit.line()));
            chip.setOnClickListener(v -> {
                Strings.setLanguage(Strings.CODES[idx]);
                if (holder[0] != null) holder[0].dismiss();
                render();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 2 == 1) lp.setMarginStart(dp(8));
            row.addView(chip, lp);
        }
        if (Strings.CODES.length % 2 == 1 && row != null) {
            row.addView(new View(owner), new LinearLayout.LayoutParams(0, 0, 1f));
        }

        ScrollView scroll = new ScrollView(owner);
        scroll.addView(grid);
        holder[0] = UiKit.showDialog(owner, Strings.t("Language"), null, scroll,
            null, null, Strings.t("Cancel"), null, accent);
    }

    // ==================== WELCOME ONBOARDING (ONCE PER VERSION + GIVE A STAR) ====================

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

        // Top progress pills + version tag
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(18), dp(8), dp(18), dp(6));
        top.addView(stepPills(steps.size(), welcomeStep),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView ver = text("v" + patchVersion(), 12, UiKit.MUTED);
        ver.setTypeface(Typeface.MONOSPACE);
        top.addView(ver);
        list.addView(top, matchWrap());

        if (WELCOME_THANKS.equals(step)) {
            // Compact Signature Hero
            LinearLayout hero = new LinearLayout(this);
            hero.setOrientation(LinearLayout.HORIZONTAL);
            hero.setGravity(Gravity.CENTER_VERTICAL);
            hero.setPadding(dp(18), dp(10), dp(18), dp(14));

            LinearLayout emblem = new LinearLayout(this);
            emblem.setGravity(Gravity.CENTER);
            emblem.setBackground(UiKit.rounded(this, UiKit.surface(), 14, UiKit.line()));
            emblem.addView(UiKit.sparkleIcon(this, 24, accent));
            hero.addView(emblem, new LinearLayout.LayoutParams(dp(46), dp(46)));

            LinearLayout titles = new LinearLayout(this);
            titles.setOrientation(LinearLayout.VERTICAL);
            TextView brand = text(TITLE, 20, UiKit.TEXT);
            brand.setTypeface(Typeface.DEFAULT_BOLD);
            titles.addView(brand);
            TextView meta = text(Strings.t("Best Chess Patch right now") + " · Chess.com " + appVersion(), 12, UiKit.MUTED);
            meta.setPadding(0, dp(2), 0, 0);
            titles.addView(meta);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tp.setMarginStart(dp(12));
            hero.addView(titles, tp);
            list.addView(hero, matchWrap());

            // 6-card 2x3 Feature Digest Grid
            list.addView(bentoRow(Arrays.asList(
                welcomeFeatureCard(welcomeReviewLogos(), "Unlimited Game Review", "Stockfish 19 · PC · Lichess · Chessigma"),
                welcomeFeatureCard(welcomeSingleLogo("morphe_logo_lichess", "glyph_game_type_puzzle"),
                    "Lichess Puzzles", "Offline packs · Local rating")
            ), 9), cardParams(0));

            list.addView(bentoRow(Arrays.asList(
                welcomeFeatureCard(welcomeGlyph("glyph_device_chip"), "Stockfish analysis", "Best arrows · Eval bar · ! / !!"),
                welcomeFeatureCard(welcomeGlyph("glyph_device_computer_versus"), "Full Bots & Coach", "All bots offline · Unlimited Coach")
            ), 9), cardParams(9));

            list.addView(bentoRow(Arrays.asList(
                welcomeFeatureCard(welcomeGlyph("glyph_board_simple_brush"), "Themes, Board & Tools", "All themes · Board · Custom Home"),
                welcomeFeatureCard(welcomeGlyph("glyph_circle_block_megaphone"), "Speed, No Ads & Privacy", "Prefer IPv4 · Ad-free · FLAG_SECURE")
            ), 9), cardParams(9));

            // Language row
            LinearLayout langCard = card();
            langCard.addView(compactLanguageRow());
            list.addView(langCard, cardParams(12));

            // Non-intrusive Give a star card (opens GitHub repo directly)
            list.addView(buildGiveAStarCard(), cardParams(10));
        } else if (WELCOME_REVIEWS.equals(step)) {
            if (GameReview.lichessMethod() == null) GameReview.setLichessMethod(GameReview.LICHESS_SERVERS);
            list.addView(headline("Game reviews"));
            boolean localReview = Features.stockfishPatched();
            boolean computerReview = GameReview.computerReview();
            list.addView(lead(localReview || computerReview
                ? "Choose Chess.com, offline Stockfish 19 on your phone, Stockfish on your PC, Lichess, or Chessigma for any finished game."
                : "Choose Chess.com, Lichess, or Chessigma for any finished game."));
            if (localReview) reviewDepthChoice();
            lichessMethodChoice();
            list.addView(caption("You can change these any time in More → Showshin's Patches → Game Review."));
        } else {
            list.addView(headline("Lichess puzzles"));
            list.addView(lead("Puzzles from Lichess play offline in Chess.com's own puzzle screen with a local rating. Download a pack now or skip for later."));
            list.addView(header("Offline puzzles"));
            list.addView(offlinePuzzles(), cardParams());
            list.addView(caption("You can download more or delete them any time in More → Showshin's Patches → Lichess Puzzles."));
        }

        boolean last = welcomeStep == steps.size() - 1;
        welcomeButton.setText(Strings.t(last ? "Done" : "Next"));
        welcomeButton.setOnClickListener(view -> {
            if (last) close();
            else {
                welcomeStep++;
                render();
            }
        });
    }

    private View welcomeReviewLogos() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        addMiniLogo(row, "morphe_logo_chesscom", 0);
        addMiniLogo(row, "morphe_logo_lichess", -4);
        addMiniLogo(row, "morphe_logo_chessigma", -4);
        addMiniLogo(row, "morphe_logo_chessbird", -4);
        if (row.getChildCount() == 0) row.addView(welcomeGlyph("glyph_board_analysis"));
        return row;
    }

    private View welcomeSingleLogo(String logoRes, String fallbackGlyph) {
        ImageView iv = UiKit.glyph(this, logoRes, 0);
        if (iv != null) {
            iv.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
            return iv;
        }
        return welcomeGlyph(fallbackGlyph);
    }

    private View welcomeGlyph(String glyphName) {
        View g = UiKit.glyph(this, glyphName, accent);
        if (g != null) {
            g.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
            return g;
        }
        return UiKit.sparkleIcon(this, 20, accent);
    }

    private View welcomeFeatureCard(View iconView, String titleText, String detailText) {
        LinearLayout box = card();
        box.setPadding(dp(12), dp(12), dp(12), dp(12));
        box.addView(iconView);
        TextView t = text(Strings.t(titleText), 13, UiKit.TEXT);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(8), 0, 0);
        t.setMaxLines(2);
        t.setEllipsize(TextUtils.TruncateAt.END);
        box.addView(t);
        TextView d = text(Strings.t(detailText), 11, UiKit.MUTED);
        d.setPadding(0, dp(2), 0, 0);
        d.setMaxLines(2);
        d.setEllipsize(TextUtils.TruncateAt.END);
        box.addView(d);
        return box;
    }

    private View compactLanguageRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(UiKit.ripple(this));
        TextView label = text(Strings.t("Language"), 13.5f, UiKit.TEXT);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView value = text(Strings.currentLabel() + " ›", 13, accent);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(value);
        row.setOnClickListener(v -> pickLanguage());
        return row;
    }

    private View buildGiveAStarCard() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(13), dp(12), dp(13), dp(12));
        box.setBackground(UiKit.ripple(this, UiKit.alpha(accent, 0x26), 14, accent | 0xFF000000));

        LinearLayout badge = new LinearLayout(this);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(UiKit.rounded(this, UiKit.surface(), 11, 0));
        badge.addView(UiKit.starIcon(this, 20, accent));
        box.addView(badge, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = text(Strings.t("Give a star"), 14, UiKit.TEXT);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t);
        TextView s = text("Showshin/Showshin-Patches", 11.5f, UiKit.MUTED);
        s.setSingleLine(true);
        s.setEllipsize(TextUtils.TruncateAt.END);
        s.setPadding(0, dp(1), 0, 0);
        texts.addView(s);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.setMarginStart(dp(11));
        tp.setMarginEnd(dp(8));
        box.addView(texts, tp);

        TextView pill = text("GitHub", 12, UiKit.contrast(accent));
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(dp(11), dp(6), dp(11), dp(6));
        pill.setBackground(UiKit.rounded(this, accent | 0xFF000000, 9, 0));
        box.addView(pill);

        box.setOnClickListener(v -> browse(UiKit.REPO_URL));
        return box;
    }

    private View stepPills(int count, int current) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < count; i++) {
            View pill = new View(this);
            boolean active = i == current;
            pill.setBackground(UiKit.rounded(this, active ? (accent | 0xFF000000) : UiKit.line(), 99, 0));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(active ? 28 : 8), dp(6));
            if (i > 0) p.setMarginStart(dp(5));
            row.addView(pill, p);
        }
        return row;
    }

    // ==================== SUBPAGES ====================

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
        list.addView(caption("Restart the app to apply your changes."));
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
        list.addView(caption(Strings.t("Up to") + " " + HomeTabs.MAX_MIDDLE_TABS + " "
            + Strings.t("tabs. The new bar shows after a restart.")));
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
                Toast.makeText(this, Strings.t("Up to") + " " + HomeTabs.MAX_MIDDLE_TABS + " "
                    + Strings.t("tabs"), Toast.LENGTH_SHORT).show();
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
        int dark = BoardColors.dark(), light = BoardColors.light();
        LinearLayout preview = card();
        preview.setPadding(dp(12), dp(12), dp(12), dp(12));
        preview.addView(boardPreview(dark, light), new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(88)));
        list.addView(preview, cardParams(8));

        list.addView(header("chess.com colors"));
        List<View> presets = new ArrayList<>();
        for (String[] preset : BoardColors.PRESETS) {
            int presetDark = Color.parseColor(preset[1]), presetLight = Color.parseColor(preset[2]);
            boolean selected = presetDark == dark && presetLight == light;
            presets.add(choice(miniBoard(presetDark, presetLight, selected), 54, preset[0], selected, () -> {
                BoardColors.set(presetDark, presetLight);
                render();
            }));
        }
        list.addView(grid(4, presets), cardParams());

        list.addView(header("Your own"));
        LinearLayout custom = card();
        list.addView(custom, cardParams());
        custom.addView(colorRow("Light squares", light, color -> BoardColors.set(BoardColors.dark(), color)));
        custom.addView(divider(52));
        custom.addView(colorRow("Dark squares", dark, color -> BoardColors.set(color, BoardColors.light())));
        list.addView(caption("Every board uses these colours while Board colors is on."));

        renderMoveDots(dark, light);
        renderMoveHighlights(dark, light);
    }

    private void renderMoveDots(int dark, int light) {
        boolean on = MoveDots.enabled();
        list.addView(header("Legal move dots"));
        LinearLayout toggleCard = card();
        toggleCard.addView(switchRow("Custom move dots", "Customize legal move dots and capture rings.", on,
            checked -> { MoveDots.setEnabled(checked); render(); }));
        list.addView(toggleCard, cardParams());
        if (!on) return;

        int[] state = {MoveDots.color(), MoveDots.opacity(), MoveDots.size(), MoveDots.glow()};
        View previewView = moveDotsPreview(dark, light, state);
        LinearLayout previewCard = card();
        previewCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        previewCard.addView(previewView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(80)));
        list.addView(previewCard, cardParams(8));

        List<View> presets = new ArrayList<>();
        for (String[] preset : MoveDots.PRESETS) {
            int c = MoveDots.parseColor(preset[1]);
            boolean selected = (c | 0xFF000000) == (state[0] | 0xFF000000);
            presets.add(choice(dot(c, selected), 38, preset[0], selected, () -> {
                MoveDots.setColor(c);
                render();
            }));
        }
        list.addView(grid(4, presets), cardParams());

        LinearLayout controls = card();
        list.addView(controls, cardParams());
        controls.addView(colorRow("Dot color", state[0], MoveDots::setColor));
        controls.addView(divider(16));
        controls.addView(dotSliderRow("Opacity", MoveDots.MIN_OPACITY, MoveDots.MAX_OPACITY, state[1], false,
            v -> { state[1] = v; previewView.invalidate(); }, MoveDots::setOpacity));
        controls.addView(divider(16));
        controls.addView(dotSliderRow("Size", MoveDots.MIN_SIZE, MoveDots.MAX_SIZE, state[2], false,
            v -> { state[2] = v; previewView.invalidate(); }, MoveDots::setSize));
        controls.addView(divider(16));
        controls.addView(dotSliderRow("Glow", MoveDots.MIN_GLOW, MoveDots.MAX_GLOW, state[3], true,
            v -> { state[3] = v; previewView.invalidate(); }, MoveDots::setGlow));

        String note = Arcade.enabled()
            ? "Turn off Arcade animations to see custom move dots on the board."
            : "Works on every board even when Board colors is switched off.";
        list.addView(caption(note));
    }

    private void renderMoveHighlights(int dark, int light) {
        boolean on = MoveHighlights.enabled();

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(20), dp(20), dp(20), dp(8));
        TextView hdrTitle = text(Strings.t("Move highlights").toUpperCase(Locale.ROOT), 11f, 0xFF8A8680);
        hdrTitle.setTypeface(Typeface.DEFAULT_BOLD);
        hdrTitle.setLetterSpacing(0.08f);
        hdr.addView(hdrTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView resetBtn = text(Strings.t("Reset"), 12.5f, accent);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setPadding(dp(8), dp(2), dp(2), dp(2));
        Runnable syncReset = () -> {
            boolean def = MoveHighlights.isDefault();
            resetBtn.setVisibility(on ? View.VISIBLE : View.GONE);
            resetBtn.setTextColor(def ? UiKit.MUTED : accent);
            resetBtn.setAlpha(def ? 0.45f : 1f);
            resetBtn.setBackground(def ? null : UiKit.ripple(this, 0, 6, 0));
            resetBtn.setOnClickListener(def ? null : v -> {
                MoveHighlights.reset();
                render();
            });
            resetBtn.setClickable(!def);
        };
        syncReset.run();
        hdr.addView(resetBtn);
        list.addView(hdr, matchWrap());

        LinearLayout toggleCard = card();
        toggleCard.addView(switchRow("Custom highlights", "Custom colors for last move, selected square, and check.",
            on, checked -> { MoveHighlights.setEnabled(checked); render(); }));
        list.addView(toggleCard, cardParams());
        if (!on) return;

        int[] state = {
            MoveHighlights.lastMoveColor(),
            MoveHighlights.selectedColor(),
            MoveHighlights.checkColor(),
            MoveHighlights.opacity(),
            MoveHighlights.selectedStyle(),
        };
        View previewView = moveHighlightsPreview(dark, light, state);
        LinearLayout previewCard = card();
        previewCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        previewCard.addView(previewView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(80)));
        list.addView(previewCard, cardParams(8));

        LinearLayout controls = card();
        list.addView(controls, cardParams());
        controls.addView(colorRow("Last move", state[0], color -> {
            MoveHighlights.setLastMoveColor(color);
            render();
        }));
        controls.addView(divider(16));
        controls.addView(colorRow("Selected square", state[1], color -> {
            MoveHighlights.setSelectedColor(color);
            render();
        }));
        controls.addView(divider(16));
        controls.addView(colorRow("King in check", state[2], color -> {
            MoveHighlights.setCheckColor(color);
            render();
        }));
        controls.addView(divider(16));
        controls.addView(dotSliderRow("Opacity", MoveHighlights.MIN_OPACITY, MoveHighlights.MAX_OPACITY,
            state[3], false,
            v -> { state[3] = v; previewView.invalidate(); },
            v -> { MoveHighlights.setOpacity(v); syncReset.run(); }));
        controls.addView(divider(16));
        String[] styleNames = {Strings.t("Fill"), Strings.t("Border"), Strings.t("Glow")};
        controls.addView(inlineRow("Selected style", null, miniSegments(styleNames, state[4], idx -> {
            MoveHighlights.setSelectedStyle(idx);
            render();
        })));

        String note = Arcade.enabled()
            ? "Turn off Arcade animations to see custom highlights on the board."
            : "Works on every board even when Board colors is switched off.";
        list.addView(caption(note));
    }

    private View moveHighlightsPreview(int dark, int light, int[] state) {
        return new View(this) {
            private final Paint sq = new Paint();
            private final Path clip = new Path();
            private final RectF rect = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) return;
                float cell = Math.min(h, w / 4f);
                float totalW = cell * 4f;
                float startX = (w - totalW) / 2f;
                float startY = (h - cell) / 2f;
                clip.reset();
                rect.set(startX, startY, startX + totalW, startY + cell);
                clip.addRoundRect(rect, dp(10), dp(10), Path.Direction.CW);
                canvas.save();
                canvas.clipPath(clip);
                for (int i = 0; i < 4; i++) {
                    sq.setColor((i & 1) == 0 ? light : dark);
                    float left = startX + i * cell;
                    canvas.drawRect(left, startY, left + cell, startY + cell, sq);
                    if (i < 2) {
                        MoveHighlights.drawFillSquare(canvas, left, startY, cell, state[0], state[3]);
                    } else if (i == 2) {
                        MoveHighlights.drawSelectedSquare(canvas, left, startY, cell, state[1], state[3], state[4]);
                    } else {
                        MoveHighlights.drawCheckSquare(canvas, left, startY, cell, state[2], state[3]);
                    }
                }
                canvas.restore();
            }
        };
    }

    private View moveDotsPreview(int dark, int light, int[] state) {
        return new View(this) {
            private final Paint sq = new Paint();
            private final Path clip = new Path();
            private final RectF rect = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) return;
                float cell = Math.min(h, w / 4f);
                float totalW = cell * 4f;
                float startX = (w - totalW) / 2f;
                float startY = (h - cell) / 2f;
                clip.reset();
                rect.set(startX, startY, startX + totalW, startY + cell);
                clip.addRoundRect(rect, dp(10), dp(10), Path.Direction.CW);
                canvas.save();
                canvas.clipPath(clip);
                for (int i = 0; i < 4; i++) {
                    sq.setColor((i & 1) == 0 ? light : dark);
                    float left = startX + i * cell;
                    canvas.drawRect(left, startY, left + cell, startY + cell, sq);
                    MoveDots.drawSquareHint(canvas, left, startY, cell, i >= 2,
                        state[0], state[1], state[2], state[3]);
                }
                canvas.restore();
            }
        };
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private View dotSliderRow(String title, int min, int max, int initial, boolean zeroIsOff,
                              IntConsumer onLive, IntConsumer onSave) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(16), dp(12), dp(16), dp(2));
        TextView name = text(Strings.t(title), 14, UiKit.TEXT);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView valueText = text(formatSliderValue(initial, zeroIsOff), 13, accent);
        valueText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        valueText.setGravity(Gravity.END);
        valueText.setMinWidth(dp(42));
        top.addView(valueText);
        row.addView(top, matchWrap());

        SeekBar slider = new SeekBar(this);
        slider.setMax(max - min);
        slider.setProgress(Math.max(0, Math.min(max - min, initial - min)));
        slider.setPadding(dp(8), dp(4), dp(8), dp(4));
        slider.setProgressTintList(ColorStateList.valueOf(accent | 0xFF000000));
        slider.setThumbTintList(ColorStateList.valueOf(accent | 0xFF000000));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int v = min + progress;
                valueText.setText(formatSliderValue(v, zeroIsOff));
                onLive.accept(v);
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                onSave.accept(min + bar.getProgress());
            }
        });
        LinearLayout.LayoutParams sp = matchWrap();
        sp.setMargins(dp(8), dp(2), dp(8), dp(12));
        row.addView(slider, sp);
        return row;
    }

    private static String formatSliderValue(int value, boolean zeroIsOff) {
        return zeroIsOff && value == 0 ? Strings.t("Off") : value + "%";
    }

    private void renderArcade() {
        LinearLayout preview = card();
        preview.setPadding(dp(12), dp(12), dp(12), dp(12));
        preview.addView(new ArcadePreview(this), new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(156)));
        list.addView(preview, cardParams(8));
        list.addView(caption("The effects are chess.com's own Arcade images from its website."));
    }

    private void renderAccent() {
        int chosen = Accent.color();
        LinearLayout preview = card();
        preview.setPadding(dp(16), dp(16), dp(16), dp(16));
        preview.addView(accentPreview(chosen));
        list.addView(preview, cardParams(8));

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

        String note = Strings.t("chess.com's green becomes this colour. Restart the app to apply it.");
        if (!Features.isEnabled(Features.ACCENT)) {
            note = Strings.t("Accent color is switched off on the main page.") + " " + note;
        }
        list.addView(caption(note));
    }

    private void setAccent(int color) {
        Accent.setColor(color);
        restartNeeded();
    }

    private void renderStockfish() {
        list.addView(header("Show"));
        LinearLayout show = card();
        list.addView(show, cardParams());
        show.addView(switchRow("Best-move arrows", "Arrows for Stockfish's top lines.", Analysis.arrows(),
            on -> { Analysis.setArrows(on); render(); }));
        show.addView(divider(16));
        show.addView(switchRow("Eval bar", "Who's better, and by how much, on the board's left edge.", Analysis.bar(),
            Analysis::setBar));
        show.addView(divider(16));
        show.addView(switchRow("Show against bots", "Best-move arrows when playing against bots.", Analysis.bots(),
            Analysis::setBots));

        int lines = Analysis.lines();
        int depthIdx = Analysis.depthIndex();
        list.addView(header("Stockfish"));
        LinearLayout engine = card();
        list.addView(engine, cardParams());

        engine.addView(inlineRow("Lines", null, miniSegments(new String[]{"1", "2", "3"}, lines - 1,
            index -> { Analysis.setLines(index + 1); render(); })));
        engine.addView(divider(16));

        String[] depthSubs = new String[Analysis.DEPTHS.length];
        for (int i = 0; i < Analysis.DEPTHS.length; i++) depthSubs[i] = "d" + Analysis.DEPTHS[i];
        engine.addView(depthTrackRow("Depth", Analysis.DEPTH_NAMES, depthSubs, depthIdx, index -> {
            Analysis.setDepthIndex(index);
            render();
        }));

        if (Analysis.arrows()) {
            renderStockfishArrows(lines);
        }

        list.addView(caption("Never during a game or in puzzles; deeper takes longer."));
    }

    private void renderStockfishArrows(int lines) {
        int[] colors = {Analysis.arrowColor(0), Analysis.arrowColor(1), Analysis.arrowColor(2)};
        int[] opacities = {Analysis.arrowOpacity(0), Analysis.arrowOpacity(1), Analysis.arrowOpacity(2)};

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(20), dp(20), dp(20), dp(8));
        TextView hdrTitle = text(Strings.t("Arrow colors").toUpperCase(Locale.ROOT), 11f, 0xFF8A8680);
        hdrTitle.setTypeface(Typeface.DEFAULT_BOLD);
        hdrTitle.setLetterSpacing(0.08f);
        hdr.addView(hdrTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView resetBtn = text(Strings.t("Reset"), 12.5f, accent);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setPadding(dp(8), dp(2), dp(2), dp(2));
        Runnable syncReset = () -> {
            boolean def = Analysis.isDefaultArrows();
            resetBtn.setTextColor(def ? UiKit.MUTED : accent);
            resetBtn.setAlpha(def ? 0.45f : 1f);
            resetBtn.setBackground(def ? null : UiKit.ripple(this, 0, 6, 0));
            resetBtn.setOnClickListener(def ? null : v -> {
                Analysis.resetArrows();
                render();
            });
            resetBtn.setClickable(!def);
        };
        syncReset.run();
        hdr.addView(resetBtn);
        list.addView(hdr, matchWrap());

        View previewView = engineArrowsPreview(lines, colors, opacities);
        LinearLayout previewCard = card();
        previewCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        previewCard.addView(previewView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(104)));
        list.addView(previewCard, cardParams(8));

        LinearLayout box = card();
        list.addView(box, cardParams());

        String[] labels = {"Best move", "Line 2", "Line 3"};
        for (int i = 0; i < lines; i++) {
            int idx = i;
            if (i > 0) box.addView(divider(16));
            box.addView(arrowLineRow(labels[i], colors[i], opacities[i],
                picked -> {
                    Analysis.setArrowColor(idx, picked);
                    render();
                },
                liveOpacity -> {
                    opacities[idx] = liveOpacity;
                    previewView.invalidate();
                },
                savedOpacity -> {
                    Analysis.setArrowOpacity(idx, savedOpacity);
                    syncReset.run();
                }));
        }
    }

    private View arrowLineRow(String title, int color, int opacity, ColorPicker.Listener onColor,
                              IntConsumer onLiveOpacity, IntConsumer onSaveOpacity) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(16), dp(12), dp(16), dp(2));
        top.setBackground(UiKit.ripple(this));

        View swatch = new View(this);
        swatch.setBackground(UiKit.rounded(this, color | 0xFF000000, 7, 0x33FFFFFF));
        top.addView(swatch, new LinearLayout.LayoutParams(dp(24), dp(24)));

        TextView label = text(Strings.t(title), 14, UiKit.TEXT);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginStart(dp(12));
        top.addView(label, lp);

        TextView hex = text(String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF), 12.5f, UiKit.MUTED);
        hex.setTypeface(Typeface.MONOSPACE);
        top.addView(hex);

        TextView pct = text(opacity + "%", 12.5f, accent);
        pct.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        pct.setGravity(Gravity.END);
        pct.setMinWidth(dp(42));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.setMarginStart(dp(8));
        top.addView(pct, pp);

        top.setOnClickListener(view -> {
            Activity owner = activity();
            if (owner == null) return;
            ColorPicker.show(owner, title, color, onColor);
        });
        block.addView(top, matchWrap());

        SeekBar slider = new SeekBar(this);
        slider.setMax(Analysis.MAX_ARROW_OPACITY - Analysis.MIN_ARROW_OPACITY);
        slider.setProgress(Math.max(0, opacity - Analysis.MIN_ARROW_OPACITY));
        slider.setPadding(dp(8), dp(4), dp(8), dp(4));
        slider.setProgressTintList(ColorStateList.valueOf(accent | 0xFF000000));
        slider.setThumbTintList(ColorStateList.valueOf(accent | 0xFF000000));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int v = Analysis.MIN_ARROW_OPACITY + progress;
                pct.setText(v + "%");
                onLiveOpacity.accept(v);
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                onSaveOpacity.accept(Analysis.MIN_ARROW_OPACITY + bar.getProgress());
            }
        });
        LinearLayout.LayoutParams sp = matchWrap();
        sp.setMargins(dp(8), dp(2), dp(8), dp(12));
        block.addView(slider, sp);
        return block;
    }

    private View engineArrowsPreview(int lines, int[] colors, int[] opacities) {
        int dark = BoardColors.enabled() ? BoardColors.dark() : Color.parseColor(BoardColors.PRESETS[0][1]);
        int light = BoardColors.enabled() ? BoardColors.light() : Color.parseColor(BoardColors.PRESETS[0][2]);
        return new View(this) {
            private final Paint sq = new Paint();
            private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path clip = new Path();
            private final Path arrowPath = new Path();
            private final RectF rect = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) return;
                float cell = Math.min(h / 2f, w / 6f);
                float totalW = cell * 6f, totalH = cell * 2f;
                float startX = (w - totalW) / 2f, startY = (h - totalH) / 2f;
                clip.reset();
                rect.set(startX, startY, startX + totalW, startY + totalH);
                clip.addRoundRect(rect, dp(10), dp(10), Path.Direction.CW);
                canvas.save();
                canvas.clipPath(clip);
                for (int r = 0; r < 2; r++) {
                    for (int c = 0; c < 6; c++) {
                        sq.setColor(((r + c) & 1) == 0 ? light : dark);
                        canvas.drawRect(startX + c * cell, startY + r * cell,
                            startX + (c + 1) * cell, startY + (r + 1) * cell, sq);
                    }
                }
                arrowPaint.setStyle(Paint.Style.FILL);
                // Three side-by-side arrows across the 6x2 strip (cols 0->1, 2->3, 4->5).
                int count = Math.max(1, Math.min(3, lines));
                for (int i = count - 1; i >= 0; i--) {
                    int alpha = Math.round(255f * opacities[i] / 100f);
                    arrowPaint.setColor((alpha << 24) | (colors[i] & 0x00FFFFFF));
                    float fx = startX + (i * 2 + 0.5f) * cell;
                    float fy = startY + 1.5f * cell;
                    float tx = startX + (i * 2 + 1.5f) * cell;
                    float ty = startY + 0.5f * cell;
                    drawPreviewArrow(canvas, fx, fy, tx, ty, cell);
                }
                canvas.restore();
            }

            private void drawPreviewArrow(Canvas canvas, float fx, float fy, float tx, float ty, float size) {
                float dx = tx - fx, dy = ty - fy;
                float len = (float) Math.hypot(dx, dy);
                if (len <= 0) return;
                float alongX = dx / len, alongY = dy / len;
                float acrossX = -alongY, acrossY = alongX;
                float n = size * 0.11f, r = size * 0.36f, a = size * 0.26f, tail = size * 0.18f;
                float neck = len - r;
                float[] pts = {-n, tail, -n, neck, -a, neck, 0, len, a, neck, n, neck, n, tail};
                arrowPath.reset();
                for (int k = 0; k < pts.length; k += 2) {
                    float px = fx + pts[k] * acrossX + pts[k + 1] * alongX;
                    float py = fy + pts[k] * acrossY + pts[k + 1] * alongY;
                    if (k == 0) arrowPath.moveTo(px, py);
                    else arrowPath.lineTo(px, py);
                }
                arrowPath.close();
                canvas.drawPath(arrowPath, arrowPaint);
            }
        };
    }

    private void renderGameReview() {
        reviewSourcesChoice();

        if (Features.stockfishPatched()) {
            boolean hasLite = GameReview.hasLiteBinary(this);
            boolean lite = hasLite && GameReview.liteEngine();
            int offset = lite ? 1 : 0;
            int depth = Math.max(offset, GameReview.reviewDepthIndex());
            String[] allNodeLabels = {"100k", "300k", "1M", "5M"};
            list.addView(header("Local Stockfish"));

            LinearLayout sf = card();
            list.addView(sf, cardParams());

            if (hasLite) {
                sf.addView(inlineRow("Stockfish engine", lite ? "~2 MB" : "~100 MB",
                    miniSegments(new String[]{"Lite", Strings.t("Full")}, lite ? 0 : 1, index -> {
                        GameReview.setLiteEngine(index == 0);
                        render();
                    })));
                sf.addView(divider(16));
            }

            String[] dNames = lite
                ? new String[]{GameReview.REVIEW_DEPTH_NAMES[1], GameReview.REVIEW_DEPTH_NAMES[2], GameReview.REVIEW_DEPTH_NAMES[3]}
                : GameReview.REVIEW_DEPTH_NAMES;
            String[] dNodes = lite
                ? new String[]{"300k", "1M", "5M"}
                : allNodeLabels;
            sf.addView(depthTrackRow("Depth", dNames, dNodes, depth - offset, index -> {
                GameReview.setReviewDepthIndex(index + offset);
                render();
            }));
            sf.addView(divider(16));

            int maxWorkers = lite ? 7 : 4;
            int workers = Math.min(GameReview.reviewEnginesSetting(), maxWorkers);
            String workerText = workers == 0 ? Strings.t("Auto") : String.valueOf(workers);
            sf.addView(inlineRow("Local Stockfish engines", null, stepper(workerText, workers > 0, workers < maxWorkers,
                () -> { GameReview.setReviewEngines(workers - 1); render(); },
                () -> { GameReview.setReviewEngines(workers + 1); render(); })));
        }

        lichessMethodChoice();

        list.addView(header("Saved reviews"));
        int saved = GameReview.savedReviews();
        LinearLayout reviews = card();
        list.addView(reviews, cardParams());
        String savedSub = saved > 0
            ? (saved == 1 ? Strings.t("1 game") : saved + " " + Strings.t("games")) + " · " + Strings.t("Opens instantly")
            : Strings.t("Reviews are saved on this phone and open straight away next time.");
        reviews.addView(storageRow("Saved reviews", savedSub, saved > 0, () -> {
            GameReview.deleteSavedReviews();
            render();
        }));
    }

    private void renderGreatMoves() {
        boolean stockfish = Features.stockfishPatched();
        boolean computer = GameReview.computerReview();
        boolean marks = GameReview.marksMoves();

        list.addView(header("Marks"));
        if (stockfish || computer) {
            LinearLayout box = card();
            box.addView(switchRow("Great moves", "chess.com's \"!\" for the only good move.",
                GameReview.greatMoves(), GameReview::setGreatMoves));
            box.addView(divider(16));
            box.addView(switchRow("Tricky moves (Beta)", "chess.com's \"!?\" for tactical traps and baits.",
                GameReview.trickyMoves(), GameReview::setTrickyMoves));
            list.addView(box, cardParams());
            list.addView(caption("Brilliant is marked either way; Great and Tricky use a second line."));
        } else {
            list.addView(caption("Needs Local Stockfish or Stockfish on your computer."));
        }

        if (marks) {
            GameReview.Brilliants brilliants = GameReview.savedBrilliants();
            list.addView(header("Brilliant moves"));
            if (brilliants.games > 0) {
                LinearLayout found = card();
                list.addView(found, cardParams());
                String moves = brilliants.moves.size() == 1 ? Strings.t("1 move")
                    : brilliants.moves.size() + " " + Strings.t("moves");
                String games = brilliants.games == 1 ? Strings.t("1 game")
                    : brilliants.games + " " + Strings.t("games");
                found.addView(infoRow("Found by your reviews", moves + " " + Strings.t("in") + " " + games));
                int shown = Math.min(brilliants.moves.size(), 20);
                for (int i = 0; i < shown; i++) {
                    GameReview.Brilliants.Move move = brilliants.moves.get(i);
                    found.addView(divider(16));
                    if (move.url != null) found.addView(actionRow(move.label, move.game, () -> browse(move.url)));
                    else found.addView(infoRow(move.label, move.game));
                }
                if (brilliants.moves.size() > shown) {
                    found.addView(caption("+" + (brilliants.moves.size() - shown) + " " + Strings.t("more")));
                }
            }
            LinearLayout report = card();
            list.addView(report, cardParams(8));
            report.addView(actionRow("Report a wrong mark",
                "Opens a GitHub issue with the game and the move.",
                () -> browse(REPORT_BRILLIANT)));
            list.addView(caption(brilliants.games > 0
                ? "Read from the reviews saved on this phone."
                : "None yet: a reviewed game can show one here."));
        }
    }

    private void renderDiscord() {
        if (!DiscordAuth.configured(this)) {
            list.addView(header("Discord"));
            list.addView(caption("This build has no Discord application, so an account cannot be "
                + "connected yet. Nothing is sent anywhere while that is so."));
            return;
        }

        boolean linked = DiscordAuth.linked();
        list.addView(header("Account"));
        LinearLayout account = card();
        list.addView(account, cardParams());
        if (linked) {
            String name = DiscordPresence.userName();
            account.addView(infoRow("Connected", name.isEmpty() ? "Discord account" : name));
            account.addView(divider(16));
            account.addView(actionRow("Disconnect", "Forgets the Discord link on this phone.", () -> {
                DiscordAuth.signOut();
                DiscordPresence.refresh();
                render();
            }));
        } else {
            account.addView(actionRow("Connect Discord",
                "Discord opens in your browser; no password is typed here.", this::connectDiscord));
            list.addView(caption("Friends see your activity while this phone is connected. Discord "
                + "shows it under this bundle's own Discord application name, not chess.com."));
            return;
        }

        list.addView(header("What friends see"));
        LinearLayout rows = card();
        list.addView(rows, cardParams());
        rows.addView(switchRow("Show my chess.com activity",
            "A game, a review, a puzzle: whatever is open on this phone.",
            Features.isEnabled(Features.DISCORD), checked -> {
                Features.setEnabled(Features.DISCORD, checked);
                DiscordPresence.refresh();
            }));
        rows.addView(divider(16));
        rows.addView(infoRow("Connection", DiscordPresence.state()));

        list.addView(header("Status while connected"));
        String[] names = {"Online", "Idle", "Do not disturb"};
        String[] values = {DiscordSettings.ONLINE, DiscordSettings.IDLE, DiscordSettings.DND};
        int selected = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(DiscordSettings.status())) selected = i;
        }
        list.addView(segments(names, selected, index -> {
            DiscordSettings.setStatus(values[index]);
            DiscordPresence.refresh();
        }), cardParams());
        list.addView(caption("While connected, Discord keeps this status on every device you use. "
            + "Invisible is not offered: it would hide the activity too."));
    }

    private void renderAccountSwitcher() {
        Activity host = activity();
        if (host != null) AccountVault.snapshotIfMissing(host);

        LinearLayout toggleCard = card();
        list.addView(toggleCard, cardParams(12));
        toggleCard.addView(switchRow("Enable Account switcher",
            "Hold your profile picture on the Home screen to switch.",
            Features.isEnabled(Features.ACCOUNT_SWITCHER), checked -> {
                Features.setEnabled(Features.ACCOUNT_SWITCHER, checked);
                render();
            }));

        list.addView(header("Saved accounts"));
        LinearLayout accountsCard = card();
        accountsCard.setPadding(dp(12), dp(12), dp(12), dp(12));
        list.addView(accountsCard, cardParams());

        List<AccountVault.Account> accounts = host == null
            ? Collections.emptyList() : AccountVault.list(host);
        if (host != null) {
            AccountSwitcher.populateAccountRows(host, accountsCard, accounts, accent, null, this::render);
        }

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ap.topMargin = dp(12);

        TextView addBtn = UiKit.cta(this, Strings.t("Add account"), accent);
        addBtn.setOnClickListener(v -> {
            if (host != null) AccountSwitcher.openAddAccount(host, null);
        });
        LinearLayout.LayoutParams addP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        actions.addView(addBtn, addP);

        if (host != null && accounts.size() > 1) {
            TextView checkBtn = UiKit.secondaryButton(this, Strings.t("Check sessions"));
            checkBtn.setOnClickListener(v -> {
                checkBtn.setEnabled(false);
                checkBtn.setText(Strings.t("Checking…"));
                AccountVault.pollIfDue(host, true, (expired, changed) -> main.post(() -> {
                    if (closed) return;
                    render();
                    Utils.toast(expired.isEmpty()
                        ? Strings.t("All saved sessions are active")
                        : Strings.t("%d saved session(s) expired", expired.size()));
                }));
            });
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.setMarginStart(dp(8));
            actions.addView(checkBtn, cp);
        }
        accountsCard.addView(actions, ap);

        list.addView(caption("Sessions stay 100% local in Android Keystore (AES-256-GCM) with no passwords saved. Inactive sessions are checked automatically every 24 hours."));
        list.addView(caption("Chess.com's Terms of Service allow one account per person unless approved — using many accounts is discouraged."));
    }

    private void renderLogs() {
        list.addView(header("What is kept"));
        LinearLayout keep = card();
        list.addView(keep, cardParams());
        keep.addView(switchRow("Keep logs on this phone",
            "This app's own entries; other apps and games do not appear.",
            Features.isEnabled(Features.LOGS), checked -> {
                Features.setEnabled(Features.LOGS, checked);
                restartNeeded();
            }));
        keep.addView(divider(16));
        keep.addView(infoRow("On this phone", AppLog.describe()));

        list.addView(header("The log"));
        LinearLayout actions = card();
        list.addView(actions, cardParams());
        actions.addView(actionRow("Open the log",
            "The newest entries, oldest first.", () ->
            Utils.startScreen(this, new Intent(this, LogsActivity.class))));
        actions.addView(divider(16));
        actions.addView(actionRow("Clear", "Deletes what is kept on this phone.", () -> {
            AppLog.clear();
            render();
        }));

        list.addView(caption("Logs stay on this phone and are sent nowhere unless you copy or share them."));
    }

    private void renderFeedback(boolean isBug) {
        list.addView(header(isBug ? "Bug details" : "Feature details"));
        LinearLayout form = card();
        form.setPadding(dp(14), dp(14), dp(14), dp(14));
        list.addView(form, cardParams());

        EditText titleInput = formInput(Strings.t(isBug ? "Short bug summary" : "Short feature title"), 1);
        form.addView(titleInput, matchWrap());

        EditText bodyInput = formInput(
            Strings.t(isBug ? "What happened and how to reproduce it?" : "Describe the feature and why it helps."), 5);
        LinearLayout.LayoutParams bodyParams = matchWrap();
        bodyParams.topMargin = dp(10);
        form.addView(bodyInput, bodyParams);

        final boolean[] includeDevice = {isBug};
        if (isBug) {
            LinearLayout metaCard = card();
            list.addView(metaCard, cardParams(10));
            metaCard.addView(switchRow(
                "Include device, patch info & logs",
                "App version, Android, device, enabled patches and recent logs.",
                true,
                checked -> includeDevice[0] = checked));
        }

        TextView submit = UiKit.cta(this, Strings.t("Submit via GitHub"), accent);
        LinearLayout.LayoutParams submitParams = matchWrap();
        submitParams.setMargins(dp(14), dp(16), dp(14), dp(8));
        submit.setOnClickListener(view -> submitFeedback(
            isBug,
            titleInput.getText().toString().trim(),
            bodyInput.getText().toString().trim(),
            includeDevice[0]));
        list.addView(submit, submitParams);

        list.addView(caption("Opens GitHub in your browser with your report pre-filled so you can review and post it."));
    }

    private EditText formInput(String hint, int minLines) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setHintTextColor(UiKit.MUTED);
        input.setTextColor(UiKit.TEXT);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        input.setSingleLine(minLines <= 1);
        if (minLines > 1) {
            input.setMinLines(minLines);
            input.setGravity(Gravity.TOP | Gravity.START);
        }
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        input.setBackground(UiKit.rounded(this, UiKit.elevated(), 10, UiKit.line()));
        return input;
    }

    private void submitFeedback(boolean isBug, String title, String details, boolean includeDevice) {
        if (title.isEmpty()) {
            Utils.toast(Strings.t("Please enter a title first."));
            return;
        }
        String prefix = isBug ? "[Bug] " : "[Request] ";
        String fullTitle = title.startsWith("[") ? title : prefix + title;
        StringBuilder body = new StringBuilder();
        body.append(isBug ? "### Description\n" : "### Feature Request\n");
        body.append(details.isEmpty() ? "_No additional details provided._" : details);
        if (includeDevice) {
            body.append("\n\n### Environment\n");
            body.append("- **App:** ").append(appVersion()).append('\n');
            body.append("- **Patch:** Showshin's Patches v").append(patchVersion()).append('\n');
            body.append("- **Device:** ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
            body.append("- **Android:** ").append(Build.VERSION.RELEASE)
                .append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
            body.append("- **Enabled patches:** ").append(enabledPatchSummary());
        }
        String fullLogs = (isBug && includeDevice) ? AppLog.recent(8000) : "";
        String urlLogs = (isBug && includeDevice) ? AppLog.recent(1400) : "";
        StringBuilder fullBuilder = new StringBuilder(body);
        if (!fullLogs.isEmpty()) {
            fullBuilder.append("\n\n<details>\n<summary>Recent app logs</summary>\n\n```\n")
                .append(fullLogs)
                .append("\n```\n</details>");
        }
        StringBuilder urlBuilder = new StringBuilder(body);
        if (!urlLogs.isEmpty()) {
            urlBuilder.append("\n\n<details>\n<summary>Recent app logs</summary>\n\n```\n")
                .append(urlLogs)
                .append("\n```\n</details>");
        }
        String fullBody = fullBuilder.toString();
        String urlBody = urlBuilder.toString();
        boolean copied = false;
        if (urlBody.length() > 2800 || fullLogs.length() > urlLogs.length()) {
            copyText(fullBody);
            copied = true;
            if (urlBody.length() > 2800) {
                urlBody = urlBody.substring(0, 2800) + "\n...(full report & logs copied to clipboard)";
            }
        }
        try {
            String url = ISSUES_URL
                + "?labels=" + (isBug ? "bug" : "enhancement")
                + "&title=" + URLEncoder.encode(fullTitle, "UTF-8")
                + "&body=" + URLEncoder.encode(urlBody, "UTF-8");
            if (copied) Utils.toast(Strings.t("Full report copied to clipboard."));
            browse(url);
        } catch (Throwable t) {
            copyText(fullTitle + "\n\n" + fullBody);
            Utils.toast(Strings.t("Report copied to clipboard."));
            browse(ISSUES_URL);
        }
    }

    private String appVersion() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info != null && info.versionName != null ? info.versionName : "unknown";
        } catch (Throwable ignored) {
            return "unknown";
        }
    }

    private String patchVersion() {
        return UiKit.patchVersion(this);
    }

    private String enabledPatchSummary() {
        StringBuilder sb = new StringBuilder();
        for (Features.Feature f : Features.patched()) {
            if (!Features.isEnabled(f.id)) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(f.id);
        }
        return sb.length() > 0 ? sb.toString() : "none";
    }

    private void copyText(String value) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Showshin Report", value));
        } catch (Throwable ignored) {
            // Clipboard unavailable.
        }
    }

    private void connectDiscord() {
        try {
            browse(DiscordAuth.begin(this));
        } catch (Throwable failure) {
            Utils.logError("Discord login could not start", failure);
            Utils.toast(Strings.t("Could not open Discord's login."));
        }
    }

    private void lichessMethodChoice() {
        list.addView(header("Analyze with Lichess"));
        boolean board = GameReview.LICHESS_BOARD.equals(GameReview.lichessMethod());
        list.addView(segments(
            new String[]{"Lichess's servers", "Analysis board"},
            new String[]{Strings.t("40/day"), Strings.t("No login")},
            board ? 1 : 0,
            index -> GameReview.setLichessMethod(index == 1 ? GameReview.LICHESS_BOARD : GameReview.LICHESS_SERVERS)),
            cardParams());
    }

    private void reviewSourcesChoice() {
        GameReview.Mode[] all = GameReview.availableModes();
        GameReview.Mode[] enabled = GameReview.enabledModes();
        list.addView(header("Review sources"));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int topCount = all.length == 4 ? 2 : Math.min(3, all.length);
        box.addView(reviewSourceRow(all, 0, topCount));
        if (all.length > topCount) {
            LinearLayout bottom = reviewSourceRow(all, topCount, all.length);
            LinearLayout.LayoutParams bp = matchWrap();
            bp.topMargin = dp(8);
            box.addView(bottom, bp);
        }
        list.addView(box, cardParams());
        list.addView(caption(enabled.length == 1
            ? "Opens directly without asking. Tap another to show the chooser."
            : "Pick one to review directly, or several to choose each time."));
    }

    private LinearLayout reviewSourceRow(GameReview.Mode[] modes, int start, int end) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = start; i < end; i++) {
            GameReview.Mode mode = modes[i];
            boolean on = GameReview.sourceEnabled(mode);
            FrameLayout card = new FrameLayout(this);
            card.setBackground(on
                ? UiKit.ripple(this, UiKit.elevated(), 12, accent | 0xFF000000)
                : UiKit.ripple(this, UiKit.surface(), 12, UiKit.line()));

            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER_HORIZONTAL);
            tile.setPadding(dp(8), dp(12), dp(8), dp(10));
            tile.setAlpha(on ? 1f : 0.42f);

            tile.addView(ReviewChooser.modeIcon(this, mode), new LinearLayout.LayoutParams(dp(28), dp(28)));

            TextView name = text(ReviewChooser.modeTitle(mode), 12.5f, UiKit.TEXT);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setGravity(Gravity.CENTER);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams np = matchWrap();
            np.topMargin = dp(7);
            tile.addView(name, np);

            TextView sub = text(ReviewChooser.modeBadge(mode), 10.5f, 0xFF8A8680);
            sub.setGravity(Gravity.CENTER);
            sub.setSingleLine(true);
            LinearLayout.LayoutParams sp = matchWrap();
            sp.topMargin = dp(1);
            tile.addView(sub, sp);

            card.addView(tile, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.TOP | Gravity.END);
            cp.setMargins(0, dp(7), dp(7), 0);
            card.addView(checkCircle(on), cp);

            card.setOnClickListener(v -> {
                if (GameReview.toggleSource(mode)) render();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > start) lp.setMarginStart(dp(8));
            row.addView(card, lp);
        }
        return row;
    }

    private View checkCircle(boolean on) {
        return new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path check = new Path();

            @Override
            protected void onDraw(Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float r = Math.min(cx, cy) - dp(1);
                if (on) {
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(accent | 0xFF000000);
                    canvas.drawCircle(cx, cy, r, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(1.6f));
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setStrokeJoin(Paint.Join.ROUND);
                    paint.setColor(UiKit.contrast(accent));
                    float s = r * 0.48f;
                    check.reset();
                    check.moveTo(cx - s, cy + s * 0.05f);
                    check.lineTo(cx - s * 0.22f, cy + s * 0.78f);
                    check.lineTo(cx + s * 1.02f, cy - s * 0.65f);
                    canvas.drawPath(check, paint);
                } else {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(1.2f));
                    paint.setColor(0xFF57534E);
                    canvas.drawCircle(cx, cy, r, paint);
                }
            }
        };
    }

    private View inlineRow(String title, String summary, View control) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(15), dp(12), dp(14), dp(12));
        row.setMinimumHeight(dp(56));
        row.addView(texts(title, summary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.setMarginStart(dp(10));
        row.addView(control, cp);
        return row;
    }

    private View miniSegments(String[] names, int selected, OnIndex onIndex) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBackground(UiKit.rounded(this, UiKit.well(), 9, UiKit.line()));
        row.setPadding(dp(3), dp(3), dp(3), dp(3));
        for (int i = 0; i < names.length; i++) {
            int index = i;
            boolean chosen = i == selected;
            TextView pill = text(names[i], 12.5f, chosen ? UiKit.contrast(accent) : 0xFF8A8680);
            pill.setTypeface(chosen ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            pill.setGravity(Gravity.CENTER);
            pill.setSingleLine(true);
            pill.setPadding(dp(12), dp(6), dp(12), dp(6));
            pill.setBackground(chosen
                ? UiKit.rounded(this, accent | 0xFF000000, 7, 0)
                : UiKit.ripple(this, Color.TRANSPARENT, 7, 0));
            pill.setOnClickListener(v -> onIndex.onIndex(index));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(dp(2));
            row.addView(pill, lp);
        }
        return row;
    }

    private View stepper(String label, boolean canMinus, boolean canPlus, Runnable onMinus, Runnable onPlus) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setBackground(UiKit.rounded(this, UiKit.well(), 11, UiKit.line()));
        box.setPadding(dp(3), dp(3), dp(3), dp(3));

        box.addView(stepBtn(false, canMinus, onMinus), new LinearLayout.LayoutParams(dp(30), dp(30)));
        TextView value = text(label, 13f, UiKit.TEXT);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        value.setGravity(Gravity.CENTER);
        value.setSingleLine(true);
        value.setMinimumWidth(dp(64));
        value.setPadding(dp(8), 0, dp(8), 0);
        box.addView(value);
        box.addView(stepBtn(true, canPlus, onPlus), new LinearLayout.LayoutParams(dp(30), dp(30)));
        return box;
    }

    private View stepBtn(boolean plus, boolean enabled, Runnable action) {
        View btn = new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            protected void onDraw(Canvas canvas) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f;
                float half = dp(5);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1.8f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(enabled ? UiKit.TEXT : 0xFF5A5752);
                canvas.drawLine(cx - half, cy, cx + half, cy, paint);
                if (plus) canvas.drawLine(cx, cy - half, cx, cy + half, paint);
            }
        };
        btn.setBackground(enabled
            ? UiKit.ripple(this, UiKit.elevated(), 8, UiKit.line())
            : UiKit.rounded(this, UiKit.surface(), 8, UiKit.line()));
        if (enabled) btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private View depthTrackRow(String title, String[] names, String[] subs, int selected, OnIndex onIndex) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(15), dp(12), dp(15), dp(13));

        TextView label = text(Strings.t(title), 14, UiKit.TEXT);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(label, matchWrap());

        int count = names.length;
        int[] current = {selected};
        View track = new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF bar = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                float w = getWidth(), h = getHeight();
                if (w <= 0 || count < 2) return;
                float cy = h / 2f;
                float stepW = w / count;
                float startX = stepW / 2f;
                float endX = w - stepW / 2f;
                float barH = dp(8);

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(UiKit.well());
                bar.set(startX, cy - barH / 2f, endX, cy + barH / 2f);
                canvas.drawRoundRect(bar, barH / 2f, barH / 2f, paint);

                float activeX = startX + (endX - startX) * current[0] / (float) (count - 1);
                paint.setColor(accent | 0xFF000000);
                bar.set(startX, cy - barH / 2f, activeX, cy + barH / 2f);
                canvas.drawRoundRect(bar, barH / 2f, barH / 2f, paint);

                float dotR = dp(4.5f);
                for (int i = 0; i < count; i++) {
                    float x = startX + (endX - startX) * i / (float) (count - 1);
                    if (i == current[0]) {
                        paint.setColor(UiKit.surface());
                        canvas.drawCircle(x, cy, dp(12.5f), paint);
                        paint.setColor(accent | 0xFF000000);
                        canvas.drawCircle(x, cy, dp(10f), paint);
                        paint.setColor(UiKit.contrast(accent));
                        canvas.drawCircle(x, cy, dp(3.5f), paint);
                    } else {
                        paint.setColor(UiKit.surface());
                        canvas.drawCircle(x, cy, dotR + dp(2), paint);
                        paint.setColor(i < current[0] ? (accent | 0xFF000000) : 0xFF4A4741);
                        canvas.drawCircle(x, cy, dotR, paint);
                    }
                }
            }
        };
        track.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_UP) {
                if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(action != MotionEvent.ACTION_UP);
                float w = v.getWidth();
                if (w > 0 && count > 1) {
                    float stepW = w / count;
                    float startX = stepW / 2f;
                    float span = w - stepW;
                    float ratio = span > 0 ? (event.getX() - startX) / span : 0f;
                    int idx = Math.max(0, Math.min(count - 1, Math.round(ratio * (count - 1))));
                    if (idx != current[0]) {
                        current[0] = idx;
                        v.invalidate();
                    }
                    if (action == MotionEvent.ACTION_UP && current[0] != selected) {
                        int chosen = current[0];
                        v.post(() -> onIndex.onIndex(chosen));
                    }
                }
                return true;
            }
            if (action == MotionEvent.ACTION_CANCEL && current[0] != selected) {
                int chosen = current[0];
                v.post(() -> onIndex.onIndex(chosen));
                return true;
            }
            return false;
        });
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
        tp.topMargin = dp(6);
        col.addView(track, tp);

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < count; i++) {
            int idx = i;
            boolean chosen = i == selected;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(2), dp(2), dp(2), dp(2));
            cell.setBackground(UiKit.ripple(this, Color.TRANSPARENT, 8, 0));

            TextView name = text(Strings.t(names[i]), 12f, chosen ? UiKit.TEXT : 0xFF8A8680);
            name.setTypeface(chosen ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            name.setGravity(Gravity.CENTER);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            cell.addView(name);

            if (subs != null && i < subs.length && subs[i] != null) {
                TextView sub = text(subs[i], 10.5f, chosen ? 0xFFB5B2AB : 0xFF68655F);
                sub.setTypeface(Typeface.MONOSPACE);
                sub.setGravity(Gravity.CENTER);
                cell.addView(sub);
            }
            cell.setOnClickListener(v -> onIndex.onIndex(idx));
            labels.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        col.addView(labels, matchWrap());
        return col;
    }

    private void reviewDepthChoice() {
        boolean lite = GameReview.hasLiteBinary(this) && GameReview.liteEngine();
        int offset = lite ? 1 : 0;
        int depth = Math.max(offset, GameReview.reviewDepthIndex());
        String[] allNodes = {"100k", "300k", "1M", "5M"};
        String[] dNames = lite
            ? new String[]{GameReview.REVIEW_DEPTH_NAMES[1], GameReview.REVIEW_DEPTH_NAMES[2], GameReview.REVIEW_DEPTH_NAMES[3]}
            : GameReview.REVIEW_DEPTH_NAMES;
        String[] dNodes = lite ? new String[]{"300k", "1M", "5M"} : allNodes;
        list.addView(header("Local Stockfish depth"));
        LinearLayout box = card();
        box.addView(depthTrackRow("Depth", dNames, dNodes, depth - offset, index -> {
            GameReview.setReviewDepthIndex(index + offset);
            render();
        }));
        list.addView(box, cardParams());
    }

    private View storageRow(String title, String summary, boolean canClear, Runnable onClear) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(15), dp(13), dp(14), dp(13));
        row.setMinimumHeight(dp(58));
        row.addView(texts(title, summary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (canClear) {
            View btn = UiKit.glyph(this, "glyph_utility_trashbin", UiKit.DANGER);
            if (btn instanceof ImageView) {
                ((ImageView) btn).setScaleType(ImageView.ScaleType.FIT_CENTER);
                btn.setPadding(dp(8), dp(8), dp(8), dp(8));
            } else {
                TextView fallback = text("×", 18, UiKit.DANGER);
                fallback.setGravity(Gravity.CENTER);
                btn = fallback;
            }
            btn.setContentDescription(Strings.t("Clear"));
            btn.setBackground(UiKit.ripple(this, Color.TRANSPARENT, 10, 0));
            btn.setOnClickListener(v -> onClear.run());
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(36), dp(36));
            bp.setMarginStart(dp(10));
            row.addView(btn, bp);
        }
        return row;
    }

    private void renderComputerReview() {
        boolean busy = computerWorker != null;
        String host = BridgeSettings.host();
        String token = BridgeSettings.token();
        boolean configured = !host.isEmpty() && !token.isEmpty();

        LinearLayout conn = card();
        conn.setPadding(dp(14), dp(14), dp(14), dp(14));

        // Status header (shows live ping result inline instead of a popup)
        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(this);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        int dotColor = Boolean.FALSE.equals(lastPingOk) ? UiKit.DANGER
            : (configured || Boolean.TRUE.equals(lastPingOk)) ? (accent | 0xFF000000) : UiKit.MUTED;
        d.setColor(dotColor);
        dot.setBackground(d);
        statusRow.addView(dot, new LinearLayout.LayoutParams(dp(8), dp(8)));
        String statusText = lastPingMessage != null ? lastPingMessage
            : Strings.t(configured ? "sf-bridge configured" : "Not configured");
        TextView st = text(statusText, 13, Boolean.FALSE.equals(lastPingOk) ? UiKit.DANGER : UiKit.TEXT);
        st.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        stp.setMarginStart(dp(8));
        statusRow.addView(st, stp);
        conn.addView(statusRow, matchWrap());

        // Address + Token elevated box
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setBackground(UiKit.rounded(this, UiKit.elevated(), 12, UiKit.line()));
        fields.setClipToOutline(true);
        fields.addView(kvRow("Computer address", host.isEmpty() ? Strings.t("Not set") : BridgeSettings.address(),
            busy ? null : this::askComputerAddress));
        fields.addView(divider(12));
        fields.addView(kvRow("Token", token.isEmpty() ? Strings.t("Not set") : "••••" + token.substring(Math.max(0, token.length() - 4)),
            busy ? null : this::askComputerToken));
        fields.addView(divider(12));
        String fp = BridgeSettings.fingerprint();
        fields.addView(kvRow("TLS fingerprint", fp.isEmpty() ? Strings.t("Auto-pin on first connect") : BridgeSettings.shortFingerprint(fp),
            busy ? null : this::askComputerFingerprint));
        LinearLayout.LayoutParams fpParams = matchWrap();
        fpParams.topMargin = dp(12);
        conn.addView(fields, fpParams);

        // 2-up Test + Benchmark buttons
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        TextView testBtn = UiKit.secondaryButton(this, Strings.t(busy && !benchmarkingComputer ? "Checking…" : "Test the connection"));
        testBtn.setSingleLine(true);
        testBtn.setEllipsize(TextUtils.TruncateAt.END);
        if (!busy) testBtn.setOnClickListener(v -> testComputerBridge());
        else testBtn.setAlpha(0.55f);
        LinearLayout.LayoutParams bp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp1.setMarginEnd(dp(8));
        btns.addView(testBtn, bp1);

        TextView benchBtn = text(Strings.t(busy && benchmarkingComputer ? "Benchmarking…" : "Benchmark"), 13.5f, accent);
        benchBtn.setTypeface(Typeface.DEFAULT_BOLD);
        benchBtn.setGravity(Gravity.CENTER);
        benchBtn.setSingleLine(true);
        benchBtn.setEllipsize(TextUtils.TruncateAt.END);
        benchBtn.setPadding(dp(12), dp(11), dp(12), dp(11));
        benchBtn.setBackground(UiKit.ripple(this, UiKit.alpha(accent, 0x26), 12, accent | 0xFF000000));
        if (!busy) benchBtn.setOnClickListener(v -> benchmarkComputer());
        else benchBtn.setAlpha(0.55f);
        btns.addView(benchBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams rowP = matchWrap();
        rowP.topMargin = dp(12);
        conn.addView(btns, rowP);
        list.addView(conn, cardParams(8));

        list.addView(header("Computer Stockfish depth"));
        list.addView(segments(GameReview.REVIEW_DEPTH_NAMES, GameReview.computerDepthIndex(),
            GameReview::setComputerDepthIndex), cardParams());
        list.addView(caption("A phone budget is seconds here; Standard or Deep is enough."));

        int[] threadChoices = {0, 2, 4, 6, 8, 12};
        String[] threadNames = {"Auto", "2", "4", "6", "8", "12"};
        int selected = 0;
        for (int i = 1; i < threadChoices.length; i++) {
            if (threadChoices[i] == BridgeSettings.threads()) selected = i;
        }
        list.addView(header("Computer Stockfish threads"));
        list.addView(segments(threadNames, selected, index -> BridgeSettings.setThreads(threadChoices[index])),
            cardParams());
        list.addView(caption("Auto uses the optimal thread count reported by the computer."));

        // Inline benchmark results card right below on the page (no popup dialog)
        if (lastBenchmark != null || lastBenchmarkError != null) {
            list.addView(header("Benchmark results"));
            list.addView(buildInlineBenchmarkCard(), cardParams());
        }
    }

    private View buildInlineBenchmarkCard() {
        LinearLayout box = card();
        box.setPadding(dp(16), dp(14), dp(16), dp(16));
        if (lastBenchmarkError != null) {
            box.addView(text(lastBenchmarkError, 13.5f, UiKit.DANGER));
            return box;
        }
        BridgeBenchmark.Report report = lastBenchmark;
        String sub = Strings.t("Startup") + " " + String.format(Locale.ROOT, "%.2fs", report.startupMillis / 1000f)
            + " · " + report.threads + " " + Strings.t("threads") + " · " + report.hashMb + " MB hash";
        TextView subView = text(sub, 12.5f, UiKit.MUTED);
        subView.setTypeface(Typeface.MONOSPACE);
        box.addView(subView);

        long maxMs = 1;
        for (long ms : report.millis) if (ms > maxMs) maxMs = ms;
        String[] depthNames = GameReview.REVIEW_DEPTH_NAMES;
        for (int i = 0; i < BridgeBenchmark.BUDGETS.length; i++) {
            long nodes = BridgeBenchmark.BUDGETS[i];
            String label = nodes >= 1_000_000 ? (nodes / 1_000_000) + "M" : (nodes / 1_000) + "k";
            String name = i < depthNames.length ? Strings.t(depthNames[i]) : "";

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView left = text(label + (name.isEmpty() ? "" : " · " + name), 13, UiKit.TEXT);
            left.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView right = text(String.format(Locale.ROOT, "%.2fs", report.millis[i] / 1000f), 13, UiKit.TEXT);
            right.setTypeface(Typeface.MONOSPACE);
            row.addView(right);

            LinearLayout.LayoutParams rp = matchWrap();
            rp.topMargin = dp(i == 0 ? 12 : 10);
            box.addView(row, rp);

            float frac = Math.max(0.06f, (float) report.millis[i] / (float) maxMs);
            LinearLayout track = new LinearLayout(this);
            track.setOrientation(LinearLayout.HORIZONTAL);
            track.setBackground(UiKit.rounded(this, UiKit.elevated(), 99, 0));
            track.setClipToOutline(true);
            View fill = new View(this);
            fill.setBackground(UiKit.rounded(this, accent | 0xFF000000, 99, 0));
            track.addView(fill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, frac));
            if (frac < 1f) {
                track.addView(new View(this), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f - frac));
            }
            LinearLayout.LayoutParams barP = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
            barP.topMargin = dp(5);
            box.addView(track, barP);
        }
        return box;
    }

    private View kvRow(String key, String value, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(11), dp(12), dp(11));
        if (onClick != null) row.setBackground(UiKit.ripple(this));
        TextView k = text(Strings.t(key), 13, UiKit.MUTED);
        row.addView(k);
        TextView v = text(value, 13, UiKit.TEXT);
        v.setTypeface(Typeface.MONOSPACE);
        v.setGravity(Gravity.END);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        vp.setMarginStart(dp(12));
        row.addView(v, vp);
        if (onClick != null) row.setOnClickListener(view -> onClick.run());
        return row;
    }

    private void renderNetworkScan() {
        String host = BridgeSettings.host();
        list.addView(header("This network"));
        LinearLayout rows = card();
        list.addView(rows, cardParams());
        rows.addView(infoRow("Computer address", host.isEmpty() ? "Not set" : BridgeSettings.address()));
        rows.addView(divider(16));
        rows.addView(actionRow(scanningNetwork ? "Checking…" : "Find on the network",
            Strings.t("Sweeps this Wi-Fi on port") + " " + BridgeSettings.port() + ".",
            scanningNetwork ? null : this::findComputerBridge));
        rows.addView(divider(16));
        rows.addView(switchRow("Find the computer automatically",
            "When no address answers, a review sweeps the Wi-Fi once.",
            BridgeSettings.autoScan(), BridgeSettings::setAutoScan));

        // Inline scan results (no popup dialog)
        if (lastScanResult != null) {
            list.addView(header("Scan results"));
            LinearLayout scanCard = card();
            list.addView(scanCard, cardParams());
            if (lastScanResult.devices.isEmpty()) {
                scanCard.addView(infoRow("No sf-bridge found",
                    Strings.t("Nothing answered on port") + " " + lastScanPort + " (" + lastScanResult.scanned + ")."));
            } else {
                for (int i = 0; i < lastScanResult.devices.size(); i++) {
                    BridgeDiscovery.Device device = lastScanResult.devices.get(i);
                    if (i > 0) scanCard.addView(divider(16));
                    scanCard.addView(actionRow(device.label(), device.host + ":" + device.port, () -> useBridge(device)));
                }
            }
        }

        // Inline saved addresses (no popup dialog)
        List<String> saved = BridgeSettings.saved();
        list.addView(header("Saved addresses"));
        LinearLayout savedCard = card();
        list.addView(savedCard, cardParams());
        if (saved.isEmpty()) {
            savedCard.addView(infoRow("None yet: saved after a review connects.", null));
        } else {
            for (int i = 0; i < saved.size(); i++) {
                String addr = saved.get(i);
                if (i > 0) savedCard.addView(divider(16));
                savedCard.addView(actionRow(addr, null, () -> {
                    BridgeSettings.use(addr);
                    render();
                    Toast.makeText(this, Strings.t("Address set to") + " " + addr, Toast.LENGTH_SHORT).show();
                }));
            }
            savedCard.addView(divider(16));
            savedCard.addView(actionRow("Forget all", null, () -> {
                BridgeSettings.forgetAll();
                render();
            }));
        }
        list.addView(caption("Keep only an address your router does not hand out by lease."));
    }

    private void askComputerAddress() {
        Activity owner = activity();
        if (owner == null) return;
        String host = BridgeSettings.host();
        EditText field = formInput("192.168.1.10:7892", 1);
        field.setText(host.isEmpty() ? "" : host + ":" + BridgeSettings.port());
        UiKit.showDialog(owner, Strings.t("Computer address"), null, field,
            Strings.t("Save"), () -> {
                BridgeSettings.setHost(field.getText().toString());
                render();
            }, Strings.t("Cancel"), null, accent);
    }

    private void askComputerToken() {
        Activity owner = activity();
        if (owner == null) return;
        EditText field = formInput("sf-bridge token", 1);
        field.setText(BridgeSettings.token());
        UiKit.showDialog(owner, Strings.t("Bridge token"), null, field,
            Strings.t("Save"), () -> {
                if (!BridgeSettings.setToken(field.getText().toString())) {
                    Utils.toast(Strings.t("Could not save the token: secure storage is unavailable."));
                }
                render();
            }, Strings.t("Cancel"), null, accent);
    }

    private void askComputerFingerprint() {
        Activity owner = activity();
        if (owner == null) return;
        EditText field = formInput("SHA-256 fingerprint (leave blank to auto-pin)", 2);
        field.setText(BridgeSettings.fingerprint());
        UiKit.showDialog(owner, Strings.t("TLS fingerprint"),
            Strings.t("Matches the tlsFingerprint printed when sf-bridge starts. Leave blank to auto-pin on next manual connection."),
            field, Strings.t("Save"), () -> {
                String raw = field.getText().toString();
                if (!raw.trim().isEmpty() && BridgeSettings.normalizeFingerprint(raw).isEmpty()) {
                    Utils.toast(Strings.t("Invalid fingerprint: it must be 64 hex characters (SHA-256)."));
                    return;
                }
                BridgeSettings.setFingerprint(raw);
                render();
            }, Strings.t("Cancel"), null, accent);
    }

    private void findComputerBridge() {
        if (scanningNetwork) return;
        final int port = BridgeSettings.port();
        scanningNetwork = true;
        render();
        new Thread(() -> {
            BridgeDiscovery.Result result;
            try {
                result = BridgeDiscovery.find(port);
            } catch (RuntimeException e) {
                result = BridgeDiscovery.Result.NONE;
            }
            final BridgeDiscovery.Result found = result;
            runOnUiThread(() -> {
                scanningNetwork = false;
                if (!alive()) return;
                lastScanResult = found;
                lastScanPort = port;
                if (found.devices.size() == 1) useBridge(found.devices.get(0));
                else render();
            });
        }, "MorpheBridgeDiscovery").start();
    }

    private void useBridge(BridgeDiscovery.Device device) {
        BridgeSettings.setPort(device.port);
        BridgeSettings.setHost(device.host);
        if (!device.fingerprint.isEmpty()) BridgeSettings.setFingerprint(device.fingerprint);
        BridgeSettings.remember(device.host, device.port);
        render();
        Toast.makeText(this, "Address set to " + device.host + ":" + device.port, Toast.LENGTH_SHORT).show();
    }

    private void testComputerBridge() {
        if (computerWorker != null) return;
        benchmarkingComputer = false;
        computerWorker = new Thread(() -> {
            String problem = NetEngine.ping();
            runOnUiThread(() -> {
                lastPingOk = problem == null;
                lastPingMessage = problem == null ? Strings.t("Stockfish is ready") : problem;
                finishComputerAction();
            });
        }, "MorpheBridgeTest");
        render();
        computerWorker.start();
    }

    private void benchmarkComputer() {
        if (computerWorker != null) return;
        benchmarkingComputer = true;
        lastBenchmarkError = null;
        computerWorker = new Thread(() -> {
            BridgeBenchmark.Report report = null;
            String error = null;
            try {
                report = BridgeBenchmark.run();
            } catch (IOException e) {
                error = e.getMessage() == null ? e.toString() : e.getMessage();
            }
            BridgeBenchmark.Report finalReport = report;
            String finalError = error;
            runOnUiThread(() -> {
                lastBenchmark = finalReport;
                lastBenchmarkError = finalError;
                if (finalReport != null) {
                    lastPingOk = true;
                    lastPingMessage = Strings.t("Stockfish is ready");
                }
                finishComputerAction();
            });
        }, "MorpheBridgeBenchmark");
        render();
        computerWorker.start();
    }

    private boolean finishComputerAction() {
        computerWorker = null;
        if (!alive() || !Features.PAGE_COMPUTER_REVIEW.equals(page)) return false;
        render();
        return true;
    }

    private boolean alive() {
        return !closed;
    }

    private void renderPuzzles() {
        list.addView(header("Your rating"));
        LinearLayout rating = card();
        list.addView(rating, cardParams());

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(16), dp(14), dp(16), dp(12));
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.VERTICAL);
        TextView value = text(LichessPuzzles.ratingText(), 34, UiKit.TEXT);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        stats.addView(value);
        TextView record = text(LichessPuzzles.solvedCount() + " " + Strings.t("solved")
            + ", " + LichessPuzzles.failedCount() + " " + Strings.t("failed"),
            12.5f, UiKit.MUTED);
        stats.addView(record);
        top.addView(stats, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView logo = UiKit.glyph(this, "morphe_logo_lichess", 0);
        if (logo != null) top.addView(logo, new LinearLayout.LayoutParams(dp(42), dp(42)));
        rating.addView(top, matchWrap());

        rating.addView(divider(16));
        rating.addView(actionRow("Reset rating", "Start over from 1500; it settles again.", () -> {
            LichessPuzzles.resetRating();
            render();
        }));

        list.addView(header("Sync Elo"));
        list.addView(syncEloCard(), cardParams());

        list.addView(header("Puzzles"));
        int target = LichessPuzzles.targetRating();
        list.addView(segments(new String[]{"Match my rating", "Choose a rating"}, target > 0 ? 1 : 0,
            index -> LichessPuzzles.setTargetRating(index == 1 ? Math.max(target, LichessPuzzles.rating()) : 0)),
            cardParams());
        if (target > 0) list.addView(ratingSlider(target), cardParams(8));

        list.addView(header("Offline puzzles"));
        list.addView(offlinePuzzles(), cardParams());
        list.addView(caption("Lichess's puzzles, solved offline and rated on this phone."));
    }

    private LinearLayout syncEloCard() {
        LinearLayout card = card();
        card.setPadding(dp(16), dp(14), dp(16), dp(14));

        int src = LichessPuzzles.syncSource();
        int cat = LichessPuzzles.syncCategory();
        card.addView(segments(new String[]{"Lichess", "Chess.com"}, src, index -> {
            LichessPuzzles.setSyncSource(index);
            render();
        }), matchWrap());

        LinearLayout.LayoutParams gap = matchWrap();
        gap.topMargin = dp(10);
        card.addView(segments(new String[]{"Puzzle", "Rapid", "Blitz"}, cat, index -> {
            LichessPuzzles.setSyncCategory(index);
            render();
        }), gap);

        EditText userField = null;
        boolean canSync = true;
        LinearLayout.LayoutParams authP = matchWrap();
        authP.topMargin = dp(10);
        if (src == LichessPuzzles.SOURCE_LICHESS) {
            String acc = LichessPuzzles.lichessAccount();
            if (acc.isEmpty()) {
                TextView loginBtn = UiKit.secondaryButton(this, Strings.t("Log in to Lichess"));
                loginBtn.setOnClickListener(v -> LichessPuzzles.loginLichess(activity(), this::render));
                card.addView(loginBtn, authP);
            } else {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                TextView accLabel = text(Strings.t("Connected") + ": " + acc, 13, UiKit.TEXT);
                row.addView(accLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView outBtn = UiKit.secondaryButton(this, Strings.t("Log out"));
                outBtn.setOnClickListener(v -> LichessPuzzles.logoutLichess(this::render));
                row.addView(outBtn);
                card.addView(row, authP);
            }
            userField = formInput(Strings.t("Lichess username"), 1);
            userField.setText(LichessPuzzles.syncUsername(src));
            LinearLayout.LayoutParams inputP = matchWrap();
            inputP.topMargin = dp(10);
            card.addView(userField, inputP);
        } else {
            String chessUser = LichessPuzzles.chessComAccount();
            canSync = !chessUser.isEmpty();
            String label = canSync ? "Chess.com: " + chessUser : Strings.t("Log in to Chess.com first");
            card.addView(text(label, 13.5f, canSync ? UiKit.TEXT : UiKit.MUTED), authP);
        }

        final EditText lichessInput = userField;
        boolean busy = LichessPuzzles.syncingElo();
        TextView btn = UiKit.cta(this, Strings.t(busy ? "Syncing Elo…" : "Sync Elo"), accent);
        btn.setEnabled(!busy && canSync);
        btn.setOnClickListener(v -> {
            if (!LichessPuzzles.syncingElo()) {
                String u = lichessInput != null ? lichessInput.getText().toString() : LichessPuzzles.chessComAccount();
                LichessPuzzles.syncElo(src, cat, u, this::render);
            }
        });
        LinearLayout.LayoutParams btnP = matchWrap();
        btnP.topMargin = dp(10);
        card.addView(btn, btnP);

        String status = LichessPuzzles.syncStatusText();
        if (!status.isEmpty()) {
            TextView note = text(status, 12.5f, UiKit.MUTED);
            LinearLayout.LayoutParams noteP = matchWrap();
            noteP.topMargin = dp(8);
            card.addView(note, noteP);
        }
        return card;
    }

    private LinearLayout offlinePuzzles() {
        LinearLayout offline = card();
        Integer progress = LichessPuzzles.downloadProgress();
        boolean deleting = LichessPuzzles.deleting();
        if (deleting) progress = -1;
        int[] counts = progress == null ? LichessPuzzles.counts(this::render) : null;
        String status = deleting ? Strings.t("Deleting…")
            : progress != null ? Strings.t("Downloading…") + (progress >= 0 ? " " + progress + "%" : "")
            : counts == null ? Strings.t("Counting the puzzles on this phone…")
            : counts[0] == 0 ? Strings.t("None on this phone yet")
            : String.format(Locale.ROOT, "%,d " + Strings.t("puzzles on this phone") + ", %,d " + Strings.t("solved"),
                counts[0], counts[1]);
        TextView statusText = text(status, 14, UiKit.TEXT);
        statusText.setPadding(dp(16), dp(14), dp(16), dp(14));
        offline.addView(statusText);
        if (progress != null) {
            ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setIndeterminate(progress < 0);
            bar.setMax(100);
            bar.setProgress(Math.max(0, progress));
            bar.setProgressTintList(ColorStateList.valueOf(accent | 0xFF000000));
            bar.setIndeterminateTintList(ColorStateList.valueOf(accent | 0xFF000000));
            LinearLayout.LayoutParams barParams = matchWrap();
            barParams.setMargins(dp(16), 0, dp(16), dp(14));
            offline.addView(bar, barParams);
            list.postDelayed(this::render, 500);
        } else {
            String[] names = LichessPuzzles.packNames();
            String[] sizes = LichessPuzzles.packSizes();
            for (int i = 0; i < names.length; i++) {
                int pack = i;
                offline.addView(divider(16));
                String packLabel = Strings.t("Download") + " " + Strings.t(names[i]) + " " + Strings.t("puzzles");
                offline.addView(actionRow(packLabel, sizes[i], () -> {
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

    // ==================== SHARED UI BUILDERS ====================

    private TextView headline(String value) {
        TextView headline = text(Strings.t(value), 24, UiKit.TEXT);
        headline.setTypeface(Typeface.DEFAULT_BOLD);
        headline.setPadding(dp(18), dp(14), dp(18), dp(4));
        return headline;
    }

    private TextView lead(String value) {
        TextView lead = text(Strings.t(value), 14, UiKit.MUTED);
        lead.setPadding(dp(18), dp(4), dp(18), dp(4));
        lead.setLineSpacing(dp(2), 1f);
        return lead;
    }

    private View ratingSlider(int rating) {
        LinearLayout row = card();
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView label = text(Strings.t("Puzzles near") + " " + rating, 14, UiKit.TEXT);
        row.addView(label);
        SeekBar slider = new SeekBar(this);
        slider.setMax((3000 - 400) / 25);
        slider.setProgress((Math.max(400, Math.min(3000, rating)) - 400) / 25);
        slider.setProgressTintList(ColorStateList.valueOf(accent | 0xFF000000));
        slider.setThumbTintList(ColorStateList.valueOf(accent | 0xFF000000));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                label.setText(Strings.t("Puzzles near") + " " + (400 + value * 25));
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {
                LichessPuzzles.setTargetRating(400 + bar.getProgress() * 25);
            }
        });
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(8);
        row.addView(slider, params);
        return row;
    }

    private View infoRow(String title, String summary) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(16), dp(10));
        row.addView(texts(title, summary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private View actionRow(String title, String summary, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setMinimumHeight(dp(54));
        if (action != null) row.setBackground(UiKit.ripple(this));
        TextView titleText = text(Strings.t(title), 14.5f, action == null ? UiKit.MUTED : accent);
        titleText.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(titleText);
        if (summary != null) {
            TextView detail = text(Strings.t(summary), 12, UiKit.MUTED);
            detail.setPadding(0, dp(2), 0, 0);
            box.addView(detail);
        }
        row.addView(box, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (action != null) {
            row.addView(text("›", 18, UiKit.MUTED));
            row.setOnClickListener(view -> action.run());
        }
        return row;
    }

    private View boardPreview(int dark, int light) {
        return new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path clip = new Path();
            private final RectF bounds = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                float size = Math.min(getWidth() / 8f, getHeight() / 2f);
                float left = (getWidth() - size * 8) / 2f;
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
        return new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path clip = new Path();
            private final RectF bounds = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                float side = Math.min(getWidth(), getHeight());
                float ring = dp(2.5f);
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
                    paint.setColor(accent | 0xFF000000);
                    bounds.inset(-ring, -ring);
                    canvas.drawRoundRect(bounds, dp(8), dp(8), paint);
                }
            }
        };
    }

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
                canvas.drawCircle(cx, cy, selected ? radius - dp(3.5f) : radius, paint);
                if (!selected) return;
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(UiKit.TEXT);
                canvas.drawCircle(cx, cy, radius, paint);
                float s = radius * 0.30f;
                check.reset();
                check.moveTo(cx - s, cy);
                check.lineTo(cx - s * 0.25f, cy + s * 0.75f);
                check.lineTo(cx + s * 1.1f, cy - s * 0.7f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setColor(UiKit.contrast(color));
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

        TextView button = UiKit.cta(this, "Play", color);
        button.setPadding(dp(26), dp(10), dp(26), dp(13));
        row.addView(button);

        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setGravity(Gravity.END);
        UiKit.PillSwitch sample = new UiKit.PillSwitch(this, true, false, color, null);
        sample.setClickable(false);
        side.addView(sample);
        TextView link = text("Best move", 14, color | 0xFF000000);
        link.setTypeface(Typeface.DEFAULT_BOLD);
        link.setPadding(0, dp(6), 0, 0);
        side.addView(link, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(side, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        column.addView(row);

        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setBackground(UiKit.rounded(this, Color.TRANSPARENT, 8, 0));
        strip.setClipToOutline(true);
        for (int shade : ladder) {
            View swatch = new View(this);
            swatch.setBackgroundColor(shade);
            strip.addView(swatch, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        LinearLayout.LayoutParams stripParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(18));
        stripParams.topMargin = dp(14);
        column.addView(strip, stripParams);
        return column;
    }

    private interface OnIndex {
        void onIndex(int index);
    }

    private View segments(String[] names, int selected, OnIndex onIndex) {
        return segments(names, null, selected, onIndex);
    }

    private View segments(String[] names, String[] subs, int selected, OnIndex onIndex) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBackground(UiKit.rounded(this, UiKit.well(), 12, UiKit.line()));
        row.setPadding(dp(4), dp(4), dp(4), dp(4));
        int ink = UiKit.contrast(accent);
        int subInk = (ink & 0x00FFFFFF) | 0xCC000000;
        for (int i = 0; i < names.length; i++) {
            int index = i;
            boolean chosen = i == selected;
            LinearLayout pill = new LinearLayout(this);
            pill.setOrientation(LinearLayout.VERTICAL);
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(dp(6), dp(subs != null ? 8 : 9), dp(6), dp(subs != null ? 8 : 9));
            pill.setBackground(chosen
                ? UiKit.rounded(this, accent | 0xFF000000, 9, 0)
                : UiKit.ripple(this, Color.TRANSPARENT, 9, 0));

            TextView title = text(Strings.t(names[i]), 13, chosen ? ink : 0xFF8A8680);
            title.setTypeface(chosen ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            title.setGravity(Gravity.CENTER);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            pill.addView(title);

            if (subs != null && i < subs.length && subs[i] != null) {
                TextView sub = text(subs[i], 10.5f, chosen ? subInk : 0xFF68655F);
                sub.setGravity(Gravity.CENTER);
                sub.setSingleLine(true);
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                sp.topMargin = dp(1);
                pill.addView(sub, sp);
            }

            pill.setOnClickListener(view -> {
                onIndex.onIndex(index);
                render();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.setMarginStart(dp(4));
            row.addView(pill, lp);
        }
        return row;
    }

    private View featureRow(Features.Feature feature) {
        boolean on = Features.isEnabled(feature.id);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));

        LinearLayout mainPart = new LinearLayout(this);
        mainPart.setOrientation(LinearLayout.HORIZONTAL);
        mainPart.setGravity(Gravity.CENTER_VERTICAL);
        mainPart.setPadding(dp(16), dp(13), dp(8), dp(13));
        mainPart.setMinimumHeight(dp(64));
        mainPart.setBackground(UiKit.ripple(this));

        View glyph = UiKit.glyph(this, feature.icon, on ? accent : UiKit.MUTED);
        if (glyph != null) mainPart.addView(glyph, new LinearLayout.LayoutParams(dp(20), dp(20)));
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textParams.setMarginStart(glyph != null ? dp(12) : 0);
        mainPart.addView(texts(feature.title, feature.summary), textParams);
        if (feature.page != null) {
            TextView chevron = text("›", 18, UiKit.MUTED);
            chevron.setPadding(dp(6), 0, dp(2), 0);
            mainPart.addView(chevron);
        }
        row.addView(mainPart, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        UiKit.PillSwitch toggle = new UiKit.PillSwitch(this, on, false, accent,
            checked -> onFeatureToggled(feature.id, checked));
        if (feature.page != null) mainPart.setOnClickListener(v -> open(feature.page));
        else mainPart.setOnClickListener(v -> toggle.toggle());

        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.setMarginStart(dp(6));
        sp.setMarginEnd(dp(14));
        row.addView(toggle, sp);
        return row;
    }

    private LinearLayout texts(String title, String summary) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView t = text(Strings.t(title), 14, UiKit.TEXT);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(t);
        if (summary != null) {
            TextView detail = text(Strings.t(summary), 12, UiKit.MUTED);
            detail.setPadding(0, dp(2), 0, 0);
            box.addView(detail);
        }
        return box;
    }

    private View switchRow(String title, String summary, boolean checked, UiKit.OnChecked onChecked) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(15), dp(14));
        row.setMinimumHeight(dp(58));
        row.setBackground(UiKit.ripple(this));
        row.addView(texts(title, summary), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        UiKit.PillSwitch toggle = new UiKit.PillSwitch(this, checked, false, accent, onChecked);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.setMarginStart(dp(12));
        row.addView(toggle, sp);
        row.setOnClickListener(view -> toggle.toggle());
        return row;
    }

    private View reorderRow(String title, boolean checked, UiKit.OnChecked onChecked, Runnable up, Runnable down) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(6), dp(8), dp(6));
        row.setMinimumHeight(dp(52));

        TextView label = text(title, 14.5f, checked ? UiKit.TEXT : UiKit.MUTED);
        UiKit.PillSwitch toggle = new UiKit.PillSwitch(this, checked, false, accent, isChecked -> {
            label.setTextColor(isChecked ? UiKit.TEXT : UiKit.MUTED);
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

    private View colorRow(String title, int color, ColorPicker.Listener onColor) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(15), dp(10), dp(15), dp(10));
        row.setMinimumHeight(dp(54));
        row.setBackground(UiKit.ripple(this));
        View box = new View(this);
        box.setBackground(UiKit.rounded(this, color | 0xFF000000, 7, 0x33FFFFFF));
        row.addView(box, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView label = text(Strings.t(title), 14.5f, UiKit.TEXT);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginStart(dp(14));
        row.addView(label, lp);
        TextView hex = text(String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF), 13.5f, UiKit.MUTED);
        hex.setTypeface(Typeface.MONOSPACE);
        row.addView(hex);
        row.setOnClickListener(view -> {
            Activity owner = activity();
            if (owner == null) return;
            ColorPicker.show(owner, title, color, picked -> {
                onColor.onColor(picked);
                render();
            });
        });
        return row;
    }

    private View choice(View swatch, int sizeDp, String name, boolean selected, Runnable onClick) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);
        cell.setPadding(dp(4), dp(10), dp(4), dp(8));
        cell.setBackground(UiKit.ripple(this));
        cell.addView(swatch, new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        TextView label = text(name, 11.5f, selected ? accent : UiKit.MUTED);
        if (selected) label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        label.setPadding(0, dp(4), 0, 0);
        cell.addView(label, matchWrap());
        cell.setOnClickListener(view -> onClick.run());
        return cell;
    }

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
        for (int i = cells.size() % columns; i > 0 && i < columns; i++) {
            row.addView(new View(this), new LinearLayout.LayoutParams(0, 0, 1f));
        }
        return grid;
    }

    private View arrow(boolean up, Runnable action) {
        int color = action == null ? 0x33FFFFFF : UiKit.TEXT;
        View arrow = UiKit.glyph(this, up ? "glyph_arrow_chevron_top" : "glyph_arrow_chevron_bottom", color);
        if (arrow instanceof ImageView) ((ImageView) arrow).setScaleType(ImageView.ScaleType.CENTER);
        else {
            TextView tv = text(up ? "▲" : "▼", 15, color);
            tv.setGravity(Gravity.CENTER);
            arrow = tv;
        }
        arrow.setContentDescription(up ? "Move up" : "Move down");
        arrow.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        if (action != null) {
            arrow.setBackground(UiKit.ripple(this));
            arrow.setOnClickListener(view -> action.run());
        }
        return arrow;
    }

    private View buildRestartBar() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(14), dp(10));
        restartMessage = text(Strings.t("Restart the app to apply your changes"), 13, UiKit.TEXT);
        row.addView(restartMessage, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        restartButton = UiKit.cta(this, Strings.t("Restart"), Accent.current());
        restartButton.setOnClickListener(v -> restartApp());
        row.addView(restartButton);
        return row;
    }

    private LinearLayout buildToolbar() {
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(14), dp(10), dp(14), dp(10));

        toolbar.addView(UiKit.backButton(this, () -> { if (!goBack()) close(); }));

        LinearLayout titleStack = new LinearLayout(this);
        titleStack.setOrientation(LinearLayout.VERTICAL);
        LinearLayout titleLine = new LinearLayout(this);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);

        sparkleWrap = new LinearLayout(this);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.setMarginEnd(dp(6));
        titleLine.addView(sparkleWrap, sp);

        titleView = text(TITLE, 17, UiKit.TEXT);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleLine.addView(titleView);
        titleStack.addView(titleLine);

        subtitleView = text("", 11.5f, UiKit.MUTED);
        subtitleView.setPadding(0, dp(1), 0, 0);
        titleStack.addView(subtitleView);

        LinearLayout.LayoutParams tsp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tsp.setMarginStart(dp(12));
        toolbar.addView(titleStack, tsp);

        langPill = text("EN", 12, UiKit.TEXT);
        langPill.setTypeface(Typeface.DEFAULT_BOLD);
        langPill.setPadding(dp(11), dp(7), dp(11), dp(7));
        langPill.setOnClickListener(v -> pickLanguage());
        toolbar.addView(langPill);
        return toolbar;
    }

    private LinearLayout card() { return UiKit.card(this); }
    private LinearLayout.LayoutParams cardParams() { return cardParams(0); }

    private LinearLayout.LayoutParams cardParams(int topDp) {
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(dp(16), dp(topDp), dp(16), 0);
        return params;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private TextView header(String value) {
        TextView header = text(Strings.t(value).toUpperCase(Locale.ROOT), 11f, 0xFF8A8680);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setLetterSpacing(0.08f);
        header.setPadding(dp(20), dp(20), dp(20), dp(8));
        return header;
    }

    private View divider(int startDp) {
        View divider = new View(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        params.setMarginStart(dp(startDp));
        divider.setLayoutParams(params);
        divider.setBackgroundColor(UiKit.line());
        return divider;
    }

    private TextView caption(String value) {
        TextView caption = text(Strings.t(value), 12, UiKit.MUTED);
        caption.setPadding(dp(18), dp(10), dp(18), dp(4));
        return caption;
    }

    private TextView text(String value, float sp, int color) {
        return UiKit.text(this, value, sp, color);
    }

    private int dp(float value) {
        return UiKit.dp(this, value);
    }
}
