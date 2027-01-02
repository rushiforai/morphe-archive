/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSettingsDialog.java
// Java / Android API 26+ / Full Aurora X0R v6.0 "Obsidian Spatial Glass" Hub for Instagram

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraChipFlowLayout;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGeometry;
import app.zaxor.aurora.AuroraHookHealth;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraSupportCenterDialog;
import app.zaxor.aurora.AuroraTextSafety;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;

public final class InstagramSettingsDialog {

    private static final int IG_ACCENT_PRIMARY = 0xFFE1306C;   // Aurora Rose
    private static final int IG_ACCENT_SECONDARY = 0xFFFF7A00; // Sunset Orange
    private static final int IG_ACCENT_TERTIARY = 0xFFA855F7;  // Plasma Violet

    private static final String FILTER_ALL = "all";
    private static final String FILTER_ACTIVE = "active";
    private static final String FILTER_OFF = "off";

    private InstagramSettingsDialog() {}

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = InstagramSettings.isVietnamese();
        final float dp = activity.getResources().getDisplayMetrics().density;

        AuroraTokens.BrandSpec brand = new AuroraTokens.BrandSpec(
                "Instagram X0R",
                vi ? "Aurora v6.0 Spatial Glass" : "Aurora v6.0 Spatial Glass",
                BuildConfig.BUNDLE_VERSION,
                "459.0.0.47.68",
                IG_ACCENT_PRIMARY,
                IG_ACCENT_SECONDARY,
                IG_ACCENT_TERTIARY,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[0]
        );
        AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette palette = AuroraTokens.resolve(activity, true, cfg, brand);

