/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettingsDialog.java
// Java / Android API 26+ / Aurora v6.0 Spatial Glass Control Hub for Locket 2.6.0

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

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

public final class LocketSettingsDialog {

    private static final int LOCKET_GOLD = 0xFFFFB800;
    private static final int LOCKET_AMBER = 0xFFFF7A00;
    private static final int LOCKET_CORAL = 0xFFF43F5E;

    private LocketSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = LocketSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "KazeXor cho Locket 2.6.2 và 2.6.0 trên Android",
                        "Giao diện Aurora v6.0 Glassmorphism: 222+ ngôn ngữ, Trung tâm Hỗ trợ & công tắc sống",
                        "Lưới máy ảnh, chất lượng JPEG, mẫu chú thích và giờ yên lặng",
                        "Hoạt động 100% không cần Root, nút nổi X0R mặc định TẮT và ẩn hoàn toàn mô-đun chưa vá"
                }
                : new String[]{
                        "KazeXor for Locket 2.6.2 and 2.6.0 on Android",
                        "Aurora v6.0 Glassmorphism Hub: 222+ languages, Support Center & live toggles",
                        "Camera grid, JPEG quality, caption templates and quiet hours",
                        "100% non-root, opt-in floating pill (default OFF), strict isApplied-gated controls"
                };
        return new AuroraTokens.BrandSpec(
                "Locket X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                LOCKET_GOLD,
                LOCKET_AMBER,
                LOCKET_CORAL,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        AuroraI18n.syncActiveLanguageMode(AuroraConfig.getLanguageMode(activity));
        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        dialog.setContentView(host);

        final String[] searchQuery = { "" };
        final Runnable[] rebuildRef = new Runnable[1];

        rebuildRef[0] = () -> {
            host.removeAllViews();
            final boolean vi = LocketSettings.isVietnamese();
            final AuroraConfig liveCfg = AuroraConfig.load(activity);
            final AuroraTokens.AuroraPalette liveP = AuroraTokens.resolve(activity, liveCfg, brand);
            host.setBackground(AuroraGraphics.makeCanvasBackground(liveP));
            if (dialog.getWindow() != null) {
                AuroraMotion.applyWindowChrome(dialog.getWindow(), liveP, liveCfg);
                // The fullscreen dialog owns a separate Android window.
                LocketRuntime.applyWindowPreferences(activity, dialog.getWindow());
            }
            host.addView(buildHubContent(activity, dialog, brand, liveP, vi, searchQuery, rebuildRef[0]));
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
            final String[] searchQuery,
            final Runnable rebuildAll
    ) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(root, AuroraI18n.getActiveLanguageMode());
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

        // 1. Top App Bar
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(0, 0, 0, AuroraMotion.dp(activity, 14));

        AuroraGraphics.IconMedallionView medallion =
                new AuroraGraphics.IconMedallionView(activity, AuroraGraphics.Icon.SPARKLE, p.accent, p);
        int medSize = AuroraMotion.dp(activity, 40);
        topBar.addView(medallion, new LinearLayout.LayoutParams(medSize, medSize));

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(activity);
        titleView.setText("Locket X0R");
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

        topBar.addView(AuroraComponents.makeIconButton(
                activity, p, AuroraGraphics.Icon.PALETTE, p.accentInk,
                vi ? "Chủ đề Aurora" : "Aurora Theme Studio",
                v -> AuroraThemeStudioDialog.show(activity, brand, vi, rebuildAll)
        ));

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

        // 2. Hero Status Card
        AuroraGraphics.AuroraHeroContainer heroCard = new AuroraGraphics.AuroraHeroContainer(activity, p);
        LinearLayout heroInner = new LinearLayout(activity);
        heroInner.setOrientation(LinearLayout.VERTICAL);
        int heroPad = AuroraMotion.dp(activity, 16);
        heroInner.setPadding(heroPad, heroPad, heroPad, heroPad);

        LinearLayout heroTop = new LinearLayout(activity);
        heroTop.setOrientation(LinearLayout.HORIZONTAL);
        heroTop.setGravity(Gravity.CENTER_VERTICAL);

        TextView heroTitle = new TextView(activity);
        heroTitle.setText(vi ? "Trạng thái mô-đun Locket" : "Locket Module Status");
        heroTitle.setTextColor(p.textPrimary);
        heroTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        heroTitle.setTypeface(Typeface.DEFAULT_BOLD);
        heroTop.addView(heroTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        boolean pausedNow = LocketSettings.isMasterPaused();
        heroTop.addView(AuroraComponents.makeMicroPill(
                activity, p,
                pausedNow ? (vi ? "SAFE MODE" : "PAUSED") : (vi ? "HOẠT ĐỘNG" : "ACTIVE"),
                pausedNow ? p.warning : p.success,
                true
        ));
        heroInner.addView(heroTop);

        TextView heroStats = new TextView(activity);
        int active = LocketSettings.activeCount();
        int applied = LocketSettings.liveControlCount();
        heroStats.setText(vi
                ? (active + "/" + applied + " tính năng đang bật • " + AuroraHookHealth.totalHookHits() + " lượt hook")
                : (active + "/" + applied + " modules active • " + AuroraHookHealth.totalHookHits() + " hook hits"));
        heroStats.setTextColor(p.textSecondary);
        heroStats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        heroStats.setPadding(0, AuroraMotion.dp(activity, 6), 0, 0);
        heroInner.addView(heroStats);

        heroCard.addView(heroInner, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        heroLp.bottomMargin = AuroraMotion.dp(activity, 12);
        root.addView(heroCard, heroLp);

        // 3. Support Diagnostics Registration
        AuroraSupportCenterDialog.registerDiagnosticsProvider(
                brand.appName,
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        return "active=" + LocketSettings.activeCount()
                                + "/" + LocketSettings.liveControlCount()
                                + " paused=" + LocketSettings.isMasterPaused()
                                + " floatingPill=" + LocketSettings.isFloatingPillEnabled()
                                + " hookHits=" + AuroraHookHealth.totalHookHits();
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return "";
                    }
                });

        // 4. Bento Quick Tiles
        List<View> bentoTiles = new ArrayList<>();

        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.SHIELD,
                pausedNow ? p.warning : p.success,
                vi ? "Tạm dừng mọi bản vá" : "Pause all patches",
                vi ? "Chế độ An toàn" : "Safe Mode",
                pausedNow ? "ON" : "OFF",
                v -> {
                    LocketSettings.setMasterPaused(!LocketSettings.isMasterPaused());
                    LocketRuntime.applyWindowPreferences(activity);
                    LocketViewfinderOverlay.syncForActivity(activity);
                    rebuildAll.run();
                }
        ));

        boolean pillOn = LocketSettings.isFloatingPillEnabled();
        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.SPARKLE,
                p.accent,
                vi ? "Nút nổi truy cập nhanh" : "Quick-access pill",
                vi ? (pillOn ? "Nút nổi X0R: BẬT" : "Nút nổi X0R: TẮT")
                        : (pillOn ? "Floating Pill: ON" : "Floating Pill: OFF"),
                pillOn ? "ON" : "OFF",
                v -> {
                    LocketSettings.setFloatingPillEnabled(!LocketSettings.isFloatingPillEnabled());
                    LocketRuntime.syncFloatingPill(activity);
                    rebuildAll.run();
                }
        ));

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
                        LocketSettings.activeCount(),
                        LocketSettings.liveControlCount(),
                        vi ? "vi" : "en")
        ));

        final String curLang = AuroraConfig.getLanguageMode(activity);
        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.GLOBE,
                0xFF0EA5E9,
                AuroraI18n.displayLabel(curLang),
                vi ? "Ngôn ngữ (222+)" : "Language (222+)",
                "222+",
                v -> AuroraLanguagePickerDialog.show(activity, brand, curLang, chosen -> {
                    AuroraConfig.setLanguageMode(activity, chosen);
                    AuroraI18n.syncActiveLanguageMode(chosen);
                    rebuildAll.run();
                })
        ));

        if (LocketSettings.isApplied(LocketPatchFeature.APP_LOCK)) {
            boolean hasPin = !LocketSettings.getLockPin().isEmpty();
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.LOCK,
                    0xFF38BDF8,
                    hasPin ? (vi ? "Đã đặt mã PIN" : "PIN configured") : (vi ? "Chưa đặt mã PIN" : "No PIN set"),
                    vi ? "Khóa PIN Locket" : "Locket Lock PIN",
                    hasPin ? "PIN" : "OFF",
                    v -> LocketAppLock.promptSetPin(activity, rebuildAll)
            ));
        }

        if (LocketSettings.isApplied(LocketPatchFeature.AUTOPLAY_STORAGE)) {
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.RESET,
                    0xFF10B981,
                    vi ? "Giải phóng dung lượng" : "Free temp cache",
                    vi ? "Dọn Cache Ngay" : "Clean Cache Now",
                    "CLEAN",
                    v -> {
                        long kb = Math.max(0L, LocketRuntime.cleanCacheNow(activity) / 1024L);
                        Toast.makeText(activity,
                                vi ? ("Đã dọn " + kb + " KB bộ nhớ đệm!") : ("Cleared " + kb + " KB of cache!"),
                                Toast.LENGTH_SHORT).show();
                    }
            ));
        }

        if (LocketSettings.hasProTuning()) {
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.SLIDERS,
                    0xFFF59E0B,
                    vi ? "Tùy chọn đã cài" : "Installed options",
                    vi ? "Tinh chỉnh Pro" : "Pro Tuning Lab",
                    LocketSettings.isApplied(LocketPatchFeature.HQ_MEDIA)
                            ? LocketSettings.getJpegQualityPct() + "%" : "›",
                    v -> LocketStudioSheets.showProTuningDialog(activity, rebuildAll)
            ));
        }

        if (LocketSettings.isApplied(LocketPatchFeature.FLAG_LAB)) {
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.BOLT,
                    0xFFEC4899,
                    vi ? "Tùy chọn giao diện" : "Display settings",
                    vi ? "9 tùy chọn thử nghiệm" : "Live Flag Lab",
                    String.valueOf(LocketSettings.getRemoteFlagOverrides().keySet().stream().filter(LocketSettings::supportsUiFlag).count()),
                    v -> LocketStudioSheets.showFlagLabDialog(activity)
            ));
        }

        if (LocketSettings.isActive(LocketPatchFeature.CLEAN_SAVE)) {
            bentoTiles.add(AuroraComponents.makeBentoTile(activity, p, AuroraGraphics.Icon.RESET, p.accent,
                    vi ? "Ảnh và video từ ZIP" : "Photos and videos from ZIP", vi ? "Lưu hàng loạt" : "Bulk save",
                    "›", v -> activity.startActivity(new android.content.Intent(activity, LocketArchiveActivity.class))));
        }
        if (LocketStudioActivity.available()) {
            bentoTiles.add(AuroraComponents.makeBentoTile(activity, p, AuroraGraphics.Icon.SLIDERS, p.accent,
                    vi ? "Chỉnh bản sao" : "Edit a copy", vi ? "Phòng ảnh" : "Photo studio",
                    "›", v -> activity.startActivity(new android.content.Intent(activity, LocketStudioActivity.class))));
        }
        if (LocketSettings.isActive(LocketPatchFeature.QUICK_REACTIONS)) {
            bentoTiles.add(AuroraComponents.makeBentoTile(activity, p, AuroraGraphics.Icon.CHAT, p.accent,
                    LocketSettings.getQuickReactions().replace(",", " "), vi ? "Biểu cảm" : "Reactions",
                    "›", v -> LocketStudioSheets.editReactions(activity, rebuildAll)));
        }
        boolean captions = LocketSettings.isActive(LocketPatchFeature.CAPTION_PACKS);
        boolean stamps = LocketSettings.isActive(LocketPatchFeature.TIMESTAMPS_COPY);
        if (captions || stamps) {
            bentoTiles.add(AuroraComponents.makeBentoTile(
                    activity, p,
                    AuroraGraphics.Icon.CHAT,
                    0xFF06B6D4,
                    captions && stamps ? (vi ? "Mẫu chú thích & giờ HH:mm:ss" : "Captions & HH:mm:ss stamp")
                            : (vi ? "Sao chép" : "Copy"),
                    captions ? (vi ? "Kho chú thích" : "Caption Packs") : "HH:mm:ss",
                    "COPY",
                    v -> LocketStudioSheets.showCaptionPacksDialog(activity)
            ));
        }

        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.IMPORT,
                0xFF6366F1,
                vi ? "Khôi phục từ JSON .kxprof" : "Restore from .kxprof JSON",
                vi ? "Nhập Cấu Hình" : "Import Profile",
                "JSON",
                v -> LocketStudioSheets.showImportProfileDialog(activity, rebuildAll)
        ));

        bentoTiles.add(AuroraComponents.makeBentoTile(
                activity, p,
                AuroraGraphics.Icon.EXPORT,
                0xFF8B5CF6,
                vi ? "Sao chép cấu hình .kxprof" : "Copy .kxprof profile JSON",
                vi ? "Sao lưu Cấu hình" : "Backup Profile",
                "JSON",
                v -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("locket_kxprof", LocketSettings.exportProfileJson()));
                            Toast.makeText(activity,
                                    vi ? "Đã sao chép cấu hình .kxprof vào bộ nhớ tạm!" : "Copied .kxprof profile to clipboard!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {
                    }
                }
        ));

        // Render Bento grid 2 columns
        for (int i = 0; i < bentoTiles.size(); i += 2) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            leftLp.setMarginEnd(AuroraMotion.dp(activity, 5));
            row.addView(bentoTiles.get(i), leftLp);
            if (i + 1 < bentoTiles.size()) {
                LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                rightLp.setMarginStart(AuroraMotion.dp(activity, 5));
                row.addView(bentoTiles.get(i + 1), rightLp);
            } else {
                row.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = AuroraMotion.dp(activity, 10);
            root.addView(row, rowLp);
        }

        // 5. Cross-Language Search Box
        EditText searchInput = new EditText(activity);
        searchInput.setHint(vi ? "Tìm tính năng Locket (đa ngôn ngữ)..." : "Search Locket modules (any language)...");
        searchInput.setText(searchQuery[0]);
        searchInput.setTextColor(p.textPrimary);
        searchInput.setHintTextColor(p.textSecondary);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        searchInput.setSingleLine(true);
        int sp = AuroraMotion.dp(activity, 12);
        searchInput.setPadding(sp, sp, sp, sp);
        searchInput.setBackground(makeSurfaceCard(p, AuroraMotion.dp(activity, 14)));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.bottomMargin = AuroraMotion.dp(activity, 12);
        root.addView(searchInput, searchLp);

        final LinearLayout listHost = new LinearLayout(activity);
        listHost.setOrientation(LinearLayout.VERTICAL);
        root.addView(listHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Runnable renderList = () -> renderFeatureList(activity, listHost, p, vi, searchQuery[0], rebuildAll);
        renderList.run();

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery[0] = s != null ? s.toString() : "";
                renderList.run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return scroll;
    }

    private static void renderFeatureList(
            final Activity activity,
            final LinearLayout listHost,
            final AuroraTokens.AuroraPalette p,
            final boolean vi,
            final String query,
            final Runnable rebuildAll
    ) {
        listHost.removeAllViews();
        for (LocketPatchFeature.Section section : LocketPatchFeature.Section.values()) {
            List<LocketPatchFeature> matching = new ArrayList<>();
            for (LocketPatchFeature f : LocketPatchFeature.values()) {
                if (f.section != section) continue;
                if (!LocketSettings.hasLiveControl(f)) continue; // Strict Zero Dead Hub Controls
                if (!f.matchesQuery(query)) continue;
                matching.add(f);
            }
            if (matching.isEmpty()) continue;

            TextView header = new TextView(activity);
            header.setText(section.getLocalizedTitle());
            header.setTextColor(p.accent);
            header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            header.setTypeface(Typeface.DEFAULT_BOLD);
            header.setPadding(AuroraMotion.dp(activity, 4), AuroraMotion.dp(activity, 8), 0, AuroraMotion.dp(activity, 6));
            listHost.addView(header);

            for (final LocketPatchFeature f : matching) {
                boolean enabled = LocketSettings.isEnabled(f);
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                int cp = AuroraMotion.dp(activity, 13);
                card.setPadding(cp, cp, cp, cp);
                card.setBackground(makeSurfaceCard(p, AuroraMotion.dp(activity, 14)));

                LinearLayout textCol = new LinearLayout(activity);
                textCol.setOrientation(LinearLayout.VERTICAL);

                TextView t = new TextView(activity);
                t.setText(f.getTitle());
                t.setTextColor(p.textPrimary);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                textCol.addView(t);

                TextView d = new TextView(activity);
                d.setText(f.getDescription());
                d.setTextColor(p.textSecondary);
                d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                d.setPadding(0, AuroraMotion.dp(activity, 3), 0, 0);
                textCol.addView(d);

                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                tLp.setMarginEnd(AuroraMotion.dp(activity, 10));
                card.addView(textCol, tLp);

                TextView badge = AuroraComponents.makeMicroPill(
                        activity, p,
                        enabled ? (vi ? "BẬT" : "ON") : (vi ? "TẮT" : "OFF"),
                        enabled ? p.success : p.textSecondary,
                        enabled
                );
                card.addView(badge);

                card.setOnClickListener(v -> {
                    if (f == LocketPatchFeature.APP_LOCK && !LocketSettings.isEnabled(f)
                            && LocketSettings.getLockPin().isEmpty()) {
                        LocketAppLock.promptSetPin(activity, rebuildAll);
                        return;
                    }
                    LocketSettings.setEnabled(f, !LocketSettings.isEnabled(f));
                    LocketRuntime.applyWindowPreferences(activity);
                    LocketViewfinderOverlay.syncForActivity(activity);
                    rebuildAll.run();
                });

                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.bottomMargin = AuroraMotion.dp(activity, 8);
                listHost.addView(card, cardLp);
            }
        }
    }

    private static android.graphics.drawable.GradientDrawable makeSurfaceCard(
            AuroraTokens.AuroraPalette p, int radiusPx) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(p.cardFill);
        bg.setCornerRadius(radiusPx);
        bg.setStroke(1, p.cardBorder);
        return bg;
    }
}
