package app.variablenine.archive.core;

/** Lets tests in other packages say which patches were applied to the app they play. */
public final class FeaturesTesting {

    private FeaturesTesting() {
    }

    public static void applied(boolean profileArchive, boolean threadArchive) {
        applied(profileArchive, threadArchive, false);
    }

    public static void applied(boolean profileArchive, boolean threadArchive, boolean subredditArchive) {
        Features.profileOn = profileArchive;
        Features.threadOn = threadArchive;
        Features.communityOn = subredditArchive;
    }

    public static void preview(boolean markdownPreview) {
        Features.previewOn = markdownPreview;
    }

    /** As in an app that none of the patches was applied to. */
    public static void restore() {
        applied(false, false);
        preview(false);
    }
}
