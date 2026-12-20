package dev.jason.gboardpatches.extension.customtheme;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.widget.Toast;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

/** Settings page that gates entry to the Custom Theme gallery and System Day/Night theme slots. */
public final class GboardCustomThemeSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String PREVIEW_ASSET = "settings-previews/customtheme/enabled.png",
            CHOICE_RBOARD = "__choice_rboard__", CHOICE_IMPORT_ZIP = "__choice_import_zip__", CHOICE_SAVED_CUSTOM = "__choice_saved_custom__",
            APP_INSTALLED = "__app_installed__", APP_MANUAL = "__app_manual__", APP_CLEAR = "__app_clear__";
    private static final ExecutorService IMPORT_EXECUTOR = Executors.newSingleThreadExecutor();
    private final String title, summary;
    private final GboardCustomThemeGalleryFeature galleryFeature;

    public GboardCustomThemeSettingsFeature(Context context) {
        title = text(context, R.string.gboard_patches_custom_theme_title);
        summary = text(context, R.string.gboard_patches_custom_theme_summary);
        galleryFeature = new GboardCustomThemeGalleryFeature(context);
    }

    @Override public String getEntryTitle() { return title; }
    @Override public String getEntrySummary() { return summary; }
    @Override public boolean isAvailable(Context c) { return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_CUSTOM_THEME); }
    @Override public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return Collections.singletonList(galleryFeature); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null || host.getContext() == null) return new GboardPatchesSettingsContract.Screen(title, "", title, summary, Collections.emptyList(), Collections.emptyList());
        Context ctx = host.getContext(); SharedPreferences prefs = GboardPatchesSettings.preferences(ctx);
        boolean enabled = GboardCustomThemeSettings.readEnabled(prefs), dnOn = enabled && GboardCustomThemeSettings.readDayNightEnabled(prefs);
        String enabledTitle = text(ctx, R.string.gboard_patches_custom_theme_enabled_title);
        GboardPatchesSettingsContract.Section featureSection = new GboardPatchesSettingsContract.Section(
                text(ctx, R.string.gboard_patches_custom_theme_section), Arrays.asList(
                        new GboardPatchesSettingsContract.ToggleRow(enabledTitle, text(ctx, R.string.gboard_patches_custom_theme_enabled_summary), true, enabled,
                                v -> { GboardCustomThemeSettings.writeEnabled(prefs, v); GboardPatchesSettingsContract.refresh(host); },
                                new GboardPatchesSettingsContract.PreviewSpec(enabledTitle, "", new GboardPatchesSettingsContract.PreviewImage(PREVIEW_ASSET, ""))),
                        new GboardPatchesSettingsContract.NavigationRow(text(ctx, R.string.gboard_patches_custom_theme_browse_title),
                                text(ctx, R.string.gboard_patches_custom_theme_browse_summary), enabled, () -> {
                                    galleryFeature.setPendingSlotTarget(GboardCustomThemeGalleryFeature.SlotTarget.BOTH);
                                    GboardPatchesSettingsContract.openFeature(host, galleryFeature);
                                })));
        GboardPatchesSettingsContract.Section dayNightSection = new GboardPatchesSettingsContract.Section(
                text(ctx, R.string.gboard_patches_custom_theme_day_night_section), Arrays.asList(
                        new GboardPatchesSettingsContract.ToggleRow(text(ctx, R.string.gboard_patches_custom_theme_day_night_enabled_title),
                                text(ctx, R.string.gboard_patches_custom_theme_day_night_enabled_summary), enabled, GboardCustomThemeSettings.readDayNightEnabled(prefs), v -> {
                                    if (v) seedDefaultSlotsIfEmpty(ctx, prefs);
                                    GboardCustomThemeSettings.writeDayNightEnabled(prefs, v); GboardPatchesSettingsContract.refresh(host);
                                }),
                        slotRow(host, ctx, prefs, false, dnOn), slotRow(host, ctx, prefs, true, dnOn),
                        borderRow(host, ctx, prefs, false, dnOn), borderRow(host, ctx, prefs, true, dnOn),
                        appRow(host, ctx, prefs, false, dnOn), appRow(host, ctx, prefs, true, dnOn)));
        return new GboardPatchesSettingsContract.Screen(title, text(ctx, R.string.gboard_patches_header_badge),
                title, summary, Collections.emptyList(), Arrays.asList(featureSection, dayNightSection),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private GboardPatchesSettingsContract.SelectorRow slotRow(GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean night, boolean enabled) {
        return new GboardPatchesSettingsContract.SelectorRow(
                text(ctx, night ? R.string.gboard_patches_custom_theme_night_slot_title : R.string.gboard_patches_custom_theme_day_slot_title),
                text(ctx, night ? R.string.gboard_patches_custom_theme_night_slot_summary : R.string.gboard_patches_custom_theme_day_slot_summary),
                slotDisplayValue(ctx, prefs, night), enabled, () -> showSlotThemePicker(host, ctx, prefs, night));
    }

    private GboardPatchesSettingsContract.SelectorRow borderRow(GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean night, boolean enabled) {
        return new GboardPatchesSettingsContract.SelectorRow(
                text(ctx, night ? R.string.gboard_patches_custom_theme_night_border_title : R.string.gboard_patches_custom_theme_day_border_title),
                text(ctx, night ? R.string.gboard_patches_custom_theme_night_border_summary : R.string.gboard_patches_custom_theme_day_border_summary),
                keyBorderDisplayValue(ctx, prefs, night), enabled, () -> showKeyBorderPicker(host, ctx, prefs, night));
    }

    private GboardPatchesSettingsContract.SelectorRow appRow(GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean night, boolean enabled) {
        Set<String> apps = night ? GboardCustomThemeSettings.readForceNightApps(prefs) : GboardCustomThemeSettings.readForceDayApps(prefs);
        return new GboardPatchesSettingsContract.SelectorRow(
                text(ctx, night ? R.string.gboard_patches_custom_theme_force_night_apps_title : R.string.gboard_patches_custom_theme_force_day_apps_title),
                text(ctx, night ? R.string.gboard_patches_custom_theme_force_night_apps_summary : R.string.gboard_patches_custom_theme_force_day_apps_summary),
                apps.isEmpty() ? text(ctx, R.string.gboard_patches_custom_theme_apps_none) : GboardSettingsText.format(ctx, R.string.gboard_patches_custom_theme_apps_count, apps.size()),
                enabled, () -> showAppOverrideMenu(host, ctx, prefs, night));
    }

    private void seedDefaultSlotsIfEmpty(Context ctx, SharedPreferences prefs) {
        if (!GboardCustomThemeSettings.readSlotSpec(prefs, false).isEmpty() || !GboardCustomThemeSettings.readSlotSpec(prefs, true).isEmpty()) return;
        GboardCustomThemeSettings.writeSlotTheme(prefs, false, GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT,
                text(ctx, R.string.gboard_patches_custom_theme_preset_dynamic_light), GboardCustomThemeSettings.KEY_BORDER_DEFAULT);
        String active = GboardCustomThemeInstaller.readCurrentActiveGboardThemeSpec(ctx); boolean activeFile = active.startsWith("files:");
        GboardCustomThemeSettings.writeSlotTheme(prefs, true, activeFile ? active : GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK,
                text(ctx, activeFile ? R.string.gboard_patches_custom_theme_current_custom : R.string.gboard_patches_custom_theme_preset_dynamic_dark), GboardCustomThemeSettings.KEY_BORDER_DEFAULT);
    }

    private String slotDisplayValue(Context ctx, SharedPreferences prefs, boolean night) {
        String spec = GboardCustomThemeSettings.readSlotSpec(prefs, night);
        if (spec.isEmpty() || GboardCustomThemeSettings.isStockSentinel(spec)) return presetLabel(ctx, spec);
        String label = GboardCustomThemeSettings.readSlotLabel(prefs, night);
        return !label.isEmpty() ? label : (spec.startsWith("files:") ? spec.substring("files:".length()) : spec);
    }

    private String keyBorderDisplayValue(Context ctx, SharedPreferences prefs, boolean night) {
        String v = GboardCustomThemeSettings.readSlotKeyBorder(prefs, night);
        return GboardCustomThemeSettings.KEY_BORDER_ON.equals(v) ? text(ctx, R.string.gboard_patches_custom_theme_border_on)
                : (GboardCustomThemeSettings.KEY_BORDER_OFF.equals(v) ? text(ctx, R.string.gboard_patches_custom_theme_border_off) : text(ctx, R.string.gboard_patches_custom_theme_border_default));
    }

    private void showSlotThemePicker(GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean night) {
        List<String> installed = GboardCustomThemeInstaller.listInstalledUserThemeFiles(ctx), labels = new ArrayList<>(), values = new ArrayList<>();
        labels.add(text(ctx, R.string.gboard_patches_custom_theme_slot_pick_rboard)); values.add(CHOICE_RBOARD);
        labels.add(text(ctx, R.string.gboard_patches_custom_theme_slot_import_zip)); values.add(CHOICE_IMPORT_ZIP);
        if (!installed.isEmpty()) { labels.add(text(ctx, R.string.gboard_patches_custom_theme_slot_pick_saved)); values.add(CHOICE_SAVED_CUSTOM); }
        String dyn = night ? GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK : GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT;
        String sys = night ? GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK : GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT;
        labels.add(presetLabel(ctx, dyn)); values.add(dyn); labels.add(presetLabel(ctx, sys)); values.add(sys);
        labels.add(text(ctx, R.string.gboard_patches_custom_theme_preset_follow_gboard)); values.add(GboardCustomThemeSettings.SPEC_UNSET);
        GboardPatchesSettingsContract.showChoiceDialog(host,
                text(ctx, night ? R.string.gboard_patches_custom_theme_night_slot_title : R.string.gboard_patches_custom_theme_day_slot_title),
                labels.toArray(new String[0]), values.toArray(new String[0]), GboardCustomThemeSettings.readSlotSpec(prefs, night), null, null, sel -> {
                    if (CHOICE_RBOARD.equals(sel)) {
                        galleryFeature.setPendingSlotTarget(night ? GboardCustomThemeGalleryFeature.SlotTarget.NIGHT : GboardCustomThemeGalleryFeature.SlotTarget.DAY);
                        GboardPatchesSettingsContract.openFeature(host, galleryFeature);
                    } else if (CHOICE_IMPORT_ZIP.equals(sel)) launchSlotZipImport(host, ctx, night);
                    else if (CHOICE_SAVED_CUSTOM.equals(sel)) {
                        String[] fl = installed.toArray(new String[0]), fv = new String[installed.size()];
                        for (int i = 0; i < installed.size(); i++) fv[i] = "files:" + installed.get(i);
                        GboardPatchesSettingsContract.showChoiceDialog(host, text(ctx, R.string.gboard_patches_custom_theme_slot_pick_saved), fl, fv,
                                GboardCustomThemeSettings.readSlotSpec(prefs, night), null, null, chosen -> {
                                    GboardCustomThemeSettings.writeSlotTheme(prefs, night, chosen, chosen.startsWith("files:") ? chosen.substring(6) : chosen, null);
                                    GboardPatchesSettingsContract.refresh(host);
                                });
                    } else {
                        GboardCustomThemeSettings.writeSlotTheme(prefs, night, sel, presetLabel(ctx, sel), GboardCustomThemeSettings.KEY_BORDER_DEFAULT);
                        GboardPatchesSettingsContract.refresh(host);
                    }
                });
    }

    private void launchSlotZipImport(GboardPatchesSettingsContract.FeatureHost host, Context ctx, boolean night) {
        GboardPatchesSettingsContract.openBinaryDocument(host, new String[]{"application/zip", "application/x-zip-compressed", "application/octet-stream"},
                (int) GboardThemeImportContract.MAX_SOURCE_BYTES, document -> {
                    if (document == null) return;
                    Handler main = new Handler(Looper.getMainLooper()); File tmp = null;
                    try {
                        byte[] bytes = document.getData(); if (bytes.length == 0) throw new IOException("Selected theme ZIP is empty");
                        File cacheDir = new File(ctx.getCacheDir(), "custom-theme-import"); GboardThemeImportContract.ensureDir(cacheDir, "Cannot create import cache");
                        tmp = new File(cacheDir, UUID.randomUUID() + ".zip");
                        try (FileOutputStream s = new FileOutputStream(tmp, false)) { s.write(bytes); s.flush(); }
                        GboardThemeImportContract.PackArchive inspected = GboardThemeImportContract.inspectPackArchive(tmp);
                        if (inspected.directTheme) {
                            String name = cleanDisplayName(document.getDisplayName());
                            GboardCustomThemeInstaller.installForSlot(ctx, tmp, null, night, name); tmp = null; postSlotSuccess(main, host, ctx, night, name); return;
                        }
                        if (inspected.innerThemes.isEmpty() || !(ctx instanceof Activity act)) throw new IOException("No valid theme found in archive");
                        File packFile = tmp; tmp = null; main.post(() -> showInnerPackChooser(host, act, packFile, inspected.innerThemes, night, main));
                    } catch (Throwable f) { if (tmp != null) tmp.delete(); main.post(() -> Toast.makeText(ctx, text(ctx, R.string.gboard_patches_custom_theme_import_failed), Toast.LENGTH_LONG).show()); }
                });
    }

    private void showInnerPackChooser(GboardPatchesSettingsContract.FeatureHost host, Activity act, File packFile,
            List<GboardThemeImportContract.InnerTheme> entries, boolean night, Handler main) {
        try {
            CharSequence[] names = new CharSequence[entries.size()]; for (int i = 0; i < entries.size(); i++) names[i] = entries.get(i).name;
            new AlertDialog.Builder(act).setTitle(text(act, R.string.gboard_patches_custom_theme_choose_import))
                    .setItems(names, (ignored, w) -> {
                        if (w < 0 || w >= entries.size()) { packFile.delete(); return; }
                        GboardThemeImportContract.InnerTheme chosen = entries.get(w);
                        IMPORT_EXECUTOR.execute(() -> {
                            File extracted = null;
                            try (ZipFile zip = new ZipFile(packFile)) {
                                ZipEntry entry = zip.getEntry(chosen.entry); if (entry == null || entry.isDirectory()) throw new IOException("Selected theme missing");
                                extracted = new File(packFile.getParentFile(), UUID.randomUUID() + ".zip");
                                try (InputStream in = zip.getInputStream(entry)) {
                                    GboardThemeImportContract.copyBounded(in, extracted, GboardThemeImportContract.MAX_INNER_THEME_BYTES, false, null, -1L, "Theme ZIP is empty", "Theme exceeds size limit");
                                }
                                GboardCustomThemeInstaller.installForSlot(act, extracted, null, night, chosen.name); extracted = null; postSlotSuccess(main, host, act, night, chosen.name);
                            } catch (Throwable f) { if (extracted != null) extracted.delete(); main.post(() -> Toast.makeText(act, text(act, R.string.gboard_patches_custom_theme_import_failed), Toast.LENGTH_LONG).show()); }
                            finally { packFile.delete(); }
                        });
                    }).setNegativeButton(android.R.string.cancel, (ignored, w) -> packFile.delete()).setOnCancelListener(ignored -> packFile.delete()).show();
        } catch (Throwable f) { packFile.delete(); }
    }

    private static void postSlotSuccess(Handler main, GboardPatchesSettingsContract.FeatureHost host, Context ctx, boolean night, String name) {
        main.post(() -> { Toast.makeText(ctx, GboardSettingsText.format(ctx, night ? R.string.gboard_patches_custom_theme_slot_set_night : R.string.gboard_patches_custom_theme_slot_set_day, name), Toast.LENGTH_SHORT).show(); GboardPatchesSettingsContract.refresh(host); });
    }

    private void showKeyBorderPicker(GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean night) {
        GboardPatchesSettingsContract.showChoiceDialog(host, text(ctx, night ? R.string.gboard_patches_custom_theme_night_border_title : R.string.gboard_patches_custom_theme_day_border_title),
                new String[]{text(ctx, R.string.gboard_patches_custom_theme_border_default), text(ctx, R.string.gboard_patches_custom_theme_border_on), text(ctx, R.string.gboard_patches_custom_theme_border_off)},
                new String[]{GboardCustomThemeSettings.KEY_BORDER_DEFAULT, GboardCustomThemeSettings.KEY_BORDER_ON, GboardCustomThemeSettings.KEY_BORDER_OFF},
                GboardCustomThemeSettings.readSlotKeyBorder(prefs, night), null, null, s -> { GboardCustomThemeSettings.writeSlotKeyBorder(prefs, night, s); GboardPatchesSettingsContract.refresh(host); });
    }

    private void showAppOverrideMenu(GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean night) {
        Set<String> cur = night ? GboardCustomThemeSettings.readForceNightApps(prefs) : GboardCustomThemeSettings.readForceDayApps(prefs);
        List<String> labels = new ArrayList<>(), values = new ArrayList<>();
        labels.add(text(ctx, R.string.gboard_patches_custom_theme_apps_choose_installed)); values.add(APP_INSTALLED);
        labels.add(text(ctx, R.string.gboard_patches_custom_theme_apps_enter_package)); values.add(APP_MANUAL);
        if (!cur.isEmpty()) { labels.add(text(ctx, R.string.gboard_patches_custom_theme_apps_clear)); values.add(APP_CLEAR); }
        GboardPatchesSettingsContract.showChoiceDialog(host, text(ctx, night ? R.string.gboard_patches_custom_theme_force_night_apps_title : R.string.gboard_patches_custom_theme_force_day_apps_title),
                labels.toArray(new String[0]), values.toArray(new String[0]), "", null, null, action -> {
                    if (APP_INSTALLED.equals(action)) showInstalledAppMultiPicker(host, ctx, prefs, night, cur);
                    else if (APP_MANUAL.equals(action)) showManualPackageDialog(host, ctx, prefs, night, cur);
                    else if (APP_CLEAR.equals(action)) { writeAppOverrides(prefs, night, Collections.emptySet()); GboardPatchesSettingsContract.refresh(host); }
                });
    }

    private void showInstalledAppMultiPicker(GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean night, Set<String> cur) {
        Map<String, String> pkgToLabel = loadInstalledApps(ctx); for (String pkg : cur) if (!pkgToLabel.containsKey(pkg)) pkgToLabel.put(pkg, pkg);
        if (pkgToLabel.isEmpty()) { showManualPackageDialog(host, ctx, prefs, night, cur); return; }
        String[] labels = new String[pkgToLabel.size()], values = new String[pkgToLabel.size()]; boolean[] checked = new boolean[pkgToLabel.size()]; int i = 0;
        for (Map.Entry<String, String> e : pkgToLabel.entrySet()) { values[i] = e.getKey(); labels[i] = e.getValue(); checked[i] = cur.contains(e.getKey()); i++; }
        GboardPatchesSettingsContract.showMultiChoiceDialog(host, text(ctx, night ? R.string.gboard_patches_custom_theme_force_night_apps_title : R.string.gboard_patches_custom_theme_force_day_apps_title),
                labels, values, checked, text(ctx, R.string.gboard_patches_custom_theme_apps_save), sel -> {
                    LinkedHashSet<String> updated = new LinkedHashSet<>(); if (sel != null) updated.addAll(sel);
                    writeAppOverrides(prefs, night, updated); GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showManualPackageDialog(GboardPatchesSettingsContract.FeatureHost host, Context ctx, SharedPreferences prefs, boolean night, Set<String> cur) {
        GboardPatchesSettingsContract.showTextInputDialog(host, text(ctx, R.string.gboard_patches_custom_theme_apps_enter_package),
                text(ctx, R.string.gboard_patches_custom_theme_apps_package_hint), "", input -> {
                    Set<String> parsed = GboardCustomThemeSettings.parsePackageNames(input);
                    if (parsed.isEmpty()) { GboardPatchesSettingsContract.showMessage(host, text(ctx, R.string.gboard_patches_custom_theme_apps_invalid_pkg)); return; }
                    LinkedHashSet<String> merged = new LinkedHashSet<>(cur); merged.addAll(parsed);
                    writeAppOverrides(prefs, night, merged); GboardPatchesSettingsContract.refresh(host);
                });
    }

    private static void writeAppOverrides(SharedPreferences p, boolean night, Set<String> pkgs) {
        if (night) GboardCustomThemeSettings.writeForceNightApps(p, pkgs); else GboardCustomThemeSettings.writeForceDayApps(p, pkgs);
    }

    private static Map<String, String> loadInstalledApps(Context ctx) {
        Map<String, String> byPkg = new LinkedHashMap<>();
        try {
            PackageManager pm = ctx.getPackageManager();
            List<ResolveInfo> resolved = pm == null ? null : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
            if (resolved == null || resolved.isEmpty()) return byPkg;
            List<String[]> entries = new ArrayList<>(); Set<String> seen = new LinkedHashSet<>(); String self = ctx.getPackageName();
            for (ResolveInfo info : resolved) {
                String pkg = (info != null && info.activityInfo != null) ? info.activityInfo.packageName : null;
                if (pkg == null || pkg.trim().isEmpty() || pkg.equals(self) || !seen.add(pkg)) continue;
                CharSequence raw = info.loadLabel(pm); String lbl = raw == null ? pkg : raw.toString().trim();
                entries.add(new String[]{lbl.isEmpty() ? pkg : lbl, pkg});
            }
            entries.sort(Comparator.comparing(e -> e[0].toLowerCase(Locale.ROOT)));
            for (String[] e : entries) byPkg.put(e[1], e[0] + " (" + e[1] + ")");
        } catch (Throwable ignored) {}
        return byPkg;
    }

    private String presetLabel(Context ctx, String spec) {
        if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_LIGHT.equals(spec)) return text(ctx, R.string.gboard_patches_custom_theme_preset_dynamic_light);
        if (GboardCustomThemeSettings.SPEC_STOCK_DYNAMIC_DARK.equals(spec)) return text(ctx, R.string.gboard_patches_custom_theme_preset_dynamic_dark);
        if (GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_LIGHT.equals(spec)) return text(ctx, R.string.gboard_patches_custom_theme_preset_system_light);
        if (GboardCustomThemeSettings.SPEC_STOCK_SYSTEM_DARK.equals(spec)) return text(ctx, R.string.gboard_patches_custom_theme_preset_system_dark);
        return text(ctx, R.string.gboard_patches_custom_theme_preset_follow_gboard);
    }

    private static String cleanDisplayName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "Custom theme";
        String t = raw.trim(); return t.toLowerCase(Locale.US).endsWith(".zip") ? t.substring(0, t.length() - 4) : t;
    }

    private static String text(Context ctx, int id) { return GboardSettingsText.get(ctx, id); }
}
