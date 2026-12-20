package dev.jason.gboardpatches.extension.backuprestore.flagstore;

import android.content.Context;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.GboardExportFileNames;
import dev.jason.gboardpatches.extension.settings.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Settings surface for byte-exact Gboard flag-store replacement. */
public final class GboardFlagStoreSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private final String entryTitle, entrySummary;

    public GboardFlagStoreSettingsFeature(Context context) {
        entryTitle = text(context, R.string.gboard_flag_store_replacement_title);
        entrySummary = text(context, R.string.gboard_flag_store_replacement_summary);
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public boolean isAvailable(Context context) { return GboardPatchesFeatureAvailability.hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_BACKUP_RESTORE); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        GboardFlagStorageStatus status = GboardFlagStoreManager.inspect(context).getStatus();
        List<GboardPatchesSettingsContract.Row> exportRows = Arrays.asList(
                exportRow(host, status, GboardFlagStoreFiles.PROTO_FILE, status.isProtoStorePresent()),
                exportRow(host, status, GboardFlagStoreFiles.LEGACY_OVERRIDE_FILE, status.isLegacyOverridePresent()),
                exportRow(host, status, GboardFlagStoreFiles.LEGACY_VALUE_FILE, status.isLegacyValuePresent()));
        List<GboardPatchesSettingsContract.Row> importRows = Collections.singletonList(
                new GboardPatchesSettingsContract.CommandRow(text(context, R.string.gboard_flag_store_replacement_choose_title),
                        null, status.getBackend() != GboardFlagStorageStatus.Backend.LOADING && status.getBackend() != GboardFlagStorageStatus.Backend.UNAVAILABLE,
                        () -> chooseReplacement(host)));
        return new GboardPatchesSettingsContract.Screen(entryTitle, text(context, R.string.gboard_patches_header_badge),
                entryTitle, entrySummary, Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(context, R.string.gboard_patches_backup_flag_backend_title), backendSummary(context, status), backendTone(status))),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(text(context, R.string.gboard_flag_store_replacement_export_section), null, GboardPatchesSettingsContract.SectionStyle.DEFAULT, exportRows),
                        new GboardPatchesSettingsContract.Section(text(context, R.string.gboard_flag_store_replacement_import_section), null, GboardPatchesSettingsContract.SectionStyle.ADVANCED, importRows)));
    }

    private GboardPatchesSettingsContract.Row exportRow(GboardPatchesSettingsContract.FeatureHost host, GboardFlagStorageStatus status, String fileName, boolean enabled) {
        boolean known = status.getBackend() != GboardFlagStorageStatus.Backend.LOADING && status.getBackend() != GboardFlagStorageStatus.Backend.UNAVAILABLE;
        return new GboardPatchesSettingsContract.CommandRow(text(host.getContext(), R.string.gboard_flag_store_replacement_export_file, fileName),
                !enabled && known ? text(host.getContext(), R.string.gboard_flag_store_replacement_file_missing) : null, enabled, () -> exportFile(host, fileName));
    }

    private void exportFile(GboardPatchesSettingsContract.FeatureHost host, String fileName) {
        try {
            byte[] data = GboardFlagStoreManager.export(host.getContext(), fileName);
            GboardPatchesSettingsContract.createBinaryDocument(host, fileName, fileName.endsWith(".xml") ? "application/xml" : "application/octet-stream", data,
                    () -> GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_flag_store_replacement_export_done)));
        } catch (Throwable failure) {
            GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_flag_store_replacement_export_failed));
        }
    }

    private void chooseReplacement(GboardPatchesSettingsContract.FeatureHost host) {
        GboardPatchesSettingsContract.openBinaryDocument(host, new String[] { "application/octet-stream", "application/xml", "text/xml" }, document -> {
            String name = canonicalFileName(document.getDisplayName());
            if (name == null) { GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_flag_store_replacement_invalid_name)); return; }
            try {
                byte[] current = GboardFlagStoreManager.read(host.getContext(), name);
                GboardFlagStoreDiff.Result diff = GboardFlagStoreDiff.compare(name, current, document.getData());
                GboardPatchesSettingsContract.openFeature(host, new GboardFlagStoreDiffSettingsFeature(host.getContext(), name, document.getData(), diff));
            } catch (Throwable failure) {
                GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_flag_store_diff_decode_failed));
            }
        });
    }

    static String canonicalFileName(String displayName) {
        return GboardExportFileNames.canonicalImportedName(displayName, GboardFlagStoreFiles.PROTO_FILE,
                GboardFlagStoreFiles.LEGACY_OVERRIDE_FILE, GboardFlagStoreFiles.LEGACY_VALUE_FILE);
    }

    private static String backendSummary(Context context, GboardFlagStorageStatus status) {
        String summary = text(context, switch (status.getBackend()) {
            case LOADING -> R.string.gboard_patches_backup_flag_backend_loading;
            case JETPACK_PROTO -> R.string.gboard_patches_backup_flag_backend_proto;
            case JETPACK_PROTO_WITH_LEGACY_FILES -> R.string.gboard_patches_backup_flag_backend_proto_with_legacy;
            case LEGACY_SHARED_PREFERENCES -> R.string.gboard_patches_backup_flag_backend_legacy;
            case NOT_CREATED -> R.string.gboard_patches_backup_flag_backend_not_created;
            case UNAVAILABLE -> R.string.gboard_patches_backup_flag_backend_unavailable;
        });
        List<String> mod = new ArrayList<>();
        if (status.isProtoStorePresent()) mod.add(text(context, R.string.gboard_patches_backup_flag_backend_proto_last_modified, formatMod(context, status.getProtoStoreLastModified())));
        if (status.isLegacyOverridePresent()) mod.add(text(context, R.string.gboard_patches_backup_flag_backend_override_last_modified, formatMod(context, status.getLegacyOverrideLastModified())));
        if (status.isLegacyValuePresent()) mod.add(text(context, R.string.gboard_patches_backup_flag_backend_value_last_modified, formatMod(context, status.getLegacyValueLastModified())));
        return mod.isEmpty() ? summary : summary + "\n\n" + String.join("\n", mod);
    }

    private static String formatMod(Context ctx, long ts) {
        return ts <= 0L ? text(ctx, R.string.gboard_patches_backup_flag_backend_time_unknown) : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(ts));
    }

    private static GboardPatchesSettingsContract.StatusTone backendTone(GboardFlagStorageStatus status) {
        return switch (status.getBackend()) {
            case JETPACK_PROTO, LEGACY_SHARED_PREFERENCES -> GboardPatchesSettingsContract.StatusTone.INFO;
            case LOADING -> GboardPatchesSettingsContract.StatusTone.NEUTRAL;
            default -> GboardPatchesSettingsContract.StatusTone.WARNING;
        };
    }

    private static String text(Context ctx, int id, Object... args) {
        String v = GboardSettingsText.get(ctx, id);
        return args.length == 0 ? v : String.format(v, args);
    }
}
