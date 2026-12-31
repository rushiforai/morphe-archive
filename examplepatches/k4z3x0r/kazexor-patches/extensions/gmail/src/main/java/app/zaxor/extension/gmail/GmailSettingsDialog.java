/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSettingsDialog.java
// Java / Android API 26+ / Aurora v7.0 Control Hub for Gmail X0R

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraControlHub;
import app.zaxor.aurora.AuroraCrashFlightRecorder;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraProfileBackup;
import app.zaxor.aurora.AuroraSafeMode;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class GmailSettingsDialog {

    private static final int ACCENT_GMAIL_RED = Color.parseColor("#EA4335");
    private static final int ACCENT_GMAIL_BLUE = Color.parseColor("#4285F4");
    private static final int ACCENT_GMAIL_AMBER = Color.parseColor("#FBBC05");

    private GmailSettingsDialog() {
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        AuroraControlHub.show(activity, new Host(activity), onDismiss);
    }

    private static AuroraTokens.BrandSpec brandSpec(Activity host) {
        return new AuroraTokens.BrandSpec(
                "Gmail X0R",
                AuroraI18n.localize("Aurora v7.0 Control Hub", "Trung tâm điều khiển Aurora v7.0"),
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_GMAIL_RED,
                ACCENT_GMAIL_BLUE,
                ACCENT_GMAIL_AMBER,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora v7.0 Control Hub (Adaptive Theme Studio, Offline Global Localization, RTL & Support Center)",
                        "19 verified non-root patches for Gmail (com.google.android.gm): Ad/Upsell/AI/Telemetry removal, Remote Image & Link Tracker protection, Account Switcher Visibility, Hide Meet & Chat tabs, Mark as Read notification action, Pure Black & Extra Compact UI, MicroG-RE side-by-side sync/push, Biometric App Lock & External Link Guard",
                        "Strict Security Policy: Play Protect / integrity certification checks remain completely untouched (zero bypasses)",
                        "GPL-3.0 credits: https://github.com/bearinmindcat/morphe-patches, https://github.com/Mlkem/Morphe & K4Z3X0R/kazexor-patches"
                }
        );
    }

    private static final class Host extends AuroraControlHub.Host {
        private final Activity activity;

        Host(Activity activity) {
            this.activity = activity;
        }

        @Override
        public AuroraTokens.BrandSpec brand() {
            return brandSpec(activity);
        }

        @Override
        public List<AuroraControlHub.Section> sections() {
            List<AuroraControlHub.Section> sections = new ArrayList<>();
            for (GmailPatchFeature.Category cat : GmailPatchFeature.Category.values()) {
                List<AuroraControlHub.Feature> features = new ArrayList<>();
                for (GmailPatchFeature f : GmailPatchFeature.values()) {
                    if (f.category != cat) continue;
                    if (!GmailSettings.isApplied(f) && GmailSettings.getAppliedCount() > 0) continue;
                    features.add(new AuroraControlHub.Feature(
                            f.featureId,
                            AuroraI18n.localize(f.titleEn, f.titleVi),
                            AuroraI18n.localize(f.descEn, f.descVi),
                            f
                    ));
                }
                if (!features.isEmpty()) {
                    sections.add(new AuroraControlHub.Section(
                            cat.name(),
                            AuroraI18n.localize(cat.en, cat.vi),
                            features
                    ));
                }
            }
            return sections;
        }

        @Override
        public boolean isEnabled(AuroraControlHub.Feature feature) {
            return GmailSettings.isFeatureToggledOn((GmailPatchFeature) feature.tag());
        }

        @Override
        public boolean setEnabled(AuroraControlHub.Feature feature, boolean enabled, Runnable rebuild) {
            GmailPatchFeature f = (GmailPatchFeature) feature.tag();
            GmailSettings.setFeatureEnabled(f, enabled);
            GmailRuntime.refreshActiveWindow();
            return true;
        }

        @Override
        public boolean matches(AuroraControlHub.Feature feature, String query) {
            if (query == null || query.isEmpty()) return true;
            String q = query.toLowerCase(Locale.ROOT);
            GmailPatchFeature f = (GmailPatchFeature) feature.tag();
            return f.titleEn.toLowerCase(Locale.ROOT).contains(q)
                    || f.titleVi.toLowerCase(Locale.ROOT).contains(q)
                    || f.descEn.toLowerCase(Locale.ROOT).contains(q)
                    || f.descVi.toLowerCase(Locale.ROOT).contains(q)
                    || f.featureId.toLowerCase(Locale.ROOT).contains(q);
        }

        @Override
        public boolean isPaused() {
            return GmailSettings.isMasterPaused();
        }

        @Override
        public void setPaused(boolean paused, Runnable rebuild) {
            GmailSettings.setMasterPaused(paused);
            GmailRuntime.refreshActiveWindow();
        }

        @Override
        public void setAllEnabled(boolean enabled) {
            for (GmailPatchFeature f : GmailPatchFeature.values()) {
                GmailSettings.setFeatureEnabled(f, enabled);
            }
            GmailRuntime.refreshActiveWindow();
        }

        @Override
        public List<AuroraControlHub.Studio> studios(AuroraTokens.AuroraPalette p, Runnable rebuild) {
            List<AuroraControlHub.Studio> list = new ArrayList<>();
            list.add(new AuroraControlHub.Studio(
                    false, true, AuroraGraphics.Icon.BOLT, ACCENT_GMAIL_RED,
                    AuroraI18n.localize("Quick Profiles", "Hồ sơ nhanh"),
                    AuroraI18n.localize("1-tap inbox & privacy presets", "Cài nhanh cấu hình hộp thư"),
                    () -> showProfilesDialog(activity, rebuild)
            ));
            list.add(new AuroraControlHub.Studio(
                    false, true, AuroraGraphics.Icon.EYE, ACCENT_GMAIL_BLUE,
                    AuroraI18n.localize("Display Comfort", "Dịu mắt OLED"),
                    AuroraI18n.localize("Dimmer, keep awake & 120Hz", "Lọc sáng, giữ sáng & 120Hz"),
                    () -> showDisplayDialog(activity, rebuild)
            ));
            list.add(new AuroraControlHub.Studio(
                    false, false, AuroraGraphics.Icon.LOCK, ACCENT_GMAIL_AMBER,
                    AuroraI18n.localize("App Lock Grace", "Thời gian chờ khóa"),
                    AuroraI18n.localize("Configure biometric grace timer", "Đặt thời gian chờ khóa lại"),
                    () -> showAppLockGraceDialog(activity, rebuild)
            ));
            list.add(new AuroraControlHub.Studio(
                    true, true, AuroraGraphics.Icon.RESET, 0xFF34A853,
                    AuroraI18n.localize("JSON Backup & SAF", "Sao lưu JSON & SAF"),
                    AuroraI18n.localize("Export or import Gmail X0R config", "Xuất/nhập cấu hình Gmail X0R"),
                    () -> showBackupDialog(activity)
            ));
            return list;
        }

        @Override
        public Runnable inlineAction(AuroraControlHub.Feature feature, Runnable rebuild) {
            GmailPatchFeature f = (GmailPatchFeature) feature.tag();
            if (f == GmailPatchFeature.BIOMETRIC_APP_LOCK) {
                return () -> showAppLockGraceDialog(activity, rebuild);
            }
            if (f == GmailPatchFeature.DISPLAY_COMFORT) {
                return () -> showDisplayDialog(activity, rebuild);
            }
            return null;
        }

        @Override
        public void registerIntegrations() {
            AuroraTokens.BrandSpec brand = brand();
            AuroraCrashFlightRecorder.registerIsolator(brand.appName, (ctx, featureId) -> {
                for (GmailPatchFeature f : GmailPatchFeature.values()) {
                    if (f.featureId.equals(featureId)
                            && (GmailSettings.isApplied(f) || GmailSettings.getAppliedCount() == 0)) {
                        GmailSettings.setFeatureEnabled(f, false);
                        return true;
                    }
                }
                return false;
            });
            AuroraSafeMode.registerAppHandler(brand.appName, (ctx, safe) -> {
                GmailSettings.setMasterPaused(safe);
                GmailRuntime.refreshActiveWindow();
            });
            AuroraProfileBackup.registerAppAdapter(brand.appName, new AuroraProfileBackup.AppProfileAdapter() {
                @Override
                public Map<String, Object> exportNonSensitivePrefs(Context ctx) {
                    return Collections.singletonMap("gmail_profile_json", GmailSettings.exportJson());
                }

                @Override
                public int importNonSensitivePrefs(Context ctx, Map<String, Object> entries) {
                    if (entries == null || entries.isEmpty()) return 0;
                    Object raw = entries.get("gmail_profile_json");
                    if (raw == null) return 0;
                    boolean ok = GmailSettings.importJson(String.valueOf(raw));
                    if (ok) {
                        if (activity != null) {
                            activity.runOnUiThread(GmailRuntime::refreshActiveWindow);
                        }
                        return 1;
                    }
                    return 0;
                }
            });
        }

        @Override
        public void onWindow(Dialog dialog) {
            GmailWindowController.applyToActivity(activity);
        }
    }

    private static void showAppLockGraceDialog(Activity host, Runnable rebuild) {
        final int[] presets = {0, 30, 60, 180, 300};
        String[] labels = {
                AuroraI18n.localize("Immediately (0s)", "Khóa ngay lập tức (0 giây)"),
                AuroraI18n.localize("30 seconds", "30 giây"),
                AuroraI18n.localize("1 minute (Recommended)", "1 phút (Khuyên dùng)"),
                AuroraI18n.localize("3 minutes", "3 phút"),
                AuroraI18n.localize("5 minutes", "5 phút")
        };
        new AlertDialog.Builder(host)
                .setTitle(AuroraI18n.localize("App Lock Grace Period", "Thời gian chờ khóa ứng dụng"))
                .setItems(labels, (d, which) -> {
                    GmailSettings.setLockGraceSeconds(presets[which]);
                    if (rebuild != null) rebuild.run();
                })
                .setNegativeButton(AuroraI18n.localize("Cancel", "Hủy"), null)
                .show();
    }

    private static void showProfilesDialog(Activity host, Runnable rebuild) {
        GmailSettings.QuickProfile[] vals = GmailSettings.QuickProfile.values();
        String[] labels = new String[vals.length + (GmailSettings.canUndoProfile() ? 1 : 0)];
        for (int i = 0; i < vals.length; i++) {
            labels[i] = AuroraI18n.localize(vals[i].en, vals[i].vi);
        }
        if (GmailSettings.canUndoProfile()) {
            labels[vals.length] = AuroraI18n.localize("Undo Last Profile", "Hoàn tác hồ sơ vừa chọn");
        }
        new AlertDialog.Builder(host)
                .setTitle(AuroraI18n.localize("Quick Profiles", "Hồ sơ nhanh"))
                .setItems(labels, (d, which) -> {
                    if (which < vals.length) {
                        GmailSettings.applyProfile(vals[which]);
                    } else {
                        GmailSettings.undoLastProfile();
                    }
                    GmailRuntime.refreshActiveWindow();
                    if (rebuild != null) rebuild.run();
                })
                .setNegativeButton(AuroraI18n.localize("Cancel", "Hủy"), null)
                .show();
    }

    private static void showDisplayDialog(Activity host, Runnable rebuild) {
        float d = host.getResources().getDisplayMetrics().density;
        int padH = Math.round(18 * d);
        int padV = Math.round(12 * d);
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(padH, padV, padH, Math.round(8 * d));

        final TextView pctLbl = new TextView(host);
        pctLbl.setText(AuroraI18n.localize("OLED Dimmer: ", "Lọc ánh sáng OLED: ") + GmailSettings.getDimmerLevel() + "%");
        box.addView(pctLbl);

        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(GmailSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int p, boolean u) {
                pctLbl.setText(AuroraI18n.localize("OLED Dimmer: ", "Lọc ánh sáng OLED: ") + p + "%");
                if (u) {
                    GmailSettings.setDimmerLevel(p);
                    GmailRuntime.refreshActiveWindow();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        box.addView(sb);

        CheckBox warm = new CheckBox(host);
        warm.setText(AuroraI18n.localize("Warm amber tint", "Tông hổ phách dịu mắt"));
        warm.setChecked(GmailSettings.isDimmerWarm());
        warm.setOnCheckedChangeListener((b, c) -> {
            GmailSettings.setDimmerWarm(c);
            GmailRuntime.refreshActiveWindow();
        });
        box.addView(warm);

        CheckBox awake = new CheckBox(host);
        awake.setText(AuroraI18n.localize("Keep screen awake", "Giữ màn hình luôn sáng"));
        awake.setChecked(GmailSettings.isKeepAwakeEnabled());
        awake.setOnCheckedChangeListener((b, c) -> {
            GmailSettings.setKeepAwakeEnabled(c);
            GmailRuntime.refreshActiveWindow();
        });
        box.addView(awake);

        CheckBox rr = new CheckBox(host);
        rr.setText(AuroraI18n.localize("Prefer max refresh rate (120Hz+)", "Ưu tiên tần số quét tối đa (120Hz+)"));
        rr.setChecked(GmailSettings.isMaxRefreshEnabled());
        rr.setOnCheckedChangeListener((b, c) -> {
            GmailSettings.setMaxRefreshEnabled(c);
            GmailRuntime.refreshActiveWindow();
        });
        box.addView(rr);

        new AlertDialog.Builder(host)
                .setTitle(AuroraI18n.localize("Display Comfort & Refresh Rate", "Dịu mắt OLED & Tần số quét"))
                .setView(box)
                .setPositiveButton(AuroraI18n.localize("Done", "Xong"), (dlg, w) -> {
                    if (rebuild != null) rebuild.run();
                })
                .show();
    }

    private static void showBackupDialog(Activity host) {
        String[] opts = {
                AuroraI18n.localize("Copy JSON to clipboard", "Chép JSON vào bộ nhớ tạm"),
                AuroraI18n.localize("Export JSON to file (SAF)", "Xuất tệp JSON (SAF)"),
                AuroraI18n.localize("Import JSON from file (SAF)", "Nhập tệp JSON (SAF)")
        };
        new AlertDialog.Builder(host)
                .setTitle(AuroraI18n.localize("JSON Backup & Restore", "Sao lưu & Khôi phục JSON"))
                .setItems(opts, (d, which) -> {
                    if (which == 0) {
                        GmailRuntime.copySensitiveToClipboard(host, "Gmail X0R Backup", GmailSettings.exportJson());
                        Toast.makeText(host, AuroraI18n.localize("Copied JSON backup", "Đã chép bản sao lưu JSON"), Toast.LENGTH_SHORT).show();
                    } else if (which == 1 && host instanceof GmailSettingsActivity) {
                        ((GmailSettingsActivity) host).launchSafExportJson();
                    } else if (which == 2 && host instanceof GmailSettingsActivity) {
                        ((GmailSettingsActivity) host).launchSafImportJson();
                    }
                })
                .setNegativeButton(AuroraI18n.localize("Cancel", "Hủy"), null)
                .show();
    }
}
