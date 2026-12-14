/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteSettingsDialog.java
// Java / Android API 26+ / Flagship Aurora v6.0 Control Hub for Facebook Lite (strict isApplied gating)

package app.zaxor.extension.fblite;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGeometry;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHookHealth;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraSupportCenterDialog;
import app.zaxor.aurora.AuroraTextSafety;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;

public final class FbLiteSettingsDialog {

    private static final int FB_BLUE = 0xFF1877F2;
    private static final int FB_CYAN = 0xFF06B6D4;
    private static final int FB_INDIGO = 0xFF6366F1;

    private static final int FILTER_ALL = -1;
    private static final int FILTER_ACTIVE = -2;

    private FbLiteSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = FbLiteSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism: 14 chủ đề, Hero AGSL, Bento Dashboard & công tắc vật lý",
                        "50 bản vá Clean-Room cho Facebook Lite: Chặn quảng cáo, Ghost Chat MSYS, Kho tin chống thu hồi",
                        "Tùy chỉnh trực tiếp cỡ chữ, màng lọc đêm, trần âm lượng, bước tua video & từ khóa lọc ngay trong Hub",
                        "Kiến trúc không cần Root, an toàn Android 14/15 DCL và cô lập quyền Meta Ecosystem"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Hub: 14 themes, AGSL Hero, Bento Dashboard & physics switches",
                        "50 Clean-Room Facebook Lite patches: Protocol Ad Shield, MSYS Ghost Chat, Recalled Message Vault",
                        "Inline live tuning for font scale, bedtime dimmer, ear volume ceiling, seek step & keyword filters",
                        "100% non-root architecture, Android 14/15 DCL read-only safe & Meta Ecosystem Coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "Facebook Lite X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                FB_BLUE,
                FB_CYAN,
                FB_INDIGO,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        final boolean vi = FbLiteSettings.isVietnamese();
        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        dialog.setContentView(host);

        final int[] selectedFilter = { FILTER_ALL };
        final String[] searchQuery = { "" };
        final Runnable[] rebuildRef = new Runnable[1];

        rebuildRef[0] = () -> {
            host.removeAllViews();
            final AuroraConfig liveCfg = AuroraConfig.load(activity);
            final AuroraTokens.AuroraPalette liveP = AuroraTokens.resolve(activity, liveCfg, brand);
            host.setBackground(AuroraGraphics.makeCanvasBackground(liveP));
            if (dialog.getWindow() != null) {
                AuroraMotion.applyWindowChrome(dialog.getWindow(), liveP, liveCfg);
            }
            host.addView(buildHubContent(activity, dialog, brand, liveP, vi, selectedFilter, searchQuery, rebuildRef[0]));
        };

        rebuildRef[0].run();

