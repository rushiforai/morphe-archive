package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

import android.content.Context;
import android.os.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;

/** Export and import rows for Gboard's personal data on the Backup &amp; Restore page. */
public final class GboardDataBackupSettings {
    private static final int MAX_IMPORT_BYTES = 192 * 1024 * 1024;
    private static final String CLIPBOARD_PROVIDER = "clipboard";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long PROGRESS_TOAST_DELAY_MS = 700L;
    private static final List<String> DISPLAY_ORDER = Arrays.asList(
            "delight5_user_history", "hmm_user_history", "mozc", "delight5_blocklist", "personal_dictionary",
            "expression_history", "image-file-backup", "customized_theme", CLIPBOARD_PROVIDER, GboardDataBackupArchive.SETTINGS_ID, "usage_store");

    private GboardDataBackupSettings() { }

    public static GboardPatchesSettingsContract.Section section(GboardPatchesSettingsContract.FeatureHost host, GboardDataBackupGateway gateway) {
        Context context = host.getContext();
        return new GboardPatchesSettingsContract.Section(text(context, R.string.gboard_data_backup_section_title),
                text(context, R.string.gboard_data_backup_section_description), GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                Arrays.asList(
                        new GboardPatchesSettingsContract.CommandRow(text(context, R.string.gboard_data_backup_export_title),
                                text(context, R.string.gboard_data_backup_export_summary), gateway != null, () -> startExport(host, gateway)),
                        new GboardPatchesSettingsContract.CommandRow(text(context, R.string.gboard_data_backup_import_title),
                                text(context, R.string.gboard_data_backup_import_summary), gateway != null, () -> startImport(host, gateway)),
                        new GboardPatchesSettingsContract.InfoRow(text(context, R.string.gboard_data_backup_notes_title),
                                text(context, R.string.gboard_data_backup_notes_summary), true)));
    }

    static void startExport(GboardPatchesSettingsContract.FeatureHost host, GboardDataBackupGateway gateway) {
        Context context = host.getContext();
        Runnable progress = delayedMessage(host, text(context, R.string.gboard_data_backup_reading));
        gateway.inspect(context, (inspection, error) -> {
            MAIN.removeCallbacks(progress);
            if (inspection == null) { GboardPatchesSettingsContract.showMessage(host, withDetail(text(context, R.string.gboard_data_backup_unavailable), error)); return; }
            List<String> values = new ArrayList<>();
            for (GboardDataBackupResults.Provider p : inspection.getProviders()) values.add(p.getId());
            values.add(GboardDataBackupArchive.SETTINGS_ID); sortForDisplay(values);
            String[] labels = new String[values.size()]; boolean[] selected = new boolean[values.size()];
            for (int i = 0; i < labels.length; i++) {
                String id = values.get(i);
                labels[i] = providerLabel(context, id, categoryOf(inspection, id));
                selected[i] = !CLIPBOARD_PROVIDER.equals(id);
            }
            GboardPatchesSettingsContract.showMultiChoiceDialog(host, text(context, R.string.gboard_data_backup_export_select_title),
                    labels, values.toArray(new String[0]), selected, text(context, R.string.gboard_data_backup_export_action), chosen -> export(host, gateway, chosen));
        });
    }

    private static String categoryOf(GboardDataBackupResults.Inspection inspection, String id) {
        if (GboardDataBackupArchive.SETTINGS_ID.equals(id)) return GboardDataBackupArchive.SETTINGS_CATEGORY;
        for (GboardDataBackupResults.Provider p : inspection.getProviders()) if (p.getId().equals(id)) return p.getCategory();
        return null;
    }

    private static void export(GboardPatchesSettingsContract.FeatureHost host, GboardDataBackupGateway gateway, List<String> chosen) {
        if (chosen == null || chosen.isEmpty()) return;
        Context context = host.getContext();
        Runnable progress = delayedMessage(host, text(context, R.string.gboard_data_backup_working));
        gateway.export(context, new LinkedHashSet<>(chosen), (archive, error) -> {
            MAIN.removeCallbacks(progress);
            if (archive == null || archive.getData() == null) {
                GboardPatchesSettingsContract.showMessage(host, withDetail(text(context, R.string.gboard_data_backup_export_failed), error));
                return;
            }
            String done = archive.getFailures().isEmpty() ? format(context, R.string.gboard_data_backup_export_done, archive.getEntryCount())
                    : format(context, R.string.gboard_data_backup_export_partial, archive.getEntryCount(), archive.getFailures().size());
            GboardPatchesSettingsContract.createBinaryDocument(host, GboardDataBackupArchive.CANONICAL_FILE_NAME,
                    GboardDataBackupArchive.MIME_TYPE, archive.getData(), () -> GboardPatchesSettingsContract.showMessage(host, done));
        });
    }

