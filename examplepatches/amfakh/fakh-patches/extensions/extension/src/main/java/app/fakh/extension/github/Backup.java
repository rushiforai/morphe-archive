/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.widget.Toast;

import java.util.Locale;
import java.util.Map;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;
import app.fakh.extension.shared.SettingsBackup;

/**
 * The Backup rows of the Fakh Patches page: export, import and reset the switches through {@link SettingsBackup}, and
 * copy a report for a bug report. The switches share GitHub's own settings file, so only the keys that start with
 * {@link #PREFIX} are read or written.
 */
@SuppressWarnings("unused")
public final class Backup {
    /** Every key the patches save starts with this. */
    private static final String PREFIX = "fakh_";
    /** The key of a Backup row, followed by its action. */
    private static final String OPENS = "fakh_backup:";
    static final String EXPORT = OPENS + "export";
    static final String IMPORT = OPENS + "import";
    static final String RESET = OPENS + "reset";
    static final String REPORT = OPENS + "report";
    private static final String BRAND = "Fakh Patches";

    private Backup() {
    }

    /**
     * Rewritten at patch time with the version of the patch bundle, shown in the report.
     */
    static String patchesVersion() {
        return "dev";
    }

    /** Whether the row with this key is a Backup row. */
    static boolean opens(String key) {
        return key.startsWith(OPENS);
    }

    /** Runs the action of the Backup row {@code key} that the user tapped. */
    static void open(Context context, String key) {
        Activity activity = MaterialYou.activity(context);
        if (activity == null) return;
        String store = Features.store();
        if (REPORT.equals(key)) {
            copyReport(activity);
        } else if (EXPORT.equals(key)) {
            SettingsBackup.exportTo(activity, store, PREFIX, "fakh-github-patches.json");
        } else if (IMPORT.equals(key)) {
            SettingsBackup.importFrom(activity, store, PREFIX, Backup::changed);
        } else {
            SettingsBackup.reset(activity, 0, store, PREFIX, Backup::changed);
        }
    }

    /** Copies the versions, device, patches and saved values, for a bug report. */
    private static void copyReport(Activity activity) {
        StringBuilder out = new StringBuilder("### Fakh Patches report\n\n```\n");
        out.append(BRAND).append(' ').append(patchesVersion()).append(" • GitHub ");
        try {
            out.append(activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName);
        } catch (Exception e) {
            out.append('?');
        }
        out.append("\nAndroid ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT)
                .append(") • ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append("\nLanguage: ").append(Locale.getDefault().toLanguageTag()).append("\n\nPatches:\n");
        for (Features.Feature feature : Features.all()) {
            out.append(Features.saved(feature.id) ? "  [x] " : "  [ ] ").append(feature.id).append('\n');
        }
        out.append("\nSaved:\n");
        Map<String, Object> saved = SettingsBackup.saved(activity, Features.store(), PREFIX);
        for (Map.Entry<String, Object> entry : saved.entrySet()) {
            out.append("  ").append(entry.getKey()).append(" = ").append(entry.getValue()).append('\n');
        }
        out.append("```\n");
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText(BRAND, out));
        Toast.makeText(activity, I18n.tr("Diagnostic report copied. Paste it into your bug report."), Toast.LENGTH_SHORT)
                .show();
    }

    /** Shows the new values and offers the restart most switches need. */
    private static void changed(Activity activity) {
        MaterialYou.showRestartBar(activity);
        activity.recreate();
    }
}
