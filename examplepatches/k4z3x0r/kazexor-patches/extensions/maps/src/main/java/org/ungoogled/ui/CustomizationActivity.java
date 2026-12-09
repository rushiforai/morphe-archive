package org.ungoogled.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;

/**
 * "Customization" screen, reached from the account sheet. Laid out like Maps'
 * own Settings screen (account sheet -> Settings): a 22 sp left-aligned title
 * with Maps' own close icon (gs_close_vd_theme_24) on the right, then plain
 * rows -- 16 sp title, 14 sp summary, 60 dp tall, no icons, no cards -- with
 * sizes measured pixel-for-pixel against that screen. Each toggle is shown
 * only when the patch it controls was included when Maps was patched.
 */
public final class CustomizationActivity extends Activity {
    // Maps' own palette: light = white / grey900 text / grey700 summary; dark = Material 3
    // neutral6 surface (#131314) / neutral90 text; Black theme = pure black surface.
    private static final int BG = 0xFFFFFFFF, TEXT = 0xFF1B1B1F, SUMMARY = 0xFF5F6368;
    private static final int BG_D = 0xFF131314, TEXT_D = 0xFFE3E3E3, SUMMARY_D = 0xFFC4C7C5;
    /**
     * Which page of this same screen: the main list; one of its sections (UI, Hide Telemetry,
     * Misc Features); or a page with its own account sheet row (Power Saving Options, Waze & external data source).
     */
    static final String EXTRA_PAGE = "org.ungoogled.ui.page";
    static final String PAGE_POWER = "power", PAGE_WAZE = "waze", PAGE_UI = "ui", PAGE_HIDE = "hide", PAGE_MISC = "misc", PAGE_CAR = "car", PAGE_NAV = "nav", PAGE_TOOLS = "tools";

    private String t(String vi, String en) {
        return app.zaxor.extension.maps.MapsI18n.t(this, vi, en);
    }

    private String title(String page) {
        if (PAGE_POWER.equals(page)) return t("Tiết kiệm pin điều hướng", "Power Saving Options");
        if (PAGE_WAZE.equals(page)) return t("Camera tốc độ & Nguồn ngoài", "Speed Cameras & External Alerts");
        if (PAGE_UI.equals(page)) return t("Giao diện & Hiển thị", "UI & Display");
        if (PAGE_HIDE.equals(page)) return t("Chặn quảng cáo & Quyền riêng tư", "Ads, Clutter & Privacy");
        if (PAGE_NAV.equals(page)) return t("Điều hướng, HUD & Giọng nói", "Navigation, HUD & Voice");
        if (PAGE_MISC.equals(page)) return t("Ngoại tuyến, Đã lưu & Mạng", "Offline, Saved & Network");
        if (PAGE_CAR.equals(page)) return "Android Auto";
        if (PAGE_TOOLS.equals(page)) return t("Sao lưu, Ngôn ngữ & Chẩn đoán", "Backup, Language & Diagnostics");
        return t("Tùy chỉnh Zaxor Maps", "Zaxor Maps Customization");
    }
    private boolean dark, black;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private TextView proxySub;
    private TextView playingMediaSub;
    private static final int REQUEST_SAVE_DEBUG_LOG = 9412;
    private static final String STATE_DEBUG_LOG_FILE = "zaxor_debug_log_file";
    private java.io.File pendingDebugLog;

    private AuroraTokens.BrandSpec mapsBrandSpec() {
        boolean vi = "vi".equalsIgnoreCase(app.zaxor.extension.maps.MapsI18n.t(this, "vi", "en"));
        String hostVer = AuroraHubChrome.resolveHostVersion(this);
        String[] changelog = vi
                ? new String[]{
                        "Hệ giao diện tương lai Aurora X0R: 14 chủ đề, 0.25× AGSL Aurora, Vòng Bento & 5 chế độ hiệu năng",
                        "Tìm kiếm nhanh không dấu & Hồ sơ lái xe 1 chạm",
                        "Tối ưu màn hình 120Hz/144Hz, tương phản WCAG 2.1 AA & kính mờ Glassmorphism",
                        "Đầy đủ tính năng Google Maps X0R: HUD tốc độ, Camera tốc độ, Waze/Flitsmeister, Android Auto & BYD EV"
                }
                : new String[]{
                        "Aurora X0R futuristic UI: 14 themes, 0.25× AGSL Aurora, Bento Ring Gauge & 5 Adaptive Perf Modes",
                        "Live accent-insensitive Search + 1-tap Curated Driving Profiles",
                        "120Hz/144Hz refresh tuning, WCAG 2.1 AA contrast guard & frosted Glassmorphism",
                        "Complete Google Maps X0R suite: Live HUD, Speed Cameras, Waze/Flitsmeister, Android Auto & BYD EV"
                };
        return new AuroraTokens.BrandSpec(
                "Maps X0R",
                vi ? "Aurora X0R • Dẫn đường & An toàn • 100% Non-Root" : "Aurora X0R • Navigation & Privacy • 100% Non-Root",
                app.zaxor.extension.maps.BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF14B8A6,
                0xFF38BDF8,
                0xFF34D399,
                "https://github.com/K4Z3X0R/kazexor-patches",
                changelog
        );
    }

    private boolean isViUi() {
        return "vi".equalsIgnoreCase(t("vi", "en"));
    }

    private String proxySummary() {
        String effective = Shapes.proxy(this);
        return effective.isEmpty() ? "Off" : effective;
    }

    @Override protected void onResume() {
        super.onResume();
        screenVisible = true;
        app.zaxor.extension.maps.MapsPrivacyShield.onResume(this);
        if (proxySub != null) proxySub.setText(proxySummary());
        if (playingMediaSub != null) playingMediaSub.setText(playingMediaSummary(true));
        if (!liveUpdaters.isEmpty()) {
            liveHandler.removeCallbacks(liveTick);
            liveHandler.postDelayed(liveTick, 1000L);
        }
    }

    @Override protected void onPause() {
        screenVisible = false;
        liveHandler.removeCallbacks(liveTick);
        if (app.zaxor.extension.maps.ZaxorMapsPrefs.APP_LOCK_ENABLED
                || app.zaxor.extension.maps.ZaxorMapsPrefs.PRIVACY_SHIELD_MODE != 0) {
            AuroraComponents.dismissAllForActivity(this);
        }
        super.onPause();
        app.zaxor.extension.maps.MapsPrivacyShield.onPause(this);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        if (requestCode == app.zaxor.extension.maps.MapsAppLock.REQUEST_CODE_KEYGUARD
                || requestCode == app.zaxor.extension.maps.MapsAppLock.REQUEST_CODE_CONFIRM_CHANGE) {
            app.zaxor.extension.maps.MapsAppLock.onActivityResult(this, requestCode, resultCode);
            return;
        }
        if (app.zaxor.extension.maps.ZaxorDiagnosticsDialog.handleSafResult(this, requestCode, resultCode, data, this::recreate)) {
            return;
        }
        if (app.zaxor.extension.maps.MapsVietmapWidget.handleBindResult(this, requestCode, resultCode, data)) {
            Toast.makeText(this,
                    app.zaxor.extension.maps.MapsVietmapWidget.isWidgetBound(this)
                            ? t("Đã kết nối Widget cảnh báo VIETMAP LIVE!", "VIETMAP LIVE Alert Widget connected!")
                            : t("Đã hủy kết nối Widget VIETMAP LIVE", "VIETMAP LIVE widget bind cancelled"),
                    Toast.LENGTH_SHORT).show();
            recreate();
            return;
        }
        if (requestCode == REQUEST_SAVE_DEBUG_LOG && pendingDebugLog != null) {
            java.io.File archive = pendingDebugLog;
            pendingDebugLog = null;
            android.net.Uri destination = (resultCode == RESULT_OK && data != null) ? data.getData() : null;
            if (destination == null) {
                archive.delete();
                return;
            }
            android.content.Context app = getApplicationContext();
            new Thread(() -> {
                try (java.io.InputStream in = new java.io.FileInputStream(archive);
                     java.io.OutputStream out = app.getContentResolver().openOutputStream(destination, "wt")) {
                    if (out == null) throw new java.io.IOException("Could not open ZIP destination");
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) >= 0) {
                        out.write(buf, 0, n);
                    }
                    out.flush();
                } catch (java.io.IOException | RuntimeException e) {
                    runOnUiThread(() -> reportDebugExportError(app, e));
                    return;
                } finally {
                    archive.delete();
                }
                runOnUiThread(() -> Toast.makeText(app, t("Đã lưu log debug", "Debug logs saved"), Toast.LENGTH_SHORT).show());
            }, "maps-debug-save").start();
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private int bg() { return aurora != null ? aurora.bgMid : (black ? 0xFF000000 : dark ? BG_D : BG); }
    private int text() { return aurora != null ? aurora.textPrimary : (dark ? TEXT_D : TEXT); }
    private int summary() { return aurora != null ? aurora.textSecondary : (dark ? SUMMARY_D : SUMMARY); }

