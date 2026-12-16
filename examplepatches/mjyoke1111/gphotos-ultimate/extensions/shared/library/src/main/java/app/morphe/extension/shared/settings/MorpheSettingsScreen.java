package app.morphe.extension.shared.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

import app.morphe.extension.gphotos.usbscanner.UsbScannerActivity;
import app.morphe.extension.gphotos.usbscanner.UsbScannerConfig;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.DiagnosticsDialog;
import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.patches.FloatingTabBarHelper;
import app.morphe.extension.shared.patches.LocalCreationDownloader;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhotosModelSeeder;
import app.morphe.extension.shared.patches.PhotosOnlyBackupFilter;
import app.morphe.extension.shared.patches.PhotosTimelineFilter;
import app.morphe.extension.shared.patches.backup.health.BackupHealth;
import app.morphe.extension.shared.patches.backup.health.BackupHealthScreen;
import app.morphe.extension.shared.patches.backup.health.QuotaLedgerScreen;
import app.morphe.extension.shared.patches.comfort.ComfortCleanup;
import app.morphe.extension.shared.patches.comfort.ComfortCleanupScreen;
import app.morphe.extension.shared.patches.developer.FlagSnapshotManager;
import app.morphe.extension.shared.patches.developer.FlagSnapshotScreen;
import app.morphe.extension.shared.patches.library.LibraryPowerManager;
import app.morphe.extension.shared.patches.library.LibraryPowerScreen;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkManager;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkScreen;
import app.morphe.extension.shared.patches.privacy.PrivacyShieldHelper;
import app.morphe.extension.shared.patches.privacy.SharePrivacyHook;
import app.morphe.extension.shared.patches.storage.StorageRescueManager;
import app.morphe.extension.shared.patches.storage.StorageRescueScreen;
import app.morphe.extension.shared.patches.toolkit.NativeToolkitDialog;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.BoolCallback;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Full-screen Material 3 Settings hub for GPhotos Ultimate / Morphe Google Photos.
 */
public final class MorpheSettingsScreen {

    private static final String MORPHE_VERSION = "v" + app.morphe.extension.shared.Utils.getPatchesReleaseVersion();
    private static final String GITHUB_URL = "https://github.com/mjyoke1111/gphotos-ultimate";

    private interface StringConsumer { void accept(String value); }

