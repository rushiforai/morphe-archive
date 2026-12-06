/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.TreeMap;

import app.mix.extension.reddit.Diagnostics;
import app.morphe.extension.shared.Utils;

/** Settings → Morphe → Diagnostics: reports and the tracing switch. */
@SuppressWarnings("unused")
public final class DiagnosticsSettingsUi {
    private static final String TRACE = "morphe_diagnostics_trace";
    private static final String CAPTURE = "morphe_diagnostics_capture";
    private static final String SHARE = "morphe_diagnostics_share";
    private static final String CLEAR = "morphe_diagnostics_clear";
    private static final String KEY_PREFIX = "morphe_";

    private static WeakReference<Object> owner = new WeakReference<>(null);

    private DiagnosticsSettingsUi() {
    }

    public static class DiagnosticsFragment {
    }

    public static class PreferenceClickListener {
    }

    /** Called first thing as Sync starts, when the Diagnostics patch is included. */
    public static void install(Context app) {
        Diagnostics.install(app);
    }

    /** Called once Sync has set itself up. */
    public static void ready() {
        Diagnostics.ready(tracingEnabled(), DiagnosticsSettingsUi::settings);
    }

    private static boolean tracingEnabled() {
        return MorpheSettings.withDefaults(SyncPreferences.active()).getBoolean(TRACE, false);
    }

    /** The Morphe switches in effect. Text settings are left out, as they can hold private values. */
    private static String settings() {
        StringBuilder text = new StringBuilder();
        SharedPreferences preferences = SyncPreferences.active();
        for (Map.Entry<String, ?> entry : new TreeMap<>(preferences.getAll()).entrySet()) {
            if (entry.getKey().startsWith(KEY_PREFIX) && entry.getValue() instanceof Boolean)
                text.append(entry.getKey().substring(KEY_PREFIX.length())).append('=')
                        .append(entry.getValue()).append('\n');
        }
        return text.length() == 0 ? "none\n" : text.toString();
    }

    public static String reportStatus() {
        String title = Diagnostics.lastReportTitle();
        return title == null ? "No report saved" : title;
    }

    public static boolean clickKey(String key) {
        if (TRACE.equals(key)) {
            // The checkbox has already saved its new state.
            Diagnostics.setTracing(tracingEnabled());
            return false;
        }
        if (CAPTURE.equals(key)) {
            Diagnostics.capture();
            Toast.makeText(Utils.getContext(), "Report saved", Toast.LENGTH_SHORT).show();
            refresh();
            return true;
        }
        if (SHARE.equals(key)) {
            share();
            return true;
        }
        if (CLEAR.equals(key)) {
            Diagnostics.clear();
            Toast.makeText(Utils.getContext(), "Report cleared", Toast.LENGTH_SHORT).show();
            refresh();
            return true;
        }
        return false;
    }

    public static void remember(Object fragment) {
        owner = new WeakReference<>(fragment);
    }

    private static void refresh() {
        Object fragment = owner.get();
        if (fragment != null) refreshNative(fragment);
    }

    private static void share() {
        Context context = Utils.getContext();
        String report = Diagnostics.lastReport();
        if (report == null) {
            Toast.makeText(context, "No report saved", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, Diagnostics.SHARE_SUBJECT)
                .putExtra(Intent.EXTRA_TEXT, Diagnostics.SHARE_HEADER + report);
        context.startActivity(Intent.createChooser(send, "Share report")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    public static void refreshNative(Object fragment) {
        throw new UnsupportedOperationException();
    }
}
