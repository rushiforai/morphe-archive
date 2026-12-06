package app.southstar21.extension.instagram.community;

/** Community: glass bar builds shared by other people, and bug reports, at patches.southstar21.dev. */
@SuppressWarnings("unused")
public final class CommunityPatch {
    private CommunityPatch() {
    }

    /** The patch makes this return true, so the Community section only works when it's applied. */
    public static boolean isIncluded() {
        return false;
    }
}
