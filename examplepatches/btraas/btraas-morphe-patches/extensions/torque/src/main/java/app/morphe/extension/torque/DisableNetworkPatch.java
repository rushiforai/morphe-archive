package app.morphe.extension.torque;

/** Marks whether "Disable network" is included. See {@link Network}. */
public final class DisableNetworkPatch {
    private DisableNetworkPatch() {
    }

    /** Replaced by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }
}
