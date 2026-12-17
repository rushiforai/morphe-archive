/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySettingsDialog.java
// Java 8 / Android API 26+ / Aurora X0R v6.0 Obsidian Spatial Glass Control Hub for Spotify X0R
// Features: Zero Dead Hub Controls, AuroraTextSafety, AuroraChipFlowLayout, and 1-tap Restart Spotify.

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraChipFlowLayout;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraCrashFlightRecorder;
import app.zaxor.aurora.AuroraGeometry;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraPresetProfiles;
import app.zaxor.aurora.AuroraProfileBackup;
import app.zaxor.aurora.AuroraSafeMode;
import app.zaxor.aurora.AuroraSupportCenterDialog;
import app.zaxor.aurora.AuroraTextSafety;
import app.zaxor.aurora.AuroraTokens;

import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class SpotifySettingsDialog extends Dialog {

    private static final int ACCENT_SPOTIFY = Color.parseColor("#1DB954");
    private static final int ACCENT_EMERALD = Color.parseColor("#1ED760");
    private static final int ACCENT_CYAN = Color.parseColor("#00D4AA");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout featureListContainer;
    private LinearLayout restartBannerSlot;
    private boolean restartPending = false;
    private String searchQuery = "";
    private String activeFilter = AuroraHubChrome.FILTER_ALL;

    public SpotifySettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    static AuroraTokens.BrandSpec brandSpecFor(Activity activity) {
        return new AuroraTokens.BrandSpec(
                "Spotify Aurora",
                "Clean-Room Audio, Declutter & Privacy Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(activity),
                ACCENT_SPOTIFY,
                ACCENT_EMERALD,
                ACCENT_CYAN,
                "https://github.com/K4Z3X0R/kazexor-patches",
                new String[]{
                        "Aurora v6.0 Obsidian Spatial Glass Hub (Zero-Clip Typography, 1-Tap Restart, Themes, 200+ Languages, Safe Mode, Crash Flight Recorder & .kxprof Backup)",
                        "47 clean-room non-root KazeXor patches for Spotify 9.2.8.2987: 4 Standalone Hidden Lab Switches (Karaoke, Podcast Transcript/Video PiP, Speed v2/Queue/Fade/EQ, AI DJ v2/Car Lossless), CMP Popup Discard, Home/Browse Proto Ad & WatchFeed Filter, Smart Sleep Timer Pro, Per-Device BT Volume, Ear Health, Audio Clarity EQ, Driving HUD, Quick-Pins, Clean Share Links, Zero Ad-ID & PBKDF2 App Lock",
                        "Built on MorpheApp patcher framework • 100% Independent Clean-Room KazeXor Patches (GPL-3.0)"
                }
        );
    }

    private boolean isVi() {
        return SpotifySettings.isVietnameseUi();
    }

    private String t(String en, String vi) {
        return isVi() ? vi : en;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, brandSpecFor(host));
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            SpotifyAppLock.secureDialog(this);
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
        AuroraTokens.BrandSpec brand = brandSpecFor(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, brand);
        AuroraComponents.registerSecureHost(host, SpotifyAppLock.isRecentsShieldRequired());
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(SpotifySettings.getLanguage())) {
                SpotifySettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, isVi()));
        rootContainer.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        rootContainer.removeAllViews();

        registerAuroraIntegrations(brand);

        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(14);
        body.setPadding(pad, dp(10), pad, dp(48));
        scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1. Aurora Hero Dashboard
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, brand, auroraConfig, aurora,
                SpotifySettings.getActiveFeatureCount(),
                SpotifySettings.getAppliedCount(),
                isVi(), this::rebuildUi, this::dismiss);
        body.addView(hero, marginBottom(10));

        // 2. Safe Mode Banner if triggered
        if (SpotifyLogger.isSafeModeActive(host)) {
            body.addView(buildSafeModeCard(), marginBottom(10));
        }

        // 3. Master Pause Card
        body.addView(buildMasterPauseCard(), marginBottom(10));

        // 3.2. Hidden Remote Config Debugger Lab (Issue #199: open crash-free Aurora Remote Config Lab
        //      instead of Spotify's stripped debug-only RemoteConfigurationDebugActivity).
        body.addView(AuroraComponents.makeButton(host, aurora,
                t("🧪 Open Spotify Remote Config Lab", "🧪 Mở Spotify Remote Config Lab"),
                1, v -> {
                    try {
                        SpotifyRemoteConfigLab.open(host, isVi());
                    } catch (Throwable ignored) {
                        android.widget.Toast.makeText(host,
                                t("Unable to open Remote Config Lab", "Không thể mở Remote Config Lab"),
                                android.widget.Toast.LENGTH_SHORT).show();
                    }
                }), marginBottom(10));

        // 3.5. Dynamic Restart Required Banner (appears immediately when any restart-flagged switch is toggled)
        restartBannerSlot = new LinearLayout(host);
        restartBannerSlot.setOrientation(LinearLayout.VERTICAL);
        body.addView(restartBannerSlot, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        renderRestartBanner();

        // 4. Quick Studios Deck (strictly isApplied-gated -> Zero Dead Hub Controls!)
        View studioDeck = buildQuickStudioDeck();
        if (studioDeck != null) {
            body.addView(buildSectionTitle(t("Quick Studios & Tools", "Studio & Công cụ nhanh")), marginBottom(6));
            body.addView(studioDeck, marginBottom(12));
        }

        // 5. Search & Filter Strip
        body.addView(buildSearchBar(), marginBottom(8));
        body.addView(buildFilterStrip(), marginBottom(10));

        // 6. Feature List (ONLY isApplied features!)
        featureListContainer = new LinearLayout(host);
        featureListContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(featureListContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        renderFeatures();

        rootContainer.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void registerAuroraIntegrations(AuroraTokens.BrandSpec brand) {
        AuroraSafeMode.registerAppHandler(brand.appName, (ctx, safe) -> {
            SpotifySettings.setMasterPaused(safe);
            SpotifyRuntime.refreshActiveWindow();
        });
        AuroraProfileBackup.registerAppAdapter(brand.appName,
                AuroraProfileBackup.sharedPrefsAdapter(SpotifySettings.PREFS_NAME));
        AuroraPresetProfiles.registerAppHandler(brand.appName, (ctx, presetId) -> {
            int changed = 0;
            SpotifyPatchFeature[] list = null;
            if (AuroraPresetProfiles.PRESET_STEALTH.equals(presetId)) {
                list = new SpotifyPatchFeature[]{
                        SpotifyPatchFeature.SANITIZE_SHARE_LINKS,
                        SpotifyPatchFeature.ZERO_AD_ID_PRIVACY,
                        SpotifyPatchFeature.RECENTS_PRIVACY_SHIELD
                };
            } else if (AuroraPresetProfiles.PRESET_OLED_SMOOTH.equals(presetId)) {
                list = new SpotifyPatchFeature[]{
                        SpotifyPatchFeature.OLED_NIGHT_VEIL,
                        SpotifyPatchFeature.HIGH_REFRESH_120HZ,
                        SpotifyPatchFeature.DISABLE_CANVAS_LOOPS
                };
            } else if (AuroraPresetProfiles.PRESET_WORK_FOCUS.equals(presetId)) {
                list = new SpotifyPatchFeature[]{
                        SpotifyPatchFeature.HIDE_HOME_BRAND_ADS_PROMOS,
                        SpotifyPatchFeature.HIDE_WATCH_FEED_STORIES,
                        SpotifyPatchFeature.HIDE_CONCERTS_MERCH,
                        SpotifyPatchFeature.BLOCK_IN_APP_MESSAGES
                };
            }
            if (list != null) {
                for (SpotifyPatchFeature f : list) {
                    if (SpotifySettings.isApplied(f)) {
                        SpotifySettings.setFeatureToggledOn(f, true);
                        changed++;
                    }
                }
            }
            SpotifyRuntime.refreshActiveWindow();
            return changed;
        });
        AuroraCrashFlightRecorder.registerIsolator(brand.appName, (ctx, featureId) -> {
            SpotifyPatchFeature f = SpotifyPatchFeature.byId(featureId);
            if (f != null && SpotifySettings.isApplied(f)) {
                SpotifySettings.setFeatureToggledOn(f, false);
                return true;
            }
            return false;
        });
        AuroraSupportCenterDialog.registerDiagnosticsProvider(
                brand.appName,
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        return "paused=" + SpotifySettings.isMasterPaused()
                                + ", active=" + SpotifySettings.getActiveFeatureCount()
                                + "/" + SpotifySettings.getAppliedCount()
                                + ", route=" + SpotifyAudioGuard.getActiveDeviceKey()
                                + ", " + SpotifySignatureTrust.formatDiagnosticSummary()
                                + ", hits=" + SpotifyHooks.formatHitSummary();
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return SpotifyLogger.dumpDiagnostics();
                    }
                });
    }

    private View buildSafeModeCard() {
        LinearLayout card = makeCard(aurora.danger);
        TextView msg = makeText(t(
                "Safe Mode / CrashGuard is active. Non-essential hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật. Các hook không thiết yếu đang tạm dừng."), 12.5f, aurora.textPrimary, false);
        card.addView(msg);
        TextView btn = AuroraComponents.makeButton(host, aurora, t("Exit Safe Mode", "Thoát Chế độ An toàn"), 2, v -> {
            SpotifyLogger.clearSafeMode(host);
            rebuildUi();
            SpotifyRuntime.refreshActiveWindow();
        });
        card.addView(btn, marginTop(8));
        return card;
    }

    private View buildMasterPauseCard() {
        final boolean paused = SpotifySettings.isMasterPaused();
        LinearLayout card = makeCard(paused ? aurora.warning : 0);
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout col = new LinearLayout(host);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(makeText(t("Master Pause (Stock Behavior)", "Tạm dừng toàn bộ Aurora (Về bản gốc)"), 14f, aurora.textPrimary, true));
        col.addView(makeText(t("Temporarily bypass all runtime switches without losing settings.",
                "Tạm ngưng mọi công tắc Aurora để so sánh bản gốc mà không mất cấu hình."), 11.5f, aurora.textSecondary, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, paused);
        sw.setOnCheckedChangeListener((b, checked) -> {
            SpotifySettings.setMasterPaused(checked);
            SpotifyAudioGuard.applyEqFromSettings();
            SpotifyRuntime.refreshActiveWindow();
            rebuildUi();
        });
        row.addView(sw);
        card.addView(row);
        return card;
    }

    /** Zero Dead Hub Controls: only adds Quick Studio tiles whose corresponding patch isApplied(). */
    private View buildQuickStudioDeck() {
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout strip = new LinearLayout(host);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        int count = 0;

        if (SpotifySettings.isApplied(SpotifyPatchFeature.X0R_SETTINGS_HUB)) {
            strip.addView(makeStudioChip(t("Restart Spotify", "Khởi động lại App"),
                    v -> triggerRestartSpotify()));
            count++;
            strip.addView(makeStudioChip(t("Hidden Lab (18 Flags)", "Cờ ẩn Lab (18 cờ)"),
                    v -> showHiddenLabDialog()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.SMART_SLEEP_TIMER_PRO)) {
            long rem = SpotifyAudioGuard.getSleepRemainingSeconds();
            String lbl = rem > 0
                    ? t("Sleep (" + ((rem + 59) / 60) + "m)", "Ngủ (" + ((rem + 59) / 60) + "p)")
                    : t("Sleep Timer Pro", "Hẹn giờ ngủ Pro");
            strip.addView(makeStudioChip(lbl, v -> showSleepTimerStudio()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.AUDIO_CLARITY_EQ)) {
            strip.addView(makeStudioChip(t("EQ: " + SpotifySettings.getEqPreset(), "EQ: " + SpotifySettings.getEqPreset()),
                    v -> showEqStudio()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.LOCAL_QUICK_PINS_DOCK)) {
            strip.addView(makeStudioChip(t("Quick-Pins Dock", "Ghim nhanh URI"), v -> showQuickPinsDialog()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.PERSONAL_TRACK_NOTES_VAULT)) {
            strip.addView(makeStudioChip(t("Track Notes Vault", "Sổ ghi chú nhạc"), v -> showNotesVaultDialog()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.DRIVING_DESK_HUD)) {
            strip.addView(makeStudioChip(t("Driving HUD", "Chế độ lái xe"), v -> {
                dismiss();
                SpotifyRuntime.toggleDrivingHud(host);
            }));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.TOUCH_LOCK_VOL_SKIP)) {
            strip.addView(makeStudioChip(t("Touch Lock", "Khóa chạm"), v -> {
                dismiss();
                SpotifyRuntime.toggleTouchLock(host);
            }));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.LISTENING_STATS_CURFEW)) {
            long todayMin = SpotifyAudioGuard.getTodayListeningSeconds() / 60L;
            strip.addView(makeStudioChip(t("Stats: " + todayMin + "m today", "Nghe: " + todayMin + "p hôm nay"),
                    v -> showListeningStatsDialog()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.BIOMETRIC_PIN_APP_LOCK)) {
            strip.addView(makeStudioChip(t("PIN Lock Setup", "Đặt mã PIN"), v -> showPinSetupDialog()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.PER_APP_PROXY_ROUTER)) {
            strip.addView(makeStudioChip(t("Proxy Router", "Cấu hình Proxy"), v -> showProxySetupDialog()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.RAISE_PIN_LIMIT)) {
            strip.addView(makeStudioChip(t("Pin Cap: " + SpotifySettings.getPinLimitValue(),
                    "Trần ghim: " + SpotifySettings.getPinLimitValue()), v -> showPinLimitPicker()));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.REMOTE_CONFIG_FLAG_LAB)) {
            strip.addView(makeStudioChip(t("Flag Lab", "Cờ Ẩn Lab"), v -> {
                markRestartPending();
                SpotifyRemoteConfigLab.open(host, isVi());
            }));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.LYRICS_LRC_EXPORTER)) {
            strip.addView(makeStudioChip(t("Lyrics .LRC", "Xuất .LRC"),
                    v -> SpotifyLyricsAndSpeedLab.openLyricsDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.CUSTOM_SPEED_STUDIO)) {
            strip.addView(makeStudioChip(
                    String.format(java.util.Locale.US, "Speed %.2fx", SpotifyLyricsAndSpeedLab.getPlaybackSpeed()),
                    v -> SpotifyLyricsAndSpeedLab.openSpeedDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO)) {
            strip.addView(makeStudioChip(t("Accent Studio", "Màu Accent"),
                    v -> SpotifyExclusiveWeapons.openAccentStudioDialog(host, isVi(), this::renderFeatures)));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.VINYL_PITCH_REVERB_DSP)) {
            strip.addView(makeStudioChip(t("Vinyl DSP", "Vinyl Reverb"),
                    v -> SpotifyExclusiveWeapons.openVinylDspDialog(host, isVi(), this::renderFeatures)));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.LAN_SERVER_AUDIO_STREAMER)) {
            strip.addView(makeStudioChip(t("LAN Streamer", "Nhạc LAN/NAS"),
                    v -> SpotifyExclusiveWeapons.openLanStreamerDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.TRUE_RANDOM_SHUFFLE_PLUS)) {
            strip.addView(makeStudioChip(t("Shuffle+ Pins", "Trộn Shuffle+"),
                    v -> SpotifyExclusiveWeapons.triggerFisherYatesShuffleDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.STEREO_BALANCE_MONO_STUDIO)) {
            strip.addView(makeStudioChip(t("Balance / Mono", "Loa / Mono"),
                    v -> SpotifyExclusiveWeapons.openBalanceMonoDialog(host, isVi(), this::renderFeatures)));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.CROSS_PLATFORM_SONGLINK)) {
            strip.addView(makeStudioChip(t("Songlink", "Đổi Songlink"),
                    v -> SpotifyExclusiveWeapons.openSonglinkDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.FOCUS_POMODORO_TIMER)) {
            String pLbl = SpotifyExclusiveWeapons.isPomodoroActive()
                    ? t("Pomodoro: " + SpotifyExclusiveWeapons.getPomodoroRemainingMinutes() + "m",
                        "Pomodoro: " + SpotifyExclusiveWeapons.getPomodoroRemainingMinutes() + "p")
                    : t("Focus Pomodoro", "Focus Pomodoro");
            strip.addView(makeStudioChip(pLbl,
                    v -> SpotifyExclusiveWeapons.openPomodoroDialog(host, isVi(), this::renderFeatures)));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.HD_ARTWORK_METADATA_SAVER)) {
            strip.addView(makeStudioChip(t("HD Track Saver", "Lưu Bìa HD"),
                    v -> SpotifyExclusiveWeapons.openArtworkSaverDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.AUDIOPHILE_DAC_TELEMETRY)) {
            strip.addView(makeStudioChip(t("DAC Telemetry", "Thông số DAC"),
                    v -> SpotifyAudiophileApexSuite.openAudiophileTelemetryDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.DEDICATED_BASS_BOOST_DSP)) {
            strip.addView(makeStudioChip(t("Sub-Bass Boost", "Sub-Bass"),
                    v -> SpotifyAudiophileApexSuite.openBassBoostDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.OFFLINE_MINI_WRAPPED)) {
            strip.addView(makeStudioChip(t("Mini Wrapped", "Mini Wrapped"),
                    v -> SpotifyAudiophileApexSuite.openMiniWrappedAndM3uDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.SAFE_OFFLINE_CACHE_CLEANER)) {
            strip.addView(makeStudioChip(t("Safe Cache Clean", "Dọn Cache"),
                    v -> SpotifyAudiophileApexSuite.openSafeCacheCleanerDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.SMART_TRACK_AUTO_SKIPPER)) {
            strip.addView(makeStudioChip(t("Auto-Skip Rules", "Sổ đen Skip"),
                    v -> SpotifyAudiophileApexSuite.openAutoSkipBlacklistDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.LRCLIB_SYNCED_LYRICS_FETCHER)) {
            strip.addView(makeStudioChip(t("LRCLIB Lyrics", "Tải LRCLIB"),
                    v -> SpotifyAudiophileApexSuite.openLrclibDialog(host, isVi())));
            count++;
        }
        if (SpotifySettings.isApplied(SpotifyPatchFeature.PODCAST_SPONSORS)) {
            strip.addView(makeStudioChip(t("SponsorBlock", "Mục SponsorBlock"),
                    v -> PodcastSponsors.openCategoriesDialog(host, isVi())));
            count++;
        }

        if (count == 0) return null;
        hsv.addView(strip);
        return hsv;
    }

    private View makeStudioChip(String label, View.OnClickListener l) {
        TextView chip = AuroraComponents.makeButton(host, aurora, label, 1, l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(8));
        chip.setLayoutParams(lp);
        return chip;
    }

    private View buildSearchBar() {
        EditText et = new EditText(host);
        et.setHint(t("Search applied Spotify Aurora features...", "Tìm tính năng Spotify Aurora đã cài..."));
        et.setHintTextColor(aurora.textSecondary);
        et.setTextColor(aurora.textPrimary);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        et.setSingleLine(true);
        et.setText(searchQuery);
        int p = dp(12);
        et.setPadding(p, dp(10), p, dp(10));
        et.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, 0));
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                searchQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                renderFeatures();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        return et;
    }

    private View buildFilterStrip() {
        AuroraChipFlowLayout flow = new AuroraChipFlowLayout(host);
        flow.setGapsDp(8, 8);
        String[][] filters = {
                {AuroraHubChrome.FILTER_ALL, t("All", "Tất cả")},
                {AuroraHubChrome.FILTER_ACTIVE, t("Active", "Đang bật")},
                {AuroraHubChrome.FILTER_INACTIVE, t("Off", "Đang tắt")}
        };
        for (final String[] f : filters) {
            boolean sel = f[0].equals(activeFilter);
            TextView btn = AuroraComponents.makeButton(host, aurora, f[1], sel ? 2 : 0, v -> {
                activeFilter = f[0];
                rebuildUi();
            });
            AuroraTextSafety.configureChipOrButton(btn, f[1]);
            flow.addView(btn);
        }
        return flow;
    }

    private void markRestartPending() {
        restartPending = true;
        renderRestartBanner();
    }

    private void renderRestartBanner() {
        if (restartBannerSlot == null) return;
        restartBannerSlot.removeAllViews();
        if (!restartPending) return;
        LinearLayout card = makeCard(ACCENT_SPOTIFY);
        TextView title = makeText(
                t("Restart Spotify to apply changes", "Khởi động lại Spotify để áp dụng thay đổi"),
                13.5f, ACCENT_EMERALD, true);
        TextView desc = makeText(
                t("Remote-config & hidden lab flags are cached at launch. Tap below to restart cleanly.",
                        "Cờ ẩn và cấu hình khởi chạy được Spotify lưu đệm khi mở app. Bấm nút dưới để khởi động lại ngay."),
                11.8f, aurora.textSecondary, false);
        card.addView(title);
        card.addView(desc, marginTop(3));
        TextView restartBtn = AuroraComponents.makeButton(
                host, aurora, t("Restart Spotify Now", "Khởi động lại Spotify ngay"), 2,
                v -> triggerRestartSpotify());
        card.addView(restartBtn, marginTop(10));
        restartBannerSlot.addView(card, marginBottom(10));
    }

    private void triggerRestartSpotify() {
        Toast.makeText(host, t("Restarting Spotify...", "Đang khởi động lại Spotify..."), Toast.LENGTH_SHORT).show();
        dismiss();
        if (!SpotifyRuntime.restartApp(host)) {
            Toast.makeText(host, t("Please close and reopen Spotify manually.",
                    "Vui lòng đóng và mở lại Spotify thủ công."), Toast.LENGTH_LONG).show();
        }
    }

    private void renderFeatures() {
        if (featureListContainer == null) return;
        featureListContainer.removeAllViews();
        for (SpotifyPatchFeature.Section section : SpotifyPatchFeature.Section.values()) {
            LinearLayout sectionBox = new LinearLayout(host);
            sectionBox.setOrientation(LinearLayout.VERTICAL);
            int added = 0;
            for (final SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
                if (f.section != section) continue;
                // Strict Zero Dead Hub Controls invariant: NEVER render unselected patches!
                if (!SpotifySettings.isApplied(f)) continue;
                boolean on = SpotifySettings.isFeatureToggledOn(f);
                if (AuroraHubChrome.FILTER_ACTIVE.equals(activeFilter) && !on) continue;
                if (AuroraHubChrome.FILTER_INACTIVE.equals(activeFilter) && on) continue;
                if (!searchQuery.isEmpty()) {
                    boolean vi = isVi();
                    if (!app.zaxor.aurora.AuroraI18n.matchesCrossLanguage(
                            searchQuery, f.title(vi) + " " + f.description(vi),
                            f.titleEn + " " + f.descEn, f.titleVi + " " + f.descVi, f.id)) {
                        continue;
                    }
                }
                sectionBox.addView(buildFeatureCard(f), marginBottom(8));
                added++;
            }
            if (added > 0) {
                featureListContainer.addView(buildSectionTitle(section.title(isVi())), marginBottom(6));
                featureListContainer.addView(sectionBox, marginBottom(8));
            }
        }
    }

    private View buildFeatureCard(final SpotifyPatchFeature f) {
        LinearLayout card = makeCard(0);
        LinearLayout top = new LinearLayout(host);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        AuroraTextSafety.enforceRowMinHeight(top, host);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);
        boolean vi = isVi();
        String title = f.title(vi);
        if (f.requiresRestart) {
            title += " (" + app.zaxor.aurora.AuroraI18n.labelRestartPill(
                    vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode()) + ")";
        }
        texts.addView(makeText(title, 13.8f, aurora.textPrimary, true));
        texts.addView(makeText(f.description(vi), 11.5f, aurora.textSecondary, false));
        top.addView(texts, AuroraTextSafety.createWeightedTextColumnParams(host, 10));

        if (f == SpotifyPatchFeature.PERSONAL_TRACK_NOTES_VAULT
                || f == SpotifyPatchFeature.PODCAST_EPISODE_BOOKMARKS
                || f == SpotifyPatchFeature.ANKI_LYRIC_FLASHCARDS) {
            top.addView(makeStudioChip(t("Open", "Mở"), v -> {
                if (!SpotifySettings.isApplied(f)) return;
                if (f == SpotifyPatchFeature.ANKI_LYRIC_FLASHCARDS) showStudyCards();
                else if (f == SpotifyPatchFeature.PODCAST_EPISODE_BOOKMARKS) showAddNotePrompt();
                else showNotesVaultDialog();
            }));
        } else if (f.prefKey != null) {
            final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(
                    host, aurora, SpotifySettings.isFeatureToggledOn(f));
            sw.setOnCheckedChangeListener((b, checked) -> {
                SpotifySettings.setFeatureToggledOn(f, checked);
                AuroraCrashFlightRecorder.recordFeatureToggle(SpotifyLogger.APP_BRAND, f.id, f.titleEn, checked);
                if (f == SpotifyPatchFeature.AUDIO_CLARITY_EQ) SpotifyAudioGuard.applyEqFromSettings();
                if (f == SpotifyPatchFeature.PER_APP_PROXY_ROUTER) SpotifyProxyRouter.applyFromSettings();
                if (f.requiresRestart) markRestartPending();
                SpotifyRuntime.refreshActiveWindow();
            });
            top.addView(sw);
        } else {
            TextView staticBadge = makeText(t("APPLIED", "ĐÃ VÁ"), 11f, ACCENT_EMERALD, true);
            top.addView(staticBadge);
        }
        card.addView(top);
        return card;
    }

    // ---- Interactive Studio Modals (100% Real, Zero Placeholders) ----

    private void showSleepTimerStudio() {
        final String[] opts = {
                t("15 minutes (20s gentle fade)", "15 phút (giảm âm mượt 20s)"),
                t("30 minutes (20s gentle fade)", "30 phút (giảm âm mượt 20s)"),
                t("45 minutes (20s gentle fade)", "45 phút (giảm âm mượt 20s)"),
                t("60 minutes (20s gentle fade)", "60 phút (giảm âm mượt 20s)"),
                t("Extend active timer +5 min", "Gia hạn hẹn giờ đang chạy +5 phút"),
                t("Cancel active sleep timer", "Hủy hẹn giờ ngủ")
        };
        new AlertDialog.Builder(host)
                .setTitle(t("Smart Sleep Timer Pro", "Hẹn giờ ngủ Pro (Fade + Lắc gia hạn)"))
                .setItems(opts, (d, which) -> {
                    if (which == 0) SpotifyAudioGuard.startSleepTimer(host, 15);
                    else if (which == 1) SpotifyAudioGuard.startSleepTimer(host, 30);
                    else if (which == 2) SpotifyAudioGuard.startSleepTimer(host, 45);
                    else if (which == 3) SpotifyAudioGuard.startSleepTimer(host, 60);
                    else if (which == 4) SpotifyAudioGuard.extendSleepTimer(host, 5);
                    else SpotifyAudioGuard.cancelSleepTimer(host, true);
                    rebuildUi();
                }).show();
    }

    private void showEqStudio() {
        final String[] presets = {"FLAT", "BASS_BOOST", "VOCAL_CLARITY", "LATE_NIGHT", "ACOUSTIC_HI_FI"};
        new AlertDialog.Builder(host)
                .setTitle(t("Audio Clarity EQ Preset", "Chọn cấu hình EQ độ nét"))
                .setItems(presets, (d, which) -> {
                    SpotifySettings.putString(SpotifySettings.KEY_EQ_PRESET, presets[which]);
                    SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.AUDIO_CLARITY_EQ, true);
                    SpotifyAudioGuard.applyEqFromSettings();
                    rebuildUi();
                }).show();
    }

    private void showQuickPinsDialog() {
        final List<SpotifyVaultAndPins.QuickPin> pins = SpotifyVaultAndPins.loadQuickPins();
        String[] labels = new String[pins.size() + 1];
        for (int i = 0; i < pins.size(); i++) labels[i] = pins.get(i).label + "  [" + pins.get(i).uri + "]";
        labels[pins.size()] = t("+ Add new Quick-Pin (URL or spotify: URI)", "+ Thêm Ghim Nhanh mới (URL hoặc spotify: URI)");
        new AlertDialog.Builder(host)
                .setTitle(t("Local Quick-Pins Dock", "Thanh Ghim Nhanh cục bộ"))
                .setItems(labels, (d, which) -> {
                    if (which == pins.size()) {
                        showAddQuickPinPrompt();
                    } else {
                        dismiss();
                        SpotifyVaultAndPins.launchQuickPin(host, pins.get(which).uri);
                    }
                }).show();
    }

    private void showAddQuickPinPrompt() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        box.setPadding(p, p, p, p);
        final EditText nameEt = new EditText(host);
        nameEt.setHint(t("Pin label (e.g. Chill Playlist)", "Tên ghim (vd: Nhạc Chill)"));
        final EditText uriEt = new EditText(host);
        uriEt.setHint("https://open.spotify.com/playlist/... or spotify:playlist:...");
        box.addView(nameEt);
        box.addView(uriEt);
        new AlertDialog.Builder(host)
                .setTitle(t("Add Quick-Pin", "Thêm Ghim Nhanh"))
                .setView(box)
                .setPositiveButton(t("Save", "Lưu"), (d, w) -> {
                    SpotifyVaultAndPins.addQuickPin(nameEt.getText().toString(), uriEt.getText().toString());
                    Toast.makeText(host, t("Pin saved locally", "Đã lưu ghim trên máy"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(t("Cancel", "Hủy"), null)
                .show();
    }

    private void showStudyCards() {
        if (!SpotifySettings.isApplied(SpotifyPatchFeature.ANKI_LYRIC_FLASHCARDS)) return;
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(10), dp(18), dp(10));
        EditText phrase = new EditText(host);
        EditText meaning = new EditText(host);
        EditText source = new EditText(host);
        phrase.setHint(t("Phrase", "Cụm từ"));
        meaning.setHint(t("Meaning", "Nghĩa"));
        source.setHint(t("Track or episode (optional)", "Bài hát hoặc tập (tùy chọn)"));
        box.addView(phrase);
        box.addView(meaning);
        box.addView(source);
        new AlertDialog.Builder(host)
                .setTitle(t("Anki study cards", "Thẻ học Anki"))
                .setView(box)
                .setPositiveButton(t("Save", "Lưu"), (dialog, which) -> {
                    boolean saved = SpotifyVaultAndPins.addStudyCard(phrase.getText().toString(),
                            meaning.getText().toString(), source.getText().toString());
                    Toast.makeText(host, saved ? t("Card saved locally", "Đã lưu thẻ trên máy")
                            : t("Check both fields and storage limit", "Kiểm tra hai trường và giới hạn lưu trữ"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(t("Copy saved CSV", "Chép CSV đã lưu"), (dialog, which) -> {
                    String csv = SpotifyVaultAndPins.studyCardsCsv();
                    ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm == null || csv.isEmpty()) {
                        Toast.makeText(host, t("No cards to copy", "Không có thẻ để chép"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    cm.setPrimaryClip(ClipData.newPlainText("Anki CSV", csv));
                    Toast.makeText(host, t("CSV copied", "Đã chép CSV"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(t("Close", "Đóng"), null).show();
    }

    private void showNotesVaultDialog() {
        final List<SpotifyVaultAndPins.NoteEntry> notes = SpotifyVaultAndPins.loadNotes();
        String[] items = new String[notes.size() + 2];
        for (int i = 0; i < notes.size(); i++) {
            SpotifyVaultAndPins.NoteEntry n = notes.get(i);
            items[i] = n.title + (n.timestamp.isEmpty() ? "" : " @" + n.timestamp) + " — " + n.body;
        }
        items[notes.size()] = t("+ Add Track Note / Podcast Timestamp", "+ Thêm ghi chú bài hát / mốc Podcast");
        items[notes.size() + 1] = t("Copy JSON Export to Clipboard", "Sao chép JSON xuất sổ tay");
        new AlertDialog.Builder(host)
                .setTitle(t("Personal Track Notes Vault (Offline)", "Sổ ghi chú bài hát cục bộ"))
                .setItems(items, (d, which) -> {
                    if (which == notes.size()) {
                        showAddNotePrompt();
                    } else if (which == notes.size() + 1) {
                        ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("SpotifyX0RNotes", SpotifyVaultAndPins.exportNotesJson()));
                            Toast.makeText(host, t("Exported notes JSON to clipboard", "Đã sao chép JSON vào khay nhớ"), Toast.LENGTH_SHORT).show();
                        }
                    }
                }).show();
    }

    private void showAddNotePrompt() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        box.setPadding(p, p, p, p);
        final EditText titleEt = new EditText(host);
        titleEt.setHint(t("Track / Podcast name", "Tên bài hát / Podcast"));
        final EditText tsEt = new EditText(host);
        tsEt.setHint(t("Timestamp (e.g. 01:42)", "Mốc thời gian (vd: 01:42)"));
        final EditText bodyEt = new EditText(host);
        bodyEt.setHint(t("Notes, chords, mood...", "Ghi chú, hợp âm, cảm xúc..."));
        box.addView(titleEt);
        if (SpotifySettings.isApplied(SpotifyPatchFeature.PODCAST_EPISODE_BOOKMARKS)) box.addView(tsEt);
        box.addView(bodyEt);
        new AlertDialog.Builder(host)
                .setTitle(t("New Offline Note", "Ghi chú mới (Offline)"))
                .setView(box)
                .setPositiveButton(t("Save", "Lưu"), (d, w) -> {
                    if (titleEt.getText().toString().trim().isEmpty()) {
                        Toast.makeText(host, t("Title required", "Cần nhập tiêu đề"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    SpotifyVaultAndPins.addNote(titleEt.getText().toString(), tsEt.getText().toString(), "", bodyEt.getText().toString());
                    Toast.makeText(host, t("Note saved locally", "Đã lưu ghi chú"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(t("Cancel", "Hủy"), null)
                .show();
    }

    private void showListeningStatsDialog() {
        long todayMin = SpotifyAudioGuard.getTodayListeningSeconds() / 60L;
        long totalMin = SpotifyAudioGuard.getTotalListeningSeconds() / 60L;
        int curfew = SpotifySettings.getCurfewHour();
        new AlertDialog.Builder(host)
                .setTitle(t("On-Device Listening Stats", "Thống kê nghe cục bộ (0% Telemetry)"))
                .setMessage(t(
                        "Today: " + todayMin + " min\nAll-time recorded: " + totalMin + " min\nActive output: "
                                + SpotifyAudioGuard.getActiveDeviceKey() + "\nBedtime curfew hour: " + (curfew < 0 ? "OFF" : curfew + ":00"),
                        "Hôm nay: " + todayMin + " phút\nTổng đã ghi nhận: " + totalMin + " phút\nThiết bị phát: "
                                + SpotifyAudioGuard.getActiveDeviceKey() + "\nGiờ nhắc ngủ: " + (curfew < 0 ? "TẮT" : curfew + ":00")))
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPinSetupDialog() {
        final EditText pinEt = new EditText(host);
        pinEt.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinEt.setHint(t("Enter 4-8 digit PIN", "Nhập mã PIN 4-8 chữ số"));
        new AlertDialog.Builder(host)
                .setTitle(t("Set PBKDF2 App Lock PIN", "Đặt mã PIN khóa Spotify"))
                .setView(pinEt)
                .setPositiveButton(t("Save PIN", "Lưu PIN"), (d, w) -> {
                    String p = pinEt.getText().toString().trim();
                    if (p.length() >= 4) {
                        SpotifyAppLock.setPin(p);
                        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.BIOMETRIC_PIN_APP_LOCK, true);
                        Toast.makeText(host, t("PIN saved (PBKDF2-SHA256)", "Đã lưu mã PIN an toàn"), Toast.LENGTH_SHORT).show();
                        rebuildUi();
                    }
                })
                .setNeutralButton(t("Clear PIN", "Xóa PIN"), (d, w) -> {
                    SpotifyAppLock.clearPin();
                    SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.BIOMETRIC_PIN_APP_LOCK, false);
                    rebuildUi();
                })
                .setNegativeButton(t("Cancel", "Hủy"), null)
                .show();
    }

    private void showProxySetupDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        box.setPadding(p, p, p, p);
        final EditText typeEt = new EditText(host);
        typeEt.setHint("HTTP or SOCKS5");
        typeEt.setText(SpotifySettings.getString(SpotifySettings.KEY_PROXY_TYPE, "HTTP"));
        final EditText hostEt = new EditText(host);
        hostEt.setHint("Proxy host (e.g. 127.0.0.1)");
        hostEt.setText(SpotifySettings.getString(SpotifySettings.KEY_PROXY_HOST, ""));
        final EditText portEt = new EditText(host);
        portEt.setInputType(InputType.TYPE_CLASS_NUMBER);
        portEt.setHint("Port (e.g. 1080)");
        int savedPort = SpotifySettings.getInt(SpotifySettings.KEY_PROXY_PORT, 0);
        if (savedPort > 0) portEt.setText(String.valueOf(savedPort));
        box.addView(typeEt);
        box.addView(hostEt);
        box.addView(portEt);
        new AlertDialog.Builder(host)
                .setTitle(t("Per-App Proxy Router", "Định tuyến Proxy riêng"))
                .setView(box)
                .setPositiveButton(t("Apply", "Áp dụng"), (d, w) -> {
                    int port = 0;
                    try { port = Integer.parseInt(portEt.getText().toString().trim()); } catch (Throwable ignored) {}
                    SpotifySettings.putString(SpotifySettings.KEY_PROXY_TYPE, typeEt.getText().toString().trim());
                    SpotifySettings.putString(SpotifySettings.KEY_PROXY_HOST, hostEt.getText().toString().trim());
                    SpotifySettings.putInt(SpotifySettings.KEY_PROXY_PORT, port);
                    SpotifyProxyRouter.applyFromSettings();
                    Toast.makeText(host, t("Proxy updated", "Đã cập nhật Proxy"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(t("Cancel", "Hủy"), null)
                .show();
    }

    private void showPinLimitPicker() {
        final String[] opts = {"8", "12", "20", "50", "99"};
        new AlertDialog.Builder(host)
                .setTitle(t("Your Library Pin Cap", "Trần ghim Thư viện"))
                .setItems(opts, (d, which) -> {
                    SpotifySettings.putInt(SpotifySettings.KEY_PIN_LIMIT, Integer.parseInt(opts[which]));
                    rebuildUi();
                }).show();
    }

    private void showHiddenLabDialog() {
        final String[] keys = {
                SpotifySettings.KEY_LAB_KARAOKE,
                SpotifySettings.KEY_LAB_TRANSCRIPT_PIP,
                SpotifySettings.KEY_LAB_PLAYBACK_UX,
                SpotifySettings.KEY_LAB_DJ_CAR
        };
        final String[] labels = {
                t("Karaoke Vocal Removal (2 flags)", "Tách lời hát Karaoke (2 cờ)"),
                t("Podcast Transcripts & Video PiP (6 flags)", "Bản chép Podcast & Video PiP (6 cờ)"),
                t("Speed v2, Sleep Fade, Queue Peek & EQ (7 flags)", "Tốc độ v2, Hẹn giờ mượt, Queue & EQ (7 cờ)"),
                t("DJ Persona v2 & Car Lossless Badge (3 flags)", "DJ Persona v2 & Nhãn Lossless ô tô (3 cờ)")
        };
        final boolean[] checked = new boolean[keys.length];
        for (int i = 0; i < keys.length; i++) {
            checked[i] = SpotifySettings.isLabEnabled(keys[i]);
        }
        AlertDialog.Builder b = new AlertDialog.Builder(host);
        b.setTitle(t("Spotify Hidden Features Lab (18 Flags)", "Phòng thí nghiệm Cờ ẩn Spotify (18 cờ)"));
        b.setMultiChoiceItems(labels, checked, (d, which, isChecked) -> {
            checked[which] = isChecked;
            SpotifySettings.setLabEnabled(keys[which], isChecked);
            markRestartPending();
        });
        b.setNeutralButton(t("Enable All & Restart", "Bật hết & Khởi động lại"), (d, w) -> {
            for (String k : keys) {
                SpotifySettings.setLabEnabled(k, true);
            }
            triggerRestartSpotify();
        });
        b.setPositiveButton(t("Save & Restart", "Lưu & Khởi động lại"), (d, w) -> triggerRestartSpotify());
        b.setNegativeButton(t("Later", "Để sau"), (d, w) -> rebuildUi());
        b.show();
    }

    // ---- Layout helpers ----

    private LinearLayout makeCard(int strokeOverride) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = dp(14);
        card.setPadding(p, p, p, p);
        card.setBackground(AuroraGeometry.makeSpatialGlassCard(
                host,
                aurora.cardFill,
                strokeOverride != 0 ? strokeOverride : aurora.cardBorder,
                aurora.cardSpecular,
                AuroraGeometry.GROUP_CARD_RADIUS_DP));
        return card;
    }

    private TextView buildSectionTitle(String text) {
        TextView tv = makeText(text.toUpperCase(Locale.ROOT), 11.5f, ACCENT_EMERALD, true);
        tv.setPaddingRelative(dp(4), dp(4), 0, 0);
        return tv;
    }

    private TextView makeText(String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(host);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            AuroraTextSafety.configureTitle(tv, 3);
        } else {
            AuroraTextSafety.configureSubtitle(tv, 6);
        }
        return tv;
    }

    private LinearLayout.LayoutParams marginBottom(int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(dpVal);
        return lp;
    }

    private LinearLayout.LayoutParams marginTop(int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dpVal);
        return lp;
    }

    private int dp(int v) {
        return Math.round(v * host.getResources().getDisplayMetrics().density);
    }
}
