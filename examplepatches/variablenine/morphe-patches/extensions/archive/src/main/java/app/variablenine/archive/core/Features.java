package app.variablenine.archive.core;

/**
 * Which parts of this code are in use. It all comes into the app with any one of the
 * patches that are built on it, and each patch switches on the part it stands for: while
 * it is applied, it changes one of the methods at the end of this class to answer yes
 * (ArchivePatches.kt, on the patches' side). A part that no selected patch stands for
 * does nothing, and none of its classes is ever loaded.
 */
public final class Features {

    /** For tests, which run without a patch. */
    static volatile boolean profileOn;
    static volatile boolean threadOn;
    static volatile boolean communityOn;
    static volatile boolean previewOn;

    private Features() {
    }

    /** The lists of posts and of comments on a profile: the patch "Profile archive". */
    public static boolean profile() {
        return profileOn || profilePatch();
    }

    /** The page of a post, with its comments: the patch "Thread archive". */
    public static boolean thread() {
        return threadOn || threadPatch();
    }

    /** The list of posts of a community: the patch "Subreddit archive". */
    public static boolean community() {
        return communityOn || communityPatch();
    }

    /** The editor for comments, drawn the way its markdown will come out: the patch "Markdown preview". */
    public static boolean preview() {
        return previewOn || previewPatch();
    }

    // The patches look these up by their names.

    private static boolean profilePatch() {
        return false;
    }

    private static boolean threadPatch() {
        return false;
    }

    private static boolean communityPatch() {
        return false;
    }

    private static boolean previewPatch() {
        return false;
    }
}
