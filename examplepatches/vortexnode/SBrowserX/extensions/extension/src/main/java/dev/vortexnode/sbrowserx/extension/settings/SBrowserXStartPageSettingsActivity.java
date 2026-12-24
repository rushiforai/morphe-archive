package dev.vortexnode.sbrowserx.extension.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import dev.vortexnode.sbrowserx.extension.SBrowserXHooks;
import dev.vortexnode.sbrowserx.extension.SBrowserXPrefs;
import dev.vortexnode.sbrowserx.extension.SBrowserXStartPageServer;
import dev.vortexnode.sbrowserx.extension.SBrowserXStrings;

public final class SBrowserXStartPageSettingsActivity extends Activity {
    private static final int REQ_PICK_WALLPAPER = 5201;

    private TextView wallpaperModeSummary;
    private TextView onlineSourceSummary;
    private TextView wallpaperIntervalSummary;
    private boolean awaitingSamsungWallpaper = false;
    private long samsungWallpaperPrevMod = -1L;
    private TextView wallpaperDimValue;
    private TextView weatherCitySummary;
    private TextView weatherUnitSummary;
    private TextView shortcutsCountSummary;
    private TextView gridColsSummary;
    private TextView fabPosSummary;
    private TextView startupModeSummary;
    private TextView weatherStyleSummary;
    private TextView weatherForecastSummary;
    private LinearLayout weatherCityRow;
    private LinearLayout weatherUnitRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SBrowserXPrefs.init(this);
        SBrowserXStartPageServer.ensureStarted(this);

        boolean night = SBrowserXHooks.isBrowserNightMode(this);
        boolean amoled = night && SBrowserXPrefs.isAmoledBlackEnabled(this);
        int bgColor = night ? (amoled ? 0xFF000000 : 0xFF0B0B0D) : 0xFFF2F3F7;
        int cardColor = night ? (amoled ? 0xFF101012 : 0xFF1A1A1E) : 0xFFFFFFFF;
        int textPrimary = night ? 0xFFF5F5F7 : 0xFF141416;
        int textSecondary = night ? 0xFF9EA2AD : 0xFF6B707C;

