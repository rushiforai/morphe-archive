package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.os.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.*;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

/** One-tap migration: exports and restores Patches, Rambler Enhancements, and Gboard personal data. */
final class GboardMigrationCoordinator {
    private static final String RAMBLER_BACKUP_CLASS = "dev.abotmaker.ramblerenhancements.RamblerBackupManager";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long PROGRESS_TOAST_DELAY_MS = 700L;

    interface RamblerBridge { boolean isPresent(); String exportRawJson(Context context); boolean importJson(Context context, String json); }
    interface GatewaySupplier { GboardDataBackupGateway get(); }

    private static final RamblerBridge DEFAULT_RAMBLER_BRIDGE = new RamblerBridge() {
        @Override public boolean isPresent() { return GboardReflect.classOrNull(RAMBLER_BACKUP_CLASS, GboardMigrationCoordinator.class.getClassLoader()) != null; }
        @Override public String exportRawJson(Context context) { return invokeRambler("exportJson", context) instanceof String s ? s : null; }
        @Override public boolean importJson(Context context, String json) {
            Object res = invokeRambler("importJson", context, json);
            return Boolean.TRUE.equals(GboardReflect.getField(res, "success"));
        }
    };

    private static volatile RamblerBridge ramblerBridge = DEFAULT_RAMBLER_BRIDGE;
    private static volatile GatewaySupplier gatewaySupplier = GboardDataBackupTargetBinding::gateway;

    static void setRamblerBridgeForTesting(RamblerBridge bridge) { ramblerBridge = bridge != null ? bridge : DEFAULT_RAMBLER_BRIDGE; }
    static void setGatewaySupplierForTesting(GatewaySupplier supplier) { gatewaySupplier = supplier != null ? supplier : GboardDataBackupTargetBinding::gateway; }
    private GboardMigrationCoordinator() { }

