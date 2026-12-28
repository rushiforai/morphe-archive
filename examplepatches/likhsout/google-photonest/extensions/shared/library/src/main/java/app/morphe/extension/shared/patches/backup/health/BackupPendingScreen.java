package app.morphe.extension.shared.patches.backup.health;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.PhotosOnlyBackupFilter;
import app.morphe.extension.shared.patches.backup.hold.BackupHold;
import app.morphe.extension.shared.patches.toolkit.ManualBackupScheduler;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Backup Health "Not backed up" list: which local items have no cloud copy, the likely reason,
 * and a retry that hands them to Photos' own "Back up now" scheduler.
 */
public final class BackupPendingScreen {

    private static final int MAX_ROWS = 80;
    /** Result line of the last retry, shown once at the top of the reopened list. */
    private static volatile String pendingNotice;

    private BackupPendingScreen() {}

    public static void show(Activity activity, Theme theme) {
        if (!BackupHealth.isEnabled(activity)) {
            Toast.makeText(activity, "Turn on Backup Health first", Toast.LENGTH_SHORT).show();
            return;
        }
        float d = activity.getResources().getDisplayMetrics().density;
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 12));
        TextView status = MorpheUiPrimitives.bodyTv(activity, "Reading the Photos library (read-only)…", 13f, theme.textPrimary);
        layout.addView(status);
        LinearLayout body = MorpheUiPrimitives.col(activity);
        layout.addView(body);

        final BackupPendingScanner.Result[] latest = new BackupPendingScanner.Result[1];
        final boolean[] copying = {false};
        final Context app = activity.getApplicationContext();
        // One scroll area for summary, retry button and rows, capped so the dialog's own buttons always fit on screen.
        android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        ScrollView outer = MorpheUiPrimitives.fadedScroll(activity, d, Math.max(220, (int) (dm.heightPixels / d * 0.55f)));
        outer.addView(layout);
        Dialog dialog = MorpheUiPrimitives.createM3ActionDialog(activity, "Not backed up", outer, "Copy report", () -> {
            BackupPendingScanner.Result r = latest[0];
            if (r == null || r.items.isEmpty()) {
                Toast.makeText(activity, "Nothing to copy", Toast.LENGTH_SHORT).show();
                return;
            }
            if (copying[0]) return;
            copying[0] = true;
            boolean photosOnly = photosOnly();
            Toast.makeText(app, "Preparing report…", Toast.LENGTH_SHORT).show();
            // The cross-table detail and the file write both stay off the UI thread; only the
            // clipboard and the toast come back to it.
            Utils.runOnBackgroundThread(() -> {
                String text;
                boolean wrote = false;
                try {
                    text = BackupPendingPlanner.formatReport(BackupPendingScanner.withProbe(app, r.items), r.totalNotBackedUp, photosOnly);
                } catch (Throwable t) {
                    text = BackupPendingPlanner.formatReport(r.items, r.totalNotBackedUp, photosOnly);
                }
                // Also kept as a file in the app's own external folder (no permission needed), so a
                // long report can be read without the clipboard. Overwritten each time.
                try {
                    java.io.File dir = app.getExternalFilesDir(null);
                    if (dir != null) {
                        try (java.io.FileOutputStream out = new java.io.FileOutputStream(new java.io.File(dir, "not_backed_up_report.txt"))) {
                            out.write(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                            wrote = true;
                        }
                    }
                } catch (Throwable ignored) {}
                final String report = text;
                final boolean saved = wrote;
                Utils.runOnMainThread(() -> {
                    copying[0] = false;
                    MorpheUiPrimitives.copyToClipboard(app, "Not backed up", report,
                            saved ? "Report copied and saved to this app's files folder" : "Report copied");
                });
            });
        }, false);
        dialog.show();

        Utils.runOnBackgroundThread(() -> {
            BackupPendingScanner.Result r = BackupPendingScanner.scan(app);
            // Before rendering, so saved attempt counts decide what "needs manual review".
            BackupHistoryStore.onScan(app, r);
            Utils.runOnMainThread(() -> {
                if (!dialog.isShowing() || activity.isFinishing()) return;
                latest[0] = r;
                render(activity, theme, d, status, body, r, dialog);
            });
        });
    }

    private static boolean photosOnly() {
        try { return PhotosOnlyBackupFilter.isPatchIncluded() && PhotosOnlyBackupFilter.isEnabled(); } catch (Throwable t) { return false; }
    }

    private static void render(Activity activity, Theme theme, float d, TextView status, LinearLayout body,
                               BackupPendingScanner.Result r, Dialog dialog) {
        body.removeAllViews();
        if (!r.error.isEmpty()) { status.setText(r.error); return; }
        if (r.items.isEmpty()) { status.setText("Every local item in the Photos library has a cloud copy."); return; }

        boolean photosOnly = photosOnly();
        StringBuilder sb = new StringBuilder();
        String notice = pendingNotice;
        pendingNotice = null;
        if (notice != null) sb.append(notice).append("\n\n");
        // Items held on purpose would otherwise look like a backup problem.
        if (BackupHold.isActive(activity)) sb.append("Backup delay & guards is on (").append(BackupHold.summary(activity))
                .append("), so some items below may simply be waiting.\n\n");
        sb.append(r.totalNotBackedUp).append(" local items have no cloud copy");
        if (r.totalNotBackedUp > r.items.size()) sb.append(" (newest ").append(r.items.size()).append(" listed)");
        for (Map.Entry<String, Integer> e : BackupPendingPlanner.summarize(r.items, photosOnly).entrySet()) {
            sb.append("\n• ").append(e.getKey()).append(": ").append(e.getValue());
        }
        Map<String, Integer> session = BackupFailureParser.summarizeByCategory(BackupHealth.failures());
        if (!session.isEmpty()) {
            sb.append("\nErrors logged this session:");
            for (Map.Entry<String, Integer> e : session.entrySet()) sb.append(' ').append(e.getKey()).append(' ').append(e.getValue()).append(';');
        }
        if (!r.dcimFolderCheck.isEmpty()) sb.append("\nDCIM subfolders (camera flag in the Photos database):\n").append(r.dcimFolderCheck);
        status.setText(sb);

        body.addView(MorpheUiPrimitives.bodyTv(activity,
                "Reasons come from the Photos database on this device, not from a server error. Tap an item to back up just that one, or Open to view it in Google Photos.",
                11.5f, theme.textSecondary), MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 8), 0, MorpheUiPrimitives.dp(d, 8)));

        List<String> bulk = BackupPendingPlanner.selectRetryKeys(r.items, photosOnly, BackupPendingPlanner.RETRY_BATCH_CAP);
        boolean canRetry = ManualBackupScheduler.isAvailable() && r.accountId >= 0;
        String label = !canRetry ? "Retry unavailable on this build"
                : bulk.isEmpty() ? "Nothing to retry in bulk" : "Retry backup (" + bulk.size() + ")";
        TextView retry = MorpheUiPrimitives.pillButton(activity, d, theme, label, canRetry && !bulk.isEmpty(), null);
        retry.setPadding(MorpheUiPrimitives.dp(d, 16), MorpheUiPrimitives.dp(d, 10), MorpheUiPrimitives.dp(d, 16), MorpheUiPrimitives.dp(d, 10));
        if (canRetry && !bulk.isEmpty()) {
            retry.setOnClickListener(v -> MorpheUiPrimitives.createM3MessageDialog(activity, "Retry backup?",
                    "Ask Google Photos to back up " + bulk.size() + " items now, using its own \"Back up now\" scheduler.\n\n"
                            + "Only camera items and items already in the Photos queue are included. Device folders you have not turned on for backup"
                            + (photosOnly ? ", and videos while Upload photos only is ON," : "") + " are left alone.",
                    "Retry", () -> { dialog.dismiss(); submit(activity, theme, r.accountId, bulk); }, false).show());
        } else {
            retry.setAlpha(0.55f);
        }
        body.addView(retry, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 10)));

        LinearLayout rows = MorpheUiPrimitives.col(activity);
        int shown = Math.min(r.items.size(), MAX_ROWS);
        for (int i = 0; i < shown; i++) {
            BackupPendingPlanner.Item item = r.items.get(i);
            String reason = BackupPendingPlanner.classify(item, photosOnly);
            String text = item.filename + "\n" + BackupPendingPlanner.formatSize(item.sizeBytes)
                    + (item.folder.isEmpty() ? "" : " · " + item.folder) + " · " + reason;
            TextView row = MorpheUiPrimitives.pad(MorpheUiPrimitives.bodyTv(activity, text, 12f, theme.textPrimary),
                    0, MorpheUiPrimitives.dp(d, 8));
            if (canRetry && BackupPendingPlanner.isManuallyRetryable(item)) {
                row.setOnClickListener(v -> MorpheUiPrimitives.createM3MessageDialog(activity, "Back up this item?",
                        item.filename + "\n\n" + reason + "\n\nGoogle Photos will be asked to back up this one item now, even if its folder is not turned on for backup.",
                        "Back up", () -> { dialog.dismiss(); submit(activity, theme, r.accountId, Collections.singletonList(item.dedupKey)); }, false).show());
            }
            if (!BackupPendingPlanner.canOpen(item)) { rows.addView(row); continue; }
            // Name and reason keep the tap-to-back-up behaviour; Open is a separate target beside them.
            LinearLayout line = MorpheUiPrimitives.row(activity);
            line.addView(row, MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView open = MorpheUiPrimitives.pillButton(activity, d, theme, "Open", false, () -> openInPhotos(activity, item));
            open.setTextSize(12f);
            open.setPadding(MorpheUiPrimitives.dp(d, 12), MorpheUiPrimitives.dp(d, 6), MorpheUiPrimitives.dp(d, 12), MorpheUiPrimitives.dp(d, 6));
            open.setContentDescription("Open " + item.filename + " in Google Photos");
            line.addView(open, MorpheUiPrimitives.margins(
                    MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                    MorpheUiPrimitives.dp(d, 10), 0, 0, 0));
            rows.addView(line);
        }
        if (r.items.size() > shown) {
            rows.addView(MorpheUiPrimitives.tv(activity, "+ " + (r.items.size() - shown) + " more in Copy report", 11.5f, theme.textSecondary, false));
        }
        body.addView(rows);
    }

    /**
     * Shows one listed item in Google Photos' own viewer. Looks the file up in the device media
     * library (read-only) off the UI thread, then starts a view intent limited to this app. Changes
     * nothing: no backup is requested and no file is touched.
     */
    private static void openInPhotos(Activity activity, BackupPendingPlanner.Item item) {
        Context app = activity.getApplicationContext();
        Utils.runOnBackgroundThread(() -> {
            Uri found = null;
            try { found = resolveMediaUri(app, item); } catch (Throwable ignored) {}
            final Uri uri = found;
            Utils.runOnMainThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (uri == null) {
                    Toast.makeText(app, "This item is not in the device media library, so Photos cannot open it", Toast.LENGTH_LONG).show();
                    return;
                }
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW)
                            .setDataAndType(uri, BackupPendingPlanner.viewMimeType(item))
                            .setPackage(activity.getPackageName())
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                } catch (Throwable t) {
                    Toast.makeText(app, "Google Photos could not open this item", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private static Uri resolveMediaUri(Context app, BackupPendingPlanner.Item item) {
        if (BackupPendingPlanner.isMediaStoreUri(item.contentUri)) return Uri.parse(item.contentUri);
        if (!item.localPath.startsWith("/")) return null;
        Uri files = MediaStore.Files.getContentUri("external");
        try (Cursor c = app.getContentResolver().query(files,
                new String[]{MediaStore.Files.FileColumns._ID, MediaStore.Files.FileColumns.MEDIA_TYPE},
                MediaStore.Files.FileColumns.DATA + " = ?", new String[]{item.localPath}, null)) {
            if (c == null || !c.moveToFirst()) return null;
            long id = c.getLong(0);
            int type = c.getInt(1);
            Uri base = type == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : type == MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE ? MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    : files;
            return ContentUris.withAppendedId(base, id);
        }
    }

    private static void submit(Activity activity, Theme theme, int accountId, List<String> keys) {
        Context app = activity.getApplicationContext();
        Toast.makeText(app, "Asking Photos to back up " + keys.size() + (keys.size() == 1 ? " item…" : " items…"), Toast.LENGTH_SHORT).show();
        Utils.runOnBackgroundThread(() -> {
            boolean ok = BackupHealth.isEnabled(app) && ManualBackupScheduler.start(app, accountId, keys);
            if (ok) BackupPendingPlanner.recordAttempts(keys);
            BackupHistoryStore.onRetry(app, keys, ok);
            Utils.runOnMainThread(() -> {
                pendingNotice = ok
                        ? "Photos accepted " + keys.size() + (keys.size() == 1 ? " item" : " items")
                        + " for backup. Uploading happens in the background; reopen this list in a few minutes to see what is left."
                        : "Photos did not accept the retry request.";
                if (activity.isFinishing() || activity.isDestroyed()) {
                    Toast.makeText(app, pendingNotice, Toast.LENGTH_LONG).show();
                    pendingNotice = null;
                } else {
                    show(activity, theme);
                }
            });
        });
    }
}
