// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.ultra;

import app.edbfi.behaviour.app.AppMethod;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** A Firebase Remote Config flag about Ultra, and the value its getter returns once patched. */
public final class RemoteFlag {
    public static final List<RemoteFlag> ALL = Collections.unmodifiableList(Arrays.asList(
            // Switches Ultra off for anyone without a Play purchase token.
            new RemoteFlag(AppMethod.from("RemoteConfigHelper.java", "Lt7/d0;->d()Z", "c4266fa"), false),
            // Restore comment reads Pushshift, which is gone.
            new RemoteFlag(AppMethod.from("RemoteConfigHelper.java", "Lt7/d0;->e()Z", "ultra_restore"), false),
            // Translate runs on the device (ML Kit).
            new RemoteFlag(AppMethod.from("RemoteConfigHelper.java", "Lt7/d0;->f()Z", "ultra_translate"), true)));

    /** The getter, which reads the app's copy of the flag. */
    public final AppMethod getter;
    public final boolean value;

    private RemoteFlag(AppMethod getter, boolean value) {
        this.getter = getter;
        this.value = value;
    }
}
