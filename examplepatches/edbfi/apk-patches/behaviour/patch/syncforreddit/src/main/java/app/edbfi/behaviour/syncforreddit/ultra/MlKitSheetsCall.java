// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.ultra;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A public method of the app that the runtime's MlKitSheets calls by the name R8 gave it, as runtime/stubs/syncforreddit
 * declares it. The patches check each is there, since a missing one would only fail in the patched app.
 */
public final class MlKitSheetsCall {
    private static final String PLAY_SERVICES = "Lcom/google/android/gms/common/GoogleApiAvailability;";

    public static final List<MlKitSheetsCall> ALL = Collections.unmodifiableList(Arrays.asList(
            new MlKitSheetsCall(true, PLAY_SERVICES, "q", "()" + PLAY_SERVICES),
            new MlKitSheetsCall(false, PLAY_SERVICES, "i", "(Landroid/content/Context;)I"),
            new MlKitSheetsCall(false, "Lcom/google/mlkit/common/MlKitException;", "a", "()I"),
            new MlKitSheetsCall(true, "Lcom/laurencedawson/reddit_sync/RedditApplication;", "f", "()Landroid/content/Context;"),
            new MlKitSheetsCall(false, "Lcom/google/android/gms/tasks/OnSuccessListener;", "onSuccess", "(Ljava/lang/Object;)V")));

    public final boolean isStatic;
    public final String owner;
    public final String name;
    /** Parameters and return type, as in smali. */
    public final String prototype;

    private MlKitSheetsCall(boolean isStatic, String owner, String name, String prototype) {
        this.isStatic = isStatic;
        this.owner = owner;
        this.name = name;
        this.prototype = prototype;
    }

    @Override
    public String toString() {
        return "public " + (isStatic ? "static " : "") + owner + "->" + name + prototype;
    }
}
