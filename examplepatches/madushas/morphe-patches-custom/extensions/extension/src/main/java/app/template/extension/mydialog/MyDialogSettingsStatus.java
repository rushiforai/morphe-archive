package app.template.extension.mydialog;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Which MyDialog Morphe patches were actually installed into this build. */
public final class MyDialogSettingsStatus {
    private static final Set<String> INSTALLED = Collections.synchronizedSet(new HashSet<>());

    private MyDialogSettingsStatus() {
    }

    public static void enable(String key) {
        INSTALLED.add(key);
    }

    public static boolean installed(String key) {
        return INSTALLED.contains(key);
    }
}
