package app.morphe.extension.shared.patches.backup.health;

import android.app.Activity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Read-only diagnostics console for Backup Health ({@code MORPHE_BACKUP} session log).
 */
public final class BackupHealthScreen {

    private static final int MAX_ROWS = 40;

    private BackupHealthScreen() {}

    public static void showConsole(Activity activity, Theme theme) {
        float d = activity.getResources().getDisplayMetrics().density;
        List<BackupFailureParser.Failure> failures = BackupHealth.failures();
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 12));

        StringBuilder statusLine = new StringBuilder()
                .append("Profile: ").append(BackupHealth.profileLabel())
                .append("  ·  Errors: ").append(failures.size());
        Map<String, Integer> byCat = BackupFailureParser.summarizeByCategory(failures);
        if (!byCat.isEmpty()) {
            statusLine.append('\n');
            boolean first = true;
            for (Map.Entry<String, Integer> e : byCat.entrySet()) {
                if (!first) statusLine.append("  ·  ");
                first = false;
                statusLine.append(e.getKey()).append(": ").append(e.getValue());
            }
        }
        layout.addView(MorpheUiPrimitives.tv(activity, statusLine.toString(), 13f, theme.textSecondary, false));

        TextView explain = MorpheUiPrimitives.bodyTv(activity,
                "These are the failures the backup pipeline reported for this session. "
                        + "Enable debug logging in Diagnostics to capture more detail.",
                11.5f, theme.textSecondary);
        layout.addView(explain, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 8), 0, MorpheUiPrimitives.dp(d, 10)));

        if (failures.isEmpty()) {
            layout.addView(MorpheUiPrimitives.bodyTv(activity,
                    "No backup errors logged. If uploads look stuck, open Diagnostics → Export logs and check the MORPHE_BACKUP entries.",
                    12.5f, theme.textPrimary));
        } else {
            ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, 260);
            LinearLayout rows = MorpheUiPrimitives.col(activity);
            int shown = Math.min(failures.size(), MAX_ROWS);
            for (int i = failures.size() - 1; i >= failures.size() - shown; i--) {
                BackupFailureParser.Failure f = failures.get(i);
                TextView row = MorpheUiPrimitives.pad(
                        MorpheUiPrimitives.bodyTv(activity, f.category + " — " + f.detail, 12f, theme.textPrimary),
                        0, MorpheUiPrimitives.dp(d, 8));
                rows.addView(row);
            }
            if (failures.size() > shown) {
                rows.addView(MorpheUiPrimitives.tv(activity,
                        "+ " + (failures.size() - shown) + " older entries (use Copy all)", 11.5f, theme.textSecondary, false));
            }
            scroll.addView(rows);
            layout.addView(scroll);
        }

        MorpheUiPrimitives.createM3ActionDialog(activity, "Backup errors", layout, "Copy all", () -> {
            StringBuilder sb = new StringBuilder();
            for (BackupFailureParser.Failure f : failures) {
                sb.append(f.category).append(" | ").append(f.raw).append('\n');
            }
            if (sb.length() == 0) {
                android.widget.Toast.makeText(activity, "Nothing to copy", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            MorpheUiPrimitives.copyToClipboard(activity, "Backup errors", sb.toString(),
                    "Copied " + failures.size() + " entries");
        }, false).show();
    }
}