    private static void startImport(GboardPatchesSettingsContract.FeatureHost host, GboardDataBackupGateway gateway) {
        GboardPatchesSettingsContract.openBinaryDocument(host, new String[] { GboardDataBackupArchive.MIME_TYPE, "application/x-zip-compressed", "application/octet-stream" },
                MAX_IMPORT_BYTES, doc -> {
            byte[] data = doc.getData();
            try { GboardDataBackupArchive.Manifest manifest = GboardDataBackupArchive.readManifest(data); MAIN.post(() -> chooseImport(host, gateway, data, manifest)); }
            catch (Throwable invalid) { MAIN.post(() -> GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_data_backup_import_invalid))); }
        });
    }

    private static void chooseImport(GboardPatchesSettingsContract.FeatureHost host, GboardDataBackupGateway gateway, byte[] data, GboardDataBackupArchive.Manifest manifest) {
        Context context = host.getContext(); List<String> values = importableIds(manifest);
        if (values.isEmpty()) { GboardPatchesSettingsContract.showMessage(host, text(context, R.string.gboard_data_backup_import_empty)); return; }
        String[] labels = new String[values.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = labelFor(context, manifest, values.get(i));
        boolean[] selected = new boolean[values.size()]; Arrays.fill(selected, true);
        GboardPatchesSettingsContract.showMultiChoiceDialog(host, format(context, R.string.gboard_data_backup_import_select_title, manifest.getGboardVersionName()),
                labels, values.toArray(new String[0]), selected, text(context, R.string.gboard_data_backup_import_next), chosen -> {
                    if (chosen != null && !chosen.isEmpty()) {
                        GboardPatchesSettingsContract.openFeature(host, new GboardDataRestoreConfirmFeature(context, gateway, data, manifest, new LinkedHashSet<>(chosen)));
                    }
                });
    }

    public static List<String> importableIds(GboardDataBackupArchive.Manifest manifest) {
        List<String> values = new ArrayList<>();
        for (GboardDataBackupArchive.ProviderEntry p : manifest.getProviders()) if (!p.getKeys().isEmpty()) values.add(p.getId());
        if (manifest.hasSettings()) values.add(GboardDataBackupArchive.SETTINGS_ID);
        sortForDisplay(values);
        return values;
    }

    static String labelFor(Context context, GboardDataBackupArchive.Manifest manifest, String id) {
        if (GboardDataBackupArchive.SETTINGS_ID.equals(id)) return providerLabel(context, id, GboardDataBackupArchive.SETTINGS_CATEGORY);
        GboardDataBackupArchive.ProviderEntry p = manifest.provider(id);
        return providerLabel(context, id, p == null ? null : p.getCategory());
    }

    static void restore(GboardPatchesSettingsContract.FeatureHost host, GboardDataBackupGateway gateway,
            byte[] data, GboardDataBackupArchive.Manifest manifest, Set<String> selected, Runnable onFinished) {
        Context context = host.getContext();
        Runnable progress = delayedMessage(host, text(context, R.string.gboard_data_backup_working));
        gateway.restore(context, data, selected, (result, error) -> {
            MAIN.removeCallbacks(progress);
            if (onFinished != null) onFinished.run();
            if (result == null) {
                GboardPatchesSettingsContract.showMessage(host, error != null && error.contains(GboardDataBackupResults.ERROR_NEWER_GBOARD)
                        ? format(context, R.string.gboard_data_backup_import_newer, manifest.getGboardVersionName())
                        : withDetail(text(context, R.string.gboard_data_backup_import_failed), error));
                return;
            }
            GboardPatchesSettingsContract.openFeature(host, new GboardDataRestoreResultFeature(context, result));
        });
    }

    static void sortForDisplay(List<String> ids) { ids.sort(Comparator.comparingInt(id -> { int i = DISPLAY_ORDER.indexOf(id); return i < 0 ? DISPLAY_ORDER.size() : i; })); }

    private static Runnable delayedMessage(GboardPatchesSettingsContract.FeatureHost host, String msg) {
        Runnable show = () -> GboardPatchesSettingsContract.showMessage(host, msg);
        MAIN.postDelayed(show, PROGRESS_TOAST_DELAY_MS);
        return show;
    }

    static String providerLabel(Context context, String id, String category) {
        int res = switch (id) {
            case "delight5_user_history" -> R.string.gboard_data_backup_provider_latin_history;
            case "hmm_user_history" -> R.string.gboard_data_backup_provider_chinese_history;
            case "mozc" -> R.string.gboard_data_backup_provider_japanese_history;
            case "delight5_blocklist" -> R.string.gboard_data_backup_provider_blocklist;
            case "personal_dictionary" -> R.string.gboard_data_backup_provider_personal_dictionary;
            case "expression_history" -> R.string.gboard_data_backup_provider_expression_history;
            case "image-file-backup" -> R.string.gboard_data_backup_provider_expression_images;
            case "customized_theme" -> R.string.gboard_data_backup_provider_themes;
            case "clipboard" -> R.string.gboard_data_backup_provider_clipboard;
            case "usage_store" -> R.string.gboard_data_backup_provider_usage;
            case GboardDataBackupArchive.SETTINGS_ID -> R.string.gboard_data_backup_provider_settings;
            default -> 0;
        };
        if (res != 0) return text(context, res);
        return category == null || category.isEmpty() ? id : id + " (" + category + ")";
    }

    private static String withDetail(String msg, String detail) { return detail == null || detail.trim().isEmpty() ? msg : msg + "\n" + detail; }
    static String text(Context ctx, int resId) { return GboardSettingsText.get(ctx, resId); }
    static String format(Context ctx, int resId, Object... args) { return GboardSettingsText.format(ctx, resId, args); }
}
