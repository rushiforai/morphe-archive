package app.template.extension.ninjavpn;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Which Ninja VPN Morphe patches were actually installed into this build. */
public final class NinjaSettingsStatus {
    private static final Set<String> INSTALLED = Collections.synchronizedSet(new HashSet<>());

    private NinjaSettingsStatus() {
    }

    public static void enable(String key) {
        INSTALLED.add(key);
    }

    public static boolean installed(String key) {
        return INSTALLED.contains(key);
    }
}
