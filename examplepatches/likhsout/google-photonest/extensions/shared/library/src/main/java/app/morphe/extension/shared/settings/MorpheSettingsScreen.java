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
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.Map;

import app.morphe.extension.gphotos.usbscanner.UsbScannerActivity;
import app.morphe.extension.gphotos.usbscanner.UsbScannerConfig;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.DiagnosticsDialog;
import app.morphe.extension.shared.patches.toolkit.AlbumToolkitShortcut;
import app.morphe.extension.shared.patches.toolkit.DcimFlagResync;
import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.patches.FloatingTabBarHelper;
import app.morphe.extension.shared.patches.LocalCreationDownloader;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhotosModelSeeder;
import app.morphe.extension.shared.patches.PhotosOnlyBackupFilter;
import app.morphe.extension.shared.patches.PhotosTimelineFilter;
import app.morphe.extension.shared.patches.backup.health.BackupHealth;
import app.morphe.extension.shared.patches.backup.health.BackupHealthScreen;
import app.morphe.extension.shared.patches.backup.health.BackupPendingScreen;
import app.morphe.extension.shared.patches.backup.health.QuotaLedgerScreen;
import app.morphe.extension.shared.patches.comfort.ComfortCleanup;
import app.morphe.extension.shared.patches.comfort.ComfortCleanupScreen;
import app.morphe.extension.shared.patches.developer.FlagSnapshotManager;
import app.morphe.extension.shared.patches.developer.FlagSnapshotScreen;
import app.morphe.extension.shared.patches.developer.SettingsBackupCodec;
import app.morphe.extension.shared.patches.developer.SettingsBackupManager;
import app.morphe.extension.shared.patches.library.LibraryPowerManager;
import app.morphe.extension.shared.patches.library.LibraryPowerScreen;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkManager;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkScreen;
import app.morphe.extension.shared.patches.privacy.PrivacyShieldHelper;
import app.morphe.extension.shared.patches.privacy.SharePrivacyHook;
import app.morphe.extension.shared.patches.storage.StorageRescueManager;
import app.morphe.extension.shared.patches.storage.StorageRescueScreen;
import app.morphe.extension.shared.patches.toolkit.ExportQueueDialog;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger;
import app.morphe.extension.shared.patches.toolkit.MediaExportEngine;
import app.morphe.extension.shared.patches.toolkit.NativeToolkitDialog;
import app.morphe.extension.shared.patches.toolkit.StorageScanner;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.BoolCallback;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.MaterialVectorDrawable;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Full-screen Material 3 Settings hub for Google Photonest / Morphe Google Photos.
 */
public final class MorpheSettingsScreen {

    private static final String MORPHE_VERSION = "v" + app.morphe.extension.shared.Utils.getPatchesReleaseVersion();
    private static final String GITHUB_URL = "https://github.com/likhsout/google-photonest";

    private interface StringConsumer { void accept(String value); }

    // View tags used by the hub search filter.
    private static final Object TAG_TOP_CARD = new Object(), TAG_SECTION_HEADER = new Object(),
            TAG_SECTION_CARD = new Object(), TAG_ROW_DIVIDER = new Object();

    /** Searchable text of one settings row (title + every subtitle variant), lower-cased. */
    private static final class RowTag {
        final String text;
        RowTag(String... parts) {
            StringBuilder sb = new StringBuilder();
            for (String part : parts) if (part != null) sb.append(part).append(' ');
            text = sb.toString().toLowerCase(Locale.ROOT);
        }
    }

