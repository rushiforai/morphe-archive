package app.morphe.extension.shared.patches.backup.health;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Environment;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.patches.GmsCoreSupportPatch;
import app.morphe.extension.shared.patches.backup.PhotosBackupHelper;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkManager;
import app.morphe.extension.shared.patches.network.FullSpeedSchedule;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * On-device Quota & Pipeline Verification Ledger for Backup Health.
 */
public final class QuotaLedgerScreen {

    private QuotaLedgerScreen() {}

    public static final class DbSummary {
        public int cloudItems;
        public int localItems;
        public int backedUpLocalItems;
        public int pendingLocalItems;
        public String sourceDb = "None detected yet";
    }

    public static DbSummary inspectLocalPhotosDb(Context context) {
        DbSummary summary = new DbSummary();
        if (context == null) return summary;
        try {
            String[] dbs = context.databaseList();
            if (dbs == null) return summary;
            for (String dbName : dbs) {
                if (dbName == null || !dbName.startsWith("gphotos") || !dbName.endsWith(".db")) continue;
                File dbFile = context.getDatabasePath(dbName);
                if (dbFile == null || !dbFile.exists()) continue;
                try (SQLiteDatabase db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
                    int remote = queryCount(db, "SELECT COUNT(*) FROM remote_media WHERE state = 0");
                    int local = queryCount(db, "SELECT COUNT(*) FROM local_media WHERE (state = 0 OR state IS NULL) AND (trash_timestamp IS NULL OR trash_timestamp = 0)");
                    int backed = queryCount(db, "SELECT COUNT(*) FROM local_media lm INNER JOIN remote_media rm ON lm.dedup_key = rm.dedup_key WHERE rm.state = 0");
                    if (remote > summary.cloudItems || local > summary.localItems) {
                        summary.cloudItems = remote;
                        summary.localItems = local;
                        summary.backedUpLocalItems = Math.min(local, backed);
                        summary.pendingLocalItems = Math.max(0, local - summary.backedUpLocalItems);
                        summary.sourceDb = dbName;
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return summary;
    }

    private static int queryCount(SQLiteDatabase db, String sql) {
        try (Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) return c.getInt(0);
        } catch (Throwable ignored) {}
        return 0;
    }

    public static void showLedgerAndSelfCheck(Activity activity, Theme theme) {
        float d = activity.getResources().getDisplayMetrics().density;
        DbSummary db = inspectLocalPhotosDb(activity);

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, MorpheUiPrimitives.dp(d, 400)));
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(MorpheUiPrimitives.dp(d, 20));

        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 20));
        scroll.addView(layout);

        String quotaExpectation = DeviceSpoofHelper.isOriginalDevice()
                ? "Metered by profile choice (Original Device selected)"
                : (DeviceSpoofHelper.isStorageSaver()
                        ? "0 B unmetered target (Pixel 5 Storage Saver pipeline)"
                        : "0 B unmetered target (Pixel XL Original Quality pipeline)");
        MorpheUiPrimitives.addInfoCard(activity, layout, d, theme, "Backup Identity & Quota Policy",
                "Active Profile: " + DeviceSpoofHelper.getProfileDisplayName() + "\n"
                        + "Effective Spoof: " + DeviceSpoofHelper.getModel() + " (" + DeviceSpoofHelper.getDevice() + ")\n"
                        + (DeviceSpoofHelper.isHybridAiEnabled()
                                ? "AI Spoof: " + DeviceSpoofHelper.getAiModel() + " (" + DeviceSpoofHelper.getAiDevice() + ")\n"
                                : "")
                        + "Quota Pipeline: " + quotaExpectation);

        MorpheUiPrimitives.addInfoCard(activity, layout, d, theme, "On-Device Library Ledger (" + db.sourceDb + ")",
                "Cloud-indexed items: " + db.cloudItems + "\n"
                        + "Local media items: " + db.localItems + "\n"
                        + "Matched as backed up: " + db.backedUpLocalItems + "\n"
                        + "Local-only / pending: " + db.pendingLocalItems);

        List<String> checks = runPipelineSelfChecks(activity);
        StringBuilder checkText = new StringBuilder();
        for (int i = 0; i < checks.size(); i++) {
            if (i > 0) checkText.append('\n');
            checkText.append(checks.get(i));
        }
        MorpheUiPrimitives.addInfoCard(activity, layout, d, theme, "Pipeline & Environment Self-Check", checkText.toString());

        layout.addView(MorpheUiPrimitives.bodyTv(activity,
                "Provenance: Computed locally from read-only Photos SQLite, SharedPreferences, DeviceSpoofHelper, and Android PowerManager. Server-side quota truth is managed by Google.",
                11f, theme.textSecondary));

        MorpheUiPrimitives.createM3ActionDialog(activity, "Backup Pipeline Ledger", scroll, "Refresh", () -> {
            Toast.makeText(activity, "Pipeline ledger refreshed", Toast.LENGTH_SHORT).show();
            showLedgerAndSelfCheck(activity, theme);
        }, false).show();
    }

    private static List<String> runPipelineSelfChecks(Context context) {
        List<String> lines = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE);
        int policy = prefs.getInt("backup_prefs_storage_policy", -1);
        int accountId = PhotosBackupHelper.resolveRegisteredAccountId(context);
        lines.add((accountId >= 0 ? "[PASS] " : "[WARN] ")
                + "Backup account binding: " + (accountId >= 0 ? "Account #" + accountId : "No signed-in account yet"));

        String policyLabel = policy == 0 ? "Original Quality (0)" : (policy == 1 ? "Storage Saver (1)" : "Unset (" + policy + ")");
        boolean aligned = DeviceSpoofHelper.isOriginalDevice()
                || (DeviceSpoofHelper.isPixelXl() && policy != 1)
                || (DeviceSpoofHelper.isStorageSaver() && policy == 1);
        lines.add((aligned ? "[PASS] " : "[WARN] ") + "Storage policy alignment: " + policyLabel);

        boolean gmsPresent = isPackageInstalled(context, GmsCoreSupportPatch.getGmsCorePackageName())
                || isPackageInstalled(context, "com.google.android.gms");
        lines.add((gmsPresent ? "[PASS] " : "[FAIL] ") + "GmsCore / Play Services: " + (gmsPresent ? "Detected" : "Missing"));

        boolean bindingsReady = ToolkitBindings.getServiceLocatorClass() != null
                && !ToolkitBindings.getServiceLocatorClass().isEmpty();
        lines.add((bindingsReady ? "[PASS] " : "[WARN] ") + "Patch-time Toolkit bindings: " + (bindingsReady ? "Bound" : "Fallback mode"));

        boolean unrestricted = FullSpeedNetworkManager.isIgnoringBatteryOptimizations(context);
        lines.add((unrestricted ? "[PASS] " : "[INFO] ") + "Doze exemption: " + (unrestricted ? "Unrestricted" : "Standard Android optimization"));

        boolean allFiles = Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager();
        lines.add((allFiles ? "[PASS] " : "[INFO] ") + "Storage export access: " + (allFiles ? "Granted" : "Standard scoped storage"));

        lines.add("[INFO] Full-Speed Network: " + FullSpeedNetworkManager.getScheduleSummary(context)
                + " (↑ " + FullSpeedSchedule.formatBytes(FullSpeedNetworkManager.getSessionTxBytes())
                + " / ↓ " + FullSpeedSchedule.formatBytes(FullSpeedNetworkManager.getSessionRxBytes()) + ")");
        return lines;
    }

    private static boolean isPackageInstalled(Context context, String pkg) {
        try {
            context.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        } catch (Throwable t) {
            return false;
        }
    }
}
