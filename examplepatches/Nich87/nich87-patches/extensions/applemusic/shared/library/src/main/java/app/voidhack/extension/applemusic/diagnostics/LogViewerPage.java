package app.voidhack.extension.applemusic.diagnostics;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.PersistableBundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import app.voidhack.extension.applemusic.appearance.SettingsPage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import static app.voidhack.extension.applemusic.diagnostics.DiagnosticsPage.runIfShowing;
import static app.voidhack.extension.applemusic.settings.PatchSettings.backLabel;
import static app.voidhack.extension.applemusic.settings.PatchSettings.label;

class LogViewerPage extends SettingsPage {
    LogViewerPage(Activity activity, String key, Callable<String> load) {
        super(activity, label(activity, key), backLabel(activity));
        TextView status = text(label(activity, "loading_logs"), 15, false, secondary);
        status.setPadding(dp(20), dp(20), dp(20), dp(20));
        root.addView(status);
        new Thread(() -> {
            try {
                String content = LogSanitizer.sanitizeText(load.call());
                runIfShowing(this, () -> {
                    if (content.isEmpty()) status.setText(label(activity, "empty_logs"));
                    else {
                        root.removeView(status);
                        display(content);
                    }
                });
            } catch (Exception error) {
                runIfShowing(this, () -> status.setText(label(activity, "diagnostic_error")));
            }
        }, "Nich87 viewer").start();
    }

    private void display(String content) {
        LinearLayout actions = new LinearLayout(activity);
        action(actions, "copy_logs", () -> copy(content));
        action(actions, "export_logs", () -> DiagnosticsExportFragment.save(activity, content));
        root.addView(actions);
        List<String> blocks = new ArrayList<>();
        for (int start = 0; start < content.length();) {
            int end = Math.min(start + 2048, content.length());
            if (end < content.length()) {
                int newline = content.lastIndexOf('\n', end - 1);
                if (newline > start) end = newline + 1;
                else if (Character.isHighSurrogate(content.charAt(end - 1))) end--;
            }
            blocks.add(content.substring(start, content.charAt(end - 1) == '\n' ? end - 1 : end));
            start = end;
        }
        ListView list = new ListView(activity);
        list.setDivider(null);
        list.setPadding(dp(20), dp(12), dp(20), dp(24));
        list.setClipToPadding(false);
        list.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return blocks.size(); }
            @Override public String getItem(int position) { return blocks.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public boolean areAllItemsEnabled() { return false; }
            @Override public boolean isEnabled(int position) { return false; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                TextView row = (TextView) recycled;
                if (row == null) {
                    row = text("", 14, false, primary);
                    row.setTypeface(Typeface.MONOSPACE);
                    row.setTextIsSelectable(true);
                    row.setLayerType(View.LAYER_TYPE_NONE, null);
                }
                row.setText(getItem(position));
                return row;
            }
        });
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private void action(LinearLayout bar, String key, Runnable run) {
        TextView button = text(label(activity, key), 16, true, accent);
        button.setBackground(ripple(null));
        button.setGravity(Gravity.CENTER);
        button.setOnClickListener(v -> run.run());
        bar.addView(button, new LinearLayout.LayoutParams(0, dp(48), 1));
    }

    private void copy(String content) {
        new Thread(() -> {
            String safe = LogSanitizer.sanitizeText(content);
            String result = "copied_logs";
            try {
                // Clipboard IPC is bounded. Never silently truncate a report.
                if (safe.length() > 400000) throw new IllegalArgumentException();
                ClipData clip = ClipData.newPlainText("Nich87 Patches", safe);
                if (Build.VERSION.SDK_INT >= 24) {
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                ClipboardManager manager = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                manager.setPrimaryClip(clip);
            } catch (RuntimeException error) {
                result = "copy_failed";
            }
            String key = result;
            runIfShowing(this, () -> Toast.makeText(activity, label(activity, key), Toast.LENGTH_SHORT).show());
        }, "Nich87 clipboard").start();
    }
}