        final Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(0xFF060911));
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            win.setStatusBarColor(0xFF060911);
            win.setNavigationBarColor(0xFF060911);
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF070B14, 0xFF060911, 0xFF000000}
        ));

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(root, app.zaxor.aurora.AuroraI18n.getActiveLanguageMode());
        int padH = Math.round(16 * dp);
        int padV = Math.round(16 * dp);
        AuroraGeometry.applySafeAreaInsets(root, padH, padV, padH, Math.round(24 * dp));
        scroll.addView(root);

        // 1) Top Glass Navigation Bar
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(0, 0, 0, Math.round(12 * dp));

        TextView brandPill = makePill(activity, "X0R", IG_ACCENT_PRIMARY, Color.WHITE, dp);
        topBar.addView(brandPill);

        TextView headerTitle = new TextView(activity);
        headerTitle.setText("Instagram X0R • Aurora v6.0");
        headerTitle.setTextColor(0xFFF8FAFC);
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        AuroraTextSafety.configureTitle(headerTitle, 2);
        LinearLayout.LayoutParams hLp = AuroraTextSafety.createWeightedTextColumnParams(activity, 8);
        hLp.setMarginStart(Math.round(10 * dp));
        topBar.addView(headerTitle, hLp);

        TextView closeBtn = makePill(activity, vi ? "Đóng" : "Close", 0xFF1E293B, 0xFFE2E8F0, dp);
        closeBtn.setMinimumHeight(Math.round(AuroraGeometry.MIN_TOUCH_TARGET_DP * dp));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        topBar.addView(closeBtn);
        root.addView(topBar);

        // 2) Living Bento Hero Card (Concentric 22dp + Dual-Stop Specular Hairline)
        LinearLayout heroCard = new LinearLayout(activity);
        heroCard.setOrientation(LinearLayout.VERTICAL);
        heroCard.setPadding(Math.round(16 * dp), Math.round(16 * dp), Math.round(16 * dp), Math.round(14 * dp));
        heroCard.setBackground(AuroraGeometry.makeSpatialGlassCard(
                activity, 0xCC111827, 0x44E1306C, 0x26FFFFFF, AuroraGeometry.HERO_CARD_RADIUS_DP));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = Math.round(12 * dp);
        root.addView(heroCard, heroLp);

        final TextView heroStats = new TextView(activity);
        heroStats.setTextColor(0xFFF8FAFC);
        heroStats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        heroStats.setTypeface(Typeface.DEFAULT_BOLD);
        AuroraTextSafety.configureTitle(heroStats, 2);
        heroCard.addView(heroStats);

        TextView heroMeta = new TextView(activity);
        float hz = AuroraMotion.detectRefreshRate(activity);
        heroMeta.setText(String.format(Locale.US, "459.0.0.47.68 • %.0fHz", hz));
        heroMeta.setTextColor(0xFF94A3B8);
        heroMeta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        AuroraTextSafety.configureSubtitle(heroMeta, 2);
        heroMeta.setPadding(0, Math.round(3 * dp), 0, Math.round(10 * dp));
        heroCard.addView(heroMeta);

        // Flow-wrapping Hero Action Pills (zero horizontal overflow)
        AuroraChipFlowLayout heroFlow = new AuroraChipFlowLayout(activity);
        heroFlow.setGapsDp(8, 8);
        final TextView pausePill = makePill(activity, "", 0xFF1E293B, Color.WHITE, dp);
        pausePill.setMinimumHeight(Math.round(44 * dp));
        heroFlow.addView(pausePill);

        final TextView floatingPillBtn = makePill(
                activity,
                vi ? (InstagramSettings.isFloatingPillEnabled() ? "Nút nổi X0R: BẬT" : "Nút nổi X0R: TẮT")
                        : (InstagramSettings.isFloatingPillEnabled() ? "Floating Pill: ON" : "Floating Pill: OFF"),
                InstagramSettings.isFloatingPillEnabled() ? IG_ACCENT_PRIMARY : 0xFF1E293B,
                Color.WHITE,
                dp
        );
        floatingPillBtn.setMinimumHeight(Math.round(44 * dp));
        floatingPillBtn.setOnClickListener(v -> {
            boolean next = !InstagramSettings.isFloatingPillEnabled();
            InstagramSettings.setFloatingPillEnabled(next);
            InstagramRuntime.syncFloatingPill(activity);
            floatingPillBtn.setText(vi
                    ? (next ? "Nút nổi X0R: BẬT" : "Nút nổi X0R: TẮT")
                    : (next ? "Floating Pill: ON" : "Floating Pill: OFF"));
            floatingPillBtn.setBackground(AuroraGeometry.makeSpatialGlassCard(
                    activity, next ? IG_ACCENT_PRIMARY : 0xFF1E293B, 0x33FFFFFF, 0x18FFFFFF, 22));
        });
        heroFlow.addView(floatingPillBtn);

        TextView backupPill = makePill(activity, vi ? "Sao chép .kxprof" : "Copy .kxprof", 0xFF1E293B, 0xFFE2E8F0, dp);
        backupPill.setMinimumHeight(Math.round(44 * dp));
        backupPill.setOnClickListener(v -> {
            copyToClipboard(activity, InstagramSettings.exportProfileJson());
            Toast.makeText(activity, vi ? "Đã sao chép hồ sơ .kxprof" : "Copied .kxprof profile", Toast.LENGTH_SHORT).show();
        });
        heroFlow.addView(backupPill);

        final AuroraTokens.BrandSpec igBrand = new AuroraTokens.BrandSpec(
                "Instagram Aurora",
                "Privacy, Media Studio & Clean Feed Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(activity),
                IG_ACCENT_PRIMARY,
                IG_ACCENT_SECONDARY,
                IG_ACCENT_TERTIARY,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v6.0 Spatial Glass Hub (Non-Root)",
                        "250 modular patches for Instagram 459.0.0.47.68: Full Atomic Privacy/Ghost Suite, In-Chat Recalled DM Keeper, Flip-to-Hide Panic, 9:16 Safe-Zone, Circadian OLED Shift, DM CRM Notes & Granular UI Hiders"
                }
        );
        AuroraSupportCenterDialog.registerDiagnosticsProvider(
                igBrand.appName,
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        return "active=" + InstagramSettings.activeCount()
                                + "/" + InstagramSettings.appliedCount()
                                + " paused=" + InstagramSettings.isMasterPaused()
                                + " floatingPill=" + InstagramSettings.isFloatingPillEnabled();
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return "";
                    }
                });
        TextView supportPill = makePill(
                activity,
                vi ? "Hỗ trợ & Báo lỗi (GitHub ★)" : "Support & Bug Report (GitHub ★)",
                0xFF065F46,
                Color.WHITE,
                dp);
        supportPill.setMinimumHeight(Math.round(44 * dp));
        supportPill.setOnClickListener(v -> AuroraSupportCenterDialog.show(
                activity,
                igBrand,
                InstagramSettings.activeCount(),
                InstagramSettings.appliedCount(),
                vi ? "vi" : "en"));
        heroFlow.addView(supportPill);

        TextView themePill = makePill(
                activity,
                vi ? "Giao diện (14 Theme)" : "Theme Studio (14)",
                0xFF312E81,
                Color.WHITE,
                dp);
        themePill.setMinimumHeight(Math.round(44 * dp));
        themePill.setOnClickListener(v -> AuroraThemeStudioDialog.show(
                activity, igBrand, vi, () -> {
                    dialog.dismiss();
                    show(activity, onDismiss);
                }));
        heroFlow.addView(themePill);

        final String curLang = AuroraConfig.getLanguageMode(activity);
        TextView langPill = makePill(
                activity,
                vi ? "Ngôn ngữ (248)" : "Language (248)",
                0xFF0369A1,
                Color.WHITE,
                dp);
        langPill.setMinimumHeight(Math.round(44 * dp));
        langPill.setOnClickListener(v -> AuroraLanguagePickerDialog.show(
                activity, igBrand, curLang, chosen -> {
                    AuroraConfig.setLanguageMode(activity, chosen);
                    AuroraI18n.syncActiveLanguageMode(chosen);
                    dialog.dismiss();
                    show(activity, onDismiss);
                }));
        heroFlow.addView(langPill);

        final TextView refreshPill = makePill(
                activity,
                formatRefreshPillLabel(vi),
                0xFF0F766E,
                Color.WHITE,
                dp);
        refreshPill.setMinimumHeight(Math.round(44 * dp));
        refreshPill.setOnClickListener(v -> {
            final String[] labels = vi
                    ? new String[]{"Mặc định hệ thống (Tắt)", "60 Hz (Tiết kiệm pin)", "90 Hz (Cân bằng)", "120 Hz (Mượt mà)", "Tự động tối đa (Max Hz)"}
                    : new String[]{"System Default (Off)", "60 Hz (Battery Saver)", "90 Hz (Balanced)", "120 Hz (Smooth)", "Auto Max (Highest)"};
            final int[] targets = new int[]{-1, 60, 90, 120, 0};
            new AlertDialog.Builder(activity)
                    .setTitle(vi ? "Tần số quét màn hình" : "Screen Refresh Rate")
                    .setItems(labels, (d2, which) -> {
                        int val = targets[which];
                        if (val < 0) {
                            InstagramSettings.setFeatureEnabled(InstagramPatchFeature.REFRESH_120HZ, false);
                        } else {
                            InstagramSettings.setFeatureEnabled(InstagramPatchFeature.REFRESH_120HZ, true);
                            InstagramSettings.setTargetRefreshHz(val);
                        }
                        InstagramRuntime.applyRefreshRateNow(activity);
                        refreshPill.setText(formatRefreshPillLabel(vi));
                    })
                    .show();
        });
        heroFlow.addView(refreshPill);

        heroCard.addView(heroFlow);

        // 3) Live Glass Search Bar
        final EditText searchInput = new EditText(activity);
        searchInput.setHint(vi ? "Tìm tính năng, công tắc Instagram X0R..." : "Search Instagram X0R features...");
        searchInput.setHintTextColor(0xFF64748B);
        searchInput.setTextColor(0xFFF8FAFC);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        searchInput.setSingleLine(true);
        searchInput.setPadding(Math.round(16 * dp), Math.round(12 * dp), Math.round(16 * dp), Math.round(12 * dp));
        searchInput.setBackground(AuroraGeometry.makeSpatialGlassCard(
                activity, 0xB80F172A, 0x33FFFFFF, 0x18FFFFFF, AuroraGeometry.INNER_TILE_RADIUS_DP));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.bottomMargin = Math.round(10 * dp);
        root.addView(searchInput, searchLp);

        // 4) Wrapping Filter Chips (All / Active / Off)
        final String[] currentFilter = new String[]{FILTER_ALL};
        final String[] currentQuery = new String[]{""};
        AuroraChipFlowLayout filterFlow = new AuroraChipFlowLayout(activity);
        filterFlow.setGapsDp(8, 8);
        LinearLayout.LayoutParams filterLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        filterLp.bottomMargin = Math.round(12 * dp);
        root.addView(filterFlow, filterLp);

        final TextView chipAll = makePill(activity, vi ? "Tất cả" : "All", IG_ACCENT_PRIMARY, Color.WHITE, dp);
        final TextView chipActive = makePill(activity, vi ? "Đang bật" : "Active", 0xFF1E293B, 0xFFCBD5E1, dp);
        final TextView chipOff = makePill(activity, vi ? "Đang tắt" : "Off", 0xFF1E293B, 0xFFCBD5E1, dp);
        filterFlow.addView(chipAll);
        filterFlow.addView(chipActive);
        filterFlow.addView(chipOff);

        // 5) Dynamic Feature List Container
        final LinearLayout listHost = new LinearLayout(activity);
        listHost.setOrientation(LinearLayout.VERTICAL);
        root.addView(listHost);

        // 6) Responsive 2-Col <-> 1-Col Studio Bento Grid
        buildStudioBentoGrid(activity, root, vi, dp);

        final Runnable refreshHero = () -> {
            boolean paused = InstagramSettings.isMasterPaused();
            heroStats.setText(vi
                    ? (InstagramSettings.activeCount() + " / " + InstagramSettings.appliedCount()
                            + " tính năng đang bật • Móc: " + AuroraHookHealth.totalHookHits())
                    : (InstagramSettings.activeCount() + " / " + InstagramSettings.appliedCount()
                            + " features active • Hits: " + AuroraHookHealth.totalHookHits()));
            pausePill.setText(paused
                    ? (vi ? "Master Pause: ĐANG TẠM DỪNG" : "Master Pause: PAUSED")
                    : (vi ? "Master Pause: Đang hoạt động" : "Master Pause: Running"));
            pausePill.setBackground(makePillDrawable(paused ? 0xFFB91C1C : 0xFF1E293B, dp));
        };

        final Runnable rebuildList = () -> {
            listHost.removeAllViews();
            String q = currentQuery[0].toLowerCase(Locale.ROOT).trim();
            String lastCat = null;
            LinearLayout currentGroup = null;
            int shown = 0;

            for (final InstagramPatchFeature f : InstagramPatchFeature.values()) {
                if (f == InstagramPatchFeature.SETTINGS_HUB) continue;
                if (!InstagramSettings.isApplied(f)) continue;
                boolean enabled = InstagramSettings.isFeatureEnabled(f);
                if (FILTER_ACTIVE.equals(currentFilter[0]) && !enabled) continue;
                if (FILTER_OFF.equals(currentFilter[0]) && enabled) continue;
                if (!q.isEmpty()) {
                    boolean hit = app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(
                            q, f.title(vi), f.titleEn, f.titleVi, f.category + " " + f.id);
                    if (!hit) continue;
                }

                if (!f.category.equals(lastCat)) {
                    lastCat = f.category;
                    TextView catTv = new TextView(activity);
                    catTv.setText(lastCat.toUpperCase(Locale.ROOT));
                    catTv.setTextColor(IG_ACCENT_PRIMARY);
                    catTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                    catTv.setTypeface(Typeface.DEFAULT_BOLD);
                    catTv.setLetterSpacing(0.08f);
                    AuroraTextSafety.configureTitle(catTv, 1);
                    catTv.setPadding(Math.round(4 * dp), Math.round(10 * dp), Math.round(4 * dp), Math.round(6 * dp));
                    listHost.addView(catTv);

                    currentGroup = new LinearLayout(activity);
                    currentGroup.setOrientation(LinearLayout.VERTICAL);
                    currentGroup.setBackground(AuroraGeometry.makeSpatialGlassCard(
                            activity, 0xCC0F172A, 0x26FFFFFF, 0x18FFFFFF, AuroraGeometry.GROUP_CARD_RADIUS_DP));
                    LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    gLp.bottomMargin = Math.round(8 * dp);
                    listHost.addView(currentGroup, gLp);
                }

                if (currentGroup != null) {
                    if (currentGroup.getChildCount() > 0) {
                        View div = new View(activity);
                        div.setBackgroundColor(0x1AFFFFFF);
                        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(dp * 0.7f)));
                        dlp.setMarginStart(Math.round(16 * dp));
                        dlp.setMarginEnd(Math.round(16 * dp));
                        currentGroup.addView(div, dlp);
                    }
                    currentGroup.addView(buildFeatureRow(activity, palette, f, vi, dp, refreshHero));
                    shown++;
                }
            }

            if (shown == 0) {
                TextView empty = new TextView(activity);
                empty.setText(vi ? "Không tìm thấy tính năng phù hợp." : "No matching features found.");
                empty.setTextColor(0xFF94A3B8);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, Math.round(24 * dp), 0, Math.round(24 * dp));
                listHost.addView(empty);
            }
        };

        View.OnClickListener filterClick = v -> {
            if (v == chipAll) currentFilter[0] = FILTER_ALL;
            else if (v == chipActive) currentFilter[0] = FILTER_ACTIVE;
            else currentFilter[0] = FILTER_OFF;
            styleChip(chipAll, FILTER_ALL.equals(currentFilter[0]), dp);
            styleChip(chipActive, FILTER_ACTIVE.equals(currentFilter[0]), dp);
            styleChip(chipOff, FILTER_OFF.equals(currentFilter[0]), dp);
            rebuildList.run();
        };
        chipAll.setOnClickListener(filterClick);
        chipActive.setOnClickListener(filterClick);
        chipOff.setOnClickListener(filterClick);

        pausePill.setOnClickListener(v -> {
            InstagramSettings.setMasterPaused(!InstagramSettings.isMasterPaused());
            refreshHero.run();
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery[0] = s != null ? s.toString() : "";
                rebuildList.run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        refreshHero.run();
        rebuildList.run();

        dialog.setContentView(scroll);
        if (onDismiss != null) {
            dialog.setOnDismissListener(d -> onDismiss.run());
        }
        dialog.show();
    }

    private static View buildFeatureRow(
            final Activity activity,
            AuroraTokens.AuroraPalette palette,
            final InstagramPatchFeature f,
            boolean vi,
            float dp,
            final Runnable onStateChanged
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Math.round(14 * dp), Math.round(12 * dp), Math.round(14 * dp), Math.round(12 * dp));
        AuroraTextSafety.enforceRowMinHeight(row, activity);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(f.title(vi));
        title.setTextColor(0xFFF1F5F9);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.2f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        AuroraTextSafety.configureTitle(title, 2);
        textCol.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(vi ? f.titleEn : f.category);
        sub.setTextColor(0xFF94A3B8);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
        AuroraTextSafety.configureSubtitle(sub, 2);
        textCol.addView(sub);

        row.addView(textCol, AuroraTextSafety.createWeightedTextColumnParams(activity, 12));

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(
                activity, palette, InstagramSettings.isFeatureEnabled(f));
        sw.setOnCheckedChangeListener((view, checked) -> {
            InstagramSettings.setFeatureEnabled(f, checked);
            if (f == InstagramPatchFeature.PROXY_ROUTER) {
                InstagramProxyRouter.applyIfConfigured();
            } else if (f == InstagramPatchFeature.RECENTS_PRIVACY_SHIELD) {
                InstagramAppLock.applyRecentsShield(activity);
            }
            onStateChanged.run();
        });
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        row.addView(sw);
        return row;
    }

    private static void buildStudioBentoGrid(final Activity activity, LinearLayout parent, final boolean vi, float dp) {
        List<View> tiles = new ArrayList<>();
        if (InstagramSettings.isApplied(InstagramPatchFeature.MOBILECONFIG_DEV_LAB)) {
            tiles.add(makeStudioTile(activity, vi ? "MobileConfig Lab" : "MobileConfig Lab",
                    vi ? "Cờ ẩn & Dev" : "Hidden QE Flags", dp, () -> InstagramMobileConfigLab.open(activity)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.HD_MEDIA_AVATAR_SAVER)) {
            tiles.add(makeStudioTile(activity, vi ? "Tải Media HD" : "HD Media Saver",
                    vi ? "Reels • Story • Avatar" : "Reels • Story • Avatar", dp, () -> InstagramPowerSuite.openMediaSaverDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.REELS_SPEED_STORY_FREEZE)) {
            tiles.add(makeStudioTile(activity, vi ? "Tốc độ Reels" : "Reels Speed",
                    String.format(Locale.US, "%.2fx • Story Freeze", InstagramPowerSuite.getReelsSpeed()), dp, () -> InstagramPowerSuite.openReelsSpeedDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.ACCIDENTAL_ACTION_GUARD)) {
            tiles.add(makeStudioTile(activity, vi ? "Chống bấm nhầm" : "Action Guard",
                    vi ? "Tim • Follow • Gọi" : "Like • Follow • Call", dp, () -> InstagramPowerSuite.openActionGuardDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.RECALLED_DM_VIEWONCE_VAULT)) {
            tiles.add(makeStudioTile(activity, vi ? "Kho DM Thu hồi" : "Recalled DM Vault",
                    vi ? "Tin thu hồi & View-Once" : "Unsent & View-Once", dp, () -> InstagramPowerSuite.openDmVaultDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.CAPTION_HASHTAG_VAULT)) {
            tiles.add(makeStudioTile(activity, vi ? "Kho Caption" : "Caption Vault",
                    vi ? "Lưu ngoại tuyến" : "Offline hashtags", dp, () -> openCaptionVaultDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.AUDIO_CLARITY_EQ)) {
            tiles.add(makeStudioTile(activity, "5-Band EQ",
                    vi ? "Âm thanh Reels" : "Reels Clarity", dp, () -> openEqDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.BIOMETRIC_PIN_LOCK)) {
            tiles.add(makeStudioTile(activity, vi ? "Khóa PIN" : "PBKDF2 PIN",
                    vi ? "Bảo mật ứng dụng" : "App Lock", dp, () -> openSetPinDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.DM_MACROS_AND_BOOKMARKS)) {
            tiles.add(makeStudioTile(activity, vi ? "DM Macros" : "DM Macros",
                    vi ? "Lệnh tắt /slash" : "Quick-Reply /slash", dp, () -> InstagramPrivacyAndDmEngine.openDmMacrosStudioDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.REELS_SCROLL_LOCK_QUOTA)) {
            tiles.add(makeStudioTile(activity, vi ? "Hạn mức Reels" : "Reels Quota",
                    vi ? "Khóa cuộn & Gate" : "Scroll Lock & Gate", dp, () -> InstagramMediaAndPlaybackEngine.openReelsQuotaDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.KEYWORD_BOT_COMMENT_FILTER)) {
            tiles.add(makeStudioTile(activity, vi ? "Lọc Từ Khóa" : "Keyword Shield",
                    vi ? "Ẩn bài & Bot spam" : "Feed & Bot Filter", dp, () -> InstagramFeedAndUiApexEngine.openKeywordShieldDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.AUTO_ECO_CACHE_PRO_HUD)) {
            tiles.add(makeStudioTile(activity, vi ? "Dọn Cache" : "Cache Cleaner",
                    vi ? "Giải phóng dung lượng" : "Free Media Cache", dp, () -> InstagramFeedAndUiApexEngine.openCacheCleanerDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.VIRTUAL_GPS_SPOOFER)) {
            tiles.add(makeStudioTile(activity, vi ? "Giả lập GPS" : "GPS Spoofer",
                    InstagramSystemAndChatEngine.getSpoofedLabel(), dp, () -> InstagramSystemAndChatEngine.openGpsSpooferDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.CUSTOM_FONT_SCALE)
                || InstagramSettings.isApplied(InstagramPatchFeature.CUSTOM_FONT_APPLE_EMOJI)) {
            tiles.add(makeStudioTile(activity, vi ? "Font Tùy Chỉnh" : "Custom Fonts",
                    InstagramFontManager.getActiveFontLabel() + " · " + InstagramSettings.getFontScalePercent() + "%",
                    dp, () -> InstagramFontManager.openFontStudioDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.GRANULAR_SURFACE_HIDER)
                || InstagramSettings.isApplied(InstagramPatchFeature.GRANULAR_BUTTON_SETTINGS_HIDER)) {
            tiles.add(makeStudioTile(activity, vi ? "Ẩn Thành Phần Lẻ" : "Granular Declutter",
                    vi ? "Story • Feed • Nút bấm" : "Surfaces & Buttons", dp, () -> InstagramDeclutterAndLayoutEngine.openGranularDeclutterDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.DM_CONTACT_CRM_NOTES)) {
            tiles.add(makeStudioTile(activity, vi ? "Ghi Chú DM" : "DM CRM Notes",
                    vi ? "Nhãn riêng @username" : "Private @user Tags", dp, () -> InstagramSignatureExclusiveEngine.openCrmNotesDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.MEDIA_FORENSIC_QUOTE_INSPECTOR)) {
            tiles.add(makeStudioTile(activity, vi ? "Soi CDN Media" : "Media Forensic",
                    vi ? "URL gốc & CDN host" : "CDN & Clean Links", dp, () -> InstagramSignatureExclusiveEngine.openMediaForensicDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.CUSTOM_LAUNCHER_ICON)
                || InstagramSettings.isApplied(InstagramPatchFeature.CUSTOM_BRANDING_LIKE_FX_IOS)) {
            tiles.add(makeStudioTile(activity, vi ? "Đổi Logo App" : "App Logo Studio",
                    vi ? "8 biểu tượng sẵn" : "Built-in Designer Icons", dp, () -> InstagramLiveGestureEngine.openLauncherIconSwitcherDialog(activity, vi)));
        }
        if (InstagramSettings.isApplied(InstagramPatchFeature.SAVE_INSTANTS_TO_GALLERY)
                || InstagramSettings.isApplied(InstagramPatchFeature.UPLOAD_INSTANTS_FROM_GALLERY)) {
            tiles.add(makeStudioTile(activity, vi ? "Instants & QuickSnap" : "Instants Studio",
                    vi ? "Lưu & Tải ảnh Thư viện" : "Save & Gallery Upload", dp, () -> {
                        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.UPLOAD_INSTANTS_FROM_GALLERY)
                                && !InstagramSettings.isFeatureActive(InstagramPatchFeature.SAVE_INSTANTS_TO_GALLERY)) {
                            InstagramPowerSuite.launchGalleryUploadForInstants(activity, vi);
                        } else {
                            InstagramPowerSuite.openMediaSaverDialog(activity, vi);
                        }
                    }));
        }
        if (tiles.isEmpty()) return;

        TextView heading = new TextView(activity);
        heading.setText(vi ? "STUDIOS & CÔNG CỤ NGOẠI TUYẾN" : "OFFLINE STUDIOS & TOOLS");
        heading.setTextColor(IG_ACCENT_SECONDARY);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setLetterSpacing(0.08f);
        AuroraTextSafety.configureTitle(heading, 1);
        heading.setPadding(Math.round(4 * dp), Math.round(14 * dp), Math.round(4 * dp), Math.round(8 * dp));
        parent.addView(heading);

        boolean singleCol = AuroraGeometry.shouldUseSingleColumn(activity);
        int gapPx = Math.round(10 * dp);
        if (singleCol) {
            for (View t : tiles) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gapPx;
                parent.addView(t, lp);
            }
            return;
        }
        for (int i = 0; i < tiles.size(); i += 2) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = gapPx;

            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            leftLp.setMarginEnd(gapPx / 2);
            row.addView(tiles.get(i), leftLp);

            if (i + 1 < tiles.size()) {
                LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                rightLp.setMarginStart(gapPx / 2);
                row.addView(tiles.get(i + 1), rightLp);
            } else {
                row.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
            }
            parent.addView(row, rlp);
        }
    }

    private static View makeStudioTile(Context ctx, String title, String subtitle, float dp, Runnable onClick) {
        LinearLayout tile = new LinearLayout(ctx);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(Math.round(14 * dp), Math.round(12 * dp), Math.round(14 * dp), Math.round(12 * dp));
        tile.setMinimumHeight(Math.round(64 * dp));
        tile.setBackground(AuroraGeometry.makeSpatialGlassCard(
                ctx, 0xCC111827, 0x38E1306C, 0x20FFFFFF, AuroraGeometry.INNER_TILE_RADIUS_DP));

        TextView tvTitle = new TextView(ctx);
        tvTitle.setText(title);
        tvTitle.setTextColor(0xFFF8FAFC);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.8f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        AuroraTextSafety.configureTitle(tvTitle, 2);
        tile.addView(tvTitle);

        TextView tvSub = new TextView(ctx);
        tvSub.setText(subtitle);
        tvSub.setTextColor(0xFF94A3B8);
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        AuroraTextSafety.configureSubtitle(tvSub, 2);
        tile.addView(tvSub);

        tile.setOnClickListener(v -> onClick.run());
        return tile;
    }

    private static String formatRefreshPillLabel(boolean vi) {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.REFRESH_120HZ)) {
            return vi ? "Tần số quét: Hệ thống" : "Refresh: System";
        }
        int hz = InstagramSettings.getTargetRefreshHz();
        if (hz == 0) {
            return vi ? "Tần số quét: Tối đa" : "Refresh: Auto Max";
        }
        return (vi ? "Tần số quét: " : "Refresh: ") + hz + "Hz";
    }

    private static TextView makePill(Context ctx, String text, int bgColor, int textColor, float dp) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        AuroraTextSafety.configureChipOrButton(tv, text);
        tv.setPadding(Math.round(14 * dp), Math.round(8 * dp), Math.round(14 * dp), Math.round(8 * dp));
        tv.setBackground(makePillDrawable(bgColor, dp));
        return tv;
    }

    private static void styleChip(TextView chip, boolean selected, float dp) {
        chip.setBackground(makePillDrawable(selected ? IG_ACCENT_PRIMARY : 0xFF1E293B, dp));
        chip.setTextColor(selected ? Color.WHITE : 0xFFCBD5E1);
    }

    private static GradientDrawable makePillDrawable(int color, float dp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(AuroraGeometry.PILL_RADIUS_DP * dp);
        d.setStroke(Math.max(1, Math.round(dp)), 0x28FFFFFF);
        return d;
    }

    private static void openCaptionVaultDialog(final Activity activity, final boolean vi) {
        List<InstagramVaultAndFocus.VaultEntry> entries = InstagramVaultAndFocus.loadEntries(activity);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(entries.size(), 10); i++) {
            InstagramVaultAndFocus.VaultEntry e = entries.get(i);
            sb.append("• ").append(e.title).append(": ").append(e.body).append("\n");
        }
        final EditText input = new EditText(activity);
        input.setHint(vi ? "Nhập caption / bộ #hashtag mới..." : "Enter new caption / #hashtag set...");
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Kho Caption & Hashtag (" + entries.size() + ")" : "Caption & Hashtag Vault (" + entries.size() + ")")
                .setMessage(sb.length() > 0 ? sb.toString() : (vi ? "Chưa có mục nào." : "No saved entries yet."))
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    if (InstagramVaultAndFocus.saveEntry(activity, "Saved", input.getText().toString())) {
                        Toast.makeText(activity, vi ? "Đã lưu ngoại tuyến" : "Saved offline", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void openEqDialog(final Activity activity, final boolean vi) {
        String[] presets = vi
                ? new String[]{"Mặc định (Flat)", "Giọng nói Reels (Voice Clarity)", "Tăng Bass (Bass Punch)", "Dịu nhẹ ban đêm (Night Soft)"}
                : new String[]{"Flat (Off)", "Reels Voice Clarity", "Bass Punch", "Night Soft"};
        new AlertDialog.Builder(activity)
                .setTitle("Reels 5-Band EQ Studio")
                .setSingleChoiceItems(presets, InstagramAudioStudio.getActivePreset(), (d, which) -> {
                    InstagramAudioStudio.applyEqPreset(which);
                    d.dismiss();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void openSetPinDialog(final Activity activity, final boolean vi) {
        final EditText input = new EditText(activity);
        input.setHint(vi ? "Nhập mã PIN (>= 4 số)" : "Enter PIN (>= 4 digits)");
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Đặt mã PIN PBKDF2" : "Set PBKDF2 PIN")
                .setView(input)
                .setPositiveButton(vi ? "Lưu PIN" : "Save PIN", (d, w) -> {
                    boolean ok = InstagramAppLock.setPin(activity, input.getText().toString());
                    Toast.makeText(activity, ok ? "PIN saved" : "PIN must be >= 4 digits", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static void copyToClipboard(Context ctx, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("KazeXorIG", text));
            }
        } catch (Throwable ignored) {
        }
    }
}
