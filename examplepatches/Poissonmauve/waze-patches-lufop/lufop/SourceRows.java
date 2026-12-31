package io.github.forsigh.waze.extension.audioapps.radars;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.lang.ref.WeakReference;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/** Forsigh Patches -> Alerts: one row for Radarbot and one for Lufop, each saying how fresh its cameras are. */
public final class SourceRows {
    private static final long DAY = 24 * 3600_000L;
    /** Radarbot's lists are checked at most every 6 hours, and change almost daily. */
    private static final long RADARBOT_OLD = 14 * DAY, LUFOP_OLD = 180 * DAY;

    /** The settings page the import was started from, redrawn when it is done so its row tells the new count. */
    private static WeakReference<Activity> page = new WeakReference<>(null);

    private SourceRows() {
    }

    static void refresh() {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                Activity shown = page.get();
                if (shown != null && !shown.isFinishing() && !shown.isDestroyed()) shown.recreate();
            }
        });
    }

    private static String text(String en, String fr) {
        return BlitzerSettings.text(en, fr);
    }

    private static int count(int from, int to) {
        int n = 0;
        for (int[] c : Radars.cams) if (c[4] >= from && c[4] <= to) n++;
        return n;
    }

    private static String number(int n) {
        return NumberFormat.getIntegerInstance().format(n);
    }

    private static String day(long at) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(at));
    }

    public static String radarbot() {
        try {
            Context app = Contexts.app();
            SharedPreferences prefs = app.getSharedPreferences("forsigh_settings", Context.MODE_PRIVATE);
            TreeSet<String> countries = new TreeSet<>();
            long checked = 0;
            for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                if (!e.getKey().startsWith("rb_ts_") || !(e.getValue() instanceof Long)) continue;
                countries.add(e.getKey().substring(6).toUpperCase(Locale.ROOT));
                checked = Math.max(checked, (Long) e.getValue());
            }
            int n = count(0, 1);
            if (n == 0) return text("No cameras yet: they come with your first position", "Pas encore de radars : ils arrivent avec ta première position");
            boolean old = System.currentTimeMillis() - checked > RADARBOT_OLD;
            return (old ? "⚠ " : "") + number(n) + text(" cameras, last checked ", " radars, vérifiés le ") + day(checked)
                    + " (" + String.join(" ", countries) + ")";
        } catch (Throwable t) {
            return text("Fixed cameras", "Radars fixes");
        }
    }

    public static String lufop() {
        try {
            File file = LufopImportActivity.file(Contexts.app());
            if (file.length() == 0) return text("Nothing imported yet. Tap to add its zones.", "Rien d'importé. Touche pour ajouter ses zones.");
            boolean old = System.currentTimeMillis() - file.lastModified() > LUFOP_OLD;
            return (old ? "⚠ " : "") + number(count(RadarExtras.LUFOP, RadarExtras.LUFOP))
                    + text(" zones, imported ", " zones, importées le ") + day(file.lastModified())
                    + (old ? text(". Time for a new file.", ". Il est temps de reprendre un fichier récent.") : "");
        } catch (Throwable t) {
            return text("Danger zones", "Zones de danger");
        }
    }

    public static Runnable radarbotOpener(final Activity activity) {
        return new Runnable() {
            @Override
            public void run() {
                new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle("Radarbot")
                        .setMessage(radarbot() + ".\n\n" + text(
                                "Radarbot's camera lists: fixed cameras and the places where mobile ones often stand. Updated by themselves. The live reports of Radarbot's drivers stay in its own app.",
                                "Les listes de Radarbot : radars fixes et endroits où les mobiles se mettent souvent. Mises à jour toutes seules. Les signalements en direct des conducteurs Radarbot restent dans son appli."))
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }
        };
    }

    public static Runnable lufopOpener(final Activity activity) {
        return new Runnable() {
            @Override
            public void run() {
                page = new WeakReference<>(activity);
                new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle("Lufop")
                        .setMessage(lufop() + "\n\n" + text(
                                "1. On lufop.net, download the zip \"Zones de danger EU ASC\".\n2. Come back here and choose that file. It replaces the previous one.",
                                "1. Sur lufop.net, télécharge le zip « Zones de danger EU ASC ».\n2. Reviens ici et choisis ce fichier. Il remplace le précédent."))
                        .setNeutralButton("lufop.net", open(activity, new Intent(Intent.ACTION_VIEW, Uri.parse("https://lufop.net/"))))
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(text("Choose the file", "Choisir le fichier"),
                                open(activity, new Intent(LufopImportActivity.PICK).setClass(activity, LufopImportActivity.class)))
                        .show();
            }
        };
    }

    private static DialogInterface.OnClickListener open(final Activity activity, final Intent intent) {
        return new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                try {
                    activity.startActivity(intent);
                } catch (Throwable t) { // Waze was patched without the row that declares the import
                    LufopImportActivity.toast(activity, text("Patch Waze with \"Lufop danger zones\" first.",
                            "Il faut d'abord patcher Waze avec « Lufop danger zones »."));
                }
            }
        };
    }
}
