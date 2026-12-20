package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.flagstore.GboardFlagStoreSettingsFeature;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.*;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;

public final class GboardBackupRestoreSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String EXPORT_FILE_NAME = "gboard-patches-backup.json", JSON_MIME_TYPE = "application/json";
    private final String entryTitle, entrySummary;
    private final Context context;

    public GboardBackupRestoreSettingsFeature(Context context) {
        this.context = context;
        entryTitle = text(context, R.string.gboard_patches_backup_restore_title);
        entrySummary = text(context, R.string.gboard_patches_backup_restore_summary);
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BACKUP; }
    @Override public String getEntryTone() { return "slate"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM; }
    @Override public boolean isAvailable(Context context) { return GboardPatchesFeatureAvailability.hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_BACKUP_RESTORE); }
    @Override public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return Collections.singletonList(new GboardFlagStoreSettingsFeature(context)); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        List<GboardPatchesSettingsContract.Section> sections = Arrays.asList(
                new GboardPatchesSettingsContract.Section(text(ctx, R.string.gboard_migration_section_title),
                        text(ctx, R.string.gboard_migration_section_description), GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                        Arrays.asList(
                                new GboardPatchesSettingsContract.CommandRow(text(ctx, R.string.gboard_migration_export_title),
                                        text(ctx, R.string.gboard_migration_export_summary), true, () -> GboardMigrationCoordinator.startExport(host)),
                                new GboardPatchesSettingsContract.CommandRow(text(ctx, R.string.gboard_migration_import_title_row),
                                        text(ctx, R.string.gboard_migration_import_summary), true, () -> GboardMigrationCoordinator.startImport(host)))),
                new GboardPatchesSettingsContract.Section(text(ctx, R.string.gboard_patches_backup_section_patches), null,
                        GboardPatchesSettingsContract.SectionStyle.DEFAULT, Arrays.asList(
                                new GboardPatchesSettingsContract.CommandRow(text(ctx, R.string.gboard_patches_backup_export_title),
                                        text(ctx, R.string.gboard_patches_backup_export_summary), true, () -> exportPatches(host)),
                                new GboardPatchesSettingsContract.CommandRow(text(ctx, R.string.gboard_patches_backup_restore_action_title),
                                        text(ctx, R.string.gboard_patches_backup_import_summary), true, () -> importPatches(host)))),
                GboardDataBackupSettings.section(host, GboardDataBackupTargetBinding.gateway()),
                new GboardPatchesSettingsContract.Section(text(ctx, R.string.gboard_patches_backup_section_flags), null,
                        GboardPatchesSettingsContract.SectionStyle.ADVANCED, Collections.singletonList(
                                new GboardPatchesSettingsContract.NavigationRow(text(ctx, R.string.gboard_flag_store_replacement_title),
                                        text(ctx, R.string.gboard_flag_store_replacement_summary), true,
                                        () -> GboardPatchesSettingsContract.openFeature(host, new GboardFlagStoreSettingsFeature(ctx))))));
        return new GboardPatchesSettingsContract.Screen(entryTitle, text(ctx, R.string.gboard_patches_header_badge), entryTitle, null, Collections.emptyList(), sections);
    }

    private static void exportPatches(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            GboardPatchesSettingsContract.createTextDocument(host, EXPORT_FILE_NAME, JSON_MIME_TYPE,
                    GboardPatchesBackupManager.exportBackup(host.getContext()),
                    () -> GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_patches_backup_export_done)));
        } catch (Throwable f) { GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_patches_backup_export_failed)); }
    }

    private static void importPatches(GboardPatchesSettingsContract.FeatureHost host) {
        GboardPatchesSettingsContract.openTextDocument(host, new String[] { JSON_MIME_TYPE, "text/plain" }, json -> {
            try { showModuleSelection(host, json, GboardPatchesBackupManager.inspectBackup(json)); }
            catch (Throwable f) { GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_patches_backup_restore_failed)); }
        });
    }

    private static void showModuleSelection(GboardPatchesSettingsContract.FeatureHost host, String json, GboardPatchesBackupManager.BackupPlan plan) {
        List<GboardPatchesBackupManager.ModulePlan> modules = plan.getModules();
        String[] labels = new String[modules.size()], values = new String[modules.size()];
        boolean[] selected = new boolean[modules.size()];
        for (int i = 0; i < modules.size(); i++) {
            GboardPatchesBackupManager.ModulePlan m = modules.get(i);
            labels[i] = GboardPatchesBackupModuleLabels.label(host.getContext(), m.getModuleId(), m.getModuleName()) + " (" + m.getKeys().size() + ")";
            values[i] = m.getModuleId(); selected[i] = true;
        }
        GboardPatchesSettingsContract.showMultiChoiceDialog(host, text(host.getContext(), R.string.gboard_patches_backup_restore_modules_title),
                labels, values, selected, text(host.getContext(), R.string.gboard_patches_backup_restore_modules_action), chosen -> {
                    try {
                        Set<String> ids = new LinkedHashSet<>(chosen);
                        GboardPatchesSettingsContract.openFeature(host, new GboardPatchesRestorePreviewFeature(
                                host.getContext(), json, ids, GboardPatchesBackupManager.inspectRestore(host.getContext(), json, ids)));
                    } catch (Throwable f) { GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_patches_backup_restore_failed)); }
                });
    }

    private static String text(Context ctx, int res) { return GboardSettingsText.get(ctx, res); }
}