        AuroraComponents.attachLiveSystemThemeObserver(activity, dialog, () -> {
            if (rebuildRef[0] != null) rebuildRef[0].run();
        });
        dialog.setOnDismissListener(d -> {
            if (onDismiss != null) onDismiss.run();
        });
        dialog.show();
    }

    private static View buildHubContent(
            final Activity activity,
            final Dialog dialog,
            final AuroraTokens.BrandSpec brand,
            final AuroraTokens.AuroraPalette p,
            final boolean vi,
            final int[] selectedFilter,
            final String[] searchQuery,
            final Runnable rebuildAll
    ) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(root, app.zaxor.aurora.AuroraI18n.getActiveLanguageMode());
        int padH = AuroraMotion.dp(activity, 16);
        AuroraGeometry.applySafeAreaInsets(
                root,
                padH,
                AuroraMotion.dp(activity, 14),
                padH,
                AuroraMotion.dp(activity, 32)
        );
        scroll.addView(root, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Top App Bar (Jewel Brand + Theme Studio + Close)
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(0, 0, 0, AuroraMotion.dp(activity, 14));

        AuroraGraphics.IconMedallionView brandMedallion =
                new AuroraGraphics.IconMedallionView(activity, AuroraGraphics.Icon.SPARKLE, p.accent, p);
        int medSize = AuroraMotion.dp(activity, 40);
        topBar.addView(brandMedallion, new LinearLayout.LayoutParams(medSize, medSize));

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(activity);
        titleView.setText("Facebook Lite X0R");
        titleView.setTextColor(p.textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        AuroraTextSafety.configureTitle(titleView, 1);
        titleCol.addView(titleView);

        TextView subtitleView = new TextView(activity);
        subtitleView.setText("Aurora v6.0 • v" + BuildConfig.BUNDLE_VERSION);
        subtitleView.setTextColor(p.textSecondary);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        subtitleView.setMaxLines(1);
        subtitleView.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(subtitleView);

        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.setMarginStart(AuroraMotion.dp(activity, 12));
        titleLp.setMarginEnd(AuroraMotion.dp(activity, 8));
        topBar.addView(titleCol, titleLp);

        FrameLayout themeBtn = AuroraComponents.makeIconButton(
                activity, p, AuroraGraphics.Icon.PALETTE, p.accentInk,
                vi ? "Chủ đề Aurora" : "Aurora Theme Studio",
                v -> AuroraThemeStudioDialog.show(activity, brand, vi, rebuildAll)
        );
        topBar.addView(themeBtn);

        FrameLayout closeBtn = AuroraComponents.makeIconButton(
                activity, p, AuroraGraphics.Icon.CLOSE, p.textSecondary,
                vi ? "Đóng" : "Close",
                v -> dialog.dismiss()
        );
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                AuroraMotion.dp(activity, 48), AuroraMotion.dp(activity, 48));
        closeLp.setMarginStart(AuroraMotion.dp(activity, 6));
        topBar.addView(closeBtn, closeLp);
        root.addView(topBar);

        // 2. Live Ambient Hero Status Card (AGSL Aurora Container + Animated Progress Meter)
        final TextView[] heroStatsRef = new TextView[1];
        final FrameLayout[] meterHostRef = new FrameLayout[1];

        AuroraGraphics.AuroraHeroContainer heroCard = new AuroraGraphics.AuroraHeroContainer(activity, p);
        LinearLayout heroInner = new LinearLayout(activity);
        heroInner.setOrientation(LinearLayout.VERTICAL);
        int heroPad = AuroraMotion.dp(activity, 16);
        heroInner.setPadding(heroPad, heroPad, heroPad, heroPad);

        LinearLayout heroTopRow = new LinearLayout(activity);
        heroTopRow.setOrientation(LinearLayout.HORIZONTAL);
        heroTopRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView heroLabel = new TextView(activity);
        heroLabel.setText(vi ? "Trạng thái bảo vệ & mô-đun" : "Protection & Module Status");
        heroLabel.setTextColor(p.textPrimary);
        heroLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        heroLabel.setTypeface(Typeface.DEFAULT_BOLD);
        heroTopRow.addView(heroLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        boolean pausedNow = FbLiteSettings.isMasterPaused();
        TextView statusPill = AuroraComponents.makeMicroPill(
                activity, p,
                pausedNow ? (vi ? "SAFE MODE" : "PAUSED") : (vi ? "HOẠT ĐỘNG" : "ACTIVE"),
                pausedNow ? p.warning : p.success,
                true
        );
        heroTopRow.addView(statusPill);
        heroInner.addView(heroTopRow);

        TextView heroStats = new TextView(activity);
        heroStats.setTextColor(p.textSecondary);
        heroStats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        heroStats.setPadding(0, AuroraMotion.dp(activity, 6), 0, AuroraMotion.dp(activity, 10));
        heroStatsRef[0] = heroStats;
        heroInner.addView(heroStats);

        FrameLayout meterHost = new FrameLayout(activity);
        meterHostRef[0] = meterHost;
        heroInner.addView(meterHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        heroCard.addView(heroInner, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = AuroraMotion.dp(activity, 14);
        root.addView(heroCard, heroLp);

        final Runnable refreshHeroStats = () -> {
            int active = FbLiteSettings.activeCount();
            int applied = Math.max(1, FbLiteSettings.appliedCount());
            float ratio = Math.min(1f, active / (float) applied);
            heroStatsRef[0].setText(
                    (vi ? "Đang bật: " : "Active: ") + active + "/" + FbLiteSettings.appliedCount()
                            + "  •  " + (vi ? "Lượt móc: " : "Hook hits: ") + AuroraHookHealth.totalHookHits()
            );
            meterHostRef[0].removeAllViews();
            meterHostRef[0].addView(AuroraComponents.makeProgressMeter(activity, p, ratio));
        };
        refreshHeroStats.run();

        // 3. 2-Column Glass Bento Quick Studio Grid (strictly isApplied-gated!)
        List<View> bentoTiles = new ArrayList<>();

        final boolean isPaused = FbLiteSettings.isMasterPaused();
        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.SHIELD,
                isPaused ? p.warning : p.success,
                vi ? "Tạm dừng mọi hook" : "Pause all hooks",
                vi ? (isPaused ? "Safe Mode: BẬT" : "Safe Mode: TẮT")
                        : (isPaused ? "Safe Mode: ON" : "Safe Mode: OFF"),
                isPaused ? "SAFE" : "LIVE",
                v -> {
                    FbLiteSettings.setMasterPaused(!FbLiteSettings.isMasterPaused());
                    rebuildAll.run();
                }
        ));

        final boolean pillOn = FbLiteSettings.isFloatingPillEnabled();
        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.BOLT,
                pillOn ? p.accent : p.textMuted,
                vi ? "Nút nổi truy cập nhanh" : "Quick-access overlay",
                vi ? (pillOn ? "Nút nổi X0R: BẬT" : "Nút nổi X0R: TẮT")
                        : (pillOn ? "Floating Pill: ON" : "Floating Pill: OFF"),
                pillOn ? "ON" : "OFF",
                v -> {
                    boolean next = !FbLiteSettings.isFloatingPillEnabled();
                    FbLiteSettings.setFloatingPillEnabled(next);
                    FbLiteRuntime.syncFloatingPill(activity);
                    rebuildAll.run();
                }
        ));

        AuroraSupportCenterDialog.registerDiagnosticsProvider(
                brand.appName,
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        return "active=" + FbLiteSettings.activeCount()
                                + "/" + FbLiteSettings.appliedCount()
                                + " paused=" + FbLiteSettings.isMasterPaused()
                                + " floatingPill=" + FbLiteSettings.isFloatingPillEnabled()
                                + " hookHits=" + AuroraHookHealth.totalHookHits();
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return "";
                    }
                });

        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.SHIELD,
                0xFF059669,
                vi ? "Báo lỗi & Hỗ trợ 3 kênh" : "3-Channel Bug Report",
                vi ? "Trung tâm Hỗ trợ" : "Support Center",
                "★",
                v -> AuroraSupportCenterDialog.show(
                        activity,
                        brand,
                        FbLiteSettings.activeCount(),
                        FbLiteSettings.appliedCount(),
                        vi ? "vi" : "en")
        ));

        final String curLang = AuroraConfig.getLanguageMode(activity);
        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.GLOBE,
                0xFF0EA5E9,
                AuroraI18n.displayLabel(curLang),
                vi ? "Ngôn ngữ (248)" : "Language (248)",
                "222+",
                v -> AuroraLanguagePickerDialog.show(activity, brand, curLang, chosen -> {
                    AuroraConfig.setLanguageMode(activity, chosen);
                    AuroraI18n.syncActiveLanguageMode(chosen);
                    rebuildAll.run();
                })
        ));

        if (FbLiteSettings.isApplied(FbLitePatchFeature.RECALLED_MESSAGE_VAULT)) {
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.CHAT,
                    0xFFF59E0B,
                    vi ? "Đọc tin đã thu hồi" : "Read recalled chats",
                    vi ? "Kho Tin Nhắn" : "Message Vault",
                    "200",
                    v -> FbLiteApexVaultAndGuardEngine.showVaultDialog(activity)
            ));
        }

        if (FbLiteSettings.isApplied(FbLitePatchFeature.AUTO_CACHE_CLEANER)) {
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.RESET,
                    0xFF10B981,
                    vi ? "Giải phóng dung lượng" : "Free temp storage",
                    vi ? "Dọn Cache Ngay" : "Clean Cache Now",
                    FbLiteSettings.getCacheLimitMb() + "MB",
                    v -> {
                        long freed = FbLiteSurfaceEngine.cleanCacheIfNeeded(activity, true);
                        long kb = Math.max(0L, freed / 1024L);
                        Toast.makeText(activity,
                                vi ? ("Đã dọn " + kb + " KB bộ nhớ đệm!") : ("Cleared " + kb + " KB of cache!"),
                                Toast.LENGTH_SHORT).show();
                    }
            ));
        }

        if (FbLiteSettings.isApplied(FbLitePatchFeature.BIOMETRIC_APP_LOCK)) {
            boolean hasPin = !FbLiteSettings.getLockPin().isEmpty();
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.LOCK,
                    0xFF38BDF8,
                    vi ? "Bảo vệ bằng mã PIN" : "Local PIN protection",
                    vi ? "Đặt Mã PIN" : "App Lock PIN",
                    hasPin ? (vi ? "ĐÃ ĐẶT" : "SET") : (vi ? "CHƯA" : "NONE"),
                    v -> showPinSetup(activity, brand, vi, rebuildAll)
            ));
        }

        if (FbLiteSettings.isApplied(FbLitePatchFeature.COLDSTART_DEV_LAB)) {
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.SLIDERS,
                    FB_INDIGO,
                    "primary_dex_features",
                    vi ? "Cờ Cold-Start Lab" : "Cold-Start Lab",
                    "LAB",
                    v -> showColdStartLab(activity, brand, vi)
            ));
        }

        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.EXPORT,
                p.accent,
                vi ? "Sao lưu / khôi phục" : "Backup / restore JSON",
                vi ? "Hồ Sơ .kxprof" : "Profile Backup",
                "JSON",
                v -> showProfileBackupSheet(activity, brand, vi, rebuildAll)
        ));

        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.PALETTE,
                0xFFEC4899,
                vi ? "14 giao diện & kính mờ" : "14 themes & glass",
                vi ? "Xưởng Giao Diện" : "Theme Studio",
                "v6",
                v -> AuroraThemeStudioDialog.show(activity, brand, vi, rebuildAll)
        ));

        addBentoGrid(activity, root, bentoTiles);

        // 4. Frosted Glass Search Bar
        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        final Runnable[] renderFeaturesRef = new Runnable[1];

        LinearLayout searchBar = AuroraComponents.makeSearchBar(
                activity,
                p,
                vi ? "Tìm trong 50 tính năng..." : "Search across 50 features...",
                searchQuery[0],
                new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                    @Override public void afterTextChanged(Editable s) {
                        searchQuery[0] = s != null ? s.toString().trim() : "";
                        if (renderFeaturesRef[0] != null) renderFeaturesRef[0].run();
                    }
                }
        );
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.topMargin = AuroraMotion.dp(activity, 14);
        searchLp.bottomMargin = AuroraMotion.dp(activity, 10);
        root.addView(searchBar, searchLp);

        // 5. Horizontal Scrollable Luminous Category Filter Chips
        final HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setGravity(Gravity.CENTER_VERTICAL);
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams chipScrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipScrollLp.bottomMargin = AuroraMotion.dp(activity, 8);
        root.addView(chipScroll, chipScrollLp);

        final Runnable[] renderChipsRef = new Runnable[1];
        renderChipsRef[0] = () -> {
            chipRow.removeAllViews();
            int totalApplied = countVisibleFeatures(null, false);
            int totalActive = countVisibleFeatures(null, true);
            addFilterChip(activity, p, chipRow,
                    (vi ? "Tất cả (" : "All (") + totalApplied + ")",
                    selectedFilter[0] == FILTER_ALL, p.accent, () -> {
                        selectedFilter[0] = FILTER_ALL;
                        renderChipsRef[0].run();
                        if (renderFeaturesRef[0] != null) renderFeaturesRef[0].run();
                    });
            addFilterChip(activity, p, chipRow,
                    (vi ? "Đang bật (" : "Active (") + totalActive + ")",
                    selectedFilter[0] == FILTER_ACTIVE, p.success, () -> {
                        selectedFilter[0] = FILTER_ACTIVE;
                        renderChipsRef[0].run();
                        if (renderFeaturesRef[0] != null) renderFeaturesRef[0].run();
                    });
            FbLitePatchFeature.Section[] sections = FbLitePatchFeature.Section.values();
            for (int i = 0; i < sections.length; i++) {
                final FbLitePatchFeature.Section sec = sections[i];
                if (sec == FbLitePatchFeature.Section.SETTINGS) continue;
                int cnt = countVisibleFeatures(sec, false);
                if (cnt == 0) continue;
                final int idx = i;
                String secLabel = (vi ? sec.titleVi : sec.titleEn) + " (" + cnt + ")";
                addFilterChip(activity, p, chipRow, secLabel,
                        selectedFilter[0] == idx, sectionAccent(sec, p), () -> {
                            selectedFilter[0] = idx;
                            renderChipsRef[0].run();
                            if (renderFeaturesRef[0] != null) renderFeaturesRef[0].run();
                        });
            }
        };

        // 6. Glass Feature Section Cards (strictly isApplied-gated + inline tuning pills)
        root.addView(listContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        renderFeaturesRef[0] = () -> {
            listContainer.removeAllViews();
            String q = searchQuery[0] != null ? searchQuery[0].toLowerCase(Locale.ROOT) : "";
            FbLitePatchFeature.Section[] sections = FbLitePatchFeature.Section.values();
            int renderedSections = 0;

            for (int i = 0; i < sections.length; i++) {
                FbLitePatchFeature.Section section = sections[i];
                if (section == FbLitePatchFeature.Section.SETTINGS) continue;
                if (selectedFilter[0] >= 0 && selectedFilter[0] != i) continue;

                List<FbLitePatchFeature> matched = new ArrayList<>();
                int activeInSection = 0;
                for (FbLitePatchFeature feat : FbLitePatchFeature.values()) {
                    if (feat.section != section) continue;
                    if (!FbLiteSettings.isApplied(feat)) continue; // Zero Dead Hub Controls invariant
                    if (feat == FbLitePatchFeature.SETTINGS_HUB) continue;
                    if (selectedFilter[0] == FILTER_ACTIVE && !FbLiteSettings.isFeatureEnabled(feat)) continue;

                    String title = vi ? feat.titleVi : feat.titleEn;
                    String desc = vi ? feat.descVi : feat.descEn;
                    if (!q.isEmpty()
                            && !title.toLowerCase(Locale.ROOT).contains(q)
                            && !desc.toLowerCase(Locale.ROOT).contains(q)
                            && !feat.id.toLowerCase(Locale.ROOT).contains(q)) {
                        continue;
                    }
                    matched.add(feat);
                    if (FbLiteSettings.isFeatureEnabled(feat)) activeInSection++;
                }

                if (matched.isEmpty()) continue;
                renderedSections++;

                int accent = sectionAccent(section, p);
                LinearLayout sectionCard = new LinearLayout(activity);
                sectionCard.setOrientation(LinearLayout.VERTICAL);
                int cPadH = AuroraMotion.dp(activity, 15);
                int cPadV = AuroraMotion.dp(activity, 13);
                sectionCard.setPadding(cPadH, cPadV, cPadH, AuroraMotion.dp(activity, 8));
                sectionCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, accent));

                // Section Header with Jewel Medallion + Active Counter Pill
                LinearLayout secHeader = new LinearLayout(activity);
                secHeader.setOrientation(LinearLayout.HORIZONTAL);
                secHeader.setGravity(Gravity.CENTER_VERTICAL);
                secHeader.setPadding(0, 0, 0, AuroraMotion.dp(activity, 6));

                AuroraGraphics.IconMedallionView secIcon =
                        new AuroraGraphics.IconMedallionView(activity, sectionIcon(section), accent, p);
                int iconSize = AuroraMotion.dp(activity, 30);
                secHeader.addView(secIcon, new LinearLayout.LayoutParams(iconSize, iconSize));

                TextView secTitle = new TextView(activity);
                secTitle.setText(vi ? section.titleVi : section.titleEn);
                secTitle.setTextColor(p.textPrimary);
                secTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                secTitle.setTypeface(Typeface.DEFAULT_BOLD);
                LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                stLp.setMarginStart(AuroraMotion.dp(activity, 10));
                secHeader.addView(secTitle, stLp);

                TextView secBadge = AuroraComponents.makeMicroPill(
                        activity, p, activeInSection + "/" + matched.size(), accent, false);
                secHeader.addView(secBadge);
                sectionCard.addView(secHeader);

                for (int idx = 0; idx < matched.size(); idx++) {
                    final FbLitePatchFeature feat = matched.get(idx);
                    if (idx > 0) {
                        View div = new View(activity);
                        div.setBackgroundColor(p.divider);
                        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, AuroraMotion.dp(activity, 0.8f)));
                        divLp.topMargin = AuroraMotion.dp(activity, 2);
                        divLp.bottomMargin = AuroraMotion.dp(activity, 2);
                        sectionCard.addView(div, divLp);
                    }

                    String title = vi ? feat.titleVi : feat.titleEn;
                    String desc = vi ? feat.descVi : feat.descEn;
                    LinearLayout row = AuroraComponents.makeSwitchRow(
                            activity, p, title, desc, FbLiteSettings.isFeatureEnabled(feat),
                            (sw, checked) -> {
                                FbLiteSettings.setFeatureEnabled(feat, checked);
                                refreshHeroStats.run();
                                renderChipsRef[0].run();
                            }
                    );
                    sectionCard.addView(row);

                    View tuningBar = buildInlineTuningBar(activity, brand, p, feat, vi, renderFeaturesRef[0]);
                    if (tuningBar != null) {
                        sectionCard.addView(tuningBar);
                    }
                }

                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.topMargin = AuroraMotion.dp(activity, 10);
                listContainer.addView(sectionCard, cardLp);
            }

            if (renderedSections == 0) {
                LinearLayout emptyCard = new LinearLayout(activity);
                emptyCard.setOrientation(LinearLayout.VERTICAL);
                emptyCard.setGravity(Gravity.CENTER);
                int pad = AuroraMotion.dp(activity, 24);
                emptyCard.setPadding(pad, pad, pad, pad);
                emptyCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));

                TextView emptyTxt = new TextView(activity);
                emptyTxt.setText(vi ? "Không tìm thấy tính năng phù hợp." : "No matching features found.");
                emptyTxt.setTextColor(p.textSecondary);
                emptyTxt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                emptyCard.addView(emptyTxt);

                LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                eLp.topMargin = AuroraMotion.dp(activity, 12);
                listContainer.addView(emptyCard, eLp);
            }
        };

        renderChipsRef[0].run();
        renderFeaturesRef[0].run();
        return scroll;
    }

    private static View buildInlineTuningBar(
            final Activity activity,
            final AuroraTokens.BrandSpec brand,
            final AuroraTokens.AuroraPalette p,
            final FbLitePatchFeature feat,
            final boolean vi,
            final Runnable refresh
    ) {
        String label = null;
        View.OnClickListener click = null;

        switch (feat) {
            case FONT_SCALE:
                label = (vi ? "Cỡ chữ: " : "Font scale: ") + FbLiteSettings.getFontScalePercent() + "%";
                click = v -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Cỡ chữ Facebook Lite (%)" : "Typography Scale (%)",
                        vi ? "Nhập giá trị từ 75 đến 140 (%)" : "Enter a value between 75 and 140 (%)",
                        "100",
                        String.valueOf(FbLiteSettings.getFontScalePercent()),
                        InputType.TYPE_CLASS_NUMBER, 3,
                        vi ? "Áp dụng" : "Apply",
                        text -> {
                            int val = parseIntSafe(text, FbLiteSettings.getFontScalePercent());
                            FbLiteSettings.setFontScalePercent(val);
                            refresh.run();
                        }
                );
                break;
            case BEDTIME_DIMMER:
                label = (vi ? "Độ tối màng lọc: " : "Dimmer level: ") + FbLiteSettings.getVeilAlphaPercent() + "%";
                click = v -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Màng lọc ban đêm (%)" : "Bedtime Dimmer (%)",
                        vi ? "Nhập mức tối từ 5 đến 70 (%)" : "Enter dim level from 5 to 70 (%)",
                        "28",
                        String.valueOf(FbLiteSettings.getVeilAlphaPercent()),
                        InputType.TYPE_CLASS_NUMBER, 2,
                        vi ? "Áp dụng" : "Apply",
                        text -> {
                            int val = parseIntSafe(text, FbLiteSettings.getVeilAlphaPercent());
                            FbLiteSettings.setVeilAlphaPercent(val);
                            refresh.run();
                        }
                );
                break;
            case EAR_VOLUME_CEILING:
                label = (vi ? "Trần âm lượng: " : "Volume ceiling: ") + FbLiteSettings.getEarCeilingPercent() + "%";
                click = v -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Trần âm lượng an toàn (%)" : "Ear Safety Volume Ceiling (%)",
                        vi ? "Nhập giới hạn từ 35 đến 100 (%)" : "Enter max volume from 35 to 100 (%)",
                        "75",
                        String.valueOf(FbLiteSettings.getEarCeilingPercent()),
                        InputType.TYPE_CLASS_NUMBER, 3,
                        vi ? "Áp dụng" : "Apply",
                        text -> {
                            int val = parseIntSafe(text, FbLiteSettings.getEarCeilingPercent());
                            FbLiteSettings.setEarCeilingPercent(val);
                            refresh.run();
                        }
                );
                break;
            case REELS_DOUBLE_TAP_SEEK:
                label = (vi ? "Bước tua: " : "Seek step: ") + FbLiteSettings.getSeekStepSeconds() + "s";
                click = v -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Bước tua nhanh (giây)" : "Double-Tap Seek Step (sec)",
                        vi ? "Nhập số giây tua từ 5 đến 30s" : "Enter seek step from 5 to 30 seconds",
                        "10",
                        String.valueOf(FbLiteSettings.getSeekStepSeconds()),
                        InputType.TYPE_CLASS_NUMBER, 2,
                        vi ? "Áp dụng" : "Apply",
                        text -> {
                            int val = parseIntSafe(text, FbLiteSettings.getSeekStepSeconds());
                            FbLiteSettings.setSeekStepSeconds(val);
                            refresh.run();
                        }
                );
                break;
            case DOOMSCROLL_GUARD:
                label = (vi ? "Giới hạn tập trung: " : "Focus limit: ") + FbLiteSettings.getFocusLimitMinutes() + (vi ? " phút" : " min");
                click = v -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Giới hạn thời gian lướt (phút)" : "Focus Break Limit (min)",
                        vi ? "Nhập số phút từ 5 đến 240" : "Enter minutes from 5 to 240",
                        "30",
                        String.valueOf(FbLiteSettings.getFocusLimitMinutes()),
                        InputType.TYPE_CLASS_NUMBER, 3,
                        vi ? "Áp dụng" : "Apply",
                        text -> {
                            int val = parseIntSafe(text, FbLiteSettings.getFocusLimitMinutes());
                            FbLiteSettings.setFocusLimitMinutes(val);
                            refresh.run();
                        }
                );
                break;
            case AUTO_CACHE_CLEANER:
                label = (vi ? "Ngưỡng dọn tự động: " : "Auto-clean threshold: ") + FbLiteSettings.getCacheLimitMb() + " MB";
                click = v -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Ngưỡng dọn bộ nhớ đệm (MB)" : "Auto Cache Limit (MB)",
                        vi ? "Nhập ngưỡng từ 30 đến 1024 MB" : "Enter threshold from 30 to 1024 MB",
                        "150",
                        String.valueOf(FbLiteSettings.getCacheLimitMb()),
                        InputType.TYPE_CLASS_NUMBER, 4,
                        vi ? "Áp dụng" : "Apply",
                        text -> {
                            int val = parseIntSafe(text, FbLiteSettings.getCacheLimitMb());
                            FbLiteSettings.setCacheLimitMb(val);
                            refresh.run();
                        }
                );
                break;
            case KEYWORD_FILTER:
                String kw = FbLiteSettings.getFilterKeywords();
                label = (vi ? "Từ khóa: " : "Keywords: ") + (kw.isEmpty() ? (vi ? "Chưa đặt" : "None") : kw);
                click = v -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Bộ lọc từ khóa (phân cách bằng dấu phẩy)" : "Keyword Filter (comma-separated)",
                        vi ? "Ví dụ: quảng cáo, giveaway, crypto" : "Example: sponsored, giveaway, crypto",
                        "sponsored, giveaway",
                        kw,
                        InputType.TYPE_CLASS_TEXT, 256,
                        vi ? "Lưu" : "Save",
                        text -> {
                            FbLiteSettings.setFilterKeywords(text);
                            refresh.run();
                        }
                );
                break;
            case NAVBAR_DECLUTTER:
                String tabs = FbLiteSettings.getHiddenTabsCsv();
                label = (vi ? "Tab ẩn: " : "Hidden tabs: ") + (tabs.isEmpty() ? (vi ? "Không" : "None") : tabs);
                click = v -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Ẩn tab thanh điều hướng" : "Hidden Navigation Tabs",
                        vi ? "Phân cách bằng dấu phẩy (reels, marketplace, video)" : "Comma-separated (reels, marketplace, video)",
                        "marketplace,reels,video",
                        tabs,
                        InputType.TYPE_CLASS_TEXT, 128,
                        vi ? "Lưu" : "Save",
                        text -> {
                            FbLiteSettings.setHiddenTabsCsv(text);
                            refresh.run();
                        }
                );
                break;
            default:
                return null;
        }

        LinearLayout wrap = new LinearLayout(activity);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        wrap.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));

        TextView pill = AuroraComponents.makeChip(activity, p, label, false, p.accent, click);
        pill.setMinHeight(AuroraMotion.dp(activity, 36));
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pill.setPadding(AuroraMotion.dp(activity, 12), AuroraMotion.dp(activity, 6),
                AuroraMotion.dp(activity, 12), AuroraMotion.dp(activity, 6));
        wrap.addView(pill);
        return wrap;
    }

    private static void addBentoGrid(Context ctx, LinearLayout parent, List<View> tiles) {
        int gap = AuroraMotion.dp(ctx, 10);
        for (int i = 0; i < tiles.size(); i += 2) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) rLp.topMargin = gap;

            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            leftLp.setMarginEnd(gap / 2);
            row.addView(tiles.get(i), leftLp);

            if (i + 1 < tiles.size()) {
                LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                rightLp.setMarginStart(gap / 2);
                row.addView(tiles.get(i + 1), rightLp);
            } else {
                View spacer = new View(ctx);
                LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(0, 1, 1f);
                spLp.setMarginStart(gap / 2);
                row.addView(spacer, spLp);
            }
            parent.addView(row, rLp);
        }
    }

    private static void addFilterChip(
            Context ctx,
            AuroraTokens.AuroraPalette p,
            LinearLayout row,
            String label,
            boolean selected,
            int accent,
            Runnable onClick
    ) {
        TextView chip = AuroraComponents.makeChip(ctx, p, label, selected, accent, v -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(AuroraMotion.dp(ctx, 8));
        row.addView(chip, lp);
    }

    private static int countVisibleFeatures(FbLitePatchFeature.Section section, boolean activeOnly) {
        int count = 0;
        for (FbLitePatchFeature f : FbLitePatchFeature.values()) {
            if (f == FbLitePatchFeature.SETTINGS_HUB) continue;
            if (!FbLiteSettings.isApplied(f)) continue;
            if (section != null && f.section != section) continue;
            if (activeOnly && !FbLiteSettings.isFeatureEnabled(f)) continue;
            count++;
        }
        return count;
    }

    private static AuroraGraphics.Icon sectionIcon(FbLitePatchFeature.Section s) {
        switch (s) {
            case PRIVACY: return AuroraGraphics.Icon.SHIELD;
            case FEED_ADS: return AuroraGraphics.Icon.SPARKLE;
            case APPEARANCE: return AuroraGraphics.Icon.PALETTE;
            case MEDIA_UX: return AuroraGraphics.Icon.VIDEO;
            case SECURITY: return AuroraGraphics.Icon.LOCK;
            case SETUP: return AuroraGraphics.Icon.LAYERS;
            default: return AuroraGraphics.Icon.SLIDERS;
        }
    }

    private static int sectionAccent(FbLitePatchFeature.Section s, AuroraTokens.AuroraPalette p) {
        switch (s) {
            case PRIVACY: return 0xFF10B981;
            case FEED_ADS: return FB_BLUE;
            case APPEARANCE: return 0xFFEC4899;
            case MEDIA_UX: return 0xFF06B6D4;
            case SECURITY: return 0xFFF59E0B;
            case SETUP: return 0xFF8B5CF6;
            default: return p.accent;
        }
    }

    private static void showProfileBackupSheet(
            final Activity activity,
            final AuroraTokens.BrandSpec brand,
            final boolean vi,
            final Runnable rebuildAll
    ) {
        String preview = FbLiteSettings.exportProfileJson();
        AuroraComponents.showGlassMessageModal(
                activity,
                brand,
                vi ? "Sao lưu & Khôi phục Hồ sơ" : "Profile Backup & Restore",
                vi ? "Xuất JSON ra bộ nhớ tạm hoặc dán JSON để khôi phục ngay." : "Copy profile JSON or paste a saved backup to restore.",
                preview,
                true,
                vi ? "Sao chép JSON" : "Copy JSON",
                () -> copyToClipboard(activity, "Facebook Lite X0R Profile", preview,
                        vi ? "Đã sao chép cấu hình .kxprof!" : "Profile JSON copied to clipboard!"),
                vi ? "Nhập JSON" : "Import JSON",
                () -> AuroraComponents.showGlassInputModal(
                        activity, brand,
                        vi ? "Nhập cấu hình JSON" : "Import Profile JSON",
                        vi ? "Dán nội dung hồ sơ .kxprof đã sao lưu" : "Paste your saved .kxprof JSON payload",
                        "{ \"app\": \"com.facebook.lite\", ... }",
                        "",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                        16384,
                        vi ? "Khôi phục" : "Restore",
                        raw -> {
                            boolean ok = FbLiteSettings.importProfileJson(raw);
                            Toast.makeText(activity,
                                    ok ? (vi ? "Đã khôi phục cấu hình thành công!" : "Profile restored successfully!")
                                            : (vi ? "JSON không hợp lệ!" : "Invalid profile JSON!"),
                                    Toast.LENGTH_SHORT).show();
                            if (ok) rebuildAll.run();
                        }
                ),
                vi ? "Đóng" : "Close",
                null
        );
    }

    private static void showColdStartLab(Activity activity, AuroraTokens.BrandSpec brand, boolean vi) {
        try {
            SharedPreferences sp = activity.getSharedPreferences("primary_dex_features", Context.MODE_PRIVATE);
            Map<String, ?> all = sp.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append(vi ? "• Tổng số cờ: " : "• Total flags: ").append(all.size()).append("\n");
            sb.append(vi ? "• Lượt móc Hook: " : "• Hook hits: ").append(AuroraHookHealth.totalHookHits()).append("\n\n");
            for (Map.Entry<String, ?> e : all.entrySet()) {
                sb.append("• ").append(e.getKey()).append(": ").append(e.getValue()).append("\n");
            }
            if (all.isEmpty()) {
                sb.append(vi ? "(Chưa có cờ khởi động nào được ghi)" : "(No cold-start flags persisted yet)");
            }
            AuroraComponents.showGlassMessageModal(
                    activity, brand,
                    vi ? "Phòng thí nghiệm Cold-Start" : "Cold-Start Developer Lab",
                    "primary_dex_features",
                    sb.toString(),
                    true,
                    "OK", null,
                    vi ? "Sao chép" : "Copy",
                    () -> copyToClipboard(activity, "Cold-Start Flags", sb.toString(),
                            vi ? "Đã sao chép danh sách cờ!" : "Flags copied!"),
                    null, null
            );
        } catch (Throwable ignored) {
        }
    }

    private static void showPinSetup(
            final Activity activity,
            final AuroraTokens.BrandSpec brand,
            final boolean vi,
            final Runnable rebuildAll
    ) {
        AuroraComponents.showGlassInputModal(
                activity, brand,
                vi ? "Thiết lập mã PIN khóa ứng dụng" : "Configure App Lock PIN",
                vi ? "Để trống và bấm Lưu nếu muốn gỡ mã PIN" : "Leave empty and tap Save to remove PIN",
                vi ? "Nhập mã PIN..." : "Enter numeric PIN...",
                "",
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD,
                12,
                vi ? "Lưu PIN" : "Save PIN",
                val -> {
                    String trimmed = val != null ? val.trim() : "";
                    FbLiteSettings.setLockPin(trimmed);
                    Toast.makeText(activity,
                            trimmed.isEmpty() ? (vi ? "Đã xóa mã PIN" : "PIN cleared")
                                    : (vi ? "Đã lưu mã PIN" : "PIN saved"),
                            Toast.LENGTH_SHORT).show();
                    rebuildAll.run();
                }
        );
    }

    private static int parseIntSafe(String raw, int fallback) {
        if (raw == null) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void copyToClipboard(Context ctx, String label, String text, String toast) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
                Toast.makeText(ctx, toast, Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }
}