    private MorpheSettingsScreen() {}

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            try {
                Theme theme = Theme.get(activity);
                // Not the "_Fullscreen" theme: that one hides the status bar, so its inset is reported as 0
                // and the title bar is drawn under the camera cut-out / punch hole.
                Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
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

        // Settings / Toolkit / Queue switcher, same bar the Toolkit and Queue screens show
        if (ToolkitBindings.isPatchIncluded()) {
            int queueRemaining = 0;
            boolean queuePaused = false;
            try {
                ExportSessionLedger.SessionSnapshot snap = MediaExportEngine.getInstance(activity).getSnapshot();
                int rem = snap.pendingCount + snap.activeCount;
                queuePaused = snap.state == ExportSessionLedger.SessionState.PAUSED && rem > 0;
                if ((snap.state == ExportSessionLedger.SessionState.RUNNING || queuePaused) && rem > 0) queueRemaining = rem;
            } catch (Throwable t) {
                Logger.printException(() -> "Error reading export queue state for hub switcher", t);
            }
            root.addView(MorpheUiPrimitives.buildHubSwitcher(activity, d, theme, MorpheUiPrimitives.HUB_SETTINGS, queueRemaining, queuePaused,
                    null,
                    () -> { if (isDialog && onBack != null) onBack.run(); NativeToolkitDialog.show(activity); },
                    () -> { if (isDialog && onBack != null) onBack.run(); ExportQueueDialog.show(activity); }),
                    MorpheUiPrimitives.margins(
                            MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                            padH, MorpheUiPrimitives.dp(d, 10), padH, 0));
        }

        // Search field pinned under the app bar; the root takes initial focus so the keyboard stays closed.
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);
        EditText etSearch = new EditText(activity);
        etSearch.setHint("Search settings, backup, flags, logs...");
        etSearch.setSingleLine(true);
        etSearch.setTextSize(14.5f);
        etSearch.setTextColor(theme.textPrimary);
        etSearch.setHintTextColor(theme.textTertiary);
        etSearch.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        etSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        etSearch.setBackground(MorpheUiPrimitives.roundedDrawable(theme.searchInputBg, 22 * d));
        MorpheUiPrimitives.pad(etSearch, MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 10));
        root.addView(etSearch, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                padH, MorpheUiPrimitives.dp(d, 10), padH, MorpheUiPrimitives.dp(d, 2)));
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
        overview.setTag(TAG_TOP_CARD);
        content.addView(overview);

        // 1.2 Storage & Library card (reads nothing from the Photos database until the user asks)
        if (ToolkitBindings.isPatchIncluded()) addStorageLibraryCard(activity, content, d, theme);

        // ── Backup & Storage ──────────────────────────────────────────────────
        {
            LinearLayout g = startSection(activity, content, d, theme, "Backup & Storage");
            if (DeviceSpoofHelper.isPatchIncluded()) addPrefRow(activity, g, d, theme, "quantum_gm_ic_backup_vd_theme_24", MaterialVectorDrawable.TYPE_SYNC,
                    "Backup Storage Profile", DeviceSpoofHelper.getProfileDisplayName(), theme.primary,
                    () -> showBackupProfileDialog(activity, theme));
            if (PhotosOnlyBackupFilter.isPatchIncluded()) addSwitchRow(activity, g, d, theme, "quantum_gm_ic_image_vd_theme_24", MaterialVectorDrawable.TYPE_PHOTO,
                    "Upload photos only", "ON — Automatic backup skips videos", "OFF — Photos and videos back up normally",
                    PhotosOnlyBackupFilter.isEnabled(), c -> {
                        PhotosOnlyBackupFilter.setEnabled(activity, c);
                        Toast.makeText(activity, c
                                ? "Upload photos only: ON — videos will not be backed up automatically"
                                : "Upload photos only: OFF — videos will back up again", Toast.LENGTH_SHORT).show();
                    });
            if (LocalCreationDownloader.isDcimControlIncluded()) {
                addSwitchRow(activity, g, d, theme, "quantum_gm_ic_folder_vd_theme_24", MaterialVectorDrawable.TYPE_FOLDER,
                        "Decouple DCIM folders", "ON — Subfolders under DCIM (e.g. bursts) back up separately",
                        "OFF — Subfolders under DCIM inherit Camera backup",
                        LocalCreationDownloader.isDcimDecouplingEnabled(), c -> {
                            LocalCreationDownloader.setDcimDecouplingEnabled(activity, c);
                            Toast.makeText(activity, c ? "DCIM folder decoupling: ON — refreshing library…"
                                    : "DCIM folder decoupling: OFF — refreshing library…", Toast.LENGTH_SHORT).show();
                            final boolean decoupled = c;
                            final android.content.Context appCtx = activity.getApplicationContext();
                            app.morphe.extension.shared.Utils.runOnBackgroundThread(() -> {
                                final int n = DcimFlagResync.run(appCtx, decoupled);
                                app.morphe.extension.shared.Utils.runOnMainThread(() -> {
                                    try {
                                        Toast.makeText(appCtx, n < 0 ? "Could not refresh the library; folders update on the next Photos rescan"
                                                : n == 0 ? "DCIM folders were already up to date"
                                                : "Updated " + n + " item(s) in DCIM subfolders", Toast.LENGTH_SHORT).show();
                                    } catch (Throwable ignored) {}
                                });
                            });
                        });
            }
            if (BackupHealth.isPatchIncluded()) {
                addSwitchRow(activity, g, d, theme, "quantum_gm_ic_diagnostics_vd_theme_24", MaterialVectorDrawable.TYPE_DIAGNOSTICS,
                        "Backup Health", "ON — Records failed uploads and enables the pipeline ledger",
                        "OFF — Stock behaviour, nothing is recorded",
                        BackupHealth.isEnabled(activity), c -> {
                            BackupHealth.setEnabled(activity, c);
                            Toast.makeText(activity, c ? "Backup Health: ON — pipeline ledger and error console active" : "Backup Health: OFF", Toast.LENGTH_SHORT).show();
                        });
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_bug_report_vd_theme_24", MaterialVectorDrawable.TYPE_LOGS,
                        "Backup errors",
                        BackupHealth.isEnabled(activity) ? BackupHealth.failureCount() + " entries this session — review and copy"
                                : "Turn on Backup Health to review failed-upload reports",
                        theme.primary, () -> {
                            if (!BackupHealth.isEnabled(activity)) { Toast.makeText(activity, "Turn on Backup Health first", Toast.LENGTH_SHORT).show(); return; }
                            BackupHealthScreen.showConsole(activity, theme);
                        });
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_cloud_off_vd_theme_24", MaterialVectorDrawable.TYPE_CLOUD,
                        "Not backed up",
                        BackupHealth.isEnabled(activity) ? "List local items with no cloud copy, the likely reason, and retry"
                                : "Turn on Backup Health to list items that have not backed up",
                        theme.primary, () -> BackupPendingScreen.show(activity, theme));
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_verified_vd_theme_24", MaterialVectorDrawable.TYPE_CHECK,
                        "Pipeline & Storage Ledger", "Verify spoofed profile, GmsCore binding, local/cloud counts, and Doze status",
                        theme.primary, () -> QuotaLedgerScreen.showLedgerAndSelfCheck(activity, theme));
            }
            if (StorageRescueManager.isPatchIncluded()) {
                TextView[] subRef = new TextView[1];
                subRef[0] = addPrefRow(activity, g, d, theme, "quantum_gm_ic_sd_storage_vd_theme_24", MaterialVectorDrawable.TYPE_ARCHIVE,
                        "Storage Rescue Planner", StorageRescueManager.getSummary(activity) + " — dry-run quota & verified space audit",
                        theme.primary, () -> StorageRescueScreen.showRescueDialog(activity, theme, () -> {
                            if (subRef[0] != null) subRef[0].setText(StorageRescueManager.getSummary(activity) + " — dry-run quota & verified space audit");
                        }));
            }
        }

        // ── Network & Transfer Speed ──────────────────────────────────────────
        if (FullSpeedNetworkManager.isPatchIncluded()) {
            LinearLayout speedGroup = startSection(activity, content, d, theme, "Network & Transfer Speed");
            TextView[] speedSubRef = new TextView[1];
            Switch[] speedSwRef = new Switch[1];
            boolean[] suppressCb = {false};

            speedSwRef[0] = addSwitchRow(activity, speedGroup, d, theme,
                    "quantum_gm_ic_cloud_upload_vd_theme_24", MaterialVectorDrawable.TYPE_SYNC,
                    "Full-Speed Background Network",
                    "ON — Uploads & downloads stay fast while Photos is in the background",
                    "OFF — Stock Android background throttling",
                    FullSpeedNetworkManager.isEnabled(activity), c -> {
                        if (suppressCb[0]) return;
                        FullSpeedNetworkManager.setEnabled(activity, c);
                        speedChip.setText(FullSpeedNetworkManager.getChipLabel(activity));
                        if (speedSubRef[0] != null) speedSubRef[0].setText(FullSpeedNetworkManager.getScheduleSummary(activity));
                        Toast.makeText(activity, c
                                ? "Full-Speed Background Network: ON (" + FullSpeedNetworkManager.getScheduleSummary(activity) + ")"
                                : "Full-Speed Background Network: OFF (stock Android throttling)", Toast.LENGTH_SHORT).show();
                    });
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

        // ── Library & Timeline ────────────────────────────────────────────────
        if (PhotosTimelineFilter.isPatchIncluded() || LibraryPowerManager.isPatchIncluded() || ComfortCleanup.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Library & Timeline");
            if (PhotosTimelineFilter.isPatchIncluded()) {
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_folder_vd_theme_24", MaterialVectorDrawable.TYPE_GRID,
                        "Customize timeline folders", "Choose device folders (Camera, Screenshots, etc.) to show on your main Photos timeline",
                        theme.primary, () -> PhotosTimelineFilter.showFolderPickerDialog(activity, theme));
                if (UsbScannerConfig.isPatchIncluded()) {
                    addPrefRow(activity, g, d, theme, "quantum_gm_ic_folder_vd_theme_24", MaterialVectorDrawable.TYPE_FOLDER,
                            "USB & External Storage Scanner", "Index USB OTG drives, SD cards & SAF folders (also lifts >200MB backup cap)",
                            theme.primary, () -> activity.startActivity(new Intent(activity, UsbScannerActivity.class)));
                }
            }
            if (LibraryPowerManager.isPatchIncluded()) {
                TextView[] subRef = new TextView[1];
                subRef[0] = addPrefRow(activity, g, d, theme, "quantum_gm_ic_collections_bookmark_vd_theme_24", MaterialVectorDrawable.TYPE_PHOTO,
                        "Smart Views & Date Audit", LibraryPowerManager.getSummary(activity), theme.primary,
                        () -> LibraryPowerScreen.showLibraryPowerDialog(activity, theme, () -> {
                            if (subRef[0] != null) subRef[0].setText(LibraryPowerManager.getSummary(activity));
                        }));
            }
            if (ComfortCleanup.isPatchIncluded()) {
                TextView[] subRef = new TextView[1];
                subRef[0] = addPrefRow(activity, g, d, theme, "quantum_gm_ic_auto_awesome_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                        "Quiet Google Photos", ComfortCleanup.getSummary(activity) + " — tap to configure declutter filters",
                        theme.primary, () -> ComfortCleanupScreen.showDeclutterDialog(activity, theme, () -> {
                            if (subRef[0] != null) subRef[0].setText(ComfortCleanup.getSummary(activity) + " — tap to configure declutter filters");
                        }));
            }
        }

        // ── Privacy & Clean Share ─────────────────────────────────────────────
        if (SharePrivacyHook.isPatchIncluded()) {
            LinearLayout g = startSection(activity, content, d, theme, "Privacy & Clean Share");
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_link_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Strip tracking link params", "ON — Removes utm_*, fbclid, gclid, si, igsh from shared URLs",
                    "OFF — Shared links are left untouched",
                    SharePrivacyHook.isLinkSanitizerEnabled(activity), c -> SharePrivacyHook.setLinkSanitizerEnabled(activity, c));
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_visibility_off_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Clean Share EXIF & GPS", "ON — Strips GPS, camera EXIF, XMP, IPTC & Motion trailers on JPEG share",
                    "OFF — Original photo metadata is shared untouched",
                    SharePrivacyHook.isCleanShareExifEnabled(activity), c -> SharePrivacyHook.setCleanShareExifEnabled(activity, c));
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_lock_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Recents privacy shield (FLAG_SECURE)", "ON — Blurs/hides Photos preview in Recents & screenshots",
                    "OFF — System Recents thumbnail is visible",
                    PrivacyShieldHelper.isRecentsShieldEnabled(activity), c -> {
                        PrivacyShieldHelper.setRecentsShieldEnabled(activity, c);
                        PrivacyShieldHelper.syncWindowShield(activity);
                    });
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_fingerprint_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Biometric app lock", "ON — Requires strong biometrics/PIN when opening Photos",
                    "OFF — Photos opens directly without extra lock",
                    PrivacyShieldHelper.isAppLockEnabled(activity), c -> PrivacyShieldHelper.setAppLockEnabled(activity, c));
        }

        // ── Interface & Experiments ───────────────────────────────────────────
        {
            LinearLayout g = startSection(activity, content, d, theme, "Interface & Experiments");
            if (FloatingTabBarHelper.isPatchIncluded()) {
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_dock_to_bottom_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                        "Floating Menu Bar Style", FloatingTabBarHelper.getModeDisplayName(activity), theme.primary,
                        () -> showFloatingBarModeDialog(activity, onBack, theme));
            }
            addSwitchRow(activity, g, d, theme, "quantum_gm_ic_palette_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                    "Dynamic color theme", "ON — Morphe screens match Google Photos' Material You wallpaper colors",
                    "OFF — Morphe screens use their own teal dark / light theme",
                    MorpheUiPrimitives.isPhotosM3ThemeEnabled(activity), c -> {
                        MorpheUiPrimitives.setPhotosM3ThemeEnabled(activity, c);
                        root.post(() -> reloadWithCurrentTheme(activity, root, onBack, isDialog));
                    });
            if (PhenotypeFlagManager.isPatchIncluded()) {
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_tune_vd_theme_24", MaterialVectorDrawable.TYPE_TUNE,
                        "In-App Flag Manager", "Search, filter, toggle experimental redesigns and feature flags", theme.primary,
                        () -> { if (isDialog && onBack != null) onBack.run(); PhenotypeFlagManager.showFlagManagerDialog(activity); });
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_auto_awesome_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                        "Curated Presets", "Apply recommended configurations (Ultra Pixel, Modern UI)", theme.primary,
                        () -> PhenotypeFlagManager.showCuratedPresetsDialog(activity, null));
                if (FlagSnapshotManager.isPatchIncluded()) {
                    addPrefRow(activity, g, d, theme, "quantum_gm_ic_history_vd_theme_24", MaterialVectorDrawable.TYPE_CLIPBOARD,
                            "Flag Snapshots & Diff", "Save, diff with risk labels, and roll back Phenotype flag experiments in one tap",
                            theme.primary, () -> FlagSnapshotScreen.showSnapshotsDialog(activity, theme));
                }
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_restore_vd_theme_24", MaterialVectorDrawable.TYPE_RESTART,
                        "Reset All Flag Overrides", "Clear custom phenotype flags and restore stock app defaults",
                        theme.isDark ? 0xFFFFB4AB : 0xFFBA1A1A, () -> showConfirm(activity, "Reset Flag Overrides?",
                                "All stored phenotype overrides will be cleared.\n\n• Reverts to clean stock Google Photos behavior.\n• You can reload recommended presets anytime.\n• Requires restarting Google Photos to take effect.",
                                "Reset", () -> PhenotypeFlagManager.resetAllFlags(activity, () -> {
                                    Toast.makeText(activity, "Flag overrides reset! Force close Photos to apply.", Toast.LENGTH_LONG).show();
                                    if (onBack != null) onBack.run();
                                })));
            }
        }

        // ── Tools, AI & Diagnostics ───────────────────────────────────────────
        {
            LinearLayout g = startSection(activity, content, d, theme, "Tools, AI & Diagnostics");
            if (ToolkitBindings.isPatchIncluded()) {
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_space_dashboard_vd_theme_24", MaterialVectorDrawable.TYPE_TOOLKIT,
                        "Launch Google Photos Toolkit", "Batch creation downloader, deduplication, and media filtering", theme.primary,
                        () -> { if (isDialog && onBack != null) onBack.run(); NativeToolkitDialog.show(activity); });
                addSwitchRow(activity, g, d, theme, "quantum_gm_ic_photo_album_vd_theme_24", MaterialVectorDrawable.TYPE_FOLDER,
                        "Toolkit shortcut in albums", "ON — The top bar of an album has a Toolkit icon that opens that album in the Toolkit",
                        "OFF — Album screens are unchanged",
                        AlbumToolkitShortcut.isEnabled(activity), c -> {
                            AlbumToolkitShortcut.setEnabled(activity, c);
                            Toast.makeText(activity, c ? "Toolkit shortcut in albums: ON — reopen an album to see it"
                                    : "Toolkit shortcut in albums: OFF", Toast.LENGTH_SHORT).show();
                        });
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_delete_vd_theme_24", MaterialVectorDrawable.TYPE_DELETE,
                        "Storage & Cache Cleaner", "Purge thumbnail memory cache and transient download artifacts", theme.primary, () -> {
                            NativeToolkitDialog.clearCache();
                            Toast.makeText(activity, "Morphe: Thumbnail and temporary cache cleared", Toast.LENGTH_SHORT).show();
                        });
            }
            if (PhotosModelSeeder.isPatchIncluded()) {
                addPrefRow(activity, g, d, theme, "quantum_gm_ic_cloud_download_vd_theme_24", MaterialVectorDrawable.TYPE_DOWNLOAD,
                        "AI & ML Model Manager", "Inspect, seed and verify Gemini Nano, Magic Eraser, and segmentation assets",
                        theme.primary, () -> { if (isDialog && onBack != null) onBack.run(); PhotosModelSeeder.showModelManagerDialog(activity); });
            }
            addPrefRow(activity, g, d, theme, "quantum_gm_ic_notes_vd_theme_24", MaterialVectorDrawable.TYPE_LOGS,
                    "Diagnostics Viewer & Session Logs", "Real-time logcat reader, phenotype dump, and system diagnostics",
                    theme.primary, () -> { if (isDialog && onBack != null) onBack.run(); DiagnosticsDialog.show(activity); });
            if (LocalCreationDownloader.isPatchIncluded()) addPrefRow(activity, g, d, theme, "quantum_gm_ic_auto_awesome_mosaic_vd_theme_24", MaterialVectorDrawable.TYPE_SYNC,
                    "Clear MFY Creations Save Status", "Reset Made-For-You card tracking to restore and re-save cards in Create tab",
                    theme.primary, () -> showConfirm(activity, "Reset MFY Save Status?",
                            "This resets the saved status of Made-For-You creation cards in the Create tab.\n\n• Your saved media in storage is NEVER deleted.\n• Saved creation cards will be restored to the carousel with 'Save' buttons active.",
                            "Reset MFY Status", () -> {
                                LocalCreationDownloader.clearMfySavedRegistry(activity);
                                Toast.makeText(activity, "Morphe: MFY creations save status reset", Toast.LENGTH_SHORT).show();
                            }));
            if (LocalCreationDownloader.isPatchIncluded()) addPrefRow(activity, g, d, theme, "quantum_gm_ic_history_vd_theme_24", MaterialVectorDrawable.TYPE_RESTART,
                    "Clear Story Creations Save Status", "Reset download tracking for Memories and Story highlight creations",
                    theme.primary, () -> showConfirm(activity, "Reset Story Save Status?",
                            "This resets the saved status of Story and Memory highlight creations.\n\n• Your saved media in storage is NEVER deleted.\n• Story creations will show 'Save' buttons again and can be re-saved.",
                            "Reset Story Status", () -> {
                                LocalCreationDownloader.clearStorySavedRegistry(activity);
                                Toast.makeText(activity, "Morphe: Story creations save status reset", Toast.LENGTH_SHORT).show();
                            }));
        }

        // ── About ─────────────────────────────────────────────────────────────
        LinearLayout aboutGroup = startSection(activity, content, d, theme, "About Morphe");
        addPrefRow(activity, aboutGroup, d, theme, "quantum_gm_ic_info_vd_theme_24", MaterialVectorDrawable.TYPE_TAG,
                "Google Photonest", MORPHE_VERSION + " • Unofficial • Based on GPhotos Ultimate & Morphe Google Photos (GPL-3.0)", theme.primary, null);
        addPrefRow(activity, aboutGroup, d, theme, "quantum_gm_ic_content_copy_vd_theme_24", MaterialVectorDrawable.TYPE_CLIPBOARD,
                "Export settings", "Save all Morphe switches and flag overrides to a .json file you choose, to import after a reinstall", theme.primary,
                () -> exportSettingsToFile(activity));
        addPrefRow(activity, aboutGroup, d, theme, "quantum_gm_ic_restore_vd_theme_24", MaterialVectorDrawable.TYPE_RESTART,
                "Import settings", "Pick a saved settings .json file. Folder backup choices and accounts are not part of it", theme.primary,
                () -> importSettingsFromFile(activity));
        addPrefRow(activity, aboutGroup, d, theme, "quantum_gm_ic_open_in_new_vd_theme_24", MaterialVectorDrawable.TYPE_SHARE,
                "GitHub Repository", "View source code, report issues, and download updates", theme.primary, () -> {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)));
                    } catch (Throwable t) {
                        Toast.makeText(activity, "Unable to open link: " + GITHUB_URL, Toast.LENGTH_SHORT).show();
                    }
                });

        // Search: empty state + live filter
        TextView tvSearchEmpty = MorpheUiPrimitives.tv(activity, "No settings matched your search.", 13.5f, theme.textSecondary, false);
        tvSearchEmpty.setGravity(Gravity.CENTER);
        MorpheUiPrimitives.pad(tvSearchEmpty, MorpheUiPrimitives.dp(d, 16), MorpheUiPrimitives.dp(d, 32));
        tvSearchEmpty.setVisibility(View.GONE);
        content.addView(tvSearchEmpty);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence cs, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence cs, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable e) {
                applySearchFilter(content, tvSearchEmpty, e == null ? "" : e.toString());
                scroll.scrollTo(0, 0);
            }
        });

        // Edge-to-edge Window Insets (Android 10-17 safe)
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                int top = insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
                int bottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                topBar.setPadding(tbPadH, top + tbPadV, tbPadH, tbPadV);
                content.setPadding(padH, MorpheUiPrimitives.dp(d, 14), padH, bottom + MorpheUiPrimitives.dp(d, 24));
            } else {
                v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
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
        MorpheUiPrimitives.addSectionHeader(a, content, d, theme, title).setTag(TAG_SECTION_HEADER);
        LinearLayout group = createCardContainer(a, d, theme);
        group.setTag(TAG_SECTION_CARD);
        content.addView(group);
        return group;
    }

    /** Adds a row to its section card, with a divider above it when it is not the first row. */
    private static void addRowToGroup(Activity a, LinearLayout group, float d, Theme theme, LinearLayout row, RowTag tag) {
        if (group.getChildCount() > 0) MorpheUiPrimitives.addDivider(a, group, d, theme, 68, 16).setTag(TAG_ROW_DIVIDER);
        row.setTag(tag);
        group.addView(row);
    }

    /** Shows only the rows (and their sections) that contain {@code query}; an empty query shows everything. */
    private static void applySearchFilter(LinearLayout content, TextView emptyView, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        int visibleSections = 0;
        View header = null;
        for (int i = 0; i < content.getChildCount(); i++) {
            View child = content.getChildAt(i);
            Object tag = child.getTag();
            if (tag == TAG_TOP_CARD) { child.setVisibility(q.isEmpty() ? View.VISIBLE : View.GONE); continue; }
            if (tag == TAG_SECTION_HEADER) { header = child; continue; }
            if (tag != TAG_SECTION_CARD || !(child instanceof LinearLayout)) continue;
            LinearLayout card = (LinearLayout) child;
            boolean headerMatch = !q.isEmpty() && header instanceof TextView
                    && ((TextView) header).getText().toString().toLowerCase(Locale.ROOT).contains(q);
            int shown = 0;
            View pendingDivider = null;
            for (int j = 0; j < card.getChildCount(); j++) {
                View row = card.getChildAt(j);
                Object rowTag = row.getTag();
                if (rowTag == TAG_ROW_DIVIDER) { pendingDivider = row; row.setVisibility(View.GONE); continue; }
                if (!(rowTag instanceof RowTag)) continue;
                boolean match = q.isEmpty() || headerMatch || ((RowTag) rowTag).text.contains(q);
                row.setVisibility(match ? View.VISIBLE : View.GONE);
                if (match) {
                    if (pendingDivider != null && shown > 0) pendingDivider.setVisibility(View.VISIBLE);
                    shown++;
                }
                pendingDivider = null;
            }
            card.setVisibility(shown > 0 ? View.VISIBLE : View.GONE);
            if (header != null) header.setVisibility(shown > 0 ? View.VISIBLE : View.GONE);
            if (shown > 0) visibleSections++;
            header = null;
        }
        emptyView.setVisibility(!q.isEmpty() && visibleSections == 0 ? View.VISIBLE : View.GONE);
    }

    /**
     * Storage & Library overview. Shows free device space straight away; cloud and library totals are
     * read from the local Photos database only after the user taps the button (stock-first: no scan on open).
     */
    private static void addStorageLibraryCard(Activity activity, LinearLayout content, float d, Theme theme) {
        LinearLayout card = MorpheUiPrimitives.pad(createCardContainer(activity, d, theme), MorpheUiPrimitives.dp(d, 16), MorpheUiPrimitives.dp(d, 14));
        card.setTag(TAG_TOP_CARD);
        card.addView(MorpheUiPrimitives.mediumTv(activity, "Storage & Library", 15.5f, theme.textPrimary));
        TextView tvDevice = MorpheUiPrimitives.tv(activity,
                "Device free: " + StorageScanner.formatBytes(StorageScanner.getAvailableDeviceBytes()), 12.5f, theme.textSecondary, false);
        card.addView(tvDevice, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 2), 0, MorpheUiPrimitives.dp(d, 10)));
        LinearLayout slot = MorpheUiPrimitives.col(activity);
        card.addView(slot);

        TextView[] btnRef = new TextView[1];
        btnRef[0] = MorpheUiPrimitives.pillButton(activity, d, theme, "Show cloud & library totals", false, () -> {
            TextView btn = btnRef[0];
            if (btn == null || !btn.isEnabled()) return;
            btn.setEnabled(false);
            btn.setText("Reading local Photos database...");
            new Thread(() -> {
                StorageScanner.StorageBreakdown b = null;
                QuotaLedgerScreen.DbSummary counts = null;
                try {
                    StorageScanner.AccountInfo acc = StorageScanner.getActiveAccount(activity);
                    if (acc != null) b = StorageScanner.getStorageSummary(acc);
                    // Device-vs-cloud counts belong to Backup Health and stay off while that feature is off.
                    if (BackupHealth.isPatchIncluded() && BackupHealth.isEnabled(activity)) {
                        counts = QuotaLedgerScreen.inspectLocalPhotosDb(activity);
                    }
                } catch (Throwable t) {
                    Logger.printException(() -> "Error loading Storage & Library totals", t);
                }
                final StorageScanner.StorageBreakdown breakdown = b;
                final QuotaLedgerScreen.DbSummary summary = counts;
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    slot.removeAllViews();
                    if (breakdown == null || breakdown.totalCount <= 0) {
                        slot.addView(MorpheUiPrimitives.tv(activity, "No synced Photos library found on this device yet.", 12.5f, theme.textSecondary, false));
                    } else {
                        tvDevice.setVisibility(View.GONE);
                        slot.addView(NativeToolkitDialog.buildStorageBreakdownBar(activity, d, theme, breakdown));
                        StringBuilder sb = new StringBuilder("Cloud items: ").append(breakdown.totalCount)
                                .append("  (photos ").append(breakdown.photoCount)
                                .append(" • videos ").append(breakdown.videoCount)
                                .append(" • screenshots ").append(breakdown.screenshotCount).append(')')
                                .append("\nUsing quota: ").append(breakdown.quotaCount)
                                .append(" • Not using quota: ").append(breakdown.freeCount);
                        if (summary != null) {
                            sb.append("\nOn this device: ").append(summary.localItems)
                                    .append(" • backed up ").append(summary.backedUpLocalItems)
                                    .append(" • not backed up yet ").append(summary.pendingLocalItems);
                        }
                        TextView tvCounts = MorpheUiPrimitives.tv(activity, sb.toString(), 12.5f, theme.textPrimary, false);
                        tvCounts.setLineSpacing(0f, 1.2f);
                        slot.addView(tvCounts);
                    }
                    TextView note = MorpheUiPrimitives.tv(activity,
                            "Estimated from the local Photos database on this device — not live Google account figures.",
                            11.5f, theme.textTertiary, false);
                    slot.addView(note, MorpheUiPrimitives.margins(
                            MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                            0, MorpheUiPrimitives.dp(d, 6), 0, MorpheUiPrimitives.dp(d, 10)));
                    btn.setText("Refresh totals");
                    btn.setEnabled(true);
                });
            }, "morphe-hub-storage").start();
        });
        card.addView(btnRef[0], MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(card);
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
        RowTag rowTag = new RowTag(title, subtitle);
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
        addRowToGroup(a, group, d, theme, row, rowTag);
        return subRef[0];
    }

    /** Rebuilds the hub so a changed "Dynamic color theme" choice is visible immediately. */
    private static void reloadWithCurrentTheme(Activity activity, View oldRoot, Runnable onBack, boolean isDialog) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (isDialog) {
                if (onBack != null) onBack.run();
                show(activity);
                return;
            }
            if (!(oldRoot.getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) oldRoot.getParent();
            int index = parent.indexOfChild(oldRoot);
            ViewGroup.LayoutParams params = oldRoot.getLayoutParams();
            MorpheUiPrimitives.applyWindowChrome(activity.getWindow(), Theme.get(activity));
            View newRoot = createRootView(activity, onBack, false);
            parent.removeView(oldRoot);
            parent.addView(newRoot, index, params);
            newRoot.requestApplyInsets();
        } catch (Throwable t) {
            Logger.printException(() -> "Error reloading MorpheSettingsScreen theme", t);
        }
    }

    private static Switch addSwitchRow(Activity a, LinearLayout group, float d, Theme theme,
                                       String stockIcon, int fallbackType, String title, String subtitle,
                                       boolean checked, BoolCallback onToggle) {
        return addSwitchRow(a, group, d, theme, stockIcon, fallbackType, title, subtitle, subtitle, checked, onToggle);
    }

    /** Switch row whose subtitle states what the current position does: {@code onText} when on, {@code offText} when off. */
    private static Switch addSwitchRow(Activity a, LinearLayout group, float d, Theme theme,
                                       String stockIcon, int fallbackType, String title, String onText, String offText,
                                       boolean checked, BoolCallback onToggle) {
        TextView[] subRef = new TextView[1];
        LinearLayout row = buildRowBase(a, d, theme, stockIcon, fallbackType, theme.primary, title, checked ? onText : offText, subRef);
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(MorpheUiPrimitives.ripplePillDrawable(Color.TRANSPARENT, theme.cardActive, Color.TRANSPARENT, 0, 0f));
        Switch sw = new Switch(a);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((b, c) -> {
            if (subRef[0] != null) subRef[0].setText(c ? onText : offText);
            if (onToggle != null) onToggle.onChanged(c);
        });
        row.addView(sw, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                MorpheUiPrimitives.dp(d, 8), 0, 0, 0));
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        addRowToGroup(a, group, d, theme, row, new RowTag(title, onText, offText));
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

    private static app.morphe.extension.shared.patches.PhenotypeFlagManager.SafHelperFragment attachFilePicker(Activity activity, String tag) {
        app.morphe.extension.shared.patches.PhenotypeFlagManager.SafHelperFragment f =
                new app.morphe.extension.shared.patches.PhenotypeFlagManager.SafHelperFragment();
        activity.getFragmentManager().beginTransaction().add(f, tag).commitAllowingStateLoss();
        activity.getFragmentManager().executePendingTransactions();
        return f;
    }

    /** Export: the system "save file" screen picks the place, then the text is written off the UI thread. */
    private static void exportSettingsToFile(Activity activity) {
        try {
            app.morphe.extension.shared.patches.PhenotypeFlagManager.SafHelperFragment f = attachFilePicker(activity, "photonest_settings_export");
            f.setCreateCallback(uri -> {
                if (uri == null) return;
                new Thread(() -> {
                    String msg;
                    try {
                        String text = SettingsBackupManager.exportText(activity);
                        SettingsBackupCodec.Backup check = SettingsBackupCodec.decode(text);
                        if (check == null) {
                            msg = "Nothing to export yet";
                        } else {
                            java.io.OutputStream os = activity.getContentResolver().openOutputStream(uri, "wt");
                            if (os == null) throw new java.io.IOException("no stream");
                            try { os.write(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)); os.flush(); } finally { os.close(); }
                            int[] n = SettingsBackupManager.count(check);
                            msg = "Saved " + n[0] + " settings and " + n[1] + " flags to the file";
                        }
                    } catch (Throwable t) {
                        msg = "Could not save the settings file";
                    }
                    final String shown = msg;
                    activity.runOnUiThread(() -> Toast.makeText(activity, shown, Toast.LENGTH_LONG).show());
                }, "photonest-settings-export").start();
            });
            String stamp = new java.text.SimpleDateFormat("yyyyMMdd-HHmm", java.util.Locale.US).format(new java.util.Date());
            f.createDocument("photonest-settings-" + stamp + ".json", "application/json");
        } catch (Throwable t) {
            Toast.makeText(activity, "Could not open the file saver on this device", Toast.LENGTH_LONG).show();
        }
    }

    /** Import: reads at most the codec's size cap from the picked file, off the UI thread, then asks before writing. */
    private static void importSettingsFromFile(Activity activity) {
        try {
            app.morphe.extension.shared.patches.PhenotypeFlagManager.SafHelperFragment f = attachFilePicker(activity, "photonest_settings_import");
            f.setOpenCallback(uri -> {
                if (uri == null) return;
                new Thread(() -> {
                    SettingsBackupCodec.Backup parsed = null;
                    try {
                        java.io.InputStream is = activity.getContentResolver().openInputStream(uri);
                        if (is != null) {
                            try {
                                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                                byte[] buf = new byte[8192]; int r;
                                while ((r = is.read(buf)) > 0 && bos.size() <= SettingsBackupCodec.MAX_BYTES) bos.write(buf, 0, r);
                                if (bos.size() <= SettingsBackupCodec.MAX_BYTES)
                                    parsed = SettingsBackupCodec.decode(new String(bos.toByteArray(), java.nio.charset.StandardCharsets.UTF_8));
                            } finally { is.close(); }
                        }
                    } catch (Throwable ignored) {}
                    final SettingsBackupCodec.Backup backup = parsed;
                    activity.runOnUiThread(() -> {
                        if (activity.isFinishing()) return;
                        if (backup == null) { Toast.makeText(activity, "That file is not a Photonest settings export", Toast.LENGTH_LONG).show(); return; }
                        int[] n = SettingsBackupManager.count(backup);
                        showConfirm(activity, "Import settings?",
                                "This will write " + n[0] + " settings and " + n[1] + " flag overrides from the file.\n\n"
                                        + "• Values already set here are replaced where the file has them.\n"
                                        + "• Settings the file does not mention are kept.\n"
                                        + "• Google Photos restarts to apply them.",
                                "Import", () -> {
                                    int applied = SettingsBackupManager.apply(activity, backup);
                                    Toast.makeText(activity, "Imported " + applied + " values. Restarting…", Toast.LENGTH_SHORT).show();
                                    app.morphe.extension.shared.Utils.runOnMainThreadDelayed(
                                            () -> app.morphe.extension.shared.Utils.restartApp(activity.getApplicationContext()), 900);
                                });
                    });
                }, "photonest-settings-import").start();
            });
            f.openDocument(new String[]{"application/json", "text/plain", "application/octet-stream"});
        } catch (Throwable t) {
            Toast.makeText(activity, "Could not open the file picker on this device", Toast.LENGTH_LONG).show();
        }
    }
}
