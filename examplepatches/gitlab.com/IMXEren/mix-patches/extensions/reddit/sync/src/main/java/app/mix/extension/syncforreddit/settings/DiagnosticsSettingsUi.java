/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.Fragments;
import app.morphe.extension.shared.Utils;

/** Settings → Morphe → Diagnostics: the main switch, reports and the tracing switch. */
@SuppressWarnings("unused")
public final class DiagnosticsSettingsUi {
    private static final String ENABLED = "morphe_diagnostics_enabled";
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
        Diagnostics.install(app, (context, file) -> reportUri(context, context.getPackageName() + ".provider", file));
    }

    /** Called once Sync has set itself up. */
    public static void ready() {
        Diagnostics.ready(on(ENABLED, true), on(TRACE, false), DiagnosticsSettingsUi::settings);
    }

    private static boolean on(String key, boolean fallback) {
        return MorpheSettings.withDefaults(SyncPreferences.active()).getBoolean(key, fallback);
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
        List<Diagnostics.Report> reports = Diagnostics.reports();
        if (reports.isEmpty()) return "No reports saved";
        return reports.size() + (reports.size() == 1 ? " report · " : " reports · ") + reports.get(0).title;
    }

    public static boolean clickKey(String key) {
        if (ENABLED.equals(key) || TRACE.equals(key)) {
            // The checkbox has already saved its new state.
            Diagnostics.configure(on(ENABLED, true), on(TRACE, false));
            return false;
        }
        if (CAPTURE.equals(key)) {
            toast(Diagnostics.capture() ? "Report saved" : "Couldn't save report");
            refresh();
            return true;
        }
        if (SHARE.equals(key)) {
            share();
            return true;
        }
        if (CLEAR.equals(key)) {
            Activity activity = activity();
            if (activity != null && !Diagnostics.reports().isEmpty()) {
                new AlertDialog.Builder(activity).setTitle("Clear all reports?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Clear", (dialog, which) -> {
                            toast(Diagnostics.clear() ? "Reports cleared" : "Couldn't clear all reports");
                            refresh();
                        }).show();
            }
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

    private static Activity activity() {
        Object fragment = owner.get();
        return fragment == null ? null : Fragments.activity(fragment);
    }

    private static void toast(String message) {
        Toast.makeText(Utils.getContext(), message, Toast.LENGTH_SHORT).show();
    }

    private static void share() {
        Activity activity = activity();
        if (activity == null) return;
        List<Diagnostics.Report> reports = Diagnostics.reports();
        if (reports.isEmpty()) {
            toast("No reports saved");
        } else if (reports.size() == 1) {
            share(activity, reports.get(0));
        } else {
            String[] titles = new String[reports.size()];
            for (int i = 0; i < titles.length; i++) titles[i] = reports.get(i).title;
            new AlertDialog.Builder(activity).setTitle("Share report file")
                    .setItems(titles, (dialog, which) -> share(activity, reports.get(which)))
                    .setNegativeButton("Cancel", null).show();
        }
    }

    private static void share(Activity activity, Diagnostics.Report report) {
        Intent chooser = Diagnostics.share(report);
        if (chooser == null) toast("Report no longer available");
        else activity.startActivity(chooser);
    }

    public static Uri reportUri(Context context, String authority, File file) {
        throw new UnsupportedOperationException();
    }

    public static void refreshNative(Object fragment) {
        throw new UnsupportedOperationException();
    }
}
