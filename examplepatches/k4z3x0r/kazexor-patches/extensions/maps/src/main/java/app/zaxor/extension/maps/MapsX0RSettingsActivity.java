/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraCrashFlightRecorder;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraPresetProfiles;
import app.zaxor.aurora.AuroraProfileBackup;
import app.zaxor.aurora.AuroraSafeMode;
import app.zaxor.aurora.AuroraSupportCenterDialog;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;

/**
 * KazeXor Aurora X0R v5.1 Spatial Glass Control Hub for Google Maps.
 *
 * <p>Every toggle, Quick Studio tile, and preset action is strictly gated by
 * {@link ZaxorMapsPrefs} {@code *Patched()} markers (Zero Dead Hub Controls invariant).
 */
public final class MapsX0RSettingsActivity extends Activity {
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private Runnable refreshHeroRef;

    private String t(String vi, String en) {
        return MapsI18n.t(this, vi, en);
    }

    private boolean isViUi() {
        return MapsI18n.isVietnamese(this);
    }

    private AuroraTokens.BrandSpec mapsBrandSpec() {
        boolean vi = isViUi();
        String hostVer = AuroraHubChrome.resolveHostVersion(this);
        String[] changelog = vi
                ? new String[] {
                        "Maps Aurora Apex (23 Suites, giáp Android 15–18 Beta)",
                        "ĐỘC QUYỀN: Chiếu gương kính lái OLED Windshield HUD, G-Force/Góc nghiêng/Sprint 0–100 & Auto-SOS va chạm",
                        "ĐỘC QUYỀN: Tối ưu lộ trình đa điểm TSP 2-Opt Offline, Báo thức đến điểm Geo-Fence & Radar GNSS L5 + Hầm",
                        "Kho Địa điểm cục bộ + Radar Camera OSM/ALPR + OLED Power-Saver + Live GPS HUD + Aurora v5.1 (248 ngôn ngữ)"
                }
                : new String[] {
                        "Maps Aurora Apex (23 suites, Android 15–18 Beta guard)",
                        "EXCLUSIVE: Mirrored OLED Windshield HUD, G-Force Friction Circle, Lean-Angle, 0–100 Sprint & Impact SOS Guard",
                        "EXCLUSIVE: Offline TSP 2-Opt Multi-Stop Route Optimizer, Proximity Arrival Wake Alarm & GNSS L5 Skyplot + Tunnel DR",
                        "Local Places Vault + Offline OSM/ALPR Radar + OLED Power-Saver + Live GPS HUD + Aurora v5.1 (248 locales)"
                };
        return new AuroraTokens.BrandSpec(
                "Maps Aurora",
                vi ? "Aurora v5.1 • Dẫn đường • 100% Non-Root"
                        : "Aurora v5.1 • Navigation • 100% Non-Root",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF14B8A6,
                0xFF38BDF8,
                0xFF0EA5E9,
                "MX",
                changelog);
    }

