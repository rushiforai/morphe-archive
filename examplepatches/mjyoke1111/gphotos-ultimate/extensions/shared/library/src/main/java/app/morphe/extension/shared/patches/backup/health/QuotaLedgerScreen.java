package app.morphe.extension.shared.patches.backup.health;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Environment;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;
import app.morphe.extension.shared.patches.backup.PhotosBackupHelper;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkManager;
import app.morphe.extension.shared.patches.network.FullSpeedSchedule;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;

/**
 * On-device Quota & Pipeline Verification Ledger for Backup Health.
 *
 * <p>Reads only real local state (Google Photos SQLite {@code gphotos*.db} read-only tables,
 * {@code photos.backup.backup_prefs}, {@link DeviceSpoofHelper}, {@link ToolkitBindings},
 * GmsCore package status, and battery optimization state). Zero fabricated metrics.
 */
public final class QuotaLedgerScreen {

    private QuotaLedgerScreen() {
    }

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
                if (dbName == null || !dbName.startsWith("gphotos") || !dbName.endsWith(".db")) {
                    continue;
                }
                File dbFile = context.getDatabasePath(dbName);
                if (dbFile == null || !dbFile.exists()) continue;
                SQLiteDatabase db = null;
                try {
                    db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY);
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
                } catch (Throwable ignored) {
                } finally {
                    if (db != null) {
                        try { db.close(); } catch (Throwable ignored) {}
                    }
                }
            }
        } catch (Throwable ignored) {}
        return summary;
    }

    private static int queryCount(SQLiteDatabase db, String sql) {
        try (Cursor c = db.rawQuery(sql, null)) {
            if (c != null && c.moveToFirst()) {
                return c.getInt(0);
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    public static void showLedgerAndSelfCheck(Activity activity, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        DbSummary db = inspectLocalPhotosDb(activity);

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (400 * density)));
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (20 * density));

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (20 * density));
        scroll.addView(layout);

        // 1. Spoof & Quota Pipeline Status Card
        boolean original = DeviceSpoofHelper.isOriginalDevice();
        String profileDesc = DeviceSpoofHelper.getProfileDisplayName();
        String quotaExpectation = original
                ? "Metered by profile choice (Original Device selected)"
                : (DeviceSpoofHelper.isStorageSaver()
                        ? "0 B unmetered target (Pixel 5 Storage Saver pipeline)"
                        : "0 B unmetered target (Pixel XL Original Quality pipeline)");

        addInfoCard(activity, layout, density, theme,
                "Backup Identity & Quota Policy",
                "Active Profile: " + profileDesc + "\n"
                        + "Effective Spoof: " + DeviceSpoofHelper.getModel() + " (" + DeviceSpoofHelper.getDevice() + ")\n"
                        + "Quota Pipeline: " + quotaExpectation);

        // 2. Local Library Accounting Card (real read-only SQLite)
        addInfoCard(activity, layout, density, theme,
                "On-Device Library Ledger (" + db.sourceDb + ")",
                "Cloud-indexed items: " + db.cloudItems + "\n"
                        + "Local media items: " + db.localItems + "\n"
                        + "Matched as backed up: " + db.backedUpLocalItems + "\n"
                        + "Local-only / pending: " + db.pendingLocalItems);

        // 3. Pipeline Self-Check List
        List<String> checks = runPipelineSelfChecks(activity);
        StringBuilder checkText = new StringBuilder();
        for (int i = 0; i < checks.size(); i++) {
            if (i > 0) checkText.append('\n');
            checkText.append(checks.get(i));
        }
        addInfoCard(activity, layout, density, theme,
                "Pipeline & Environment Self-Check",
                checkText.toString());

        TextView provenance = new TextView(activity);
        provenance.setText("Provenance: Computed locally from read-only Photos SQLite, SharedPreferences, DeviceSpoofHelper, and Android PowerManager. Server-side quota truth is managed by Google.");
        provenance.setTextSize(11f);
        provenance.setTextColor(theme.textSecondary);
        provenance.setLineSpacing(0, 1.2f);
        layout.addView(provenance);

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Backup Pipeline Ledger",
                scroll,
                "Refresh",
                () -> {
                    Toast.makeText(activity, "Pipeline ledger refreshed", Toast.LENGTH_SHORT).show();
                    showLedgerAndSelfCheck(activity, theme);
                }
        ).show();
    }

    private static List<String> runPipelineSelfChecks(Context context) {
        List<String> lines = new ArrayList<>();

        // Check 1: Backup profile vs storage policy alignment
        SharedPreferences backupPrefs = context.getSharedPreferences("photos.backup.backup_prefs", Context.MODE_PRIVATE);
        int policy = backupPrefs.getInt("backup_prefs_storage_policy", -1);
        int accountId = PhotosBackupHelper.resolveRegisteredAccountId(context);
        lines.add((accountId >= 0 ? "[PASS] " : "[WARN] ")
                + "Backup account binding: " + (accountId >= 0 ? "Account #" + accountId : "No signed-in account yet"));

        String policyLabel = policy == 0 ? "Original Quality (0)" : (policy == 1 ? "Storage Saver (1)" : "Unset (" + policy + ")");
        boolean aligned = DeviceSpoofHelper.isOriginalDevice()
                || (DeviceSpoofHelper.isPixelXl() && policy != 1)
                || (DeviceSpoofHelper.isStorageSaver() && policy == 1);
        lines.add((aligned ? "[PASS] " : "[WARN] ")
                + "Storage policy alignment: " + policyLabel);

        // Check 2: GmsCore presence
        boolean gmsPresent = isPackageInstalled(context, "app.revanced.android.gms")
                || isPackageInstalled(context, "com.google.android.gms");
        lines.add((gmsPresent ? "[PASS] " : "[FAIL] ")
                + "GmsCore / Play Services: " + (gmsPresent ? "Detected" : "Missing"));

        // Check 3: ToolkitBindings resolution
        boolean bindingsReady = ToolkitBindings.getServiceLocatorClass() != null
                && !ToolkitBindings.getServiceLocatorClass().isEmpty();
        lines.add((bindingsReady ? "[PASS] " : "[WARN] ")
                + "Patch-time Toolkit bindings: " + (bindingsReady ? "Bound" : "Fallback mode"));

        // Check 4: Battery optimization & Full-Speed engine
        boolean unrestricted = FullSpeedNetworkManager.isIgnoringBatteryOptimizations(context);
        lines.add((unrestricted ? "[PASS] " : "[INFO] ")
                + "Doze exemption: " + (unrestricted ? "Unrestricted" : "Standard Android optimization"));

        // Check 5: All files permission (optional, for exports)
        boolean allFiles = Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager();
        lines.add((allFiles ? "[PASS] " : "[INFO] ")
                + "Storage export access: " + (allFiles ? "Granted" : "Standard scoped storage"));

        // Check 6: Live network transfer session totals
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

    private static void addInfoCard(Activity activity, LinearLayout parent, float density, Theme theme,
                                    String title, String body) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (13 * density);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(12 * density);
        bg.setColor(theme.surfaceContainer);
        bg.setStroke((int) (1 * density), theme.isDark ? 0x22FFFFFF : 0x14000000);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (10 * density));
        card.setLayoutParams(lp);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(14f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.primary);
        card.addView(tvTitle);

        TextView tvBody = new TextView(activity);
        tvBody.setText(body);
        tvBody.setTextSize(12.2f);
        tvBody.setTextColor(theme.textPrimary);
        tvBody.setLineSpacing(0, 1.25f);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.setMargins(0, (int) (4 * density), 0, 0);
        tvBody.setLayoutParams(bLp);
        card.addView(tvBody);

        parent.addView(card);
    }
}
