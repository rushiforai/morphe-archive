package app.morphe.extension.shared.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Environment;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.gphotos.usbscanner.UsbScannerActivity;
import app.morphe.extension.gphotos.usbscanner.UsbScannerConfig;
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
import app.morphe.extension.shared.patches.privacy.PrivacyShieldHelper;
import app.morphe.extension.shared.patches.privacy.SharePrivacyHook;
import app.morphe.extension.shared.patches.toolkit.ExportForegroundService;
import app.morphe.extension.shared.patches.toolkit.ExportQueueDialog;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger;
import app.morphe.extension.shared.patches.toolkit.MediaExportEngine;
import app.morphe.extension.shared.patches.toolkit.NativeToolkitDialog;
import app.morphe.extension.shared.patches.toolkit.StorageScanner;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;

/**
 * Full-screen OLED/Light Material 3 Hub for Morphe Google Photos.
 * Features unified Hub Switcher (Settings | Toolkit | Queue), live Storage & Export Status Hero,
 * one-tap Quick Launch tiles, inline real-time Settings Search, and grouped live-updating cards.
 */
public final class MorpheSettingsScreen {

    private static final String MORPHE_VERSION = "v" + Utils.getPatchesReleaseVersion();
    private static final String GITHUB_URL = "https://github.com/mahfujarr/morphe-google-photos";
    private static final ExecutorService STATS_EXEC = Executors.newSingleThreadExecutor();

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
        MorpheUiPrimitives.applyWindowChrome(dialog.getWindow(), theme);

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
        int sidePad = (int) (16 * density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.surface);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // ─────────────────────────────────────────────────────────────────────
        // Top Header + Sticky Unified Hub Switcher
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout headerChrome = new LinearLayout(activity);
        headerChrome.setOrientation(LinearLayout.VERTICAL);
        headerChrome.setBackgroundColor(theme.surface);

        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        int topBasePad = (int) (8 * density);
        topBar.setPadding(sidePad, topBasePad, sidePad, (int) (6 * density));

