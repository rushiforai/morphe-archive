package app.template.extension.runna;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Which Runna Morphe patches were actually installed into this build. */
public final class RunnaSettingsStatus {
    private static final Set<String> INSTALLED = Collections.synchronizedSet(new HashSet<>());

    private RunnaSettingsStatus() {
    }

    public static void enable(String key) {
        INSTALLED.add(key);
    }

    public static boolean installed(String key) {
        return INSTALLED.contains(key);
    }
}
