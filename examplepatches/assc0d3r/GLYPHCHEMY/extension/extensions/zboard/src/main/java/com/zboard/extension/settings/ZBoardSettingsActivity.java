package com.zboard.extension.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.zboard.extension.drawable.CouiGlassKeyDrawable;
import com.zboard.extension.drawable.CouiVectorIcons;
import com.zboard.extension.motion.OplusHaptics;
import com.zboard.extension.drawable.ZBoardCalcCapsuleDrawable;
import com.zboard.extension.gms.ZBoardGmsBridge;
import com.zboard.extension.pack.ZBoardFontInspector;
import com.zboard.extension.pack.ZBoardPackDownloader;
import com.zboard.extension.theme.ZBoardPalette;
import com.zboard.extension.theme.ZBoardPrefs;
import com.zboard.extension.theme.CouiTypefaceLoader;
import com.zboard.extension.theme.HctColorUtil;
import com.zboard.extension.fix.ZBoardFixes;
import com.zboard.extension.runtime.ZBoardKeyboardRuntime;
import com.zboard.extension.wallpaper.ZBoardWallpaperManager;

/**
 * Live customization screen for Z-Board Gboard settings, styled with Z-Board grouped cards,
 * floating glass header controls, Monet-tinted switches/sliders, and an inline keyboard test field.
 */
public final class ZBoardSettingsActivity extends Activity {
    private static final int[] CUSTOM_SWATCHES = {
            0xFFFF2E93, // Rose Pink
            0xFF0080FF, // Z-Board Blue
            0xFF8B5CF6, // Electric Violet
            0xFF00C27A, // Emerald
            0xFFFF9800, // Warm Amber
            0xFFFF453A  // Crimson Coral
    };

    private static final int REQ_IMPORT_WALLPAPER = 4103;
    private static final int REQ_EXPORT_SETTINGS = 4104;
    private static final int REQ_IMPORT_SETTINGS = 4105;
    private static final String APP_VERSION = "3.2.4";
    private static final String LAUNCHER_ALIAS_CLASS = "com.google.android.libraries.inputmethod.launcher.LauncherActivity";
    private static final String GITHUB_LATEST_API = "https://api.github.com/repos/ZarakiTweaks/zboard-gboard-patches/releases/latest";
    private static final String GITHUB_RELEASES_URL = "https://github.com/ZarakiTweaks/zboard-gboard-patches/releases";
    private ImageView wallpaperPreviewImg;

    private float density;
    private boolean uiDark;
    private int accentColor;
    private Typeface fontRegular;
    private Typeface fontMedium;
    private Typeface fontSemiBold;