    private void registerAuroraAdapters(AuroraTokens.BrandSpec brand) {
        AuroraSafeMode.registerAppHandler(
                brand.appName,
                (ctx, safe) -> ZaxorMapsPrefs.setMasterPaused(ctx, safe));
        AuroraProfileBackup.registerAppAdapter(
                brand.appName,
                AuroraProfileBackup.sharedPrefsAdapter(ZaxorMapsPrefs.PREFS_NAME));
        AuroraPresetProfiles.registerAppHandler(brand.appName, (ctx, presetId) -> {
            int changed = 0;
            if (AuroraPresetProfiles.PRESET_STEALTH.equals(presetId)) {
                if (ZaxorMapsPrefs.cleanSharePatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_CLEAN_SHARE, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.privacyShieldPatched()) {
                    ZaxorMapsPrefs.setInt(ctx, ZaxorMapsPrefs.KEY_PRIVACY_SHIELD_MODE, MapsPrivacyShield.MODE_RECENTS_ONLY);
                    changed++;
                }
            } else if (AuroraPresetProfiles.PRESET_OLED_SMOOTH.equals(presetId)) {
                if (ZaxorMapsPrefs.highRefreshPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_HIGH_REFRESH, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.nightDashboardDimmerPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_NIGHT_DASHBOARD_DIMMER, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.highContrastTurnCardsPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_HIGH_CONTRAST_TURN_CARDS, true);
                    changed++;
                }
            } else if (AuroraPresetProfiles.PRESET_WORK_FOCUS.equals(presetId)) {
                if (ZaxorMapsPrefs.noLiveUpdatePatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_NO_LIVE_UPDATE, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.doubleBackExitPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_DOUBLE_BACK_EXIT, true);
                    changed++;
                }
            } else if (AuroraPresetProfiles.PRESET_BATTERY_SAVER.equals(presetId)) {
                if (ZaxorMapsPrefs.highRefreshPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_HIGH_REFRESH, false);
                    changed++;
                }
                if (ZaxorMapsPrefs.disableHapticsPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_DISABLE_HAPTICS, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.thermalShieldPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_THERMAL_SHIELD_ENABLED, true);
                    changed++;
                }
            }
            return changed;
        });
        AuroraCrashFlightRecorder.registerIsolator(brand.appName, (ctx, featureId) -> {
            if (featureId == null || featureId.isEmpty()) return false;
            ZaxorMapsPrefs.setBool(ctx, featureId, false);
            return true;
        });
        AuroraSupportCenterDialog.registerDiagnosticsProvider(
                brand.appName,
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        int[] c = ZaxorMapsPrefs.countActiveAndPatched();
                        return "runtime=" + MapsAndroid18CompatGuard.androidRuntimeSummary()
                                + ", paused=" + ZaxorMapsPrefs.isMasterPaused()
                                + ", active=" + c[0] + "/" + c[1]
                                + ", lang=" + MapsI18n.getLanguageMode(MapsX0RSettingsActivity.this);
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return ZaxorMapsPrefs.buildDiagnosticReport(MapsX0RSettingsActivity.this);
                    }
                });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ZaxorMapsPrefs.refresh(this);
        String activeLang;
        if (AuroraConfig.hasLanguageModeStored(this)) {
            activeLang = AuroraConfig.getLanguageMode(this);
            MapsI18n.setLanguageMode(this, activeLang);
        } else {
            activeLang = MapsI18n.getLanguageMode(this);
            if (!MapsI18n.LANG_AUTO.equals(activeLang)) {
                AuroraConfig.setLanguageMode(this, activeLang);
            }
        }
        AuroraI18n.syncActiveLanguageMode(activeLang);

        boolean systemNight = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        auroraConfig = AuroraConfig.load(this);
        AuroraTokens.BrandSpec brand = mapsBrandSpec();
        registerAuroraAdapters(brand);
        aurora = AuroraTokens.resolve(this, systemNight, auroraConfig, brand);

        if (getActionBar() != null) getActionBar().hide();
        try {
            AuroraMotion.applyWindowChrome(getWindow(), aurora, auroraConfig);
        } catch (Throwable ignored) {}
        MapsAndroid18CompatGuard.applySafeEdgeToEdgeCutout(getWindow());
        getWindow().getDecorView().setBackgroundColor(aurora.bgMid);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(aurora.bgMid);
        AuroraI18n.applyLayoutDirection(root, activeLang);
        AuroraMotion.applySafeSystemBarInsets(root, 0, 0, 0, 720);

        // Top Bar
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(10), dp(14), dp(10));
        header.setBackgroundColor(AuroraTokens.withAlpha(aurora.dockBg, aurora.dark ? 220 : 238));

        TextView title = new TextView(this);
        title.setText(t("Trung tâm điều khiển Maps Aurora", "Maps Aurora Control Hub"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        View themeBtn = AuroraComponents.makeIconButton(this, aurora, AuroraGraphics.Icon.PALETTE,
                aurora.accentInk, t("Giao diện Aurora", "Theme Studio"),
                v -> AuroraThemeStudioDialog.show(this, brand, isViUi(), this::recreate));
        header.addView(themeBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));

        View closeBtn = AuroraComponents.makeIconButton(this, aurora, AuroraGraphics.Icon.CLOSE,
                aurora.textSecondary, t("Đóng", "Close"), v -> finish());
        header.addView(closeBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(12), dp(10), dp(12), dp(28));

        final android.widget.FrameLayout heroHost = new android.widget.FrameLayout(this);
        refreshHeroRef = () -> {
            heroHost.removeAllViews();
            int[] counts = ZaxorMapsPrefs.countActiveAndPatched();
            heroHost.addView(AuroraHubChrome.buildHeroDashboard(
                    this, brand, auroraConfig, aurora,
                    counts[0], counts[1], isViUi(), this::recreate, this::finish));
        };
        refreshHeroRef.run();
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.bottomMargin = dp(10);
        body.addView(heroHost, hlp);

        final LinearLayout listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        View searchBar = AuroraComponents.makeSearchBar(
                this, aurora,
                t("Tìm tính năng (hud, pin, dốc, khóa, gpx…)", "Search features (hud, fuel, slope, lock, gpx…)"),
                "",
                new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String q = MapsI18n.normalizeSearch(s == null ? "" : s.toString());
                        for (int i = 0; i < listContainer.getChildCount(); i++) {
                            View c = listContainer.getChildAt(i);
                            if (q.isEmpty()) {
                                c.setVisibility(View.VISIBLE);
                            } else {
                                String hay = MapsI18n.normalizeSearch(collectTexts(c));
                                c.setVisibility(hay.contains(q) ? View.VISIBLE : View.GONE);
                            }
                        }
                    }
                    @Override public void afterTextChanged(Editable s) {}
                });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.bottomMargin = dp(10);
        body.addView(searchBar, slp);

        populateControls(listContainer, brand, activeLang);
        body.addView(listContainer);

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
    }

    private void populateControls(LinearLayout box, AuroraTokens.BrandSpec brand, String curLang) {
        // 1. Core & Aurora Hub
        addSectionTitle(box, t("Lõi hệ thống & Aurora v5.1", "Core & Aurora v5.1"));
        addBoolToggle(box, t("Tạm dừng toàn bộ (Master Pause)", "Master Pause"),
                t("Tạm ngắt toàn bộ tùy chỉnh runtime để so sánh với Maps gốc", "Temporarily pause all runtime overrides"),
                ZaxorMapsPrefs.isMasterPaused(),
                on -> ZaxorMapsPrefs.setMasterPaused(this, on));
        if (ZaxorMapsPrefs.floatingPillPatched()) {
            addBoolToggle(box, t("Nút nổi mở nhanh Maps Aurora (Floating Pill)", "Floating Maps Aurora Pill"),
                    t("Hiển thị nút kéo thả góc trên phải (nếu tắt: nhấn giữ icon Maps ngoài màn hình chính để mở lại)", "Draggable corner pill (if off: long-press Maps launcher icon to reopen)"),
                    ZaxorMapsPrefs.FLOATING_PILL,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_FLOATING_PILL, on);
                        if (!on) {
                            app.zaxor.aurora.AuroraHubRecovery.notifyPillHiddenRecoveryHint(this, isViUi());
                        }
                    });
        }

        // 2. Live GPS HUD, Elevation/Slope & Fuel Range Studios
        addSectionTitle(box, t("Buồng lái GPS, Độ dốc & Hành trình", "Live GPS Cockpit, Slope & Road-Trip Studios"));
        if (ZaxorMapsPrefs.liveHudPatched()) {
            addBoolToggle(box, t("HUD tốc độ, la bàn & độ dốc trực tiếp", "Live GPS Speed, Compass & Slope HUD"),
                    t("Hiển thị tốc độ GPS, hướng đi, độ cao & % độ dốc trực tiếp trên bản đồ", "Real-time speed, bearing, elevation & grade % overlay"),
                    ZaxorMapsPrefs.LIVE_HUD,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_LIVE_HUD, on));
            addBoolToggle(box, t("Đơn vị đo tốc độ hệ Anh (mph / ft)", "Use Imperial HUD Units (mph / ft)"),
                    t("Chuyển hiển thị HUD, tốc độ, khoảng cách & cài đặt giữa km/h-km-m và mph-mi-ft", "Switch all speed, distance, altitude & settings readouts between Metric (km/h, km, m) and Imperial (mph, mi, ft)"),
                    ZaxorMapsPrefs.HUD_IMPERIAL,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HUD_IMPERIAL, on);
                        recreate();
                    });
            addActionRow(box, t("Độ cao, Độ dốc đèo núi & Leo dốc GPS", "GPS Altitude, Road Grade % & Mountain Slope"),
                    MapsElevationAndSlopeHud.hasData()
                            ? MapsElevationAndSlopeHud.hudSegment(ZaxorMapsPrefs.HUD_IMPERIAL)
                            : t("Đo độ cao EMA, % độ dốc đường & cảnh báo dốc gắt >= 8%", "EMA altitude, road grade % & steep mountain pass alert"),
                    () -> MapsElevationAndSlopeHud.showDialog(this));
        }
        if (ZaxorMapsPrefs.tripComputerPatched()) {
            addActionRow(box, t("Dự báo tầm chạy Xăng / EV & Trạm dừng", "Fuel / EV Range Reserve & Pit-Stop Guardian"),
                    t("Tính tầm chạy còn lại (-15% dự phòng an toàn) & cảnh báo trạm xăng/sạc", "Remaining range with 15% buffer & GREEN/AMBER/RED pit-stop alert"),
                    () -> MapsFuelRangeGuardian.showDialog(this));
            addActionRow(box, t("Chia chi phí BOT & Checklist trước khi lái", "Trip Split-Fare & Pre-Drive Checklist"),
                    t("Tính xăng/EV + cầu đường BOT + chia 1–20 người & checklist an toàn ("
                                    + MapsTripSplitAndChecklist.countChecked(this) + "/"
                                    + MapsTripSplitAndChecklist.CHECKLIST_ITEM_COUNT + ")",
                            "Fuel/EV + toll split calculator & pre-drive checklist ("
                                    + MapsTripSplitAndChecklist.countChecked(this) + "/"
                                    + MapsTripSplitAndChecklist.CHECKLIST_ITEM_COUNT + ")"),
                    () -> MapsTripSplitAndChecklist.showDialog(this));
        }
        if (ZaxorMapsPrefs.parkingSpotPatched()) {
            addActionRow(box, t("Lưu vị trí đỗ xe & Đếm ngược đồng hồ đỗ", "Offline Parked-Car Saver & Meter Countdown"),
                    MapsParkingSpot.summary(this),
                    this::showParkingSpotDialog);
        }
        if (ZaxorMapsPrefs.compassRadarPatched()) {
            addActionRow(box, t("La bàn số & Radar tìm xe đỗ", "Digital Compass & Parked-Car Radar"),
                    t("Chỉ hướng đường chim bay & khoảng cách về vị trí đã lưu xe", "Straight-line bearing & distance back to your parked vehicle"),
                    () -> {
                        Location loc = MapsLiveHud.resolveBestKnownLocation(this);
                        if (loc != null) {
                            MapsCompassRadar.showDialog(this, loc.getLatitude(), loc.getLongitude(), true);
                        } else {
                            MapsCompassRadar.showDialog(this, 0.0, 0.0, false);
                        }
                    });
        }
        if (ZaxorMapsPrefs.emergencySosPatched()) {
            addActionRow(box, t("Thẻ cấp cứu SOS tọa độ GPS", "Emergency SOS Location Card"),
                    t("Sao chép / chia sẻ nhanh tọa độ GPS & link Maps khi khẩn cấp", "1-tap copy/share GPS coordinates & Maps link in emergencies"),
                    () -> MapsSosCard.show(this, MapsLiveHud.resolveBestKnownLocation(this)));
        }
        if (ZaxorMapsPrefs.speedLimitAlertPatched()) {
            final boolean imp = ZaxorMapsPrefs.HUD_IMPERIAL;
            final int dispLimit = imp ? Math.round(ZaxorMapsPrefs.SPEED_ALERT_KMH * 0.621371f) : ZaxorMapsPrefs.SPEED_ALERT_KMH;
            final String spdUnit = imp ? "mph" : "km/h";
            addActionRow(box, t("Cảnh báo giới hạn tốc độ cá nhân", "Personal Speed Limit Alert"),
                    ZaxorMapsPrefs.SPEED_ALERT_KMH > 0
                            ? t("Ngưỡng: " + dispLimit + " " + spdUnit, "Limit: " + dispLimit + " " + spdUnit)
                            : (imp ? t("Đang tắt — chạm để đặt ngưỡng 25–75 mph", "Off — tap to set 25–75 mph ceiling")
                                   : t("Đang tắt — chạm để đặt ngưỡng 40–120 km/h", "Off — tap to set 40–120 km/h ceiling")),
                    this::showSpeedLimitDialog);
        }
        if (ZaxorMapsPrefs.drivingGuardPatched()) {
            addActionRow(box, t("Nhắc nghỉ giải lao khi lái xe đường dài", "Driving Fatigue Break Guard"),
                    ZaxorMapsPrefs.DRIVING_BREAK_MIN > 0
                            ? t("Nhắc sau mỗi " + ZaxorMapsPrefs.DRIVING_BREAK_MIN + " phút lái liên tục", "Remind every " + ZaxorMapsPrefs.DRIVING_BREAK_MIN + " min driving")
                            : t("Đang tắt — chạm để đặt chu kỳ nghỉ 60–180 phút", "Off — tap to set 60–180 min break reminder"),
                    this::showDrivingBreakDialog);
        }
        if (ZaxorMapsPrefs.gpxRecorderPatched()) {
            addActionRow(box, t("Ghi hành trình GPX 1.1 Offline", "Offline GPX 1.1 Trip Recorder"),
                    MapsGpxRecorder.isRecording()
                            ? t("Đang ghi: " + MapsGpxRecorder.summaryLine(ZaxorMapsPrefs.HUD_IMPERIAL), "Recording: " + MapsGpxRecorder.summaryLine(ZaxorMapsPrefs.HUD_IMPERIAL))
                            : t("Chạm để bắt đầu/dừng ghi hoặc xuất tệp .gpx (" + MapsGpxRecorder.pointCount() + " điểm)", "Tap to start/stop recording or export .gpx (" + MapsGpxRecorder.pointCount() + " pts)"),
                    this::showGpxRecorderDialog);
        }
        if (ZaxorMapsPrefs.gpxWaypointImporterPatched()) {
            addActionRow(box, t("Nhập lộ trình / tọa độ GPX Offline", "Offline GPX Waypoint Importer"),
                    t("Đọc tệp .gpx không cần mạng để xem và dẫn đường tới từng điểm", "Import offline .gpx waypoints and jump straight into navigation"),
                    () -> MapsGpxImporter.showImportDialog(this));
        }
        if (ZaxorMapsPrefs.quickNotesPatched()) {
            addActionRow(box, t("Kho ghi chú điểm dừng Offline", "Offline Quick Waypoint Notes Vault"),
                    t("Ghi chú bãi đỗ, quán ngon, cảnh báo cá nhân 100% trên máy", "100% on-device waypoint notes (" + MapsQuickNotes.count(this) + ")"),
                    () -> {
                        Location loc = MapsLiveHud.resolveBestKnownLocation(this);
                        double[] coords = loc != null ? new double[] { loc.getLatitude(), loc.getLongitude() } : null;
                        MapsQuickNotes.showVaultDialog(this, coords, null);
                    });
        }
        if (ZaxorMapsPrefs.vietMapAlertsPatched()) {
            addActionRow(box, t("Cầu nối cảnh báo VIETMAP LIVE / WYN", "VIETMAP LIVE / WYN Companion Widget Bridge"),
                    MapsVietmapWidget.isWidgetBound(this)
                            ? t("Đã kết nối widget VIETMAP LIVE (Non-Root) — chạm để quản lý", "VIETMAP LIVE widget connected (Non-Root) — tap to manage")
                            : t("Nhấn để gắn widget cảnh báo tốc độ không cần Root", "Tap to bind non-root VIETMAP LIVE alert widget"),
                    () -> {
                        if (MapsVietmapWidget.isWidgetBound(this)) {
                            AlertDialog dlg = new AlertDialog.Builder(this)
                                    .setTitle(t("Cầu nối Widget VIETMAP LIVE", "VIETMAP LIVE Widget Bridge"))
                                    .setMessage(t("Widget cảnh báo tốc độ đang kết nối. Bạn muốn ngắt kết nối?",
                                            "VIETMAP LIVE alert widget is connected. Unbind it?"))
                                    .setPositiveButton(t("Ngắt kết nối", "Unbind"), (d, w) -> {
                                        MapsVietmapWidget.unbindWidget(this);
                                        recreate();
                                    })
                                    .setNegativeButton(t("Đóng", "Close"), null)
                                    .create();
                            MapsWindowSecurity.secureDialog(this, dlg);
                            dlg.show();
                        } else if (!MapsVietmapWidget.requestWidgetBind(this)) {
                            Toast.makeText(this,
                                    t("Chưa tìm thấy app VIETMAP LIVE trên máy (hoặc chưa bật widget)",
                                            "VIETMAP LIVE app / alert widget not installed on this device"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        }
        if (ZaxorMapsPrefs.localPlacesVaultPatched()) {
            addActionRow(box, t("Địa điểm đã lưu Offline, Nhà/Cơ quan & Tìm không dấu", "Offline Saved Places, Home/Work & Diacritic Search"),
                    t("Kho địa điểm cục bộ (" + MapsLocalPlacesVault.countPlaces(this) + "), mở nhanh 1 chạm & KML/GPX",
                            "On-device places (" + MapsLocalPlacesVault.countPlaces(this) + "), 1-tap Home/Work & KML/GPX"),
                    () -> MapsLocalPlacesVault.showVaultDialog(this, MapsLiveHud.resolveBestKnownLocation(this)));
            addBoolToggle(box, t("Nhật ký di chuyển cục bộ (Local Timeline)", "On-Device Visit Timeline"),
                    t("Ghi lại lịch sử di chuyển 100% trên máy (tắt mặc định, xuất GPX)", "Record visit breadcrumbs locally (off by default, GPX export)"),
                    ZaxorMapsPrefs.LOCAL_TIMELINE_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_LOCAL_TIMELINE_ENABLED, on));
        }
        if (ZaxorMapsPrefs.speedCameraRadarPatched()) {
            addBoolToggle(box, t("Radar Camera tốc độ & ALPR Offline (góc nón ±45°)", "Offline OSM Speed Camera & ALPR Radar (±45° Cone)"),
                    t("Cảnh báo camera bắn tốc độ/đèn đỏ từ kho OSM đã nạp (" + MapsSpeedCameraRadar.cameraCount(this) + ")",
                            "Alert for loaded offline OSM/ALPR cameras (" + MapsSpeedCameraRadar.cameraCount(this) + ")"),
                    ZaxorMapsPrefs.SPEED_CAM_RADAR_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SPEED_CAM_RADAR_ENABLED, on));
            addBoolToggle(box, t("Chuông cảnh báo vượt tốc độ kiểu Waze", "Waze-Style Speeding Alert Chime"),
                    t("Phát chuông khi vượt giới hạn tốc độ từ VietMap / Camera / Cá nhân", "Play audible chime when exceeding posted speed limit"),
                    ZaxorMapsPrefs.SPEEDING_CHIME_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SPEEDING_CHIME_ENABLED, on));
            addBoolToggle(box, t("Cầu nối cảnh báo giao thông bên ngoài (Broadcast)", "External Road-Alert Companion Receiver"),
                    t("Nhận cảnh báo từ ứng dụng vệ tinh qua broadcast app.zaxor.maps.ROAD_ALERT", "Accept validated companion alerts via app.zaxor.maps.ROAD_ALERT"),
                    ZaxorMapsPrefs.EXTERNAL_ALERT_BRIDGE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_EXTERNAL_ALERT_BRIDGE, on));
            final String camRadiusLabel = ZaxorMapsPrefs.HUD_IMPERIAL
                    ? (Math.round(ZaxorMapsPrefs.SPEED_CAM_RADIUS_M * 3.28084f) + " ft")
                    : (ZaxorMapsPrefs.SPEED_CAM_RADIUS_M + "m");
            addActionRow(box, t("Nạp / Quản lý kho Camera OSM (JSON/CSV/GPX)", "Import / Manage Offline Camera Database"),
                    t("Hiện có " + MapsSpeedCameraRadar.cameraCount(this) + " điểm • Bán kính " + camRadiusLabel,
                            MapsSpeedCameraRadar.cameraCount(this) + " nodes loaded • Radius " + camRadiusLabel),
                    () -> MapsSpeedCameraRadar.showRadarDialog(this));
        }
        if (ZaxorMapsPrefs.oledPowerSaverPatched()) {
            addActionRow(box, t("Màn hình lái xe siêu tiết kiệm pin OLED (#000000)", "OLED Minimal Driving Power-Saver Cockpit"),
                    t("Mở giao diện đen tuyền chỉ hiện tốc độ, la bàn & cảnh báo camera", "Launch pure-black speedometer & alert screen for highway battery savings"),
                    () -> MapsOledPowerSaverActivity.launch(this));
        }
        if (ZaxorMapsPrefs.floatingMediaStripPatched()) {
            addBoolToggle(box, t("Thanh nhạc đang phát trên HUD (Spotify/YTM/Zing/Poweramp)", "Compact Now-Playing Media Strip on HUD"),
                    t("Hiển thị tên bài đang phát từ mọi app nhạc không cần quyền đặc biệt", "Show live playing track from music apps on Live HUD"),
                    ZaxorMapsPrefs.FLOATING_MEDIA_STRIP,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_FLOATING_MEDIA_STRIP, on));
        }
        if (ZaxorMapsPrefs.regionProxyPatched()) {
            addActionRow(box, t("Vùng bản đồ (ISO-2) & Proxy HTTP/SOCKS5 riêng cho app", "Map Region (ISO-2) & Per-App HTTP/SOCKS5 Proxy"),
                    t("Vùng: " + (ZaxorMapsPrefs.MAP_REGION_CODE.isEmpty() ? "Tự động" : ZaxorMapsPrefs.MAP_REGION_CODE)
                                    + " • Proxy: " + ZaxorMapsPrefs.JAVA_PROXY_TYPE,
                            "Region: " + (ZaxorMapsPrefs.MAP_REGION_CODE.isEmpty() ? "Auto" : ZaxorMapsPrefs.MAP_REGION_CODE)
                                    + " • Proxy: " + ZaxorMapsPrefs.JAVA_PROXY_TYPE),
                    () -> MapsRegionAndProxy.showConfigDialog(this));
        }

        // 2b. Exclusive KazeXor Apex Original Labs (Windshield HUD, G-Force/Lean, TSP Optimizer, Arrival Alarm, GNSS Skyplot)
        if (ZaxorMapsPrefs.windshieldHudPatched() || ZaxorMapsPrefs.gForceTelemetryPatched()
                || ZaxorMapsPrefs.routeOptimizerAlarmPatched() || ZaxorMapsPrefs.gnssSkyplotPatched()) {
            addSectionTitle(box, t("Phòng Lab Độc Quyền KazeXor Apex (0% Copy)", "Exclusive KazeXor Apex Original Labs"));
        }
        if (ZaxorMapsPrefs.windshieldHudPatched()) {
            addActionRow(box, t("Chiếu Gương Kính Lái OLED (Windshield HUD)", "Mirrored OLED Windshield HUD Projector"),
                    MapsWindshieldHudProjector.statusSummary(isViUi()),
                    () -> MapsWindshieldHudProjector.toggle(this));
            addBoolToggle(box, t("Mặc định lật gương ngang (Đặt trên Taplo kính lái)", "Default Horizontal Mirror Flip (Windshield Mode)"),
                    t("Lật ngược hiển thị để phản chiếu chuẩn trên kính lái ô tô ban đêm (nhấn giữ nút Aurora mở nhanh)", "Mirrors readout horizontally for crisp car windshield reflection (long-press Aurora pill for Quick Sheet)"),
                    ZaxorMapsPrefs.WINDSHIELD_MIRROR_DEFAULT,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_WINDSHIELD_MIRROR_DEFAULT, on));
        }
        if (ZaxorMapsPrefs.gForceTelemetryPatched()) {
            final boolean impSprint = ZaxorMapsPrefs.HUD_IMPERIAL;
            addActionRow(box,
                    impSprint ? t("G-Force Friction Circle, Góc Nghiêng & Sprint 0–62 mph", "G-Force Friction Circle, Lean-Angle & 0–62 mph Sprint")
                              : t("G-Force Friction Circle, Góc Nghiêng & Sprint 0–100", "G-Force Friction Circle, Lean-Angle & 0–100 Sprint"),
                    impSprint ? t("Đo lực G, góc nghiêng xe máy/ô tô, điểm lái êm Eco & bấm giờ 0–37/0–62 mph", "Real-time G-force graph, motorbike/car lean meter, eco-smoothness & 0–37/0–62 mph GPS sprint")
                              : t("Đo lực G, góc nghiêng xe máy/ô tô, điểm lái êm Eco & bấm giờ 0–60/0–100 km/h", "Real-time G-force graph, motorbike/car lean meter, eco-smoothness & GPS sprint stopwatch"),
                    () -> MapsCornerAndGForceTelemetryEngine.showDialog(this));
            addBoolToggle(box, t("Hiện huy hiệu Lực G / Góc nghiêng / Eco trên HUD", "Show Live G-Force / Lean / Eco Telemetry on HUD"),
                    t("Dùng cảm biến gia tốc/trọng lực chuẩn không cần thêm quyền", "Uses standard accelerometer/gravity sensors with zero extra permissions"),
                    ZaxorMapsPrefs.GFORCE_TELEMETRY_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_GFORCE_TELEMETRY_ENABLED, on));
            addBoolToggle(box, t("Cảnh báo Va chạm Mạnh & Tự mở SOS (Impact Guard)", "Severe Impact Auto-SOS Countdown Guard (>= 2.8g)"),
                    t("Tự đếm ngược 15 giây mở Thẻ Cấp cứu SOS nếu cảm biến phát hiện va chạm >= 2.8g khi đang chạy", "Triggers cancelable 15s Emergency SOS countdown on >= 2.8g impact spikes"),
                    ZaxorMapsPrefs.IMPACT_SOS_GUARD,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_IMPACT_SOS_GUARD, on));
        }
        if (ZaxorMapsPrefs.routeOptimizerAlarmPatched()) {
            addActionRow(box, t("Tối ưu Lộ trình Đa điểm Offline (TSP 2-Opt)", "Offline Multi-Stop Route Optimizer (TSP 2-Opt)"),
                    t("Sắp xếp tới 25 điểm giao hàng / du lịch ngắn nhất trong < 2ms, mở thẳng Google Maps & xuất GPX", "Reorders up to 25 stops offline in < 2ms, launches multi-stop Maps & exports GPX"),
                    () -> MapsRouteStopOptimizerAndCorridorEngine.showDialog(this));
            addActionRow(box, t("Báo Thức Địa Điểm Ngoại Tuyến (Geo-Fence Wake Alarm)", "Offline Proximity Geo-Fence & Arrival Wake Alarm"),
                    t("Đang bật " + MapsGeoFenceAndDestinationWakeAlarmEngine.activeAlarmCount(this) + " vùng báo thức — ngủ xe khách/tàu hỏa không sợ lỡ trạm",
                            MapsGeoFenceAndDestinationWakeAlarmEngine.activeAlarmCount(this) + " active zones — PCM siren + vibration + TTS wake alarm before arrival"),
                    () -> MapsGeoFenceAndDestinationWakeAlarmEngine.showDialog(this));
        }
        if (ZaxorMapsPrefs.gnssSkyplotPatched()) {
            addActionRow(box, t("Radar Vệ tinh GNSS, L5 & Kiểm định Chống Giả mạo", "GNSS Satellite Skyplot Radar & Anti-Spoof Monitor"),
                    t("Biểu đồ cực GPS/GLONASS/Galileo/BeiDou, phát hiện L5 & cảnh báo nhiễu/giả mạo GPS", "Polar skyplot for all constellations, Dual-Freq L5 detection & spoofing/jamming heuristics"),
                    () -> MapsGnssSatelliteAndTunnelDeadReckoningEngine.showDialog(this));
            addBoolToggle(box, t("Hiển thị số vệ tinh GNSS / L5 trên HUD", "Show Live GNSS Satellite / L5 Badge on HUD"),
                    t("Theo dõi trực tiếp số vệ tinh khóa sóng và cảnh báo nhiễu GPS", "Displays locked/visible satellite count and integrity anomalies"),
                    ZaxorMapsPrefs.GNSS_MONITOR_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_GNSS_MONITOR_ENABLED, on));
            addBoolToggle(box, t("Tự ước lượng khoảng cách trong Hầm (Tunnel Dead-Reckoning)", "Tunnel Dead-Reckoning Distance Estimator"),
                    t("Tự ngoại suy quãng đường (DR +m) khi mất sóng GPS giữa đường hầm Hải Vân / Thủ Thiêm", "Smoothly projects distance & position along heading when GPS drops in tunnels"),
                    ZaxorMapsPrefs.TUNNEL_DEAD_RECKONING,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_TUNNEL_DEAD_RECKONING, on));
        }

        // 3. Display, Thermal, Navigation & Privacy Toggles (Strictly *Patched() Gated)
        addSectionTitle(box, t("Hiển thị, Pin, Điều hướng & Bảo mật", "Display, Thermal, Navigation & Privacy"));
        if (ZaxorMapsPrefs.highRefreshPatched()) {
            addBoolToggle(box, t("Mở khóa tần số quét tối đa 120Hz / 144Hz", "Unlock Max 120Hz / 144Hz Refresh Rate"),
                    t("Ép cửa sổ Maps chạy mượt ở tần số quét cao nhất màn hình hỗ trợ", "Request highest supported display mode for buttery map panning"),
                    ZaxorMapsPrefs.HIGH_REFRESH,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIGH_REFRESH, on));
        }
        if (ZaxorMapsPrefs.keepAwakePatched()) {
            addBoolToggle(box, t("Giữ màn hình luôn sáng khi mở bản đồ", "Keep Screen Awake"),
                    t("Chống tắt màn hình khi gắn xe máy / ô tô xem bản đồ", "Prevent screen timeout while viewing Maps on mount"),
                    ZaxorMapsPrefs.KEEP_AWAKE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_KEEP_AWAKE, on));
        }
        if (ZaxorMapsPrefs.nightDashboardDimmerPatched()) {
            addBoolToggle(box, t("Lớp phủ OLED dịu mắt lái xe ban đêm", "Night Driving OLED HUD Comfort Veil"),
                    t("Giảm chói khoang lái ban đêm, xuyên chạm 100% không cản thao tác", "Touch-passthrough glare dimmer for night cockpit driving"),
                    ZaxorMapsPrefs.NIGHT_DASHBOARD_DIMMER,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_NIGHT_DASHBOARD_DIMMER, on));
        }
        if (ZaxorMapsPrefs.screenComfortPatched() || ZaxorMapsPrefs.autoNightDimmerPatched() || ZaxorMapsPrefs.cockpitNightVisionPatched()) {
            addActionRow(box, t("Độ sáng ngoài trời, Phủ đêm tự động & Tông buồng lái", "Outdoor Brightness, Auto Night Dimmer & Cockpit Tint"),
                    t("Sáng: " + (ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT > 0 ? ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT + "%" : "Tự động")
                                    + " • Phủ đêm: " + ZaxorMapsPrefs.NIGHT_DIMMER_PCT + "% • Tự động: "
                                    + (ZaxorMapsPrefs.AUTO_NIGHT_DIMMER ? "Bật" : "Tắt"),
                            "Boost: " + (ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT > 0 ? ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT + "%" : "Auto")
                                    + " • Dim: " + ZaxorMapsPrefs.NIGHT_DIMMER_PCT + "% • Auto: "
                                    + (ZaxorMapsPrefs.AUTO_NIGHT_DIMMER ? "On" : "Off")),
                    this::showScreenComfortDialog);
        }
        if (ZaxorMapsPrefs.highContrastTurnCardsPatched()) {
            addBoolToggle(box, t("Thẻ chỉ đường tương phản cao (WCAG AAA)", "High-Contrast Turn Cards (WCAG AAA)"),
                    t("Tăng tương phản chữ chỉ đường dưới nắng gắt", "Boost turn card legibility under direct sunlight"),
                    ZaxorMapsPrefs.HIGH_CONTRAST_TURN_CARDS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIGH_CONTRAST_TURN_CARDS, on));
        }
        if (ZaxorMapsPrefs.displayControlPatched()) {
            addActionRow(box, t("Khóa hướng xoay màn hình (Orientation Lock)", "Screen Orientation Lock"),
                    orientationLabel(ZaxorMapsPrefs.ORIENTATION_MODE),
                    this::showOrientationDialog);
            addBoolToggle(box, t("Toàn màn hình ẩn thanh hệ thống (Immersive)", "Immersive Fullscreen Mode"),
                    t("Ẩn thanh trạng thái & điều hướng khi xem bản đồ", "Hide status and navigation bars while viewing Maps"),
                    ZaxorMapsPrefs.IMMERSIVE_MODE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_IMMERSIVE_MODE, on));
        }
        if (ZaxorMapsPrefs.fontScalePatched() || ZaxorMapsPrefs.customDensityPatched()) {
            addActionRow(box, t("Cỡ chữ UI & Mật độ DPI bản đồ riêng", "Custom Map UI Font Scale & DPI Density"),
                    t("Chữ: " + (ZaxorMapsPrefs.FONT_SCALE_PCT > 0 ? ZaxorMapsPrefs.FONT_SCALE_PCT + "%" : "Mặc định")
                                    + " • DPI: " + (ZaxorMapsPrefs.DENSITY_SCALE_PCT > 0 ? ZaxorMapsPrefs.DENSITY_SCALE_PCT + "%" : "Mặc định"),
                            "Font: " + (ZaxorMapsPrefs.FONT_SCALE_PCT > 0 ? ZaxorMapsPrefs.FONT_SCALE_PCT + "%" : "Auto")
                                    + " • DPI: " + (ZaxorMapsPrefs.DENSITY_SCALE_PCT > 0 ? ZaxorMapsPrefs.DENSITY_SCALE_PCT + "%" : "Auto")),
                    this::showFontAndDpiDialog);
        }
        if (ZaxorMapsPrefs.thermalShieldPatched()) {
            addBoolToggle(box, t("Khiên chống quá nhiệt pin khi dẫn đường", "Battery Thermal & Overheat Shield"),
                    t("Tự cảnh báo & hạ sáng nhẹ khi pin vượt ngưỡng " + ZaxorMapsPrefs.THERMAL_THRESHOLD_C + "°C", "Warn and gently dim when battery exceeds " + ZaxorMapsPrefs.THERMAL_THRESHOLD_C + "°C"),
                    ZaxorMapsPrefs.THERMAL_SHIELD_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_THERMAL_SHIELD_ENABLED, on));
        }
        if (ZaxorMapsPrefs.navThermalGovernorPatched()) {
            addBoolToggle(box, t("Bộ điều tốc nhiệt độ khi dẫn đường (Nav Governor)", "Navigation Thermal Frame Governor"),
                    t("Tự điều tiết tải nền tránh nóng máy khi chạy đường dài", "Throttle background overhead during hot long-distance trips"),
                    ZaxorMapsPrefs.NAV_THERMAL_GOVERNOR,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_NAV_THERMAL_GOVERNOR, on));
        }
        if (ZaxorMapsPrefs.batterySaverGpsNoticePatched()) {
            addBoolToggle(box, t("Nhắc khi Tiết kiệm pin bóp GPS", "Battery-Saver GPS Throttling Pill"),
                    t("Hiển thị nhắc gọn khi chế độ Tiết kiệm pin hệ thống làm chậm GPS", "Show compact pill when OS Battery Saver throttles GPS"),
                    ZaxorMapsPrefs.BATTERY_SAVER_GPS_NOTICE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_BATTERY_SAVER_GPS_NOTICE, on));
        }
        if (ZaxorMapsPrefs.disableHapticsPatched()) {
            addBoolToggle(box, t("Tắt rung phản hồi (Haptics)", "Disable UI Haptics"),
                    t("Tắt rung khi chạm bản đồ và các nút điều hướng", "Mute map touch & navigation haptic feedback"),
                    ZaxorMapsPrefs.DISABLE_HAPTICS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_DISABLE_HAPTICS, on));
        }
        if (ZaxorMapsPrefs.pipPatched()) {
            addBoolToggle(box, t("Cho phép Hình trong Hình (PiP)", "Allow Picture-in-Picture (PiP)"),
                    t("Tắt để không tự thu nhỏ cửa sổ Maps khi ấn Home", "Disable to stop Maps from entering PiP on Home press"),
                    ZaxorMapsPrefs.PIP_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_PIP_ENABLED, on));
        }
        if (ZaxorMapsPrefs.noLiveUpdatePatched()) {
            addBoolToggle(box, t("Tắt thông báo Live Update nổi (Android 15/16)", "Suppress Promoted Live-Update Notifications"),
                    t("Chuyển thông báo dẫn đường nổi về dạng thông báo chuẩn gọn gàng", "Demote promoted Live Update chips back to standard ongoing notifications"),
                    ZaxorMapsPrefs.NO_LIVE_UPDATE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_NO_LIVE_UPDATE, on));
        }
        if (ZaxorMapsPrefs.doubleBackExitPatched()) {
            addBoolToggle(box, t("Bấm Back 2 lần để thoát", "Double-Back to Exit"),
                    t("Tránh bấm nhầm thoát Maps khi đang dẫn đường", "Require pressing Back twice to exit Maps"),
                    ZaxorMapsPrefs.DOUBLE_BACK_EXIT,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_DOUBLE_BACK_EXIT, on));
        }
        if (ZaxorMapsPrefs.cleanSharePatched()) {
            addBoolToggle(box, t("Lọc sạch tham số theo dõi khi chia sẻ link", "Clean Shared Maps Links"),
                    t("Tự xóa g_st, g_ep, utm_*, fbclid khỏi link vị trí trước khi gửi", "Strip tracking parameters from shared Maps links"),
                    ZaxorMapsPrefs.CLEAN_SHARE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_CLEAN_SHARE, on));
        }
        if (ZaxorMapsPrefs.externalLinksPatched()) {
            addBoolToggle(box, t("Chuyển đổi link Apple Maps / OSM / Waze / Bing / Plus Codes", "Open Apple Maps / OSM / Waze / Bing / Plus Codes"),
                    t("Tự chuyển đổi link bản đồ ngoài thành tọa độ geo: ngoại tuyến khi mở bằng Maps Aurora", "Offline URI converter rewriting external map links into geo: intents"),
                    ZaxorMapsPrefs.EXTERNAL_LINKS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_EXTERNAL_LINKS, on));
        }
        if (ZaxorMapsPrefs.disableSurveysPatched()) {
            addBoolToggle(box, t("Ẩn khảo sát trải nghiệm & góp ý lắc máy", "Disable Surveys & Shake-to-Feedback"),
                    t("Chặn biểu ngữ khảo sát đánh giá chuyến đi và cảm biến lắc gửi phản hồi", "Suppress trip survey banners and shake-to-send-feedback prompts"),
                    ZaxorMapsPrefs.DISABLE_SURVEYS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_DISABLE_SURVEYS, on));
        }
        if (ZaxorMapsPrefs.navAudioRoutingPatched()) {
            addActionRow(box, t("Kênh âm thanh dẫn đường (Car Head-Unit / BYD / Alarm)", "Navigation Audio Channel Router"),
                    audioChannelLabel(ZaxorMapsPrefs.NAV_AUDIO_CHANNEL),
                    this::showAudioChannelDialog);
        }
        if (ZaxorMapsPrefs.ttsEnhancePatched()) {
            addBoolToggle(box, t("Ưu tiên bộ đọc giọng nói hệ thống (System TTS)", "Prefer System TTS Engine (Sherpa-ONNX / Samsung)"),
                    t("Dùng TTS mặc định của máy thay vì Google TTS khi khởi động ấm", "Warm up Android default TTS engine instead of Google TTS"),
                    ZaxorMapsPrefs.TTS_SYSTEM_ENGINE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_TTS_SYSTEM_ENGINE, on));
        }
        addActionRow(box, t("Đọc tên trạm xe buýt (Transit Voice TTS)", "Transit Bus-Stop Voice Announcements"),
                transitVoiceLabel(ZaxorMapsPrefs.TRANSIT_VOICE_MODE),
                this::showTransitVoiceDialog);
        if (ZaxorMapsPrefs.virtualLocationPatched()) {
            addActionRow(box, t("GPS Ảo & Làm nhiễu tọa độ bảo mật (Virtual GPS)", "Virtual GPS Mask & Location Privacy Jitter"),
                    virtualLocationLabel(),
                    this::showVirtualLocationDialog);
        }
        if (ZaxorMapsPrefs.appLockPatched()) {
            addBoolToggle(box, t("Khóa ứng dụng bằng Vân tay / PIN", "Biometric / PIN App Lock"),
                    t("Bảo vệ Maps, lịch sử & địa điểm đã lưu bằng khóa thiết bị", "Protect Maps with device biometric or PIN lock"),
                    ZaxorMapsPrefs.APP_LOCK_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_APP_LOCK_ENABLED, on));
        }
        if (ZaxorMapsPrefs.privacyShieldPatched()) {
            addActionRow(box, t("Khiên che màn hình Đa nhiệm & Chụp ảnh (Privacy Shield)", "Recents & Screenshot Privacy Shield"),
                    privacyShieldLabel(ZaxorMapsPrefs.PRIVACY_SHIELD_MODE),
                    this::showPrivacyShieldDialog);
        }
        if (ZaxorMapsPrefs.installerSpoofPatched()) {
            addBoolToggle(box, t("Giả lập nguồn cài đặt Google Play (Installer Spoof)", "Spoof Google Play Installer Source"),
                    t("Tránh cảnh báo cài đặt ngoài & giữ tương thích Play Integrity cục bộ", "Report Google Play Store as installer package on sideloaded builds"),
                    ZaxorMapsPrefs.SPOOF_INSTALLER,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SPOOF_INSTALLER, on));
        }
        if (ZaxorMapsPrefs.navZoomControlsPatched()) {
            addBoolToggle(box, t("Nút phóng to/thu nhỏ (+/-) khi dẫn đường", "Navigation Zoom Controls (+/-)"),
                    t("Hiện cụm nút +/- có tay kéo lên/xuống dọc cạnh phải, mượt trên mọi phiên bản Maps", "Draggable right-edge multi-touch +/- zoom capsule safe across all Maps versions"),
                    ZaxorMapsPrefs.NAV_ZOOM_CONTROLS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_NAV_ZOOM_CONTROLS, on));
            final boolean impZoom = ZaxorMapsPrefs.HUD_IMPERIAL;
            addBoolToggle(box,
                    impZoom ? t("Tự động Zoom & Nghiêng 3D theo tốc độ (31 mph)", "Speed-Adaptive Auto-Zoom & 3D Tilt (31 mph)")
                            : t("Tự động Zoom & Nghiêng 3D theo tốc độ (50 km/h)", "Speed-Adaptive Auto-Zoom & 3D Tilt (50 km/h)"),
                    impZoom ? t("Phóng to + nghiêng 3D khi đi nội đô <= 31 mph (dễ vào vòng xuyến/ngã rẽ) và thu nhỏ khi lên cao tốc >= 50 mph", "Automatically zooms in & tilts 3D in city traffic <= 31 mph and zooms out on highways >= 50 mph")
                            : t("Phóng to + nghiêng 3D khi đi nội đô <= 50 km/h (dễ vào vòng xuyến/ngã rẽ) và thu nhỏ khi lên cao tốc >= 80 km/h", "Automatically zooms in & tilts 3D in city traffic <= 50 km/h and zooms out on highways >= 80 km/h"),
                    ZaxorMapsPrefs.SPEED_AUTO_ZOOM_TILT,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SPEED_AUTO_ZOOM_TILT, on));
        }
        if (ZaxorMapsPrefs.declutterUiPatched()) {
            addBoolToggle(box, t("Ẩn quảng cáo, Ask Maps & thẻ rác", "Hide Ads, Ask Maps & UI Clutter"),
                    t("Tự động dọn thẻ tài trợ và gợi ý AI thừa trên màn hình bản đồ", "Cleanly hide sponsored cards and Ask Maps promo chips"),
                    ZaxorMapsPrefs.HIDE_ADS_CLUTTER,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIDE_ADS_CLUTTER, on));
            addBoolToggle(box, t("Ẩn popup nhắc đăng nhập Google", "Hide Sign-in Prompts"),
                    t("Chặn biểu ngữ gạ đăng nhập & bật dòng thời gian", "Suppress sign-in & timeline onboarding banners"),
                    ZaxorMapsPrefs.HIDE_SIGNIN_PROMPTS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIDE_SIGNIN_PROMPTS, on));
            addBoolToggle(box, t("Thu gọn menu tài khoản Google", "Trim Account Menu"),
                    t("Ẩn bớt các mục quản lý tài khoản thừa trong bảng hồ sơ", "Hide redundant Google account management entries"),
                    ZaxorMapsPrefs.TRIM_ACCOUNT_MENU,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_TRIM_ACCOUNT_MENU, on));
        }
        if (ZaxorMapsPrefs.amoledThemePatched()) {
            addActionRow(box, t("Chế độ giao diện bản đồ (AMOLED M3 / Sáng / 2D Đơn sắc)", "Map Theme Mode (AMOLED M3 / Light / 2D Mono)"),
                    mapThemeModeLabel(ZaxorMapsPrefs.MAP_THEME_MODE),
                    this::showMapThemeModeDialog);
            addBoolToggle(box, t("Bật nhanh Đen Tuyệt Đối AMOLED + Material 3", "Quick Toggle: AMOLED Black + Material 3"),
                    t("Biến nền tối Material 3 (geo_sys/gm3) thành đen tuyền #000000 giữ màu nhấn Material You, không làm tối bản đồ OpenGL", "True #000000 AMOLED Material 3 surfaces with Material You dynamic accents and clean map canvas"),
                    MapsThemeAndShapeEngine.MODE_AMOLED_BLACK.equals(ZaxorMapsPrefs.MAP_THEME_MODE),
                    on -> {
                        ZaxorMapsPrefs.setString(this, ZaxorMapsPrefs.KEY_MAP_THEME_MODE,
                                on ? MapsThemeAndShapeEngine.MODE_AMOLED_BLACK : MapsThemeAndShapeEngine.MODE_SYSTEM);
                        recreate();
                    });
        }
        if (ZaxorMapsPrefs.rectangleShapesPatched()) {
            addBoolToggle(box, t("Thẻ bo góc vuông sắc nét (Rectangle Shapes)", "Crisp Rectangle Card Corners"),
                    t("Đổi các thẻ bo tròn quá mức thành góc vuông 3dp gọn gàng", "Convert rounded cards into crisp 3dp rectangular corners"),
                    ZaxorMapsPrefs.RECTANGLE_SHAPES,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_RECTANGLE_SHAPES, on));
        }
        if (ZaxorMapsPrefs.bluePinPatched()) {
            addBoolToggle(box, t("Tâm ghim Xanh Dương (Blue Pin Reticle)", "Blue Pin Center Reticle"),
                    t("Hiện tâm ngắm ghim xanh dương chính xác ở giữa bản đồ", "Show precision blue pin reticle at screen center"),
                    ZaxorMapsPrefs.BLUE_PIN_RETICLE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_BLUE_PIN_RETICLE, on));
        }
        if (ZaxorMapsPrefs.communityAlertsPatched()) {
            addBoolToggle(box, t("Định tuyến né Camera ALPR / Flock", "Avoid Flock / ALPR Cameras"),
                    t("Tính điểm vòng né hành lang camera giám sát trên tuyến đường", "Compute corridor detour waypoints around ALPR/Flock cameras"),
                    ZaxorMapsPrefs.AVOID_FLOCK_CAMERAS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_AVOID_FLOCK_CAMERAS, on));
            addActionRow(box, t("Báo cáo giao thông nhanh (kiểu Waze)", "Quick Road Hazard Report (Waze-style)"),
                    t("Ghi nhận nhanh Cảnh sát / Camera / Tai nạn / Ùn tắc tại tọa độ GPS hiện tại (lưu cục bộ + GeoJSON)", "1-tap report Police / Speed Camera / Accident / Jam at current GPS fix (local radar + GeoJSON)"),
                    () -> MapsCommunityAlertsAndOfflineEngine.showQuickHazardReportDialog(this));
            addActionRow(box, t("Phân tích chi tiết các đoạn thu phí (Toll Breakdown)", "Route Toll Sections Breakdown"),
                    t("Quét danh sách cao tốc & đoạn có thu phí (CT.01, D1, A1, BOT, Mýtné, Toll) trên lộ trình đang xem", "Lists detected expressways & toll corridors (CT.01, D1, A1, Toll, Mýtné) from active route preview"),
                    () -> MapsCommunityAlertsAndOfflineEngine.showRouteTollBreakdownDialog(this));
        }
        if (ZaxorMapsPrefs.offlineMapGuardPatched()) {
            addBoolToggle(box, t("Bản đồ Ngoại tuyến Nâng cao (Chống hết hạn +10 năm)", "Better Offline Maps (Anti-Expiry +10y Guard)"),
                    t("Làm mới đệ quy cache offline & gia hạn OfflineManifest SQLite (+10 năm) tránh tự xóa bản đồ tải sẵn", "Recursively refreshes offline caches & extends OfflineManifest SQLite expiry (+10 years)"),
                    ZaxorMapsPrefs.BETTER_OFFLINE_MAPS,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_BETTER_OFFLINE_MAPS, on);
                        if (on) MapsCommunityAlertsAndOfflineEngine.runOfflineGuardNow(this);
                    });
            addActionRow(box, t("Gia hạn ngay Bản đồ Offline đã tải", "Refresh & Extend Downloaded Offline Maps Now"),
                    MapsCommunityAlertsAndOfflineEngine.offlineGuardSummary(isViUi()),
                    () -> MapsCommunityAlertsAndOfflineEngine.runOfflineGuardNow(this));
        }
        if (ZaxorMapsPrefs.microgBridgePatched()) {
            boolean missingLoc = MapsX0RRuntime.isMicrogMissingLocationPermission(this);
            addActionRow(box, t("Kiểm tra quyền Vị trí MicroG-RE (Định vị GPS)", "MicroG-RE GPS Location Permission Check"),
                    missingLoc
                            ? t("THIẾU QUYỀN VỊ TRÍ — Nhấn để mở quyền MicroG-RE (khi máy không có GMS gốc)", "MISSING LOCATION PERMISSION — Tap to grant Location to MicroG-RE (on de-Googled ROMs)")
                            : t("MicroG-RE đã sẵn sàng định vị GPS", "MicroG-RE Location permission looks healthy"),
                    () -> MapsX0RRuntime.openMicrogPermissionSettings(this));
        }
        if (ZaxorMapsPrefs.carHostEvPatched()) {
            addBoolToggle(box, t("Mở khóa mọi Android Auto / Car Host", "Unlock Any Android Auto / Car Host"),
                    t("Cho phép bản Clone & máy không GMS chạy trên mọi đầu Android Auto", "Allow clone & non-GMS builds on any Android Auto / open car host"),
                    ZaxorMapsPrefs.ANY_ANDROID_AUTO_HOST,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_ANY_ANDROID_AUTO_HOST, on));
        }
        if (ZaxorMapsPrefs.thirdPartyAlertPatched()) {
            addBoolToggle(box, t("Nhận cảnh báo từ app thứ 3 (Broadcast)", "Receive 3rd-Party Alert Broadcasts"),
                    t("Hiển thị cảnh báo tốc độ/camera gửi từ app dẫn đường ngoài", "Listen for external speed/camera alert intents"),
                    ZaxorMapsPrefs.THIRD_PARTY_ALERT_BRIDGE,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_THIRD_PARTY_ALERT_BRIDGE, on);
                        if (on) MapsCarHostAndEvBridge.initialize(this);
                    });
        }
        if (ZaxorMapsPrefs.deepTelemetryPatched()) {
            addBoolToggle(box, t("Chặn mạng Telemetry & Analytics tận gốc", "Deep Telemetry Network Blocker"),
                    t("Ngắt kết nối Clearcut, Firebase Logging & Crashlytics từ tầng HTTP", "Drop outbound Clearcut, Firebase logging, and analytics requests"),
                    ZaxorMapsPrefs.REMOVE_TELEMETRY,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_REMOVE_TELEMETRY, on));
        }
        if (ZaxorMapsPrefs.locationProviderPatched()) {
            addBoolToggle(box, t("Chỉ dùng GPS phần cứng (Tắt Fused Network)", "Hardware GPS-Only Location Provider"),
                    t("Ép LocationManager dùng thuần GPS vệ tinh thay vì quét Wi-Fi/Cell", "Force LocationManager to use pure GPS provider instead of network"),
                    MapsDeepPrivacyAndLocationEngine.PROVIDER_GPS_ONLY.equals(ZaxorMapsPrefs.LOCATION_PROVIDER_MODE),
                    on -> ZaxorMapsPrefs.setString(this, ZaxorMapsPrefs.KEY_LOCATION_PROVIDER_MODE,
                            on ? MapsDeepPrivacyAndLocationEngine.PROVIDER_GPS_ONLY : MapsDeepPrivacyAndLocationEngine.PROVIDER_AUTO));
        }
        if (ZaxorMapsPrefs.declutterUiPatched()) {
            addActionRow(box, t("Xuất Nhật Ký Chẩn Đoán (Debug Log Export)", "Export Debug Snapshot Log"),
                    t("Lưu báo cáo runtime ra tệp .txt sạch sẽ", "Save runtime diagnostic snapshot to app files"),
                    () -> MapsViewDeclutterAndZoomEngine.exportDebugSnapshot(this));
        }
        if (ZaxorMapsPrefs.phenotypeLabPatched()) {
            addActionRow(box, t("Phòng Lab Cờ Ẩn Phenotype & Dev (Live)", "Phenotype & Hidden Features Lab (Live)"),
                    t("Quét & ghi đè cờ 3D/Immersive/Lane/EV ẩn và mở Dev Activities", "Scan & override hidden 3D/Immersive/Lane/EV Phenotype flags"),
                    () -> MapsPhenotypeLab.open(this, isViUi()));
        }

        // 3b. KazeXor Apex Expansion Suite (13 New Feature Modules — Strictly isApplied-Gated)
        boolean anyApexExpansion = ZaxorMapsPrefs.navLayoutPolishPatched()
                || ZaxorMapsPrefs.mapPoiDiscoveryPatched()
                || ZaxorMapsPrefs.vehicleAvatarPatched()
                || ZaxorMapsPrefs.hybridAndStatusPatched()
                || ZaxorMapsPrefs.universalMediaPanelPatched()
                || ZaxorMapsPrefs.accountVaultPatched()
                || ZaxorMapsPrefs.permissionPriorityPatched()
                || ZaxorMapsPrefs.onlineCameraFeedsPatched()
                || ZaxorMapsPrefs.elevenLabsVoicePatched()
                || ZaxorMapsPrefs.c5AndAutoCatcherPatched()
                || ZaxorMapsPrefs.androidAutoProPatched()
                || ZaxorMapsPrefs.bydAutomotivePatched();
        if (anyApexExpansion) {
            addSectionTitle(box, t("Mở rộng Dẫn đường, Media, AI Voice, AA Pro & BYD EV", "Navigation Polish, Media, AI Voice, AA Pro & BYD EV"));
        }
        if (ZaxorMapsPrefs.navLayoutPolishPatched()) {
            addBoolToggle(box, t("Thu gọn thẻ Tìm kiếm khi mở app", "Start with Collapsed Search Card"),
                    t("Mở Maps là gập gọn bảng khám phá dưới đáy để lộ toàn bộ bản đồ", "Starts Maps with bottom search sheet cleanly collapsed"),
                    ZaxorMapsPrefs.COLLAPSE_SEARCH_START,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_COLLAPSE_SEARCH_START, on));
            addBoolToggle(box, t("Đẩy cụm nút bên phải lên cao khi dẫn đường", "Elevate Right Navigation Buttons"),
                    t("Nâng các nút điều khiển cạnh phải lên cao hơn giúp thao tác 1 tay dễ dàng", "Lifts right-side navigation controls upward for easier reach"),
                    ZaxorMapsPrefs.ELEVATE_NAV_BUTTONS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_ELEVATE_NAV_BUTTONS, on));
            addBoolToggle(box, t("Ẩn nút Google Assistant / Micro tìm kiếm giọng nói", "Hide Google Assistant Button"),
                    t("Loại bỏ nút Assistant thừa trên thanh tìm kiếm và giao diện lái xe", "Hides redundant Assistant voice trigger buttons"),
                    ZaxorMapsPrefs.HIDE_ASSISTANT_BUTTON,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIDE_ASSISTANT_BUTTON, on));
        }
        if (ZaxorMapsPrefs.mapPoiDiscoveryPatched()) {
            addBoolToggle(box, t("Bật tòa nhà 3D & hiện toàn bộ icon POI khi dẫn đường", "3D Buildings & Show All Map POI Icons"),
                    t("Giữ hiển thị tòa nhà 3D và biểu tượng quán ăn/trạm xăng kể cả khi đang chạy xe", "Keeps 3D buildings and map POI icons visible while navigating"),
                    ZaxorMapsPrefs.FORCE_3D_BUILDINGS || ZaxorMapsPrefs.SHOW_ALL_NAV_ICONS,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_FORCE_3D_BUILDINGS, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SHOW_ALL_NAV_ICONS, on);
                    });
            addBoolToggle(box, t("Hiện số lượt đánh giá & gợi ý nhãn (Label) khi tìm kiếm", "Review Counts & Label Search Suggestions"),
                    t("Hiển thị nhanh thẻ nhãn đã lưu ngay đầu màn hình tìm kiếm & badge đánh giá", "Surfaces saved Label quick chips and search review counts"),
                    ZaxorMapsPrefs.LABEL_SEARCH_SUGGESTIONS,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_LABEL_SEARCH_SUGGESTIONS, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_NAV_SEARCH_REVIEW_COUNTS, on);
                    });
        }
        if (ZaxorMapsPrefs.vehicleAvatarPatched()) {
            addActionRow(box, t("Biểu tượng Xe dẫn đường (Mọi chế độ / Ditto / Moto)", "Nav Vehicle Avatar (All Modes / Ditto / Moto)"),
                    MapsVehicleAvatarAndFreeformEngine.avatarLabel(ZaxorMapsPrefs.NAV_VEHICLE_AVATAR, isViUi()),
                    () -> MapsVehicleAvatarAndFreeformEngine.showVehicleAvatarDialog(this));
            addBoolToggle(box, t("Làm mượt mũi tên & Nhịp dự đoán chui hầm (Tunnel Rhythm)", "Smooth Arrow & Tunnel Rhythm Pulse"),
                    t("Làm mượt góc xoay 60/120Hz và giữ nhịp dẫn đường khi mất GPS trong hầm", "Smooths 60/120Hz heading rotation with tunnel rhythm indicator"),
                    ZaxorMapsPrefs.SMOOTH_NAV_ARROW || ZaxorMapsPrefs.TUNNEL_ARROW_RHYTHM,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SMOOTH_NAV_ARROW, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_TUNNEL_ARROW_RHYTHM, on);
                    });
        }
        if (ZaxorMapsPrefs.hybridAndStatusPatched()) {
            addBoolToggle(box, t("Hiện biểu tượng Pin & Biển báo tốc độ trên bản đồ", "Show Battery Icon & Speed-Limit Sign"),
                    t("Gắn pill % pin trực tiếp và biển báo tốc độ tối đa gọn ở góc trên phải", "Compact battery percentage pill and speed-limit traffic sign overlay"),
                    ZaxorMapsPrefs.SHOW_BATTERY_ICON || ZaxorMapsPrefs.FORCE_SPEED_LIMIT_BADGE,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SHOW_BATTERY_ICON, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_FORCE_SPEED_LIMIT_BADGE, on);
                    });
            addActionRow(box, t("Mở Google Maps cửa sổ nổi (Floating Freeform)", "Launch Floating Maps Window (Freeform)"),
                    t("Thu gọn Maps thành cửa sổ nổi đa nhiệm trên màn hình lớn / xe hơi", "Opens Maps inside a resizable Android Freeform floating window"),
                    () -> MapsVehicleAvatarAndFreeformEngine.launchFreeformWindow(this));
        }
        if (ZaxorMapsPrefs.universalMediaPanelPatched()) {
            addBoolToggle(box, t("Thẻ Live Now Playing (Mọi app nhạc / Morphe YTM + Nút đóng)", "Live Now-Playing Card (Any App / Morphe YTM + Close)"),
                    t("Tự theo dõi mọi trình phát nhạc kể cả Morphe/ReVanced YouTube Music và có nút X đóng gọn", "Follows any media app including Morphe YTM with dismissible close button"),
                    ZaxorMapsPrefs.UNIVERSAL_MEDIA_LIVE_CARD,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_UNIVERSAL_MEDIA_LIVE_CARD, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_FOLLOW_ANY_MEDIA_APP, on);
                        if (on) MapsUniversalMediaAndAccountEngine.resetMediaCardDismissal();
                    });
        }
        if (ZaxorMapsPrefs.accountVaultPatched()) {
            addBoolToggle(box, t("Dọn sạch bảng Tài khoản Google (Account Sheet Cleanup)", "Deep Account Sheet Cleanup"),
                    t("Ẩn Timeline, Location Sharing, Profile, Help thừa trong bảng hồ sơ", "Trims Timeline, Location Sharing, Profile, and Help bloat"),
                    ZaxorMapsPrefs.DEEP_ACCOUNT_TRIM,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_DEEP_ACCOUNT_TRIM, on));
            addActionRow(box, t("Chuyển nhanh Tài khoản Google / MicroG", "Google / MicroG Account Switcher"),
                    t("Liệt kê tài khoản đang gắn và mở nhanh trang quản lý đồng bộ", "Lists attached Google/MicroG accounts for quick switching"),
                    () -> MapsUniversalMediaAndAccountEngine.showAccountSwitcherDialog(this));
            addActionRow(box, t("Kho Dữ Liệu Bản Đồ (Restore Data) & Gửi sang Xe (Send to Car)", "Map Data Vault (Backup/Restore) & Send to Car"),
                    t("Sao lưu/khôi phục dữ liệu cục bộ hoặc gửi nhanh tọa độ sang đầu xe", "Backup/restore local vault snapshot or push pin to car"),
                    () -> MapsUniversalMediaAndAccountEngine.showMapDataVaultDialog(this));
        }
        if (ZaxorMapsPrefs.permissionPriorityPatched()) {
            addActionRow(box, t("Độ ưu tiên định vị & Vị trí nền (Position Priority)", "Position Priority & Background Location"),
                    MapsUniversalMediaAndAccountEngine.positionPriorityLabel(ZaxorMapsPrefs.POSITION_PRIORITY_MODE, isViUi()),
                    () -> MapsUniversalMediaAndAccountEngine.showPositionPriorityDialog(this));
        }
        if (ZaxorMapsPrefs.onlineCameraFeedsPatched()) {
            addBoolToggle(box, t("Camera Phạt Nguội & Đèn Đỏ Trực Tuyến (OSM / Blitzer)", "Live Online Speed & Red-Light Cameras (OSM / Blitzer)"),
                    t("Tự động tải điểm bắn tốc độ & camera đèn đỏ OSM Overpass theo tọa độ (cache 15 phút)", "Fetches nearby OSM fixed speed & red-light cameras with 15-min spatial cache"),
                    ZaxorMapsPrefs.OSM_LIVE_CAMERAS || ZaxorMapsPrefs.BLITZER_LIVE_CAMERAS,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_OSM_LIVE_CAMERAS, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_BLITZER_LIVE_CAMERAS, on);
                    });
        }
        if (ZaxorMapsPrefs.elevenLabsVoicePatched()) {
            addActionRow(box, t("Giọng chỉ đường AI ElevenLabs (BYOK)", "ElevenLabs AI Navigation Voice (BYOK)"),
                    ZaxorMapsPrefs.ELEVENLABS_ENABLED
                            ? t("Đang bật • Voice: ", "Enabled • Voice: ") + ZaxorMapsPrefs.ELEVENLABS_VOICE_ID
                            : t("Chạm để nhập API Key cục bộ & chọn giọng AI", "Tap to configure local API key & AI voice ID"),
                    () -> MapsOnlineCameraFeedAndVoiceEngine.showElevenLabsConfigDialog(this));
        }
        if (ZaxorMapsPrefs.c5AndAutoCatcherPatched()) {
            addBoolToggle(box, t("Xuất chỉ đường sang màn hình C5 (Turn-by-Turn Bridge)", "Navigation Info to C5 External Display"),
                    t("Phát broadcast chỉ đường rẽ trái/phải/khoảng cách/ETA cho màn hình phụ C5", "Broadcasts live Turn-by-Turn maneuver & ETA to C5 companion apps"),
                    ZaxorMapsPrefs.C5_TBT_BRIDGE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_C5_TBT_BRIDGE, on));
            addBoolToggle(box, t("Thống kê Pokémon GO Auto-Catcher", "Pokémon GO Auto-Catcher Stats Strip"),
                    t("Hiện pill đếm số lần bắt/quay PokéStop gọn gàng ở góc trái dưới", "Compact Catch/Spin telemetry counter strip at bottom-left"),
                    ZaxorMapsPrefs.AUTO_CATCHER_STATS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_AUTO_CATCHER_STATS, on));
        }
        if (ZaxorMapsPrefs.androidAutoProPatched()) {
            addActionRow(box, t("Android Auto Pro (Xe Máy / Mọi Phương Tiện / Find Hub)", "Android Auto Pro (Two-Wheeler / Any Mode / Find Hub)"),
                    t("Mở khóa chế độ Xe Máy, bỏ qua nhắc kết nối riêng tư & bật Find Hub trên AA", "Unlock Two-Wheeler/All travel modes, skip private car prompt & Find Hub"),
                    () -> MapsExternalDisplayAndAutoProEngine.showAndroidAutoProDialog(this));
        }
        if (ZaxorMapsPrefs.bydAutomotivePatched()) {
            final boolean impEv = ZaxorMapsPrefs.HUD_IMPERIAL;
            addBoolToggle(box, t("Thẻ Pin & Quãng đường Xe Điện BYD EV trên bản đồ", "BYD DiLink EV Battery & Range Card"),
                    impEv ? t("Đọc % pin & quãng đường (mi) còn lại qua BYDAuto/CarPropertyManager gắn thẳng lên góc bản đồ", "Displays live BYD/AAOS EV SoC (%) & range (mi) card on navigation")
                          : t("Đọc % pin & số km còn lại qua BYDAuto/CarPropertyManager gắn thẳng lên góc bản đồ", "Displays live BYD/AAOS EV SoC (%) & range (km) card on navigation"),
                    ZaxorMapsPrefs.BYD_EV_NAV_CARD,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_BYD_EV_NAV_CARD, on));
            addActionRow(box, t("BYD DiLink Studio (Chống giật GPS, Chu kỳ & Âm lượng)", "BYD DiLink Studio (GPS Anti-Flicker, Interval & Audio)"),
                    t("Cấu hình chống nhảy GPS BYD, chu kỳ cập nhật, âm lượng chỉ đường & Probe EV", "Configure BYD GPS anti-flicker, update interval, nav voice volume & EV probe"),
                    () -> MapsBydAutomotiveEngine.showBydStudioDialog(this));
        }

        // 3c. KazeXor Apex Ultimate Wave (21 Exclusive Pro Features — Strictly isApplied-Gated)
        boolean anyUltimateWave = ZaxorMapsPrefs.timelineRegionUnlockerPatched()
                || ZaxorMapsPrefs.ultraCleanCanvasPatched()
                || ZaxorMapsPrefs.joystickAndEphemeralPatched()
                || ZaxorMapsPrefs.sectionControlPatched()
                || ZaxorMapsPrefs.weatherAndSunGlarePatched()
                || ZaxorMapsPrefs.gloveLockHardwarePatched()
                || ZaxorMapsPrefs.obdVehicleLedgerPatched()
                || ZaxorMapsPrefs.surveyFieldToolkitPatched();
        if (anyUltimateWave) {
            addSectionTitle(box, t("Tinh Hoa Độc Quyền (Timeline, Joystick, Thời tiết, OBD-II & Địa chính)", "Apex Exclusive Toolkit (Timeline, Joystick, Weather, OBD-II & Survey)"));
        }
        if (ZaxorMapsPrefs.timelineRegionUnlockerPatched()) {
            addBoolToggle(box, t("Mở khóa Vùng Timeline & SIM Country Spoof (US)", "Unlock Timeline Region (SIM Country Spoof: US)"),
                    t("Giả lập mã quốc gia SIM sang US không cần root để mở Timeline & tốc độ bị khóa vùng", "Non-root TelephonyManager SIM country spoof to unlock restricted Timeline & speed limits"),
                    !ZaxorMapsPrefs.SPOOF_SIM_COUNTRY.isEmpty(),
                    on -> ZaxorMapsPrefs.setString(this, ZaxorMapsPrefs.KEY_SPOOF_SIM_COUNTRY, on ? "us" : ""));
        }
        if (ZaxorMapsPrefs.ultraCleanCanvasPatched()) {
            addBoolToggle(box, t("Bản đồ tràn viền 100% (Ẩn Bottom Bar, Chips & Live View AR)", "Ultra-Clean Full-Bleed Map Canvas (Hide Bar, Chips & AR)"),
                    t("Ẩn thanh điều hướng đáy, chip danh mục và nút Live View AR cho tầm nhìn tối đa", "Hides bottom nav bar, search category chips, and Live View AR buttons"),
                    ZaxorMapsPrefs.HIDE_BOTTOM_NAV_BAR || ZaxorMapsPrefs.HIDE_CATEGORY_CHIPS || ZaxorMapsPrefs.HIDE_LIVE_VIEW_AR,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIDE_BOTTOM_NAV_BAR, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIDE_CATEGORY_CHIPS, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIDE_LIVE_VIEW_AR, on);
                    });
            addBoolToggle(box, t("Tự động Định Tâm Xe sau 8 giây (Smart Auto-Recenter)", "Smart Auto-Recenter After 8s"),
                    t("Tự bấm về vị trí xe nếu lỡ tay quẹt lệch bản đồ lúc đang chạy", "Automatically taps Re-center 8 seconds after panning away while driving"),
                    ZaxorMapsPrefs.AUTO_RECENTER_SEC > 0,
                    on -> ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_AUTO_RECENTER_SEC, on ? 8 : 0));
        }
        if (ZaxorMapsPrefs.joystickAndEphemeralPatched()) {
            addBoolToggle(box, t("Cần gạt GPS Joystick nổi trên bản đồ", "Floating Virtual GPS Joystick"),
                    t("Hiện cụm phím điều hướng ▲▼◀▶ giả lập di chuyển mượt ngay trong Maps", "On-screen directional joystick to step virtual GPS coordinates live"),
                    ZaxorMapsPrefs.GPS_JOYSTICK_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_GPS_JOYSTICK_ENABLED, on));
            addBoolToggle(box, t("Phiên Ẩn Danh Tự Dọn Dấu Vết khi thoát app", "Ephemeral Privacy Session Auto-Purge"),
                    t("Tự xóa sạch ghi chú tạm & dấu vết cục bộ mỗi khi đóng Maps", "Automatically clears temporary local session notes on app exit"),
                    ZaxorMapsPrefs.EPHEMERAL_PRIVACY_SESSION,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_EPHEMERAL_PRIVACY_SESSION, on));
        }
        if (ZaxorMapsPrefs.sectionControlPatched()) {
            addBoolToggle(box, t("Đo tốc độ trung bình cao tốc (Section Control Pill)", "Average Speed Section Control Pill"),
                    t("Hiện pill 1 chạm đo vận tốc trung bình đoạn đường tránh phạt nguội cao tốc", "1-tap highway average-speed zone tracker pill to avoid section-control tickets"),
                    ZaxorMapsPrefs.SECTION_CONTROL_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SECTION_CONTROL_ENABLED, on));
        }
        if (ZaxorMapsPrefs.weatherAndSunGlarePatched()) {
            addBoolToggle(box, t("Pill Thời tiết Open-Meteo & La bàn Chống Ngược Nắng", "Live Open-Meteo Weather Pill & Sun-Glare Compass"),
                    t("Hiện nhiệt độ/mưa miễn phí (0 API key) kèm góc mặt trời cảnh báo ngược nắng", "Zero-key Open-Meteo weather pill plus offline solar azimuth glare warning"),
                    ZaxorMapsPrefs.LIVE_WEATHER_PILL || ZaxorMapsPrefs.SUN_GLARE_COMPASS,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_LIVE_WEATHER_PILL, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SUN_GLARE_COMPASS, on);
                    });
        }
        if (ZaxorMapsPrefs.gloveLockHardwarePatched()) {
            addBoolToggle(box, t("Khóa cảm ứng trời mưa (Rain & Glove Touch Lock)", "Rain & Glove Touch Lock Shield"),
                    t("Chặn giọt mưa bấm loạn màn hình (nhấn giữ góc trên 2 giây để mở khóa)", "Absorbs stray raindrop touches with a 2-second hold-to-unlock badge"),
                    ZaxorMapsPrefs.RAIN_TOUCH_LOCK,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_RAIN_TOUCH_LOCK, on);
                        MapsGloveLockAndHardwareEngine.setRainTouchLock(this, on);
                    });
            addBoolToggle(box, t("Zoom bằng phím Âm lượng & Tự hạ sáng khi dừng đèn đỏ", "Volume-Key Zoom & Stationary Auto-Dim"),
                    t("Dùng Vol+/Vol- để zoom khi đeo găng tay và tự hạ sáng bảo vệ OLED khi dừng > 45s", "Glove-friendly Volume-Key zoom plus automatic OLED dim when stopped > 45s"),
                    ZaxorMapsPrefs.VOLUME_KEY_ZOOM || ZaxorMapsPrefs.STATIONARY_AUTO_DIM,
                    on -> {
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_VOLUME_KEY_ZOOM, on);
                        ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_STATIONARY_AUTO_DIM, on);
                    });
        }
        if (ZaxorMapsPrefs.obdVehicleLedgerPatched()) {
            addActionRow(box, t("OBD-II ELM327, Odometer Bảo dưỡng & Sổ Chi Phí Chuyến Đi", "OBD-II Telemetry, Odometer & Trip Expense Ledger"),
                    t("Theo dõi km thay nhớt, ghi nhanh phí BOT/xăng/gửi xe & giải mã PID OBD-II", "Track maintenance odometer, log Toll/Fuel/Parking expenses & decode OBD-II PIDs"),
                    () -> MapsObdAndVehicleLedgerEngine.showVehicleLedgerDialog(this));
        }
        if (ZaxorMapsPrefs.surveyFieldToolkitPatched()) {
            addActionRow(box, t("Hệ tọa độ VN-2000 / UTM / DMS & Mã Chốt Đoàn Phượt", "VN-2000 / UTM / DMS Survey & Convoy Rendezvous Toolkit"),
                    t("Đổi tọa độ địa chính VN-2000, UTM, DMS & tạo mã chốt đoàn phượt siêu gọn", "Convert live GPS to VN-2000/UTM/DMS and copy compact Convoy codes"),
                    () -> MapsSurveyRulerAndFieldToolkitEngine.showFieldToolkitDialog(this));
        }

        // 4. Language, Backup, Support & Diagnostics
        addSectionTitle(box, t("Ngôn ngữ, Sao lưu, Hỗ trợ & Chẩn đoán", "Language, Backup, Support & Diagnostics"));
        addActionRow(box, t("Ngôn ngữ giao diện (248 ngôn ngữ / 17 RTL)", "UI Language (248 Locales / 17 RTL)"),
                AuroraI18n.displayLabel(curLang),
                () -> AuroraLanguagePickerDialog.show(this, brand, curLang, chosen -> {
                    MapsI18n.setLanguageMode(this, chosen);
                    AuroraConfig.setLanguageMode(this, chosen);
                    recreate();
                }));
        addActionRow(box, t("Trung tâm Hỗ trợ & Báo lỗi (Support Center)", "Support Center & Issue Reporting"),
                t("Kiểm tra bản cập nhật thủ công & xuất báo cáo ẩn danh PII", "Manual Update Radar & PII-redacted diagnostics export"),
                () -> {
                    int[] supCounts = ZaxorMapsPrefs.countActiveAndPatched();
                    AuroraSupportCenterDialog.show(this, brand, supCounts[0], supCounts[1], curLang);
                });
        addActionRow(box, t("Sao lưu / Khôi phục cài đặt (SAF JSON)", "Export / Import Settings (SAF JSON)"),
                t("Xuất / Nhập tệp .json qua SAF, sao chép Clipboard hoặc Đặt lại mặc định", "SAF JSON export/import, clipboard backup, or safe reset to defaults"),
                this::showBackupAndResetDialog);
        addActionRow(box, t("Chẩn đoán Runtime & Giáp Android 18", "Diagnostics & Android 18 Guard Inspector"),
                MapsAndroid18CompatGuard.androidRuntimeSummary(),
                () -> ZaxorDiagnosticsDialog.showDiagnostics(this));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == MapsAppLock.REQUEST_CODE_KEYGUARD
                || requestCode == MapsAppLock.REQUEST_CODE_CONFIRM_CHANGE) {
            MapsAppLock.onActivityResult(this, requestCode, resultCode);
            return;
        }
        if (ZaxorDiagnosticsDialog.handleSafResult(this, requestCode, resultCode, data, this::recreate)) {
            return;
        }
        if (MapsVietmapWidget.handleBindResult(this, requestCode, resultCode, data)) {
            Toast.makeText(this,
                    MapsVietmapWidget.isWidgetBound(this)
                            ? t("Đã kết nối Widget VIETMAP LIVE!", "VIETMAP LIVE widget connected!")
                            : t("Đã hủy kết nối Widget", "Widget bind cancelled"),
                    Toast.LENGTH_SHORT).show();
            recreate();
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void addSectionTitle(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(aurora.accentInk);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        lp.bottomMargin = dp(6);
        parent.addView(tv, lp);
    }

    private void addBoolToggle(
            LinearLayout parent, String title, String subtitle, boolean checked,
            java.util.function.Consumer<Boolean> onChange) {
        LinearLayout row = makeCardRow();
        LinearLayout textCol = makeTextCol(title, subtitle);
        Switch sw = new Switch(this);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((b, isChecked) -> {
            onChange.accept(isChecked);
            if (refreshHeroRef != null) refreshHeroRef.run();
        });
        row.addView(textCol, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        parent.addView(row);
    }

    private void addActionRow(LinearLayout parent, String title, String subtitle, Runnable onClick) {
        LinearLayout row = makeCardRow();
        row.addView(makeTextCol(title, subtitle), new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = new TextView(this);
        arrow.setText("\u203A");
        arrow.setTextColor(aurora.accentInk);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        row.addView(arrow);
        row.setOnClickListener(v -> onClick.run());
        parent.addView(row);
    }

    private LinearLayout makeCardRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(AuroraGraphics.makeGlassCard(this, aurora, false, true, 0));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(8);
        row.setLayoutParams(lp);
        return row;
    }

    private LinearLayout makeTextCol(String title, String subtitle) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(0, 0, dp(10), 0);
        TextView t1 = new TextView(this);
        t1.setText(title);
        t1.setTextColor(aurora.textPrimary);
        t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        t1.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(t1);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView t2 = new TextView(this);
            t2.setText(subtitle);
            t2.setTextColor(aurora.textSecondary);
            t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            col.addView(t2);
        }
        return col;
    }

    private static String collectTexts(View v) {
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return cs != null ? cs.toString() : "";
        }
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

    private void showSingleChoiceDialog(String title, String[] labels, int checkedIdx, java.util.function.IntConsumer onPick) {
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(title)
                .setSingleChoiceItems(labels, checkedIdx, (d, which) -> {
                    d.dismiss();
                    onPick.accept(which);
                })
                .setNegativeButton(t("Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(this, dlg);
        dlg.show();
    }

    private String mapThemeModeLabel(String mode) {
        String norm = MapsThemeAndShapeEngine.normalizeThemeMode(mode);
        if (MapsThemeAndShapeEngine.MODE_AMOLED_BLACK.equals(norm)) {
            return t("Đen tuyệt đối AMOLED + Material 3 (#000000)", "AMOLED Black + Material 3 (#000000)");
        }
        if (MapsThemeAndShapeEngine.MODE_LIGHT_MAP.equals(norm)) {
            return t("Chế độ Sáng (Light Map)", "Forced Light Map");
        }
        if (MapsThemeAndShapeEngine.MODE_MIN_POWER_SAVING.equals(norm)) {
            return t("Tiết kiệm pin tối giản (2D Đơn sắc)", "Minimalist Power-Saving (2D Mono)");
        }
        if (MapsThemeAndShapeEngine.MODE_HYBRID_DARK_UI_LIGHT_MAP.equals(norm)) {
            return t("Lai Hybrid (Menu Tối AMOLED + Bản đồ Sáng)", "Hybrid Theme (Dark AMOLED Menus + Light Map)");
        }
        return t("Theo hệ thống (System)", "Follow System");
    }

    private void showMapThemeModeDialog() {
        String[] values = {
            MapsThemeAndShapeEngine.MODE_SYSTEM,
            MapsThemeAndShapeEngine.MODE_AMOLED_BLACK,
            MapsThemeAndShapeEngine.MODE_LIGHT_MAP,
            MapsThemeAndShapeEngine.MODE_MIN_POWER_SAVING,
            MapsThemeAndShapeEngine.MODE_HYBRID_DARK_UI_LIGHT_MAP,
        };
        String[] labels = {
            mapThemeModeLabel(values[0]),
            mapThemeModeLabel(values[1]),
            mapThemeModeLabel(values[2]),
            mapThemeModeLabel(values[3]),
            mapThemeModeLabel(values[4]),
        };
        String cur = MapsThemeAndShapeEngine.normalizeThemeMode(ZaxorMapsPrefs.MAP_THEME_MODE);
        int idx = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(cur)) { idx = i; break; }
        }
        showSingleChoiceDialog(t("Chọn giao diện bản đồ", "Select Map Theme Mode"), labels, idx, w -> {
            ZaxorMapsPrefs.setString(this, ZaxorMapsPrefs.KEY_MAP_THEME_MODE, values[w]);
            recreate();
        });
    }

    private void showParkingSpotDialog() {
        boolean has = MapsParkingSpot.hasSpot(this);
        java.util.List<String> items = new java.util.ArrayList<>();
        java.util.List<Runnable> actions = new java.util.ArrayList<>();
        items.add(t("Lưu vị trí đỗ xe tại đây (Chọn thời gian / Không giới hạn)", "Save parked car here (Choose timer / Unlimited)"));
        actions.add(() -> {
            Location loc = MapsLiveHud.resolveBestKnownLocation(this);
            if (loc == null) {
                Toast.makeText(this, t("Chưa có tín hiệu GPS — hãy bật GPS ngoài trời", "No GPS fix available yet"), Toast.LENGTH_LONG).show();
                return;
            }
            MapsParkingSpot.showSaveSpotTimerDialog(this, loc.getLatitude(), loc.getLongitude(), this::recreate);
        });
        if (has) {
            items.add(t("Sửa thời gian đồng hồ đỗ xe (" + MapsParkingSpot.hudBadge(this) + ")",
                    "Edit parked car timer (" + MapsParkingSpot.hudBadge(this) + ")"));
            actions.add(() -> MapsParkingSpot.showEditTimerDialog(this, this::recreate));
            items.add(t("Dẫn đường đi bộ quay lại xe", "Walk back to parked car"));
            actions.add(() -> MapsParkingSpot.navigateBack(this));
            items.add(t("Xóa vị trí đỗ xe đã lưu", "Clear saved parking spot"));
            actions.add(() -> {
                MapsParkingSpot.clearSpot(this);
                recreate();
            });
        }
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(t("Vị trí đỗ xe Offline", "Offline Parked-Car Saver"))
                .setItems(items.toArray(new String[0]), (d, w) -> actions.get(w).run())
                .setNegativeButton(t("Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(this, dlg);
        dlg.show();
    }

    private void showGpxRecorderDialog() {
        boolean rec = MapsGpxRecorder.isRecording();
        java.util.List<String> items = new java.util.ArrayList<>();
        java.util.List<Runnable> actions = new java.util.ArrayList<>();
        items.add(rec ? t("Dừng ghi hành trình GPX", "Stop GPX Recording") : t("Bắt đầu ghi hành trình GPX mới", "Start New GPX Recording"));
        actions.add(() -> {
            if (rec) MapsGpxRecorder.stopTrip();
            else MapsGpxRecorder.startNewTrip();
            recreate();
        });
        if (MapsGpxRecorder.pointCount() > 0) {
            items.add(t("Chia sẻ tệp GPX (" + MapsGpxRecorder.pointCount() + " điểm)", "Share GPX Track (" + MapsGpxRecorder.pointCount() + " pts)"));
            actions.add(() -> MapsGpxRecorder.shareGpxText(this));
        }
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(t("Ghi hành trình GPX 1.1", "GPX 1.1 Trip Recorder"))
                .setItems(items.toArray(new String[0]), (d, w) -> actions.get(w).run())
                .setNegativeButton(t("Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(this, dlg);
        dlg.show();
    }

    private void showSpeedLimitDialog() {
        int[] vals = { 0, 40, 50, 60, 80, 100, 120 };
        String[] labels = new String[vals.length];
        int cur = 0;
        boolean imp = ZaxorMapsPrefs.HUD_IMPERIAL;
        for (int i = 0; i < vals.length; i++) {
            if (vals[i] == 0) {
                labels[i] = t("Tắt", "Off");
            } else if (imp) {
                labels[i] = Math.round(vals[i] * 0.621371f) + " mph";
            } else {
                labels[i] = vals[i] + " km/h";
            }
            if (vals[i] == ZaxorMapsPrefs.SPEED_ALERT_KMH) cur = i;
        }
        showSingleChoiceDialog(t("Giới hạn tốc độ cá nhân", "Personal Speed Limit Alert"), labels, cur, w -> {
            ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_SPEED_ALERT_KMH, vals[w]);
            recreate();
        });
    }

    private void showDrivingBreakDialog() {
        int[] vals = { 0, 60, 90, 120, 180 };
        String[] labels = new String[vals.length];
        int cur = 0;
        for (int i = 0; i < vals.length; i++) {
            labels[i] = vals[i] == 0 ? t("Tắt", "Off") : (vals[i] + " " + t("phút", "min"));
            if (vals[i] == ZaxorMapsPrefs.DRIVING_BREAK_MIN) cur = i;
        }
        showSingleChoiceDialog(t("Chu kỳ nhắc nghỉ lái xe", "Driving Fatigue Break Reminder"), labels, cur, w -> {
            ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_DRIVING_BREAK_MIN, vals[w]);
            recreate();
        });
    }

    private String orientationLabel(int mode) {
        switch (MapsDisplayControl.clampOrientationMode(mode)) {
            case MapsDisplayControl.ORIENT_PORTRAIT: return t("Khóa Dọc (Portrait)", "Lock Portrait");
            case MapsDisplayControl.ORIENT_LANDSCAPE: return t("Khóa Ngang (Landscape)", "Lock Landscape");
            case MapsDisplayControl.ORIENT_REVERSE_LANDSCAPE: return t("Khóa Ngang Đảo (Reverse Landscape)", "Reverse Landscape");
            case MapsDisplayControl.ORIENT_FULL_SENSOR: return t("Xoay 360° Cảm biến (Full Sensor)", "Full Sensor 360°");
            case MapsDisplayControl.ORIENT_SENSOR_LANDSCAPE: return t("Ngang Cảm biến (Sensor Landscape)", "Sensor Landscape");
            default: return t("Tự động (Auto)", "Auto (System)");
        }
    }

    private void showOrientationDialog() {
        int[] vals = { MapsDisplayControl.ORIENT_AUTO, MapsDisplayControl.ORIENT_PORTRAIT,
                MapsDisplayControl.ORIENT_LANDSCAPE, MapsDisplayControl.ORIENT_REVERSE_LANDSCAPE,
                MapsDisplayControl.ORIENT_FULL_SENSOR, MapsDisplayControl.ORIENT_SENSOR_LANDSCAPE };
        String[] labels = { orientationLabel(vals[0]), orientationLabel(vals[1]),
                orientationLabel(vals[2]), orientationLabel(vals[3]), orientationLabel(vals[4]),
                orientationLabel(vals[5]) };
        int cur = 0;
        for (int i = 0; i < vals.length; i++) {
            if (vals[i] == ZaxorMapsPrefs.ORIENTATION_MODE) cur = i;
        }
        showSingleChoiceDialog(t("Khóa hướng màn hình", "Screen Orientation Lock"), labels, cur, w -> {
            ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_ORIENTATION_MODE, vals[w]);
            recreate();
        });
    }

    private void showScreenComfortDialog() {
        java.util.List<String> items = new java.util.ArrayList<>();
        java.util.List<Runnable> actions = new java.util.ArrayList<>();
        if (ZaxorMapsPrefs.screenComfortPatched()) {
            items.add(t("Độ sáng ngoài trời: " + (ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT > 0 ? ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT + "%" : "Tự động"),
                    "Outdoor Brightness Boost: " + (ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT > 0 ? ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT + "%" : "Auto")));
            actions.add(() -> {
                int[] vals = { 0, 75, 90, 100 };
                String[] lbls = { t("Tự động", "Auto"), "75%", "90%", "100%" };
                int idx = 0;
                for (int i = 0; i < vals.length; i++) if (vals[i] == ZaxorMapsPrefs.BRIGHTNESS_BOOST_PCT) idx = i;
                showSingleChoiceDialog(t("Độ sáng ngoài trời", "Outdoor Brightness Boost"), lbls, idx, w -> {
                    ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_BRIGHTNESS_BOOST_PCT, vals[w]);
                    recreate();
                });
            });
            items.add(t("Phủ tối thủ công: " + ZaxorMapsPrefs.NIGHT_DIMMER_PCT + "%",
                    "Manual Night Dimmer: " + ZaxorMapsPrefs.NIGHT_DIMMER_PCT + "%"));
            actions.add(() -> {
                int[] vals = { 0, 20, 35, 50, 65 };
                String[] lbls = { t("Tắt (0%)", "Off (0%)"), "20%", "35%", "50%", "65%" };
                int idx = 0;
                for (int i = 0; i < vals.length; i++) if (vals[i] == ZaxorMapsPrefs.NIGHT_DIMMER_PCT) idx = i;
                showSingleChoiceDialog(t("Độ mờ phủ tối OLED", "Night Dimmer Opacity"), lbls, idx, w -> {
                    ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_NIGHT_DIMMER_PCT, vals[w]);
                    recreate();
                });
            });
        }
        if (ZaxorMapsPrefs.cockpitNightVisionPatched()) {
            items.add(t("Tông màu buồng lái đêm: " + (ZaxorMapsPrefs.NIGHT_TINT_MODE == 1 ? "Hổ phách" : ZaxorMapsPrefs.NIGHT_TINT_MODE == 2 ? "Đỏ buồng lái" : "Đen OLED"),
                    "Cockpit Night Tint: " + (ZaxorMapsPrefs.NIGHT_TINT_MODE == 1 ? "Amber" : ZaxorMapsPrefs.NIGHT_TINT_MODE == 2 ? "Cockpit Red" : "OLED Black")));
            actions.add(() -> {
                String[] lbls = { t("Đen OLED", "OLED Black"), t("Hổ phách ấm (Amber)", "Warm Amber"), t("Đỏ buồng lái (Cockpit Red)", "Cockpit Red") };
                showSingleChoiceDialog(t("Tông buồng lái ban đêm", "Cockpit Night-Vision Tint"), lbls, ZaxorMapsPrefs.NIGHT_TINT_MODE, w -> {
                    ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_NIGHT_TINT_MODE, w);
                    recreate();
                });
            });
            items.add(t("Tự hạ sáng khi vào đường hầm (Cảm biến Lux): " + (ZaxorMapsPrefs.TUNNEL_AUTO_DIM ? "Bật" : "Tắt"),
                    "Tunnel Lux Auto-Dim: " + (ZaxorMapsPrefs.TUNNEL_AUTO_DIM ? "On" : "Off")));
            actions.add(() -> {
                ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_TUNNEL_AUTO_DIM, !ZaxorMapsPrefs.TUNNEL_AUTO_DIM);
                recreate();
            });
        }
        if (ZaxorMapsPrefs.autoNightDimmerPatched()) {
            items.add(t("Tự động làm dịu ban đêm (19h–6h): " + (ZaxorMapsPrefs.AUTO_NIGHT_DIMMER ? "Bật" : "Tắt"),
                    "Auto Dusk/Dawn Night Dimmer (19:00–06:00): " + (ZaxorMapsPrefs.AUTO_NIGHT_DIMMER ? "On" : "Off")));
            actions.add(() -> {
                ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_AUTO_NIGHT_DIMMER, !ZaxorMapsPrefs.AUTO_NIGHT_DIMMER);
                recreate();
            });
        }
        if (items.isEmpty()) return;
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(t("Cấu hình Dịu mắt & Buồng lái đêm", "Screen Comfort & Cockpit Night-Vision"))
                .setItems(items.toArray(new String[0]), (d, which) -> actions.get(which).run())
                .setNegativeButton(t("Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(this, dlg);
        dlg.show();
    }

    private void showFontAndDpiDialog() {
        java.util.List<String> items = new java.util.ArrayList<>();
        java.util.List<Runnable> actions = new java.util.ArrayList<>();
        if (ZaxorMapsPrefs.fontScalePatched()) {
            items.add(t("Cỡ chữ UI bản đồ: " + (ZaxorMapsPrefs.FONT_SCALE_PCT > 0 ? ZaxorMapsPrefs.FONT_SCALE_PCT + "%" : "Mặc định"),
                    "Map UI Font Scale: " + (ZaxorMapsPrefs.FONT_SCALE_PCT > 0 ? ZaxorMapsPrefs.FONT_SCALE_PCT + "%" : "Auto")));
            actions.add(() -> {
                int[] vals = { 0, 85, 100, 115, 130, 145 };
                String[] lbls = { t("Mặc định hệ thống", "System Auto"), "85%", "100%", "115%", "130%", "145%" };
                int idx = 0;
                for (int i = 0; i < vals.length; i++) if (vals[i] == ZaxorMapsPrefs.FONT_SCALE_PCT) idx = i;
                showSingleChoiceDialog(t("Chọn cỡ chữ UI", "Select Font Scale"), lbls, idx, w -> {
                    ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_FONT_SCALE_PCT, vals[w]);
                    recreate();
                });
            });
        }
        if (ZaxorMapsPrefs.customDensityPatched()) {
            items.add(t("Mật độ hiển thị DPI: " + (ZaxorMapsPrefs.DENSITY_SCALE_PCT > 0 ? ZaxorMapsPrefs.DENSITY_SCALE_PCT + "%" : "Mặc định"),
                    "Display Density DPI: " + (ZaxorMapsPrefs.DENSITY_SCALE_PCT > 0 ? ZaxorMapsPrefs.DENSITY_SCALE_PCT + "%" : "Auto")));
            actions.add(() -> {
                int[] vals = { 0, 85, 95, 100, 110, 120 };
                String[] lbls = { t("Mặc định hệ thống", "System Auto"), "85%", "95%", "100%", "110%", "120%" };
                int idx = 0;
                for (int i = 0; i < vals.length; i++) if (vals[i] == ZaxorMapsPrefs.DENSITY_SCALE_PCT) idx = i;
                showSingleChoiceDialog(t("Chọn mật độ DPI", "Select Display Density"), lbls, idx, w -> {
                    ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_DENSITY_SCALE_PCT, vals[w]);
                    recreate();
                });
            });
        }
        if (items.isEmpty()) return;
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(t("Cỡ chữ & Mật độ DPI bản đồ", "Custom Font Scale & DPI Density"))
                .setItems(items.toArray(new String[0]), (d, which) -> actions.get(which).run())
                .setNegativeButton(t("Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(this, dlg);
        dlg.show();
    }

    private String audioChannelLabel(int ch) {
        switch (MapsAudioRouting.clampChannel(ch)) {
            case MapsAudioRouting.CHANNEL_ALARM: return t("Kênh Báo thức (Alarm Stream)", "Alarm Stream");
            case MapsAudioRouting.CHANNEL_NOTIFICATION: return t("Kênh Thông báo (Notification)", "Notification Stream");
            case MapsAudioRouting.CHANNEL_VOICE_CALL: return t("Kênh Đàm thoại / Bluetooth HFP", "Voice Call / Bluetooth HFP");
            case MapsAudioRouting.CHANNEL_STOCK: return t("Mặc định Google Maps (Stock)", "Google Maps Stock");
            default: return t("Tự động BYD DiLink / Mặc định", "Auto (BYD DiLink / Stock)");
        }
    }

    private String transitVoiceLabel(int mode) {
        switch (mode) {
            case 1: return t("Báo trước 1 trạm cuối", "1 stop before destination");
            case 2: return t("Báo trước 2 trạm cuối", "2 stops before destination");
            case 3: return t("Đọc tất cả các trạm", "Announce ALL bus stops");
            default: return t("Tắt", "Off");
        }
    }

    private void showTransitVoiceDialog() {
        String[] lbls = {
                transitVoiceLabel(0),
                transitVoiceLabel(1),
                transitVoiceLabel(2),
                transitVoiceLabel(3),
        };
        int cur = (ZaxorMapsPrefs.TRANSIT_VOICE_MODE >= 0 && ZaxorMapsPrefs.TRANSIT_VOICE_MODE <= 3)
                ? ZaxorMapsPrefs.TRANSIT_VOICE_MODE : 0;
        showSingleChoiceDialog(t("Đọc tên trạm xe buýt (Transit TTS)", "Transit Bus-Stop Voice"), lbls, cur, w -> {
            ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_TRANSIT_VOICE_MODE, w);
            recreate();
        });
    }

    private void showAudioChannelDialog() {
        int[] vals = { MapsAudioRouting.CHANNEL_AUTO_BYD, MapsAudioRouting.CHANNEL_ALARM,
                MapsAudioRouting.CHANNEL_NOTIFICATION, MapsAudioRouting.CHANNEL_VOICE_CALL, MapsAudioRouting.CHANNEL_STOCK };
        String[] lbls = { audioChannelLabel(vals[0]), audioChannelLabel(vals[1]),
                audioChannelLabel(vals[2]), audioChannelLabel(vals[3]), audioChannelLabel(vals[4]) };
        int cur = 0;
        for (int i = 0; i < vals.length; i++) if (vals[i] == ZaxorMapsPrefs.NAV_AUDIO_CHANNEL) cur = i;
        showSingleChoiceDialog(t("Kênh âm thanh dẫn đường", "Navigation Audio Channel"), lbls, cur, w -> {
            ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_NAV_AUDIO_CHANNEL, vals[w]);
            recreate();
        });
    }

    private String virtualLocationLabel() {
        int m = MapsVirtualLocation.clampMode(ZaxorMapsPrefs.VIRTUAL_LOC_MODE);
        if (m == MapsVirtualLocation.MODE_PRIVACY_JITTER) {
            return t("Làm nhiễu tọa độ (±" + ZaxorMapsPrefs.VIRTUAL_LOC_JITTER_M + "m)",
                    "Privacy Jitter (±" + ZaxorMapsPrefs.VIRTUAL_LOC_JITTER_M + "m)");
        }
        if (m == MapsVirtualLocation.MODE_TELEPORT) {
            return t("Tọa độ ảo cố định (" + ZaxorMapsPrefs.VIRTUAL_LOC_COORDS + ")",
                    "Teleport Pin (" + ZaxorMapsPrefs.VIRTUAL_LOC_COORDS + ")");
        }
        return t("Tắt (Dùng GPS thật)", "Off (Real GPS)");
    }

    private void showVirtualLocationDialog() {
        String[] lbls = {
            t("Tắt (Dùng GPS thật)", "Off (Real GPS)"),
            t("Làm nhiễu bảo mật (±" + ZaxorMapsPrefs.VIRTUAL_LOC_JITTER_M + "m)", "Privacy Jitter (±" + ZaxorMapsPrefs.VIRTUAL_LOC_JITTER_M + "m)"),
            t("Ghim tọa độ ảo (Teleport Pin)", "Teleport Pin (Custom Lat, Lng)"),
        };
        showSingleChoiceDialog(t("GPS Ảo & Làm nhiễu tọa độ", "Virtual GPS & Privacy Jitter"), lbls,
                MapsVirtualLocation.clampMode(ZaxorMapsPrefs.VIRTUAL_LOC_MODE), w -> {
                    if (w == MapsVirtualLocation.MODE_TELEPORT) {
                        EditText et = new EditText(this);
                        et.setText(ZaxorMapsPrefs.VIRTUAL_LOC_COORDS);
                        et.setHint("21.028511, 105.854165");
                        AlertDialog pinDlg = new AlertDialog.Builder(this)
                                .setTitle(t("Nhập tọa độ GPS ảo (lat, lng)", "Enter Virtual GPS Pin (lat, lng)"))
                                .setView(et)
                                .setPositiveButton(t("Lưu", "Save"), (d2, b2) -> {
                                    String raw = et.getText().toString().trim();
                                    if (MapsVirtualLocation.parseCoordinates(raw) == null) {
                                        Toast.makeText(this, t("Tọa độ không hợp lệ!", "Invalid lat, lng coordinates!"), Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    ZaxorMapsPrefs.setString(this, ZaxorMapsPrefs.KEY_VIRTUAL_LOC_COORDS, raw);
                                    ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_VIRTUAL_LOC_MODE, MapsVirtualLocation.MODE_TELEPORT);
                                    recreate();
                                })
                                .setNegativeButton(t("Hủy", "Cancel"), null)
                                .create();
                        MapsWindowSecurity.secureDialog(this, pinDlg);
                        pinDlg.show();
                    } else {
                        ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_VIRTUAL_LOC_MODE, w);
                        recreate();
                    }
                });
    }

    private String privacyShieldLabel(int mode) {
        switch (MapsPrivacyShield.clampMode(mode)) {
            case MapsPrivacyShield.MODE_RECENTS_ONLY: return t("Che màn hình Đa nhiệm (Recents Only)", "Blank Recents Preview Only");
            case MapsPrivacyShield.MODE_FULL_SHIELD: return t("Khiên toàn diện (Chặn chụp màn hình + Recents)", "Full Shield (Block Screenshots + Recents)");
            default: return t("Tắt (Mặc định)", "Off (Stock)");
        }
    }

    private void showPrivacyShieldDialog() {
        String[] lbls = {
            privacyShieldLabel(MapsPrivacyShield.MODE_OFF),
            privacyShieldLabel(MapsPrivacyShield.MODE_RECENTS_ONLY),
            privacyShieldLabel(MapsPrivacyShield.MODE_FULL_SHIELD),
        };
        showSingleChoiceDialog(t("Khiên Bảo mật Màn hình", "Recents & Screenshot Privacy Shield"), lbls,
                MapsPrivacyShield.clampMode(ZaxorMapsPrefs.PRIVACY_SHIELD_MODE), w -> {
                    ZaxorMapsPrefs.setInt(this, ZaxorMapsPrefs.KEY_PRIVACY_SHIELD_MODE, w);
                    recreate();
                });
    }

    private void showBackupAndResetDialog() {
        String[] labels = {
            t("Xuất tệp cài đặt ra SAF JSON (.json)", "Export Settings to SAF JSON (.json)"),
            t("Khôi phục cài đặt từ tệp SAF JSON", "Import Settings from SAF JSON File"),
            t("Sao chép JSON cài đặt vào Clipboard", "Copy Settings JSON to Clipboard"),
            t("Dán JSON khôi phục từ Clipboard", "Paste / Import Settings JSON"),
            t("Đặt lại tất cả về mặc định an toàn", "Reset All Settings to Safe Defaults"),
        };
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(t("Sao lưu & Khôi phục Maps Aurora", "Maps Aurora Backup & Restore"))
                .setItems(labels, (d, which) -> {
                    if (which == 0) ZaxorDiagnosticsDialog.launchSafExportSettings(this);
                    else if (which == 1) ZaxorDiagnosticsDialog.launchSafImportSettings(this);
                    else if (which == 2) ZaxorDiagnosticsDialog.exportSettings(this);
                    else if (which == 3) ZaxorDiagnosticsDialog.showImportDialog(this, this::recreate);
                    else if (which == 4) ZaxorDiagnosticsDialog.confirmReset(this, this::recreate);
                })
                .setNegativeButton(t("Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(this, dlg);
        dlg.show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
