package app.noam.extension.bump;

/** Which patches are in this build. Each patch turns its method into "return true". */
public final class Features {
    private Features() {
    }

    public static boolean clubBanner() {
        return false;
    }

    public static boolean battery() {
        return false;
    }

    public static boolean closedLocation() {
        return false;
    }

    public static boolean fakeLocation() {
        return false;
    }

    public static boolean stickerSpam() {
        return false;
    }

    public static boolean friendStickers() {
        return false;
    }

    public static boolean hideViews() {
        return false;
    }

    public static boolean hideCalls() {
        return false;
    }

    public static boolean premium() {
        return false;
    }

    public static boolean freeMap() {
        return false;
    }

    public static boolean friendsMusic() {
        return false;
    }

    public static boolean hiddenFeatures() {
        return false;
    }
}
