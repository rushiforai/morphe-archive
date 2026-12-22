/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettingsDialog.java
// Java / Android API 26+ / Bilingual (VI/EN) Aurora X0R v2 Pinwheel Prism Control Hub for Photos X0R

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class PhotosSettingsDialog extends Dialog {

    private static final int ACCENT_BLUE = Color.parseColor("#4285F4");
    private static final int ACCENT_GREEN = Color.parseColor("#34A853");
    private static final int ACCENT_AMBER = Color.parseColor("#FBBC04");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout featureListContainer;
    private LinearLayout heroHolder;
    private FrameLayout studioDeckHolder;
    private FrameLayout chipStripHolder;
    private EditText searchInput;

    private String searchQuery = "";
    private String activeFilter = "ALL";
    private String activeStudioTab = "FEATURED";

    public PhotosSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    static AuroraTokens.BrandSpec brandSpecFor(Activity activity) {
        return new AuroraTokens.BrandSpec(
                "Photos Aurora",
                "Next-Gen Gallery, EXIF & Privacy Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(activity),
                ACCENT_BLUE,
                ACCENT_GREEN,
                ACCENT_AMBER,
                "https://github.com/K4Z3X0R/kazexor-patches",
                new String[]{
                        "Aurora v5.0 Spatial Glass UI (14 Themes, API 31+ Backdrop Blur, Kinetic Spring Sheets, Dual ON/OFF Explanations, 222+ Languages, 17 RTL & Adaptive 120Hz)",
                        "35 consolidated non-root Studio & Feature patches (56 live controls) for Google Photos 8.3.0: Auto Pixel XL 4K Profile Engine (Media3/ExoPlayer isolation), 3-Layer Play Protect Guard, Smart Backup Grace Window, Quick Share Profiles, Filename-to-EXIF Restorer, Immich/WebDAV NAS Bridge, Screenshot Auto-Expiry, Restore Creations Archive, Proactive AI & MDD Prefetcher, Floating Pill Dock & Story Typography, External SD & USB OTG Bridge, Pro AI Video Boost & Relighting, Local Face Clustering, RAW Retention & Locked Folder Guard, Storage Hygiene, Timeline Filter v2, MX Viewer Gestures, Live EXIF HUD, 6 Vector Icons & App Lock",
                        "Built on MorpheApp patcher framework \u2022 KazeXor Patches (GPL-3.0)"
                }
        );
    }

    private AuroraTokens.BrandSpec photosBrandSpec() {
        return brandSpecFor(host);
    }

    private boolean isViUi() {
        return PhotosI18n.isVietnamese();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, photosBrandSpec());
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            PhotosAppLock.secureDialog(this);
        }
        rootContainer = new LinearLayout(host);
        rootContainer.setOrientation(LinearLayout.VERTICAL);
        AuroraMotion.applySafeSystemBarInsets(rootContainer, 0, 0, 0, 680);
        setContentView(rootContainer);
        rebuildUi();
    }

    public void rebuildUi() {
        if (rootContainer == null) return;
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, photosBrandSpec());
        AuroraComponents.registerSecureHost(host, PhotosAppLock.isRecentsShieldRequired());
        Window w = getWindow();
        if (w != null) {
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            PhotosAppLock.secureDialog(this);
        }
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(PhotosSettings.getLanguage())) {
                PhotosSettings.setLanguage(globalLang);
            }
        } else {
            String appLang = PhotosSettings.getLanguage();
            if (!app.zaxor.aurora.AuroraI18n.LANG_AUTO.equals(appLang)) {
                AuroraConfig.setLanguageMode(host, appLang);
            }
        }
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(rootContainer,
                app.zaxor.aurora.AuroraI18n.resolveForAurora(host, PhotosI18n.isVietnamese()));
        rootContainer.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        rootContainer.removeAllViews();

        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(14);
        body.setPadding(pad, dp(10), pad, dp(52));
        scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        heroHolder = new LinearLayout(host);
        heroHolder.setOrientation(LinearLayout.VERTICAL);
        rebuildHeroDashboard();
        LinearLayout.LayoutParams hhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hhLp.bottomMargin = dp(10);
        body.addView(heroHolder, hhLp);

        body.addView(buildCloudMediaCounterCard());

        if (PhotosLogger.isSafeModeActive()) {
            body.addView(buildSafeModeBanner());
        }

        final int expireDays = PhotosSettings.getScreenshotExpireDays();
        if (expireDays > 0 && PhotosSettings.isFeatureActive(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER)) {
            final FrameLayout expireBannerHolder = new FrameLayout(host);
            body.addView(expireBannerHolder, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
            Thread t = new Thread(() -> {
                final int expiredCount = PhotosStorageHygieneEngine.countExpiredScreenshotsFast(appCtx, expireDays);
                if (expiredCount <= 0) return;
                host.runOnUiThread(() -> {
                    if (host.isFinishing() || host.isDestroyed() || !isShowing()) return;
                    expireBannerHolder.removeAllViews();
                    LinearLayout card = makeCard(aurora.warning, 0);
                    TextView msg = new TextView(host);
                    msg.setText(PhotosI18n.t(
                            "Auto-Expire Screenshots: " + expiredCount + " screenshot(s) older than " + expireDays + "d ready to review.",
                            "Ảnh màn hình quá hạn: " + expiredCount + " ảnh cũ hơn " + expireDays + " ngày sẵn sàng xem & dọn."));
                    msg.setTextColor(aurora.textPrimary);
                    msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
                    card.addView(msg);
                    TextView reviewBtn = AuroraComponents.makeButton(host, aurora,
                            PhotosI18n.t("Review & Trash", "Xem & Đẩy Thùng rác"), 1,
                            v -> PhotosStorageHygieneEngine.openExpiredScreenshotsReviewAsync(host, expireDays));
                    LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    blp.topMargin = dp(8);
                    card.addView(reviewBtn, blp);
                    expireBannerHolder.addView(card);
                });
            }, "PhotosX0R-ExpireBanner");
            t.setDaemon(true);
            t.start();
        }

        body.addView(buildMasterPauseCard());
        body.addView(buildSectionLabel(PhotosI18n.hub("command_studios")));
        studioDeckHolder = new FrameLayout(host);
        refreshStudioDeck(false);
        body.addView(studioDeckHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(buildSearchBar());

        chipStripHolder = new FrameLayout(host);
        refreshCategoryChips();
        body.addView(chipStripHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        featureListContainer = new LinearLayout(host);
        featureListContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(featureListContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        renderFeatureList();

        rootContainer.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        PhotosWindowController.applyNightDimmerToDialog(host, this);
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        AuroraTokens.BrandSpec brand = photosBrandSpec();
        int active = PhotosSettings.getActiveFeatureCount();
        int applied = PhotosSettings.getAppliedCount();
        app.zaxor.aurora.AuroraSafeMode.registerAppHandler(brand.appName,
                (ctx, safe) -> PhotosSettings.setMasterPaused(safe));
        app.zaxor.aurora.AuroraProfileBackup.registerAppAdapter(brand.appName,
                app.zaxor.aurora.AuroraProfileBackup.sharedPrefsAdapter(PhotosSettings.PREFS_NAME));
        app.zaxor.aurora.AuroraPresetProfiles.registerAppHandler(brand.appName, (ctx, presetId) -> {
            int changed = 0;
            if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_STEALTH.equals(presetId)) {
                PhotosPatchFeature[] fs = {
                        PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE,
                        PhotosPatchFeature.SANITIZE_SHARED_LINKS,
                        PhotosPatchFeature.PRIVACY_RECENTS_SHIELD,
                        PhotosPatchFeature.REMOVE_TELEMETRY
                };
                for (PhotosPatchFeature f : fs) {
                    if (PhotosSettings.isApplied(f)) {
                        PhotosSettings.setFeatureToggledOn(f, true);
                        changed++;
                    }
                }
            } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_OLED_SMOOTH.equals(presetId)) {
                PhotosPatchFeature[] fs = {
                        PhotosPatchFeature.AMOLED_DARK_THEME,
                        PhotosPatchFeature.HIGH_REFRESH_RATE,
                        PhotosPatchFeature.OLED_NIGHT_DIMMER
                };
                for (PhotosPatchFeature f : fs) {
                    if (PhotosSettings.isApplied(f)) {
                        PhotosSettings.setFeatureToggledOn(f, true);
                        changed++;
                    }
                }
            } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_WORK_FOCUS.equals(presetId)) {
                PhotosPatchFeature[] fs = {
                        PhotosPatchFeature.HIDE_STORAGE_PROMOS,
                        PhotosPatchFeature.HIDE_MEMORIES_NAGS,
                        PhotosPatchFeature.HIDE_PRINT_SHOP_OFFERS,
                        PhotosPatchFeature.DISABLE_GRID_VIDEO_AUTOPLAY
                };
                for (PhotosPatchFeature f : fs) {
                    if (PhotosSettings.isApplied(f)) {
                        PhotosSettings.setFeatureToggledOn(f, true);
                        changed++;
                    }
                }
            } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_BATTERY_SAVER.equals(presetId)) {
                if (PhotosSettings.isApplied(PhotosPatchFeature.HIGH_REFRESH_RATE)) {
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIGH_REFRESH_RATE, false);
                    changed++;
                }
                if (PhotosSettings.isApplied(PhotosPatchFeature.DISABLE_GRID_VIDEO_AUTOPLAY)) {
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DISABLE_GRID_VIDEO_AUTOPLAY, true);
                    changed++;
                }
                if (PhotosSettings.isApplied(PhotosPatchFeature.AMOLED_DARK_THEME)) {
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.AMOLED_DARK_THEME, true);
                    changed++;
                }
            }
            return changed;
        });
        app.zaxor.aurora.AuroraCrashFlightRecorder.registerIsolator(brand.appName, (ctx, featureId) -> {
            for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
                if (f.id.equals(featureId) && PhotosSettings.isApplied(f)) {
                    PhotosSettings.setFeatureToggledOn(f, false);
                    return true;
                }
            }
            return false;
        });
        app.zaxor.aurora.AuroraSupportCenterDialog.registerDiagnosticsProvider(
                brand.appName,
                new app.zaxor.aurora.AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        return "profile=" + PhotosSettings.getDeviceProfile()
                                + ", paused=" + PhotosSettings.isMasterPaused()
                                + ", safeMode=" + PhotosLogger.isSafeModeActive()
                                + ", active=" + PhotosSettings.getActiveFeatureCount()
                                + "/" + PhotosSettings.getAppliedCount()
                                + ", hits=" + PhotosHooks.formatHitSummary();
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return PhotosLogger.dumpDiagnostics();
                    }
                });
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, brand, auroraConfig, aurora,
                active, applied, isViUi(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        heroHolder.addView(AuroraComponents.makeButton(host, aurora,
                isViUi() ? "🧪 Mở Menu Ẩn Google Photos Developer Settings" : "🧪 Open Hidden Google Photos Developer Settings",
                1, v -> {
                    try {
                        android.content.Intent i = new android.content.Intent();
                        i.setClassName(host.getPackageName(), "com.google.android.libraries.social.debug.settings.DeveloperSettingsActivity");
                        host.startActivity(i);
                    } catch (Throwable ignored) {
                        android.widget.Toast.makeText(host,
                                isViUi() ? "Menu ẩn Developer Settings bị hạn chế trên bản build này" : "Hidden Developer Settings restricted on this build",
                                android.widget.Toast.LENGTH_SHORT).show();
                    }
                }), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View buildCloudMediaCounterCard() {
        final boolean vi = isViUi();
        final LinearLayout card = makeCard(aurora.accent, 0);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> PhotosBackupHealthMonitor.openHealthDashboard(host));

        final TextView title = new TextView(host);
        title.setText(vi ? "\u2601\uFE0F Tổng Ảnh & Video Đã Sao Lưu" : "\u2601\uFE0F Total Backed-Up Photos & Videos");
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title);

        final TextView mainStat = new TextView(host);
        mainStat.setTextColor(aurora.accent);
        mainStat.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        mainStat.setTypeface(Typeface.DEFAULT_BOLD);
        mainStat.setPaddingRelative(0, dp(4), 0, dp(2));
        PhotosBackupHealthMonitor.CloudBackupCount cached = PhotosBackupHealthMonitor.getCachedCloudBackupCount();
        if (cached != null && (cached.dbFound || cached.totalBackedUp() > 0)) {
            mainStat.setText(cached.formatCompactCloudSummary(vi));
        } else {
            mainStat.setText(vi ? "Đang đếm từ CSDL Google Photos..." : "Counting from Google Photos DB...");
        }
        card.addView(mainStat);

        final TextView subStat = new TextView(host);
        subStat.setTextColor(aurora.textSecondary);
        subStat.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        subStat.setText(vi
                ? "Chạm để mở chi tiết Sức khỏe Sao lưu 4K & đối chiếu máy/Cloud"
                : "Tap for 4K Backup Health & local vs cloud delta");
        card.addView(subStat);

        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        Thread t = new Thread(() -> {
            try {
                final PhotosBackupHealthMonitor.CloudBackupCount cloud =
                        PhotosBackupHealthMonitor.queryCloudBackedUpCounts(appCtx);
                final PhotosBackupHealthMonitor.LocalCloudDeltaReport delta =
                        PhotosBackupHealthMonitor.computeLocalCloudDelta(appCtx, cloud);
                host.runOnUiThread(() -> {
                    if (host.isFinishing() || host.isDestroyed() || !isShowing()) return;
                    if (cloud.dbFound || cloud.totalBackedUp() > 0) {
                        mainStat.setText(vi
                                ? ("Tổng: " + cloud.totalBackedUp() + " mục (" + cloud.backedUpPhotos + " ảnh · " + cloud.backedUpVideos + " video)")
                                : ("Total: " + cloud.totalBackedUp() + " items (" + cloud.backedUpPhotos + " photos · " + cloud.backedUpVideos + " videos)"));
                    } else {
                        mainStat.setText(vi
                                ? "Chưa đồng bộ CSDL Photos (mở lưới ảnh để cập nhật)"
                                : "Photos DB syncing (open main grid to refresh)");
                    }
                    String pendingPrefix = delta.exactMatch ? "" : "~";
                    subStat.setText(vi
                            ? ("Trên máy: " + delta.localTotal + " mục · Chưa sao lưu: " + pendingPrefix + delta.estimatedUnbacked + " · Chạm xem chi tiết")
                            : ("On device: " + delta.localTotal + " items · Pending: " + pendingPrefix + delta.estimatedUnbacked + " · Tap for details"));
                });
            } catch (Throwable ignored) {
            }
        }, "PhotosX0R-HubCloudCount");
        t.setDaemon(true);
        t.start();

        return card;
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger, aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(PhotosI18n.t(
                "CrashGuard Safe Mode is active after repeated crashes. Non-security hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần văng app. Các hook thường đang tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);

        TextView clearBtn = AuroraComponents.makeButton(host, aurora,
                PhotosI18n.t("Exit Safe Mode", "Thoát Chế độ An toàn"), 2, v -> {
                    PhotosLogger.clearSafeMode();
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(8);
        card.addView(clearBtn, blp);
        return card;
    }

    private View buildMasterPauseCard() {
        final String uiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(host, isViUi());
        final boolean pausedNow = PhotosSettings.isMasterPaused();
        LinearLayout card = makeCard(pausedNow ? aurora.warning : 0, 0);
        card.setOrientation(LinearLayout.VERTICAL);

        LinearLayout topRow = new LinearLayout(host);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        title.setText(PhotosI18n.hub("master_pause_title"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(PhotosI18n.hub("master_pause_desc"));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.6f);
        desc.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        desc.setLineSpacing(dp(1), 1.04f);
        desc.setPaddingRelative(0, dp(3), dp(8), 0);
        texts.addView(desc);

        topRow.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, pausedNow);
        sw.setOnCheckedChangeListener((btn, checked) -> {
            if (PhotosAppLock.isLockEnabled()) {
                sw.setCheckedImmediate(!checked);
                PhotosAppLock.confirmSensitiveChange(host, () -> {
                    sw.setCheckedImmediate(checked);
                    PhotosSettings.setMasterPaused(checked);
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                }, null);
                return;
            }
            PhotosSettings.setMasterPaused(checked);
            rebuildHeroDashboard();
            PhotosRuntime.refreshActiveWindow();
        });
        bindSingleStopSwitch(topRow, sw);
        topRow.addView(sw);
        card.addView(topRow);

        // Issue #171: Optional toggle to hide the in-app Photos X0R entry inside stock Settings
        View sep = new View(host);
        sep.setBackgroundColor(aurora.dark ? 0x22FFFFFF : 0x1A000000);
        LinearLayout.LayoutParams sepLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        sepLp.topMargin = dp(10);
        sepLp.bottomMargin = dp(10);
        card.addView(sep, sepLp);

        LinearLayout hideRow = new LinearLayout(host);
        hideRow.setOrientation(LinearLayout.HORIZONTAL);
        hideRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout hideTexts = new LinearLayout(host);
        hideTexts.setOrientation(LinearLayout.VERTICAL);

        TextView hideTitle = new TextView(host);
        hideTitle.setText(PhotosI18n.t("Hide in-app Aurora Settings entry", "Ẩn mục Photos X0R trong Cài đặt gốc"));
        hideTitle.setTextColor(aurora.textPrimary);
        hideTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        hideTitle.setTypeface(Typeface.DEFAULT_BOLD);
        hideTexts.addView(hideTitle);

        TextView hideDesc = new TextView(host);
        hideDesc.setText(PhotosI18n.t(
                "Hides the Photos X0R row inside Google Photos Settings. Reopen anytime via app-icon long-press -> Photos X0R Settings.",
                "Ẩn thẻ Photos X0R trong Cài đặt Google Photos. Mở lại bất kỳ lúc nào bằng cách nhấn giữ icon app -> Photos X0R Settings."));
        hideDesc.setTextColor(aurora.textSecondary);
        hideDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
        hideDesc.setPaddingRelative(0, dp(2), dp(8), 0);
        hideTexts.addView(hideDesc);

        hideRow.addView(hideTexts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final AuroraComponents.AuroraSwitch hideSw = new AuroraComponents.AuroraSwitch(
                host, aurora, PhotosSettings.isHideInAppSettingsEntry());
        hideSw.setOnCheckedChangeListener((btn, checked) -> {
            PhotosSettings.setHideInAppSettingsEntry(checked);
            PhotosRuntime.refreshActiveWindow();
        });
        bindSingleStopSwitch(hideRow, hideSw);
        hideRow.addView(hideSw);
        card.addView(hideRow);
        return card;
    }

    private void bindSingleStopSwitch(View tapArea, AuroraComponents.AuroraSwitch sw) {
        sw.setClickable(false);
        sw.setFocusable(false);
        sw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tapArea.setClickable(true);
        tapArea.setFocusable(true);
        tapArea.setMinimumHeight(dp(48));
        tapArea.setOnClickListener(v -> sw.toggle());
        tapArea.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View hostView, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(hostView, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(sw.isChecked());
            }
        });
    }

    /**
     * Zero-Dead-Hub-Controls gate: patch-dependent Quick Studios only appear when their
     * corresponding Morphe patch was actually applied into the APK.
     */
    static boolean isQuickStudioVisible(String id) {
        if (id == null) return false;
        switch (id) {
            case "device_profile":
            case "quota_watchdog":
                return PhotosSettings.isApplied(PhotosPatchFeature.DEVICE_PROFILE_SPOOF);
            case "hidden_labs":
                return PhotosSettings.isApplied(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)
                        || PhotosSettings.isApplied(PhotosPatchFeature.HIDE_AI_TOOLS);
            case "phenotype_lab":
                return PhotosSettings.isApplied(PhotosPatchFeature.PHENOTYPE_FLAG_LAB);
            case "x0r_creations_archive":
                return PhotosSettings.isApplied(PhotosPatchFeature.RESTORE_MADE_FOR_YOU_CREATIONS);
            case "x0r_ai_guardian":
                return PhotosSettings.isApplied(PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH)
                        || PhotosSettings.isApplied(PhotosPatchFeature.GMSCORE_SUPPORT);
            case "x0r_dock_typo":
                return PhotosSettings.isApplied(PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY)
                        || PhotosSettings.isApplied(PhotosPatchFeature.CUSTOMIZE_BOTTOM_NAV);
            case "x0r_usb_bridge":
                return PhotosSettings.isApplied(PhotosPatchFeature.EXTERNAL_USB_OTG_BRIDGE)
                        || PhotosSettings.isApplied(PhotosPatchFeature.INDEPENDENT_MEDIA_SCANNER);
            case "x0r_grace_window":
                return PhotosSettings.isApplied(PhotosPatchFeature.SMART_BACKUP_GRACE_WINDOW);
            case "x0r_share_profiles":
                return PhotosSettings.isApplied(PhotosPatchFeature.QUICK_SHARE_PROFILES);
            case "x0r_exif_restorer":
                return PhotosSettings.isApplied(PhotosPatchFeature.FILENAME_EXIF_DATE_GPS_RESTORER);
            case "x0r_nas_bridge":
                return PhotosSettings.isApplied(PhotosPatchFeature.IMMICH_WEBDAV_NAS_BRIDGE);
            case "x0r_screenshot_expiry":
                return PhotosSettings.isApplied(PhotosPatchFeature.SMART_SCREENSHOT_AUTO_EXPIRY);
            case "timeline":
                return PhotosSettings.isApplied(PhotosPatchFeature.TIMELINE_FOLDER_FILTER);
            case "viewer":
                return PhotosSettings.isApplied(PhotosPatchFeature.VIEWER_MAX_BRIGHTNESS)
                        || PhotosSettings.isApplied(PhotosPatchFeature.OLED_NIGHT_DIMMER)
                        || PhotosSettings.isApplied(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)
                        || PhotosSettings.isApplied(PhotosPatchFeature.VIEWER_SWIPE_GESTURES)
                        || PhotosSettings.isApplied(PhotosPatchFeature.HIDE_CONFIRM_CAST_BUTTON)
                        || PhotosSettings.isApplied(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST);
            case "bottom_nav":
                return PhotosSettings.isApplied(PhotosPatchFeature.CUSTOMIZE_BOTTOM_NAV);
            case "dcim_mode":
                return PhotosSettings.isApplied(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM)
                        || PhotosSettings.isApplied(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP)
                        || PhotosSettings.isApplied(PhotosPatchFeature.SMART_POWER_NETWORK_BACKUP);
            case "icon_studio":
                return PhotosSettings.isApplied(PhotosPatchFeature.CUSTOM_APP_NAME);
            case "applock":
                return PhotosSettings.isApplied(PhotosPatchFeature.BIOMETRIC_APP_LOCK)
                        || PhotosSettings.isApplied(PhotosPatchFeature.PRIVACY_RECENTS_SHIELD);
            case "exif":
                return PhotosSettings.isApplied(PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER)
                        || PhotosSettings.isApplied(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE);
            case "hygiene":
            case "swipe_cleaner":
                return PhotosSettings.isApplied(PhotosPatchFeature.STORAGE_HYGIENE_CLEANER);
            case "cache":
                return PhotosSettings.isApplied(PhotosPatchFeature.CACHE_DIAGNOSTICS_CLEANER);
            default:
                // Self-contained offline studios bundled inside PhotosSettingsMenuPatch
                return true;
        }
    }

    private void refreshStudioDeck(boolean animateCards) {
        if (studioDeckHolder == null) return;
        studioDeckHolder.removeAllViews();
        studioDeckHolder.addView(buildQuickStudiosGrid(animateCards));
    }

    private View buildQuickStudiosGrid(boolean animateCards) {
        LinearLayout deck = new LinearLayout(host);
        deck.setOrientation(LinearLayout.VERTICAL);

        String modeVi = PhotosTimelineFilter.MODE_ALLOWLIST.equals(PhotosTimelineFilter.getMode())
                ? "Chỉ hiện" : "Danh sách chặn";
        String modeLabel = isViUi() ? modeVi : PhotosTimelineFilter.getMode();

        // Segmented glass category pills so the cockpit stays futuristic, scannable, and zero-wall!
        String[][] tabs = {
                {"FEATURED", PhotosI18n.hub("tab_featured")},
                {"PIXEL_CLOUD", PhotosI18n.hub("tab_pixel_cloud")},
                {"PRIVACY", PhotosI18n.hub("tab_privacy")},
                {"MEDIA", PhotosI18n.hub("tab_media")},
                {"TOOLS", PhotosI18n.hub("tab_tools")}
        };
        HorizontalScrollView tabScroll = new HorizontalScrollView(host);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setHorizontalFadingEdgeEnabled(true);
        tabScroll.setFadingEdgeLength(dp(16));
        LinearLayout tabRow = new LinearLayout(host);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setPadding(0, dp(2), 0, dp(10));
        for (int i = 0; i < tabs.length; i++) {
            final String tabKey = tabs[i][0];
            boolean sel = tabKey.equals(activeStudioTab);
            TextView pill = AuroraComponents.makeChip(host, aurora, tabs[i][1], sel, aurora.accent, v -> {
                if (!tabKey.equals(activeStudioTab)) {
                    activeStudioTab = tabKey;
                    refreshStudioDeck(true);
                }
            });
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.setMarginEnd(dp(6));
            tabRow.addView(pill, tlp);
        }
        tabScroll.addView(tabRow);
        deck.addView(tabScroll);

        // Full 32-studio catalog: {id, title, subtitle, accentTag, tabGroup, featuredFlag}
        String speedIso = "\u2066\u200E" + PhotosVideoPlaybackController.formatSpeedLabel(PhotosSettings.getVideoSpeedX100() / 100f) + "\u200E\u2069";
        String brightIso = "\u2066\u200E" + PhotosSettings.getViewerBrightnessPct() + "%\u200E\u2069";
        String scoreIso = "\u2066\u200E" + PhotosBackupHealthMonitor.captureSnapshot(host).computeHealthScore() + "/100\u200E\u2069";
        String cloudShort = PhotosBackupHealthMonitor.queryCloudBackedUpCounts(host).formatShortBadge(isViUi());
        String backupSub = cloudShort.isEmpty()
                ? (scoreIso + " \u2022 " + (PhotosMicroGNotice.isMicroGInstalled(host) ? "MicroG" : "GMS"))
                : (cloudShort + " \u2022 " + scoreIso);
        String[][] catalog = {
                {"device_profile", PhotosI18n.hub("studio_device_profile"),
                        PhotosI18n.formatProfileBadgeLocalized(
                                PhotosDeviceProfileEngine.formatShortBadge(false),
                                PhotosDeviceProfileEngine.formatShortBadge(true)), "blue", "PIXEL_CLOUD", "1"},
                {"hidden_labs", PhotosI18n.t("Hidden Labs", "Cờ Ẩn Labs"),
                        PhotosI18n.t("45 flags \u2022 Live Hits", "45 cờ ẩn \u2022 Đếm thực"), "violet", "PIXEL_CLOUD", "1"},
                {"phenotype_lab", PhotosI18n.t("Phenotype Flag Explorer", "Quét Cờ Động Phenotype"),
                        PhotosI18n.t("Live Scan \u2022 Override", "Quét động \u2022 Ghi đè"), "indigo", "PIXEL_CLOUD", "1"},
                {"wave1_print_social", PhotosI18n.t("ID Photo & Social Studio", "Ảnh Thẻ 4R & Khung MXH"),
                        PhotosI18n.t("3x4/4R \u2022 3x3 Grid \u2022 PDF", "3x4/4R \u2022 Lưới 3x3 \u2022 PDF"), "cyan", "MEDIA", "1"},
                {"wave2_smart_lib", PhotosI18n.t("Smart Library & Sweeper", "Dọn Rác & Sửa Ngày EXIF"),
                        PhotosI18n.t("App Sweeper \u2022 Best-Shot", "Gom rác app \u2022 Chọn nét"), "emerald", "TOOLS", "1"},
                {"wave3_lossless_vid", PhotosI18n.t("Lossless Video & Motion", "Cắt Video 4K & Ảnh Động"),
                        PhotosI18n.t("Trim \u2022 Rotate \u2022 Story Split", "Cắt \u2022 Xoay \u2022 Tách Story"), "amber", "MEDIA", "0"},
                {"wave4_forensic_priv", PhotosI18n.t("AI Forensic & Geofence", "Soi Ảnh AI & Khóa Vùng"),
                        PhotosI18n.t("C2PA \u2022 Home GPS \u2022 AES", "C2PA \u2022 GPS nhà \u2022 AES"), "violet", "PRIVACY", "0"},
                {"wave5_pro_photo", PhotosI18n.t("3D LUT & Pro Photo Lab", "Màu 3D LUT & Biểu Đồ"),
                        PhotosI18n.t(".cube \u2022 Histogram \u2022 QR", ".cube \u2022 Histogram \u2022 QR"), "cyan", "MEDIA", "0"},
                {"x0r_usb_bridge", PhotosI18n.t("Aurora USB & SD Bridge", "Cầu Nối USB OTG & SD"),
                        PhotosI18n.t("2-Phase SAF Scanner", "Quét ổ ngoài không root"), "blue", "TOOLS", "1"},
                {"x0r_creations_archive", PhotosI18n.t("Creations & MFY Archive", "Kho Creations & Dành Cho Bạn"),
                        PhotosI18n.t("Restore \u2022 Offline Export", "Khôi phục \u2022 Xuất ngoại tuyến"), "cyan", "MEDIA", "1"},
                {"x0r_grace_window", PhotosI18n.t("Backup Grace Window", "Ân Hạn Sao Lưu"),
                        PhotosSettings.getBackupGraceMinutes() + PhotosI18n.t("m hold", "p giữ ảnh"), "blue", "PIXEL_CLOUD", "1"},
                {"x0r_share_profiles", PhotosI18n.t("Quick Share Profiles", "Hồ Sơ Chia Sẻ Nhanh"),
                        PhotosSettings.getQuickShareProfile(), "violet", "PRIVACY", "1"},
                {"x0r_exif_restorer", PhotosI18n.t("Filename \u2192 EXIF Restorer", "Khôi Phục Ngày EXIF"),
                        PhotosI18n.t("Zalo \u2022 FB \u2022 Pixel Date", "Sửa ngày ảnh Zalo / FB"), "emerald", "MEDIA", "0"},
                {"x0r_nas_bridge", PhotosI18n.t("Immich & NAS Bridge", "Cầu Nối Immich / NAS"),
                        PhotosSettings.getNasMode().toUpperCase(java.util.Locale.US) + " \u2022 LAN", "indigo", "PIXEL_CLOUD", "0"},
                {"x0r_screenshot_expiry", PhotosI18n.t("Screenshot Auto-Expiry", "Dọn Chụp Màn Hình Cũ"),
                        ">" + PhotosSettings.getScreenshotExpiryDays() + PhotosI18n.t("d \u2022 Safe Trash", " ngày \u2022 Thùng rác"), "amber", "TOOLS", "0"},
                {"x0r_export_offload", PhotosI18n.t("Export Queue & Backup Check", "Hàng đợi xuất và kiểm tra sao lưu"),
                        PhotosI18n.t("Retry exports \u2022 Compare indexes", "Thử lại \u2022 Đối chiếu chỉ mục"), "emerald", "PIXEL_CLOUD", "0"},
                {"x0r_ai_guardian", PhotosI18n.t("Aurora AI Model Guardian", "Giám Sát Model AI / MDD"),
                        PhotosI18n.t("On-Device MDD & Exynos", "Mở khóa tải model cục bộ"), "violet", "PIXEL_CLOUD", "0"},
                {"x0r_dock_typo", PhotosI18n.t("Aurora Dock & Story Font", "Thanh Nổi & Font Stories"),
                        PhotosSettings.getDockStyle() + " \u2022 " + PhotosSettings.getStoryTypography(), "amber", "MEDIA", "0"},
                {"backup_health", PhotosI18n.hub("studio_backup_health"),
                        backupSub, "blue", "PIXEL_CLOUD", "1"},
                {"exif", PhotosI18n.hub("studio_exif"),
                        PhotosSettings.isFeatureActive(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE)
                                ? PhotosI18n.hub("sub_auto_scrub_on")
                                : PhotosI18n.hub("sub_manual_saf"), "violet", "PRIVACY", "1"},
                {"local_vault", PhotosI18n.hub("studio_local_vault"),
                        PhotosLocalVaultEngine.listLocalVaultEntries(host).size()
                                + PhotosI18n.hub("sub_locked_decoy"), "violet", "PRIVACY", "1"},
                {"hygiene", PhotosI18n.hub("studio_hygiene"),
                        PhotosI18n.hub("sub_hygiene"), "amber", "TOOLS", "1"},
                {"viewer", PhotosI18n.hub("studio_viewer"),
                        PhotosSettings.isApplied(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)
                                ? (speedIso + " \u2022 " + brightIso)
                                : (brightIso + " \u2022 \u2066\u200E" + PhotosSettings.getDimmerIntensityPct() + "%\u200E\u2069"), "cyan", "MEDIA", "1"},
                {"offline_search", PhotosI18n.hub("studio_offline_search"),
                        PhotosI18n.hub("sub_offline_search"), "cyan", "TOOLS", "1"},
                {"swipe_cleaner", PhotosI18n.hub("studio_swipe_cleaner"),
                        PhotosI18n.hub("sub_swipe_cleaner"), "emerald", "TOOLS", "1"},
                {"dcim_mode", PhotosI18n.t("DCIM & Backup Cap", "DCIM & Giới hạn Video"),
                        formatBackupCapShort(isViUi()), "blue", "PIXEL_CLOUD", "0"},
                {"quota_watchdog", PhotosI18n.t("0-MB Quota Watchdog", "Radar 0-MB & Nén Gọn"),
                        PhotosViewerMoverAndWatchdogEngine.formatCompactWatchdogBadge(host, isViUi()), "emerald", "PIXEL_CLOUD", "0"},
                {"timeline", PhotosI18n.t("Timeline Filter v2", "Lọc dòng thời gian"),
                        modeLabel + " \u2022 " + PhotosTimelineFilter.getConfiguredFolders().size()
                                + PhotosI18n.t(" folders", " mục"), "blue", "PIXEL_CLOUD", "0"},
                {"bottom_nav", PhotosI18n.t("Bottom Nav Tabs", "Ẩn tab thanh dưới"),
                        PhotosSettings.getHiddenNavTabs().size() + PhotosI18n.t(" hidden", " tab đang ẩn"), "blue", "PIXEL_CLOUD", "0"},
                {"cache", PhotosI18n.t("Cache Cleaner", "Dọn bộ nhớ đệm"),
                        PhotosI18n.t("Safe cache only", "Không đụng ảnh gốc"), "amber", "PIXEL_CLOUD", "0"},
                {"applock", PhotosI18n.t("App Lock & PIN", "Khóa app & Mã PIN"),
                        PhotosAppLock.hasCustomPin()
                                ? PhotosI18n.t("PIN configured", "Đã đặt mã PIN")
                                : PhotosI18n.t("Biometric \u2022 PIN", "Vân tay \u2022 Mã PIN"), "violet", "PRIVACY", "0"},
                {"guest_ambient", PhotosI18n.t("Guest Lock & OLED Frame", "Khóa Khách & Khung OLED"),
                        PhotosI18n.t("Friend PIN \u2022 Burn-In Shift", "Khóa xem \u2022 Khung bàn"), "violet", "PRIVACY", "0"},
                {"tags_zip", PhotosI18n.t("#Tags Vault & Clean ZIP", "#Tag Ảnh & Đóng gói ZIP"),
                        PhotosI18n.t("Offline #Tags \u2022 Album .ZIP", "#Tag ngoại tuyến \u2022 .ZIP"), "emerald", "PRIVACY", "1"},
                {"auto_archive", PhotosI18n.t("Pattern Auto-Archiver", "Tự Lưu Trữ Theo Mẫu Tên"),
                        PhotosAlbumAndAutoArchiveStudio.formatStudioBadge(isViUi()), "violet", "PRIVACY", "1"},
                {"privacy_mosaic", PhotosI18n.t("Privacy Mosaic & ID", "Che mờ & Dấu CCCD"),
                        PhotosI18n.t("Blur \u2022 Blackout \u2022 Stamp", "Che mờ \u2022 Tô đen \u2022 Dấu"), "violet", "PRIVACY", "0"},
                {"gps_takeout", PhotosI18n.t("Capture Location & GPS", "Vị Trí Chụp & GPS"),
                        PhotosI18n.t("Photo \u2022 Video \u2022 GIF \u2022 Auto", "Ảnh \u2022 Video \u2022 GIF \u2022 Tự lưu"), "violet", "PRIVACY", "0"},
                {"receipt_forensic", PhotosI18n.t("Receipt Vault & ELA", "Ví Hóa Đơn & Pháp Y ELA"),
                        PhotosI18n.t("DQT % \u2022 ELA \u2022 Warranty", "Soi DQT \u2022 ELA \u2022 Bảo hành"), "amber", "PRIVACY", "0"},
                {"folder_org", PhotosI18n.t(".nomedia & Renamer", "Ẩn .nomedia & Đổi tên"),
                        PhotosI18n.t("SAF Shield \u2022 YYYYMMDD", "Khiên SAF \u2022 Đổi tên loạt"), "amber", "PRIVACY", "0"},
                {"quick_crop", PhotosI18n.t("Quick Crop & Rotate", "Cắt khung & Xoay nhanh"),
                        PhotosI18n.t("1:1 \u2022 4:5 \u2022 16:9 \u2022 Flip", "Cắt tỉ lệ \u2022 Xoay 90° \u2022 Lật"), "cyan", "MEDIA", "0"},
                {"trip_burst", PhotosI18n.t("Trip Map & Best-Shot", "Hành Trình & Nét Nhất"),
                        PhotosI18n.t("ST-DBSCAN \u2022 Burst \u2022 KML", "Chuyến đi \u2022 Liên thanh"), "cyan", "MEDIA", "0"},
                {"creative_merger", PhotosI18n.t("4K Merger & Film Lab", "Nối 4K, Ghép & Màu Phim"),
                        PhotosI18n.t("Merge \u2022 B/A \u2022 8 Films", "Nối MP4 \u2022 B/A \u2022 8 màu"), "violet", "MEDIA", "0"},
                {"compare_loupe", PhotosI18n.t("A/B 8\u00d7 Sync Loupe", "Soi A/B Zoom 8\u00d7"),
                        PhotosI18n.t("Split \u2022 Curtain \u2022 Sharp", "Chia đôi \u2022 Màn kéo \u2022 Nét"), "cyan", "MEDIA", "0"},
                {"converter", PhotosI18n.t("Convert, GIF & 4K Frame", "Đổi ảnh, GIF & Khung 4K"),
                        PhotosI18n.t("HEIC \u2022 GIF89a \u2022 3\u00d73 Sheet", "HEIC \u2022 GIF \u2022 Lưới 3\u00d73"), "cyan", "MEDIA", "0"},
                {"motion_hdr", PhotosI18n.t("Motion & Ultra HDR", "Tách Motion & HDR"),
                        PhotosI18n.t("Lossless MP4 \u2022 10-bit", "Tách MP4 gốc \u2022 Gainmap"), "emerald", "MEDIA", "0"},
                {"timestamp_frame", PhotosI18n.t("Date Fix & EXIF Frame", "Sửa ngày & Khung ảnh"),
                        PhotosI18n.t("8 Patterns \u2022 Leica", "8 mẫu tên tệp \u2022 Leica"), "emerald", "MEDIA", "0"},
                {"raw_sidecar", PhotosI18n.t("RAW .dng Sidecar", "Quản lý RAW .dng"),
                        PhotosI18n.t("Pair JPG \u2022 Orphan Guard", "Ghép JPG \u2022 Dọn rác RAW"), "emerald", "MEDIA", "0"},
                {"smart_export", PhotosI18n.t("Target-KB & Stitch", "Ép dung lượng & Ghép"),
                        PhotosI18n.t("200KB\u20132MB \u2022 Pad \u2022 Stitch", "Ép KB \u2022 Viền mờ \u2022 Ghép dọc"), "cyan", "MEDIA", "0"},
                {"doc_pdf", PhotosI18n.t("Doc Scanner & PDF", "Quét tài liệu & PDF"),
                        PhotosI18n.t("4-Corner \u2022 2-Up ID PDF", "Nắn 4 góc \u2022 2 mặt CCCD"), "emerald", "MEDIA", "0"},
                {"qr_palette", PhotosI18n.t("QR / VietQR & Palette", "Quét VietQR & Bảng màu"),
                        PhotosI18n.t("45+ VN Banks \u2022 6 #HEX", "45+ ngân hàng \u2022 6 #HEX"), "amber", "TOOLS", "0"},
                {"photos_wrapped", PhotosI18n.t("Photos Wrapped", "Thống kê Thư viện"),
                        PhotosI18n.t("Folders \u2022 Cameras \u2022 Lens", "Thư mục \u2022 Máy \u2022 Tiêu cự"), "violet", "TOOLS", "0"},
                {"profiles", PhotosI18n.t("Quick Profiles", "Hồ sơ nhanh"),
                        PhotosI18n.t("Zen \u2022 OLED \u2022 Night", "1 chạm \u2022 Hoàn tác"), "amber", "TOOLS", "0"},
                {"icon_studio", PhotosI18n.t("Launcher Icons (6)", "Đổi biểu tượng (6)"),
                        PhotosIconManager.formatCurrentBadge(host, isViUi()), "amber", "TOOLS", "0"},
                {"diag", PhotosI18n.t("Diagnostics", "Chẩn đoán hệ thống"),
                        PhotosI18n.t("Hooks & clean logs", "Hook & nhật ký sạch"), "cyan", "TOOLS", "0"},
                {"backup", PhotosI18n.t("JSON Backup", "Sao lưu cấu hình"),
                        PhotosI18n.t("Export \u2022 Import \u2022 Reset", "Xuất \u2022 Nhập \u2022 Đặt lại"), "blue", "TOOLS", "0"}
        };

        java.util.List<String[]> visibleItems = new java.util.ArrayList<>(8);
        for (String[] entry : catalog) {
            if (!isQuickStudioVisible(entry[0])) continue;
            if ("FEATURED".equals(activeStudioTab)) {
                if ("1".equals(entry[5])) visibleItems.add(entry);
            } else if (activeStudioTab.equals(entry[4])) {
                visibleItems.add(entry);
            }
        }

        LinearLayout grid = new LinearLayout(host);
        grid.setOrientation(LinearLayout.VERTICAL);
        for (int r = 0; r < visibleItems.size(); r += 2) {
            LinearLayout row = new LinearLayout(host);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBaselineAligned(false);
            row.setMeasureWithLargestChildEnabled(true);
            row.setWeightSum(2f);
            for (int c = 0; c < 2 && (r + c) < visibleItems.size(); c++) {
                String[] item = visibleItems.get(r + c);
                final String id = item[0];
                int dotColor = studioAccentColor(item[3]);

                LinearLayout tile = new LinearLayout(host);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER_VERTICAL);
                tile.setMinimumHeight(dp(92));
                tile.setBackground(AuroraGraphics.makeRoundedSurface(host, aurora, 18f, true, true, dotColor));
                tile.setPaddingRelative(dp(12), dp(11), dp(12), dp(11));
                tile.setClickable(true);
                tile.setFocusable(true);
                AuroraComponents.setButtonRole(tile);
                AuroraMotion.attachSpringPress(tile, aurora);

                // Top row: Glowing 32dp Vector Icon Medallion + subtle trailing chevron hint
                LinearLayout iconHeader = new LinearLayout(host);
                iconHeader.setOrientation(LinearLayout.HORIZONTAL);
                iconHeader.setGravity(Gravity.CENTER_VERTICAL);

                AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(
                        host, studioIconFor(id), dotColor, aurora);
                int medSz = dp(32);
                iconHeader.addView(med, new LinearLayout.LayoutParams(medSz, medSz));

                View sp = new View(host);
                iconHeader.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));

                AuroraGraphics.IconMedallionView chev = new AuroraGraphics.IconMedallionView(
                        host, AuroraGraphics.Icon.CHEVRON, aurora.textMuted, aurora);
                int chevSz = dp(20);
                chev.setAlpha(0.75f);
                iconHeader.addView(chev, new LinearLayout.LayoutParams(chevSz, chevSz));

                LinearLayout.LayoutParams ihLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ihLp.bottomMargin = dp(8);
                tile.addView(iconHeader, ihLp);

                TextView t = new TextView(host);
                t.setText(item[1]);
                t.setTextColor(aurora.textPrimary);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                t.setIncludeFontPadding(false);
                t.setMaxLines(1);
                t.setEllipsize(android.text.TextUtils.TruncateAt.END);
                t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                tile.addView(t);

                TextView s = new TextView(host);
                s.setText(item[2]);
                s.setTextColor(AuroraTokens.ensureReadableInk(dotColor, aurora.cardElevated, 4.8));
                s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
                s.setIncludeFontPadding(false);
                s.setMaxLines(1);
                s.setEllipsize(android.text.TextUtils.TruncateAt.END);
                s.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                s.setPadding(0, dp(4), 0, 0);
                tile.addView(s);

                tile.setOnClickListener(v -> openStudioModal(id));

                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                tlp.setMargins(c == 0 ? 0 : dp(4), 0, c == 0 ? dp(4) : 0, dp(8));
                row.addView(tile, tlp);
            }
            grid.addView(row);
        }
        deck.addView(grid);
        if (animateCards) {
            grid.post(() -> AuroraMotion.animateStaggeredChildren(grid, aurora, 6));
        }
        return deck;
    }

    private AuroraGraphics.Icon studioIconFor(String id) {
        if ("device_profile".equals(id)) return AuroraGraphics.Icon.SPARKLE;
        if ("backup_health".equals(id) || "quota_watchdog".equals(id)) return AuroraGraphics.Icon.SHIELD;
        if ("exif".equals(id) || "privacy_mosaic".equals(id) || "receipt_forensic".equals(id)) return AuroraGraphics.Icon.EYE;
        if ("local_vault".equals(id) || "applock".equals(id) || "guest_ambient".equals(id) || "auto_archive".equals(id)) return AuroraGraphics.Icon.LOCK;
        if ("gps_takeout".equals(id) || "trip_burst".equals(id)) return AuroraGraphics.Icon.MAP;
        if ("viewer".equals(id) || "motion_hdr".equals(id) || "converter".equals(id) || "creative_merger".equals(id)) return AuroraGraphics.Icon.VIDEO;
        if ("compare_loupe".equals(id) || "offline_search".equals(id)) return AuroraGraphics.Icon.SEARCH;
        if ("icon_studio".equals(id) || "qr_palette".equals(id)) return AuroraGraphics.Icon.PALETTE;
        if ("profiles".equals(id) || "swipe_cleaner".equals(id)) return AuroraGraphics.Icon.BOLT;
        if ("hygiene".equals(id) || "cache".equals(id)) return AuroraGraphics.Icon.RESET;
        if ("backup".equals(id) || "smart_export".equals(id) || "tags_zip".equals(id)) return AuroraGraphics.Icon.EXPORT;
        if ("diag".equals(id) || "photos_wrapped".equals(id)) return AuroraGraphics.Icon.INFO;
        if ("timeline".equals(id) || "bottom_nav".equals(id) || "dcim_mode".equals(id) || "quick_crop".equals(id)) {
            return AuroraGraphics.Icon.SLIDERS;
        }
        return AuroraGraphics.Icon.LAYERS;
    }

    private int studioAccentColor(String tag) {
        if ("violet".equals(tag)) return aurora.dark ? 0xFFA78BFA : 0xFF6D28D9;
        if ("emerald".equals(tag)) return aurora.dark ? 0xFF34D399 : 0xFF047857;
        if ("cyan".equals(tag)) return aurora.dark ? 0xFF38BDF8 : 0xFF0369A1;
        if ("amber".equals(tag)) return aurora.dark ? 0xFFFBBF24 : 0xFFB45309;
        return aurora.accentInk;
    }

    private View buildSearchBar() {
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int applied = PhotosSettings.getAppliedCount();
        LinearLayout bar = AuroraComponents.makeSearchBar(
                host, aurora,
                PhotosI18n.searchHint(applied),
                searchQuery,
                new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                    @Override
                    public void afterTextChanged(Editable s) {
                        searchQuery = s != null ? s.toString() : "";
                        renderFeatureList();
                    }
                });
        View found = bar.findViewWithTag("aurora-search-input");
        if (found instanceof EditText) {
            searchInput = (EditText) found;
        }
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        row.addView(bar, barLp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(8);
        row.setLayoutParams(lp);
        return row;
    }

    private void refreshCategoryChips() {
        if (chipStripHolder == null) return;
        chipStripHolder.removeAllViews();
        chipStripHolder.addView(buildCategoryChips());
    }

    private View buildCategoryChips() {
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(dp(18));

        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(2), 0, dp(10));

        String uiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(host, isViUi());
        addChip(row, app.zaxor.aurora.AuroraI18n.s(uiLang, app.zaxor.aurora.AuroraGlobalStrings.K_ALL), "ALL", aurora.accent);
        addChip(row, app.zaxor.aurora.AuroraI18n.s(uiLang, app.zaxor.aurora.AuroraGlobalStrings.K_ACTIVE), "ACTIVE", aurora.success);
        addChip(row, app.zaxor.aurora.AuroraI18n.s(uiLang, app.zaxor.aurora.AuroraGlobalStrings.K_INACTIVE), "INACTIVE", aurora.accentSecondary);
        addChip(row, "\u2605 " + app.zaxor.aurora.AuroraI18n.s(uiLang, app.zaxor.aurora.AuroraGlobalStrings.K_FILTER_FAVORITES), "FAVORITES", 0xFFF59E0B);
        addChip(row, "\u25f7 " + app.zaxor.aurora.AuroraI18n.s(uiLang, app.zaxor.aurora.AuroraGlobalStrings.K_FILTER_RECENT), "RECENTS", aurora.accentTertiary);
        for (PhotosPatchFeature.Section sec : PhotosPatchFeature.Section.values()) {
            addChip(row, app.zaxor.aurora.AuroraI18n.localize(PhotosSettings.getLanguage(), sec.titleEn, sec.titleVi), sec.name(), aurora.accent);
        }

        hsv.addView(row);
        return hsv;
    }

    private void addChip(LinearLayout row, String label, String key, int accentOverride) {
        boolean selected = key.equals(activeFilter);
        TextView chip = AuroraComponents.makeChip(host, aurora, label, selected, accentOverride, v -> {
            if (!key.equals(activeFilter)) {
                activeFilter = key;
                refreshCategoryChips();
                renderFeatureList();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(6));
        row.addView(chip, lp);
    }

    private void renderFeatureList() {
        if (featureListContainer == null) return;
        featureListContainer.removeAllViews();
        String folded = PhotosI18n.normalizeSearch(searchQuery);
        Set<String> favs = "FAVORITES".equals(activeFilter) ? AuroraConfig.getFavorites(host) : null;
        List<String> recents = "RECENTS".equals(activeFilter) ? AuroraConfig.getRecents(host) : null;
        boolean isSmart = "ALL".equals(activeFilter) || "ACTIVE".equals(activeFilter)
                || "INACTIVE".equals(activeFilter) || "FAVORITES".equals(activeFilter)
                || "RECENTS".equals(activeFilter);
        int shown = 0;

        for (PhotosPatchFeature.Section sec : PhotosPatchFeature.Section.values()) {
            if (!isSmart && !sec.name().equals(activeFilter)) continue;
            boolean headerAdded = false;
            for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
                if (f.section != sec) continue;
                if (!PhotosSettings.isApplied(f) || f == PhotosPatchFeature.IMMICH_WEBDAV_NAS_BRIDGE) continue;
                boolean toggled = PhotosSettings.isFeatureToggledOn(f);
                if ("ACTIVE".equals(activeFilter) && !toggled) continue;
                if ("INACTIVE".equals(activeFilter) && toggled) continue;
                if (favs != null && !favs.contains(f.id)) continue;
                if (recents != null && !recents.contains(f.id)) continue;

                if (!folded.isEmpty()) {
                    String hay = PhotosI18n.normalizeSearch(
                            f.titleEn + " " + f.titleVi + " " + f.descEn + " " + f.descVi
                                    + " " + f.offDescEn + " " + f.offDescVi + " " + f.id);
                    if (!hay.contains(folded)
                            && !app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(folded, f.getTitle(), f.titleEn, f.titleVi, f.id)
                            && !app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(folded, f.getDescription(), f.descEn, f.descVi, f.id)
                            && !app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(folded, f.getWhenOffDescription(), f.offDescEn, f.offDescVi, f.id)) continue;
                }

                if (!headerAdded) {
                    featureListContainer.addView(buildSectionLabel(app.zaxor.aurora.AuroraI18n.localize(PhotosSettings.getLanguage(), sec.titleEn, sec.titleVi)));
                    headerAdded = true;
                }
                featureListContainer.addView(buildFeatureRow(f));
                shown++;
            }
        }

        if (shown == 0) {
            TextView empty = new TextView(host);
            empty.setText(PhotosI18n.t("No matching features found.", "Không tìm thấy tính năng phù hợp."));
            empty.setTextColor(aurora.textSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(24), dp(12), dp(24));
            featureListContainer.addView(empty);
        }
    }

    private View buildFeatureRow(final PhotosPatchFeature f) {
        final String uiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(host, isViUi());
        final boolean initialOn = PhotosSettings.isFeatureToggledOn(f);
        final String whenOn = f.getWhenOnDescription();
        final String whenOff = f.getWhenOffDescription();

        LinearLayout card = makeCard(initialOn ? aurora.accent : 0, 0);
        card.setOrientation(LinearLayout.VERTICAL);
        AuroraComponents.attachCopyFeatureNameOnLongPress(card, f.getTitle(), aurora, uiLang);

        // Top Row: Star + Title/Pills + Live AuroraSwitch
        LinearLayout topRow = new LinearLayout(host);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        View star = AuroraHubChrome.makeFavoriteStarButton(host, aurora, f.id, () -> {
            if ("FAVORITES".equals(activeFilter)) renderFeatureList();
        });
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        starLp.setMarginEnd(dp(6));
        topRow.addView(star, starLp);

        LinearLayout titleCol = new LinearLayout(host);
        titleCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        title.setText(f.getTitle());
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        title.setLineSpacing(dp(1), 1.02f);
        titleCol.addView(title);

        // Clean micro-pill metadata strip: [ON/OFF] [Instant/Restart] [ON/OFF Details ▾]
        LinearLayout pillStrip = new LinearLayout(host);
        pillStrip.setOrientation(LinearLayout.HORIZONTAL);
        pillStrip.setGravity(Gravity.CENTER_VERTICAL);
        pillStrip.setPadding(0, dp(5), 0, 0);

        final TextView statePill = AuroraComponents.makeMicroPill(
                host, aurora,
                initialOn ? app.zaxor.aurora.AuroraI18n.labelStateOn(uiLang)
                        : app.zaxor.aurora.AuroraI18n.labelStateOff(uiLang),
                initialOn ? aurora.success : aurora.textSecondary,
                initialOn);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spLp.setMarginEnd(dp(5));
        pillStrip.addView(statePill, spLp);

        TextView modePill = AuroraComponents.makeMicroPill(
                host, aurora,
                f.liveToggle ? app.zaxor.aurora.AuroraI18n.labelInstantPill(uiLang)
                        : app.zaxor.aurora.AuroraI18n.labelRestartPill(uiLang),
                f.liveToggle ? aurora.info : aurora.warning,
                false);
        LinearLayout.LayoutParams mpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mpLp.setMarginEnd(dp(5));
        pillStrip.addView(modePill, mpLp);

        final TextView detailChip = AuroraComponents.makeMicroPill(
                host, aurora,
                app.zaxor.aurora.AuroraI18n.labelTapForOnOff(uiLang) + "  \u25be",
                aurora.accent, false);
        pillStrip.addView(detailChip);
        titleCol.addView(pillStrip);

        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tcLp.setMarginEnd(dp(8));
        topRow.addView(titleCol, tcLp);

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, initialOn);
        topRow.addView(sw);
        card.addView(topRow);

        // Live active-state summary line (immediately explains what ON or OFF is currently doing)
        final TextView activeSummary = new TextView(host);
        activeSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        activeSummary.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        activeSummary.setLineSpacing(dp(2), 1.04f);
        activeSummary.setPaddingRelative(dp(4), dp(8), dp(4), dp(2));
        card.addView(activeSummary);

        // Smooth expandable Dual Behavior Panel showing BOTH "When ON" and "When OFF"
        final LinearLayout dualContainer = AuroraComponents.makeBehaviorDualBlock(
                host, aurora, uiLang, initialOn, whenOn, whenOff);
        LinearLayout.LayoutParams dcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dcLp.topMargin = dp(8);
        dualContainer.setVisibility(View.GONE);
        card.addView(dualContainer, dcLp);

        final boolean[] expanded = { false };
        final Runnable refreshCardState = () -> {
            boolean isOn = PhotosSettings.isFeatureToggledOn(f);
            statePill.setText(isOn
                    ? app.zaxor.aurora.AuroraI18n.labelStateOn(uiLang)
                    : app.zaxor.aurora.AuroraI18n.labelStateOff(uiLang));
            int pillTint = isOn ? aurora.success : aurora.textSecondary;
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setCornerRadius(dp(9));
            if (isOn) {
                bg.setColor(pillTint);
                statePill.setTextColor(AuroraTokens.pickOnAccent(pillTint));
            } else {
                int composite = AuroraTokens.blend(aurora.cardBase, pillTint, aurora.dark ? 0.18f : 0.10f);
                bg.setColor(AuroraTokens.withAlpha(pillTint, aurora.dark ? 42 : 24));
                bg.setStroke(Math.max(1, dp(1)), AuroraTokens.withAlpha(pillTint, aurora.dark ? 110 : 75));
                statePill.setTextColor(AuroraTokens.ensureReadableInk(pillTint, composite, 4.6));
            }
            statePill.setBackground(bg);

            String prefix = isOn
                    ? app.zaxor.aurora.AuroraI18n.labelWhenOn(uiLang)
                    : app.zaxor.aurora.AuroraI18n.labelWhenOff(uiLang);
            String descText = isOn ? whenOn : whenOff;
            android.text.SpannableString ss = new android.text.SpannableString(prefix + ": " + descText);
            int prefixColor = isOn
                    ? AuroraTokens.ensureReadableInk(aurora.success, aurora.cardBase, 4.6)
                    : aurora.textSecondary;
            ss.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), 0, prefix.length() + 1,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new android.text.style.ForegroundColorSpan(prefixColor), 0, prefix.length() + 1,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new android.text.style.ForegroundColorSpan(aurora.textSecondary),
                    prefix.length() + 1, ss.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            activeSummary.setText(ss);

            AuroraComponents.updateBehaviorDualBlockState(dualContainer, aurora, uiLang, isOn);
            card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, isOn ? aurora.accent : 0));
        };
        refreshCardState.run();

        View.OnClickListener toggleExpand = v -> {
            expanded[0] = !expanded[0];
            AuroraMotion.hapticTick(v, aurora);
            detailChip.setText(app.zaxor.aurora.AuroraI18n.labelTapForOnOff(uiLang)
                    + (expanded[0] ? "  \u25b4" : "  \u25be"));
            activeSummary.setVisibility(expanded[0] ? View.GONE : View.VISIBLE);
            AuroraMotion.animateExpand(dualContainer, expanded[0], aurora);
        };
        detailChip.setClickable(true);
        detailChip.setOnClickListener(toggleExpand);
        titleCol.setClickable(true);
        titleCol.setFocusable(true);
        titleCol.setOnClickListener(toggleExpand);
        activeSummary.setClickable(true);
        activeSummary.setOnClickListener(toggleExpand);
        card.setOnClickListener(toggleExpand);

        sw.setOnCheckedChangeListener((btn, checked) -> {
            boolean isSec = f == PhotosPatchFeature.BIOMETRIC_APP_LOCK
                    || f == PhotosPatchFeature.PRIVACY_RECENTS_SHIELD;
            if (f == PhotosPatchFeature.BIOMETRIC_APP_LOCK && checked && !PhotosAppLock.isDeviceAuthAvailable(host)) {
                sw.setCheckedImmediate(false);
                Toast.makeText(host,
                        PhotosI18n.t("Set a PIN in App Lock Studio or enable device lock first",
                                "Hãy đặt mã PIN trong mục Khóa ứng dụng hoặc bật khóa máy trước"),
                        Toast.LENGTH_LONG).show();
                openStudioModal("applock");
                return;
            }
            if (isSec && PhotosAppLock.isLockEnabled()) {
                sw.setCheckedImmediate(!checked);
                PhotosAppLock.confirmSensitiveChange(host, () -> {
                    sw.setCheckedImmediate(checked);
                    PhotosSettings.setFeatureToggledOn(f, checked);
                    if (f == PhotosPatchFeature.BIOMETRIC_APP_LOCK && checked) {
                        PhotosAppLock.markSessionUnlocked();
                    }
                    AuroraConfig.recordRecent(host, f.id);
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                }, null);
                return;
            }
            PhotosSettings.setFeatureToggledOn(f, checked);
            if (f == PhotosPatchFeature.BIOMETRIC_APP_LOCK && checked) {
                PhotosAppLock.markSessionUnlocked();
            }
            if (isSec) {
                AuroraComponents.registerSecureHost(host, PhotosAppLock.isRecentsShieldRequired());
                PhotosAppLock.secureDialog(this);
            }
            AuroraConfig.recordRecent(host, f.id);
            refreshCardState.run();
            rebuildHeroDashboard();
            PhotosRuntime.refreshActiveWindow();
        });
        return card;
    }

    private void openStudioModal(String id) {
        if ("exif".equals(id)) {
            showCleanShareExifStudioDialog();
        } else if ("hidden_labs".equals(id)) {
            showHiddenLabsModal();
        } else if ("phenotype_lab".equals(id)) {
            PhotosPhenotypeLab.open(host, isViUi());
        } else if ("wave1_print_social".equals(id)) {
            PhotosPrintAndSocialEngine.openStudioMenu(host);
        } else if ("wave2_smart_lib".equals(id)) {
            PhotosSmartLibraryEngine.openStudioMenu(host);
        } else if ("wave3_lossless_vid".equals(id)) {
            PhotosLosslessVideoEngine.openStudioMenu(host);
        } else if ("wave4_forensic_priv".equals(id)) {
            PhotosForensicPrivacyEngine.openStudioMenu(host);
        } else if ("wave5_pro_photo".equals(id)) {
            PhotosProPhotographyEngine.openStudioMenu(host);
        } else if ("x0r_usb_bridge".equals(id)) {
            PhotosExternalVolumeBridge.openVolumeBridgeDialog(host);
        } else if ("x0r_creations_archive".equals(id)) {
            PhotosCreationsArchiveEngine.openCreationsArchiveDialog(host);
        } else if ("x0r_grace_window".equals(id)) {
            PhotosWave26SignatureEngine.openGraceWindowDialog(host);
        } else if ("x0r_share_profiles".equals(id)) {
            PhotosWave26SignatureEngine.openShareProfilesDialog(host);
        } else if ("x0r_exif_restorer".equals(id)) {
            PhotosWave26SignatureEngine.openFilenameExifRestorerDialog(host);
        } else if ("x0r_nas_bridge".equals(id)) {
            PhotosWave26SignatureEngine.openNasBridgeDialog(host);
        } else if ("x0r_screenshot_expiry".equals(id)) {
            PhotosWave26SignatureEngine.openScreenshotExpiryDialog(host);
        } else if ("x0r_export_offload".equals(id)) {
            PhotosCheckpointExportQueue.openExportAndOffloadDialog(host);
        } else if ("x0r_ai_guardian".equals(id)) {
            PhotosAiModelGuardian.openGuardianDialog(host);
        } else if ("x0r_dock_typo".equals(id)) {
            showDockAndTypographyModal();
        } else if ("privacy_mosaic".equals(id)) {
            PhotosPrivacyStudioEngine.openStudioMenu(host);
        } else if ("raw_sidecar".equals(id)) {
            PhotosRawAndAnalyticsEngine.openRawSidecarStudio(host);
        } else if ("photos_wrapped".equals(id)) {
            PhotosRawAndAnalyticsEngine.openGalleryAnalyticsStudio(host);
        } else if ("doc_pdf".equals(id)) {
            PhotosDocumentPdfEngine.openDocumentScannerStudio(host);
        } else if ("compare_loupe".equals(id)) {
            PhotosCompareLoupeEngine.openCompareStudio(host);
        } else if ("smart_export".equals(id)) {
            PhotosSmartExportEngine.openSmartExportMenu(host);
        } else if ("gps_takeout".equals(id)) {
            PhotosTakeoutAndGpsEngine.openTakeoutAndGpsMenu(host);
        } else if ("quota_watchdog".equals(id)) {
            PhotosViewerMoverAndWatchdogEngine.openQuotaWatchdogAndOptimizerStudio(host);
        } else if ("trip_burst".equals(id)) {
            PhotosTripAndBurstEngine.openTripAndBurstStudio(host);
        } else if ("creative_merger".equals(id)) {
            PhotosCreativeCollageAndMergerEngine.openCreativeStudio(host);
        } else if ("receipt_forensic".equals(id)) {
            PhotosReceiptAndForensicEngine.openReceiptAndForensicStudio(host);
        } else if ("folder_org".equals(id)) {
            PhotosFolderOrganizerEngine.openOrganizerStudio(host);
        } else if ("backup_health".equals(id)) {
            PhotosBackupHealthMonitor.openHealthDashboard(host);
        } else if ("motion_hdr".equals(id)) {
            if (host instanceof PhotosSettingsActivity) {
                ((PhotosSettingsActivity) host).launchSafPickMotionPhoto();
            }
        } else if ("timestamp_frame".equals(id)) {
            PhotosTimestampAndFrameEngine.openStudioMenu(host);
        } else if ("local_vault".equals(id)) {
            PhotosLocalVaultEngine.openVaultStudio(host);
        } else if ("converter".equals(id)) {
            PhotosMediaConverterEngine.openConverterStudio(host);
        } else if ("hygiene".equals(id)) {
            PhotosStorageHygieneEngine.openHygieneStudioMenu(host);
        } else if ("offline_search".equals(id)) {
            PhotosSearchAndFilterEngine.openSearchAndAuditHub(host);
        } else if ("swipe_cleaner".equals(id)) {
            PhotosSwipeCleanerEngine.openSwipeCleanerStudio(host);
        } else if ("qr_palette".equals(id)) {
            PhotosQrAndPaletteEngine.openStudioMenu(host);
        } else if ("quick_crop".equals(id)) {
            PhotosQuickEditStudioEngine.openStudioMenu(host);
        } else if ("guest_ambient".equals(id)) {
            PhotosAmbientAndGuestEngine.openStudioMenu(host);
        } else if ("tags_zip".equals(id)) {
            showTagsAndZipMenu();
        } else if ("auto_archive".equals(id)) {
            PhotosAlbumAndAutoArchiveStudio.openAutoArchiveStudio(host, this::rebuildUi);
        } else if ("bottom_nav".equals(id)) {
            showBottomNavStudioDialog();
        } else if ("dcim_mode".equals(id)) {
            showDcimAndBackupCapDialog();
        } else if ("icon_studio".equals(id)) {
            showLauncherIconStudioDialog();
        } else if ("profiles".equals(id)) {
            showQuickProfilesDialog();
        } else if ("viewer".equals(id)) {
            showViewerAndDimmerDialog();
        } else if ("applock".equals(id)) {
            showAppLockStudioDialog();
        } else if ("microg".equals(id)) {
            PhotosAuroraModal.showMessage(host,
                    PhotosI18n.t("GmsCore / MicroG-RE Guide", "Hướng dẫn GmsCore / MicroG-RE"),
                    PhotosI18n.t("Non-root account & backup helper", "Hỗ trợ đăng nhập & sao lưu không cần root"),
                    PhotosMicroGNotice.buildGuidanceText(host), false,
                    PhotosI18n.t("Open MicroG-RE", "Mở MicroG-RE"),
                    () -> PhotosMicroGNotice.openMicroGSettingsOrDownload(host),
                    PhotosI18n.t("Close", "Đóng"), null, null, null);
        } else if ("cache".equals(id)) {
            final Context appCtx = host.getApplicationContext();
            new Thread(() -> {
                final long bytes = PhotosWindowController.measureCacheBytes(appCtx);
                final String mb = String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
                host.runOnUiThread(() -> {
                    if (host.isFinishing() || host.isDestroyed()) return;
                    PhotosAuroraModal.showMessage(host,
                            PhotosI18n.t("Safe Cache Cleaner", "Dọn bộ nhớ đệm an toàn"),
                            PhotosI18n.t("Temporary cache: " + mb, "Dung lượng đệm tạm: " + mb),
                            PhotosI18n.t(
                                    "Only internal/external cache folders are cleared.\nLocal photos, albums, and databases are never touched.",
                                    "Chỉ dọn thư mục cache tạm của ứng dụng.\nTuyệt đối không đụng tới ảnh gốc, album hay cơ sở dữ liệu."),
                            false,
                            PhotosI18n.t("Clear Cache", "Dọn ngay"), () -> {
                                new Thread(() -> {
                                    final long freed = PhotosWindowController.clearCacheSafe(appCtx);
                                    host.runOnUiThread(() -> {
                                        if (!host.isFinishing() && !host.isDestroyed()) {
                                            Toast.makeText(host,
                                                    PhotosI18n.t("Freed " + (freed / 1024) + " KB", "Đã giải phóng " + (freed / 1024) + " KB"),
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }, "PhotosX0R-CacheClear").start();
                            },
                            PhotosI18n.t("Close", "Đóng"), null, null, null);
                });
            }, "PhotosX0R-CacheMeasure").start();
        } else if ("diag".equals(id)) {
            String dump = PhotosLogger.dumpDiagnostics();
            PhotosAuroraModal.showMessage(host,
                    PhotosI18n.t("Photos Aurora Diagnostics", "Chẩn đoán Photos Aurora"),
                    PhotosI18n.t("Auto-redacted hook counters & runtime log", "Bộ đếm hook & nhật ký đã ẩn dữ liệu nhạy cảm"),
                    dump, true,
                    PhotosI18n.t("Copy Clean Log", "Chép log sạch"), () -> {
                        PhotosRuntime.copySensitiveToClipboard(host, "Photos Aurora Diagnostics", dump);
                        Toast.makeText(host, PhotosI18n.t("Copied securely", "Đã chép an toàn"), Toast.LENGTH_SHORT).show();
                    },
                    PhotosI18n.t("Close", "Đóng"), null,
                    PhotosI18n.t("Clear", "Xóa"), PhotosLogger::clearLogs);
        } else if ("backup".equals(id)) {
            showBackupDialog();
        } else if ("timeline".equals(id)) {
            showTimelineFilterDialog();
        } else if ("device_profile".equals(id)) {
            showDeviceProfileStudioDialog();
        } else if ("about".equals(id)) {
            AuroraAboutDialog.show(host, photosBrandSpec(),
                    PhotosSettings.getActiveFeatureCount(), PhotosSettings.getAppliedCount(), isViUi());
        }
    }

    private void showQuickProfilesDialog() {
        String[] labels = PhotosSettings.hasProfileUndo()
                ? new String[]{
                        PhotosI18n.t("Zen Clean (Hide AI, Promos & Telemetry)", "Sạch tinh gọn (Ẩn AI, Quảng cáo & Theo dõi)"),
                        PhotosI18n.t("OLED Cinema (AMOLED + 120Hz + Brightness Boost)", "Rạp OLED (AMOLED + 120Hz + Tăng sáng)"),
                        PhotosI18n.t("Night Privacy (Dimmer + EXIF + Link Clean)", "Riêng tư ban đêm (Dịu mắt + EXIF + Sạch link)"),
                        PhotosI18n.t("Undo Last Profile", "Hoàn tác hồ sơ vừa áp dụng")
                }
                : new String[]{
                        PhotosI18n.t("Zen Clean (Hide AI, Promos & Telemetry)", "Sạch tinh gọn (Ẩn AI, Quảng cáo & Theo dõi)"),
                        PhotosI18n.t("OLED Cinema (AMOLED + 120Hz + Brightness Boost)", "Rạp OLED (AMOLED + 120Hz + Tăng sáng)"),
                        PhotosI18n.t("Night Privacy (Dimmer + EXIF + Link Clean)", "Riêng tư ban đêm (Dịu mắt + EXIF + Sạch link)")
                };
        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("Quick Profiles", "Hồ sơ nhanh 1 chạm"),
                PhotosI18n.t("Apply curated presets with 1-tap undo", "Áp dụng nhanh cấu hình tối ưu kèm hoàn tác"),
                labels, which -> {
                    if (which == 0) PhotosSettings.applyQuickProfile("zen_clean");
                    else if (which == 1) PhotosSettings.applyQuickProfile("oled_cinema");
                    else if (which == 2) PhotosSettings.applyQuickProfile("night_privacy");
                    else if (which == 3) PhotosSettings.undoLastProfile();
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                });
    }

    private void showViewerAndDimmerDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);

        final Dialog[] modalRef = new Dialog[1];
        if (PhotosSettings.isApplied(PhotosPatchFeature.VIEWER_MAX_BRIGHTNESS)) {
            TextView bLabel = new TextView(host);
            String bBase = PhotosI18n.t("Viewer brightness boost", "Độ sáng khi xem ảnh");
            bLabel.setText(bBase + ": " + PhotosSettings.getViewerBrightnessPct() + "%");
            bLabel.setTextColor(aurora.textPrimary);
            bLabel.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            box.addView(bLabel);

            AuroraComponents.AuroraSlider bSlider = new AuroraComponents.AuroraSlider(
                    host, aurora, 40, 100, 1, PhotosSettings.getViewerBrightnessPct());
            int bSliderId = View.generateViewId();
            bSlider.setId(bSliderId);
            bLabel.setLabelFor(bSliderId);
            bSlider.setUnit("%");
            bSlider.setContentDescription(bBase);
            bSlider.setOnSliderChangeListener((val, fromUser) -> {
                bLabel.setText(bBase + ": " + val + "%");
                PhotosSettings.setViewerBrightnessPct(val);
            });
            bSlider.setOnSliderReleaseListener(PhotosRuntime::refreshActiveWindow);
            box.addView(bSlider);
        }

        if (PhotosSettings.isApplied(PhotosPatchFeature.OLED_NIGHT_DIMMER)) {
            TextView dLabel = new TextView(host);
            String dBase = PhotosI18n.t("Night dimmer intensity", "Cường độ lọc dịu mắt");
            dLabel.setText(dBase + ": " + PhotosSettings.getDimmerIntensityPct() + "%");
            dLabel.setTextColor(aurora.textPrimary);
            dLabel.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            dLabel.setPadding(0, dp(12), 0, 0);
            box.addView(dLabel);

            AuroraComponents.AuroraSlider dSlider = new AuroraComponents.AuroraSlider(
                    host, aurora, 0, 65, 1, PhotosSettings.getDimmerIntensityPct());
            int dSliderId = View.generateViewId();
            dSlider.setId(dSliderId);
            dLabel.setLabelFor(dSliderId);
            dSlider.setUnit("%");
            dSlider.setContentDescription(dBase);
            dSlider.setOnSliderChangeListener((val, fromUser) -> {
                dLabel.setText(dBase + ": " + val + "%");
                PhotosSettings.setDimmerIntensityPct(val);
            });
            dSlider.setOnSliderReleaseListener(PhotosRuntime::refreshActiveWindow);
            box.addView(dSlider);

            final TextView[] warmBtnRef = new TextView[1];
            warmBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Warm Amber Tint: ", "Ám vàng dịu mắt: ") + (PhotosSettings.isDimmerWarm() ? "ON" : "OFF"),
                    1, v -> {
                        boolean next = !PhotosSettings.isDimmerWarm();
                        PhotosSettings.setDimmerWarm(next);
                        warmBtnRef[0].setText(PhotosI18n.t("Warm Amber Tint: ", "Ám vàng dịu mắt: ") + (next ? "ON" : "OFF"));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = dp(12);
            box.addView(warmBtnRef[0], wlp);

            final TextView[] autoBtnRef = new TextView[1];
            autoBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Dusk-to-Dawn: " + (PhotosSettings.isDimmerAutoNight() ? "ON" : "OFF"),
                            "Tự bật 20h-6h: " + (PhotosSettings.isDimmerAutoNight() ? "BẬT" : "TẮT")),
                    1, v -> {
                        boolean next = !PhotosSettings.isDimmerAutoNight();
                        PhotosSettings.setDimmerAutoNight(next);
                        autoBtnRef[0].setText(PhotosI18n.t("Dusk-to-Dawn: " + (next ? "ON" : "OFF"),
                                "Tự bật 20h-6h: " + (next ? "BẬT" : "TẮT")));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.topMargin = dp(8);
            box.addView(autoBtnRef[0], alp);
        }

        if (PhotosSettings.isApplied(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS)) {
            final TextView[] speedBtnRef = new TextView[1];
            speedBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Default Video Speed: ", "Tốc độ video mặc định: ")
                            + PhotosVideoPlaybackController.formatSpeedLabel(PhotosSettings.getVideoSpeedX100() / 100f)
                            + PhotosI18n.t(" (Cycle)", " (Đổi)"),
                    1, v -> {
                        PhotosVideoPlaybackController.cycleNextSpeed();
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.VIDEO_PLAYBACK_CONTROLS, true);
                        speedBtnRef[0].setText(PhotosI18n.t("Default Video Speed: ", "Tốc độ video mặc định: ")
                                + PhotosVideoPlaybackController.formatSpeedLabel(PhotosSettings.getVideoSpeedX100() / 100f)
                                + PhotosI18n.t(" (Cycle)", " (Đổi)"));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(8);
            box.addView(speedBtnRef[0], slp);

            final TextView[] loopMuteBtnRef = new TextView[1];
            loopMuteBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Video Loop: " + (PhotosSettings.isVideoLoopEnabled() ? "ON" : "OFF")
                                    + "  ·  Hold-2×: " + (PhotosSettings.isVideoHold2xEnabled() ? "ON" : "OFF"),
                            "Lặp video: " + (PhotosSettings.isVideoLoopEnabled() ? "BẬT" : "TẮT")
                                    + "  ·  Giữ 2×: " + (PhotosSettings.isVideoHold2xEnabled() ? "BẬT" : "TẮT")),
                    1, v -> {
                        boolean next = !PhotosSettings.isVideoLoopEnabled();
                        PhotosSettings.setVideoLoopEnabled(next);
                        loopMuteBtnRef[0].setText(PhotosI18n.t("Video Loop: " + (next ? "ON" : "OFF")
                                        + "  ·  Hold-2×: " + (PhotosSettings.isVideoHold2xEnabled() ? "ON" : "OFF"),
                                "Lặp video: " + (next ? "BẬT" : "TẮT")
                                        + "  ·  Giữ 2×: " + (PhotosSettings.isVideoHold2xEnabled() ? "BẬT" : "TẮT")));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams lmlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lmlp.topMargin = dp(8);
            box.addView(loopMuteBtnRef[0], lmlp);

            final TextView[] muteBtnRef = new TextView[1];
            muteBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Start Videos Muted: " + (PhotosSettings.isVideoStartMuted() ? "ON" : "OFF"),
                            "Mở video mặc định tắt tiếng: " + (PhotosSettings.isVideoStartMuted() ? "BẬT" : "TẮT")),
                    1, v -> {
                        boolean next = !PhotosSettings.isVideoStartMuted();
                        PhotosSettings.setVideoStartMuted(next);
                        muteBtnRef[0].setText(PhotosI18n.t("Start Videos Muted: " + (next ? "ON" : "OFF"),
                                "Mở video mặc định tắt tiếng: " + (next ? "BẬT" : "TẮT")));
                    });
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.topMargin = dp(8);
            box.addView(muteBtnRef[0], mlp);

            final TextView[] landBtnRef = new TextView[1];
            landBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Auto-Landscape Fullscreen Videos: " + (PhotosSettings.isVideoAutoLandscapeEnabled() ? "ON" : "OFF"),
                            "Tự xoay ngang khi xem Video: " + (PhotosSettings.isVideoAutoLandscapeEnabled() ? "BẬT" : "TẮT")),
                    1, v -> {
                        boolean next = !PhotosSettings.isVideoAutoLandscapeEnabled();
                        PhotosSettings.setVideoAutoLandscapeEnabled(next);
                        landBtnRef[0].setText(PhotosI18n.t("Auto-Landscape Fullscreen Videos: " + (next ? "ON" : "OFF"),
                                "Tự xoay ngang khi xem Video: " + (next ? "BẬT" : "TẮT")));
                    });
            LinearLayout.LayoutParams landLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            landLp.topMargin = dp(8);
            box.addView(landBtnRef[0], landLp);

            final TextView[] noisyBtnRef = new TextView[1];
            noisyBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Headphone Disconnect Auto-Pause: " + (PhotosSettings.isHeadphoneAutoPauseEnabled() ? "ON" : "OFF"),
                            "Tự tạm dừng khi rút tai nghe: " + (PhotosSettings.isHeadphoneAutoPauseEnabled() ? "BẬT" : "TẮT")),
                    1, v -> {
                        boolean next = !PhotosSettings.isHeadphoneAutoPauseEnabled();
                        PhotosSettings.setHeadphoneAutoPauseEnabled(next);
                        noisyBtnRef[0].setText(PhotosI18n.t("Headphone Disconnect Auto-Pause: " + (next ? "ON" : "OFF"),
                                "Tự tạm dừng khi rút tai nghe: " + (next ? "BẬT" : "TẮT")));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nlp.topMargin = dp(8);
            box.addView(noisyBtnRef[0], nlp);

            int curBoost = PhotosSettings.getVideoLoudnessBoostMb();
            final TextView[] loudBtnRef = new TextView[1];
            loudBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Video Loudness Normalizer: " + (curBoost > 0 ? ("+" + curBoost + " mB") : "OFF") + " (Cycle)",
                            "Kích âm lượng Video nhỏ: " + (curBoost > 0 ? ("+" + curBoost + " mB") : "TẮT") + " (Đổi)"),
                    1, v -> {
                        PhotosVideoPlaybackController.cycleNextLoudnessMb();
                        int nextBoost = PhotosSettings.getVideoLoudnessBoostMb();
                        loudBtnRef[0].setText(PhotosI18n.t("Video Loudness Normalizer: " + (nextBoost > 0 ? ("+" + nextBoost + " mB") : "OFF") + " (Cycle)",
                                "Kích âm lượng Video nhỏ: " + (nextBoost > 0 ? ("+" + nextBoost + " mB") : "TẮT") + " (Đổi)"));
                    });
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.topMargin = dp(8);
            box.addView(loudBtnRef[0], llp);
        }

        if (PhotosSettings.isApplied(PhotosPatchFeature.VIEWER_SWIPE_GESTURES)) {
            int orientMode = PhotosSettings.getViewerOrientationLockMode();
            final String[] orientLabelsEn = {"Auto", "Portrait", "Landscape", "Sensor Landscape"};
            final String[] orientLabelsVi = {"Tự động", "Khóa dọc", "Khóa ngang", "Ngang cảm biến"};
            final TextView[] orientBtnRef = new TextView[1];
            orientBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Viewer Orientation Lock: " + orientLabelsEn[orientMode] + " (Cycle)",
                            "Khóa hướng trình xem ảnh: " + orientLabelsVi[orientMode] + " (Đổi)"),
                    1, v -> {
                        int nextMode = (PhotosSettings.getViewerOrientationLockMode() + 1) % 4;
                        PhotosSettings.setViewerOrientationLockMode(nextMode);
                        orientBtnRef[0].setText(PhotosI18n.t("Viewer Orientation Lock: " + orientLabelsEn[nextMode] + " (Cycle)",
                                "Khóa hướng trình xem ảnh: " + orientLabelsVi[nextMode] + " (Đổi)"));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            olp.topMargin = dp(8);
            box.addView(orientBtnRef[0], olp);

            final TextView[] grayBtnRef = new TextView[1];
            grayBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Grayscale Monochrome Viewing: " + (PhotosSettings.isGrayscaleViewingEnabled() ? "ON" : "OFF"),
                            "Chế độ xem đen trắng (Grayscale): " + (PhotosSettings.isGrayscaleViewingEnabled() ? "BẬT" : "TẮT")),
                    1, v -> {
                        boolean next = !PhotosSettings.isGrayscaleViewingEnabled();
                        PhotosSettings.setGrayscaleViewingEnabled(next);
                        grayBtnRef[0].setText(PhotosI18n.t("Grayscale Monochrome Viewing: " + (next ? "ON" : "OFF"),
                                "Chế độ xem đen trắng (Grayscale): " + (next ? "BẬT" : "TẮT")));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            glp.topMargin = dp(8);
            box.addView(grayBtnRef[0], glp);
        }

        if (PhotosSettings.isApplied(PhotosPatchFeature.HIDE_CONFIRM_CAST_BUTTON)) {
            boolean hideMode = PhotosSettings.getCastGuardMode() == 1;
            final TextView[] castBtnRef = new TextView[1];
            castBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Cast Button Guard: " + (hideMode ? "Hide Completely" : "2-Tap Confirm (3s)"),
                            "Chống bấm nhầm Cast TV: " + (hideMode ? "Ẩn hoàn toàn" : "Chạm 2 lần xác nhận (3s)")),
                    1, v -> {
                        boolean nextHide = PhotosSettings.getCastGuardMode() != 1;
                        PhotosSettings.setCastGuardMode(nextHide ? 1 : 0);
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_CONFIRM_CAST_BUTTON, true);
                        castBtnRef[0].setText(PhotosI18n.t("Cast Button Guard: " + (nextHide ? "Hide Completely" : "2-Tap Confirm (3s)"),
                                "Chống bấm nhầm Cast TV: " + (nextHide ? "Ẩn hoàn toàn" : "Chạm 2 lần xác nhận (3s)")));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(8);
            box.addView(castBtnRef[0], clp);
        }

        if (PhotosSettings.isApplied(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST)) {
            boolean sdrOn = PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST);
            final TextView[] sdrBtnRef = new TextView[1];
            sdrBtnRef[0] = AuroraComponents.makeButton(host, aurora,
                    PhotosI18n.t("Anti-Glare Ultra HDR SDR Lock: " + (sdrOn ? "ON" : "OFF"),
                            "Chống chói Ultra HDR ban đêm (SDR): " + (sdrOn ? "BẬT" : "TẮT")),
                    1, v -> {
                        boolean next = !PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST);
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DISABLE_ULTRA_HDR_BOOST, next);
                        sdrBtnRef[0].setText(PhotosI18n.t("Anti-Glare Ultra HDR SDR Lock: " + (next ? "ON" : "OFF"),
                                "Chống chói Ultra HDR ban đêm (SDR): " + (next ? "BẬT" : "TẮT")));
                        PhotosRuntime.refreshActiveWindow();
                    });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(8);
            box.addView(sdrBtnRef[0], slp);
        }

        Dialog dlg = PhotosAuroraModal.showCustomView(host,
                PhotosI18n.t("Viewer & OLED Dimmer", "Trình xem & Bộ lọc dịu mắt"),
                PhotosI18n.t("Brightness boost, OLED dimmer & video controls", "Tăng sáng, dịu mắt OLED & tốc độ video"),
                box,
                PhotosI18n.t("Done", "Xong"), this::rebuildUi,
                null, null, null, null);
        modalRef[0] = dlg;
    }

    private void showAppLockStudioDialog() {
        String[] actions = {
                PhotosI18n.t("Set / Change Custom PIN (PBKDF2-100k)", "Đặt / Đổi mã PIN riêng (PBKDF2-100k)"),
                PhotosI18n.t("Remove Custom PIN", "Xóa mã PIN riêng"),
                PhotosI18n.t("Lock grace timeout: " + PhotosSettings.getLockTimeoutSeconds() + "s (Cycle)",
                        "Thời gian khóa lại: " + PhotosSettings.getLockTimeoutSeconds() + "s (Đổi)"),
                PhotosI18n.t("Set / Change Decoy Panic Vault PIN (" + (PhotosAppLock.hasDecoyPin() ? "ON" : "OFF") + ")",
                        "Đặt / Đổi mã PIN Chim Mồi cho Két (.kxv) (" + (PhotosAppLock.hasDecoyPin() ? "BẬT" : "TẮT") + ")"),
                PhotosI18n.t("Clear Decoy Panic PIN", "Xóa mã PIN Chim Mồi"),
                PhotosI18n.t("View Offline Failed-PIN Audit Log", "Xem Nhật Ký Nhập Sai PIN (Ngoại Tuyến)")
        };
        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("App Lock & Security Studio", "Khóa ứng dụng & Mã PIN mồi"),
                PhotosI18n.t("PBKDF2-100k PIN, biometric & decoy vault", "Bảo vệ két sắt & ứng dụng bằng vân tay / PIN"),
                actions, which -> {
                    if (which == 0) {
                        PhotosAppLock.confirmSensitiveChange(host, this::promptSetPin, null);
                    } else if (which == 1) {
                        PhotosAppLock.confirmSensitiveChange(host, () -> {
                            PhotosAppLock.clearCustomPin();
                            if (PhotosAppLock.isLockEnabled() && !PhotosAppLock.isSystemAuthenticatorAvailable(host)) {
                                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK, false);
                                PhotosAppLock.markSessionUnlocked();
                                Toast.makeText(host,
                                        PhotosI18n.t("PIN removed; App Lock disabled (no system biometric/PIN)",
                                                "Đã xóa mã PIN; tự tắt Khóa ứng dụng vì không có khóa hệ thống"),
                                        Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(host, PhotosI18n.t("Custom PIN removed", "Đã xóa mã PIN"), Toast.LENGTH_SHORT).show();
                            }
                            rebuildUi();
                        }, null);
                    } else if (which == 2) {
                        PhotosAppLock.confirmSensitiveChange(host, () -> {
                            int cur = PhotosSettings.getLockTimeoutSeconds();
                            int next = cur == 0 ? 15 : (cur == 15 ? 60 : (cur == 60 ? 300 : 0));
                            PhotosSettings.setLockTimeoutSeconds(next);
                            Toast.makeText(host, PhotosI18n.t("Grace timeout: " + next + "s", "Khóa lại sau: " + next + " giây"),
                                    Toast.LENGTH_SHORT).show();
                            rebuildUi();
                        }, null);
                    } else if (which == 3) {
                        PhotosAppLock.confirmSensitiveChange(host, this::promptSetDecoyPin, null);
                    } else if (which == 4) {
                        PhotosAppLock.confirmSensitiveChange(host, () -> {
                            PhotosAppLock.clearDecoyPin();
                            Toast.makeText(host, PhotosI18n.t("Decoy PIN removed", "Đã xóa mã PIN chim mồi"),
                                    Toast.LENGTH_SHORT).show();
                            rebuildUi();
                        }, null);
                    } else if (which == 5) {
                        String log = PhotosAppLock.getOfflineFailedAttemptLog();
                        PhotosAuroraModal.showMessage(host,
                                PhotosI18n.t("Offline Failed-PIN Audit Log", "Nhật ký nhập sai PIN"),
                                PhotosI18n.t("Stored strictly offline on device", "Chỉ lưu ngoại tuyến trên thiết bị"),
                                log.isEmpty()
                                        ? PhotosI18n.t("No failed PIN attempts recorded.", "Chưa ghi nhận lần nhập sai PIN nào.")
                                        : log,
                                true,
                                PhotosI18n.t("Close", "Đóng"), null,
                                null, null,
                                PhotosI18n.t("Clear", "Xóa"), PhotosAppLock::clearOfflineFailedAttemptLog);
                    }
                });
    }

    private void promptSetDecoyPin() {
        PhotosAuroraModal.showInput(host,
                PhotosI18n.t("Set Decoy Panic Vault PIN", "Đặt mã PIN chim mồi"),
                PhotosI18n.t("Opens a clean empty vault if entered", "Nhập PIN này sẽ mở két trống an toàn"),
                PhotosI18n.t("4-12 digits (different from real PIN)", "4-12 chữ số (khác mã PIN thật)"),
                "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 12,
                PhotosI18n.t("Save", "Lưu"), raw -> {
                    String p = raw != null ? raw.trim() : "";
                    if (p.length() < 4) {
                        Toast.makeText(host, PhotosI18n.t("Decoy PIN must be at least 4 digits", "Mã PIN mồi tối thiểu 4 chữ số"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (PhotosAppLock.setDecoyPin(p)) {
                        Toast.makeText(host, PhotosI18n.t("Decoy PIN saved (opens clean empty vault)",
                                "Đã lưu PIN chim mồi (mở ra két sạch trống rỗng)"), Toast.LENGTH_LONG).show();
                        rebuildUi();
                    } else {
                        Toast.makeText(host, PhotosI18n.t("Decoy PIN must differ from primary PIN",
                                "Mã PIN chim mồi phải khác mã PIN chính"), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void promptSetPin() {
        PhotosAuroraModal.showInput(host,
                PhotosI18n.t("Set Photos Aurora PIN", "Đặt mã PIN Photos Aurora"),
                PhotosI18n.t("Hashed locally with PBKDF2-100k", "Mã hóa cục bộ bằng PBKDF2-100k"),
                PhotosI18n.t("4-12 digits", "4-12 chữ số"),
                "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 12,
                PhotosI18n.t("Save", "Lưu"), raw -> {
                    String p = raw != null ? raw.trim() : "";
                    if (p.length() < 4) {
                        Toast.makeText(host, PhotosI18n.t("PIN must be at least 4 digits", "Mã PIN phải tối thiểu 4 chữ số"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (PhotosAppLock.setCustomPin(p)) {
                        PhotosAppLock.markSessionUnlocked();
                        Toast.makeText(host, PhotosI18n.t("PIN saved securely", "Đã lưu mã PIN an toàn"),
                                Toast.LENGTH_SHORT).show();
                        rebuildUi();
                    }
                });
    }

    private void showBackupDialog() {
        String[] actions = {
                PhotosI18n.t("Export JSON via File Picker (SAF)", "Xuất tệp JSON (SAF)"),
                PhotosI18n.t("Import JSON via File Picker (SAF)", "Nhập tệp JSON (SAF)"),
                PhotosI18n.t("Copy JSON to Clipboard (Sensitive)", "Sao chép JSON vào khay nhớ tạm"),
                PhotosI18n.t("Reset Non-Security Defaults", "Đặt lại mặc định (giữ khóa bảo mật)")
        };
        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("Backup & Restore", "Sao lưu & Khôi phục"),
                PhotosI18n.t("Export or restore all Photos Aurora settings", "Xuất hoặc khôi phục toàn bộ cài đặt Photos Aurora"),
                actions, which -> {
                    if (which == 0 && host instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) host).launchSafExportJson();
                    } else if (which == 1 && host instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) host).launchSafImportJson();
                    } else if (which == 2) {
                        PhotosRuntime.copySensitiveToClipboard(host, "Photos Aurora Backup", PhotosSettings.exportJson());
                        Toast.makeText(host, PhotosI18n.t("Backup JSON copied", "Đã sao chép JSON"), Toast.LENGTH_SHORT).show();
                    } else if (which == 3) {
                        PhotosAppLock.confirmSensitiveChange(host, () -> {
                            PhotosSettings.resetNonSecurityDefaults();
                            rebuildUi();
                            PhotosRuntime.refreshActiveWindow();
                            Toast.makeText(host, PhotosI18n.t("Defaults restored", "Đã khôi phục mặc định"), Toast.LENGTH_SHORT).show();
                        }, null);
                    }
                });
    }

    private LinearLayout makeCard(int strokeOverride, int tintOverride) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, strokeOverride));
        card.setPadding(dp(12), dp(11), dp(12), dp(11));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView buildSectionLabel(String text) {
        return AuroraComponents.makeSectionHeading(host, aurora, text);
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, host.getResources().getDisplayMetrics());
    }

    private void showTimelineFilterDialog() {
        String mode = PhotosTimelineFilter.getMode();
        Set<String> folders = PhotosTimelineFilter.getConfiguredFolders();
        String activeSummary = PhotosAlbumAndAutoArchiveStudio.formatActiveListSummary(
                folders, PhotosI18n.t("none", "chưa có"), 4);
        String[] actions = {
                PhotosI18n.t("Scan Real Device MediaStore Folders (Interactive Picker)",
                        "Quét thư mục MediaStore thật trên máy (Tick chọn trực quan)"),
                PhotosI18n.t("View / Remove Added Folders (" + folders.size() + "): " + activeSummary,
                        "Xem / Bỏ thư mục đã thêm (" + folders.size() + "): " + activeSummary),
                PhotosI18n.t("Switch Mode (Current: " + mode.toUpperCase(Locale.ROOT) + ")",
                        "Đổi chế độ (Hiện tại: " + (PhotosTimelineFilter.MODE_ALLOWLIST.equals(mode) ? "CHO PHÉP" : "CHẶN") + ")"),
                PhotosI18n.t("Quick Toggle 'Screenshots' [" + (folders.contains("Screenshots") ? "ADDED" : "OFF") + "]",
                        "Bật/tắt nhanh 'Screenshots' [" + (folders.contains("Screenshots") ? "ĐÃ THÊM" : "TẮT") + "]"),
                PhotosI18n.t("Quick Toggle 'Zalo' [" + (folders.contains("Zalo") ? "ADDED" : "OFF") + "]",
                        "Bật/tắt nhanh 'Zalo' [" + (folders.contains("Zalo") ? "ĐÃ THÊM" : "TẮT") + "]"),
                PhotosI18n.t("Quick Toggle 'Download' [" + (folders.contains("Download") ? "ADDED" : "OFF") + "]",
                        "Bật/tắt nhanh 'Download' [" + (folders.contains("Download") ? "ĐÃ THÊM" : "TẮT") + "]"),
                PhotosI18n.t("Add Custom Folder Name / Bucket ID", "Thêm tên thư mục / Bucket ID"),
                PhotosI18n.t("Clear All (" + folders.size() + ")", "Xóa hết (" + folders.size() + ")")
        };
        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("Timeline Folder Filter v2", "Lọc thư mục dòng thời gian"),
                PhotosI18n.t("Active (" + folders.size() + "): " + activeSummary,
                        "Đang lọc (" + folders.size() + "): " + activeSummary),
                actions, which -> {
                    if (which == 0) {
                        openLiveMediaStoreFolderPicker();
                        return;
                    } else if (which == 1) {
                        openAddedTimelineFoldersManager();
                        return;
                    } else if (which == 2) {
                        String next = PhotosTimelineFilter.MODE_ALLOWLIST.equals(mode)
                                ? PhotosTimelineFilter.MODE_BLOCKLIST
                                : PhotosTimelineFilter.MODE_ALLOWLIST;
                        PhotosTimelineFilter.setMode(next);
                    } else if (which == 3) {
                        PhotosTimelineFilter.toggleFolder("Screenshots");
                    } else if (which == 4) {
                        PhotosTimelineFilter.toggleFolder("Zalo");
                    } else if (which == 5) {
                        PhotosTimelineFilter.toggleFolder("Download");
                    } else if (which == 6) {
                        promptAddTimelineFolder();
                        return;
                    } else if (which == 7) {
                        PhotosTimelineFilter.setConfiguredFolders(null);
                    }
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER,
                            !PhotosTimelineFilter.getConfiguredFolders().isEmpty());
                    rebuildUi();
                    showTimelineFilterDialog();
                });
    }

    private void openAddedTimelineFoldersManager() {
        final List<String> list = new java.util.ArrayList<>(PhotosTimelineFilter.getConfiguredFolders());
        if (list.isEmpty()) {
            Toast.makeText(host,
                    PhotosI18n.t("No timeline folders added yet.", "Chưa có thư mục nào trong danh sách lọc."),
                    Toast.LENGTH_SHORT).show();
            showTimelineFilterDialog();
            return;
        }
        final String[] labels = list.toArray(new String[0]);
        final boolean[] checked = new boolean[list.size()];
        for (int i = 0; i < checked.length; i++) checked[i] = true;
        PhotosAuroraModal.showMultiChoice(host,
                PhotosI18n.t("Added Timeline Folders", "Các thư mục lọc đã thêm"),
                PhotosI18n.t("Uncheck any folder to remove it from the filter", "Bỏ tick thư mục để xóa khỏi danh sách lọc"),
                labels, checked, PhotosI18n.t("Save", "Lưu"), result -> {
                    Set<String> kept = new java.util.LinkedHashSet<>();
                    for (int i = 0; i < list.size(); i++) {
                        if (result[i]) kept.add(list.get(i));
                    }
                    PhotosTimelineFilter.setConfiguredFolders(kept);
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, !kept.isEmpty());
                    rebuildUi();
                    showTimelineFilterDialog();
                });
    }

    private void openLiveMediaStoreFolderPicker() {
        Toast.makeText(host, PhotosI18n.t("Scanning device media folders\u2026", "Đang quét thư mục ảnh/video trên máy\u2026"),
                Toast.LENGTH_SHORT).show();
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        new Thread(() -> {
            final List<PhotosTimelineFilter.DeviceFolder> folders = PhotosTimelineFilter.scanDeviceMediaFolders(appCtx);
            host.runOnUiThread(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                if (folders.isEmpty()) {
                    Toast.makeText(host, PhotosI18n.t("No MediaStore folders discovered (grant media permission first).",
                            "Không tìm thấy thư mục MediaStore (kiểm tra quyền đọc ảnh/video)."), Toast.LENGTH_LONG).show();
                    return;
                }
                Set<String> current = PhotosTimelineFilter.getConfiguredFolders();
                final int n = Math.min(folders.size(), 40);
                final String[] labels = new String[n];
                final boolean[] checked = new boolean[n];
                for (int i = 0; i < n; i++) {
                    PhotosTimelineFilter.DeviceFolder df = folders.get(i);
                    labels[i] = df.displayName + " (" + df.itemCount + ")";
                    checked[i] = current.contains(df.displayName) || current.contains(df.bucketId);
                }
                PhotosAuroraModal.showMultiChoice(host,
                        PhotosI18n.t("Select MediaStore Folders", "Chọn thư mục MediaStore"),
                        PhotosI18n.t("Mode: " + PhotosTimelineFilter.getMode().toUpperCase(Locale.ROOT),
                                "Chế độ: " + (PhotosTimelineFilter.MODE_ALLOWLIST.equals(PhotosTimelineFilter.getMode()) ? "CHỈ HIỆN" : "ẨN KHỎI LƯỚI")),
                        labels, checked, PhotosI18n.t("Apply", "Áp dụng"), result -> {
                            java.util.Set<String> chosen = new java.util.LinkedHashSet<>();
                            for (int i = 0; i < n; i++) {
                                if (result[i]) {
                                    chosen.add(folders.get(i).displayName);
                                }
                            }
                            PhotosTimelineFilter.setConfiguredFolders(chosen);
                            PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, !chosen.isEmpty());
                            rebuildUi();
                            Toast.makeText(host,
                                    PhotosI18n.t("Timeline filter updated (" + chosen.size() + " folders) \u2014 restart Photos",
                                            "Đã lưu lọc thư mục (" + chosen.size() + " thư mục) \u2014 khởi động lại Photos"),
                                    Toast.LENGTH_LONG).show();
                        });
            });
        }, "PhotosX0R-FolderScan").start();
    }

    private void showCleanShareExifStudioDialog() {
        boolean autoOn = PhotosSettings.isFeatureActive(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE);
        String[] actions = {
                PhotosI18n.t("Auto-Scrub EXIF/GPS on Share: " + (autoOn ? "ON" : "OFF"),
                        "Tự xóa EXIF/GPS khi chia sẻ: " + (autoOn ? "BẬT" : "TẮT")),
                PhotosI18n.t("Inspect & Scrub JPEG Manually (SAF Picker)",
                        "Chọn ảnh JPEG soi & xóa EXIF thủ công"),
                PhotosI18n.t("Audit Latest Gallery Photo (EXIF / GPS / XMP)",
                        "Kiểm tra nhanh ảnh mới nhất trong thư viện")
        };
        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("Clean Share & EXIF Studio", "Chia sẻ sạch & Bảo mật EXIF"),
                PhotosI18n.t("Strip GPS, camera & device metadata offline", "Tẩy sạch vị trí GPS & thông số máy ảnh ngoại tuyến"),
                actions, which -> {
                    if (which == 0) {
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE, !autoOn);
                        rebuildUi();
                        showCleanShareExifStudioDialog();
                    } else if (which == 1 && host instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) host).launchSafPickExifJpeg();
                    } else if (which == 2) {
                        PhotosWaveVController.openLatestExifPrivacyPreviewDialog(host);
                    }
                });
    }

    private void showBottomNavStudioDialog() {
        final String[] tabKeys = {
                PhotosBottomNavController.TAB_ASK,
                PhotosBottomNavController.TAB_CREATE,
                PhotosBottomNavController.TAB_UPDATES,
                PhotosBottomNavController.TAB_COLLECTIONS,
                PhotosBottomNavController.TAB_SEARCH
        };
        final String[] labels = {
                PhotosI18n.t("Hide 'Ask' (AI) tab", "Ẩn tab 'Hỏi' (AI)"),
                PhotosI18n.t("Hide 'Create' tab", "Ẩn tab 'Tạo'"),
                PhotosI18n.t("Hide 'Updates / Sharing' tab", "Ẩn tab 'Cập nhật / Chia sẻ'"),
                PhotosI18n.t("Hide 'Collections' tab", "Ẩn tab 'Bộ sưu tập'"),
                PhotosI18n.t("Hide 'Search' tab", "Ẩn tab 'Tìm kiếm'")
        };
        Set<String> hidden = PhotosSettings.getHiddenNavTabs();
        final boolean[] checked = new boolean[tabKeys.length];
        for (int i = 0; i < tabKeys.length; i++) {
            checked[i] = hidden.contains(tabKeys[i]);
        }
        PhotosAuroraModal.showMultiChoice(host,
                PhotosI18n.t("Bottom Navigation Bar", "Ẩn tab thanh điều hướng dưới"),
                PhotosI18n.t("Toggle tabs to hide from Google Photos bottom bar", "Bật công tắc để ẩn tab khỏi thanh dưới Google Photos"),
                labels, checked, PhotosI18n.t("Apply", "Áp dụng"), result -> {
                    Set<String> next = new java.util.HashSet<>();
                    for (int i = 0; i < tabKeys.length; i++) {
                        if (result[i]) next.add(tabKeys[i]);
                    }
                    PhotosSettings.setHiddenNavTabs(next);
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.CUSTOMIZE_BOTTOM_NAV, !next.isEmpty());
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                });
    }

    private void showDcimAndBackupCapDialog() {
        java.util.List<String> labels = new java.util.ArrayList<>();
        java.util.List<Runnable> handlers = new java.util.ArrayList<>();
        if (PhotosSettings.isApplied(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM)) {
            labels.add(PhotosI18n.t("DCIM Mode: Only DCIM/Camera counts as Camera (Recommended)",
                    "Chế độ DCIM: Chỉ DCIM/Camera là Máy ảnh (Khuyên dùng)"));
            handlers.add(() -> {
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM, true);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ENABLE_DCIM_BACKUP_CONTROL, false);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.FIX_DCIM_CLASSIFICATION, false);
            });
            labels.add(PhotosI18n.t("DCIM Mode: Full manual per-subfolder toggles",
                    "Chế độ DCIM: Toàn quyền công tắc từng thư mục con"));
            handlers.add(() -> {
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM, true);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ENABLE_DCIM_BACKUP_CONTROL, true);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.FIX_DCIM_CLASSIFICATION, true);
            });
            labels.add(PhotosI18n.t("DCIM Mode: Stock Google Photos",
                    "Chế độ DCIM: Mặc định Google Photos"));
            handlers.add(() -> {
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM, false);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ENABLE_DCIM_BACKUP_CONTROL, false);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.FIX_DCIM_CLASSIFICATION, false);
            });
        }
        if (PhotosSettings.isApplied(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP)) {
            labels.add(PhotosI18n.t("Video Backup Cap: Unlimited (Up to 10 GiB 4K)",
                    "Giới hạn sao lưu Video: Không giới hạn (tới 10 GiB 4K)"));
            handlers.add(() -> {
                PhotosSettings.setVideoBackupCapMb(-1);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP, false);
            });
            labels.add(PhotosI18n.t("Video Backup Cap: Skip videos > 50 MB",
                    "Giới hạn sao lưu Video: Bỏ qua video > 50 MB"));
            handlers.add(() -> {
                PhotosSettings.setVideoBackupCapMb(50);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP, true);
            });
            labels.add(PhotosI18n.t("Video Backup Cap: Skip videos > 200 MB",
                    "Giới hạn sao lưu Video: Bỏ qua video > 200 MB"));
            handlers.add(() -> {
                PhotosSettings.setVideoBackupCapMb(200);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP, true);
            });
            labels.add(PhotosI18n.t("Video Backup Cap: Skip videos > 500 MB",
                    "Giới hạn sao lưu Video: Bỏ qua video > 500 MB"));
            handlers.add(() -> {
                PhotosSettings.setVideoBackupCapMb(500);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP, true);
            });
            labels.add(PhotosI18n.t("Video Backup Cap: Photos Only (Skip all videos)",
                    "Giới hạn sao lưu Video: Chỉ sao lưu ảnh (Bỏ mọi video)"));
            handlers.add(() -> {
                PhotosSettings.setVideoBackupCapMb(0);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP, true);
            });
        }
        if (PhotosSettings.isApplied(PhotosPatchFeature.SMART_POWER_NETWORK_BACKUP)) {
            boolean chgOnly = PhotosSettings.isBackupChargingOnly();
            labels.add(PhotosI18n.t("Power Gate: Charging Only (" + (chgOnly ? "ON" : "OFF") + ")",
                    "Cổng Nguồn Sao lưu: Chỉ sao lưu khi cắm sạc (" + (chgOnly ? "BẬT" : "TẮT") + ")"));
            handlers.add(() -> {
                PhotosSettings.setBackupChargingOnly(!chgOnly);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_POWER_NETWORK_BACKUP, true);
            });
            int curMinBat = PhotosSettings.getBackupMinBatteryPct();
            int nextMinBat = curMinBat == 0 ? 30 : (curMinBat == 30 ? 50 : (curMinBat == 50 ? 80 : 0));
            labels.add(PhotosI18n.t("Power Gate: Min Battery (" + (curMinBat > 0 ? (curMinBat + "%") : "OFF") + " -> "
                            + (nextMinBat > 0 ? (nextMinBat + "%") : "OFF") + ")",
                    "Cổng Nguồn Sao lưu: Pin tối thiểu (" + (curMinBat > 0 ? (curMinBat + "%") : "TẮT") + " -> "
                            + (nextMinBat > 0 ? (nextMinBat + "%") : "TẮT") + ")"));
            handlers.add(() -> {
                PhotosSettings.setBackupMinBatteryPct(nextMinBat);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_POWER_NETWORK_BACKUP, true);
            });
            boolean blockMetered = PhotosSettings.isBackupBlockMeteredOrRoaming();
            labels.add(PhotosI18n.t("Network Gate: Block Metered / Roaming (" + (blockMetered ? "ON" : "OFF") + ")",
                    "Cổng Mạng Sao lưu: Chặn 4G/5G tính phí & Roaming (" + (blockMetered ? "BẬT" : "TẮT") + ")"));
            handlers.add(() -> {
                PhotosSettings.setBackupBlockMeteredOrRoaming(!blockMetered);
                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SMART_POWER_NETWORK_BACKUP, true);
            });
        }
        if (labels.isEmpty()) return;
        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("DCIM, Video Cap & Power Gate", "DCIM, Giới hạn Video & Cổng Nguồn"),
                PhotosI18n.t("Control Camera DCIM, max video size & charging/network backup rules",
                        "Kiểm soát thư mục DCIM, dung lượng video & điều kiện pin/mạng sao lưu"),
                labels.toArray(new String[0]), which -> {
                    if (which >= 0 && which < handlers.size()) {
                        handlers.get(which).run();
                    }
                    rebuildUi();
                    showDcimAndBackupCapDialog();
                });
    }

    private void showTagsAndZipMenu() {
        String[] ops = {
                PhotosI18n.t("1. Offline Photo #Tags & Notes Vault (JSON + JPEG COM)",
                        "1. Sổ tay #Tag & Ghi chú Ảnh (Ngoại tuyến + nhúng JPEG)"),
                PhotosI18n.t("2. Clean-EXIF Album .ZIP Packager (Pick 1–50 Photos)",
                        "2. Đóng gói Album ảnh sạch EXIF thành .ZIP (1–50 ảnh)"),
                PhotosI18n.t("3. Batch Export Entire Album / Folder to .ZIP (No 50-Photo Limit)",
                        "3. Xuất trọn bộ Album / Thư mục ra .ZIP (Không giới hạn 50 ảnh)")
        };
        PhotosAuroraModal.showActions(host,
                PhotosI18n.t("#Tags Vault & Clean Album .ZIP", "#Tag Ảnh & Đóng gói Album .ZIP"),
                PhotosI18n.t("Organize receipts/docs offline & package EXIF-clean or full-album ZIP archives",
                        "Gắn thẻ #hoadon/#cccd ngoại tuyến & nén trọn bộ album .ZIP vào Downloads"),
                ops, which -> {
                    if (which == 0) {
                        PhotosTagsAndNotesEngine.openTagsAndNotesStudio(host);
                    } else if (which == 1 && host instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) host).launchSafPickZipAlbumPhotos();
                    } else if (which == 2) {
                        PhotosAlbumAndAutoArchiveStudio.openAlbumZipExporter(host);
                    }
                });
    }

    private void showLauncherIconStudioDialog() {
        boolean hasAliases = PhotosIconManager.hasDeclaredAliases(host);
        int cur = PhotosIconManager.getSelectedIndex(host);
        String[] labels = new String[PhotosIconManager.KEYS.length];
        for (int i = 0; i < PhotosIconManager.KEYS.length; i++) {
            labels[i] = PhotosIconManager.displayName(i, isViUi());
        }
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Adaptive Launcher Icons", "Đổi biểu tượng ứng dụng"),
                PhotosI18n.t("6 adaptive vector icons", "6 biểu tượng vector thích ứng không cần root"),
                labels, cur, which -> {
                    if (!hasAliases) {
                        Toast.makeText(host,
                                PhotosI18n.t("Enable 'Custom app name & launcher icons' when patching in Morphe Manager.",
                                        "Hãy tích chọn bản vá 'Custom app name & launcher icons' khi vá bằng Morphe Manager."),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (PhotosIconManager.selectPreset(host, which)) {
                        Toast.makeText(host,
                                PhotosI18n.t("Launcher icon updated to " + PhotosIconManager.displayName(which, false),
                                        "Đã đổi biểu tượng sang " + PhotosIconManager.displayName(which, true)),
                                Toast.LENGTH_SHORT).show();
                        rebuildUi();
                    }
                }, null, null);
    }

    private String formatBackupCapShort(boolean vi) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.SMART_VIDEO_BACKUP_CAP)) {
            return vi ? "Video 10 GiB \u2022 DCIM" : "10 GiB 4K \u2022 DCIM";
        }
        int cap = PhotosSettings.getVideoBackupCapMb();
        if (cap == 0) return vi ? "Chỉ sao lưu ảnh" : "Photos Only";
        if (cap > 0) return vi ? ("Video \u2264 " + cap + " MB") : ("Video \u2264 " + cap + " MB");
        return vi ? "Video 10 GiB \u2022 DCIM" : "10 GiB 4K \u2022 DCIM";
    }

    private void promptAddTimelineFolder() {
        PhotosAuroraModal.showInput(host,
                PhotosI18n.t("Add Timeline Folder", "Thêm thư mục dòng thời gian"),
                PhotosI18n.t("Enter folder name or Android Bucket ID", "Nhập tên thư mục ảnh hoặc Bucket ID"),
                "e.g. Telegram, Pictures", "", 0, 120,
                PhotosI18n.t("Add", "Thêm"), raw -> {
                    String val = raw != null ? raw.trim() : "";
                    if (!val.isEmpty()) {
                        PhotosTimelineFilter.addFolder(val);
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
                        rebuildUi();
                    }
                    showTimelineFilterDialog();
                });
    }

    private void showDeviceProfileStudioDialog() {
        String[] profileIds = {
                PhotosDeviceProfileEngine.PROFILE_HYBRID_4K_AI,
                PhotosDeviceProfileEngine.PROFILE_AUTO,
                PhotosDeviceProfileEngine.PROFILE_PIXEL_XL,
                PhotosDeviceProfileEngine.PROFILE_PIXEL_5,
                PhotosDeviceProfileEngine.PROFILE_PIXEL_9_PRO_XL,
                PhotosDeviceProfileEngine.PROFILE_PIXEL_10_PRO_XL,
                PhotosDeviceProfileEngine.PROFILE_STOCK
        };
        String current = PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)
                ? PhotosSettings.getDeviceProfile()
                : PhotosDeviceProfileEngine.PROFILE_STOCK;
        int curIdx = 0;
        for (int i = 0; i < profileIds.length; i++) {
            if (profileIds[i].equals(current)) {
                curIdx = i;
                break;
            }
        }
        String[] labels = {
                PhotosI18n.t(PhotosDeviceProfileEngine.SPEC_HYBRID_4K_AI.labelEn, PhotosDeviceProfileEngine.SPEC_HYBRID_4K_AI.labelVi),
                PhotosI18n.t(PhotosDeviceProfileEngine.SPEC_AUTO_PIXEL_XL_4K.labelEn, PhotosDeviceProfileEngine.SPEC_AUTO_PIXEL_XL_4K.labelVi),
                PhotosI18n.t(PhotosDeviceProfileEngine.SPEC_PIXEL_XL.labelEn, PhotosDeviceProfileEngine.SPEC_PIXEL_XL.labelVi),
                PhotosI18n.t(PhotosDeviceProfileEngine.SPEC_PIXEL_5.labelEn, PhotosDeviceProfileEngine.SPEC_PIXEL_5.labelVi),
                PhotosI18n.t(PhotosDeviceProfileEngine.SPEC_PIXEL_9_PRO_XL.labelEn, PhotosDeviceProfileEngine.SPEC_PIXEL_9_PRO_XL.labelVi),
                PhotosI18n.t(PhotosDeviceProfileEngine.SPEC_PIXEL_10_PRO_XL.labelEn, PhotosDeviceProfileEngine.SPEC_PIXEL_10_PRO_XL.labelVi),
                PhotosI18n.t(PhotosDeviceProfileEngine.SPEC_STOCK.labelEn, PhotosDeviceProfileEngine.SPEC_STOCK.labelVi)
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Pixel Device Profile Engine", "Hồ sơ thiết bị Pixel"),
                PhotosI18n.t("Select spoofed Pixel tier (restart Photos to apply)", "Chọn cấu hình thiết bị Pixel (khởi động lại Photos để áp dụng)"),
                labels, curIdx, which -> {
                    String chosen = profileIds[which];
                    PhotosSettings.setDeviceProfile(chosen);
                    boolean active = !PhotosDeviceProfileEngine.PROFILE_STOCK.equals(chosen);
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, active);
                    boolean isHybrid = PhotosDeviceProfileEngine.PROFILE_HYBRID_4K_AI.equals(chosen);
                    boolean isAiOnlyProfile = PhotosDeviceProfileEngine.PROFILE_PIXEL_10_PRO_XL.equals(chosen)
                            || PhotosDeviceProfileEngine.PROFILE_PIXEL_9_PRO_XL.equals(chosen);
                    if ((isHybrid || isAiOnlyProfile) && PhotosSettings.isApplied(PhotosPatchFeature.HIDE_AI_TOOLS)) {
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_AI_TOOLS, false);
                    }
                    rebuildUi();
                    String msg = isHybrid
                            ? PhotosI18n.t(
                                    "Hybrid 4K + Pixel 10 AI active \u2014 restart Google Photos to apply",
                                    "Đã bật chế độ Hybrid (4K Gốc + Pixel 10 AI) \u2014 khởi động lại Photos để áp dụng"
                            )
                            : isAiOnlyProfile
                                    ? PhotosI18n.t(
                                            "AI Studio profile (" + chosen + ") active \u2014 keep Backup OFF & restart Photos",
                                            "Đã bật xưởng AI (" + chosen + ") \u2014 hãy tắt Sao lưu & khởi động lại Photos"
                                    )
                                    : PhotosI18n.t(
                                            "Profile set to " + chosen + " \u2014 restart Google Photos to refresh backup tier",
                                            "Đã chọn hồ sơ " + chosen + " \u2014 khởi động lại Google Photos để làm mới gói sao lưu"
                                    );
                    Toast.makeText(host, msg, Toast.LENGTH_LONG).show();
                },
                PhotosI18n.t("Telemetry", "Trạng thái"), () ->
                        PhotosAuroraModal.showMessage(host,
                                PhotosI18n.t("Device Profile Telemetry", "Trạng thái hồ sơ thiết bị"),
                                PhotosI18n.t("Live spoofed Build properties", "Thông số giả lập hiện tại"),
                                PhotosDeviceProfileEngine.formatDiagnosticLine(), true,
                                PhotosI18n.t("Close", "Đóng"), null, null, null, null, null));
    }

    private void showHiddenLabsModal() {
        final String[] keys = {
                PhotosSettings.KEY_LAB_UDON_MAGIC,
                PhotosSettings.KEY_LAB_FONDUE_KEPLER,
                PhotosSettings.KEY_LAB_VIDEO_AUDIO_AI,
                PhotosSettings.KEY_LAB_HDR_PRO_TONE,
                PhotosSettings.KEY_LAB_ASK_PHOTOS_EXT,
                PhotosSettings.KEY_LAB_FACE_RETOUCH_CROP,
                PhotosSettings.KEY_LAB_VIDEO_PRO_BOOST,
                PhotosSettings.KEY_LAB_TIMELINE_FACE_UI
        };
        final String[] hitKeys = {
                "lab_udon", "lab_fondue_kepler", "lab_video_audio", "lab_hdr_pro", "lab_ask_ext",
                "lab_face_crop", "lab_video_pro", "lab_timeline_face"
        };
        final String[] titles = {
                PhotosI18n.t("Magic Editor / Udon & Eraser v3 (12)", "Magic Editor / Udon & Tẩy v3 (12)"),
                PhotosI18n.t("Best Take (fondue) & Zoom Enhance (kepler) (5)", "Best Take & Zoom Enhance (5)"),
                PhotosI18n.t("Video Unblur, Audio Eraser & Spotlight (7)", "Khử mờ Video, Lọc âm & Spotlight (7)"),
                PhotosI18n.t("HDRify, Pro Tone, Blur & Quality (16)", "HDRify, Pro Tone, Xóa phông & Chất lượng (16)"),
                PhotosI18n.t("Ask Photos 1-Up, Stories & Agentic (8)", "Ask Photos 1-Up, Stories & Agentic (8)"),
                PhotosI18n.t("Face Retouch & Smart Auto/Multi Crop (6)", "Làm đẹp khuôn mặt & Cắt ảnh AI (6)"),
                PhotosI18n.t("Pro Zoom, Video Boost & 1080p Skip Transcode (8)", "Zoom Pro, Video Boost & Bỏ nén 1080p (8)"),
                PhotosI18n.t("Adaptive Timeline Zoom & Face Grouping UI (5)", "Thu phóng Dòng thời gian & Nhóm mặt mới (5)")
        };
        String[] rows = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            boolean on = PhotosSettings.isLabEnabled(keys[i]);
            int hits = PhotosHooks.getHitCount(hitKeys[i]);
            rows[i] = (on ? "[ON] " : "[OFF] ") + titles[i] + "  (hits: " + hits + ")";
        }
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Hidden Labs (64 Flags)", "Cờ Ẩn Labs (64 Cờ)"),
                PhotosI18n.t("Tap any group to toggle live (restart Photos to refresh cached flags)",
                        "Chạm từng nhóm để bật/tắt trực tiếp (khởi động lại Photos để áp dụng)"),
                rows, -1, which -> {
                    boolean next = !PhotosSettings.isLabEnabled(keys[which]);
                    PhotosSettings.setLabEnabled(keys[which], next);
                    showHiddenLabsModal();
                },
                PhotosI18n.t("Presets", "Bộ Preset"), this::showFlagPresetModal);
    }

    static void applyFlagPreset(String presetId) {
        if ("clean_minimal".equals(presetId)) {
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_UDON_MAGIC, false);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_FONDUE_KEPLER, false);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_VIDEO_AUDIO_AI, false);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_HDR_PRO_TONE, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_ASK_PHOTOS_EXT, false);
        } else if ("pro_editor".equals(presetId)) {
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_UDON_MAGIC, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_FONDUE_KEPLER, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_VIDEO_AUDIO_AI, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_HDR_PRO_TONE, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_ASK_PHOTOS_EXT, false);
        } else {
            // ultra_pixel / modern_ui: enable all 5 lab groups
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_UDON_MAGIC, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_FONDUE_KEPLER, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_VIDEO_AUDIO_AI, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_HDR_PRO_TONE, true);
            PhotosSettings.setLabEnabled(PhotosSettings.KEY_LAB_ASK_PHOTOS_EXT, true);
        }
    }

    private void showFlagPresetModal() {
        final String[] ids = {"ultra_pixel", "pro_editor", "modern_ui", "clean_minimal"};
        String[] labels = {
                PhotosI18n.t("Ultra Pixel (All 52 Hidden Flags ON)", "Ultra Pixel (Bật sạch toàn bộ 52 cờ ẩn)"),
                PhotosI18n.t("Pro Editor (AI Editor/HDR/Video ON, Ask OFF)", "Pro Editor (Bật Editor/HDR/Video, tắt Ask AI)"),
                PhotosI18n.t("Modern UI (All Labs + Floating Pill Dock)", "Modern UI (Bật đủ Labs + Thanh điều hướng nổi)"),
                PhotosI18n.t("Clean Minimal (Quality ON, Generative AI OFF)", "Clean Minimal (Giữ chất lượng cao, tắt AI tạo sinh)")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Aurora Flag Preset Profiles", "Bộ Cấu Hình Nhanh Aurora Labs"),
                PhotosI18n.t("1-tap curated flag presets (restart Photos to apply)", "Chọn nhanh cấu hình cờ ẩn (khởi động lại Photos để áp dụng)"),
                labels, -1, which -> {
                    applyFlagPreset(ids[which]);
                    if ("modern_ui".equals(ids[which])) {
                        PhotosSettings.setDockStyle("pill");
                    }
                    Toast.makeText(host, PhotosI18n.t("Applied preset: " + ids[which], "Đã áp dụng preset: " + ids[which]), Toast.LENGTH_SHORT).show();
                    showHiddenLabsModal();
                },
                PhotosI18n.t("Back", "Quay lại"), this::showHiddenLabsModal);
    }

    private void showDockAndTypographyModal() {
        final String[] dockIds = {"stock", "pill", "compact", "icon_only"};
        String curDock = PhotosSettings.getDockStyle();
        String curFont = PhotosSettings.getStoryTypography();
        String[] rows = {
                PhotosI18n.t("Dock: Stock Default", "Thanh dưới: Mặc định gốc") + ("stock".equals(curDock) ? " [ON]" : ""),
                PhotosI18n.t("Dock: Aurora Floating Pill", "Thanh dưới: Nổi bo tròn (Floating Pill)") + ("pill".equals(curDock) ? " [ON]" : ""),
                PhotosI18n.t("Dock: Compact Slim", "Thanh dưới: Thu gọn (Compact)") + ("compact".equals(curDock) ? " [ON]" : ""),
                PhotosI18n.t("Dock: Minimal Icon-Only", "Thanh dưới: Tối giản chỉ hiện icon") + ("icon_only".equals(curDock) ? " [ON]" : ""),
                PhotosI18n.t("Story Font: Clean Sans", "Font Stories: Clean Sans") + ("clean_sans".equals(curFont) ? " [ON]" : ""),
                PhotosI18n.t("Story Font: Editorial Serif", "Font Stories: Editorial Serif") + ("editorial_serif".equals(curFont) ? " [ON]" : ""),
                PhotosI18n.t("Story Font: Mono Tech", "Font Stories: Mono Tech") + ("mono_tech".equals(curFont) ? " [ON]" : "")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Aurora Dock & Story Typography", "Thanh Nổi Aurora & Font Stories"),
                PhotosI18n.t("Customize navigation bar style & Stories typeface live",
                        "Tùy biến kiểu thanh điều hướng dưới & font chữ Stories"),
                rows, -1, which -> {
                    if (which < 4) {
                        PhotosSettings.setDockStyle(dockIds[which]);
                        PhotosRuntime.refreshActiveWindow();
                    } else if (which == 4) {
                        PhotosSettings.setStoryTypography("clean_sans");
                    } else if (which == 5) {
                        PhotosSettings.setStoryTypography("editorial_serif");
                    } else {
                        PhotosSettings.setStoryTypography("mono_tech");
                    }
                    showDockAndTypographyModal();
                },
                PhotosI18n.t("Close", "Đóng"), null);
    }
}
