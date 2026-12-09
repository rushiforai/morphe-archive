package app.morphe.extension.shared.patches.backup.health;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;

/**
 * Read-only diagnostics console for Backup Health.
 *
 * <p>Deliberately read-only: it renders what the backup pipeline already logged under the
 * {@code MORPHE_BACKUP} tag. Item-level retry is a later milestone and must not be faked here.
 */
public final class BackupHealthScreen {

    private static final int MAX_ROWS = 40;

    private BackupHealthScreen() {
    }

    public static void showConsole(Activity activity, Theme theme) {
        float density = activity.getResources().getDisplayMetrics().density;
        List<BackupFailureParser.Failure> failures = BackupHealth.failures();

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (20 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (12 * density));

        TextView status = new TextView(activity);
        Map<String, Integer> byCat = BackupFailureParser.summarizeByCategory(failures);
        StringBuilder statusLine = new StringBuilder();
        statusLine.append("Profile: ").append(BackupHealth.profileLabel())
                .append("  ·  Errors: ").append(failures.size());
        if (!byCat.isEmpty()) {
            statusLine.append('\n');
            boolean first = true;
            for (Map.Entry<String, Integer> e : byCat.entrySet()) {
                if (!first) statusLine.append("  ·  ");
                first = false;
                statusLine.append(e.getKey()).append(": ").append(e.getValue());
            }
        }
        status.setText(statusLine.toString());
        status.setTextSize(13f);
        status.setTextColor(theme.textSecondary);
        layout.addView(status);

        TextView explain = new TextView(activity);
        explain.setText("These are the failures the backup pipeline reported for this session. "
                + "Enable debug logging in Diagnostics to capture more detail.");
        explain.setTextSize(11.5f);
        explain.setTextColor(theme.textSecondary);
        explain.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams explainLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        explainLp.setMargins(0, (int) (8 * density), 0, (int) (10 * density));
        explain.setLayoutParams(explainLp);
        layout.addView(explain);

        if (failures.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText("No backup errors logged. If uploads look stuck, open Diagnostics → "
                    + "Export logs and check the MORPHE_BACKUP entries.");
            empty.setTextSize(12.5f);
            empty.setTextColor(theme.textPrimary);
            empty.setLineSpacing(0, 1.25f);
            layout.addView(empty);
        } else {
            ScrollView scroll = new ScrollView(activity);
            LinearLayout rows = new LinearLayout(activity);
            rows.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(rows);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, (int) (260 * density));
            scroll.setLayoutParams(scrollLp);

            int shown = Math.min(failures.size(), MAX_ROWS);
            // Newest first.
            for (int i = failures.size() - 1; i >= failures.size() - shown; i--) {
                BackupFailureParser.Failure f = failures.get(i);
                TextView row = new TextView(activity);
                row.setText(f.category + " — " + f.detail);
                row.setTextSize(12f);
                row.setTextColor(theme.textPrimary);
                row.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                row.setLineSpacing(0, 1.2f);
                int padV = (int) (8 * density);
                row.setPadding(0, padV, 0, padV);
                rows.addView(row);
            }
            if (failures.size() > shown) {
                TextView more = new TextView(activity);
                more.setText("+ " + (failures.size() - shown) + " older entries (use Copy all)");
                more.setTextSize(11.5f);
                more.setTextColor(theme.textSecondary);
                rows.addView(more);
            }
            layout.addView(scroll);
        }

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Backup errors",
                layout,
                "Copy all",
                () -> {
                    StringBuilder sb = new StringBuilder();
                    for (BackupFailureParser.Failure f : failures) {
                        sb.append(f.category).append(" | ").append(f.raw).append('\n');
                    }
                    if (sb.length() == 0) {
                        Toast.makeText(activity, "Nothing to copy", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ClipboardManager cm =
                            (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Backup errors", sb.toString()));
                        Toast.makeText(activity, "Copied " + failures.size() + " entries",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        ).show();
    }
}
