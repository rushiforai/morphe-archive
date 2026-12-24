// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.ultra;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** A Firebase Remote Config flag about Ultra, and the value its getter returns once patched. */
public final class RemoteFlag {
    public static final List<RemoteFlag> ALL = Collections.unmodifiableList(Arrays.asList(
            // Switches Ultra off for anyone without a Play purchase token.
            new RemoteFlag("c4266fa", false),
            // Restore comment reads Pushshift, which is gone.
            new RemoteFlag("ultra_restore", false),
            // Translate runs on the device (ML Kit).
            new RemoteFlag("ultra_translate", true)));

    public final String key;
    public final boolean value;

    private RemoteFlag(String key, boolean value) {
        this.key = key;
        this.value = value;
    }
}