    /** Same override configuration every Maps Activity gets from the patched base class. */
    @Override protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Shapes.wrap(base));
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        Screens.prepare(this);
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            String name = savedInstanceState.getString(STATE_DEBUG_LOG_FILE);
            if (name != null) {
                java.io.File restored = new java.io.File(getCacheDir(), new java.io.File(name).getName());
                if (restored.isFile()) pendingDebugLog = restored;
            }
        }
        // Follow Maps' theme, not the system's: Maps decides dark/light from its own
        // settings_preference/dark_mode (ON | OFF | FOLLOW_SYSTEM), see Shapes.enforceDark.
        black = Shapes.BLACK;
        String darkMode = getSharedPreferences("settings_preference", MODE_PRIVATE).getString("dark_mode", "FOLLOW_SYSTEM");
        boolean systemNight = (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        boolean hostDark = black || "ON".equals(darkMode) || (!"OFF".equals(darkMode) && systemNight);
        auroraConfig = AuroraConfig.load(this);
        aurora = AuroraTokens.resolve(this, hostDark, auroraConfig, mapsBrandSpec());
        dark = aurora.dark;
        String page = getIntent().getStringExtra(EXTRA_PAGE);
        String pageTitle = title(page);
        setTitle(pageTitle);
        if (getActionBar() != null) getActionBar().hide();
        try {
            AuroraMotion.applyWindowChrome(getWindow(), aurora, auroraConfig);
            getWindow().getDecorView().setBackgroundColor(bg());
        } catch (Throwable ignored) {
            getWindow().getDecorView().setBackgroundColor(bg());
            Res.applySystemBarAppearance(this, dark);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        if (AuroraConfig.hasLanguageModeStored(this)) {
            String globalLang = AuroraConfig.getLanguageMode(this);
            if (!globalLang.equals(app.zaxor.extension.maps.MapsI18n.getLanguageMode(this))) {
                app.zaxor.extension.maps.MapsI18n.setLanguageMode(this, globalLang);
            }
        }
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(root,
                app.zaxor.aurora.AuroraI18n.resolveForAurora(this, isViUi()));
        root.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int[] sb = Shapes.barInsets(insets, false);
            int gutter = AuroraMotion.computeSideGutterPx(this, Math.max(sb[0], sb[2]), dp(680));
            v.setPadding(sb[0] + gutter, sb[1], sb[2] + gutter, sb[3]);
            return insets;
        });

        boolean isSubPage = page != null && !page.isEmpty();
        // Futuristic frosted Aurora top bar (on main hub, Hero owns [Surface, Studio, About] so zero duplication)
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(10), dp(14), dp(10));
        header.setBackgroundColor(AuroraTokens.withAlpha(aurora.dockBg, aurora.dark ? 215 : 235));

        if (isSubPage) {
            View backBtn = AuroraComponents.makeIconButton(this, aurora, AuroraGraphics.Icon.BACK,
                    aurora.textPrimary, t("Quay lại", "Back"), v -> finish());
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(44), dp(44));
            blp.rightMargin = dp(10);
            header.addView(backBtn, blp);
        }

        TextView title = new TextView(this);
        title.setText(pageTitle);
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        if (isSubPage) {
            View studioBtn = AuroraComponents.makeIconButton(this, aurora, AuroraGraphics.Icon.PALETTE,
                    aurora.accentInk, t("Aurora Studio", "Aurora Theme Studio"),
                    v -> AuroraThemeStudioDialog.show(this, mapsBrandSpec(), isViUi(), this::recreate));
            LinearLayout.LayoutParams slpHdr = new LinearLayout.LayoutParams(dp(44), dp(44));
            slpHdr.rightMargin = dp(6);
            header.addView(studioBtn, slpHdr);

            View modeBtn = AuroraComponents.makeIconButton(this, aurora,
                    aurora.dark ? AuroraGraphics.Icon.SUN : AuroraGraphics.Icon.MOON,
                    AuroraTokens.ensureReadableInk(aurora.accentSecondary, aurora.chipBg, 4.5),
                    t("Đổi Sáng/Tối/AMOLED", "Cycle Surface Mode"), v -> {
                        AuroraConfig.cycleSurfaceMode(this);
                        recreate();
                    });
            LinearLayout.LayoutParams mlpHdr = new LinearLayout.LayoutParams(dp(44), dp(44));
            mlpHdr.rightMargin = dp(6);
            header.addView(modeBtn, mlpHdr);
        }

        View closeBtn = AuroraComponents.makeIconButton(this, aurora, AuroraGraphics.Icon.CLOSE,
                aurora.textSecondary, "Close", v -> finish());
        header.addView(closeBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));
        root.addView(header);

        View headerLine = new View(this);
        headerLine.setBackgroundColor(aurora.divider);
        root.addView(headerLine, new LinearLayout.LayoutParams(-1, Math.max(1, dp(1))));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(12), dp(8), dp(12), dp(24));

        if (PAGE_POWER.equals(page)) buildPowerPage(body);
        else if (PAGE_WAZE.equals(page)) buildWazePage(body);
        else if (PAGE_UI.equals(page)) buildUiPage(body);
        else if (PAGE_HIDE.equals(page)) buildHidePage(body);
        else if (PAGE_NAV.equals(page)) buildNavPage(body);
        else if (PAGE_MISC.equals(page)) buildMiscPage(body);
        else if (PAGE_CAR.equals(page)) buildCarPage(body);
        else if (PAGE_TOOLS.equals(page)) buildToolsPage(body);
        else buildMainPage(body);

        ScrollView sv = new ScrollView(this);
        sv.addView(body);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));

        // Deferred non-destructive Aurora frosted Restart bar
        restartBar = new LinearLayout(this);
        restartBar.setOrientation(LinearLayout.HORIZONTAL);
        restartBar.setGravity(Gravity.CENTER_VERTICAL);
        restartBar.setBackground(AuroraGraphics.makeGlassCard(this, aurora, true, false, aurora.warning));
        restartBar.setPadding(dp(14), dp(10), dp(14), dp(10));
        restartBar.setVisibility(View.GONE);
        TextView rMsg = new TextView(this);
        rMsg.setText(t("Có thay đổi cần khởi động lại Maps", "Restart Maps to apply changes"));
        rMsg.setTextColor(aurora.textPrimary);
        rMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        restartBar.addView(rMsg, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView rBtn = AuroraComponents.makeButton(this, aurora, t("Khởi động lại", "Restart now"), 0, v -> Shapes.restart(this));
        rBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        restartBar.addView(rBtn);
        LinearLayout.LayoutParams rBarLp = new LinearLayout.LayoutParams(-1, -2);
        rBarLp.setMargins(dp(12), dp(4), dp(12), dp(8));
        root.addView(restartBar, rBarLp);

        setContentView(root);
    }

    private LinearLayout restartBar;
    private boolean screenVisible = false;
    private final java.util.List<Runnable> liveUpdaters = new java.util.ArrayList<>();
    private final Handler liveHandler = new Handler(Looper.getMainLooper());
    private final Runnable liveTick = new Runnable() {
        @Override
        public void run() {
            if (!screenVisible || isFinishing() || isDestroyed()) return;
            for (Runnable r : liveUpdaters) {
                try { r.run(); } catch (Throwable t) { android.util.Log.w("UA", "customization status", t); }
            }
            liveHandler.postDelayed(this, 1000L);
        }
    };

    /** The main Zaxor Maps Aurora X0R Control Hub: Living Hero, frosted search, Profiles & glass categories. */
    private void buildMainPage(LinearLayout body) {
        // Living Aurora Hero Dashboard with real active / total Maps feature counts
        int[] mapsCounts = app.zaxor.extension.maps.ZaxorMapsPrefs.countActiveAndPatched();
        View hero = AuroraHubChrome.buildHeroDashboard(
                this, mapsBrandSpec(), auroraConfig, aurora,
                mapsCounts[0], mapsCounts[1],
                isViUi(), this::recreate, null);
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(-1, -2);
        heroLp.bottomMargin = dp(10);
        body.addView(hero, heroLp);

        // Real-time frosted Aurora accent-insensitive search bar
        final String[] queryHolder = {""};
        final LinearLayout sectionsContainer = new LinearLayout(this);
        sectionsContainer.setOrientation(LinearLayout.VERTICAL);
        View searchWrap = AuroraComponents.makeSearchBar(this, aurora,
                t("Tìm cài đặt (đen, 120hz, pip…)", "Search settings (dark, 120hz, pip…)"),
                "",
                new android.text.TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        queryHolder[0] = app.zaxor.extension.maps.MapsI18n.normalizeSearch(s == null ? "" : s.toString());
                        String q = queryHolder[0];
                        for (int i = 0; i < sectionsContainer.getChildCount(); i++) {
                            View child = sectionsContainer.getChildAt(i);
                            if (q.isEmpty()) {
                                child.setVisibility(View.VISIBLE);
                            } else {
                                String hay = app.zaxor.extension.maps.MapsI18n.normalizeSearch(collectTexts(child));
                                child.setVisibility(hay.contains(q) ? View.VISIBLE : View.GONE);
                            }
                        }
                    }
                    @Override public void afterTextChanged(android.text.Editable s) {}
                });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.bottomMargin = dp(8);
        body.addView(searchWrap, slp);

        // Master Pause switch
        final boolean[] syncingMasterPause = {false};
        final Switch masterPause = new Switch(this);
        masterPause.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.isMasterPaused());
        body.addView(toggleRow(
                t("Tạm dừng toàn bộ (Master Pause)", "Master Pause"),
                t("Tạm tắt mọi công tắc tùy chỉnh để so sánh hoặc gỡ lỗi (không ảnh hưởng kết nối Play Services)",
                        "Temporarily pause all optional runtime overrides for troubleshooting"),
                masterPause));
        masterPause.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
            if (syncingMasterPause[0]) return;
            app.zaxor.extension.maps.ZaxorMapsPrefs.setMasterPaused(this, on);
            restartSoon(b);
        });

        // 1-Tap Curated Driving Profiles
        if (app.zaxor.extension.maps.ZaxorMapsPrefs.drivingProfilesPatched()) {
            android.widget.HorizontalScrollView hsv = new android.widget.HorizontalScrollView(this);
            hsv.setHorizontalScrollBarEnabled(false);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(16), dp(4), dp(16), dp(8));
            final Object[] undoSnapshot = new Object[1];
            Runnable captureUndo = () -> {
                if (undoSnapshot[0] == null) {
                    undoSnapshot[0] = new Object[]{
                            app.zaxor.extension.maps.ZaxorMapsPrefs.isMasterPaused(),
                            app.zaxor.extension.maps.ZaxorMapsPrefs.LIVE_HUD,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.KEEP_AWAKE,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.CLEAN_SHARE,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.AUTO_NIGHT_DIMMER,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.NIGHT_TINT_MODE,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TUNNEL_AUTO_DIM,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.PRIVACY_SHIELD_MODE,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.DISABLE_SURVEYS,
                    };
                }
            };
            String[] pNames = {
                    t("Đi làm hàng ngày", "Daily Commute"),
                    t("Lái xe ban đêm", "Night Driver"),
                    t("Bảo mật tối đa", "Privacy Shield"),
                    t("Mặc định gốc", "Pure Stock"),
                    t("Hoàn tác", "Undo"),
            };
            Runnable[] pActions = {
                    () -> {
                        captureUndo.run();
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setMasterPaused(this, false);
                        syncingMasterPause[0] = true; masterPause.setChecked(false); syncingMasterPause[0] = false;
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_LIVE_HUD, true);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_KEEP_AWAKE, true);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_CLEAN_SHARE, true);
                        Toast.makeText(this, t("Đã bật hồ sơ Đi làm hàng ngày", "Applied Daily Commute profile"), Toast.LENGTH_SHORT).show();
                    },
                    () -> {
                        captureUndo.run();
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setMasterPaused(this, false);
                        syncingMasterPause[0] = true; masterPause.setChecked(false); syncingMasterPause[0] = false;
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AUTO_NIGHT_DIMMER, true);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_TINT_MODE, app.zaxor.extension.maps.MapsScreenComfort.TINT_AMBER);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TUNNEL_AUTO_DIM, true);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_KEEP_AWAKE, true);
                        Toast.makeText(this, t("Đã bật hồ sơ Lái xe ban đêm (Hổ phách + Hầm)", "Applied Night Driver profile (Amber + Tunnel)"), Toast.LENGTH_SHORT).show();
                    },
                    () -> {
                        captureUndo.run();
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setMasterPaused(this, false);
                        syncingMasterPause[0] = true; masterPause.setChecked(false); syncingMasterPause[0] = false;
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_CLEAN_SHARE, true);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_PRIVACY_SHIELD_MODE, app.zaxor.extension.maps.MapsPrivacyShield.MODE_FULL_SHIELD);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DISABLE_SURVEYS, true);
                        app.zaxor.extension.maps.MapsPrivacyShield.onResume(this);
                        Toast.makeText(this, t("Đã bật hồ sơ Bảo mật tối đa", "Applied Privacy Shield profile"), Toast.LENGTH_SHORT).show();
                    },
                    () -> {
                        captureUndo.run();
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setMasterPaused(this, true);
                        syncingMasterPause[0] = true; masterPause.setChecked(true); syncingMasterPause[0] = false;
                        Toast.makeText(this, t("Đã bật Master Pause (Chế độ gốc)", "Master Pause ON (Pure Stock)"), Toast.LENGTH_SHORT).show();
                        restartSoon(row);
                    },
                    () -> {
                        if (!(undoSnapshot[0] instanceof Object[])) {
                            Toast.makeText(this, t("Chưa có hồ sơ nào để hoàn tác", "No profile change to undo"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Object[] snap = (Object[]) undoSnapshot[0];
                        undoSnapshot[0] = null;
                        boolean prevPaused = (Boolean) snap[0];
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setMasterPaused(this, prevPaused);
                        syncingMasterPause[0] = true; masterPause.setChecked(prevPaused); syncingMasterPause[0] = false;
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_LIVE_HUD, (Boolean) snap[1]);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_KEEP_AWAKE, (Boolean) snap[2]);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_CLEAN_SHARE, (Boolean) snap[3]);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AUTO_NIGHT_DIMMER, (Boolean) snap[4]);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_TINT_MODE, (Integer) snap[5]);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TUNNEL_AUTO_DIM, (Boolean) snap[6]);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_PRIVACY_SHIELD_MODE, (Integer) snap[7]);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DISABLE_SURVEYS, (Boolean) snap[8]);
                        app.zaxor.extension.maps.MapsPrivacyShield.onResume(this);
                        Toast.makeText(this, t("Đã hoàn tác hồ sơ lái xe", "Reverted driving profile"), Toast.LENGTH_SHORT).show();
                    },
            };
            for (int i = 0; i < pNames.length; i++) {
                final int idx = i;
                TextView chip = AuroraComponents.makeChip(this, aurora, pNames[i], false, aurora.jewel(i),
                        v -> pActions[idx].run());
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
                if (i > 0) clp.leftMargin = dp(8);
                row.addView(chip, clp);
            }
            hsv.addView(row);
            body.addView(hsv);
        }

        body.addView(sectionsContainer);

        section(sectionsContainer, PAGE_UI, names(
                Shapes.blackThemePatched(), t("Chủ đề đen AMOLED", "Black theme"),
                Shapes.lightMapPatched(), t("Bản đồ sáng trên nền tối", "Light map"),
                Shapes.highRefreshPatched(), "120 Hz",
                Shapes.rectShapesPatched(), t("Bo góc vuông", "Rectangle shapes"),
                Shapes.mapRegionPatched(), t("Vùng bản đồ", "Map region"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.alwaysScalebarPatched(), t("Luôn hiện thước tỷ lệ", "Always scale bar"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.hideWatermarkPatched(), t("Ẩn logo Google góc bản đồ", "Hide map watermark"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.fontScalePatched(), t("Cỡ chữ UI tùy chỉnh", "Custom font scale"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.customDensityPatched(), t("Mật độ hiển thị DPI tùy chỉnh", "Custom display density (DPI)"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.screenComfortPatched(), t("Tăng sáng & làm dịu đêm", "Brightness & night dimmer"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.autoNightDimmerPatched(), t("Hẹn giờ làm dịu ban đêm tự động", "Scheduled auto night dimmer"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.displayControlPatched(), t("Khóa xoay & toàn màn hình", "Orientation & immersive"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.keepAwakePatched(), t("Giữ sáng màn hình", "Keep screen awake"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.disableHapticsPatched(), t("Tắt rung phản hồi", "Disable haptics"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.doubleBackExitPatched(), t("Chạm 2 lần Back để thoát", "Double-back to exit"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.liveHudPatched(), t("HUD tốc độ & la bàn GPS", "Live GPS HUD")));
        section(sectionsContainer, PAGE_HIDE, names(
                Shapes.hideAdsPatched(), t("Quảng cáo & Tài trợ", "Sponsored ads"),
                Shapes.hideExplorePatched(), t("Bảng Khám phá", "Explore sheet"),
                Shapes.hideTabsPatched(), t("Thanh tab đáy", "Bottom tabs"),
                Shapes.hideDirectoryPatched(), t("Gợi ý địa chỉ", "Suggestions"),
                Shapes.hideAiPatched(), t("Tóm tắt Gemini AI", "AI summaries"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.hideAskMapsPatched(), t("Ẩn Ask Maps & quảng bá Gemini", "Hide Ask Maps & Gemini promos"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.disableVideoAutoplayPatched(), t("Chặn tự phát video địa điểm", "Disable video autoplay"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.disableSurveysPatched(), t("Tắt khảo sát & lắc gửi phản hồi", "Disable surveys & shake feedback"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.hideLiveViewPatched(), t("Ẩn nút camera AR Live View", "Hide Live View AR"),
                Shapes.screenshotSharePatched(), t("Chặn popup chụp màn hình", "Hide screenshot share"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.cleanSharePatched(), t("Xóa mã theo dõi link chia sẻ", "Clean share links"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.updateBypassPatched(), t("Chặn nhắc cập nhật", "Bypass update prompts"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.installerSpoofPatched(), t("Giả lập nguồn Play Store", "Spoof Play Store installer"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.appLockPatched(), t("Khóa ứng dụng sinh trắc / PIN", "Biometric / PIN app lock"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.privacyShieldPatched(), t("Ẩn Đa nhiệm & chống chụp màn hình", "Recents & screenshot shield")));
        section(sectionsContainer, PAGE_NAV, names(
                Shapes.navZoomPatched(), t("Nút zoom điều hướng", "Nav zoom controls"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.unlockSpeedLimitsPatched(), t("Mở khóa mục giới hạn tốc độ", "Unlock speed limits"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.unlockSpeedCamAlertsPatched(), t("Mở khóa âm thanh cảnh báo camera", "Unlock speed-cam full audio"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.unlock3dNavPatched(), t("Mở khóa tòa nhà 3D dẫn đường", "Unlock 3D nav buildings"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.parkingSpotPatched(), t("Lưu vị trí đỗ xe & hẹn giờ", "Parking spot saver & timer"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.tripComputerPatched(), t("Đồng hồ chuyến đi & tính xăng/điện", "Trip computer & fuel/EV cost"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.speedLimitAlertPatched(), t("Cảnh báo giới hạn tốc độ cá nhân", "Personal speed limit alert"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.drivingGuardPatched(), t("Nhắc nghỉ chống mệt mỏi khi lái xe", "Driving fatigue & break guard"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.thermalShieldPatched(), t("Theo dõi nhiệt độ pin & chống quá nhiệt", "Battery thermal & overheat shield"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.emergencySosPatched(), t("Thẻ tọa độ khẩn cấp SOS ngoại tuyến", "Emergency SOS location card"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.quickNotesPatched(), t("Sổ điểm đánh dấu & ghi chú ngoại tuyến", "Offline quick waypoint notes"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.cockpitNightVisionPatched(), t("Lọc đêm buồng lái & tự tối vào hầm", "Cockpit night-vision & tunnel auto-dimmer"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.compassRadarPatched(), t("La bàn số & radar tìm xe đỗ", "Digital compass & parked-car radar"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.gpxWaypointImporterPatched(), t("Nhập tọa độ GPX ngoại tuyến", "Offline GPX waypoint importer"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.nightDashboardDimmerPatched(), t("Lọc dịu OLED HUD lái xe đêm", "Night driving OLED HUD dimmer"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.navThermalGovernorPatched(), t("Ổn định khung hình theo nhiệt độ", "Thermal-aware nav frame governor"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.batterySaverGpsNoticePatched(), t("Cảnh báo GPS khi Tiết kiệm pin", "Battery-saver GPS accuracy pill"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.offlineTripNotesPatched(), t("Sổ ghi chú tuyến & điểm dừng offline", "Offline route & stop notes vault"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.highContrastTurnCardsPatched(), t("Thẻ chỉ đường tương phản cao (WCAG AA)", "High-contrast turn cards (WCAG AA)"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.gpxRecorderPatched(), t("Ghi hành trình GPX & tọa độ", "GPX trip recorder"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.showNavIconsPatched(), t("Hiện đủ biểu tượng khi dẫn đường", "Show all map icons"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.navatarAllModesPatched(), t("Xe 3D mọi chế độ", "3D vehicle all modes"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.reviewCountsPatched(), t("Số đánh giá khi tìm đường", "Review counts"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.pipPatched(), t("Hình trong hình (PiP)", "Picture-in-picture"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.noLiveUpdatePatched(), t("Tắt Live Update", "No Live Update"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.elevateNavButtonsPatched(), t("Nâng nút điều hướng phải", "Elevate nav buttons"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.systemVoicePatched(), t("Giọng đọc hệ thống TTS", "System TTS voice"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.elevenLabsPatched(), "ElevenLabs AI",
                app.zaxor.extension.maps.ZaxorMapsPrefs.ttsEnhancePatched(), t("Khởi động sẵn & ưu tiên TTS", "TTS warmup & synthesized speech"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.navAudioRoutingPatched(), t("Kênh âm thanh điều hướng (BYD/Riêng)", "Nav audio channel (BYD/Custom)"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.evBatteryIconPatched(), t("Biểu tượng pin EV", "EV battery pill"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.bydBatteryPatched(), t("Pin & tầm chạy BYD", "BYD EV card")));
        section(sectionsContainer, PAGE_WAZE, names(
                Shapes.speedingChimePatched(), t("Chuông quá tốc độ", "Speeding chime"),
                Shapes.speedCamerasPatched(), t("Camera tốc độ OSM", "OSM Speed cameras"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.blitzerMobilePatched(), t("Bẫy tốc độ lưu động Blitzer.de", "Blitzer mobile traps"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.vietMapAlertsPatched(), t("Cài đặt nhanh app đồng hành VIETMAP / WYN / Waze Mod", "VIETMAP / WYN / Waze Mod companion setup"),
                Shapes.flockCamerasPatched(), t("Camera Flock ALPR", "Flock cameras"),
                Shapes.wazeAlertsPatched(), t("Cảnh báo Waze/Flitsmeister", "Third-party alerts")));
        section(sectionsContainer, PAGE_POWER, names(
                Shapes.powerSavingPatched(), t("Chế độ siêu tiết kiệm pin Pixel", "Pixel power saving mode")));
        section(sectionsContainer, PAGE_CAR, names(
                Shapes.carOptionsPatched(), t("Vệ tinh, xe 3D, khởi động", "Satellite, navatar, startup"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.aaAnyModePatched(), t("Mọi phương tiện & xe máy 2 bánh", "Any travel mode & two-wheeler"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.bydMotionSensorsPatched(), t("Cảm biến quán tính BYD IMU", "BYD dead-reckoning IMU")));
        section(sectionsContainer, PAGE_MISC, names(
                Shapes.betterOfflinePatched(), t("Bản đồ ngoại tuyến mở rộng", "Better offline maps"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.allowOfflineMobileDataPatched(), t("Tải bản đồ offline qua 4G/5G", "Allow offline maps over mobile data"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.externalLinksPatched(), t("Mở link Apple Maps / OSM / Waze / Bing", "Open Apple Maps / OSM / Waze links"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.virtualLocationPatched(), t("GPS ảo & bảo mật vị trí", "Virtual GPS & privacy mask"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.homeWorkChipsPatched(), t("Lối tắt Nhà & Cơ quan", "Home & Work shortcuts"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.labelSuggestionsPatched(), t("Gợi ý nhãn địa điểm cục bộ", "Label search suggestions"),
                app.zaxor.extension.maps.ZaxorMapsPrefs.shortLinkExpandPatched(), t("Mở link rút gọn maps.app.goo.gl", "Expand short Maps links"),
                Shapes.locationSourcePatched(), t("Nguồn vị trí GPS", "Location source"),
                Shapes.proxyPatched(), "Proxy",
                Shapes.playingMediaPatched(), t("Đồng bộ nhạc đang phát", "Follow playing media")));
        section(sectionsContainer, PAGE_TOOLS, t("Tiếng Việt / English · Sao lưu File & JSON · Đặt lại · Chẩn đoán", "Language · File & JSON Backup · Reset · Diagnostics"));
    }

    private static String collectTexts(View v) {
        if (v instanceof TextView) return ((TextView) v).getText().toString();
        if (v instanceof android.view.ViewGroup) {
            StringBuilder sb = new StringBuilder();
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                sb.append(' ').append(collectTexts(vg.getChildAt(i)));
            }
            return sb.toString();
        }
        return "";
    }

    /** A section's glass card row: preserves childAt(0)=text column contract while adding a luminous chevron. */
    private void section(LinearLayout body, String page, String holds) {
        if (holds == null) return;
        LinearLayout r = rowBase(title(page), holds);
        AuroraGraphics.IconMedallionView chev = new AuroraGraphics.IconMedallionView(
                this, AuroraGraphics.Icon.CHEVRON, aurora.accent, aurora);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(28), dp(28));
        clp.leftMargin = dp(10);
        r.addView(chev, clp);
        AuroraMotion.attachSpringPress(r, aurora);
        r.setOnClickListener(v -> {
            AuroraConfig.recordRecent(this, "maps_" + page);
            startActivity(Screens.intent(this, CustomizationActivity.class).putExtra(EXTRA_PAGE, page));
        });
        body.addView(r);
    }

    /** "A, B & C" of the names whose patch is present, from (present, name) pairs; null when none is. */
    private static String names(Object... pairs) {
        java.util.List<String> present = new java.util.ArrayList<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) if ((Boolean) pairs[i]) present.add((String) pairs[i + 1]);
        if (present.isEmpty()) return null;
        if (present.size() == 1) return present.get(0);
        return String.join(", ", present.subList(0, present.size() - 1)) + " & " + present.get(present.size() - 1);
    }

    /** Android Auto: car map options + any travel mode / two-wheeler controls. */
    private void buildCarPage(LinearLayout body) {
        if (Shapes.carOptionsPatched()) {
            Switch satellite = new Switch(this);
            satellite.setChecked(Shapes.carSatelliteEnabled(this));
            body.addView(toggleRow(t("Chế độ vệ tinh trên ô tô", "Satellite view in the car"),
                    t("Mở sẵn ảnh vệ tinh trên màn hình Android Auto", "The car map starts on satellite imagery instead of the plain map. A value you set in Maps still wins."),
                    satellite));
            satellite.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setCarSatellite(this, on);
                restartSoon(b);
            });

            Switch startup = new Switch(this);
            startup.setChecked(Shapes.satelliteOnStartupEnabled(this));
            body.addView(toggleRow(t("Khôi phục vệ tinh khi khởi động", "Restore satellite view on startup"),
                    t("Tự mở lại chế độ vệ tinh nếu phiên trước đang dùng", "Start on satellite when the last session used it. A value you set in Maps still wins."),
                    startup));
            startup.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setSatelliteOnStartup(this, on);
                restartSoon(b);
            });

            Switch navatar = new Switch(this);
            navatar.setChecked(Shapes.navatarKeepEnabled(this));
            body.addView(toggleRow(t("Giữ xe 3D (Navatar) trên ô tô", "Keep your navatar in the car"),
                    t("Giữ nguyên biểu tượng xe 3D của bạn trên màn hình xe", "Maps hides an automatically enabled navatar on car screens; this keeps the avatar and colour you already have."),
                    navatar));
            navatar.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setNavatarKeep(this, on);
                restartSoon(b);
            });
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.aaAnyModePatched()) {
            Switch anyMode = new Switch(this);
            anyMode.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AA_ANY_MODE, true));
            body.addView(toggleRow(t("Cho phép mọi chế độ di chuyển trên Android Auto", "Allow any travel mode on Android Auto"),
                    t("Không còn báo lỗi ép chuyển sang ô tô khi dẫn đường xe máy 2 bánh trên Android Auto", "Android Auto accepts driving and two-wheeler (motorcycle) routes without refusing"),
                    anyMode));
            anyMode.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AA_ANY_MODE, on));

            Switch twoWheeler = new Switch(this);
            twoWheeler.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AA_ALWAYS_TWO_WHEELER, false));
            body.addView(toggleRow(t("Mặc định dẫn đường xe máy trên Android Auto", "Always two-wheeler on Android Auto"),
                    t("Tìm điểm đến trên màn hình xe sẽ ưu tiên lộ trình xe máy 2 bánh", "Destinations searched on the head unit default to two-wheeler routes"),
                    twoWheeler));
            twoWheeler.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AA_ALWAYS_TWO_WHEELER, on));

            Switch skipPrivate = new Switch(this);
            skipPrivate.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AA_SKIP_PRIVATE_CAR, true));
            body.addView(toggleRow(t("Bỏ qua kết nối riêng Android Auto (chống crash)", "Skip private Android Auto car connection"),
                    t("Chặn lỗi SecurityException chữ ký khi kết nối Android Auto bằng bản đã vá", "Prevents Wrong signature crash on re-signed Maps when connecting to Android Auto"),
                    skipPrivate));
            skipPrivate.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AA_SKIP_PRIVATE_CAR, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.bydMotionSensorsPatched()) {
            Switch imu = new Switch(this);
            imu.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BYD_MOTION_SENSORS, true));
            body.addView(toggleRow(t("Cảm biến quán tính BYD (Dead Reckoning)", "BYD dead-reckoning motion sensors"),
                    t("Dùng con quay hồi chuyển & gia tốc cố định của xe BYD DiLink khi mất GPS/đi hầm (tự bỏ qua trên điện thoại thường)",
                            "Feeds BYD DiLink's fixed car IMU into Maps dead reckoning between GPS fixes (auto-skipped on phones)"),
                    imu));
            imu.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BYD_MOTION_SENSORS, on);
                restartSoon(b);
            });
        }
    }

    /** UI & Display: themes, hybrid light map, region, refresh rate, keep awake, haptics, live HUD. */
    private void buildUiPage(LinearLayout body) {
        if (Shapes.rectShapesPatched()) {
            Switch rect = new Switch(this);
            rect.setChecked(Shapes.enabled(this));
            body.addView(toggleRow(t("Bo góc vuông (Rectangle Shapes)", "Rectangle Shapes"),
                    t("Đổi nút tròn/oval sang khung vuông góc cạnh", "Changes circle & oval icons to squares & rectangles"), rect));
            rect.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.blackThemePatched()) {
            Switch black = new Switch(this);
            black.setChecked(Shapes.blackEnabled(this));
            body.addView(toggleRow(t("Chủ đề đen tuyền AMOLED", "Black theme"),
                    t("Đổi chủ đề trong Cài đặt Maps sẽ tự tắt mục này", "Choosing a theme in Maps settings turns this off"), black));
            black.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setBlackEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.lightMapPatched()) {
            Switch lightMap = new Switch(this);
            lightMap.setChecked(Shapes.lightMapEnabled(this));
            body.addView(toggleRow(t("Bản đồ sáng trên giao diện tối (Light map)", "Light map (dark menus, light map)"),
                    t("Giữ nền bản đồ sáng dễ nhìn trong khi toàn bộ menu vẫn giữ chế độ tối/AMOLED", "Keeps the map canvas light while Maps' menus remain dark"), lightMap));
            lightMap.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setLightMapEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.highRefreshPatched()) {
            Switch hz = new Switch(this);
            hz.setChecked(Shapes.highRefreshEnabled(this));
            body.addView(toggleRow(t("Mở khóa tần số quét 120 Hz", "120 refresh rate"),
                    t("Gỡ giới hạn 60 Hz trên bản đồ và giao diện", "Lifts Maps' 60 Hz cap to run at full screen refresh rate"), hz));
            hz.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHighRefreshEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.mapRegionPatched()) {
            final String[] codes = {"", "VN", "US", "GB", "DE", "NL", "FR", "JP", "KR", "SG", "AU", "CA", "TW", "IN"};
            final String[] labels = {
                    t("Mặc định của Maps (theo SIM/Mạng)", "Maps default (SIM/Network)"),
                    "Vietnam (VN)", "United States (US)", "United Kingdom (GB)", "Germany (DE)",
                    "Netherlands (NL)", "France (FR)", "Japan (JP)", "South Korea (KR)",
                    "Singapore (SG)", "Australia (AU)", "Canada (CA)", "Taiwan (TW)", "India (IN)"
            };
            String cur = Shapes.mapRegion(this);
            LinearLayout regRow = rowBase(t("Vùng bản đồ & biên giới (Map region)", "Map region (names & borders)"),
                    cur.isEmpty() ? labels[0] : cur.toUpperCase(java.util.Locale.ROOT));
            TextView regSub = (TextView) ((LinearLayout) regRow.getChildAt(0)).getChildAt(1);
            regRow.setOnClickListener(v -> {
                String liveCur = Shapes.mapRegion(this);
                int liveIdx = 0;
                for (int i = 0; i < codes.length; i++) if (codes[i].equalsIgnoreCase(liveCur)) liveIdx = i;
                choose(t("Chọn vùng bản đồ", "Choose map region"), labels, liveIdx, which -> {
                    Shapes.setMapRegion(this, codes[which]);
                    regSub.setText(codes[which].isEmpty() ? labels[0] : codes[which]);
                    restartSoon(v);
                });
            });
            body.addView(regRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.keepAwakePatched()) {
            Switch awake = new Switch(this);
            awake.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_KEEP_AWAKE, false));
            body.addView(toggleRow(t("Giữ màn hình luôn sáng", "Keep screen awake"),
                    t("Áp dụng FLAG_KEEP_SCREEN_ON ngay cả khi xem bản đồ ngoài chế độ dẫn đường", "Keeps display awake on MapsActivity even outside navigation"), awake));
            awake.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_KEEP_AWAKE, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.disableHapticsPatched()) {
            Switch noHaptics = new Switch(this);
            noHaptics.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DISABLE_HAPTICS, false));
            body.addView(toggleRow(t("Tắt rung phản hồi", "Disable haptics"),
                    t("Tắt rung khi nhấn chạm bản đồ và các nút điều khiển", "Suppresses UI haptic feedback vibrations inside Maps"), noHaptics));
            noHaptics.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DISABLE_HAPTICS, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.liveHudPatched()) {
            Switch hud = new Switch(this);
            hud.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_LIVE_HUD, false));
            body.addView(toggleRow(t("HUD tốc độ, la bàn & tọa độ GPS nổi", "Live GPS HUD (Speed, Compass & Coords)"),
                    t("Hiển thị tốc độ GPS, hướng la bàn, độ cao; kéo thả được & chạm 1 lần để sao chép tọa độ sạch", "Draggable speed/compass/altitude pill on the map; tap to copy clean coordinates or OSM/Maps links"), hud));
            hud.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_LIVE_HUD, on));

            Switch imp = new Switch(this);
            imp.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HUD_IMPERIAL, false));
            body.addView(toggleRow(t("Đơn vị HUD dùng mph (dặm/giờ)", "Live GPS HUD uses mph"),
                    t("Tắt = km/h, Bật = mph", "Off = km/h, On = mph"), imp));
            imp.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HUD_IMPERIAL, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.alwaysScalebarPatched()) {
            Switch sb = new Switch(this);
            sb.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ALWAYS_SCALEBAR, true));
            body.addView(toggleRow(t("Luôn hiển thị thước tỷ lệ bản đồ", "Always show map scale bar"),
                    t("Giữ thước đo tỷ lệ khoảng cách luôn hiển thị thay vì tự ẩn sau khi phóng to/thu nhỏ",
                            "Keeps the map distance scale bar permanently visible instead of fading out"), sb));
            sb.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ALWAYS_SCALEBAR, on);
                restartSoon(b);
            });
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.hideWatermarkPatched()) {
            Switch wm = new Switch(this);
            wm.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HIDE_WATERMARK, false));
            body.addView(toggleRow(t("Ẩn logo chữ Google ở góc bản đồ", "Hide Google map watermark logo"),
                    t("Ẩn watermark Google trên màn hình bản đồ để giao diện tối giản hơn",
                            "Hides the floating Google watermark logo over the map canvas"), wm));
            wm.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HIDE_WATERMARK, on);
                restartSoon(b);
            });
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.customDensityPatched()) {
            final int[] dpiVals = {0, 80, 90, 100, 110, 125};
            final String[] dpiLabels = {
                    t("Tự động (theo hệ thống)", "Auto (System DPI)"),
                    "80% (" + t("Thu nhỏ - hiện nhiều bản đồ hơn", "Compact - more map area") + ")",
                    "90% (" + t("Gọn nhẹ", "Slightly compact") + ")",
                    "100% (" + t("Chuẩn", "Standard") + ")",
                    "110% (" + t("Phóng lớn nhẹ", "Slightly larger") + ")",
                    "125% (" + t("To rõ - màn hình ô tô / giá đỡ", "Large - car/head-unit display") + ")"
            };
            int curDpi = app.zaxor.extension.maps.MapsMapUiTweaks.clampDensityScalePct(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DENSITY_SCALE_PCT, 0));
            int dpiIdx = -1;
            for (int i = 0; i < dpiVals.length; i++) if (dpiVals[i] == curDpi) dpiIdx = i;
            LinearLayout dpiRow = rowBase(t("Tỷ lệ mật độ giao diện Maps (DPI)", "Custom UI display density (DPI)"),
                    dpiIdx >= 0 ? dpiLabels[dpiIdx] : (curDpi + "%"));
            TextView dpiSub = (TextView) ((LinearLayout) dpiRow.getChildAt(0)).getChildAt(1);
            dpiRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.MapsMapUiTweaks.clampDensityScalePct(
                        app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DENSITY_SCALE_PCT, 0));
                int idx = -1;
                for (int i = 0; i < dpiVals.length; i++) if (dpiVals[i] == now) idx = i;
                choose(t("Chọn mật độ hiển thị DPI", "Select Maps UI display density"), dpiLabels, idx, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DENSITY_SCALE_PCT, dpiVals[which]);
                    dpiSub.setText(dpiLabels[which]);
                    restartSoon(v);
                });
            });
            body.addView(dpiRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.fontScalePatched()) {
            final int[] scaleVals = {0, 85, 100, 115, 130, 145};
            final String[] scaleLabels = {
                    t("Tự động (theo hệ thống)", "Auto (System default)"),
                    "85% (" + t("Nhỏ gọn", "Compact") + ")",
                    "100% (" + t("Chuẩn", "Standard") + ")",
                    "115% (" + t("Dễ đọc", "Comfortable") + ")",
                    "130% (" + t("Lớn - đi xe máy/ô tô", "Large - car/bike mount") + ")",
                    "145% (" + t("Rất lớn", "Extra large") + ")"
            };
            int curScale = app.zaxor.extension.maps.MapsMapUiTweaks.clampFontScalePct(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_FONT_SCALE_PCT, 0));
            int curIdx = -1;
            for (int i = 0; i < scaleVals.length; i++) if (scaleVals[i] == curScale) curIdx = i;
            String initScaleText = curIdx >= 0 ? scaleLabels[curIdx] : (curScale + "%");
            LinearLayout fsRow = rowBase(t("Cỡ chữ giao diện Maps riêng biệt", "Custom UI font scale"), initScaleText);
            TextView fsSub = (TextView) ((LinearLayout) fsRow.getChildAt(0)).getChildAt(1);
            fsRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_FONT_SCALE_PCT, 0);
                int idx = -1;
                for (int i = 0; i < scaleVals.length; i++) if (scaleVals[i] == now) idx = i;
                choose(t("Chọn cỡ chữ Maps", "Select Maps UI font scale"), scaleLabels, idx, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_FONT_SCALE_PCT, scaleVals[which]);
                    fsSub.setText(scaleLabels[which]);
                    restartSoon(v);
                });
            });
            body.addView(fsRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.screenComfortPatched()) {
            final int[] brightVals = {0, 75, 90, 100};
            final String[] brightLabels = {
                    t("Tự động (theo hệ thống)", "Auto (System brightness)"),
                    "75%", "90%", "100% (" + t("Nắng gắt ngoài trời", "Max outdoor sun") + ")"
            };
            int curB = app.zaxor.extension.maps.MapsScreenComfort.clampBrightnessPct(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BRIGHTNESS_BOOST_PCT, 0));
            int bIdx = -1;
            for (int i = 0; i < brightVals.length; i++) if (brightVals[i] == curB) bIdx = i;
            LinearLayout bRow = rowBase(t("Tăng độ sáng riêng cho Maps", "Outdoor brightness boost"), bIdx >= 0 ? brightLabels[bIdx] : (curB + "%"));
            TextView bSub = (TextView) ((LinearLayout) bRow.getChildAt(0)).getChildAt(1);
            bRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BRIGHTNESS_BOOST_PCT, 0);
                int idx = -1;
                for (int i = 0; i < brightVals.length; i++) if (brightVals[i] == now) idx = i;
                choose(t("Độ sáng cửa sổ Maps", "Maps window brightness"), brightLabels, idx, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BRIGHTNESS_BOOST_PCT, brightVals[which]);
                    bSub.setText(brightLabels[which]);
                });
            });
            body.addView(bRow);

            final int[] dimVals = {0, 20, 35, 50, 65, 75};
            final String[] dimLabels = {
                    t("Tắt", "Off"), "20%", "35%", "50%", "65%", "75% (" + t("Lái xe đêm siêu dịu", "Ultra-dark night drive") + ")"
            };
            int curD = app.zaxor.extension.maps.MapsScreenComfort.clampNightDimmerPct(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_DIMMER_PCT, 0));
            int dIdx = -1;
            for (int i = 0; i < dimVals.length; i++) if (dimVals[i] == curD) dIdx = i;
            LinearLayout dRow = rowBase(t("Lớp lọc làm dịu màn hình ban đêm", "AMOLED night dimmer overlay"), dIdx >= 0 ? dimLabels[dIdx] : (curD + "%"));
            TextView dSub = (TextView) ((LinearLayout) dRow.getChildAt(0)).getChildAt(1);
            dRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_DIMMER_PCT, 0);
                int idx = -1;
                for (int i = 0; i < dimVals.length; i++) if (dimVals[i] == now) idx = i;
                choose(t("Độ tối lớp lọc đêm", "Night dimmer intensity"), dimLabels, idx, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_DIMMER_PCT, dimVals[which]);
                    dSub.setText(dimLabels[which]);
                });
            });
            body.addView(dRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.autoNightDimmerPatched()) {
            Switch autoNight = new Switch(this);
            autoNight.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AUTO_NIGHT_DIMMER, false));
            body.addView(toggleRow(t("Tự động bật lớp làm dịu theo giờ đêm", "Scheduled auto night dimmer"),
                    t("Chỉ kích hoạt lớp lọc dịu mắt ban đêm trong khung giờ đã cài (tự tắt vào ban ngày)",
                            "Automatically activates the night dimmer only during your chosen evening/night hours"), autoNight));
            autoNight.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AUTO_NIGHT_DIMMER, on));

            final int[] starts = {18, 19, 20, 21, 22};
            final int[] ends = {5, 6, 7, 6, 6};
            final String[] schedLabels = {"18:00 – 05:00", "19:00 – 06:00 (Default)", "20:00 – 07:00", "21:00 – 06:00", "22:00 – 06:00"};
            int curS = app.zaxor.extension.maps.ZaxorMapsPrefs.AUTO_NIGHT_START_HR;
            int curE = app.zaxor.extension.maps.ZaxorMapsPrefs.AUTO_NIGHT_END_HR;
            int sIdx = -1;
            for (int i = 0; i < starts.length; i++) if (starts[i] == curS && ends[i] == curE) sIdx = i;
            String curSched = String.format(java.util.Locale.US, "%02d:00 \u2013 %02d:00", curS, curE);
            LinearLayout schedRow = rowBase(t("Khung giờ làm dịu ban đêm", "Night dimmer active schedule"), sIdx >= 0 ? schedLabels[sIdx] : curSched);
            TextView schedSub = (TextView) ((LinearLayout) schedRow.getChildAt(0)).getChildAt(1);
            schedRow.setOnClickListener(v -> {
                int nowS = app.zaxor.extension.maps.ZaxorMapsPrefs.AUTO_NIGHT_START_HR;
                int nowE = app.zaxor.extension.maps.ZaxorMapsPrefs.AUTO_NIGHT_END_HR;
                int idx = -1;
                for (int i = 0; i < starts.length; i++) if (starts[i] == nowS && ends[i] == nowE) idx = i;
                choose(t("Chọn khung giờ ban đêm", "Select night schedule"), schedLabels, idx, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AUTO_NIGHT_START_HR, starts[which]);
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_AUTO_NIGHT_END_HR, ends[which]);
                    schedSub.setText(schedLabels[which]);
                });
            });
            body.addView(schedRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.displayControlPatched()) {
            final String[] oriLabels = {
                    t("Tự động (theo hệ thống)", "Auto (System default)"),
                    t("Khóa Dọc (Portrait)", "Lock Portrait"),
                    t("Khóa Ngang (Landscape - gắn xe)", "Lock Landscape (Car/bike mount)"),
                    t("Khóa Ngang đảo ngược", "Lock Reverse Landscape"),
                    t("Xoay tự do 360° (Full sensor)", "Full sensor (4-way rotation)")
            };
            int curO = app.zaxor.extension.maps.MapsDisplayControl.clampOrientationMode(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ORIENTATION_MODE, 0));
            LinearLayout oRow = rowBase(t("Khóa hướng xoay màn hình", "Screen orientation lock"), oriLabels[curO]);
            TextView oSub = (TextView) ((LinearLayout) oRow.getChildAt(0)).getChildAt(1);
            oRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.MapsDisplayControl.clampOrientationMode(
                        app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ORIENTATION_MODE, 0));
                choose(t("Chọn hướng màn hình Maps", "Choose Maps screen orientation"), oriLabels, now, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ORIENTATION_MODE, which);
                    oSub.setText(oriLabels[which]);
                });
            });
            body.addView(oRow);

            Switch imm = new Switch(this);
            imm.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_IMMERSIVE_MODE, false));
            body.addView(toggleRow(t("Chế độ toàn màn hình (Immersive)", "Immersive fullscreen mode"),
                    t("Ẩn thanh trạng thái & thanh điều hướng hệ thống để tối đa diện tích bản đồ",
                            "Hides system status & navigation bars for edge-to-edge map view"), imm));
            imm.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_IMMERSIVE_MODE, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.doubleBackExitPatched()) {
            Switch dbe = new Switch(this);
            dbe.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DOUBLE_BACK_EXIT, false));
            body.addView(toggleRow(t("Nhấn Quay lại 2 lần để thoát", "Double-back to exit Maps"),
                    t("Chống bấm nhầm thoát Maps khi đang đi đường (yêu cầu nhấn 2 lần trong 2 giây)",
                            "Prevents accidental exit by requiring two Back presses within 2 seconds"), dbe));
            dbe.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DOUBLE_BACK_EXIT, on));
        }
    }

    /** Navigation, HUD & Voice controls. */
    private void buildNavPage(LinearLayout body) {
        if (Shapes.navZoomPatched()) {
            Switch navz = new Switch(this);
            navz.setChecked(Shapes.navZoomEnabled(this));
            body.addView(toggleRow(t("Nút phóng to/thu nhỏ khi dẫn đường", "Zoom controls in navigation"),
                    t("Thêm nút +, − và đặt lại góc nhìn ngay khi đang dẫn đường", "Adds +, − and reset tiles during turn-by-turn navigation"), navz));
            navz.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setNavZoomEnabled(this, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.showNavIconsPatched()) {
            Switch navIcons = new Switch(this);
            navIcons.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SHOW_NAV_ICONS, true));
            body.addView(toggleRow(t("Giữ toàn bộ biểu tượng & ghim khi dẫn đường", "Show all map icons while navigating"),
                    t("Hiển thị cây xăng, quán ăn, Nhà/Cơ quan và địa điểm đã lưu khi đang dẫn đường", "Keeps POI icons, Home, Work and saved places visible during turn-by-turn"), navIcons));
            navIcons.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SHOW_NAV_ICONS, on);
                restartSoon(b);
            });
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.navatarAllModesPatched()) {
            Switch allModes = new Switch(this);
            allModes.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NAVATAR_ALL_MODES, true));
            body.addView(toggleRow(t("Hiện xe 3D ở mọi chế độ di chuyển", "3D vehicle in all travel modes"),
                    t("Dùng xe 3D ngay cả khi đi xe máy, xe đạp, đi bộ, taxi hoặc phương tiện công cộng", "Shows your 3D vehicle while navigating on foot, bike, two-wheeler, taxi, or transit"), allModes));
            allModes.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NAVATAR_ALL_MODES, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.reviewCountsPatched()) {
            Switch revCounts = new Switch(this);
            revCounts.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_REVIEW_COUNTS, true));
            body.addView(toggleRow(t("Hiện số lượng đánh giá khi tìm đường", "Review counts in navigation search"),
                    t("Hiển thị số lượt đánh giá cạnh số sao trong kết quả tìm dọc tuyến", "Shows review counts next to star ratings on navigation search results"), revCounts));
            revCounts.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_REVIEW_COUNTS, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.pipPatched()) {
            Switch pip = new Switch(this);
            pip.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_PIP_ENABLED, true));
            body.addView(toggleRow(t("Cửa sổ Hình trong hình (Picture-in-Picture)", "Picture-in-picture mode"),
                    t("Tắt để không thu nhỏ cửa sổ dẫn đường khi thoát ra màn hình chính", "Turn off so navigation does not open a floating PiP window when leaving Maps"), pip));
            pip.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_PIP_ENABLED, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.noLiveUpdatePatched()) {
            Switch noLive = new Switch(this);
            noLive.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NO_LIVE_UPDATE, false));
            body.addView(toggleRow(t("Tắt thông báo Live Update (Android 15/16)", "Disable Live Update notification"),
                    t("Dùng thông báo dẫn đường chuẩn thay cho thanh Live Update nổi", "Stops Maps requesting promoted Live Update notifications"), noLive));
            noLive.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NO_LIVE_UPDATE, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.elevateNavButtonsPatched()) {
            Switch elev = new Switch(this);
            elev.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ELEVATE_NAV_BUTTONS, true));
            body.addView(toggleRow(t("Nâng cụm nút điều hướng bên phải", "Elevate right navigation buttons"),
                    t("Nâng nút Tìm kiếm, Âm thanh, Báo cáo, Nhạc cao hơn trình phát nhạc", "Lifts Search/Sound/Report/Media FABs above the media player in portrait mode"), elev));
            elev.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ELEVATE_NAV_BUTTONS, on));

            final int[] dpChoices = {120, 145, 165, 190, 220};
            final String[] dpLabels = {"120 dp", "145 dp", "165 dp (Default)", "190 dp", "220 dp"};
            int curDp = app.zaxor.extension.maps.ZaxorMapsPrefs.ELEVATE_NAV_DP;
            int idx = 2;
            for (int i = 0; i < dpChoices.length; i++) if (dpChoices[i] == curDp) idx = i;
            LinearLayout dpRow = rowBase(t("Độ cao nâng nút phải", "Right button elevation height"), curDp + " dp");
            TextView dpSub = (TextView) ((LinearLayout) dpRow.getChildAt(0)).getChildAt(1);
            final int initDpIdx = idx;
            dpRow.setOnClickListener(v -> choose(t("Chọn độ cao (dp)", "Select elevation (dp)"), dpLabels, initDpIdx, which -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ELEVATE_NAV_DP, dpChoices[which]);
                dpSub.setText(dpChoices[which] + " dp");
            }));
            body.addView(dpRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.systemVoicePatched()) {
            Switch sysVoice = new Switch(this);
            sysVoice.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SYSTEM_VOICE, false));
            body.addView(toggleRow(t("Dùng giọng đọc TTS mặc định của hệ thống", "Use system TTS voice for navigation"),
                    t("Đọc chỉ đường bằng bộ tổng hợp giọng nói cài trong Android (VD: DriveDeck, Samsung, Sherpa-ONNX)", "Speaks turn-by-turn directions with Android's selected TTS engine"), sysVoice));
            sysVoice.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SYSTEM_VOICE, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.elevenLabsPatched()) {
            LinearLayout elRow = rowBase(t("Giọng nói AI ElevenLabs", "ElevenLabs AI voice"),
                    app.waze.elevenlabs.extension.MapsBridge.settingsSummary(this));
            elRow.setOnClickListener(v -> {
                try {
                    startActivity(new android.content.Intent(this, app.waze.elevenlabs.extension.ElevenLabsActivity.class));
                } catch (Throwable err) {
                    Toast.makeText(this, "ElevenLabs settings unavailable", Toast.LENGTH_SHORT).show();
                }
            });
            body.addView(elRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.bydBatteryPatched()) {
            Switch byd = new Switch(this);
            byd.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BYD_BATTERY_CARD, true));
            body.addView(toggleRow(t("Hiện pin & tầm chạy BYD trên thẻ dẫn đường", "BYD battery & range in navigation card"),
                    t("Đọc dữ liệu từ byd-open-remote nếu có cài đặt", "Appends EV SoC and remaining range from byd-open-remote when installed"), byd));
            byd.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BYD_BATTERY_CARD, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.ttsEnhancePatched()) {
            Switch ttsEnh = new Switch(this);
            ttsEnh.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TTS_ENHANCEMENT, true));
            body.addView(toggleRow(t("Khởi động sẵn & ưu tiên đọc tên đường TTS", "TTS warmup & prefer synthesized speech"),
                    t("Nạp sẵn bộ đọc giọng nói khi mở Maps và ưu tiên đọc đủ tên đường thay vì âm thanh mẫu",
                            "Pre-binds TTS on launch to avoid dropped first prompts and prefers full spoken street names"), ttsEnh));
            ttsEnh.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TTS_ENHANCEMENT, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.navAudioRoutingPatched()) {
            final String[] chLabels = {
                    t("Tự động (Kênh 14 xe BYD / Mặc định)", "Auto (BYD Navi 14 / Stock)"),
                    t("Kênh Báo thức (tách riêng âm lượng nhạc)", "Alarm channel (separate from music)"),
                    t("Kênh Thông báo", "Notification channel"),
                    t("Kênh Cuộc gọi (Bluetooth HFP)", "Voice call channel (Bluetooth HFP)"),
                    t("Mặc định của Maps (Stock)", "Maps stock stream")
            };
            int curCh = app.zaxor.extension.maps.MapsAudioRouting.clampChannel(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NAV_AUDIO_CHANNEL, 0));
            LinearLayout chRow = rowBase(t("Kênh âm thanh giọng nói điều hướng", "Navigation audio channel"), chLabels[curCh]);
            TextView chSub = (TextView) ((LinearLayout) chRow.getChildAt(0)).getChildAt(1);
            chRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.MapsAudioRouting.clampChannel(
                        app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NAV_AUDIO_CHANNEL, 0));
                choose(t("Chọn kênh âm thanh chỉ đường", "Choose navigation audio channel"), chLabels, now, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NAV_AUDIO_CHANNEL, which);
                    chSub.setText(chLabels[which]);
                });
            });
            body.addView(chRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.evBatteryIconPatched()) {
            Switch evPill = new Switch(this);
            evPill.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_EV_BATTERY_ICON, true));
            body.addView(toggleRow(t("Biểu tượng pin EV kèm phần trăm màu", "EV arrival battery percentage pill"),
                    t("Vẽ viên pin ngang tô màu xanh/vàng/đỏ chứa % pin dự kiến khi đến nơi (xe điện EV)",
                            "Draws a color-coded horizontal battery pill with arrival percentage inside for EV routes"), evPill));
            evPill.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_EV_BATTERY_ICON, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.unlockSpeedLimitsPatched()) {
            Switch spd = new Switch(this);
            spd.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_UNLOCK_SPEED_LIMITS, true));
            body.addView(toggleRow(t("Mở khóa mục Giới hạn tốc độ trong Cài đặt", "Unlock Speed Limits setting"),
                    t("Luôn hiển thị tùy chọn Giới hạn tốc độ gốc trong Cài đặt điều hướng kể cả ở vùng chưa bật",
                            "Keeps Maps' native Speed Limits switch visible in Navigation Settings globally"), spd));
            spd.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_UNLOCK_SPEED_LIMITS, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.unlock3dNavPatched()) {
            Switch b3d = new Switch(this);
            b3d.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_UNLOCK_3D_NAV, true));
            body.addView(toggleRow(t("Mở khóa tòa nhà 3D khi dẫn đường", "Unlock 3D buildings in navigation"),
                    t("Bật hỗ trợ hiển thị tòa nhà 3D trong lúc dẫn đường bất kể cờ máy chủ",
                            "Unlocks 3D buildings layer and Navigation Settings toggle regardless of server flags"), b3d));
            b3d.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_UNLOCK_3D_NAV, on);
                restartSoon(b);
            });
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.gpxRecorderPatched()) {
            Switch gpxSw = new Switch(this);
            gpxSw.setChecked(app.zaxor.extension.maps.MapsGpxRecorder.isRecording());
            LinearLayout gpxToggle = (LinearLayout) toggleRow(
                    t("Ghi nhật ký hành trình GPX (Offline)", "Record GPX trip track (Offline)"),
                    app.zaxor.extension.maps.MapsGpxRecorder.summaryLine(app.zaxor.extension.maps.ZaxorMapsPrefs.HUD_IMPERIAL),
                    gpxSw);
            TextView gpxSub = (TextView) ((LinearLayout) gpxToggle.getChildAt(0)).getChildAt(1);
            final boolean[] gpxGuard = {false};
            gpxSw.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                if (gpxGuard[0]) return;
                if (on) {
                    if (app.zaxor.extension.maps.MapsGpxRecorder.pointCount() > 0) {
                        gpxGuard[0] = true;
                        gpxSw.setChecked(false);
                        gpxGuard[0] = false;
                        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                                .setTitle(t("Bắt đầu hành trình GPX mới?", "Start new GPX trip?"))
                                .setMessage(t("Hành trình hiện tại có " + app.zaxor.extension.maps.MapsGpxRecorder.pointCount() + " điểm chưa xuất. Ghi đè hành trình cũ?",
                                        "Current trip has " + app.zaxor.extension.maps.MapsGpxRecorder.pointCount() + " point(s). Replace it with a new trip?"))
                                .setPositiveButton(t("Ghi mới", "Start new"), (d, w) -> {
                                    app.zaxor.extension.maps.MapsGpxRecorder.startNewTrip();
                                    gpxGuard[0] = true;
                                    gpxSw.setChecked(true);
                                    gpxGuard[0] = false;
                                    gpxSub.setText(app.zaxor.extension.maps.MapsGpxRecorder.summaryLine(app.zaxor.extension.maps.ZaxorMapsPrefs.HUD_IMPERIAL));
                                })
                                .setNegativeButton(t("Hủy", "Cancel"), null)
                                .show();
                        return;
                    }
                    app.zaxor.extension.maps.MapsGpxRecorder.startNewTrip();
                } else {
                    app.zaxor.extension.maps.MapsGpxRecorder.stopTrip();
                }
                gpxSub.setText(app.zaxor.extension.maps.MapsGpxRecorder.summaryLine(app.zaxor.extension.maps.ZaxorMapsPrefs.HUD_IMPERIAL));
            });
            body.addView(gpxToggle);

            LinearLayout gpxExport = rowBase(
                    t("Xuất hành trình ra file .gpx (SAF)", "Export GPX trip to .gpx file"),
                    t("Lưu chuẩn GPX 1.1 trực tiếp không cần quyền bộ nhớ (tương thích Strava, OsmAnd, Google Earth)",
                            "Saves standards-compliant GPX 1.1 without storage permissions"));
            gpxExport.setOnClickListener(v -> app.zaxor.extension.maps.MapsGpxRecorder.launchSafExport(this));
            body.addView(gpxExport);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.unlockSpeedCamAlertsPatched()) {
            Switch sca = new Switch(this);
            sca.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_UNLOCK_SPEED_CAM_ALERTS, true));
            body.addView(toggleRow(t("Mở khóa tùy chọn & giọng đọc cảnh báo camera tốc độ", "Unlock speed-cam full audio & alert options"),
                    t("Mở khóa mục tùy chọn cảnh báo giao thông và đọc đầy đủ cảnh báo camera tốc độ bất kể cờ vùng",
                            "Unlocks Navigation Alert Options and full spoken speed-camera alerts regardless of server region flags"), sca));
            sca.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_UNLOCK_SPEED_CAM_ALERTS, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.parkingSpotPatched()) {
            LinearLayout parkRow = rowBase(
                    t("Vị trí đỗ xe & hẹn giờ đồng hồ (Offline)", "Parking spot saver & meter timer (Offline)"),
                    app.zaxor.extension.maps.MapsParkingSpot.summary(this));
            TextView parkSub = (TextView) ((LinearLayout) parkRow.getChildAt(0)).getChildAt(1);
            parkRow.setOnClickListener(v -> showParkingSpotDialog(parkSub));
            body.addView(parkRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.tripComputerPatched()) {
            Switch tc = new Switch(this);
            tc.setChecked(app.zaxor.extension.maps.MapsTripComputer.isActive());
            LinearLayout tcRow = (LinearLayout) toggleRow(
                    t("Đồng hồ chuyến đi & ước tính chi phí xăng / điện", "Trip computer & fuel/EV cost estimator"),
                    app.zaxor.extension.maps.MapsTripComputer.summaryLine(this, app.zaxor.extension.maps.ZaxorMapsPrefs.HUD_IMPERIAL),
                    tc);
            TextView tcSub = (TextView) ((LinearLayout) tcRow.getChildAt(0)).getChildAt(1);
            tc.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                if (on) app.zaxor.extension.maps.MapsTripComputer.start();
                else app.zaxor.extension.maps.MapsTripComputer.stop();
                tcSub.setText(app.zaxor.extension.maps.MapsTripComputer.summaryLine(this, app.zaxor.extension.maps.ZaxorMapsPrefs.HUD_IMPERIAL));
            });
            body.addView(tcRow);

            LinearLayout tcCfg = rowBase(
                    t("Cấu hình mức tiêu thụ, giá xăng/điện & đặt lại chuyến đi", "Configure fuel/EV rate, price & reset trip"),
                    String.format(java.util.Locale.US, "%s %.1f/100km \u00B7 %d %s",
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TRIP_EV_MODE ? "EV kWh" : "Fuel L",
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TRIP_CONSUMPTION_X10 / 10.0,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TRIP_UNIT_PRICE,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TRIP_CURRENCY));
            TextView tcCfgSub = (TextView) ((LinearLayout) tcCfg.getChildAt(0)).getChildAt(1);
            tcCfg.setOnClickListener(v -> showTripComputerConfigDialog(tcSub, tcCfgSub));
            body.addView(tcCfg);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.speedLimitAlertPatched()) {
            final int[] limits = {0, 40, 50, 60, 80, 100, 120};
            final String[] labels = {
                    t("Tắt", "Off"), "40 km/h", "50 km/h", "60 km/h", "80 km/h", "100 km/h", "120 km/h"
            };
            int cur = app.zaxor.extension.maps.MapsSpeedLimitAlert.clampLimitKmh(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SPEED_ALERT_KMH, 0));
            int curIdx = -1;
            for (int i = 0; i < limits.length; i++) if (limits[i] == cur) curIdx = i;
            LinearLayout spdRow = rowBase(
                    t("Cảnh báo giới hạn tốc độ cá nhân (Offline)", "Personal speed limit alert (Offline)"),
                    cur > 0 ? (cur + " km/h") : t("Tắt", "Off"));
            TextView spdSub = (TextView) ((LinearLayout) spdRow.getChildAt(0)).getChildAt(1);
            final int[] idxRef = {curIdx};
            spdRow.setOnClickListener(v -> choose(t("Chọn ngưỡng tốc độ tối đa", "Select personal max speed"), labels, idxRef[0], which -> {
                idxRef[0] = which;
                int chosen = limits[which];
                app.zaxor.extension.maps.MapsSpeedLimitAlert.resetState();
                app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SPEED_ALERT_KMH, chosen);
                spdSub.setText(chosen > 0 ? (chosen + " km/h") : t("Tắt", "Off"));
            }));
            body.addView(spdRow);

            Switch spdSound = new Switch(this);
            spdSound.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SPEED_ALERT_SOUND, true));
            body.addView(toggleRow(t("Phát chuông bíp khi vượt ngưỡng tốc độ", "Play beep chime when exceeding speed limit"),
                    t("Tự giãn cách 15 giây giữa các lần báo để không gây phiền", "15-second cooldown between chimes to avoid alert fatigue"), spdSound));
            spdSound.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SPEED_ALERT_SOUND, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.drivingGuardPatched()) {
            final int[] mins = {0, 45, 60, 90, 120};
            final String[] labels = {
                    t("Tắt", "Off"),
                    t("45 phút lái liên tục", "45 min continuous driving"),
                    t("60 phút lái liên tục", "60 min continuous driving"),
                    t("90 phút lái liên tục", "90 min continuous driving"),
                    t("120 phút lái liên tục", "120 min continuous driving")
            };
            int cur = app.zaxor.extension.maps.MapsDrivingGuard.clampBreakMinutes(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DRIVING_BREAK_MIN, 0));
            int curIdx = -1;
            for (int i = 0; i < mins.length; i++) if (mins[i] == cur) curIdx = i;
            String curDrvLabel = curIdx >= 0 ? labels[curIdx]
                    : (cur > 0 ? t(cur + " phút lái liên tục", cur + " min continuous driving") : t("Tắt", "Off"));
            LinearLayout drvRow = rowBase(
                    t("Nhắc nghỉ chống mệt mỏi khi lái đường dài", "Driving fatigue & rest-break guard"),
                    curDrvLabel);
            TextView drvSub = (TextView) ((LinearLayout) drvRow.getChildAt(0)).getChildAt(1);
            final int[] idxRef = {curIdx};
            drvRow.setOnClickListener(v -> choose(t("Chọn chu kỳ nhắc nghỉ ngơi", "Select rest-break interval"), labels, idxRef[0], which -> {
                idxRef[0] = which;
                app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DRIVING_BREAK_MIN, mins[which]);
                drvSub.setText(labels[which]);
            }));
            body.addView(drvRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.thermalShieldPatched()) {
            Switch thermSw = new Switch(this);
            thermSw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_THERMAL_SHIELD_ENABLED, false));
            body.addView(toggleRow(t("Theo dõi nhiệt độ pin & Khiên chống quá nhiệt", "Battery thermal monitor & overheat shield"),
                    t("Hiện °C / % pin trên HUD và tự giảm nhẹ độ sáng khi gắn kẹp xe trời nắng nóng",
                            "Shows live battery °C / % in HUD and auto-caps window brightness on hot vehicle mounts"), thermSw));
            thermSw.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_THERMAL_SHIELD_ENABLED, on));

            final int[] temps = {40, 42, 44, 46};
            final String[] tLabels = {"40°C", "42°C (Default)", "44°C", "46°C"};
            int curT = app.zaxor.extension.maps.MapsThermalShield.clampThresholdC(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_THERMAL_THRESHOLD_C, 42));
            int curTIdx = -1;
            for (int i = 0; i < temps.length; i++) if (temps[i] == curT) curTIdx = i;
            LinearLayout tRow = rowBase(t("Ngưỡng nhiệt độ cảnh báo quá nhiệt", "Battery overheat threshold"), curT + "°C");
            TextView tSub = (TextView) ((LinearLayout) tRow.getChildAt(0)).getChildAt(1);
            final int[] tIdxRef = {curTIdx};
            tRow.setOnClickListener(v -> choose(t("Chọn ngưỡng nhiệt độ pin", "Select thermal threshold"), tLabels, tIdxRef[0], which -> {
                tIdxRef[0] = which;
                app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_THERMAL_THRESHOLD_C, temps[which]);
                tSub.setText(temps[which] + "°C");
            }));
            body.addView(tRow);

            Switch thermDim = new Switch(this);
            thermDim.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_THERMAL_AUTO_DIM, true));
            body.addView(toggleRow(t("Tự hạ trần độ sáng cửa sổ xuống 65% khi quá nhiệt", "Auto-cap window brightness to 65% when hot"),
                    t("Tự khôi phục độ sáng khi pin nguội giảm 2°C", "Automatically restores brightness once battery cools by 2°C"), thermDim));
            thermDim.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_THERMAL_AUTO_DIM, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.emergencySosPatched()) {
            LinearLayout sosRow = rowBase(
                    t("Mở Thẻ Tọa Độ Khẩn Cấp (SOS Offline)", "Open Emergency SOS Coordinate Card"),
                    t("Hiển thị cỡ lớn Lat/Lng, DMS, Plus Code, độ cao, % pin & gửi SMS 1 chạm",
                            "Large-print Lat/Lng, DMS, Plus Code, altitude, battery % & 1-tap SMS share"));
            sosRow.setOnClickListener(v -> {
                if (app.zaxor.extension.maps.ZaxorMapsPrefs.isMasterPaused()) {
                    Toast.makeText(this, t("Đang tạm dừng (Master Pause)", "Paused (Master Pause)"), Toast.LENGTH_SHORT).show();
                    return;
                }
                app.zaxor.extension.maps.MapsSosCard.show(this, resolveCurrentOrFallbackLocation());
            });
            body.addView(sosRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.quickNotesPatched()) {
            int initNotes = app.zaxor.extension.maps.MapsQuickNotes.count(this);
            LinearLayout qnRow = rowBase(
                    t("Sổ điểm đánh dấu & ghi chú ngoại tuyến", "Offline quick waypoint & place notes"),
                    t("Đang lưu " + initNotes + " điểm (chỉ trên máy, không sao lưu lên mạng)",
                            initNotes + " saved waypoints (device-only, excluded from cloud/JSON backups)"));
            TextView qnSub = (TextView) ((LinearLayout) qnRow.getChildAt(0)).getChildAt(1);
            qnRow.setOnClickListener(v -> {
                if (app.zaxor.extension.maps.ZaxorMapsPrefs.isMasterPaused()) {
                    Toast.makeText(this, t("Đang tạm dừng (Master Pause)", "Paused (Master Pause)"), Toast.LENGTH_SHORT).show();
                    return;
                }
                app.zaxor.extension.maps.MapsQuickNotes.showVaultDialog(
                        this, resolveCurrentOrFallbackCoords(), () -> {
                            int nowCount = app.zaxor.extension.maps.MapsQuickNotes.count(this);
                            qnSub.setText(t(
                                    "Đang lưu " + nowCount + " điểm (chỉ trên máy, không sao lưu lên mạng)",
                                    nowCount + " saved waypoints (device-only, excluded from cloud/JSON backups)"));
                        });
            });
            body.addView(qnRow);
        }
        if (app.zaxor.extension.maps.ZaxorMapsPrefs.cockpitNightVisionPatched()) {
            final int[] tintVals = {
                    app.zaxor.extension.maps.MapsScreenComfort.TINT_BLACK,
                    app.zaxor.extension.maps.MapsScreenComfort.TINT_AMBER,
                    app.zaxor.extension.maps.MapsScreenComfort.TINT_COCKPIT_RED
            };
            final String[] tintLabels = {
                    t("Đen AMOLED chuẩn", "Standard AMOLED Black"),
                    t("Hổ phách ấm ban đêm (Giảm ánh sáng xanh)", "Warm Amber Night-Vision (Zero Blue Glare)"),
                    t("Đỏ buồng lái (Giữ thích nghi mắt đêm)", "Cockpit Red (Night-Vision Safe)")
            };
            int curTint = app.zaxor.extension.maps.MapsScreenComfort.clampTintMode(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_TINT_MODE, 0));
            LinearLayout tintRow = rowBase(t("Bộ lọc buồng lái ban đêm (Cockpit Night Vision)", "Cockpit Night Vision Tint"),
                    tintLabels[curTint]);
            TextView tintSub = (TextView) ((LinearLayout) tintRow.getChildAt(0)).getChildAt(1);
            tintRow.setOnClickListener(v -> {
                int liveTint = app.zaxor.extension.maps.MapsScreenComfort.clampTintMode(
                        app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_TINT_MODE, 0));
                choose(t("Chọn tông màu lọc đêm", "Select Night-Vision Tint"), tintLabels, liveTint, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_TINT_MODE, tintVals[which]);
                    tintSub.setText(tintLabels[which]);
                });
            });
            body.addView(tintRow);

            Switch tunnelSw = new Switch(this);
            tunnelSw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TUNNEL_AUTO_DIM, false));
            body.addView(toggleRow(t("Tự giảm sáng khi vào hầm (Cảm biến ánh sáng)", "Tunnel Auto-Dimmer (Ambient Light Sensor)"),
                    t("Tự động bật lớp lọc tối khi ánh sáng môi trường < 15 lux và tắt khi ra khỏi hầm",
                            "Automatically activates night scrim below 15 lux in tunnels and clears above 45 lux"), tunnelSw));
            tunnelSw.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TUNNEL_AUTO_DIM, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.compassRadarPatched()) {
            LinearLayout crRow = rowBase(t("La bàn số & Radar tìm xe đỗ (Offline)", "Digital Compass & Parked-Car Radar"),
                    t("Hiển thị hướng Bắc thực tế và mũi tên chỉ thẳng về xe đang đỗ không cần di chuyển",
                            "Stationary magnetic heading plus live straight-line arrow to your saved parked car"));
            crRow.setOnClickListener(v -> {
                double[] cur = resolveCurrentOrFallbackCoords();
                app.zaxor.extension.maps.MapsCompassRadar.showDialog(this, cur != null ? cur[0] : 0.0, cur != null ? cur[1] : 0.0, cur != null);
            });
            body.addView(crRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.gpxWaypointImporterPatched()) {
            LinearLayout gpxImpRow = rowBase(t("Nhập điểm tọa độ GPX ngoại tuyến", "Offline GPX Waypoint Importer"),
                    t("Đọc thẻ <wpt>/<trkpt> từ clipboard hoặc chuỗi GPX và mở thẳng lên bản đồ",
                            "Parse <wpt>/<trkpt> waypoints from clipboard or pasted GPX and launch on map"));
            gpxImpRow.setOnClickListener(v -> app.zaxor.extension.maps.MapsGpxImporter.showImportDialog(this));
            body.addView(gpxImpRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.nightDashboardDimmerPatched()) {
            Switch ndSw = new Switch(this);
            ndSw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_DASHBOARD_DIMMER, false));
            body.addView(toggleRow(t("Lọc dịu OLED HUD lái xe ban đêm", "Night driving OLED HUD comfort dimmer"),
                    t("Phủ lớp làm dịu ánh sáng xanh ban đêm trên màn hình dẫn đường và gỡ sạch khi tắt",
                            "Applies a touch-passthrough OLED night-driving comfort veil and removes cleanly when OFF"), ndSw));
            ndSw.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NIGHT_DASHBOARD_DIMMER, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.navThermalGovernorPatched()) {
            Switch tgSw = new Switch(this);
            tgSw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NAV_THERMAL_GOVERNOR, true));
            body.addView(toggleRow(t("Điều tiết khung hình dẫn đường theo nhiệt độ", "Thermal-aware navigation frame pacing guard"),
                    t("Tự hạ tần số quét về 60Hz khi máy nóng mức trung bình trở lên để chống tụt hiệu năng",
                            "Caps display refresh to 60Hz under moderate+ thermal pressure and restores when cool"), tgSw));
            tgSw.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_NAV_THERMAL_GOVERNOR, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.batterySaverGpsNoticePatched()) {
            Switch gpsSw = new Switch(this);
            gpsSw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BATTERY_SAVER_GPS_NOTICE, true));
            body.addView(toggleRow(t("Nhãn chẩn đoán GPS khi Tiết kiệm pin", "Battery-saver GPS accuracy diagnostic pill"),
                    t("Hiển thị nhãn cảnh báo khi Tiết kiệm pin Android hoặc pin yếu có thể làm trễ tín hiệu GPS",
                            "Shows a diagnostic pill whenever Android Battery Saver or low battery may throttle GNSS"), gpsSw));
            gpsSw.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BATTERY_SAVER_GPS_NOTICE, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.offlineTripNotesPatched()) {
            Switch tnSw = new Switch(this);
            tnSw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_OFFLINE_TRIP_NOTES, true));
            body.addView(toggleRow(t("Sổ ghi chú tuyến đường & điểm dừng offline", "Local offline route & stop notes vault"),
                    t("Bật sổ ghi chú tuyến đường, mã cổng và trạm dừng hoàn toàn trên máy (không đồng bộ mạng)",
                            "Enables the device-only offline route & stop notes vault with zero cloud upload"), tnSw));
            tnSw.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_OFFLINE_TRIP_NOTES, on));

            LinearLayout tnRow = rowBase(t("Mở sổ ghi chú tuyến & điểm dừng (Offline)", "Open Offline Route & Stop Notes Vault"),
                    t("Thêm và xem ghi chú hành trình ngoại tuyến", "Create and review local route & stop notes"));
            tnRow.setOnClickListener(v -> app.zaxor.extension.maps.MapsWaveVController.showTripNotesDialog(this));
            body.addView(tnRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.highContrastTurnCardsPatched()) {
            Switch hcSw = new Switch(this);
            hcSw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HIGH_CONTRAST_TURN_CARDS, false));
            body.addView(toggleRow(t("Tăng tương phản thẻ chỉ đường từng ngã rẽ (WCAG AA)", "High-contrast turn-by-turn accessibility boost"),
                    t("Tăng độ tương phản chữ và nền bảng rẽ hướng dưới trời nắng gắt, tự trả nguyên bản khi tắt",
                            "Boosts turn-by-turn card contrast to WCAG AAA for bright glare and restores cleanly when OFF"), hcSw));
            hcSw.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HIGH_CONTRAST_TURN_CARDS, on));
        }
    }

    /** Backup, Language, Reset & Live Diagnostics. */
    private void buildToolsPage(LinearLayout body) {
        String curLang = AuroraConfig.hasLanguageModeStored(this)
                ? AuroraConfig.getLanguageMode(this)
                : app.zaxor.extension.maps.MapsI18n.getLanguageMode(this);
        LinearLayout langRow = rowBase(
                t("Ngôn ngữ giao diện Zaxor", "Zaxor UI language"),
                app.zaxor.aurora.AuroraI18n.displayLabel(curLang));
        langRow.setOnClickListener(v -> app.zaxor.aurora.AuroraLanguagePickerDialog.show(
                this, mapsBrandSpec(), curLang, chosen -> {
                    app.zaxor.extension.maps.MapsI18n.setLanguageMode(this, chosen);
                    recreate();
                }));
        body.addView(langRow);

        LinearLayout exportRow = rowBase(t("Sao lưu cài đặt (Clipboard JSON)", "Export settings (Clipboard JSON)"),
                t("Sao chép toàn bộ công tắc vào bộ nhớ tạm (tự lọc bỏ khóa API & vị trí nhạy cảm)", "Copies non-sensitive toggles to clipboard (excludes API keys & coords)"));
        exportRow.setOnClickListener(v -> app.zaxor.extension.maps.ZaxorDiagnosticsDialog.exportSettings(this));
        body.addView(exportRow);

        LinearLayout importRow = rowBase(t("Khôi phục cài đặt (Clipboard JSON)", "Import settings (Clipboard JSON)"),
                t("Dán chuỗi JSON đã sao lưu để khôi phục nhanh", "Paste previously exported JSON to restore settings"));
        importRow.setOnClickListener(v -> app.zaxor.extension.maps.ZaxorDiagnosticsDialog.showImportDialog(this, this::recreate));
        body.addView(importRow);

        LinearLayout exportFileRow = rowBase(t("Xuất file sao lưu .json (SAF)", "Export settings to .json file"),
                t("Lưu file cấu hình vào máy bằng trình chọn tệp Android (0 quyền bộ nhớ)", "Saves backup file via Android document picker (zero storage permissions)"));
        exportFileRow.setOnClickListener(v -> app.zaxor.extension.maps.ZaxorDiagnosticsDialog.launchSafExportSettings(this));
        body.addView(exportFileRow);

        LinearLayout importFileRow = rowBase(t("Nhập file sao lưu .json (SAF)", "Import settings from .json file"),
                t("Mở file .json đã xuất để khôi phục cấu hình an toàn", "Pick a saved .json backup file to restore allowlisted settings"));
        importFileRow.setOnClickListener(v -> app.zaxor.extension.maps.ZaxorDiagnosticsDialog.launchSafImportSettings(this));
        body.addView(importFileRow);

        LinearLayout resetRow = rowBase(t("Đặt lại mặc định an toàn", "Reset all settings to defaults"),
                t("Khôi phục mọi công tắc về trạng thái chuẩn ban đầu", "Restores all Zaxor & Customization switches to safe defaults"));
        resetRow.setOnClickListener(v -> app.zaxor.extension.maps.ZaxorDiagnosticsDialog.confirmReset(this, () -> restartSoon(resetRow)));
        body.addView(resetRow);

        LinearLayout diagRow = rowBase(t("Chẩn đoán & trạng thái bản vá", "Diagnostics & active patch inspector"),
                t("Xem danh sách module đang chạy và số lần kích hoạt hook thực tế", "Inspect active patches and live runtime hook hit counters"));
        diagRow.setOnClickListener(v -> app.zaxor.extension.maps.ZaxorDiagnosticsDialog.showDiagnostics(this));
        body.addView(diagRow);

        if (Shapes.debugLogExportPatched()) {
            LinearLayout logRow = rowBase(
                    t("Xuất log debug (ZIP 60 giây)", "Export debug logs (60s ZIP)"),
                    t("Lưu 60 giây log gần nhất của Maps thành tệp ZIP qua trình chọn tệp Android",
                            "Save the last minute of Maps logs as a ZIP file via Android document picker"));
            logRow.setOnClickListener(v -> captureDebugLog(logRow));
            body.addView(logRow);
        }
    }

    private void captureDebugLog(View row) {
        if (pendingDebugLog != null) return;
        row.setEnabled(false);
        android.content.Context app = getApplicationContext();
        long endMillis = System.currentTimeMillis();
        Toast.makeText(this, t("Đang thu thập log debug…", "Preparing debug logs…"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                java.io.File archive = DebugLogExport.capture(app, endMillis);
                runOnUiThread(() -> {
                    row.setEnabled(true);
                    if (isFinishing() || isDestroyed()) {
                        archive.delete();
                        return;
                    }
                    pendingDebugLog = archive;
                    android.content.Intent picker = new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT)
                            .addCategory(android.content.Intent.CATEGORY_OPENABLE)
                            .setType("application/zip")
                            .putExtra(android.content.Intent.EXTRA_TITLE, "maps-debug-" + endMillis + ".zip");
                    try {
                        startActivityForResult(picker, REQUEST_SAVE_DEBUG_LOG);
                    } catch (RuntimeException e) {
                        pendingDebugLog = null;
                        archive.delete();
                        reportDebugExportError(app, e);
                    }
                });
            } catch (java.io.IOException | InterruptedException | RuntimeException e) {
                runOnUiThread(() -> {
                    row.setEnabled(true);
                    reportDebugExportError(app, e);
                });
            }
        }, "maps-debug-capture").start();
    }

    private void reportDebugExportError(android.content.Context context, Exception error) {
        android.util.Log.w("UA-Debug", "Exporting debug logs", error);
        Toast.makeText(context, t("Không thể xuất log debug", "Could not export debug logs"), Toast.LENGTH_LONG).show();
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (pendingDebugLog != null) {
            outState.putString(STATE_DEBUG_LOG_FILE, pendingDebugLog.getName());
        }
    }

    @Override protected void onDestroy() {
        if (isFinishing() && pendingDebugLog != null) {
            pendingDebugLog.delete();
            pendingDebugLog = null;
        }
        super.onDestroy();
    }

    /** Hide Telemetry: what Maps shows that it should not. */
    private void buildHidePage(LinearLayout body) {
        if (Shapes.hideAdsPatched()) {
            Switch ads = new Switch(this);
            ads.setChecked(Shapes.hideAdsEnabled(this));
            body.addView(toggleRow(t("Ẩn nội dung tài trợ & quảng cáo", "Hide sponsored content"),
                    t("Gỡ ghim quảng cáo trên bản đồ và kết quả tìm kiếm được tài trợ", "Removes promoted pins & sponsored search results"), ads));
            ads.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideAdsEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideExplorePatched()) {
            Switch explore = new Switch(this);
            explore.setChecked(Shapes.hideExploreEnabled(this));
            body.addView(toggleRow(t("Ẩn bảng Khám phá (Explore)", "Hide explore sheet"),
                    t("Giữ bảng Khám phá dưới màn hình chính luôn ẩn khi khởi chạy", "Starts the home screen with the Explore feed sheet hidden"), explore));
            explore.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideExploreEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideTabsPatched()) {
            Switch tabs = new Switch(this);
            tabs.setChecked(Shapes.hideTabsEnabled(this));
            body.addView(toggleRow(t("Ẩn thanh tab phía dưới", "Hide bottom tabs"),
                    t("Ẩn dải tab Khám phá / Đóng góp / Bạn ở đáy màn hình chính", "Hides the Explore / Contribute / You bottom tab strip"), tabs));
            tabs.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideTabsEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideDirectoryPatched()) {
            Switch directory = new Switch(this);
            directory.setChecked(Shapes.hideDirectoryEnabled(this));
            body.addView(toggleRow(t("Ẩn gợi ý danh mục địa điểm", "Hide suggestions"),
                    t("Ẩn hàng doanh nghiệp gợi ý (Directory carousel) dưới phần đầu trang địa điểm", "Hides the Directory business carousel under a place sheet header"), directory));
            // read each time a place sheet opens, so no restart
            directory.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setHideDirectoryEnabled(this, on));
        }

        if (Shapes.hideAiPatched()) {
            Switch ai = new Switch(this);
            ai.setChecked(Shapes.hideAiEnabled(this));
            body.addView(toggleRow(t("Ẩn tóm tắt Gemini AI", "Hide AI"), null, ai));
            // read each time a place sheet opens, so no restart
            ai.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setHideAiEnabled(this, on));
        }

        if (Shapes.screenshotSharePatched()) {
            Switch ss = new Switch(this);
            ss.setChecked(Shapes.hideScreenshotShareEnabled(this));
            body.addView(toggleRow(t("Chặn popup chia sẻ khi chụp màn hình", "Hide screenshot share sheet"),
                    t("Khôi phục nút chụp cuộn màn hình trên Android 14+", "Stops Maps hijacking screenshots with its share popup"), ss));
            ss.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setHideScreenshotShareEnabled(this, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.cleanSharePatched()) {
            Switch clean = new Switch(this);
            clean.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_CLEAN_SHARE, true));
            body.addView(toggleRow(t("Làm sạch liên kết chia sẻ", "Clean share links"),
                    t("Tự cắt tham số theo dõi g_st, entry, utm_* khỏi link chia sẻ Maps", "Strips tracking parameters (g_st, entry, utm_*) from shared Maps URLs"), clean));
            clean.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_CLEAN_SHARE, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.hideLiveViewPatched()) {
            Switch lv = new Switch(this);
            lv.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HIDE_LIVE_VIEW, false));
            body.addView(toggleRow(t("Ẩn nút camera AR Live View / Lens", "Hide Live View / Lens AR button"),
                    t("Gỡ nút camera AR trong thanh tìm kiếm để giao diện gọn gàng hơn",
                            "Removes the AR Live View / Lens camera button from Maps' search bar"), lv));
            lv.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HIDE_LIVE_VIEW, on);
                restartSoon(b);
            });
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.hideAskMapsPatched()) {
            Switch ask = new Switch(this);
            ask.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HIDE_ASK_MAPS, true));
            body.addView(toggleRow(t("Ẩn Ask Maps & gợi ý tìm kiếm Gemini AI", "Hide Ask Maps & Gemini search promos"),
                    t("Tắt cờ kích hoạt Ask Maps / GenAI Search trong khung tìm kiếm",
                            "Disables Ask Maps & generative AI search opt-in prompts"), ask));
            ask.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HIDE_ASK_MAPS, on);
                restartSoon(b);
            });
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.disableVideoAutoplayPatched()) {
            Switch vid = new Switch(this);
            vid.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DISABLE_VIDEO_AUTOPLAY, true));
            body.addView(toggleRow(t("Tắt tự động phát video trên trang địa điểm", "Disable video autoplay in places"),
                    t("Tiết kiệm 4G/5G và pin bằng cách chặn video tự phát khi xem thông tin quán/địa điểm",
                            "Saves mobile data and battery by preventing videos on place sheets from auto-playing"), vid));
            vid.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DISABLE_VIDEO_AUTOPLAY, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.disableSurveysPatched()) {
            Switch srv = new Switch(this);
            srv.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DISABLE_SURVEYS, true));
            body.addView(toggleRow(t("Chặn khảo sát HaTS & lắc máy gửi phản hồi", "Disable surveys & shake feedback"),
                    t("Tắt popup khảo sát ý kiến người dùng và hộp thoại phản hồi khi vô tình lắc máy lúc đi xe",
                            "Suppresses HaTS satisfaction surveys and accidental shake-to-send-feedback dialogs while riding"), srv));
            srv.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_DISABLE_SURVEYS, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.updateBypassPatched()) {
            Switch upd = new Switch(this);
            upd.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BLOCK_UPDATES, true));
            body.addView(toggleRow(t("Chặn thông báo cập nhật ứng dụng", "Bypass in-app update prompts"),
                    t("Ngăn Play Core hiện hộp thoại ép cập nhật hoặc kiểm tra phiên bản mới",
                            "Suppresses Play Core in-app update checks and forced upgrade prompts"), upd));
            upd.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BLOCK_UPDATES, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.installerSpoofPatched()) {
            Switch inst = new Switch(this);
            inst.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SPOOF_INSTALLER, true));
            body.addView(toggleRow(t("Giả lập nguồn cài đặt Google Play Store", "Spoof Play Store installer source"),
                    t("Báo cáo com.android.vending cho kiểm tra nội bộ để tránh hạn chế bản sideload",
                            "Reports com.android.vending to Maps' internal installer checks"), inst));
            inst.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SPOOF_INSTALLER, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.appLockPatched()) {
            Switch lockSw = new Switch(this);
            lockSw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_APP_LOCK_ENABLED, false));
            body.addView(toggleRow(t("Khóa ứng dụng bằng Vân tay / PIN thiết bị", "Biometric / PIN App Lock"),
                    t("Bảo vệ địa chỉ Nhà/Cơ quan, Địa điểm đã lưu & Dòng thời gian (tự bỏ qua nếu máy không đặt khóa màn hình)",
                            "Locks Maps behind your device PIN/biometric (safely bypassed if no screen lock is set)"), lockSw));
            final boolean[] lockGuard = {false};
            lockSw.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                if (lockGuard[0]) return;
                if (!on && app.zaxor.extension.maps.MapsAppLock.isFeatureEnabled(this)) {
                    lockGuard[0] = true;
                    lockSw.setChecked(true);
                    lockGuard[0] = false;
                    app.zaxor.extension.maps.MapsAppLock.confirmSensitiveChange(this, () -> {
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_APP_LOCK_ENABLED, false);
                        app.zaxor.extension.maps.MapsAppLock.onSettingsChanged(this);
                        lockGuard[0] = true;
                        lockSw.setChecked(false);
                        lockGuard[0] = false;
                    }, null);
                    return;
                }
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_APP_LOCK_ENABLED, on);
                app.zaxor.extension.maps.MapsAppLock.onSettingsChanged(this);
            });

            final int[] tVals = {0, 30, 60, 300, 900};
            final String[] tLabels = {
                    t("Ngay lập tức (0 giây)", "Immediately (0 s)"),
                    t("30 giây", "30 seconds"),
                    t("1 phút (Mặc định)", "1 minute (Default)"),
                    t("5 phút", "5 minutes"),
                    t("15 phút", "15 minutes")
            };
            int curT = app.zaxor.extension.maps.MapsAppLock.clampTimeoutSec(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_APP_LOCK_TIMEOUT_SEC, 60));
            int tIdx = -1;
            for (int i = 0; i < tVals.length; i++) if (tVals[i] == curT) tIdx = i;
            LinearLayout tRow = rowBase(t("Thời gian khóa lại sau khi ẩn app", "Re-lock timeout after leaving Maps"), tIdx >= 0 ? tLabels[tIdx] : (curT + " s"));
            TextView tSub = (TextView) ((LinearLayout) tRow.getChildAt(0)).getChildAt(1);
            tRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_APP_LOCK_TIMEOUT_SEC, 60);
                int idx = -1;
                for (int i = 0; i < tVals.length; i++) if (tVals[i] == now) idx = i;
                choose(t("Chọn thời gian khóa lại", "Select re-lock timeout"), tLabels, idx, which -> {
                    int nextTimeout = tVals[which];
                    Runnable applyTimeout = () -> {
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_APP_LOCK_TIMEOUT_SEC, nextTimeout);
                        tSub.setText(tLabels[which]);
                    };
                    if (nextTimeout > now && app.zaxor.extension.maps.MapsAppLock.isFeatureEnabled(this)) {
                        app.zaxor.extension.maps.MapsAppLock.confirmSensitiveChange(this, applyTimeout, null);
                    } else {
                        applyTimeout.run();
                    }
                });
            });
            body.addView(tRow);
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.privacyShieldPatched()) {
            final String[] psLabels = {
                    t("Tắt", "Off"),
                    t("Chỉ ẩn ảnh xem trước Đa nhiệm (Android 13+ vẫn chụp màn hình được)", "Hide in Recents only (keeps screenshots on Android 13+)"),
                    t("Khiên tối đa (Ẩn Đa nhiệm + Chặn chụp/quay màn hình)", "Full shield (Blank Recents + Block screenshots)")
            };
            int curP = app.zaxor.extension.maps.MapsPrivacyShield.clampMode(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_PRIVACY_SHIELD_MODE, 0));
            LinearLayout psRow = rowBase(t("Khiên riêng tư Đa nhiệm & Chụp màn hình", "Recents & screenshot privacy shield"), psLabels[curP]);
            TextView psSub = (TextView) ((LinearLayout) psRow.getChildAt(0)).getChildAt(1);
            psRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.MapsPrivacyShield.clampMode(
                        app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_PRIVACY_SHIELD_MODE, 0));
                choose(t("Chế độ Khiên riêng tư", "Privacy shield mode"), psLabels, now, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_PRIVACY_SHIELD_MODE, which);
                    psSub.setText(psLabels[which]);
                    app.zaxor.extension.maps.MapsPrivacyShield.onResume(this);
                });
            });
            body.addView(psRow);
        }
    }

    /** Offline, Saved & Network. */
    private void buildMiscPage(LinearLayout body) {
        if (Shapes.betterOfflinePatched()) {
            Switch offline = new Switch(this);
            offline.setChecked(Shapes.betterOfflineEnabled(this));
            body.addView(toggleRow(t("Bản đồ ngoại tuyến mở rộng", "Better offline maps"),
                    t("Gỡ giới hạn vùng tải offline, kéo cạnh thay đổi kích thước & chia nhỏ vùng lớn", "Removes size cap, resizable box, auto-splits large offline regions"), offline));
            offline.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setBetterOfflineEnabled(this, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.allowOfflineMobileDataPatched()) {
            Switch cell = new Switch(this);
            cell.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ALLOW_OFFLINE_MOBILE, false));
            body.addView(toggleRow(t("Cho phép tải bản đồ offline bằng 4G/5G", "Allow offline map downloads over mobile data"),
                    t("Gỡ khóa chỉ tải qua Wi-Fi để tải và cập nhật bản đồ ngoại tuyến ngay trên đường đi",
                            "Overrides the Wi-Fi-only restriction so offline map regions can download over 4G/5G"), cell));
            cell.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_ALLOW_OFFLINE_MOBILE, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.externalLinksPatched()) {
            Switch ext = new Switch(this);
            ext.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_EXTERNAL_LINKS, true));
            body.addView(toggleRow(t("Mở link Apple Maps, OSM, Waze, Bing & Plus Codes", "Open Apple Maps, OSM, Waze & Bing links"),
                    t("Tự động chuyển đổi liên kết bản đồ khác thành tọa độ geo: hoàn toàn ngoại tuyến",
                            "Converts Apple Maps, OpenStreetMap, Waze, Bing Maps, and Plus Codes links offline into geo: URIs"), ext));
            ext.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_EXTERNAL_LINKS, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.homeWorkChipsPatched()) {
            Switch hw = new Switch(this);
            hw.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HOME_WORK_CHIPS, true));
            body.addView(toggleRow(t("Lối tắt Nhà & Cơ quan", "Home and Work shortcuts"),
                    t("Thêm nút chọn nhanh Nhà/Cơ quan cục bộ ngay cạnh thanh danh mục", "Adds Home and Work quick chips beside Maps' category carousel"), hw));
            hw.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_HOME_WORK_CHIPS, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.labelSuggestionsPatched()) {
            Switch ls = new Switch(this);
            ls.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_LABEL_SUGGESTIONS, true));
            body.addView(toggleRow(t("Gợi ý tìm kiếm nhãn cục bộ", "Label search suggestions"),
                    t("Hiển thị địa điểm đã lưu cục bộ ở đầu khung gợi ý tìm kiếm (100% offline)", "Shows local saved places and labels above Maps' search suggestions"), ls));
            ls.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_LABEL_SUGGESTIONS, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.shortLinkExpandPatched()) {
            Switch sl = new Switch(this);
            sl.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SHORT_LINK_EXPAND, true));
            body.addView(toggleRow(t("Mở trực tiếp link rút gọn maps.app.goo.gl", "Expand maps.app.goo.gl short links"),
                    t("Giải mã trực tiếp qua HTTPS không cần Google Play Services / Firebase Dynamic Links",
                            "Resolves maps.app.goo.gl redirects over HTTPS directly without Play Services"), sl));
            sl.setOnCheckedChangeListener((CompoundButton b, boolean on) ->
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_SHORT_LINK_EXPAND, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.virtualLocationPatched()) {
            final String[] vLabels = {
                    t("Tắt (Dùng GPS thật)", "Off (Real GPS)"),
                    t("Ẩn vị trí thực (Lệch ngẫu nhiên bảo mật)", "Privacy Jitter (Offset real GPS)"),
                    t("Dịch chuyển tới tọa độ ghim (Teleport Pin)", "Teleport Pin (Virtual coordinates)")
            };
            int curV = app.zaxor.extension.maps.MapsVirtualLocation.clampMode(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_MODE, 0));
            LinearLayout vRow = rowBase(t("GPS ảo & Mặt nạ bảo mật vị trí (Nội bộ)", "Virtual GPS & Location Privacy Mask"), vLabels[curV]);
            TextView vSub = (TextView) ((LinearLayout) vRow.getChildAt(0)).getChildAt(1);
            vRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.MapsVirtualLocation.clampMode(
                        app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_MODE, 0));
                choose(t("Chế độ GPS ảo / Bảo mật", "Virtual GPS mode"), vLabels, now, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_MODE, which);
                    vSub.setText(vLabels[which]);
                });
            });
            body.addView(vRow);

            final int[] jVals = {250, 500, 1000, 2000};
            final String[] jLabels = {"\u00B1250 m", "\u00B1500 m (Default)", "\u00B11 km", "\u00B12 km"};
            int curJ = app.zaxor.extension.maps.MapsVirtualLocation.clampJitterMeters(
                    app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_JITTER_M, 500));
            int jIdx = -1;
            for (int i = 0; i < jVals.length; i++) if (jVals[i] == curJ) jIdx = i;
            LinearLayout jRow = rowBase(t("Bán kính lệch vị trí bảo mật", "Privacy jitter radius"), jIdx >= 0 ? jLabels[jIdx] : ("\u00B1" + curJ + " m"));
            TextView jSub = (TextView) ((LinearLayout) jRow.getChildAt(0)).getChildAt(1);
            jRow.setOnClickListener(v -> {
                int now = app.zaxor.extension.maps.ZaxorMapsPrefs.getInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_JITTER_M, 500);
                int idx = -1;
                for (int i = 0; i < jVals.length; i++) if (jVals[i] == now) idx = i;
                choose(t("Chọn bán kính bảo mật", "Select privacy jitter radius"), jLabels, idx, which -> {
                    app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_JITTER_M, jVals[which]);
                    jSub.setText(jLabels[which]);
                });
            });
            body.addView(jRow);

            String curCoords = app.zaxor.extension.maps.ZaxorMapsPrefs.getString(
                    this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_COORDS, "21.028511, 105.854165");
            LinearLayout pinRow = rowBase(t("Tọa độ dịch chuyển (Teleport Pin)", "Teleport pin coordinates"), curCoords);
            TextView pinSub = (TextView) ((LinearLayout) pinRow.getChildAt(0)).getChildAt(1);
            pinRow.setOnClickListener(v -> showTeleportPinDialog(pinSub));
            body.addView(pinRow);
        }

        if (Shapes.locationSourcePatched()) {
            // OsmAnd-style single choice. Every source is always listed; the two Play services ones
            // are greyed out and unselectable while they cannot answer. com.google.android.gms is
            // Google's or original microG; app.revanced.android.gms is microG-RE (issue #76).
            final String[] sources = {Shapes.SOURCE_ANDROID, Shapes.SOURCE_GOOGLE, Shapes.SOURCE_MICROG};
            final String[] options = {"Android location API", "Google Play Services or microG", "microG-RE"};
            final boolean[] usable = new boolean[sources.length];
            for (int i = 0; i < sources.length; i++) usable[i] = Shapes.locationSourceUsable(this, sources[i]);
            final int inUse = java.util.Arrays.asList(sources).indexOf(Shapes.locationSourceInUse(this));
            View locRow = row("Location source", options[inUse]);
            locRow.setOnClickListener(v -> {
                ChoiceAdapter adapter = new ChoiceAdapter(this, options, usable, text(), dark ? 0xFF6B6B6B : 0xFFB0B0B0);
                new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                        .setTitle("Location source")
                        .setSingleChoiceItems(adapter, inUse, (d, which) -> {
                            d.dismiss();
                            if (which == inUse) return;
                            Shapes.setLocationSource(this, sources[which]);
                            restartSoon(v);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
            body.addView(locRow);
        }

        if (Shapes.proxyPatched()) {
            // its own screen (Enable / Host / Port), like OsmAnd's
            LinearLayout proxyRow = rowBase("Proxy", proxySummary());
            proxySub = (TextView) ((LinearLayout) proxyRow.getChildAt(0)).getChildAt(1);
            proxyRow.setOnClickListener(v -> startActivity(Screens.intent(this, ProxyActivity.class)));
            body.addView(proxyRow);
        }

        if (Shapes.playingMediaPatched()) {
            // Notification access is granted in Android's settings; the row says whether it is.
            boolean declared = Screens.declared(this, MediaListener.class);
            LinearLayout mediaRow = rowBase("Follow playing media", playingMediaSummary(declared));
            playingMediaSub = (TextView) ((LinearLayout) mediaRow.getChildAt(0)).getChildAt(1);
            if (declared) mediaRow.setOnClickListener(v -> openNotificationAccess());
            body.addView(mediaRow);
        }
    }

    /** Waze & external data source, opened from its own account sheet row: the speeding chime, speed cameras and Waze's alerts. */
    private void buildWazePage(LinearLayout body) {
        if (Shapes.speedingChimePatched()) {
            LinearLayout chimeRow = rowBase("Speeding chime", CHIME_LABELS[Shapes.speedingChime(this)]);
            TextView chimeSub = (TextView) ((LinearLayout) chimeRow.getChildAt(0)).getChildAt(1);
            chimeRow.setOnClickListener(v -> choose("Speeding chime", CHIME_LABELS, Shapes.speedingChime(this), which -> {
                // read on every speedometer change, so no restart
                Shapes.setSpeedingChime(this, which);
                chimeSub.setText(CHIME_LABELS[which]);
            }));
            body.addView(chimeRow);
        }

        if (Shapes.speedCamerasPatched()) {
            Switch cams = new Switch(this);
            cams.setChecked(SpeedCameras.enabled(this));
            body.addView(toggleRow("Speed cameras", "Alerts for cameras ahead. Downloads the cameras near you from OpenStreetMap", cams));
            Switch camsMap = new Switch(this);
            camsMap.setChecked(SpeedCameras.onMap(this));
            camsMap.setEnabled(cams.isChecked());
            body.addView(toggleRow("Speed cameras on the map", null, camsMap));
            if (Shapes.flockCamerasPatched()) {
                Switch flock = new Switch(this);
                flock.setChecked(SpeedCameras.flockEnabled(this));
                body.addView(toggleRow("Flock cameras", "Flock and other license plate readers, as DeFlock maps them. "
                        + "Downloads the ones near you from OpenStreetMap", flock));
                Switch flockMap = new Switch(this);
                flockMap.setChecked(SpeedCameras.flockOnMap(this));
                flockMap.setEnabled(flock.isChecked());
                body.addView(toggleRow("Flock cameras on the map", null, flockMap));
                Switch flockAlert = new Switch(this);
                flockAlert.setChecked(SpeedCameras.flockAlert(this));
                flockAlert.setEnabled(flock.isChecked());
                body.addView(toggleRow("Chime for a Flock camera ahead", null, flockAlert));
                // all read live, so no restart
                flock.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                    SpeedCameras.setFlockEnabled(this, on);
                    flockMap.setEnabled(on);
                    flockAlert.setEnabled(on);
                });
                if (Shapes.flockAvoidPatched()) {
                    Switch avoid = new Switch(this);
                    avoid.setChecked(SpeedCameras.flockAvoid(this));
                    avoid.setEnabled(flock.isChecked());
                    body.addView(toggleRow("Avoid Flock cameras", "Steers driving directions around them. The way around "
                            + "is worked out with BRouter, which gets your route's start and end", avoid));
                    flock.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                        SpeedCameras.setFlockEnabled(this, on);
                        flockMap.setEnabled(on);
                        flockAlert.setEnabled(on);
                        avoid.setEnabled(on);
                    });
                    // read live, so no restart
                    avoid.setOnCheckedChangeListener((CompoundButton b, boolean on) -> SpeedCameras.setFlockAvoid(this, on));
                }
                flockMap.setOnCheckedChangeListener((CompoundButton b, boolean on) -> SpeedCameras.setFlockOnMap(this, on));
                flockAlert.setOnCheckedChangeListener((CompoundButton b, boolean on) -> SpeedCameras.setFlockAlert(this, on));
            }
            // How much of the map around you is downloaded and drawn; read live, so no restart.
            LinearLayout areaRow = rowBase("Camera download area", SpeedCameras.AREA_LABELS[SpeedCameras.area(this)]);
            TextView areaSub = (TextView) ((LinearLayout) areaRow.getChildAt(0)).getChildAt(1);
            areaRow.setOnClickListener(v -> choose("Camera download area", SpeedCameras.AREA_LABELS, SpeedCameras.area(this), which -> {
                SpeedCameras.setArea(this, which);
                areaSub.setText(SpeedCameras.AREA_LABELS[which]);
            }));
            body.addView(areaRow);
            // What the downloads are doing now -- how many cameras, or what they wait for; tap to try again.
            LinearLayout camsNow = rowBase("Cameras now", cameraStatus());
            TextView camsNowSub = (TextView) ((LinearLayout) camsNow.getChildAt(0)).getChildAt(1);
            camsNow.setOnClickListener(v -> {
                SpeedCameras.retryNow();
                camsNowSub.setText(cameraStatus());
            });
            body.addView(camsNow);
            live(() -> camsNowSub.setText(cameraStatus()));
            // both read live, so no restart
            cams.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                SpeedCameras.setEnabled(this, on);
                camsMap.setEnabled(on);
            });
            camsMap.setOnCheckedChangeListener((CompoundButton b, boolean on) -> SpeedCameras.setOnMap(this, on));
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.blitzerMobilePatched()) {
            Switch blitz = new Switch(this);
            blitz.setChecked(app.zaxor.extension.maps.ZaxorMapsPrefs.getBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BLITZER_MOBILE, false));
            body.addView(toggleRow(t("Bẫy tốc độ lưu động trực tiếp (Blitzer.de)", "Live mobile speed traps (Blitzer.de)"),
                    t("Tải điểm bắn tốc độ lưu động & rơ-moóc đo tốc độ theo thời gian thực lên bản đồ", "Fetches live community-reported mobile traps via Blitzer.de/Atudo API onto the map"), blitz));
            blitz.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_BLITZER_MOBILE, on);
                SpeedCameras.refresh(this);
                SavedOnMap.refresh();
            });
        }

        if (app.zaxor.extension.maps.ZaxorMapsPrefs.vietMapAlertsPatched()) {
            LinearLayout vmRow = rowBase(
                    t("Cài đặt nhanh nguồn cảnh báo VIETMAP LIVE / WYN / Waze Mod / xADAS", "VIETMAP LIVE / WYN / Waze Mod / xADAS Companion Setup"),
                    app.zaxor.extension.maps.MapsVietnamAlerts.statusSummary(this));
            TextView vmSub = (TextView) ((LinearLayout) vmRow.getChildAt(0)).getChildAt(1);
            vmRow.setOnClickListener(v -> showVietnamAlertsDialog(vmSub));
            body.addView(vmRow);
        }

        if (Shapes.wazeAlertsPatched()) {
            buildExternalDataControls(body);
        }
    }

    private void buildNativeWarningControls(LinearLayout body) {
        String selected=ExternalTelemetry.source(this);
        if(!nl.johninnl.navigation.alerts.WarningProviders.supported(selected))return;
        String provider=nl.johninnl.navigation.alerts.WarningProviders.displayName(selected);
        nl.johninnl.navigation.alerts.WarningPreferences nativeChoices=ExternalTelemetry.warningPreferences(this,selected);
            LinearLayout outputRow=rowBase(provider+" warning audio",nativeChoices.summary(false));
            TextView outputSub=(TextView)((LinearLayout)outputRow.getChildAt(0)).getChildAt(1);
            outputRow.setOnClickListener(v->choose(provider+" warning audio",new String[]{"Voice","Tone","Silent"},nativeChoices.mode().ordinal(),which->{nativeChoices.mode(nl.johninnl.navigation.alerts.WarningAudioOwner.Mode.values()[which]);ExternalTelemetry.warningChoicesChanged();outputSub.setText(nativeChoices.summary(false));}));
            body.addView(outputRow);
            LinearLayout audioTypes=rowBase(provider+" warning categories","Choose audible warnings independently of map pins");
            audioTypes.setOnClickListener(v->chooseMany(provider+" warning categories",nl.johninnl.navigation.alerts.WarningPreferences.LABELS,nativeChoices.categories(),mask->{nativeChoices.categories(mask);ExternalTelemetry.warningChoicesChanged();}));
            body.addView(audioTypes);
            LinearLayout previewRow=rowBase("Parked audio preview","Play a labelled synthetic example using your current output and native mute settings");
            previewRow.setOnClickListener(v->ExternalTelemetry.previewWarning(this));body.addView(previewRow);
            LinearLayout recoveryRow=rowBase("Recover warning audio while parked","Open "+provider+"'s confirmation after stopping the previous receiver and speech engine");
            recoveryRow.setOnClickListener(v->ExternalTelemetry.recoverWarningAudio(this));body.addView(recoveryRow);
            if(nl.johninnl.navigation.alerts.WarningProviders.WAZE.equals(selected))body.addView(rowBase("Managed Waze output","Managed Waze alerts use these Maps audio choices. Waze's local camera-sound and below-limit settings apply only to Waze's own playback."));
    }

    /** Source controls are shared by the patched page and its rendered UI regression check. */
    void buildExternalDataControls(LinearLayout body) {
            LinearLayout nativeControls=new LinearLayout(this);nativeControls.setOrientation(LinearLayout.VERTICAL);
            LinearLayout sourceRow=rowBase("Navigation data source", ExternalTelemetry.LABELS[ExternalTelemetry.sourceIndex(this)]);
            TextView sourceSub=(TextView)((LinearLayout)sourceRow.getChildAt(0)).getChildAt(1);
            sourceRow.setOnClickListener(v->choose("Navigation data source",ExternalTelemetry.LABELS,ExternalTelemetry.sourceIndex(this),which->{ExternalTelemetry.select(this,ExternalTelemetry.SOURCES[which]);sourceSub.setText(ExternalTelemetry.LABELS[which]);nativeControls.removeAllViews();buildNativeWarningControls(nativeControls);}));
            body.addView(sourceRow);
            LinearLayout current=rowBase(getResources().getConfiguration().getLocales().get(0).getLanguage().equals("nl")?"Verbindingsstatus":"Connection status",ExternalTelemetry.status());
            TextView currentSub=(TextView)((LinearLayout)current.getChildAt(0)).getChildAt(1);
            current.setOnClickListener(v->WazeAlerts.ask());body.addView(current);
            live(()->currentSub.setText(ExternalTelemetry.status()));
            boolean dutch=getResources().getConfiguration().getLocales().get(0).getLanguage().equals("nl");
            LinearLayout location=rowBase(nl.johninnl.navigation.startup.ProviderSettings.locationTitle(dutch),"");
            TextView locationSub=(TextView)((LinearLayout)location.getChildAt(0)).getChildAt(1);
            Runnable updateLocation=()->{
                String selected=ExternalTelemetry.source(this);
                boolean supported=nl.johninnl.navigation.alerts.WarningProviders.supported(selected);
                location.setVisibility(supported?View.VISIBLE:View.GONE);
                if(supported)locationSub.setText(nl.johninnl.navigation.startup.ProviderSettings.locationHelp(nl.johninnl.navigation.alerts.WarningProviders.displayName(selected),dutch));
            };
            location.setOnClickListener(v->{
                if(!nl.johninnl.navigation.startup.ProviderSettings.openLocation(this,ExternalTelemetry.source(this)))
                    android.widget.Toast.makeText(this,dutch?"Kan de Android-appinstellingen niet openen":"Cannot open Android app settings",android.widget.Toast.LENGTH_LONG).show();
            });
            updateLocation.run();body.addView(location);live(updateLocation);
            body.addView(rowBase("Automatic provider startup", "De-Waze and Flitsmeister start silently and recover while this map is in use. Repatch both apps, complete provider setup and grant location access once. The older Waze bridge still needs Waze opened manually."));
            buildNativeWarningControls(nativeControls);body.addView(nativeControls);
            LinearLayout kindsRow = rowBase("Legacy map-pin and alert types", WazeAlerts.kindsSummary(this));
            TextView kindsSub = (TextView) ((LinearLayout) kindsRow.getChildAt(0)).getChildAt(1);
            kindsRow.setOnClickListener(v -> chooseMany("Road alert types", WazeAlerts.KIND_LABELS, WazeAlerts.kinds(this), mask -> {
                WazeAlerts.setKinds(this, mask); kindsSub.setText(WazeAlerts.kindsSummary(this));
            }));
            body.addView(kindsRow);
            Switch pins=new Switch(this);pins.setChecked(WazeAlerts.onMap(this));
            body.addView(toggleRow("Road alerts on the map", "Camera locations and road alerts at the positions supplied by the selected provider",pins));
            pins.setOnCheckedChangeListener((b,on)->WazeAlerts.setOnMap(this,on));
            Switch chime=new Switch(this);chime.setChecked(WazeAlerts.chime(this));
            body.addView(toggleRow("Chime for a road alert ahead", "Uses a reported approach distance, or an estimated position and heading check",chime));
            chime.setOnCheckedChangeListener((b,on)->WazeAlerts.setChime(this,on));
            Switch compact=new Switch(this);compact.setChecked(ExternalTelemetry.widgetEnabled(this));
            body.addView(toggleRow("Provider speed and average-speed control", "Use De-Waze or Flitsmeister values in Maps’ speed display; show observed average, progress and remaining distance separately. Maps supplies missing values",compact));
            compact.setOnCheckedChangeListener((b,on)->ExternalTelemetry.setWidget(this,on));


    }

    /** "Speed cameras: 42 cameras around you", and Flock cameras' line below it when that patch is in. */
    private String cameraStatus() {
        String out = "Speed cameras: " + SpeedCameras.status(false);
        if (Shapes.flockCamerasPatched()) out += "\nFlock cameras: " + SpeedCameras.status(true);
        if (app.zaxor.extension.maps.ZaxorMapsPrefs.blitzerMobilePatched()
                && app.zaxor.extension.maps.ZaxorMapsPrefs.BLITZER_MOBILE) {
            out += "\nBlitzer.de mobile traps: " + app.zaxor.extension.maps.BlitzerMobileCameras.cachedCount();
        }
        return out;
    }

    /** Runs [update] every second strictly while this Activity is resumed in foreground. */
    private void live(Runnable update) {
        if (update == null) return;
        liveUpdaters.add(update);
        if (screenVisible) {
            liveHandler.removeCallbacks(liveTick);
            liveHandler.postDelayed(liveTick, 1000L);
        }
    }

    /** SpeedAlerts' choices, in order. */
    private static final String[] CHIME_LABELS = {"Off", "Past the speed limit", "When the speedometer turns red", "10 mph or 20 km/h over the limit"};
    private static final String[] IDLE_LABELS = {"Off", "After 15 seconds", "After 30 seconds", "After 1 minute", "After 2 minutes"};
    private static final String[] LOW_FPS_LABELS = {"Off", "While navigating", "Everywhere"};

    private static String idleSummary(int seconds) {
        for (int i = 0; i < PowerSaving.IDLE_CHOICES.length; i++) {
            if (PowerSaving.IDLE_CHOICES[i] == seconds) return IDLE_LABELS[i];
        }
        return seconds > 0 ? "After " + seconds + " seconds" : "Off";
    }

    private static String lowFpsSummary(int mode) {
        if (mode <= 0 || mode >= LOW_FPS_LABELS.length) return "Off";
        return LOW_FPS_LABELS[mode] + ": 15 fps and 30 Hz, as on the power saving screen";
    }

    /** Power Saving Options: Power saving mode itself, then the options around it. */
    private void buildPowerPage(LinearLayout body) {
        Switch power = new Switch(this);
        power.setChecked(PowerSaving.allPhones(this));
        body.addView(toggleRow(t("Chế độ siêu tiết kiệm pin", "Power saving mode"),
                t("Mở chế độ tiết kiệm pin độc quyền Pixel cho mọi thiết bị", "Enables the power saving mode from pixels for all devices"), power));
        power.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
            PowerSaving.setAllPhones(this, on);
            // Maps asks whether to offer the feature when it starts
            restartSoon(b);
        });

        Switch unlocked = new Switch(this);
        unlocked.setChecked(PowerSaving.unlocked(this));
        body.addView(toggleRow(t("Mở không cần khóa màn hình", "Open without locking"),
                t("Thêm nút mở màn hình tiết kiệm pin ngay trong dẫn đường", "A button in navigation opens the power saving screen"), unlocked));
        // no restart: the navigation ticker adds and removes the button live
        unlocked.setOnCheckedChangeListener((CompoundButton b, boolean on) -> PowerSaving.setUnlocked(this, on));

        LinearLayout idleRow = rowBase(t("Tự chuyển khi rảnh", "Auto-switch when idle"), idleSummary(PowerSaving.idleSeconds(this)));
        TextView idleSub = (TextView) ((LinearLayout) idleRow.getChildAt(0)).getChildAt(1);
        idleRow.setOnClickListener(v -> {
            int current = 0;
            for (int i = 0; i < PowerSaving.IDLE_CHOICES.length; i++) {
                if (PowerSaving.IDLE_CHOICES[i] == PowerSaving.idleSeconds(this)) current = i;
            }
            choose(t("Tự chuyển khi rảnh", "Auto-switch when idle"), IDLE_LABELS, current, which -> {
                // read on every navigation tick, so no restart
                PowerSaving.setIdleSeconds(this, PowerSaving.IDLE_CHOICES[which]);
                idleSub.setText(IDLE_LABELS[which]);
            });
        });
        body.addView(idleRow);

        Switch speedo = new Switch(this);
        speedo.setChecked(PowerSaving.speedometer(this));
        body.addView(toggleRow(t("Đồng hồ tốc độ", "Speedometer"),
                t("Hiển thị tốc độ và giới hạn tốc độ trên màn hình tiết kiệm pin", "Your speed and the speed limit on the power saving screen"), speedo));
        // read each time the power saving screen opens, so no restart
        speedo.setOnCheckedChangeListener((CompoundButton b, boolean on) -> PowerSaving.setSpeedometer(this, on));

        LinearLayout fpsRow = rowBase(t("Hạ tần số khung hình", "Lower frame rate"), lowFpsSummary(PowerSaving.lowFps(this)));
        fpsRow.setOnClickListener(v -> choose(t("Hạ tần số khung hình", "Lower frame rate"), LOW_FPS_LABELS, PowerSaving.lowFps(this), which -> {
            if (which == PowerSaving.lowFps(this)) return;
            PowerSaving.setLowFps(this, which);
            // the window's rate is set when Maps starts
            restartSoon(v);
        }));
        body.addView(fpsRow);

        LinearLayout themeRow = rowBase(t("Giao diện tiết kiệm pin", "Power saving theme"), themeSummary(PowerSaving.theme(this)));
        themeRow.setOnClickListener(v -> choose(t("Giao diện tiết kiệm pin", "Power saving theme"), THEME_LABELS, PowerSaving.theme(this), which -> {
            if (which == PowerSaving.theme(this)) return;
            PowerSaving.setTheme(this, which);
            // the map picks its style when it is built
            restartSoon(v);
        }));
        body.addView(themeRow);
    }

    private static final String[] THEME_LABELS = {"Off", "While navigating", "Everywhere"};

    private static String themeSummary(int mode) {
        if (mode == PowerSaving.THEME_NAV) return "While navigating: the power saving screen's black map";
        if (mode == PowerSaving.THEME_ALL) return "Everywhere: the power saving screen's black map, roads only, no place names";
        return "Off";
    }

    private interface Choice { void chosen(int which); }

    /** A single-choice dialog in Maps' theme, as the Location source row uses. */
    private void choose(String title, String[] labels, int checked, Choice then) {
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(title)
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    d.dismiss();
                    then.chosen(which);
                })
                .setNegativeButton(t("Hủy", "Cancel"), null)
                .show();
    }

    private interface Mask { void chosen(int mask); }

    /** A tick-list dialog in Maps' theme: bit i of [mask] is [labels][i]; OK hands the new mask on. */
    private void chooseMany(String title, String[] labels, int mask, Mask then) {
        boolean[] checked = new boolean[labels.length];
        for (int i = 0; i < labels.length; i++) checked[i] = (mask & (1 << i)) != 0;
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(title)
                .setMultiChoiceItems(labels, checked, (d, which, on) -> checked[which] = on)
                .setPositiveButton(t("Lưu", "OK"), (d, w) -> {
                    int out = 0;
                    for (int i = 0; i < checked.length; i++) if (checked[i]) out |= 1 << i;
                    then.chosen(out);
                })
                .setNegativeButton(t("Hủy", "Cancel"), null)
                .show();
    }

    /** Single-choice list whose unavailable entries (a location source that cannot answer) are
     *  greyed out and unselectable. */
    private static final class ChoiceAdapter extends android.widget.ArrayAdapter<String> {
        private final boolean[] available; private final int on, off;
        ChoiceAdapter(android.content.Context c, String[] items, boolean[] available, int on, int off) {
            super(c, android.R.layout.simple_list_item_single_choice, items);
            this.available = available; this.on = on; this.off = off;
        }
        @Override public boolean isEnabled(int position) { return available[position]; }
        @Override public boolean areAllItemsEnabled() {
            for (boolean a : available) if (!a) return false;
            return true;
        }
        @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
            View row = super.getView(position, convertView, parent);
            boolean enabled = isEnabled(position);
            row.setEnabled(enabled);
            if (row instanceof TextView) ((TextView) row).setTextColor(enabled ? on : off);
            return row;
        }
    }

    private void showTeleportPinDialog(final TextView summaryView) {
        final String[] presetLabels = {
                t("Nhập tọa độ tùy chỉnh (lat, lng)…", "Enter custom coordinates (lat, lng)…"),
                "Hanoi, Vietnam (21.028511, 105.854165)",
                "Ho Chi Minh City (10.776889, 106.700897)",
                "Tokyo, Japan (35.676192, 139.650311)",
                "Singapore (1.352083, 103.819836)",
                "London, UK (51.507351, -0.127758)",
                "New York, USA (40.712776, -74.005974)"
        };
        final String[] presetCoords = {
                "",
                "21.028511, 105.854165",
                "10.776889, 106.700897",
                "35.676192, 139.650311",
                "1.352083, 103.819836",
                "51.507351, -0.127758",
                "40.712776, -74.005974"
        };
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(t("Chọn tọa độ Teleport Pin", "Select Teleport Pin"))
                .setItems(presetLabels, (d, which) -> {
                    if (which > 0) {
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_COORDS, presetCoords[which]);
                        summaryView.setText(presetCoords[which]);
                        return;
                    }
                    final android.widget.EditText input = new android.widget.EditText(this);
                    input.setSingleLine(true);
                    input.setHint("21.028511, 105.854165");
                    input.setText(app.zaxor.extension.maps.ZaxorMapsPrefs.getString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_COORDS, ""));
                    new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                            .setTitle(t("Nhập tọa độ (Vĩ độ, Kinh độ)", "Enter coordinates (Lat, Lng)"))
                            .setView(input)
                            .setPositiveButton(t("Lưu", "Save"), (d2, w2) -> {
                                double[] parsed = app.zaxor.extension.maps.MapsVirtualLocation.parseCoordinates(input.getText().toString());
                                if (parsed == null) {
                                    Toast.makeText(this, t("Tọa độ không hợp lệ (VD: 21.0285, 105.8542)", "Invalid coordinates (e.g. 21.0285, 105.8542)"), Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                String formatted = app.zaxor.extension.maps.MapsVirtualLocation.formatCoords(parsed[0], parsed[1]);
                                app.zaxor.extension.maps.ZaxorMapsPrefs.setString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIRTUAL_LOC_COORDS, formatted);
                                summaryView.setText(formatted);
                            })
                            .setNegativeButton(t("Hủy", "Cancel"), null)
                            .show();
                })
                .setNegativeButton(t("Đóng", "Close"), null)
                .show();
    }

    private void showParkingSpotDialog(final TextView summaryView) {
        final String[] opts = {
                t("Lưu tọa độ hiện tại (hẹn giờ 60 phút)", "Save current/teleport location (60m timer)"),
                t("Lưu tọa độ hiện tại (hẹn giờ 120 phút)", "Save current/teleport location (120m timer)"),
                t("Lưu kèm ghi chú tầng/ô đỗ…", "Save with floor/zone note…"),
                t("Dẫn đường quay lại xe đã đỗ", "Walk back to parked car"),
                t("Xóa vị trí đỗ xe đã lưu", "Clear saved parking spot")
        };
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(t("Quản lý vị trí đỗ xe", "Parking Spot Saver"))
                .setItems(opts, (d, which) -> {
                    if (which == 0 || which == 1 || which == 2) {
                        if (app.zaxor.extension.maps.ZaxorMapsPrefs.isMasterPaused()) {
                            Toast.makeText(this, t("Đang tạm dừng (Master Pause)", "Paused (Master Pause)"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        final double[] loc = resolveCurrentOrFallbackCoords();
                        if (loc == null) {
                            Toast.makeText(this,
                                    t("Chưa có tín hiệu GPS — hãy bật quyền Vị trí hoặc Virtual GPS Teleport",
                                            "No GPS fix available — enable Location permission or Virtual GPS Teleport"),
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (which == 0 || which == 1) {
                            int mins = which == 0 ? 60 : 120;
                            app.zaxor.extension.maps.MapsParkingSpot.saveSpot(this, loc[0], loc[1], "", mins);
                            summaryView.setText(app.zaxor.extension.maps.MapsParkingSpot.summary(this));
                        } else {
                            final android.widget.EditText noteBox = new android.widget.EditText(this);
                            noteBox.setSingleLine(true);
                            noteBox.setHint(t("VD: Tầng B2 - Cột C14", "e.g. Level B2 - Bay C14"));
                            new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                                    .setTitle(t("Ghi chú vị trí đỗ xe", "Parking floor / bay note"))
                                    .setView(noteBox)
                                    .setPositiveButton(t("Lưu", "Save"), (d2, w2) -> {
                                        app.zaxor.extension.maps.MapsParkingSpot.saveSpot(this, loc[0], loc[1], noteBox.getText().toString(), 60);
                                        summaryView.setText(app.zaxor.extension.maps.MapsParkingSpot.summary(this));
                                    })
                                    .setNegativeButton(t("Hủy", "Cancel"), null)
                                    .show();
                        }
                    } else if (which == 3) {
                        app.zaxor.extension.maps.MapsParkingSpot.navigateBack(this);
                    } else if (which == 4) {
                        app.zaxor.extension.maps.MapsParkingSpot.clearSpot(this);
                        summaryView.setText(app.zaxor.extension.maps.MapsParkingSpot.summary(this));
                    }
                })
                .setNegativeButton(t("Đóng", "Close"), null)
                .show();
    }

    private android.location.Location resolveCurrentOrFallbackLocation() {
        int vMode = app.zaxor.extension.maps.MapsVirtualLocation.clampMode(app.zaxor.extension.maps.ZaxorMapsPrefs.VIRTUAL_LOC_MODE);
        // Fail closed in Teleport mode: NEVER touch LocationManager or real GPS even if prefs are malformed.
        if (app.zaxor.extension.maps.MapsVirtualLocation.isActive() && vMode == app.zaxor.extension.maps.MapsVirtualLocation.MODE_TELEPORT) {
            android.location.Location synth = app.zaxor.extension.maps.MapsVirtualLocation.synthesizeTeleportLocation();
            if (synth != null) return synth;
            double[] parsed = app.zaxor.extension.maps.MapsVirtualLocation.parseCoordinates(app.zaxor.extension.maps.ZaxorMapsPrefs.VIRTUAL_LOC_COORDS);
            double[] fb = parsed != null ? parsed : new double[] { 21.028511, 105.854165 };
            android.location.Location out = new android.location.Location("zaxor_virtual");
            out.setLatitude(fb[0]);
            out.setLongitude(fb[1]);
            return out;
        }
        try {
            android.location.LocationManager lm = (android.location.LocationManager) getSystemService(android.content.Context.LOCATION_SERVICE);
            if (lm != null && (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    || checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED)) {
                android.location.Location gps = lm.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER);
                android.location.Location net = lm.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER);
                android.location.Location best = gps;
                if (net != null && (best == null || net.getTime() > best.getTime())) best = net;
                if (best != null) {
                    if (app.zaxor.extension.maps.MapsVirtualLocation.isActive() && vMode == app.zaxor.extension.maps.MapsVirtualLocation.MODE_PRIVACY_JITTER) {
                        android.location.Location jittered = app.zaxor.extension.maps.MapsVirtualLocation.transform(best);
                        if (jittered == null) return null; // Fail closed: never expose unjittered GPS
                        best = jittered;
                    }
                    if (app.zaxor.extension.maps.MapsParkingSpot.isValidLatLng(best.getLatitude(), best.getLongitude())) {
                        return best;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private double[] resolveCurrentOrFallbackCoords() {
        android.location.Location loc = resolveCurrentOrFallbackLocation();
        if (loc == null) return null;
        return new double[] { loc.getLatitude(), loc.getLongitude() };
    }

    private void showTripComputerConfigDialog(final TextView summaryView, final TextView cfgView) {
        final String[] presets = {
                t("Xe máy xăng (2.2 L/100km · 22,000 VND/L)", "Motorcycle Petrol (2.2 L/100km · 22,000 VND/L)"),
                t("Ô tô xăng (7.5 L/100km · 22,000 VND/L)", "Car Petrol (7.5 L/100km · 22,000 VND/L)"),
                t("Ô tô điện EV (16.0 kWh/100km · 3,858 VND/kWh)", "EV Car (16.0 kWh/100km · 3,858 VND/kWh)"),
                t("Ô tô xăng USD (8.0 L/100km · $1/L)", "Car Petrol USD (8.0 L/100km · $1/L)"),
                t("Đặt lại số liệu chuyến đi về 0", "Reset trip odometer to 0")
        };
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(t("Cấu hình Đồng hồ chuyến đi", "Trip Computer Profile"))
                .setItems(presets, (d, which) -> {
                    if (which == 0) {
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_EV_MODE, false);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_CONSUMPTION_X10, 22);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_UNIT_PRICE, 22000);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_CURRENCY, "VND");
                    } else if (which == 1) {
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_EV_MODE, false);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_CONSUMPTION_X10, 75);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_UNIT_PRICE, 22000);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_CURRENCY, "VND");
                    } else if (which == 2) {
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_EV_MODE, true);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_CONSUMPTION_X10, 160);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_UNIT_PRICE, 3858);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_CURRENCY, "VND");
                    } else if (which == 3) {
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setBool(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_EV_MODE, false);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_CONSUMPTION_X10, 80);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setInt(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_UNIT_PRICE, 1);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_TRIP_CURRENCY, "USD");
                    } else if (which == 4) {
                        app.zaxor.extension.maps.MapsTripComputer.reset();
                    }
                    summaryView.setText(app.zaxor.extension.maps.MapsTripComputer.summaryLine(this, app.zaxor.extension.maps.ZaxorMapsPrefs.HUD_IMPERIAL));
                    cfgView.setText(String.format(java.util.Locale.US, "%s %.1f/100km \u00B7 %d %s",
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TRIP_EV_MODE ? "EV kWh" : "Fuel L",
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TRIP_CONSUMPTION_X10 / 10.0,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TRIP_UNIT_PRICE,
                            app.zaxor.extension.maps.ZaxorMapsPrefs.TRIP_CURRENCY));
                })
                .setNegativeButton(t("Đóng", "Close"), null)
                .show();
    }

    private void showVietnamAlertsDialog(final TextView summaryView) {
        java.util.List<String> pkgs = app.zaxor.extension.maps.MapsVietnamAlerts.supportedPackages();
        boolean vmAvail = app.zaxor.extension.maps.MapsVietmapWidget.isWidgetAvailable(this);
        boolean vmBound = app.zaxor.extension.maps.MapsVietmapWidget.isWidgetBound(this);
        java.util.List<String> items = new java.util.ArrayList<>();
        items.add(t("Tự động (Ưu tiên ứng dụng đã cài)", "Auto (First installed provider)"));
        for (int i = 0; i < pkgs.size(); i++) {
            String p = pkgs.get(i);
            boolean inst = app.zaxor.extension.maps.MapsVietnamAlerts.isProviderInstalled(this, p);
            boolean api = app.zaxor.extension.maps.MapsVietnamAlerts.offersAlertBridge(this, p);
            String badge = app.zaxor.extension.maps.MapsVietnamAlerts.PKG_VIETMAP.equals(p)
                    ? (vmBound ? " [Widget Live]" : vmAvail ? " [Widget Ready]" : inst ? " [Installed]" : " [Not installed]")
                    : (api ? " [API Ready]" : inst ? " [Installed]" : " [Not installed]");
            items.add(app.zaxor.extension.maps.MapsVietnamAlerts.displayName(p) + badge);
        }
        if (vmAvail || vmBound) {
            items.add(vmBound
                    ? t("Ngắt kết nối Widget VIETMAP LIVE", "Disconnect VIETMAP LIVE Widget")
                    : t("Kết nối trực tiếp Widget VIETMAP LIVE (Non-Root)", "Bind Live VIETMAP LIVE Widget (Non-Root)"));
        }
        String[] labels = items.toArray(new String[0]);
        AlertDialog dlg = new AlertDialog.Builder(this, dark ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(t("Nguồn cảnh báo giao thông VN / Waze Mod", "Regional Driving Alert Provider"))
                .setItems(labels, (d, which) -> {
                    if (which == 0) {
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIETMAP_PROVIDER, "");
                    } else if (which <= pkgs.size()) {
                        String pkg = pkgs.get(which - 1);
                        app.zaxor.extension.maps.ZaxorMapsPrefs.setString(this, app.zaxor.extension.maps.ZaxorMapsPrefs.KEY_VIETMAP_PROVIDER, pkg);
                        if (app.zaxor.extension.maps.MapsVietnamAlerts.PKG_VIETMAP.equals(pkg) && vmAvail && !vmBound) {
                            app.zaxor.extension.maps.MapsVietmapWidget.requestWidgetBind(this);
                        } else if (app.zaxor.extension.maps.MapsVietnamAlerts.isProviderInstalled(this, pkg)) {
                            app.zaxor.extension.maps.MapsVietnamAlerts.openAccessScreen(this, pkg);
                        }
                    } else {
                        if (vmBound) {
                            app.zaxor.extension.maps.MapsVietmapWidget.unbindWidget(this);
                        } else {
                            app.zaxor.extension.maps.MapsVietmapWidget.requestWidgetBind(this);
                        }
                    }
                    summaryView.setText(app.zaxor.extension.maps.MapsVietnamAlerts.statusSummary(this));
                })
                .setNegativeButton(t("Đóng", "Close"), null)
                .create();
        app.zaxor.extension.maps.MapsWindowSecurity.secureDialog(this, dlg);
        dlg.show();
    }

    private void restartSoon(View v) {
        if (restartBar != null) {
            restartBar.setVisibility(View.VISIBLE);
        } else {
            Toast.makeText(this, t("Khởi động lại Maps để áp dụng thay đổi", "Restart Maps to apply changes"), Toast.LENGTH_SHORT).show();
        }
    }

    /** [title 16 sp / summary 14 sp] -- the Settings row, text only. */
    private String playingMediaSummary(boolean declared) {
        if (!declared) return "Not on a root mount install";
        return PlayingMedia.allowed(this) ? "On" : "Needs notification access";
    }

    private void openNotificationAccess() {
        android.content.ComponentName listener = new android.content.ComponentName(this, MediaListener.class);
        try {
            startActivity(new android.content.Intent("android.settings.NOTIFICATION_LISTENER_DETAIL_SETTINGS")
                    .putExtra("android.provider.extra.NOTIFICATION_LISTENER_COMPONENT_NAME", listener.flattenToString()));
        } catch (Throwable t) {
            startActivity(new android.content.Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
        }
    }

    /**
     * Sculpted Aurora X0R glass card row preserving the exact DOM invariant required by
     * {@code ExternalSettingsTest}: {@code r.getChildAt(0)} is the vertical text column with
     * {@code title} at index 0 and {@code summary} at index 1.
     */
    private LinearLayout rowBase(String label, String sub) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(14), dp(8), dp(14), dp(8));
        r.setMinimumHeight(dp(52));
        if (aurora != null) {
            r.setBackground(AuroraGraphics.makeGlassCard(this, aurora, false, false, 0));
        }
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(3);
        rlp.bottomMargin = dp(3);
        r.setLayoutParams(rlp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(text());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(tv);
        if (sub != null) {
            TextView s = new TextView(this);
            s.setText(sub);
            s.setTextColor(summary());
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            col.addView(s);
        }
        r.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        return r;
    }

    private View row(String label, String sub) { return rowBase(label, sub); }

    private View toggleRow(String label, String sub, Switch sw) {
        LinearLayout r = rowBase(label, sub);
        if (aurora != null) {
            android.content.res.ColorStateList thumbTint = new android.content.res.ColorStateList(
                    new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                    new int[]{0xFFFFFFFF, aurora.dark ? 0xFFE2E8F0 : 0xFFFFFFFF});
            android.content.res.ColorStateList trackTint = new android.content.res.ColorStateList(
                    new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                    new int[]{aurora.accent, aurora.dark ? 0xFF334155 : 0xFFCBD5E1});
            sw.setThumbTintList(thumbTint);
            sw.setTrackTintList(trackTint);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(dp(12));
        r.addView(sw, lp);
        r.setOnClickListener(v -> {
            if (sw.isEnabled()) {
                AuroraMotion.hapticTick(v, aurora);
                sw.toggle();
            }
        });
        return r;
    }

    private int dp(int v) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()); }

    /**
     * The account sheet's "Customization" row: opens this screen and leaves the sheet open
     * behind it (when Keep account sheet open is applied; otherwise the flag is unread).
     * The row builder hands over its Activity, because the sheet calls row listeners with
     * a null View.
     */
    public static final class Open implements View.OnClickListener {
        private final android.content.Context context;

        public Open(android.content.Context context) { this.context = context; }

        @Override
        public void onClick(View v) {
            Shapes.SKIP_DISMISS = true;
            context.startActivity(Screens.intent(context, CustomizationActivity.class));
        }
    }

    /** The Power Saving Options row on the account sheet: this screen's power page, the sheet left open behind it. */
    public static final class OpenPower implements View.OnClickListener {
        private final android.content.Context context;

        public OpenPower(android.content.Context context) { this.context = context; }

        @Override
        public void onClick(View v) {
            Shapes.SKIP_DISMISS = true;
            context.startActivity(Screens.intent(context, CustomizationActivity.class).putExtra(EXTRA_PAGE, PAGE_POWER));
        }
    }

    /** The Waze & external data source row on the account sheet: this screen's Waze page, the sheet left open behind it. */
    public static final class OpenWaze implements View.OnClickListener {
        private final android.content.Context context;

        public OpenWaze(android.content.Context context) { this.context = context; }

        @Override
        public void onClick(View v) {
            Shapes.SKIP_DISMISS = true;
            context.startActivity(Screens.intent(context, CustomizationActivity.class).putExtra(EXTRA_PAGE, PAGE_WAZE));
        }
    }

    /**
     * The Power Saving Options row's icon: Android's battery saver, a battery outline with a
     * plus, cut out of Maps' own solid battery (gs_battery_full_fill1) so it is tinted like the
     * sheet's other icons, in every theme.
     */
    public static android.graphics.drawable.Drawable powerRowIcon(android.graphics.drawable.Drawable battery) {
        return battery == null ? null : new BatterySaverIcon(battery);
    }

    /** [battery] seen through a stencil on Maps' 24 x 24 icon grid: its walls, and a plus inside. */
    static final class BatterySaverIcon extends android.graphics.drawable.DrawableWrapper {
        private final android.graphics.Path stencil = new android.graphics.Path(), scaled = new android.graphics.Path();
        private final android.graphics.Matrix matrix = new android.graphics.Matrix();

        BatterySaverIcon(android.graphics.drawable.Drawable battery) {
            super(battery);
            stencil.setFillType(android.graphics.Path.FillType.EVEN_ODD);
            stencil.addRect(-1, -1, 25, 25, android.graphics.Path.Direction.CW);
            // The battery's inside, as Maps' empty battery (gs_battery_0_bar) has it ...
            stencil.addRect(9, 6, 15, 20, android.graphics.Path.Direction.CW);
            // ... with a plus in its middle, clear of the walls.
            float cx = 12, cy = 13, a = 2.2f, t = 0.9f;
            stencil.moveTo(cx - t, cy - a);
            stencil.lineTo(cx + t, cy - a);
            stencil.lineTo(cx + t, cy - t);
            stencil.lineTo(cx + a, cy - t);
            stencil.lineTo(cx + a, cy + t);
            stencil.lineTo(cx + t, cy + t);
            stencil.lineTo(cx + t, cy + a);
            stencil.lineTo(cx - t, cy + a);
            stencil.lineTo(cx - t, cy + t);
            stencil.lineTo(cx - a, cy + t);
            stencil.lineTo(cx - a, cy - t);
            stencil.lineTo(cx - t, cy - t);
            stencil.close();
        }

        @Override
        public void draw(android.graphics.Canvas c) {
            android.graphics.Rect b = getBounds();
            if (b.isEmpty()) return;
            matrix.setScale(b.width() / 24f, b.height() / 24f);
            matrix.postTranslate(b.left, b.top);
            stencil.transform(matrix, scaled);
            int saved = c.save();
            c.clipPath(scaled);
            super.draw(c);
            c.restoreToCount(saved);
        }
    }
}
