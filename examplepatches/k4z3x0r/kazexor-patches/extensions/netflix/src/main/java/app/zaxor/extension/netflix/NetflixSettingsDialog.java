/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSettingsDialog.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

/**
 * In-app bilingual Control Hub for Zaxor Netflix patches.
 */
@SuppressWarnings("unused")
public final class NetflixSettingsDialog {

    private static volatile WeakReference<android.app.Dialog> activeDialog;

    private NetflixSettingsDialog() {
    }

    public static void dismissActive() {
        WeakReference<android.app.Dialog> ref = activeDialog;
        activeDialog = null;
        android.app.Dialog d = ref != null ? ref.get() : null;
        if (d != null) {
            try {
                if (d.isShowing()) {
                    d.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void show(final Activity activity) {
        show(activity, null);
    }

    static AuroraTokens.BrandSpec brandSpec(Context ctx) {
        boolean vi = NetflixI18n.LANG_VI.equals(NetflixSettings.getLanguage())
                || (NetflixI18n.LANG_AUTO.equals(NetflixSettings.getLanguage())
                && Locale.getDefault().getLanguage().startsWith("vi"));
        String hostVer = AuroraHubChrome.resolveHostVersion(ctx);
        String[] changelog = vi
                ? new String[]{
                        "Aurora v5.0 Spatial Glass: 50 bản vá Netflix, Kính 120Hz & API 31+ Blur",
                        "Chế Độ An Toàn 1 Chạm, Khám Bệnh Hook & Sao lưu hồ sơ .kxprof xuyên thiết bị",
                        "Thẻ giải thích kép Khi BẬT / Khi TẮT trực tiếp trên từng công tắc, hỗ trợ 222+ ngôn ngữ chuẩn RTL",
                        "Hệ sinh thái Netflix Aurora: Tự động bỏ qua Intro/Recap, Chặn QC, HDR/Codec, Hẹn giờ ngủ & Khóa ứng dụng"
                }
                : new String[]{
                        "Aurora v5.0 Spatial Glass: 50 Netflix patches & API 31+ Blur",
                        "1-Tap Aurora Safe Mode, Live Hook Health & CrashGuard Telemetry, and Portable .kxprof Profile Backup",
                        "Inline When ON / When OFF dual behavior cards on every toggle across 222+ languages & RTL",
                        "Full Netflix Aurora suite: Auto-Skip, Ad Blocker, HDR/Codecs, Sleep Timer, Watch Stats & App Lock"
                };
        return new AuroraTokens.BrandSpec(
                "Netflix Aurora",
                vi ? "Aurora v5.0 • 50 bản vá • Không cần Root" : "Aurora v5.0 • 50 patches • Non-Root",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFE50914,
                0xFFF43F5E,
                0xFFF59E0B,
                "https://github.com/K4Z3X0R/kazexor-patches",
                changelog
        );
    }

    private static AuroraTokens.AuroraPalette activePalette(Context ctx) {
        return AuroraTokens.resolve(ctx, true, AuroraConfig.load(ctx), brandSpec(ctx));
    }

    static boolean isViUi() {
        return NetflixI18n.isVietnamese();
    }

    public static void show(final Activity activity, final Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
            return;
        }
        dismissActive();
        NetflixSettings.init(activity);
        final Context ctx = activity;

        final AuroraConfig initCfg = AuroraConfig.load(ctx);
        final AuroraTokens.AuroraPalette initPal = AuroraTokens.resolve(ctx, true, initCfg, brandSpec(ctx));
        final android.widget.FrameLayout hostFrame = new android.widget.FrameLayout(ctx);

        final android.app.Dialog dialog = AuroraComponents.createFullscreenDialog(activity, initPal, initCfg);
        dialog.setContentView(hostFrame);

        final String[] activeFilterRef = {"ALL"};
        final String[] queryRef = {""};
        final Runnable[] renderAllRef = new Runnable[1];

        renderAllRef[0] = () -> {
            AuroraConfig cfg = AuroraConfig.load(ctx);
            AuroraTokens.BrandSpec brand = brandSpec(ctx);
            AuroraTokens.AuroraPalette p = AuroraTokens.resolve(ctx, true, cfg, brand);
            hostFrame.removeAllViews();

            Window w = dialog.getWindow();
            if (w != null) {
                AuroraMotion.applyWindowChrome(w, p, cfg);
                w.setBackgroundDrawable(AuroraGraphics.makeCanvasBackground(p));
            }

            LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            if (AuroraConfig.hasLanguageModeStored(activity)) {
                String globalLang = AuroraConfig.getLanguageMode(activity);
                if (!globalLang.equals(NetflixSettings.getLanguage())) {
                    NetflixSettings.setLanguage(globalLang);
                }
            } else {
                String appLang = NetflixSettings.getLanguage();
                if (!app.zaxor.aurora.AuroraI18n.LANG_AUTO.equals(appLang)) {
                    AuroraConfig.setLanguageMode(activity, appLang);
                }
            }
            app.zaxor.aurora.AuroraI18n.applyLayoutDirection(root,
                    app.zaxor.aurora.AuroraI18n.resolveForAurora(activity, isViUi()));
            root.setBackground(AuroraGraphics.makeCanvasBackground(p));
            AuroraMotion.applySafeSystemBarInsets(root, 14, 12, 12, 680);

            app.zaxor.aurora.AuroraSafeMode.registerAppHandler(brand.appName,
                    (c, safe) -> NetflixSettings.setPaused(safe));
            app.zaxor.aurora.AuroraProfileBackup.registerAppAdapter(brand.appName,
                    app.zaxor.aurora.AuroraProfileBackup.sharedPrefsAdapter(NetflixSettings.PREFS_NAME));
            app.zaxor.aurora.AuroraPresetProfiles.registerAppHandler(brand.appName, (c, presetId) -> {
                int changed = 0;
                if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_STEALTH.equals(presetId)) {
                    NetflixPatchFeature[] fs = {
                            NetflixPatchFeature.BLOCK_TELEMETRY,
                            NetflixPatchFeature.HIDE_DEVICE_IDS,
                            NetflixPatchFeature.SANITIZE_SHARE_LINKS,
                            NetflixPatchFeature.BLOCK_PROMO_NOTIFICATIONS
                    };
                    for (NetflixPatchFeature f : fs) {
                        if (NetflixSettings.isApplied(f)) {
                            NetflixSettings.setFeatureEnabled(f, true);
                            changed++;
                        }
                    }
                } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_OLED_SMOOTH.equals(presetId)) {
                    NetflixPatchFeature[] fs = {
                            NetflixPatchFeature.AMOLED_DARK_THEME,
                            NetflixPatchFeature.APP_REFRESH_RATE,
                            NetflixPatchFeature.CINEMA_NIGHT_FILTER
                    };
                    for (NetflixPatchFeature f : fs) {
                        if (NetflixSettings.isApplied(f)) {
                            NetflixSettings.setFeatureEnabled(f, true);
                            changed++;
                        }
                    }
                } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_WORK_FOCUS.equals(presetId)) {
                    NetflixPatchFeature[] fs = {
                            NetflixPatchFeature.SKIP_ADS,
                            NetflixPatchFeature.HIDE_PAUSE_ADS,
                            NetflixPatchFeature.DECLUTTER_HOME_FEED,
                            NetflixPatchFeature.MUTE_FEED_TRAILERS,
                            NetflixPatchFeature.BLOCK_UMA_POPUPS,
                            NetflixPatchFeature.HOUSEHOLD_PROMPT_GUARD
                    };
                    for (NetflixPatchFeature f : fs) {
                        if (NetflixSettings.isApplied(f)) {
                            NetflixSettings.setFeatureEnabled(f, true);
                            changed++;
                        }
                    }
                } else if (app.zaxor.aurora.AuroraPresetProfiles.PRESET_BATTERY_SAVER.equals(presetId)) {
                    if (NetflixSettings.isApplied(NetflixPatchFeature.DISABLE_AUTOPLAY)) {
                        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DISABLE_AUTOPLAY, true);
                        changed++;
                    }
                    if (NetflixSettings.isApplied(NetflixPatchFeature.DISABLE_SMART_DOWNLOADS)) {
                        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.DISABLE_SMART_DOWNLOADS, true);
                        changed++;
                    }
                    if (NetflixSettings.isApplied(NetflixPatchFeature.AMOLED_DARK_THEME)) {
                        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AMOLED_DARK_THEME, true);
                        changed++;
                    }
                }
                return changed;
            });
            app.zaxor.aurora.AuroraCrashFlightRecorder.registerIsolator(brand.appName, (c, featureId) -> {
                for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
                    if (f.id.equals(featureId) && NetflixSettings.isApplied(f)) {
                        NetflixSettings.setFeatureEnabled(f, false);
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
                            return "paused=" + NetflixSettings.isPaused()
                                    + ", active=" + NetflixSettings.getActiveFeatureCount()
                                    + "/" + NetflixSettings.getAppliedCount()
                                    + ", speed=" + NetflixSettings.getPersistentSpeedX100() + "%"
                                    + ", audioBoostDb=" + NetflixSettings.getAudioBoostDb()
                                    + ", refresh=" + NetflixSettings.getRefreshRateMode();
                        }

                        @Override
                        public String getLastErrorExcerpt() {
                            String dump = NetflixLogger.dump();
                            return "(empty)".equals(dump) ? "" : dump;
                        }
                    });

            // 1. Living Aurora Hero Control Dashboard (unified Bento Dock: Theme, Language, Support)
            final android.widget.FrameLayout heroHost = new android.widget.FrameLayout(ctx);
            final Runnable rebuildHero = () -> {
                heroHost.removeAllViews();
                heroHost.addView(AuroraHubChrome.buildHeroDashboard(
                        activity, brand, cfg, p,
                        NetflixSettings.getActiveFeatureCount(),
                        NetflixSettings.getAppliedCount(),
                        isViUi(),
                        () -> renderAllRef[0].run(),
                        dialog::dismiss));
            };
            rebuildHero.run();
            root.addView(heroHost);
            root.addView(AuroraComponents.makeButton(ctx, p,
                    isViUi() ? "🧪 Mở Cài Đặt & Chẩn Đoán Ẩn Netflix" : "🧪 Open Netflix Hidden Settings & Diagnostics",
                    1, v -> {
                        try {
                            android.content.Intent i = new android.content.Intent();
                            i.setClassName(activity.getPackageName(), "com.netflix.mediaclient.ui.settings.SettingsActivity");
                            activity.startActivity(i);
                        } catch (Throwable ignored) {
                            android.widget.Toast.makeText(activity,
                                    isViUi() ? "Menu ẩn bị hạn chế trên bản build này" : "Hidden diagnostics menu restricted on this build",
                                    android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }));

            // 2. Pinned Frosted Aurora Search Row (full width; unified Language tile lives in Hero Dock)
            LinearLayout searchRow = new LinearLayout(ctx);
            searchRow.setOrientation(LinearLayout.HORIZONTAL);
            searchRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            searchLp.topMargin = dp(ctx, 10);
            searchRow.setLayoutParams(searchLp);

            final LinearLayout listContainer = new LinearLayout(ctx);
            listContainer.setOrientation(LinearLayout.VERTICAL);
            final android.widget.FrameLayout chipStripHost = new android.widget.FrameLayout(ctx);

            final Runnable[] rebuildListRef = new Runnable[1];
            final Runnable[] rebuildListOnlyRef = new Runnable[1];
            final Runnable[] rebuildChipsRef = new Runnable[1];

            final String effUiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(ctx, NetflixI18n.isVietnamese());
            LinearLayout searchBar = AuroraComponents.makeSearchBar(ctx, p,
                    app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_SEARCH) + "...",
                    queryRef[0],
                    new TextWatcher() {
                        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                            queryRef[0] = s == null ? "" : s.toString();
                            if (rebuildListOnlyRef[0] != null) rebuildListOnlyRef[0].run();
                        }
                        @Override public void afterTextChanged(Editable s) {}
                    });
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            searchRow.addView(searchBar, sbLp);
            root.addView(searchRow);

            // 3. Pinned Smart & Category Filter Strip (stays visible while scrolling!)
            LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chLp.topMargin = dp(ctx, 8);
            chLp.bottomMargin = dp(ctx, 6);
            root.addView(chipStripHost, chLp);

            // 4. Scrollable body
            ScrollView scroll = new ScrollView(ctx);
            scroll.setVerticalScrollBarEnabled(false);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            scroll.setLayoutParams(scrollLp);
            scroll.addView(listContainer);
            root.addView(scroll);

            rebuildChipsRef[0] = () -> {
                chipStripHost.removeAllViews();
                HorizontalScrollView hsv = new HorizontalScrollView(ctx);
                hsv.setHorizontalScrollBarEnabled(false);
                hsv.setHorizontalFadingEdgeEnabled(true);
                hsv.setFadingEdgeLength(dp(ctx, 20));
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                String[][] filterTabs = {
                        {"ALL", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_ALL)},
                        {"ON", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_ACTIVE)},
                        {"OFF", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_INACTIVE)},
                        {"FAV", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_FILTER_FAVORITES)},
                        {"RECENT", app.zaxor.aurora.AuroraI18n.s(effUiLang, app.zaxor.aurora.AuroraGlobalStrings.K_FILTER_RECENT)},
                        {NetflixPatchFeature.Section.PLAYBACK.name(), NetflixI18n.t("Phát phim", "Playback")},
                        {NetflixPatchFeature.Section.ADS_DECLUTTER.name(), NetflixI18n.t("QC & Gọn", "Ads & UI")},
                        {NetflixPatchFeature.Section.APPEARANCE.name(), NetflixI18n.t("Giao diện", "Look")},
                        {NetflixPatchFeature.Section.PRIVACY.name(), NetflixI18n.t("Riêng tư", "Privacy")},
                };
                for (int i = 0; i < filterTabs.length; i++) {
                    final String key = filterTabs[i][0];
                    boolean sel = key.equals(activeFilterRef[0]);
                    int acc = "FAV".equals(key) ? 0xFFF59E0B : ("ON".equals(key) ? p.success : p.accent);
                    TextView chip = AuroraComponents.makeChip(ctx, p, filterTabs[i][1], sel, acc, v -> {
                        if (!key.equals(activeFilterRef[0])) {
                            activeFilterRef[0] = key;
                            rebuildChipsRef[0].run();
                            if (rebuildListOnlyRef[0] != null) rebuildListOnlyRef[0].run();
                        }
                    });
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (i > 0) clp.setMarginStart(dp(ctx, 6));
                    row.addView(chip, clp);
                }
                hsv.addView(row);
                chipStripHost.addView(hsv);
            };

            final Runnable rebuildListOnly = () -> buildBody(activity, p, listContainer, queryRef[0], activeFilterRef, rebuildListRef[0]);
            rebuildListOnlyRef[0] = rebuildListOnly;
            rebuildListRef[0] = () -> {
                rebuildHero.run();
                rebuildListOnly.run();
            };

            rebuildChipsRef[0].run();
            rebuildListOnly.run();
            hostFrame.addView(root, new android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        };

        renderAllRef[0].run();

        activeDialog = new WeakReference<>(dialog);
        AuroraComponents.registerSecureHost(activity, NetflixAppLock.isLockEnabled());
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.setOnDismissListener(d -> {
            WeakReference<android.app.Dialog> cur = activeDialog;
            if (cur != null && cur.get() == dialog) {
                activeDialog = null;
            }
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
        });
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            AuroraMotion.applyWindowChrome(w, initPal, initCfg);
        }
    }

    private static void buildBody(final Activity activity, final AuroraTokens.AuroraPalette p,
            final LinearLayout container, String query, final String[] activeFilterRef, final Runnable rebuild) {
        container.removeAllViews();
        final String q = NetflixI18n.fold(query == null ? "" : query.trim());
        final String filter = activeFilterRef != null && activeFilterRef[0] != null ? activeFilterRef[0] : "ALL";
        Set<String> favs = "FAV".equals(filter) ? AuroraConfig.getFavorites(activity) : null;
        List<String> recents = "RECENT".equals(filter) ? AuroraConfig.getRecents(activity) : null;

        if (q.isEmpty() && "ALL".equals(filter)) {
            // Master Pause card (AppLock-protected against unauthorized flip)
            container.addView(makeSwitchCard(
                    activity, p,
                    NetflixI18n.t("Tạm dừng toàn bộ bản vá (Master Pause)", "Master Pause (disable all toggles)"),
                    NetflixI18n.t("Tạm tắt mọi tính năng chạy ngầm để so sánh với bản gốc mà không mất cài đặt.",
                            "Temporarily bypasses all runtime toggles without erasing your preferences."),
                    NetflixSettings.isPaused(),
                    (swView, isChecked) -> {
                        if (NetflixSettings.isAppLockEnabledIgnorePause()) {
                            swView.setCheckedImmediate(!isChecked);
                            NetflixAppLock.confirmSensitiveChange(activity, () -> {
                                swView.setCheckedImmediate(isChecked);
                                NetflixSettings.setPaused(isChecked);
                                NetflixRuntime.refreshAudioVolumeBoost();
                                NetflixRuntime.refreshActiveKeepScreenAwake();
                                NetflixProxyRouter.applyFromSettings();
                                NetflixPlayerToolbox.refreshActivePlayerUi();
                                NetflixLifecycleController.applyRefreshRate(activity);
                                rebuild.run();
                            }, rebuild);
                            return;
                        }
                        NetflixSettings.setPaused(isChecked);
                        NetflixRuntime.refreshAudioVolumeBoost();
                        NetflixRuntime.refreshActiveKeepScreenAwake();
                        NetflixProxyRouter.applyFromSettings();
                        NetflixPlayerToolbox.refreshActivePlayerUi();
                        NetflixLifecycleController.applyRefreshRate(activity);
                        rebuild.run();
                    }
            ));

            if (NetflixSettings.isApplied(NetflixSettings.MY_NETFLIX_PILL)) {
                container.addView(makeSwitchCard(activity, p,
                        NetflixI18n.t("Nút nổi X0R", "Floating X0R button"),
                        NetflixI18n.t("Mở cài đặt từ Netflix của tôi.", "Open settings from My Netflix."),
                        NetflixSettings.showMyNetflixPill(), (button, checked) -> {
                            NetflixSettings.putBoolean(NetflixSettings.MY_NETFLIX_PILL, checked);
                            NetflixRuntime.refreshMyNetflixPill();
                        }));
            }

            // 1-Tap Quick Profiles card
            container.addView(makeQuickProfilesCard(activity, rebuild));

            // Sleep Timer card
            container.addView(makeSleepTimerCard(activity, rebuild));

            // Local Watch Statistics card
            container.addView(makeWatchStatsCard(activity, rebuild));

            // Quick Actions (Hidden Categories, Surprise Me, Profile Languages, Wave B & Wave V Studios)
            if ((NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                            && NetflixSettings.isActive(NetflixPatchFeature.HIDDEN_CATEGORIES))
                    || NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)
                    || NetflixSettings.isApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST)
                    || NetflixSettings.isApplied(NetflixPatchFeature.STORAGE_ARTWORK_CLEANER)
                    || NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_AB_LOOP)
                    || NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES)
                    || NetflixSettings.isApplied(NetflixPatchFeature.EAR_HEALTH_GUARD)
                    || NetflixSettings.isApplied(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)
                    || NetflixSettings.isApplied(NetflixPatchFeature.WATCHLIST_NOTES)) {
                container.addView(makeQuickActionsCard(activity, rebuild));
            }
        }

        int shown = 0;
        for (NetflixPatchFeature.Section section : NetflixPatchFeature.Section.values()) {
            boolean isSmart = "ALL".equals(filter) || "ON".equals(filter) || "OFF".equals(filter)
                    || "FAV".equals(filter) || "RECENT".equals(filter);
            if (!isSmart && !section.name().equals(filter)) {
                continue;
            }
            List<NetflixPatchFeature> matched = new ArrayList<>();
            for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
                if (f.section != section) continue;
                if (!NetflixSettings.isApplied(f)) continue;
                boolean active = NetflixSettings.isActive(f);
                String fid = "nf_" + f.name().toLowerCase(Locale.ROOT);
                if ("ON".equals(filter) && !active) continue;
                if ("OFF".equals(filter) && active) continue;
                if ("FAV".equals(filter) && (favs == null || !favs.contains(fid))) continue;
                if ("RECENT".equals(filter) && (recents == null || !recents.contains(fid))) continue;
                if (!q.isEmpty()) {
                    String trT = app.zaxor.aurora.AuroraI18n.translateEnToTr(f.titleEn);
                    String trD = app.zaxor.aurora.AuroraI18n.translateEnToTr(f.descEn);
                    String hay = NetflixI18n.fold(f.titleVi + " " + f.titleEn + " " + trT
                            + " " + f.descVi + " " + f.descEn + " " + trD);
                    if (!hay.contains(q)
                            && !app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(q, f.title(), f.titleEn, f.titleVi, f.id)
                            && !app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(q, f.desc(), f.descEn, f.descVi, f.id)) continue;
                }
                matched.add(f);
            }
            if (matched.isEmpty()) continue;
            shown += matched.size();
            TextView secTv = new TextView(activity);
            secTv.setText(section.title() + " (" + matched.size() + ")");
            secTv.setTextColor(p.accentInk);
            secTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            secTv.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(activity, 12);
            slp.bottomMargin = dp(activity, 6);
            secTv.setLayoutParams(slp);
            container.addView(secTv);

            for (final NetflixPatchFeature f : matched) {
                container.addView(makeFeatureCard(activity, p, f, rebuild));
            }
        }

        if (shown == 0 && (!q.isEmpty() || !"ALL".equals(filter))) {
            TextView empty = new TextView(activity);
            empty.setText(NetflixI18n.t("Không tìm thấy tính năng phù hợp.", "No matching features found."));
            empty.setTextColor(p.textSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(activity, 16), dp(activity, 28), dp(activity, 16), dp(activity, 28));
            container.addView(empty);
        }

        if (q.isEmpty() && "ALL".equals(filter)) {
            container.addView(makeBackupAndLogsCard(activity, rebuild));
            app.zaxor.aurora.AuroraLicenseNotices.addTo(activity, container, isViUi());
        }
    }

    private static View makeFeatureCard(final Activity activity, final AuroraTokens.AuroraPalette pal,
            final NetflixPatchFeature f, final Runnable rebuild) {
        final String uiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(activity, isViUi());
        final boolean isAppLockFeature = (f == NetflixPatchFeature.APP_LOCK);
        final boolean activeNow = !f.isToggleable() || (isAppLockFeature
                ? NetflixSettings.isAppLockEnabledIgnorePause()
                : NetflixSettings.isActive(f));
        final String whenOn = f.getWhenOnDescription();
        final String whenOff = f.getWhenOffDescription();

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, activeNow ? pal.accent : 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);
        AuroraComponents.attachCopyFeatureNameOnLongPress(card, f.title(), pal, uiLang);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleTv = new TextView(activity);
        titleTv.setText(f.title());
        titleTv.setTextColor(pal.textPrimary);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        textCol.addView(titleTv);

        // Micro-pill metadata row: [ON/OFF] [Instant/Restart] [ON/OFF ▾]
        LinearLayout pillRow = new LinearLayout(activity);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        pillRow.setGravity(Gravity.CENTER_VERTICAL);
        pillRow.setPadding(0, dp(activity, 4), 0, 0);

        TextView stPill = AuroraComponents.makeMicroPill(activity, pal,
                activeNow ? app.zaxor.aurora.AuroraI18n.labelStateOn(uiLang)
                        : app.zaxor.aurora.AuroraI18n.labelStateOff(uiLang),
                activeNow ? pal.success : pal.textSecondary, activeNow);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.setMarginEnd(dp(activity, 5));
        pillRow.addView(stPill, stLp);

        TextView modePill = AuroraComponents.makeMicroPill(activity, pal,
                f.restartRequired ? app.zaxor.aurora.AuroraI18n.labelRestartPill(uiLang)
                        : app.zaxor.aurora.AuroraI18n.labelInstantPill(uiLang),
                f.restartRequired ? pal.warning : pal.info, false);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mLp.setMarginEnd(dp(activity, 5));
        pillRow.addView(modePill, mLp);

        final TextView detailChip = AuroraComponents.makeMicroPill(activity, pal,
                app.zaxor.aurora.AuroraI18n.labelTapForOnOff(uiLang) + " \u25be",
                pal.accent, false);
        pillRow.addView(detailChip);
        textCol.addView(pillRow);
        row.addView(textCol);

        final String fid = "nf_" + f.name().toLowerCase(Locale.ROOT);
        View star = AuroraHubChrome.makeFavoriteStarButton(activity, pal, fid, rebuild);
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(dp(activity, 42), dp(activity, 42));
        starLp.setMarginEnd(dp(activity, 2));
        row.addView(star, starLp);

        if (f.isToggleable()) {
            boolean checkedNow = activeNow;
            final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(activity, pal, checkedNow);
            sw.setEnabled(isAppLockFeature || !NetflixSettings.isPaused());
            sw.setOnCheckedChangeListener((swView, isChecked) -> {
                AuroraConfig.recordRecent(activity, fid);
                if (isAppLockFeature && isChecked && !NetflixAppLock.canAuthenticate(activity)) {
                    sw.setCheckedImmediate(false);
                    Toast.makeText(activity, NetflixI18n.t(
                            "Thiết bị cần có Vân tay (Android 9) hoặc Khóa màn hình PIN/Sinh trắc học (Android 10+) trước khi bật Khóa ứng dụng.",
                            "Enroll fingerprint (Android 9) or device screen lock (Android 10+) before enabling App Lock."),
                            Toast.LENGTH_LONG).show();
                    rebuild.run();
                    return;
                }
                if (isAppLockFeature && !isChecked && NetflixSettings.isAppLockEnabledIgnorePause()) {
                    sw.setCheckedImmediate(true);
                    NetflixAppLock.confirmSensitiveChange(activity, () -> {
                        sw.setCheckedImmediate(false);
                        NetflixSettings.setFeatureEnabled(f, false);
                        rebuild.run();
                    }, rebuild);
                    return;
                }
                NetflixSettings.setFeatureEnabled(f, isChecked);
                if (isAppLockFeature && isChecked) {
                    NetflixAppLock.applySecureFlagToTrackedDialogs();
                }
                if (f == NetflixPatchFeature.AUDIO_VOLUME_BOOST
                        || f == NetflixPatchFeature.AUDIO_CHANNEL_BALANCE) {
                    NetflixRuntime.refreshAudioVolumeBoost();
                } else if (f == NetflixPatchFeature.NETWORK_PROXY) {
                    NetflixProxyRouter.applyFromSettings();
                } else if (f == NetflixPatchFeature.CINEMA_NIGHT_FILTER
                        || f == NetflixPatchFeature.PLAYER_AB_LOOP
                        || f == NetflixPatchFeature.PLAYER_TOUCH_LOCK) {
                    NetflixPlayerToolbox.refreshActivePlayerUi();
                } else if (f == NetflixPatchFeature.APP_REFRESH_RATE) {
                    NetflixLifecycleController.applyRefreshRate(activity);
                } else if (f == NetflixPatchFeature.GRAYSCALE_BROWSE_MODE
                        || f == NetflixPatchFeature.CUSTOM_BROWSE_FONT_SCALE) {
                    NetflixWaveRStudio.applyBrowseWindowTweaks(activity);
                } else if (f == NetflixPatchFeature.DOUBLE_BACK_EXIT) {
                    NetflixLifecycleController.syncPredictiveDoubleBack(activity);
                } else if (f == NetflixPatchFeature.KEEP_SCREEN_AWAKE) {
                    NetflixRuntime.refreshActiveKeepScreenAwake();
                } else if (f == NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES) {
                    if (isChecked) {
                        NetflixDeviceAudioProfile.applyCurrentRouteNow(activity);
                    } else {
                        NetflixRuntime.refreshAudioVolumeBoost();
                    }
                } else if (f == NetflixPatchFeature.EAR_HEALTH_GUARD && !isChecked) {
                    NetflixEarHealthGuard.resetTimer();
                }
                if (f == NetflixPatchFeature.AMOLED_DARK_THEME
                        || f == NetflixPatchFeature.BACKGROUND_PLAYBACK
                        || f == NetflixPatchFeature.REMOVE_NAV_TABS
                        || f == NetflixPatchFeature.UNLOCK_CODECS_HDR
                        || f == NetflixPatchFeature.OFFLINE_DOWNLOAD_TWEAKS
                        || f == NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES) {
                    Toast.makeText(activity, NetflixI18n.t("Khởi động lại Netflix để áp dụng đầy đủ.", "Restart Netflix to apply."), Toast.LENGTH_SHORT).show();
                }
                rebuild.run();
            });
            row.addView(sw);
        }
        card.addView(row);

        // Live active-state summary + expandable Dual ON/OFF panel
        String prefix = activeNow
                ? app.zaxor.aurora.AuroraI18n.labelWhenOn(uiLang)
                : app.zaxor.aurora.AuroraI18n.labelWhenOff(uiLang);
        String liveText = activeNow ? whenOn : whenOff;
        android.text.SpannableString ss = new android.text.SpannableString(prefix + ": " + liveText);
        int pColor = activeNow
                ? AuroraTokens.ensureReadableInk(pal.success, pal.cardBase, 4.6)
                : pal.textSecondary;
        ss.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), 0, prefix.length() + 1,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new android.text.style.ForegroundColorSpan(pColor), 0, prefix.length() + 1,
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new android.text.style.ForegroundColorSpan(pal.textSecondary),
                prefix.length() + 1, ss.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        final TextView descTv = new TextView(activity);
        descTv.setText(ss);
        descTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        descTv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        descTv.setLineSpacing(dp(activity, 2), 1.04f);
        descTv.setPaddingRelative(0, dp(activity, 7), 0, dp(activity, 2));
        card.addView(descTv);

        final LinearLayout dualBox = AuroraComponents.makeBehaviorDualBlock(
                activity, pal, uiLang, activeNow, whenOn, whenOff);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dLp.topMargin = dp(activity, 8);
        dualBox.setVisibility(View.GONE);
        card.addView(dualBox, dLp);

        final boolean[] expanded = { false };
        View.OnClickListener onExpand = v -> {
            expanded[0] = !expanded[0];
            AuroraMotion.hapticTick(v, pal);
            detailChip.setText(app.zaxor.aurora.AuroraI18n.labelTapForOnOff(uiLang)
                    + (expanded[0] ? " \u25b4" : " \u25be"));
            descTv.setVisibility(expanded[0] ? View.GONE : View.VISIBLE);
            AuroraMotion.animateExpand(dualBox, expanded[0], pal);
        };
        textCol.setClickable(true);
        textCol.setOnClickListener(onExpand);
        descTv.setClickable(true);
        descTv.setOnClickListener(onExpand);
        card.setOnClickListener(onExpand);

        if (activeNow) {
            View sub = buildSubOptions(activity, f, rebuild);
            if (sub != null) {
                card.addView(sub);
            }
        }
        return card;
    }

    private static View buildSubOptions(final Activity activity, NetflixPatchFeature f, final Runnable rebuild) {
        if (f == NetflixPatchFeature.AUTO_SKIP) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isSkipIntros() ? "✓ " : "") + NetflixI18n.t("Intro", "Intros"),
                    (NetflixSettings.isSkipRecaps() ? "✓ " : "") + NetflixI18n.t("Tóm tắt", "Recaps"),
                    (NetflixSettings.isSkipCustom() ? "✓ " : "") + NetflixI18n.t("Khác", "Other"),
                    (NetflixSettings.isAutoNextEpisode() ? "✓ " : "") + NetflixI18n.t("Tự bấm Tập tiếp", "Auto Next Ep"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setSkipIntros(!NetflixSettings.isSkipIntros());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setSkipRecaps(!NetflixSettings.isSkipRecaps());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setSkipCustom(!NetflixSettings.isSkipCustom());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setAutoNextEpisode(!NetflixSettings.isAutoNextEpisode());
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.DISABLE_AUTOPLAY) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isDisablePreviews() ? "✓ " : "") + NetflixI18n.t("Chặn trailer", "Stop previews"),
                    (NetflixSettings.isDisableNextEpisode() ? "✓ " : "") + NetflixI18n.t("Chặn tập tiếp", "Stop next ep"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setDisablePreviews(!NetflixSettings.isDisablePreviews());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setDisableNextEpisode(!NetflixSettings.isDisableNextEpisode());
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.CUSTOM_HOLD_SPEED) {
            final int cur = NetflixSettings.getHoldSpeedX10();
            return makeChipRow(activity, new String[]{
                    (cur == 15 ? "● " : "") + "1.5x",
                    (cur == 20 ? "● " : "") + "2.0x",
                    (cur == 25 ? "● " : "") + "2.5x",
                    (cur == 30 ? "● " : "") + "3.0x",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHoldSpeedX10(15); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHoldSpeedX10(20); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHoldSpeedX10(25); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHoldSpeedX10(30); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.CUSTOM_SEEK_STEP) {
            final int cur = NetflixSettings.getSeekStepSeconds();
            return makeChipRow(activity, new String[]{
                    (cur == 5 ? "● " : "") + "5s",
                    (cur == 10 ? "● " : "") + "10s",
                    (cur == 15 ? "● " : "") + "15s",
                    (cur == 20 ? "● " : "") + "20s",
                    (cur == 30 ? "● " : "") + "30s",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(5); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(10); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(15); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(20); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSeekStepSeconds(30); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.REMOVE_NAV_TABS) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isHideTabClips() ? "✓ " : "") + "Clips",
                    (NetflixSettings.isHideTabUpNext() ? "✓ " : "") + "New & Hot",
                    (NetflixSettings.isHideTabSearch() ? "✓ " : "") + "Search",
                    (NetflixSettings.isHideTabMyNetflix() ? "✓ " : "") + "My Netflix",
                    (NetflixSettings.isHideTabGames() ? "✓ " : "") + "Games",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabClips(!NetflixSettings.isHideTabClips()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabUpNext(!NetflixSettings.isHideTabUpNext()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabSearch(!NetflixSettings.isHideTabSearch()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabMyNetflix(!NetflixSettings.isHideTabMyNetflix()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTabGames(!NetflixSettings.isHideTabGames()); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.AMOLED_DARK_THEME) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isAmoledElevated() ? "✓ " : "") + NetflixI18n.t("Giữ thẻ nổi #0E0E0E", "Elevated cards #0E0E0E"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setAmoledElevated(!NetflixSettings.isAmoledElevated()); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.WATCH_TIME_GUARD) {
            final int curMin = NetflixSettings.getWatchGuardMinutes();
            return makeChipRow(activity, new String[]{
                    (curMin == 30 ? "● " : "") + "30m",
                    (curMin == 45 ? "● " : "") + "45m",
                    (curMin == 60 ? "● " : "") + "60m",
                    (curMin == 90 ? "● " : "") + "90m",
                    (curMin == 120 ? "● " : "") + "120m",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(30); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(45); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(60); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(90); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setWatchGuardMinutes(120); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.APP_LOCK) {
            final int curSec = NetflixSettings.getAppLockTimeoutSec();
            final int[] targets = {0, 60, 300, 900};
            Runnable[] actions = new Runnable[targets.length];
            for (int i = 0; i < targets.length; i++) {
                final int nextSec = targets[i];
                actions[i] = new Runnable() {
                    @Override
                    public void run() {
                        if (nextSec > curSec && NetflixSettings.isAppLockEnabledIgnorePause()) {
                            NetflixAppLock.confirmSensitiveChange(activity, new Runnable() {
                                @Override
                                public void run() {
                                    NetflixSettings.setAppLockTimeoutSec(nextSec);
                                    rebuild.run();
                                }
                            }, rebuild);
                        } else {
                            NetflixSettings.setAppLockTimeoutSec(nextSec);
                            rebuild.run();
                        }
                    }
                };
            }
            return makeChipRow(activity, new String[]{
                    (curSec == 0 ? "● " : "") + NetflixI18n.t("Ngay lập tức", "Immediate"),
                    (curSec == 60 ? "● " : "") + "1m",
                    (curSec == 300 ? "● " : "") + "5m",
                    (curSec == 900 ? "● " : "") + "15m",
            }, actions);
        }
        if (f == NetflixPatchFeature.HIDE_DEVICE_IDS) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isSpoofAndroidId() ? "✓ " : "") + "ANDROID_ID",
                    (NetflixSettings.isZeroAdId() ? "✓ " : "") + NetflixI18n.t("Xóa GAID", "Zero GAID"),
                    (NetflixSettings.isMinimizeNetFp() ? "✓ " : "") + NetflixI18n.t("Ẩn IP/SSID LAN", "Hide LAN/SSID"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSpoofAndroidId(!NetflixSettings.isSpoofAndroidId()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setZeroAdId(!NetflixSettings.isZeroAdId()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setMinimizeNetFp(!NetflixSettings.isMinimizeNetFp()); rebuild.run(); } },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isSpoofWifi() ? "✓ " : "") + NetflixI18n.t("Giả lập Wi-Fi", "Report Wi-Fi"),
                    (NetflixSettings.isHideVpn() ? "✓ " : "") + NetflixI18n.t("Ẩn VPN", "Hide VPN"),
                    (NetflixSettings.isHideCarrier() ? "✓ " : "") + NetflixI18n.t("Ẩn nhà mạng", "Hide Carrier"),
                    (NetflixSettings.isBlockBluetoothScan() ? "✓ " : "") + NetflixI18n.t("Chặn BLE/BT Scan", "Block BLE/BT Scan"),
                    NetflixI18n.t("Tên nhà mạng", "Carrier Name")
                            + (NetflixSettings.getCustomCarrierName().isEmpty() ? "" : ": " + NetflixSettings.getCustomCarrierName()),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSpoofWifi(!NetflixSettings.isSpoofWifi()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideVpn(!NetflixSettings.isHideVpn()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideCarrier(!NetflixSettings.isHideCarrier()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBlockBluetoothScan(!NetflixSettings.isBlockBluetoothScan()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { promptCustomCarrierDialog(activity, rebuild); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.UNLOCK_CODECS_HDR) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isForceAv1() ? "✓ " : "") + "AV1",
                    (NetflixSettings.isForceHdr10() ? "✓ " : "") + "HDR10",
                    (NetflixSettings.isForceDolbyVision() ? "✓ " : "") + "Dolby Vision",
                    (NetflixSettings.isForceAv1Hdr10Plus() ? "✓ " : "") + "AV1 HDR10+",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setForceAv1(!NetflixSettings.isForceAv1()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setForceHdr10(!NetflixSettings.isForceHdr10()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setForceDolbyVision(!NetflixSettings.isForceDolbyVision()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setForceAv1Hdr10Plus(!NetflixSettings.isForceAv1Hdr10Plus()); rebuild.run(); } },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isForceSdr() ? "✓ " : "") + NetflixI18n.t("Ép SDR (Tắt HDR cho màn tối)", "Force SDR (Disable HDR)"),
                    (NetflixSettings.isUnlockPip() ? "✓ " : "") + NetflixI18n.t("Mở khóa PiP", "Unlock PiP"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setForceSdr(!NetflixSettings.isForceSdr()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setUnlockPip(!NetflixSettings.isUnlockPip()); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.DECLUTTER_HOME_FEED) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isHideBillboard() ? "✓ " : "") + "Billboard",
                    (NetflixSettings.isHideComingSoon() ? "✓ " : "") + NetflixI18n.t("Sắp ra mắt", "Coming Soon"),
                    (NetflixSettings.isHideTopTen() ? "✓ " : "") + "Top 10",
                    (NetflixSettings.isHideTrendingClips() ? "✓ " : "") + NetflixI18n.t("Clips / Xu hướng", "Clips / Trending"),
                    (NetflixSettings.isHidePodcasts() ? "✓ " : "") + "Podcasts",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBillboard(!NetflixSettings.isHideBillboard()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideComingSoon(!NetflixSettings.isHideComingSoon()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTopTen(!NetflixSettings.isHideTopTen()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideTrendingClips(!NetflixSettings.isHideTrendingClips()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHidePodcasts(!NetflixSettings.isHidePodcasts()); rebuild.run(); } },
            }));
            int blCount = NetflixHomeFeedGuard.parseBlacklistKeywords(NetflixSettings.getHomeBlacklistKeywords()).size();
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isDedupeHomeFeed() ? "✓ " : "") + NetflixI18n.t("Khử trùng lặp phim", "Dedupe Home Rows"),
                    (NetflixSettings.isAntiSpoilerEpisodes() ? "✓ " : "") + NetflixI18n.t("🙈 Chống spoil tập phim", "🙈 Anti-Spoiler Episodes"),
                    NetflixI18n.t("🚫 Từ khóa ẩn", "🚫 Hide Keywords") + (blCount > 0 ? " (" + blCount + ")" : ""),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setDedupeHomeFeed(!NetflixSettings.isDedupeHomeFeed()); NetflixHomeFeedGuard.resetDedupeWindow(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAntiSpoilerEpisodes(!NetflixSettings.isAntiSpoilerEpisodes()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixHomeFeedGuard.openBlacklistDialog(activity, rebuild); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.BACKGROUND_PLAYBACK) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isPauseOnScreenOff() ? "✓ " : "")
                            + NetflixI18n.t("Tự dừng phát khi tắt màn hình", "Auto-Pause on Screen Off"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override public void run() {
                            NetflixSettings.setPauseOnScreenOff(!NetflixSettings.isPauseOnScreenOff());
                            rebuild.run();
                        }
                    },
            });
        }
        if (f == NetflixPatchFeature.HIDDEN_CATEGORIES) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isDetailsLookupChipEnabled() ? "✓ " : "")
                            + NetflixI18n.t("Nút ⭐ IMDb · Fansub trên trang phim", "⭐ IMDb · SRT Chip on Details Page"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override public void run() {
                            NetflixSettings.setDetailsLookupChipEnabled(!NetflixSettings.isDetailsLookupChipEnabled());
                            rebuild.run();
                        }
                    },
            });
        }
        if (f == NetflixPatchFeature.EXPERIMENTS_FLAG_LAB) {
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Mở Phòng Lab Cờ A/B & Dev", "Open A/B Experiments & Flag Lab"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override public void run() {
                            NetflixExperimentsLab.open(activity);
                        }
                    },
            });
        }
        if (f == NetflixPatchFeature.OFFLINE_DOWNLOAD_TWEAKS) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isOfflineMultiChannel() ? "✓ " : "") + NetflixI18n.t("Âm thanh đa kênh", "Multi-channel audio"),
                    (NetflixSettings.isOfflineForceEnable() ? "✓ " : "") + NetflixI18n.t("Ép bật tải về", "Force enable downloads"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setOfflineMultiChannel(!NetflixSettings.isOfflineMultiChannel()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setOfflineForceEnable(!NetflixSettings.isOfflineForceEnable()); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.PLAYER_SWIPE_GESTURES) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isSwipeBrightness() ? "✓ " : "") + NetflixI18n.t("Trái: Độ sáng", "Left: Brightness"),
                    (NetflixSettings.isSwipeVolume() ? "✓ " : "") + NetflixI18n.t("Phải: Âm lượng", "Right: Volume"),
                    (NetflixSettings.isPreventTapSeek() ? "✓ " : "") + NetflixI18n.t("Chống chạm nhầm thanh tua", "Drag-Only Seek Guard"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSwipeBrightness(!NetflixSettings.isSwipeBrightness()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSwipeVolume(!NetflixSettings.isSwipeVolume()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPreventTapSeek(!NetflixSettings.isPreventTapSeek()); rebuild.run(); } },
            }));
            final int sens = NetflixSettings.getGestureSensitivityPct();
            box.addView(makeChipRow(activity, new String[]{
                    (sens == 70 ? "● " : "") + NetflixI18n.t("Độ nhạy 70%", "Sens 70%"),
                    (sens == 100 ? "● " : "") + NetflixI18n.t("Độ nhạy 100%", "Sens 100%"),
                    (sens == 140 ? "● " : "") + NetflixI18n.t("Độ nhạy 140%", "Sens 140%"),
                    (sens == 180 ? "● " : "") + NetflixI18n.t("Độ nhạy 180%", "Sens 180%"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setGestureSensitivityPct(70); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setGestureSensitivityPct(100); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setGestureSensitivityPct(140); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setGestureSensitivityPct(180); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.HORIZONTAL_SWIPE_SEEK) {
            final int range = NetflixSettings.getSwipeSeekRangeSec();
            return makeChipRow(activity, new String[]{
                    (range == 30 ? "● " : "") + NetflixI18n.t("Biên độ ±30s", "Span ±30s"),
                    (range == 60 ? "● " : "") + NetflixI18n.t("Biên độ ±60s", "Span ±60s"),
                    (range == 120 ? "● " : "") + NetflixI18n.t("Biên độ ±120s", "Span ±120s"),
                    (range == 300 ? "● " : "") + NetflixI18n.t("Biên độ ±5 phút", "Span ±5m"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSwipeSeekRangeSec(30); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSwipeSeekRangeSec(60); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSwipeSeekRangeSec(120); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSwipeSeekRangeSec(300); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);

            final String cur = NetflixSettings.getCatalogLocale();
            final String[] locales = new String[]{"en-US", "en-GB", "ja", "ko", "zh-Hant", "fr", "es", "de"};
            final String[] labels = new String[]{
                    "English (US)", "English (UK)", "日本語 (JP)", "한국어 (KR)", "中文 (TW)", "Français", "Español", "Deutsch"
            };
            String[] chipTexts = new String[locales.length];
            Runnable[] chipActions = new Runnable[locales.length];
            for (int i = 0; i < locales.length; i++) {
                final String tag = locales[i];
                chipTexts[i] = (tag.equalsIgnoreCase(cur) ? "● " : "") + labels[i];
                chipActions[i] = new Runnable() {
                    @Override
                    public void run() {
                        NetflixSettings.setCatalogLocale(tag);
                        Toast.makeText(
                                activity,
                                NetflixI18n.t(
                                        "Đã chọn kho " + tag + ". Khởi động lại Netflix để nạp lại toàn bộ danh sách.",
                                        "Catalog locale set to " + tag + ". Restart Netflix to reload browse rows."
                                ),
                                Toast.LENGTH_SHORT
                        ).show();
                        rebuild.run();
                    }
                };
            }
            box.addView(makeChipRow(activity, chipTexts, chipActions));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isCatalogMergeTracks() ? "✓ " : "")
                            + NetflixI18n.t("Giữ phụ đề gốc", "Keep original subs"),
                    NetflixI18n.t("Mở Ngôn ngữ Profile", "Profile Languages"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setCatalogMergeTracks(!NetflixSettings.isCatalogMergeTracks());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixRuntime.openProfileLanguages(activity);
                        }
                    }
            }));
            return box;
        }
        if (f == NetflixPatchFeature.AUTO_SELECT_PROFILE) {
            String savedName = NetflixSettings.getDefaultProfileName();
            String savedGuid = NetflixSettings.getDefaultProfileGuid();
            String savedLabel = !savedName.isEmpty()
                    ? savedName
                    : (!savedGuid.isEmpty() ? savedGuid.substring(0, Math.min(8, savedGuid.length())) : NetflixI18n.t("Chưa lưu (tự nhớ lần tới)", "Not saved yet"));
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            TextView info = new TextView(activity);
            info.setText(NetflixI18n.t("Hồ sơ mặc định: ", "Default profile: ") + savedLabel);
            info.setTextColor(activePalette(activity).textSecondary);
            info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            info.setPadding(0, dp(activity, 4), 0, dp(activity, 2));
            box.addView(info);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isAutoProfileColdOnly() ? "✓ " : "") + NetflixI18n.t("Chỉ lần mở app", "Cold launch only"),
                    NetflixI18n.t("Đặt lại hồ sơ", "Reset profile"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setAutoProfileColdOnly(!NetflixSettings.isAutoProfileColdOnly());
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setDefaultProfileGuid("");
                            NetflixSettings.setDefaultProfileName("");
                            rebuild.run();
                        }
                    }
            }));
            return box;
        }
        if (f == NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final String curColor = NetflixSettings.getSubtitleColor();
            box.addView(makeChipRow(activity, new String[]{
                    ("white".equals(curColor) ? "● " : "") + NetflixI18n.t("Trắng", "White"),
                    ("dim_gray".equals(curColor) ? "● " : "") + NetflixI18n.t("Xám dịu HDR", "HDR Soft Gray"),
                    ("cream".equals(curColor) ? "● " : "") + NetflixI18n.t("Kem ấm", "Warm Cream"),
                    ("yellow".equals(curColor) ? "● " : "") + NetflixI18n.t("Vàng", "Yellow"),
                    ("cyan".equals(curColor) ? "● " : "") + NetflixI18n.t("Xanh ngọc", "Cyan"),
                    ("lime".equals(curColor) ? "● " : "") + NetflixI18n.t("Xanh lá", "Lime"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("white"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("dim_gray"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("cream"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("yellow"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("cyan"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleColor("lime"); rebuild.run(); } },
            }));
            final int curSize = NetflixSettings.getSubtitleSizePercent();
            box.addView(makeChipRow(activity, new String[]{
                    (curSize == 75 ? "● " : "") + "75%",
                    (curSize == 100 ? "● " : "") + "100%",
                    (curSize == 125 ? "● " : "") + "125%",
                    (curSize == 150 ? "● " : "") + "150%",
                    (curSize == 175 ? "● " : "") + "175%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(75); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(100); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(125); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(150); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleSizePercent(175); rebuild.run(); } },
            }));
            final String curBg = NetflixSettings.getSubtitleBgOpacity();
            final String curEdge = NetflixSettings.getSubtitleEdgeStyle();
            box.addView(makeChipRow(activity, new String[]{
                    ("NONE".equals(curBg) ? "● " : "") + NetflixI18n.t("Không nền", "No BG"),
                    ("SEMI_TRANSPARENT".equals(curBg) ? "● " : "") + NetflixI18n.t("Nền mờ", "Semi BG"),
                    ("DROP_SHADOW".equals(curEdge) ? "● " : "") + NetflixI18n.t("Bóng đổ", "Shadow"),
                    ("UNIFORM".equals(curEdge) ? "● " : "") + NetflixI18n.t("Viền đen", "Outline"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBgOpacity("NONE"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBgOpacity("SEMI_TRANSPARENT"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleEdgeStyle("DROP_SHADOW"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleEdgeStyle("UNIFORM"); rebuild.run(); } },
            }));
            final int curMargin = NetflixSettings.getSubtitleBottomMarginPct();
            box.addView(makeChipRow(activity, new String[]{
                    (curMargin == 2 ? "● " : "") + NetflixI18n.t("Đáy 2%", "Margin 2%"),
                    (curMargin == 5 ? "● " : "") + "5%",
                    (curMargin == 8 ? "● " : "") + "8%",
                    (curMargin == 14 ? "● " : "") + "14%",
                    (curMargin == 22 ? "● " : "") + "22%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(2); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(5); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(8); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(14); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleBottomMarginPct(22); rebuild.run(); } },
            }));
            final String curFont = NetflixSettings.getSubtitleFontFamily();
            box.addView(makeChipRow(activity, new String[]{
                    ("default".equals(curFont) ? "● " : "") + NetflixI18n.t("Font gốc", "Default"),
                    ("bold".equals(curFont) ? "● " : "") + NetflixI18n.t("Đậm Bold", "Bold"),
                    ("serif".equals(curFont) ? "● " : "") + "Serif",
                    ("mono".equals(curFont) ? "● " : "") + "Mono",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleFontFamily("default"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleFontFamily("bold"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleFontFamily("serif"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSubtitleFontFamily("mono"); rebuild.run(); } },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isStripSdhSubtitles() ? "✓ " : "") + NetflixI18n.t("Lọc thẻ [CC/SDH]", "Strip [CC/SDH] Noise"),
                    (NetflixSettings.isFixSubtitleHyperOsDim() ? "✓ " : "") + NetflixI18n.t("Chống tối sub HyperOS", "HyperOS Anti-Dim"),
                    ("SEMI_TRANSPARENT".equals(NetflixSettings.getSubtitleCharOpacity()) ? "✓ " : "") + NetflixI18n.t("Chữ mờ 75% (OLED)", "75% Semi-Transparent"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setStripSdhSubtitles(!NetflixSettings.isStripSdhSubtitles()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setFixSubtitleHyperOsDim(!NetflixSettings.isFixSubtitleHyperOsDim()); rebuild.run(); } },
                    new Runnable() {
                        @Override public void run() {
                            String next = "SEMI_TRANSPARENT".equals(NetflixSettings.getSubtitleCharOpacity()) ? "OPAQUE" : "SEMI_TRANSPARENT";
                            NetflixSettings.setSubtitleCharOpacity(next);
                            rebuild.run();
                        }
                    },
            }));
            int capCount = NetflixSubtitleTranscript.getCapturedCount();
            box.addView(makeChipRow(activity, new String[]{
                    NetflixI18n.t("📂 Phụ đề ngoài (.srt/.vtt) & Song ngữ", "📂 External SRT/VTT & Dual Subtitles")
                            + (NetflixExternalSubtitles.hasLoadedSubtitles() ? " (" + NetflixExternalSubtitles.getLoadedCueCount() + ")" : ""),
                    (NetflixSettings.isCaptureSubtitleTranscript() ? "● " : "")
                            + NetflixI18n.t("📝 Ghi & Xuất Phụ Đề (.srt/.vtt)", "📝 Capture & Export Subs (.srt/.vtt)")
                            + (capCount > 0 ? " (" + capCount + ")" : ""),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixExternalSubtitles.openSubtitleStudioDialog(activity, rebuild); } },
                    new Runnable() { @Override public void run() { NetflixSubtitleTranscript.openExporterDialog(activity, rebuild); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.DEFAULT_VIDEO_ZOOM) {
            final int curZ = NetflixSettings.getVideoZoomPercent();
            return makeChipRow(activity, new String[]{
                    (curZ == 100 ? "● " : "") + "Fit 100%",
                    (curZ == 105 ? "● " : "") + "105%",
                    (curZ == 110 ? "● " : "") + "110%",
                    (curZ == 115 ? "● " : "") + "115%",
                    (curZ == 125 ? "● " : "") + "125%",
                    (curZ == 135 ? "● " : "") + "135%",
                    (curZ == 0 ? "● " : "") + "Fill",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setVideoZoomPercent(100); NetflixRuntime.applyActiveVideoZoom(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVideoZoomPercent(105); NetflixRuntime.applyActiveVideoZoom(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVideoZoomPercent(110); NetflixRuntime.applyActiveVideoZoom(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVideoZoomPercent(115); NetflixRuntime.applyActiveVideoZoom(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVideoZoomPercent(125); NetflixRuntime.applyActiveVideoZoom(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVideoZoomPercent(135); NetflixRuntime.applyActiveVideoZoom(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVideoZoomPercent(0); NetflixRuntime.applyActiveVideoZoom(); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.REMOVE_BITRATE_CAP) {
            final int curCap = NetflixSettings.getManualBitrateCeilingKbps();
            return makeChipRow(activity, new String[]{
                    (curCap == 0 ? "● " : "") + NetflixI18n.t("Không giới hạn", "Unlimited"),
                    (curCap == 1500 ? "● " : "") + "1.5 Mbps",
                    (curCap == 3000 ? "● " : "") + "3.0 Mbps",
                    (curCap == 6000 ? "● " : "") + "6.0 Mbps",
                    (curCap == 10000 ? "● " : "") + "10.0 Mbps",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setManualBitrateCeilingKbps(0); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setManualBitrateCeilingKbps(1500); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setManualBitrateCeilingKbps(3000); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setManualBitrateCeilingKbps(6000); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setManualBitrateCeilingKbps(10000); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final int cur = NetflixSettings.getPersistentSpeedX100();
            box.addView(makeChipRow(activity, new String[]{
                    (cur == 100 ? "● " : "") + "1.0x",
                    (cur == 125 ? "● " : "") + "1.25x",
                    (cur == 150 ? "● " : "") + "1.5x",
                    (cur == 175 ? "● " : "") + "1.75x",
                    (cur == 200 ? "● " : "") + "2.0x",
                    (cur == 250 ? "● " : "") + "2.5x",
                    (cur == 300 ? "● " : "") + "3.0x",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(100); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(125); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(150); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(175); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(200); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(250); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPersistentSpeedX100(300); rebuild.run(); } },
            }));
            final int maxX10 = NetflixSettings.getSpeedSliderMaxX10();
            box.addView(makeChipRow(activity, new String[]{
                    (maxX10 == 20 ? "● " : "") + NetflixI18n.t("Trần 2.0x", "Max 2.0x"),
                    (maxX10 == 25 ? "● " : "") + NetflixI18n.t("Trần 2.5x", "Max 2.5x"),
                    (maxX10 == 30 ? "● " : "") + NetflixI18n.t("Trần 3.0x", "Max 3.0x"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setSpeedSliderMaxX10(20); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSpeedSliderMaxX10(25); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setSpeedSliderMaxX10(30); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.BLOCK_UMA_POPUPS) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isBlockHardUma() ? "✓ " : "") + NetflixI18n.t("Chặn cả hộp thoại bắt buộc", "Block critical/blocking UMAs"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setBlockHardUma(!NetflixSettings.isBlockHardUma());
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.SANITIZE_SHARE_LINKS) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isStripShareLocale() ? "✓ " : "") + NetflixI18n.t("Gỡ mã vùng (/vn/) khỏi link", "Strip locale prefix (/vn/)"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setStripShareLocale(!NetflixSettings.isStripShareLocale());
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.AUDIO_VOLUME_BOOST) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final int curDb = NetflixSettings.getAudioBoostDb();
            box.addView(makeChipRow(activity, new String[]{
                    (curDb == 0 ? "● " : "") + "0 dB",
                    (curDb == 3 ? "● " : "") + "+3 dB",
                    (curDb == 6 ? "● " : "") + "+6 dB",
                    (curDb == 9 ? "● " : "") + "+9 dB",
                    (curDb == 12 ? "● " : "") + "+12 dB",
                    (curDb == 15 ? "● " : "") + "+15 dB",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(0); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(3); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(6); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(9); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(12); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBoostDb(15); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
            }));
            final String curPreset = NetflixSettings.getAudioDspPreset();
            final String eqChipLabel = (NetflixAudioDsp.PRESET_CUSTOM.equals(curPreset) ? "● " : "")
                    + "🎛 5-Band EQ"
                    + (NetflixAudioDsp.PRESET_CUSTOM.equals(curPreset)
                    ? " (" + NetflixAudioEqStudio.formatSummary(NetflixSettings.getCustomEqBands()) + ")" : "");
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixAudioDsp.PRESET_OFF.equals(curPreset) ? "● " : "") + NetflixI18n.t("DSP: Tắt", "DSP: Off"),
                    (NetflixAudioDsp.PRESET_NIGHT_DRC.equals(curPreset) ? "● " : "") + NetflixI18n.t("Đêm (DRC)", "Night DRC"),
                    (NetflixAudioDsp.PRESET_DIALOGUE.equals(curPreset) ? "● " : "") + NetflixI18n.t("Thoại rõ", "Dialogue"),
                    (NetflixAudioDsp.PRESET_CINEMA_BASS.equals(curPreset) ? "● " : "") + NetflixI18n.t("Cinema Bass", "Cinema Bass"),
                    eqChipLabel,
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_OFF); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_NIGHT_DRC); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_DIALOGUE); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_CINEMA_BASS); NetflixRuntime.refreshAudioVolumeBoost(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixAudioEqStudio.openEqStudioDialog(activity, rebuild); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.HIDE_PLAYER_BUTTONS) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isHideBtnMoments() ? "✓ " : "") + "Moments",
                    (NetflixSettings.isHideBtnCast() ? "✓ " : "") + "Cast",
                    (NetflixSettings.isHideBtnLock() ? "✓ " : "") + NetflixI18n.t("Khóa", "Lock"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnMoments(!NetflixSettings.isHideBtnMoments()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnCast(!NetflixSettings.isHideBtnCast()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnLock(!NetflixSettings.isHideBtnLock()); rebuild.run(); } },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isHideBtnReport() ? "✓ " : "") + NetflixI18n.t("Báo lỗi", "Report"),
                    (NetflixSettings.isHideBtnNext() ? "✓ " : "") + NetflixI18n.t("Tập tiếp", "Next Ep"),
                    (NetflixSettings.isHideBtnKeyPlays() ? "✓ " : "") + "Key Plays",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnReport(!NetflixSettings.isHideBtnReport()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnNext(!NetflixSettings.isHideBtnNext()); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setHideBtnKeyPlays(!NetflixSettings.isHideBtnKeyPlays()); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.PREFERRED_LANGUAGE) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final String curAudio = NetflixSettings.getPrefAudioLang();
            TextView aLbl = new TextView(activity);
            aLbl.setText(NetflixI18n.t("Âm thanh ưu tiên:", "Preferred Audio:"));
            aLbl.setTextColor(activePalette(activity).textSecondary);
            aLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            aLbl.setPadding(0, dp(activity, 4), 0, dp(activity, 2));
            box.addView(aLbl);
            box.addView(makeChipRow(activity, new String[]{
                    ("default".equals(curAudio) ? "● " : "") + NetflixI18n.t("Mặc định", "Default"),
                    ("original".equals(curAudio) ? "● " : "") + NetflixI18n.t("Bản gốc", "Original"),
                    ("en".equals(curAudio) ? "● " : "") + "EN",
                    ("ja".equals(curAudio) ? "● " : "") + "JA",
                    ("ko".equals(curAudio) ? "● " : "") + "KO",
                    ("vi".equals(curAudio) ? "● " : "") + "VI",
                    ("zh".equals(curAudio) ? "● " : "") + "ZH",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("default"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("original"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("en"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("ja"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("ko"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("vi"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefAudioLang("zh"); rebuild.run(); } },
            }));
            final String curSub = NetflixSettings.getPrefSubLang();
            TextView sLbl = new TextView(activity);
            sLbl.setText(NetflixI18n.t("Phụ đề ưu tiên:", "Preferred Subtitle:"));
            sLbl.setTextColor(activePalette(activity).textSecondary);
            sLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            sLbl.setPadding(0, dp(activity, 4), 0, dp(activity, 2));
            box.addView(sLbl);
            box.addView(makeChipRow(activity, new String[]{
                    ("default".equals(curSub) ? "● " : "") + NetflixI18n.t("Mặc định", "Default"),
                    ("vi".equals(curSub) ? "● " : "") + "VI",
                    ("en".equals(curSub) ? "● " : "") + "EN",
                    ("ja".equals(curSub) ? "● " : "") + "JA",
                    ("ko".equals(curSub) ? "● " : "") + "KO",
                    ("zh".equals(curSub) ? "● " : "") + "ZH",
                    ("off".equals(curSub) ? "● " : "") + NetflixI18n.t("Tắt", "Off"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("default"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("vi"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("en"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("ja"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("ko"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("zh"); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPrefSubLang("off"); rebuild.run(); } },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isPreferNonSdh() ? "✓ " : "")
                            + NetflixI18n.t("Ưu tiên phụ đề sạch (tránh bản [CC])", "Prefer Clean Non-SDH Track"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPreferNonSdh(!NetflixSettings.isPreferNonSdh()); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.CUSTOM_CONTROLS_TIMEOUT) {
            final int curMs = NetflixSettings.getControlsTimeoutMs();
            return makeChipRow(activity, new String[]{
                    (curMs == 1500 ? "● " : "") + "1.5s",
                    (curMs == 3000 ? "● " : "") + "3s",
                    (curMs == 5000 ? "● " : "") + "5s",
                    (curMs == 10000 ? "● " : "") + "10s",
                    (curMs == 0 ? "● " : "") + NetflixI18n.t("Không tự ẩn", "Never"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(1500); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(3000); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(5000); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(10000); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setControlsTimeoutMs(0); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.PLAYER_ORIENTATION) {
            final String cur = NetflixSettings.getPlayerOrientationMode();
            return makeChipRow(activity, new String[]{
                    (NetflixRotationLock.ORIENT_DEFAULT.equals(cur) ? "● " : "") + NetflixI18n.t("Mặc định", "Default"),
                    (NetflixRotationLock.ORIENT_AUTO_SENSOR.equals(cur) ? "● " : "") + NetflixI18n.t("Tự xoay", "Auto"),
                    (NetflixRotationLock.ORIENT_LANDSCAPE.equals(cur) ? "● " : "") + NetflixI18n.t("Ngang", "Land"),
                    (NetflixRotationLock.ORIENT_REVERSE_LANDSCAPE.equals(cur) ? "● " : "") + NetflixI18n.t("Ngang ngược", "Rev Land"),
                    (NetflixRotationLock.ORIENT_SENSOR_LANDSCAPE.equals(cur) ? "● " : "") + NetflixI18n.t("Ngang 2 chiều", "Sensor Land"),
                    (NetflixRotationLock.ORIENT_PORTRAIT.equals(cur) ? "● " : "") + NetflixI18n.t("Dọc", "Portrait"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_DEFAULT); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_AUTO_SENSOR); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_LANDSCAPE); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_REVERSE_LANDSCAPE); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_SENSOR_LANDSCAPE); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setPlayerOrientationMode(NetflixRotationLock.ORIENT_PORTRAIT); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.CINEMA_NIGHT_FILTER) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final int dim = NetflixSettings.getNightDimPercent();
            box.addView(makeChipRow(activity, new String[]{
                    (dim == 0 ? "● " : "") + "Dim 0%",
                    (dim == 20 ? "● " : "") + "20%",
                    (dim == 40 ? "● " : "") + "40%",
                    (dim == 60 ? "● " : "") + "60%",
                    (dim == 75 ? "● " : "") + "75%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(0); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(20); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(40); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(60); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(75); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
            }));
            final String tint = NetflixSettings.getNightTintMode();
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixPlayerToolbox.TINT_OFF.equals(tint) ? "● " : "") + NetflixI18n.t("Không màu", "No Tint"),
                    (NetflixPlayerToolbox.TINT_WARM.equals(tint) ? "● " : "") + NetflixI18n.t("Ấm 3400K", "Warm"),
                    (NetflixPlayerToolbox.TINT_CANDLE.equals(tint) ? "● " : "") + NetflixI18n.t("Nến 2700K", "Candle"),
                    (NetflixPlayerToolbox.TINT_AMBER.equals(tint) ? "● " : "") + NetflixI18n.t("Hổ phách", "Amber"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_OFF); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_WARM); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_CANDLE); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_AMBER); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
            }));
            final int lift = NetflixSettings.getDarkSceneLiftPercent();
            box.addView(makeChipRow(activity, new String[]{
                    (lift == 0 ? "● " : "") + NetflixI18n.t("Nâng sáng tối: Tắt", "Dark Lift: Off"),
                    (lift == 15 ? "● " : "") + "☀ +15%",
                    (lift == 30 ? "● " : "") + "☀ +30%",
                    (lift == 45 ? "● " : "") + "☀ +45%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setDarkSceneLiftPercent(0); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(0); NetflixSettings.setDarkSceneLiftPercent(15); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(0); NetflixSettings.setDarkSceneLiftPercent(30); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setNightDimPercent(0); NetflixSettings.setDarkSceneLiftPercent(45); NetflixPlayerToolbox.refreshActivePlayerUi(); rebuild.run(); } },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.PLAYER_AB_LOOP) {
            return makeChipRow(activity, new String[]{
                    (NetflixSettings.isShowPlayerToolboxPill() ? "✓ " : "") + NetflixI18n.t("Hiện nút nổi Aurora trong trình phát", "Show floating Aurora pill in player"),
                    (NetflixSettings.isShowCinemaStatsHud() ? "✓ " : "") + NetflixI18n.t("Hiện bảng Stats for Nerds HUD", "Show Live Stats for Nerds HUD"),
                    (NetflixSettings.isShowCinemaClock() ? "✓ " : "") + NetflixI18n.t("Hiện Đồng hồ & Pin OLED", "Show OLED Clock & Battery"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            boolean next = !NetflixSettings.isShowPlayerToolboxPill();
                            NetflixSettings.setShowPlayerToolboxPill(next);
                            if (!next) {
                                app.zaxor.aurora.AuroraHubRecovery.notifyPillHiddenRecoveryHint(
                                        activity, NetflixI18n.isVietnamese());
                            }
                            NetflixPlayerToolbox.refreshActivePlayerUi();
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setShowCinemaStatsHud(!NetflixSettings.isShowCinemaStatsHud());
                            NetflixCinemaHud.refreshActiveHud();
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettings.setShowCinemaClock(!NetflixSettings.isShowCinemaClock());
                            NetflixCinemaClock.refreshActiveClock();
                            NetflixPlayerToolbox.refreshActivePlayerUi();
                            rebuild.run();
                        }
                    }
            });
        }
        if (f == NetflixPatchFeature.APP_REFRESH_RATE) {
            final String cur = NetflixSettings.getRefreshRateMode();
            return makeChipRow(activity, new String[]{
                    (NetflixLifecycleController.HZ_AUTO.equals(cur) ? "● " : "") + "Auto",
                    (NetflixLifecycleController.HZ_SMART.equals(cur) ? "● " : "") + NetflixI18n.t("Thông minh 120/60Hz", "Smart 120/60Hz"),
                    (NetflixLifecycleController.HZ_120.equals(cur) ? "● " : "") + "120Hz",
                    (NetflixLifecycleController.HZ_90.equals(cur) ? "● " : "") + "90Hz",
                    (NetflixLifecycleController.HZ_60.equals(cur) ? "● " : "") + "60Hz",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_AUTO); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_SMART); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_120); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_90); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setRefreshRateMode(NetflixLifecycleController.HZ_60); NetflixLifecycleController.applyRefreshRate(activity); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.EAR_HEALTH_GUARD) {
            final int curMin = NetflixSettings.getEarHealthThresholdMin();
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Mở bảng Bảo vệ thính giác", "Open Ear Health Studio"),
                    (curMin == 30 ? "● " : "") + "30m",
                    (curMin == 45 ? "● " : "") + "45m",
                    (curMin == 60 ? "● " : "") + "60m",
                    (curMin == 90 ? "● " : "") + "90m",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixEarHealthGuard.showDialog(activity, rebuild); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setEarHealthThresholdMin(30); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setEarHealthThresholdMin(45); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setEarHealthThresholdMin(60); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setEarHealthThresholdMin(90); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES) {
            final String route = NetflixDeviceAudioProfile.detectCurrentRoute(activity);
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Tùy chỉnh Hồ sơ Thiết bị", "Configure Device Profiles")
                            + " (" + NetflixDeviceAudioProfile.routeLabel(route) + ")",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixDeviceAudioProfile.showDialog(activity, rebuild); } },
            });
        }
        if (f == NetflixPatchFeature.VOLUME_KEY_SEEK) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            final int curHold = NetflixSettings.getVolumeKeyHoldMs();
            final int step = NetflixSettings.getSeekStepSeconds();
            box.addView(makeChipRow(activity, new String[]{
                    (curHold == 350 ? "● " : "") + "350ms",
                    (curHold == 450 ? "● " : "") + "450ms",
                    (curHold == 600 ? "● " : "") + "600ms",
                    NetflixI18n.t("Bước tua: ±" + step + "s", "Seek step: ±" + step + "s"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setVolumeKeyHoldMs(350); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVolumeKeyHoldMs(450); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setVolumeKeyHoldMs(600); rebuild.run(); } },
                    new Runnable() {
                        @Override
                        public void run() {
                            int next = step == 10 ? 15 : (step == 15 ? 20 : (step == 20 ? 30 : 10));
                            NetflixSettings.setSeekStepSeconds(next);
                            rebuild.run();
                        }
                    },
            }));
            box.addView(makeChipRow(activity, new String[]{
                    (NetflixSettings.isKeyboardShortcutsEnabled() ? "✓ " : "")
                            + NetflixI18n.t("Phím tắt Bàn phím / Remote (J/L/[/]/S/T/Z/B/N/P/A/X)",
                            "Keyboard / Remote Shortcuts (J/L/[/]/S/T/Z/B/N/P/A/X)"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override public void run() {
                            NetflixSettings.setKeyboardShortcutsEnabled(!NetflixSettings.isKeyboardShortcutsEnabled());
                            rebuild.run();
                        }
                    },
            }));
            return box;
        }
        if (f == NetflixPatchFeature.AUDIO_CHANNEL_BALANCE) {
            final int bal = NetflixSettings.getAudioBalancePct();
            return makeChipRow(activity, new String[]{
                    (bal == -100 ? "● " : "") + "100% L",
                    (bal == -50 ? "● " : "") + "50% L",
                    (bal == 0 ? "● " : "") + NetflixI18n.t("Giữa", "Center"),
                    (bal == 50 ? "● " : "") + "50% R",
                    (bal == 100 ? "● " : "") + "100% R",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(-100); NetflixAudioDsp.refresh(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(-50); NetflixAudioDsp.refresh(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(0); NetflixAudioDsp.refresh(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(50); NetflixAudioDsp.refresh(); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setAudioBalancePct(100); NetflixAudioDsp.refresh(); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.WATCHLIST_NOTES) {
            int count = NetflixWatchlistNotes.list().size();
            int tcCount = NetflixWaveVController.loadWatchNotes().size();
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Mở Sổ tay phim", "Open Watchlist Notes") + " (" + count + ")",
                    NetflixI18n.t("Ghi chú Timecode", "Timecode Vault") + " (" + tcCount + ")",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixWatchlistNotes.showDialog(activity, rebuild); } },
                    new Runnable() { @Override public void run() { NetflixWaveVController.openWatchNotesVaultDialog(activity, rebuild); } },
            });
        }
        if (f == NetflixPatchFeature.CUSTOM_BROWSE_FONT_SCALE) {
            final int pct = NetflixSettings.getBrowseFontScalePct();
            return makeChipRow(activity, new String[]{
                    (pct == 85 ? "● " : "") + "85%",
                    (pct == 95 ? "● " : "") + "95%",
                    (pct == 100 ? "● " : "") + "100%",
                    (pct == 115 ? "● " : "") + "115%",
                    (pct == 125 ? "● " : "") + "125%",
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(85); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(95); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(100); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(115); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
                    new Runnable() { @Override public void run() { NetflixSettings.setBrowseFontScalePct(125); NetflixWaveRStudio.applyBrowseWindowTweaks(activity); rebuild.run(); } },
            });
        }
        if (f == NetflixPatchFeature.STORAGE_ARTWORK_CLEANER) {
            long bytes = NetflixWaveRStudio.measureCleanableCacheBytes(activity);
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Dọn cache ngay", "Clean Cache Now") + " (" + NetflixWaveRStudio.formatBytes(bytes) + ")",
                    NetflixI18n.t("🔄 Fix Treo Load & Reload Netflix", "🔄 Fix Stuck Load & Reload"),
            }, new Runnable[]{
                    new Runnable() {
                        @Override
                        public void run() {
                            long freed = NetflixWaveRStudio.cleanSafeCache(activity);
                            Toast.makeText(activity,
                                    NetflixI18n.t("Đã giải phóng: ", "Reclaimed: ") + NetflixWaveRStudio.formatBytes(freed),
                                    Toast.LENGTH_SHORT).show();
                            rebuild.run();
                        }
                    },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixWaveRStudio.performSoftReload(activity);
                        }
                    },
            });
        }
        if (f == NetflixPatchFeature.NETWORK_PROXY) {
            String summary = NetflixSettings.getProxySummary();
            return makeChipRow(activity, new String[]{
                    NetflixI18n.t("Cấu hình Proxy", "Configure Proxy") + (summary.isEmpty() ? "" : ": " + summary),
                    NetflixI18n.t("Xóa Proxy", "Clear Proxy"),
            }, new Runnable[]{
                    new Runnable() { @Override public void run() { promptProxyDialog(activity, rebuild); } },
                    new Runnable() {
                        @Override
                        public void run() {
                            NetflixProxyRouter.parseAndSaveProxyUri("");
                            rebuild.run();
                        }
                    }
            });
        }
        return null;
    }

    private static void promptCustomCarrierDialog(final Activity activity, final Runnable rebuild) {
        if (NetflixAppLock.isLocked()) {
            return;
        }
        android.app.Dialog dlg = AuroraComponents.showGlassInputModal(
                activity, brandSpec(activity),
                NetflixI18n.t("Tên nhà mạng giả lập", "Custom Carrier Name"),
                NetflixI18n.t("Hiển thị trên thanh trạng thái khi mở Netflix", "Displayed in status bar inside Netflix"),
                NetflixI18n.t("Để trống để ẩn hoàn toàn (VD: Viettel)", "Leave blank to hide (e.g. T-Mobile)"),
                NetflixSettings.getCustomCarrierName(),
                android.text.InputType.TYPE_CLASS_TEXT, 48,
                NetflixI18n.t("Lưu", "Save"),
                raw -> {
                    NetflixSettings.setCustomCarrierName(raw != null ? raw : "");
                    rebuild.run();
                });
        NetflixAppLock.secureAndTrackDialog(dlg);
    }

    private static void promptProxyDialog(final Activity activity, final Runnable rebuild) {
        if (NetflixAppLock.isLocked()) {
            return;
        }
        String init = "";
        String curHost = NetflixSettings.getProxyHost();
        int curPort = NetflixSettings.getProxyPort();
        if (!curHost.isEmpty() && curPort > 0) {
            String curUser = NetflixSettings.getProxyUser();
            String curPass = NetflixSettings.getProxyPass();
            String auth = (!curUser.isEmpty()) ? (curUser + (!curPass.isEmpty() ? ":" + curPass : "") + "@") : "";
            init = NetflixSettings.getProxyType() + "://" + auth + curHost + ":" + curPort;
        }
        android.app.Dialog dlg = AuroraComponents.showGlassInputModal(
                activity, brandSpec(activity),
                NetflixI18n.t("Cấu hình Proxy cho Netflix", "Configure Netflix Proxy"),
                NetflixI18n.t("Hỗ trợ SOCKS5 hoặc HTTP/HTTPS", "Supports SOCKS5 or HTTP/HTTPS proxy"),
                "socks5://127.0.0.1:9050  or  http://user:pass@host:port",
                init, android.text.InputType.TYPE_CLASS_TEXT, 256,
                NetflixI18n.t("Áp dụng", "Apply"),
                raw -> {
                    boolean ok = NetflixProxyRouter.parseAndSaveProxyUri(raw != null ? raw : "");
                    Toast.makeText(activity, ok
                            ? NetflixI18n.t("Đã cập nhật Proxy.", "Proxy updated.")
                            : NetflixI18n.t("Định dạng không hợp lệ (host:port).", "Invalid proxy format (host:port)."),
                            Toast.LENGTH_SHORT).show();
                    rebuild.run();
                });
        NetflixAppLock.secureAndTrackDialog(dlg);
    }

    private static View makeWatchStatsCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        int todayMin = NetflixSettings.getWatchSecondsToday() / 60;
        int totalMin = NetflixSettings.getWatchSecondsTotal() / 60;
        int skips = NetflixSettings.getAutoSkipsCount();
        int ads = NetflixSettings.getAdsSkippedCount();

        TextView title = new TextView(activity);
        title.setText(NetflixI18n.t("Thống kê xem phim cục bộ (100% offline)", "Local Watch Stats (100% on-device)"));
        title.setTextColor(pal.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title);

        NetflixBingeAnalytics.WeeklySummary wk = NetflixBingeAnalytics.loadWeeklySummary(activity);
        String bedtimeBadge = NetflixBingeAnalytics.formatBedtimeBadge(activity, isViUi());
        TextView stats = new TextView(activity);
        stats.setText(NetflixI18n.t(
                "Hôm nay: " + todayMin + " phút  •  7 ngày: " + wk.totalMinutes7d + "p " + wk.sparkline
                        + "  •  Skip: " + skips + "  •  QC chặn: " + ads
                        + (bedtimeBadge.isEmpty() ? "" : ("\n" + bedtimeBadge)),
                "Today: " + todayMin + "m  •  7d: " + wk.totalMinutes7d + "m " + wk.sparkline
                        + "  •  Skips: " + skips + "  •  Ads: " + ads
                        + (bedtimeBadge.isEmpty() ? "" : ("\n" + bedtimeBadge))));
        stats.setTextColor(pal.textSecondary);
        stats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        stats.setPadding(0, dp(activity, 4), 0, 0);
        card.addView(stats);

        int curBed = NetflixBingeAnalytics.getBedtimeMinutes(activity);
        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("Đặt lại thống kê", "Reset Stats"),
                curBed < 0 ? NetflixI18n.t("Giờ ngủ: 23:30", "Bedtime: 23:30")
                        : (curBed == 23 * 60 + 30 ? NetflixI18n.t("Giờ ngủ: 00:30", "Bedtime: 00:30")
                        : NetflixI18n.t("Tắt nhắc ngủ", "Off Bedtime"))
        }, new Runnable[]{
                new Runnable() {
                    @Override
                    public void run() {
                        NetflixSettings.resetWatchStats();
                        rebuild.run();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        int next = curBed < 0 ? (23 * 60 + 30) : (curBed == 23 * 60 + 30 ? 30 : -1);
                        NetflixBingeAnalytics.setBedtimeMinutes(activity, next);
                        rebuild.run();
                    }
                }
        }));
        return card;
    }

    private static View makeQuickProfilesCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        TextView tv = new TextView(activity);
        tv.setText(NetflixI18n.t("Hồ sơ nhanh 1 chạm (Quick Profiles)", "1-Tap Quick Profiles"));
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);

        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("🌙 Rạp đêm", "🌙 Cinema Night"),
                NetflixI18n.t("📚 Học ngoại ngữ", "📚 Language Study"),
                NetflixI18n.t("🍿 Cày phim", "🍿 Binge Auto"),
                NetflixI18n.t("🛡 Riêng tư Max", "🛡 Privacy Max"),
                NetflixI18n.t("↺ Gốc (Stock)", "↺ Pure Stock"),
        }, new Runnable[]{
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "cinema_night", rebuild); } },
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "language_study", rebuild); } },
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "binge_auto", rebuild); } },
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "privacy_max", rebuild); } },
                new Runnable() { @Override public void run() { applyQuickProfile(activity, "pure_stock", rebuild); } },
        }));
        return card;
    }

    private static void applyQuickProfile(final Activity activity, final String profile, final Runnable rebuild) {
        Runnable apply = new Runnable() {
            @Override
            public void run() {
                if ("pure_stock".equals(profile)) {
                    NetflixSettings.setPaused(true);
                } else {
                    NetflixSettings.setPaused(false);
                    if ("cinema_night".equals(profile)) {
                        enableIfApplied(NetflixPatchFeature.CINEMA_NIGHT_FILTER, true);
                        NetflixSettings.setNightDimPercent(30);
                        NetflixSettings.setNightTintMode(NetflixPlayerToolbox.TINT_WARM);
                        enableIfApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true);
                        NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_NIGHT_DRC);
                        enableIfApplied(NetflixPatchFeature.AMOLED_DARK_THEME, true);
                    } else if ("language_study".equals(profile)) {
                        enableIfApplied(NetflixPatchFeature.PLAYER_AB_LOOP, true);
                        enableIfApplied(NetflixPatchFeature.SCENE_BOOKMARKS, true);
                        enableIfApplied(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED, true);
                        enableIfApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
                        enableIfApplied(NetflixPatchFeature.PREFERRED_LANGUAGE, true);
                        enableIfApplied(NetflixPatchFeature.DISABLE_PAUSE_TIMEOUT, true);
                    } else if ("binge_auto".equals(profile)) {
                        enableIfApplied(NetflixPatchFeature.AUTO_SKIP, true);
                        enableIfApplied(NetflixPatchFeature.SKIP_STILL_WATCHING, true);
                        enableIfApplied(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK, true);
                        enableIfApplied(NetflixPatchFeature.KEEP_SCREEN_AWAKE, true);
                        enableIfApplied(NetflixPatchFeature.SKIP_ADS, true);
                        enableIfApplied(NetflixPatchFeature.HIDE_PAUSE_ADS, true);
                    } else if ("privacy_max".equals(profile)) {
                        enableIfApplied(NetflixPatchFeature.BLOCK_TELEMETRY, true);
                        enableIfApplied(NetflixPatchFeature.HIDE_DEVICE_IDS, true);
                        enableIfApplied(NetflixPatchFeature.SANITIZE_SHARE_LINKS, true);
                        enableIfApplied(NetflixPatchFeature.BLOCK_PROMO_NOTIFICATIONS, true);
                        enableIfApplied(NetflixPatchFeature.BLOCK_UMA_POPUPS, true);
                    }
                }
                NetflixRuntime.refreshAudioVolumeBoost();
                NetflixRuntime.refreshActiveKeepScreenAwake();
                NetflixPlayerToolbox.refreshActivePlayerUi();
                NetflixLifecycleController.applyRefreshRate(activity);
                Toast.makeText(activity,
                        NetflixI18n.t("Đã áp dụng hồ sơ: ", "Applied profile: ") + profile,
                        Toast.LENGTH_SHORT).show();
                rebuild.run();
            }
        };
        if ("pure_stock".equals(profile)) {
            NetflixAppLock.confirmSensitiveChange(activity, apply, rebuild);
        } else {
            apply.run();
        }
    }

    private static void enableIfApplied(NetflixPatchFeature f, boolean enabled) {
        if (NetflixSettings.isApplied(f) && f.isToggleable()) {
            NetflixSettings.setFeatureEnabled(f, enabled);
        }
    }

    private static View makeSleepTimerCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        int rem = NetflixRuntime.getSleepTimerRemainingMinutes();
        boolean endEp = NetflixRuntime.isSleepAtEndOfEpisode();
        TextView tv = new TextView(activity);
        String status = endEp
                ? NetflixI18n.t(" (Dừng hết tập)", " (End of Episode)")
                : (rem > 0
                ? " (" + rem + NetflixI18n.t(" phút còn lại)", "m left)")
                : NetflixI18n.t(" (Đang tắt)", " (Off)"));
        tv.setText(NetflixI18n.t("Hẹn giờ ngủ", "Sleep Timer") + status);
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);

        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("Tắt", "Off"), "15m", "30m", "45m", "60m", "+10m",
                NetflixI18n.t("Hết tập", "End of Ep"),
        }, new Runnable[]{
                new Runnable() { @Override public void run() { NetflixRuntime.cancelSleepTimer(); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(15); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(30); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(45); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepTimer(60); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.extendSleepTimer(10); rebuild.run(); } },
                new Runnable() { @Override public void run() { NetflixRuntime.startSleepAtEndOfEpisode(); rebuild.run(); } },
        }));
        return card;
    }

    private static View makeQuickActionsCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 10);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(dp(activity, 20));
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        boolean first = true;
        if (NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                && NetflixSettings.isActive(NetflixPatchFeature.HIDDEN_CATEGORIES)) {
            Button cats = makeChipButton(activity, NetflixI18n.t("Thể loại ẩn", "Hidden Categories"));
            cats.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixRuntime.openHiddenCategories(activity);
                }
            });
            row.addView(cats);
            first = false;

            Button surprise = makeChipButton(activity, NetflixI18n.t("Ngẫu nhiên", "Surprise Me"));
            ((LinearLayout.LayoutParams) surprise.getLayoutParams()).setMarginStart(dp(activity, 8));
            surprise.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixRuntime.openSurpriseMe(activity);
                }
            });
            row.addView(surprise);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            Button srtBtn = makeChipButton(activity, NetflixI18n.t("Phụ đề ngoài SRT", "External SRT"));
            if (!first) {
                ((LinearLayout.LayoutParams) srtBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            srtBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixExternalSubtitles.openSubtitleStudioDialog(activity, rebuild);
                }
            });
            row.addView(srtBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                || NetflixSettings.isApplied(NetflixPatchFeature.WATCHLIST_NOTES)) {
            Button lookupBtn = makeChipButton(activity, NetflixI18n.t("Tra IMDb / SubDL", "IMDb / SubDL"));
            if (!first) {
                ((LinearLayout.LayoutParams) lookupBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            lookupBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixMediaLookup.openLookupDialog(activity, "");
                }
            });
            row.addView(lookupBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST)) {
            Button eqBtn = makeChipButton(activity, NetflixI18n.t("🎛 5-Band EQ", "🎛 5-Band EQ"));
            if (!first) {
                ((LinearLayout.LayoutParams) eqBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            eqBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixAudioEqStudio.openEqStudioDialog(activity, rebuild);
                }
            });
            row.addView(eqBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.STORAGE_ARTWORK_CLEANER)) {
            Button reloadBtn = makeChipButton(activity, NetflixI18n.t("🔄 Reload Netflix", "🔄 Reload Netflix"));
            if (!first) {
                ((LinearLayout.LayoutParams) reloadBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            reloadBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixWaveRStudio.performSoftReload(activity);
                }
            });
            row.addView(reloadBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.TRAKT_SCROBBLER)) {
            Button traktBtn = makeChipButton(activity, "🔄 Trakt.tv");
            if (!first) {
                ((LinearLayout.LayoutParams) traktBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            traktBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixTraktScrobbler.openConfigDialog(activity);
                }
            });
            row.addView(traktBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.AI_SUB_TRANSLATOR)) {
            Button aiSubBtn = makeChipButton(activity, NetflixI18n.t("🤖 AI Dịch Sub", "🤖 AI Sub"));
            if (!first) {
                ((LinearLayout.LayoutParams) aiSubBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            aiSubBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixAiSubTranslator.openTranslatorConfigDialog(activity);
                }
            });
            row.addView(aiSubBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.RANDOM_EPISODE_PICKER)) {
            Button randBtn = makeChipButton(activity, NetflixI18n.t("🎲 Ngẫu nhiên", "🎲 Surprise Me"));
            if (!first) {
                ((LinearLayout.LayoutParams) randBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            randBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.startActivity(new android.content.Intent(activity, SurpriseMeActivity.class));
                }
            });
            row.addView(randBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.EAR_HEALTH_GUARD)) {
            Button earBtn = makeChipButton(activity, NetflixI18n.t("Bảo vệ thính giác", "Ear Health"));
            if (!first) {
                ((LinearLayout.LayoutParams) earBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            earBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixEarHealthGuard.showDialog(activity, rebuild);
                }
            });
            row.addView(earBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
            Button profBtn = makeChipButton(activity, NetflixI18n.t("Hồ sơ Âm thanh", "Device Audio"));
            if (!first) {
                ((LinearLayout.LayoutParams) profBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            profBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixDeviceAudioProfile.showDialog(activity, rebuild);
                }
            });
            row.addView(profBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.WATCHLIST_NOTES)) {
            Button notesBtn = makeChipButton(activity, NetflixI18n.t("Sổ tay phim", "Watchlist Notes")
                    + " (" + NetflixWatchlistNotes.list().size() + ")");
            if (!first) {
                ((LinearLayout.LayoutParams) notesBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            notesBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixWatchlistNotes.showDialog(activity, rebuild);
                }
            });
            row.addView(notesBtn);

            Button tcNotesBtn = makeChipButton(activity, NetflixI18n.t("Ghi chú Timecode", "Timecode Notes")
                    + " (" + NetflixWaveVController.loadWatchNotes().size() + ")");
            ((LinearLayout.LayoutParams) tcNotesBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            tcNotesBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixWaveVController.openWatchNotesVaultDialog(activity, rebuild);
                }
            });
            row.addView(tcNotesBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_AB_LOOP)) {
            Button studyBtn = makeChipButton(activity, NetflixI18n.t("Kho câu thoại Anki", "Quote Study Lab")
                    + " (" + NetflixQuoteStudyLab.loadAll(activity).size() + ")");
            if (!first) {
                ((LinearLayout.LayoutParams) studyBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            first = false;
            studyBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixQuoteStudyLab.openStudyDeck(activity, 0L, false);
                }
            });
            row.addView(studyBtn);

            Button showProfBtn = makeChipButton(activity, NetflixI18n.t("Cấu hình từng phim", "Per-Title Memory")
                    + " (" + NetflixPerTitleMemory.loadAll(activity).size() + ")");
            ((LinearLayout.LayoutParams) showProfBtn.getLayoutParams()).setMarginStart(dp(activity, 8));
            showProfBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixPerTitleMemory.openProfilesSheet(activity, rebuild);
                }
            });
            row.addView(showProfBtn);
        }

        if (NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES)) {
            Button profLang = makeChipButton(activity, NetflixI18n.t("Ngôn ngữ Profile", "Profile Languages"));
            if (!first) {
                ((LinearLayout.LayoutParams) profLang.getLayoutParams()).setMarginStart(dp(activity, 8));
            }
            profLang.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixRuntime.openProfileLanguages(activity);
                }
            });
            row.addView(profLang);
        }

        hsv.addView(row);
        card.addView(hsv);
        return card;
    }

    private static View makeBackupAndLogsCard(final Activity activity, final Runnable rebuild) {
        AuroraTokens.AuroraPalette pal = activePalette(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, pal, false, false, 0));
        int p = dp(activity, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(activity, 8);
        card.setLayoutParams(lp);

        TextView tv = new TextView(activity);
        tv.setText(NetflixI18n.t("Sao lưu & Nhật ký chẩn đoán", "Backup & Diagnostic Logs"));
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tv);

        card.addView(makeChipRow(activity, new String[]{
                NetflixI18n.t("Sao chép JSON", "Copy JSON"),
                NetflixI18n.t("Nhập JSON", "Import JSON"),
                NetflixI18n.t("Xem Log", "View Logs"),
                NetflixI18n.t("Đặt lại", "Reset"),
        }, new Runnable[]{
                new Runnable() {
                    @Override
                    public void run() {
                        try {
                            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                ClipData clip = ClipData.newPlainText("zaxor_netflix_settings", NetflixSettings.exportJson());
                                if (android.os.Build.VERSION.SDK_INT >= 24) {
                                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                                    clip.getDescription().setExtras(extras);
                                }
                                cm.setPrimaryClip(clip);
                                Toast.makeText(activity, NetflixI18n.t("Đã sao chép JSON cài đặt.", "Copied settings JSON."), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Throwable ignored) {}
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        Runnable doImport = new Runnable() {
                            @Override
                            public void run() {
                                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                                    CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(activity);
                                    int n = NetflixSettings.importJson(cs == null ? "" : cs.toString());
                                    if (n >= 0) {
                                        NetflixRuntime.refreshAudioVolumeBoost();
                                        NetflixRuntime.refreshActiveKeepScreenAwake();
                                        NetflixPlayerToolbox.refreshActivePlayerUi();
                                        NetflixLifecycleController.applyRefreshRate(activity);
                                        Toast.makeText(activity, NetflixI18n.t("Đã nhập " + n + " mục.", "Imported " + n + " keys."), Toast.LENGTH_SHORT).show();
                                        rebuild.run();
                                    } else {
                                        Toast.makeText(activity, NetflixI18n.t("JSON không hợp lệ.", "Invalid JSON."), Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        };
                        NetflixAppLock.confirmSensitiveChange(activity, doImport, null);
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        String logs = NetflixLogger.dump();
                        android.app.Dialog logDlg = AuroraComponents.showGlassMessageModal(
                                activity, brandSpec(activity),
                                NetflixI18n.t("Nhật ký chẩn đoán Netflix Aurora", "Netflix Aurora Diagnostic Logs"),
                                NetflixI18n.t("Nhật ký nội bộ trên thiết bị", "In-process runtime diagnostics"),
                                logs, true,
                                NetflixI18n.t("Sao chép", "Copy"), () -> {
                                    try {
                                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                                        if (cm != null) {
                                            ClipData clip = ClipData.newPlainText("zaxor_netflix_logs", NetflixLogger.dump());
                                            if (android.os.Build.VERSION.SDK_INT >= 24) {
                                                android.os.PersistableBundle extras = new android.os.PersistableBundle();
                                                extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                                                clip.getDescription().setExtras(extras);
                                            }
                                            cm.setPrimaryClip(clip);
                                        }
                                    } catch (Throwable ignored) {}
                                },
                                NetflixI18n.t("Đóng", "Close"), null, null, null);
                        NetflixAppLock.secureAndTrackDialog(logDlg);
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        android.app.Dialog resetDlg = AuroraComponents.showGlassMessageModal(
                                activity, brandSpec(activity),
                                NetflixI18n.t("Đặt lại mặc định?", "Reset all settings?"),
                                NetflixI18n.t("Khôi phục cấu hình ban đầu", "Restore default Netflix Aurora preferences"),
                                NetflixI18n.t("Toàn bộ tùy chỉnh Netflix Aurora sẽ về mặc định ban đầu.",
                                        "All Netflix Aurora preferences will be restored to defaults."),
                                false,
                                NetflixI18n.t("Đặt lại", "Reset"), () -> {
                                    final Runnable doReset = new Runnable() {
                                        @Override
                                        public void run() {
                                            NetflixSettings.resetAllToDefaults();
                                            NetflixProxyRouter.applyFromSettings();
                                            NetflixRuntime.refreshAudioVolumeBoost();
                                            NetflixRuntime.refreshActiveKeepScreenAwake();
                                            NetflixPlayerToolbox.refreshActivePlayerUi();
                                            NetflixLifecycleController.applyRefreshRate(activity);
                                            rebuild.run();
                                            Toast.makeText(activity, NetflixI18n.t("Đã đặt lại mặc định.", "Reset to defaults."), Toast.LENGTH_SHORT).show();
                                        }
                                    };
                                    if (NetflixSettings.isAppLockEnabledIgnorePause()) {
                                        NetflixAppLock.confirmSensitiveChange(activity, doReset, rebuild);
                                    } else {
                                        doReset.run();
                                    }
                                },
                                NetflixI18n.t("Hủy", "Cancel"), null, null, null);
                        NetflixAppLock.secureAndTrackDialog(resetDlg);
                    }
                }
        }));
        return card;
    }

    private static View makeSwitchCard(
            Context ctx,
            AuroraTokens.AuroraPalette pal,
            String title,
            String desc,
            boolean checked,
            AuroraComponents.OnCheckedChangeListener listener
    ) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(ctx, pal, false, false, 0));
        int p = dp(ctx, 12);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 8);
        card.setLayoutParams(lp);

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(pal.textPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(t);

        TextView d = new TextView(ctx);
        d.setText(desc);
        d.setTextColor(pal.textSecondary);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        textCol.addView(d);
        card.addView(textCol);

        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(ctx, pal, checked);
        sw.setOnCheckedChangeListener(listener);
        card.setOnClickListener(v -> sw.toggle());
        card.addView(sw);
        return card;
    }

    private static View makeChipRow(Context ctx, String[] labels, final Runnable[] actions) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(dp(ctx, 20));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(ctx, 8);
        hsv.setLayoutParams(hlp);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button btn = makeChipButton(ctx, labels[i]);
            LinearLayout.LayoutParams blp = (LinearLayout.LayoutParams) btn.getLayoutParams();
            if (i > 0) {
                blp.setMarginStart(dp(ctx, 6));
            }
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    actions[idx].run();
                }
            });
            row.addView(btn);
        }
        hsv.addView(row);
        return hsv;
    }

    private static Button makeChipButton(Context ctx, String label) {
        AuroraTokens.AuroraPalette pal = activePalette(ctx);
        boolean active = label != null && (label.startsWith("✓ ") || label.startsWith("● "));
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(active ? pal.onAccent : pal.textPrimary);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(AuroraGraphics.makePill(ctx, pal, active, false, pal.accent));
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(ctx, 11), dp(ctx, 6), dp(ctx, 11), dp(ctx, 6));
        b.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AuroraMotion.attachSpringPress(b, pal);
        return b;
    }

    private static GradientDrawable roundedRect(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
