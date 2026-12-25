package app.template.extension;

import android.app.Application;
import android.os.Process;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.LinkedHashSet;
import java.util.Properties;

/**
 * Gewaehlte Einstellungen aus dem Menue "E-Ink" (EinkSettingsActivity).
 * Eigene Datei statt SharedPreferences: Die Chromium-Schalter werden gesetzt, bevor es einen Context gibt.
 * Ohne Eintrag gilt der Vorgabewert, die Patches wirken also auch ohne das Menue.
 */
@SuppressWarnings("unused")
public final class EinkConfig {
    private EinkConfig() {}

    private static Properties now, boot;
    private static final LinkedHashSet<String> PATCHES = new LinkedHashSet<>();
    private static boolean collected;

    // --- welche Patches eingebaut sind ---

    /** Jeder Patch fuegt hier am Anfang ein: slot = "kennung"; add(slot). Siehe PatchMenu.kt. */
    public static void register(String slot) {
    }

    public static void add(String patch) { PATCHES.add(patch); }

    static synchronized boolean installed(String patch) {
        if (!collected) {
            collected = true;
            register(null);
        }
        return PATCHES.contains(patch);
    }

    // --- Werte ---

    /** Nebenprozesse (Webseiten) duerfen die Datei nicht lesen; sie bekommen alles Noetige vom Hauptprozess. */
    static boolean mainProcess() { return Application.getProcessName().indexOf(':') < 0; }

    private static File file() {
        return new File("/data/user/" + Process.myUid() / 100000 + "/" + Application.getProcessName(), "eink.properties");
    }

    private static synchronized Properties values() {
        if (now == null) {
            now = new Properties();
            if (mainProcess() && file().exists()) {
                try (FileInputStream in = new FileInputStream(file())) {
                    now.load(in);
                } catch (Throwable t) {
                    Log.w("EinkConfig", "Einstellungen nicht lesbar, es gelten die Vorgaben", t);
                }
            }
            boot = (Properties) now.clone();
        }
        return now;
    }

    /** Text in der gewaehlten Sprache: Englisch ist Vorgabe, Deutsch laesst sich im Menue "E-Ink" waehlen. */
    static String tr(String en, String de) { return number("language", 0) == 1 ? de : en; }

    public static boolean on(String key) { return on(key, true); }

    static boolean on(String key, boolean preset) {
        return Boolean.parseBoolean(values().getProperty(key, String.valueOf(preset)));
    }

    static int number(String key, int preset) {
        try {
            return Integer.parseInt(values().getProperty(key, String.valueOf(preset)));
        } catch (NumberFormatException e) {
            return preset;
        }
    }

    /** Hauptschalter und Unterpunkt zusammen. */
    static boolean part(String patch, String part) { return on(patch) && on(patch + "." + part); }

    static synchronized void set(String key, Object value) {
        values().setProperty(key, String.valueOf(value));
        File target = file(), draft = new File(target.getPath() + ".neu");
        try {
            try (FileOutputStream out = new FileOutputStream(draft)) {
                now.store(out, null);
                out.getFD().sync();
            }
            if (!draft.renameTo(target)) throw new java.io.IOException("Umbenennen fehlgeschlagen");
        } catch (Throwable t) {
            Log.w("EinkConfig", "Einstellungen nicht gespeichert", t);
        }
    }

    /** Weicht der Wert von dem ab, mit dem Brave gestartet ist? */
    static boolean changedSinceStart(String key, Object preset) {
        String p = String.valueOf(preset);
        return !values().getProperty(key, p).equals(boot.getProperty(key, p));
    }
}
