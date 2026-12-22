/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** The redditpatch crash and exception logs as a dialog, styled like the other settings dialogs. */
final class CrashLogDialog {
    private static final String EMPTY = "No crashes or exceptions recorded.";

    private CrashLogDialog() {}

    static void show(Context ctx) {
        String logs = CrashLogHelper.readLogs(ctx);
        TextView text = new TextView(ctx);
        text.setTypeface(Typeface.MONOSPACE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        text.setTextIsSelectable(true);
        text.setText(logs.isEmpty() ? EMPTY : logs);
        // 24dp matches the dialog title's inset, so the log text lines up under it.
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, ctx.getResources().getDisplayMetrics());
        text.setPadding(pad, pad / 2, pad, pad / 2);
        ScrollView scroll = new ScrollView(ctx);
        scroll.addView(text);

        AlertDialog.Builder b = new AlertDialog.Builder(ctx)
            .setTitle("Crash & exception logs")
            .setView(scroll)
            .setPositiveButton("Close", null);
        if (!logs.isEmpty()) {
            b.setNeutralButton("Copy", (d, w) -> {
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("redditpatch logs", CrashLogHelper.readLogs(ctx)));
                    Toast.makeText(ctx, "Copied logs to clipboard", Toast.LENGTH_SHORT).show();
                }
            });
            b.setNegativeButton("Clear", (d, w) -> {
                CrashLogHelper.clearLogs(ctx);
                Toast.makeText(ctx, "Cleared logs", Toast.LENGTH_SHORT).show();
            });
        }
        b.show();
    }
}
