package app.morphe.extension.shared.patches.developer;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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
import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;

/**
 * Material 3 dialog for Developer Mode Phenotype Flag Snapshots, live Diff, and 1-Tap Rollback.
 */
public final class FlagSnapshotScreen {

    private FlagSnapshotScreen() {
    }

    public static void showSnapshotsDialog(Activity activity, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        List<FlagSnapshotManager.SavedSnapshot> snapshots = FlagSnapshotManager.listSnapshots(activity);
        final Dialog[] dialogRef = new Dialog[1];

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (360 * density)));
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (18 * density));

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (16 * density));
        scroll.addView(layout);

        TextView intro = new TextView(activity);
        intro.setText("Save your active Phenotype overrides before experimenting. Tap any snapshot to diff changes against current state or restore in one tap.");
        intro.setTextSize(12.5f);
        intro.setTextColor(theme.textSecondary);
        intro.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams introLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        introLp.setMargins(0, 0, 0, (int) (10 * density));
        intro.setLayoutParams(introLp);
        layout.addView(intro);

        LinearLayout actionRow = new LinearLayout(activity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actionRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionRowLp.setMargins(0, 0, 0, (int) (12 * density));
        actionRow.setLayoutParams(actionRowLp);

        TextView btnImport = createPillButton(activity, density, theme, "Import from Clipboard");
        btnImport.setOnClickListener(v -> {
            String raw = readClipboardText(activity);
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
            if (dialogRef[0] != null) {
                dialogRef[0].dismiss();
            }
            showSnapshotsDialog(activity, theme);
        });
        actionRow.addView(btnImport);
        layout.addView(actionRow);

        if (snapshots.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText("No snapshots saved yet. Tap \"Save Snapshot\" below to capture your current Phenotype flag state.");
            empty.setTextSize(13f);
            empty.setTextColor(theme.textPrimary);
            layout.addView(empty);
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.US);
            for (FlagSnapshotManager.SavedSnapshot saved : snapshots) {
                FlagSnapshotCodec.Diff diff = FlagSnapshotManager.diffAgainstCurrent(activity, saved.snapshot);

                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                int pad = (int) (12 * density);
                card.setPadding(pad, pad, pad, pad);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(12 * density);
                bg.setColor(theme.surfaceContainer);
                bg.setStroke((int) (1 * density), theme.isDark ? 0x22FFFFFF : 0x16000000);
                card.setBackground(bg);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.setMargins(0, 0, 0, (int) (8 * density));
                card.setLayoutParams(clp);

                TextView title = new TextView(activity);
                title.setText(saved.snapshot.label);
                title.setTextSize(14.5f);
                title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                title.setTextColor(theme.textPrimary);
                card.addView(title);

                String delta = diff.isEmpty()
                        ? "Matches current flags"
                        : "+" + diff.added.size() + " added • -" + diff.removed.size() + " removed • ~" + diff.changed.size() + " modified";
                TextView sub = new TextView(activity);
                sub.setText(sdf.format(new Date(saved.snapshot.timestampMs))
                        + " • " + saved.snapshot.flags.size() + " flags\n" + delta);
                sub.setTextSize(12f);
                sub.setTextColor(theme.textSecondary);
                sub.setLineSpacing(0, 1.15f);
                card.addView(sub);

                card.setClickable(true);
                card.setOnClickListener(v -> showDiffAndRestoreDialog(activity, theme, saved, diff));
                layout.addView(card);
            }
        }

        dialogRef[0] = PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Flag Snapshots & Diff",
                scroll,
                "Save Snapshot",
                () -> {
                    FlagSnapshotManager.SavedSnapshot created = FlagSnapshotManager.saveSnapshot(activity, null);
                    if (created != null) {
                        Toast.makeText(activity,
                                "Saved snapshot (" + created.snapshot.flags.size() + " flags)",
                                Toast.LENGTH_SHORT).show();
                        showSnapshotsDialog(activity, theme);
                    } else {
                        Toast.makeText(activity, "Failed to save flag snapshot", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        dialogRef[0].show();
    }

    private static void showDiffAndRestoreDialog(Activity activity, Theme theme,
                                                 FlagSnapshotManager.SavedSnapshot saved,
                                                 FlagSnapshotCodec.Diff diff) {
        float density = activity.getResources().getDisplayMetrics().density;
        StringBuilder sb = new StringBuilder();
        sb.append("Snapshot: ").append(saved.snapshot.label)
                .append(" (").append(saved.snapshot.flags.size()).append(" flags)\n\n");
        if (diff.isEmpty()) {
            sb.append("Current Phenotype overrides are identical to this snapshot.");
        } else {
            if (!diff.added.isEmpty()) {
                sb.append("ADDED SINCE SNAPSHOT (").append(diff.added.size()).append("):\n");
                for (Map.Entry<String, Object> e : diff.added.entrySet()) {
                    sb.append("  + ").append(e.getKey()).append(" = ").append(e.getValue())
                            .append(" [").append(FlagSnapshotCodec.getRiskLevel(e.getKey())).append("]\n");
                }
                sb.append('\n');
            }
            if (!diff.changed.isEmpty()) {
                sb.append("MODIFIED SINCE SNAPSHOT (").append(diff.changed.size()).append("):\n");
                for (Map.Entry<String, FlagSnapshotCodec.Change> e : diff.changed.entrySet()) {
                    sb.append("  ~ ").append(e.getKey()).append(": ")
                            .append(e.getValue().before).append(" → ").append(e.getValue().after)
                            .append(" [").append(FlagSnapshotCodec.getRiskLevel(e.getKey())).append("]\n");
                }
                sb.append('\n');
            }
            if (!diff.removed.isEmpty()) {
                sb.append("REMOVED SINCE SNAPSHOT (").append(diff.removed.size()).append("):\n");
                for (Map.Entry<String, Object> e : diff.removed.entrySet()) {
                    sb.append("  - ").append(e.getKey()).append(" (was ").append(e.getValue()).append(")\n");
                }
            }
        }

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        LinearLayout toolbar = new LinearLayout(activity);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        toolbar.setPadding((int) (18 * density), (int) (2 * density), (int) (18 * density), (int) (8 * density));

        TextView btnCopyJson = createPillButton(activity, density, theme, "Copy JSON");
        btnCopyJson.setOnClickListener(v -> {
            String encoded = FlagSnapshotCodec.encode(
                    saved.snapshot.label,
                    saved.snapshot.timestampMs,
                    saved.snapshot.flags
            );
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("GPhotos Flag Snapshot", encoded));
                Toast.makeText(activity,
                        "Copied snapshot JSON (" + saved.snapshot.flags.size() + " flags)",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(activity, "Clipboard unavailable", Toast.LENGTH_SHORT).show();
            }
        });
        toolbar.addView(btnCopyJson);
        container.addView(toolbar);

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (280 * density)));
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (18 * density));
        TextView tv = new TextView(activity);
        tv.setText(sb.toString());
        tv.setTextSize(12f);
        tv.setTextColor(theme.textPrimary);
        tv.setPadding((int) (18 * density), (int) (4 * density), (int) (18 * density), (int) (18 * density));
        tv.setTextIsSelectable(true);
        scroll.addView(tv);
        container.addView(scroll);

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Snapshot Diff",
                container,
                "Restore & Restart",
                () -> {
                    int count = FlagSnapshotManager.restoreSnapshot(activity, saved.snapshot);
                    Toast.makeText(activity, "Restored " + count + " flags! Restarting Photos...", Toast.LENGTH_SHORT).show();
                    DeviceSpoofHelper.restartApp(activity);
                }
        ).show();
    }

    private static TextView createPillButton(Activity activity, float density, Theme theme, String label) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(12.5f);
        btn.setGravity(Gravity.CENTER);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setTextColor(theme.primary);
        int padH = (int) (14 * density);
        int padV = (int) (8 * density);
        btn.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(18 * density);
        bg.setColor(theme.surfaceContainer);
        bg.setStroke((int) (1 * density), theme.primary);
        btn.setBackground(bg);
        btn.setClickable(true);
        btn.setFocusable(true);
        return btn;
    }

    private static String readClipboardText(Activity activity) {
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return null;
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return null;
            ClipData.Item item = clip.getItemAt(0);
            if (item == null) return null;
            CharSequence text = item.getText();
            return text != null ? text.toString() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
