package app.tweakbox.extension.reddit;

/**
 * Closed communities shown from the archive are read-only: Reddit's Join buttons for them (community header, post
 * page and feed cards) are hidden, the state Reddit itself uses when it offers no join action.
 */
public final class ReadOnlyCommunities {
    private ReadOnlyCommunities() {}

    /** Called by the patch with a community's {@code t5_} id, {@code r/} name or name. Never throws. */
    public static boolean readOnly(Object idOrName) {
        try {
            return idOrName != null && ActivityRecovery.enabled(ActivityRecovery.SUB)
                    && Archive.session().activity.isArchivedCommunity(idOrName.toString());
        } catch (RuntimeException | LinkageError unavailable) {
            return false;
        }
    }
}
