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
import app.zaxor.aurora.AuroraControlHub;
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
        String hostVer = AuroraHubChrome.resolveHostVersion(ctx);
        String[] changelog = {
                NetflixI18n.t("Giao diện Aurora v7.0", "Aurora v7.0 interface"),
                NetflixI18n.t("Hộp công cụ trình phát", "Player toolbox"),
                NetflixI18n.t("Sao lưu hồ sơ", "Profile backup")
        };
        return new AuroraTokens.BrandSpec(
                "Netflix Aurora",
                "Aurora v7.0",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFE50914,
                0xFFF43F5E,
                0xFFF59E0B,
                "https://github.com/K4Z3X0R/kazexor-patches",
                changelog
        );
    }

    static boolean hasMediaLookup() {
        return NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                || NetflixSettings.isApplied(NetflixPatchFeature.WATCHLIST_NOTES);
    }

    static AuroraTokens.AuroraPalette toolboxPalette(Activity activity, AuroraConfig cfg) {
        Host host = new Host(activity);
        return host.palette(activity, cfg, host.brand());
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
        AuroraComponents.registerSecureHost(activity, NetflixAppLock.isLockEnabled());
        AuroraControlHub.show(activity, new Host(activity), () -> {
            activeDialog = null;
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
        });
    }

    /** Netflix state, actions and cards for the shared Aurora hub. */
    private static final class Host extends AuroraControlHub.Host {
        private static final String APP_NAME = "Netflix Aurora";
        private final Activity activity;

        Host(Activity activity) {
            this.activity = activity;
        }

        @Override public AuroraTokens.BrandSpec brand() {
            // Keep the Netflix-local and shared language choices in step before titles are read.
            if (AuroraConfig.hasLanguageModeStored(activity)) {
                String global = AuroraConfig.getLanguageMode(activity);
                if (!global.equals(NetflixSettings.getLanguage())) NetflixSettings.setLanguage(global);
            } else if (!app.zaxor.aurora.AuroraI18n.LANG_AUTO.equals(NetflixSettings.getLanguage())) {
                AuroraConfig.setLanguageMode(activity, NetflixSettings.getLanguage());
            }
            return brandSpec(activity);
        }

        @Override public AuroraTokens.AuroraPalette palette(Context ctx, AuroraConfig cfg,
                AuroraTokens.BrandSpec brand) {
            return AuroraTokens.resolve(ctx, true, cfg, brand);
        }

        @Override public void onWindow(android.app.Dialog dialog) {
            activeDialog = new WeakReference<>(dialog);
            NetflixAppLock.secureAndTrackDialog(dialog);
        }

        @Override public List<AuroraControlHub.Section> sections() {
            List<AuroraControlHub.Section> out = new ArrayList<>();
            for (NetflixPatchFeature.Section section : NetflixPatchFeature.Section.values()) {
                List<AuroraControlHub.Feature> features = new ArrayList<>();
                for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
                    if (f.section != section || !NetflixSettings.isApplied(f)) continue;
                    features.add(new AuroraControlHub.Feature(
                            "nf_" + f.name().toLowerCase(Locale.ROOT), f.title(), f.desc(), f));
                }
                if (!features.isEmpty()) {
                    out.add(new AuroraControlHub.Section(section.name(), section.title(), features));
                }
            }
            return out;
        }

        @Override public boolean isToggleable(AuroraControlHub.Feature feature) {
            return ((NetflixPatchFeature) feature.tag()).isToggleable();
        }

        @Override public boolean isEnabled(AuroraControlHub.Feature feature) {
            NetflixPatchFeature f = (NetflixPatchFeature) feature.tag();
            if (!f.isToggleable()) return true;
            return f == NetflixPatchFeature.APP_LOCK
                    ? NetflixSettings.isAppLockEnabledIgnorePause()
                    : NetflixSettings.isActive(f);
        }

        @Override public boolean setEnabled(AuroraControlHub.Feature feature, boolean enabled, Runnable rebuild) {
            NetflixPatchFeature f = (NetflixPatchFeature) feature.tag();
            boolean appLock = f == NetflixPatchFeature.APP_LOCK;
            if (!appLock && NetflixSettings.isPaused()) {
                Toast.makeText(activity, NetflixI18n.t("Tạm dừng toàn bộ bản vá (Master Pause)",
                        "Master Pause (disable all toggles)"), Toast.LENGTH_SHORT).show();
                return false;
            }
            if (appLock && enabled && !NetflixAppLock.canAuthenticate(activity)) {
                Toast.makeText(activity, NetflixI18n.t(
                        "Thiết bị cần có Vân tay (Android 9) hoặc Khóa màn hình PIN/Sinh trắc học (Android 10+) trước khi bật Khóa ứng dụng.",
                        "Enroll fingerprint (Android 9) or device screen lock (Android 10+) before enabling App Lock."),
                        Toast.LENGTH_LONG).show();
                return false;
            }
            if (appLock && !enabled && NetflixSettings.isAppLockEnabledIgnorePause()) {
                NetflixAppLock.confirmSensitiveChange(activity, () -> {
                    NetflixSettings.setFeatureEnabled(f, false);
                    rebuild.run();
                }, rebuild);
                return false;
            }
            NetflixSettings.setFeatureEnabled(f, enabled);
            applySideEffects(f, enabled);
            return true;
        }

        private void applySideEffects(NetflixPatchFeature f, boolean isChecked) {
            if (f == NetflixPatchFeature.APP_LOCK && isChecked) {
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
        }

        @Override public boolean matches(AuroraControlHub.Feature feature, String query) {
            NetflixPatchFeature f = (NetflixPatchFeature) feature.tag();
            String q = NetflixI18n.fold(query.trim());
            String hay = NetflixI18n.fold(f.titleVi + " " + f.titleEn + " "
                    + app.zaxor.aurora.AuroraI18n.translateEnToTr(f.titleEn) + " " + f.descVi + " " + f.descEn
                    + " " + app.zaxor.aurora.AuroraI18n.translateEnToTr(f.descEn));
            return hay.contains(q)
                    || app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(q, f.title(), f.titleEn, f.titleVi, f.id)
                    || app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(q, f.desc(), f.descEn, f.descVi, f.id);
        }

        @Override public boolean isPaused() {
            return NetflixSettings.isPaused();
        }

        @Override public void setPaused(boolean paused, Runnable rebuild) {
            Runnable apply = () -> {
                NetflixSettings.setPaused(paused);
                refreshRuntime();
                rebuild.run();
            };
            if (NetflixSettings.isAppLockEnabledIgnorePause()) {
                NetflixAppLock.confirmSensitiveChange(activity, apply, rebuild);
            } else {
                apply.run();
            }
        }

        private void refreshRuntime() {
            NetflixRuntime.refreshAudioVolumeBoost();
            NetflixRuntime.refreshActiveKeepScreenAwake();
            NetflixProxyRouter.applyFromSettings();
            NetflixPlayerToolbox.refreshActivePlayerUi();
            NetflixLifecycleController.applyRefreshRate(activity);
        }

        @Override public void setAllEnabled(boolean enabled) {
            // App Lock is never bulk-changed: turning it off needs authentication.
            for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
                if (f != NetflixPatchFeature.APP_LOCK) enableIfApplied(f, enabled);
            }
            refreshRuntime();
        }

        @Override public View details(AuroraControlHub.Feature feature, AuroraTokens.AuroraPalette p,
                Runnable rebuild) {
            NetflixPatchFeature f = (NetflixPatchFeature) feature.tag();
            return featureDetails(activity, p, f, isEnabled(feature), rebuild);
        }

        @Override public void addCards(LinearLayout parent, AuroraTokens.AuroraPalette p, Runnable rebuild) {
            if (NetflixSettings.isApplied(NetflixSettings.MY_NETFLIX_PILL)) {
                parent.addView(makeSwitchCard(activity, p,
                        NetflixI18n.t("Nút nổi X0R", "Floating X0R button"),
                        NetflixI18n.t("Mở cài đặt từ Netflix của tôi.", "Open settings from My Netflix."),
                        NetflixSettings.showMyNetflixPill(), (button, checked) -> {
                            NetflixSettings.putBoolean(NetflixSettings.MY_NETFLIX_PILL, checked);
                            NetflixRuntime.refreshMyNetflixPill();
                        }));
            }
            parent.addView(makeQuickProfilesCard(activity, rebuild));
            parent.addView(makeSleepTimerCard(activity, rebuild));
            parent.addView(makeWatchStatsCard(activity, rebuild));
        }

        @Override public List<AuroraControlHub.Studio> studios(AuroraTokens.AuroraPalette p, Runnable rebuild) {
            return buildStudios(activity, p, rebuild);
        }

        @Override public void addFooter(LinearLayout parent, Runnable rebuild) {
            parent.addView(makeBackupAndLogsCard(activity, rebuild));
            app.zaxor.aurora.AuroraLicenseNotices.addTo(activity, parent, isViUi());
        }

        @Override public void registerIntegrations() {
            app.zaxor.aurora.AuroraSafeMode.registerAppHandler(APP_NAME,
                    (c, safe) -> NetflixSettings.setPaused(safe));
            app.zaxor.aurora.AuroraProfileBackup.registerAppAdapter(APP_NAME,
                    app.zaxor.aurora.AuroraProfileBackup.sharedPrefsAdapter(NetflixSettings.PREFS_NAME));
            app.zaxor.aurora.AuroraPresetProfiles.registerAppHandler(APP_NAME, (c, presetId) -> {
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
            app.zaxor.aurora.AuroraCrashFlightRecorder.registerIsolator(APP_NAME, (c, featureId) -> {
                for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
                    if (f.id.equals(featureId) && NetflixSettings.isApplied(f)) {
                        NetflixSettings.setFeatureEnabled(f, false);
                        return true;
                    }
                }
                return false;
            });
            app.zaxor.aurora.AuroraSupportCenterDialog.registerDiagnosticsProvider(
                    APP_NAME,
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
        }
    }

    private static View featureDetails(final Activity activity, final AuroraTokens.AuroraPalette pal,
            final NetflixPatchFeature f, final boolean activeNow, final Runnable rebuild) {
        final String uiLang = app.zaxor.aurora.AuroraI18n.resolveForAurora(activity, isViUi());
        LinearLayout box = AuroraControlHub.onOffBlock(activity, pal, uiLang, activeNow,
                f.getWhenOnDescription(), f.getWhenOffDescription());
        if (activeNow) {
            View sub = buildSubOptions(activity, f, rebuild);
            if (sub != null) {
                box.addView(sub);
            }
        }
        return box;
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

    private static List<AuroraControlHub.Studio> buildStudios(final Activity activity,
            final AuroraTokens.AuroraPalette p, final Runnable rebuild) {
        List<AuroraControlHub.Studio> out = new ArrayList<>();
        if (NetflixSettings.isApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST)) {
            out.add(new AuroraControlHub.Studio(false, true, AuroraGraphics.Icon.MUSIC, p.accent,
                    NetflixI18n.t("🎛 5-Band EQ", "🎛 5-Band EQ"), NetflixPatchFeature.AUDIO_VOLUME_BOOST.title(),
                    () -> NetflixAudioEqStudio.openEqStudioDialog(activity, rebuild)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            out.add(new AuroraControlHub.Studio(false, true, AuroraGraphics.Icon.CHAT, p.accent,
                    NetflixI18n.t("Phụ đề ngoài SRT", "External SRT"), NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE.title(),
                    () -> NetflixExternalSubtitles.openSubtitleStudioDialog(activity, rebuild)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_AB_LOOP)) {
            out.add(new AuroraControlHub.Studio(false, true, AuroraGraphics.Icon.LAYERS, p.accent,
                    NetflixI18n.t("Kho câu thoại Anki", "Quote Study Lab"), NetflixPatchFeature.PLAYER_AB_LOOP.title(),
                    () -> NetflixQuoteStudyLab.openStudyDeck(activity, 0L, false)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_AB_LOOP)) {
            out.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.SLIDERS, p.accent,
                    NetflixI18n.t("Cấu hình từng phim", "Per-Title Memory"), NetflixPatchFeature.PLAYER_AB_LOOP.title(),
                    () -> NetflixPerTitleMemory.openProfilesSheet(activity, rebuild)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.AI_SUB_TRANSLATOR)) {
            out.add(new AuroraControlHub.Studio(false, true, AuroraGraphics.Icon.GLOBE, p.accent,
                    NetflixI18n.t("🤖 AI Dịch Sub", "🤖 AI Sub"), NetflixPatchFeature.AI_SUB_TRANSLATOR.title(),
                    () -> NetflixAiSubTranslator.openTranslatorConfigDialog(activity)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES) && NetflixSettings.isActive(NetflixPatchFeature.HIDDEN_CATEGORIES)) {
            out.add(new AuroraControlHub.Studio(false, true, AuroraGraphics.Icon.SEARCH, p.accent,
                    NetflixI18n.t("Thể loại ẩn", "Hidden Categories"), NetflixPatchFeature.HIDDEN_CATEGORIES.title(),
                    () -> NetflixRuntime.openHiddenCategories(activity)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES) && NetflixSettings.isActive(NetflixPatchFeature.HIDDEN_CATEGORIES)) {
            out.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.SPARKLE, p.accent,
                    NetflixI18n.t("Ngẫu nhiên", "Surprise Me"), NetflixPatchFeature.HIDDEN_CATEGORIES.title(),
                    () -> NetflixRuntime.openSurpriseMe(activity)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.RANDOM_EPISODE_PICKER)) {
            out.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.SPARKLE, p.accent,
                    NetflixI18n.t("🎲 Ngẫu nhiên", "🎲 Surprise Me"), NetflixPatchFeature.RANDOM_EPISODE_PICKER.title(),
                    () -> activity.startActivity(new android.content.Intent(activity, SurpriseMeActivity.class))));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.WATCHLIST_NOTES)) {
            out.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.STAR, p.accent,
                    NetflixI18n.t("Sổ tay phim", "Watchlist Notes"), NetflixPatchFeature.WATCHLIST_NOTES.title(),
                    () -> NetflixWatchlistNotes.showDialog(activity, rebuild)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.WATCHLIST_NOTES)) {
            out.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.CLOCK, p.accent,
                    NetflixI18n.t("Ghi chú Timecode", "Timecode Notes"), NetflixPatchFeature.WATCHLIST_NOTES.title(),
                    () -> NetflixWaveVController.openWatchNotesVaultDialog(activity, rebuild)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.EAR_HEALTH_GUARD)) {
            out.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.SHIELD, p.accent,
                    NetflixI18n.t("Bảo vệ thính giác", "Ear Health"), NetflixPatchFeature.EAR_HEALTH_GUARD.title(),
                    () -> NetflixEarHealthGuard.showDialog(activity, rebuild)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
            out.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.MUSIC, p.accent,
                    NetflixI18n.t("Hồ sơ Âm thanh", "Device Audio"), NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES.title(),
                    () -> NetflixDeviceAudioProfile.showDialog(activity, rebuild)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES)) {
            out.add(new AuroraControlHub.Studio(false, false, AuroraGraphics.Icon.GLOBE, p.accent,
                    NetflixI18n.t("Ngôn ngữ Profile", "Profile Languages"), NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES.title(),
                    () -> NetflixRuntime.openProfileLanguages(activity)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.STORAGE_ARTWORK_CLEANER)) {
            out.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.RESET, p.accent,
                    NetflixI18n.t("🔄 Reload Netflix", "🔄 Reload Netflix"), NetflixPatchFeature.STORAGE_ARTWORK_CLEANER.title(),
                    () -> NetflixWaveRStudio.performSoftReload(activity)));
        }
        if (NetflixSettings.isApplied(NetflixPatchFeature.TRAKT_SCROBBLER)) {
            out.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.LINK, p.accent,
                    NetflixI18n.t("🔄 Trakt.tv", "🔄 Trakt.tv"), NetflixPatchFeature.TRAKT_SCROBBLER.title(),
                    () -> NetflixTraktScrobbler.openConfigDialog(activity)));
        }
        if (hasMediaLookup()) {
            out.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.SEARCH, p.accent,
                    NetflixI18n.t("Tra IMDb / SubDL", "IMDb / SubDL"), "IMDb \u2022 SubDL",
                    () -> NetflixMediaLookup.openLookupDialog(activity, "")));
        }
        out.add(new AuroraControlHub.Studio(true, false, AuroraGraphics.Icon.BUG, p.accent,
                NetflixI18n.t("\uD83E\uDDEA Mở Cài Đặt & Chẩn Đoán Ẩn Netflix",
                        "\uD83E\uDDEA Open Netflix Hidden Settings & Diagnostics"), "Netflix",
                () -> {
                    try {
                        android.content.Intent i = new android.content.Intent();
                        i.setClassName(activity.getPackageName(), "com.netflix.mediaclient.ui.settings.SettingsActivity");
                        activity.startActivity(i);
                    } catch (Throwable ignored) {
                        Toast.makeText(activity, NetflixI18n.t("Menu ẩn bị hạn chế trên bản build này",
                                "Hidden diagnostics menu restricted on this build"), Toast.LENGTH_SHORT).show();
                    }
                }));
        return out;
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
