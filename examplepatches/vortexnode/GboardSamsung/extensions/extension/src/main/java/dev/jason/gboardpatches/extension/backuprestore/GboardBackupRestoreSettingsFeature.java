package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.flagstore.GboardFlagStoreSettingsFeature;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardBackupRestoreSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String EXPORT_FILE_NAME = "gboard-patches-backup.json";
    private static final String JSON_MIME_TYPE = "application/json";

    private final String entryTitle;
    private final String entrySummary;
    private final Context context;

    public GboardBackupRestoreSettingsFeature(Context context) {
        this.context = context;
        entryTitle = text(context, R.string.gboard_patches_backup_restore_title);
        entrySummary = text(context, R.string.gboard_patches_backup_restore_summary);
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.BACKUP;
    }

    @Override
    public String getEntryTone() {
        return "slate";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context,
                GboardPatchesFeatureAvailability.FEATURE_BACKUP_RESTORE);
    }

    @Override
    public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
        return Collections.singletonList(
                new GboardFlagStoreSettingsFeature(context));
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        List<GboardPatchesSettingsContract.Row> patchesRows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        patchesRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_backup_export_title),
                null,
                true,
                () -> exportPatches(host)));
        patchesRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_backup_restore_action_title),
                null,
                true,
                () -> importPatches(host)));

        List<GboardPatchesSettingsContract.Row> autoBackupRows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        String schedule = GboardAutoBackupSettings.getSchedule(context);
        String treeUri = GboardAutoBackupSettings.getTreeUri(context);
        boolean hasFolder = !treeUri.isEmpty();
        autoBackupRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_auto_backup_schedule_title),
                scheduleLabel(context, schedule),
                true,
                () -> chooseAutoBackupSchedule(host)));
        autoBackupRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_auto_backup_folder_title),
                buildAutoBackupFolderSummary(context, treeUri),
                true,
                () -> pickAutoBackupFolder(host, null)));
        autoBackupRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_auto_backup_now_title),
                text(context, R.string.gboard_patches_auto_backup_now_summary),
                hasFolder,
                () -> runAutoBackupNow(host)));

        List<GboardPatchesSettingsContract.Row> flagRows = Collections.singletonList(
                new GboardPatchesSettingsContract.CommandRow(
                        text(context, R.string.gboard_flag_store_replacement_title),
                        null,
                        true,
                        () -> GboardPatchesSettingsContract.openFeature(host,
                                new GboardFlagStoreSettingsFeature(context))));

        List<GboardPatchesSettingsContract.Row> resetRows = Collections.singletonList(
                new GboardPatchesSettingsContract.CommandRow(
                        text(context, R.string.gboard_patches_reset_all_title),
                        text(context, R.string.gboard_patches_reset_all_summary),
                        true,
                        () -> confirmAndResetAll(host)));

        List<GboardPatchesSettingsContract.Section> sections =
                new ArrayList<GboardPatchesSettingsContract.Section>();
        sections.add(new GboardPatchesSettingsContract.Section(
                text(context, R.string.gboard_patches_backup_section_patches),
                null,
                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                patchesRows));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(context, R.string.gboard_patches_auto_backup_section),
                null,
                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                autoBackupRows));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(context, R.string.gboard_patches_backup_section_flags),
                null,
                GboardPatchesSettingsContract.SectionStyle.ADVANCED,
                flagRows));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(context, R.string.gboard_patches_backup_section_reset),
                null,
                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                resetRows));
        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                "Gboard",
                entryTitle,
                null,
                Collections.emptyList(),
                sections);
    }

    private static void chooseAutoBackupSchedule(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        String current = GboardAutoBackupSettings.getSchedule(ctx);
        String[] labels = new String[] {
                text(ctx, R.string.gboard_patches_auto_backup_schedule_off),
                text(ctx, R.string.gboard_patches_auto_backup_schedule_daily),
                text(ctx, R.string.gboard_patches_auto_backup_schedule_weekly),
                text(ctx, R.string.gboard_patches_auto_backup_schedule_monthly)
        };
        String[] values = new String[] {
                GboardAutoBackupSettings.SCHEDULE_OFF,
                GboardAutoBackupSettings.SCHEDULE_DAILY,
                GboardAutoBackupSettings.SCHEDULE_WEEKLY,
                GboardAutoBackupSettings.SCHEDULE_MONTHLY
        };
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(ctx, R.string.gboard_patches_auto_backup_schedule_title),
                labels,
                values,
                current,
                null,
                null,
                selected -> {
                    String normalized = GboardAutoBackupSettings.normalizeSchedule(selected);
                    if (GboardAutoBackupSettings.SCHEDULE_OFF.equals(normalized)) {
                        GboardAutoBackupSettings.setSchedule(ctx, normalized);
                        GboardAutoBackupManager.invalidateMemoryThrottle();
                        GboardPatchesSettingsContract.refresh(host);
                        return;
                    }
                    if (GboardAutoBackupSettings.getTreeUri(ctx).isEmpty()) {
                        pickAutoBackupFolder(host, normalized);
                    } else {
                        GboardAutoBackupSettings.setSchedule(ctx, normalized);
                        GboardAutoBackupManager.invalidateMemoryThrottle();
                        GboardPatchesSettingsContract.refresh(host);
                    }
                });
    }

    private static void pickAutoBackupFolder(
            GboardPatchesSettingsContract.FeatureHost host, String pendingSchedule) {
        Context ctx = host.getContext();
        String existing = GboardAutoBackupSettings.getTreeUri(ctx);
        GboardPatchesSettingsContract.openDocumentTree(
                host,
                existing.isEmpty() ? null : existing,
                treeUri -> {
                    if (treeUri == null || treeUri.trim().isEmpty()) {
                        return;
                    }
                    GboardAutoBackupSettings.setTreeUri(ctx, treeUri);
                    if (pendingSchedule != null) {
                        GboardAutoBackupSettings.setSchedule(ctx, pendingSchedule);
                    }
                    GboardAutoBackupManager.invalidateMemoryThrottle();
                    GboardPatchesSettingsContract.refresh(host);
                    GboardPatchesSettingsContract.showMessage(
                            host, text(ctx, R.string.gboard_patches_auto_backup_folder_saved));
                });
    }

    private static void runAutoBackupNow(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        GboardAutoBackupManager.runBackupNowAsync(ctx, (success, error) -> {
            GboardPatchesSettingsContract.refresh(host);
            GboardPatchesSettingsContract.showMessage(
                    host,
                    text(ctx, success
                            ? R.string.gboard_patches_auto_backup_now_done
                            : R.string.gboard_patches_auto_backup_now_failed));
        });
    }

    private static String scheduleLabel(Context ctx, String schedule) {
        if (GboardAutoBackupSettings.SCHEDULE_DAILY.equals(schedule)) {
            return text(ctx, R.string.gboard_patches_auto_backup_schedule_daily);
        }
        if (GboardAutoBackupSettings.SCHEDULE_WEEKLY.equals(schedule)) {
            return text(ctx, R.string.gboard_patches_auto_backup_schedule_weekly);
        }
        if (GboardAutoBackupSettings.SCHEDULE_MONTHLY.equals(schedule)) {
            return text(ctx, R.string.gboard_patches_auto_backup_schedule_monthly);
        }
        return text(ctx, R.string.gboard_patches_auto_backup_schedule_off);
    }

    private static String buildAutoBackupFolderSummary(Context ctx, String treeUri) {
        if (treeUri == null || treeUri.isEmpty()) {
            return text(ctx, R.string.gboard_patches_auto_backup_folder_not_selected);
        }
        String folder = GboardAutoBackupSettings.formatFolderDisplayName(treeUri);
        String lastError = GboardAutoBackupSettings.getLastError(ctx);
        if (!lastError.isEmpty()) {
            return folder + " • " + text(ctx, R.string.gboard_patches_auto_backup_status_error);
        }
        long lastSuccess = GboardAutoBackupSettings.getLastSuccessAt(ctx);
        if (lastSuccess > 0L) {
            String formatted = android.text.format.DateFormat.getDateFormat(ctx).format(
                    new java.util.Date(lastSuccess))
                    + " "
                    + android.text.format.DateFormat.getTimeFormat(ctx).format(
                    new java.util.Date(lastSuccess));
            return folder + " • " + String.format(
                    text(ctx, R.string.gboard_patches_auto_backup_status_last), formatted);
        }
        return folder;
    }

    private static void confirmAndResetAll(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        dev.jason.gboardpatches.extension.settings.GboardPatchesResetManager.showResetConfirmDialog(
                host,
                text(ctx, R.string.gboard_patches_reset_all_confirm_title),
                text(ctx, R.string.gboard_patches_reset_all_confirm_message),
                text(ctx, R.string.gboard_patches_reset_confirm_action),
                text(ctx, R.string.gboard_patches_reset_cancel_action),
                () -> {
                    dev.jason.gboardpatches.extension.settings.GboardPatchesResetManager
                            .resetAllPatchSettings(ctx);
                    GboardPatchesSettingsContract.refresh(host);
                    GboardPatchesSettingsContract.showMessage(
                            host, text(ctx, R.string.gboard_patches_reset_all_done));
                    if (host instanceof GboardPatchesSettingsContract.Host targetHost) {
                        try {
                            targetHost.requestTargetRestart();
                        } catch (Throwable ignored) {
                            // Next keyboard session picks up defaults cleanly.
                        }
                    }
                });
    }

    private static void exportPatches(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            String json = GboardPatchesBackupManager.exportBackup(host.getContext());
            GboardPatchesSettingsContract.createTextDocument(host,
                    EXPORT_FILE_NAME, JSON_MIME_TYPE, json,
                    () -> GboardPatchesSettingsContract.showMessage(host, text(
                            host.getContext(), R.string.gboard_patches_backup_export_done)));
        } catch (Throwable failure) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(host.getContext(), R.string.gboard_patches_backup_export_failed));
        }
    }

    private static void importPatches(GboardPatchesSettingsContract.FeatureHost host) {
        GboardPatchesSettingsContract.openTextDocument(host,
                new String[] {JSON_MIME_TYPE, "text/plain"},
                json -> {
                    Context ctx = host.getContext();
                    try {
                        GboardPatchesBackupManager.BackupPlan plan =
                                GboardPatchesBackupManager.inspectBackup(json);
                        Set<String> allModuleIds = new LinkedHashSet<>(plan.getModuleIds());
                        GboardPatchesBackupManager.RestoreMode defaultMode =
                                GboardPatchesBackupManager.RestoreMode.MERGE;
                        GboardPatchesBackupManager.RestorePreview preview =
                                GboardPatchesBackupManager.inspectRestore(
                                        ctx, json, allModuleIds, defaultMode);
                        GboardPatchesSettingsContract.openFeature(host,
                                new GboardPatchesRestorePreviewFeature(
                                        ctx, json, allModuleIds, preview, defaultMode));
                    } catch (Throwable failure) {
                        GboardPatchesSettingsContract.showMessage(host, text(
                                ctx, R.string.gboard_patches_backup_restore_failed));
                    }
                });
    }

    private static String text(Context context, int resourceId) {
        return GboardSettingsText.get(context, resourceId);
    }
}