    static void startExport(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        Runnable progress = delayedMessage(host, text(context, R.string.gboard_migration_working));
        String patchesJson;
        try { patchesJson = GboardPatchesBackupManager.exportBackup(context); }
        catch (Throwable f) { MAIN.removeCallbacks(progress); GboardPatchesSettingsContract.showMessage(host, text(context, R.string.gboard_patches_backup_export_failed)); return; }
        boolean ramblerPresent = ramblerBridge.isPresent();
        String ramblerJson = ramblerPresent ? exportRamblerJson(context) : null;
        if (ramblerPresent && ramblerJson == null) { MAIN.removeCallbacks(progress); GboardPatchesSettingsContract.showMessage(host, text(context, R.string.gboard_migration_export_rambler_failed)); return; }
        GboardDataBackupGateway gateway = gatewaySupplier.get();
        if (gateway == null) { MAIN.removeCallbacks(progress); writeBundle(host, patchesJson, ramblerJson, null, false); return; }
        gateway.export(context, null, (archive, error) -> {
            MAIN.removeCallbacks(progress);
            if (error != null || archive == null || archive.getData() == null || archive.getData().length == 0) {
                GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_migration_export_failed));
                return;
            }
            writeBundle(host, patchesJson, ramblerJson, archive.getData(), archive.getFailures() != null && !archive.getFailures().isEmpty());
        });
    }

    private static void writeBundle(GboardPatchesSettingsContract.FeatureHost host, String patchesJson, String ramblerJson, byte[] gboardData, boolean partial) {
        byte[] bundle;
        try { bundle = GboardMigrationBundle.write(patchesJson, ramblerJson, gboardData); }
        catch (Throwable f) { GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_migration_export_failed)); return; }
        int doneRes = partial ? R.string.gboard_migration_export_partial : R.string.gboard_migration_export_done;
        GboardPatchesSettingsContract.createBinaryDocument(host, GboardMigrationBundle.CANONICAL_FILE_NAME,
                GboardMigrationBundle.MIME_TYPE, bundle, () -> GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), doneRes)));
    }

    static void startImport(GboardPatchesSettingsContract.FeatureHost host) {
        GboardPatchesSettingsContract.openBinaryDocument(host, new String[] {
                GboardMigrationBundle.MIME_TYPE, "application/x-zip-compressed", "application/zip", "application/octet-stream", "application/json", "text/plain" },
                GboardMigrationBundle.MAX_BUNDLE_BYTES, doc -> {
            byte[] data = doc.getData();
            try {
                GboardMigrationBundle.Parts parts = GboardMigrationBundle.read(data);
                if (parts == null) MAIN.post(() -> {
                    GboardMigrationBundle.Parts single = singlePartFromJson(data);
                    if (single == null) GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_migration_import_invalid));
                    else confirmAndRestore(host, single);
                });
                else MAIN.post(() -> confirmAndRestore(host, parts));
            } catch (Throwable invalid) { MAIN.post(() -> GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), R.string.gboard_migration_import_invalid))); }
        });
    }

    static GboardMigrationBundle.Parts singlePartFromJson(byte[] data) {
        if (data == null || data.length == 0) return null;
        String json = new String(data, StandardCharsets.UTF_8).trim();
        if (json.isEmpty() || json.charAt(0) != '{') return null;
        JSONObject obj; try { obj = new JSONObject(json); } catch (JSONException invalid) { return null; }
        boolean isPatches = GboardPatchesBackupManager.FORMAT.equals(obj.optString("format", ""));
        boolean isRambler = "rambler-enhancements".equals(obj.optString("app", "")) && obj.optInt("schemaVersion", 0) > 0;
        if (!isPatches && !isRambler) return null;
        try { return GboardMigrationBundle.read(isRambler ? GboardMigrationBundle.write(null, json, null) : GboardMigrationBundle.write(json, null, null)); }
        catch (Throwable unreadable) { return null; }
    }

    private static void confirmAndRestore(GboardPatchesSettingsContract.FeatureHost host, GboardMigrationBundle.Parts parts) {
        Context context = host.getContext();
        List<String> present = new ArrayList<>();
        for (String id : GboardMigrationBundle.describe(parts)) present.add(labelFor(context, id));
        GboardPatchesSettingsContract.openFeature(host, new ConfirmFeature(context, parts, String.join(" · ", present)));
    }

    private static final class ConfirmFeature implements GboardPatchesSettingsContract.Feature {
        private final Context uiContext; private final GboardMigrationBundle.Parts parts; private final String present;
        ConfirmFeature(Context ctx, GboardMigrationBundle.Parts parts, String present) { this.uiContext = ctx; this.parts = parts; this.present = present; }
        @Override public String getEntryTitle() { return text(uiContext, R.string.gboard_migration_import_title); }
        @Override public String getEntrySummary() { return GboardSettingsText.format(uiContext, R.string.gboard_migration_import_body, present); }
        @Override public int getEntryIcon() { return GboardPatchesIcons.BACKUP; }
        @Override public String getEntryTone() { return "slate"; }
        @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM; }
        @Override public boolean isAvailable(Context c) { return true; }

        @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
            String title = getEntryTitle(), body = getEntrySummary();
            return new GboardPatchesSettingsContract.Screen(title, "Gboard", title, null, Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section(title, null, GboardPatchesSettingsContract.SectionStyle.DEFAULT, Arrays.asList(
                            new GboardPatchesSettingsContract.InfoRow(text(uiContext, R.string.gboard_migration_import_contents_title), body, true),
                            new GboardPatchesSettingsContract.DangerRow(text(uiContext, R.string.gboard_migration_import_action),
                                    text(uiContext, R.string.gboard_migration_import_action_summary), true, () -> restore(host, parts), title, body)))));
        }
    }

    static void restore(GboardPatchesSettingsContract.FeatureHost host, GboardMigrationBundle.Parts parts) {
        Context context = host.getContext();
        Runnable progress = delayedMessage(host, text(context, R.string.gboard_migration_working));
        int restored = 0; boolean patchesOk = true, ramblerOk = true;
        if (parts.hasPatches()) {
            try {
                GboardPatchesBackupManager.RestoreResult r = GboardPatchesBackupManager.restoreBackup(context, parts.patchesJson);
                if (r != null && r.isSuccess()) restored++; else { patchesOk = false; if (r != null && r.isPartialSuccess()) restored++; }
            } catch (Throwable f) { patchesOk = false; }
        }
        if (parts.hasRambler()) { ramblerOk = ramblerBridge.importJson(context, parts.ramblerJson); if (ramblerOk) restored++; }
        if (parts.hasGboardData()) { restoreGboardData(host, parts.gboardData, progress, restored, patchesOk, ramblerOk); return; }
        MAIN.removeCallbacks(progress);
        finish(host, restored, patchesOk, ramblerOk, true);
    }

    private static void restoreGboardData(GboardPatchesSettingsContract.FeatureHost host, byte[] data, Runnable progress, int restoredBefore, boolean patchesOk, boolean ramblerOk) {
        Context context = host.getContext(); GboardDataBackupGateway gateway = gatewaySupplier.get();
        if (gateway == null) { MAIN.removeCallbacks(progress); finish(host, restoredBefore, patchesOk, ramblerOk, false); return; }
        Set<String> everything;
        try { everything = new LinkedHashSet<>(GboardDataBackupSettings.importableIds(GboardDataBackupArchive.readManifest(data))); }
        catch (Throwable invalid) {
            MAIN.removeCallbacks(progress);
            if (restoredBefore > 0) finish(host, restoredBefore, patchesOk, ramblerOk, false);
            else { GboardPatchesSettingsContract.showMessage(host, text(context, R.string.gboard_migration_import_invalid)); GboardPatchesSettingsContract.refresh(host); }
            return;
        }
        if (everything.isEmpty()) { MAIN.removeCallbacks(progress); finish(host, restoredBefore, patchesOk, ramblerOk, false); return; }
        gateway.restore(context, data, everything, (result, error) -> {
            MAIN.removeCallbacks(progress);
            boolean gboardOk = error == null && result != null && result.isCompleteSuccess();
            boolean any = gboardOk || (error == null && result != null && hasAnyRestoredOutcome(result));
            finish(host, restoredBefore + (any ? 1 : 0), patchesOk, ramblerOk, gboardOk);
        });
    }

    private static boolean hasAnyRestoredOutcome(GboardDataBackupResults.Restore result) {
        for (GboardDataBackupResults.Outcome o : result.getOutcomes()) {
            if (o.getStatus() == GboardDataBackupResults.Status.RESTORED || o.getStatus() == GboardDataBackupResults.Status.PARTIAL) return true;
        }
        return false;
    }

    static void finish(GboardPatchesSettingsContract.FeatureHost host, int restored, boolean patchesOk, boolean ramblerOk, boolean gboardDataOk) {
        int res = restored <= 0 ? R.string.gboard_migration_import_failed
                : (patchesOk && ramblerOk && gboardDataOk ? R.string.gboard_migration_import_done : R.string.gboard_migration_import_partial);
        GboardPatchesSettingsContract.showMessage(host, text(host.getContext(), res));
        GboardPatchesSettingsContract.refresh(host);
    }

    static String exportRamblerJson(Context context) {
        String raw = ramblerBridge.exportRawJson(context);
        if (raw == null) return null;
        String trimmed = raw.trim();
        return trimmed.isEmpty() || "{}".equals(trimmed) ? null : raw;
    }

    private static Object invokeRambler(String method, Context context, Object... extra) {
        Class<?> cls = GboardReflect.classOrNull(RAMBLER_BACKUP_CLASS, GboardMigrationCoordinator.class.getClassLoader());
        if (cls == null) return null;
        Class<?>[] types = new Class<?>[extra.length + 1]; Object[] args = new Object[extra.length + 1];
        types[0] = Context.class; args[0] = context;
        for (int i = 0; i < extra.length; i++) { types[i + 1] = extra[i] instanceof String ? String.class : Object.class; args[i + 1] = extra[i]; }
        return GboardReflect.invokeWith(cls, null, method, types, args);
    }

    static String labelFor(Context context, String id) {
        return text(context, switch (id) {
            case "patches" -> R.string.gboard_migration_part_patches;
            case "rambler" -> R.string.gboard_migration_part_rambler;
            default -> R.string.gboard_migration_part_gboard_data;
        });
    }

    private static Runnable delayedMessage(GboardPatchesSettingsContract.FeatureHost host, String msg) {
        Runnable show = () -> GboardPatchesSettingsContract.showMessage(host, msg);
        MAIN.postDelayed(show, PROGRESS_TOAST_DELAY_MS);
        return show;
    }

    private static String text(Context ctx, int res) { return GboardSettingsText.get(ctx, res); }
}
