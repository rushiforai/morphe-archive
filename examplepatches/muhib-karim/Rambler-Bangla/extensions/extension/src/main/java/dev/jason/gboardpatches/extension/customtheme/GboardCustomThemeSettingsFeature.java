package dev.jason.gboardpatches.extension.customtheme;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Settings page that gates entry to the Custom Theme gallery and System Day/Night theme slots. */
public final class GboardCustomThemeSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String PREVIEW_ASSET =
            "settings-previews/customtheme/enabled.png";
    private static final String CHOICE_RBOARD = "__choice_rboard__";
    private static final String CHOICE_IMPORT_ZIP = "__choice_import_zip__";
    private static final String CHOICE_SAVED_CUSTOM = "__choice_saved_custom__";
    private static final String APP_CHOICE_INSTALLED = "__app_installed__";
    private static final String APP_CHOICE_MANUAL = "__app_manual__";
    private static final String APP_CHOICE_CLEAR = "__app_clear__";
    private static final ExecutorService IMPORT_EXECUTOR = Executors.newSingleThreadExecutor();

    private final String title;
    private final String summary;
    private final GboardCustomThemeGalleryFeature galleryFeature;

    public GboardCustomThemeSettingsFeature(Context context) {
        title = text(context, R.string.gboard_patches_custom_theme_title);
        summary = text(context, R.string.gboard_patches_custom_theme_summary);
        galleryFeature = new GboardCustomThemeGalleryFeature(context);
    }

    @Override public String getEntryTitle() { return title; }
    @Override public String getEntrySummary() { return summary; }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(context,
                GboardPatchesFeatureAvailability.FEATURE_CUSTOM_THEME);
    }

    @Override
    public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
        return Collections.singletonList(galleryFeature);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null || host.getContext() == null) {
            return new GboardPatchesSettingsContract.Screen(
                    title, "", title, summary,
                    Collections.emptyList(), Collections.emptyList());
        }
        Context context = host.getContext();
        SharedPreferences preferences = GboardPatchesSettings.preferences(context);
        boolean enabled = GboardCustomThemeSettings.readEnabled(preferences);
        boolean dayNightEnabled = GboardCustomThemeSettings.readDayNightEnabled(preferences);
        boolean dayNightRowEnabled = enabled && dayNightEnabled;
        String enabledTitle = text(context,
                R.string.gboard_patches_custom_theme_enabled_title);

        Set<String> forceDayApps = GboardCustomThemeSettings.readForceDayApps(preferences);
        Set<String> forceNightApps = GboardCustomThemeSettings.readForceNightApps(preferences);

        GboardPatchesSettingsContract.Section featureSection =
                new GboardPatchesSettingsContract.Section(
                        text(context, R.string.gboard_patches_custom_theme_section),
                        Arrays.asList(
                                new GboardPatchesSettingsContract.ToggleRow(
                                        enabledTitle,
                                        text(context,
                                                R.string.gboard_patches_custom_theme_enabled_summary),
                                        true,
                                        enabled,
                                        value -> {
                                            GboardCustomThemeSettings.writeEnabled(
                                                    preferences, value);
                                            GboardPatchesSettingsContract.refresh(host);
                                        },
                                        new GboardPatchesSettingsContract.PreviewSpec(
                                                enabledTitle,
                                                "",
                                                new GboardPatchesSettingsContract.PreviewImage(
                                                        PREVIEW_ASSET, ""))),
                                new GboardPatchesSettingsContract.NavigationRow(
                                        text(context,
                                                R.string.gboard_patches_custom_theme_browse_title),
                                        text(context,
                                                R.string.gboard_patches_custom_theme_browse_summary),
                                        enabled,
                                        () -> {
                                            galleryFeature.setPendingSlotTarget(
                                                    GboardCustomThemeGalleryFeature.SlotTarget.BOTH);
                                            GboardPatchesSettingsContract.openFeature(
                                                    host, galleryFeature);
                                        })));

        GboardPatchesSettingsContract.Section dayNightSection =
                new GboardPatchesSettingsContract.Section(
                        text(context, R.string.gboard_patches_custom_theme_day_night_section),
                        Arrays.asList(
                                new GboardPatchesSettingsContract.ToggleRow(
                                        text(context,
                                                R.string.gboard_patches_custom_theme_day_night_enabled_title),
                                        text(context,
                                                R.string.gboard_patches_custom_theme_day_night_enabled_summary),
                                        enabled,
                                        dayNightEnabled,
                                        value -> {
                                            if (value) {
                                                seedDefaultSlotsIfEmpty(context, preferences);
                                            }
                                            GboardCustomThemeSettings.writeDayNightEnabled(
                                                    preferences, value);
                                            GboardPatchesSettingsContract.refresh(host);
                                        }),
                                new GboardPatchesSettingsContract.SelectorRow(
                                        text(context, R.string.gboard_patches_custom_theme_day_slot_title),
                                        text(context, R.string.gboard_patches_custom_theme_day_slot_summary),
                                        slotDisplayValue(context, preferences, false),
                                        dayNightRowEnabled,
                                        () -> showSlotThemePicker(host, context, preferences, false)),
                                new GboardPatchesSettingsContract.SelectorRow(
                                        text(context, R.string.gboard_patches_custom_theme_night_slot_title),
                                        text(context, R.string.gboard_patches_custom_theme_night_slot_summary),
                                        slotDisplayValue(context, preferences, true),
                                        dayNightRowEnabled,
                                        () -> showSlotThemePicker(host, context, preferences, true)),
                                new GboardPatchesSettingsContract.SelectorRow(
                                        text(context, R.string.gboard_patches_custom_theme_day_border_title),
                                        text(context, R.string.gboard_patches_custom_theme_day_border_summary),
                                        keyBorderDisplayValue(context, preferences, false),
                                        dayNightRowEnabled,
                                        () -> showKeyBorderPicker(host, context, preferences, false)),
                                new GboardPatchesSettingsContract.SelectorRow(
                                        text(context, R.string.gboard_patches_custom_theme_night_border_title),
                                        text(context, R.string.gboard_patches_custom_theme_night_border_summary),
                                        keyBorderDisplayValue(context, preferences, true),
                                        dayNightRowEnabled,
                                        () -> showKeyBorderPicker(host, context, preferences, true)),
                                new GboardPatchesSettingsContract.SelectorRow(
                                        text(context, R.string.gboard_patches_custom_theme_force_day_apps_title),
                                        text(context, R.string.gboard_patches_custom_theme_force_day_apps_summary),
                                        appCountValue(context, forceDayApps),
                                        dayNightRowEnabled,
                                        () -> showAppOverrideMenu(host, context, preferences, false)),
                                new GboardPatchesSettingsContract.SelectorRow(
                                        text(context, R.string.gboard_patches_custom_theme_force_night_apps_title),
                                        text(context, R.string.gboard_patches_custom_theme_force_night_apps_summary),
                                        appCountValue(context, forceNightApps),
                                        dayNightRowEnabled,
                                        () -> showAppOverrideMenu(host, context, preferences, true))));

        return new GboardPatchesSettingsContract.Screen(
                title,
                text(context, R.string.gboard_patches_header_badge),
                title,
                summary,
                Collections.emptyList(),
                Arrays.asList(featureSection, dayNightSection),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private void seedDefaultSlotsIfEmpty(Context context, SharedPreferences preferences) {
        String daySpec = GboardCustomThemeSettings.readSlotSpec(preferences, false);
        String nightSpec = GboardCustomThemeSettings.readSlotSpec(preferences, true);
        if (!daySpec.isEmpty() || !nightSpec.isEmpty()) {
            return;
        }
        GboardCustomThemeSettings.writeSlotTheme(
                preferences,
                false,
                GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT,
                text(context, R.string.gboard_patches_custom_theme_preset_dynamic_light),
                GboardCustomThemeSettings.KEY_BORDER_DEFAULT);

        String active = GboardCustomThemeInstaller.readCurrentActiveGboardThemeSpec(context);
        if (active.startsWith("files:")) {
            GboardCustomThemeSettings.writeSlotTheme(
                    preferences,
                    true,
                    active,
                    text(context, R.string.gboard_patches_custom_theme_current_custom),
                    GboardCustomThemeSettings.KEY_BORDER_DEFAULT);
        } else {
            GboardCustomThemeSettings.writeSlotTheme(
                    preferences,
                    true,
                    GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK,
                    text(context, R.string.gboard_patches_custom_theme_preset_dynamic_dark),
                    GboardCustomThemeSettings.KEY_BORDER_DEFAULT);
        }
    }

    private String slotDisplayValue(
            Context context, SharedPreferences preferences, boolean forNight) {
        String spec = GboardCustomThemeSettings.readSlotSpec(preferences, forNight);
        if (spec.isEmpty()) {
            return text(context, R.string.gboard_patches_custom_theme_preset_follow_gboard);
        }
        if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT.equals(spec)) {
            return text(context, R.string.gboard_patches_custom_theme_preset_dynamic_light);
        }
        if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK.equals(spec)) {
            return text(context, R.string.gboard_patches_custom_theme_preset_dynamic_dark);
        }
        if (GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT.equals(spec)) {
            return text(context, R.string.gboard_patches_custom_theme_preset_system_light);
        }
        if (GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK.equals(spec)) {
            return text(context, R.string.gboard_patches_custom_theme_preset_system_dark);
        }
        String label = GboardCustomThemeSettings.readSlotLabel(preferences, forNight);
        if (!label.isEmpty()) {
            return label;
        }
        if (spec.startsWith("files:")) {
            return spec.substring("files:".length());
        }
        return spec;
    }

    private String keyBorderDisplayValue(
            Context context, SharedPreferences preferences, boolean forNight) {
        String value = GboardCustomThemeSettings.readSlotKeyBorder(preferences, forNight);
        if (GboardCustomThemeSettings.KEY_BORDER_ON.equals(value)) {
            return text(context, R.string.gboard_patches_custom_theme_border_on);
        }
        if (GboardCustomThemeSettings.KEY_BORDER_OFF.equals(value)) {
            return text(context, R.string.gboard_patches_custom_theme_border_off);
        }
        return text(context, R.string.gboard_patches_custom_theme_border_default);
    }

    private String appCountValue(Context context, Set<String> apps) {
        if (apps == null || apps.isEmpty()) {
            return text(context, R.string.gboard_patches_custom_theme_apps_none);
        }
        return GboardSettingsText.format(
                context, R.string.gboard_patches_custom_theme_apps_count, apps.size());
    }

    private void showSlotThemePicker(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            SharedPreferences preferences,
            boolean forNight) {
        List<String> installed = GboardCustomThemeInstaller.listInstalledUserThemeFiles(context);
        List<String> labels = new ArrayList<String>();
        List<String> values = new ArrayList<String>();

        labels.add(text(context, R.string.gboard_patches_custom_theme_slot_pick_rboard));
        values.add(CHOICE_RBOARD);

        labels.add(text(context, R.string.gboard_patches_custom_theme_slot_import_zip));
        values.add(CHOICE_IMPORT_ZIP);

        if (!installed.isEmpty()) {
            labels.add(text(context, R.string.gboard_patches_custom_theme_slot_pick_saved));
            values.add(CHOICE_SAVED_CUSTOM);
        }

        if (!forNight) {
            labels.add(text(context, R.string.gboard_patches_custom_theme_preset_dynamic_light));
            values.add(GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT);
            labels.add(text(context, R.string.gboard_patches_custom_theme_preset_system_light));
            values.add(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT);
        } else {
            labels.add(text(context, R.string.gboard_patches_custom_theme_preset_dynamic_dark));
            values.add(GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK);
            labels.add(text(context, R.string.gboard_patches_custom_theme_preset_system_dark));
            values.add(GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK);
        }

        labels.add(text(context, R.string.gboard_patches_custom_theme_preset_follow_gboard));
        values.add(GboardCustomThemeSettings.SPEC_UNSET);

        String currentSpec = GboardCustomThemeSettings.readSlotSpec(preferences, forNight);
        String dialogTitle = text(context, forNight
                ? R.string.gboard_patches_custom_theme_night_slot_title
                : R.string.gboard_patches_custom_theme_day_slot_title);
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                dialogTitle,
                labels.toArray(new String[0]),
                values.toArray(new String[0]),
                currentSpec,
                null,
                null,
                selected -> {
                    if (CHOICE_RBOARD.equals(selected)) {
                        galleryFeature.setPendingSlotTarget(forNight
                                ? GboardCustomThemeGalleryFeature.SlotTarget.NIGHT
                                : GboardCustomThemeGalleryFeature.SlotTarget.DAY);
                        GboardPatchesSettingsContract.openFeature(host, galleryFeature);
                        return;
                    }
                    if (CHOICE_IMPORT_ZIP.equals(selected)) {
                        launchSlotZipImport(host, context, forNight);
                        return;
                    }
                    if (CHOICE_SAVED_CUSTOM.equals(selected)) {
                        showSavedThemePicker(host, context, preferences, forNight, installed);
                        return;
                    }
                    String selectedLabel = presetLabel(context, selected);
                    GboardCustomThemeSettings.writeSlotTheme(
                            preferences, forNight, selected, selectedLabel,
                            GboardCustomThemeSettings.KEY_BORDER_DEFAULT);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showSavedThemePicker(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            SharedPreferences preferences,
            boolean forNight,
            List<String> files) {
        String[] labels = new String[files.size()];
        String[] values = new String[files.size()];
        for (int index = 0; index < files.size(); index++) {
            String name = files.get(index);
            labels[index] = name;
            values[index] = "files:" + name;
        }
        String current = GboardCustomThemeSettings.readSlotSpec(preferences, forNight);
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(context, R.string.gboard_patches_custom_theme_slot_pick_saved),
                labels,
                values,
                current,
                null,
                null,
                selected -> {
                    String display = selected.startsWith("files:")
                            ? selected.substring("files:".length()) : selected;
                    GboardCustomThemeSettings.writeSlotTheme(
                            preferences, forNight, selected, display, null);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void launchSlotZipImport(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            boolean forNight) {
        GboardPatchesSettingsContract.openBinaryDocument(
                host,
                new String[]{
                        "application/zip",
                        "application/x-zip-compressed",
                        "application/octet-stream"},
                (int) GboardThemeImportContract.MAX_SOURCE_BYTES,
                document -> {
                    if (document == null) return;
                    Handler main = new Handler(Looper.getMainLooper());
                    File tempFile = null;
                    try {
                        byte[] bytes = document.getData();
                        if (bytes.length == 0) {
                            throw new IOException("Selected theme ZIP is empty");
                        }
                        File cacheDir = new File(context.getCacheDir(), "custom-theme-import");
                        if (!cacheDir.isDirectory() && !cacheDir.mkdirs()) {
                            throw new IOException("Cannot create import cache");
                        }
                        tempFile = new File(cacheDir, UUID.randomUUID() + ".zip");
                        try (FileOutputStream stream = new FileOutputStream(tempFile, false)) {
                            stream.write(bytes);
                            stream.flush();
                        }
                        InspectResult inspected = inspectZipArchive(tempFile);
                        if (inspected.directTheme) {
                            String displayName = cleanDisplayName(document.getDisplayName());
                            GboardCustomThemeInstaller.installForSlot(
                                    context, tempFile, null, forNight, displayName);
                            tempFile = null; // consumed/deleted by installer
                            main.post(() -> {
                                Toast.makeText(context, GboardSettingsText.format(context,
                                        forNight ? R.string.gboard_patches_custom_theme_slot_set_night
                                                : R.string.gboard_patches_custom_theme_slot_set_day,
                                        displayName), Toast.LENGTH_SHORT).show();
                                GboardPatchesSettingsContract.refresh(host);
                            });
                            return;
                        }
                        if (inspected.innerEntries.isEmpty() || !(context instanceof Activity activity)) {
                            throw new IOException("No valid theme found in archive");
                        }
                        final File packFile = tempFile;
                        tempFile = null;
                        main.post(() -> showInnerPackChooser(
                                host, activity, packFile, inspected.innerEntries, forNight, main));
                    } catch (Throwable failure) {
                        if (tempFile != null) tempFile.delete();
                        main.post(() -> Toast.makeText(context,
                                text(context, R.string.gboard_patches_custom_theme_import_failed),
                                Toast.LENGTH_LONG).show());
                    }
                });
    }

    private void showInnerPackChooser(
            GboardPatchesSettingsContract.FeatureHost host,
            Activity activity,
            File packFile,
            List<InnerEntry> entries,
            boolean forNight,
            Handler main) {
        try {
            CharSequence[] names = new CharSequence[entries.size()];
            for (int index = 0; index < entries.size(); index++) {
                names[index] = entries.get(index).name;
            }
            new AlertDialog.Builder(activity)
                    .setTitle(text(activity, R.string.gboard_patches_custom_theme_choose_import))
                    .setItems(names, (ignored, which) -> {
                        if (which < 0 || which >= entries.size()) {
                            packFile.delete();
                            return;
                        }
                        InnerEntry chosen = entries.get(which);
                        IMPORT_EXECUTOR.execute(() -> {
                            File extracted = null;
                            try (ZipFile zip = new ZipFile(packFile)) {
                                ZipEntry entry = zip.getEntry(chosen.entry);
                                if (entry == null || entry.isDirectory()) {
                                    throw new IOException("Selected theme missing");
                                }
                                extracted = new File(packFile.getParentFile(),
                                        UUID.randomUUID() + ".zip");
                                copyEntryBounded(zip, entry, extracted);
                                GboardCustomThemeInstaller.installForSlot(
                                        activity, extracted, null, forNight, chosen.name);
                                extracted = null;
                                main.post(() -> {
                                    Toast.makeText(activity, GboardSettingsText.format(activity,
                                            forNight ? R.string.gboard_patches_custom_theme_slot_set_night
                                                    : R.string.gboard_patches_custom_theme_slot_set_day,
                                            chosen.name), Toast.LENGTH_SHORT).show();
                                    GboardPatchesSettingsContract.refresh(host);
                                });
                            } catch (Throwable failure) {
                                if (extracted != null) extracted.delete();
                                main.post(() -> Toast.makeText(activity,
                                        text(activity, R.string.gboard_patches_custom_theme_import_failed),
                                        Toast.LENGTH_LONG).show());
                            } finally {
                                packFile.delete();
                            }
                        });
                    })
                    .setNegativeButton(android.R.string.cancel, (ignored, which) -> packFile.delete())
                    .setOnCancelListener(ignored -> packFile.delete())
                    .show();
        } catch (Throwable failure) {
            packFile.delete();
        }
    }

    private void showKeyBorderPicker(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            SharedPreferences preferences,
            boolean forNight) {
        String[] labels = new String[]{
                text(context, R.string.gboard_patches_custom_theme_border_default),
                text(context, R.string.gboard_patches_custom_theme_border_on),
                text(context, R.string.gboard_patches_custom_theme_border_off)
        };
        String[] values = new String[]{
                GboardCustomThemeSettings.KEY_BORDER_DEFAULT,
                GboardCustomThemeSettings.KEY_BORDER_ON,
                GboardCustomThemeSettings.KEY_BORDER_OFF
        };
        String current = GboardCustomThemeSettings.readSlotKeyBorder(preferences, forNight);
        String titleText = text(context, forNight
                ? R.string.gboard_patches_custom_theme_night_border_title
                : R.string.gboard_patches_custom_theme_day_border_title);
        GboardPatchesSettingsContract.showChoiceDialog(
                host, titleText, labels, values, current, null, null, selected -> {
                    GboardCustomThemeSettings.writeSlotKeyBorder(preferences, forNight, selected);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showAppOverrideMenu(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            SharedPreferences preferences,
            boolean forNight) {
        Set<String> current = forNight
                ? GboardCustomThemeSettings.readForceNightApps(preferences)
                : GboardCustomThemeSettings.readForceDayApps(preferences);
        List<String> labels = new ArrayList<String>();
        List<String> values = new ArrayList<String>();
        labels.add(text(context, R.string.gboard_patches_custom_theme_apps_choose_installed));
        values.add(APP_CHOICE_INSTALLED);
        labels.add(text(context, R.string.gboard_patches_custom_theme_apps_enter_package));
        values.add(APP_CHOICE_MANUAL);
        if (!current.isEmpty()) {
            labels.add(text(context, R.string.gboard_patches_custom_theme_apps_clear));
            values.add(APP_CHOICE_CLEAR);
        }
        String dialogTitle = text(context, forNight
                ? R.string.gboard_patches_custom_theme_force_night_apps_title
                : R.string.gboard_patches_custom_theme_force_day_apps_title);
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                dialogTitle,
                labels.toArray(new String[0]),
                values.toArray(new String[0]),
                "",
                null,
                null,
                action -> {
                    if (APP_CHOICE_INSTALLED.equals(action)) {
                        showInstalledAppMultiPicker(host, context, preferences, forNight, current);
                    } else if (APP_CHOICE_MANUAL.equals(action)) {
                        showManualPackageDialog(host, context, preferences, forNight, current);
                    } else if (APP_CHOICE_CLEAR.equals(action)) {
                        writeAppOverrides(preferences, forNight, Collections.emptySet());
                        GboardPatchesSettingsContract.refresh(host);
                    }
                });
    }

    private void showInstalledAppMultiPicker(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            SharedPreferences preferences,
            boolean forNight,
            Set<String> currentlySelected) {
        Map<String, String> pkgToLabel = loadInstalledApps(context);
        for (String pkg : currentlySelected) {
            if (!pkgToLabel.containsKey(pkg)) {
                pkgToLabel.put(pkg, pkg);
            }
        }
        if (pkgToLabel.isEmpty()) {
            showManualPackageDialog(host, context, preferences, forNight, currentlySelected);
            return;
        }
        String[] labels = new String[pkgToLabel.size()];
        String[] values = new String[pkgToLabel.size()];
        boolean[] checked = new boolean[pkgToLabel.size()];
        int idx = 0;
        for (Map.Entry<String, String> entry : pkgToLabel.entrySet()) {
            values[idx] = entry.getKey();
            labels[idx] = entry.getValue();
            checked[idx] = currentlySelected.contains(entry.getKey());
            idx++;
        }
        String dialogTitle = text(context, forNight
                ? R.string.gboard_patches_custom_theme_force_night_apps_title
                : R.string.gboard_patches_custom_theme_force_day_apps_title);
        GboardPatchesSettingsContract.showMultiChoiceDialog(
                host,
                dialogTitle,
                labels,
                values,
                checked,
                text(context, R.string.gboard_patches_custom_theme_apps_save),
                selectedList -> {
                    LinkedHashSet<String> updated = new LinkedHashSet<String>();
                    if (selectedList != null) {
                        updated.addAll(selectedList);
                    }
                    writeAppOverrides(preferences, forNight, updated);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showManualPackageDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            SharedPreferences preferences,
            boolean forNight,
            Set<String> currentlySelected) {
        GboardPatchesSettingsContract.showTextInputDialog(
                host,
                text(context, R.string.gboard_patches_custom_theme_apps_enter_package),
                text(context, R.string.gboard_patches_custom_theme_apps_package_hint),
                "",
                input -> {
                    Set<String> parsed = GboardCustomThemeSettings.parsePackageNames(input);
                    if (parsed.isEmpty()) {
                        GboardPatchesSettingsContract.showMessage(host,
                                text(context, R.string.gboard_patches_custom_theme_apps_invalid_pkg));
                        return;
                    }
                    LinkedHashSet<String> merged = new LinkedHashSet<String>(currentlySelected);
                    merged.addAll(parsed);
                    writeAppOverrides(preferences, forNight, merged);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private static void writeAppOverrides(
            SharedPreferences preferences, boolean forNight, Set<String> packages) {
        if (forNight) {
            GboardCustomThemeSettings.writeForceNightApps(preferences, packages);
        } else {
            GboardCustomThemeSettings.writeForceDayApps(preferences, packages);
        }
    }

    private static Map<String, String> loadInstalledApps(Context context) {
        Map<String, String> byPkg = new LinkedHashMap<String, String>();
        try {
            PackageManager pm = context.getPackageManager();
            if (pm == null) return byPkg;
            List<ResolveInfo> resolved = pm.queryIntentActivities(
                    new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
            if (resolved == null || resolved.isEmpty()) return byPkg;
            List<AppEntry> entries = new ArrayList<AppEntry>();
            Set<String> seen = new LinkedHashSet<String>();
            String selfPkg = context.getPackageName();
            for (ResolveInfo info : resolved) {
                if (info == null || info.activityInfo == null) continue;
                String pkg = info.activityInfo.packageName;
                if (pkg == null || pkg.trim().isEmpty() || pkg.equals(selfPkg) || !seen.add(pkg)) {
                    continue;
                }
                CharSequence rawLabel = info.loadLabel(pm);
                String label = rawLabel == null ? pkg : rawLabel.toString().trim();
                entries.add(new AppEntry(label.isEmpty() ? pkg : label, pkg));
            }
            entries.sort(Comparator.comparing(e -> e.label.toLowerCase(Locale.ROOT)));
            for (AppEntry entry : entries) {
                byPkg.put(entry.packageName, entry.label + " (" + entry.packageName + ")");
            }
        } catch (Throwable ignored) {
            // Return whatever entries were safely resolved.
        }
        return byPkg;
    }

    private String presetLabel(Context context, String spec) {
        if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT.equals(spec)) {
            return text(context, R.string.gboard_patches_custom_theme_preset_dynamic_light);
        }
        if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK.equals(spec)) {
            return text(context, R.string.gboard_patches_custom_theme_preset_dynamic_dark);
        }
        if (GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT.equals(spec)) {
            return text(context, R.string.gboard_patches_custom_theme_preset_system_light);
        }
        if (GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK.equals(spec)) {
            return text(context, R.string.gboard_patches_custom_theme_preset_system_dark);
        }
        return text(context, R.string.gboard_patches_custom_theme_preset_follow_gboard);
    }

    private static InspectResult inspectZipArchive(File file) throws IOException {
        boolean direct = false;
        List<InnerEntry> entries = new ArrayList<InnerEntry>();
        try (ZipFile zip = new ZipFile(file)) {
            int count = 0;
            for (ZipEntry entry : Collections.list(zip.entries())) {
                if (++count > 512) throw new IOException("ZIP contains too many entries");
                if (!GboardThemeImportContract.isSafeEntryName(entry.getName())) {
                    throw new IOException("Unsafe ZIP entry");
                }
                direct |= GboardThemeImportContract.isRootMetadata(entry.getName());
                if (!entry.isDirectory() && entry.getName().toLowerCase(Locale.US).endsWith(".zip")) {
                    String name = new File(entry.getName()).getName();
                    entries.add(new InnerEntry(entry.getName(), name.substring(0, name.length() - 4)));
                    if (entries.size() > GboardThemeImportContract.MAX_THEME_ENTRY_COUNT) {
                        throw new IOException("Theme pack contains too many themes");
                    }
                }
            }
        }
        entries.sort(Comparator.comparing(e -> e.name, String.CASE_INSENSITIVE_ORDER));
        return new InspectResult(direct, entries);
    }

    private static void copyEntryBounded(ZipFile zip, ZipEntry entry, File out) throws IOException {
        long total = 0L;
        byte[] buffer = new byte[32 * 1024];
        try (InputStream in = zip.getInputStream(entry);
             FileOutputStream stream = new FileOutputStream(out, false)) {
            int read;
            while ((read = in.read(buffer)) >= 0) {
                if (read == 0) continue;
                total += read;
                if (total > GboardThemeImportContract.MAX_INNER_THEME_BYTES) {
                    throw new IOException("Theme exceeds size limit");
                }
                stream.write(buffer, 0, read);
            }
            stream.flush();
        }
        if (total == 0L) throw new IOException("Theme ZIP is empty");
    }

    private static String cleanDisplayName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "Custom theme";
        String trimmed = raw.trim();
        return trimmed.toLowerCase(Locale.US).endsWith(".zip")
                ? trimmed.substring(0, trimmed.length() - 4)
                : trimmed;
    }

    private static String text(Context context, int id) {
        return GboardSettingsText.get(context, id);
    }

    private static final class AppEntry {
        final String label;
        final String packageName;
        AppEntry(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
        }
    }

    private static final class InnerEntry {
        final String entry;
        final String name;
        InnerEntry(String entry, String name) {
            this.entry = entry;
            this.name = name;
        }
    }

    private static final class InspectResult {
        final boolean directTheme;
        final List<InnerEntry> innerEntries;
        InspectResult(boolean directTheme, List<InnerEntry> innerEntries) {
            this.directTheme = directTheme;
            this.innerEntries = innerEntries;
        }
    }
}
