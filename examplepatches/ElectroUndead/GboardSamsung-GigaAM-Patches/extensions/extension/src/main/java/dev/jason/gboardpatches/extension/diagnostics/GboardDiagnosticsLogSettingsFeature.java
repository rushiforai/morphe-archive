package dev.jason.gboardpatches.extension.diagnostics;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Diagnostics & logcat screen placed inside "More settings" (Другие настройки -> Лог).
 */
public final class GboardDiagnosticsLogSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final String entryTitle;
    private final String entrySummary;

    public GboardDiagnosticsLogSettingsFeature(Context context) {
        this.entryTitle = text(context, R.string.gboard_patches_log_title);
        this.entrySummary = text(context, R.string.gboard_patches_log_summary);
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.CODE;
    }

    @Override
    public String getEntryTone() {
        return "teal";
    }

    @Override
    public boolean isAvailable(Context context) {
        return true;
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host == null ? null : host.getContext();
        GboardLogManager.installCrashHandler(context);
        boolean enabled = GboardLogManager.isEnabled(context);

        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();

        GboardPatchesSettingsContract.ToggleRow logToggle =
                new GboardPatchesSettingsContract.ToggleRow(
                        text(context, R.string.gboard_patches_log_enabled_title),
                        text(context, R.string.gboard_patches_log_enabled_summary),
                        true,
                        enabled,
                        checked -> {
                            GboardLogManager.setEnabled(context, checked);
                            GboardPatchesSettingsContract.refresh(host);
                        });
        logToggle.setMasterToggle(false);
        rows.add(logToggle);

        rows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_log_save_title),
                text(context, R.string.gboard_patches_log_save_summary),
                true,
                () -> saveLog(host)));

        rows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_log_share_title),
                text(context, R.string.gboard_patches_log_share_summary),
                true,
                () -> shareLog(host)));

        rows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_log_crash_title),
                text(context, R.string.gboard_patches_log_crash_summary),
                true,
                () -> showLastCrash(host)));

        rows.add(new GboardPatchesSettingsContract.CommandRow(
                text(context, R.string.gboard_patches_log_clear_title),
                text(context, R.string.gboard_patches_log_clear_summary),
                true,
                () -> clearLogs(host)));

        List<GboardPatchesSettingsContract.Section> sections =
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(context, R.string.gboard_patches_log_section_title),
                        rows));

        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                "Gboard",
                entryTitle,
                entrySummary,
                Collections.emptyList(),
                sections);
    }

    private static void saveLog(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null) {
            return;
        }
        Context context = host.getContext();
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            String savedPath = GboardLogManager.saveLogToDownloads(context);
            main.post(() -> {
                if (savedPath != null) {
                    GboardPatchesSettingsContract.showMessage(
                            host,
                            GboardSettingsText.format(
                                    context, R.string.gboard_patches_log_save_done, savedPath));
                } else {
                    GboardPatchesSettingsContract.showMessage(
                            host, text(context, R.string.gboard_patches_log_save_failed));
                }
            });
        }, "gboard-log-save").start();
    }

    private static void shareLog(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null) {
            return;
        }
        Context context = host.getContext();
        Handler main = new Handler(Looper.getMainLooper());
        String chooser = text(context, R.string.gboard_patches_log_share_chooser);
        new Thread(() -> {
            String report = GboardLogManager.buildFullLogReport(context);
            main.post(() -> {
                try {
                    GboardLogManager.shareText(context, chooser, report);
                } catch (Throwable ignored) {
                    GboardPatchesSettingsContract.showMessage(
                            host, text(context, R.string.gboard_patches_log_save_failed));
                }
            });
        }, "gboard-log-share").start();
    }

    private static void showLastCrash(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null) {
            return;
        }
        Context context = host.getContext();
        String crash = GboardLogManager.readLastCrash(context);
        if (crash.isEmpty()) {
            GboardPatchesSettingsContract.showMessage(
                    host, text(context, R.string.gboard_patches_log_crash_empty));
            return;
        }
        GboardPatchesSettingsContract.showManagedDialog(host, onDismissed -> {
            ScrollView scroll = new ScrollView(context);
            TextView tv = new TextView(context);
            int pad = (int) (16f * context.getResources().getDisplayMetrics().density);
            tv.setPadding(pad, pad, pad, pad);
            tv.setTextSize(12f);
            tv.setTextIsSelectable(true);
            tv.setText(crash);
            scroll.addView(tv);

            String chooser = text(context, R.string.gboard_patches_log_share_chooser);
            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle(text(context, R.string.gboard_patches_log_crash_dialog_title))
                    .setView(scroll)
                    .setPositiveButton(text(context, R.string.gboard_patches_log_share_title),
                            (d, w) -> GboardLogManager.shareText(context, chooser, crash))
                    .setNegativeButton(text(context, R.string.gboard_patches_log_close), null)
                    .create();
            dialog.setOnDismissListener(d -> onDismissed.run());
            dialog.show();
            return true;
        });
    }

    private static void clearLogs(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null) {
            return;
        }
        Context context = host.getContext();
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            GboardLogManager.clearLogs(context);
            main.post(() -> GboardPatchesSettingsContract.showMessage(
                    host, text(context, R.string.gboard_patches_log_clear_done)));
        }, "gboard-log-clear").start();
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
