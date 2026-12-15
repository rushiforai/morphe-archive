package app.morphe.extension.shared.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.DiagnosticsDialog;
import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.patches.FloatingTabBarHelper;
import app.morphe.extension.shared.patches.LocalCreationDownloader;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;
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
import app.morphe.extension.shared.patches.flags.PhotoFlagsRegistry;
import app.morphe.extension.shared.patches.library.LibraryPowerManager;
import app.morphe.extension.shared.patches.library.LibraryPowerScreen;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkManager;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkScreen;
import app.morphe.extension.shared.patches.storage.StorageRescueManager;
import app.morphe.extension.shared.patches.storage.StorageRescueScreen;
import app.morphe.extension.shared.patches.privacy.PrivacyShieldHelper;
import app.morphe.extension.shared.patches.privacy.SharePrivacyHook;
import app.morphe.extension.shared.patches.toolkit.NativeToolkitDialog;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;
import app.morphe.extension.gphotos.usbscanner.UsbScannerActivity;
import app.morphe.extension.gphotos.usbscanner.UsbScannerConfig;

/**
 * Dedicated, full-screen Material 3 Settings section for Morphe Google Photos.
 * Replaces the old floating pill dock with a native, organized settings screen:
 * - Feature Flags & Experiments (Flag Manager, Curated Presets, Reset Overrides, Backup/Restore)
 * - Native Toolkit & Media Management (Batch Creations, Local Deleter, Cache Cleaner, Locked Folder)
 * - On-Device AI Models (Gemini Nano, Magic Eraser, Segmentation Model Manager & Seeder)
 * - Diagnostics & Logging (Live logcat stream, Phenotype dump inspector, Debug bundle export)
 * - Creations Registry (Clear Saved Creations Registry with M3 confirmation)
 * - About Morphe (Version, Build info, GitHub repository link)
 */
public final class MorpheSettingsScreen {

    private static final String MORPHE_VERSION = "v" + app.morphe.extension.shared.Utils.getPatchesReleaseVersion();
    private static final String GITHUB_URL = "https://github.com/mjyoke1111/gphotos-ultimate";

    private MorpheSettingsScreen() {}

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        activity.runOnUiThread(() -> {
            try {
                showInternal(activity);
            } catch (Throwable t) {
                Logger.printException(() -> "Error showing MorpheSettingsScreen", t);
                Toast.makeText(activity, "Error opening Morphe Settings: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private static void showInternal(Activity activity) {
        Theme theme = Theme.get(activity);

        Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(theme.surface));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(theme.surface);
                window.setNavigationBarColor(theme.surface);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                View decor = window.getDecorView();
                int flags = decor.getSystemUiVisibility();
                if (!theme.isDark) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                } else {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                }
                decor.setSystemUiVisibility(flags);
            }
        }

