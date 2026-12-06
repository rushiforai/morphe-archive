package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupArchive;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupGateway;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupSettings;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupTargetBinding;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * One-tap migration: exports Patches settings, Rambler Enhancements settings and Gboard's personal
 * data into a single archive, and restores all three from one file.
 *
 * <p>Rambler Enhancements lives in a different extension module, so its JSON codec is reached
 * reflectively; a missing codec simply leaves that part out instead of failing the export.</p>
 */
final class GboardMigrationCoordinator {
    private static final String RAMBLER_BACKUP_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerBackupManager";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long PROGRESS_TOAST_DELAY_MS = 700L;

    private GboardMigrationCoordinator() {
    }

    // ---------------------------------------------------------------------------------------
    // Export
    // ---------------------------------------------------------------------------------------

    static void startExport(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        Runnable progress = delayedMessage(host,
                text(context, R.string.gboard_migration_working));
        String patchesJson;
        try {
            patchesJson = GboardPatchesBackupManager.exportBackup(context);
        } catch (Throwable failure) {
            MAIN.removeCallbacks(progress);
            GboardPatchesSettingsContract.showMessage(host,
                    text(context, R.string.gboard_patches_backup_export_failed));
            return;
        }
        String ramblerJson = exportRamblerJson(context);
        GboardDataBackupGateway gateway = GboardDataBackupTargetBinding.gateway();
        if (gateway == null) {
            MAIN.removeCallbacks(progress);
            writeBundle(host, patchesJson, ramblerJson, null);
            return;
        }
        gateway.export(context, null, (archive, error) -> {
            MAIN.removeCallbacks(progress);
            writeBundle(host, patchesJson, ramblerJson,
                    archive == null ? null : archive.getData());
        });
    }