    private MorpheSettingsScreen() {}

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            try {
                Theme theme = Theme.get(activity);
                Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar_Fullscreen);
                dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
                MorpheUiPrimitives.applyWindowChrome(dialog.getWindow(), theme);
                dialog.setContentView(createRootView(activity, dialog::dismiss, true));
                dialog.show();
            } catch (Throwable t) {
                Logger.printException(() -> "Error showing MorpheSettingsScreen", t);
                Toast.makeText(activity, "Error opening Morphe Settings: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    public static View createRootView(Activity activity, Runnable onBack) {
        return createRootView(activity, onBack, false);
    }

    public static View createRootView(Activity activity, Runnable onBack, boolean isDialog) {
        float d = activity.getResources().getDisplayMetrics().density;
        Theme theme = Theme.get(activity);

        LinearLayout root = MorpheUiPrimitives.col(activity);
        root.setBackgroundColor(theme.surface);
        root.setLayoutParams(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top App Bar
        int tbPadH = MorpheUiPrimitives.dp(d, 12), tbPadV = MorpheUiPrimitives.dp(d, 10);
        LinearLayout topBar = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(activity), tbPadH, tbPadV);

        Drawable backDrawable = resolveIcon(activity, "quantum_gm_ic_arrow_back_vd_theme_24", MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
        View btnBack = MorpheUiPrimitives.createHeaderIconButton(activity, backDrawable, d, theme, "Navigate back", onBack);
        topBar.addView(btnBack, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(MorpheUiPrimitives.dp(d, 44), MorpheUiPrimitives.dp(d, 44)),
                0, 0, MorpheUiPrimitives.dp(d, 8), 0));

        TextView tvTitle = MorpheUiPrimitives.mediumTv(activity, "Morphe Settings", 19f, theme.textPrimary);
        topBar.addView(tvTitle, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int chipBg = theme.isDark ? 0x224CDAC6 : 0x18006A60;
        TextView tvVer = MorpheUiPrimitives.pad(MorpheUiPrimitives.mediumTv(activity, MORPHE_VERSION, 11f, theme.primary),
                MorpheUiPrimitives.dp(d, 10), MorpheUiPrimitives.dp(d, 4.5f));
        tvVer.setBackground(MorpheUiPrimitives.roundedDrawable(chipBg, 11 * d));
        topBar.addView(tvVer);
        root.addView(topBar);
        MorpheUiPrimitives.addDivider(activity, root, d, theme, 0, 0);

        // Scrollable Body
        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(MorpheUiPrimitives.dp(d, 14));

        int padH = MorpheUiPrimitives.dp(d, 16);
        LinearLayout content = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                padH, MorpheUiPrimitives.dp(d, 14), padH, MorpheUiPrimitives.dp(d, 28));
        scroll.addView(content);
        root.addView(scroll);

        // 1. Overview Banner Card
        LinearLayout overview = MorpheUiPrimitives.pad(createCardContainer(activity, d, theme), MorpheUiPrimitives.dp(d, 16), MorpheUiPrimitives.dp(d, 16));
        LinearLayout ovHeader = MorpheUiPrimitives.row(activity);
        Drawable tuneIcon = resolveIcon(activity, "quantum_gm_ic_tune_vd_theme_24", MaterialVectorDrawable.TYPE_TUNE, theme.onPrimaryContainer);
        ovHeader.addView(MorpheUiPrimitives.iconWell(activity, d, tuneIcon, theme.primaryContainer, 12f, 40, 22),
                MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(MorpheUiPrimitives.dp(d, 40), MorpheUiPrimitives.dp(d, 40)),
                        0, 0, MorpheUiPrimitives.dp(d, 14), 0));

        int activeOverrides = countActiveOverrides(PhenotypeFlagManager.getPrefs(activity));
        LinearLayout ovText = MorpheUiPrimitives.col(activity);
        ovText.addView(MorpheUiPrimitives.mediumTv(activity, "Morphe Enhancements", 16f, theme.textPrimary));
        ovText.addView(MorpheUiPrimitives.tv(activity, activeOverrides > 0
                ? activeOverrides + " active feature overrides • All systems active"
                : "Stock mode • Recommended presets available", 12.5f, theme.textSecondary, false));
        ovHeader.addView(ovText, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        overview.addView(ovHeader);

        HorizontalScrollView chipsScroll = new HorizontalScrollView(activity);
        chipsScroll.setHorizontalScrollBarEnabled(false);
        chipsScroll.setHorizontalFadingEdgeEnabled(true);
        chipsScroll.setFadingEdgeLength(MorpheUiPrimitives.dp(d, 24));
        chipsScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout chipsRow = MorpheUiPrimitives.row(activity);
        chipsRow.addView(createMiniChip(activity, d, theme, chipBg, "Backup: " + DeviceSpoofHelper.getProfileChipName()));
        final TextView speedChip = createMiniChip(activity, d, theme, chipBg, FullSpeedNetworkManager.getChipLabel(activity));
        chipsRow.addView(speedChip);
        chipsRow.addView(createMiniChip(activity, d, theme, chipBg, "Bar: " + FloatingTabBarHelper.getModeChipName(activity)));
        chipsRow.addView(createMiniChip(activity, d, theme, chipBg, "Flags: " + activeOverrides + " active"));
        chipsRow.addView(createMiniChip(activity, d, theme, chipBg, "Toolkit: Ready"));
        chipsRow.addView(createMiniChip(activity, d, theme, chipBg, "On-Device AI: OK"));
        chipsScroll.addView(chipsRow);
        overview.addView(chipsScroll, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 12), 0, 0));
        content.addView(overview);

        // 1.5 Backup & Storage
        LinearLayout backupGroup = startSection(activity, content, d, theme, "Backup & Storage");
        addPrefRow(activity, backupGroup, d, theme, "quantum_gm_ic_backup_vd_theme_24", MaterialVectorDrawable.TYPE_SYNC,
                "Backup Storage Profile", DeviceSpoofHelper.getProfileDisplayName(), theme.primary,
                () -> showBackupProfileDialog(activity, theme));
        addSectionDivider(activity, backupGroup, d, theme);
        addSwitchRow(activity, backupGroup, d, theme, "quantum_gm_ic_image_vd_theme_24", MaterialVectorDrawable.TYPE_PHOTO,
                "Upload photos only", "Automatic backup uploads photos but skips videos",
                PhotosOnlyBackupFilter.isEnabled(), c -> {
                    PhotosOnlyBackupFilter.setEnabled(activity, c);
                    Toast.makeText(activity, c
                            ? "Upload photos only: ON — videos will not be backed up automatically"
                            : "Upload photos only: OFF — videos will back up again", Toast.LENGTH_SHORT).show();
                });

        // 1.55 Network & Transfer Speed
        if (FullSpeedNetworkManager.isPatchIncluded()) {
            LinearLayout speedGroup = startSection(activity, content, d, theme, "Network & Transfer Speed");
            TextView[] speedSubRef = new TextView[1];
            Switch[] speedSwRef = new Switch[1];
            boolean[] suppressCb = {false};

            speedSwRef[0] = addSwitchRow(activity, speedGroup, d, theme,
                    "quantum_gm_ic_cloud_upload_vd_theme_24", MaterialVectorDrawable.TYPE_SYNC,
                    "Full-Speed Background Network",
                    "Prevents Android background throttling so uploads & downloads stay fast when unfocused",
                    FullSpeedNetworkManager.isEnabled(activity), c -> {
                        if (suppressCb[0]) return;
                        FullSpeedNetworkManager.setEnabled(activity, c);
                        speedChip.setText(FullSpeedNetworkManager.getChipLabel(activity));
                        if (speedSubRef[0] != null) speedSubRef[0].setText(FullSpeedNetworkManager.getScheduleSummary(activity));
                        Toast.makeText(activity, c
                                ? "Full-Speed Background Network: ON (" + FullSpeedNetworkManager.getScheduleSummary(activity) + ")"
                                : "Full-Speed Background Network: OFF (stock Android throttling)", Toast.LENGTH_SHORT).show();
                    });
            addSectionDivider(activity, speedGroup, d, theme);
            speedSubRef[0] = addPrefRow(activity, speedGroup, d, theme,
                    "quantum_gm_ic_schedule_vd_theme_24", MaterialVectorDrawable.TYPE_TUNE,
                    "Speed Schedule & Guards", FullSpeedNetworkManager.getScheduleSummary(activity), theme.primary,
                    () -> FullSpeedNetworkScreen.showConfigDialog(activity, theme, () -> {
                        speedChip.setText(FullSpeedNetworkManager.getChipLabel(activity));
                        if (speedSubRef[0] != null) speedSubRef[0].setText(FullSpeedNetworkManager.getScheduleSummary(activity));
                        if (speedSwRef[0] != null) {
                            suppressCb[0] = true;
                            speedSwRef[0].setChecked(FullSpeedNetworkManager.isEnabled(activity));
                            suppressCb[0] = false;
                        }
                    }));
        }

        // 1.6 Backup Health
        if (BackupHealth.isPatchIncluded()) {
            LinearLayout healthGroup = startSection(activity, content, d, theme, "Backup Health");
            addSwitchRow(activity, healthGroup, d, theme, "quantum_gm_ic_diagnostics_vd_theme_24", MaterialVectorDrawable.TYPE_DIAGNOSTICS,
                    "Backup Health", "Diagnostics for failed uploads and local pipeline ledger — stock while off",
                    BackupHealth.isEnabled(activity), c -> {
                        BackupHealth.setEnabled(activity, c);
                        Toast.makeText(activity, c ? "Backup Health: ON — pipeline ledger and error console active" : "Backup Health: OFF", Toast.LENGTH_SHORT).show();
                    });
            addSectionDivider(activity, healthGroup, d, theme);
            addPrefRow(activity, healthGroup, d, theme, "quantum_gm_ic_bug_report_vd_theme_24", MaterialVectorDrawable.TYPE_LOGS,
                    "Backup errors",
                    BackupHealth.isEnabled(activity) ? BackupHealth.failureCount() + " entries this session — review and copy"
                            : "Turn on Backup Health to review failed-upload reports",
                    theme.primary, () -> {
                        if (!BackupHealth.isEnabled(activity)) { Toast.makeText(activity, "Turn on Backup Health first", Toast.LENGTH_SHORT).show(); return; }
                        BackupHealthScreen.showConsole(activity, theme);
                    });
            addSectionDivider(activity, healthGroup, d, theme);
            addPrefRow(activity, healthGroup, d, theme, "quantum_gm_ic_verified_vd_theme_24", MaterialVectorDrawable.TYPE_CHECK,
                    "Pipeline & Storage Ledger", "Verify spoofed profile, GmsCore binding, local/cloud counts, and Doze status",
                    theme.primary, () -> QuotaLedgerScreen.showLedgerAndSelfCheck(activity, theme));
        }

        // 1.62 Storage Rescue
        if (StorageRescueManager.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Storage Rescue");
            TextView[] subRef = new TextView[1];
            subRef[0] = addPrefRow(activity, g, d, theme, "quantum_gm_ic_sd_storage_vd_theme_24", MaterialVectorDrawable.TYPE_ARCHIVE,
                    "Storage Rescue Planner", StorageRescueManager.getSummary(activity) + " — dry-run quota & verified space audit",
                    theme.primary, () -> StorageRescueScreen.showRescueDialog(activity, theme, () -> {
                        if (subRef[0] != null) subRef[0].setText(StorageRescueManager.getSummary(activity) + " — dry-run quota & verified space audit");
                    }));
        }

        // 1.65 Comfort & Cleanup
        if (ComfortCleanup.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Comfort & Cleanup");
            TextView[] subRef = new TextView[1];
            subRef[0] = addPrefRow(activity, g, d, theme, "quantum_gm_ic_auto_awesome_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                    "Quiet Google Photos", ComfortCleanup.getSummary(activity) + " — tap to configure declutter filters",
                    theme.primary, () -> ComfortCleanupScreen.showDeclutterDialog(activity, theme, () -> {
                        if (subRef[0] != null) subRef[0].setText(ComfortCleanup.getSummary(activity) + " — tap to configure declutter filters");
                    }));
        }

        // 1.7 Timeline & Photos View
        if (PhotosTimelineFilter.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Timeline & Photos View");
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_folder_vd_theme_24", MaterialVectorDrawable.TYPE_GRID,
                    "Customize timeline folders", "Choose device folders (Camera, Screenshots, etc.) to show on your main Photos timeline",
                    theme.primary, () -> PhotosTimelineFilter.showFolderPickerDialog(activity, theme));
            if (UsbScannerConfig.isPatchIncluded()) {
                addSectionDivider(activity, g, d, theme);
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_folder_vd_theme_24", MaterialVectorDrawable.TYPE_FOLDER,
                        "USB & External Storage Scanner", "Index USB OTG drives, SD cards & SAF folders (also lifts >200MB backup cap)",
                        theme.primary, () -> activity.startActivity(new Intent(activity, UsbScannerActivity.class)));
            }
        }

        // Privacy & Clean Share
        if (SharePrivacyHook.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Privacy & Clean Share");
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_link_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Strip tracking link params", "Removes utm_*, fbclid, gclid, si, igsh from shared URLs",
                    SharePrivacyHook.isLinkSanitizerEnabled(activity), c -> SharePrivacyHook.setLinkSanitizerEnabled(activity, c));
            addSectionDivider(activity, g, d, theme);
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_visibility_off_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Clean Share EXIF & GPS", "Strips GPS, camera EXIF, XMP, IPTC & Motion trailers on JPEG share",
                    SharePrivacyHook.isCleanShareExifEnabled(activity), c -> SharePrivacyHook.setCleanShareExifEnabled(activity, c));
            addSectionDivider(activity, g, d, theme);
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_lock_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Recents privacy shield (FLAG_SECURE)", "Blurs/hides Photos preview in Recents & screenshots",
                    PrivacyShieldHelper.isRecentsShieldEnabled(activity), c -> {
                        PrivacyShieldHelper.setRecentsShieldEnabled(activity, c);
                        PrivacyShieldHelper.syncWindowShield(activity);
                    });
            addSectionDivider(activity, g, d, theme);
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_fingerprint_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Biometric app lock", "Requires strong biometrics/PIN when opening Photos",
                    PrivacyShieldHelper.isAppLockEnabled(activity), c -> PrivacyShieldHelper.setAppLockEnabled(activity, c));
        }

        // 1.75 Library Power
        if (LibraryPowerManager.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Library Power");
            TextView[] subRef = new TextView[1];
            subRef[0] = addPrefRow(activity, g, d, theme, "quantum_gm_ic_collections_bookmark_vd_theme_24", MaterialVectorDrawable.TYPE_PHOTO,
                    "Smart Views & Date Audit", LibraryPowerManager.getSummary(activity), theme.primary,
                    () -> LibraryPowerScreen.showLibraryPowerDialog(activity, theme, () -> {
                        if (subRef[0] != null) subRef[0].setText(LibraryPowerManager.getSummary(activity));
                    }));
        }

        // Interface & Navigation
        if (FloatingTabBarHelper.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Interface & Navigation");
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_dock_to_bottom_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                    "Floating Menu Bar Style", FloatingTabBarHelper.getModeDisplayName(activity), theme.primary,
                    () -> showFloatingBarModeDialog(activity, onBack, theme));
        }

        // 2. Flags & Experiments
        if (PhenotypeFlagManager.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Flags & Experiments");
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_tune_vd_theme_24", MaterialVectorDrawable.TYPE_TUNE,
                    "In-App Flag Manager", "Search, filter, toggle experimental redesigns and feature flags", theme.primary,
                    () -> { if (isDialog && onBack != null) onBack.run(); PhenotypeFlagManager.showFlagManagerDialog(activity); });
            addSectionDivider(activity, g, d, theme);
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_auto_awesome_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                    "Curated Presets", "Apply recommended configurations (Ultra Pixel, Modern UI)", theme.primary,
                    () -> PhenotypeFlagManager.showCuratedPresetsDialog(activity, null));
            if (FlagSnapshotManager.isPatchIncluded()) {
                addSectionDivider(activity, g, d, theme);
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_history_vd_theme_24", MaterialVectorDrawable.TYPE_CLIPBOARD,
                        "Flag Snapshots & Diff", "Save, diff with risk labels, and roll back Phenotype flag experiments in one tap",
                        theme.primary, () -> FlagSnapshotScreen.showSnapshotsDialog(activity, theme));
            }
            addSectionDivider(activity, g, d, theme);
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_restore_vd_theme_24", MaterialVectorDrawable.TYPE_RESTART,
                    "Reset All Flag Overrides", "Clear custom phenotype flags and restore stock app defaults",
                    theme.isDark ? 0xFFFFB4AB : 0xFFBA1A1A, () -> showConfirm(activity, "Reset Flag Overrides?",
                            "All stored phenotype overrides will be cleared.\n\n• Reverts to clean stock Google Photos behavior.\n• You can reload recommended presets anytime.\n• Requires restarting Google Photos to take effect.",
                            "Reset", () -> PhenotypeFlagManager.resetAllFlags(activity, () -> {
                                Toast.makeText(activity, "Flag overrides reset! Force close Photos to apply.", Toast.LENGTH_LONG).show();
                                if (onBack != null) onBack.run();
                            })));
        }

        // 3. Toolkit & Media Management
        if (ToolkitBindings.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Toolkit & Media Management");
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_space_dashboard_vd_theme_24", MaterialVectorDrawable.TYPE_TOOLKIT,
                    "Launch Google Photos Toolkit", "Batch creation downloader, deduplication, and media filtering", theme.primary,
                    () -> { if (isDialog && onBack != null) onBack.run(); NativeToolkitDialog.show(activity); });
            addSectionDivider(activity, g, d, theme);
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_delete_vd_theme_24", MaterialVectorDrawable.TYPE_DELETE,
                    "Storage & Cache Cleaner", "Purge thumbnail memory cache and transient download artifacts", theme.primary, () -> {
                        NativeToolkitDialog.clearCache();
                        Toast.makeText(activity, "Morphe: Thumbnail and temporary cache cleared", Toast.LENGTH_SHORT).show();
                    });
        }

        // 4. On-Device AI & Models
        if (PhotosModelSeeder.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "On-Device AI & Models");
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_cloud_download_vd_theme_24", MaterialVectorDrawable.TYPE_DOWNLOAD,
                    "AI & ML Model Manager", "Inspect, seed and verify Gemini Nano, Magic Eraser, and segmentation assets",
                    theme.primary, () -> { if (isDialog && onBack != null) onBack.run(); PhotosModelSeeder.showModelManagerDialog(activity); });
        }

        // 5. Diagnostics & Logs
        LinearLayout diagGroup = startSection(activity, content, d, theme, "Diagnostics & Logs");
        addPrefRow(activity, diagGroup, d, theme, "quantum_gm_ic_notes_vd_theme_24", MaterialVectorDrawable.TYPE_LOGS,
                "Diagnostics Viewer & Session Logs", "Real-time logcat reader, phenotype dump, and system diagnostics",
                theme.primary, () -> { if (isDialog && onBack != null) onBack.run(); DiagnosticsDialog.show(activity); });

        // 6. Creations Registry
        LinearLayout regGroup = startSection(activity, content, d, theme, "Creations Registry");
        addPrefRow(activity, regGroup, d, theme, "quantum_gm_ic_auto_awesome_mosaic_vd_theme_24", MaterialVectorDrawable.TYPE_SYNC,
                "Clear MFY Creations Save Status", "Reset Made-For-You card tracking to restore and re-save cards in Create tab",
                theme.primary, () -> showConfirm(activity, "Reset MFY Save Status?",
                        "This resets the saved status of Made-For-You creation cards in the Create tab.\n\n• Your saved media in storage is NEVER deleted.\n• Saved creation cards will be restored to the carousel with 'Save' buttons active.",
                        "Reset MFY Status", () -> {
                            LocalCreationDownloader.clearMfySavedRegistry(activity);
                            Toast.makeText(activity, "Morphe: MFY creations save status reset", Toast.LENGTH_SHORT).show();
                        }));
        addSectionDivider(activity, regGroup, d, theme);
        addPrefRow(activity, regGroup, d, theme, "quantum_gm_ic_history_vd_theme_24", MaterialVectorDrawable.TYPE_RESTART,
                "Clear Story Creations Save Status", "Reset download tracking for Memories and Story highlight creations",
                theme.primary, () -> showConfirm(activity, "Reset Story Save Status?",
                        "This resets the saved status of Story and Memory highlight creations.\n\n• Your saved media in storage is NEVER deleted.\n• Story creations will show 'Save' buttons again and can be re-saved.",
                        "Reset Story Status", () -> {
                            LocalCreationDownloader.clearStorySavedRegistry(activity);
                            Toast.makeText(activity, "Morphe: Story creations save status reset", Toast.LENGTH_SHORT).show();
                        }));

        // 7. About Morphe
        LinearLayout aboutGroup = startSection(activity, content, d, theme, "About Morphe");
        addPrefRow(activity, aboutGroup, d, theme, "quantum_gm_ic_info_vd_theme_24", MaterialVectorDrawable.TYPE_TAG,
                "GPhotos Ultimate", MORPHE_VERSION + " • Based on Morphe Google Photos (GPL-3.0)", theme.primary, null);
        addSectionDivider(activity, aboutGroup, d, theme);
        addPrefRow(activity, aboutGroup, d, theme, "quantum_gm_ic_open_in_new_vd_theme_24", MaterialVectorDrawable.TYPE_SHARE,
                "GitHub Repository", "View source code, report issues, and download updates", theme.primary, () -> {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)));
                    } catch (Throwable t) {
                        Toast.makeText(activity, "Unable to open link: " + GITHUB_URL, Toast.LENGTH_SHORT).show();
                    }
                });

        // Edge-to-edge Window Insets (Android 10-17 safe)
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                int top = insets.getInsets(WindowInsets.Type.statusBars()).top;
                int bottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                topBar.setPadding(tbPadH, top + tbPadV, tbPadH, tbPadV);
                content.setPadding(padH, MorpheUiPrimitives.dp(d, 14), padH, bottom + MorpheUiPrimitives.dp(d, 24));
            } else {
                v.setPadding(0, 0, 0, insets.getSystemWindowInsetBottom());
            }
            return insets;
        });

        return root;
    }

    private static Drawable resolveIcon(Activity a, String name, int fallbackType, int color) {
        Drawable d = PhenotypeFlagManager.getStockDrawable(a, name, color);
        return d != null ? d : new MaterialVectorDrawable(fallbackType, color);
    }

    private static int countActiveOverrides(SharedPreferences prefs) {
        int count = 0;
        try {
            Map<String, ?> all = prefs.getAll();
            for (String k : all.keySet()) if (!k.startsWith("_")) count++;
        } catch (Throwable ignored) {}
        return count;
    }

    private static LinearLayout createCardContainer(Activity a, float d, Theme theme) {
        LinearLayout card = MorpheUiPrimitives.col(a);
        card.setLayoutParams(MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 12)));
        float r = 18 * d;
        card.setBackground(MorpheUiPrimitives.roundedDrawable(theme.surfaceContainer, r));
        MorpheUiPrimitives.clipToRoundedRect(card, r);
        return card;
    }

    private static LinearLayout startSection(Activity a, LinearLayout content, float d, Theme theme, String title) {
        MorpheUiPrimitives.addSectionHeader(a, content, d, theme, title);
        LinearLayout group = createCardContainer(a, d, theme);
        content.addView(group);
        return group;
    }

    private static void addSectionDivider(Activity a, LinearLayout group, float d, Theme theme) {
        MorpheUiPrimitives.addDivider(a, group, d, theme, 68, 16);
    }

    private static LinearLayout buildRowBase(Activity a, float d, Theme theme, String stockIcon, int fallbackType,
                                             int iconTint, String title, String subtitle, TextView[] subOut) {
        LinearLayout row = MorpheUiPrimitives.pad(MorpheUiPrimitives.row(a), MorpheUiPrimitives.dp(d, 16), MorpheUiPrimitives.dp(d, 12));
        row.setMinimumHeight(MorpheUiPrimitives.dp(d, 58));
        row.setLayoutParams(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(MorpheUiPrimitives.iconWell(a, d, resolveIcon(a, stockIcon, fallbackType, iconTint), theme.card, 11f, 38, 20),
                MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(MorpheUiPrimitives.dp(d, 38), MorpheUiPrimitives.dp(d, 38)),
                        0, 0, MorpheUiPrimitives.dp(d, 14), 0));
        LinearLayout tc = MorpheUiPrimitives.col(a);
        tc.addView(MorpheUiPrimitives.mediumTv(a, title, 15.5f, theme.textPrimary));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = MorpheUiPrimitives.tv(a, subtitle, 12.5f, theme.textSecondary, false);
            sub.setLineSpacing(0f, 1.15f);
            tc.addView(sub, MorpheUiPrimitives.margins(
                    MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                    0, MorpheUiPrimitives.dp(d, 2), 0, 0));
            if (subOut != null) subOut[0] = sub;
        }
        row.addView(tc, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private static TextView addPrefRow(Activity a, LinearLayout group, float d, Theme theme,
                                       String stockIcon, int fallbackType, String title, String subtitle,
                                       int iconTint, Runnable onClick) {
        TextView[] subRef = new TextView[1];
        LinearLayout row = buildRowBase(a, d, theme, stockIcon, fallbackType, iconTint, title, subtitle, subRef);
        if (onClick != null) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setBackground(MorpheUiPrimitives.ripplePillDrawable(Color.TRANSPARENT, theme.cardActive, Color.TRANSPARENT, 0, 0f));
            row.setOnClickListener(v -> onClick.run());
            ImageView chev = new ImageView(a);
            chev.setImageDrawable(resolveIcon(a, "quantum_gm_ic_keyboard_arrow_right_vd_theme_24", MaterialVectorDrawable.TYPE_CHEVRON_RIGHT, theme.textSecondary));
            int sz = MorpheUiPrimitives.dp(d, 20);
            row.addView(chev, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(sz, sz), MorpheUiPrimitives.dp(d, 8), 0, 0, 0));
        }
        group.addView(row);
        return subRef[0];
    }

    private static Switch addSwitchRow(Activity a, LinearLayout group, float d, Theme theme,
                                       String stockIcon, int fallbackType, String title, String subtitle,
                                       boolean checked, BoolCallback onToggle) {
        LinearLayout row = buildRowBase(a, d, theme, stockIcon, fallbackType, theme.primary, title, subtitle, null);
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(MorpheUiPrimitives.ripplePillDrawable(Color.TRANSPARENT, theme.cardActive, Color.TRANSPARENT, 0, 0f));
        Switch sw = new Switch(a);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((b, c) -> { if (onToggle != null) onToggle.onChanged(c); });
        row.addView(sw, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                MorpheUiPrimitives.dp(d, 8), 0, 0, 0));
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        group.addView(row);
        return sw;
    }

    private static TextView createMiniChip(Activity a, float d, Theme theme, int bg, String text) {
        TextView chip = MorpheUiPrimitives.pad(MorpheUiPrimitives.mediumTv(a, text, 11.5f, theme.primary),
                MorpheUiPrimitives.dp(d, 10), MorpheUiPrimitives.dp(d, 4.5f));
        chip.setSingleLine(true);
        chip.setGravity(Gravity.CENTER);
        chip.setBackground(MorpheUiPrimitives.roundedDrawable(bg, 11 * d));
        chip.setLayoutParams(MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, MorpheUiPrimitives.dp(d, 24)),
                0, 0, MorpheUiPrimitives.dp(d, 8), 0));
        return chip;
    }

    private static void showConfirm(Activity a, String title, String msg, String action, Runnable onConfirm) {
        MorpheUiPrimitives.createM3MessageDialog(a, title, msg, action, onConfirm, true).show();
    }

    private static void showBackupProfileDialog(Activity a, Theme theme) {
        String[][] opts = {
                {DeviceSpoofHelper.PROFILE_AUTO, "Auto-Sync Mode (Recommended)", "Dynamic: Original Quality → Pixel XL, Storage Saver → Pixel 5"},
                {DeviceSpoofHelper.PROFILE_PIXEL_XL, "Google Pixel XL", "Forced unmetered Original Quality • Quality selector hidden in Photos"},
                {DeviceSpoofHelper.PROFILE_PIXEL_5, "Google Pixel 5", "Forced unmetered Storage Saver • Original Quality & Express locked out"},
                {DeviceSpoofHelper.PROFILE_ORIGINAL, "Original Device (Disabled)", "Spoofing disabled • Real device identity, Video Boost eligible, all backup qualities active"}
        };
        String cur = DeviceSpoofHelper.getSelectedProfile();
        showChoiceDialog(a, theme, "Backup Storage Profile",
                "Select the backup profile to spoof for Google Photos unlimited cloud storage:",
                "Notice: Changing profiles requires restarting Google Photos to apply new device parameters and entitlements.",
                "Apply & Restart", opts, cur, false, chosen -> {
                    if (!chosen.equals(cur)) {
                        DeviceSpoofHelper.setProfile(a, chosen);
                        Toast.makeText(a, "Profile updated! Restarting Photos...", Toast.LENGTH_SHORT).show();
                        DeviceSpoofHelper.restartApp(a);
                    }
                });
    }

    private static void showFloatingBarModeDialog(Activity a, Runnable onBack, Theme theme) {
        String[][] opts = {
                {FloatingTabBarHelper.MODE_STOCK, "Stock (Expanded)", "Classic Google Photos layout with text labels on all navigation tabs"},
                {FloatingTabBarHelper.MODE_COMPACT, "Compact (Modern UI) [Recommended]", "Active tab shows icon and label, unselected tabs collapse into compact icons"},
                {FloatingTabBarHelper.MODE_ICON_ONLY, "Minimal (Icon Only)", "Streamlined layout where all navigation tabs show icons only without labels"}
        };
        showChoiceDialog(a, theme, "Floating Menu Bar Style",
                "Choose how navigation tabs are displayed in the bottom floating menu bar:",
                "Note: The compact bar is also automatically triggered by Google Photos whenever system font or display size increases.",
                "Apply", opts, FloatingTabBarHelper.getCurrentMode(a), true, chosen -> {
                    FloatingTabBarHelper.setBarMode(a, chosen);
                    Toast.makeText(a, "Menu bar style updated: " + FloatingTabBarHelper.getModeChipName(a), Toast.LENGTH_SHORT).show();
                    if (onBack != null) onBack.run();
                });
    }

    private static void showChoiceDialog(Activity a, Theme theme, String title, String intro, String notice,
                                         String applyLabel, String[][] options, String current,
                                         boolean ignoreCase, StringConsumer onApply) {
        float d = a.getResources().getDisplayMetrics().density;
        String[] selected = {current};
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(a),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 12));
        layout.addView(MorpheUiPrimitives.bodyTv(a, intro, 13f, theme.textSecondary));

        LinearLayout container = MorpheUiPrimitives.col(a);
        LinearLayout[] cards = new LinearLayout[options.length];
        Runnable refresh = () -> {
            for (int i = 0; i < options.length; i++) {
                boolean isSel = ignoreCase ? options[i][0].equalsIgnoreCase(selected[0]) : options[i][0].equals(selected[0]);
                cards[i].setBackground(MorpheUiPrimitives.outlinedDrawable(
                        isSel ? (theme.isDark ? 0x284CDAC6 : 0x1A006A60) : theme.surfaceContainer,
                        isSel ? theme.primary : (theme.isDark ? 0x22FFFFFF : 0x14000000),
                        MorpheUiPrimitives.dp(d, isSel ? 2 : 1), 14 * d));
            }
        };

        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            LinearLayout card = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(a), MorpheUiPrimitives.dp(d, 14), MorpheUiPrimitives.dp(d, 14));
            card.setClickable(true);
            card.setFocusable(true);
            card.addView(MorpheUiPrimitives.mediumTv(a, options[i][1], 15f, theme.textPrimary));
            card.addView(MorpheUiPrimitives.tv(a, options[i][2], 12f, theme.textSecondary, false),
                    MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                            0, MorpheUiPrimitives.dp(d, 3), 0, 0));
            card.setOnClickListener(v -> { selected[0] = options[idx][0]; refresh.run(); });
            cards[i] = card;
            container.addView(card, MorpheUiPrimitives.margins(
                    MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                    0, 0, 0, MorpheUiPrimitives.dp(d, 10)));
        }
        refresh.run();
        layout.addView(container, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 14), 0, MorpheUiPrimitives.dp(d, 8)));
        layout.addView(MorpheUiPrimitives.mediumTv(a, notice, 11.5f, theme.primary));

        MorpheUiPrimitives.createM3ActionDialog(a, title, layout, applyLabel, () -> onApply.accept(selected[0]), false).show();
    }
}