    private LinearLayout rootLayout;
    private LinearLayout contentColumn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure LauncherActivity is always enabled so Settings never locks out or redirects to App Info.
        ensureLauncherActivityEnabled();
        ZBoardFixes.setActiveSettingsActivity(this);
        density = getResources().getDisplayMetrics().density;
        fontRegular = CouiTypefaceLoader.getKeyTypeface();
        fontMedium = CouiTypefaceLoader.getUiMedium();
        fontSemiBold = CouiTypefaceLoader.getUiSemiBold();
        buildUi();
        maybePromptGmsSignIn();
    }

    private void maybePromptGmsSignIn() {
        try {
            ZBoardGmsBridge.Status status = ZBoardGmsBridge.getStatus(this);
            if (status == ZBoardGmsBridge.Status.PATCH_DISABLED
                    || status == ZBoardGmsBridge.Status.CONNECTED
                    || status == ZBoardGmsBridge.Status.INSTALLED_UNVERIFIED) {
                return;
            }
            String gmsPkg = ZBoardGmsBridge.getGmsCorePackage(this);
            if (status == ZBoardGmsBridge.Status.GMS_NOT_INSTALLED) {
                new AlertDialog.Builder(this)
                        .setTitle("microG RE / GmsCore not found")
                        .setMessage("Z-Board MicroG RE Support is enabled for " + gmsPkg
                                + ", but that package is not installed. Install Morphe GmsCore or microG RE to use Google account & Gemini features.")
                        .setPositiveButton("OK", null)
                        .show();
            } else if (status == ZBoardGmsBridge.Status.NEEDS_SIGN_IN) {
                new AlertDialog.Builder(this)
                        .setTitle("Sign in to enable Google features")
                        .setMessage("No Google account was detected via " + gmsPkg
                                + ". Sign in inside microG RE / Morphe GmsCore to activate Google & Gemini features.")
                        .setPositiveButton("Sign in", (d, w) -> {
                            try {
                                startActivity(ZBoardGmsBridge.buildOpenGmsIntent(this));
                            } catch (Throwable ignored) {
                                Toast.makeText(this, "Could not open " + gmsPkg, Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Later", null)
                        .show();
            }
        } catch (Throwable ignored) {
        }
    }

    private void buildUi() {
        ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(this);
        ZBoardPalette palette = ZBoardPalette.resolve(this, cfg);
        uiDark = palette.dark;
        accentColor = palette.enterAccent;

        int pageBg = uiDark ? 0xFF000000 : 0xFFF0F1F2;
        int primaryText = uiDark ? 0xE6FFFFFF : 0xE6000000;

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(pageBg);
        rootLayout.setFitsSystemWindows(false);

        // Status bar spacer + Z-Board top bar (floating circular back glass button + title + Reset pill)
        LinearLayout topBarWrap = new LinearLayout(this);
        topBarWrap.setOrientation(LinearLayout.VERTICAL);
        topBarWrap.setPadding(dp(16), getStatusBarHeight() + dp(10), dp(16), dp(8));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        // Floating circular glass back button
        FrameLayout backBtn = new FrameLayout(this);
        CouiGlassKeyDrawable backGlass = new CouiGlassKeyDrawable(
                null, CouiGlassKeyDrawable.ROLE_CIRCLE_PILL, density, null, null, false);
        backGlass.updateStyle(
                uiDark ? 0xFF202022 : 0xF0FFFFFF,
                uiDark ? 0xFF2D2D31 : 0xFFE6E8EC,
                999f,
                uiDark ? 0.115f : 0.62f,
                uiDark ? 0.055f : 0.11f,
                uiDark,
                uiDark ? 0x30000000 : 0x16000000,
                false,
                cfg.version);
        backBtn.setBackground(backGlass);
        ImageView backIcon = new ImageView(this);
        backIcon.setImageDrawable(CouiVectorIcons.create(CouiVectorIcons.ICON_BACK_ARROW, density, primaryText, 25.5f));
        backIcon.setScaleType(ImageView.ScaleType.CENTER);
        backBtn.addView(backIcon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backBtn.setOnClickListener(v -> finish());
        topBar.addView(backBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));

        TextView title = new TextView(this);
        title.setText("Z-Board Tweaks");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        title.setTextColor(primaryText);
        title.setTypeface(fontMedium);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.setMarginStart(dp(14));
        topBar.addView(title, titleLp);

        TextView resetBtn = new TextView(this);
        resetBtn.setText("Reset");
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        resetBtn.setTypeface(fontMedium);
        resetBtn.setTextColor(primaryText);
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setMinWidth(dp(82));
        resetBtn.setPadding(dp(20), 0, dp(20), 0);
        // Full-capsule glass pill matching the 42dp back button height
        CouiGlassKeyDrawable resetGlass = new CouiGlassKeyDrawable(
                null, CouiGlassKeyDrawable.ROLE_CHIP, density, null, null, false);
        resetGlass.updateStyle(
                uiDark ? 0xFF202022 : 0xF0FFFFFF,
                uiDark ? 0xFF2D2D31 : 0xFFE6E8EC,
                dp(21),
                uiDark ? 0.115f : 0.58f,
                uiDark ? 0.055f : 0.10f,
                uiDark,
                uiDark ? 0x26000000 : 0x12000000,
                false,
                cfg.version);
        resetBtn.setBackground(resetGlass);
        resetBtn.setOnClickListener(v -> {
            ZBoardPrefs.resetDefaults(this);
            ZBoardKeyboardRuntime.forceRefreshActiveSession();
            Toast.makeText(this, "Z-Board Tweaks reset to defaults", Toast.LENGTH_SHORT).show();
            rebuildUi();
        });
        topBar.addView(resetBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)));
        topBarWrap.addView(topBar);
        rootLayout.addView(topBarWrap);

        // Scrollable Settings list
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);

        contentColumn = new LinearLayout(this);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        contentColumn.setPadding(dp(16), dp(6), dp(16), dp(42));
        scroll.addView(contentColumn, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        rootLayout.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        populateSections(cfg);

        setContentView(rootLayout);
        configureSystemBars(pageBg, !uiDark);
    }

    public void rebuildUi() {
        buildUi();
    }

    private void populateSections(ZBoardPrefs.Config cfg) {
        contentColumn.removeAllViews();

        // Inline text field for testing live keyboard changes
        EditText testInput = new EditText(this);
        testInput.setHint("Type any message or math expression");
        testInput.setHintTextColor(uiDark ? 0x66FFFFFF : 0x66000000);
        testInput.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        testInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        testInput.setTypeface(fontRegular);
        testInput.setSingleLine(true);
        testInput.setInputType(InputType.TYPE_CLASS_TEXT);
        testInput.setPadding(dp(20), dp(13), dp(20), dp(13));
        testInput.setBackground(makeSquircle(uiDark ? 0xFF1A1A1A : 0xFFFFFFFF, dp(26)));
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inputLp.bottomMargin = dp(8);
        contentColumn.addView(testInput, inputLp);

        // 1. Appearance & Mode
        addSectionHeader("Appearance");
        LinearLayout appCard = addGroupCard();
        addSwitchRow(appCard, "Enable Z-Board Tweaks",
                "Frosted glass blur, luminous contour glow & 120fps motion",
                cfg.enabled, v -> saveBool(ZBoardPrefs.KEY_ENABLED, v, true));
        addDivider(appCard);
        addSegmentRow(appCard, "Visual effects tier",
                new String[]{"Full Luminous", "Balanced", "Solid"},
                cfg.visualTier, idx -> saveInt(ZBoardPrefs.KEY_VISUAL_TIER, idx, true));
        addDivider(appCard);
        addSegmentRow(appCard, "Theme mode",
                new String[]{"Auto", "Dark Glass", "Light Glass"},
                cfg.themeMode, idx -> saveInt(ZBoardPrefs.KEY_THEME_MODE, idx, true));

        // 1b. Custom Wallpaper
        addSectionHeader("Custom wallpaper");
        LinearLayout wpCard = addGroupCard();
        FrameLayout wpPreviewWrap = new FrameLayout(this);
        wpPreviewWrap.setBackground(makeSquircle(uiDark ? 0xFF24242A : 0xFFE5E7EC, dp(18)));
        wallpaperPreviewImg = new ImageView(this);
        wallpaperPreviewImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        wallpaperPreviewImg.setClipToOutline(true);
        wallpaperPreviewImg.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(18));
            }
        });
        wpPreviewWrap.addView(wallpaperPreviewImg, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView wpPlaceholder = new TextView(this);
        wpPlaceholder.setText(cfg.wallpaperPath.isEmpty() ? "No custom wallpaper selected" : "Active Wallpaper");
        wpPlaceholder.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        wpPlaceholder.setTypeface(fontMedium);
        wpPlaceholder.setGravity(Gravity.CENTER);
        wpPlaceholder.setTextColor(uiDark ? 0xBBFFFFFF : 0xBB111111);
        if (!cfg.wallpaperPath.isEmpty()) {
            wpPlaceholder.setBackgroundColor(uiDark ? 0x55000000 : 0x55FFFFFF);
        }
        wpPreviewWrap.addView(wpPlaceholder, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        refreshWallpaperPreview(cfg);
        LinearLayout.LayoutParams wpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(104));
        wpLp.setMargins(dp(16), dp(14), dp(16), dp(8));
        wpCard.addView(wpPreviewWrap, wpLp);
        addInfoActionRow(wpCard, "Choose custom wallpaper",
                "Pick any photo or gradient image from your device", "Pick Image",
                this::launchWallpaperPicker);
        if (!cfg.wallpaperPath.isEmpty()) {
            addDivider(wpCard);
            addInfoActionRow(wpCard, "Remove wallpaper",
                    "Return to pure frosted glass backdrop", "Remove",
                    () -> {
                        ZBoardWallpaperManager.removeWallpaper(this);
                        Toast.makeText(this, "Wallpaper removed", Toast.LENGTH_SHORT).show();
                        rebuildUi();
                    });
        }
        addDivider(wpCard);
        addSliderRow(wpCard, "Wallpaper blur", 0, 25, cfg.wallpaperBlurRadius, "px",
                val -> {
                    saveInt(ZBoardPrefs.KEY_WALLPAPER_BLUR, val, false);
                    refreshWallpaperPreview(ZBoardPrefs.snapshot(this));
                });
        addDivider(wpCard);
        addSliderRow(wpCard, "Wallpaper opacity", 0, 100, cfg.wallpaperOpacity, "%",
                val -> {
                    saveInt(ZBoardPrefs.KEY_WALLPAPER_OPACITY, val, false);
                    refreshWallpaperPreview(ZBoardPrefs.snapshot(this));
                });
        addDivider(wpCard);
        addSliderRow(wpCard, "Readability dim", 0, 80, cfg.wallpaperDim, "%",
                val -> {
                    saveInt(ZBoardPrefs.KEY_WALLPAPER_DIM, val, false);
                    refreshWallpaperPreview(ZBoardPrefs.snapshot(this));
                });

        // 2c. Inline Calculator (clean settings only — live capsule renders inside keyboard center slot)
        addSectionHeader("Inline Calculator");
        LinearLayout calcCard = addGroupCard();
        addSwitchRow(calcCard, "Inline Calculator",
                "Solve math expressions live in the keyboard's center suggestion slot",
                true, v -> saveBool("inline_calculator_enabled", v, false));
        addDivider(calcCard);
        addSwitchRow(calcCard, "Capsule Contour Glow",
                "Glowing rounded capsule around calculator results",
                cfg.contourEnabled, v -> saveBool(ZBoardPrefs.KEY_CONTOUR_ENABLED, v, false));
        addDivider(calcCard);
        addSwitchRow(calcCard, "Glow Shimmer on Result",
                "Brief light sweep when an answer appears in Full Luminous mode",
                true, v -> saveBool("calc_glow_shimmer", v, false));
        addDivider(calcCard);
        addSwitchRow(calcCard, "Show \"=\" Prefix",
                "Display '=' before the calculated answer",
                true, v -> saveBool("calc_show_equals_prefix", v, false));
        addDivider(calcCard);
        addSwitchRow(calcCard, "Group Thousands (Commas)",
                "Format large answers like 1,250.5 instead of 1250.5",
                false, v -> saveBool("calc_group_thousands", v, false));
        addDivider(calcCard);
        addSwitchRow(calcCard, "Haptic Tick on Tap / Copy",
                "Subtle vibration when inserting or copying a result",
                true, v -> saveBool("calc_haptic_on_tap", v, false));

        // 2d. Z-Board Style & Layout
        addSectionHeader("Style & layout");
        LinearLayout styleCard = addGroupCard();
        addSliderRow(styleCard, "Key font size", 80, 130, cfg.keyFontScalePct, "%",
                val -> saveInt(ZBoardPrefs.KEY_FONT_SCALE_PCT, val, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Z-Board icons",
                "Use Z-Board icons for toolbox, mic, shift/caps, search & return",
                cfg.oppoIconsEnabled, v -> saveBool(ZBoardPrefs.KEY_OPPO_ICONS, v, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Gradient Writing Tools icon",
                "Use colorful gradient pencil & sparkles icon on toolbar & menu",
                cfg.writingToolsGradientEnabled, v -> saveBool(ZBoardPrefs.KEY_WRITING_TOOLS_GRADIENT, v, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Spacebar waveform icon",
                "Display the signature Z-Board 7-bar audio icon on spacebar",
                cfg.spacebarWaveformEnabled, v -> saveBool(ZBoardPrefs.KEY_SPACEBAR_WAVEFORM, v, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Hide top-row number hints",
                "Remove small 1–0 corner digits on QWERTY (long-press still works)",
                cfg.hideSubLabels, v -> saveBool(ZBoardPrefs.KEY_HIDE_SUB_LABELS, v, false));
        addDivider(styleCard);
        addSwitchRow(styleCard, "Right-align pinned toolbar tools",
                "Keep toolbox left and pack Translate, Clipboard & tools beside mic",
                cfg.rightAlignToolbar, v -> saveBool(ZBoardPrefs.KEY_RIGHT_ALIGN_TOOLBAR, v, false));
        addDivider(styleCard);
        addSliderRow(styleCard, "Side padding (width)", 0, 24, cfg.sidePaddingDp, "dp",
                val -> saveInt(ZBoardPrefs.KEY_SIDE_PADDING_DP, val, false));

        // 3. Frosted Glass & Blur
        addSectionHeader("Frosted glass & blur");
        LinearLayout glassCard = addGroupCard();
        addSliderRow(glassCard, "Backdrop blur radius", 0, 96, cfg.blurRadiusPx, "px",
                val -> saveInt(ZBoardPrefs.KEY_BLUR_RADIUS, val, false));
        addDivider(glassCard);
        int panelOpDisplay = cfg.panelOpacity < 0 ? (uiDark ? 66 : 78) : cfg.panelOpacity;
        addSliderRow(glassCard, "Panel opacity", 15, 95, panelOpDisplay, "%",
                val -> saveInt(ZBoardPrefs.KEY_PANEL_OPACITY, val, false));
        addDivider(glassCard);
        int keyOpDisplay = cfg.keyOpacity < 0 ? (uiDark ? 14 : 89) : cfg.keyOpacity;
        addSliderRow(glassCard, "Keycap glass opacity", 8, 95, keyOpDisplay, "%",
                val -> saveInt(ZBoardPrefs.KEY_KEY_OPACITY, val, false));
        addDivider(glassCard);
        addSliderRow(glassCard, "Key corner radius", 6, 16, cfg.keyCornerDp, "dp",
                val -> saveInt(ZBoardPrefs.KEY_KEY_CORNER_DP, val, false));
        addDivider(glassCard);
        addSliderRow(glassCard, "Panel top corner radius", 0, 34, cfg.panelCornerDp, "dp",
                val -> saveInt(ZBoardPrefs.KEY_PANEL_CORNER_DP, val, false));
        addDivider(glassCard);
        addSwitchRow(glassCard, "Seamless navigation bar",
                "Extend frosted glass smoothly under the gesture pill",
                cfg.seamlessNavBar, v -> saveBool(ZBoardPrefs.KEY_SEAMLESS_NAV, v, false));

        // 4. Luminous Contour Glow
        addSectionHeader("Luminous contour glow");
        LinearLayout contourCard = addGroupCard();
        addSwitchRow(contourCard, "Contour glow",
                "Z-Board specular bevel arcs & soft inner glass bloom",
                cfg.contourEnabled, v -> saveBool(ZBoardPrefs.KEY_CONTOUR_ENABLED, v, false));
        addDivider(contourCard);
        addSliderRow(contourCard, "Contour intensity", 0, 100, cfg.contourIntensity, "%",
                val -> saveInt(ZBoardPrefs.KEY_CONTOUR_INTENSITY, val, false));
        addDivider(contourCard);
        addSwitchRow(contourCard, "Panel top contour rim",
                "Trace the curved top keyboard boundary with specular light",
                cfg.panelTopGlowEnabled, v -> saveBool(ZBoardPrefs.KEY_PANEL_TOP_GLOW, v, false));
        addDivider(contourCard);
        addSwitchRow(contourCard, "Keycap & toolbar rims",
                "Apply Z-Board contour lighting to keys and circular buttons",
                cfg.keyContourEnabled, v -> saveBool(ZBoardPrefs.KEY_KEY_CONTOUR, v, false));

        // 5. Enter / Search Button
        addSectionHeader("Enter & search button");
        LinearLayout enterCard = addGroupCard();
        boolean colorfulEnter = cfg.enterAccentMode != ZBoardPrefs.ACCENT_MATCH_KEYS;
        addSwitchRow(enterCard, "Colorful Enter / Search button",
                "Use accent color on Enter/Search; turn off for normal key glass",
                colorfulEnter, v -> saveInt(ZBoardPrefs.KEY_ENTER_ACCENT_MODE,
                        v ? ZBoardPrefs.ACCENT_MONET : ZBoardPrefs.ACCENT_MATCH_KEYS, true));
        addDivider(enterCard);
        addSegmentRow(enterCard, "Accent source",
                new String[]{"Monet", "Normal", "Blue", "Rose", "Custom"},
                mapAccentToSegment(cfg.enterAccentMode),
                idx -> {
                    int mode = mapSegmentToAccent(idx);
                    saveInt(ZBoardPrefs.KEY_ENTER_ACCENT_MODE, mode, true);
                });
        addDivider(enterCard);
        addSwatchRow(enterCard, cfg.enterCustomColor);
        addDivider(enterCard);
        addSwitchRow(enterCard, "Z-Board vibrancy boost",
                "Enhance wallpaper Monet chroma via HCT tone curve",
                cfg.enterMonetBoost, v -> saveBool(ZBoardPrefs.KEY_ENTER_MONET_BOOST, v, true));

        // 6. Motion, Popups & Haptics
        addSectionHeader("Motion, popups & haptics");
        LinearLayout motionCard = addGroupCard();
        addSegmentRow(motionCard, "Key press popups",
                new String[]{"Minimal Monochrome", "Stock Z-Board"},
                cfg.popupMode == ZBoardPrefs.POPUP_STOCK ? 1 : 0,
                idx -> saveInt(ZBoardPrefs.KEY_POPUP_MODE,
                        idx == 1 ? ZBoardPrefs.POPUP_STOCK : ZBoardPrefs.POPUP_GLASS, false));
        addDivider(motionCard);
        addSwitchRow(motionCard, "Neighbor key proximity glow",
                "Adjacent keys illuminate toward your pressed key",
                cfg.neighborGlowEnabled, v -> saveBool(ZBoardPrefs.KEY_NEIGHBOR_GLOW, v, false));
        addDivider(motionCard);
        addSliderRow(motionCard, "Adjacent key glow intensity", 10, 200, cfg.neighborGlowIntensity, "%",
                val -> saveInt(ZBoardPrefs.KEY_NEIGHBOR_GLOW_INTENSITY, val, false));
        addDivider(motionCard);
        addSwitchRow(motionCard, "120fps spring key press",
                "Area-weighted squeeze and elastic rebound on tap",
                cfg.springPressEnabled, v -> saveBool(ZBoardPrefs.KEY_SPRING_PRESS, v, false));
        addDivider(motionCard);
        addSegmentRow(motionCard, "Spring feel",
                new String[]{"Subtle", "Normal", "Bouncy"},
                cfg.springStrength, idx -> saveInt(ZBoardPrefs.KEY_SPRING_STRENGTH, idx, false));
        addDivider(motionCard);
        addSwitchRow(motionCard, "Fingertip spotlight glow",
                "AGSL radial light bloom under your finger on keypress",
                cfg.spotlightEnabled, v -> saveBool(ZBoardPrefs.KEY_SPOTLIGHT, v, false));
        addDivider(motionCard);
        boolean oplusSupported = OplusHaptics.isSupported(this);
        addSwitchRow(motionCard, "OPPO O-Haptics (Waveform 490)",
                oplusSupported
                        ? "Crisp Z-Board linear-motor keycap tick"
                        : "OPlus linearmotor not detected on this device",
                cfg.oplusHapticsEnabled, v -> saveBool(ZBoardPrefs.KEY_OPLUS_HAPTICS, v, false));
        addDivider(motionCard);
        addSwitchRow(motionCard, "Respect battery saver & reduce motion",
                "Automatically switch to low-power rendering when enabled",
                cfg.respectPowerMode, v -> saveBool(ZBoardPrefs.KEY_RESPECT_POWER_MODE, v, false));

        // 6b. Z Rambler (Native Spacebar Voice Trigger, Waveform & Dictation Stats)
        addSectionHeader("Z Rambler");
        LinearLayout ramblerCard = addGroupCard();
        addSwitchRow(ramblerCard, "Enable Z Rambler",
                "Long-press spacebar to start voice dictation directly",
                cfg.zRamblerEnabled, v -> {
                    saveBool(ZBoardPrefs.KEY_Z_RAMBLER_ENABLED, v, false);
                    saveBool(ZBoardPrefs.KEY_SPACEBAR_WAVEFORM, v, false);
                });
        addDivider(ramblerCard);
        addSwitchRow(ramblerCard, "Spacebar waveform icon",
                "Show Z-Board 7-bar audio waveform on the spacebar",
                cfg.spacebarWaveformEnabled, v -> saveBool(ZBoardPrefs.KEY_SPACEBAR_WAVEFORM, v, false));
        addDivider(ramblerCard);
        addSwitchRow(ramblerCard, "Compact Rambler toolbar",
                "Keep dictation mic and pinned controls tightly grouped",
                cfg.zRamblerCompactBar, v -> {
                    saveBool(ZBoardPrefs.KEY_Z_RAMBLER_COMPACT_BAR, v, false);
                    saveBool(ZBoardPrefs.KEY_RIGHT_ALIGN_TOOLBAR, v, false);
                });
        addDivider(ramblerCard);
        addInfoActionRow(ramblerCard, "Dictation stats",
                com.zboard.extension.rambler.ZBoardRamblerRuntime.getStatsSummary(this),
                "Reset",
                () -> {
                    com.zboard.extension.rambler.ZBoardRamblerRuntime.resetStats(this);
                    Toast.makeText(this, "Z Rambler stats cleared", Toast.LENGTH_SHORT).show();
                    rebuildUi();
                });
        addDivider(ramblerCard);
        addInfoActionRow(ramblerCard, "Test voice dictation",
                "Trigger Z Rambler voice input immediately",
                "Test",
                () -> {
                    com.zboard.extension.rambler.ZBoardRamblerRuntime.triggerDictation(this, rootLayout);
                    rebuildUi();
                });
        addDivider(ramblerCard);
        addInfoActionRow(ramblerCard, "Voice & keyboard settings",
                "Configure speech languages & offline dictation packs",
                "Open",
                this::openVoiceSettings);

        // 6c. AI Writer (PixelBoard 1.4.3 Writing Tools & Proofread)
        addSectionHeader("AI Writer (Writing Tools)");
        LinearLayout aiCard = addGroupCard();
        boolean nanoReady = com.zboard.extension.ai.ZBoardAiWritingToolsRuntime.isOnDeviceNanoSupported();
        addSwitchRow(aiCard, "Enable AI Writer",
                "Proofread, rewrite, and adjust tone right from the keyboard toolbar",
                cfg.aiWriterEnabled, v -> {
                    saveBool(ZBoardPrefs.KEY_AI_WRITER_ENABLED, v, false);
                    Toast.makeText(this, "Restart keyboard if toolbar button doesn't update immediately", Toast.LENGTH_SHORT).show();
                });
        addDivider(aiCard);
        addSwitchRow(aiCard, "All keyboards & languages",
                "Allow AI Writing Tools and Proofread across every language layout",
                cfg.aiWriterAllKeyboards, v -> saveBool(ZBoardPrefs.KEY_AI_WRITER_ALL_KEYBOARDS, v, false));
        addDivider(aiCard);
        addSegmentRow(aiCard,
                nanoReady ? "AI processing backend" : "AI processing backend (Server recommended)",
                new String[]{"Server", "AICore", "Astrea"},
                cfg.aiWriterBackend, idx -> {
                    saveInt(ZBoardPrefs.KEY_AI_WRITER_BACKEND, idx, false);
                    if (idx != 0 && !nanoReady) {
                        Toast.makeText(this, "Non-Pixel device detected: falling back to Server backend automatically", Toast.LENGTH_SHORT).show();
                    }
                });
        addDivider(aiCard);
        addInfoActionRow(aiCard, "Official Writing Tools settings",
                "Open keyboard settings to manage proofreading & toolbar shortcuts",
                "Open",
                () -> {
                    try {
                        Intent intent = new Intent();
                        intent.setClassName(getPackageName(),
                                "com.google.android.apps.inputmethod.latin.preference.SettingsActivity");
                        startActivity(intent);
                    } catch (Throwable ignored) {
                        Toast.makeText(this, "Could not open keyboard settings", Toast.LENGTH_SHORT).show();
                    }
                });

        // 7. Backup & Restore (Import / Export Settings)
        addSectionHeader("Backup & restore");
        LinearLayout backupCard = addGroupCard();
        addInfoActionRow(backupCard, "Export settings",
                "Save all Z-Board Tweaks to a JSON backup file", "Export",
                this::launchExportSettings);
        addDivider(backupCard);
        addInfoActionRow(backupCard, "Import settings",
                "Restore Z-Board Tweaks from a JSON backup file", "Import",
                this::launchImportSettings);

        // 8. App Updates
        addSectionHeader("App updates");
        LinearLayout updatesCard = addGroupCard();
        addInfoActionRow(updatesCard, "Z-Board v" + APP_VERSION,
                "Check GitHub for the latest release", "Check",
                this::checkForAppUpdates);
    }

    private int mapAccentToSegment(int mode) {
        switch (mode) {
            case ZBoardPrefs.ACCENT_MATCH_KEYS: return 1;
            case ZBoardPrefs.ACCENT_COUI_BLUE: return 2;
            case ZBoardPrefs.ACCENT_ROSE_PINK: return 3;
            case ZBoardPrefs.ACCENT_EMERALD:
            case ZBoardPrefs.ACCENT_AMBER:
            case ZBoardPrefs.ACCENT_CUSTOM: return 4;
            case ZBoardPrefs.ACCENT_MONET:
            default: return 0;
        }
    }

    private int mapSegmentToAccent(int seg) {
        switch (seg) {
            case 1: return ZBoardPrefs.ACCENT_MATCH_KEYS;
            case 2: return ZBoardPrefs.ACCENT_COUI_BLUE;
            case 3: return ZBoardPrefs.ACCENT_ROSE_PINK;
            case 4: return ZBoardPrefs.ACCENT_CUSTOM;
            case 0:
            default: return ZBoardPrefs.ACCENT_MONET;
        }
    }

    private void addSectionHeader(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(fontMedium);
        tv.setTextColor(uiDark ? 0x8AFFFFFF : 0x8A000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(18);
        lp.bottomMargin = dp(8);
        lp.setMarginStart(dp(16));
        contentColumn.addView(tv, lp);
    }

    private LinearLayout addGroupCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        // Borderless rounded group card
        card.setBackground(makeSquircle(uiDark ? 0xFF1A1A1A : 0xFFFFFFFF, dp(26)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        contentColumn.addView(card, lp);
        return card;
    }

    private void addDivider(LinearLayout card) {
        View div = new View(this);
        div.setBackgroundColor(uiDark ? 0x1AFFFFFF : 0x12000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.6f)));
        lp.setMarginStart(dp(20));
        lp.setMarginEnd(dp(20));
        card.addView(div, lp);
    }

    private void addSwitchRow(LinearLayout card, String title, String subtitle, boolean checked, BoolCallback onChange) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(16), dp(20), dp(16));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        t.setTypeface(fontRegular);
        t.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        texts.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView s = new TextView(this);
            s.setText(subtitle);
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            s.setTypeface(fontRegular);
            s.setTextColor(uiDark ? 0x80FFFFFF : 0x80000000);
            s.setPadding(0, dp(3), 0, 0);
            texts.addView(s);
        }

        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.setMarginEnd(dp(16));
        row.addView(texts, textLp);

        CouiSwitchView sw = new CouiSwitchView(this, checked, accentColor, uiDark);
        row.addView(sw, new LinearLayout.LayoutParams(dp(48), dp(28)));

        View.OnClickListener toggle = v -> {
            boolean next = !sw.isChecked();
            sw.setChecked(next, true);
            onChange.onValue(next);
        };
        row.setOnClickListener(toggle);
        sw.setOnClickListener(toggle);

        card.addView(row);
    }

    private void addSegmentRow(
            LinearLayout card,
            String title,
            String[] labels,
            int selectedIndex,
            IntCallback onChange) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(20), dp(15), dp(20), dp(16));

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        t.setTypeface(fontRegular);
        t.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        wrap.addView(t);

        LinearLayout segBar = new LinearLayout(this);
        segBar.setOrientation(LinearLayout.HORIZONTAL);
        segBar.setBackground(makeSquircle(uiDark ? 0xFF28282C : 0xFFECEEF1, dp(26)));
        segBar.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = dp(11);

        final TextView[] buttons = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView btn = new TextView(this);
            btn.setText(labels[i]);
            btn.setGravity(Gravity.CENTER);
            btn.setSingleLine(true);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, labels.length > 4 ? 11.8f : 13f);
            btn.setPadding(dp(labels.length > 4 ? 3 : 6), dp(9), dp(labels.length > 4 ? 3 : 6), dp(9));
            styleSegmentButton(btn, i == selectedIndex);
            btn.setOnClickListener(v -> {
                for (int j = 0; j < buttons.length; j++) {
                    styleSegmentButton(buttons[j], j == idx);
                }
                onChange.onValue(idx);
            });
            buttons[i] = btn;
            segBar.addView(btn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }

        wrap.addView(segBar, barLp);
        card.addView(wrap);
    }

    private void styleSegmentButton(TextView btn, boolean active) {
        if (active) {
            btn.setBackground(makeSquircle(accentColor, dp(22)));
            btn.setTextColor(HctColorUtil.contrastForeground(accentColor));
            btn.setTypeface(fontSemiBold);
        } else {
            btn.setBackground(null);
            btn.setTextColor(uiDark ? 0xA8FFFFFF : 0xA8000000);
            btn.setTypeface(fontRegular);
        }
    }

    private void addSliderRow(
            LinearLayout card,
            String title,
            int min,
            int max,
            int current,
            String unit,
            IntCallback onChange) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(20), dp(15), dp(20), dp(13));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        t.setTypeface(fontRegular);
        t.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        header.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valueLabel = new TextView(this);
        valueLabel.setText(current + unit);
        valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        valueLabel.setTypeface(fontMedium);
        valueLabel.setTextColor(uiDark ? 0x99FFFFFF : 0x99000000);
        header.addView(valueLabel);
        wrap.addView(header);

        SeekBar sb = new SeekBar(this);
        sb.setMax(Math.max(1, max - min));
        sb.setProgress(Math.max(0, Math.min(max - min, current - min)));
        sb.setSplitTrack(false);
        sb.setPadding(dp(11), dp(4), dp(11), dp(4));

        // Rounded 6dp capsule track and 22dp circular thumb
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setShape(GradientDrawable.RECTANGLE);
        trackBg.setCornerRadius(dp(6));
        trackBg.setColor(uiDark ? 0x2EFFFFFF : 0x1F000000);
        trackBg.setSize(-1, dp(6));

        GradientDrawable trackFill = new GradientDrawable();
        trackFill.setShape(GradientDrawable.RECTANGLE);
        trackFill.setCornerRadius(dp(6));
        trackFill.setColor(accentColor);
        trackFill.setSize(-1, dp(6));

        ClipDrawable progressClip = new ClipDrawable(trackFill, Gravity.START, ClipDrawable.HORIZONTAL);
        LayerDrawable layers = new LayerDrawable(new android.graphics.drawable.Drawable[]{trackBg, progressClip});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        layers.setLayerGravity(0, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        layers.setLayerGravity(1, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
        layers.setLayerHeight(0, dp(6));
        layers.setLayerHeight(1, dp(6));
        sb.setProgressDrawable(layers);

        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(0xFFFFFFFF);
        thumb.setStroke(dp(1.5f), uiDark ? 0x26000000 : 0x1A000000);
        thumb.setSize(dp(22), dp(22));
        sb.setThumb(thumb);
        sb.setThumbOffset(dp(11));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = min + progress;
                valueLabel.setText(val + unit);
                if (fromUser) {
                    onChange.onValue(val);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbLp.topMargin = dp(8);
        wrap.addView(sb, sbLp);

        card.addView(wrap);
    }

    private void addSwatchRow(LinearLayout card, int selectedColor) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(20), dp(14), dp(20), dp(16));

        TextView label = new TextView(this);
        label.setText("Custom color swatches");
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        label.setTypeface(fontRegular);
        label.setTextColor(uiDark ? 0xA8FFFFFF : 0xA8000000);
        wrap.addView(label);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(12);

        for (int color : CUSTOM_SWATCHES) {
            View dot = new View(this);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(color);
            if ((color & 0xFFFFFF) == (selectedColor & 0xFFFFFF)) {
                gd.setStroke(dp(2.5f), uiDark ? 0xFFFFFFFF : 0xFF111111);
            }
            dot.setBackground(gd);
            dot.setOnClickListener(v -> {
                SharedPreferences sp = ZBoardPrefs.prefs(this);
                if (sp != null) {
                    sp.edit()
                            .putInt(ZBoardPrefs.KEY_ENTER_CUSTOM_COLOR, color)
                            .putInt(ZBoardPrefs.KEY_ENTER_ACCENT_MODE, ZBoardPrefs.ACCENT_CUSTOM)
                            .commit();
                    ZBoardPrefs.notifyChanged();
                    ZBoardKeyboardRuntime.forceRefreshActiveSession();
                    rebuildUi();
                } else {
                    Toast.makeText(this, "Unlock device to save settings", Toast.LENGTH_SHORT).show();
                }
            });
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(34), dp(34));
            dlp.setMarginEnd(dp(12));
            row.addView(dot, dlp);
        }

        wrap.addView(row, rowLp);
        card.addView(wrap);
    }

    private void saveBool(String key, boolean value, boolean rebuild) {
        SharedPreferences sp = ZBoardPrefs.prefs(this);
        if (sp == null) {
            Toast.makeText(this, "Unlock device to save settings", Toast.LENGTH_SHORT).show();
            return;
        }
        sp.edit().putBoolean(key, value).commit();
        ZBoardPrefs.notifyChanged();
        ZBoardKeyboardRuntime.forceRefreshActiveSession();
        if (rebuild) {
            rebuildUi();
        }
    }

    private void saveInt(String key, int value, boolean rebuild) {
        SharedPreferences sp = ZBoardPrefs.prefs(this);
        if (sp == null) {
            Toast.makeText(this, "Unlock device to save settings", Toast.LENGTH_SHORT).show();
            return;
        }
        sp.edit().putInt(key, value).apply();
        ZBoardPrefs.notifyChanged();
        ZBoardKeyboardRuntime.forceRefreshActiveSession();
        if (rebuild) {
            rebuildUi();
        }
    }

    private GradientDrawable makeSquircle(int fillColor, float radiusPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(radiusPx);
        return gd;
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    private int getStatusBarHeight() {
        int resId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? getResources().getDimensionPixelSize(resId) : dp(34);
    }

    private void configureSystemBars(int bgColor, boolean lightIcons) {
        try {
            Window window = getWindow();
            if (window == null) return;
            window.setStatusBarColor(bgColor);
            window.setNavigationBarColor(bgColor);
            View decor = window.peekDecorView();
            if (decor == null) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController ctrl = decor.getWindowInsetsController();
                if (ctrl != null) {
                    int flags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    ctrl.setSystemBarsAppearance(lightIcons ? flags : 0, flags);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Pill switch control (48x28dp capsule track with animated 22dp circular thumb).
     */
    private static final class CouiSwitchView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final int onTrackColor;
        private final int offTrackColor;

        private boolean checked;
        private float progress;

        CouiSwitchView(Activity ctx, boolean initialChecked, int accentColor, boolean dark) {
            super(ctx);
            this.checked = initialChecked;
            this.progress = initialChecked ? 1f : 0f;
            this.onTrackColor = accentColor;
            this.offTrackColor = dark ? 0x3DFFFFFF : 0x26000000;
            thumbPaint.setColor(0xFFFFFFFF);
            thumbPaint.setShadowLayer(4f, 0f, 1.5f, 0x28000000);
            setLayerType(LAYER_TYPE_SOFTWARE, null);
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean value, boolean animate) {
            this.checked = value;
            float target = value ? 1f : 0f;
            if (!animate) {
                this.progress = target;
                invalidate();
                return;
            }
            android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofFloat(progress, target);
            anim.setDuration(180L);
            anim.setInterpolator(new android.view.animation.DecelerateInterpolator(2f));
            anim.addUpdateListener(a -> {
                progress = (Float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float r = h * 0.5f;
            trackRect.set(0f, 0f, w, h);
            trackPaint.setColor(blendArgb(offTrackColor, onTrackColor, progress));
            canvas.drawRoundRect(trackRect, r, r, trackPaint);

            float pad = h * 0.12f;
            float thumbR = (h - pad * 2f) * 0.5f;
            float minCx = pad + thumbR;
            float maxCx = w - pad - thumbR;
            float cx = minCx + (maxCx - minCx) * progress;
            canvas.drawCircle(cx, h * 0.5f, thumbR, thumbPaint);
        }

        private static int blendArgb(int c0, int c1, float t) {
            int a = Math.round(Color.alpha(c0) + (Color.alpha(c1) - Color.alpha(c0)) * t);
            int r = Math.round(Color.red(c0) + (Color.red(c1) - Color.red(c0)) * t);
            int g = Math.round(Color.green(c0) + (Color.green(c1) - Color.green(c0)) * t);
            int b = Math.round(Color.blue(c0) + (Color.blue(c1) - Color.blue(c0)) * t);
            return Color.argb(a, r, g, b);
        }
    }

    private void addInfoActionRow(LinearLayout card, String title, String subtitle,
                                  String actionLabel, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(12), dp(20), dp(12));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        t.setTypeface(fontRegular);
        t.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        texts.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView s = new TextView(this);
            s.setText(subtitle);
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            s.setTypeface(fontRegular);
            s.setTextColor(uiDark ? 0x80FFFFFF : 0x80000000);
            s.setPadding(0, dp(2), 0, 0);
            texts.addView(s);
        }

        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView btn = new TextView(this);
        btn.setText(actionLabel);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(fontMedium);
        btn.setTextColor(accentColor);
        btn.setPadding(dp(10), dp(6), dp(10), dp(6));
        if (onClick != null) {
            row.setOnClickListener(v -> onClick.run());
            btn.setOnClickListener(v -> onClick.run());
        }
        row.addView(btn);
        card.addView(row);
    }

    private void ensureLauncherActivityEnabled() {
        try {
            android.content.ComponentName cn = new android.content.ComponentName(this, LAUNCHER_ALIAS_CLASS);
            int state = getPackageManager().getComponentEnabledSetting(cn);
            if (state == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                getPackageManager().setComponentEnabledSetting(
                        cn,
                        android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                        android.content.pm.PackageManager.DONT_KILL_APP);
            }
        } catch (Throwable ignored) {
        }
    }

    private void openVoiceSettings() {
        try {
            startActivity(new Intent(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS));
        } catch (Throwable ignored) {
            Toast.makeText(this, "Open Android Settings > Languages & Input", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkForAppUpdates() {
        Toast.makeText(this, "Checking GitHub for updates...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            java.net.HttpURLConnection conn = null;
            try {
                conn = (java.net.HttpURLConnection) new java.net.URL(GITHUB_LATEST_API).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                int code = conn.getResponseCode();
                if (code != 200) {
                    runOnUiThread(() -> Toast.makeText(this, "Update check failed (HTTP " + code + ")", Toast.LENGTH_SHORT).show());
                    return;
                }
                java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                org.json.JSONObject json = new org.json.JSONObject(sb.toString());
                String tag = json.optString("tag_name", "");
                String url = json.optString("html_url", GITHUB_RELEASES_URL);
                String notes = json.optString("body", "");
                String cleanTag = tag.startsWith("v") ? tag.substring(1) : tag;
                runOnUiThread(() -> {
                    if (cleanTag.isEmpty() || cleanTag.equals(APP_VERSION)) {
                        Toast.makeText(this, "You are on the latest version (v" + APP_VERSION + ")", Toast.LENGTH_SHORT).show();
                    } else {
                        dialogBuilder()
                                .setTitle("Update available: " + tag)
                                .setMessage(notes.isEmpty() ? "A new Z-Board release is available on GitHub." : notes)
                                .setPositiveButton("Download", (d, w) -> {
                                    try {
                                        startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)));
                                    } catch (Throwable ignored) {
                                    }
                                })
                                .setNegativeButton("Later", null)
                                .show();
                    }
                });
            } catch (Throwable t) {
                runOnUiThread(() -> Toast.makeText(this, "Offline — could not check updates", Toast.LENGTH_SHORT).show());
            } finally {
                if (conn != null) conn.disconnect();
            }
        }, "ZBoardUpdateCheck").start();
    }

    private AlertDialog.Builder dialogBuilder() {
        int themeRes = uiDark
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        return new AlertDialog.Builder(this, themeRes);
    }

    private void launchWallpaperPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, REQ_IMPORT_WALLPAPER);
        } catch (Throwable t) {
            Toast.makeText(this, "Cannot open image picker", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshWallpaperPreview(ZBoardPrefs.Config cfg) {
        if (wallpaperPreviewImg == null) return;
        try {
            if (cfg != null && cfg.wallpaperPath != null && !cfg.wallpaperPath.isEmpty()) {
                android.graphics.Bitmap bm = ZBoardWallpaperManager.getOrLoadBitmap(
                        cfg.wallpaperPath, cfg.wallpaperBlurRadius);
                if (bm != null) {
                    wallpaperPreviewImg.setImageBitmap(bm);
                    wallpaperPreviewImg.setAlpha(cfg.wallpaperOpacity / 100f);
                    return;
                }
            }
            wallpaperPreviewImg.setImageDrawable(null);
            wallpaperPreviewImg.setAlpha(1f);
        } catch (Throwable ignored) {
        }
    }

    private Typeface loadSavedPreviewTypeface(String prefKey, Typeface fallback) {
        try {
            SharedPreferences sp = ZBoardPrefs.prefs(this);
            String path = sp != null ? sp.getString(prefKey, "") : "";
            if (path != null && !path.isEmpty()) {
                java.io.File f = new java.io.File(path);
                if (f.exists()) {
                    Typeface tf = Typeface.createFromFile(f);
                    if (tf != null) return tf;
                }
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private void clearSavedPack(boolean isEmoji, TextView preview) {
        String key = isEmoji ? "active_emoji_pack_path" : "active_keycap_font_path";
        SharedPreferences sp = ZBoardPrefs.prefs(this);
        if (sp != null) {
            sp.edit().remove(key).apply();
        }
        ZBoardKeyboardRuntime.clearFontCache();
        if (preview != null) {
            preview.setTypeface(isEmoji ? Typeface.DEFAULT : fontRegular);
        }
        Toast.makeText(this, isEmoji ? "Reset to system emoji" : "Reset to system font", Toast.LENGTH_SHORT).show();
    }

    private void showUrlDownloadDialog(boolean isEmojiPack, TextView preview) {
        EditText input = new EditText(this);
        input.setHint("https://example.com/pack.ttf or .zip");
        input.setSingleLine(true);
        dialogBuilder()
                .setTitle(isEmojiPack ? "Download Emoji Pack (HTTPS)" : "Download Font (HTTPS)")
                .setView(input)
                .setPositiveButton("Download", (d, w) -> {
                    String url = input.getText() == null ? "" : input.getText().toString().trim();
                    String id = "custom_" + System.currentTimeMillis();
                    Toast.makeText(this, "Downloading...", Toast.LENGTH_SHORT).show();
                    ZBoardPackDownloader.downloadPack(this, url, id, isEmojiPack, new ZBoardPackDownloader.Callback() {
                        @Override public void onProgress(int percent) {}
                        @Override public void onSuccess(java.io.File savedFile) {
                            applySavedPackFile(savedFile, isEmojiPack, preview);
                        }
                        @Override public void onError(String message) {
                            Toast.makeText(ZBoardSettingsActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void launchExportSettings() {
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "zboard-settings.json");
            startActivityForResult(intent, REQ_EXPORT_SETTINGS);
        } catch (Throwable t) {
            Toast.makeText(this, "Cannot open save dialog", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchImportSettings() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "*/*"});
            startActivityForResult(intent, REQ_IMPORT_SETTINGS);
        } catch (Throwable t) {
            Toast.makeText(this, "Cannot open file picker", Toast.LENGTH_SHORT).show();
        }
    }

    private void exportSettingsToUri(android.net.Uri uri) {
        SharedPreferences sp = ZBoardPrefs.prefs(this);
        if (sp == null) {
            Toast.makeText(this, "Unlock device to export settings", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            org.json.JSONObject root = new org.json.JSONObject();
            root.put("app", "Z-Board");
            root.put("version", APP_VERSION);
            org.json.JSONObject prefsObj = new org.json.JSONObject();
            for (java.util.Map.Entry<String, ?> entry : sp.getAll().entrySet()) {
                Object val = entry.getValue();
                if (val == null) continue;
                org.json.JSONObject item = new org.json.JSONObject();
                if (val instanceof Boolean) {
                    item.put("t", "b").put("v", val);
                } else if (val instanceof Integer) {
                    item.put("t", "i").put("v", val);
                } else if (val instanceof Long) {
                    item.put("t", "l").put("v", val);
                } else if (val instanceof Float) {
                    item.put("t", "f").put("v", ((Float) val).doubleValue());
                } else if (val instanceof String) {
                    item.put("t", "s").put("v", val);
                } else {
                    continue;
                }
                prefsObj.put(entry.getKey(), item);
            }
            root.put("prefs", prefsObj);
            byte[] bytes = root.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8);
            try (java.io.OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                if (out == null) {
                    Toast.makeText(this, "Cannot write selected file", Toast.LENGTH_SHORT).show();
                    return;
                }
                out.write(bytes);
                out.flush();
            }
            Toast.makeText(this, "Settings exported successfully!", Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Toast.makeText(this, "Export failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void importSettingsFromUri(android.net.Uri uri) {
        SharedPreferences sp = ZBoardPrefs.prefs(this);
        if (sp == null) {
            Toast.makeText(this, "Unlock device to import settings", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            StringBuilder sb = new StringBuilder();
            try (java.io.InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    Toast.makeText(this, "Cannot read selected file", Toast.LENGTH_SHORT).show();
                    return;
                }
                java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            org.json.JSONObject root = new org.json.JSONObject(sb.toString());
            org.json.JSONObject prefsObj = root.optJSONObject("prefs");
            if (prefsObj == null) {
                Toast.makeText(this, "Invalid Z-Board settings file", Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences.Editor editor = sp.edit();
            int count = 0;
            java.util.Iterator<String> keys = prefsObj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                org.json.JSONObject item = prefsObj.optJSONObject(k);
                if (item == null) continue;
                String t = item.optString("t", "");
                if ("b".equals(t)) {
                    editor.putBoolean(k, item.optBoolean("v", false));
                    count++;
                } else if ("i".equals(t)) {
                    editor.putInt(k, item.optInt("v", 0));
                    count++;
                } else if ("l".equals(t)) {
                    editor.putLong(k, item.optLong("v", 0L));
                    count++;
                } else if ("f".equals(t)) {
                    editor.putFloat(k, (float) item.optDouble("v", 0.0));
                    count++;
                } else if ("s".equals(t)) {
                    editor.putString(k, item.optString("v", ""));
                    count++;
                }
            }
            editor.commit();
            ZBoardPrefs.notifyChanged();
            ZBoardKeyboardRuntime.forceRefreshActiveSession();
            Toast.makeText(this, "Imported " + count + " settings!", Toast.LENGTH_SHORT).show();
            rebuildUi();
        } catch (Throwable t) {
            Toast.makeText(this, "Import failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        if (requestCode == REQ_IMPORT_WALLPAPER) {
            ZBoardFixes.importWallpaperAsync(this, data.getData());
        } else if (requestCode == REQ_EXPORT_SETTINGS) {
            exportSettingsToUri(data.getData());
        } else if (requestCode == REQ_IMPORT_SETTINGS) {
            importSettingsFromUri(data.getData());
        }
    }

    private void importFromUri(android.net.Uri uri, boolean isEmoji, TextView preview) {
        java.io.File dir = new java.io.File(getFilesDir(), isEmoji ? "zboard_emoji_packs" : "zboard_fonts");
        if (!dir.exists()) dir.mkdirs();
        java.io.File tmp = new java.io.File(getCacheDir(), "import_" + System.currentTimeMillis());
        try (java.io.InputStream in = getContentResolver().openInputStream(uri);
             java.io.FileOutputStream out = new java.io.FileOutputStream(tmp)) {
            if (in == null) {
                Toast.makeText(this, "Cannot read selected file", Toast.LENGTH_SHORT).show();
                return;
            }
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        } catch (Throwable t) {
            tmp.delete();
            Toast.makeText(this, "Import read failed", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            byte[] hdr = new byte[4];
            try (java.io.FileInputStream fis = new java.io.FileInputStream(tmp)) {
                fis.read(hdr);
            }
            java.io.File fontFile = tmp;
            if (ZBoardFontInspector.isZipHeader(hdr)) {
                java.io.File extDir = new java.io.File(getCacheDir(), "zboard_zip_" + System.currentTimeMillis());
                fontFile = ZBoardFontInspector.extractFontFromZip(tmp, extDir, isEmoji);
                tmp.delete();
                if (fontFile == null) {
                    Toast.makeText(this, "No .ttf/.otf found inside zip", Toast.LENGTH_LONG).show();
                    return;
                }
            }
            ZBoardFontInspector.FormatStatus status = ZBoardFontInspector.inspectMagicAndTables(fontFile);
            if (status == ZBoardFontInspector.FormatStatus.TTC_UNSUPPORTED) {
                fontFile.delete();
                Toast.makeText(this, "Font collection (.ttc) not supported — import a .ttf or Magisk .zip", Toast.LENGTH_LONG).show();
                return;
            }
            if (status == ZBoardFontInspector.FormatStatus.INVALID) {
                fontFile.delete();
                Toast.makeText(this, "Invalid font file", Toast.LENGTH_SHORT).show();
                return;
            }
            Typeface tf = Typeface.createFromFile(fontFile);
            if (tf == null) {
                fontFile.delete();
                Toast.makeText(this, "Android failed to load font", Toast.LENGTH_SHORT).show();
                return;
            }
            java.io.File dest = new java.io.File(dir, "imported_" + System.currentTimeMillis() + ".ttf");
            try (java.io.FileInputStream fis = new java.io.FileInputStream(fontFile);
                 java.io.FileOutputStream fos = new java.io.FileOutputStream(dest)) {
                byte[] b = new byte[8192];
                int r;
                while ((r = fis.read(b)) != -1) fos.write(b, 0, r);
            }
            fontFile.delete();
            applySavedPackFile(dest, isEmoji, preview);
            if (isEmoji && status == ZBoardFontInspector.FormatStatus.SBIX_WARNING) {
                Toast.makeText(this, "Imported (sbix warning: may render blank on Android)", Toast.LENGTH_LONG).show();
            }
        } catch (Throwable t) {
            tmp.delete();
            Toast.makeText(this, "Import error: " + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void applySavedPackFile(java.io.File file, boolean isEmoji, TextView preview) {
        if (file == null || !file.exists()) return;
        String key = isEmoji ? "active_emoji_pack_path" : "active_keycap_font_path";
        getSharedPreferences(ZBoardPrefs.PREFS_NAME, MODE_PRIVATE)
                .edit().putString(key, file.getAbsolutePath()).apply();
        // Bump config version and flush cached typefaces so live keyboard immediately reloads
        ZBoardKeyboardRuntime.clearFontCache();
        try {
            Typeface tf = Typeface.createFromFile(file);
            if (tf != null && preview != null) preview.setTypeface(tf);
            Toast.makeText(this, "Applied " + file.getName(), Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Toast.makeText(this, "Saved, but preview failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void addDownloadRow(LinearLayout card, String label, String packId,
                                String url, boolean isEmojiPack, TextView preview) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(12), dp(20), dp(12));

        TextView name = new TextView(this);
        name.setText(label);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        name.setTypeface(fontRegular);
        name.setTextColor(uiDark ? 0xE6FFFFFF : 0xE6000000);
        row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView btn = new TextView(this);
        java.io.File target = new java.io.File(
                new java.io.File(getFilesDir(), isEmojiPack ? "zboard_emoji_packs" : "zboard_fonts"),
                packId + ".ttf");
        btn.setText(target.exists() ? "Apply" : "Download");
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTypeface(fontMedium);
        btn.setTextColor(accentColor);
        btn.setPadding(dp(12), dp(6), dp(12), dp(6));
        btn.setOnClickListener(v -> {
            if (target.exists()) {
                try {
                    Typeface tf = Typeface.createFromFile(target);
                    applySavedPackFile(target, isEmojiPack, preview);
                } catch (Throwable t) {
                    Toast.makeText(this, "Failed to load " + packId, Toast.LENGTH_SHORT).show();
                }
                return;
            }
            btn.setText("0%");
            ZBoardPackDownloader.downloadPack(this, url, packId, isEmojiPack,
                    new ZBoardPackDownloader.Callback() {
                        @Override
                        public void onProgress(int percent) {
                            btn.setText(percent + "%");
                        }

                        @Override
                        public void onSuccess(java.io.File savedFile) {
                            btn.setText("Apply");
                            try {
                                Typeface tf = Typeface.createFromFile(savedFile);
                                if (tf != null) preview.setTypeface(tf);
                            } catch (Throwable ignored) {}
                            Toast.makeText(ZBoardSettingsActivity.this,
                                    "Downloaded " + packId, Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String message) {
                            btn.setText("Retry");
                            Toast.makeText(ZBoardSettingsActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    });
        });
        row.addView(btn);
        card.addView(row);
    }

    private interface BoolCallback {
        void onValue(boolean value);
    }

    private interface IntCallback {
        void onValue(int value);
    }
}