        View root = createRootView(activity, dialog::dismiss, true);
        dialog.setContentView(root);
        dialog.show();
    }

    public static View createRootView(Activity activity, Runnable onBack) {
        return createRootView(activity, onBack, false);
    }

    public static View createRootView(Activity activity, Runnable onBack, boolean isDialog) {
        float density = activity.getResources().getDisplayMetrics().density;
        Theme theme = Theme.get(activity);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.surface);
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // ─────────────────────────────────────────────────────────────────────
        // Top App Bar
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        int tbPadH = (int) (12 * density);
        int tbPadV = (int) (10 * density);
        topBar.setPadding(tbPadH, tbPadV, tbPadH, tbPadV);

        // Back Arrow Button
        FrameLayout btnBack = new FrameLayout(activity);
        int btnBackSize = (int) (44 * density);
        LinearLayout.LayoutParams btnBackLp = new LinearLayout.LayoutParams(btnBackSize, btnBackSize);
        btnBackLp.setMargins(0, 0, (int) (8 * density), 0);
        btnBack.setLayoutParams(btnBackLp);
        btnBack.setClickable(true);
        btnBack.setFocusable(true);
        btnBack.setBackground(createCircularRippleDrawable(theme.textSecondary, theme.surfaceContainer));

        ImageView ivBack = new ImageView(activity);
        Drawable backDrawable = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
        if (backDrawable == null) {
            backDrawable = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
        }
        ivBack.setImageDrawable(backDrawable);
        int icBackSize = (int) (24 * density);
        FrameLayout.LayoutParams ivBackLp = new FrameLayout.LayoutParams(icBackSize, icBackSize);
        ivBackLp.gravity = Gravity.CENTER;
        ivBack.setLayoutParams(ivBackLp);
        btnBack.addView(ivBack);
        btnBack.setOnClickListener(v -> {
            if (onBack != null) onBack.run();
        });
        topBar.addView(btnBack);

        // Title
        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams titleColLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleCol.setLayoutParams(titleColLp);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Morphe Settings");
        tvTitle.setTextSize(19f);
        tvTitle.setTextColor(theme.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleCol.addView(tvTitle);

        topBar.addView(titleCol);

        // Version Badge
        TextView tvVer = new TextView(activity);
        tvVer.setText(MORPHE_VERSION);
        tvVer.setTextSize(11f);
        tvVer.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvVer.setTextColor(theme.primary);
        tvVer.setBackground(createRoundedDrawable(theme.isDark ? 0x224CDAC6 : 0x18006A60, 11 * density));
        int verPadH = (int) (10 * density);
        int verPadV = (int) (4.5f * density);
        tvVer.setPadding(verPadH, verPadV, verPadH, verPadV);
        topBar.addView(tvVer);

        root.addView(topBar);

        // Subtle hairline Divider
        View topDivider = new View(activity);
        topDivider.setBackgroundColor(theme.isDark ? 0x14FFFFFF : 0x0A000000);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1, 0.75f * density));
        topDivider.setLayoutParams(divLp);
        root.addView(topDivider);

        // ─────────────────────────────────────────────────────────────────────
        // Scrollable Content
        // ─────────────────────────────────────────────────────────────────────
        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (14 * density));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int padContentH = (int) (16 * density);
        int baseBottomPad = (int) (28 * density);
        content.setPadding(padContentH, (int) (14 * density), padContentH, baseBottomPad);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = insets.getSystemWindowInsetBottom();
            v.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        // ─────────────────────────────────────────────────────────────────────
        // 1. Overview Banner Card
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout overviewCard = createCardContainer(activity, density, theme);
        overviewCard.setOrientation(LinearLayout.VERTICAL);
        int oPad = (int) (16 * density);
        overviewCard.setPadding(oPad, oPad, oPad, oPad);

        LinearLayout ovHeader = new LinearLayout(activity);
        ovHeader.setOrientation(LinearLayout.HORIZONTAL);
        ovHeader.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout ovIconBox = new FrameLayout(activity);
        int ovIconSize = (int) (40 * density);
        LinearLayout.LayoutParams ovIconLp = new LinearLayout.LayoutParams(ovIconSize, ovIconSize);
        ovIconLp.setMargins(0, 0, (int) (14 * density), 0);
        ovIconBox.setLayoutParams(ovIconLp);
        ovIconBox.setBackground(createRoundedDrawable(theme.primaryContainer, 12 * density));

        ImageView ovIcon = new ImageView(activity);
        Drawable ovDrawable = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_tune_vd_theme_24", theme.onPrimaryContainer);
        if (ovDrawable == null) {
            ovDrawable = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_TUNE, theme.onPrimaryContainer);
        }
        ovIcon.setImageDrawable(ovDrawable);
        int ovIcSize = (int) (22 * density);
        FrameLayout.LayoutParams ovIcLp = new FrameLayout.LayoutParams(ovIcSize, ovIcSize);
        ovIcLp.gravity = Gravity.CENTER;
        ovIcon.setLayoutParams(ovIcLp);
        ovIconBox.addView(ovIcon);
        ovHeader.addView(ovIconBox);

        LinearLayout ovTextCol = new LinearLayout(activity);
        ovTextCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ovTextColLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ovTextCol.setLayoutParams(ovTextColLp);

        TextView ovTitle = new TextView(activity);
        ovTitle.setText("Morphe Enhancements");
        ovTitle.setTextSize(16f);
        ovTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        ovTitle.setTextColor(theme.textPrimary);
        ovTextCol.addView(ovTitle);

        SharedPreferences prefs = PhenotypeFlagManager.getPrefs(activity);
        int activeOverrides = 0;
        try {
            Map<String, ?> all = prefs.getAll();
            for (String k : all.keySet()) {
                if (!k.startsWith("_")) activeOverrides++;
            }
        } catch (Throwable ignored) {}

        TextView ovDesc = new TextView(activity);
        ovDesc.setText(activeOverrides > 0 
                ? activeOverrides + " active feature overrides • All systems active" 
                : "Stock mode • Recommended presets available");
        ovDesc.setTextSize(12.5f);
        ovDesc.setTextColor(theme.textSecondary);
        ovTextCol.addView(ovDesc);
        ovHeader.addView(ovTextCol);

        overviewCard.addView(ovHeader);

        // Stats summary chips row
        HorizontalScrollView chipsScroll = new HorizontalScrollView(activity);
        chipsScroll.setHorizontalScrollBarEnabled(false);
        chipsScroll.setHorizontalFadingEdgeEnabled(true);
        chipsScroll.setFadingEdgeLength((int) (24 * density));
        chipsScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout.LayoutParams chipsScrollLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipsScrollLp.setMargins(0, (int) (12 * density), 0, 0);
        chipsScroll.setLayoutParams(chipsScrollLp);

        LinearLayout chipsRow = new LinearLayout(activity);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        chipsRow.setGravity(Gravity.CENTER_VERTICAL);
        chipsRow.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        chipsRow.addView(createMiniChip(activity, density, theme, 
                "Backup: " + DeviceSpoofHelper.getProfileChipName()));
        final TextView speedChip = createMiniChip(activity, density, theme,
                FullSpeedNetworkManager.getChipLabel(activity));
        chipsRow.addView(speedChip);
        chipsRow.addView(createMiniChip(activity, density, theme,
                "Bar: " + FloatingTabBarHelper.getModeChipName(activity)));
        chipsRow.addView(createMiniChip(activity, density, theme, "Flags: " + activeOverrides + " active"));
        chipsRow.addView(createMiniChip(activity, density, theme, "Toolkit: Ready"));
        chipsRow.addView(createMiniChip(activity, density, theme, "On-Device AI: OK"));

        chipsScroll.addView(chipsRow);
        overviewCard.addView(chipsScroll);
        content.addView(overviewCard);

        // ─────────────────────────────────────────────────────────────────────
        // 1.5. Backup Storage Profile
        // ─────────────────────────────────────────────────────────────────────
        content.addView(createSectionHeader(activity, density, theme, "Backup & Storage"));
        LinearLayout backupGroup = createCardContainer(activity, density, theme);

        backupGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_backup_vd_theme_24",
                MaterialVectorDrawable.TYPE_SYNC,
                "Backup Storage Profile",
                DeviceSpoofHelper.getProfileDisplayName(),
                () -> showBackupProfileDialog(activity, onBack, theme)));

        backupGroup.addView(createItemDivider(activity, density, theme));

        backupGroup.addView(createSwitchPreferenceItem(activity, density, theme,
                "quantum_gm_ic_image_vd_theme_24",
                MaterialVectorDrawable.TYPE_PHOTO,
                "Upload photos only",
                "Automatic backup uploads photos but skips videos",
                PhotosOnlyBackupFilter.isEnabled(),
                (buttonView, isChecked) -> {
                    PhotosOnlyBackupFilter.setEnabled(activity, isChecked);
                    Toast.makeText(activity, isChecked
                            ? "Upload photos only: ON — videos will not be backed up automatically"
                            : "Upload photos only: OFF — videos will back up again",
                            Toast.LENGTH_SHORT).show();
                }));

        content.addView(backupGroup);

        // ─────────────────────────────────────────────────────────────────────
        if (FullSpeedNetworkManager.isPatchIncluded()) {
            // 1.55. Full-Speed Background Network (Ultimate) — opt-in, default OFF.
            // ─────────────────────────────────────────────────────────────────────
            content.addView(createSectionHeader(activity, density, theme, "Network & Transfer Speed"));
            LinearLayout speedGroup = createCardContainer(activity, density, theme);

            final TextView[] speedScheduleSubRef = new TextView[1];
            final Switch[] speedMasterSwitchRef = new Switch[1];
            final boolean[] suppressSpeedSwitchCb = new boolean[]{ false };

            LinearLayout speedSwitchRow = createSwitchPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_cloud_upload_vd_theme_24",
                    MaterialVectorDrawable.TYPE_SYNC,
                    "Full-Speed Background Network",
                    "Prevents Android background throttling so uploads & downloads stay fast when unfocused",
                    FullSpeedNetworkManager.isEnabled(activity),
                    (buttonView, isChecked) -> {
                        if (suppressSpeedSwitchCb[0]) return;
                        FullSpeedNetworkManager.setEnabled(activity, isChecked);
                        speedChip.setText(FullSpeedNetworkManager.getChipLabel(activity));
                        if (speedScheduleSubRef[0] != null) {
                            speedScheduleSubRef[0].setText(FullSpeedNetworkManager.getScheduleSummary(activity));
                        }
                        Toast.makeText(activity, isChecked
                                        ? "Full-Speed Background Network: ON (" + FullSpeedNetworkManager.getScheduleSummary(activity) + ")"
                                        : "Full-Speed Background Network: OFF (stock Android throttling)",
                                Toast.LENGTH_SHORT).show();
                    });
            if (speedSwitchRow.getChildCount() >= 3 && speedSwitchRow.getChildAt(2) instanceof Switch) {
                speedMasterSwitchRef[0] = (Switch) speedSwitchRow.getChildAt(2);
            }
            speedGroup.addView(speedSwitchRow);

            speedGroup.addView(createItemDivider(activity, density, theme));

            LinearLayout speedScheduleRow = createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_schedule_vd_theme_24",
                    MaterialVectorDrawable.TYPE_TUNE,
                    "Speed Schedule & Guards",
                    FullSpeedNetworkManager.getScheduleSummary(activity),
                    () -> FullSpeedNetworkScreen.showConfigDialog(activity, theme, () -> {
                        speedChip.setText(FullSpeedNetworkManager.getChipLabel(activity));
                        if (speedScheduleSubRef[0] != null) {
                            speedScheduleSubRef[0].setText(FullSpeedNetworkManager.getScheduleSummary(activity));
                        }
                        if (speedMasterSwitchRef[0] != null) {
                            suppressSpeedSwitchCb[0] = true;
                            speedMasterSwitchRef[0].setChecked(FullSpeedNetworkManager.isEnabled(activity));
                            suppressSpeedSwitchCb[0] = false;
                        }
                    }));
            if (speedScheduleRow.getChildCount() >= 2 && speedScheduleRow.getChildAt(1) instanceof LinearLayout) {
                LinearLayout col = (LinearLayout) speedScheduleRow.getChildAt(1);
                if (col.getChildCount() >= 2 && col.getChildAt(1) instanceof TextView) {
                    speedScheduleSubRef[0] = (TextView) col.getChildAt(1);
                }
            }
            speedGroup.addView(speedScheduleRow);

            content.addView(speedGroup);

            // ─────────────────────────────────────────────────────────────────────
        }

        if (BackupHealth.isPatchIncluded()) {
            // 1.6. Backup Health (Ultimate) — opt-in, default OFF.
            // ─────────────────────────────────────────────────────────────────────
            content.addView(createSectionHeader(activity, density, theme, "Backup Health"));
            LinearLayout healthGroup = createCardContainer(activity, density, theme);

            healthGroup.addView(createSwitchPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_diagnostics_vd_theme_24",
                    MaterialVectorDrawable.TYPE_DIAGNOSTICS,
                    "Backup Health",
                    "Diagnostics for failed uploads and local pipeline ledger — stock while off",
                    BackupHealth.isEnabled(activity),
                    (buttonView, isChecked) -> {
                        BackupHealth.setEnabled(activity, isChecked);
                        Toast.makeText(activity, isChecked
                                        ? "Backup Health: ON — pipeline ledger and error console active"
                                        : "Backup Health: OFF",
                                Toast.LENGTH_SHORT).show();
                    }));

            healthGroup.addView(createItemDivider(activity, density, theme));

            healthGroup.addView(createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_bug_report_vd_theme_24",
                    MaterialVectorDrawable.TYPE_LOGS,
                    "Backup errors",
                    BackupHealth.isEnabled(activity)
                            ? BackupHealth.failureCount() + " entries this session — review and copy"
                            : "Turn on Backup Health to review failed-upload reports",
                    () -> {
                        if (!BackupHealth.isEnabled(activity)) {
                            Toast.makeText(activity, "Turn on Backup Health first",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        BackupHealthScreen.showConsole(activity, theme);
                    }));

            healthGroup.addView(createItemDivider(activity, density, theme));

            healthGroup.addView(createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_verified_vd_theme_24",
                    MaterialVectorDrawable.TYPE_CHECK,
                    "Pipeline & Storage Ledger",
                    "Verify spoofed profile, GmsCore binding, local/cloud counts, and Doze status",
                    () -> QuotaLedgerScreen.showLedgerAndSelfCheck(activity, theme)));

            content.addView(healthGroup);

            // ─────────────────────────────────────────────────────────────────────
        }

        if (StorageRescueManager.isPatchIncluded()) {
            // 1.62. Storage Rescue (Ultimate v1.1.0) — dry-run planner, default OFF.
            // ─────────────────────────────────────────────────────────────────────
            content.addView(createSectionHeader(activity, density, theme, "Storage Rescue"));
            LinearLayout rescueGroup = createCardContainer(activity, density, theme);

            final TextView[] rescueSubRef = new TextView[1];
            LinearLayout rescueRow = createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_sd_storage_vd_theme_24",
                    MaterialVectorDrawable.TYPE_ARCHIVE,
                    "Storage Rescue Planner",
                    StorageRescueManager.getSummary(activity) + " — dry-run quota & verified space audit",
                    () -> StorageRescueScreen.showRescueDialog(activity, theme, () -> {
                        if (rescueSubRef[0] != null) {
                            rescueSubRef[0].setText(StorageRescueManager.getSummary(activity) + " — dry-run quota & verified space audit");
                        }
                    }));
            if (rescueRow.getChildCount() >= 2 && rescueRow.getChildAt(1) instanceof LinearLayout) {
                LinearLayout col = (LinearLayout) rescueRow.getChildAt(1);
                if (col.getChildCount() >= 2 && col.getChildAt(1) instanceof TextView) {
                    rescueSubRef[0] = (TextView) col.getChildAt(1);
                }
            }
            rescueGroup.addView(rescueRow);
            content.addView(rescueGroup);

            // ─────────────────────────────────────────────────────────────────────
        }

        if (ComfortCleanup.isPatchIncluded()) {
            // 1.65. Comfort & Cleanup (Ultimate) — declutter toggles, default OFF.
            // ─────────────────────────────────────────────────────────────────────
            content.addView(createSectionHeader(activity, density, theme, "Comfort & Cleanup"));
            LinearLayout comfortGroup = createCardContainer(activity, density, theme);

            final TextView[] comfortSubRef = new TextView[1];
            LinearLayout comfortRow = createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_auto_awesome_vd_theme_24",
                    MaterialVectorDrawable.TYPE_PRESETS,
                    "Quiet Google Photos",
                    ComfortCleanup.getSummary(activity) + " — tap to configure declutter filters",
                    () -> ComfortCleanupScreen.showDeclutterDialog(activity, theme, () -> {
                        if (comfortSubRef[0] != null) {
                            comfortSubRef[0].setText(ComfortCleanup.getSummary(activity) + " — tap to configure declutter filters");
                        }
                    }));
            if (comfortRow.getChildCount() >= 2 && comfortRow.getChildAt(1) instanceof LinearLayout) {
                LinearLayout col = (LinearLayout) comfortRow.getChildAt(1);
                if (col.getChildCount() >= 2 && col.getChildAt(1) instanceof TextView) {
                    comfortSubRef[0] = (TextView) col.getChildAt(1);
                }
            }
            comfortGroup.addView(comfortRow);

            content.addView(comfortGroup);

            // ─────────────────────────────────────────────────────────────────────
        }

        if (PhotosTimelineFilter.isPatchIncluded()) {
            // 1.7. Timeline & Photos View
            // ─────────────────────────────────────────────────────────────────────
            content.addView(createSectionHeader(activity, density, theme, "Timeline & Photos View"));
            LinearLayout timelineGroup = createCardContainer(activity, density, theme);

            timelineGroup.addView(createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_folder_vd_theme_24",
                    MaterialVectorDrawable.TYPE_GRID,
                    "Customize timeline folders",
                    "Choose device folders (Camera, Screenshots, etc.) to show on your main Photos timeline",
                    () -> PhotosTimelineFilter.showFolderPickerDialog(activity, theme)));

            if (UsbScannerConfig.isPatchIncluded()) {
                timelineGroup.addView(createItemDivider(activity, density, theme));
                timelineGroup.addView(createPreferenceItem(activity, density, theme,
                        "quantum_gm_ic_folder_vd_theme_24",
                        MaterialVectorDrawable.TYPE_FOLDER,
                        "USB & External Storage Scanner",
                        "Index USB OTG drives, SD cards & SAF folders (also lifts >200MB backup cap)",
                        () -> activity.startActivity(new Intent(activity, UsbScannerActivity.class))));
            }

            content.addView(timelineGroup);

            // ─────────────────────────────────────────────────────────────────────
        }

        // ─────────────────────────────────────────────────────────────────────
        // Privacy & Clean Share (MGP v1.20)
        // ─────────────────────────────────────────────────────────────────────
        if (SharePrivacyHook.isPatchIncluded()) {
            content.addView(createSectionHeader(activity, density, theme, "Privacy & Clean Share"));
            LinearLayout privacyGroup = createCardContainer(activity, density, theme);

            privacyGroup.addView(createSwitchPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_link_vd_theme_24",
                    MaterialVectorDrawable.TYPE_SHIELD,
                    "Strip tracking link params",
                    "Removes utm_*, fbclid, gclid, si, igsh from shared URLs",
                    SharePrivacyHook.isLinkSanitizerEnabled(activity),
                    (buttonView, isChecked) -> SharePrivacyHook.setLinkSanitizerEnabled(activity, isChecked)));

            privacyGroup.addView(createItemDivider(activity, density, theme));

            privacyGroup.addView(createSwitchPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_visibility_off_vd_theme_24",
                    MaterialVectorDrawable.TYPE_SHIELD,
                    "Clean Share EXIF & GPS",
                    "Strips GPS, camera EXIF, XMP, IPTC & Motion trailers on JPEG share",
                    SharePrivacyHook.isCleanShareExifEnabled(activity),
                    (buttonView, isChecked) -> SharePrivacyHook.setCleanShareExifEnabled(activity, isChecked)));

            privacyGroup.addView(createItemDivider(activity, density, theme));

            privacyGroup.addView(createSwitchPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_lock_vd_theme_24",
                    MaterialVectorDrawable.TYPE_SHIELD,
                    "Recents privacy shield (FLAG_SECURE)",
                    "Blurs/hides Photos preview in Recents & screenshots",
                    PrivacyShieldHelper.isRecentsShieldEnabled(activity),
                    (buttonView, isChecked) -> {
                        PrivacyShieldHelper.setRecentsShieldEnabled(activity, isChecked);
                        PrivacyShieldHelper.syncWindowShield(activity);
                    }));

            privacyGroup.addView(createItemDivider(activity, density, theme));

            privacyGroup.addView(createSwitchPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_fingerprint_vd_theme_24",
                    MaterialVectorDrawable.TYPE_SHIELD,
                    "Biometric app lock",
                    "Requires strong biometrics/PIN when opening Photos",
                    PrivacyShieldHelper.isAppLockEnabled(activity),
                    (buttonView, isChecked) -> PrivacyShieldHelper.setAppLockEnabled(activity, isChecked)));

            content.addView(privacyGroup);
        }

        if (LibraryPowerManager.isPatchIncluded()) {
            // 1.75. Library Power (Ultimate v1.1.0) — smart filters & date audit, default OFF.
            // ─────────────────────────────────────────────────────────────────────
            content.addView(createSectionHeader(activity, density, theme, "Library Power"));
            LinearLayout libraryGroup = createCardContainer(activity, density, theme);

            final TextView[] librarySubRef = new TextView[1];
            LinearLayout libraryRow = createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_collections_bookmark_vd_theme_24",
                    MaterialVectorDrawable.TYPE_PHOTO,
                    "Smart Views & Date Audit",
                    LibraryPowerManager.getSummary(activity),
                    () -> LibraryPowerScreen.showLibraryPowerDialog(activity, theme, () -> {
                        if (librarySubRef[0] != null) {
                            librarySubRef[0].setText(LibraryPowerManager.getSummary(activity));
                        }
                    }));
            if (libraryRow.getChildCount() >= 2 && libraryRow.getChildAt(1) instanceof LinearLayout) {
                LinearLayout col = (LinearLayout) libraryRow.getChildAt(1);
                if (col.getChildCount() >= 2 && col.getChildAt(1) instanceof TextView) {
                    librarySubRef[0] = (TextView) col.getChildAt(1);
                }
            }
            libraryGroup.addView(libraryRow);
            content.addView(libraryGroup);
        }

        if (FloatingTabBarHelper.isPatchIncluded()) {
            content.addView(createSectionHeader(activity, density, theme, "Interface & Navigation"));
            LinearLayout navGroup = createCardContainer(activity, density, theme);

            navGroup.addView(createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_dock_to_bottom_vd_theme_24",
                    MaterialVectorDrawable.TYPE_PRESETS,
                    "Floating Menu Bar Style",
                    FloatingTabBarHelper.getModeDisplayName(activity),
                    () -> showFloatingBarModeDialog(activity, onBack, theme)));

            content.addView(navGroup);
        }

        // ─────────────────────────────────────────────────────────────────────
        // 2. Feature Flags & Experiments
        // ─────────────────────────────────────────────────────────────────────
        if (PhenotypeFlagManager.isPatchIncluded()) {
        content.addView(createSectionHeader(activity, density, theme, "Flags & Experiments"));
        LinearLayout flagsGroup = createCardContainer(activity, density, theme);

        flagsGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_tune_vd_theme_24",
                MaterialVectorDrawable.TYPE_TUNE,
                "In-App Flag Manager",
                "Search, filter, toggle experimental redesigns and feature flags",
                () -> {
                    if (isDialog && onBack != null) onBack.run();
                    PhenotypeFlagManager.showFlagManagerDialog(activity);
                }));

        flagsGroup.addView(createItemDivider(activity, density, theme));

        flagsGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_auto_awesome_vd_theme_24",
                MaterialVectorDrawable.TYPE_PRESETS,
                "Curated Presets",
                "Apply recommended configurations (Ultra Pixel, Modern UI)",
                () -> PhenotypeFlagManager.showCuratedPresetsDialog(activity, null)));

        if (FlagSnapshotManager.isPatchIncluded()) {
            flagsGroup.addView(createItemDivider(activity, density, theme));

            flagsGroup.addView(createPreferenceItem(activity, density, theme,
                    "quantum_gm_ic_history_vd_theme_24",
                    MaterialVectorDrawable.TYPE_CLIPBOARD,
                    "Flag Snapshots & Diff",
                    "Save, diff with risk labels, and roll back Phenotype flag experiments in one tap",
                    () -> FlagSnapshotScreen.showSnapshotsDialog(activity, theme)));
        }

        flagsGroup.addView(createItemDivider(activity, density, theme));

        flagsGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_restore_vd_theme_24",
                MaterialVectorDrawable.TYPE_RESTART,
                "Reset All Flag Overrides",
                "Clear custom phenotype flags and restore stock app defaults",
                (theme.isDark ? 0xFFFFB4AB : 0xFFBA1A1A),
                () -> showResetFlagsDialog(activity, onBack, theme)));

        content.addView(flagsGroup);
        }

        // ─────────────────────────────────────────────────────────────────────
        // 3. Native Toolkit & Media Utilities
        // ─────────────────────────────────────────────────────────────────────
        if (ToolkitBindings.isPatchIncluded()) {
        content.addView(createSectionHeader(activity, density, theme, "Toolkit & Media Management"));
        LinearLayout toolkitGroup = createCardContainer(activity, density, theme);

        toolkitGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_space_dashboard_vd_theme_24",
                MaterialVectorDrawable.TYPE_TOOLKIT,
                "Launch Google Photos Toolkit",
                "Batch creation downloader, deduplication, and media filtering",
                () -> {
                    if (isDialog && onBack != null) onBack.run();
                    NativeToolkitDialog.show(activity);
                }));

        toolkitGroup.addView(createItemDivider(activity, density, theme));

        toolkitGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_delete_vd_theme_24",
                MaterialVectorDrawable.TYPE_DELETE,
                "Storage & Cache Cleaner",
                "Purge thumbnail memory cache and transient download artifacts",
                () -> {
                    NativeToolkitDialog.clearCache();
                    Toast.makeText(activity, "Morphe: Thumbnail and temporary cache cleared", Toast.LENGTH_SHORT).show();
                }));

        content.addView(toolkitGroup);
        }

        // ─────────────────────────────────────────────────────────────────────
        // 4. On-Device AI & ML Models
        // ─────────────────────────────────────────────────────────────────────
        if (PhotosModelSeeder.isPatchIncluded()) {
        content.addView(createSectionHeader(activity, density, theme, "On-Device AI & Models"));
        LinearLayout aiGroup = createCardContainer(activity, density, theme);

        aiGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_cloud_download_vd_theme_24",
                MaterialVectorDrawable.TYPE_DOWNLOAD,
                "AI & ML Model Manager",
                "Inspect, seed and verify Gemini Nano, Magic Eraser, and segmentation assets",
                () -> {
                    if (isDialog && onBack != null) onBack.run();
                    PhotosModelSeeder.showModelManagerDialog(activity);
                }));

        content.addView(aiGroup);
        }

        // ─────────────────────────────────────────────────────────────────────
        // 5. Diagnostics & Logging
        // ─────────────────────────────────────────────────────────────────────
        content.addView(createSectionHeader(activity, density, theme, "Diagnostics & Logs"));
        LinearLayout diagGroup = createCardContainer(activity, density, theme);

        diagGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_notes_vd_theme_24",
                MaterialVectorDrawable.TYPE_LOGS,
                "Diagnostics Viewer & Session Logs",
                "Real-time logcat reader, phenotype dump, and system diagnostics",
                () -> {
                    if (isDialog && onBack != null) onBack.run();
                    DiagnosticsDialog.show(activity);
                }));

        content.addView(diagGroup);

        // ─────────────────────────────────────────────────────────────────────
        // 6. Creations Registry
        // ─────────────────────────────────────────────────────────────────────
        content.addView(createSectionHeader(activity, density, theme, "Creations Registry"));
        LinearLayout registryGroup = createCardContainer(activity, density, theme);

        registryGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_auto_awesome_mosaic_vd_theme_24",
                MaterialVectorDrawable.TYPE_SYNC,
                "Clear MFY Creations Save Status",
                "Reset Made-For-You card tracking to restore and re-save cards in Create tab",
                () -> showClearMfyDialog(activity, theme)));

        registryGroup.addView(createItemDivider(activity, density, theme));

        registryGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_history_vd_theme_24",
                MaterialVectorDrawable.TYPE_RESTART,
                "Clear Story Creations Save Status",
                "Reset download tracking for Memories and Story highlight creations",
                () -> showClearStoryDialog(activity, theme)));

        content.addView(registryGroup);

        // ─────────────────────────────────────────────────────────────────────
        // 7. About Morphe
        // ─────────────────────────────────────────────────────────────────────
        content.addView(createSectionHeader(activity, density, theme, "About Morphe"));
        LinearLayout aboutGroup = createCardContainer(activity, density, theme);

        aboutGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_info_vd_theme_24",
                MaterialVectorDrawable.TYPE_TAG,
                "GPhotos Ultimate",
                MORPHE_VERSION + " • Based on Morphe Google Photos (GPL-3.0)",
                null));

        aboutGroup.addView(createItemDivider(activity, density, theme));

        aboutGroup.addView(createPreferenceItem(activity, density, theme,
                "quantum_gm_ic_open_in_new_vd_theme_24",
                MaterialVectorDrawable.TYPE_SHARE,
                "GitHub Repository",
                "View source code, report issues, and download updates",
                () -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL));
                        activity.startActivity(intent);
                    } catch (Throwable t) {
                        Toast.makeText(activity, "Unable to open link: " + GITHUB_URL, Toast.LENGTH_SHORT).show();
                    }
                }));

        content.addView(aboutGroup);

        scroll.addView(content);
        root.addView(scroll);

        // Handle edge-to-edge window insets
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int top = insets.getInsets(WindowInsets.Type.statusBars()).top;
                int bottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                topBar.setPadding(tbPadH, top + tbPadV, tbPadH, tbPadV);
                content.setPadding(padContentH, (int) (14 * density), padContentH, bottom + (int) (24 * density));
                return insets;
            });
        }

        return root;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UI Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static LinearLayout createCardContainer(Activity activity, float density, Theme theme) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 0, 0, (int) (12 * density));
        card.setLayoutParams(lp);

        card.setBackground(createRoundedDrawable(theme.surfaceContainer, 18 * density));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            card.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 18 * density);
                }
            });
            card.setClipToOutline(true);
        }
        return card;
    }

    private static TextView createSectionHeader(Activity activity, float density, Theme theme, String title) {
        TextView tv = new TextView(activity);
        tv.setText(title);
        tv.setTextSize(13f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setTextColor(theme.primary);
        int padH = (int) (16 * density);
        int padTop = (int) (16 * density);
        int padBottom = (int) (6 * density);
        tv.setPadding(padH, padTop, padH, padBottom);
        return tv;
    }

    private static View createItemDivider(Activity activity, float density, Theme theme) {
        View div = new View(activity);
        int divColor = theme.isDark ? 0x14FFFFFF : 0x0A000000;
        div.setBackgroundColor(divColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (int) Math.max(1, 0.75f * density)
        );
        lp.setMargins((int) (68 * density), 0, (int) (16 * density), 0);
        div.setLayoutParams(lp);
        return div;
    }

    private static LinearLayout createPreferenceItem(Activity activity, float density, Theme theme,
                                                     String stockIcon, int fallbackType,
                                                     String title, String subtitle,
                                                     Runnable onClick) {
        return createPreferenceItem(activity, density, theme, stockIcon, fallbackType, title, subtitle, theme.primary, onClick);
    }

    private static LinearLayout createPreferenceItem(Activity activity, float density, Theme theme,
                                                     String stockIcon, int fallbackType,
                                                     String title, String subtitle,
                                                     int iconTintColor,
                                                     Runnable onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = (int) (16 * density);
        int padV = (int) (12 * density);
        row.setPadding(padH, padV, padH, padV);
        row.setMinimumHeight((int) (58 * density));
        row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (onClick != null) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setBackground(createItemRippleDrawable(Color.TRANSPARENT, theme.cardActive));
            row.setOnClickListener(v -> onClick.run());
        }

        // Icon Container (Smooth 38dp rounded box with theme.card background)
        FrameLayout iconBox = new FrameLayout(activity);
        int boxSize = (int) (38 * density);
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(boxSize, boxSize);
        boxLp.setMargins(0, 0, (int) (14 * density), 0);
        iconBox.setLayoutParams(boxLp);
        iconBox.setBackground(createRoundedDrawable(theme.card, 11 * density));

        ImageView iv = new ImageView(activity);
        Drawable iconDrawable = PhenotypeFlagManager.getStockDrawable(activity, stockIcon, iconTintColor);
        if (iconDrawable == null) {
            iconDrawable = new MaterialVectorDrawable(fallbackType, iconTintColor);
        }
        iv.setImageDrawable(iconDrawable);
        int icSize = (int) (20 * density);
        FrameLayout.LayoutParams icLp = new FrameLayout.LayoutParams(icSize, icSize);
        icLp.gravity = Gravity.CENTER;
        iv.setLayoutParams(icLp);
        iconBox.addView(iv);
        row.addView(iconBox);

        // Text Column
        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textCol.setLayoutParams(textLp);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(15.5f);
        tvTitle.setTextColor(theme.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(tvTitle);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView tvSub = new TextView(activity);
            tvSub.setText(subtitle);
            tvSub.setTextSize(12.5f);
            tvSub.setTextColor(theme.textSecondary);
            tvSub.setLineSpacing(0, 1.15f);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.setMargins(0, (int) (2 * density), 0, 0);
            tvSub.setLayoutParams(subLp);
            textCol.addView(tvSub);
        }
        row.addView(textCol);

        // Trailing Chevron
        if (onClick != null) {
            ImageView ivChevron = new ImageView(activity);
            Drawable chev = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_keyboard_arrow_right_vd_theme_24", theme.textSecondary);
            if (chev == null) {
                chev = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHEVRON_RIGHT, theme.textSecondary);
            }
            ivChevron.setImageDrawable(chev);
            int chevSize = (int) (20 * density);
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(chevSize, chevSize);
            chevLp.setMargins((int) (8 * density), 0, 0, 0);
            ivChevron.setLayoutParams(chevLp);
            row.addView(ivChevron);
        }

        return row;
    }

    private static LinearLayout createSwitchPreferenceItem(Activity activity, float density, Theme theme,
                                                           String stockIcon, int fallbackType,
                                                           String title, String subtitle,
                                                           boolean checked,
                                                           CompoundButton.OnCheckedChangeListener onCheckedChange) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = (int) (16 * density);
        int padV = (int) (12 * density);
        row.setPadding(padH, padV, padH, padV);
        row.setMinimumHeight((int) (58 * density));
        row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(createItemRippleDrawable(Color.TRANSPARENT, theme.cardActive));

        // Icon Container (same style as createPreferenceItem)
        FrameLayout iconBox = new FrameLayout(activity);
        int boxSize = (int) (38 * density);
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(boxSize, boxSize);
        boxLp.setMargins(0, 0, (int) (14 * density), 0);
        iconBox.setLayoutParams(boxLp);
        iconBox.setBackground(createRoundedDrawable(theme.card, 11 * density));

        ImageView iv = new ImageView(activity);
        Drawable iconDrawable = PhenotypeFlagManager.getStockDrawable(activity, stockIcon, theme.primary);
        if (iconDrawable == null) {
            iconDrawable = new MaterialVectorDrawable(fallbackType, theme.primary);
        }
        iv.setImageDrawable(iconDrawable);
        int icSize = (int) (20 * density);
        FrameLayout.LayoutParams icLp = new FrameLayout.LayoutParams(icSize, icSize);
        icLp.gravity = Gravity.CENTER;
        iv.setLayoutParams(icLp);
        iconBox.addView(iv);
        row.addView(iconBox);

        // Text Column
        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textCol.setLayoutParams(textLp);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(15.5f);
        tvTitle.setTextColor(theme.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(tvTitle);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView tvSub = new TextView(activity);
            tvSub.setText(subtitle);
            tvSub.setTextSize(12.5f);
            tvSub.setTextColor(theme.textSecondary);
            tvSub.setLineSpacing(0, 1.15f);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.setMargins(0, (int) (2 * density), 0, 0);
            tvSub.setLayoutParams(subLp);
            textCol.addView(tvSub);
        }
        row.addView(textCol);

        // Trailing Switch
        Switch toggle = new Switch(activity);
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener(onCheckedChange);
        LinearLayout.LayoutParams switchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchLp.setMargins((int) (8 * density), 0, 0, 0);
        toggle.setLayoutParams(switchLp);
        row.addView(toggle);

        // Tapping the row (outside the switch itself) toggles the switch.
        row.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));

        return row;
    }

    private static TextView createMiniChip(Activity activity, float density, Theme theme, String text) {
        TextView chip = new TextView(activity);
        chip.setText(text);
        chip.setTextSize(11.5f);
        chip.setSingleLine(true);
        chip.setGravity(Gravity.CENTER);
        chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        chip.setTextColor(theme.primary);
        chip.setBackground(createRoundedDrawable(theme.isDark ? 0x224CDAC6 : 0x18006A60, 11 * density));
        int pH = (int) (10 * density);
        int pV = (int) (4.5f * density);
        chip.setPadding(pH, pV, pH, pV);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, (int) (24 * density));
        lp.setMargins(0, 0, (int) (8 * density), 0);
        chip.setLayoutParams(lp);
        return chip;
    }

    private static Drawable createRoundedDrawable(int color, float radius) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(radius);
        gd.setColor(color);
        return gd;
    }

    private static Drawable createItemRippleDrawable(int normalColor, int rippleColor) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ColorStateList csl = ColorStateList.valueOf(rippleColor);
            GradientDrawable content = new GradientDrawable();
            content.setColor(normalColor);
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            return new RippleDrawable(csl, content, mask);
        }
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(normalColor);
        return gd;
    }

    private static Drawable createCircularRippleDrawable(int rippleColor, int normalColor) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ColorStateList csl = ColorStateList.valueOf(rippleColor);
            GradientDrawable content = new GradientDrawable();
            content.setShape(GradientDrawable.OVAL);
            content.setColor(Color.TRANSPARENT);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            return new RippleDrawable(csl, content, mask);
        }
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(normalColor);
        return gd;
    }

    private static void showResetFlagsDialog(Activity activity, Runnable onBack, Theme theme) {
        String msg = "All stored phenotype overrides will be cleared.\n\n" +
                "• Reverts to clean stock Google Photos behavior.\n" +
                "• You can reload recommended presets anytime.\n" +
                "• Requires restarting Google Photos to take effect.";
        PhenotypeFlagManager.createM3MessageDialog(
                activity,
                "Reset Flag Overrides?",
                msg,
                "Reset",
                () -> PhenotypeFlagManager.resetAllFlags(activity, () -> {
                    Toast.makeText(activity, "Flag overrides reset! Force close Photos to apply.", Toast.LENGTH_LONG).show();
                    if (onBack != null) {
                        onBack.run();
                    }
                }),
                true
        ).show();
    }

    private static void showClearMfyDialog(Activity activity, Theme theme) {
        String msg = "This resets the saved status of Made-For-You creation cards in the Create tab.\n\n" +
                "• Your saved media in storage is NEVER deleted.\n" +
                "• Saved creation cards will be restored to the carousel with 'Save' buttons active.";
        PhenotypeFlagManager.createM3MessageDialog(
                activity,
                "Reset MFY Save Status?",
                msg,
                "Reset MFY Status",
                () -> {
                    LocalCreationDownloader.clearMfySavedRegistry(activity);
                    Toast.makeText(activity, "Morphe: MFY creations save status reset", Toast.LENGTH_SHORT).show();
                },
                true
        ).show();
    }

    private static void showClearStoryDialog(Activity activity, Theme theme) {
        String msg = "This resets the saved status of Story and Memory highlight creations.\n\n" +
                "• Your saved media in storage is NEVER deleted.\n" +
                "• Story creations will show 'Save' buttons again and can be re-saved.";
        PhenotypeFlagManager.createM3MessageDialog(
                activity,
                "Reset Story Save Status?",
                msg,
                "Reset Story Status",
                () -> {
                    LocalCreationDownloader.clearStorySavedRegistry(activity);
                    Toast.makeText(activity, "Morphe: Story creations save status reset", Toast.LENGTH_SHORT).show();
                },
                true
        ).show();
    }

    private static void showBackupProfileDialog(Activity activity, Runnable onBack, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        String current = DeviceSpoofHelper.getSelectedProfile();
        final String[] selected = new String[] { current };

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (20 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (12 * density));

        TextView tvDesc = new TextView(activity);
        tvDesc.setText("Select the backup profile to spoof for Google Photos unlimited cloud storage:");
        tvDesc.setTextSize(13f);
        tvDesc.setTextColor(theme.textSecondary);
        tvDesc.setLineSpacing(0, 1.2f);
        layout.addView(tvDesc);

        LinearLayout optionsContainer = new LinearLayout(activity);
        optionsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ocLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ocLp.setMargins(0, (int) (14 * density), 0, (int) (8 * density));
        optionsContainer.setLayoutParams(ocLp);

        View cardAuto = createProfileOptionCard(
                activity, density, theme,
                "Auto-Sync Mode (Recommended)",
                "Dynamic: Original Quality → Pixel XL, Storage Saver → Pixel 5",
                DeviceSpoofHelper.PROFILE_AUTO.equals(selected[0])
        );

        View cardXl = createProfileOptionCard(
                activity, density, theme,
                "Google Pixel XL",
                "Forced unmetered Original Quality • Quality selector hidden in Photos",
                DeviceSpoofHelper.PROFILE_PIXEL_XL.equals(selected[0])
        );

        View cardP5 = createProfileOptionCard(
                activity, density, theme,
                "Google Pixel 5",
                "Forced unmetered Storage Saver • Original Quality & Express locked out",
                DeviceSpoofHelper.PROFILE_PIXEL_5.equals(selected[0])
        );

        View cardOriginal = createProfileOptionCard(
                activity, density, theme,
                "Original Device (Disabled)",
                "Spoofing disabled • Real device identity, Video Boost eligible, all backup qualities active",
                DeviceSpoofHelper.PROFILE_ORIGINAL.equals(selected[0])
        );

        Runnable refreshSelection = () -> {
            updateOptionCardSelection(cardAuto, DeviceSpoofHelper.PROFILE_AUTO.equals(selected[0]), theme);
            updateOptionCardSelection(cardXl, DeviceSpoofHelper.PROFILE_PIXEL_XL.equals(selected[0]), theme);
            updateOptionCardSelection(cardP5, DeviceSpoofHelper.PROFILE_PIXEL_5.equals(selected[0]), theme);
            updateOptionCardSelection(cardOriginal, DeviceSpoofHelper.PROFILE_ORIGINAL.equals(selected[0]), theme);
        };

        cardAuto.setOnClickListener(v -> {
            selected[0] = DeviceSpoofHelper.PROFILE_AUTO;
            refreshSelection.run();
        });

        cardXl.setOnClickListener(v -> {
            selected[0] = DeviceSpoofHelper.PROFILE_PIXEL_XL;
            refreshSelection.run();
        });

        cardP5.setOnClickListener(v -> {
            selected[0] = DeviceSpoofHelper.PROFILE_PIXEL_5;
            refreshSelection.run();
        });

        cardOriginal.setOnClickListener(v -> {
            selected[0] = DeviceSpoofHelper.PROFILE_ORIGINAL;
            refreshSelection.run();
        });

        optionsContainer.addView(cardAuto);
        optionsContainer.addView(cardXl);
        optionsContainer.addView(cardP5);
        optionsContainer.addView(cardOriginal);
        layout.addView(optionsContainer);

        TextView tvNotice = new TextView(activity);
        tvNotice.setText("Notice: Changing profiles requires restarting Google Photos to apply new device parameters and entitlements.");
        tvNotice.setTextSize(11.5f);
        tvNotice.setTextColor(theme.primary);
        tvNotice.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        layout.addView(tvNotice);

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Backup Storage Profile",
                layout,
                "Apply & Restart",
                () -> {
                    if (!selected[0].equals(current)) {
                        DeviceSpoofHelper.setProfile(activity, selected[0]);
                        Toast.makeText(activity, "Profile updated! Restarting Photos...", Toast.LENGTH_SHORT).show();
                        DeviceSpoofHelper.restartApp(activity);
                    }
                }
        ).show();
    }

    private static void showFloatingBarModeDialog(Activity activity, Runnable onBack, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        String current = FloatingTabBarHelper.getCurrentMode(activity);
        final String[] selected = new String[] { current };

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (20 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (12 * density));

        TextView tvDesc = new TextView(activity);
        tvDesc.setText("Choose how navigation tabs are displayed in the bottom floating menu bar:");
        tvDesc.setTextSize(13f);
        tvDesc.setTextColor(theme.textSecondary);
        tvDesc.setLineSpacing(0, 1.2f);
        layout.addView(tvDesc);

        LinearLayout optionsContainer = new LinearLayout(activity);
        optionsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ocLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ocLp.setMargins(0, (int) (14 * density), 0, (int) (8 * density));
        optionsContainer.setLayoutParams(ocLp);

        View cardStock = createProfileOptionCard(
                activity, density, theme,
                "Stock (Expanded)",
                "Classic Google Photos layout with text labels on all navigation tabs",
                FloatingTabBarHelper.MODE_STOCK.equalsIgnoreCase(selected[0])
        );

        View cardCompact = createProfileOptionCard(
                activity, density, theme,
                "Compact (Modern UI) [Recommended]",
                "Active tab shows icon and label, unselected tabs collapse into compact icons",
                FloatingTabBarHelper.MODE_COMPACT.equalsIgnoreCase(selected[0])
        );

        View cardIconOnly = createProfileOptionCard(
                activity, density, theme,
                "Minimal (Icon Only)",
                "Streamlined layout where all navigation tabs show icons only without labels",
                FloatingTabBarHelper.MODE_ICON_ONLY.equalsIgnoreCase(selected[0])
        );

        Runnable refreshSelection = () -> {
            updateOptionCardSelection(cardStock, FloatingTabBarHelper.MODE_STOCK.equalsIgnoreCase(selected[0]), theme);
            updateOptionCardSelection(cardCompact, FloatingTabBarHelper.MODE_COMPACT.equalsIgnoreCase(selected[0]), theme);
            updateOptionCardSelection(cardIconOnly, FloatingTabBarHelper.MODE_ICON_ONLY.equalsIgnoreCase(selected[0]), theme);
        };

        cardStock.setOnClickListener(v -> {
            selected[0] = FloatingTabBarHelper.MODE_STOCK;
            refreshSelection.run();
        });

        cardCompact.setOnClickListener(v -> {
            selected[0] = FloatingTabBarHelper.MODE_COMPACT;
            refreshSelection.run();
        });

        cardIconOnly.setOnClickListener(v -> {
            selected[0] = FloatingTabBarHelper.MODE_ICON_ONLY;
            refreshSelection.run();
        });

        optionsContainer.addView(cardStock);
        optionsContainer.addView(cardCompact);
        optionsContainer.addView(cardIconOnly);
        layout.addView(optionsContainer);

        TextView tvNotice = new TextView(activity);
        tvNotice.setText("Note: The compact bar is also automatically triggered by Google Photos whenever system font or display size increases.");
        tvNotice.setTextSize(11.5f);
        tvNotice.setTextColor(theme.primary);
        tvNotice.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        layout.addView(tvNotice);

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Floating Menu Bar Style",
                layout,
                "Apply",
                () -> {
                    FloatingTabBarHelper.setBarMode(activity, selected[0]);
                    Toast.makeText(activity, "Menu bar style updated: " + FloatingTabBarHelper.getModeChipName(activity), Toast.LENGTH_SHORT).show();
                    if (onBack != null) onBack.run();
                }
        ).show();
    }

    private static LinearLayout createProfileOptionCard(Activity activity, float density, Theme theme,
                                                         String title, String subtitle, boolean isSelected) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (14 * density);
        card.setPadding(pad, pad, pad, pad);
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (10 * density));
        card.setLayoutParams(lp);

        updateOptionCardSelection(card, isSelected, theme);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(15f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.textPrimary);
        card.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(subtitle);
        tvSub.setTextSize(12f);
        tvSub.setTextColor(theme.textSecondary);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.setMargins(0, (int) (3 * density), 0, 0);
        tvSub.setLayoutParams(subLp);
        card.addView(tvSub);

        return card;
    }

    private static void updateOptionCardSelection(View card, boolean isSelected, Theme theme) {
        float density = card.getResources().getDisplayMetrics().density;
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(14 * density);
        if (isSelected) {
            gd.setColor(theme.isDark ? 0x284CDAC6 : 0x1A006A60);
            gd.setStroke((int) (2 * density), theme.primary);
        } else {
            gd.setColor(theme.surfaceContainer);
            gd.setStroke((int) (1 * density), theme.isDark ? 0x22FFFFFF : 0x14000000);
        }
        card.setBackground(gd);
    }
}
