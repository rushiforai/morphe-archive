package io.github.forsigh.waze.extension.audioapps.radars;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * Forsigh Patches -> Alerts -> Blitzer.de: one field with the codes of the countries to pause it in, on top
 * of {@link NoWarnZones#COUNTRIES}.
 */
public final class BlitzerSettings {
    private static final String PREFS = "forsigh_settings", KEY = "blitzer_paused_in";
    static final String EVERYWHERE = "ALL";

    private BlitzerSettings() {
    }

    /** The driver's codes: countries, or {@link #EVERYWHERE}. */
    static Set<String> chosen(Context context) {
        return new TreeSet<>(split(prefs(context).getString(KEY, "")));
    }

    /** "ch, it;AT" -> [CH, IT, AT] */
    static List<String> split(String codes) {
        List<String> out = new ArrayList<>();
        for (String c : codes.toUpperCase(Locale.ROOT).split("[^A-Z]+")) if (!c.isEmpty()) out.add(c);
        return out;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String text(String en, String fr) {
        return Locale.getDefault().getLanguage().equals("fr") ? fr : en;
    }

    /** Under the row's name. */
    public static String summary() {
        return BlitzerLive.status();
    }

    /** The tap on the settings row. */
    public static Runnable opener(final Activity activity) {
        return new Runnable() {
            @Override
            public void run() {
                open(activity);
            }
        };
    }

    private static void open(final Activity activity) {
        final EditText field = new EditText(activity);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        field.setHint("CH DE FR");
        field.setText(join(chosen(activity)));
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Blitzer.de")
                .setMessage(BlitzerLive.status() + ".\n\n"
                        + (NoWarnZones.COUNTRIES.isEmpty() ? "" : text("Always paused in: ", "Toujours en pause : ")
                        + NoWarnZones.COUNTRIES + "\n\n")
                        + text("In some countries, such as Switzerland, Germany or France, using speed-camera warnings on the road is illegal: pause them there.\n\nPause in (country codes, ALL to switch off):",
                        "Dans certains pays, comme la Suisse, l'Allemagne ou la France, utiliser des alertes de radars sur la route est interdit : mets-les en pause là-bas.\n\nMettre en pause dans (codes des pays, ALL pour tout couper) :"))
                .setView(field)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        save(activity, field.getText().toString());
                    }
                })
                .show();
    }

    private static void save(Context context, String typed) {
        Set<String> codes = new TreeSet<>(split(typed)), unknown = new TreeSet<>(codes);
        unknown.removeAll(NoWarnZones.all());
        unknown.remove(EVERYWHERE);
        codes.removeAll(unknown);
        codes.removeAll(split(NoWarnZones.COUNTRIES));
        prefs(context).edit().putString(KEY, join(codes)).apply();
        BlitzerLive.choose(codes);
        if (!unknown.isEmpty()) {
            Toast.makeText(context, text("Unknown codes: ", "Codes inconnus : ") + join(unknown), Toast.LENGTH_LONG).show();
        }
    }

    private static String join(Set<String> codes) {
        StringBuilder s = new StringBuilder();
        for (String c : codes) s.append(s.length() > 0 ? " " : "").append(c);
        return s.toString();
    }
}