        Drawable backDrawable = PhenotypeFlagManager.getStockDrawable(activity, "quantum_gm_ic_arrow_back_vd_theme_24", theme.textPrimary);
        if (backDrawable == null) {
            backDrawable = new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_ARROW_BACK, theme.textPrimary);
        }
        View btnBack = MorpheUiPrimitives.createHeaderIconButton(
                activity, backDrawable, density, theme, "Navigate back", () -> {
                    if (onBack != null) onBack.run();
                });
        ((LinearLayout.LayoutParams) btnBack.getLayoutParams()).setMargins((int) (-8 * density), 0, (int) (4 * density), 0);
        topBar.addView(btnBack);

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText("Morphe");
        tvTitle.setTextSize(20f);
        tvTitle.setTextColor(theme.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        titleCol.addView(tvTitle);

        TextView tvVer = new TextView(activity);
        tvVer.setText(MORPHE_VERSION + " • Control Hub");
        tvVer.setTextSize(12f);
        tvVer.setTextColor(theme.textSecondary);
        titleCol.addView(tvVer);

        topBar.addView(titleCol);
        headerChrome.addView(topBar);

        final boolean toolkitIncluded = ToolkitBindings.isPatchIncluded();

        final FrameLayout hubSlot = new FrameLayout(activity);
        LinearLayout.LayoutParams hubSlotLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hubSlotLp.setMargins(sidePad, (int) (2 * density), sidePad, (int) (10 * density));
        hubSlot.setLayoutParams(hubSlotLp);
        if (!toolkitIncluded) {
            hubSlot.setVisibility(View.GONE);
        }
        headerChrome.addView(hubSlot);

        View topDivider = new View(activity);
        topDivider.setBackgroundColor(theme.outline);
        topDivider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1, density)));
        headerChrome.addView(topDivider);
        root.addView(headerChrome);

        // ─────────────────────────────────────────────────────────────────────
        // Scrollable Content
        // ─────────────────────────────────────────────────────────────────────
        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int bottomBasePad = (int) (28 * density);
        content.setPadding(sidePad, (int) (14 * density), sidePad, bottomBasePad);

        // ─────────────────────────────────────────────────────────────────────
        // 1. Search Input Bar (Filters all settings live)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout searchWrap = new LinearLayout(activity);
        searchWrap.setOrientation(LinearLayout.HORIZONTAL);
        searchWrap.setGravity(Gravity.CENTER_VERTICAL);
        searchWrap.setMinimumHeight((int) (48 * density));
        searchWrap.setPadding((int) (14 * density), (int) (4 * density), (int) (8 * density), (int) (4 * density));
        searchWrap.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.searchInputBg, theme.cardBorder, (int) Math.max(1, density), 14 * density));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMargins(0, 0, 0, (int) (14 * density));
        searchWrap.setLayoutParams(swLp);

        ImageView ivSearch = new ImageView(activity);
        ivSearch.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_SEARCH, theme.textSecondary));
        LinearLayout.LayoutParams isLp = new LinearLayout.LayoutParams((int) (18 * density), (int) (18 * density));
        isLp.rightMargin = (int) (10 * density);
        ivSearch.setLayoutParams(isLp);
        searchWrap.addView(ivSearch);

        EditText etSearch = new EditText(activity);
        etSearch.setHint("Search settings, backup, flags, logs...");
        etSearch.setHintTextColor(theme.textTertiary);
        etSearch.setTextColor(theme.textPrimary);
        etSearch.setTextSize(14f);
        etSearch.setSingleLine(true);
        etSearch.setBackground(null);
        etSearch.setPadding(0, (int) (6 * density), 0, (int) (6 * density));
        etSearch.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        searchWrap.addView(etSearch);

        View btnClearSearch = MorpheUiPrimitives.createHeaderIconButton(
                activity,
                new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, theme.textSecondary),
                density, theme, "Clear search", () -> etSearch.setText(""));
        btnClearSearch.setVisibility(View.GONE);
        searchWrap.addView(btnClearSearch);

        content.addView(searchWrap);

        // ─────────────────────────────────────────────────────────────────────
        // 2. Top Hub Container (Hidden when search query is non-empty)
        // ─────────────────────────────────────────────────────────────────────
        LinearLayout hubTopSection = new LinearLayout(activity);
        hubTopSection.setOrientation(LinearLayout.VERTICAL);

        // Live Status Hero Card
        LinearLayout heroCard = new LinearLayout(activity);
        heroCard.setOrientation(LinearLayout.VERTICAL);
        int hPad = (int) (16 * density);
        heroCard.setPadding(hPad, hPad, hPad, hPad);
        heroCard.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.headerCardBg, theme.cardBorder, (int) Math.max(1, density), 18 * density));
        LinearLayout.LayoutParams hcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hcLp.setMargins(0, 0, 0, (int) (12 * density));
        heroCard.setLayoutParams(hcLp);

        LinearLayout heroHeader = new LinearLayout(activity);
        heroHeader.setOrientation(LinearLayout.HORIZONTAL);
        heroHeader.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout heroIconBox = new FrameLayout(activity);
        int hibSize = (int) (42 * density);
        LinearLayout.LayoutParams hibLp = new LinearLayout.LayoutParams(hibSize, hibSize);
        hibLp.rightMargin = (int) (12 * density);
        heroIconBox.setLayoutParams(hibLp);
        heroIconBox.setBackground(MorpheUiPrimitives.roundedDrawable(theme.primaryContainer, 12 * density));

        ImageView ivHero = new ImageView(activity);
        ivHero.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_STORAGE, theme.onPrimaryContainer));
        heroIconBox.addView(ivHero, new FrameLayout.LayoutParams((int) (22 * density), (int) (22 * density), Gravity.CENTER));
        heroHeader.addView(heroIconBox);

        LinearLayout heroTitleCol = new LinearLayout(activity);
        heroTitleCol.setOrientation(LinearLayout.VERTICAL);
        heroTitleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvHeroTitle = new TextView(activity);
        tvHeroTitle.setTextSize(16f);
        tvHeroTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvHeroTitle.setTextColor(theme.textPrimary);
        heroTitleCol.addView(tvHeroTitle);

        TextView tvHeroSub = new TextView(activity);
        tvHeroSub.setTextSize(13f);
        tvHeroSub.setTextColor(theme.textSecondary);
        tvHeroSub.setLineSpacing(0, 1.2f);
        heroTitleCol.addView(tvHeroSub);
        heroHeader.addView(heroTitleCol);

        TextView btnHeroAction = new TextView(activity);
        btnHeroAction.setTextSize(12f);
        btnHeroAction.setTypeface(null, Typeface.BOLD);
        btnHeroAction.setGravity(Gravity.CENTER);
        btnHeroAction.setMinimumHeight((int) (36 * density));
        btnHeroAction.setPadding((int) (12 * density), (int) (6 * density), (int) (12 * density), (int) (6 * density));
        btnHeroAction.setClickable(true);
        btnHeroAction.setFocusable(true);
        heroHeader.addView(btnHeroAction);
        heroCard.addView(heroHeader);

        ProgressBar heroProgress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        heroProgress.setMax(1000);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            heroProgress.setProgressTintList(ColorStateList.valueOf(theme.primary));
            heroProgress.setProgressBackgroundTintList(ColorStateList.valueOf(theme.card));
        }
        LinearLayout.LayoutParams hpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (6 * density));
        hpLp.setMargins(0, (int) (12 * density), 0, 0);
        heroProgress.setLayoutParams(hpLp);
        heroProgress.setVisibility(View.GONE);
        heroCard.addView(heroProgress);

        // Live 2-Tile Storage Telemetry Strip inside Hero (no duplicated Backup/Flag settings here)
        LinearLayout metricsGrid = new LinearLayout(activity);
        metricsGrid.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mgLp.topMargin = (int) (12 * density);
        metricsGrid.setLayoutParams(mgLp);

        TextView tvMetricFree = createMetricTile(activity, density, theme);
        TextView tvMetricExported = createMetricTile(activity, density, theme);
        ((LinearLayout.LayoutParams) tvMetricFree.getLayoutParams()).rightMargin = (int) (8 * density);
        metricsGrid.addView(tvMetricFree);
        metricsGrid.addView(tvMetricExported);

        heroCard.addView(metricsGrid);
        hubTopSection.addView(heroCard);
        if (!toolkitIncluded) {
            hubTopSection.setVisibility(View.GONE);
        }
        content.addView(hubTopSection);

        Runnable openToolkit = () -> {
            if (isDialog && onBack != null) onBack.run();
            NativeToolkitDialog.show(activity);
        };
        Runnable openQueue = () -> {
            if (isDialog && onBack != null) onBack.run();
            ExportQueueDialog.show(activity);
        };

        // Track sections for Search & Live State Refresh
        List<SectionHolder> sections = new ArrayList<>();
        final Runnable[] refreshStateRef = new Runnable[1];

        // Track dynamic row subtitle TextViews
        final TextView[] tvBackupSubRef = new TextView[1];
        final TextView[] tvDcimDecouplingSubRef = new TextView[1];
        final TextView[] tvPhotosOnlySubRef = new TextView[1];
        final TextView[] tvTimelineSubRef = new TextView[1];
        final TextView[] tvFloatingBarSubRef = new TextView[1];
        final TextView[] tvFlagsSubRef = new TextView[1];

        // ─────────────────────────────────────────────────────────────────────
        // Section A: Media, Backup & Timeline
        // ─────────────────────────────────────────────────────────────────────
        boolean hasBackupSpoof = DeviceSpoofHelper.isPatchIncluded();
        boolean hasDcimControl = LocalCreationDownloader.isDcimControlIncluded();
        boolean hasPhotosOnly = PhotosOnlyBackupFilter.isPatchIncluded();
        boolean hasTimelineFilter = PhotosTimelineFilter.isPatchIncluded();
        boolean hasUsbScanner = UsbScannerConfig.isPatchIncluded();
        if (hasBackupSpoof || hasDcimControl || hasPhotosOnly || hasTimelineFilter || hasUsbScanner) {
            SectionHolder secMedia = addSection(content, activity, density, theme, "Media & Backup");

            if (hasBackupSpoof) {
                SettingRowView rowBackup = createPreferenceRow(activity, density, theme,
                        "quantum_gm_ic_backup_vd_theme_24", MaterialVectorDrawable.TYPE_CLOUD,
                        "Backup Storage Profile",
                        DeviceSpoofHelper.getProfileDisplayName(),
                        theme.primary,
                        () -> showBackupProfileDialog(activity, refreshStateRef[0], theme));
                tvBackupSubRef[0] = rowBackup.subtitle;
                addRowToSection(secMedia, rowBackup, "backup spoof pixel unlimited storage profile");
            }

            if (hasDcimControl) {
                boolean dcimDecoupled = LocalCreationDownloader.isDcimDecouplingEnabled();
                SettingRowView rowDcimDecouple = createSwitchRow(activity, density, theme,
                        "quantum_gm_ic_folder_vd_theme_24", MaterialVectorDrawable.TYPE_FOLDER,
                        "Decouple DCIM folders",
                        dcimDecoupled
                                ? "ON — Subfolders under DCIM (e.g. bursts) back up separately"
                                : "OFF — Subfolders under DCIM inherit Camera backup",
                        dcimDecoupled,
                        (buttonView, isChecked) -> {
                            LocalCreationDownloader.setDcimDecouplingEnabled(activity, isChecked);
                            if (refreshStateRef[0] != null) refreshStateRef[0].run();
                            Toast.makeText(activity, isChecked
                                            ? "DCIM folder decoupling: ON"
                                            : "DCIM folder decoupling: OFF",
                                    Toast.LENGTH_SHORT).show();
                        });
                tvDcimDecouplingSubRef[0] = rowDcimDecouple.subtitle;
                addRowToSection(secMedia, rowDcimDecouple, "dcim camera folder decoupling burst xperia inherit");
            }

            if (hasPhotosOnly) {
                SettingRowView rowPhotosOnly = createSwitchRow(activity, density, theme,
                        "quantum_gm_ic_image_vd_theme_24", MaterialVectorDrawable.TYPE_PHOTO,
                        "Upload photos only",
                        PhotosOnlyBackupFilter.isEnabled()
                                ? "ON — Automatic backup skips videos"
                                : "OFF — Photos and videos back up normally",
                        PhotosOnlyBackupFilter.isEnabled(),
                        (buttonView, isChecked) -> {
                            PhotosOnlyBackupFilter.setEnabled(activity, isChecked);
                            if (refreshStateRef[0] != null) refreshStateRef[0].run();
                            Toast.makeText(activity, isChecked
                                            ? "Upload photos only: ON"
                                            : "Upload photos only: OFF",
                                    Toast.LENGTH_SHORT).show();
                        });
                tvPhotosOnlySubRef[0] = rowPhotosOnly.subtitle;
                addRowToSection(secMedia, rowPhotosOnly, "upload photos only skip video backup filter");
            }

            if (hasTimelineFilter) {
                SettingRowView rowTimeline = createPreferenceRow(activity, density, theme,
                        "quantum_gm_ic_folder_vd_theme_24", MaterialVectorDrawable.TYPE_FOLDER,
                        "Customize timeline folders",
                        PhotosTimelineFilter.getModeSummary(),
                        theme.primary,
                        () -> PhotosTimelineFilter.showFolderPickerDialog(activity, theme));
                tvTimelineSubRef[0] = rowTimeline.subtitle;
                addRowToSection(secMedia, rowTimeline, "timeline folders camera screenshots hide show exclude allowlist blocklist");
            }
            if (hasUsbScanner) {
                addRowToSection(secMedia, createPreferenceRow(activity, density, theme,
                                "quantum_gm_ic_folder_vd_theme_24", MaterialVectorDrawable.TYPE_FOLDER,
                                "USB & External Storage Scanner",
                                "Index USB OTG drives, SD cards & SAF folders (also lifts >200MB backup cap)",
                                theme.primary,
                                () -> activity.startActivity(new Intent(activity, UsbScannerActivity.class))),
                        "usb otg external storage saf scanner 200mb limit pendrive sdcard");
            }
            sections.add(secMedia);
        }

        // ─────────────────────────────────────────────────────────────────────
        // Section B: Interface & Experiments
        // ─────────────────────────────────────────────────────────────────────
        boolean hasFloatingBar = FloatingTabBarHelper.isPatchIncluded();
        boolean hasFlagManager = PhenotypeFlagManager.isPatchIncluded();
        SectionHolder secInterface = addSection(content, activity, density, theme, "Interface & Experiments");

        boolean m3Enabled = MorpheUiPrimitives.isPhotosM3ThemeEnabled(activity);
        SettingRowView rowTheme = createSwitchRow(activity, density, theme,
                "quantum_gm_ic_palette_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                "Dynamic Material You Theme",
                m3Enabled
                        ? "ON — Match Google Photos Material 3 colors"
                        : "OFF — Use Morphe OLED Dark / Light palette",
                m3Enabled,
                (buttonView, isChecked) -> {
                    MorpheUiPrimitives.setPhotosM3ThemeEnabled(activity, isChecked);
                    if (onBack != null) onBack.run();
                    show(activity);
                });
        addRowToSection(secInterface, rowTheme, "theme material you dynamic colors oled dark palette");

        if (hasFloatingBar) {
            SettingRowView rowFloating = createPreferenceRow(activity, density, theme,
                    "quantum_gm_ic_dock_to_bottom_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                    "Floating Menu Bar Style",
                    FloatingTabBarHelper.getModeDisplayName(activity),
                    theme.primary,
                    () -> showFloatingBarModeDialog(activity, refreshStateRef[0], theme));
            tvFloatingBarSubRef[0] = rowFloating.subtitle;
            addRowToSection(secInterface, rowFloating, "floating menu bar navigation tabs compact stock minimal");
        }

        if (hasFlagManager) {
            SettingRowView rowFlags = createPreferenceRow(activity, density, theme,
                    "quantum_gm_ic_tune_vd_theme_24", MaterialVectorDrawable.TYPE_TUNE,
                    "In-App Flag Manager",
                    "Search, filter, and override phenotype feature flags",
                    theme.primary,
                    () -> PhenotypeFlagManager.showFlagManagerDialog(activity));
            tvFlagsSubRef[0] = rowFlags.subtitle;
            addRowToSection(secInterface, rowFlags, "flags phenotype overrides search experiments");

            addRowToSection(secInterface, createPreferenceRow(activity, density, theme,
                            "quantum_gm_ic_auto_awesome_vd_theme_24", MaterialVectorDrawable.TYPE_PRESETS,
                            "Curated Flag Presets",
                            "One-tap Ultra Pixel, Modern UI, and Editor bundles",
                            theme.primary,
                            () -> PhenotypeFlagManager.showCuratedPresetsDialog(activity, refreshStateRef[0])),
                    "presets ultra pixel modern ui curated");

            addRowToSection(secInterface, createPreferenceRow(activity, density, theme,
                            "quantum_gm_ic_restore_vd_theme_24", MaterialVectorDrawable.TYPE_RESTART,
                            "Reset All Flag Overrides",
                            "Clear custom phenotype flags and restore stock defaults",
                            MorpheUiPrimitives.dangerFg(theme),
                            () -> showResetFlagsDialog(activity, refreshStateRef[0], theme)),
                    "reset clear flags restore defaults");
        }
        sections.add(secInterface);

        if (SharePrivacyHook.isPatchIncluded()) {
            SectionHolder secPrivacy = addSection(content, activity, density, theme, "Privacy & Clean Share");

            boolean linkSanOn = SharePrivacyHook.isLinkSanitizerEnabled(activity);
            final TextView[] tvLinkSubRef = new TextView[1];
            SettingRowView rowLinkSan = createSwitchRow(activity, density, theme,
                    "quantum_gm_ic_link_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Strip tracking link params",
                    linkSanOn
                            ? "ON — Removes utm_*, fbclid, gclid, si, igsh from shared URLs"
                            : "OFF — Shared links are left untouched",
                    linkSanOn,
                    (buttonView, isChecked) -> {
                        SharePrivacyHook.setLinkSanitizerEnabled(activity, isChecked);
                        if (tvLinkSubRef[0] != null) {
                            tvLinkSubRef[0].setText(isChecked
                                    ? "ON — Removes utm_*, fbclid, gclid, si, igsh from shared URLs"
                                    : "OFF — Shared links are left untouched");
                        }
                    });
            tvLinkSubRef[0] = rowLinkSan.subtitle;
            addRowToSection(secPrivacy, rowLinkSan, "privacy link sanitizer utm fbclid gclid si igsh tracking share");

            boolean cleanExifOn = SharePrivacyHook.isCleanShareExifEnabled(activity);
            final TextView[] tvExifSubRef = new TextView[1];
            SettingRowView rowCleanExif = createSwitchRow(activity, density, theme,
                    "quantum_gm_ic_visibility_off_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Clean Share EXIF & GPS",
                    cleanExifOn
                            ? "ON — Strips GPS, camera EXIF, XMP, IPTC & Motion trailers on JPEG share"
                            : "OFF — Original photo metadata is shared untouched",
                    cleanExifOn,
                    (buttonView, isChecked) -> {
                        SharePrivacyHook.setCleanShareExifEnabled(activity, isChecked);
                        if (tvExifSubRef[0] != null) {
                            tvExifSubRef[0].setText(isChecked
                                    ? "ON — Strips GPS, camera EXIF, XMP, IPTC & Motion trailers on JPEG share"
                                    : "OFF — Original photo metadata is shared untouched");
                        }
                    });
            tvExifSubRef[0] = rowCleanExif.subtitle;
            addRowToSection(secPrivacy, rowCleanExif, "clean share exif gps xmp iptc motion photo metadata scrub privacy");

            boolean shieldOn = PrivacyShieldHelper.isRecentsShieldEnabled(activity);
            final TextView[] tvShieldSubRef = new TextView[1];
            SettingRowView rowShield = createSwitchRow(activity, density, theme,
                    "quantum_gm_ic_lock_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Recents privacy shield (FLAG_SECURE)",
                    shieldOn
                            ? "ON — Blurs/hides Photos preview in Recents & screenshots"
                            : "OFF — System Recents thumbnail is visible",
                    shieldOn,
                    (buttonView, isChecked) -> {
                        PrivacyShieldHelper.setRecentsShieldEnabled(activity, isChecked);
                        PrivacyShieldHelper.syncWindowShield(activity);
                        if (tvShieldSubRef[0] != null) {
                            tvShieldSubRef[0].setText(isChecked
                                    ? "ON — Blurs/hides Photos preview in Recents & screenshots"
                                    : "OFF — System Recents thumbnail is visible");
                        }
                    });
            tvShieldSubRef[0] = rowShield.subtitle;
            addRowToSection(secPrivacy, rowShield, "recents shield flag_secure screenshot privacy blur");

            boolean appLockOn = PrivacyShieldHelper.isAppLockEnabled(activity);
            final TextView[] tvAppLockSubRef = new TextView[1];
            SettingRowView rowAppLock = createSwitchRow(activity, density, theme,
                    "quantum_gm_ic_fingerprint_vd_theme_24", MaterialVectorDrawable.TYPE_SHIELD,
                    "Biometric app lock",
                    appLockOn
                            ? "ON — Requires strong biometrics/PIN when opening Photos"
                            : "OFF — Photos opens directly without extra lock",
                    appLockOn,
                    (buttonView, isChecked) -> {
                        PrivacyShieldHelper.setAppLockEnabled(activity, isChecked);
                        if (tvAppLockSubRef[0] != null) {
                            tvAppLockSubRef[0].setText(isChecked
                                    ? "ON — Requires strong biometrics/PIN when opening Photos"
                                    : "OFF — Photos opens directly without extra lock");
                        }
                    });
            tvAppLockSubRef[0] = rowAppLock.subtitle;
            addRowToSection(secPrivacy, rowAppLock, "app lock biometric fingerprint pin security");

            sections.add(secPrivacy);
        }

        // ─────────────────────────────────────────────────────────────────────
        // Section C: AI, Diagnostics & Cache
        // ─────────────────────────────────────────────────────────────────────
        SectionHolder secAdvanced = addSection(content, activity, density, theme, "AI, Diagnostics & Cache");

        if (PhotosModelSeeder.isPatchIncluded()) {
            addRowToSection(secAdvanced, createPreferenceRow(activity, density, theme,
                            "quantum_gm_ic_cloud_download_vd_theme_24", MaterialVectorDrawable.TYPE_DOWNLOAD,
                            "AI & ML Model Manager",
                            "Inspect and seed Gemini Nano, Magic Eraser, and segmentation assets",
                            theme.primary,
                            () -> PhotosModelSeeder.showModelManagerDialog(activity)),
                    "ai ml model manager gemini nano magic eraser seed");
        }

        addRowToSection(secAdvanced, createPreferenceRow(activity, density, theme,
                        "quantum_gm_ic_notes_vd_theme_24", MaterialVectorDrawable.TYPE_LOGS,
                        "Diagnostics & Session Logs",
                        "Live logcat stream, phenotype inspector, and bug report export",
                        theme.primary,
                        () -> DiagnosticsDialog.show(activity)),
                "diagnostics logs logcat dump system debug");

        if (toolkitIncluded) {
            addRowToSection(secAdvanced, createPreferenceRow(activity, density, theme,
                            "quantum_gm_ic_delete_vd_theme_24", MaterialVectorDrawable.TYPE_DELETE,
                            "Storage & Cache Cleaner",
                            "Purge toolkit thumbnail memory cache and temporary export artifacts",
                            theme.primary, () -> {
                                NativeToolkitDialog.clearCache();
                                Toast.makeText(activity, "Morphe: Thumbnail and temporary cache cleared", Toast.LENGTH_SHORT).show();
                            }),
                    "cache cleaner thumbnail purge temporary");
        }

        if (LocalCreationDownloader.isPatchIncluded()) {
            addRowToSection(secAdvanced, createPreferenceRow(activity, density, theme,
                            "quantum_gm_ic_auto_awesome_mosaic_vd_theme_24", MaterialVectorDrawable.TYPE_SYNC,
                            "Reset MFY Creations Save Status",
                            "Restore Made-For-You cards in Create tab without deleting files",
                            theme.primary,
                            () -> showClearMfyDialog(activity)),
                    "mfy made for you creations reset registry");

            addRowToSection(secAdvanced, createPreferenceRow(activity, density, theme,
                            "quantum_gm_ic_history_vd_theme_24", MaterialVectorDrawable.TYPE_RESTART,
                            "Reset Story Creations Save Status",
                            "Restore download buttons on Memories and Story highlights",
                            theme.primary,
                            () -> showClearStoryDialog(activity)),
                    "story memories creations reset registry");
        }
        sections.add(secAdvanced);

        // ─────────────────────────────────────────────────────────────────────
        // Section E: About
        // ─────────────────────────────────────────────────────────────────────
        SectionHolder secAbout = addSection(content, activity, density, theme, "About");

        addRowToSection(secAbout, createPreferenceRow(activity, density, theme,
                        "quantum_gm_ic_info_vd_theme_24", MaterialVectorDrawable.TYPE_TAG,
                        "Morphe for Google Photos",
                        MORPHE_VERSION + " • Originally by Akash Sriram",
                        theme.primary, null),
                "about version morphe build creator akash sriram");

        addRowToSection(secAbout, createPreferenceRow(activity, density, theme,
                        "quantum_gm_ic_open_in_new_vd_theme_24", MaterialVectorDrawable.TYPE_SHARE,
                        "GitHub Repository",
                        "Maintained by Mahfujar Rahman",
                        theme.primary, () -> {
                            try {
                                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)));
                            } catch (Throwable t) {
                                Toast.makeText(activity, "Unable to open link: " + GITHUB_URL, Toast.LENGTH_SHORT).show();
                            }
                        }),
                "github source repository updates issues maintainer mahfujar rahman");
        sections.add(secAbout);

        // Empty search state
        TextView tvSearchEmpty = new TextView(activity);
        tvSearchEmpty.setText("No settings matched your search.");
        tvSearchEmpty.setTextSize(14f);
        tvSearchEmpty.setTextColor(theme.textSecondary);
        tvSearchEmpty.setGravity(Gravity.CENTER);
        tvSearchEmpty.setPadding(0, (int) (32 * density), 0, (int) (32 * density));
        tvSearchEmpty.setVisibility(View.GONE);
        content.addView(tvSearchEmpty);

        // Wire Search Filtering
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String q = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                btnClearSearch.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
                hubTopSection.setVisibility(toolkitIncluded && q.isEmpty() ? View.VISIBLE : View.GONE);

                int visibleSections = 0;
                for (SectionHolder sec : sections) {
                    int visibleInSec = 0;
                    SettingRowHolder lastVisible = null;
                    for (SettingRowHolder row : sec.rows) {
                        boolean match = q.isEmpty() || row.searchBlob.contains(q);
                        row.rowView.setVisibility(match ? View.VISIBLE : View.GONE);
                        if (row.dividerAbove != null) {
                            row.dividerAbove.setVisibility(match && lastVisible != null ? View.VISIBLE : View.GONE);
                        }
                        if (match) {
                            visibleInSec++;
                            lastVisible = row;
                        }
                    }
                    boolean showSec = visibleInSec > 0;
                    sec.header.setVisibility(showSec ? View.VISIBLE : View.GONE);
                    sec.card.setVisibility(showSec ? View.VISIBLE : View.GONE);
                    if (showSec) visibleSections++;
                }
                tvSearchEmpty.setVisibility(!q.isEmpty() && visibleSections == 0 ? View.VISIBLE : View.GONE);
            }
        });

        // ─────────────────────────────────────────────────────────────────────
        // Live Data Sync (Engine Snapshot + Local Export Dir + Free Space + Prefs)
        // ─────────────────────────────────────────────────────────────────────
        final long[] localExportStats = new long[]{-1L, 0L}; // [fileCount, totalBytes]
        refreshStateRef[0] = () -> {
            if (toolkitIncluded) {
                ExportSessionLedger.SessionSnapshot snap = MediaExportEngine.getInstance(activity).getSnapshot();
                int remaining = snap.pendingCount + snap.activeCount;
                boolean isRunning = snap.state == ExportSessionLedger.SessionState.RUNNING && remaining > 0;
                boolean isPaused = snap.state == ExportSessionLedger.SessionState.PAUSED && remaining > 0;

                // Hub Switcher live badge
                hubSlot.removeAllViews();
                hubSlot.addView(MorpheUiPrimitives.buildHubSwitcher(
                        activity, density, theme, MorpheUiPrimitives.HUB_SETTINGS,
                        (isRunning || isPaused) ? remaining : 0, isPaused,
                        null, openToolkit, openQueue));

                // Real free device space + export folder MediaStore totals
                long freeBytes = StorageScanner.getAvailableDeviceBytes();
                tvMetricFree.setText("Device Free\n" + StorageScanner.formatBytes(freeBytes));
                if (localExportStats[0] >= 0L) {
                    tvMetricExported.setText("Export Folder\n" + localExportStats[0] + " files • "
                            + StorageScanner.formatBytes(localExportStats[1]));
                } else {
                    tvMetricExported.setText("Export Folder\nScanning...");
                }

                // Hero card live state (shows CTA only when export is active/paused)
                if (isRunning) {
                    tvHeroTitle.setText("Export Active • " + snap.doneCount + " / " + snap.totalCount);
                    String speedStr = snap.speedMBs >= 0.1 ? String.format(Locale.US, " • %.1f MB/s", snap.speedMBs) : "";
                    String etaStr = MediaExportEngine.formatEta(snap.etaSeconds);
                    tvHeroSub.setText(MediaExportEngine.formatBytes(snap.downloadedBytes) + " / "
                            + MediaExportEngine.formatBytes(snap.totalEstimatedBytes)
                            + speedStr + (etaStr.isEmpty() ? "" : " • " + etaStr));
                    heroProgress.setVisibility(View.VISIBLE);
                    heroProgress.setProgress((int) Math.min(1000L,
                            (snap.downloadedBytes * 1000L) / Math.max(1L, snap.totalEstimatedBytes)));
                    btnHeroAction.setVisibility(View.VISIBLE);
                    btnHeroAction.setText("Pause");
                    btnHeroAction.setTextColor(theme.onPrimaryContainer);
                    btnHeroAction.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                            theme.primaryContainer, 0x225AE3CF, theme.cardBorderActive, (int) Math.max(1, density), 12 * density));
                    btnHeroAction.setOnClickListener(v -> {
                        ExportForegroundService.pauseExport(activity);
                        refreshStateRef[0].run();
                    });
                } else if (isPaused) {
                    tvHeroTitle.setText("Export Paused • " + snap.doneCount + " / " + snap.totalCount);
                    tvHeroSub.setText(remaining + " item(s) waiting • "
                            + MediaExportEngine.formatBytes(snap.downloadedBytes) + " saved so far");
                    heroProgress.setVisibility(View.VISIBLE);
                    heroProgress.setProgress((int) Math.min(1000L,
                            (snap.downloadedBytes * 1000L) / Math.max(1L, snap.totalEstimatedBytes)));
                    btnHeroAction.setVisibility(View.VISIBLE);
                    btnHeroAction.setText("Resume");
                    btnHeroAction.setTextColor(theme.onPrimary);
                    btnHeroAction.setBackground(MorpheUiPrimitives.ripplePillDrawable(
                            theme.primary, 0x22FFFFFF, theme.primary, 0, 12 * density));
                    btnHeroAction.setOnClickListener(v -> {
                        ExportForegroundService.resumeExport(activity);
                        refreshStateRef[0].run();
                    });
                } else {
                    tvHeroTitle.setText("Device Ready for Batch Export");
                    long safeCap = Math.max(0L, freeBytes - app.morphe.extension.shared.patches.toolkit.ToolkitBatchPlanner.DEFAULT_RESERVE_BYTES);
                    tvHeroSub.setText(StorageScanner.formatBytes(safeCap)
                            + " safe batch headroom (keeps 5 GB free reserve)");
                    heroProgress.setVisibility(View.GONE);
                    btnHeroAction.setVisibility(View.GONE);
                }
            }

            // Row dynamic summaries
            if (tvBackupSubRef[0] != null) tvBackupSubRef[0].setText(DeviceSpoofHelper.getProfileDisplayName());
            if (tvDcimDecouplingSubRef[0] != null) {
                tvDcimDecouplingSubRef[0].setText(LocalCreationDownloader.isDcimDecouplingEnabled()
                        ? "ON — Subfolders under DCIM (e.g. bursts) back up separately"
                        : "OFF — Subfolders under DCIM inherit Camera backup");
            }
            if (tvPhotosOnlySubRef[0] != null) {
                tvPhotosOnlySubRef[0].setText(PhotosOnlyBackupFilter.isEnabled()
                        ? "ON — Automatic backup skips videos"
                        : "OFF — Photos and videos back up normally");
            }
            if (tvTimelineSubRef[0] != null) {
                tvTimelineSubRef[0].setText(PhotosTimelineFilter.getModeSummary());
            }
            if (tvFloatingBarSubRef[0] != null) {
                tvFloatingBarSubRef[0].setText(FloatingTabBarHelper.getModeDisplayName(activity));
            }
            if (tvFlagsSubRef[0] != null) {
                tvFlagsSubRef[0].setText("Search, filter, and override phenotype feature flags");
            }
        };

        refreshStateRef[0].run();

        if (toolkitIncluded) {
            // Background scan of export folder stats via MediaStore (non-blocking)
            STATS_EXEC.execute(() -> {
                long[] stats = StorageScanner.getExportFolderSummary(activity);
                localExportStats[0] = stats[0];
                localExportStats[1] = stats[1];
                root.post(() -> {
                    if (refreshStateRef[0] != null) refreshStateRef[0].run();
                });
            });

            // Live queue updates while settings screen is attached
            final MediaExportEngine.EngineListener listener = new MediaExportEngine.EngineListener() {
                @Override
                public void onProgressUpdated(ExportSessionLedger.SessionSnapshot snapshot) {
                    root.post(() -> {
                        if (refreshStateRef[0] != null) refreshStateRef[0].run();
                    });
                }

                @Override
                public void onSessionFinished(ExportSessionLedger.SessionSnapshot snapshot) {
                    root.post(() -> {
                        if (refreshStateRef[0] != null) refreshStateRef[0].run();
                    });
                }
            };
            MediaExportEngine.getInstance(activity).addListener(listener);
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override
                public void onViewDetachedFromWindow(View v) {
                    MediaExportEngine.getInstance(activity).removeListener(listener);
                }
            });
        }

        scroll.addView(content);
        root.addView(scroll);

        int fallbackStatusPx = MorpheUiPrimitives.resolveFallbackStatusBarHeight(activity, density);
        MorpheUiPrimitives.applyEdgeToEdgeInsets(
                root, topBar, content, sidePad, topBasePad, bottomBasePad, fallbackStatusPx);

        return root;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Section & Card Builders
    // ─────────────────────────────────────────────────────────────────────────

    private static TextView createMetricTile(Activity activity, float density, Theme theme) {
        TextView tv = new TextView(activity);
        tv.setTextSize(12f);
        tv.setTextColor(theme.textPrimary);
        tv.setLineSpacing(2 * density, 1.15f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setPadding((int) (10 * density), (int) (8 * density), (int) (10 * density), (int) (8 * density));
        tv.setBackground(MorpheUiPrimitives.outlinedDrawable(
                theme.card, theme.cardBorder, (int) Math.max(1, density), 12 * density));
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return tv;
    }

    private static SectionHolder addSection(LinearLayout content, Activity activity, float density,
                                            Theme theme, String title) {
        TextView header = new TextView(activity);
        header.setText(title);
        header.setTextSize(13f);
        header.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        header.setTextColor(theme.primary);
        header.setPadding((int) (6 * density), (int) (14 * density), (int) (6 * density), (int) (6 * density));
        content.addView(header);

        LinearLayout card = MorpheUiPrimitives.createOutlinedCard(activity, density, theme);
        content.addView(card);
        return new SectionHolder(header, card);
    }

    private static void addRowToSection(SectionHolder sec, SettingRowView rowView, String keywords) {
        View div = null;
        if (!sec.rows.isEmpty()) {
            div = createItemDivider(sec.card.getContext(), sec.card.getResources().getDisplayMetrics().density,
                    Theme.get(sec.card.getContext()));
            sec.card.addView(div);
        }
        sec.card.addView(rowView.root);
        String blob = (rowView.titleText + " " + rowView.subtitleText + " " + keywords).toLowerCase(Locale.US);
        sec.rows.add(new SettingRowHolder(rowView.root, div, blob));
    }

    private static View createItemDivider(android.content.Context context, float density, Theme theme) {
        View div = new View(context);
        div.setBackgroundColor(MorpheUiPrimitives.hairlineColor(theme));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1, 0.75f * density));
        lp.setMargins((int) (68 * density), 0, (int) (16 * density), 0);
        div.setLayoutParams(lp);
        return div;
    }

    private static SettingRowView createPreferenceRow(Activity activity, float density, Theme theme,
                                                      String stockIcon, int fallbackType,
                                                      String title, String subtitle,
                                                      int iconTintColor, Runnable onClick) {
        return createBaseRow(activity, density, theme, stockIcon, fallbackType, title, subtitle,
                iconTintColor, false, false, null, onClick);
    }

    private static SettingRowView createSwitchRow(Activity activity, float density, Theme theme,
                                                  String stockIcon, int fallbackType,
                                                  String title, String subtitle,
                                                  boolean checked,
                                                  CompoundButton.OnCheckedChangeListener onCheckedChange) {
        return createBaseRow(activity, density, theme, stockIcon, fallbackType, title, subtitle,
                theme.primary, true, checked, onCheckedChange, null);
    }

    private static SettingRowView createBaseRow(Activity activity, float density, Theme theme,
                                                String stockIcon, int fallbackType,
                                                String title, String subtitle,
                                                int iconTintColor, boolean isSwitch, boolean checked,
                                                CompoundButton.OnCheckedChangeListener onCheckedChange,
                                                Runnable onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = (int) (16 * density);
        int padV = (int) (12 * density);
        row.setPadding(padH, padV, padH, padV);
        row.setMinimumHeight((int) (60 * density));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (isSwitch || onClick != null) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setBackground(MorpheUiPrimitives.rowRippleDrawable(theme));
        }

        FrameLayout iconBox = new FrameLayout(activity);
        int boxSize = (int) (40 * density);
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(boxSize, boxSize);
        boxLp.setMargins(0, 0, (int) (14 * density), 0);
        iconBox.setLayoutParams(boxLp);
        iconBox.setBackground(MorpheUiPrimitives.roundedDrawable(theme.card, 12 * density));

        ImageView iv = new ImageView(activity);
        Drawable iconDrawable = PhenotypeFlagManager.getStockDrawable(activity, stockIcon, iconTintColor);
        if (iconDrawable == null) {
            iconDrawable = new MaterialVectorDrawable(fallbackType, iconTintColor);
        }
        iv.setImageDrawable(iconDrawable);
        iconBox.addView(iv, new FrameLayout.LayoutParams((int) (20 * density), (int) (20 * density), Gravity.CENTER));
        row.addView(iconBox);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(15.5f);
        tvTitle.setTextColor(theme.textPrimary);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(subtitle != null ? subtitle : "");
        tvSub.setTextSize(13f);
        tvSub.setTextColor(theme.textSecondary);
        tvSub.setLineSpacing(0, 1.2f);
        if (subtitle == null || subtitle.isEmpty()) {
            tvSub.setVisibility(View.GONE);
        }
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.setMargins(0, (int) (2 * density), 0, 0);
        tvSub.setLayoutParams(subLp);
        textCol.addView(tvSub);
        row.addView(textCol);

        if (isSwitch) {
            Switch toggle = new Switch(activity);
            toggle.setChecked(checked);
            toggle.setOnCheckedChangeListener(onCheckedChange);
            LinearLayout.LayoutParams switchLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            switchLp.setMargins((int) (8 * density), 0, 0, 0);
            toggle.setLayoutParams(switchLp);
            row.addView(toggle);
            row.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked()));
        } else if (onClick != null) {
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
            row.setOnClickListener(v -> onClick.run());
        }

        return new SettingRowView(row, tvSub, title, subtitle != null ? subtitle : "");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Dialogs (Reset / Backup Profile / Floating Bar Style)
    // ─────────────────────────────────────────────────────────────────────────

    private static void showResetFlagsDialog(Activity activity, Runnable onUpdated, Theme theme) {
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
                    if (onUpdated != null) onUpdated.run();
                }),
                true
        ).show();
    }

    private static void showClearMfyDialog(Activity activity) {
        String msg = "This resets the saved status of Made-For-You creation cards in the Create tab.\n\n" +
                "• Your saved media in storage is NEVER deleted.\n" +
                "• Saved creation cards will restore 'Save' buttons in the carousel.";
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

    private static void showClearStoryDialog(Activity activity) {
        String msg = "This resets the saved status of Story and Memory highlight creations.\n\n" +
                "• Your saved media in storage is NEVER deleted.\n" +
                "• Story creations will show 'Save' buttons again.";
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

    private static void showBackupProfileDialog(Activity activity, Runnable onUpdated, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        String current = DeviceSpoofHelper.getSelectedProfile();
        final String[] selected = new String[]{current};

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (20 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (12 * density));

        TextView tvDesc = new TextView(activity);
        tvDesc.setText("Select the backup profile to spoof for Google Photos unlimited cloud storage:");
        tvDesc.setTextSize(13.5f);
        tvDesc.setTextColor(theme.textSecondary);
        tvDesc.setLineSpacing(0, 1.25f);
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
                "Dynamic: Original Quality -> Pixel XL, Storage Saver -> Pixel 5",
                DeviceSpoofHelper.PROFILE_AUTO.equals(selected[0]));

        View cardHybrid = createProfileOptionCard(
                activity, density, theme,
                "Hybrid — Pixel XL 4K + Pixel 10 AI",
                "Unlimited 4K Original backup (Pixel XL) + Pixel 10 Pro XL AI editor identity",
                DeviceSpoofHelper.PROFILE_HYBRID_4K_AI.equals(selected[0]));

        View cardXl = createProfileOptionCard(
                activity, density, theme,
                "Google Pixel XL",
                "Forced unmetered Original Quality • Quality selector hidden in Photos",
                DeviceSpoofHelper.PROFILE_PIXEL_XL.equals(selected[0]));

        View cardP5 = createProfileOptionCard(
                activity, density, theme,
                "Google Pixel 5",
                "Forced unmetered Storage Saver • Original Quality locked out",
                DeviceSpoofHelper.PROFILE_PIXEL_5.equals(selected[0]));

        View cardOriginal = createProfileOptionCard(
                activity, density, theme,
                "Original Device (Disabled)",
                "Spoofing disabled • Real device identity, all backup qualities active",
                DeviceSpoofHelper.PROFILE_ORIGINAL.equals(selected[0]));

        Runnable refreshSelection = () -> {
            updateOptionCardSelection(cardAuto, DeviceSpoofHelper.PROFILE_AUTO.equals(selected[0]), theme);
            updateOptionCardSelection(cardHybrid, DeviceSpoofHelper.PROFILE_HYBRID_4K_AI.equals(selected[0]), theme);
            updateOptionCardSelection(cardXl, DeviceSpoofHelper.PROFILE_PIXEL_XL.equals(selected[0]), theme);
            updateOptionCardSelection(cardP5, DeviceSpoofHelper.PROFILE_PIXEL_5.equals(selected[0]), theme);
            updateOptionCardSelection(cardOriginal, DeviceSpoofHelper.PROFILE_ORIGINAL.equals(selected[0]), theme);
        };

        cardAuto.setOnClickListener(v -> { selected[0] = DeviceSpoofHelper.PROFILE_AUTO; refreshSelection.run(); });
        cardHybrid.setOnClickListener(v -> { selected[0] = DeviceSpoofHelper.PROFILE_HYBRID_4K_AI; refreshSelection.run(); });
        cardXl.setOnClickListener(v -> { selected[0] = DeviceSpoofHelper.PROFILE_PIXEL_XL; refreshSelection.run(); });
        cardP5.setOnClickListener(v -> { selected[0] = DeviceSpoofHelper.PROFILE_PIXEL_5; refreshSelection.run(); });
        cardOriginal.setOnClickListener(v -> { selected[0] = DeviceSpoofHelper.PROFILE_ORIGINAL; refreshSelection.run(); });

        optionsContainer.addView(cardAuto);
        optionsContainer.addView(cardHybrid);
        optionsContainer.addView(cardXl);
        optionsContainer.addView(cardP5);
        optionsContainer.addView(cardOriginal);
        layout.addView(optionsContainer);

        TextView tvNotice = new TextView(activity);
        tvNotice.setText("Changing profiles restarts Google Photos to apply new device entitlements.");
        tvNotice.setTextSize(12f);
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
                        if (onUpdated != null) onUpdated.run();
                        Toast.makeText(activity, "Profile updated! Restarting Photos...", Toast.LENGTH_SHORT).show();
                        DeviceSpoofHelper.restartApp(activity);
                    }
                }
        ).show();
    }

    private static void showFloatingBarModeDialog(Activity activity, Runnable onUpdated, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        String current = FloatingTabBarHelper.getCurrentMode(activity);
        final String[] selected = new String[]{current};

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (20 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (12 * density));

        TextView tvDesc = new TextView(activity);
        tvDesc.setText("Choose how navigation tabs appear in the bottom floating menu bar:");
        tvDesc.setTextSize(13.5f);
        tvDesc.setTextColor(theme.textSecondary);
        tvDesc.setLineSpacing(0, 1.25f);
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
                FloatingTabBarHelper.MODE_STOCK.equalsIgnoreCase(selected[0]));

        View cardCompact = createProfileOptionCard(
                activity, density, theme,
                "Compact (Recommended)",
                "Active tab shows icon and label; unselected tabs collapse to icons",
                FloatingTabBarHelper.MODE_COMPACT.equalsIgnoreCase(selected[0]));

        View cardIconOnly = createProfileOptionCard(
                activity, density, theme,
                "Minimal (Icon Only)",
                "All navigation tabs display clean icons without text labels",
                FloatingTabBarHelper.MODE_ICON_ONLY.equalsIgnoreCase(selected[0]));

        Runnable refreshSelection = () -> {
            updateOptionCardSelection(cardStock, FloatingTabBarHelper.MODE_STOCK.equalsIgnoreCase(selected[0]), theme);
            updateOptionCardSelection(cardCompact, FloatingTabBarHelper.MODE_COMPACT.equalsIgnoreCase(selected[0]), theme);
            updateOptionCardSelection(cardIconOnly, FloatingTabBarHelper.MODE_ICON_ONLY.equalsIgnoreCase(selected[0]), theme);
        };

        cardStock.setOnClickListener(v -> { selected[0] = FloatingTabBarHelper.MODE_STOCK; refreshSelection.run(); });
        cardCompact.setOnClickListener(v -> { selected[0] = FloatingTabBarHelper.MODE_COMPACT; refreshSelection.run(); });
        cardIconOnly.setOnClickListener(v -> { selected[0] = FloatingTabBarHelper.MODE_ICON_ONLY; refreshSelection.run(); });

        optionsContainer.addView(cardStock);
        optionsContainer.addView(cardCompact);
        optionsContainer.addView(cardIconOnly);
        layout.addView(optionsContainer);

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Floating Menu Bar Style",
                layout,
                "Apply",
                () -> {
                    FloatingTabBarHelper.setBarMode(activity, selected[0]);
                    Toast.makeText(activity, "Menu bar style: " + FloatingTabBarHelper.getModeChipName(activity), Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) onUpdated.run();
                }
        ).show();
    }

    private static LinearLayout createProfileOptionCard(Activity activity, float density, Theme theme,
                                                         String title, String subtitle, boolean isSelected) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (14 * density);
        card.setPadding(pad, pad, pad, pad);
        card.setMinimumHeight((int) (56 * density));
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
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextColor(theme.textPrimary);
        card.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(subtitle);
        tvSub.setTextSize(12.5f);
        tvSub.setTextColor(theme.textSecondary);
        tvSub.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.setMargins(0, (int) (3 * density), 0, 0);
        tvSub.setLayoutParams(subLp);
        card.addView(tvSub);

        return card;
    }

    private static void updateOptionCardSelection(View card, boolean isSelected, Theme theme) {
        float density = card.getResources().getDisplayMetrics().density;
        int fill = isSelected ? theme.cardActive : theme.surfaceContainer;
        int stroke = isSelected ? theme.cardBorderActive : theme.cardBorder;
        int strokePx = isSelected ? (int) (2 * density) : (int) Math.max(1, density);
        int ripple = theme.isDark ? 0x225AE3CF : 0x16006A60;
        card.setBackground(MorpheUiPrimitives.ripplePillDrawable(fill, ripple, stroke, strokePx, 14 * density));
    }

    private static final class SectionHolder {
        final TextView header;
        final LinearLayout card;
        final List<SettingRowHolder> rows = new ArrayList<>();

        SectionHolder(TextView header, LinearLayout card) {
            this.header = header;
            this.card = card;
        }
    }

    private static final class SettingRowView {
        final LinearLayout root;
        final TextView subtitle;
        final String titleText;
        final String subtitleText;

        SettingRowView(LinearLayout root, TextView subtitle, String titleText, String subtitleText) {
            this.root = root;
            this.subtitle = subtitle;
            this.titleText = titleText;
            this.subtitleText = subtitleText;
        }
    }

    private static final class SettingRowHolder {
        final View rowView;
        final View dividerAbove;
        final String searchBlob;

        SettingRowHolder(View rowView, View dividerAbove, String searchBlob) {
            this.rowView = rowView;
            this.dividerAbove = dividerAbove;
            this.searchBlob = searchBlob;
        }
    }
}
