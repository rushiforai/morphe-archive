package app.morphed.extension.twitch.ui;

import java.util.LinkedHashMap;
import java.util.Map;

import app.morphed.extension.twitch.patches.DebugLog;
import app.morphed.extension.twitch.settings.PatchSettings;

/** What went wrong with each switch of the Behaviour page: shown on its Settings row until the switch works or is off. */
public final class Behaviour {
    private static final Map<String, String> PROBLEMS = new LinkedHashMap<>();

    private Behaviour() {
    }

    /** What went wrong with a switch that is on, or null. */
    public static String problem() {
        synchronized (PROBLEMS) {
            for (Map.Entry<String, String> problem : PROBLEMS.entrySet()) {
                if (PatchSettings.get(problem.getKey())) return problem.getValue();
            }
            return null;
        }
    }

    static void failed(String setting, String what) {
        synchronized (PROBLEMS) {
            if (what.equals(PROBLEMS.put(setting, what))) return;
        }
        DebugLog.log("Behaviour: " + what);
    }

    static void worked(String setting) {
        synchronized (PROBLEMS) {
            PROBLEMS.remove(setting);
        }
    }
}