        getWindow().setStatusBarColor(bgColor);
        getWindow().setNavigationBarColor(bgColor);
        if (!night) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bgColor);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        SBrowserXSettingsActivity.applyOneUiEdgeToEdgePadding(root, dp(16), dp(14), dp(16), dp(36));

        root.addView(SBrowserXSettingsActivity.buildOneUiHeader(
                this, SBrowserXStrings.get(SBrowserXStrings.SP_TITLE), night, textPrimary, v -> finish()));

        // --- Card 1: Wallpaper ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.SP_CAT_WALLPAPER), textSecondary));
        LinearLayout wpCard = card(cardColor);
        wallpaperModeSummary = addRow(wpCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_SOURCE),
                wallpaperModeLabel(SBrowserXPrefs.getStartPageWallpaperMode(this)),
                textPrimary, textSecondary, v -> showWallpaperSourceDialog(night));
        wpCard.addView(divider(night));
        addRow(wpCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_PICK_PHONE),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_PICK_PHONE_SUM),
                textPrimary, textSecondary, v -> launchPhoneWallpaperPicker());
        wpCard.addView(divider(night));
        addRow(wpCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_SAMSUNG_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_SAMSUNG_SUM),
                textPrimary, textSecondary, v -> launchSamsungWallpaperPicker());
        wpCard.addView(divider(night));
        final View onlineSourceDot = createTealDot();
        onlineSourceDot.setVisibility(SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_SOURCE_165)
                ? View.VISIBLE : View.GONE);
        onlineSourceSummary = addRow(wpCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_ONLINE_WP_SOURCE),
                onlineSourceLabel(SBrowserXPrefs.getStartPageOnlineWallpaperSource(this)),
                textPrimary, textSecondary, onlineSourceDot, v -> showOnlineSourceDialog(night, onlineSourceDot));
        wpCard.addView(divider(night));
        final View wallpaperIntervalDot = createTealDot();
        wallpaperIntervalDot.setVisibility(SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_INTERVAL_165)
                ? View.VISIBLE : View.GONE);
        wallpaperIntervalSummary = addRow(wpCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_INTERVAL),
                wallpaperIntervalLabel(SBrowserXPrefs.getStartPageWallpaperInterval(this)),
                textPrimary, textSecondary, wallpaperIntervalDot, v -> showWallpaperIntervalDialog(night, wallpaperIntervalDot));
        wpCard.addView(divider(night));
        final View onlineWpDot = createTealDot();
        onlineWpDot.setVisibility((SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY)
                || SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY_165))
                ? View.VISIBLE : View.GONE);
        addRow(wpCard,
                SBrowserXStrings.get("sp_change_online_wp"),
                SBrowserXStrings.get(SBrowserXStrings.SP_ONLINE_WP_GALLERY_SUM),
                textPrimary, textSecondary, onlineWpDot, v -> {
                    SBrowserXPrefs.markFeatureViewed(this, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY);
                    SBrowserXPrefs.markFeatureViewed(this, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY_165);
                    onlineWpDot.setVisibility(View.GONE);
                    openOnlineWallpaperGallery();
                });
        wpCard.addView(divider(night));
        addDimSliderRow(wpCard, textPrimary, textSecondary);
        wpCard.addView(divider(night));
        addGlassOpacitySlider(wpCard, textPrimary);
        root.addView(wpCard);

        // --- Card 3: Weather (Open-Meteo, OFF by default) ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.SP_CAT_WEATHER), textSecondary));
        LinearLayout wxCard = card(cardColor);
        addSwitchRow(wxCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_WX_ENABLE),
                SBrowserXStrings.get(SBrowserXStrings.SP_WX_ENABLE_SUM),
                SBrowserXPrefs.isStartPageWeatherEnabled(this), night, textPrimary, textSecondary,
                (btn, checked) -> {
                    SBrowserXPrefs.setStartPageWeatherEnabled(this, checked);
                    SBrowserXStartPageServer.invalidateWeatherCache();
                    refreshState();
                });
        wxCard.addView(divider(night));
        weatherCityRow = new LinearLayout(this);
        weatherCityRow.setOrientation(LinearLayout.VERTICAL);
        weatherCitySummary = addRow(weatherCityRow,
                SBrowserXStrings.get(SBrowserXStrings.SP_WX_CITY),
                cityLabel(SBrowserXPrefs.getStartPageWeatherCity(this)),
                textPrimary, textSecondary, v -> showCityDialog(night));
        wxCard.addView(weatherCityRow);
        wxCard.addView(divider(night));
        weatherUnitRow = new LinearLayout(this);
        weatherUnitRow.setOrientation(LinearLayout.VERTICAL);
        weatherUnitSummary = addRow(weatherUnitRow,
                SBrowserXStrings.get(SBrowserXStrings.SP_WX_UNIT),
                "F".equalsIgnoreCase(SBrowserXPrefs.getStartPageWeatherUnit(this)) ? "°F (Fahrenheit)" : "°C (Celsius)",
                textPrimary, textSecondary, v -> showUnitDialog(night));
        wxCard.addView(weatherUnitRow);
        wxCard.addView(divider(night));
        boolean ruWx = SBrowserXStrings.getAppLang().startsWith("ru");
        weatherStyleSummary = addRow(wxCard,
                SBrowserXStrings.get("sp_wx_style"),
                weatherStyleLabel(),
                textPrimary, textSecondary, v -> showWeatherStyleDialog(night));
        wxCard.addView(divider(night));
        weatherForecastSummary = addRow(wxCard,
                SBrowserXStrings.get("sp_wx_forecast"),
                weatherForecastLabel(),
                textPrimary, textSecondary, v -> showWeatherForecastDialog(night));
        wxCard.addView(divider(night));
        final View dynBgDot = createTealDot();
        dynBgDot.setVisibility(SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_WEATHER_DYNAMIC_BG)
                ? View.VISIBLE : View.GONE);
        addSwitchRow(wxCard,
                SBrowserXStrings.get("sp_wx_dynamic_bg"),
                SBrowserXStrings.get("sp_wx_dynamic_bg_sum"),
                SBrowserXPrefs.isStartPageWeatherDynamicBg(this), night, textPrimary, textSecondary,
                dynBgDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setStartPageWeatherDynamicBg(this, checked);
                    dynBgDot.setVisibility(View.GONE);
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                });
        root.addView(wxCard);

        // --- Card 4: Shortcuts ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.SP_CAT_SHORTCUTS), textSecondary));
        LinearLayout scCard = card(cardColor);
        gridColsSummary = addRow(scCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_SC_GRID_COLS),
                gridColsLabel(),
                textPrimary, textSecondary, v -> showGridColsDialog(night));
        scCard.addView(divider(night));
        addSwitchRow(scCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_SC_TILE_FILL),
                SBrowserXStrings.get(SBrowserXStrings.SP_SC_TILE_FILL_SUM),
                SBrowserXPrefs.isStartPageTileFillEnabled(this), night, textPrimary, textSecondary,
                (btn, checked) -> {
                    SBrowserXPrefs.setStartPageTileFillEnabled(this, checked);
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                });
        scCard.addView(divider(night));
        final View tileStyleDot = createTealDot();
        tileStyleDot.setVisibility(SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_TILE_FILL_STYLE_164)
                ? View.VISIBLE : View.GONE);
        final TextView[] fillStyleSumRef = new TextView[1];
        fillStyleSumRef[0] = addRow(scCard,
                SBrowserXStrings.tileFillStyleTitle(),
                SBrowserXStrings.tileFillStyleLabel(
                        dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.getTileFillStyle(this)),
                textPrimary, textSecondary, tileStyleDot,
                v -> showTileFillStyleDialog(night, textPrimary, textSecondary, fillStyleSumRef));
        scCard.addView(divider(night));
        final View addrScDot = createTealDot();
        addrScDot.setVisibility(SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ADDR_BAR_SHORTCUTS)
                ? View.VISIBLE : View.GONE);
        addSwitchRow(scCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_ADDR_SHORTCUTS_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.SP_ADDR_SHORTCUTS_SUMMARY),
                SBrowserXPrefs.isStartPageAddressBarShortcutsEnabled(this), night, textPrimary, textSecondary,
                addrScDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setStartPageAddressBarShortcutsEnabled(this, checked);
                    addrScDot.setVisibility(View.GONE);
                });
        scCard.addView(divider(night));
        boolean ruLang = SBrowserXStrings.getAppLang().startsWith("ru");
        addSwitchRow(scCard,
                SBrowserXStrings.get("sp_hide_labels"),
                SBrowserXStrings.get("sp_hide_labels_sum"),
                SBrowserXPrefs.isStartPageHideLabels(this), night, textPrimary, textSecondary,
                (btn, checked) -> {
                    SBrowserXPrefs.setStartPageHideLabels(this, checked);
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                });
        scCard.addView(divider(night));
        addRow(scCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_SC_ADD),
                SBrowserXStrings.get(SBrowserXStrings.SP_SC_ADD_SUM),
                textPrimary, textSecondary, v -> showAddShortcutDialog(night));
        scCard.addView(divider(night));
        shortcutsCountSummary = addRow(scCard,
                SBrowserXStrings.get(SBrowserXStrings.SP_SC_CLEAR),
                shortcutsLabel(),
                textPrimary, textSecondary, v -> confirmClearShortcuts(night));
        scCard.addView(divider(night));
        addTileSizeSlider(scCard, textPrimary);
        scCard.addView(divider(night));
        addTopOffsetSlider(scCard, textPrimary, textSecondary);
        scCard.addView(divider(night));
        addSwitchRow(scCard,
                SBrowserXStrings.get("sp_hide_fabs"),
                SBrowserXStrings.get("sp_hide_fabs_sum"),
                SBrowserXPrefs.isStartPageHideFabs(this), night, textPrimary, textSecondary,
                (btn, checked) -> {
                    SBrowserXPrefs.setStartPageHideFabs(this, checked);
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                });
        scCard.addView(divider(night));
        fabPosSummary = addRow(scCard,
                SBrowserXStrings.get("sp_fab_pos"),
                fabPosLabel(),
                textPrimary, textSecondary, v -> showFabPosDialog(night));
        scCard.addView(divider(night));
        startupModeSummary = addRow(scCard,
                SBrowserXStrings.get("sp_startup_mode"),
                startupModeLabel(),
                textPrimary, textSecondary, v -> showStartupModeDialog(night));
        root.addView(scCard);

        scroll.addView(root);
        setContentView(scroll);
        dev.vortexnode.sbrowserx.extension.SBrowserXHooks.applySettingsSystemBars(this, bgColor, night);
        refreshState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (awaitingSamsungWallpaper) {
            awaitingSamsungWallpaper = false;
            importSamsungWallpaperIfUpdated();
        }
    }

    private File resolveSamsungWallpaperFile() {
        try {
            File qaDir = getApplicationContext().getDir("qa_images", MODE_PRIVATE);
            String fileName = "qa_wallpaper";
            try {
                Class<?> wuCls = Class.forName("com.sec.android.app.sbrowser.wallpaper.utils.WallpaperUtils");
                Object inst = wuCls.getField("INSTANCE").get(null);
                Object res = wuCls.getMethod("getFileName", android.content.Context.class).invoke(inst, this);
                if (res instanceof String && !((String) res).isEmpty()) {
                    fileName = (String) res;
                }
            } catch (Throwable ignored) {}
            File primary = new File(qaDir, fileName + ".jpg");
            if (primary.exists() && primary.length() > 0) return primary;
            File fallback = new File(qaDir, "qa_wallpaper.jpg");
            if (fallback.exists() && fallback.length() > 0) return fallback;
        } catch (Throwable ignored) {}
        return null;
    }

    private void launchSamsungWallpaperPicker() {
        try {
            SBrowserXPrefs.setStartPageWallpaperMode(this, SBrowserXStartPageServer.WALLPAPER_SAMSUNG);
            SBrowserXStartPageServer.invalidateWallpaperCache();
            SBrowserXPrefs.bumpStartPageWallpaperVersion(this);
            refreshState();
            awaitingSamsungWallpaper = true;

            android.app.Application app = getApplication();
            Object appContainer = app.getClass().getMethod("getAppContainer").invoke(app);
            Object navContainer = appContainer.getClass().getMethod("getNavigationContainer").invoke(appContainer);
            Object wpNav = navContainer.getClass().getMethod("getWallpaperOptionNavigator").invoke(navContainer);
            wpNav.getClass().getMethod("navigateToWallpaperOption", android.content.Context.class).invoke(wpNav, this);
        } catch (Throwable t) {
            awaitingSamsungWallpaper = false;
            Toast.makeText(this, SBrowserXStrings.get(SBrowserXStrings.SP_WP_SAMSUNG_TITLE), Toast.LENGTH_SHORT).show();
        }
    }

    private void importSamsungWallpaperIfUpdated() {
        Runnable syncNow = () -> {
            try {
                SBrowserXPrefs.setStartPageWallpaperMode(this, SBrowserXStartPageServer.WALLPAPER_SAMSUNG);
                SBrowserXStartPageServer.invalidateWallpaperCache();
                SBrowserXPrefs.bumpStartPageWallpaperVersion(this);
                refreshState();
            } catch (Throwable ignored) {}
        };
        syncNow.run();
        android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        h.postDelayed(syncNow, 500L);
        h.postDelayed(syncNow, 1500L);
    }

    @Override
    protected void onPause() {
        super.onPause();
        dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
    }

    private void refreshState() {
        dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
        if (wallpaperModeSummary != null) {
            wallpaperModeSummary.setText(wallpaperModeLabel(SBrowserXPrefs.getStartPageWallpaperMode(this)));
        }
        if (onlineSourceSummary != null) {
            onlineSourceSummary.setText(onlineSourceLabel(SBrowserXPrefs.getStartPageOnlineWallpaperSource(this)));
        }
        if (wallpaperIntervalSummary != null) {
            wallpaperIntervalSummary.setText(wallpaperIntervalLabel(SBrowserXPrefs.getStartPageWallpaperInterval(this)));
        }
        boolean wxOn = SBrowserXPrefs.isStartPageWeatherEnabled(this);
        if (weatherCityRow != null) {
            weatherCityRow.setEnabled(wxOn);
            weatherCityRow.setAlpha(wxOn ? 1.0f : 0.45f);
        }
        if (weatherUnitRow != null) {
            weatherUnitRow.setEnabled(wxOn);
            weatherUnitRow.setAlpha(wxOn ? 1.0f : 0.45f);
        }
        if (weatherCitySummary != null) {
            weatherCitySummary.setText(cityLabel(SBrowserXPrefs.getStartPageWeatherCity(this)));
        }
        if (weatherUnitSummary != null) {
            weatherUnitSummary.setText("F".equalsIgnoreCase(SBrowserXPrefs.getStartPageWeatherUnit(this)) ? "°F (Fahrenheit)" : "°C (Celsius)");
        }
        if (shortcutsCountSummary != null) {
            shortcutsCountSummary.setText(shortcutsLabel());
        }
        if (gridColsSummary != null) {
            gridColsSummary.setText(gridColsLabel());
        }
    }

    private String wallpaperModeLabel(String mode) {
        if (SBrowserXStartPageServer.WALLPAPER_LOCAL.equals(mode)) return SBrowserXStrings.get(SBrowserXStrings.SP_WP_MODE_LOCAL);
        if (SBrowserXStartPageServer.WALLPAPER_ONLINE.equals(mode)) return SBrowserXStrings.get(SBrowserXStrings.SP_WP_MODE_ONLINE);
        if (SBrowserXStartPageServer.WALLPAPER_SAMSUNG.equals(mode)) return SBrowserXStrings.get(SBrowserXStrings.SP_WP_SAMSUNG_TITLE);
        return SBrowserXStrings.get(SBrowserXStrings.SP_WP_MODE_AMOLED);
    }

    private String cityLabel(String city) {
        return (city == null || city.trim().isEmpty())
                ? SBrowserXStrings.get(SBrowserXStrings.SP_WX_CITY_AUTO)
                : city.trim();
    }

    private String weatherStyleLabel() {
        String st = SBrowserXPrefs.getStartPageWeatherStyle(this);
        if ("compact".equals(st)) return SBrowserXStrings.get("sp_wx_style_compact");
        if ("hero".equals(st)) return SBrowserXStrings.get("sp_wx_style_hero");
        return SBrowserXStrings.get("sp_wx_style_std");
    }

    private void showWeatherStyleDialog(boolean night) {
        final String[] keys = { "standard", "compact", "hero" };
        final String[] labels = new String[] {
                SBrowserXStrings.get("sp_wx_style_std"),
                SBrowserXStrings.get("sp_wx_style_compact"),
                SBrowserXStrings.get("sp_wx_style_hero")
        };
        String cur = SBrowserXPrefs.getStartPageWeatherStyle(this);
        int checked = 0;
        for (int i = 0; i < keys.length; i++) if (keys[i].equals(cur)) checked = i;
        new AlertDialog.Builder(this, night ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(SBrowserXStrings.get("sp_wx_style"))
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    SBrowserXPrefs.setStartPageWeatherStyle(this, keys[which]);
                    if (weatherStyleSummary != null) weatherStyleSummary.setText(weatherStyleLabel());
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                    d.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String weatherForecastLabel() {
        String fc = SBrowserXPrefs.getStartPageWeatherForecast(this);
        if ("hourly".equals(fc)) return SBrowserXStrings.get("sp_wx_fc_hourly");
        if ("daily".equals(fc)) return SBrowserXStrings.get("sp_wx_fc_daily");
        if ("off".equals(fc)) return SBrowserXStrings.get("sp_wx_fc_off");
        return SBrowserXStrings.get("sp_wx_fc_both");
    }

    private void showWeatherForecastDialog(boolean night) {
        final String[] keys = { "both", "hourly", "daily", "off" };
        final String[] labels = new String[] {
                SBrowserXStrings.get("sp_wx_fc_both"),
                SBrowserXStrings.get("sp_wx_fc_hourly"),
                SBrowserXStrings.get("sp_wx_fc_daily"),
                SBrowserXStrings.get("sp_wx_fc_off")
        };
        String cur = SBrowserXPrefs.getStartPageWeatherForecast(this);
        int checked = 0;
        for (int i = 0; i < keys.length; i++) if (keys[i].equals(cur)) checked = i;
        new AlertDialog.Builder(this, night ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(SBrowserXStrings.get("sp_wx_forecast"))
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    SBrowserXPrefs.setStartPageWeatherForecast(this, keys[which]);
                    if (weatherForecastSummary != null) weatherForecastSummary.setText(weatherForecastLabel());
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                    d.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String fabPosLabel() {
        String pos = SBrowserXPrefs.getStartPageFabPos(this);
        if ("bottom_right".equals(pos)) return SBrowserXStrings.get("sp_fab_br");
        if ("top_left".equals(pos)) return SBrowserXStrings.get("sp_fab_tl");
        if ("bottom_left".equals(pos)) return SBrowserXStrings.get("sp_fab_bl");
        return SBrowserXStrings.get("sp_fab_tr");
    }

    private void showFabPosDialog(boolean night) {
        final String[] keys = { "top_right", "bottom_right", "top_left", "bottom_left" };
        final String[] labels = new String[] {
                SBrowserXStrings.get("sp_fab_tr"),
                SBrowserXStrings.get("sp_fab_br"),
                SBrowserXStrings.get("sp_fab_tl"),
                SBrowserXStrings.get("sp_fab_bl")
        };
        String cur = SBrowserXPrefs.getStartPageFabPos(this);
        int checked = 0;
        for (int i = 0; i < keys.length; i++) if (keys[i].equals(cur)) checked = i;
        new AlertDialog.Builder(this, night ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(SBrowserXStrings.get("sp_fab_pos"))
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    SBrowserXPrefs.setStartPageFabPos(this, keys[which]);
                    if (fabPosSummary != null) fabPosSummary.setText(fabPosLabel());
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                    d.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String startupModeLabel() {
        String mode = SBrowserXPrefs.getStartPageStartupMode(this);
        if ("clean_start_page".equals(mode)) {
            return SBrowserXStrings.get("sp_startup_clean");
        }
        return SBrowserXStrings.get("sp_startup_last");
    }

    private void showStartupModeDialog(boolean night) {
        final String[] keys = { "last_tab", "clean_start_page" };
        final String[] labels = new String[] {
                SBrowserXStrings.get("sp_startup_last"),
                SBrowserXStrings.get("sp_startup_clean")
        };
        int checked = "clean_start_page".equals(SBrowserXPrefs.getStartPageStartupMode(this)) ? 1 : 0;
        new AlertDialog.Builder(this, night ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(SBrowserXStrings.get("sp_startup_mode"))
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    SBrowserXPrefs.setStartPageStartupMode(this, keys[which]);
                    if (startupModeSummary != null) startupModeSummary.setText(startupModeLabel());
                    d.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String gridColsLabel() {
        return SBrowserXPrefs.getStartPageGridColumns(this) == 5
                ? SBrowserXStrings.get(SBrowserXStrings.SP_SC_GRID_5)
                : SBrowserXStrings.get(SBrowserXStrings.SP_SC_GRID_4);
    }

    private void showGridColsDialog(boolean night) {
        int theme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        String[] labels = new String[] {
                SBrowserXStrings.get(SBrowserXStrings.SP_SC_GRID_4),
                SBrowserXStrings.get(SBrowserXStrings.SP_SC_GRID_5)
        };
        int sel = SBrowserXPrefs.getStartPageGridColumns(this) == 5 ? 1 : 0;
        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.SP_SC_GRID_COLS))
                .setSingleChoiceItems(labels, sel, (d, which) -> {
                    SBrowserXPrefs.setStartPageGridColumns(this, which == 1 ? 5 : 4);
                    d.dismiss();
                    refreshState();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String shortcutsLabel() {
        int count = 0;
        try {
            count = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(this)).length();
        } catch (Throwable ignored) {}
        return SBrowserXStrings.get(SBrowserXStrings.SP_SC_COUNT) + ": " + count;
    }

    private void showWallpaperSourceDialog(boolean night) {
        int theme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        String[] values = new String[] {
                SBrowserXStartPageServer.WALLPAPER_AMOLED,
                SBrowserXStartPageServer.WALLPAPER_ONLINE,
                SBrowserXStartPageServer.WALLPAPER_SAMSUNG,
                SBrowserXStartPageServer.WALLPAPER_LOCAL
        };
        String[] labels = new String[] {
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_MODE_AMOLED),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_MODE_ONLINE),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_SAMSUNG_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_MODE_LOCAL)
        };
        String cur = SBrowserXPrefs.getStartPageWallpaperMode(this);
        int sel = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) sel = i;
        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.SP_WP_SOURCE))
                .setSingleChoiceItems(labels, sel, (d, which) -> {
                    String chosen = values[which];
                    SBrowserXPrefs.setStartPageWallpaperMode(this, chosen);
                    SBrowserXStartPageServer.invalidateWallpaperCache();
                    SBrowserXPrefs.bumpStartPageWallpaperVersion(this);
                    d.dismiss();
                    if (SBrowserXStartPageServer.WALLPAPER_LOCAL.equals(chosen)
                            && !SBrowserXStartPageServer.getLocalWallpaperFile(this).exists()) {
                        launchPhoneWallpaperPicker();
                    } else if (SBrowserXStartPageServer.WALLPAPER_ONLINE.equals(chosen)
                            && !SBrowserXStartPageServer.getOnlineWallpaperFile(this).exists()) {
                        openOnlineWallpaperGallery();
                    } else if (SBrowserXStartPageServer.WALLPAPER_SAMSUNG.equals(chosen)) {
                        File sf = SBrowserXStartPageServer.getSamsungWallpaperFile(this);
                        if (sf == null || !sf.exists() || sf.length() == 0L) {
                            launchSamsungWallpaperPicker();
                        }
                    }
                    refreshState();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String onlineSourceLabel(String source) {
        if (SBrowserXStartPageServer.ONLINE_SRC_SPOTLIGHT.equals(source)) {
            return "Windows Spotlight (4K)";
        }
        if (SBrowserXStartPageServer.ONLINE_SRC_NASA.equals(source)) {
            return SBrowserXStrings.get(SBrowserXStrings.SP_ONLINE_SRC_NASA);
        }
        if (SBrowserXStartPageServer.ONLINE_SRC_MIX.equals(source)) {
            return SBrowserXStrings.get(SBrowserXStrings.SP_ONLINE_SRC_MIX);
        }
        return "Bing Daily";
    }

    private void showOnlineSourceDialog(boolean night, final View dot) {
        int theme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        String[] values = new String[] {
                SBrowserXStartPageServer.ONLINE_SRC_BING,
                SBrowserXStartPageServer.ONLINE_SRC_SPOTLIGHT,
                SBrowserXStartPageServer.ONLINE_SRC_NASA,
                SBrowserXStartPageServer.ONLINE_SRC_MIX
        };
        String[] labels = new String[] {
                "Bing Daily",
                "Windows Spotlight (4K)",
                SBrowserXStrings.get(SBrowserXStrings.SP_ONLINE_SRC_NASA),
                SBrowserXStrings.get(SBrowserXStrings.SP_ONLINE_SRC_MIX)
        };
        String cur = SBrowserXPrefs.getStartPageOnlineWallpaperSource(this);
        int sel = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) sel = i;
        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.SP_ONLINE_WP_SOURCE))
                .setSingleChoiceItems(labels, sel, (d, which) -> {
                    SBrowserXPrefs.setStartPageOnlineWallpaperSource(this, values[which]);
                    SBrowserXPrefs.markFeatureViewed(this, SBrowserXPrefs.FEATURE_ONLINE_WP_SOURCE_165);
                    if (dot != null) dot.setVisibility(View.GONE);
                    d.dismiss();
                    refreshState();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private String wallpaperIntervalLabel(String interval) {
        if (SBrowserXStartPageServer.WP_INTERVAL_6H.equals(interval)) {
            return SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_6H);
        }
        if (SBrowserXStartPageServer.WP_INTERVAL_12H.equals(interval)) {
            return SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_12H);
        }
        if (SBrowserXStartPageServer.WP_INTERVAL_LAUNCH.equals(interval)) {
            return SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_LAUNCH);
        }
        if (SBrowserXStartPageServer.WP_INTERVAL_MANUAL.equals(interval)) {
            return SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_MANUAL);
        }
        return SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_DAILY);
    }

    private void showWallpaperIntervalDialog(boolean night, final View dot) {
        int theme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        String[] values = new String[] {
                SBrowserXStartPageServer.WP_INTERVAL_DAILY,
                SBrowserXStartPageServer.WP_INTERVAL_6H,
                SBrowserXStartPageServer.WP_INTERVAL_12H,
                SBrowserXStartPageServer.WP_INTERVAL_LAUNCH,
                SBrowserXStartPageServer.WP_INTERVAL_MANUAL
        };
        String[] labels = new String[] {
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_DAILY),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_6H),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_12H),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_LAUNCH),
                SBrowserXStrings.get(SBrowserXStrings.SP_WP_INT_MANUAL)
        };
        String cur = SBrowserXPrefs.getStartPageWallpaperInterval(this);
        int sel = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) sel = i;
        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.SP_WP_INTERVAL))
                .setSingleChoiceItems(labels, sel, (d, which) -> {
                    SBrowserXPrefs.setStartPageWallpaperInterval(this, values[which]);
                    SBrowserXPrefs.markFeatureViewed(this, SBrowserXPrefs.FEATURE_ONLINE_WP_INTERVAL_165);
                    if (dot != null) dot.setVisibility(View.GONE);
                    d.dismiss();
                    refreshState();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void launchPhoneWallpaperPicker() {
        Intent gallery = new Intent(Intent.ACTION_PICK);
        gallery.setDataAndType(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");

        boolean galleryIsFileExplorer = false;
        try {
            android.content.ComponentName cn = gallery.resolveActivity(getPackageManager());
            if (cn == null) {
                galleryIsFileExplorer = true;
            } else {
                String pkg = cn.getPackageName() != null ? cn.getPackageName().toLowerCase(java.util.Locale.ROOT) : "";
                if (pkg.contains("documentsui") || pkg.contains("filemanager") || pkg.contains("myfiles")) {
                    galleryIsFileExplorer = true;
                }
            }
        } catch (Throwable ignored) {}

        Intent docs = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        docs.addCategory(Intent.CATEGORY_OPENABLE);
        docs.setType("image/*");

        java.util.ArrayList<Intent> candidates = new java.util.ArrayList<>(3);
        if (!galleryIsFileExplorer) {
            candidates.add(gallery);
        }
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            Intent photoPicker = new Intent(android.provider.MediaStore.ACTION_PICK_IMAGES);
            photoPicker.setType("image/*");
            candidates.add(photoPicker);
        }
        if (galleryIsFileExplorer) {
            candidates.add(gallery);
        }
        candidates.add(docs);

        for (Intent i : candidates) {
            try {
                startActivityForResult(i, REQ_PICK_WALLPAPER);
                return;
            } catch (Throwable ignored) {}
        }
        Toast.makeText(this, "Picker unavailable", Toast.LENGTH_SHORT).show();
    }

    private void openOnlineWallpaperGallery() {
        dev.vortexnode.sbrowserx.extension.SBrowserXWallpaperPickerDialog.show(this, () -> {
            dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.invalidateWallpaperBitmapCache();
            dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
            refreshState();
        });
    }

    private void showCityDialog(boolean night) {
        int theme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        EditText et = new EditText(this);
        et.setHint(SBrowserXStrings.get(SBrowserXStrings.SP_WX_CITY_HINT));
        et.setText(SBrowserXPrefs.getStartPageWeatherCity(this));
        et.setSingleLine(true);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setPadding(dp(22), dp(10), dp(22), 0);
        wrap.addView(et, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.SP_WX_CITY))
                .setView(wrap)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    SBrowserXPrefs.setStartPageWeatherCity(this, et.getText().toString().trim());
                    SBrowserXStartPageServer.invalidateWeatherCache();
                    refreshState();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showUnitDialog(boolean night) {
        int theme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        String[] vals = new String[] { "C", "F" };
        String[] labels = new String[] { "°C (Celsius)", "°F (Fahrenheit)" };
        int sel = "F".equalsIgnoreCase(SBrowserXPrefs.getStartPageWeatherUnit(this)) ? 1 : 0;
        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.SP_WX_UNIT))
                .setSingleChoiceItems(labels, sel, (d, which) -> {
                    SBrowserXPrefs.setStartPageWeatherUnit(this, vals[which]);
                    SBrowserXStartPageServer.invalidateWeatherCache();
                    d.dismiss();
                    refreshState();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showAddShortcutDialog(boolean night) {
        int theme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(22), dp(10), dp(22), 0);
        EditText etName = new EditText(this);
        etName.setHint(SBrowserXStrings.get(SBrowserXStrings.SP_SC_NAME_HINT));
        etName.setSingleLine(true);
        EditText etUrl = new EditText(this);
        etUrl.setHint("https://example.com");
        etUrl.setSingleLine(true);
        wrap.addView(etName);
        wrap.addView(etUrl);
        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.SP_SC_ADD))
                .setView(wrap)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String url = etUrl.getText().toString().trim();
                    String name = etName.getText().toString().trim();
                    if (url.isEmpty()) return;
                    if (!url.startsWith("http://") && !url.startsWith("https://")) url = "https://" + url;
                    if (name.isEmpty()) name = url;
                    try {
                        JSONArray arr = new JSONArray(SBrowserXPrefs.getStartPageShortcutsJson(this));
                        JSONObject item = new JSONObject();
                        item.put("title", name);
                        item.put("url", url);
                        arr.put(item);
                        SBrowserXPrefs.setStartPageShortcutsJson(this, arr.toString());
                        refreshState();
                    } catch (Throwable ignored) {}
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmClearShortcuts(boolean night) {
        int theme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.SP_SC_CLEAR))
                .setMessage(SBrowserXStrings.get(SBrowserXStrings.SP_SC_CLEAR_CONFIRM))
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    SBrowserXPrefs.setStartPageShortcutsJson(this, "[]");
                    refreshState();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_WALLPAPER && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            new Thread(() -> {
                try {
                    File dst = SBrowserXStartPageServer.getLocalWallpaperFile(this);
                    try (InputStream is = getContentResolver().openInputStream(uri)) {
                        if (is == null) throw new IllegalStateException("Cannot read image");
                        SBrowserXStartPageServer.saveOptimizedWallpaper(this, is, dst);
                    }
                    SBrowserXPrefs.setStartPageWallpaperMode(this, SBrowserXStartPageServer.WALLPAPER_LOCAL);
                    SBrowserXStartPageServer.invalidateWallpaperCache();
                    SBrowserXPrefs.bumpStartPageWallpaperVersion(this);
                    runOnUiThread(() -> {
                        refreshState();
                        Toast.makeText(this, SBrowserXStrings.get(SBrowserXStrings.SP_WP_UPDATED), Toast.LENGTH_SHORT).show();
                    });
                } catch (Throwable t) {
                    runOnUiThread(() -> Toast.makeText(this, SBrowserXStrings.get(SBrowserXStrings.SP_WP_ERROR), Toast.LENGTH_SHORT).show());
                }
            }, "SBrowserX-WpCopy").start();
        }
    }

    private void addGlassOpacitySlider(LinearLayout parent, int textPrimary) {
        boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(20), dp(14), dp(20), dp(16));

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get("sp_glass_opacity"));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(textPrimary);
        hdr.addView(tvTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        int cur = SBrowserXPrefs.getStartPageGlassOpacity(this);
        final TextView tvVal = new TextView(this);
        tvVal.setText(cur + "%");
        tvVal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvVal.setTextColor(0xFF3E82F7);
        hdr.addView(tvVal);
        row.addView(hdr);

        SeekBar sb = new SeekBar(this);
        sb.setMax(90);
        sb.setProgress(cur);
        SBrowserXSettingsActivity.styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                tvVal.setText(p + "%");
                if (fromUser) {
                    SBrowserXPrefs.setStartPageGlassOpacity(SBrowserXStartPageSettingsActivity.this, p);
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        row.addView(sb);
        parent.addView(row);
    }

    private void addTileSizeSlider(LinearLayout parent, int textPrimary) {
        boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(20), dp(14), dp(20), dp(16));

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get("sp_tile_size"));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(textPrimary);
        hdr.addView(tvTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        int cur = SBrowserXPrefs.getStartPageTileSize(this);
        final TextView tvVal = new TextView(this);
        tvVal.setText(cur + " dp");
        tvVal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvVal.setTextColor(0xFF3E82F7);
        hdr.addView(tvVal);
        row.addView(hdr);

        SeekBar sb = new SeekBar(this);
        sb.setMax(24);
        sb.setProgress(cur - 48);
        SBrowserXSettingsActivity.styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int val = 48 + p;
                tvVal.setText(val + " dp");
                if (fromUser) {
                    SBrowserXPrefs.setStartPageTileSize(SBrowserXStartPageSettingsActivity.this, val);
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        row.addView(sb);
        parent.addView(row);
    }

    private void addTopOffsetSlider(LinearLayout parent, int textPrimary, int textSecondary) {
        boolean ru = SBrowserXStrings.getAppLang().startsWith("ru");
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(20), dp(14), dp(20), dp(16));

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get("sp_top_offset"));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(textPrimary);
        hdr.addView(tvTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        int cur = SBrowserXPrefs.getStartPageTopOffset(this);
        final TextView tvVal = new TextView(this);
        tvVal.setText(cur + " dp");
        tvVal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvVal.setTextColor(0xFF3E82F7);
        hdr.addView(tvVal);
        row.addView(hdr);

        TextView tvSub = new TextView(this);
        tvSub.setText(SBrowserXStrings.get("sp_top_offset_sum"));
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvSub.setTextColor(textSecondary);
        tvSub.setPadding(0, dp(3), 0, 0);
        row.addView(tvSub);

        SeekBar sb = new SeekBar(this);
        sb.setMax(240);
        sb.setProgress(cur);
        SBrowserXSettingsActivity.styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                tvVal.setText(p + " dp");
                if (fromUser) {
                    SBrowserXPrefs.setStartPageTopOffset(SBrowserXStartPageSettingsActivity.this, p);
                    dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        row.addView(sb);
        parent.addView(row);
    }

    private void addDimSliderRow(LinearLayout parent, int textPrimary, int textSecondary) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(20), dp(14), dp(20), dp(16));

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get(SBrowserXStrings.SP_WP_DIM));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(textPrimary);
        hdr.addView(tvTitle, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        int curDim = SBrowserXPrefs.getStartPageWallpaperDim(this);
        wallpaperDimValue = new TextView(this);
        wallpaperDimValue.setText(curDim + "%");
        wallpaperDimValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        wallpaperDimValue.setTextColor(0xFF3E82F7);
        hdr.addView(wallpaperDimValue);
        row.addView(hdr);

        SeekBar sb = new SeekBar(this);
        sb.setMax(80);
        sb.setProgress(curDim);
        SBrowserXSettingsActivity.styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                wallpaperDimValue.setText(progress + "%");
                if (fromUser) SBrowserXPrefs.setStartPageWallpaperDim(SBrowserXStartPageSettingsActivity.this, progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        row.addView(sb);
        parent.addView(row);
    }

    private TextView sectionHeader(String title, int color) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setTextColor(color);
        tv.setPadding(dp(14), dp(18), dp(14), dp(8));
        return tv;
    }

    private LinearLayout card(int bgColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(26));
        card.setBackground(bg);
        card.setClipToOutline(true);
        return card;
    }

    private View divider(boolean night) {
        View d = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = dp(20);
        lp.rightMargin = dp(20);
        d.setLayoutParams(lp);
        d.setBackgroundColor(night ? 0xFF2B2B30 : 0xFFE5E6EB);
        return d;
    }

    private TextView addRow(LinearLayout parent, String title, String summary, int textPrimary, int textSecondary, View.OnClickListener listener) {
        return addRow(parent, title, summary, textPrimary, textSecondary, null, listener);
    }

    private TextView addRow(LinearLayout parent, String title, String summary, int textPrimary, int textSecondary, View badgeDot, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(20), dp(15), dp(20), dp(15));
        if (listener != null) {
            row.setClickable(true);
            row.setFocusable(true);
            TypedValue out = new TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
            row.setBackgroundResource(out.resourceId);
            row.setOnClickListener(listener);
        }
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(textPrimary);
        titleRow.addView(tvTitle);
        if (badgeDot != null) titleRow.addView(badgeDot);
        row.addView(titleRow);

        TextView tvSum = new TextView(this);
        tvSum.setText(summary);
        tvSum.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvSum.setTextColor(textSecondary);
        tvSum.setPadding(0, dp(3), 0, 0);
        row.addView(tvSum);

        parent.addView(row);
        return tvSum;
    }

    private View createTealDot() {
        View dot = new View(this);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(0xFF00BFA5);
        dot.setBackground(gd);
        int sz = dp(7);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sz, sz);
        lp.setMarginStart(dp(7));
        dot.setLayoutParams(lp);
        return dot;
    }

    private void addSwitchRow(LinearLayout parent, String title, String summary, boolean checked, boolean night,
                              int textPrimary, int textSecondary, CompoundButton.OnCheckedChangeListener listener) {
        addSwitchRow(parent, title, summary, checked, night, textPrimary, textSecondary, null, listener);
    }

    private void addSwitchRow(LinearLayout parent, String title, String summary, boolean checked, boolean night,
                              int textPrimary, int textSecondary, View badgeDot,
                              CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(14), dp(16), dp(14));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(textPrimary);
        titleRow.addView(tvTitle);
        if (badgeDot != null) titleRow.addView(badgeDot);
        textCol.addView(titleRow);

        TextView tvSum = new TextView(this);
        tvSum.setText(summary);
        tvSum.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvSum.setTextColor(textSecondary);
        tvSum.setPadding(0, dp(3), dp(12), 0);
        textCol.addView(tvSum);
        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        CompoundButton sw = SBrowserXSettingsActivity.createOneUiSwitch(this, night);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener(listener);
        row.addView(sw);

        row.setOnClickListener(v -> sw.toggle());
        parent.addView(row);
    }

    private void showTileFillStyleDialog(final boolean night, int textPrimary, int textSecondary, final TextView[] sumRef) {
        final int cur = dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.getTileFillStyle(this);
        final int accent = dev.vortexnode.sbrowserx.extension.SBrowserXHooks.getUiAccentColor(this);
        final android.app.Dialog dlg = new android.app.Dialog(this);
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int padH = dp(22);
        card.setPadding(padH, dp(22), padH, dp(16));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(night ? 0xFF1E222B : 0xFFFCFCFE);
        cardBg.setCornerRadius(dp(26));
        cardBg.setStroke(Math.max(1, dp(1)), night ? 0x26FFFFFF : 0x18000000);
        card.setBackground(cardBg);

        TextView titleTv = new TextView(this);
        titleTv.setText(SBrowserXStrings.tileFillStyleTitle());
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleTv.setTextColor(textPrimary);
        titleTv.setPadding(dp(2), 0, dp(2), dp(12));
        card.addView(titleTv);

        for (int i = 0; i < 2; i++) {
            final int styleIdx = i;
            final boolean selected = (cur == styleIdx);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(54));
            row.setPadding(dp(6), dp(8), dp(6), dp(8));

            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setCornerRadius(dp(16));
            rowBg.setColor(selected
                    ? Color.argb(night ? 38 : 26, Color.red(accent), Color.green(accent), Color.blue(accent))
                    : Color.TRANSPARENT);
            row.setBackground(rowBg);

            // Authentic One UI radio ring
            View radio = new View(this);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(22), dp(22));
            rLp.setMarginEnd(dp(14));
            GradientDrawable ring = new GradientDrawable();
            ring.setShape(GradientDrawable.OVAL);
            if (selected) {
                ring.setColor(Color.TRANSPARENT);
                ring.setStroke(dp(6), accent);
            } else {
                ring.setColor(Color.TRANSPARENT);
                ring.setStroke(Math.max(dp(2), 2), night ? 0x66FFFFFF : 0x55000000);
            }
            radio.setBackground(ring);
            row.addView(radio, rLp);

            TextView labelTv = new TextView(this);
            labelTv.setText(SBrowserXStrings.tileFillStyleLabel(styleIdx));
            labelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            labelTv.setTypeface(Typeface.create(selected ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
            labelTv.setTextColor(selected ? accent : textPrimary);
            row.addView(labelTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            row.setOnClickListener(v -> {
                dlg.dismiss();
                dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.setTileFillStyle(this, styleIdx);
                if (sumRef != null && sumRef.length > 0 && sumRef[0] != null) {
                    sumRef[0].setText(SBrowserXStrings.tileFillStyleLabel(styleIdx));
                }
                dev.vortexnode.sbrowserx.extension.SBrowserXNativeStartPageView.refreshAllAttachedViews();
            });
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) rowLp.topMargin = dp(4);
            card.addView(row, rowLp);
        }

        // One UI full-width rounded Cancel button
        TextView cancelBtn = new TextView(this);
        cancelBtn.setText(android.R.string.cancel);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        cancelBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        cancelBtn.setTextColor(textSecondary);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setMinimumHeight(dp(44));
        cancelBtn.setOnClickListener(v -> dlg.dismiss());
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cLp.topMargin = dp(10);
        card.addView(cancelBtn, cLp);

        dlg.setContentView(card);
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            dlg.getWindow().setGravity(Gravity.BOTTOM);
            android.view.WindowManager.LayoutParams lp = dlg.getWindow().getAttributes();
            lp.width = Math.min(getResources().getDisplayMetrics().widthPixels - dp(24), dp(420));
            lp.y = dp(18);
            dlg.getWindow().setAttributes(lp);
            dlg.getWindow().setDimAmount(night ? 0.55f : 0.35f);
        }
        dlg.show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private String tileFillStyleTitle() {
        String l = SBrowserXStrings.getAppLang();
        if (l == null) l = "en";
        switch (l.toLowerCase(java.util.Locale.ROOT)) {
            case "ru": return "Стиль подложки ярлыков";
            case "uk": return "Стиль підкладки ярликів";
            case "de": return "Kachelhintergrund-Stil";
            case "fr": return "Style de fond des raccourcis";
            case "es": return "Estilo de fondo de accesos directos";
            case "it": return "Stile sfondo scorciatoie";
            case "pt": return "Estilo do fundo dos atalhos";
            case "pl": return "Styl tła skrótów";
            case "tr": return "Kısayol arka plan stili";
            case "nl": return "Achtergrondstijl van snelkoppelingen";
            case "ar": return "نمط خلفية الاختصارات";
            case "hi": return "शॉर्टकट पृष्ठभूमि शैली";
            case "ja": return "ショートカットの背景スタイル";
            case "ko": return "바로가기 배경 스타일";
            case "zh": return "快捷方式背景样式";
            case "vi": return "Kiểu nền lối tắt";
            case "sw": return "Mtindo wa mandharinyuma ya mikato";
            case "id": return "Gaya latar belakang pintasan";
            case "fa": return "سبک پس‌زمینه میان‌برها";
            default: return "Shortcut tile style";
        }
    }

    private String tileFillStyleLabel(int style) {
        String l = SBrowserXStrings.getAppLang();
        if (l == null) l = "en";
        String lc = l.toLowerCase(java.util.Locale.ROOT);
        if (style == 0) {
            switch (lc) {
                case "ru": return "Классический (как до 1.6.3)";
                case "uk": return "Класичний (як до 1.6.3)";
                case "de": return "Klassisch (wie vor 1.6.3)";
                case "fr": return "Classique (avant 1.6.3)";
                case "es": return "Clásico (antes de 1.6.3)";
                case "it": return "Classico (prima di 1.6.3)";
                case "pt": return "Clássico (antes da 1.6.3)";
                case "pl": return "Klasyczny (przed 1.6.3)";
                case "tr": return "Klasik (1.6.3 öncesi)";
                case "nl": return "Klassiek (voor 1.6.3)";
                case "ar": return "كلاسيكي (قبل 1.6.3)";
                case "hi": return "क्लासिक (1.6.3 से पहले)";
                case "ja": return "クラシック (1.6.3 以前)";
                case "ko": return "클래식 (1.6.3 이전)";
                case "zh": return "经典（1.6.3 之前）";
                case "vi": return "Cổ điển (trước 1.6.3)";
                case "sw": return "Ya zamani (kabla ya 1.6.3)";
                case "id": return "Klasik (sebelum 1.6.3)";
                case "fa": return "کلاسیک (قبل از 1.6.3)";
                default: return "Classic (pre-1.6.3)";
            }
        }
        switch (lc) {
            case "ru": return "Адаптивный (гибрид)";
            case "uk": return "Адаптивний (гібрид)";
            case "de": return "Adaptiv (Hybrid)";
            case "fr": return "Adaptatif (hybride)";
            case "es": return "Adaptativo (híbrido)";
            case "it": return "Adattivo (ibrido)";
            case "pt": return "Adaptativo (híbrido)";
            case "pl": return "Adaptacyjny (hybryda)";
            case "tr": return "Uyarlanabilir (hibrit)";
            case "nl": return "Adaptief (hybride)";
            case "ar": return "تكيّفي (هجين)";
            case "hi": return "अनुकूली (हाइब्रिड)";
            case "ja": return "アダプティブ (ハイブリッド)";
            case "ko": return "적응형 (하이브리드)";
            case "zh": return "自适应（混合）";
            case "vi": return "Thích ứng (kết hợp)";
            case "sw": return "Inayobadilika (mseto)";
            case "id": return "Adaptif (hibrida)";
            case "fa": return "تطبیقی (ترکیبی)";
            default: return "Adaptive (hybrid)";
        }
    }
}
