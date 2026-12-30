package app.hushgram.extension.instagram.settings;

/** Stands in for HushGram's class of the same name in tests, with the patches these ask about in the build. */
public final class SettingsStatus {
    public static boolean glassTabBar() {
        return true;
    }

    public static boolean homeTopBar() {
        return true;
    }

    public static boolean tabBarLayout() {
        return true;
    }

    private SettingsStatus() {
    }
}
