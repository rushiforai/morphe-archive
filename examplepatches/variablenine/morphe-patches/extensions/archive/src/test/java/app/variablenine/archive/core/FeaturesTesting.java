package app.variablenine.archive.core;

/** Lets tests in other packages say which patches were applied to the app they play. */
public final class FeaturesTesting {

    private FeaturesTesting() {
    }

    public static void applied(boolean profileArchive, boolean threadArchive) {
        Features.profileOn = profileArchive;
        Features.threadOn = threadArchive;
    }

    /** As in an app that none of the patches was applied to. */
    public static void restore() {
        applied(false, false);
    }
}
