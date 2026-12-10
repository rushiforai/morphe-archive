package app.morphe.extension.syncforreddit.mirrored;

/**
 * Whether the profile being drawn is a mirror of somebody else's account.
 *
 * <p>A profile's header is handed nothing but a number, so which profile it belongs to cannot
 * be read off the view. What settles it is the request that always precedes the header being
 * drawn: whichever mirror answered it says so here, and the header asks.
 *
 * <p>One value for the app rather than one per service, because only one profile is ever being
 * opened at a time — and the header has no way of telling which service it would ask anyway.
 */
public final class MirroredProfiles {
    private static volatile boolean mirrored;

    private MirroredProfiles() {}

    /** Called by whichever mirror answered a request for a profile. */
    public static void notice(boolean isMirrored) {
        mirrored = isMirrored;
    }

    /** @return Whether the profile last asked for was a mirrored one. */
    public static boolean isMirrored() {
        return mirrored;
    }
}