    private static void writeBundle(
            GboardPatchesSettingsContract.FeatureHost host, String patchesJson,
            String ramblerJson, byte[] gboardData) {
        Context context = host.getContext();
        byte[] bundle;
        try {
            bundle = GboardMigrationBundle.write(patchesJson, ramblerJson, gboardData);
        } catch (Throwable failure) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(context, R.string.gboard_migration_export_failed));
            return;
        }
        GboardPatchesSettingsContract.createBinaryDocument(host,
                GboardMigrationBundle.CANONICAL_FILE_NAME,
                GboardMigrationBundle.MIME_TYPE,
                bundle,
                () -> GboardPatchesSettingsContract.showMessage(host,
                        text(context, R.string.gboard_migration_export_done)));
    }

    // ---------------------------------------------------------------------------------------
    // Import
    // ---------------------------------------------------------------------------------------

    static void startImport(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        GboardPatchesSettingsContract.openBinaryDocument(host,
                new String[] {
                        GboardMigrationBundle.MIME_TYPE, "application/x-zip-compressed",
                        "application/zip", "application/octet-stream", "application/json",
                        "text/plain"},
                GboardMigrationBundle.MAX_BUNDLE_BYTES,
                document -> {
                    byte[] data = document.getData();
                    GboardMigrationBundle.Parts parts;
                    try {
                        parts = GboardMigrationBundle.read(data);
                    } catch (Throwable invalid) {
                        MAIN.post(() -> GboardPatchesSettingsContract.showMessage(host,
                                text(context, R.string.gboard_migration_import_invalid)));
                        return;
                    }
                    if (parts == null) {
                        // Not a bundle: accept the standalone single-part exports too.
                        MAIN.post(() -> importSinglePart(host, data));
                        return;
                    }
                    MAIN.post(() -> confirmAndRestore(host, parts));
                });
    }

    private static void importSinglePart(
            GboardPatchesSettingsContract.FeatureHost host, byte[] data) {
        GboardMigrationBundle.Parts parts = singlePartFromJson(data);
        if (parts == null) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(host.getContext(), R.string.gboard_migration_import_invalid));
            return;
        }
        confirmAndRestore(host, parts);
    }

    /**
     * Wraps a standalone JSON export so it restores through the same one-tap path. Returns
     * {@code null} when the bytes are neither a Patches nor a Rambler JSON export.
     */
    private static GboardMigrationBundle.Parts singlePartFromJson(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        String json = new String(data, StandardCharsets.UTF_8).trim();
        if (json.isEmpty() || json.charAt(0) != '{') {
            return null;
        }
        boolean rambler = json.contains("\"rambler-enhancements\"");
        try {
            byte[] bundle = rambler
                    ? GboardMigrationBundle.write(null, json, null)
                    : GboardMigrationBundle.write(json, null, null);
            return GboardMigrationBundle.read(bundle);
        } catch (Throwable unreadable) {
            return null;
        }
    }

    private static void confirmAndRestore(
            GboardPatchesSettingsContract.FeatureHost host, GboardMigrationBundle.Parts parts) {
        Context context = host.getContext();
        List<String> present = GboardMigrationBundle.describe(parts);
        StringBuilder summary = new StringBuilder();
        for (String id : present) {
            if (summary.length() > 0) {
                summary.append(" · ");
            }
            summary.append(labelFor(context, id));
        }
        GboardPatchesSettingsContract.openFeature(host,
                new ConfirmFeature(context, parts, summary.toString()));
    }

    /** Confirmation page: one tap restores every part the bundle holds. */
    private static final class ConfirmFeature implements GboardPatchesSettingsContract.Feature {
        private final Context uiContext;
        private final GboardMigrationBundle.Parts parts;
        private final String present;

        ConfirmFeature(Context context, GboardMigrationBundle.Parts parts, String present) {
            this.uiContext = context;
            this.parts = parts;
            this.present = present;
        }

        @Override
        public String getEntryTitle() {
            return GboardMigrationCoordinator.text(uiContext, R.string.gboard_migration_import_title);
        }

        @Override
        public String getEntrySummary() {
            return GboardSettingsText.format(
                    uiContext, R.string.gboard_migration_import_body, present);
        }

        @Override
        public int getEntryIcon() {
            return dev.jason.gboardpatches.extension.settings.GboardPatchesIcons.BACKUP;
        }

        @Override
        public String getEntryTone() {
            return "slate";
        }

        @Override
        public String getRootSectionKey() {
            return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM;
        }

        @Override
        public boolean isAvailable(Context context) {
            return true;
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            List<GboardPatchesSettingsContract.Row> rows = new java.util.ArrayList<>();
            rows.add(new GboardPatchesSettingsContract.InfoRow(
                    GboardMigrationCoordinator.text(uiContext, R.string.gboard_migration_import_contents_title),
                    GboardSettingsText.format(
                            uiContext, R.string.gboard_migration_import_body, present),
                    true));
            rows.add(new GboardPatchesSettingsContract.DangerRow(
                    GboardMigrationCoordinator.text(uiContext, R.string.gboard_migration_import_action),
                    GboardMigrationCoordinator.text(uiContext, R.string.gboard_migration_import_action_summary),
                    true,
                    () -> restore(host, parts),
                    GboardMigrationCoordinator.text(uiContext, R.string.gboard_migration_import_title),
                    GboardSettingsText.format(
                            uiContext, R.string.gboard_migration_import_body, present)));
            return new GboardPatchesSettingsContract.Screen(
                    GboardMigrationCoordinator.text(uiContext, R.string.gboard_migration_import_title),
                    "Gboard",
                    GboardMigrationCoordinator.text(uiContext, R.string.gboard_migration_import_title),
                    null,
                    java.util.Collections.emptyList(),
                    java.util.Collections.singletonList(
                            new GboardPatchesSettingsContract.Section(
                                    GboardMigrationCoordinator.text(uiContext, R.string.gboard_migration_import_title),
                                    null,
                                    GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                                    rows)));
        }
    }

    private static void restore(
            GboardPatchesSettingsContract.FeatureHost host, GboardMigrationBundle.Parts parts) {
        Context context = host.getContext();
        Runnable progress = delayedMessage(host,
                text(context, R.string.gboard_migration_working));
        int restored = 0;
        boolean patchesOk = true;
        boolean ramblerOk = true;
        if (parts.hasPatches()) {
            try {
                GboardPatchesBackupManager.restoreBackup(context, parts.patchesJson);
                restored++;
            } catch (Throwable failure) {
                patchesOk = false;
            }
        }
        if (parts.hasRambler()) {
            ramblerOk = importRamblerJson(context, parts.ramblerJson);
            if (ramblerOk) {
                restored++;
            }
        }
        if (parts.hasGboardData()) {
            restoreGboardData(host, parts.gboardData, progress, restored, patchesOk, ramblerOk);
            return;
        }
        MAIN.removeCallbacks(progress);
        finish(host, restored, patchesOk, ramblerOk);
    }

    private static void restoreGboardData(
            GboardPatchesSettingsContract.FeatureHost host, byte[] data, Runnable progress,
            int restoredBefore, boolean patchesOk, boolean ramblerOk) {
        Context context = host.getContext();
        GboardDataBackupGateway gateway = GboardDataBackupTargetBinding.gateway();
        if (gateway == null) {
            MAIN.removeCallbacks(progress);
            finish(host, restoredBefore, patchesOk, ramblerOk);
            return;
        }
        // Restoring every provider the archive holds is the point of a one-tap migration.
        java.util.Set<String> everything = new java.util.LinkedHashSet<>();
        try {
            everything.addAll(GboardDataBackupSettings.importableIds(
                    GboardDataBackupArchive.readManifest(data)));
        } catch (Throwable invalid) {
            MAIN.removeCallbacks(progress);
            GboardPatchesSettingsContract.showMessage(host,
                    text(context, R.string.gboard_migration_import_invalid));
            return;
        }
        gateway.restore(context, data, everything, (result, error) -> {
            MAIN.removeCallbacks(progress);
            finish(host, restoredBefore + (result != null ? 1 : 0), patchesOk, ramblerOk);
        });
    }

    private static void finish(GboardPatchesSettingsContract.FeatureHost host, int restored,
            boolean patchesOk, boolean ramblerOk) {
        Context context = host.getContext();
        GboardPatchesSettingsContract.showMessage(host,
                restored <= 0
                        ? text(context, R.string.gboard_migration_import_failed)
                        : text(context, R.string.gboard_migration_import_done));
        GboardPatchesSettingsContract.refresh(host);
    }

    // ---------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------

    private static String exportRamblerJson(Context context) {
        Object result = invokeRambler("exportJson", context);
        return result instanceof String json && !json.trim().isEmpty() ? json : null;
    }

    private static boolean importRamblerJson(Context context, String json) {
        Object result = invokeRambler("importJson", context, json);
        if (result == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(result.getClass().getField("success").get(result));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object invokeRambler(String method, Context context, Object... extra) {
        try {
            Class<?> cls = Class.forName(RAMBLER_BACKUP_CLASS);
            Class<?>[] types = new Class<?>[extra.length + 1];
            Object[] args = new Object[extra.length + 1];
            types[0] = Context.class;
            args[0] = context;
            for (int i = 0; i < extra.length; i++) {
                types[i + 1] = extra[i] instanceof String ? String.class : Object.class;
                args[i + 1] = extra[i];
            }
            Method m = cls.getMethod(method, types);
            return m.invoke(null, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String labelFor(Context context, String id) {
        int resource = switch (id) {
            case "patches" -> R.string.gboard_migration_part_patches;
            case "rambler" -> R.string.gboard_migration_part_rambler;
            default -> R.string.gboard_migration_part_gboard_data;
        };
        return text(context, resource);
    }

    private static Runnable delayedMessage(
            GboardPatchesSettingsContract.FeatureHost host, String message) {
        Runnable show = () -> GboardPatchesSettingsContract.showMessage(host, message);
        MAIN.postDelayed(show, PROGRESS_TOAST_DELAY_MS);
        return show;
    }

    private static String text(Context context, int resource) {
        return GboardSettingsText.get(context, resource);
    }
}
