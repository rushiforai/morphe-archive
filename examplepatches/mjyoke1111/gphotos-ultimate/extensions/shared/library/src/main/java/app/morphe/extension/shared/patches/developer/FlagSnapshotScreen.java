package app.morphe.extension.shared.patches.developer;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.patches.DeviceSpoofHelper;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Material 3 dialog for Developer Mode Phenotype Flag Snapshots, live Diff, and 1-Tap Rollback.
 */
public final class FlagSnapshotScreen {

    private FlagSnapshotScreen() {}

    public static void showSnapshotsDialog(Activity activity, Theme theme) {
        float d = activity.getResources().getDisplayMetrics().density;
        List<FlagSnapshotManager.SavedSnapshot> snapshots = FlagSnapshotManager.listSnapshots(activity);
        final Dialog[] dialogRef = new Dialog[1];

        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, 360);
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 16));
        scroll.addView(layout);

        layout.addView(MorpheUiPrimitives.bodyTv(activity,
                "Save your active Phenotype overrides before experimenting. Tap any snapshot to diff changes against current state or restore in one tap.",
                12.5f, theme.textSecondary),
                MorpheUiPrimitives.margins(
                        MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                        0, 0, 0, MorpheUiPrimitives.dp(d, 10)));

        LinearLayout actionRow = MorpheUiPrimitives.row(activity, Gravity.START | Gravity.CENTER_VERTICAL);
        TextView btnImport = MorpheUiPrimitives.pillButton(activity, d, theme, "Import from Clipboard",
                theme.surfaceContainer, theme.primary, theme.primary, 18f, () -> {
                    String raw = MorpheUiPrimitives.readClipboardText(activity);
                    if (raw == null || raw.trim().isEmpty()) {
                        Toast.makeText(activity, "Clipboard is empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    FlagSnapshotManager.SavedSnapshot imported = FlagSnapshotManager.importSnapshotJson(activity, raw);
                    if (imported == null) {
                        Toast.makeText(activity, "Invalid snapshot JSON in clipboard", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Toast.makeText(activity,
                            "Imported \"" + imported.snapshot.label + "\" (" + imported.snapshot.flags.size() + " flags)",
                            Toast.LENGTH_SHORT).show();
                    if (dialogRef[0] != null) dialogRef[0].dismiss();
                    showSnapshotsDialog(activity, theme);
                });
        MorpheUiPrimitives.pad(btnImport, MorpheUiPrimitives.dp(d, 14), MorpheUiPrimitives.dp(d, 8));
        actionRow.addView(btnImport);
        layout.addView(actionRow, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 12)));

        if (snapshots.isEmpty()) {
            layout.addView(MorpheUiPrimitives.tv(activity,
                    "No snapshots saved yet. Tap \"Save Snapshot\" below to capture your current Phenotype flag state.",
                    13f, theme.textPrimary, false));
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.US);
            for (FlagSnapshotManager.SavedSnapshot saved : snapshots) {
                FlagSnapshotCodec.Diff diff = FlagSnapshotManager.diffAgainstCurrent(activity, saved.snapshot);
                String delta = diff.isEmpty() ? "Matches current flags"
                        : "+" + diff.added.size() + " added • -" + diff.removed.size() + " removed • ~" + diff.changed.size() + " modified";
                LinearLayout card = MorpheUiPrimitives.addSurfaceCard(activity, layout, d, theme, 12f, 12, 8);
                card.addView(MorpheUiPrimitives.mediumTv(activity, saved.snapshot.label, 14.5f, theme.textPrimary));
                TextView sub = MorpheUiPrimitives.bodyTv(activity,
                        sdf.format(new Date(saved.snapshot.timestampMs)) + " • " + saved.snapshot.flags.size() + " flags\n" + delta,
                        12f, theme.textSecondary);
                sub.setLineSpacing(0f, 1.15f);
                card.addView(sub);
                card.setClickable(true);
                card.setOnClickListener(v -> showDiffAndRestoreDialog(activity, theme, saved, diff));
            }
        }

        dialogRef[0] = MorpheUiPrimitives.createM3ActionDialog(activity, "Flag Snapshots & Diff", scroll, "Save Snapshot", () -> {
            FlagSnapshotManager.SavedSnapshot created = FlagSnapshotManager.saveSnapshot(activity, null);
            if (created != null) {
                Toast.makeText(activity, "Saved snapshot (" + created.snapshot.flags.size() + " flags)", Toast.LENGTH_SHORT).show();
                showSnapshotsDialog(activity, theme);
            } else {
                Toast.makeText(activity, "Failed to save flag snapshot", Toast.LENGTH_SHORT).show();
            }
        }, false);
        dialogRef[0].show();
    }

    private static void showDiffAndRestoreDialog(Activity activity, Theme theme,
                                                 FlagSnapshotManager.SavedSnapshot saved,
                                                 FlagSnapshotCodec.Diff diff) {
        float d = activity.getResources().getDisplayMetrics().density;
        StringBuilder sb = new StringBuilder()
                .append("Snapshot: ").append(saved.snapshot.label)
                .append(" (").append(saved.snapshot.flags.size()).append(" flags)\n\n");
        if (diff.isEmpty()) {
            sb.append("Current Phenotype overrides are identical to this snapshot.");
        } else {
            appendEntries(sb, "ADDED SINCE SNAPSHOT", "+ ", diff.added, true);
            if (!diff.changed.isEmpty()) {
                sb.append("MODIFIED SINCE SNAPSHOT (").append(diff.changed.size()).append("):\n");
                for (Map.Entry<String, FlagSnapshotCodec.Change> e : diff.changed.entrySet()) {
                    sb.append("  ~ ").append(e.getKey()).append(": ")
                            .append(e.getValue().before).append(" → ").append(e.getValue().after)
                            .append(" [").append(FlagSnapshotCodec.getRiskLevel(e.getKey())).append("]\n");
                }
                sb.append('\n');
            }
            appendEntries(sb, "REMOVED SINCE SNAPSHOT", "- ", diff.removed, false);
        }

        LinearLayout container = MorpheUiPrimitives.col(activity);
        LinearLayout toolbar = MorpheUiPrimitives.pad(
                MorpheUiPrimitives.row(activity, Gravity.START | Gravity.CENTER_VERTICAL),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 2),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 8));
        TextView btnCopy = MorpheUiPrimitives.pillButton(activity, d, theme, "Copy JSON",
                theme.surfaceContainer, theme.primary, theme.primary, 18f, () -> {
                    String encoded = FlagSnapshotCodec.encode(
                            saved.snapshot.label, saved.snapshot.timestampMs, saved.snapshot.flags);
                    MorpheUiPrimitives.copyToClipboard(activity, "GPhotos Flag Snapshot", encoded,
                            "Copied snapshot JSON (" + saved.snapshot.flags.size() + " flags)");
                });
        MorpheUiPrimitives.pad(btnCopy, MorpheUiPrimitives.dp(d, 14), MorpheUiPrimitives.dp(d, 8));
        toolbar.addView(btnCopy);
        container.addView(toolbar);

        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, 280);
        TextView tv = MorpheUiPrimitives.pad(
                MorpheUiPrimitives.tv(activity, sb.toString(), 12f, theme.textPrimary, false),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 18));
        tv.setTextIsSelectable(true);
        scroll.addView(tv);
        container.addView(scroll);

        MorpheUiPrimitives.createM3ActionDialog(activity, "Snapshot Diff", container, "Restore & Restart", () -> {
            int count = FlagSnapshotManager.restoreSnapshot(activity, saved.snapshot);
            Toast.makeText(activity, "Restored " + count + " flags! Restarting Photos...", Toast.LENGTH_SHORT).show();
            DeviceSpoofHelper.restartApp(activity);
        }, false).show();
    }

    private static void appendEntries(StringBuilder sb, String header, String prefix, Map<String, Object> entries, boolean showRisk) {
        if (entries.isEmpty()) return;
        sb.append(header).append(" (").append(entries.size()).append("):\n");
        for (Map.Entry<String, Object> e : entries.entrySet()) {
            sb.append("  ").append(prefix).append(e.getKey())
                    .append(showRisk ? " = " : " (was ").append(e.getValue())
                    .append(showRisk ? " [" + FlagSnapshotCodec.getRiskLevel(e.getKey()) + "]\n" : ")\n");
        }
        if (showRisk) sb.append('\n');
    }
}
